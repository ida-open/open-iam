package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.UndeterminedValue

/** Belegt die Erstbestimmung im neutralen BLF-Profil ohne Identitätszuordnungen (SPEC-386 Nr. 4 e)). */
internal class InitialCalculationProof(jobs: RecalculationStore, private val outbox: OutboxStore) {
    private val jobs = jobs.checked()

    fun check(
        tx: Transaction, job: RecalculationJob, stored: ObjectInstance, prepared: RecalculationPreparation.Prepared,
    ) {
        val references = prepared.inputsRead
        if (references.isEmpty() || references.any { it.typeId != stored.typeId }) reject()
        val names = references.mapTo(mutableSetOf()) { it.attributeId }
        val modelAndRules = prepared.inputs ?: reject()
        if (modelAndRules.active.none {
                it.packageId == job.ruleVersion.packageId && it.version == job.ruleVersion.version
            }) reject()
        checkFirstWrite(job, stored, prepared)
        checkOrigins(tx, job, names)
        if ((prepared.relevant + names).any { hasBlock(tx, stored, it) }) reject()
    }

    private fun hasBlock(tx: Transaction, stored: ObjectInstance, attributeId: String): Boolean =
        when (val store = jobs as? PortableRecalculationBlocks) {
            null -> jobs.findBlock(tx, stored.tenantId, stored.id, attributeId) != null
            else -> store.findPortableBlock(tx, stored.tenantId, stored.id, attributeId) != null
        }

    private fun checkFirstWrite(
        job: RecalculationJob, stored: ObjectInstance, prepared: RecalculationPreparation.Prepared,
    ) {
        val original = RecalculationCause.Change(stored.id)
        if (stored.version != 1L || job.causeVersion != stored.version || job.cause != original) reject()
        val changed = prepared.changed ?: reject()
        for (attribute in prepared.relevant) {
            val before = stored.properties[attribute]
            val after = changed.properties[attribute]
            if ((before != null && before != UndeterminedValue) || after == null || after == UndeterminedValue) reject()
        }
        val actorCause = job.causes
        if (actorCause.unknown || actorCause.origins != setOf(CauseOrigin.COMMAND)) reject()
        val actor = actorCause.actors.singleOrNull() ?: reject()
        if (actor.identityId != null || actor.personId != null) reject()
    }

    private fun checkOrigins(tx: Transaction, job: RecalculationJob, names: Set<String>) {
        val open = jobs.openCauses(tx, job.tenantId, listOf(job.objectId))
        val created = open.singleOrNull { it.attributeId == null && it.relationTypeId == null && it.targetId == null }
            ?: reject()
        val eventId = created.eventId ?: reject()
        if (eventId != created.changeId || job.jobId !in created.jobs.orEmpty()) reject()
        val trace = outbox.trace(tx, job.tenantId, eventId)
        if (!sameChange(created, created, job) || trace?.causes != job.causes) reject()
        val inputs = open.filter { it.attributeId in names }
        if (inputs.mapTo(mutableSetOf()) { it.attributeId } != names) reject()
        if (inputs.any { it.relationTypeId != null || it.targetId != null || !sameChange(it, created, job) }) reject()
    }

    private fun sameChange(row: OpenInputCause, created: OpenInputCause, job: RecalculationJob): Boolean =
        row.changeId == created.changeId && row.eventId == created.eventId &&
            RecalculationCause.Change(row.causeId) == job.cause &&
            row.causeVersion == job.causeVersion && row.causes == job.causes

    private fun reject(): Nothing = throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
}
