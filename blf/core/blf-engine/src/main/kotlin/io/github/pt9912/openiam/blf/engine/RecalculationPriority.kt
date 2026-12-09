package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStoreStands
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.Effect

internal class RecalculationPriority(private val store: RecalculationStoreStands) {
    fun eligible(
        tx: Transaction,
        job: RecalculationJob,
        active: List<LoadedStand>,
        pinned: LoadedStand,
    ): Set<String> {
        val activePackage = active.singleOrNull { it.stand.packageId == job.ruleVersion.packageId }
        val candidates = activePackage.calculatedAttributes(job.typeId).intersect(pinned.calculatedAttributes(job.typeId))
        return pending(tx, job, pinned.stand.sequence, candidates)
    }

    /** Die Objektsperre schützt erneute Auswahl und Fortschreibung auch beim ersten Marker. */
    fun record(tx: Transaction, job: RecalculationJob, sequence: Long, attributes: Set<String>) {
        if (attributes.isEmpty()) return
        if (pending(tx, job, sequence, attributes) != attributes) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        store.recordCompletedSequence(tx, job.tenantId, job.objectId, job.ruleVersion.packageId, attributes, sequence)
    }

    private fun pending(
        tx: Transaction,
        job: RecalculationJob,
        sequence: Long,
        attributes: Set<String>,
    ): Set<String> {
        if (attributes.isEmpty()) return attributes
        val completed = store.completedSequences(tx, job.tenantId, job.objectId, job.ruleVersion.packageId)
        return attributes.filterTo(mutableSetOf()) { attribute -> completed[attribute]?.let { it <= sequence } ?: true }
    }

    private fun LoadedStand?.calculatedAttributes(typeId: String): Set<String> = this?.rules.orEmpty()
        .filter { it.typeId == typeId }
        .mapNotNullTo(mutableSetOf()) { (it.effect as? Effect.SetCalculated)?.attributeId }
}
