package io.github.pt9912.openiam.blf.catalog.snapshot

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaQueryPort
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry

/**
 * Umsetzung von [SchemaQueryPort] über der Typregistratur (SPEC-255 Nr. 5). [registry] liefert die Registratur, sobald
 * die Initialisierung sie gebildet hat, vorher `null`; dann weist jede Operation als Erstes mit `NOT_INITIALIZED` ab,
 * vor Mandantenkontext und jedem Zugriff auf die Datenhaltung.
 *
 * Beide Operationen verlangen `schema.read` mandantenweit, Deny-by-default, und ändern nichts. Ein unbekannter Typ
 * ergibt `null`, nachdem die Berechtigung bestanden hat; eine Abweisung der Berechtigung hängt nicht davon ab, ob der
 * Typ besteht. Nach einem Konflikt läuft die Transaktion erneut, insgesamt höchstens [maxAttempts] Ausführungen;
 * nach der letzten und bei `UNAVAILABLE` ist das Ergebnis `PERSISTENCE_UNAVAILABLE` (SPEC-441 Nr. 2 e)).
 *
 * Grenze: ohne Audit-Ereignis.
 */
class SchemaQuery(
    private val unitOfWork: UnitOfWork,
    private val authorization: AuthorizationStep,
    private val registry: () -> TypeRegistry?,
    private val maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
) : SchemaQueryPort {
    init {
        require(maxAttempts >= 1) { "maxAttempts ist mindestens 1 (SPEC-445)" }
    }

    override fun listTypes(context: SecurityContext): List<SchemaSnapshot> = read(context) { it.snapshots }

    override fun getType(context: SecurityContext, typeId: String): SchemaSnapshot? =
        read(context) { it.snapshot(typeId) }

    private fun <T> read(context: SecurityContext, answer: (TypeRegistry) -> T): T {
        val types = registry() ?: throw BlfException(ErrorCode.NOT_INITIALIZED)
        val tenantId = checkForm(context)
        attempts(tenantId) { tx ->
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            authorization.authorize(tx, caller, listOf(Question(SCHEMA_READ, Resource(ResourceKind.TENANT, null))))
        }
        return answer(types)
    }

    private fun checkForm(context: SecurityContext): TenantId {
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        if (!CORRELATION_ID.matches(context.correlationId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "correlationId hat nicht die Form nach SPEC-042 h)")
        }
        return TenantId(tenant)
    }

    private fun attempts(tenantId: TenantId, work: (Transaction) -> Unit) {
        var attempt = 1
        while (true) {
            try {
                unitOfWork.execute(TransactionScope.Tenant(tenantId), work)
                return
            } catch (failed: TransactionFailed) {
                if (failed.kind != TransactionFailed.Kind.CONFLICT || attempt >= maxAttempts) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                attempt++
            }
        }
    }

    companion object {
        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5
        private const val SCHEMA_READ = "schema.read"
        private val CORRELATION_ID = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
    }
}
