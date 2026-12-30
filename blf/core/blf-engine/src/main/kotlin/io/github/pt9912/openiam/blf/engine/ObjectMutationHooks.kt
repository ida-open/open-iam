package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RemovalEffect
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.WriteContext
import java.util.UUID

/** Die fachlichen Teilnehmer und Wächter werden im Transaktionsskript der Objektkomponente aufgerufen. */
internal class ObjectMutationHooks(
    private val participants: List<MutationParticipant>,
    private val guards: List<MutationGuard>,
) {
    fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
        participants.forEach { it.lock(tx, tenantId, targets) }
    }

    fun lockBeforeObjects(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>) {
        if (objects.isEmpty()) return
        participants.forEach { it.lockBeforeObjects(tx, tenantId, objects) }
    }

    /** Die Prozessprüfung fragt jeden Wächter, auch vor einem Befehl ohne Wirkung. */
    fun declared(tenantId: TenantId, change: MutationChange): List<StandKey> =
        guards.flatMap { it.stands(tenantId, change) }.distinct()

    /** Prüft die Urheber pro Schlüssel erneut, auch wenn ein Wächter die Änderung verweigert. */
    fun processRejection(
        tx: Transaction, context: WriteContext, change: MutationChange,
        store: StandCauseStore, initial: Map<StandKey, CauseSet>,
    ): ErrorCode? {
        val code = rejection(tx, context) { change }
        for ((key, before) in initial) {
            val after = store.read(tx, context.tenantId, key, null)
            if (after.unknown && !before.unknown || !before.actors.containsAll(after.actors)) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
        }
        return code
    }

    fun rejection(tx: Transaction, context: WriteContext, proposed: () -> MutationChange): ErrorCode? {
        if (guards.isEmpty()) return null
        val change = proposed()
        for (guard in guards) {
            val verdict = guard.check(tx, context, change)
            if (verdict is MutationVerdict.Reject) return verdict.code
        }
        return null
    }

    fun replayDeletion(tx: Transaction, before: ObjectInstance, causes: CauseSet,
        correlationId: String): List<RemovalEffect> =
        participants.map { it.replayDeletion(tx, before.tenantId, before.typeId, before.id, causes, correlationId) }

    fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
        if (change.objects.isEmpty() && change.addedRelations.isEmpty() && change.removedRelations.isEmpty()) return
        participants.forEach { it.applied(tx, tenantId, change, causes, correlationId) }
    }

    fun rejectionEvent(tx: Transaction, tenantId: TenantId, event: AuditEventDraft): AuditEventDraft {
        if (event.reasonCode != ErrorCode.MANAGED_TYPE_WRITE_REJECTED.name) return event
        return participants.fold(event) { draft, participant -> participant.rejected(tx, tenantId, draft) }
    }
}

internal fun RelationInstance.mutationRef() = RelationRef(relationTypeId, sourceId, targetId)

internal fun RelationPlan.mutation(sourceId: UUID) = MutationChange(
    addedRelations = requested.mapNotNull { (addition, current) ->
        if (current == null) RelationRef(addition.relationTypeId, sourceId, addition.targetId) else null
    },
    removedRelations = removed.map(RelationInstance::mutationRef),
)

internal fun AppliedRelations.mutation() = MutationChange(
    addedRelations = added.map(RelationInstance::mutationRef),
    removedRelations = removed.map(RelationInstance::mutationRef),
)
