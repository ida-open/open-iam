package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

private data class ActivationKey(val packageId: String, val sequence: Long, val typeId: String)

private fun ActivationJob.key() = ActivationKey(packageId, sequence, typeId)

private val UNATTACHED_PAGING =
    Paging(Defect.UNATTACHED_IGNORES_AFTER, Defect.UNATTACHED_AFTER_INCLUSIVE, Defect.UNATTACHED_IGNORES_LIMIT)

/** Ordnung der offenen Urheber im Speicher: `changeId`, `objectId`, dann die Felder der Eingabe. */
private val causeOrder = Comparator<OpenCauseKey> { left, right ->
    val ids = listOf(
        unsignedUuidOrder.compare(left.changeId, right.changeId),
        unsignedUuidOrder.compare(left.objectId, right.objectId),
        compareValues(left.attributeId, right.attributeId),
        compareValues(left.relationTypeId, right.relationTypeId),
    )
    ids.firstOrNull { it != 0 } ?: when {
        left.targetId == null || right.targetId == null -> compareValues(left.targetId, right.targetId)
        else -> unsignedUuidOrder.compare(left.targetId, right.targetId)
    }
}

/**
 * Aktivierungsaufträge, offene Urheber und `eraseTenant` des `RecalculationStore` im Speicher. `eraseTenant` zählt eine
 * Zeile jeder der vier Arten (Auftrag, Aktivierungsauftrag, offener Urheber, Vermerk) als einen Datensatz.
 */
class MemoryRecalculationStoreInputs(private val defect: Defect?) : RecalculationStoreInputs {
    private fun activationKey(tenantId: TenantId, activation: ActivationJob) =
        Key("activation", tenantId.value, activation.key())

    private fun activations(tx: Transaction, tenantId: TenantId, ignoreTenant: Boolean) =
        tx.memory().entries("activation").entries.filter { it.key.tenantMatches(tenantId, ignoreTenant) }
            .map { it.key to it.value as ActivationJob }

    private fun causes(tx: Transaction, tenantId: TenantId, ignoreTenant: Boolean) =
        tx.memory().entries("opencause").entries.filter { it.key.tenantMatches(tenantId, ignoreTenant) }
            .map { it.key to it.value as OpenInputCause }

    override fun insertActivation(tx: Transaction, tenantId: TenantId, activation: ActivationJob) {
        tx.checkScope(defect, tenantId)
        checkArgumentTenant(defect, tenantId, activation.tenantId)
        val key = activationKey(tenantId, activation)
        if (tx.memory().get(key) != null && defect != Defect.ACTIVATION_DUPLICATE_OVERWRITES) return
        tx.memory().put(key, activation)
    }

    override fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob> {
        tx.checkScope(defect, tenantId)
        return activations(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
            .filter { defect == Defect.ACTIVATIONS_INCLUDE_COMPLETED || !it.completed }
    }

    override fun updateActivation(
        tx: Transaction,
        tenantId: TenantId,
        activation: ActivationJob,
        expectedVersion: Long,
    ): Boolean {
        tx.checkScope(defect, tenantId)
        checkArgumentTenant(defect, tenantId, activation.tenantId)
        val own = activations(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
        val byType = defect == Defect.ACTIVATION_UPDATE_IGNORES_SEQUENCE
        val stored = own.sortedBy { it.second.sequence }.firstOrNull {
            if (byType) it.second.typeId == activation.typeId else it.second.key() == activation.key()
        } ?: return false
        if (stored.second.version != expectedVersion && defect != Defect.ACTIVATION_STALE_ACCEPTED) return false
        tx.memory().put(stored.first, activation)
        if (defect == Defect.ACTIVATION_UPDATE_IGNORES_TYPE) {
            own.filter { it.second.packageId == activation.packageId && it.second.sequence == activation.sequence }
                .forEach { (key, other) -> tx.memory().put(key, activation.copy(typeId = other.typeId)) }
        }
        return true
    }

    override fun addOpenCause(tx: Transaction, tenantId: TenantId, cause: OpenInputCause) {
        tx.checkScope(defect, tenantId)
        checkArgumentTenant(defect, tenantId, cause.tenantId)
        tx.memory().put(Key("opencause", tenantId.value, cause.key()), cause)
    }

    override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> {
        tx.checkScope(defect, tenantId)
        val wanted = if (defect == Defect.OPEN_CAUSES_FIRST_OBJECT_ONLY) objectIds.take(1) else objectIds
        return causes(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
            .filter { defect == Defect.OPEN_CAUSES_IGNORES_OBJECTS || it.objectId in wanted }
            .sortedWith { left, right -> causeOrder.compare(left.key(), right.key()) }
    }

    override fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID) {
        tx.checkScope(defect, tenantId)
        causes(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
            .filter { defect == Defect.REMOVE_OPEN_CAUSES_ALL_OBJECTS || it.second.objectId == objectId }
            .forEach { tx.memory().remove(it.first) }
    }

    override fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>) {
        tx.checkScope(defect, tenantId)
        causes(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
            .filter { defect == Defect.ATTACH_IGNORES_CHANGE || it.second.changeId == changeId }
            .filter { defect == Defect.ATTACH_OVERWRITES || it.second.jobs == null }
            .forEach { (key, cause) ->
                if (jobIds.isEmpty() && defect != Defect.ATTACH_EMPTY_KEEPS_ENTRY) tx.memory().remove(key)
                else tx.memory().put(key, cause.copy(jobs = jobIds))
            }
    }

    override fun unattachedCauses(
        tx: Transaction,
        tenantId: TenantId,
        after: OpenInputCause?,
        limit: Int,
    ): List<OpenInputCause> {
        tx.checkScope(defect, tenantId)
        return causes(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
            .filter { defect == Defect.UNATTACHED_INCLUDES_ATTACHED || it.jobs == null }
            .pageAfter(OpenInputCause::key, causeOrder, after?.key(), limit, defect, UNATTACHED_PAGING)
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        tx.checkScope(defect, tenantId)
        val kinds = if (defect == Defect.ERASE_KEEPS_SIDE_RECORDS) listOf("job") else listOf(
            "job", "activation", "opencause", "block",
        )
        val own = kinds.flatMap { kind ->
            tx.memory().entries(kind).keys.filter { it.tenantMatches(tenantId, defect == Defect.IGNORES_TENANT_WRITE) }
        }
        val removed = if (defect == Defect.ERASE_IGNORES_LIMIT) own else own.take(limit)
        removed.forEach { tx.memory().remove(it) }
        return if (defect == Defect.ERASE_COUNT_IS_LIMIT) limit else removed.size
    }
}
