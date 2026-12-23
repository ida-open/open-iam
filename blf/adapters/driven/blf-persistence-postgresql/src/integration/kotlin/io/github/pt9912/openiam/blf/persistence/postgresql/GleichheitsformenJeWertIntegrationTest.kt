package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.updateFixture
import java.sql.DriverManager
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Zeilen der Formtabelle des geltenden Stands (`pfm_`) und der Formtabelle der Werte (`pfv_`) von
 * `contract_object.email` auf einer Kopie des DDL-Fixtures `referenzschema`. Jeder Fall schreibt über
 * [PostgresRegisteredObjectStore] und liest beide Tabellen mit SQL. Die Kürzel stehen für Formen: `a1` ist die des
 * Werts `a` unter dem Schlüssel `k1`.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class GleichheitsformenJeWertIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private lateinit var url: String
    private val store = PostgresRegisteredObjectStore(DdlFixtureQuellen.registryStoreTypes)
    private val tenant = ContractTenants.A
    private val other = ContractTenants.B
    private val id = UUID(0, 1)
    private val neighbour = UUID(0, 2)

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    @BeforeEach
    fun datenbank() {
        url = umgebung.datenbank(REFERENZSCHEMA)
    }

    /**
     * @spec SPEC-441 Nr. 4 a) · `insert` legt jede Form zusätzlich unter der Form aus dem Objektzustand ab
     * @spec SPEC-256 Nr. 9 e) · Zeilen der Formtabelle der Werte
     */
    @Test
    fun `Eine Anlage legt jede Form unter der Form des Objektzustands ab`() {
        write(1, "a1", "a1", "a2")
        assertEquals(setOf("k1 a1", "k2 a2"), current())
        assertEquals(setOf("a1 k1 a1", "a1 k2 a2"), values())
    }

    /** @spec SPEC-235 Nr. 7 e) · eine setzende Mutation ergänzt, Entfernen und eine andere Mutation lassen stehen */
    @Test
    fun `Frühere Werte behalten ihre Formen nach neuem Wert, fremder Änderung und Entfernen`() {
        write(1, "a1", "a1", "a2")
        write(2, "b1", "b1", "b2")
        val both = setOf("a1 k1 a1", "a1 k2 a2", "b1 k1 b1", "b1 k2 b2")
        assertEquals(setOf("k1 b1", "k2 b2"), current())
        assertEquals(both, values())

        within { tx -> assertTrue(store.updateFixture(tx, tenant, instance(id, 3, "b1", "anders"), 2)) }
        assertEquals(setOf("k1 b1", "k2 b2"), current())
        assertEquals(both, values())

        within { tx ->
            assertTrue(store.updateFixture(tx, tenant, instance(id, 4, null), 3, mapOf(EMAIL to emptyList()),
                removedProperties = setOf(EMAIL)))
        }
        assertEquals(emptySet<String>(), current())
        assertEquals(both, values())
    }

    /**
     * Version 3 nennt unter `k1` eine andere Form als die abgelegte und nicht die des Objektzustands; der Speicher
     * prüft das nicht. Daran ist sichtbar, dass die vorhandene Zeile steht und nicht überschrieben wird.
     *
     * @spec SPEC-235 Nr. 7 e) · derselbe Wert erneut und seine Rückkehr nach einem Schlüsselwechsel
     * @spec SPEC-256 Nr. 9 e) · eine vorhandene Zeile bleibt unverändert
     */
    @Test
    fun `Derselbe Wert ergänzt seinen Satz und kehrt unter neuem Schlüssel als eigener zurück`() {
        write(1, "a1", "a1", "a2")
        write(2, "a1", "a3")
        assertEquals(setOf("k3 a3"), current())
        assertEquals(setOf("a1 k1 a1", "a1 k2 a2", "a1 k3 a3"), values())

        write(3, "a1", "c1")
        assertEquals(setOf("k1 c1"), current())
        assertEquals(setOf("a1 k1 a1", "a1 k2 a2", "a1 k3 a3"), values())

        write(4, "b1", "b1")
        write(5, "a3", "a3", "a1")
        assertEquals(setOf("k3 a3", "k1 a1"), current())
        assertEquals(setOf("a1 k1 a1", "a1 k2 a2", "a1 k3 a3", "b1 k1 b1", "a3 k3 a3", "a3 k1 a1"), values())
    }

    /**
     * Drei geltende Formen und vier je Wert abgelegte stehen unter `k1`; der zweite Aufruf schöpft sein `limit` erst
     * über beide Tabellen aus.
     *
     * @spec SPEC-441 Nr. 4 d) · höchstens `limit` aus beiden Ablagen zusammen, 0 erst bei leeren
     * @spec SPEC-235 Nr. 7 e) · ein Schlüssel nimmt allein seine Formen mit, die Ablageform bleibt stehen
     */
    @Test
    fun `Das Entfernen eines Schlüssels zählt beide Tabellen gegen das Limit und lässt andere Schlüssel stehen`() {
        write(1, "a1", "a1", "a2")
        write(2, "b1", "b1", "b2")
        write(1, "c1", "c1", "c2", objectId = neighbour)
        write(1, "d1", "d1", "d2", objectId = UUID(0, 3))
        write(1, "a1", "a1", owner = other)
        fun remove(limit: Int) = unit().execute(TransactionScope.Tenant(tenant)) { tx ->
            store.removeForms(tx, tenant, TYPE, EMAIL, "k1", limit)
        }
        assertEquals(2, remove(2))
        assertEquals(4, values().count { " k1 " in it })
        assertEquals(2, remove(2))
        assertEquals(3, values().count { " k1 " in it })
        assertEquals(3, remove(3))
        assertEquals(0, remove(1))
        assertEquals(setOf("k2 b2", "k2 c2", "k2 d2"), current())
        assertEquals(setOf("a1 k2 a2", "b1 k2 b2", "c1 k2 c2", "d1 k2 d2"), values())
        assertEquals(setOf("k1 a1") to setOf("a1 k1 a1"), current(other) to values(other))
    }

    /**
     * Ein anderes Objekt desselben Mandanten und dasselbe Objekt eines anderen Mandanten behalten ihre Formen.
     *
     * @spec SPEC-240 Nr. 1 · das Löschen des Objekts entfernt auch die Formen früherer Werte
     * @spec SPEC-441 Nr. 4 a) und d) (1) · `delete` und `eraseTenant`
     */
    @Test
    fun `Löschen des Objekts und des Mandanten entfernt die Formen aller Werte allein dort`() {
        write(1, "a1", "a1")
        write(2, "b1", "b1")
        write(1, "c1", "c1", objectId = neighbour)
        write(1, "a1", "a1", owner = other)
        within { tx -> assertTrue(store.delete(tx, tenant, TYPE, id, 2)) }
        assertEquals(setOf("k1 c1") to setOf("c1 k1 c1"), current() to values())
        write(1, "d1", "d1")
        within { tx -> assertEquals(2, store.eraseTenant(tx, tenant, 10)) }
        assertEquals(emptySet<String>() to emptySet<String>(), current() to values())
        assertEquals(setOf("k1 a1") to setOf("a1 k1 a1"), current(other) to values(other))
    }

    /** @spec SPEC-256 Nr. 9 d) und e) · Schreiben in der Transaktion der Mutation */
    @Test
    fun `Eine abgebrochene Anlage oder Änderung lässt keine Form eines Werts zurück`() {
        assertThrows<Abbruch> { write(1, "a1", "a1") { throw Abbruch() } }
        assertEquals(emptySet<String>(), values())
        write(1, "a1", "a1")
        assertThrows<Abbruch> { write(2, "b1", "b1") { throw Abbruch() } }
        assertEquals(setOf("k1 a1") to setOf("a1 k1 a1"), current() to values())
    }

    /**
     * Die Transaktion fängt die Ausnahme und schreibt fest. Version 2 ist beim zweiten Aufruf veraltet, beim dritten
     * nicht.
     *
     * @spec SPEC-441 Nr. 4 a) (1) · Programmfehler vor jedem Zugriff, auch bei abweichender Version
     */
    @Test
    fun `Formen ohne Form im Objektzustand schreiben auch in einer festgeschriebenen Transaktion nichts`() {
        val forms = mapOf(EMAIL to listOf(form("a1")))
        within { tx ->
            assertThrows<IllegalArgumentException> { store.insertFixture(tx, tenant, instance(id, 1, null), forms) }
        }
        assertEquals(emptySet<String>() to emptySet<String>(), current() to values())
        within { tx -> assertEquals(null, store.find(tx, tenant, TYPE, id, false)) }

        write(1, "b1", "b1")
        for (expected in listOf(2L, 1L)) within { tx ->
            assertThrows<IllegalArgumentException>("Version $expected") {
                store.updateFixture(tx, tenant, instance(id, expected + 1, null), expected, forms,
                    removedProperties = setOf(EMAIL))
            }
        }
        assertEquals(setOf("k1 b1") to setOf("b1 k1 b1"), current() to values())
        within { tx -> assertEquals(1L, store.find(tx, tenant, TYPE, id, false)?.version) }
    }

    private class Abbruch : RuntimeException()

    private fun unit() = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private fun within(work: (Transaction) -> Unit) = unit().execute(TransactionScope.Tenant(tenant), work)

    /** Schreibt Version [version] mit dem Wert [value] und den Formen [forms]. */
    private fun write(
        version: Long, value: String, vararg forms: String, objectId: UUID = id, owner: TenantId = tenant,
        after: () -> Unit = {},
    ) = unit().execute(TransactionScope.Tenant(owner)) { tx ->
        val given = mapOf(EMAIL to forms.map(::form))
        val instance = instance(objectId, version, value, owner = owner)
        if (version == 1L) store.insertFixture(tx, owner, instance, given)
        else assertTrue(store.updateFixture(tx, owner, instance, version - 1, given))
        after()
    }

    private fun instance(objectId: UUID, version: Long, value: String?, name: String = "n", owner: TenantId = tenant) =
        ObjectInstance(owner, objectId, TYPE, "", version, buildMap {
            put("name", TypedValue.Text(name))
            value?.let { put(EMAIL, PseudonymizedValue(form(it).form)) }
        })

    private fun current(owner: TenantId = tenant) = rows("SELECT key_id, form FROM $CURRENT", owner) {
        "${it[0]} ${short(it[1])}"
    }

    private fun values(owner: TenantId = tenant) = rows("SELECT value_form, key_id, form FROM $VALUES", owner) {
        "${short(it[0])} ${it[1]} ${short(it[2])}"
    }

    private fun rows(select: String, owner: TenantId, text: (List<String>) -> String): Set<String> =
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("$select WHERE tenant_id = ?").use { query ->
                query.setString(1, owner.value)
                query.executeQuery().use { rows ->
                    val found = buildList {
                        while (rows.next()) add(text((1..rows.metaData.columnCount).map(rows::getString)))
                    }
                    found.toSet().also { assertEquals(found.size, it.size, "doppelte Zeile in $found") }
                }
            }
        }

    /** Das Kürzel `a1` als Form `D1.k1.<43 Zeichen>`, deren Anteil allein vom Buchstaben abhängt. */
    private fun form(short: String): EqualityForm {
        val keyId = "k${short[1]}"
        return EqualityForm(keyId, "D1.$keyId." + short[0].toString().repeat(42) + "A")
    }

    private fun short(form: String): String = form.split('.').let { (_, keyId, tag) -> "${tag[0]}${keyId[1]}" }

    private companion object {
        const val TYPE = "contract_object"
        const val EMAIL = "email"
        const val CURRENT = "pfm_5cf046f4c2662027"
        const val VALUES = "pfv_5cf046f4c2662027"
    }
}
