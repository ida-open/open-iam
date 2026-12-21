package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork

/** Zwei Instanzen der ausgelieferten Policy lesen denselben Modellstand und dieselben Objekte je Mandant. */
internal class ModelContractWorld : CatalogView {
    private val determinations = MemoryDeterminations()
    private val settings = object : PolicyDeterminations by determinations, PolicyModelPlacement by determinations {
        override fun determine(tenantId: TenantId, determination: Determination) {
            val entries = determinations.of(tenantId) + determination
            val content = packageOf(tenantId, entries)
            val stand = content.stand
            val scope = TransactionScope.Tenant(tenantId)
            val checked = unit.execute(scope) { tx ->
                policy().checkCandidate(tx, scope, PackageRef(stand.packageId, stand.version, stand.digest),
                    content.canonical)
            }
            if (determination.action == "tenant.manage") {
                val path = "$.policyModel.rules[${entries.lastIndex}].actions[0]"
                check(checked.contentErrors.any { it.code == ErrorCode.RULE_PACKAGE_REJECTED && it.fieldPath == path })
            } else {
                check(checked.contentErrors.isEmpty() && checked.testResults.single().passed) { checked.toString() }
                determinations.determine(tenantId, determination)
            }
        }
    }
    private val unit = MemoryUnitOfWork(MemoryDatabase())
    private val objects = MemoryObjectStore(null)
    private val relations = MemoryRelationStore(null)
    private val memory = MemoryPolicyData(null, determinations)
    private val data = object : PolicyDataSource, PolicyFindFailureControl by memory {
        override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?) =
            memory.view(tx, scope, restricted).also { check(determinations.available) { "Lesesicht nicht erreichbar" } }
    }

    override fun snapshot(typeId: String) = ContractModelRules.types.find { it.typeId == typeId }

    override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent? {
        check(scope == tx.scope)
        val tenant = (scope as TransactionScope.Tenant).tenantId
        val entries = determinations.of(tenant)
        if (entries.isEmpty()) return null
        return packageOf(tenant, entries)
    }

    private fun packageOf(tenant: TenantId, entries: List<Determination>): RuleStandContent {
        val stand = determinations.modelOf(tenant) ?: ModelStand("contract", "1", 1)
        val rules = entries.mapIndexed(ContractModelRules::rule)
        val canonical = CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to stand.packageId,
            "version" to stand.version, "policyModel" to mapOf("rules" to rules, "testCases" to listOf(schemaCase()),
                "protectedAttributes" to emptyList<Any>())))
        return RuleStandContent(RuleStand(stand.packageId, stand.version, "sha256:" + Sha256.hex(canonical),
            stand.sequence), canonical)
    }

    /** Die Fixtures vergeben keine Erlaubnis zum Lesen des Schemas. */
    private fun schemaCase() = mapOf(
        "caseId" to "schema", "expected" to "DENY",
        "state" to listOf("identities", "principals", "objects", "relations", "roles", "records")
            .associateWith { emptyList<Any>() },
        "request" to mapOf("action" to "schema.read", "resource" to mapOf("kind" to "TENANT"),
            "principal" to mapOf("issuer" to "https://contract.example", "principalId" to "reader")),
    )

    private fun policy() = TenantModelPolicy({ this }, ::snapshot, { _, _, _ -> null }, ContractModelRules.types,
        determinations::remove)

    fun subject() = PolicySubject(policy(), policy(), settings, unit, data, ObjectSeed(::insert))

    private fun insert(tx: Transaction, tenant: TenantId, instance: ObjectInstance) {
        val key = ContractModelRules.KEY to TypedValue.Text(instance.id.toString())
        objects.insertFixture(tx, tenant, instance.copy(properties = instance.properties + key))
        if (instance.typeId == PolicyFixtures.TYPE && instance.id == PolicyFixtures.first) {
            relations.insert(tx, tenant, RelationInstance(tenant, contractId(80), ContractModelRules.SUBJECT,
                instance.id, PolicyFixtures.identity, 1), fixtureOperationCauses)
        }
    }
}
