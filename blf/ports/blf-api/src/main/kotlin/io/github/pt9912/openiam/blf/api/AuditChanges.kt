package io.github.pt9912.openiam.blf.api

import java.time.LocalDate

/** Übergang oder Datumsbefehl am Lebenszyklus einer Identität (SPEC-224 Nr. 3, SPEC-227 Nr. 1). */
enum class AuditLifecycleTransition {
    CREATE, DEACTIVATE, CHANGE_REASON, SET_RETURN_DATE, SET_ENTRY_DATE, SET_EXIT_DATE, SET_REJOIN_DATE, REACTIVATE,
    RETURN_DUE, ENTRY_DUE, EXIT_DUE, REJOIN_DUE, DELETE_DUE,
}

/** Zustand der Identität im Lebenszyklus-Audit (SPEC-224 Nr. 1). */
enum class AuditLifecycleState { PLANNED, ACTIVE, DISABLED, DELETED }

/** Codierter Lebenszyklusgrund einer Identität (SPEC-224 Nr. 1). */
enum class AuditLifecycleReason { LEFT, TEMPORARY_ABSENCE, SECURITY_HOLD }

/** Auslöser des erfassten Übergangs (SPEC-227 Nr. 1). */
enum class AuditLifecycleTrigger {
    PRINCIPAL, SYSTEM_RETURN_DUE, SYSTEM_ENTRY_DUE, SYSTEM_EXIT_DUE, SYSTEM_REJOIN_DUE, SYSTEM_DELETE_DUE,
}

/** Gründe und Kalendertage bleiben einzeln schützbar (SPEC-227 Nr. 1 und 2, SPEC-481 Nr. 4). */
data class LifecycleChange(
    val transition: AuditLifecycleTransition,
    val toState: AuditLifecycleState,
    val trigger: AuditLifecycleTrigger,
    val fromState: AuditLifecycleState? = null,
    val fromReason: AuditLifecycleReason? = null,
    val toReason: AuditLifecycleReason? = null,
    val returnDate: LocalDate? = null,
    val entryDate: LocalDate? = null,
    val exitDate: LocalDate? = null,
    val rejoinDate: LocalDate? = null,
    val deleteSkippedTargets: List<String>? = null,
    val sourceId: String? = null,
) {
    init {
        require((transition == AuditLifecycleTransition.CREATE) == (fromState == null)) {
            "fromState fehlt genau bei CREATE (SPEC-227 Nr. 1)"
        }
        require(deleteSkippedTargets == null || transition == AuditLifecycleTransition.DELETE_DUE) {
            "deleteSkippedTargets gehört zu DELETE_DUE (SPEC-227 Nr. 1)"
        }
    }
}

/** Auditierbare Abweichungen von den Voreinstellungen (SPEC-267 Nr. 11, SPEC-480 Nr. 6). */
enum class PolicyChangeParameter {
    TRANSPORT_TLS_RSA_MIN_BITS, TRANSPORT_TLS_CERT_PKCS1, TRANSPORT_TLS_REVOCATION_CHECK, TOKEN_RSA_MIN_BITS,
}

/** Die Zahl oder der codierte Wert, den die Voreinstellung und die wirksame Richtlinie führen. */
sealed interface PolicyChangeValue {
    /** Einstellbare Mindestbitzahl des RSA-Schlüssels (SPEC-276, SPEC-497). */
    data class RsaMinBits(val value: Int) : PolicyChangeValue {
        init {
            require(value in 2048..4096) { "Die RSA-Mindestbitzahl liegt zwischen 2048 und 4096" }
        }
    }

    enum class CertificatePkcs1 : PolicyChangeValue { ALLOW, DENY }

    enum class RevocationCheck : PolicyChangeValue { REQUIRE, OFF }
}

/** Abweichung einer wirksamen Sicherheitseinstellung mit Verweis auf die Betreiberentscheidung (SPEC-123). */
data class PolicyChange(
    val parameter: PolicyChangeParameter,
    val scope: String,
    val previousValue: PolicyChangeValue,
    val newValue: PolicyChangeValue,
    val justification: String,
) {
    init {
        require(accepts(previousValue) && accepts(newValue)) { "Die Werteform passt zum Parameter" }
        require(JUSTIFICATION.matches(justification)) { "justification ist ein Verweis auf die Entscheidung" }
    }

    private fun accepts(value: PolicyChangeValue) = when (parameter) {
        PolicyChangeParameter.TRANSPORT_TLS_RSA_MIN_BITS, PolicyChangeParameter.TOKEN_RSA_MIN_BITS ->
            value is PolicyChangeValue.RsaMinBits
        PolicyChangeParameter.TRANSPORT_TLS_CERT_PKCS1 -> value is PolicyChangeValue.CertificatePkcs1
        PolicyChangeParameter.TRANSPORT_TLS_REVOCATION_CHECK -> value is PolicyChangeValue.RevocationCheck
    }

    private companion object {
        val JUSTIFICATION = Regex("[A-Za-z0-9._:/-]{1,128}")
    }
}

/** Erfasste Aktion der Mandantenverwaltung (SPEC-301 Nr. 2 und 4). */
enum class TenantChangeTransition { CREATE, SUSPEND, RESUME, REQUEST_DELETION, CANCEL_DELETION, DELETE_DUE }

/** Zustandsstand der erfassten Mandantenaktion (SPEC-301 Nr. 4). */
data class TenantChange(
    val transition: TenantChangeTransition,
    val toState: TenantState,
    val fromState: TenantState? = null,
)
