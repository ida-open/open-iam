package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.util.UUID

/** Mittel zur Herstellung der Daten für den Rechtevergleich. */
interface RightsModels {
    /** Legt ein Objekt des Typs contract-object ohne Attribute mit Version 1 und Snapshot contract-schema an. */
    fun addObject(tenantId: TenantId, objectId: UUID)

    /** Legt die aktive Identität als eigene Person an und ordnet ihr den Principal von [actor] zu. */
    fun addActor(tenantId: TenantId, actor: ActorRecord)

    /** Aktiviert eine Erlaubnis für object.read am Typ [OBJECT_TYPE] mit einem Schritt zur Identität. */
    fun allowReadVia(tenantId: TenantId, relationTypeId: String)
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
)

/** Isolationsfall des RightsChangeGuard aus SPEC-304 Nr. 1, mit der Form der Änderung nach SPEC-388 Nr. 1 a). */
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
        runCases(PORT_ID, adapterId, factory, listOf(ContractCase("ISO-01", ::isolation)))

    private fun change(relationTypeId: String, from: UUID = source) = RightsChange(
        at = Instant.parse("2030-01-02T00:00:00Z"),
        context = RightsCheckContext.COMMAND,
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
        oracle(actual == expected) {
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
        rejectDuplicate(A, owner, "ohne aktives Modell")
        models.allowReadVia(A, REVIEWER)
        expect(B, owner, RightsCheck.Allow(emptySet()))
        models.allowReadVia(B, OWNER)
        rejectDuplicate(B, owner, "mit aktivem Modell")
        val evaluated = RightsCheck.Allow(setOf(1))
        val advantage = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED)
        expect(A, owner, evaluated)
        expect(B, owner, advantage)
        expect(B, change(REVIEWER), evaluated)
        expect(A, change(REVIEWER), advantage)
        expect(B, change(OWNER, onlyInB), advantage)
        listOf(onlyInB, absent).forEach { missing ->
            expect(A, change(REVIEWER, missing), RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE))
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

    /** Dieselbe Beziehung zweimal in einer Änderung ist ein Programmfehler vor dem Datenzugriff (SPEC-388 Nr. 1 a)). */
    private fun RightsChangeGuardSubject.rejectDuplicate(tenantId: TenantId, delta: RightsChange, phase: String) {
        val relations = delta.planned.relations
        val twice = delta.copy(planned = delta.planned.copy(relations = relations + relations))
        unitOfWork.inTenant(tenantId) { tx ->
            locks.acquire(tx, tenantId)
            val handle = guard.open(tx, tenantId)
            accesses.expectHandleRejection("check mit doppelter Beziehung $phase", *identifiers) {
                guard.check(tx, handle, twice, actors)
            }
        }
    }

    private fun foreignChange(id: UUID, before: Boolean): PlannedObjectChange {
        val foreign = ObjectInstance(B, id, OBJECT_TYPE, OBJECT_SCHEMA, 1, emptyMap())
        return if (before) PlannedObjectChange(foreign, null) else PlannedObjectChange(null, foreign)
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
