package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.testing.RightsModels
import java.util.UUID

/**
 * Prüfung auf eigene Vorteile im Speicher: Eine hinzukommende Beziehung vom Objekt zur Identität einer Handelnden wirkt
 * zu Gunsten, wenn das Modell des Mandanten die Beziehungsart als Weg einer Erlaubnis nennt und Objekt und Identität
 * im Mandanten bestehen. [defect] spielt eine Verletzung ein.
 */
class MemoryRightsGuard(private val defect: PolicyDefect?) : RightsModels, RightsChangeGuard {
    private class Handle(override val tenantId: TenantId, val change: RightsChange) : RightsChangeHandle

    private val objects = HashSet<Pair<TenantId, UUID>>()
    private val identities = HashSet<Pair<TenantId, UUID>>()
    private val readVia = HashSet<Pair<TenantId, String>>()
    private val decided = HashMap<Triple<String, UUID, UUID>, RightsCheck>()

    @Synchronized
    override fun addObject(tenantId: TenantId, objectId: UUID) {
        objects += tenantId to objectId
    }

    @Synchronized
    override fun addIdentity(tenantId: TenantId, identityId: UUID) {
        identities += tenantId to identityId
    }

    @Synchronized
    override fun allowReadVia(tenantId: TenantId, relationTypeId: String) {
        readVia += tenantId to relationTypeId
    }

    override fun open(tx: Transaction, tenantId: TenantId, change: RightsChange): RightsChangeHandle =
        Handle(tenantId, change)

    @Synchronized
    override fun check(tx: Transaction, handle: RightsChangeHandle, actors: List<ActorRecord>): RightsCheck {
        val tenantId = handle.tenantId
        val added = (handle as Handle).change.change.addedRelations
        val verdicts = added.map { relation ->
            val key = Triple(relation.relationTypeId, relation.sourceId, relation.targetId)
            val known = decided[key].takeIf { defect == PolicyDefect.GUARD_CACHES_BY_CHANGE }
            known ?: decide(tenantId, relation.relationTypeId, relation.sourceId, relation.targetId, actors)
                .also { decided[key] = it }
        }
        return verdicts.firstOrNull { it is RightsCheck.Reject } ?: RightsCheck.Allow
    }

    private fun decide(
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID,
        targetId: UUID,
        actors: List<ActorRecord>,
    ): RightsCheck {
        val named = readVia.any {
            it.second == relationTypeId && (it.first == tenantId || defect == PolicyDefect.GUARD_IGNORES_TENANT)
        }
        val exists = (tenantId to sourceId) in objects && (tenantId to targetId) in identities
        val own = actors.any { it.identityId == targetId }
        return if (named && exists && own) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED) else RightsCheck.Allow
    }
}
