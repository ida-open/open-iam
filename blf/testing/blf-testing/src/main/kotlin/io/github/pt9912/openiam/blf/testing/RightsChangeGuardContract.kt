package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AssignmentState
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedAssignmentChange
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRecordChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PlannedRoleChange
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.RecordLinks
import io.github.pt9912.openiam.blf.api.RecordState
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RoleState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.util.UUID

/** Mittel zur Herstellung der Daten für den Rechtevergleich. */
interface RightsModels {
    /** Der vom Aufbau aktivierte Modellstand, ohne aktives Modell null. */
    fun activeStand(tenantId: TenantId): AuditEvaluation?

    /** Legt ein Objekt des Typs contract-object ohne Attribute mit Version 1 und Snapshot contract-schema an. */
    fun addObject(tenantId: TenantId, objectId: UUID)

    /** Legt die aktive Identität als eigene Person an und ordnet ihr den Principal von [actor] zu. */
    fun addActor(tenantId: TenantId, actor: ActorRecord)

    /** Aktiviert eine Erlaubnis für object.read am Typ [OBJECT_TYPE] mit einem Schritt zur Identität. */
    fun allowReadVia(tenantId: TenantId, relationTypeId: String)

    /** Legt [instance] eines Objekts des Typs [OBJECT_TYPE] samt seinen Attributen an. */
    fun addInstance(instance: ObjectInstance)

    /** Legt die Beziehung [relation] von einem Objekt zu einer Identität an. */
    fun addRelation(tenantId: TenantId, relation: RelationRef)

    /** Gibt der mit [addActor] angelegten Identität eine Rolle mit [permission], die keine andere Identität hält. */
    fun grantPermission(tenantId: TenantId, identityId: UUID, permission: String)

    /**
     * Aktiviert zusätzlich eine Erlaubnis für object.read am Typ [OBJECT_TYPE], wenn sein Textattribut
     * `condition.attributeId` den Wert `condition.value` trägt: über einen Schritt der Beziehungsart
     * `condition.relationTypeId` zur Identität oder ohne Weg für jede Identität mit `condition.permission`.
     */
    fun allowReadWhen(tenantId: TenantId, condition: RightsReadCondition)
}

/** Bedingung einer Erlaubnis: ein Attributwert und genau eines von [relationTypeId] und [permission]. */
data class RightsReadCondition(
    val attributeId: String,
    val value: String,
    val relationTypeId: String? = null,
    val permission: String? = null,
) {
    init {
        require((relationTypeId == null) != (permission == null)) { "Weg oder Berechtigung" }
    }
}

/** Sperren des Aufrufers für den Rechtevergleich (SPEC-386 Nr. 6, SPEC-348 Nr. 7). */
fun interface RightsGuardLocks {
    /** Erwirbt den Rechtezähler und danach den Zähler der Zuordnungen in [tx]. */
    fun acquire(tx: Transaction, tenantId: TenantId)
}

/** Frischer Aufbau mit zwei Guard-Instanzen über demselben Bestand. */
class RightsChangeGuardSubject(
    val guard: RightsChangeGuard,
    val otherGuard: RightsChangeGuard,
    val models: RightsModels,
    val unitOfWork: UnitOfWork,
    val locks: RightsGuardLocks,
    val accesses: ModuleContractAccess,
    val reportsModel: Boolean = false,
)

/** Entscheidung und Stand getrennt prüfen. Eigene Umsetzungen dürfen die Angabe weglassen. */
internal fun RightsChangeGuardSubject.matches(
    actual: RightsCheck, expected: RightsCheck?, tenantId: TenantId, applied: Boolean,
): Boolean {
    val decision = when (expected) {
        null -> actual is RightsCheck.Allow
        is RightsCheck.Allow -> actual is RightsCheck.Allow &&
            expected.evaluatedActorIndexes == actual.evaluatedActorIndexes
        is RightsCheck.Reject -> actual is RightsCheck.Reject && expected.code == actual.code
    }
    val entries = if (applied) listOfNotNull(models.activeStand(tenantId)) else emptyList()
    return decision && (actual.evaluations == entries || (!reportsModel && actual.evaluations.isEmpty()))
}

/**
 * Fälle des RightsChangeGuard aus SPEC-304 Nr. 1: die Isolation mit der Form der Änderung nach SPEC-388 Nr. 1 a) und
 * die unbekannten Urheber (`RCG-CT-01`).
 */
object RightsChangeGuardContract {
    const val PORT_ID = "rights-change-guard"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val identity = contractId(1)
    private val source = contractId(2)
    private val onlyInB = contractId(3)
    private val absent = contractId(4)
    private val deleted = contractId(6)
    private val created = contractId(7)
    private const val OWNER = "contract-owner"
    private const val REVIEWER = "contract-reviewer"
    private val actor = ActorRecord("contract-issuer", "contract-principal", identityId = identity, personId = identity)
    private val actors = listOf(ActorRecord("contract-issuer", "contract-unassigned"), actor)
    private val identifiers = arrayOf(
        A, B, source, identity, deleted, created, actor.issuer, actors[0].principalId, actor.principalId, OWNER,
    )

    fun run(adapterId: String, factory: () -> RightsChangeGuardSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, listOf(
            ContractCase("ISO-01", ::isolation),
            ContractCase("RCG-CT-01", RightsChangeGuardUnknownCases::unknownCauses),
        ))

    private fun change(relationTypeId: String, from: UUID = source) = RightsChange(
        at = Instant.parse("2030-01-02T00:00:00Z"),
        context = RightsCheckContext.COMMAND,
        unknown = false,
        planned = PlannedChange(
            emptyList(),
            listOf(PlannedRelationChange(RelationRef(relationTypeId, from, identity), null, RelationState(false))),
        ),
        roles = emptyList(),
        assignments = emptyList(),
        records = emptyList(),
        identityMembership = IdentityMembershipChange(emptyList(), emptyList()),
        excludedRequestId = null,
        accessException = null,
    )

    private fun RightsChangeGuardSubject.expect(tenantId: TenantId, delta: RightsChange, expected: RightsCheck) {
        val actual = unitOfWork.execute(tenantScope(tenantId)) { tx ->
            locks.acquire(tx, tenantId)
            guard.check(tx, guard.open(tx, tenantId), delta, actors)
        }
        val applied = expected is RightsCheck.Allow && expected.evaluatedActorIndexes.isNotEmpty() ||
            expected is RightsCheck.Reject && expected.code == ErrorCode.OWN_ADVANTAGE_REJECTED
        oracle(matches(actual, expected, tenantId, applied)) {
            "check unter $tenantId für ${delta.planned.relations.single().relation} liefert $actual, erwartet $expected"
        }
    }

    private fun isolation(subject: RightsChangeGuardSubject) = with(subject) {
        listOf(A, B).forEach { tenant ->
            models.addObject(tenant, source)
            models.addActor(tenant, actor)
            models.addObject(tenant, deleted)
        }
        models.addObject(B, onlyInB)
        val owner = change(OWNER)
        rejectMalformed(A, owner, "ohne aktives Modell")
        models.allowReadVia(A, REVIEWER)
        expect(B, owner, RightsCheck.Allow(emptySet(), emptyList()))
        models.allowReadVia(B, OWNER)
        rejectMalformed(B, owner, "mit aktivem Modell")
        val evaluated = RightsCheck.Allow(setOf(1), emptyList())
        val advantage = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        expect(A, owner, evaluated)
        expect(B, owner, advantage)
        expect(B, change(REVIEWER), evaluated)
        expect(A, change(REVIEWER), advantage)
        expect(B, change(OWNER, onlyInB), advantage)
        listOf(onlyInB, absent).forEach { missing ->
            expect(A, change(REVIEWER, missing), RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList()))
        }
        invalidBindings(owner)
    }

    private fun RightsChangeGuardSubject.invalidBindings(delta: RightsChange) {
        unitOfWork.inTenant(A) { tx ->
            locks.acquire(tx, A)
            accesses.expectScopeRejection("open mit abweichendem Mandanten", *identifiers) { guard.open(tx, B) }
            rejectForeignObject(tx, delta, foreignChange(deleted, before = true), "Vorherstand")
            rejectForeignObject(tx, delta, foreignChange(created, before = false), "Nachherstand")
            val handle = guard.open(tx, A)
            accesses.expectHandleRejection("check mit anderer Guard-Instanz", *identifiers) {
                otherGuard.check(tx, handle, delta, actors)
            }
            val consumed = guard.open(tx, A)
            guard.check(tx, consumed, delta, actors)
            accesses.expectHandleRejection("check mit verbrauchtem Handle", *identifiers) {
                guard.check(tx, consumed, delta, actors)
            }
        }
        val ended = unitOfWork.execute(tenantScope(A)) { tx ->
            locks.acquire(tx, A)
            guard.open(tx, A)
        }
        unitOfWork.inTenant(A) { tx ->
            accesses.expectHandleRejection("check mit Handle einer beendeten Transaktion", *identifiers) {
                guard.check(tx, ended, delta, actors)
            }
        }
        unitOfWork.inTenant(B) { tx ->
            accesses.expectScopeRejection("check mit Handle eines anderen Geltungsraums", *identifiers) {
                guard.check(tx, ended, delta, actors)
            }
        }
    }

    /**
     * Eine Kennung zweimal in einer Art des Deltas oder ein Eintrag ohne Seite ist ein Programmfehler vor dem
     * Datenzugriff (SPEC-388 Nr. 1 a)), je Art: Objekte, Beziehungen, Rollen, Zuweisungen und Vermerke.
     */
    private fun RightsChangeGuardSubject.rejectMalformed(tenantId: TenantId, delta: RightsChange, phase: String) {
        for ((name, malformed) in malformed(tenantId, delta)) {
            unitOfWork.inTenant(tenantId) { tx ->
                locks.acquire(tx, tenantId)
                val handle = guard.open(tx, tenantId)
                accesses.expectHandleRejection("check mit $name $phase", *identifiers) {
                    guard.check(tx, handle, malformed, actors)
                }
            }
        }
    }

    private fun malformed(tenantId: TenantId, delta: RightsChange): List<Pair<String, RightsChange>> {
        val instance = ObjectInstance(tenantId, UUID(0, 0x5150), OBJECT_TYPE, OBJECT_SCHEMA, 1, emptyMap())
        val created = PlannedObjectChange(null, instance, emptyMap())
        val sideless = PlannedObjectChange(null, null, emptyMap())
        val relation = delta.planned.relations.first()
        val role = PlannedRoleChange("rolle", null, RoleState(emptySet(), emptyList()))
        val assignment = PlannedAssignmentChange("zuweisung", null,
            AssignmentState(UUID(0, 0x5151), "rolle", delta.at, null, ended = false))
        val record = PlannedRecordChange(RecordKind.ASSIGNMENT, "vermerk", null, RecordState(emptyMap(), RecordLinks()))
        fun relations(vararg entries: PlannedRelationChange) =
            delta.copy(planned = delta.planned.copy(relations = entries.toList()))
        return listOf(
            "doppeltem Objekt" to delta.copy(planned = delta.planned.copy(objects = listOf(created, created))),
            "Objekt ohne Seite" to delta.copy(planned = delta.planned.copy(objects = listOf(sideless))),
            "doppelter Beziehung" to relations(relation, relation),
            "Beziehung ohne Seite" to relations(relation.copy(before = null, after = null)),
            "doppelter Rolle" to delta.copy(roles = listOf(role, role)),
            "Rolle ohne Seite" to delta.copy(roles = listOf(role.copy(after = null))),
            "doppelter Zuweisung" to delta.copy(assignments = listOf(assignment, assignment)),
            "Zuweisung ohne Seite" to delta.copy(assignments = listOf(assignment.copy(after = null))),
            "doppeltem Vermerk" to delta.copy(records = listOf(record, record)),
            "Vermerk ohne Seite" to delta.copy(records = listOf(record.copy(after = null))),
        )
    }

    private fun foreignChange(id: UUID, before: Boolean): PlannedObjectChange {
        val foreign = ObjectInstance(B, id, OBJECT_TYPE, OBJECT_SCHEMA, 1, emptyMap())
        return if (before) {
            PlannedObjectChange(foreign, null, emptyMap())
        } else PlannedObjectChange(null, foreign, emptyMap())
    }

    private fun RightsChangeGuardSubject.rejectForeignObject(
        tx: Transaction,
        delta: RightsChange,
        change: PlannedObjectChange,
        phase: String,
    ) {
        val foreignDelta = delta.copy(planned = delta.planned.copy(objects = listOf(change)))
        val handle = guard.open(tx, A)
        accesses.expectScopeRejection("check mit fremdem Objekt im $phase", *identifiers) {
            guard.check(tx, handle, foreignDelta, actors)
        }
    }
}
