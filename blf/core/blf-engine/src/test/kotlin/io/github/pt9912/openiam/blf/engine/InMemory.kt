package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.util.UUID

/** Datenhaltung im Speicher: Schreibvorgänge einer Transaktion werden gemeinsam sichtbar oder gar nicht. */
class InMemoryState {
    val tenants = mutableSetOf<TenantId>()
    val objects = mutableMapOf<Triple<TenantId, String, UUID>, ObjectInstance>()
    val history = mutableListOf<Pair<TenantId, ObjectInstance>>()
    val outbox = mutableListOf<Pair<TenantId, OutboxEntry>>()
    val audit = mutableListOf<AuditEventDraft>()
    val participated = mutableListOf<Pair<TenantId, ObjectChange>>()
    val writes = mutableListOf<String>()

    fun snapshot(): Snapshot = Snapshot(
        objects.toMap(), history.toList(), outbox.toList(), audit.toList(), participated.toList(), writes.toList(),
    )

    fun restore(saved: Snapshot) {
        objects.clear()
        objects.putAll(saved.objects)
        history.clear()
        history.addAll(saved.history)
        outbox.clear()
        outbox.addAll(saved.outbox)
        audit.clear()
        audit.addAll(saved.audit)
        participated.clear()
        participated.addAll(saved.participated)
        writes.clear()
        writes.addAll(saved.writes)
    }

    class Snapshot(
        val objects: Map<Triple<TenantId, String, UUID>, ObjectInstance>,
        val history: List<Pair<TenantId, ObjectInstance>>,
        val outbox: List<Pair<TenantId, OutboxEntry>>,
        val audit: List<AuditEventDraft>,
        val participated: List<Pair<TenantId, ObjectChange>>,
        val writes: List<String>,
    )
}

class InMemoryUnitOfWork(private val state: InMemoryState) : UnitOfWork {
    var conflictsBeforeSuccess = 0
    var attempts = 0

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        attempts++
        if (conflictsBeforeSuccess > 0) {
            conflictsBeforeSuccess--
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        val saved = state.snapshot()
        try {
            return work(object : Transaction {
                override val scope = scope
            })
        } catch (failure: Throwable) {
            state.restore(saved)
            throw failure
        }
    }
}

class InMemoryObjects(private val state: InMemoryState) : ObjectStore {
    override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
        state.objects[Triple(tenantId, typeId, objectId)]

    override fun insert(tx: Transaction, tenantId: TenantId, instance: ObjectInstance) {
        state.objects[Triple(tenantId, instance.typeId, instance.objectId)] = instance
        state.history += tenantId to instance
        state.writes += "object"
    }

    override fun update(tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long): Boolean {
        val key = Triple(tenantId, instance.typeId, instance.objectId)
        if (state.objects[key]?.version != expectedVersion) return false
        state.objects[key] = instance
        state.history += tenantId to instance
        state.writes += "object"
        return true
    }
}

class InMemoryOutbox(private val state: InMemoryState) : OutboxStore {
    var failWith: RuntimeException? = null

    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        failWith?.let { throw it }
        state.outbox += tenantId to entry
        state.writes += "outbox"
    }
}

class InMemoryAudit(private val state: InMemoryState) : AuditWriter {
    var failWith: RuntimeException? = null

    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        failWith?.let { throw it }
        state.audit += events
        state.writes += "audit"
    }
}

class RecordingParticipant(private val state: InMemoryState) : MutationParticipant {
    override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
        changes.forEach { state.participated += tenantId to it }
        state.writes += "participant"
    }
}

/** Erlaubt eine Aktion, wenn `permissions` sie nennt; ein unbekannter Mandant ist `TENANT_UNKNOWN`. */
class PermissionAuthorization(private val state: InMemoryState) : AuthorizationStep {
    val questions = mutableListOf<Question>()

    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
        val tenantId = TenantId(context.tenantId!!)
        if (tenantId !in state.tenants) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        return Caller(
            tenantId,
            Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )
    }

    override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
        this.questions += questions
        return questions.map {
            if (it.action !in caller.call.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }
}
