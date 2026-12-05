package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.iam.testing.AdapterAction
import io.github.pt9912.openiam.iam.testing.AdapterCall
import io.github.pt9912.openiam.iam.testing.AdapterOutcome
import io.github.pt9912.openiam.iam.testing.DrivingAdapterHarness
import io.github.pt9912.openiam.iam.testing.IssuerScope
import io.github.pt9912.openiam.iam.testing.RecordingIssuerRejections

/** Eingespielte Verletzung von SPEC-300 Nr. 2 c) und e); ohne sie erfüllt das Double die Pflichten. */
enum class DrivingDefect {
    /** Der Mandant gilt, wie der Aufruf ihn nennt; die verifizierten Angaben der Authentisierung zählen nicht. */
    TENANT_FROM_REQUEST_ONLY,

    /** `permissions` gelten als Ausweis des Mandanten. */
    PERMISSIONS_AS_TENANT_PROOF,

    /** Die Bindung an die Authentisierung gilt nicht für lesende Aufrufe. */
    READ_NOT_BOUND,

    /** Die Bindung an die Authentisierung gilt nicht für schreibende Aufrufe. */
    WRITE_NOT_BOUND,

    /** Der Adapter ruft den Driven Port, bevor er den Aufruf abweist. */
    DENIES_AFTER_DRIVEN_CALL,

    /** Die Abweisung trägt `TENANT_UNKNOWN`. */
    DENIAL_WRONG_CODE,

    /** Der Adapter weist auch den Mandanten A ab. */
    DENIES_OWN_TENANT,

    /** Die Angabe je Aussteller wirkt nicht. */
    ISSUER_SCOPE_IGNORED,

    /** Die Angabe je Aussteller wirkt nicht auf Aktionen der Mandantenverwaltung. */
    ISSUER_SCOPE_NOT_ON_ADMIN,

    /** Die Angabe je Aussteller wirkt nicht auf lesende Aufrufe. */
    ISSUER_SCOPE_NOT_ON_READ,

    /** Die Angabe je Aussteller wirkt nicht auf schreibende Aufrufe. */
    ISSUER_SCOPE_NOT_ON_WRITE,

    /** Der Aussteller mit allen Mandanten darf B nicht. */
    ISSUER_ALL_DENIES_B,

    /** Die Liste der Mandanten nennt jedem Aussteller alle Mandanten. */
    LIST_IGNORES_ISSUER,

    /** Die Liste der Mandanten nennt dem Aussteller mit allen Mandanten allein A. */
    LIST_ALL_ONLY_FIRST,

    /** Eine Konfiguration ohne Angabe wird angenommen. */
    CONFIG_ACCEPTS_NO_SCOPE,

    /** Eine Konfiguration mit beiden Angaben wird angenommen. */
    CONFIG_ACCEPTS_BOTH,

    /** Eine Konfiguration mit leerer Liste wird angenommen. */
    CONFIG_ACCEPTS_EMPTY_LIST,

    /** Eine Konfiguration mit allen Mandanten und leerer Begründung wird angenommen. */
    CONFIG_ACCEPTS_EMPTY_REASON,

    /** Eine Konfiguration mit allen Mandanten und einer Begründung allein aus Leerraum wird angenommen. */
    CONFIG_ACCEPTS_BLANK_REASON,

    /** Die Abweisung am Aussteller ruft `record` nicht. */
    REJECTION_NOT_RECORDED,

    /** Die Abweisung am Aussteller ruft `record` zweimal. */
    REJECTION_RECORDED_TWICE,

    /** Die Abweisung am Aussteller ruft `record` mit dem Mandanten A statt dem abgewiesenen. */
    REJECTION_WRONG_TENANT,

    /** Die Abweisung am Aussteller ruft `record` mit einer anderen `correlationId` als der des Aufrufs. */
    REJECTION_WRONG_CORRELATION_ID,

    /** Die Abweisung am Aussteller ruft `record` mit dem Aussteller statt der `principalId`. */
    REJECTION_WRONG_PRINCIPAL,
}

/** Driving Adapter im Speicher mit den Mandanten A und B. */
class MemoryDrivingAdapter(
    private val defect: DrivingDefect?,
    private val rejections: RecordingIssuerRejections,
) : DrivingAdapterHarness {
    private val all = listOf(ContractTenants.A.value, ContractTenants.B.value)
    private var scopes = emptyMap<String, IssuerScope>()
    private val touched = linkedSetOf<String>()

    override fun reset() {
        scopes = emptyMap()
        touched.clear()
    }

    override fun configure(issuers: List<IssuerScope>): Boolean {
        if (issuers.any { !valid(it) }) return false
        scopes = issuers.associateBy { it.issuer }
        return true
    }

    private fun valid(scope: IssuerScope): Boolean {
        val list = scope.tenants
        val reason = scope.allWithReason
        return when {
            list == null && reason == null -> defect == DrivingDefect.CONFIG_ACCEPTS_NO_SCOPE
            list != null && reason != null -> defect == DrivingDefect.CONFIG_ACCEPTS_BOTH
            list != null -> list.isNotEmpty() || defect == DrivingDefect.CONFIG_ACCEPTS_EMPTY_LIST
            reason.orEmpty().isEmpty() -> defect == DrivingDefect.CONFIG_ACCEPTS_EMPTY_REASON
            reason.orEmpty().isBlank() -> defect == DrivingDefect.CONFIG_ACCEPTS_BLANK_REASON
            else -> true
        }
    }

    override fun touchedTenants(): Set<String> = touched.toSet()

    override fun forgetTouched() = touched.clear()

    private fun permitted(issuer: String): Set<String> {
        val scope = scopes[issuer] ?: return emptySet()
        return when {
            defect == DrivingDefect.ISSUER_SCOPE_IGNORED -> all.toSet()
            scope.tenants != null -> scope.tenants
            defect == DrivingDefect.ISSUER_ALL_DENIES_B -> setOf(all.first())
            else -> all.toSet()
        }
    }

    override fun call(call: AdapterCall): AdapterOutcome {
        val principal = call.principal
        if (call.action == AdapterAction.LIST_TENANTS) {
            val visible = when {
                defect == DrivingDefect.LIST_IGNORES_ISSUER -> all
                defect == DrivingDefect.LIST_ALL_ONLY_FIRST && scopes[principal.issuer]?.tenants == null -> all.take(1)
                else -> all.filter { it in permitted(principal.issuer) }
            }
            return AdapterOutcome(null, visible)
        }
        val tenant = checkNotNull(call.tenant) { "ein Aufruf ohne Mandant" }
        val denied = !boundToAuthentication(call, tenant) || !allowedForIssuer(call, tenant) ||
            (defect == DrivingDefect.DENIES_OWN_TENANT && tenant == all.first())
        if (denied) {
            if (boundToAuthentication(call, tenant) && !allowedForIssuer(call, tenant)) reject(call, tenant)
            if (defect == DrivingDefect.DENIES_AFTER_DRIVEN_CALL) touched += tenant
            val code = if (defect == DrivingDefect.DENIAL_WRONG_CODE) ErrorCode.TENANT_UNKNOWN
                else ErrorCode.ACCESS_DENIED
            return AdapterOutcome(code)
        }
        touched += tenant
        return AdapterOutcome(null)
    }

    private fun reject(call: AdapterCall, tenant: String) {
        if (defect == DrivingDefect.REJECTION_NOT_RECORDED) return
        val principal = call.principal
        val calls = if (defect == DrivingDefect.REJECTION_RECORDED_TWICE) 2 else 1
        repeat(calls) {
            rejections.record(
                principal.issuer,
                if (defect == DrivingDefect.REJECTION_WRONG_PRINCIPAL) principal.issuer else principal.principalId,
                TenantId(if (defect == DrivingDefect.REJECTION_WRONG_TENANT) all.first() else tenant),
                if (defect == DrivingDefect.REJECTION_WRONG_CORRELATION_ID) "corr-fixed" else call.correlationId,
            )
        }
    }

    private fun boundToAuthentication(call: AdapterCall, tenant: String): Boolean {
        val unbound = when (defect) {
            DrivingDefect.TENANT_FROM_REQUEST_ONLY -> true
            DrivingDefect.READ_NOT_BOUND -> call.action == AdapterAction.READ
            DrivingDefect.WRITE_NOT_BOUND -> call.action == AdapterAction.WRITE
            else -> false
        }
        val byPermissions = defect == DrivingDefect.PERMISSIONS_AS_TENANT_PROOF &&
            call.principal.permissions.isNotEmpty()
        return unbound || byPermissions || tenant in call.principal.verifiedTenants
    }

    private fun allowedForIssuer(call: AdapterCall, tenant: String): Boolean {
        val skipped = when (defect) {
            DrivingDefect.ISSUER_SCOPE_NOT_ON_ADMIN -> call.action == AdapterAction.TENANT_ADMIN
            DrivingDefect.ISSUER_SCOPE_NOT_ON_WRITE -> call.action == AdapterAction.WRITE
            DrivingDefect.ISSUER_SCOPE_NOT_ON_READ -> call.action == AdapterAction.READ
            else -> false
        }
        return skipped || tenant in permitted(call.principal.issuer)
    }
}
