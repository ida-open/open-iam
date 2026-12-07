package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope

/** Beobachtet Datenzugriffe der geprüften Operation, einschließlich Lese-, Sperr- und Schreibzugriffen. */
fun interface ModuleContractAccess {
    /** Anzahl der bisher beobachteten Zugriffe. Das Ablesen löst selbst keinen Datenzugriff aus. */
    fun accessCount(): Long
}

internal fun ModuleContractAccess.expectScopeRejection(
    operation: String,
    vararg identifiers: Any,
    call: () -> Unit,
) = expectRejection(ScopeViolation::class.java, operation, identifiers, call)

internal fun ModuleContractAccess.expectHandleRejection(
    operation: String,
    vararg identifiers: Any,
    call: () -> Unit,
) = expectRejection(IllegalArgumentException::class.java, operation, identifiers, call)

private fun ModuleContractAccess.expectRejection(
    type: Class<out Exception>,
    operation: String,
    identifiers: Array<out Any>,
    call: () -> Unit,
) {
    val before = accessCount()
    val failure = attemptWithException(operation, call).exceptionOrNull()
    oracle(failure?.javaClass == type) {
        "$operation: ${failure?.javaClass?.simpleName ?: "keine Ausnahme"}, erwartet ${type.simpleName}"
    }
    oracle(accessCount() == before) { "$operation: Datenzugriff vor der Abweisung" }
    val diagnostics = generateSequence(failure) { it.cause }.take(16).map { it.message.orEmpty() }
    val forbidden = identifiers.map { if (it is TenantId) it.value else it.toString() }
    oracle(diagnostics.none { detail -> forbidden.any { detail.contains(it) } }) {
        "$operation: die Ausnahme nennt eine Kennung"
    }
}

internal fun tenantScope(tenantId: TenantId): TransactionScope = TransactionScope.Tenant(tenantId)
