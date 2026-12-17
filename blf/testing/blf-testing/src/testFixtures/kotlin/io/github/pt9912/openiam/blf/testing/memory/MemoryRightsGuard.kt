package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.RightsModels
import java.util.UUID

/** Objekte, Identitäten und aktive Modellregeln des Guard-Aufbaus. */
internal class MemoryRightsModels : RightsModels {
    val objects = HashSet<Pair<TenantId, UUID>>()
    val identities = HashSet<Pair<TenantId, ActorRecord>>()
    val readVia = HashSet<Pair<TenantId, String>>()

    override fun addObject(tenantId: TenantId, objectId: UUID) {
        objects += tenantId to objectId
    }

    override fun addActor(tenantId: TenantId, actor: ActorRecord) {
        identities += tenantId to actor
    }

    override fun allowReadVia(tenantId: TenantId, relationTypeId: String) {
        readVia += tenantId to relationTypeId
    }
}

/** Rechtevergleich über die einfachen Beziehungsregeln des Guard-Aufbaus. */
internal class MemoryRightsGuard(
    private val models: MemoryRightsModels,
    private val accesses: ModuleMemoryAccess,
    private val defect: PolicyDefect?,
) : RightsChangeGuard {
    private class Handle(val owner: MemoryRightsGuard, val tx: Transaction, val tenantId: TenantId) : RightsChangeHandle {
        var consumed = false
    }

    private val decided = HashMap<RelationRef, RightsCheck>()

    override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
        accesses.requireScope("guard.open", tx, TransactionScope.Tenant(tenantId))
        accesses.touch()
        return Handle(this, tx, tenantId)
    }

    override fun check(
        tx: Transaction,
        handle: RightsChangeHandle,
        change: RightsChange,
        actors: List<ActorRecord>,
    ): RightsCheck {
        require(handle is Handle) { "unbekanntes Handle" }
        val tenantId = handle.tenantId
        accesses.requireScope("guard.checkHandle", tx, TransactionScope.Tenant(tenantId))
        validateHandle(handle, tx)
        val instances = change.planned.objects.flatMap { listOfNotNull(it.before, it.after) }
        if (instances.any { it.tenantId != tenantId }) {
            accesses.rejectScope("guard.checkObject")
        }
        requireForm(change)
        handle.consumed = true
        accesses.touch()
        return compare(tenantId, change.planned.relations, actors)
    }

    /** Je Art höchstens einmal dieselbe Kennung und kein Eintrag ohne Seite (SPEC-388 Nr. 1 a)). */
    private fun requireForm(change: RightsChange) {
        val sides = change.planned.objects.map { it.before to it.after } +
            change.planned.relations.map { it.before to it.after } + change.roles.map { it.before to it.after } +
            change.assignments.map { it.before to it.after } + change.records.map { it.before to it.after }
        require(sides.none { (before, after) -> before == null && after == null }) { "Eintrag ohne Seite" }
        val keys = listOf(
            change.planned.objects.map { (it.before ?: it.after)?.id },
            change.planned.relations.map { it.relation },
            change.roles.map { it.roleId },
            change.assignments.map { it.assignmentId },
            change.records.map { it.kind to it.recordId },
        )
        require(keys.all { it.size == it.toSet().size }) { "Kennung mehrfach in der Änderung" }
    }

    private fun validateHandle(handle: Handle, tx: Transaction) {
        when {
            handle.owner !== this && defect != PolicyDefect.GUARD_ACCEPTS_OTHER_INSTANCE ->
                rejectHandle(PolicyDefect.GUARD_READS_BEFORE_INSTANCE_REJECTION, handle)
            handle.tx !== tx && defect != PolicyDefect.GUARD_ACCEPTS_OTHER_TRANSACTION ->
                rejectHandle(PolicyDefect.GUARD_READS_BEFORE_TRANSACTION_REJECTION, handle)
            handle.consumed && defect != PolicyDefect.GUARD_REUSES_HANDLE ->
                rejectHandle(PolicyDefect.GUARD_READS_BEFORE_REUSE_REJECTION, handle)
        }
    }

    private fun rejectHandle(earlyRead: PolicyDefect, handle: Handle): Nothing {
        if (defect == earlyRead) accesses.touch()
        val message = if (defect == PolicyDefect.GUARD_HANDLE_DIAGNOSTIC_HAS_ID) handle.tenantId.value else "ungültiges Handle"
        throw IllegalArgumentException(message)
    }

    private fun compare(tenantId: TenantId, relations: List<PlannedRelationChange>, actors: List<ActorRecord>): RightsCheck {
        if (defect == PolicyDefect.GUARD_CACHES_BY_CHANGE) {
            relations.singleOrNull()?.relation?.let { key -> decided[key]?.let { return it } }
        }
        val evaluated = actors.indices.filter { (tenantId to actors[it]) in models.identities }.toSet()
        val active = models.readVia.any { it.first == tenantId }
        val result = when {
            relations.any { missing(tenantId, it.relation) } -> RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE)
            relations.any { givesAdvantage(tenantId, it, actors) } -> RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED)
            active && defect == PolicyDefect.GUARD_REPORTS_ALL_ACTORS -> RightsCheck.Allow(actors.indices.toSet())
            active || defect == PolicyDefect.GUARD_REPORTS_ACTORS_WITHOUT_MODEL -> RightsCheck.Allow(evaluated)
            else -> RightsCheck.Allow(emptySet())
        }
        if (defect == PolicyDefect.GUARD_CACHES_BY_CHANGE && active) {
            relations.singleOrNull()?.relation?.let { decided[it] = result }
        }
        return result
    }

    private fun missing(tenantId: TenantId, relation: RelationRef): Boolean {
        val sources = if (defect == PolicyDefect.GUARD_ACCEPTS_FOREIGN_REFERENCE) {
            models.objects.any { it.second == relation.sourceId }
        } else {
            (tenantId to relation.sourceId) in models.objects
        }
        return !sources || models.identities.none { it.first == tenantId && it.second.identityId == relation.targetId }
    }

    private fun givesAdvantage(
        tenantId: TenantId,
        change: PlannedRelationChange,
        actors: List<ActorRecord>,
    ): Boolean {
        val relation = change.relation
        return change.before == null && change.after != null &&
            actors.any { it.identityId == relation.targetId } &&
            models.readVia.any {
                it.second == relation.relationTypeId && (it.first == tenantId || defect == PolicyDefect.GUARD_IGNORES_TENANT)
            }
    }
}
