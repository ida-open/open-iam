package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import java.util.UUID

/**
 * `PolicyDataSource` der Basiskomposition: Die Sicht führt weder Objekte noch Beziehungen. Das genügt allein der festen
 * Zuteilung `GrantPolicy`, die die Lesesicht nicht liest; diese Komposition bindet die ausgelieferte Policy nicht ein,
 * für die der Persistenzadapter den Vertrag nach SPEC-388 Nr. 1 erfüllen muss. Die Klasse liegt in der Komposition und
 * ist nicht öffentlich, damit keine Komposition mit einer lesenden Policy sie als Ersatz der Pflicht bindet.
 */
internal object NoPolicyData : PolicyDataSource {
    override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView =
        object : PolicyReadView {
            override val scope = scope
            override val transaction = tx

            override fun find(typeId: String, objectId: UUID): ObjectInstance? = null

            override fun page(typeId: String, after: UUID?, limit: Int) = emptyList<ObjectInstance>()

            override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = 0L

            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
                emptyList<EqualityForm>()

            override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
                List<EqualityForm>? = null

            override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
                emptyList<ViewRelation>()
        }
}
