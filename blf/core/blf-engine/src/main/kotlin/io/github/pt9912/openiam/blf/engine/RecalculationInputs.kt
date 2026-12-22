package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.UndeterminedValue

/**
 * Eingaben einer Berechnung: [read] sind die offenen Einträge der gelesenen Eingaben (SPEC-386 Nr. 8 b)), [triggers]
 * die offenen Einträge der Änderungen ihres Auftrags, auch einer entfernten Beziehung, die sie nicht mehr liest.
 * Grenze: Beide umfassen Einträge des berechneten Objekts und der Objekte seiner gelesenen Wege.
 */
internal class RecalculationInputs private constructor(
    val read: List<OpenInputCause>,
    private val triggers: List<OpenInputCause>,
    private val prepared: RecalculationPreparation.Prepared,
) {
    /** Eingaben mit offenem Eintrag, für den Vermerk. */
    fun open(): List<RecalculationBlockInput> = (read + triggers).map {
        RecalculationBlockInput(it.objectId, it.attributeId, it.relationTypeId, it.targetId, rewritten = false)
    }.distinct()

    /** Jede gelesene Eingabe; ein Vermerk mit unbekannten Urhebern führt sie alle (SPEC-402 Nr. 8). */
    fun all(): List<RecalculationBlockInput> = (open() +
        prepared.readAttributes.filter { (_, attribute) -> attribute != OBJECT_ID }.map { (id, attribute) ->
            RecalculationBlockInput(id, attribute, null, null, rewritten = false)
        } + prepared.pathRelations.map {
            RecalculationBlockInput(it.sourceId, null, it.relationTypeId, it.targetId, rewritten = false)
        }).distinct()

    /**
     * Wahr für die erste Bestimmung der Attribute aus der Anlage, deren Urheber allein die der Anlage sind; das
     * Rückschreiben zählt das Objekt dann als in dieser Änderung angelegt (SPEC-386 Nr. 4 e) Satz 2).
     */
    fun createdHere(
        job: RecalculationJob, before: ObjectInstance, relevant: Set<String>, causes: CauseSet,
    ): Boolean {
        val creation = read.singleOrNull {
            it.objectId == job.objectId && it.attributeId == null && it.relationTypeId == null && it.targetId == null
        } ?: return false
        val first = relevant.all { (before.properties[it] ?: UndeterminedValue) == UndeterminedValue }
        return first && before.version == creation.causeVersion && causes == creation.causes
    }

    companion object {
        /** Kennung des Objekts als Lesestelle eines Wegs; sie ändert sich nie. */
        private const val OBJECT_ID = "\$id"

        fun of(
            tx: Transaction, jobs: RecalculationStore, job: RecalculationJob,
            prepared: RecalculationPreparation.Prepared,
        ): RecalculationInputs {
            val nodes = (prepared.pathObjects.map { it.id } + job.objectId).distinct()
            val open = jobs.openCauses(tx, job.tenantId, nodes)
            return RecalculationInputs(open.filter { reads(it, job, prepared) },
                open.filter { job.jobId in it.jobs.orEmpty() }, prepared)
        }

        private fun reads(
            cause: OpenInputCause, job: RecalculationJob, prepared: RecalculationPreparation.Prepared,
        ): Boolean {
            val attribute = cause.attributeId
            val relation = cause.relationTypeId
            val target = cause.targetId
            return when {
                attribute != null -> (cause.objectId to attribute) in prepared.readAttributes
                relation != null && target != null ->
                    RelationRef(relation, cause.objectId, target) in prepared.pathRelations
                else -> cause.objectId == job.objectId
            }
        }
    }
}
