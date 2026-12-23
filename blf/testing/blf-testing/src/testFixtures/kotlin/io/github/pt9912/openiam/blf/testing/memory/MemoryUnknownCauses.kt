package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.RightsReadCondition
import java.util.UUID

/** Gewinn aus geänderten Attributwerten je Identität, bei unbekannten Urhebern für jede des Mandanten. */
internal class MemoryUnknownCauses(private val models: MemoryRightsModels, private val defect: PolicyDefect?) {
    fun givesAdvantage(tenantId: TenantId, change: RightsChange, actors: List<ActorRecord>): Boolean {
        val unknown = change.context == RightsCheckContext.RECALCULATION_WRITE && searches(change.unknown, actors)
        if (unknown && defect == PolicyDefect.GUARD_UNKNOWN_ALWAYS_REJECTS) return true
        val known = actors.filter { it.onlyBy == null }.mapNotNull { it.identityId }.toSet()
        val exempt = if (defect == PolicyDefect.GUARD_ONLY_BY_DESPITE_UNKNOWN) {
            actors.filter { it.onlyBy != null }.mapNotNull { it.identityId }
        } else emptyList()
        val scopes = if (unknown && defect == PolicyDefect.GUARD_UNKNOWN_SEARCHES_FOREIGN) {
            models.identities.map { it.first }.distinct()
        } else listOf(tenantId)
        return scopes.any { scope ->
            val all = models.identities.filter { it.first == scope }.mapNotNull { it.second.identityId } - exempt
            val candidates = if (unknown) all else known
            change.planned.objects.any { entry -> candidates.any { gains(scope, entry, it, unknown) } }
        }
    }

    private fun searches(unknown: Boolean, actors: List<ActorRecord>): Boolean = when (defect) {
        PolicyDefect.GUARD_IGNORES_UNKNOWN -> false
        PolicyDefect.GUARD_UNKNOWN_KEEPS_TO_ACTORS -> unknown && actors.isEmpty()
        PolicyDefect.GUARD_EMPTY_ACTORS_UNKNOWN -> unknown || actors.isEmpty()
        else -> unknown
    }

    private fun gains(scope: TenantId, entry: PlannedObjectChange, identity: UUID, unknown: Boolean): Boolean {
        val rules = models.conditions.filter { it.first == scope }.map { it.second }
            .filter { it.permission == null || !unknown || defect != PolicyDefect.GUARD_UNKNOWN_SKIPS_PATHLESS }
        fun allowed(side: ObjectInstance?) = side != null && rules.any { allows(scope, it, side, identity) }
        return !allowed(entry.before) && allowed(entry.after)
    }

    private fun allows(scope: TenantId, rule: RightsReadCondition, side: ObjectInstance, identity: UUID): Boolean {
        val held = rule.permission?.let { Triple(scope, identity, it) in models.permissions }
            ?: models.relations.any { (tenant, relation) ->
                tenant == scope && relation.relationTypeId == rule.relationTypeId &&
                    relation.sourceId == side.id && relation.targetId == identity
            }
        return held && side.properties[rule.attributeId] == TypedValue.Text(rule.value)
    }
}
