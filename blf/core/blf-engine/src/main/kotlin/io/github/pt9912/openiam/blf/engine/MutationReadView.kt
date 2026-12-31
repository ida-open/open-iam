package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.model.StoreAnswers
import io.github.pt9912.openiam.blf.model.follows
import java.util.UUID

/**
 * Vorher- oder Nachherbild eines vorgesehenen Deltas über dem unveränderten Mandantenlesestand. `valueEqualityForms`
 * liest in beiden Bildern [source]: Das Delta trägt keine unter einer Form abgelegten Gleichheitsformen.
 *
 * Eine Zeile eines anderen Mandanten aus [source] ist verworfen (SPEC-300 Nr. 5), eine vertragswidrige Antwort
 * `POLICY_UNAVAILABLE` (SPEC-441 Nr. 1 a)). Grenze: `count` und die Gleichheitsformen tragen keinen Mandanten.
 */
class MutationReadView(
    private val source: PolicyReadView,
    private val tenantId: TenantId,
    planned: PlannedChange,
    private val after: Boolean,
) : PolicyReadView by source {
    private val changes = planned.objects.associateBy { entry ->
        (entry.before ?: checkNotNull(entry.after)).let { it.typeId to it.id }
    }
    private val objects = planned.objects.associate { entry ->
        val reference = (entry.before ?: checkNotNull(entry.after))
        if (reference.tenantId != tenantId || entry.after?.let { it.tenantId != tenantId } == true) {
            throw ScopeViolation()
        }
        check(entry.after?.let { it.typeId == reference.typeId && it.id == reference.id } != false)
        (reference.typeId to reference.id) to if (after) entry.after else entry.before
    }
    private val replaced = planned.relations.associate { entry ->
        val relation = entry.relation
        val version = if (after) entry.after else entry.before
        val id = UUID.nameUUIDFromBytes(
            (relation.relationTypeId + "\u0000" + relation.sourceId + relation.targetId).toByteArray(),
        )
        relation to version?.let {
            ViewRelation(RelationInstance(tenantId, id, relation.relationTypeId, relation.sourceId,
                relation.targetId, 0), it.dormant)
        }
    }
    private val countChanges = planned.relations.associate { entry ->
        entry.relation to if (!after) 0L else when {
            entry.before == null -> 1L
            entry.after == null -> -1L
            else -> 0L
        }
    }

    init {
        if (source.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
        check(objects.size == planned.objects.size && replaced.size == planned.relations.size)
    }

    override fun find(typeId: String, objectId: UUID): ObjectInstance? {
        val key = typeId to objectId
        if (key in objects) return objects[key]
        val found = StoreAnswers.own(tenantId, listOfNotNull(source.find(typeId, objectId)), ObjectInstance::tenantId)
        kept(found.all { it.typeId == typeId && it.id == objectId })
        return found.singleOrNull()
    }

    override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> {
        val additions = objects.values.filterNotNull().asSequence().filter { it.typeId == typeId }
            .filter { greater(it.id, after) }
        val untouched = untouched(after, limit, { id -> source.page(typeId, id, limit) },
            { it.typeId == typeId }, ObjectInstance::tenantId, ObjectInstance::id) { (typeId to it.id) !in objects }
        return (additions + untouched).sortedBy { it.id.toString() }.take(limit).toList()
    }

    /**
     * Vorherbild: die Formen der Lesesicht. Nachherbild eines geänderten Objekts: für ein Attribut aus
     * `afterEqualityForms` dessen Formen; für ein gesetztes Attribut ohne Eintrag und für eines, das `after` nicht mehr
     * trägt, die leere Liste; sonst die der Lesesicht (SPEC-388 Nr. 1 b)).
     */
    override fun equalityForms(typeId: String, objectId: UUID, attributeId: String): List<EqualityForm> {
        val entry = changes[typeId to objectId]
        if (!after || entry == null) return source.equalityForms(typeId, objectId, attributeId)
        entry.afterEqualityForms[attributeId]?.let { return it }
        val now = entry.after?.properties?.get(attributeId) ?: return emptyList()
        val set = entry.before?.properties?.get(attributeId) != now
        return if (set) emptyList() else source.equalityForms(typeId, objectId, attributeId)
    }

    /** Nur ein im Nachherbild gesetzter Wert hat eigene Formen (SPEC-388 Nr. 1 d)). */
    internal fun calculationForms(typeId: String, objectId: UUID, attributeId: String, form: String): List<EqualityForm>? {
        val entry = changes[typeId to objectId]
        if (after && entry != null && entry.after?.properties?.get(attributeId) == PseudonymizedValue(form)) {
            entry.afterEqualityForms[attributeId]?.let { return it }
            if (entry.before?.properties?.get(attributeId) != PseudonymizedValue(form)) return emptyList()
        }
        return source.valueEqualityForms(typeId, objectId, attributeId, form)
    }

    override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long =
        source.count(relationTypeId, nodeId, end) + countChanges.entries
            .filter { it.key.relationTypeId == relationTypeId && it.key.at(end) == nodeId }.sumOf { it.value }

    override fun relations(
        relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
    ): List<ViewRelation> {
        val additions = replaced.asSequence().filter { (ref, value) ->
            value != null && ref.relationTypeId == relationTypeId && ref.at(end) == nodeId &&
                greater(value.relation.relationId, after)
        }.map { checkNotNull(it.value) }
        val untouched = untouched(after, limit, { id -> source.relations(relationTypeId, nodeId, end, id, limit) },
            { it.relation.relationTypeId == relationTypeId && it.relation.mutationRef().at(end) == nodeId },
            { it.relation.tenantId }, { it.relation.relationId }) { it.relation.mutationRef() !in replaced }
        return (additions + untouched).sortedBy { it.relation.relationId.toString() }.take(limit).toList()
    }

    private fun RelationRef.at(end: RelationEnd): UUID =
        if (end == RelationEnd.SOURCE) sourceId else targetId

    private fun greater(id: UUID, other: UUID?): Boolean = other == null || id.follows(other)

    /**
     * Bis zu [limit] Zeilen des Mandanten hinter [after], die [keep] erfüllen. Ende und nächster Beginn folgen aus den
     * gelieferten Zeilen, auch aus verworfenen.
     */
    private fun <T> untouched(
        after: UUID?, limit: Int, page: (UUID?) -> List<T>, selected: (T) -> Boolean, tenantOf: (T) -> TenantId,
        id: (T) -> UUID, keep: (T) -> Boolean,
    ): List<T> {
        require(limit > 0)
        val candidates = ArrayList<T>()
        var cursor = after
        do {
            val rows = page(cursor)
            kept(StoreAnswers.isPage(rows.map(id), cursor, limit))
            val own = StoreAnswers.own(tenantId, rows, tenantOf)
            kept(own.all(selected))
            own.filterTo(candidates, keep)
            if (rows.size < limit) break
            cursor = id(rows.last())
        } while (candidates.size < limit)
        return candidates.take(limit)
    }

    private fun kept(contract: Boolean) = StoreAnswers.require(contract, ErrorCode.POLICY_UNAVAILABLE)
}
