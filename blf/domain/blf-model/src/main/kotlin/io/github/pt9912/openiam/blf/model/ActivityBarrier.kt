package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkScope

/**
 * Weist einen ändernden Portaufruf aus dem [ActivityExecutionContext] mit `ACCESS_DENIED` ab und meldet `operation`,
 * `code` und den Geltungsraum an [log], ohne Inhalt der Eingabe (SPEC-401 Nr. 3 d), SPEC-128).
 *
 * Kopplung: Der Aufrufer ruft [check] unmittelbar nach seiner Bereitschaftsprüfung auf und vor jeder anderen.
 */
class ActivityBarrier(private val log: FrameworkLog) {
    /** Vor der Prüfung der Eingabe steht kein Geltungsraum fest. */
    fun check(operation: String) = check(operation, emptyMap())

    fun check(operation: String, scope: TransactionScope) = check(operation, FrameworkLog.scopeFields(scope))

    /** `ALL_TENANTS` führt kein Feld zum Geltungsraum. */
    fun check(operation: String, scope: WorkScope) = when (scope) {
        is WorkScope.Tenant -> check(operation, TransactionScope.Tenant(scope.tenantId))
        WorkScope.Installation -> check(operation, TransactionScope.Installation)
        WorkScope.AllTenants -> check(operation)
    }

    /** Eine Mandantenangabe außerhalb ihrer Form steht nicht im Log. */
    fun check(operation: String, context: SecurityContext) {
        val tenant = context.tenantId?.takeIf(TenantId::isValid) ?: return check(operation)
        check(operation, TransactionScope.Tenant(TenantId(tenant)))
    }

    private fun check(operation: String, scope: Map<String, String>) {
        if (!ActivityExecutionContext.isActive()) return
        val code = ErrorCode.ACCESS_DENIED
        log.log(
            LogLevel.WARN, "Aufruf aus einer Activity abgewiesen",
            scope + ("operation" to operation) + ("code" to code.name),
        )
        throw BlfException(code)
    }
}
