package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import java.util.UUID

/** Objekt- und Relationssicht in der bestehenden PostgreSQL-Transaktion (SPEC-388 Nr. 7). */
class PostgresPolicyDataSource internal constructor(
    snapshots: Collection<SchemaSnapshot>,
    private val objects: PostgresRegisteredObjectStore,
    private val relations: PostgresRelationStore,
) : PolicyDataSource {
    constructor(snapshots: Collection<SchemaSnapshot>) :
        this(snapshots, PostgresRegisteredObjectStore(snapshots), PostgresRelationStore(snapshots))

    private val types = snapshots.map { it.typeId }.toSet()
    private val relationTypes = snapshots.flatMap { it.relationDefinitions }.map { it.relationId }.toSet()

    /** Nach dem Abbruch der Transaktion endet `view` mit einer `IllegalStateException` (SPEC-441 Nr. 2 a)). */
    override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView {
        if (tx.scope != scope) throw ScopeViolation()
        (tx as? JdbcTransaction)?.requireOpen()
        return View(tx, restricted)
    }

    private inner class View(
        override val transaction: Transaction,
        private val restricted: RestrictedRelationSource?,
    ) : BudgetedPolicyReadView {
        override val scope = transaction.scope
        private val tenant = (scope as? TransactionScope.Tenant)?.tenantId

        override fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T =
            (transaction as? JdbcTransaction ?: error("Transaktion stammt nicht aus PostgresUnitOfWork"))
                .withinPolicyBudget(timeoutMillis, work)

        override fun find(typeId: String, objectId: UUID) =
            tenant?.takeIf { typeId in types }?.let { objects.find(transaction, it, typeId, objectId, false) }

        override fun page(typeId: String, after: UUID?, limit: Int) =
            tenant?.takeIf { typeId in types }?.let { id ->
                objects.page(transaction, id, typeId, after, limit).map { checkNotNull(find(typeId, it.id)) }
            }.orEmpty()

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long =
            tenant?.takeIf { relationTypeId in relationTypes }?.let {
                relations.count(transaction, it, relationTypeId, nodeId, end)
            } ?: 0L

        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String): List<EqualityForm> =
            tenant?.takeIf { typeId in types }
                ?.let { objects.equalityForms(transaction, it, typeId, objectId, attributeId) }.orEmpty()

        override fun valueEqualityForms(
            typeId: String, objectId: UUID, attributeId: String, form: String,
        ): List<EqualityForm>? =
            tenant?.takeIf { typeId in types }
                ?.let { objects.valueEqualityForms(transaction, it, typeId, objectId, attributeId, form) }

        override fun relations(
            relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
        ): List<ViewRelation> {
            val id = tenant?.takeIf { relationTypeId in relationTypes } ?: return emptyList()
            val rows = when (end) {
                RelationEnd.SOURCE -> relations.bySource(transaction, id, relationTypeId, nodeId, after, limit)
                RelationEnd.TARGET -> relations.byTarget(transaction, id, relationTypeId, nodeId, after, limit)
            }
            if (restricted == null || rows.isEmpty()) return rows.map { ViewRelation(it, false) }
            val refs = rows.map { RelationRef(it.relationTypeId, it.sourceId, it.targetId) }
            val flags = restricted.restricted(transaction, id, refs)
            check(flags.size == rows.size) { "Ruhend-Kennzeichen passen nicht zur Relationsseite" }
            return rows.zip(flags, ::ViewRelation)
        }
    }
}
