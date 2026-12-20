package io.github.pt9912.openiam.blf.catalog.snapshot

import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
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
import io.github.pt9912.openiam.blf.model.CorrelationIdForm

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
 * Scheitert die Policy am Laden ihres Stands, hängt eine eigene Transaktion nach Ende des Lesens das
 * Ereignis der Abweisung an (SPEC-041 i), SPEC-442).
 */
class SchemaQuery(
    private val unitOfWork: UnitOfWork,
    private val authorization: AuthorizationStep,
    private val registry: () -> TypeRegistry?,
    private val audit: AuditWriter,
    private val counters: CounterStore,
    private val readUnitOfWork: UnitOfWork = unitOfWork,
    private val maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
    private val correlationIds: CorrelationIdForm = CorrelationIdForm(),
) : SchemaQueryPort {
    init {
        if (maxAttempts < 1) {
            throw InitializationFailed(
                ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "TRANSACTION_MAX_ATTEMPTS",
            )
        }
    }

    override fun listTypes(context: SecurityContext): List<SchemaSnapshot> = read(context) { it.snapshots }

    override fun getType(context: SecurityContext, typeId: String): SchemaSnapshot? =
        read(context) { it.snapshot(typeId) }

    private fun <T> read(context: SecurityContext, answer: (TypeRegistry) -> T): T {
        val types = registry() ?: throw BlfException(ErrorCode.NOT_INITIALIZED)
        val tenantId = checkForm(context)
        authorize(tenantId, context)
        return answer(types)
    }

    private fun authorize(tenantId: TenantId, context: SecurityContext) {
        val scope = TransactionScope.Tenant(tenantId)
        try {
            attempts(scope, readUnitOfWork) { tx ->
                val caller = authorization.resolve(tx, context, LockMode.SHARED)
                authorization.authorize(tx, caller, listOf(Question(SCHEMA_READ, Resource(ResourceKind.TENANT, null))))
            }
        } catch (rejection: AuditedAuthorizationRejection) {
            attempts(scope, unitOfWork) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
                audit.append(tx, scope, listOf(rejection.event))
            }
            throw BlfException(rejection.code)
        }
    }

    private fun checkForm(context: SecurityContext): TenantId {
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        correlationIds.check(context.correlationId)
        return TenantId(tenant)
    }

    private fun attempts(scope: TransactionScope.Tenant, source: UnitOfWork, work: (Transaction) -> Unit) {
        var attempt = 1
        while (true) {
            try {
                source.execute(scope, work)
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
    }
}
