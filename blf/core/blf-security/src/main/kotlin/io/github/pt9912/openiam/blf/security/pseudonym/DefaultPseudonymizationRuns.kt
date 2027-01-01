package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPage
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPort
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.Sha256
import java.util.UUID

/** Mandantengebundene Sicht auf die Läufe und Wiederaufnahme aus der Quarantäne (SPEC-484). */
class DefaultPseudonymizationRuns(
    private val unit: UnitOfWork,
    private val auth: AuthorizationStep,
    private val counters: CounterStore,
    private val audit: AuditWriter,
    clock: Clock,
    private val ledger: CommandLedger,
    records: RecordStore,
    private val initialized: () -> Boolean,
    private val ids: CorrelationIdForm,
) : PseudonymizationRunPort {
    private val clock = clock
    private val jobs = PseudonymizationJobs(records)
    private val events = RunEvents(audit, clock)
    private val barrier = ActivityBarrier(FrameworkLog(null, clock, DefaultPseudonymizationRuns::class.java.name))

    override fun list(context: SecurityContext, cursor: String?, limit: Int?): PseudonymizationRunPage =
        call(context) { tx, caller ->
            val size = limit ?: DEFAULT_LIMIT
            if (size !in 1..MAX_LIMIT) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
            allow(tx, caller, listOf(READ))
            val position = RunCursor(caller.tenantId)
            val page = jobs.page(tx, caller.tenantId, position.decode(cursor), size)
            val items = page.records.map(Record::runView)
            PseudonymizationRunPage(items, page.next?.let { position.encode(items.last().runId) })
        }

    override fun read(context: SecurityContext, runId: UUID): PseudonymizationRunView = call(context) { tx, caller ->
        allow(tx, caller, listOf(READ))
        (jobs.read(tx, caller.tenantId, runId) ?: throw BlfException(ErrorCode.OBJECT_NOT_FOUND)).runView()
    }

    override fun resume(context: SecurityContext, runId: UUID, commandId: String) {
        try {
            resumeOnce(context, runId, commandId)
        } catch (_: Repeated) {
            // Die Prüfung der Wiederholung hat ihre Lesetransaktion zurückgesetzt.
        }
    }

    private fun resumeOnce(context: SecurityContext, runId: UUID, commandId: String) {
        call(context, "PseudonymizationRunPort.resume") { tx, caller ->
            if (!COMMAND_ID.matches(commandId)) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
            val tenant = caller.tenantId
            val actor = Actor(caller.principal.issuer, caller.principal.principalId)
            val key = CommandKey(
                tenant, CommandCaller.Principal(actor.issuer, actor.principalId),
                "PseudonymizationRunPort.resume", commandId,
            )
            val digest = Sha256.hex(CanonicalJson.writeCommand(mapOf("runId" to runId.toString())))
            val replay = ledger.lookup(tx, key) { digest }
            try {
                allow(tx, caller, replay?.questions ?: listOf(RESUME))
            } catch (denied: BlfException) {
                if (denied.code != ErrorCode.ACCESS_DENIED || denied is AuditedAuthorizationRejection) throw denied
                val draft = events.rejected(tenant, runId, actor, context.correlationId)
                throw AuditedAuthorizationRejection(denied.code, draft)
            }
            if (replay != null) throw Repeated()
            val row = jobs.read(tx, tenant, runId, LockMode.EXCLUSIVE) ?: throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
            resume(tx, tenant, row)
            ledger.record(tx, key, CommandDigest(digest),
                CommandReplay(listOf(RESUME), CanonicalJson.write(runId.toString())),
                emptyList(),
            )
            events.resume(tx, tenant, runId, actor, context.correlationId, row)
        }
    }

    private fun resume(tx: Transaction, tenant: TenantId, row: Record) {
        if (row.runView().status != PseudonymizationRunStatus.QUARANTINED) {
            throw BlfException(ErrorCode.PSEUDONYMIZATION_RUN_STATE_INVALID)
        }
        val changes = mapOf(
            "status" to TypedValue.Text(PseudonymizationRunStatus.PENDING.name),
            "opened_count" to null, "attempts" to TypedValue.Integer(0),
            "next_run_at" to RecordValue.DateTime(clock.now()),
        )
        if (!jobs.update(tx, tenant, row, changes)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

    private fun allow(tx: Transaction, caller: Caller, questions: List<Question>) {
        val decisions = auth.authorize(tx, caller, questions)
        if (decisions.size != questions.size || decisions.any { it.outcome != PolicyDecision.Outcome.ALLOW }) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
    }

    /** Allein eine ändernde Operation nennt [change] (SPEC-401 Nr. 3 d)). */
    private fun <T> call(
        context: SecurityContext, change: String? = null, block: (Transaction, Caller) -> T,
    ): T {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        change?.let { barrier.check(it, context) }
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        ids.check(context.correlationId)
        val scope = TransactionScope.Tenant(TenantId(tenant))
        return attempt(scope) { tx ->
            counters.lock(tx, scope.tenantId, CounterKey.Rights, CounterMode.SHARED)
            val caller = auth.resolve(tx, context, LockMode.SHARED)
            block(tx, caller)
        }
    }

    private fun <T> attempt(scope: TransactionScope.Tenant, block: (Transaction) -> T): T {
        repeat(MAX_ATTEMPTS) { attempt ->
            try {
                return unit.execute(scope, block)
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt + 1 == MAX_ATTEMPTS) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
            } catch (failure: AuditedAuthorizationRejection) {
                recordRejection(scope, failure)
                throw BlfException(failure.code)
            }
        }
        error("Positive Zahl der Transaktionsversuche")
    }

    private fun recordRejection(scope: TransactionScope.Tenant, failure: AuditedAuthorizationRejection) {
        try {
            attempt(scope) { tx ->
                counters.lock(tx, scope.tenantId, CounterKey.Rights, CounterMode.SHARED)
                audit.append(tx, scope, listOf(failure.event))
            }
        } catch (_: BlfException) {
            log.log(System.Logger.Level.ERROR, "Abweisung ohne Audit: {0}", failure.code.name)
            throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
    }

    private class Repeated : RuntimeException(null, null, false, false)

    private companion object {
        val log = System.getLogger(DefaultPseudonymizationRuns::class.java.name)
        const val DEFAULT_LIMIT = 100
        const val MAX_LIMIT = 1000
        const val MAX_ATTEMPTS = 5
        val COMMAND_ID = Regex("[A-Za-z0-9_.:-]{1,128}")
        val READ = Question("pseudonymization.run.read", Resource(ResourceKind.TENANT, null))
        val RESUME = Question("pseudonymization.run.resume", Resource(ResourceKind.TENANT, null))
    }
}

/** Die Position ist an Port und Mandant gebunden, wie die Prozessseite nach SPEC-288. */
private class RunCursor(tenant: TenantId) {
    private val fingerprint = Sha256.hex(CanonicalJson.bytes(listOf("PseudonymizationRunPort.list", tenant.value)))

    fun encode(id: UUID): String = "$id.$fingerprint"

    fun decode(encoded: String?): UUID? {
        if (encoded == null) return null
        val id = runCatching { UUID.fromString(encoded.substringBefore('.')) }.getOrNull()
        if (id == null || encode(id) != encoded) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        return id
    }
}
