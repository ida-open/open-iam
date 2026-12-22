package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectStoreWrites
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.sql.SQLException
import java.time.Instant
import java.util.UUID

class PostgresObjectStoreTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val id = UUID(0, 3)
    private val probe = LegacyObjectProbe()
    private val store = PostgresObjectStore { _, _ -> probe }
    private val instance = ObjectInstance(
        tenant, id, "werkzeug", "v2", 4L, mapOf("inventar" to TypedValue.Text("003")),
    )

    @AfterEach
    fun verifySql() = probe.sql.assertComplete()

    /** @spec SPEC-441 Nr. 4 b) · Objektlesen mit und ohne Auftrag zur Zeilensperre */
    @Test
    fun `Lesen gibt vorhandenes oder fehlendes Objekt für den gewählten Sperrmodus zurück`() {
        probe.found = instance
        assertEquals(instance, store.find(tx, tenant, "werkzeug", id, true))
        probe.found = null
        assertNull(store.find(tx, tenant, "werkzeug", id, false))

        val query = "SELECT * FROM obj_werkzeug WHERE tenant_id = ? AND id = ?"
        assertEquals(
            listOf(
                LegacyObjectProbe.Read("$query FOR UPDATE", tenant, id, "werkzeug"),
                LegacyObjectProbe.Read(query, tenant, id, "werkzeug"),
            ),
            probe.finds,
        )
    }

    /** @spec SPEC-441 Nr. 4 e) (2) · gespeicherte Zustände in aufsteigender Versionsreihenfolge */
    @Test
    fun `Historie liefert gespeicherte Versionen und die aktuelle Version`() {
        probe.history = listOf(instance.copy(version = 3L), instance)

        assertEquals(probe.history, store.versions(tx, tenant, "werkzeug", id))
        assertEquals(
            listOf(
                LegacyObjectProbe.Read(
                    "SELECT * FROM obj_werkzeug_history WHERE tenant_id = ? AND id = ? ORDER BY version",
                    tenant, id, "werkzeug",
                ),
            ),
            probe.versions,
        )
    }

    /** @spec SPEC-441 Nr. 4 a) · Einfügen desselben Objektzustands in Objektzeile und Historie */
    @Test
    fun `Einfügen schreibt denselben Zustand in Objektzeile und Historie`() {
        expectColumns()
        expectInsert("obj_werkzeug")
        expectInsert("obj_werkzeug_history")

        val origin = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val causes = (instance.properties.keys + "\$id").associateWith { origin }
        store.insert(tx, tenant, instance, emptyMap(), causes)
        assertEquals(listOf(instance), probe.tracked)
        assertEquals(listOf(instance to causes), probe.initialized)
    }

    /** @spec SPEC-441 Nr. 4 a), b) · Schreiben der Historie bei passender Version */
    @Test
    fun `Änderung schreibt nur bei passender Version in die Historie`() {
        probe.found = instance.copy(version = 3)
        expectColumns()
        probe.sql.expectUpdate(UPDATE, listOf("v2", 4L, "003", tenant.value, id, 3L), 1)
        expectInsert("obj_werkzeug_history")

        assertFalse(store.updateFixture(tx, tenant, instance, 2L, emptyMap()))
        assertEquals(emptyList<ObjectInstance>(), probe.tracked)
        assertTrue(probe.united.isEmpty())
        assertTrue(store.updateFixture(tx, tenant, instance, 3L, emptyMap()))
        assertEquals(listOf(instance), probe.tracked)
        assertEquals(listOf(instance to instance.properties.keys.associateWith {
            CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        }), probe.united)
        assertEquals(2, probe.finds.size)
        assertTrue(probe.finds.all { it.query.endsWith("FOR UPDATE") })
    }

    /**
     * @spec SPEC-441 Nr. 4 a), b) · historische Zeilen werden nach erfolgreicher Objektlöschung entfernt
     * @spec SPEC-441 Nr. 6 h) · beim Löschen wird der zum Objekt gehörende Berechnungsstand entfernt
     * @spec SPEC-441 Nr. 4 g) (4) · Entfernen der Urheberträger nach erfolgreicher Objektlöschung
     */
    @Test
    fun `Löschen räumt den Berechnungsstand und die Historie nur nach dem Treffer auf`() {
        probe.sql.expectUpdate(DELETE, listOf(tenant.value, id, 2L), 0)
        probe.sql.expectUpdate(DELETE, listOf(tenant.value, id, 4L), 1)
        probe.sql.expectUpdate(
            "DELETE FROM obj_werkzeug_history WHERE tenant_id = ? AND id = ?", listOf(tenant.value, id), 2,
        )

        assertFalse(store.delete(tx, tenant, "werkzeug", id, 2L))
        assertEquals(emptyList<Pair<TenantId, UUID>>(), probe.removed)
        assertEquals(emptyList<Triple<TenantId, String, UUID>>(), probe.removedCauses)
        assertTrue(store.delete(tx, tenant, "werkzeug", id, 4L))
        assertEquals(listOf(tenant to id), probe.removed)
        assertEquals(listOf(Triple(tenant, "werkzeug", id)), probe.removedCauses)
    }

    /** @spec SPEC-441 Nr. 4 c) · Fremdschlüsselfehler werden zu OBJECT_REFERENCED */
    @Test
    fun `Löschen meldet beide Referenzformen als OBJECT_REFERENCED`() {
        for (state in listOf("23001", "23503")) {
            probe.sql.expectWriteError(DELETE, listOf(tenant.value, id, 4L), SQLException("Referenz", state))

            val failure = assertThrows<StoreViolation> { store.delete(tx, tenant, "werkzeug", id, 4L) }
            assertEquals(StoreViolationCode.OBJECT_REFERENCED, failure.code)
            assertEquals("werkzeug", failure.typeId)
        }
        val unexpected = SQLException("Speicherfehler", "XX000")
        probe.sql.expectWriteError(DELETE, listOf(tenant.value, id, 4L), unexpected)
        assertSame(unexpected, assertThrows<SQLException> { store.delete(tx, tenant, "werkzeug", id, 4L) })
        assertEquals(emptyList<Pair<TenantId, UUID>>(), probe.removed)
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · Prüfung des Objektmandanten vor dem ersten SQL-Auftrag */
    @Test
    fun `Abweichender Objektmandant wird vor einem SQL Auftrag abgewiesen`() {
        val differentlyAssigned = instance.copy(tenantId = TenantId("labor"))

        assertThrows<ScopeViolation> { store.insertFixture(tx, tenant, differentlyAssigned, emptyMap()) }
        assertThrows<ScopeViolation> { store.updateFixture(tx, tenant, differentlyAssigned, 3L, emptyMap()) }
        assertTrue(probe.tracked.isEmpty())
    }

    /** @spec SPEC-441 Nr. 4 g) (2) · Zuordnung und benannter Wert vor Zugriff auf die Datenhaltung */
    @Test
    fun `Widersprüche der benannten Legacy Schreibmenge öffnen keinen Speicherzugang`() {
        val unopened = PostgresObjectStore { _, _ -> error("Fehlerhafte Eingabe hat den Speicherzugang geöffnet") }
        val named = mapOf("inventar" to instance.properties["inventar"])
        val origins = mapOf("inventar" to CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()))
        assertThrows<IllegalArgumentException> { unopened.update(tx, tenant, instance, 3, emptyMap(), named, emptyMap()) }
        assertThrows<IllegalArgumentException> {
            unopened.update(tx, tenant, instance, 3, emptyMap(), named, origins + ("other" to origins.getValue("inventar")))
        }
        assertThrows<IllegalArgumentException> {
            unopened.update(tx, tenant, instance, 3, emptyMap(), mapOf("inventar" to TypedValue.Text("anderer Wert")), origins)
        }
    }

    private fun expectColumns() {
        val columns = listOf("tenant_id", "id", "schema_version", "version", "inventar")
        probe.sql.expectQuery(
            "SELECT column_name FROM information_schema.columns WHERE table_schema = current_schema() AND table_name " +
                "= ? ORDER BY ordinal_position",
            listOf("obj_werkzeug"),
            RecordRowsProbe(emptyList(), columns.map { listOf(it) }),
        )
    }

    private fun expectInsert(table: String) {
        probe.sql.expectUpdate(
            "INSERT INTO $table (tenant_id, id, schema_version, version, inventar) VALUES (?, ?, ?, ?, ?)",
            listOf(tenant.value, id, "v2", 4L, "003"),
            1,
        )
    }

    /**
     * Jede nicht umgesetzte Operation öffnet den Zugriff für Transaktion und Mandant des Aufrufs und endet danach mit
     * einer `UnsupportedOperationException`, deren Meldung die Operation nennt. Die Grenze steht im KDoc von
     * [PostgresObjectStore]; die Prüfung des Geltungsraums trägt der Öffner, nicht der Fall.
     *
     * @spec SPEC-441 Nr. 2 g) · jede Operation eines Speichers nimmt `tx` und `tenantId` des Aufrufs
     */
    @Test
    fun `nicht umgesetzte Operationen öffnen den Zugriff des Aufrufs und enden mit UnsupportedOperationException`() {
        val opened = mutableListOf<Pair<Transaction, TenantId>>()
        val recording = PostgresObjectStore { boundTx, boundTenant ->
            opened += boundTx to boundTenant
            probe
        }

        for ((operation, call) in unsupported(recording)) {
            val failure = assertThrows<UnsupportedOperationException> { call() }
            assertTrue(failure.message.orEmpty().startsWith("$operation:"), failure.message)
        }

        assertEquals(List(UNSUPPORTED) { tx to tenant }, opened)
    }

    /**
     * Scheitert das Öffnen, etwa mit der [ScopeViolation] eines fremden Mandanten, geht dieser Fehler unverändert
     * weiter; die Ausnahme der nicht umgesetzten Operation entsteht erst nach dem Öffnen.
     *
     * @spec SPEC-441 Nr. 2 g) · der Fehler eines unpassenden Mandanten geht jeder Wirkung der Operation voraus
     */
    @Test
    fun `ein scheiterndes Öffnen geht der Ausnahme der nicht umgesetzten Operation voraus`() {
        val refusing = PostgresObjectStore { _, _ -> throw ScopeViolation() }

        for ((_, call) in unsupported(refusing)) {
            assertThrows<ScopeViolation> { call() }
        }
    }

    /**
     * Ohne die Tabelle des Löschprotokolls steht nichts zur Übergabe aus; führt das Schema sie, endet jede der beiden
     * Lesungen mit einer Ausnahme statt mit einem leeren Ergebnis.
     *
     * @spec SPEC-441 Nr. 2 g) · der Fehler eines unpassenden Mandanten geht auch diesen Lesungen voraus
     */
    @Test
    fun `ausstehende Löschungen sind allein ohne Löschprotokoll leer`() {
        val refusing = PostgresObjectStore { _, _ -> throw ScopeViolation() }
        val reads = mapOf<String, Pair<Any, (PostgresObjectStore) -> Any>>(
            "pendingDeletions" to (emptyList<DeletionEntry>() to { it.pendingDeletions(tx, tenant, 1) }),
            "countPendingDeletions" to (0L to { it.countPendingDeletions(tx, tenant) }),
        )
        for ((operation, expected) in reads) {
            val (empty, read) = expected
            expectDeletionLog(false)
            assertEquals(empty, read(store))
            expectDeletionLog(true)
            val failure = assertThrows<UnsupportedOperationException> { read(store) }
            assertTrue(failure.message.orEmpty().startsWith("$operation:"), failure.message)
            assertThrows<ScopeViolation> { read(refusing) }
        }
        probe.sql.assertComplete()
    }

    private fun expectDeletionLog(present: Boolean) = probe.sql.expectQuery(
        "SELECT to_regclass('blf_deletion_log') IS NOT NULL", emptyList(),
        RecordRowsProbe(listOf(RecordSqlColumn("present", "bool")), listOf(listOf(present))),
    )

    private fun unsupported(store: PostgresObjectStore): List<Pair<String, () -> Any?>> {
        val entry = DeletionEntry(tenant, id, Instant.EPOCH)
        return listOf<Pair<String, () -> Any?>>(
            "pageByValue" to {
                store.pageByValue(tx, tenant, "werkzeug", "inventar", ValueMatch.COLUMN, emptyList(), null, 1)
            },
            "removeForms" to { store.removeForms(tx, tenant, "werkzeug", "inventar", "k1", 1) },
            "recordDeletion" to { store.recordDeletion(tx, tenant, entry) },
            "confirmArchived" to { store.confirmArchived(tx, tenant, entry) },
            "eraseTenant" to { store.eraseTenant(tx, tenant, 1) },
        ).also { check(it.size == UNSUPPORTED) }
    }
    private companion object {
        const val UPDATE = "UPDATE obj_werkzeug SET schema_version = ?, version = ?, inventar = ? " +
            "WHERE tenant_id = ? AND id = ? AND version = ?"
        const val DELETE = "DELETE FROM obj_werkzeug WHERE tenant_id = ? AND id = ? AND version = ?"
        const val UNSUPPORTED = 5
    }
}

internal class LegacyObjectProbe(override val sql: RecordSqlProbe = RecordSqlProbe()) : LegacyObjectAccess {
    data class Read(val query: String, val tenantId: TenantId, val objectId: UUID, val typeId: String)

    val finds = mutableListOf<Read>()
    val versions = mutableListOf<Read>()
    val tracked = mutableListOf<ObjectInstance>()
    val removed = mutableListOf<Pair<TenantId, UUID>>()
    val removedCauses = mutableListOf<Triple<TenantId, String, UUID>>()
    val initialized = mutableListOf<Pair<ObjectInstance, StandCauses>>()
    val united = mutableListOf<Pair<ObjectInstance, StandCauses>>()
    var found: ObjectInstance? = null
    var history = emptyList<ObjectInstance>()

    override fun find(query: String, tenantId: TenantId, objectId: UUID, typeId: String): ObjectInstance? {
        finds.add(Read(query, tenantId, objectId, typeId))
        return found
    }

    override fun versions(query: String, tenantId: TenantId, objectId: UUID, typeId: String): List<ObjectInstance> {
        versions.add(Read(query, tenantId, objectId, typeId))
        return history
    }

    override fun trackWrittenVersion(instance: ObjectInstance) {
        tracked.add(instance)
    }

    override fun removeRecalculationStands(tenantId: TenantId, objectId: UUID) {
        removed.add(tenantId to objectId)
    }

    override fun uniteStandCauses(instance: ObjectInstance, causes: StandCauses) {
        united += instance to causes
    }


    override fun initializeStandCauses(instance: ObjectInstance, causes: StandCauses) {
        initialized += instance to causes
    }

    override fun removeStandCauses(tenantId: TenantId, typeId: String, objectId: UUID) {
        removedCauses.add(Triple(tenantId, typeId, objectId))
    }
}

/** Fachobjekt des Prüfaufbaus mit einer angegebenen Anlageursache. */
internal fun ObjectStoreWrites.insertFixture(
    tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
    equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    causeSet: CauseSet = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
) = insert(tx, tenantId, instance, equalityForms,
    (instance.properties.keys + "\$id").associateWith { causeSet })

/** Der Prüfaufbau benennt die geschriebenen Werte und ausdrückliche Entfernungen. */
internal fun ObjectStoreWrites.updateFixture(
    tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
    equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    causeSet: CauseSet = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
    removedProperties: Set<String> = emptySet(),
): Boolean {
    val written = (instance.properties.keys + removedProperties).associateWith { instance.properties[it] }
    return update(tx, tenantId, instance, expectedVersion, equalityForms, written,
        written.keys.associateWith { causeSet })
}
