package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.ObjectSeed
import io.github.pt9912.openiam.blf.testing.PolicyDataSourceContract
import io.github.pt9912.openiam.blf.testing.PolicyDataSourceSubject
import io.github.pt9912.openiam.blf.testing.PolicyFindFailureControl
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class PostgresPolicyDataSourceDurchstichTest {
    @Test
    fun `PDS-CT und Isolation laufen auf der registrierten PostgreSQL-Lesesicht`(@TempDir work: Path) {
        installDerivedSchema(TEMPLATE, Referenzschema.registry(registry), work)
        var serial = 0
        val result = PolicyDataSourceContract.run("postgresql") { subject(createProbeDatabase("pds_case_${++serial}", TEMPLATE)) }
        result.assertPassed()
    }

    private fun subject(url: String): PolicyDataSourceSubject {
        val unitOfWork = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val tenants = PostgresTenantRegistry()
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            listOf(ContractTenants.A, ContractTenants.B).forEach { tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH)) }
        }
        val plainObjects = PostgresRegisteredObjectStore(registry.snapshots)
        val plainRelations = PostgresRelationStore(registry.snapshots)
        val objects = object : ObjectStore by plainObjects {
            override fun insert(
                tx: Transaction, tenantId: TenantId, instance: ObjectInstance, equalityForms: Map<String, List<EqualityForm>>,
            ) = plainObjects.insert(tx, tenantId, instance.copy(typeId = OBJECT), equalityForms)
        }
        val relations = endpointFixture(plainRelations, plainObjects)
        val source = ContractPolicyData(PostgresPolicyDataSource(registry.snapshots))
        return PolicyDataSourceSubject(unitOfWork, source, objects, relations, ObjectSeed { tx, tenant, instance -> objects.insert(tx, tenant, instance) })
    }

    private fun endpointFixture(relations: RelationStore, objects: ObjectStore) = object : RelationStore by relations {
        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance) {
            val snapshot = checkNotNull(registry.snapshot(NODE))
            for (id in setOf(relation.sourceId, relation.targetId)) {
                if (objects.find(tx, tenantId, NODE, id, false) == null) {
                    objects.insert(tx, tenantId, ObjectInstance(tenantId, id, NODE, snapshot.version, 1, emptyMap()))
                }
            }
            relations.insert(tx, tenantId, relation.copy(relationTypeId = relation.relationTypeId.replace('-', '_')))
        }
    }

    private companion object {
        const val TEMPLATE = "pds_template"
        const val OBJECT = "contract_object"
        const val NODE = "contract_node"
        val registry = Basiskomposition.registry(listOf(PdsTypes))
    }
}

/** Der Vertrag verwendet Bindestriche und freie Beziehungsenden; der Adapter übersetzt nur die Fixture-Kennungen. */
private class ContractPolicyData(private val delegate: PolicyDataSource) : PolicyDataSource, PolicyFindFailureControl {
    private var findFailure: Throwable? = null

    override fun setFindFailure(failure: Throwable?) {
        findFailure = failure
    }

    override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView {
        val adapted = restricted?.let { source ->
            RestrictedRelationSource { t, tenant, refs ->
                source.restricted(t, tenant, refs.map { it.copy(relationTypeId = it.relationTypeId.replace('_', '-')) })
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

            override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
                view.relations(relationTypeId.replace('-', '_'), nodeId, end, after, limit).map {
                    ViewRelation(it.relation.copy(relationTypeId = relationTypeId), it.dormant)
                }
        }
    }
}

private object PdsTypes : TypeModuleProvider {
    override val types = listOf(PdsObject::class.java, PdsNode::class.java)
}

@ObjectType("contract_object")
private data class PdsObject(
    val name: String,
    @Calculated val calculated: String?,
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val pseudonym: String?,
)

@ObjectType("contract_node")
@Relation(id = "contract_link", target = "contract_node", min = 0)
@Relation(id = "contract_other_link", target = "contract_node", min = 0)
private class PdsNode
