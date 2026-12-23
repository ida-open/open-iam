package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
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
import java.util.UUID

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
    ): Prepared = prepare(tx, tenantId, change.typeId, relationTypes) {
        change is ObjectWriteChange.Create || it in change.properties
    }

    /**
     * Löschen eines Objekts des Typs [typeId]: [relationTypes] sind die deklarierten aus- und eingehenden
     * Relationsarten des Typs, und jedes gezählte Attribut des Typs gilt als geändert.
     */
    internal fun prepareDeletion(
        tx: Transaction, tenantId: TenantId, typeId: String, relationTypes: Set<String>,
    ): Prepared = prepare(tx, tenantId, typeId, relationTypes) { true }

    /** Anlegen oder Entfernen einer Relation der Art [relationTypeId]; kein Attribut ändert sich. */
    internal fun prepareRelation(tx: Transaction, tenantId: TenantId, relationTypeId: String): Prepared =
        prepare(tx, tenantId, null, setOf(relationTypeId)) { false }

    /**
     * Die gezählten Attribute sind die des Modells und die Eingaben der Abbildungen, dazu jedes Attribut, das eine
     * Regel der aktiven Regelstände für ein gezähltes liest (SPEC-386 Nr. 1 und Nr. 6, SPEC-404 Nr. 1). `ADVANCE`, wenn
     * eine Relationsart aus [relationTypes] auf einem Weg des Modells oder auf einem Leseweg einer Regel liegt, die ein
     * gezähltes Attribut schreibt, oder wenn [changes] ein gezähltes Attribut des Typs [typeId] nennt; sonst `SHARED`.
     */
    private fun prepare(
        tx: Transaction, tenantId: TenantId, typeId: String?, relationTypes: Set<String>, changes: (String) -> Boolean,
    ): Prepared {
        val model = LoadRejections.model { models.active(tx, tenantId) }
        val mappings = LoadRejections.model { targets.current(tx, tenantId) }.targets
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
            attributes.any { it.typeId == typeId && changes(it.attributeId) }
        ) CounterMode.ADVANCE else CounterMode.SHARED
        return Prepared(
            mode,
            Versions(model?.stand, active.map { it.stand },
                mappings.mapValues { (_, mapping) -> mapping.mappingVersion }),
            attributes.filter { it.typeId == typeId }.mapTo(mutableSetOf()) { it.attributeId },
            relations.intersect(relationTypes),
        )
    }

    /** Der Abgleich läuft nach der Rechtezählersperre und vor allen Objektzugriffen. */
    internal fun verify(tx: Transaction, tenantId: TenantId, prepared: Prepared) {
        val current = Versions(
            LoadRejections.model { models.active(tx, tenantId) }?.stand,
            stands.activeVersions(tx, tenantId),
            LoadRejections.model { targets.current(tx, tenantId) }.targets
                .mapValues { (_, mapping) -> mapping.mappingVersion },
        )
        if (current != prepared.versions) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

    internal fun check(
        tx: Transaction, prepared: Prepared, handle: RightsChangeHandle, at: Instant,
        write: WriteContext, change: PlannedObjectChange, relations: RelationPlan, rejection: ObjectRejectionTarget,
    ): Checked {
        check(change.after?.tenantId == write.tenantId)
        val source = checkNotNull(change.after).id
        return check(tx, prepared, handle, at, write, listOf(change), relations, source, rejection)
    }

    /**
     * Prüft das Delta aus [objects] und [relations] (SPEC-440 Nr. 5 k)). Eine entfernte Relation trägt den
     * Ruhenszustand aus [restricted], ohne ihn nicht ruhend; eine neue, noch nicht bestehende geht von [source] aus.
     * [context] ist der Kontext der Prüfung (SPEC-388 Nr. 1 b)). Hat die Prüfung nach dem Modell entschieden, nimmt
     * [rejection] dessen Stand auf (SPEC-123, „Ausgewertete Regeln“ a)).
     */
    internal fun check(
        tx: Transaction, prepared: Prepared, handle: RightsChangeHandle, at: Instant, write: WriteContext,
        objects: List<PlannedObjectChange>, relations: RelationPlan, source: UUID, rejection: ObjectRejectionTarget,
        context: RightsCheckContext = RightsCheckContext.COMMAND,
    ): Checked {
        check(objects.all { entry -> listOfNotNull(entry.before, entry.after).all { it.tenantId == write.tenantId } })
        val plannedRelations = plannedRelations(tx, write.tenantId, source, relations)
        val relevant = auditChange(prepared, objects, plannedRelations)
        val planned = PlannedChange(objects, plannedRelations)
        val command = RightsChange(at, context, write.causes.unknown, planned, emptyList(), emptyList(),
            emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null)
        val checked = when (val decision = guard.check(tx, handle, command, write.actors)) {
            is RightsCheck.Reject -> {
                if (decision.code != ErrorCode.POLICY_UNAVAILABLE) rejection.evaluated.model(prepared.versions.model)
                throw rejection.of(decision.code, rightsChange = relevant)
            }
            is RightsCheck.Allow -> {
                if (decision.evaluatedActorIndexes.isNotEmpty()) rejection.evaluated.model(prepared.versions.model)
                write.actors.mapIndexed { index, actor ->
                    if (index in decision.evaluatedActorIndexes) actor.copy(checked = true) else actor
                }
            }
        }
        val causes = if (checked.isEmpty()) write.causes else
            CauseSet.of(write.causes.origins, checked.toSet(), write.causes.unknown)
        return Checked(write.copy(causes = causes, actors = checked), relevant)
    }

    private fun plannedRelations(
        tx: Transaction, tenantId: TenantId, source: UUID, plan: RelationPlan,
    ): List<PlannedRelationChange> {
        val removed = plan.removed.map { it.mutationRef() }
        val dormant = restricted?.restricted(tx, tenantId, removed) ?: List(removed.size) { false }
        check(dormant.size == removed.size)
        return removed.zip(dormant) { relation, resting ->
            PlannedRelationChange(relation, RelationState(resting), null)
        } + plan.requested.mapNotNull { (addition, current) ->
            if (current != null) null else PlannedRelationChange(
                RelationRef(addition.relationTypeId, source, addition.targetId), null, RelationState(false),
            )
        }
    }

    private fun auditChange(
        prepared: Prepared, objects: List<PlannedObjectChange>, relations: List<PlannedRelationChange>,
    ): AuditRightsChange? {
        val attributes = prepared.attributes.filter { attribute ->
            objects.any { it.before?.properties?.get(attribute) != it.after?.properties?.get(attribute) }
        }.sorted()
        val relationTypes = relations.map { it.relation.relationTypeId }
            .filter { it in prepared.relationTypes }.distinct().sorted()
        if (attributes.isEmpty() && relationTypes.isEmpty()) return null
        return AuditRightsChange(attributes, relationTypes)
    }

}
