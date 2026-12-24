package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.testing.PolicyFindFailureControl
import java.util.UUID

/** `PolicyDataSource` im Speicher über den Objekten und Beziehungen derselben Datenhaltung. */
class MemoryPolicyData(
    private val defect: PolicyDefect?,
    private val determinations: MemoryDeterminations,
) : PolicyDataSource, PolicyFindFailureControl {
    private var findFailure: Throwable? = null
    private var frozen: Pair<List<Pair<String, ObjectInstance>>, List<RelationInstance>>? = null

    private fun stand(tx: Transaction): Pair<List<Pair<String, ObjectInstance>>, List<RelationInstance>> {
        val memory = tx.memory()
        val live = memory.entries("object").map { it.key.tenant.orEmpty() to it.value as ObjectInstance } to
            memory.entries("relation").values.map { it as RelationInstance }
        if (defect != PolicyDefect.VIEW_STALE_SNAPSHOT) return live
        return frozen ?: live.also { frozen = it }
    }

    override fun setFindFailure(failure: Throwable?) {
        findFailure = failure
    }

    override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView {
        val failing = defect == PolicyDefect.POLICY_VIEW_THROWS_ON_OUTAGE && !determinations.available
        check(!failing) { "Sicht nicht erreichbar" }
        val (objects, relations) = stand(tx)
        val tenant = (scope as? TransactionScope.Tenant)?.tenantId
        val sees = tenant != null || defect == PolicyDefect.VIEW_INSTALLATION_SEES_TENANTS
        return MemoryPolicyView(scope, tx, defect, restricted, tenant, sees, objects, relations) { findFailure }
    }
}

internal class MemoryPolicyView(
    override val scope: TransactionScope,
    override val transaction: Transaction,
    private val defect: PolicyDefect?,
    private val restricted: RestrictedRelationSource?,
    private val tenant: TenantId?,
    private val sees: Boolean,
    private val objects: List<Pair<String, ObjectInstance>>,
    private val relations: List<RelationInstance>,
    private val findFailure: () -> Throwable?,
) : PolicyReadView {
    private val valueForms = MemoryValueFormsView(transaction.memory(), tenant, defect)

    override fun valueEqualityForms(
        typeId: String, objectId: UUID, attributeId: String, form: String,
    ): List<EqualityForm>? = valueForms.read(FormsKey(typeId, objectId, attributeId), form)

    private val byId: Comparator<UUID> =
        if (defect == PolicyDefect.VIEW_PAGE_SIGNED_ORDER) Comparator(::signed) else unsignedUuidOrder

    private fun signed(left: UUID, right: UUID): Int {
        val high = left.mostSignificantBits.compareTo(right.mostSignificantBits)
        return if (high != 0) high else left.leastSignificantBits.compareTo(right.leastSignificantBits)
    }

    private fun visibleObjects(typeId: String, ignoreTenant: Boolean) = objects
        .filter { sees && (ignoreTenant || tenant == null || it.first == tenant.value) && it.second.typeId == typeId }
        .map { shown(it.second) }

    private fun shown(instance: ObjectInstance): ObjectInstance {
        val properties = instance.properties.mapNotNull { (name, value) ->
            when {
                value === UndeterminedValue && defect == PolicyDefect.VIEW_UNDETERMINED_MISSING -> null
                value is PseudonymizedValue && defect == PolicyDefect.VIEW_PSEUDONYM_AS_TEXT ->
                    name to TypedValue.Text(value.form)
                else -> name to value
            }
        }.toMap()
        return instance.copy(properties = properties)
    }

    override fun find(typeId: String, objectId: UUID): ObjectInstance? {
        findFailure()?.let { failure ->
            if (defect == PolicyDefect.VIEW_FIND_OUTAGE_AS_MISSING) return null
            throw failure
        }
        return visibleObjects(typeId, defect == PolicyDefect.VIEW_FIND_IGNORES_TENANT).firstOrNull { it.id == objectId }
    }

    fun knowsForeignObject(typeId: String?, objectId: UUID?): Boolean = objects.any { (owner, instance) ->
        owner != tenant?.value && instance.typeId == typeId && instance.id == objectId
    }

    override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> {
        val ordered = visibleObjects(typeId, defect == PolicyDefect.VIEW_PAGE_IGNORES_TENANT)
            .sortedWith { left, right -> byId.compare(left.id, right.id) }
        val behind = if (after == null) ordered else ordered.dropWhile {
            val order = byId.compare(it.id, after)
            if (defect == PolicyDefect.VIEW_PAGE_AFTER_INCLUSIVE) order < 0 else order <= 0
        }
        return if (defect == PolicyDefect.VIEW_PAGE_IGNORES_LIMIT) behind else behind.take(limit)
    }

    private fun touching(relationTypeId: String, nodeId: UUID, end: RelationEnd) = relations.filter {
        sees && (tenant == null || it.tenantId == tenant || defect == PolicyDefect.VIEW_RELATIONS_IGNORE_TENANT) &&
            it.relationTypeId == relationTypeId &&
            if (end == RelationEnd.SOURCE || defect == PolicyDefect.VIEW_IGNORES_END) {
                it.sourceId == nodeId
            } else {
                it.targetId == nodeId
            }
    }

    override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long =
        touching(relationTypeId, nodeId, end).size.toLong() + if (defect == PolicyDefect.VIEW_COUNT_OFF_BY_ONE) 1 else 0

    override fun relations(
        relationTypeId: String,
        nodeId: UUID,
        end: RelationEnd,
        after: UUID?,
        limit: Int,
    ): List<ViewRelation> {
        val ordered = touching(relationTypeId, nodeId, end).sortedWith { left, right ->
            unsignedUuidOrder.compare(left.relationId, right.relationId)
        }
        val inclusive = defect == PolicyDefect.VIEW_RELATIONS_AFTER_INCLUSIVE
        val behind = if (after == null) ordered else ordered.dropWhile {
            val order = unsignedUuidOrder.compare(it.relationId, after)
            if (inclusive) order < 0 else order <= 0
        }
        val page = (if (defect == PolicyDefect.VIEW_RELATIONS_SKIP && after != null) behind.drop(1) else behind)
            .take(limit)
        return page.zip(dormant(page)).map { (relation, dormant) -> ViewRelation(relation, dormant) }
    }

    override fun equalityForms(typeId: String, objectId: UUID, attributeId: String): List<EqualityForm> {
        if (!sees) return emptyList()
        val owners = if (defect == PolicyDefect.VIEW_FORMS_IGNORE_TENANT) {
            objects.map { it.first }.distinct()
        } else listOfNotNull(tenant?.value)
        val stored = owners.asSequence().mapNotNull { owner ->
            transaction.memory().get(Key("object-forms", owner, FormsKey(typeId, objectId, attributeId))) as List<*>?
        }.firstOrNull().orEmpty().map { it as EqualityForm }
        return if (defect == PolicyDefect.VIEW_FORMS_UNSORTED) stored else stored.sortedBy { it.keyId }
    }

    private fun dormant(page: List<RelationInstance>): List<Boolean> {
        if (page.isEmpty()) return emptyList()
        val source = restricted
        if (source == null) return page.map { defect == PolicyDefect.VIEW_DORMANT_WITHOUT_SOURCE }
        val asked = source.restricted(transaction, tenant ?: TenantId("installation"), page.map(::ref))
        return if (defect == PolicyDefect.VIEW_DORMANT_IGNORED) page.map { false } else asked
    }

    private fun ref(relation: RelationInstance) =
        RelationRef(relation.relationTypeId, relation.sourceId, relation.targetId)
}
