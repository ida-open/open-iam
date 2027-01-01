package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditReidentification
import io.github.pt9912.openiam.blf.api.AuditReidentificationPhase
import io.github.pt9912.openiam.blf.api.AuditReidentificationPurpose
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.FrameworkLog
import java.time.Duration
import java.util.UUID

/** Bindet Rechte, Freigabe und Nachweis an dieselbe Transaktion. Fachliche Abweisungen dürfen EXPIRED festschreiben. */
internal class GrantTransactions(
    private val unit: UnitOfWork,
    private val auth: AuthorizationStep,
    private val objects: ObjectStore,
    private val people: PrincipalIdentity?,
    private val counters: CounterStore,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val ledger: CommandLedger,
    private val grants: GrantRecords,
    private val ttl: Duration,
    private val initialized: () -> Boolean,
    private val ids: CorrelationIdForm,
    private val metrics: ObservabilityPort?,
) {
    private val barrier = ActivityBarrier(FrameworkLog(metrics, clock, DefaultReidentification::class.java.name))

    /** Zugang nach [enter]; [run] verlangt ihn, damit keine Operation die Prüfungen davor auslässt. */
    class Entry internal constructor(val context: SecurityContext)

    /**
     * Bereitschaft und Ausführungskontext einer Activity vor jeder Lesung der Eingabe. Auch das Lesen einer Freigabe
     * ist ändernd, weil es `EXPIRED` festschreibt (SPEC-401 Nr. 3 d)).
     */
    fun enter(operation: String, context: SecurityContext): Entry {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        barrier.check("ReidentificationPort.$operation", context)
        return Entry(context)
    }

    fun <T> run(
        entry: Entry,
        phase: AuditReidentificationPhase?,
        command: String? = null,
        work: (GrantSession) -> T,
    ): T {
        val context = entry.context
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        ids.check(context.correlationId)
        val scope = TransactionScope.Tenant(TenantId(tenant))
        val response = rollbackReplay(scope) { tx ->
            counters.lock(tx, scope.tenantId, CounterKey.Rights, CounterMode.SHARED)
            val caller = auth.resolve(tx, context, LockMode.SHARED)
            if (command != null && !COMMAND_ID.matches(command)) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
            val principal = Actor(caller.principal.issuer, caller.principal.principalId)
            val actor = people?.actorRecord(tx, caller.tenantId, principal, caller.call.time)
                ?: ActorRecord(principal.issuer, principal.principalId)
            val rights = GrantRights(tx, objects, auth, people, caller, actor)
            val session = GrantSession(tx, rights, grants, clock, ttl, ledger)
            val result = try {
                Result.success(work(session))
            } catch (failure: BlfException) {
                if (failure.code !in REJECTIONS) throw failure
                Result.failure(failure)
            }
            val grant = session.grant
            if (phase != null && grant != null && !session.replay) {
                val failure = result.exceptionOrNull() as BlfException?
                val event = event(context, grant, phase, failure?.code)
                audit.append(tx, scope, listOf(event))
            }
            GrantResponse(result, grant?.purpose, session.replay)
        }
        if (phase == AuditReidentificationPhase.EXECUTED && response.purpose != null) {
            runCatching { metrics?.count("blf.reidentification.count", 1, mapOf("purpose" to response.purpose.name)) }
        }
        return response.result.getOrThrow()
    }

    /** Bei einer Wiederholung verlässt allein die erneut autorisierte Antwort die zurückgesetzte Transaktion. */
    private fun <T> rollbackReplay(
        scope: TransactionScope.Tenant, work: (Transaction) -> GrantResponse<T>,
    ): GrantResponse<T> {
        var replayed: GrantResponse<T>? = null
        return try {
            attempt(scope) { tx ->
                val response = work(tx)
                if (response.replay) {
                    replayed = response
                    throw Rechecked()
                }
                response
            }
        } catch (_: Rechecked) {
            checkNotNull(replayed)
        }
    }

    private class Rechecked : RuntimeException(null, null, false, false)

    private fun <T> attempt(scope: TransactionScope.Tenant, work: (Transaction) -> T): T {
        var attempts = 0
        while (true) {
            try {
                return unit.execute(scope, work)
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || ++attempts >= MAX_ATTEMPTS) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
            } catch (failure: AuditedAuthorizationRejection) {
                attempt(scope) { audit.append(it, scope, listOf(failure.event)) }
                throw BlfException(failure.code)
            }
        }
    }

    private fun event(
        context: SecurityContext, grant: ReidentificationGrant, phase: AuditReidentificationPhase, error: ErrorCode?,
    ) = AuditEventDraft(
        tenantId = grant.tenantId, auditId = UUID.randomUUID(), actor = Actor(context.issuer, context.principalId),
        action = "REIDENTIFICATION",
        objectRef = ObjectRef("OBJECT", grant.objectRef.typeId, grant.objectRef.id.toString(), null),
        occurredAt = clock.now(), correlationId = context.correlationId,
        outcome = if (error == null) "EXECUTED" else "REJECTED", reasonCode = error?.name,
        reidentification = AuditReidentification(
            phase, AuditReidentificationPurpose.valueOf(grant.purpose.name), grant.attributeIds, grant.grantId,
        ),
    )

    private class GrantResponse<T>(val result: Result<T>, val purpose: ReidentificationPurpose?, val replay: Boolean)

    private companion object {
        const val MAX_ATTEMPTS = 3
        val COMMAND_ID = Regex("[A-Za-z0-9_.:-]{1,128}")
        val REJECTIONS = setOf(
            ErrorCode.ACCESS_DENIED, ErrorCode.REIDENTIFICATION_GRANT_INVALID, ErrorCode.REIDENTIFICATION_DENIED,
            ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, ErrorCode.OBJECT_NOT_FOUND, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
            ErrorCode.IDENTITY_CONTEXT_MISSING, ErrorCode.SCHEMA_VALIDATION_FAILED,
        )
    }
}
