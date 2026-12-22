package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.UndeterminedValue

/**
 * Prüft das vorgesehene Rückschreiben mit den Urhebern des Auftrags, der offenen Einträge seiner gelesenen Eingaben
 * und der Vermerke (SPEC-386 Nr. 8 b), Nr. 9 a)). Zuerst prüft sie die Attribute ohne Vermerk gemeinsam, danach jedes
 * mit Vermerk für sich, je gegen den bis dahin angenommenen Stand; für ein Attribut mit Vermerk ist `baseline` der
 * Wert vorher (Nr. 4 f)).
 */
internal class RecalculationRightCheck(
    private val guard: RightsChangeGuard,
    private val jobs: RecalculationStore,
    private val clock: Clock,
) {
    private val blockAccess = RecalculationBlockAccess(jobs)
    private val notes = RecalculationBlockNotes(jobs, blockAccess, clock)

    /**
     * [supplements] nennt je weiterhin gehaltenem Attribut die Urheber, um die ein neu beitragender Auftrag seine
     * Urhebermenge ergänzt; die Urhebermengen der Attribute in [written] bildet das Rückschreiben.
     */
    internal data class Decision(
        val causes: CauseSet, val changed: ObjectInstance?, val reason: ErrorCode?, val written: Set<String>,
        val supplements: Map<String, CauseSet>,
    )

    /** Diese gleich gebliebenen Ergebnispositionen stehen weiterhin unter einem Vermerk. */
    fun heldUnchanged(tx: Transaction, job: RecalculationJob, stored: ObjectInstance,
        attributes: Set<String>,
    ): Set<String> = if (attributes.isEmpty()) emptySet() else {
        blockAccess.of(tx, job.tenantId, stored.id).map { it.key.attributeId }.toSet().intersect(attributes)
    }

    /** Je Vermerk des Objekts ein Handle und eines für die Attribute ohne Vermerk (SPEC-388 Nr. 1 a)). */
    fun open(tx: Transaction, job: RecalculationJob): List<RightsChangeHandle> {
        val blocks = blockAccess.of(tx, job.tenantId, job.objectId).size
        return List(blocks + 1) { LoadRejections.model { guard.open(tx, job.tenantId) } }
    }

    fun check(
        tx: Transaction, job: RecalculationJob, handles: List<RightsChangeHandle>, before: ObjectInstance,
        after: ObjectInstance, prepared: RecalculationPreparation.Prepared,
    ): Decision {
        val inputs = RecalculationInputs.of(tx, jobs, job, prepared)
        val own = merge(job.causes, inputs.read.map { it.causes })
        val blocks = blockAccess.of(tx, job.tenantId, job.objectId)
        val run = Run(tx, job, handles.iterator(), blocks, own, inputs, before, after)
        val blocked = blocks.map { it.key.attributeId }.toSet()
        val free = prepared.relevant - blocked
        if (free.isNotEmpty()) run.checkFree(free, prepared.relevant)
        val computed = prepared.relevant + prepared.attributes
        blocks.filter { it.key.attributeId in computed }.sortedBy { it.key.attributeId }.forEach(run::checkBlocked)
        return run.decision(free, prepared)
    }

    /** Eine Berechnung mit dem Stand, den ihre Prüfungen bisher angenommen haben. */
    private inner class Run(
        private val tx: Transaction, private val job: RecalculationJob,
        private val handles: Iterator<RightsChangeHandle>, private val blocks: List<PortableRecalculationBlock>,
        private val own: CauseSet, private val inputs: RecalculationInputs,
        private val before: ObjectInstance, private val after: ObjectInstance,
    ) {
        private var accepted = blocks.fold(before) { state, block ->
            state.with(block.key.attributeId, block.baseline)
        }
        private val rejections = mutableListOf<ErrorCode>()
        private var freeRejected = false
        private val released = mutableSetOf<String>()
        private val retained = mutableListOf<PortableRecalculationBlock>()
        private val supplements = mutableMapOf<String, CauseSet>()
        private val evaluated = mutableSetOf<ActorRecord>()
        private val passedOver = mutableSetOf<ActorRecord>()

        fun checkFree(free: Set<String>, relevant: Set<String>) {
            val causes = merge(own, blocks.map { it.causes })
            val next = blocks.fold(after) { state, block -> state.with(block.key.attributeId, block.baseline) }
            val prior = accepted.takeUnless { inputs.createdHere(job, before, relevant, causes) }
            if (passes(prior, next, causes)) {
                accepted = next
                return
            }
            freeRejected = true
            for (attribute in free) notes.add(tx, job, before, attribute, inputs, causes)
        }

        fun checkBlocked(block: PortableRecalculationBlock) {
            val attribute = block.key.attributeId
            val value = after.properties[attribute]
            if (value == block.baseline) return release(block)
            val ends = block.inputs.isNotEmpty() && block.inputs.all { it.rewritten }
            val others = if (ends) blocks - block else blocks
            val next = accepted.with(attribute, value)
            val passes = passes(accepted, next, merge(own, others.map { it.causes }))
            if (passes && ends) {
                accepted = next
                return release(block)
            }
            retained += block
            if (!passes) notes.extend(tx, job, block, inputs, own)?.let { supplements[attribute] = it }
        }

        private fun release(block: PortableRecalculationBlock) {
            notes.remove(tx, job, block)
            released += block.key.attributeId
        }

        private fun passes(prior: ObjectInstance?, next: ObjectInstance, causes: CauseSet): Boolean {
            if (!handles.hasNext()) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            val actors = causes.actors.toList()
            val planned = PlannedChange(listOf(PlannedObjectChange(prior, next, emptyMap())), emptyList())
            val rights = RightsChange(clock.now(), RightsCheckContext.RECALCULATION_WRITE, causes.unknown, planned,
                emptyList(), emptyList(), emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null)
            return when (val verdict = guard.check(tx, handles.next(), rights, actors)) {
                is RightsCheck.Allow -> {
                    actors.forEachIndexed { index, actor ->
                        (if (index in verdict.evaluatedActorIndexes) evaluated else passedOver) += actor
                    }
                    true
                }
                is RightsCheck.Reject -> {
                    if (verdict.code !in HOLDING) throw BlfException(verdict.code)
                    rejections += verdict.code
                    false
                }
            }
        }

        fun decision(free: Set<String>, prepared: RecalculationPreparation.Prepared): Decision {
            val held = retained.map { it.key.attributeId }.toSet()
            val undetermined = held + if (freeRejected) free else emptySet()
            val base = if (freeRejected) after.copy(properties = before.properties) else after
            val values = released.fold(base) { state, attribute -> state.with(attribute, after.properties[attribute]) }
            val changed = undetermined.fold(values) { state, attribute -> state.with(attribute, UndeterminedValue) }
            val reason = when {
                ErrorCode.POLICY_LIMIT_EXCEEDED in rejections -> ErrorCode.POLICY_LIMIT_EXCEEDED
                undetermined.isNotEmpty() -> ErrorCode.OWN_ADVANTAGE_REJECTED
                else -> null
            }
            val written = if (freeRejected) free + released else prepared.attributes - held
            return Decision(causes(), changed.takeIf { it.properties != before.properties }, reason, written,
                supplements)
        }

        /** Geprüft ist ein Handelnder, den jede bestandene Prüfung mit ihm nennt, ohne eine Abweisung. */
        private fun causes(): CauseSet {
            val holding = if (freeRejected) blocks else retained
            val causes = merge(own, holding.map { it.causes })
            val checked = if (rejections.isEmpty()) evaluated - passedOver else emptySet()
            return CauseSet.of(causes.origins,
                causes.actors.map { if (it in checked) it.copy(checked = true) else it }.toSet(), causes.unknown)
        }
    }

    private companion object {
        /** Codes, nach denen das Attribut unbestimmt wird; jeder andere schreibt nichts (SPEC-386 Nr. 9 a) (3)). */
        val HOLDING = setOf(ErrorCode.OWN_ADVANTAGE_REJECTED, ErrorCode.POLICY_LIMIT_EXCEEDED)
    }
}

/** Stand mit [value] an [attribute]; ohne Wert trägt er das Attribut nicht. */
private fun ObjectInstance.with(attribute: String, value: ObjectValue?): ObjectInstance =
    copy(properties = if (value == null) properties - attribute else properties + (attribute to value))

internal fun merge(original: CauseSet, extra: List<CauseSet>): CauseSet = CauseSet.of(
    original.origins + extra.flatMap { it.origins }, original.actors + extra.flatMap { it.actors },
    original.unknown || extra.any { it.unknown },
)
