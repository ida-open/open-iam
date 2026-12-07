package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.testing.AccessReportFixture
import io.github.pt9912.openiam.iam.testing.GovernanceFixture
import io.github.pt9912.openiam.iam.testing.ResourceRef
import io.github.pt9912.openiam.iam.testing.SodRuleSeed
import java.time.Instant
import java.util.UUID

internal class MemoryAccessReportFixture(private val world: MemoryGovernanceWorld) :
    AccessReportFixture, GovernanceFixture by world {
    private val exceptions = MemorySodExceptions(world)
    val existingRelations = LinkedHashMap<ResourceRef.Relation, UUID>()

    override fun reset() {
        world.reset()
        existingRelations.clear()
    }

    override fun existingRelation(relation: ResourceRef.Relation) {
        require(relation.sourceId in world.access.identities && relation.relationTypeId in world.access.relations)
        existingRelations.getOrPut(relation, world.access::nextId)
    }

    override fun reportException(context: SecurityContext, identityId: UUID, rule: SodRuleSeed, validUntil: Instant) =
        exceptions.approve(context, identityId, rule.packageId, rule.sodRuleId, "report fixture", validUntil,
            "report-exception-$identityId")
}
