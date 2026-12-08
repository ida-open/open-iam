package io.github.pt9912.openiam.blf.api

/** Arbeit des Kerns (SPEC-486); die Menge ist die der Spezifikation, umgesetzt ist, was [BackgroundWorkPort] nennt. */
enum class BackgroundWork {
    RECALCULATION,
    RECALCULATION_CATCHUP,
    RULE_ACTIVATION,
    CLEANUP,
    EVENT_PROCESSING,
    EVENT_DELIVERY,
    PROCESS_STEP,
    PROCESS_WAKE,
    PROCESS_ABORT,
    PROCESS_CLEANUP,
    AUDIT_CHECKPOINT,
    PSEUDONYMIZATION_RUN,
    ISSUER_REJECTION_SUMMARY,
}

/** Geltungsraum eines Aufrufs (SPEC-486). */
sealed interface WorkScope {
    data class Tenant(val tenantId: TenantId) : WorkScope

    data object AllTenants : WorkScope

    data object Installation : WorkScope
}

/**
 * [processed] zählt die bearbeiteten Einheiten, [more] zeigt weitere fällige und bearbeitbare Einheiten an.
 * Ruhen alle fälligen Einheiten, ist das Ergebnis `WorkResult(0, false)` (SPEC-486 Nr. 1).
 */
data class WorkResult(val processed: Int, val more: Boolean)

/**
 * Driving Port der Hintergrundarbeit (SPEC-486): ohne Sicherheitskontext, im Systemkontext. Eine Arbeit oder ein
 * Geltungsraum, den die Umsetzung nicht führt, ist `SCHEMA_VALIDATION_FAILED`.
 */
fun interface BackgroundWorkPort {
    fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult
}
