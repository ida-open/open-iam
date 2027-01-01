package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.loadRejection
import java.util.UUID

/**
 * Rückschreibung berechneter Versionen durch den Worker im Systemkontext (SPEC-042 e)).
 * Outbox, Mitschreibende, Aufträge und Audit-Ereignis gehören zur Transaktion des Aufrufers (SPEC-004, SPEC-123).
 */
internal class ObjectWriteBack(
    private val objects: ObjectStore,
    private val writer: EngineObjectWriter,
    private val mutations: ObjectMutationHooks,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val ids: () -> UUID,
    private val effectIds: () -> UUID,
) {
    /** Je Ergebnis die Auftragsursachen und die aktuell gelesenen, zu seinem Ausdruck gehörenden Standmengen. */
    fun causes(tx: Transaction, job: RecalculationJob, positions: Set<String>,
        standInputs: Map<String, Set<StandKey>>, pathFailures: Map<String, PathFailure>,
    ): StandCauses = positions.associateWith { attribute ->
        pathFailures[attribute]?.let { throw it.cause }
        val store = writer.requiredStandCauses()
        val read = standInputs.getValue(attribute).map { store.read(tx, job.tenantId, it, null) }
        CauseSet.of(job.causes.origins + read.flatMap { it.origins },
            job.causes.actors + read.flatMap { it.actors }, job.causes.unknown || read.any { it.unknown })
    }

    fun confirm(tx: Transaction, stored: ObjectInstance, causes: StandCauses) =
        writer.unitePositions(tx, stored, causes)

    /** Schreibt die vorbereitete berechnete Version [changed] an das gesperrte [stored] zurück. */
    fun write(
        tx: Transaction,
        job: RecalculationJob,
        stored: ObjectInstance,
        changed: ObjectInstance,
        causes: StandCauses,
        relevant: Set<String> = emptySet(),
        evaluations: List<AuditEvaluation> = emptyList(),
        rejection: ErrorCode? = null,
        finish: () -> Unit = {},
    ) {
        val provenance = writer.requiredProvenance()
        writer.requirePseudonymForms(changed)
        val named = causes.keys.associateWith { changed.properties[it] }
        val updated = try {
            objects.update(tx, job.tenantId, changed, stored.version, emptyMap(), named, causes)
        } catch (_: StoreViolation) {
            throw BlfException(ErrorCode.UNIQUENESS_VIOLATED)
        }
        check(updated) { "Objekt ohne Sperre geändert" }
        writer.addTokenReferences(tx, changed)
        val event = writer.effects.write(
            tx, stored, changed, ObjectComponent.RECALCULATION_ACTOR, job.jobId.toString(), job.causes,
            job.ruleVersion,
            relevant.takeIf { it.isNotEmpty() }?.let { AuditRightsChange(it.sorted(), emptyList()) },
            evaluations.takeIf { it.isNotEmpty() }, changedAttributeIds = changedPositions(stored, changed),
            versionProvenance = provenance,
        )
        mutations.applied(tx, job.tenantId, MutationChange(listOf(PlannedObjectChange(stored, changed, emptyMap()))),
            job.causes, job.jobId.toString())
        finish()
        val reported = if (rejection == null) event else event.copy(outcome = "REJECTED", reasonCode = rejection.name)
        audit.append(tx, TransactionScope.Tenant(job.tenantId), listOf(reported))
    }

    /** Abgewiesenes Rückschreiben ohne Fachschreibvorgang: allein das Audit der Abweisung. */
    fun auditRejectedWrite(
        tx: Transaction, job: RecalculationJob, stored: ObjectInstance, relevant: Set<String>, reason: ErrorCode,
        evaluations: List<AuditEvaluation>,
    ) {
        val event = AuditEventDraft(
            tenantId = job.tenantId, auditId = effectIds(), actor = ObjectComponent.RECALCULATION_ACTOR,
            action = ObjectComponent.AUDIT_UPDATE,
            objectRef = ObjectRef("OBJECT", stored.typeId, stored.id.toString(), stored.version),
            occurredAt = clock.now(), correlationId = job.jobId.toString(), outcome = "REJECTED",
            reasonCode = reason.name, rightsChange = AuditRightsChange(relevant.sorted(), emptyList()),
            evaluations = evaluations.takeIf { it.isNotEmpty() },
        )
        audit.append(tx, TransactionScope.Tenant(job.tenantId), listOf(event))
    }

    fun auditRejectedStand(tx: Transaction, job: RecalculationJob, stand: RejectedStand, code: ErrorCode) {
        val event = stand.loadRejection(job.tenantId, job.jobId.toString(), code, clock.now(), ids())
        audit.append(tx, TransactionScope.Tenant(job.tenantId), listOf(event))
    }
}
