package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.StandMember
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.RemovedRelation
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import org.junit.jupiter.api.Assertions.assertFalse
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEvaluation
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
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.iam.api.AssignmentRevision
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.api.DirectoryAssignee
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.api.IdentityKind
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

/**
 * Die Doubles der Zuweisungsschranke halten Fachstand, Auditentwürfe und Aufrufe des `EventWriter` fest.
 * [log] protokolliert Sperren, Rechteöffnung und Lesungen. `ProzessTest`, `ProzessRechtePostgresTest` und
 * `GanzerWegTest` führen die Schranke mit PostgreSQL aus.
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
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "p"))), "corr", emptyList(),
    )
    private val fields = mapOf(
        "identityId" to TypedValue.Text(identity.toString()),
        "roleId" to TypedValue.Text(role.toString()),
    )

    private var now = Instant.parse("2026-12-03T10:00:00.123456Z")
    private var identityExists = true
    private var approvalRequired: Boolean? = false
    private var approvalAttribute = AssignmentGate.APPROVAL_REQUIRED
    private var identityKinds: List<String>? = null
    private var assignee: DirectoryAssignee? = assignee()
    private val persons = mutableMapOf<UUID, UUID>()
    private var roleExists = true
    private val operation = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val stands = mutableMapOf<StandKey, CauseSet>()
    private val standStore = object : StandCauseStore {
        override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet {
            check(tenantId == tenant)
            return stands[stand] ?: operation
        }

        override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) {
            val previous = read(tx, tenantId, stand, null)
            stands[stand] = CauseSet.of(previous.origins + causes.origins, previous.actors + causes.actors,
                previous.unknown || causes.unknown)
        }

        override fun unknownSubjects(tx: Transaction, tenantId: TenantId, after: CauseSubject?, limit: Int) =
            error("keine Bestätigung im Test")
        override fun unknownStands(
            tx: Transaction, tenantId: TenantId, subject: CauseSubject, members: Set<StandMember>,
        ) = error("keine Bestätigung im Test")
        override fun lockForConfirm(tx: Transaction, tenantId: TenantId, keys: List<StandKey>) =
            error("keine Bestätigung im Test")
        override fun confirm(
            tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
            confirmedFrom: ConfirmedFrom, expected: CauseSet,
        ) = error("keine Bestätigung im Test")
        override fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>) =
            error("keine Bestätigung im Test")

        override fun recordSetup(tx: Transaction, tenantId: TenantId, typeId: String, members: Set<String>) =
            error("kein Einrichtungsfall")
        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("kein Tilgungsfall")
    }
    private val triggering = mutableSetOf<String>()
    private val log = mutableListOf<String>()
    private val relationWrites = mutableListOf<String>()
    private val reported = mutableListOf<List<UUID>>()
    private val checked = mutableListOf<Pair<RightsChange, List<ActorRecord>>>()
    private var verdict: RightsCheck = RightsCheck.Allow(setOf(0), emptyList())
    private var checkFailure: TransactionFailed? = null
    private var guarded = false
    private val assignments = mutableListOf<MutableMap<String, RecordValue?>>()
    private val events = mutableListOf<AuditEventDraft>()
    private val appended = mutableListOf<Pair<TenantId, EventDraft>>()
    private var counter = 0L

    /** Entsteht beim ersten Zugriff; [guarded] davor bindet die Rechteprüfung. */
    private val gate by lazy {
        AssignmentGate(
        objects = object : ObjectStore {
            override fun find(
                tx: Transaction,
                tenantId: TenantId,
                typeId: String,
                objectId: UUID,
                forUpdate: Boolean,
            ): ObjectInstance? = when {
                typeId == AssignmentGate.IDENTITY && identityExists ->
                    ObjectInstance(tenantId, objectId, typeId, "", 1, emptyMap()).also { log += "identity" }
                typeId == AssignmentGate.ROLE && roleExists -> ObjectInstance(
                    tenantId, objectId, typeId, "", 1,
                    listOfNotNull(
                        approvalRequired?.let { approvalAttribute to TypedValue.Bool(it) },
                        identityKinds?.let { "identityKinds" to ObjectValue.TextList(it) },
                    ).toMap(),
                )
                else -> null
            }

            override fun lockReplaySubject(tx: Transaction, tenantId: TenantId, objectId: UUID): ReplaySubject? =
                error("Bestandslesung außerhalb dieses Testaufbaus")
            override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? = error("nicht erwartet")

            override fun insert(
                tx: Transaction,
                tenantId: TenantId,
                instance: ObjectInstance,
                equalityForms: Map<String, List<EqualityForm>>,
                causes: StandCauses,
            ) = error("nicht erwartet")

            override fun update(
                tx: Transaction,
                tenantId: TenantId,
                instance: ObjectInstance,
                expectedVersion: Long,
                equalityForms: Map<String, List<EqualityForm>>,
                writtenProperties: Map<String, ObjectValue?>,
                causes: StandCauses,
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

            override fun countPendingDeletions(tx: Transaction, tenantId: TenantId) = error("nicht erwartet")

            override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
                error("nicht erwartet")

            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht erwartet")
        },
        relations = object : RelationStore {
            override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
                relationWrites += "insert ${relation.relationId}"
            }

            override fun delete(
                tx: Transaction,
                tenantId: TenantId,
                relationTypeId: String,
                relationId: UUID,
                expectedVersion: Long,
                causes: CauseSet,
            ): Boolean {
                relationWrites += "delete $relationId"
                return true
            }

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
            ): Record? {
                check(tenantId == tenant && table == AssignmentGate.TABLE && lock == LockMode.EXCLUSIVE)
                return assignments.singleOrNull { it["assignment_id"] == key.single() }?.let { Record(it.toMap()) }
            }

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

            override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
                check(tenantId == tenant && table == AssignmentGate.TABLE)
                val column = when (query.index) {
                    AssignmentGate.LIVE_INDEX -> "live_key"
                    "iam_role_assignment_role_id" -> "role_id"
                    "iam_role_assignment_identity_id" -> "identity_id"
                    else -> error("Unbekannte Lesung")
                }
                log += if (column == "live_key") "live" else "assignment-scope"
                return RecordPage(assignments.filter { it[column] == query.equals.single() }.map { Record(it.toMap()) })
            }
        },
        events = EventWriter { _, tenantId, event ->
            appended += tenantId to event
        },
        audit = object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                this@AssignmentGateTest.events += events
            }
        },
        desiredState = DesiredStateParticipant { _, _, identityIds, _, _ -> reported += identityIds },
        clock = Clock { now },
        directory = object : IdentityDirectory {
            override fun lifecycle(tx: Transaction, tenantId: TenantId, identityId: UUID) = error("nicht erwartet")

            override fun personIds(tx: Transaction, tenantId: TenantId, identityId: UUID) =
                listOf((persons[identityId] ?: identityId).toString())

            override fun members(tx: Transaction, tenantId: TenantId, personId: UUID): Set<UUID> =
                persons.filterValues { it == personId }.keys + personId

            override fun assignee(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant) =
                assignee.also { log += "assignee" }
        },
        revision = object : AssignmentRevision {
            override fun advance(tx: Transaction, tenantId: TenantId, identityIds: List<UUID>) {
                log += "revision $identityIds"
            }

            override fun lock(tx: Transaction, tenantId: TenantId, identityIds: List<UUID>) {
                log += "revision lock $identityIds"
            }
        },
        people = object : AssignmentPeople {
            override fun lock(tx: Transaction, tenantId: TenantId) {
                log += "lock"
            }

            override fun belongs(tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID) =
                actor.principalId in triggering
        },
        rights = object : RightsChangeGuard {
            override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
                log += "open"
                return object : RightsChangeHandle {}
            }

            override fun check(
                tx: Transaction,
                handle: RightsChangeHandle,
                change: RightsChange,
                actors: List<ActorRecord>,
            ): RightsCheck {
                checked += change to actors
                checkFailure?.let { throw it }
                return verdict
            }
        }.takeIf { guarded },
        ids = { UUID(0, ++counter) },
        standCauses = standStore,
    )
    }

    private fun assignee(
        kind: IdentityKind = IdentityKind.PERSON,
        state: DirectoryState = DirectoryState.ACTIVE,
        reason: DirectoryReason? = null,
        everActive: Boolean = true,
        responsible: Boolean = false,
    ) = DirectoryAssignee(kind, DirectoryLifecycle(state, reason), everActive, responsible)

    private fun rejection(command: ProcessCommandContext = context): String =
        assertThrows(CommandRejected::class.java) { gate.assign.execute(tx, command, fields) }.reasonCode

    private fun by(vararg actors: ActorRecord) = context.copy(causes = CauseSet.of(setOf(CauseOrigin.COMMAND), actors.toSet()))

    /**
     * @spec SPEC-388 Nr. 1 a) Beenden übernimmt die Stände auch bei unbekannter Abweisung
     * @spec SPEC-401 Nr. 3 a), e) Ergebnisse des Wegs bei Zuweisung und Entzug
     * @spec SPEC-123 Ausgewertete Regeln a) bis c) auch beim abgewiesenen Befehl
     */
    @Test
    fun `Zuweisung und Entzug nennen auch bei Abweisung beide Regelschritte`() {
        guarded = true
        val evaluations = listOf(
            AuditEvaluation("pkg", "1.0.0", UUID(0, 98), listOf("pruefen")),
            AuditEvaluation("pkg", "1.0.0", UUID(0, 99), emptyList()),
        )
        val step = context.copy(decisionId = UUID(0, 99), evaluations = evaluations)
        val model = AuditEvaluation("access", "4", matchedRuleIds = emptyList())
        verdict = RightsCheck.Allow(setOf(0), listOf(model))
        fun check(event: AuditEventDraft?, outcome: String, expected: List<AuditEvaluation> = evaluations) {
            assertEquals(outcome, event?.outcome)
            assertEquals(step.decisionId, event?.decisionId)
            assertEquals(expected, event?.evaluations)
        }
        identityExists = false
        check(assertThrows(CommandRejected::class.java) { gate.assign.execute(tx, step, fields) }.event, "REJECTED")
        identityExists = true
        gate.assign.execute(tx, step, fields)
        check(events.single(), "EXECUTED")
        val allowed = verdict
        val ending = step.copy(stepId = "end", commandId = "end")
        val combined = listOf(model) + evaluations
        for ((code, expected) in listOf(
            ErrorCode.OWN_ADVANTAGE_REJECTED to ErrorCode.OWN_ADVANTAGE_REJECTED,
            ErrorCode.ACCESS_DENIED to ErrorCode.POLICY_UNAVAILABLE,
        )) {
            verdict = RightsCheck.Reject(code, listOf(model))
            val denied = assertThrows(CommandRejected::class.java) { gate.end.execute(tx, ending, fields) }
            assertEquals(expected.name, denied.reasonCode)
            assertEquals(expected.name, denied.event?.reasonCode)
            check(denied.event, "REJECTED", combined)
        }
        verdict = allowed
        gate.end.execute(tx, ending, fields)
        check(events.last(), "EXECUTED", combined)
        assertEquals(listOf("CREATE", "END"), transitions())
    }

    /** @spec SPEC-123 Ausgewertete Regeln a) ohne angewandtes Modell kein Eintrag beim Beenden */
    @Test
    fun `eine leere Antwort des Waechters erzeugt keinen Modellstand`() {
        guarded = true
        verdict = RightsCheck.Allow(emptySet(), emptyList())
        gate.assign.execute(tx, context, fields)
        gate.end.execute(tx, context, fields)
        assertEquals(listOf("CREATE", "END"), transitions())
        assertEquals(null, events.last().evaluations)
    }

    /**
     * Die Abweisung mit einem Code außerhalb des Vertrags und ohne gemeldete Auswertung endet in der Vorbereitung und
     * in der Anwendung mit `POLICY_UNAVAILABLE`; ihr Ereignis nennt kein Modell, und die Zuweisung bleibt.
     *
     * @spec SPEC-388 Nr. 1 a) unbekannter Code ohne gemeldete Stände beim Beenden
     * @spec SPEC-123 Ausgewertete Regeln a) und c) ohne gemeldeten Stand kein Eintrag bei der Abweisung
     */
    @Test
    fun `eine unbekannte Abweisung ohne Auswertung beendet keine Zuweisung und nennt kein Modell`() {
        guarded = true
        gate.assign.execute(tx, context, fields)
        verdict = RightsCheck.Reject(ErrorCode.ACCESS_DENIED, emptyList())
        val before = assignments.map { it.toMap() }
        val relations = relationWrites.toList()
        val calls = listOf<() -> Any?>({ gate.end.prepare(tx, context, fields, emptyList()) },
            { gate.end.execute(tx, context, fields) })
        for (call in calls) {
            val denied = assertThrows(CommandRejected::class.java) { call() }
            assertEquals(listOf("POLICY_UNAVAILABLE", "POLICY_UNAVAILABLE", null),
                listOf(denied.reasonCode, denied.message, denied.cause))
            val event = checkNotNull(denied.event)
            assertEquals(listOf("END", "REJECTED", "POLICY_UNAVAILABLE", null),
                listOf(event.governance?.transition, event.outcome, event.reasonCode, event.evaluations))
        }
        assertEquals(before, assignments.map { it.toMap() })
        assertEquals(relations, relationWrites)
        assertEquals(1, drafts().size)
        assertEquals(listOf("CREATE"), transitions())
    }

    /**
     * Scheitert die Lesung des Wächters an der Datenhaltung, enden Vorbereiten und Ausführen des Entzugs mit derselben
     * Ausnahme; die Zuweisung bleibt für den nächsten Lauf des Schritts.
     *
     * @spec SPEC-401 Nr. 3 e) `TransactionFailed` beim Beenden geht unverändert weiter
     * @spec SPEC-388 Nr. 1 a) `TransactionFailed` der Prüfung auf Vorteile beim Beenden
     */
    @Test
    fun `ein Lesefehler des Waechters verlaesst das Beenden unveraendert und laesst die Zuweisung stehen`() {
        guarded = true
        gate.assign.execute(tx, context, fields)
        fun written() = listOf(assignments.map { it.toMap() }, relationWrites.toList(), events.toList(),
            appended.toList(), reported.toList(), stands.toMap())
        val before = written()
        for (kind in listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.UNAVAILABLE)) {
            val expected = TransactionFailed(kind)
            checkFailure = expected
            for (call in listOf<() -> Any?>({ gate.end.prepare(tx, context, fields, emptyList()) },
                { gate.end.execute(tx, context, fields) })) {
                assertSame(expected, assertThrows(TransactionFailed::class.java) { call() })
            }
            assertEquals(before, written(), "$kind")
        }
        assertEquals(4, checked.size)
        checkFailure = null
        assertEquals(CommandResult.Outcome.APPLIED, gate.end.execute(tx, context, fields).outcome)
    }

    private fun transitions() = events.map { it.governance?.transition }

    private fun drafts() = appended.map { it.second }

    private fun payload(assignmentId: UUID, state: String) = mapOf(
        "assignmentId" to assignmentId.toString(),
        "identityId" to identity.toString(),
        "roleId" to role.toString(),
        "state" to state,
        "validFrom" to "2026-12-03T10:00:00.123Z",
    )

    /** @spec SPEC-309 Nr. 3 k) Reguläre und wirkungsgleiche Zuweisungen vereinigen gelesene Zuweisungslagen. */
    @Test
    fun `regulaere Zuweisung und gleichwertige Wiederholung halten die Urheber gelesener Staende`() {
        val service = UUID(0, 9)
        persons[service] = identity
        val prior = ActorRecord("test", "previous")
        val additional = ActorRecord("test", "additional")
        val source = StandKey.Assignments(service, role)
        val target = StandKey.Assignments(identity, role)
        stands[source] = CauseSet.of(setOf(CauseOrigin.APPROVAL), setOf(prior))
        val result = gate.assign.execute(tx, context, fields)
        assertEquals(CommandResult.Outcome.APPLIED, result.outcome)
        val first = CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL, CauseOrigin.OPERATION),
            context.causes.actors + prior)
        assertEquals(first, stands[target])
        assertEquals(first, drafts().single().causes)
        val same = gate.assign.prepare(tx, by(additional), fields, emptyList())
        assertEquals(CommandResult.Outcome.NO_EFFECT, same.outcome)
        assertEquals(first, stands[target])
        assertEquals(CommandResult.Outcome.NO_EFFECT, gate.assign.apply(tx, same).outcome)
        assertEquals(CauseSet.of(first.origins, first.actors + additional), stands[target])
        assertEquals(1, assignments.size)
        assertEquals(1, drafts().size)
    }

    /** @spec SPEC-401 Nr. 2 und SPEC-402 Nr. 7 f) Ein gültiger wirkungsloser Entzug schreibt seinen Stand. */
    @Test
    fun `wirkungsloser Entzug vereinigt die Urheber und braucht beide Vertragsentitaeten`() {
        val target = StandKey.Assignments(identity, role)
        val prepared = gate.end.prepare(tx, context, fields, emptyList())
        assertEquals(CommandResult.Outcome.NO_EFFECT, prepared.outcome)
        assertFalse(target in stands)
        assertEquals(CommandResult.Outcome.NO_EFFECT, gate.end.apply(tx, prepared).outcome)
        val expected = CauseSet.of(context.causes.origins + CauseOrigin.OPERATION, context.causes.actors)
        assertEquals(expected, stands[target])
        roleExists = false
        val failure = assertThrows(CommandRejected::class.java) { gate.end.execute(tx, context, fields) }
        assertEquals("OBJECT_NOT_FOUND", failure.reasonCode)
        assertNull(failure.event)
        assertEquals(expected, stands[target])
        assertTrue(assignments.isEmpty() && events.isEmpty() && drafts().isEmpty())
    }

    /**
     * Trägt allein ein geprüfter Stand `unknown`, wirkt `END_ASSIGNMENT`, und die Prüfung der Rechteänderung erhält
     * die Angabe: bei `$id` der Identität und der Rolle und bei der Zuweisungslage der Identität sowie einer weiteren
     * derselben Person. Ohne einen solchen Stand ist sie falsch.
     *
     * @spec SPEC-388 Nr. 1 b) Herkunft von unknown
     * @spec SPEC-402 Nr. 7 f) Stände der Zuweisungsbefehle
     */
    @Test
    fun `ein gepruefter Stand mit unknown erreicht beim Beenden die Pruefung der Rechteaenderung`() {
        guarded = true
        val service = UUID(0, 9)
        persons[service] = identity
        fun end(stand: StandKey?): Boolean {
            assignments.clear()
            stands.clear()
            gate.assign.execute(tx, context, fields)
            stand?.let { stands[it] = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true) }
            checked.clear()
            assertEquals(CommandResult.Outcome.APPLIED, gate.end.execute(tx, context, fields).outcome, "$stand")
            return checked.single().first.unknown
        }

        assertEquals(false, end(null))
        for (stand in listOf(
            StandKey.Position(AssignmentGate.IDENTITY, identity), StandKey.Position(AssignmentGate.ROLE, role),
            StandKey.Assignments(identity, role), StandKey.Assignments(service, role),
        )) assertEquals(true, end(stand), "$stand")
    }

    /**
     * Die sofortige Zuweisung wirkt und schreibt `ACTIVE` mit dem formatierten `validFrom` in die Nutzlast.
     * Das Audit nennt die Kennung der Zuweisung mit Übergang `CREATE` und ohne Endgrund.
     *
     * @spec SPEC-309 Nr. 2 Zustand ACTIVE im Ereignis der sofort wirksamen Zuweisung
     * @spec SPEC-314 Nr. 4 b) Auditübergang CREATE
     * @spec SPEC-465 Nr. 4 Nutzlast der Anlage
     */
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

    /**
     * Der `EventWriter` erhält den Mandanten und den Entwurf `RoleAssignmentChanged.v1` mit Version, Urhebern,
     * Schlüssel und Nutzlast.
     *
     * @spec SPEC-465 Nr. 1 und 4 Felder des Ereignisentwurfs und typgebundene Nutzlast
     */
    @Test
    fun `die Zuweisung haengt RoleAssignmentChanged v1 ueber EventWriter an, Umschlag und payload nach SPEC-465`() {
        val result = gate.assign.execute(tx, context, fields)

        val (appendedTenant, draft) = appended.single()
        assertEquals(tenant, appendedTenant)
        assertEquals(
            listOf<Any?>(
                UUID(0, 2), "RoleAssignmentChanged.v1", result.resourceId, 1L, now, "corr", identity.toString(),
                payload(checkNotNull(result.resourceId), "ACTIVE"),
                CauseSet.of(context.causes.origins + CauseOrigin.OPERATION, context.causes.actors),
            ),
            listOf(
                draft.eventId, draft.type, draft.aggregateId, draft.aggregateVersion, draft.occurredAt,
                draft.correlationId, draft.key, draft.payload, draft.causes,
            ),
        )
    }

    /**
     * Der Entzugsaufruf gibt einen Auditentwurf mit `REVOKED` und Übergang `END` aus. Der Ereignisentwurf nennt
     * die neue Version, den Zeitpunkt des Endes und in `validFrom` den ursprünglichen Beginn der Zuweisung.
     *
     * @spec SPEC-314 Nr. 4 b) Auditübergang END mit REVOKED
     * @spec SPEC-465 Nr. 4 Schlüssel und Nutzlast des Endereignisses
     */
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

    /** @spec SPEC-125 g) (2), (7) und (9) Der archivierte Entzug beendet die tatsächlich bestehende Zuweisung. */
    @Test
    fun `Archivierter Rollenentzug bindet genau eine fachliche Relationswirkung und den ursprünglichen Beginn`() {
        val assigned = gate.assign.execute(tx, context, fields)
        val causes = CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true)
        val correlation = "archive-correlation"
        gate.lockReplayAssignments(tx, tenant, listOf(MutationObjectReference(AssignmentGate.ROLE, role)))
        val effects = gate.replayAssignments(tx, tenant, AssignmentGate.ROLE, role, causes, correlation)

        assertEquals(listOf(RemovedRelation(RelationRef(AssignmentGate.ROLE_ASSIGNMENT, role, identity), true)), effects.relations)
        val audit = effects.auditEvents.single()
        assertEquals(Actor("system", "bootstrap"), audit.actor)
        assertEquals("ROLE_ASSIGNMENT_CHANGE", audit.action)
        assertEquals("REVOKED", audit.governance?.endReason)
        assertEquals(correlation, audit.correlationId)
        assertEquals(assigned.resourceId, drafts().last().aggregateId)
        assertEquals(correlation, drafts().last().correlationId)
        assertEquals(causes, drafts().last().causes)
        assertEquals("ENDED", drafts().last().payload["state"])
        assertEquals(TypedValue.Text("ENDED"), assignments.single()["state"])
        assertEquals(TypedValue.Text("REVOKED"), assignments.single()["end_reason"])
        assertEquals(true, stands.getValue(StandKey.Assignments(identity, role)).unknown)
        assertEquals(2, drafts().size)
        assertEquals(1, relationWrites.size, "Object-Komponente verarbeitet die einzelne Relationswirkung")
        assertEquals(emptyList<AuditEventDraft>(), gate.replayAssignments(tx, tenant, AssignmentGate.ROLE, role,
            causes, correlation).auditEvents)
        assertEquals(2, drafts().size)
    }

    /** @spec SPEC-125 g) (2) und (9) Eine vorgemerkte Zuweisung der gelöschten Identität endet ohne Relationswirkung. */
    @Test
    fun `Archivierte Löschung beendet vorgemerkte Zuweisungen mit LIFECYCLE ohne Relationswirkung`() {
        assignee = assignee(state = DirectoryState.PLANNED, everActive = false)
        gate.assign.execute(tx, context, fields)
        val causes = CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true)
        val effects = gate.replayAssignments(tx, tenant, AssignmentGate.IDENTITY, identity, causes, "archive-correlation")
        assertEquals(emptyList<RemovedRelation>(), effects.relations)
        assertEquals("LIFECYCLE", effects.auditEvents.single().governance?.endReason)
        assertEquals(TypedValue.Text("ENDED"), assignments.single()["state"])
        assertEquals(TypedValue.Text("LIFECYCLE"), assignments.single()["end_reason"])
        assertEquals(emptyList<String>(), relationWrites)
        assertEquals(causes, drafts().last().causes)
    }

    /**
     * Das Abweisungsereignis nennt den versuchten Übergang `CREATE` und die Identität. Der `EventWriter` erhält
     * keinen Entwurf.
     *
     * @spec SPEC-314 Nr. 4 b) Abgewiesener Übergang im Audit
     */
    @Test
    fun `eine Abweisung nennt den abgewiesenen Uebergang CREATE, ohne endReason`() {
        identityExists = false

        val rejected = assertThrows(CommandRejected::class.java) { gate.assign.execute(tx, context, fields) }

        assertEquals("IDENTITY_NOT_ASSIGNABLE", rejected.reasonCode, "Lebenszyklus ohne Objekt")
        val event = checkNotNull(rejected.event) { "die Abweisung trägt kein Ereignis" }
        assertEquals("CREATE", event.governance?.transition)
        assertEquals(identity.toString(), event.governance?.identityId)
        assertNull(event.governance?.endReason)
        assertEquals(emptyList<EventDraft>(), drafts(), "eine Abweisung schreibt keine Nachricht")
    }

    /**
     * Eine fehlende Identität ergibt `OBJECT_NOT_FOUND`. Die vorhandene Objektzeile ohne Lebenszyklus im Aufbau
     * ergibt `IDENTITY_NOT_ASSIGNABLE`.
     *
     * @spec SPEC-309 Nr. 3 b) OBJECT_NOT_FOUND bei unbekannter Identität
     */
    @Test
    fun `eine Identitaet ohne Lebenszyklus und ohne Objekt fuehrt der Mandant nicht`() {
        identityExists = false
        assignee = null

        assertEquals("OBJECT_NOT_FOUND", rejection())
        identityExists = true
        assertEquals("IDENTITY_NOT_ASSIGNABLE", rejection(), "Objekt ohne Lebenszyklus")
    }

    /**
     * Ausgetretene und gelöschte Identitäten sowie Dienstidentitäten ohne wirksame Verantwortliche weist die
     * Schranke mit `IDENTITY_NOT_ASSIGNABLE` ab.
     *
     * @spec SPEC-309 Nr. 3 b) Zuweisbarkeit einer Identität
     */
    @Test
    fun `ausgetretene, geloeschte und unverantwortete Identitaeten sind nicht zuweisbar`() {
        for (state in listOf(
            assignee(state = DirectoryState.DISABLED, reason = DirectoryReason.LEFT),
            assignee(state = DirectoryState.DELETED, reason = DirectoryReason.LEFT),
            assignee(kind = IdentityKind.SERVICE, responsible = false),
        )) {
            assignee = state
            identityKinds = listOf("PERSON", "SERVICE")
            assertEquals("IDENTITY_NOT_ASSIGNABLE", rejection(), "$state")
        }
        assertEquals(emptyList<Map<String, RecordValue?>>(), assignments)
    }

    /**
     * Bei `SECURITY_HOLD` ist die Zuweisung aktiv. Bei einer noch nie aktiven geplanten Identität ist sie
     * `SCHEDULED` und es entsteht keine Relation. Die Nutzlast nennt den jeweiligen Zustand.
     *
     * @spec SPEC-309 Nr. 2 und Nr. 3 b) Zustand und Zuweisbarkeit
     * @spec SPEC-465 Nr. 4 Zustand in der Nutzlast des Zuweisungsereignisses
     */
    @Test
    fun `DISABLED aus anderem Grund ist zuweisbar, PLANNED ohne everActive wird SCHEDULED ohne Relation`() {
        assignee = assignee(state = DirectoryState.DISABLED, reason = DirectoryReason.SECURITY_HOLD)
        val held = gate.assign.execute(tx, context, fields)
        assertEquals(CommandResult.Outcome.APPLIED, held.outcome)
        assertEquals(listOf("insert ${held.resourceId}"), relationWrites)
        assertEquals("ACTIVE", drafts().single().payload["state"])

        assignments.clear()
        assignee = assignee(state = DirectoryState.PLANNED, everActive = false)
        val planned = gate.assign.execute(tx, context, fields)

        assertEquals(CommandResult.Outcome.APPLIED, planned.outcome)
        assertEquals(TypedValue.Text("SCHEDULED"), assignments.single()["state"])
        assertEquals(listOf("insert ${held.resourceId}"), relationWrites, "keine Relation bei SCHEDULED")
        assertEquals("SCHEDULED", drafts().last().payload["state"])
    }

    /**
     * Eine unzulässige Identitätsart führt zuerst zur Abweisung. Ist die Art erlaubt, greift die Genehmigungspflicht.
     *
     * @spec SPEC-309 Nr. 3 c) und d) Reihenfolge von Art und Genehmigungspflicht
     */
    @Test
    fun `die Art der Identitaet steht in identityKinds, geprueft vor der Genehmigungspflicht`() {
        approvalRequired = true
        identityKinds = listOf("SERVICE")
        assertEquals("IDENTITY_KIND_NOT_ALLOWED", rejection())

        identityKinds = listOf("PERSON")
        assertEquals("ROLE_APPROVAL_REQUIRED", rejection())

        approvalRequired = false
        assignee = assignee(kind = IdentityKind.SERVICE, responsible = true)
        assertEquals("IDENTITY_KIND_NOT_ALLOWED", rejection())
        identityKinds = listOf("SERVICE")
        assertEquals(CommandResult.Outcome.APPLIED, gate.assign.execute(tx, context, fields).outcome)
    }

    /**
     * Fehlen die Angaben zur zulässigen Art und zur Genehmigung, behandelt die Schranke die Rolle als
     * genehmigungspflichtig und allein für `PERSON` zulässig.
     *
     * @spec SPEC-309 Nr. 3 d) Ablehnung bei gesetztem Genehmigungskennzeichen
     */
    @Test
    fun `ohne identityKinds gilt PERSON, ohne approvalRequired die Genehmigungspflicht, auch unter dem Attributnamen`() {
        assignee = assignee(kind = IdentityKind.SERVICE, responsible = true)
        assertEquals("IDENTITY_KIND_NOT_ALLOWED", rejection())

        assignee = assignee()
        approvalRequired = null
        assertEquals("ROLE_APPROVAL_REQUIRED", rejection())

        approvalAttribute = "approvalRequired"
        approvalRequired = true
        assertEquals("ROLE_APPROVAL_REQUIRED", rejection())
        approvalRequired = false
        assertEquals(CommandResult.Outcome.APPLIED, gate.assign.execute(tx, context, fields).outcome)
    }

    /**
     * Die Schranke weist den auslösenden Urheber auch bei einer vorhandenen Zuweisung ab. Ist die Person
     * unbeteiligt, bleibt der frische Prozessbefehl bei vorhandener Zuweisung ohne Wirkung.
     *
     * @spec SPEC-309 Nr. 3 e) und h) Vorteileprüfung bei erster und bestehender Zuweisung
     */
    @Test
    fun `die Identitaet der Person eines ausloesenden Urhebers erhaelt keine Rolle, auch bei bestehender Zuweisung`() {
        triggering += "p"
        assertEquals("OWN_ADVANTAGE_REJECTED", rejection())
        assertEquals(emptyList<Map<String, RecordValue?>>(), assignments)
        assertEquals(emptyList<EventDraft>(), drafts())

        triggering.clear()
        gate.assign.execute(tx, context, fields)
        triggering += "p"
        assertEquals("OWN_ADVANTAGE_REJECTED", rejection(), "h) vor der Rückgabe ohne Wirkung")
        triggering.clear()
        assertEquals(CommandResult.Outcome.NO_EFFECT, gate.assign.execute(tx, context, fields).outcome)
    }

    /**
     * Enthält der Aufbau nur Aktivierungs- und Zieländerungseinträge, erfolgt die Zuweisung. Ein Eintrag mit
     * `OWN_ASSIGNMENT` oder ein zusätzlicher auslösender Eintrag löst hier die Abweisung aus.
     *
     * @spec SPEC-309 Nr. 3 h) Abweisung auslösender Personen
     */
    @Test
    fun `onlyBy ACTIVATION und TARGET_CHANGE sind nicht ausloesend, OWN_ASSIGNMENT und ein weiterer Eintrag schon`() {
        triggering += "p"
        val activation = ActorRecord("test", "p", onlyBy = OnlyBy.Activation("pkg"))
        val target = ActorRecord("test", "p", onlyBy = OnlyBy.TargetChange("c"))
        assertEquals(CommandResult.Outcome.APPLIED, gate.assign.execute(tx, by(activation, target), fields).outcome)

        assignments.clear()
        assertEquals("OWN_ADVANTAGE_REJECTED", rejection(by(ActorRecord("test", "p", onlyBy = OnlyBy.OwnAssignment("r")))))
        assertEquals("OWN_ADVANTAGE_REJECTED", rejection(by(activation, ActorRecord("test", "p", checked = true))))
    }

    /**
     * Die Vorbereitung nimmt die Sperren von `execute` in dessen Reihenfolge vor den Prüfungen: Zähler der Zuordnungen,
     * dann `lock` auf die `assignmentRevision` von Dienstidentität und Person, dann die Lesungen. Sie schreibt nichts,
     * auch keine `assignmentRevision`; erst `apply` erhöht sie für dieselben Identitäten und schreibt die Zuweisung.
     *
     * @spec SPEC-401 Nr. 3 b)
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Vorbereiten schreibt nichts, Anwenden erhoeht assignmentRevision und weist zu`() {
        val person = UUID.fromString("00000000-0000-0000-0000-0000000000c1")
        persons[identity] = person
        assignee = assignee(kind = IdentityKind.SERVICE, responsible = true)
        identityKinds = listOf("SERVICE")
        val prepared = gate.assign.prepare(tx, context, fields, emptyList())

        assertEquals(CommandResult.Outcome.APPLIED, prepared.outcome)
        assertEquals(emptyList<Map<String, RecordValue?>>(), assignments)
        assertEquals(emptyList<EventDraft>(), drafts())
        val locked = listOf("lock", "revision lock ${listOf(identity, person)}", "assignee", "identity", "live", "live")
        assertEquals(locked, log)

        assertEquals(CommandResult.Outcome.APPLIED, gate.assign.apply(tx, prepared).outcome)
        assertEquals(locked + "revision ${listOf(identity, person)}", log)
        assertEquals(1, assignments.size)
    }

    /**
     * Eine Vorbereitung mit auslösendem Urheber der Identität weist mit `OWN_ADVANTAGE_REJECTED` ab und schreibt weder
     * Zuweisung noch `assignmentRevision`; eine bestehende Zuweisung ergibt ein vorbereitetes `NO_EFFECT`, das `apply`
     * mit der Standvereinigung, ohne weitere Zuweisung und ohne Erhöhung der `assignmentRevision`, liefert.
     *
     * @spec SPEC-401 Nr. 4 d)
     */
    @Test
    fun `abgewiesene Vorbereitung schreibt nichts, vorbereitetes NO_EFFECT bleibt ohne Wirkung`() {
        triggering += "p"
        val rejected = assertThrows(CommandRejected::class.java) {
            gate.assign.prepare(tx, context, fields, emptyList())
        }
        assertEquals("OWN_ADVANTAGE_REJECTED", rejected.reasonCode)
        assertTrue(log.none { it.startsWith("revision [") })
        assertEquals(emptyList<Map<String, RecordValue?>>(), assignments)

        triggering.clear()
        gate.assign.execute(tx, context, fields)
        log.clear()
        val existing = gate.assign.prepare(tx, context, fields, emptyList())
        assertEquals(CommandResult.Outcome.NO_EFFECT, existing.outcome)
        assertEquals(CommandResult.Outcome.NO_EFFECT, gate.assign.apply(tx, existing).outcome)
        assertTrue(log.none { it.startsWith("revision [") })
        assertEquals(1, assignments.size)
    }

    @Test
    fun `ein CauseSet mit unknown ist CAUSES_MISSING vor jeder Sperre`() {
        val unknown = context.copy(causes = CauseSet.of(setOf(CauseOrigin.COMMAND), emptySet(), unknown = true))

        assertEquals("CAUSES_MISSING", rejection(unknown))
        assertEquals(emptyList<String>(), log)
    }

    /**
     * Die Schranke sperrt die Zuordnungen und ruft vor den Lesungen die Revisionserhöhung für Dienstidentität
     * und Person auf.
     *
     * @spec SPEC-309 Nr. 3 a) Aufruf der Revisionserhöhung für Identität und Person vor den Lesungen
     */
    @Test
    fun `Zuweisen sperrt die Zuordnungen, erhoeht assignmentRevision von Identitaet und Person, dann liest es`() {
        val person = UUID.fromString("00000000-0000-0000-0000-0000000000c1")
        persons[identity] = person
        assignee = assignee(kind = IdentityKind.SERVICE, responsible = true)
        identityKinds = listOf("SERVICE")

        gate.assign.execute(tx, context, fields)

        assertEquals(listOf("lock", "revision ${listOf(identity, person)}", "assignee", "identity", "live", "live"), log)
        assertEquals(listOf(listOf(identity)), reported)
    }

    /**
     * Das Protokoll erfasst die Rechteöffnung, die Revisionserhöhung und danach das Lesen. Der Guard erhält
     * das Endedelta mit dem Verarbeitungskontext und den Urhebern des Aufrufs.
     *
     * @spec SPEC-309 Nr. 3 a) und Nr. 5 Revision vor Lesen und Rechteprüfung beim Entzug
     */
    @Test
    fun `Beenden mit Rechtepruefung oeffnet sie vor assignmentRevision und prueft das Ende im Kontext PROCESSING`() {
        guarded = true
        gate.assign.execute(tx, context, fields)
        log.clear()

        val result = gate.end.execute(tx, context, fields)

        assertEquals(CommandResult.Outcome.APPLIED, result.outcome)
        assertEquals(listOf("open", "revision ${listOf(identity)}", "identity", "live"), log)
        val (change, actors) = checked.single()
        assertEquals(RightsCheckContext.PROCESSING, change.context)
        assertEquals(context.causes.actors.toList(), actors)
        val planned = change.assignments.single()
        assertEquals(result.resourceId.toString(), planned.assignmentId)
        assertEquals(listOf(false, true), listOf(planned.before?.ended, planned.after?.ended))
        assertEquals(identity, planned.after?.identityId)
        assertTrue(change.planned.objects.isEmpty() && change.planned.relations.isEmpty() && change.roles.isEmpty())
    }

    /**
     * Beim Beenden prüft der Guard die auslösenden Einträge des Aufbaus. Das Orakel liest seine Argumente und
     * unterscheidet `ACTIVATION`, `TARGET_CHANGE`, `OWN_ASSIGNMENT` und den Eintrag ohne `onlyBy`.
     *
     * @spec SPEC-309 Nr. 5 Beenden durch den Prozess über die Rechteprüfung
     */
    @Test
    fun `Beenden reicht der Rechtepruefung allein die ausloesenden Eintraege, ohne ACTIVATION und TARGET_CHANGE`() {
        guarded = true
        gate.assign.execute(tx, context, fields)
        val activation = ActorRecord("test", "a", onlyBy = OnlyBy.Activation("pkg"))
        val target = ActorRecord("test", "t", onlyBy = OnlyBy.TargetChange("c"))
        val plain = ActorRecord("test", "p")
        val own = ActorRecord("test", "o", onlyBy = OnlyBy.OwnAssignment("r"))

        gate.end.execute(tx, by(activation, target), fields)
        assertEquals(listOf(plain), checked.single().second)

        checked.clear()
        gate.assign.execute(tx, context, fields)
        gate.end.execute(tx, by(activation, plain, target, own), fields)
        assertEquals(setOf(plain, own), checked.single().second.toSet(), "ohne onlyBy und OWN_ASSIGNMENT bleiben")
    }

    /**
     * Die Vorbereitung von `END_ASSIGNMENT` öffnet die Prüfung, sperrt die `assignmentRevision` mit `lock`, liest die
     * Zuweisung gesperrt und prüft das Beenden, ohne `assignmentRevision`, Zuweisung, Relation oder Ereignis zu
     * schreiben; erst `apply` erhöht die `assignmentRevision` und beendet. Eine abgewiesene Vorbereitung schreibt
     * nichts, ohne Zuweisung des Pakets ist die Vorbereitung ein `NO_EFFECT`. `apply` vereinigt den Stand ohne
     * Fachänderung und ohne Erhöhung der `assignmentRevision`.
     *
     * @spec SPEC-401 Nr. 3 b)
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Vorbereiten des Beendens schreibt nichts, Anwenden erhoeht assignmentRevision und beendet`() {
        guarded = true
        gate.assign.execute(tx, context, fields)
        val before = assignments.map { it.toMap() }
        val writes = relationWrites.toList()
        val eventCount = drafts().size
        log.clear()

        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        val rejected = assertThrows(CommandRejected::class.java) { gate.end.prepare(tx, context, fields, emptyList()) }
        assertEquals("OWN_ADVANTAGE_REJECTED", rejected.reasonCode)
        assertEquals(listOf("open", "revision lock ${listOf(identity)}", "identity", "live"), log)

        verdict = RightsCheck.Allow(setOf(0), emptyList())
        log.clear()
        val prepared = gate.end.prepare(tx, context, fields, emptyList())
        assertEquals(CommandResult.Outcome.APPLIED, prepared.outcome)
        assertEquals(listOf("open", "revision lock ${listOf(identity)}", "identity", "live"), log)
        assertEquals(before, assignments.map { it.toMap() })
        assertEquals(writes, relationWrites)
        assertEquals(eventCount, drafts().size)

        assertEquals(CommandResult.Outcome.APPLIED, gate.end.apply(tx, prepared).outcome)
        val ended = listOf("open", "revision lock ${listOf(identity)}", "identity", "live")
        assertEquals(ended + "revision ${listOf(identity)}", log)
        assertEquals(listOf("CREATE", "END"), transitions())

        log.clear()
        val none = gate.end.prepare(tx, context, fields, emptyList())
        assertEquals(CommandResult.Outcome.NO_EFFECT, none.outcome)
        assertEquals(CommandResult.Outcome.NO_EFFECT, gate.end.apply(tx, none).outcome)
        assertTrue(log.none { it.startsWith("revision [") })
        assertEquals(listOf("CREATE", "END"), transitions())
    }

    /**
     * Bei Vorteilsabweisung bleibt die Zuweisung bestehen. Der Schrankenaufruf trägt das Ereignis des
     * abgewiesenen Übergangs `END` mit der bisherigen Kennung und schreibt nichts weiter.
     *
     * @spec SPEC-309 Nr. 5 Vorteileabweisung des Entzugs
     * @spec SPEC-314 Nr. 4 b) Abgewiesener Übergang END
     */
    @Test
    fun `ein abgewiesenes Beenden schreibt nichts als das Ereignis der Abweisung`() {
        guarded = true
        val created = checkNotNull(gate.assign.execute(tx, context, fields).resourceId)
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        val before = assignments.map { it.toMap() }

        val rejected = assertThrows(CommandRejected::class.java) { gate.end.execute(tx, context, fields) }

        assertEquals("OWN_ADVANTAGE_REJECTED", rejected.reasonCode)
        val event = checkNotNull(rejected.event)
        assertEquals(listOf("END", "REJECTED", created.toString()), listOf(event.governance?.transition, event.outcome, event.governance?.assignmentId))
        assertEquals("ROLE_ASSIGNMENT", event.objectRef.kind)
        assertEquals(before, assignments.map { it.toMap() })
        assertEquals(listOf("insert $created"), relationWrites)
        assertEquals(1, drafts().size)
        assertEquals(1, reported.size)
        assertEquals(listOf("CREATE"), transitions())
    }

    /**
     * Der Aufruf zum Beenden einer geplanten Zuweisung liefert `APPLIED`. Das Protokoll beginnt mit der Sperre
     * der Zuordnungen und die Folge der Relationsschreibungen bleibt leer.
     *
     * @spec SPEC-309 Nr. 5 Annahme eines Entzugsaufrufs für eine SCHEDULED-Zuweisung
     */
    @Test
    fun `Beenden ohne Rechtepruefung sperrt die Zuordnungen, eine SCHEDULED-Zuweisung hat keine Relation`() {
        assignee = assignee(state = DirectoryState.PLANNED, everActive = false)
        gate.assign.execute(tx, context, fields)
        log.clear()

        assertEquals(CommandResult.Outcome.APPLIED, gate.end.execute(tx, context, fields).outcome)
        assertEquals("lock", log.first())
        assertEquals(emptyList<String>(), relationWrites)
    }
}
