package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.ReidentifiedValues
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ReidentificationFixture
import java.time.Duration
import java.time.Instant
import java.util.UUID

private const val REQUEST = "pseudonym.reidentify.request"
private const val APPROVE = "pseudonym.reidentify.approve"
private const val READ = "contract.attribute.read"

private fun denied(code: ErrorCode): Nothing = throw BlfException(code)

/**
 * `ReidentificationPort` im Speicher mit der Fixture dahinter: Freigaben nach SPEC-239 Nr. 3 und SPEC-484 Nr. 1, mit
 * gesteuerter Uhr. Die Berechtigung zum Lesen eines Attributs ist [READ] im Sicherheitskontext.
 */
class MemoryReidentification(
    private val defect: PseudonymDefect?,
    override val grantTtl: Duration = Duration.ofHours(1),
) : ReidentificationPort, ReidentificationFixture {
    private class Stored(
        val tenantId: TenantId,
        val ref: GrantObject,
        val clear: Map<String, String>,
        val stable: Set<String>,
    )

    private var now = Instant.parse("2030-06-01T00:00:00Z")
    private var counter = 0L
    private val objects = ArrayList<Stored>()
    private val grants = LinkedHashMap<UUID, ReidentificationGrant>()

    @Synchronized
    override fun tokenizedObject(tenantId: TenantId, plain: Map<String, String>): GrantObject =
        GrantObject("contract-type", UUID(5L, ++counter)).also { objects += Stored(tenantId, it, plain, emptySet()) }

    @Synchronized
    override fun stableObject(tenantId: TenantId, attributeId: String, plain: String): GrantObject =
        GrantObject("contract-type", UUID(5L, ++counter)).also {
            objects += Stored(tenantId, it, mapOf(attributeId to plain), setOf(attributeId))
        }

    override fun principal(tenantId: TenantId, principalId: String, permissions: Set<String>) =
        SecurityContext(
            principalId, "USER", "contract-issuer", tenantId.value, null, permissions + READ, now, "corr-$principalId",
        )

    @Synchronized
    override fun advance(by: Duration) {
        now = now.plus(by)
    }

    private fun tenantOf(context: SecurityContext) =
        TenantId(context.tenantId ?: denied(ErrorCode.TENANT_CONTEXT_MISSING))

    private fun require(context: SecurityContext, permission: String) {
        if (permission !in context.permissions) denied(ErrorCode.ACCESS_DENIED)
    }

    private fun actor(context: SecurityContext) = ActorRecord(context.issuer, context.principalId)

    private fun grantOf(context: SecurityContext, grantId: UUID): ReidentificationGrant {
        val found = grants[grantId]
        val anyTenant = defect == PseudonymDefect.REID_IGNORES_TENANT
        if (found == null || (found.tenantId != tenantOf(context) && !anyTenant)) denied(ErrorCode.ACCESS_DENIED)
        return found
    }

    private fun lapsed(grant: ReidentificationGrant) =
        grant.status in setOf(GrantStatus.REQUESTED, GrantStatus.APPROVED) && grant.expiresAt?.isBefore(now) == true

    /** Führt den Übergang nach `EXPIRED` aus, wenn die Frist verstrichen ist (SPEC-239 Nr. 3 a)). */
    private fun current(grant: ReidentificationGrant): ReidentificationGrant {
        if (!lapsed(grant)) return grant
        if (defect == PseudonymDefect.REID_EXPIRED_NOT_MARKED) return grant
        return grant.copy(status = GrantStatus.EXPIRED).also { grants[it.grantId] = it }
    }

    @Synchronized
    override fun request(
        context: SecurityContext,
        typeId: String,
        objectId: UUID,
        attributeIds: List<String>,
        purpose: ReidentificationPurpose,
        commandId: String,
    ): UUID {
        if (defect != PseudonymDefect.REID_REQUEST_WITHOUT_PERMISSION) require(context, REQUEST)
        require(context, READ)
        val tenantId = tenantOf(context)
        val target = objects.firstOrNull { it.tenantId == tenantId && it.ref == GrantObject(typeId, objectId) }
            ?: denied(ErrorCode.ACCESS_DENIED)
        if (!attributeIds.all { it in target.clear }) denied(ErrorCode.SCHEMA_VALIDATION_FAILED)
        if (attributeIds.any { it in target.stable } && defect != PseudonymDefect.REID_STABLE_REIDENTIFIED) {
            denied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE)
        }
        val grantId = UUID(7L, ++counter)
        grants[grantId] = ReidentificationGrant(
            tenantId, grantId, target.ref, attributeIds, purpose, actor(context), null, GrantStatus.REQUESTED, now,
            null, now.plus(grantTtl), null,
        )
        return grantId
    }

    @Synchronized
    override fun read(context: SecurityContext, grantId: UUID): ReidentificationGrant {
        val grant = current(grantOf(context, grantId))
        val ownRequest = REQUEST in context.permissions && grant.requestedBy.principalId == context.principalId
        if (!ownRequest && APPROVE !in context.permissions && defect != PseudonymDefect.REID_READ_WITHOUT_PERMISSION) {
            denied(ErrorCode.ACCESS_DENIED)
        }
        return grant
    }

    @Synchronized
    override fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision, commandId: String) {
        val grant = grantOf(context, grantId)
        if (defect != PseudonymDefect.REID_DECIDE_WITHOUT_PERMISSION) require(context, APPROVE)
        val state = current(grant)
        val open = state.status == GrantStatus.REQUESTED ||
            (defect == PseudonymDefect.REID_APPROVE_AFTER_REJECT && state.status == GrantStatus.REJECTED) ||
            (defect == PseudonymDefect.REID_REJECT_AFTER_APPROVE && decision == GrantDecision.REJECT &&
                state.status == GrantStatus.APPROVED)
        if (!open) denied(ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        if (state.requestedBy.principalId == context.principalId && defect != PseudonymDefect.REID_SELF_APPROVAL) {
            denied(ErrorCode.REIDENTIFICATION_DENIED)
        }
        grants[grantId] = if (decision == GrantDecision.REJECT) {
            state.copy(status = GrantStatus.REJECTED)
        } else {
            val expiry = if (defect == PseudonymDefect.REID_EXPIRY_FROM_REQUEST) state.expiresAt else now.plus(grantTtl)
            state.copy(status = GrantStatus.APPROVED, approvedBy = actor(context), approvedAt = now, expiresAt = expiry)
        }
    }

    @Synchronized
    override fun execute(context: SecurityContext, grantId: UUID): ReidentifiedValues {
        val grant = grantOf(context, grantId)
        require(context, REQUEST)
        require(context, READ)
        val anyone = defect == PseudonymDefect.REID_EXECUTE_BY_ANY_PRINCIPAL
        if (grant.requestedBy.principalId != context.principalId && !anyone) {
            denied(ErrorCode.ACCESS_DENIED)
        }
        val state = if (defect == PseudonymDefect.REID_EXECUTE_IGNORES_EXPIRY) grant else current(grant)
        if (state.status != GrantStatus.APPROVED) denied(ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        val target = objects.first { it.ref == state.objectRef }
        if (defect != PseudonymDefect.REID_EXECUTE_REPEATABLE) {
            grants[grantId] = state.copy(status = GrantStatus.USED, usedAt = now)
        }
        return ReidentifiedValues(state.attributeIds.associateWith { ClearValue(target.clear.getValue(it)) })
    }
}
