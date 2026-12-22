package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

/** `permissions` der Rolle im Bestandsaufbau über einem Speicher im Arbeitsspeicher, der die Spaltenwerte führt. */
class LegacyRoleObjectStoreTest {
    private val tenant = TenantId("bestand")
    private val id = UUID(0, 1)
    private val columns = MemoryObjectStore(null)
    private val store = LegacyRoleObjectStore.over(columns)
    private val unitOfWork = MemoryUnitOfWork(MemoryDatabase())

    private fun <T> run(body: (Transaction) -> T): T = unitOfWork.execute(TransactionScope.Tenant(tenant), body)

    private fun instance(value: ObjectValue, type: String = "role", version: Long = 1) =
        ObjectInstance(tenant, id, type, "", version, mapOf("permissions" to value))

    private fun column(type: String = "role") =
        run { columns.find(it, tenant, type, id, false)?.properties?.get("permissions") }

    private fun loaded(type: String = "role") =
        run { store.find(it, tenant, type, id, false)?.properties?.get("permissions") }

    /** @spec SPEC-308 Nr. 1 a) · Liste an der Schnittstelle, JSON-Array in der Textspalte, bei Anlage und Änderung */
    @Test
    fun `Anlage und Änderung führen die Liste als JSON-Array in der Spalte und lesen sie als Liste`() {
        val first = ObjectValue.TextList(listOf("reports.read", "reports.team"))
        run { store.insertFixture(it, tenant, instance(first)) }
        assertEquals(TypedValue.Text("[\"reports.read\",\"reports.team\"]"), column())
        assertEquals(first, loaded())

        val second = ObjectValue.TextList(emptyList())
        run { check(store.updateFixture(it, tenant, instance(second, version = 2), 1)) }
        assertEquals(TypedValue.Text("[]"), column())
        assertEquals(listOf(first, second),
            run { tx -> store.versions(tx, tenant, "role", id).map { it.properties["permissions"] } })
    }

    /** @spec SPEC-308 Nr. 1 a) · allein der Aufbau ohne Typregister übersetzt die Textspalte */
    @Test
    fun `Ohne Typregister führt die Komposition den Speicher des Bestandsaufbaus`() {
        val legacy = ObjectPersistence.of(null)
        assertInstanceOf(LegacyRoleObjectStore::class.java, legacy.store)
        assertSame(legacy.store, legacy.versionProvenance)
        assertInstanceOf(PostgresRegisteredObjectStore::class.java,
            ObjectPersistence.of(Basiskomposition.registry(emptyList())).store)
    }

    /** @spec SPEC-308 Nr. 1 a) · ein Spaltentext, der keine Liste von Texten führt, wird nicht zu einer Liste */
    @Test
    fun `Ein Spaltentext ohne JSON-Array aus Texten bleibt ein Text`() {
        for (text in listOf("kein json", "{}", "null", "[1]", "[\"reports.read\",1]")) {
            run { columns.insertFixture(it, tenant, instance(TypedValue.Text(text))) }
            assertEquals(TypedValue.Text(text), loaded())
            run { check(columns.delete(it, tenant, "role", id, 1)) }
        }
    }

    /** @spec SPEC-308 Nr. 1 a) · die Umsetzung gilt allein dem Attribut der Rolle */
    @Test
    fun `Das gleichnamige Attribut eines anderen Typs bleibt unverändert`() {
        val text = TypedValue.Text("[\"reports.read\"]")
        run { store.insertFixture(it, tenant, instance(text, "identity")) }
        assertEquals(text, column("identity"))
        assertEquals(text, loaded("identity"))
    }
}
