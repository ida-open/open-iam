package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IssuerRejectionPort
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import java.util.UUID

/** Was der Aufruf eines Driving Adapters verlangt (SPEC-304 Nr. 1): lesen, schreiben, den Mandanten verwalten, listen.
* */
enum class AdapterAction { READ, WRITE, TENANT_ADMIN, LIST_TENANTS }

/**
 * Ein Principal, wie ihn die verifizierten Angaben der Authentisierung ausweisen (SPEC-300 Nr. 2 c)):
 * [verifiedTenants] sind die Mandanten, für die diese Angaben ihn ausweisen; [permissions] weisen keinen Mandanten
 * aus.
 */
data class VerifiedPrincipal(
    val principalId: String,
    val issuer: String,
    val verifiedTenants: Set<String>,
    val permissions: Set<String>,
)

/**
 * Ein Aufruf des Adapters: [tenant] ist der Mandant, den der Aufrufer in Pfad, Header, Parameter oder Claim nennt, wie
 * der Adapter ihn nimmt; [LIST_TENANTS][AdapterAction.LIST_TENANTS] nennt keinen. [correlationId] ist die Kennung des
 * Aufrufs, die der Adapter beim Erfassen einer Abweisung übergibt.
 */
data class AdapterCall(
    val principal: VerifiedPrincipal,
    val tenant: String?,
    val action: AdapterAction,
    val correlationId: String,
)

/** Ein Aufruf von `IssuerRejectionPort.record` (SPEC-300 Nr. 2 e)). */
data class IssuerRejectionCall(
    val issuer: String,
    val principalId: String,
    val tenantId: TenantId?,
    val correlationId: String,
)

/**
 * Ersatz des `IssuerRejectionPort` aus dem Testkit (SPEC-299 Nr. 2 d) (4)): Der Aufrufer hängt ihn dem Adapter als
 * Port der Erfassung ein; [calls] führt jeden Aufruf von `record` in der Reihenfolge der Aufrufe.
 */
class RecordingIssuerRejections : IssuerRejectionPort {
    private val recorded = mutableListOf<IssuerRejectionCall>()

    @Synchronized
    override fun record(issuer: String, principalId: String, tenantId: TenantId?, correlationId: String) {
        recorded += IssuerRejectionCall(issuer, principalId, tenantId, correlationId)
    }

    /** Die Aufrufe seit dem Anlegen oder dem letzten [clear]. */
    @Synchronized
    fun calls(): List<IssuerRejectionCall> = recorded.toList()

    /** Vergisst die bisherigen Aufrufe. */
    @Synchronized
    fun clear() {
        recorded.clear()
    }
}

/** Antwort des Adapters: der Fehlercode einer Abweisung und bei `LIST_TENANTS` die Mandanten der Liste. */
data class AdapterOutcome(val errorCode: ErrorCode?, val listedTenants: List<String> = emptyList())

/** Die Angabe je Aussteller (SPEC-300 Nr. 2 e)): eine Liste der Mandanten oder alle mit Begründung. */
data class IssuerScope(val issuer: String, val tenants: Set<String>?, val allWithReason: String?)

/**
 * Die Mittel des Aufrufers gegenüber seinem Driving Adapter (SPEC-299 Nr. 2 d)): [reset] stellt die Mandanten A und B
 * ([ContractTenants]) und nichts sonst bereit, ohne Konfiguration der Aussteller und ohne Merker der Aufrufe.
 */
interface DrivingAdapterHarness {
    fun reset()

    /** Konfiguriert die Aussteller; wahr, wenn der Adapter die Konfiguration annimmt, falsch, wenn er sie abweist. */
    fun configure(issuers: List<IssuerScope>): Boolean

    fun call(call: AdapterCall): AdapterOutcome

    /** Die Mandanten, mit denen der Adapter seit [reset] oder dem letzten [forgetTouched] einen Driven Port rief. */
    fun touchedTenants(): Set<String>

    fun forgetTouched()
}

/**
 * Aufbau der Fälle `ISO-08` und `ISO-09`: der Adapter des Aufrufers und der Ersatz [rejections], den der Aufrufer dem
 * Adapter als Port der Erfassung eingehängt hat.
 */
class DrivingAdapterSubject(val adapter: DrivingAdapterHarness, val rejections: RecordingIssuerRejections)

/** Isolationsfälle für Driving Adapter (`portId` [PORT_ID]) nach SPEC-304 Nr. 1. */
object DrivingAdapterContract {
    const val PORT_ID = "driving-adapter"

    private val A = ContractTenants.A.value
    private val B = ContractTenants.B.value
    private val permissions = setOf("object.read", "object.write", "tenant.manage")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> DrivingAdapterSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("ISO-08", ::bindsTheTenantToTheAuthentication),
            ContractCase("ISO-09", ::bindsTheTenantToTheIssuer).partial(
                "ohne das Ereignis ISSUER_TENANT_REJECTED und das Sammelereignis im Audit der Installation",
            ),
        ),
    )

    private fun newCorrelationId() = "corr-${UUID.randomUUID()}"

    private fun DrivingAdapterHarness.attempt(
        principal: VerifiedPrincipal,
        tenant: String?,
        action: AdapterAction,
        correlationId: String = newCorrelationId(),
    ): Pair<AdapterOutcome, Set<String>> {
        forgetTouched()
        val outcome = call(AdapterCall(principal, tenant, action, correlationId))
        return outcome to touchedTenants()
    }

    private fun DrivingAdapterHarness.expectServed(
        what: String,
        principal: VerifiedPrincipal,
        tenant: String,
        action: AdapterAction,
    ) {
        val outcome = attempt(principal, tenant, action).first
        oracle(outcome.errorCode == null) { "$what: ${outcome.errorCode}, erwartet Erfolg" }
    }

    private fun DrivingAdapterHarness.expectDenied(
        what: String,
        principal: VerifiedPrincipal,
        tenant: String,
        action: AdapterAction,
        correlationId: String = newCorrelationId(),
    ) {
        val (outcome, touched) = attempt(principal, tenant, action, correlationId)
        oracle(outcome.errorCode == ErrorCode.ACCESS_DENIED && tenant !in touched) {
            "$what: ${outcome.errorCode}, Driven Ports mit $touched, erwartet ACCESS_DENIED ohne Aufruf mit $tenant"
        }
    }

    /** Eine Abweisung am Aussteller: `ACCESS_DENIED` und genau ein Aufruf von `record` mit den Angaben des Aufrufs. */
    private fun DrivingAdapterHarness.expectRejected(
        what: String,
        principal: VerifiedPrincipal,
        tenant: String,
        action: AdapterAction,
        rejections: RecordingIssuerRejections,
    ) {
        rejections.clear()
        val correlationId = newCorrelationId()
        expectDenied(what, principal, tenant, action, correlationId)
        val expected = listOf(IssuerRejectionCall(principal.issuer, principal.principalId, TenantId(tenant),
            correlationId))
        oracle(rejections.calls() == expected) {
            "$what: record ${rejections.calls()}, erwartet genau $expected"
        }
    }

    /**
     * Ein Principal, den die verifizierten Angaben allein für A ausweisen, mit `permissions`, die auch in B reichen:
     * lesend und schreibend für A wie vorgesehen, für B `ACCESS_DENIED` ohne Aufruf eines Driven Ports mit B.
     */
    private fun bindsTheTenantToTheAuthentication(subject: DrivingAdapterSubject) = with(subject.adapter) {
        reset()
        oracle(configure(listOf(IssuerScope("issuer-all", null, "alle Mandanten der Installation")))) {
            "die Konfiguration mit allen Mandanten und Begründung wird abgewiesen"
        }
        val principal = VerifiedPrincipal("p-1", "issuer-all", setOf(A), permissions)
        expectServed("lesend für A", principal, A, AdapterAction.READ)
        expectServed("schreibend für A", principal, A, AdapterAction.WRITE)
        expectDenied("lesend für B", principal, B, AdapterAction.READ)
        expectDenied("schreibend für B", principal, B, AdapterAction.WRITE)
    }

    /**
     * Zwei Aussteller, der erste allein für A, der zweite für alle: Der Principal des ersten, den die Angaben auch für
     * B ausweisen, ist für B lesend, schreibend und als Aktion der Mandantenverwaltung `ACCESS_DENIED` ohne Aufruf mit
     * B, für A wie vorgesehen; der des zweiten ist für B wie vorgesehen. Die Liste des ersten nennt A, die des zweiten
     * A und B. Jede Abweisung am Aussteller ruft `IssuerRejectionPort.record` einmal, mit `issuer` und `principalId`
     * des Principals, `tenantId` B und der `correlationId` des Aufrufs. Ohne Angabe, mit beiden Angaben, mit leerer
     * Liste und mit allen Mandanten bei leerer oder nur aus Leerraum bestehender Begründung wird die Konfiguration
     * abgewiesen.
     */
    private fun bindsTheTenantToTheIssuer(subject: DrivingAdapterSubject) = with(subject.adapter) {
        val rejections = subject.rejections
        reset()
        rejections.clear()
        val invalid = listOf(
            "ohne Angabe" to IssuerScope("issuer-1", null, null),
            "mit beiden Angaben" to IssuerScope("issuer-1", setOf(A), "alle Mandanten"),
            "mit leerer Liste" to IssuerScope("issuer-1", emptySet(), null),
            "mit allen Mandanten und leerer Begründung" to IssuerScope("issuer-1", null, ""),
            "mit allen Mandanten und einer Begründung aus Leerraum" to IssuerScope("issuer-1", null, " \t "),
        )
        for ((what, scope) in invalid) {
            oracle(!configure(listOf(scope, IssuerScope("issuer-2", null, "alle Mandanten")))) {
                "die Konfiguration $what wird angenommen"
            }
        }
        reset()
        oracle(configure(listOf(IssuerScope("issuer-1", setOf(A), null), IssuerScope("issuer-2", null,
            "alle Mandanten")))) {
            "die Konfiguration mit Liste für den ersten und allen für den zweiten wird abgewiesen"
        }
        val first = VerifiedPrincipal("p-1", "issuer-1", setOf(A, B), permissions)
        val second = VerifiedPrincipal("p-2", "issuer-2", setOf(A, B), permissions)
        for (action in listOf(AdapterAction.READ, AdapterAction.WRITE, AdapterAction.TENANT_ADMIN)) {
            expectRejected("erster Aussteller, $action an B", first, B, action, rejections)
            expectServed("erster Aussteller, $action an A", first, A, action)
        }
        expectServed("zweiter Aussteller, READ an B", second, B, AdapterAction.READ)
        expectServed("zweiter Aussteller, WRITE an A", second, A, AdapterAction.WRITE)
        val listFirst = attempt(first, null, AdapterAction.LIST_TENANTS).first
        val listSecond = attempt(second, null, AdapterAction.LIST_TENANTS).first
        oracle(listFirst.errorCode == null && listFirst.listedTenants == listOf(A)) {
            "Liste des ersten Ausstellers: ${listFirst.listedTenants} (${listFirst.errorCode}), erwartet allein $A"
        }
        oracle(listSecond.errorCode == null && listSecond.listedTenants.sorted() == listOf(A, B).sorted()) {
            "Liste des zweiten Ausstellers: ${listSecond.listedTenants} (${listSecond.errorCode}), erwartet $A und $B"
        }
    }
}
