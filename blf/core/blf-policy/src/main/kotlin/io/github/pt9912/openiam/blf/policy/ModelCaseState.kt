package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ViewRelation
import java.util.UUID

internal data class CaseEdge(val id: UUID, val type: String, val source: UUID, val target: UUID, val dormant: Boolean) {
    fun touches(node: UUID, end: RelationEnd) = node == if (end == RelationEnd.SOURCE) source else target
}

/**
 * Sicht eines Prüffalls: Zwei pseudonymisierte Werte gespeicherter Objekte sind genau bei gleicher Textform gleich
 * (SPEC-385 Nr. 4 a)); der Prüffall hat keine Schlüssel und nennt keine Gleichheitsformen.
 */
internal interface CaseFormView : PolicyReadView

/** Die Modellprüfung benutzt allein die Ausgangslage des jeweiligen Prüffalls (SPEC-384 Nr. 4). */
internal class ModelCaseState(
    private val objects: Map<Pair<String, UUID>, Map<String, ObjectValue>>,
    private val edges: List<CaseEdge>,
) {
    fun view(tx: Transaction, tenant: TenantId): PolicyReadView = object : CaseFormView {
        override val scope = tx.scope
        override val transaction = tx

        override fun find(typeId: String, objectId: UUID) = objects[typeId to objectId]?.let {
            ObjectInstance(tenant, objectId, typeId, "", 1, it)
        }

        override fun page(typeId: String, after: UUID?, limit: Int) = objects.keys.asSequence()
            .filter { it.first == typeId && (after == null || it.second.toString() > after.toString()) }
            .sortedBy { it.second.toString() }.take(limit).map { checkNotNull(find(it.first, it.second)) }.toList()

        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) = emptyList<EqualityForm>()

        override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String) =
            find(typeId, objectId)?.let { emptyList<EqualityForm>() }

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) =
            edges.count { it.type == relationTypeId && it.touches(nodeId, end) }.toLong()

        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
            edges.asSequence().filter {
                it.type == relationTypeId && it.touches(nodeId, end) && (after == null || it.id > after)
            }.take(limit).map {
                ViewRelation(RelationInstance(tenant, it.id, it.type, it.source, it.target, 1), it.dormant)
            }.toList()
    }
}
