package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

/**
 * `transition` und `validFrom` der Ereignisse der Zuweisungsschranke (SPEC-314 Nr. 4 b), SPEC-465 Nr. 4) gegen
 * Speicher im Arbeitsspeicher: Zuweisen, Abweisen und Beenden, ohne Datenbank. Das Bild gegen PostgreSQL liefern
 * `ProzessTest` und `GanzerWegTest` unter `make durchstich`.
 */
class AssignmentGateTest {
    private val tenant = TenantId("a")
    private val identity = UUID.fromString("00000000-0000-0000-0000-0000000000a1")
    private val role = UUID.fromString("00000000-0000-0000-0000-0000000000b1")
    private val tx = object : Transaction {
        override val scope: TransactionScope = TransactionScope.Tenant(tenant)
    }
    private val context = ProcessCommandContext(
        tenant, ProcessRef("pkg", "def", "1.0.0"), UUID.randomUUID(), "assign", "cmd", null,
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "p"))), "corr",
    )
    private val fields = mapOf(
        "identityId" to TypedValue.Text(identity.toString()),
        "roleId" to TypedValue.Text(role.toString()),
    )

    private var now = Instant.parse("2026-12-03T10:00:00.123456Z")
    private var identityExists = true
    private var approvalRequired = false
    private val assignments = mutableListOf<MutableMap<String, RecordValue?>>()
    private val events = mutableListOf<AuditEventDraft>()
    private val appended = mutableListOf<Pair<TenantId, EventDraft>>()
    private var counter = 0L

    private val gate = AssignmentGate(
        objects = object : ObjectStore {
            override fun find(
                tx: Transaction,
                tenantId: TenantId,
                typeId: String,
                objectId: UUID,
                forUpdate: Boolean,
            ): ObjectInstance? = when {
                typeId == AssignmentGate.IDENTITY && identityExists ->
                    ObjectInstance(tenantId, objectId, typeId, "", 1, emptyMap())
                typeId == AssignmentGate.ROLE -> ObjectInstance(
                    tenantId, objectId, typeId, "", 1,
                    mapOf(AssignmentGate.APPROVAL_REQUIRED to TypedValue.Bool(approvalRequired)),
                )
                else -> null
            }

            override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? = error("nicht erwartet")

            override fun insert(
                tx: Transaction,
                tenantId: TenantId,
                instance: ObjectInstance,
                equalityForms: Map<String, List<EqualityForm>>,
            ) = error("nicht erwartet")

            override fun update(
                tx: Transaction,
                tenantId: TenantId,
                instance: ObjectInstance,
                expectedVersion: Long,
                equalityForms: Map<String, List<EqualityForm>>,
            ) = error("nicht erwartet")

            override fun delete(
                tx: Transaction,
                tenantId: TenantId,
                typeId: String,
                objectId: UUID,
                expectedVersion: Long,
            ) = error("nicht erwartet")

            override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
                error("nicht erwartet")

            override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) =
                error("nicht erwartet")

            override fun pageByValue(
                tx: Transaction,
                tenantId: TenantId,
                typeId: String,
                attributeId: String,
                match: ValueMatch,
                values: List<ObjectValue>,
                after: UUID?,
                limit: Int,
            ) = error("nicht erwartet")

            override fun removeForms(
                tx: Transaction,
                tenantId: TenantId,
                typeId: String,
                attributeId: String,
                keyId: String,
                limit: Int,
            ) = error("nicht erwartet")

            override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
                error("nicht erwartet")

            override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht erwartet")

            override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
                error("nicht erwartet")

            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht erwartet")
        },
        relations = object : RelationStore {
            override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance) = Unit

            override fun delete(
                tx: Transaction,
                tenantId: TenantId,
                relationTypeId: String,
                relationId: UUID,
                expectedVersion: Long,
            ) = true

            override fun byTarget(
                tx: Transaction,
                tenantId: TenantId,
                relationTypeId: String,
                targetId: UUID,
                after: UUID?,
                limit: Int,
            ): List<RelationInstance> = error("nicht erwartet")

            override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
                error("nicht erwartet")

            override fun between(
                tx: Transaction,
                tenantId: TenantId,
                relationTypeId: String,
                sourceId: UUID,
                targetId: UUID,
            ) = error("nicht erwartet")

            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht erwartet")

            override fun bySource(
                tx: Transaction,
                tenantId: TenantId,
                relationTypeId: String,
                sourceId: UUID,
                after: UUID?,
                limit: Int,
            ): List<RelationInstance> = error("nicht erwartet")
        },
        records = object : RecordStore {
            override fun get(
                tx: Transaction,
                tenantId: TenantId?,
                table: String,
                key: List<RecordValue>,
                lock: LockMode,
            ): Record? = error("nicht erwartet")

            override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
                assignments += record.fields.toMutableMap()
            }

            override fun update(
                tx: Transaction,
                tenantId: TenantId?,
                table: String,
                key: List<RecordValue>,
                expected: Record,
                changes: Record,
            ): Boolean {
                val row = assignments.single { it["assignment_id"] == key.single() }
                if (expected.fields.any { (column, value) -> row[column] != value }) return false
                row += changes.fields
                return true
            }

            override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
                throw UnsupportedOperationException()

            override fun delete(
                tx: Transaction,
                tenantId: TenantId?,
                table: String,
                key: List<RecordValue>,
                expected: Record,
            ): Boolean = throw UnsupportedOperationException()

            override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long =
                throw UnsupportedOperationException()

            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
                throw UnsupportedOperationException()

            override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage =
                RecordPage(
                    assignments.filter { it["live_key"] == query.equals.single() }.map { Record(it.toMap()) },
                )
        },
        events = EventWriter { _, tenantId, event ->
            appended += tenantId to event
        },
        audit = object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                this@AssignmentGateTest.events += events
            }
        },
        desiredState = DesiredStateParticipant { _, _, _, _, _ -> },
        clock = Clock { now },
        ids = { UUID(0, ++counter) },
    )

    private fun transitions() = events.map { it.governance?.transition }

    private fun drafts() = appended.map { it.second }

    private fun payload(assignmentId: UUID, state: String) = mapOf(
        "assignmentId" to assignmentId.toString(),
        "identityId" to identity.toString(),
        "roleId" to role.toString(),
        "state" to state,
        "validFrom" to "2026-12-03T10:00:00.123Z",
    )

    @Test
    fun `Zuweisen setzt transition CREATE, validFrom ist der Zeitpunkt in der Form nach SPEC-268`() {
        val result = gate.assign.execute(tx, context, fields)

        assertEquals(CommandResult.Outcome.APPLIED, result.outcome)
        assertEquals(listOf("CREATE"), transitions())
        assertNull(events.single().governance?.endReason)
        assertEquals(result.resourceId.toString(), events.single().governance?.assignmentId)
        assertEquals("2026-12-03T10:00:00.123Z", drafts().single().payload["validFrom"])
        assertEquals("ACTIVE", drafts().single().payload["state"])
    }

    @Test
    fun `die Zuweisung haengt RoleAssignmentChanged v1 ueber EventWriter an, Umschlag und payload nach SPEC-465`() {
        val result = gate.assign.execute(tx, context, fields)

        val (appendedTenant, draft) = appended.single()
        assertEquals(tenant, appendedTenant)
        assertEquals(
            listOf<Any?>(
                UUID(0, 2), "RoleAssignmentChanged.v1", result.resourceId, 1L, now, "corr", identity.toString(),
                payload(checkNotNull(result.resourceId), "ACTIVE"), context.causes,
            ),
            listOf(
                draft.eventId, draft.type, draft.aggregateId, draft.aggregateVersion, draft.occurredAt,
                draft.correlationId, draft.key, draft.payload, draft.causes,
            ),
        )
    }

    @Test
    fun `Beenden setzt transition END mit endReason REVOKED, validFrom ist der Beginn der Zuweisung`() {
        gate.assign.execute(tx, context, fields)
        now = Instant.parse("2026-12-04T08:30:00.500Z")

        val result = gate.end.execute(tx, context, fields)

        assertEquals(CommandResult.Outcome.APPLIED, result.outcome)
        assertEquals(listOf("CREATE", "END"), transitions())
        assertEquals("REVOKED", events.last().governance?.endReason)
        val ended = drafts().last()
        assertEquals("ENDED", ended.payload["state"])
        assertEquals("2026-12-03T10:00:00.123Z", ended.payload["validFrom"], "nicht das Ende, der Beginn")
        assertEquals(drafts().first().payload["validFrom"], ended.payload["validFrom"])
        assertEquals(
            listOf<Any?>(2L, now, drafts().first().aggregateId, identity.toString(), payload(checkNotNull(result.resourceId), "ENDED")),
            listOf(ended.aggregateVersion, ended.occurredAt, ended.aggregateId, ended.key, ended.payload),
        )
    }

    @Test
    fun `eine Abweisung nennt den abgewiesenen Uebergang CREATE, ohne endReason`() {
        identityExists = false

        val rejected = assertThrows(CommandRejected::class.java) { gate.assign.execute(tx, context, fields) }

        assertEquals("IDENTITY_NOT_ASSIGNABLE", rejected.reasonCode)
        val event = checkNotNull(rejected.event) { "die Abweisung trägt kein Ereignis" }
        assertEquals("CREATE", event.governance?.transition)
        assertEquals(identity.toString(), event.governance?.identityId)
        assertNull(event.governance?.endReason)
        assertEquals(emptyList<EventDraft>(), drafts(), "eine Abweisung schreibt keine Nachricht")
    }
}
