package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import java.util.UUID

/** Prüft vor der Wiederanwendung den gesperrten Bestand. Auch die Probe eines vorhandenen Objekts rollt zurück. */
internal class ReplaySubjectBinding(
    private val work: UnitOfWork,
    private val tenants: TenantRegistry,
    private val objects: ObjectStore,
    private val counters: CounterStore,
    private val participants: List<MutationParticipant>,
    snapshots: Collection<SchemaSnapshot>,
) {
    private val types = snapshots.map { it.typeId }.toSet()
    private val relations = snapshots.flatMap { it.relationDefinitions }.map { it.relationId }.toSet()

    fun applicable(entry: DeletionEntry): Boolean {
        val scope = TransactionScope.Tenant(entry.tenantId)
        val id = entry.objectId
        repeat(ObjectComponent.TRANSACTION_MAX_ATTEMPTS) {
            try {
                val type = id?.let { work.execute(scope) { tx -> objects.typeOf(tx, entry.tenantId, id) } }
                work.execute(scope) { tx ->
                    counters.lock(tx, entry.tenantId, CounterKey.Rights, CounterMode.EXCLUSIVE)
                    val tenant = tenants.find(tx, entry.tenantId, LockMode.SHARED)
                    if (tenant == null || tenant.state == TenantState.DELETED) throw Probe(false)
                    if (id == null) throw Probe(true)
                    checkObject(tx, entry.tenantId, id, type)
                }
            } catch (done: Probe) {
                return done.applicable
            } catch (failed: TransactionFailed) {
                if (failed.kind != TransactionFailed.Kind.CONFLICT) throw unavailable(failed)
            }
        }
        throw unavailable(null)
    }

    private fun checkObject(tx: Transaction, tenant: TenantId, id: UUID, planned: String?): Nothing {
        val targets = MutationTargets(planned, deletesObject = true)
        participants.forEach { it.lock(tx, tenant, targets) }
        if (planned != null) {
            val references = listOf(MutationObjectReference(planned, id))
            participants.forEach { it.lockBeforeObjects(tx, tenant, references) }
        }
        val subject = objects.lockReplaySubject(tx, tenant, id) ?: throw Probe(false)
        if (subject.typeId != planned) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        requireRegistered(tenant, subject)
        throw Probe(true)
    }

    private fun requireRegistered(tenant: TenantId, subject: ReplaySubject) {
        val missing = if (subject.typeId !in types) subject.typeId else
            subject.relationTypeIds.sorted().firstOrNull { it !in relations }
        if (missing != null) throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, parameter = missing, tenantId = tenant)
    }

    private fun unavailable(cause: Throwable?): InitializationFailed =
        InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE).also { it.initCause(cause) }

    private class Probe(val applicable: Boolean) : RuntimeException(null, null, false, false)
}
