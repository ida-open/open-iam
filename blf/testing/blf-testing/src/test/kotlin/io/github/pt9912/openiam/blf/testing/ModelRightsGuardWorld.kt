package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CalculatedValuePreview
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.ModelRightsChangeGuard
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import java.time.Instant
import java.util.UUID

/**
 * Zwei Instanzen von `ModelRightsChangeGuard` über demselben Modell, denselben Objekten und Rollen je Mandant. Jede
 * Identität hält [BASE], die Berechtigung der Erlaubnisse mit Weg. Gezählt wird jeder Zugriff auf Sicht, Modell,
 * Zuordnung, Rollen, vorgemerkte Beziehungen, Vorschau und Sperre. [delivered] ändert die Lesesicht, die der Speicher
 * liefert.
 */
internal class ModelRightsGuardWorld(
    private val delivered: (PolicyReadView) -> PolicyReadView = { it },
) : RightsModels, CatalogView {
    private val unit = MemoryUnitOfWork(MemoryDatabase())
    private val objects = MemoryObjectStore(null)
    private val relations = MemoryRelationStore(null)
    private val memory = MemoryPolicyData(null, MemoryDeterminations())
    private val rules = mutableMapOf<TenantId, MutableList<Map<String, Any>>>()
    private val permissions = mutableMapOf<Pair<TenantId, UUID>, MutableSet<String>>()
    private val identities = mutableMapOf<Triple<TenantId, String, String>, ActorRecord>()
    private var accesses = 0L
    private var relationCount = 0L

    fun subject() = RightsChangeGuardSubject(guard(), guard(), this, unit, { _, _ -> }, { accesses }, reportsModel = true)

    override fun snapshot(typeId: String) = TYPES.find { it.typeId == typeId }

    override fun activeStand(tenantId: TenantId) = rules[tenantId]?.let {
        AuditEvaluation("contract", it.size.toString(), matchedRuleIds = emptyList())
    }

    override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent? {
        accesses++
        val active = rules[(scope as TransactionScope.Tenant).tenantId] ?: return null
        val model = mapOf("rules" to active, "testCases" to emptyList<Any>(), "protectedAttributes" to emptyList<Any>())
        val version = active.size.toString()
        val canonical = CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to "contract",
            "version" to version, "policyModel" to model))
        return RuleStandContent(RuleStand("contract", version, "sha256:" + Sha256.hex(canonical), active.size.toLong()),
            canonical)
    }

    override fun addObject(tenantId: TenantId, objectId: UUID) =
        addInstance(ObjectInstance(tenantId, objectId, OBJECT_TYPE, OBJECT_SCHEMA, 1, emptyMap()))

    override fun addInstance(instance: ObjectInstance) =
        unit.inTenant(instance.tenantId) { tx -> objects.insertFixture(tx, instance.tenantId, instance) }

    override fun addActor(tenantId: TenantId, actor: ActorRecord) {
        val id = checkNotNull(actor.identityId)
        identities[Triple(tenantId, actor.issuer, actor.principalId)] = actor
        permissions[tenantId to id] = mutableSetOf(BASE)
        addInstance(ObjectInstance(tenantId, id, IDENTITY, OBJECT_SCHEMA, 1, emptyMap()))
    }

    override fun addRelation(tenantId: TenantId, relation: RelationRef) = unit.inTenant(tenantId) { tx ->
        val stored = RelationInstance(tenantId, UUID(1, ++relationCount), relation.relationTypeId, relation.sourceId,
            relation.targetId, 1)
        relations.insert(tx, tenantId, stored, fixtureOperationCauses)
    }

    override fun grantPermission(tenantId: TenantId, identityId: UUID, permission: String) {
        permissions.getValue(tenantId to identityId) += permission
    }

    override fun allowReadVia(tenantId: TenantId, relationTypeId: String) =
        activate(tenantId, mapOf("permission" to BASE, "path" to listOf(step(relationTypeId))))

    override fun allowReadWhen(tenantId: TenantId, condition: RightsReadCondition) {
        val attribute = mapOf("op" to "attr", "source" to "resource", "name" to condition.attributeId)
        val literal = mapOf("op" to "literal", "type" to "TEXT", "value" to condition.value)
        val path = condition.relationTypeId?.let { mapOf("path" to listOf(step(it))) }.orEmpty()
        activate(tenantId, path + mapOf("permission" to (condition.permission ?: BASE),
            "condition" to mapOf("op" to "eq", "args" to listOf(attribute, literal))))
    }

    private fun activate(tenantId: TenantId, parts: Map<String, Any>) {
        val active = rules.getOrPut(tenantId, ::mutableListOf)
        active += parts + mapOf("ruleId" to "rule_${active.size}", "effect" to "ALLOWANCE",
            "actions" to listOf("object.read"), "resource" to mapOf("typeId" to OBJECT_TYPE))
    }

    private fun step(relation: String) = mapOf("relation" to relation, "direction" to "FORWARD", "repeat" to "ONCE")

    private fun guard(): ModelRightsChangeGuard {
        val policy = TenantModelPolicy({ this }, ::snapshot, { _, _, _ -> null }, TYPES)
        val data = PolicyDataSource { tx, scope, restricted ->
            accesses++
            delivered(memory.view(tx, scope, restricted))
        }
        val preview = object : CalculatedValuePreview {
            override fun preview(
                tx: Transaction, tenantId: TenantId, change: PlannedChange, selection: PreviewSelection,
            ): PreviewResult {
                accesses++
                return PreviewResult.Values(emptyList(), 0, emptyList())
            }
        }
        val planned = object : PlannedRelationSource {
            override fun planned(
                tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?, at: Instant,
            ): List<RelationRef> {
                accesses++
                return emptyList()
            }
        }
        return ModelRightsChangeGuard(policy, data, Principals(), preview, Roles(), planned,
            { _, _, refs -> refs.map { false } }, lockAssignments = { _, _ -> accesses++ })
    }

    private inner class Roles : EffectiveRoleSource {
        override fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<RoleGrant> =
            error("nicht Teil der Prüfung")

        override fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RoleAssignmentCandidate> {
            accesses++
            val held = permissions[tenantId to identityId] ?: return emptyList()
            return listOf(RoleAssignmentCandidate.Assignment("assignment-$identityId", "role-$identityId", held.toSet(),
                Instant.EPOCH, null))
        }
    }

    private inner class Principals : PrincipalIdentity {
        override fun identitiesOfActors(
            tx: Transaction, tenantId: TenantId, actors: List<ActorRecord>, change: IdentityMembershipChange,
        ): List<ActorIdentities> {
            accesses++
            return actors.map { actor ->
                val known = identities[Triple(tenantId, actor.issuer, actor.principalId)]
                val owned = known?.let { mapOf(checkNotNull(it.personId) to setOf(checkNotNull(it.identityId))) }
                    .orEmpty()
                ActorIdentities(owned, owned)
            }
        }

        override fun resolve(tx: Transaction, tenantId: TenantId, principal: Actor, claimedIdentityId: String?,
            at: Instant): CallerIdentity? = error("nicht Teil der Prüfung")

        override fun actorRecord(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant): ActorRecord =
            error("nicht Teil der Prüfung")

        override fun requireDecisive(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant) =
            error("nicht Teil der Prüfung")

        override fun samePerson(tx: Transaction, tenantId: TenantId, first: ActorRecord, second: ActorRecord) =
            error("nicht Teil der Prüfung")

        override fun belongsTo(tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID,
            previousPersonId: UUID?): Boolean = error("nicht Teil der Prüfung")
    }

    private companion object {
        const val IDENTITY = "identity"
        const val BASE = "contract-read"
        val TYPES = listOf(
            SchemaSnapshot(OBJECT_TYPE, OBJECT_SCHEMA, listOf(PropertyDefinition("contract_state", DataType.TEXT)),
                listOf("contract_holder", "contract-owner", "contract-reviewer")
                    .map { RelationDefinition(it, IDENTITY, 0, null) }),
            SchemaSnapshot(IDENTITY, OBJECT_SCHEMA, emptyList(), emptyList()),
        )
    }
}
