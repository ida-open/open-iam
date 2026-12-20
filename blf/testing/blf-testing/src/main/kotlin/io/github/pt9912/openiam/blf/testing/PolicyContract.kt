package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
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

    /**
     * Macht die Festlegungen oder die Datenhaltung unter der Sicht auswertbar oder nicht (SPEC-087: Fehlerinjektion);
     * beides ist nicht auswertbar (SPEC-385 Nr. 6).
     */
    fun setAvailable(available: Boolean)
}

/**
 * Optionale Facette von [PolicyDeterminations] für Umsetzungen mit sichtbarer Modellreferenz (SPEC-382 Nr. 1 k)).
 * Der Test bestimmt damit den Stand, unter dem die Festlegungen eines Mandanten ausgewertet werden.
 */
fun interface PolicyModelPlacement {
    /** Stellt [stand] als ausgewertetes Modell für Entscheidungen unter [tenantId] bereit. */
    fun placeModel(tenantId: TenantId, stand: ModelStand)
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
 * Mandanten [ContractTenants.A] und [ContractTenants.B] an. Vor jedem Fall legt der Lauf über [seed] in beiden die
 * Identität der Anfragen und die Objekte der regulären Objektfragen in beiden Mandanten an (SPEC-382 Nr. 1 c), h)).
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
 * Fälle des Ports `PolicyPort` (`portId` [PORT_ID]) nach SPEC-382 Nr. 8 (`POL-CT`) und SPEC-304 Nr. 1 (`ISO-01`,
 * `ISO-03`).
 *
 * Grenze: `POL-CT-06` fehlt. Der Fall fährt den Autorisierungsschritt mit der Umsetzung, und der Schritt kennt die
 * Zuordnung der Identität (SPEC-346 Nr. 3) und die Bedingung entscheidender Handlungen (SPEC-348 Nr. 2) noch nicht.
 */
object PolicyContract {
    const val PORT_ID = "policy"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PolicySubject): ContractReport =
        runCases(
            PORT_ID, adapterId, { factory().also(::seedObjects) },
            PolicyEntryCases.cases + PolicyShapeCases.cases + PolicyIsolationCases.cases,
        )

    private fun seedObjects(subject: PolicySubject) = with(subject) {
        for (tenant in listOf(ContractTenants.A, ContractTenants.B)) {
            unitOfWork.inTenant(tenant) { tx ->
                seed.insert(tx, tenant, PolicyFixtures.identityIn(tenant))
                for (id in listOf(PolicyFixtures.first, PolicyFixtures.second)) {
                    seed.insert(tx, tenant, ObjectInstance(tenant, id, PolicyFixtures.TYPE, OBJECT_SCHEMA, 1,
                        mapOf("name" to TypedValue.Text("x"))))
                }
            }
        }
    }
}

/** Der Adapteraufruf in einem Fall für gewöhnlichen Ausfall ist bei einem `Error` unbeobachtbar (SPEC-087). */
internal fun <T> observePolicyOutage(what: String, call: () -> T): T = try {
    call()
} catch (failure: Error) {
    throw ContractError("$what endet mit ${failure::class.java.simpleName}", failure)
}

internal fun PolicyDecision.isFailedUnavailable() = outcome == Outcome.FAILED && code == ErrorCode.POLICY_UNAVAILABLE

/**
 * Ruft [ask] mit der Sicht des Geltungsraums [scope] und liefert die Antwort oder die Ausnahme, mit der Bilden der
 * Sicht oder Port endeten: Eine nicht lesbare Datenhaltung ist `POLICY_UNAVAILABLE` (SPEC-385 Nr. 6), gleich ob sie
 * beim Bilden der Sicht, in einem Lesen der Sicht oder im Port auffällt. Die Transaktion der `UnitOfWork` liegt
 * außerhalb: Ihre Ausnahme verlässt den Fall. Ein `java.lang.Error` ist keine Ausnahme des Adapters
 * (SPEC-382 Nr. 1 b)) und verlässt ihn ebenso.
 */
private fun <T> PolicySubject.viaPort(scope: TransactionScope, ask: (PolicyReadView) -> T): Result<T> =
    unitOfWork.execute(scope) { tx ->
        try {
            Result.success(ask(dataSource.view(tx, scope, null)))
        } catch (thrown: TransactionFailed) {
            throw thrown
        } catch (thrown: ScopeViolation) {
            throw thrown
        } catch (thrown: Exception) {
            Result.failure(thrown)
        }
    }

/** Entscheidung von [policy] für [request] in der Sicht des Mandanten der Anfrage. */
internal fun PolicySubject.decide(request: PolicyRequest, policy: PolicyPort = this.policy): PolicyDecision =
    tryDecide(request, policy).getOrThrow()

internal fun PolicySubject.decideBatch(tenantId: TenantId, requests: List<PolicyRequest>): List<PolicyDecision> =
    tryDecideBatch(tenantId, requests).getOrThrow()

internal fun PolicySubject.decideInstallation(request: InstallationPolicyRequest): PolicyDecision =
    tryDecideInstallation(request).getOrThrow()

internal fun PolicySubject.tryDecide(request: PolicyRequest, policy: PolicyPort = this.policy) =
    viaPort(TransactionScope.Tenant(request.tenantId)) { view -> policy.decide(view, request) }

internal fun PolicySubject.tryDecideBatch(tenantId: TenantId, requests: List<PolicyRequest>) =
    viaPort(TransactionScope.Tenant(tenantId)) { view -> policy.decideBatch(view, requests) }

internal fun PolicySubject.tryDecideInstallation(request: InstallationPolicyRequest) =
    viaPort(TransactionScope.Installation) { view -> policy.decideInstallation(view, request) }

/**
 * Ob die Antwort „nicht auswertbar“ ist (SPEC-382 Nr. 1 b)): `FAILED` mit `POLICY_UNAVAILABLE` oder eine Ausnahme von
 * Sicht oder Port, die [viaPort] fängt; nie `ALLOW`.
 */
internal fun Result<PolicyDecision>.endsUnavailable(): Boolean = fold({ it.isFailedUnavailable() }, { true })

/** Wie [endsUnavailable] für einen Stapel: gleich viele Antworten wie Anfragen (SPEC-382 Nr. 1 a)), jede so. */
internal fun Result<List<PolicyDecision>>.endsUnavailable(asked: Int): Boolean = fold(
    { decisions ->
        oracle(decisions.size == asked) { "decideBatch liefert ${decisions.size} Entscheidungen für $asked Anfragen" }
        decisions.all { it.isFailedUnavailable() }
    },
    { true },
)
