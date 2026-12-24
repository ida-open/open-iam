package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.testing.ObjectSeed
import io.github.pt9912.openiam.blf.testing.PolicyDataSourceSubject
import io.github.pt9912.openiam.blf.testing.PolicyFindFailureControl
import java.util.UUID

/**
 * Aufbau der Fälle von `PolicyDataSource` auf dem DDL-Fixture `policydaten` (SPEC-542 Anm. 10 Nr. 8) mit den Typen
 * [DdlFixtureQuellen.policyDataTypes]. Der Vertrag nennt Kennungen mit Bindestrich und legt Objekte jedes Typs als
 * `contract_object` an; die Fixture übersetzt die Kennungen und legt fehlende Enden einer Relation als `contract_node`
 * an.
 */
internal object PolicyDatenSicht {
    private const val OBJECT = "contract_object"
    private const val NODE = "contract_node"
    private val snapshots = DdlFixtureQuellen.policyDataTypes

    fun subjekt(unitOfWork: UnitOfWork): PolicyDataSourceSubject {
        val plainObjects = PostgresRegisteredObjectStore(snapshots)
        val objects = object : ObjectStore by plainObjects {
            override fun insert(
                tx: Transaction,
                tenantId: TenantId,
                instance: ObjectInstance,
                equalityForms: Map<String, List<EqualityForm>>,
                causes: StandCauses,
            ) = plainObjects.insert(tx, tenantId, instance.copy(typeId = OBJECT), equalityForms, causes)

            override fun update(
                tx: Transaction,
                tenantId: TenantId,
                instance: ObjectInstance,
                expectedVersion: Long,
                equalityForms: Map<String, List<EqualityForm>>,
                writtenProperties: Map<String, ObjectValue?>,
                causes: StandCauses,
            ) = plainObjects.update(
                tx, tenantId, instance.copy(typeId = OBJECT), expectedVersion, equalityForms, writtenProperties, causes,
            )

            override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
                plainObjects.versions(tx, tenantId, OBJECT, objectId).map { it.copy(typeId = typeId) }

            override fun delete(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
            ) = plainObjects.delete(tx, tenantId, OBJECT, objectId, expectedVersion)

            override fun removeForms(
                tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, keyId: String, limit: Int,
            ) = plainObjects.removeForms(tx, tenantId, OBJECT, attributeId, keyId, limit)
        }
        val relations = mitEnden(PostgresRelationStore(snapshots), plainObjects)
        val source = Uebersetzt(PostgresPolicyDataSource(snapshots))
        return PolicyDataSourceSubject(
            unitOfWork, source, objects, relations,
            ObjectSeed { tx, tenant, instance -> objects.insertFixture(tx, tenant, instance) },
        )
    }

    private fun mitEnden(relations: RelationStore, objects: ObjectStore) = object : RelationStore by relations {
        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
            val version = snapshots.single { it.typeId == NODE }.version
            for (id in setOf(relation.sourceId, relation.targetId)) {
                if (objects.find(tx, tenantId, NODE, id, false) == null) {
                    objects.insertFixture(tx, tenantId, ObjectInstance(tenantId, id, NODE, version, 1, emptyMap()))
                }
            }
            relations.insert(tx, tenantId, relation.copy(relationTypeId = relation.relationTypeId.replace('-', '_')), causes)
        }
    }

    /** Übersetzt die Kennungen des Vertrags in die der Tabellen; [setFindFailure] lässt `find` der Sicht scheitern. */
    private class Uebersetzt(private val delegate: PolicyDataSource) : PolicyDataSource, PolicyFindFailureControl {
        private var findFailure: Throwable? = null

        override fun setFindFailure(failure: Throwable?) {
            findFailure = failure
        }

        override fun view(
            tx: Transaction,
            scope: TransactionScope,
            restricted: RestrictedRelationSource?,
        ): PolicyReadView {
            val adapted = restricted?.let { source ->
                RestrictedRelationSource { t, tenant, refs ->
                    val contractRefs = refs.map { it.copy(relationTypeId = it.relationTypeId.replace('_', '-')) }
                    source.restricted(t, tenant, contractRefs)
                }
            }
            val view = delegate.view(tx, scope, adapted)
            return object : PolicyReadView by view {
                override fun find(typeId: String, objectId: UUID): ObjectInstance? {
                    findFailure?.let { throw it }
                    return view.find(typeId.replace('-', '_'), objectId)?.copy(typeId = typeId)
                }

                override fun page(typeId: String, after: UUID?, limit: Int) =
                    view.page(typeId.replace('-', '_'), after, limit).map { it.copy(typeId = typeId) }

                override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) =
                    view.count(relationTypeId.replace('-', '_'), nodeId, end)

                override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
                    view.equalityForms(typeId.replace('-', '_'), objectId, attributeId)

                override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String) =
                    view.valueEqualityForms(typeId.replace('-', '_'), objectId, attributeId, form)

                override fun relations(
                    relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
                ) =
                    view.relations(relationTypeId.replace('-', '_'), nodeId, end, after, limit).map {
                        ViewRelation(it.relation.copy(relationTypeId = relationTypeId), it.dormant)
                    }
            }
        }
    }
}
