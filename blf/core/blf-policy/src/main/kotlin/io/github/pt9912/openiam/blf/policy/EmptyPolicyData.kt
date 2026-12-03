package io.github.pt9912.openiam.blf.policy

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
 * `PolicyDataSource`, dessen Sicht weder Objekte noch Beziehungen führt. Sie genügt einer Umsetzung, die die Lesesicht
 * nicht liest, wie [GrantPolicy].
 *
 * Grenze: Die Sicht des Persistenzadapters (SPEC-388 Nr. 7) liefert die Daten der Datenhaltung; sie kommt mit
 * `wave-003-persistenz`.
 */
object EmptyPolicyData : PolicyDataSource {
    override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView =
        object : PolicyReadView {
            override val scope = scope
            override val transaction = tx

            override fun find(typeId: String, objectId: UUID): ObjectInstance? = null

            override fun page(typeId: String, after: UUID?, limit: Int) = emptyList<ObjectInstance>()

            override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = 0L

            override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
                emptyList<ViewRelation>()
        }
}
