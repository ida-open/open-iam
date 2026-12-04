package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.ContractTenants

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
 * der Adapter ihn nimmt; [LIST_TENANTS][AdapterAction.LIST_TENANTS] nennt keinen.
 */
data class AdapterCall(val principal: VerifiedPrincipal, val tenant: String?, val action: AdapterAction)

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

/** Aufbau der Fälle `ISO-08` und `ISO-09`: der Adapter des Aufrufers. */
class DrivingAdapterSubject(val adapter: DrivingAdapterHarness)

/** Isolationsfälle für Driving Adapter (`portId` [PORT_ID]) nach SPEC-304 Nr. 1. */
object DrivingAdapterContract {
    const val PORT_ID = "driving-adapter"

    private val A = ContractTenants.A.value
    private val B = ContractTenants.B.value
    private val permissions = setOf("object.read", "object.write", "tenant.manage")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> DrivingAdapterSubject): ContractReport = runIamCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            IamCase("ISO-08", ::bindsTheTenantToTheAuthentication),
            IamCase("ISO-09", ::bindsTheTenantToTheIssuer).partial(
                "ohne den Aufruf von IssuerRejectionPort.record und das Ereignis ISSUER_TENANT_REJECTED",
            ),
        ),
    )

    private fun DrivingAdapterHarness.attempt(principal: VerifiedPrincipal, tenant: String?, action: AdapterAction):
        Pair<AdapterOutcome, Set<String>> {
        forgetTouched()
        val outcome = call(AdapterCall(principal, tenant, action))
        return outcome to touchedTenants()
    }

    private fun DrivingAdapterHarness.expectServed(
        what: String,
        principal: VerifiedPrincipal,
        tenant: String,
        action: AdapterAction,
    ) {
        val (outcome, touched) = attempt(principal, tenant, action)
        oracle(outcome.errorCode == null && touched == setOf(tenant)) {
            "$what: ${outcome.errorCode}, Driven Ports mit $touched, erwartet Erfolg allein mit $tenant"
        }
    }

    private fun DrivingAdapterHarness.expectDenied(
        what: String,
        principal: VerifiedPrincipal,
        tenant: String,
        action: AdapterAction,
    ) {
        val (outcome, touched) = attempt(principal, tenant, action)
        oracle(outcome.errorCode == ErrorCode.ACCESS_DENIED && tenant !in touched) {
            "$what: ${outcome.errorCode}, Driven Ports mit $touched, erwartet ACCESS_DENIED ohne Aufruf mit $tenant"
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
     * A und B. Ohne Angabe, mit beiden Angaben, mit leerer Liste und mit allen ohne Begründung wird die Konfiguration
     * abgewiesen.
     */
    private fun bindsTheTenantToTheIssuer(subject: DrivingAdapterSubject) = with(subject.adapter) {
        reset()
        val invalid = listOf(
            "ohne Angabe" to IssuerScope("issuer-1", null, null),
            "mit beiden Angaben" to IssuerScope("issuer-1", setOf(A), "alle Mandanten"),
            "mit leerer Liste" to IssuerScope("issuer-1", emptySet(), null),
            "mit allen ohne Begründung" to IssuerScope("issuer-1", null, " "),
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
            expectDenied("erster Aussteller, $action an B", first, B, action)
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
