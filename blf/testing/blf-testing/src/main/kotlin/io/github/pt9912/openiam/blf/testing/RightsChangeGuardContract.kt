package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Mittel des Aufrufers hinter dem Vertrag: Objekte, Identitäten und das aktive Modell eines Mandanten. */
interface RightsModels {
    /** Legt ein Objekt des Typs [OBJECT_TYPE] an. */
    fun addObject(tenantId: TenantId, objectId: UUID)

    /** Legt eine aktive Identität an. */
    fun addIdentity(tenantId: TenantId, identityId: UUID)

    /**
     * Setzt für den Mandanten ein aktives Modell mit einer Erlaubnis `object.read` für jede Identität an einem
     * Objekt des Typs [OBJECT_TYPE], das über die Beziehungsart [relationTypeId] (ein Schritt, vom Objekt zur
     * Identität) zu ihr führt. Eine Beziehung dieser Art von einem Objekt zur Identität gibt der Identität ein Recht.
     */
    fun allowReadVia(tenantId: TenantId, relationTypeId: String)
}

/** Aufbau der Fälle von `RightsChangeGuard`: der Vertrag, der Zustand eines Mandanten und die `UnitOfWork`. */
class RightsChangeGuardSubject(
    val guard: RightsChangeGuard,
    val models: RightsModels,
    val unitOfWork: UnitOfWork,
)

/**
 * Fälle des Vertrags `RightsChangeGuard` (`portId` [PORT_ID]) nach SPEC-388 Nr. 1, SPEC-386 und SPEC-304 Nr. 1
 * (`ISO-01`). `ISO-03` gilt nicht: Der Vertrag schreibt nichts, den Rechtezähler erhöht die Transaktion
 * (SPEC-386 Nr. 6).
 */
object RightsChangeGuardContract {
    const val PORT_ID = "rights-change-guard"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val target = contractId(1)
    private val person = contractId(3)
    private const val OWNER = "contract-owner"
    private const val REVIEWER = "contract-reviewer"
    private val source = contractId(2)

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RightsChangeGuardSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(ContractCase("ISO-01", ::decidesByTheModelOfItsTenant))

    private val actors = listOf(
        ActorRecord("contract-issuer", "contract-principal", identityId = target, personId = person),
    )

    private fun addRelation(tenantId: TenantId, relationTypeId: String) = RightsChange(
        PlannedChange(
            addedRelations = listOf(RelationInstance(tenantId, contractId(20), relationTypeId, source, target, 1)),
        ),
    )

    private fun RightsChangeGuardSubject.verdict(tenantId: TenantId, relationTypeId: String): RightsCheck =
        unitOfWork.read(tenantId) { tx ->
            val handle = guard.open(tx, tenantId, addRelation(tenantId, relationTypeId))
            guard.check(tx, handle, actors)
        }

    private fun RightsChangeGuardSubject.expect(tenantId: TenantId, relationTypeId: String, rejected: Boolean) {
        val expected = if (rejected) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED) else RightsCheck.Allow
        val actual = verdict(tenantId, relationTypeId)
        oracle(actual == expected) { "check unter $tenantId für $relationTypeId liefert $actual, erwartet $expected" }
    }

    /**
     * `ISO-01`: dasselbe Objekt und dieselbe Identität in A und B; das Modell von A nennt die Beziehungsart
     * `REVIEWER`, das von B `OWNER`. Dieselbe Änderung, die der Handelnden die Beziehung vom Objekt zu ihrer Identität
     * gibt, weist der Vertrag allein in dem Mandanten ab (`OWN_ADVANTAGE_REJECTED`), dessen Modell die Beziehungsart
     * nennt, und lässt sie im anderen zu, auch wenn er dieselbe Änderung zuvor im anderen Mandanten entschieden hat.
     * Die Form von `change` und `actors` ist eine Lesart von SPEC-388 Nr. 1.
     */
    private fun decidesByTheModelOfItsTenant(subject: RightsChangeGuardSubject) = with(subject) {
        listOf(A, B).forEach { tenant ->
            models.addObject(tenant, source)
            models.addIdentity(tenant, target)
        }
        models.allowReadVia(A, REVIEWER)
        models.allowReadVia(B, OWNER)
        expect(A, OWNER, rejected = false)
        expect(B, OWNER, rejected = true)
        expect(B, REVIEWER, rejected = false)
        expect(A, REVIEWER, rejected = true)
    }
}
