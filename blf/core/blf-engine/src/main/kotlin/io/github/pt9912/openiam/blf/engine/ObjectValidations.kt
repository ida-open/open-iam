package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import io.github.pt9912.openiam.blf.model.Effect
import java.util.UUID

/**
 * Validierungen des Schreibpfads am vorgesehenen Stand (SPEC-461 Nr. 3, SPEC-440 Nr. 5 j)). [restricted] nennt die
 * ruhenden Beziehungen, auch unter denen, die die Änderung anlegt; ohne ihn ruht keine.
 */
class ObjectValidations(
    private val stands: RuleStands,
    private val restricted: RestrictedRelationSource? = null,
) {
    /** Ob ein aktiver Stand des Mandanten eine Validierung für [typeId] führt. */
    internal fun governs(tx: Transaction, tenantId: TenantId, typeId: String): Boolean =
        stands.active(tx, tenantId).any { stand ->
            stand.rules.any { it.typeId == typeId && it.effect is Effect.Reject }
        }

    /**
     * Wertet alle aktiven Validierungen des Typs von [resource] aus, mit den Beziehungen nach [plan]. [evaluated]
     * erhält jede Auswertung, auch vor einem Fehler. Weist mindestens eine ab, endet der Aufruf mit
     * [ValidationRulesRejected].
     */
    internal fun check(
        tx: Transaction, resource: ObjectInstance, plan: RelationPlan, objects: ObjectStoreReads,
        relations: RelationStore?, evaluated: EvaluatedStands,
    ) {
        val reads = ValidationReads(tx, stands, PlannedObject(objects, resource),
            relations?.let { PlannedRelations(it, resource, plan) }, restricted)
        val findings = ValidationRules.evaluate(
            stands.active(tx, resource.tenantId), resource, stands.uuidAttributes(resource.typeId),
            { stand, rule -> reads.views(stand, rule, resource) }, evaluated::validation,
        )
        if (findings.rejections.isNotEmpty()) throw ValidationRulesRejected(findings.rejections)
    }
}

/** Validierungen eines Befehls am Objektport und im Prozess; ohne [validations] sind keine gebunden. */
internal class CommandValidation(
    private val validations: ObjectValidations?, private val catalog: CatalogView,
    private val objects: ObjectStoreReads, private val relations: RelationStore?,
) {
    /**
     * Weist mit [ValidationRulesRejected] und dem Ereignis des Befehls ab (SPEC-123, „Ausgewertete Regeln“ c)); ohne
     * Bindung bei aktiven Regelständen mit `PORT_NOT_CONFIGURED`.
     */
    fun check(tx: Transaction, resource: ObjectInstance, plan: RelationPlan, rejection: ObjectRejectionTarget) {
        if (validations == null) {
            if (catalog.activeStands(tx, resource.tenantId).isEmpty()) return
            throw BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Validierungen sind nicht gebunden")
        }
        try {
            validations.check(tx, resource, plan, objects, relations, rejection.evaluated)
        } catch (rejected: ValidationRulesRejected) {
            throw rejection.of(rejected.code, failure = rejected)
        }
    }

    /**
     * Beendet einen wirksamen Befehl eines Prozesses auf ein Objekt von [typeId] mit `PORT_NOT_CONFIGURED`, wenn ein
     * aktiver Stand eine Validierung für den Typ führt; ohne Bindung bei jedem aktiven Regelstand. Der Code ist keine
     * Abweisung des Befehls: Es entsteht kein Ereignis `REJECTED`, der Schritt ist ein gescheiterter Versuch. Grenze:
     * Die Validierung selbst wertet ein Prozess nicht aus.
     */
    fun checkProcess(tx: Transaction, tenantId: TenantId, typeId: String) {
        val governed = validations?.governs(tx, tenantId, typeId)
            ?: catalog.activeStands(tx, tenantId).isNotEmpty()
        if (governed) {
            throw BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Validierungen am Prozessbefehl sind nicht gebunden")
        }
    }
}

/** Liest [planned] mit den vorgesehenen Werten, jedes andere Objekt aus dem Speicher. */
private class PlannedObject(
    private val objects: ObjectStoreReads, private val planned: ObjectInstance,
) : ObjectStoreReads by objects {
    override fun find(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
    ): ObjectInstance? =
        if (tenantId == planned.tenantId && typeId == planned.typeId && objectId == planned.id) planned
        else objects.find(tx, tenantId, typeId, objectId, forUpdate)
}

/**
 * Kanten der Quelle [source] nach [plan]: die gespeicherten ohne die entfernten, dahinter die neuen in der Folge des
 * Plans. Eine neue Kante trägt bis zum Schreiben eine Platzhalterkennung, die allein dem Blättern dient.
 */
private class PlannedRelations(
    private val relations: RelationStore, private val source: ObjectInstance, private val plan: RelationPlan,
) : RelationStore by relations {
    private val removed = plan.removed.mapTo(mutableSetOf()) { it.relationId }
    private val added = plan.requested.filter { (_, existing) -> existing == null }
        .mapIndexed { index, (request, _) ->
            RelationInstance(source.tenantId, UUID(-1L, index.toLong()), request.relationTypeId, source.id,
                request.targetId, 1)
        }
    private val changed = (plan.removed + added).mapTo(mutableSetOf()) { it.relationTypeId }
    private val planned = mutableMapOf<String, List<RelationInstance>>()

    override fun bySource(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
    ): List<RelationInstance> {
        if (tenantId != source.tenantId || sourceId != source.id || relationTypeId !in changed) {
            return relations.bySource(tx, tenantId, relationTypeId, sourceId, after, limit)
        }
        val edges = planned.getOrPut(relationTypeId) { edges(tx, relationTypeId) }
        val start = if (after == null) 0 else edges.indexOfFirst { it.relationId == after } + 1
        return edges.drop(start).take(limit)
    }

    private fun edges(tx: Transaction, relationTypeId: String): List<RelationInstance> = buildList {
        var after: UUID? = null
        do {
            val page = relations.bySource(tx, source.tenantId, relationTypeId, source.id, after, PAGE_SIZE)
            addAll(page.filterNot { it.relationId in removed })
            after = page.lastOrNull()?.relationId
        } while (page.size == PAGE_SIZE)
        addAll(added.filter { it.relationTypeId == relationTypeId })
    }

    private companion object {
        const val PAGE_SIZE = 128
    }
}
