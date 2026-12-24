package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID

/** Daten des neutralen BLF-Profils im PostgreSQL-Lesestand des Aufrufs. */
class BlfObjectPolicyData(private val objects: ObjectStoreReads) : PolicyDataSource {
    override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView {
        if (tx.scope != scope) throw ScopeViolation()
        val tenantId = (scope as? TransactionScope.Tenant)?.tenantId ?: throw ScopeViolation()
        if (restricted != null) throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        return object : PolicyReadView {
            override val scope = scope
            override val transaction = tx
            override fun find(typeId: String, objectId: UUID) = objects.find(tx, tenantId, typeId, objectId, false)

            override fun page(typeId: String, after: UUID?, limit: Int) =
                objects.page(tx, tenantId, typeId, after, limit).mapNotNull { find(typeId, it.id) }

            override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Nothing =
                throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)

            override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int):
                Nothing = throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)

            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String): Nothing =
                throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)

            override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
                Nothing = throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        }
    }
}
