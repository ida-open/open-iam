package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.UndeterminedValue

/** Führt die Vermerke der Berechnung mit den beitragenden Aufträgen (SPEC-386 Nr. 9 a)). */
internal class RecalculationBlockNotes(
    private val jobs: RecalculationStore,
    private val access: RecalculationBlockAccess,
    private val clock: Clock,
) {
    /** Legt den Vermerk für [attribute] mit [job] als erstem beitragenden Auftrag an. */
    fun add(
        tx: Transaction, job: RecalculationJob, before: ObjectInstance, attribute: String,
        inputs: RecalculationInputs, causes: CauseSet,
    ) {
        val baseline = before.properties[attribute].takeUnless { it == UndeterminedValue }
        val block = PortableRecalculationBlock(RecalculationBlockKey(job.tenantId, job.objectId, attribute), baseline,
            if (causes.unknown) inputs.all() else inputs.open(), causes,
            listOf(RecalculationBlockJob(job.jobId, job.causes)), clock.now(), 1)
        if (!access.put(tx, job.tenantId, block, null)) changed()
    }

    /**
     * Ergänzt [block] um [job], wenn der Auftrag noch nicht beitrug oder inzwischen weitere Urheber trägt, und liefert
     * die Urheber, um die er die Urhebermenge des Attributs ergänzt; sonst bleibt der Vermerk, und es fehlen Urheber.
     * Eine Eingabe, die der Auftrag änderte, gilt nicht mehr als neu geschrieben.
     */
    fun extend(
        tx: Transaction, job: RecalculationJob, block: PortableRecalculationBlock, inputs: RecalculationInputs,
        causes: CauseSet,
    ): CauseSet? {
        val known = block.jobs.firstOrNull { it.jobId == job.jobId }
        val supplement = (if (known == null) job.causes else further(job.causes, known.causes)) ?: return null
        val united = merge(causes, listOf(block.causes))
        val entry = RecalculationBlockJob(job.jobId,
            if (known == null) job.causes else merge(known.causes, listOf(supplement)))
        val entries = if (known == null) block.jobs + entry else block.jobs.map { if (it == known) entry else it }
        val next = block.copy(inputs = inputs(block, inputs, united.unknown), causes = united, jobs = entries,
            version = block.version + 1)
        if (!access.put(tx, job.tenantId, next, block.version)) changed()
        return supplement
    }

    fun remove(tx: Transaction, job: RecalculationJob, block: PortableRecalculationBlock) {
        if (!jobs.removeBlock(tx, job.tenantId, job.objectId, block.key.attributeId, block.version)) changed()
    }

    private fun inputs(
        block: PortableRecalculationBlock, inputs: RecalculationInputs, unknown: Boolean,
    ): List<RecalculationBlockInput> {
        val open = inputs.open()
        val read = if (unknown) inputs.all() else open
        val kept = block.inputs.map { old ->
            old.copy(rewritten = false).takeIf { it in open } ?: old
        }
        return (kept + read).distinctBy { it.copy(rewritten = false) }
    }

    /** Die Handelnden und `unknown` aus [now], die [then] nicht trägt; ohne solche fehlt das Ergebnis. */
    private fun further(now: CauseSet, then: CauseSet): CauseSet? {
        val actors = now.actors - then.actors
        val unknown = now.unknown && !then.unknown
        return if (actors.isEmpty() && !unknown) null else CauseSet.of(now.origins, actors, unknown)
    }

    private fun changed(): Nothing = throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
}
