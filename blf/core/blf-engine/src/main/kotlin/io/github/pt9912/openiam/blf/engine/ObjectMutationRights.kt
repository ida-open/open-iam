package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.rules.AttributeRef
import java.time.Instant

/** Rechterelevante Eingaben des verifizierten aktiven Modells. */
data class ObjectMutationModel(
    val stand: ModelStand,
    val attributes: Set<CalculatedAttributeRef>,
    val relations: Set<String>,
)

fun interface ObjectMutationModelSource {
    /** Ein fehlendes Modell ist ein bestätigter Zustand. Fehler beim Laden verlassen den Lesestand. */
    fun active(tx: Transaction, tenantId: TenantId): ObjectMutationModel?
}

/** Sperrwahl und Prüfung der dazu gelesenen Versionen für Objektbefehle. */
class ObjectMutationRights(
    private val stands: RuleStands,
    private val models: ObjectMutationModelSource,
    private val targets: RecalculationRightsSource,
    internal val guard: RightsChangeGuard,
    private val restricted: RestrictedRelationSource? = null,
) {
    val guardForRecalculation: RightsChangeGuard get() = guard

    internal data class Versions(
        val model: ModelStand?,
        val rules: List<RuleStand>,
        val mappings: Map<String, Long>,
    )

    internal data class Prepared(
        val mode: CounterMode, val versions: Versions,
        val attributes: Set<String>, val relationTypes: Set<String>,
    )

    internal data class Checked(val write: WriteContext, val audit: AuditRightsChange?)

    internal fun prepare(
        tx: Transaction, tenantId: TenantId, change: ObjectWriteChange, relationTypes: Set<String>,
    ): Prepared {
        val model = models.active(tx, tenantId)
        val mappings = targets.current(tx, tenantId).targets
        val active = stands.active(tx, tenantId).sortedBy { it.stand.packageId }
        val starting = model?.attributes.orEmpty().mapTo(mutableSetOf()) { AttributeRef(it.typeId, it.attributeId) }
        for (target in mappings.values) {
            for ((type, attributes) in target.attributesByType) {
                attributes.mapTo(starting) { AttributeRef(type, it) }
            }
        }
        val graph = active.flatMap { it.graph }
        val attributes = readDependencies(starting, graph)
        val relations = model?.relations.orEmpty() + graph.asSequence()
            .filter { it.writes in attributes }
            .flatMap { it.readPaths.asSequence() }
            .flatMap { it.path.asSequence() }
            .toSet()
        val mode = if (
            relationTypes.any { it in relations } ||
            attributes.any {
                it.typeId == change.typeId &&
                    (change is ObjectWriteChange.Create || it.attributeId in change.properties)
            }
        ) CounterMode.ADVANCE else CounterMode.SHARED
        return Prepared(
            mode,
            Versions(model?.stand, active.map { it.stand },
                mappings.mapValues { (_, mapping) -> mapping.mappingVersion }),
            attributes.filter { it.typeId == change.typeId }.mapTo(mutableSetOf()) { it.attributeId },
            relations.intersect(relationTypes),
        )
    }

    /** Der Abgleich läuft nach der Rechtezählersperre und vor allen Objektzugriffen. */
    internal fun verify(tx: Transaction, tenantId: TenantId, prepared: Prepared) {
        val current = Versions(
            models.active(tx, tenantId)?.stand,
            stands.activeVersions(tx, tenantId),
            targets.current(tx, tenantId).targets.mapValues { (_, mapping) -> mapping.mappingVersion },
        )
        if (current != prepared.versions) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

    internal fun check(
        tx: Transaction, prepared: Prepared, handle: RightsChangeHandle, at: Instant,
        write: WriteContext, change: PlannedObjectChange, relations: RelationPlan, rejection: ObjectRejectionTarget,
    ): Checked {
        check(change.after?.tenantId == write.tenantId)
        val plannedRelations = plannedRelations(tx, write.tenantId, change, relations)
        val relevant = auditChange(prepared, change, plannedRelations)
        val planned = PlannedChange(listOf(change), plannedRelations)
        val command = RightsChange(at, RightsCheckContext.COMMAND, planned, emptyList(), emptyList(), emptyList(),
            IdentityMembershipChange(emptyList(), emptyList()), null, null)
        val checked = when (val decision = guard.check(tx, handle, command, write.actors)) {
            is RightsCheck.Reject -> throw rejection.of(decision.code, rightsChange = relevant)
            is RightsCheck.Allow -> write.actors.mapIndexed { index, actor ->
                if (index in decision.evaluatedActorIndexes) actor.copy(checked = true) else actor
            }
        }
        val causes = CauseSet.of(write.causes.origins, checked.toSet(), write.causes.unknown)
        return Checked(write.copy(causes = causes, actors = checked), relevant)
    }

    private fun plannedRelations(
        tx: Transaction, tenantId: TenantId, change: PlannedObjectChange, plan: RelationPlan,
    ): List<PlannedRelationChange> {
        val removed = plan.removed.map { it.mutationRef() }
        val dormant = restricted?.restricted(tx, tenantId, removed) ?: List(removed.size) { false }
        check(dormant.size == removed.size)
        val source = checkNotNull(change.after).id
        return removed.zip(dormant) { relation, resting ->
            PlannedRelationChange(relation, RelationState(resting), null)
        } + plan.requested.mapNotNull { (addition, current) ->
            if (current != null) null else PlannedRelationChange(
                RelationRef(addition.relationTypeId, source, addition.targetId), null, RelationState(false),
            )
        }
    }

    private fun auditChange(
        prepared: Prepared, change: PlannedObjectChange, relations: List<PlannedRelationChange>,
    ): AuditRightsChange? {
        val attributes = prepared.attributes.filter { change.before?.properties?.get(it) !=
            change.after?.properties?.get(it) }.sorted()
        val relationTypes = relations.map { it.relation.relationTypeId }
            .filter { it in prepared.relationTypes }.distinct().sorted()
        if (attributes.isEmpty() && relationTypes.isEmpty()) return null
        return AuditRightsChange(attributes, relationTypes)
    }

}
