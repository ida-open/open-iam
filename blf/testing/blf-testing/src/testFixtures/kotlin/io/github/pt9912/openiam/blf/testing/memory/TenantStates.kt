package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState

/**
 * Der Mandantenzustand der Doubles von `ReidentificationPort` und `PseudonymizationRunPort` (SPEC-300 Nr. 3 b)):
 * `SUSPENDED` und `DELETION_PENDING` sind `TENANT_SUSPENDED`, `DELETED` ist `TENANT_UNKNOWN`; ein Mandant ohne Eintrag
 * ist `ACTIVE`. Die Verletzungen von [RepetitionDefect] verschieben die Prüfung oder lassen sie aus.
 */
internal class TenantStates(private val defect: RepetitionDefect?) {
    /** Die Stelle der Wiederholung, an der die Prüfung läuft: vor allem anderen, nach Inhalt, nach Berechtigung. */
    enum class Point { ADMISSION, AFTER_CONTENT, AFTER_PERMISSION }

    private val states = HashMap<TenantId, TenantState>()

    private val uncheckedOperation = mapOf(
        "request" to RepetitionDefect.REQUEST_STATE_UNCHECKED,
        "decide" to RepetitionDefect.DECIDE_STATE_UNCHECKED,
        "read" to RepetitionDefect.READ_STATE_UNCHECKED,
        "execute" to RepetitionDefect.EXECUTE_STATE_UNCHECKED,
        "list" to RepetitionDefect.LIST_STATE_UNCHECKED,
        "resume" to RepetitionDefect.RESUME_STATE_UNCHECKED,
    )

    /** Der Punkt, an den die Verletzung die Prüfung einer Wiederholung verschiebt; `null`: sie bleibt vorn. */
    private val lateAt = when (defect) {
        RepetitionDefect.REPEAT_STATE_AFTER_CONTENT -> Point.AFTER_CONTENT
        RepetitionDefect.REPEAT_STATE_AFTER_PERMISSION -> Point.AFTER_PERMISSION
        else -> null
    }

    /** Stellt [tenantId] auf [state]; wahr, wenn die Sperre dabei die Aufzeichnungen verwerfen soll. */
    fun set(tenantId: TenantId, state: TenantState): Boolean {
        states[tenantId] = state
        return defect == RepetitionDefect.SUSPENSION_DROPS_RECORDS && state != TenantState.ACTIVE
    }

    /**
     * Die Prüfung des Mandantenzustands vor den Prüfungen der Operation [operation]. Allein die Verletzungen der
     * Reihenfolge fragen [isRepetition] hier ab. [onRefusal] spielt vor der Abweisung ihre verletzte Wirkung ein.
     */
    fun admit(context: SecurityContext, operation: String, isRepetition: () -> Boolean, onRefusal: () -> Unit) {
        val deferred = lateAt != null || defect == RepetitionDefect.REPEAT_STATE_UNCHECKED
        if (deferred && isRepetition()) return
        refuse(context, operation, onRefusal)
    }

    /** Die Prüfung einer Wiederholung am Punkt [point], an den eine Verletzung sie verschoben hat. */
    fun late(context: SecurityContext, operation: String, point: Point) {
        if (point == lateAt) refuse(context, operation) {}
    }

    private fun refuse(context: SecurityContext, operation: String, onRefusal: () -> Unit) {
        val tenantId = context.tenantId?.let(::TenantId) ?: return
        if (defect != null && defect == uncheckedOperation[operation]) return
        val code = codeOf(stateOf(tenantId)) ?: return
        onRefusal()
        throw BlfException(code)
    }

    private fun stateOf(tenantId: TenantId): TenantState {
        if (defect == RepetitionDefect.SUSPENSION_ALL_TENANTS) {
            states.values.firstOrNull { it != TenantState.ACTIVE }?.let { return it }
        }
        return states[tenantId] ?: TenantState.ACTIVE
    }

    private fun codeOf(state: TenantState): ErrorCode? = when (state) {
        TenantState.ACTIVE -> null
        TenantState.SUSPENDED -> when (defect) {
            RepetitionDefect.SUSPENDED_ACTIVE -> null
            RepetitionDefect.SUSPENDED_WRONG_CODE -> ErrorCode.TENANT_UNKNOWN
            else -> ErrorCode.TENANT_SUSPENDED
        }
        TenantState.DELETION_PENDING ->
            if (defect == RepetitionDefect.DELETION_PENDING_ACTIVE) null else ErrorCode.TENANT_SUSPENDED
        TenantState.DELETED -> if (defect == RepetitionDefect.DELETED_AS_SUSPENDED) {
            ErrorCode.TENANT_SUSPENDED
        } else {
            ErrorCode.TENANT_UNKNOWN
        }
    }
}
