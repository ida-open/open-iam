package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.UndeterminedValue

/** Ergänzt offene Urheber der gelesenen Eingaben und prüft das vorgesehene Rückschreiben. */
internal class RecalculationRightCheck(
    private val guard: RightsChangeGuard,
    private val jobs: RecalculationStore,
    private val clock: Clock,
) {
    private val blockAccess = RecalculationBlockAccess(jobs)

    internal data class Decision(
        val causes: CauseSet, val changed: ObjectInstance?, val reason: ErrorCode?, val written: Set<String>,
    )

    /** Diese gleich gebliebenen Ergebnispositionen stehen weiterhin unter einem Vermerk. */
    fun heldUnchanged(tx: Transaction, job: RecalculationJob, stored: ObjectInstance,
        attributes: Set<String>,
    ): Set<String> = if (attributes.isEmpty()) emptySet() else {
        blockAccess.of(tx, job.tenantId, stored.id).map { it.key.attributeId }.toSet().intersect(attributes)
    }

    fun open(tx: Transaction, job: RecalculationJob): RightsChangeHandle =
        LoadRejections.model { guard.open(tx, job.tenantId) }

    fun check(
        tx: Transaction, job: RecalculationJob, handle: RightsChangeHandle, before: ObjectInstance,
        after: ObjectInstance, prepared: RecalculationPreparation.Prepared,
    ): Decision {
        val inputs = inputs(tx, job, prepared)
        val causes = merge(job.causes, inputs.map { it.causes })
        val blocks = blockAccess.of(tx, job.tenantId, job.objectId)
            .filter { it.key.attributeId in prepared.relevant }
        val retained = blocks.filter { block ->
            after.properties[block.key.attributeId] != block.baseline &&
                (block.inputs.isEmpty() || block.inputs.any { !it.rewritten })
        }
        val allowedValues = if (retained.isEmpty()) after else after.copy(properties = after.properties +
            retained.associate { it.key.attributeId to UndeterminedValue })
        val comparisonCauses = if (retained.isEmpty()) causes else merge(causes, retained.map { it.causes })
        val actors = comparisonCauses.actors.toList()
        val prior = before.takeUnless { createdHere(job, before, prepared, inputs, comparisonCauses) }
        val planned = PlannedChange(listOf(PlannedObjectChange(prior, allowedValues, emptyMap())), emptyList())
        val rights = RightsChange(clock.now(), RightsCheckContext.RECALCULATION_WRITE, planned, emptyList(),
            emptyList(), emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null)
        return when (val verdict = guard.check(tx, handle, rights, actors)) {
            is RightsCheck.Allow -> {
                (blocks - retained.toSet()).forEach { remove(tx, job, it) }
                val accepted = markChecked(comparisonCauses, actors, verdict.evaluatedActorIndexes)
                Decision(accepted, allowedValues.takeIf { it.properties != before.properties },
                    ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { retained.isNotEmpty() },
                    prepared.attributes - retained.map { it.key.attributeId }.toSet())
            }
            is RightsCheck.Reject -> {
                if (verdict.code !in setOf(ErrorCode.OWN_ADVANTAGE_REJECTED, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
                    throw BlfException(verdict.code)
                }
                block(tx, job, before, prepared.relevant, inputs, blocks, comparisonCauses)
                val unbestimmt = before.properties + prepared.relevant.associateWith { UndeterminedValue }
                Decision(comparisonCauses,
                    after.copy(properties = unbestimmt).takeIf { it.properties != before.properties }, verdict.code,
                    prepared.relevant)
            }
        }
    }

    private fun inputs(
        tx: Transaction, job: RecalculationJob, prepared: RecalculationPreparation.Prepared,
    ): List<OpenInputCause> {
        val nodes = (prepared.pathObjects.map { it.id } + job.objectId).distinct()
        return jobs.openCauses(tx, job.tenantId, nodes).filter { cause ->
            val attribute = cause.attributeId
            val relation = cause.relationTypeId
            val target = cause.targetId
            when {
                attribute != null -> (cause.objectId to attribute) in prepared.readAttributes
                relation != null && target != null ->
                    RelationRef(relation, cause.objectId, target) in prepared.pathRelations
                else -> cause.objectId == job.objectId
            }
        }
    }

    /**
     * Wahr für die erste Bestimmung der Attribute aus der Anlage, deren Urheber allein die der Anlage sind; das
     * Rückschreiben zählt das Objekt dann als in dieser Änderung angelegt (SPEC-386 Nr. 4 e) Satz 2).
     */
    private fun createdHere(
        job: RecalculationJob, before: ObjectInstance, prepared: RecalculationPreparation.Prepared,
        inputs: List<OpenInputCause>, causes: CauseSet,
    ): Boolean {
        val creation = inputs.singleOrNull {
            it.objectId == job.objectId && it.attributeId == null && it.relationTypeId == null && it.targetId == null
        } ?: return false
        val first = prepared.relevant.all { (before.properties[it] ?: UndeterminedValue) == UndeterminedValue }
        return first && before.version == creation.causeVersion && causes == creation.causes
    }

    private fun merge(original: CauseSet, extra: List<CauseSet>): CauseSet = CauseSet.of(
        original.origins + extra.flatMap { it.origins }, original.actors + extra.flatMap { it.actors },
        original.unknown || extra.any { it.unknown },
    )

    private fun markChecked(causes: CauseSet, actors: List<ActorRecord>, indexes: Set<Int>): CauseSet =
        CauseSet.of(causes.origins, actors.mapIndexed { index, actor ->
            if (index in indexes) actor.copy(checked = true) else actor
        }.toSet(), causes.unknown)

    private fun block(
        tx: Transaction, job: RecalculationJob, before: ObjectInstance, relevant: Set<String>,
        inputs: List<OpenInputCause>, existing: List<PortableRecalculationBlock>, causes: CauseSet,
    ) {
        val prior = existing.associateBy { it.key.attributeId }
        val seen = inputs.map { RecalculationBlockInput(it.objectId, it.attributeId, it.relationTypeId,
            it.targetId, rewritten = false) }
        for (attribute in relevant) {
            val old = prior[attribute]
            val previous = before.properties[attribute]
            val baseline = if (old != null) old.baseline else previous.takeUnless { it == UndeterminedValue }
            val block = PortableRecalculationBlock(RecalculationBlockKey(job.tenantId, job.objectId, attribute),
                baseline, (old?.inputs.orEmpty() + seen).distinctBy { it.copy(rewritten = false) },
                merge(causes, listOfNotNull(old?.causes)), old?.since ?: clock.now(), (old?.version ?: 0) + 1)
            if (!blockAccess.put(tx, job.tenantId, block, old?.version)) changed()
        }
    }

    private fun remove(tx: Transaction, job: RecalculationJob, block: PortableRecalculationBlock) {
        if (!jobs.removeBlock(tx, job.tenantId, job.objectId, block.key.attributeId, block.version)) changed()
    }

    private fun changed(): Nothing = throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
}
