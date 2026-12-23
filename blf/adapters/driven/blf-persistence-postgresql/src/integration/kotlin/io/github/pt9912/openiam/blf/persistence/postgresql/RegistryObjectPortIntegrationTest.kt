package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import java.math.BigDecimal
import java.sql.DriverManager
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Registrierter Objektspeicher auf je einer Kopie des DDL-Fixtures `referenzschema` ohne Mandantenzeilen: portable
 * Werte in Live-Spalte und Historie, Zeitpunkte auf die Mikrosekunde, Listengleichheit in Reihenfolge und eine im
 * Mandanten mehrdeutige Kennung. Die Objekte legt der Speicher selbst an, nicht der Objektport.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class RegistryObjectPortIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val tenant = TenantId("registry-a")
    private val other = TenantId("registry-b")
    private val objects = PostgresRegisteredObjectStore(DdlFixtureQuellen.registryStoreTypes)

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /**
     * @spec SPEC-441 Nr. 4 a) und e) · Historie und Gleichheitssuche
     * @spec SPEC-256 Nr. 2 · portable Werte in Objektspalte und Historie
     */
    @Test
    fun `portabler Zustand und Zeitgrenze laufen vom Speicher durch Live und Historie und zur Gleichheitsseite`() {
        val url = umgebung.datenbank(REFERENZSCHEMA, mandanten = false)
        val unit = unit(url)
        val initial = values()
        val micro = Instant.parse("2026-03-05T07:00:00.123456Z")
        val canonical = initial + ("scheduledAt" to ObjectValue.DateTime(micro))
        val id = UUID.randomUUID()
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, OBJECT, "", 1, initial))
        }
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val v1 = checkNotNull(objects.find(tx, tenant, OBJECT, id, false))
            assertEquals(canonical, v1.properties)
            assertEquals(OBJECT, objects.typeOf(tx, tenant, v1.id))
            for (attribute in listOf("amount", "dueDate", "scheduledAt")) {
                val matches = objects.pageByValue(tx, tenant, OBJECT, attribute, ValueMatch.COLUMN,
                    listOf(initial.getValue(attribute)), null, 2)
                assertEquals(listOf(v1.id), matches.map { it.id })
                assertTrue(objects.pageByValue(tx, tenant, OBJECT, attribute, ValueMatch.COLUMN,
                    listOf(initial.getValue(attribute)), v1.id, 2).isEmpty())
            }
            assertEquals(listOf(v1), objects.versions(tx, tenant, OBJECT, v1.id))
            val v2 = v1.copy(version = 2, properties = v1.properties + ("summary" to UndeterminedValue) +
                ("email" to PseudonymizedValue("D1.fixture.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")))
            assertTrue(objects.updateFixture(tx, tenant, v2, 1))
            val v3 = v2.copy(version = 3, properties = v2.properties + ("summary" to TypedValue.Text("bestimmt")))
            assertTrue(objects.updateFixture(tx, tenant, v3, 2))
            assertEquals(listOf(v1, v2, v3), objects.versions(tx, tenant, OBJECT, v1.id))
            assertEquals(v3, objects.find(tx, tenant, OBJECT, v1.id, false))
        }
        unit.execute(TransactionScope.Tenant(other)) { tx -> assertNull(objects.typeOf(tx, other, id)) }
        assertHistoryShape(url, id)
    }

    /**
     * @spec SPEC-441 Nr. 4 a) (3) · Vergleich der Objektwerte
     * @spec SPEC-256 Nr. 2 · Listenwerte in Objektspalte und Historie
     */
    @Test
    fun `LIST vergleicht Elemente in Reihenfolge und bewahrt Nullzeichen und gewoehnliche Markertexte`() {
        val unit = unit(umgebung.datenbank(REFERENZSCHEMA, mandanten = false))
        val nullText = ObjectValue.TextList(listOf("a\u0000b", "\u0000\u0000"))
        val markerText = ObjectValue.TextList(listOf("""{"textParts":["a","b"]}""", "\u0000\u0000"))
        val numbers = ObjectValue.IntegerList(listOf(8L, 3L))
        val empty = ObjectValue.TextList(emptyList())
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        val third = UUID.randomUUID()
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, listObject(first, "list-one", nullText, numbers))
            objects.insertFixture(tx, tenant, listObject(second, "list-two", markerText))
            objects.insertFixture(tx, tenant, listObject(third, "list-three", empty))
        }
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(listOf(first), columnIds(tx, "labels", nullText))
            assertEquals(listOf(second), columnIds(tx, "labels", markerText))
            assertEquals(listOf(third), columnIds(tx, "labels", empty))
            assertEquals(listOf(first), columnIds(tx, "numbers", numbers))
            assertTrue(columnIds(tx, "labels", ObjectValue.TextList(nullText.values.reversed())).isEmpty())
            assertTrue(columnIds(tx, "numbers", ObjectValue.IntegerList(numbers.values.reversed())).isEmpty())
            assertEquals(nullText, objects.versions(tx, tenant, OBJECT, first).single().properties["labels"])
            assertEquals(markerText, objects.versions(tx, tenant, OBJECT, second).single().properties["labels"])
            assertEquals(nullText, objects.find(tx, tenant, OBJECT, first, false)?.properties?.get("labels"))
            assertEquals(markerText, objects.find(tx, tenant, OBJECT, second, false)?.properties?.get("labels"))
        }
    }

    /**
     * Skalarer Text ohne Pseudonymisierung liegt als JSONB; Live-Spalte und Historie geben ihn unverändert zurück.
     *
     * @spec SPEC-254 Nr. 5 · skalarer Objekttext in Objektspalte und Historie
     */
    @Test
    fun `skalarer Text bewahrt Nullzeichen und Zeichen außerhalb der BMP`() {
        val unit = unit(umgebung.datenbank(REFERENZSCHEMA, mandanten = false))
        val glyphs = listOf("\u0000", "😀", "a\u0000\u0000b😀", """{"textParts":["a","b"]}""")
        val stored = glyphs.map { glyph ->
            ObjectInstance(tenant, UUID.randomUUID(), OBJECT, "", 1,
                mapOf("name" to TypedValue.Text("glyph"), "glyph" to TypedValue.Text(glyph)))
        }
        unit.execute(TransactionScope.Tenant(tenant)) { tx -> stored.forEach { objects.insertFixture(tx, tenant, it) } }
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            for (instance in stored) {
                assertEquals(instance, objects.find(tx, tenant, OBJECT, instance.id, false))
                assertEquals(listOf(instance), objects.versions(tx, tenant, OBJECT, instance.id))
            }
        }
    }

    @Test
    fun `eine innerhalb desselben Mandanten mehrdeutige Objektkennung meldet einen Integritaetsfehler`() {
        val unit = unit(umgebung.datenbank(REFERENZSCHEMA, mandanten = false))
        val id = UUID.randomUUID()
        val left = ObjectInstance(tenant, id, OBJECT, "v", 1, mapOf("name" to TypedValue.Text("eins")))
        val right = ObjectInstance(tenant, id, "contract_other_object", "v", 1, emptyMap())
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, left)
            objects.insertFixture(tx, tenant, right)
        }
        val failure = assertThrows<IllegalStateException> {
            unit.execute(TransactionScope.Tenant(tenant)) { tx -> objects.typeOf(tx, tenant, id) }
        }
        assertEquals("Objektkennung ist im Mandanten mehrdeutig", failure.message)
    }

    /**
     * @spec SPEC-441 Nr. 4 d) · begrenzte registrierte Mandantentilgung
     * @spec SPEC-441 Nr. 6 h) · Marker bleiben beim noch vorhandenen Objekt und beim zweiten Mandanten
     */
    @Test
    fun `Begrenzte registrierte Tilgung entfernt Marker allein am gelöschten Objekt`() {
        val unit = unit(umgebung.datenbank(REFERENZSCHEMA, mandanten = false))
        val stands = PostgresRecalculationStore()
        val ids = listOf(UUID(0, 51), UUID(0, 52))
        val packageId = "profil"
        val firstTenant = TransactionScope.Tenant(tenant)
        val secondTenant = TransactionScope.Tenant(other)
        val own = mapOf("name" to 3L)
        val foreign = mapOf("name" to 9L)
        for ((scope, markers) in listOf(firstTenant to own, secondTenant to foreign)) {
            unit.execute(scope) { tx ->
                val owner = scope.tenantId
                for (id in ids) {
                    val properties = mapOf("name" to TypedValue.Text("Gerät"))
                    objects.insertFixture(tx, owner, ObjectInstance(owner, id, OBJECT, "", 1, properties))
                    stands.recordCompletedSequence(tx, owner, id, packageId, markers.keys, markers.getValue("name"))
                    assertEquals(markers, stands.completedSequences(tx, owner, id, packageId))
                }
            }
        }

        assertEquals(1, unit.execute(firstTenant) { objects.eraseTenant(it, tenant, 1) })

        unit.execute(firstTenant) { tx ->
            val (remaining, removed) = ids.partition { objects.find(tx, tenant, OBJECT, it, forUpdate = false) != null }
            assertEquals(1, remaining.size)
            assertTrue(stands.completedSequences(tx, tenant, removed.single(), packageId).isEmpty())
            assertEquals(own, stands.completedSequences(tx, tenant, remaining.single(), packageId))
        }
        unit.execute(secondTenant) { tx ->
            for (id in ids) {
                assertTrue(objects.find(tx, other, OBJECT, id, forUpdate = false) != null)
                assertEquals(foreign, stands.completedSequences(tx, other, id, packageId))
            }
        }
    }

    private fun values(): Map<String, ObjectValue> = mapOf(
        "name" to TypedValue.Text("Gerät"),
        "active" to TypedValue.Bool(true),
        "count" to TypedValue.Integer(42),
        "amount" to ObjectValue.Decimal(BigDecimal("7.40")),
        "dueDate" to ObjectValue.Date(LocalDate.of(2026, 3, 4)),
        "scheduledAt" to ObjectValue.DateTime(Instant.parse("2026-03-05T07:00:00.123456789Z")),
        "category" to TypedValue.Text("FIXED"),
        "tag" to TypedValue.Text("00000000-0000-0000-0000-000000000022"),
        "labels" to ObjectValue.TextList(listOf("eins", "zwei")),
        "numbers" to ObjectValue.IntegerList(emptyList()),
    )

    private fun listObject(
        id: UUID, name: String, text: ObjectValue.TextList, numbers: ObjectValue.IntegerList? = null,
    ) = ObjectInstance(tenant, id, OBJECT, "", 1, buildMap {
        put("name", TypedValue.Text(name))
        put("labels", text)
        numbers?.let { put("numbers", it) }
    })

    private fun columnIds(tx: Transaction, attribute: String, value: ObjectValue): List<UUID> =
        objects.pageByValue(tx, tenant, OBJECT, attribute, ValueMatch.COLUMN, listOf(value), null, 10).map { it.id }

    private fun assertHistoryShape(url: String, id: UUID) = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(
            "SELECT state FROM obj_contract_object_history WHERE tenant_id = ? AND id = ? ORDER BY version",
        ).use {
            it.setString(1, tenant.value)
            it.setObject(2, id)
            it.executeQuery().use { rows ->
                val states = buildList { while (rows.next()) add(JsonReader.read(rows.getString(1)) as Map<*, *>) }
                assertEquals(3, states.size)
                assertTrue("summary" !in states[0])
                assertEquals(mapOf("undetermined" to true), states[1]["summary"])
                assertEquals("bestimmt", states[2]["summary"])
                assertEquals("D1.fixture.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", states[1]["email"])
                assertTrue("dueDate" in states[0] && "a_duedate" !in states[0])
                assertEquals(emptyList<Long>(), states[0]["numbers"])
            }
        }
    }

    private fun unit(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private companion object {
        const val OBJECT = "contract_object"
    }
}
