package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.memory.MemoryClock
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.api.DirectoryAssignee
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IdentityKind as AssigneeKind
import io.github.pt9912.openiam.iam.domain.IdentityKind
import io.github.pt9912.openiam.iam.domain.IdentityLifecycle
import io.github.pt9912.openiam.iam.domain.LifecycleReason
import io.github.pt9912.openiam.iam.domain.LifecycleState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die gebundenen Doubles von `RecordStore`, `RelationStore`, `UnitOfWork` und `Clock` führen die Datensätze
 * des Verzeichnisses mit den Tabellen der Schemaressource. Die Zeitzone des Mandanten ist `UTC`.
 */
class RecordIdentityDirectoryTest {
    private val tenant = TenantId("t-1")
    private val unitOfWork = MemoryUnitOfWork(MemoryDatabase())
    private val store = MemoryRecordStore(null, RecordDeclarations.load())
    private val relations = MemoryRelationStore(null, declaredSourceTypes = mapOf("identity_responsible" to "identity"))
    private val directory = RecordIdentityDirectory(store, relations)

    init {
        tx { store.insert(it, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to TypedValue.Text("UTC")))) }
    }

    private fun <T> tx(run: (Transaction) -> T): T = unitOfWork.execute(TransactionScope.Tenant(tenant), run)

    private fun store(
        state: LifecycleState, reason: LifecycleReason?, kind: IdentityKind = IdentityKind.PERSON, everActive: Boolean = true,
    ): UUID {
        val id = UUID.randomUUID()
        tx {
            store.insert(it, tenant, IdentityLifecycleRecorder.TABLE, IdentityLifecycleRecorder.record(
                IdentityLifecycle(id, kind, state, everActive, Instant.EPOCH, 1, reason),
            ))
        }
        return id
    }

    private fun responsible(service: UUID, target: UUID, relationId: UUID = UUID.randomUUID()) = tx {
        relations.insert(it, tenant, RelationInstance(tenant, relationId, "identity_responsible", service, target, 1), fixtureOperationCauses)
    }

    private fun dueExit(id: UUID) = tx {
        val key = listOf<RecordValue>(TypedValue.Text(id.toString()))
        val changes = Record(mapOf("exit_date" to RecordValue.Date(LocalDate.of(1969, 12, 31))))
        assertTrue(store.update(it, tenant, IdentityLifecycleRecorder.TABLE, key, Record(emptyMap()), changes))
    }

    private fun assignee(id: UUID) = tx { directory.assignee(it, tenant, id, Instant.EPOCH) }

    private fun lifecycle(id: UUID) = tx { directory.lifecycle(it, tenant, id) }

    private fun personIds(id: UUID) = tx { directory.personIds(it, tenant, id) }

    private fun members(id: UUID) = tx { directory.members(it, tenant, id) }

    /**
     * Das Verzeichnis liefert Art, Zustand, `everActive` und die Wirksamkeit der Verantwortlichen.
     *
     * @spec SPEC-224 Nr. 1 Lesebestand von Art, Zustand und everActive
     * @spec SPEC-341 Nr. 1 a) Verzeichnisfelder der Zuweisungsschranke
     */
    @Test
    fun `die Schranke liest Art, Zustand, everActive und die Wirksamkeit der Verantwortlichen`() {
        val person = store(LifecycleState.ACTIVE, null)
        assertEquals(
            DirectoryAssignee(AssigneeKind.PERSON, DirectoryLifecycle(DirectoryState.ACTIVE, null), true, false),
            assignee(person),
        )
        val planned = store(LifecycleState.PLANNED, null, everActive = false)
        assertEquals(false, assignee(planned)?.everActive)
        assertNull(assignee(UUID.randomUUID()))

        val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        assertEquals(false, assignee(service)?.responsibleEffective)
        responsible(service, person)
        assertEquals(
            DirectoryAssignee(AssigneeKind.SERVICE, DirectoryLifecycle(DirectoryState.ACTIVE, null), true, true),
            assignee(service),
        )
    }

    /**
     * Eine Verantwortliche mit `SECURITY_HOLD` und eine `ACTIVE`-Verantwortliche mit fälligem Austritt sind unwirksam.
     *
     * @spec SPEC-341 Nr. 1 a) Auskunft über die Wirksamkeit der Verantwortlichen
     */
    @Test
    fun `eine Verantwortliche ausser ACTIVE oder mit fälligem Austritt ist nicht wirksam`() {
        val held = store(LifecycleState.DISABLED, LifecycleReason.SECURITY_HOLD)
        val first = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        responsible(first, held)
        assertEquals(false, assignee(first)?.responsibleEffective)

        val leaving = store(LifecycleState.ACTIVE, null)
        dueExit(leaving)
        val second = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        responsible(second, leaving)
        assertEquals(false, assignee(second)?.responsibleEffective)
    }

    /**
     * Das Verzeichnis liest aus dem gespeicherten Zustand den zugehörigen Grund oder dessen Abwesenheit.
     *
     * @spec SPEC-224 Nr. 1 Zustand und Grund im Lebenszyklusdatensatz
     * @spec SPEC-341 Nr. 1 a) Zustand und Grund aus dem Verzeichnis
     */
    @Test
    fun `Zustand und Grund kommen aus dem Datensatz`() {
        assertEquals(DirectoryLifecycle(DirectoryState.ACTIVE, null), lifecycle(store(LifecycleState.ACTIVE, null)))
        assertEquals(
            DirectoryLifecycle(DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD),
            lifecycle(store(LifecycleState.DISABLED, LifecycleReason.SECURITY_HOLD)),
        )
        assertEquals(
            DirectoryLifecycle(DirectoryState.DISABLED, DirectoryReason.TEMPORARY_ABSENCE),
            lifecycle(store(LifecycleState.DISABLED, LifecycleReason.TEMPORARY_ABSENCE)),
        )
        assertEquals(
            DirectoryLifecycle(DirectoryState.DELETED, DirectoryReason.LEFT),
            lifecycle(store(LifecycleState.DELETED, LifecycleReason.LEFT)),
        )
    }

    @Test
    fun `Austritt bleibt nach der Rückstellung über Mitternacht fällig`() {
        val zone = ZoneId.of("America/St_Johns")
        val exitDate = LocalDate.of(2009, 10, 31)
        val due = Instant.parse("2009-11-01T02:30:00Z")
        val afterRollback = due.plusSeconds(60)

        assertEquals(exitDate, afterRollback.atZone(zone).toLocalDate())
        assertFalse(exitIsDue(exitDate, zone, due.minusNanos(1)))
        assertTrue(exitIsDue(exitDate, zone, due))
        assertTrue(exitIsDue(exitDate, zone, afterRollback))
    }

    @Test
    fun `das größte darstellbare Austrittsdatum hat keinen darstellbaren Folgetag`() {
        val zone = ZoneId.of("UTC")
        val startOfLastDay = LocalDate.MAX.atStartOfDay(zone).toInstant()

        assertTrue(exitIsDue(LocalDate.MAX.minusDays(1), zone, startOfLastDay))
        assertFalse(exitIsDue(LocalDate.MAX, zone, startOfLastDay))
    }

    @Test
    fun `ohne Datensatz gibt es keinen Lebenszyklus`() {
        assertNull(lifecycle(UUID.randomUUID()))
    }

    /** @spec SPEC-341 Nr. 1 a) Person einer Personenidentität */
    @Test
    fun `die Person einer Identität der Art PERSON ist sie selbst`() {
        val id = store(LifecycleState.ACTIVE, null)
        assertEquals(listOf(id.toString()), personIds(id))
    }

    /** @spec SPEC-341 Nr. 1 a) Person einer Dienstidentität aus identity_responsible */
    @Test
    fun `die Person einer Dienstidentität ist das Ziel von identity_responsible`() {
        val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        val responsible = store(LifecycleState.ACTIVE, null)
        responsible(service, responsible)

        assertEquals(listOf(responsible.toString()), personIds(service))
    }

    /**
     * Je Zustand der Verantwortlichen `P` einer Dienstidentität `D` meldet die Schranke die Wirksamkeit, `personIds(D)`
     * liefert `P`, und `members(P)` enthält `P` und `D`: wirksam bei `ACTIVE` ohne fälligen Austritt, nicht wirksam bei
     * `SECURITY_HOLD`, `TEMPORARY_ABSENCE`, fälligem Austritt, `DISABLED` mit `LEFT` und `DELETED`. Grenze: Der
     * Datensatz führt `responsibility.lost` nicht; eine nach dem Wegfall zurückgekehrte Verantwortliche gleicht hier
     * der wirksamen (Träger: slice-462, Benennen setzt `lost` zurück).
     *
     * @spec SPEC-348 Nr. 5 Person einer Dienstidentität und ihre Identitäten, auch bei nicht wirksamer Verantwortung
     * @spec SPEC-338 Nr. 3 nicht wirksam bei SECURITY_HOLD, TEMPORARY_ABSENCE, fälligem Austritt, LEFT, DELETED
     */
    @Test
    fun `die Person einer Dienstidentität bleibt die Verantwortliche, auch ohne wirksame Verantwortung`() {
        val leaving = store(LifecycleState.ACTIVE, null).also(::dueExit)
        val responsibles = listOf(
            Triple("ACTIVE", store(LifecycleState.ACTIVE, null), true),
            Triple("SECURITY_HOLD", store(LifecycleState.DISABLED, LifecycleReason.SECURITY_HOLD), false),
            Triple("TEMPORARY_ABSENCE", store(LifecycleState.DISABLED, LifecycleReason.TEMPORARY_ABSENCE), false),
            Triple("Austritt fällig", leaving, false),
            Triple("LEFT", store(LifecycleState.DISABLED, LifecycleReason.LEFT), false),
            Triple("DELETED", store(LifecycleState.DELETED, LifecycleReason.LEFT), false),
        )
        for ((label, person, effective) in responsibles) {
            val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
            responsible(service, person)

            assertEquals(effective, assignee(service)?.responsibleEffective, label)
            assertEquals(listOf(person.toString()), personIds(service), label)
            assertEquals(setOf(person, service), members(person), label)
        }
    }

    @Test
    fun `bei mehreren identity_responsible gilt die erste Relation in der vorzeichenlosen Bytefolge der relationId`() {
        val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        val first = store(LifecycleState.ACTIVE, null)
        val second = store(LifecycleState.ACTIVE, null)
        responsible(service, second, UUID(Long.MIN_VALUE, 0))
        responsible(service, first, UUID(1, 0))

        assertEquals(listOf(first.toString()), personIds(service))
    }

    /**
     * Ohne die Verantwortlichenrelation entspricht die Person der Dienstidentität ihrer eigenen Kennung. Der Fall hält
     * auch die Antwort für eine unbekannte Kennung fest.
     *
     * @spec SPEC-341 Nr. 1 a) Person einer Dienstidentität ohne Verantwortlichenrelation
     */
    @Test
    fun `ohne identity_responsible ist die Person die Identität selbst, die Liste nie leer`() {
        val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        assertEquals(listOf(service.toString()), personIds(service))
        val unknown = UUID.randomUUID()
        assertEquals(listOf(unknown.toString()), personIds(unknown))
    }

    /**
     * Der Lebenszyklus-Recorder schreibt `ACTIVE` ohne Grund. Das Verzeichnis liest beide Felder danach.
     *
     * @spec SPEC-224 Nr. 1 ACTIVE ohne Grund
     * @spec SPEC-341 Nr. 1 a) Lesen von Zustand und Grund nach Mitschreiben
     */
    @Test
    fun `die Anlage über die Objektports schreibt ACTIVE ohne Grund, und das Verzeichnis liest es`() {
        val id = UUID.randomUUID()
        tx {
            IdentityLifecycleRecorder(store, MemoryClock(null).clock).apply(
                it,
                tenant,
                listOf(ObjectChange(null, ObjectInstance(tenant, id, "identity", "", 1, emptyMap()))),
            )
        }

        assertEquals(DirectoryLifecycle(DirectoryState.ACTIVE, null), lifecycle(id))
    }
}
