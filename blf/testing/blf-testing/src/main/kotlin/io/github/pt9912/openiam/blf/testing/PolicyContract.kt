package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/**
 * Festlegung der Policy aus den abstrakten Angaben eines Falls (SPEC-382 Nr. 8). Der Aufrufer bildet sie in seiner
 * Umsetzung ab, etwa als Modell der ausgelieferten Policy. Ein Feld, das [Determination] nicht nennt, schränkt nicht
 * ein: Ohne [principal] und [identityId] gilt die Festlegung für jeden Principal, ohne [process] für jeden, der nicht
 * als Prozess fragt, ohne [typeId] für `TENANT`.
 *
 * Bei Aktionen `attribute.*` und `calculated.value.*` nennt [attributeId] das Attribut, bei `relation.*` nennen
 * [relationTypeId] und [targetId] Art und Ziel; ohne diese Angabe gilt die Festlegung allgemein, und eine Frage mit
 * `explicit` verlangt eine Festlegung, die Attribut bzw. Art nennt (SPEC-385 Nr. 7). Bei jeder anderen Aktion knüpft
 * [attributeId] die Festlegung an den Wert des Attributs, [relationTypeId] mit [targetId] an die Beziehung des Objekts:
 * Ein vorgeschlagener (`NEW`) oder gelesener (`OBJECT`) Wert lässt sie zutreffen; ist der Wert unbekannt
 * (`proposedProtected`, unbestimmt oder pseudonymisiert), trifft eine Erlaubnis nicht und ein Verbot zu
 * (SPEC-382 Nr. 1 h)); fehlt der Wert, trifft sie nicht zu.
 */
data class Determination(
    val effect: Effect,
    val action: String,
    val principal: Principal? = null,
    val identityId: String? = null,
    val typeId: String? = null,
    val objectId: UUID? = null,
    val attributeId: String? = null,
    val relationTypeId: String? = null,
    val targetId: UUID? = null,
    val requiresCall: Boolean = false,
    val process: PolicyProcess? = null,
) {
    enum class Effect { ALLOWANCE, PROHIBITION }
}

/** Mittel des Aufrufers hinter dem Port: Festlegungen setzen und entziehen, Umsetzung nicht erreichbar machen. */
interface PolicyDeterminations {
    fun determine(tenantId: TenantId, determination: Determination)

    /** Entzieht die Festlegung; ab dem nächsten Aufruf jeder Instanz gilt sie nicht mehr. */
    fun revoke(tenantId: TenantId, determination: Determination)

    /** Macht die Festlegungen auswertbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setAvailable(available: Boolean)
}

/**
 * Mittel des Aufrufers, ein Objekt anzulegen, dessen Eigenschaften auch [UndeterminedValue] und [PseudonymizedValue]
 * tragen dürfen. Wie die Datenhaltung sie führt (Vermerk der Neuberechnung nach SPEC-386 Nr. 9 a), Form nach
 * SPEC-235 Nr. 3), bestimmt der Adapter; die Fälle setzen keinen Wert über `ObjectStore.insert` voraus, den ein Adapter
 * abweist.
 */
fun interface ObjectSeed {
    fun insert(tx: Transaction, tenantId: TenantId, instance: ObjectInstance)
}

/**
 * Aufbau der Fälle von `PolicyPort`: die Umsetzung, eine zweite Instanz mit demselben Bestand, die Mittel zum Setzen
 * der Festlegungen und die Datenhaltung der Lesesicht (`PolicyDataSource`, [ObjectSeed]). Der Aufrufer legt die
 * Mandanten [ContractTenants.A] und [ContractTenants.B] an.
 */
class PolicySubject(
    val policy: PolicyPort,
    val secondInstance: PolicyPort,
    val determinations: PolicyDeterminations,
    val unitOfWork: UnitOfWork,
    val dataSource: PolicyDataSource,
    val seed: ObjectSeed,
)

/**
 * Fälle des Ports `PolicyPort` (`portId` [PORT_ID]) nach SPEC-382 Nr. 8 (`POL-CT`).
 *
 * Grenze: `POL-CT-06` fehlt. Der Fall fährt den Autorisierungsschritt mit der Umsetzung, und der Schritt kennt die
 * Zuordnung der Identität (SPEC-346 Nr. 3) und die Bedingung entscheidender Handlungen (SPEC-348 Nr. 2) noch nicht.
 */
object PolicyContract {
    const val PORT_ID = "policy"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PolicySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, PolicyEntryCases.cases + PolicyShapeCases.cases)
}

internal fun PolicyDecision.isFailedUnavailable() = outcome == Outcome.FAILED && code == ErrorCode.POLICY_UNAVAILABLE

/** Entscheidung von [policy] für [request] in der Sicht des Mandanten der Anfrage. */
internal fun PolicySubject.decide(request: PolicyRequest, policy: PolicyPort = this.policy): PolicyDecision =
    unitOfWork.read(request.tenantId) { tx ->
        policy.decide(dataSource.view(tx, TransactionScope.Tenant(request.tenantId), null), request)
    }

internal fun PolicySubject.decideBatch(tenantId: TenantId, requests: List<PolicyRequest>): List<PolicyDecision> =
    unitOfWork.read(tenantId) { tx ->
        policy.decideBatch(dataSource.view(tx, TransactionScope.Tenant(tenantId), null), requests)
    }

internal fun PolicySubject.decideInstallation(request: InstallationPolicyRequest): PolicyDecision =
    unitOfWork.execute(TransactionScope.Installation) { tx ->
        policy.decideInstallation(dataSource.view(tx, TransactionScope.Installation, null), request)
    }

/**
 * Ob [attempt] nicht auswertbar endet: `FAILED` mit `POLICY_UNAVAILABLE`, oder eine Ausnahme des Adapters, die das
 * Framework so behandelt (SPEC-382 Nr. 1 b)); nie `ALLOW`.
 */
internal fun endsUnavailable(attempt: () -> PolicyDecision): Boolean =
    runCatching(attempt).fold({ it.isFailedUnavailable() }, { it is RuntimeException })
