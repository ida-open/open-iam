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
        val lost: MutableSet<String> = HashSet(),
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

    @Synchronized
    override fun mixedObject(
        tenantId: TenantId,
        tokenized: Map<String, String>,
        stable: Map<String, String>,
    ): GrantObject = GrantObject("contract-type", UUID(5L, ++counter)).also {
        objects += Stored(tenantId, it, tokenized + stable, stable.keys.toSet())
    }

    @Synchronized
    override fun makeNotReidentifiable(objectRef: GrantObject, attributeId: String) {
        objects.first { it.ref == objectRef }.lost += attributeId
    }

    override fun principal(
        tenantId: TenantId,
        principalId: String,
        permissions: Set<String>,
        canRead: Boolean,
        issuer: String,
    ) = SecurityContext(
        principalId, "USER", issuer, tenantId.value, null, if (canRead) permissions + READ else permissions, now,
        "corr-$principalId",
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

    private fun requireRead(context: SecurityContext) {
        if (defect != PseudonymDefect.REID_READ_NOT_REQUIRED) require(context, READ)
    }

    /** Wahr, wenn [context] der Principal `(issuer, principalId)` des Anfordernden ist. */
    private fun isRequester(grant: ReidentificationGrant, context: SecurityContext): Boolean {
        val sameId = grant.requestedBy.principalId == context.principalId
        return sameId && (grant.requestedBy.issuer == context.issuer || defect == PseudonymDefect.REID_COMPARES_ID_ONLY)
    }

    private class Recorded(val content: String, val result: Any?)

    private val commands = HashMap<List<String>, Recorded>()

    /**
     * Idempotenz über `commandId` je Mandant, Principal und Operation (SPEC-443 Nr. 1 bis 3, Nr. 5): Form, dann
     * Wiederholung oder `COMMAND_ID_CONFLICT`; ein Fehler zeichnet nichts auf.
     */
    private fun <T> idempotent(
        context: SecurityContext,
        operation: String,
        commandId: String,
        content: String,
        run: () -> T,
    ): T {
        val form = Regex("[A-Za-z0-9_.:-]{1,128}")
        if (!form.matches(commandId) && defect != PseudonymDefect.COMMAND_ID_FORM_UNCHECKED) {
            denied(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val key = listOf(context.tenantId.orEmpty(), context.issuer, context.principalId, operation, commandId)
        val recorded = commands[key]
        if (recorded != null && defect != PseudonymDefect.REID_COMMAND_ID_IGNORED) {
            if (recorded.content != content && defect != PseudonymDefect.REID_COMMAND_CONFLICT_IGNORED) {
                denied(ErrorCode.COMMAND_ID_CONFLICT)
            }
            return recorded.result as T
        }
        return run().also { commands[key] = Recorded(content, it) }
    }

    private fun grantOf(
        context: SecurityContext,
        grantId: UUID,
        anyTenant: Boolean = defect == PseudonymDefect.REID_IGNORES_TENANT,
    ): ReidentificationGrant {
        val found = grants[grantId]
        if (found == null || (found.tenantId != tenantOf(context) && !anyTenant)) denied(ErrorCode.ACCESS_DENIED)
        return found
    }

    /**
     * Verstrichen ist die Frist, sobald die Uhr `expiresAt` erreicht (SPEC-239 Nr. 3 g)); [atLimitValid] lässt die
     * Freigabe bei Gleichheit noch gelten.
     */
    private fun lapsed(grant: ReidentificationGrant, atLimitValid: Boolean): Boolean {
        val limit = grant.expiresAt ?: return false
        val inclusive = atLimitValid || defect == PseudonymDefect.REID_EXPIRY_INCLUSIVE
        val clock = if (defect == PseudonymDefect.REID_EXPIRES_EARLY) now.plusMillis(1) else now
        val past = if (inclusive) clock.isAfter(limit) else !clock.isBefore(limit)
        return grant.status in setOf(GrantStatus.REQUESTED, GrantStatus.APPROVED) && past
    }

    /** Führt den Übergang nach `EXPIRED` aus, wenn die Frist verstrichen ist (SPEC-239 Nr. 3 a)). */
    private fun current(grant: ReidentificationGrant, atLimitValid: Boolean = false): ReidentificationGrant {
        if (!lapsed(grant, atLimitValid)) return grant
        if (defect == PseudonymDefect.REID_EXPIRED_NOT_MARKED) return grant
        return grant.copy(status = GrantStatus.EXPIRED).also { grants[it.grantId] = it }
    }

    private fun requireReidentifiable(target: Stored, attributeIds: List<String>) {
        if (attributeIds.any { it in target.lost }) denied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE)
    }

    /** Wahr, wenn `request` die angeforderten Attribute als stabil abweist, nach der Lesart der Verletzung. */
    private fun rejectsAsStable(target: Stored, attributeIds: List<String>) = when (defect) {
        PseudonymDefect.REID_STABLE_REIDENTIFIED, PseudonymDefect.REID_STABLE_AT_EXECUTE -> false
        PseudonymDefect.REID_STABLE_ALL_ONLY -> attributeIds.all { it in target.stable }
        PseudonymDefect.REID_STABLE_BY_OBJECT -> target.stable.isNotEmpty()
        else -> attributeIds.any { it in target.stable }
    }

    @Synchronized
    override fun request(
        context: SecurityContext,
        typeId: String,
        objectId: UUID,
        attributeIds: List<String>,
        purpose: ReidentificationPurpose,
        commandId: String,
    ): UUID = idempotent(context, "request", commandId, "$typeId|$objectId|$attributeIds|$purpose") {
        if (defect != PseudonymDefect.REID_REQUEST_WITHOUT_PERMISSION) require(context, REQUEST)
        requireRead(context)
        val tenantId = tenantOf(context)
        val ignoreTenant = defect == PseudonymDefect.REID_OBJECT_TENANT_IGNORED
        val target = objects.firstOrNull {
            (ignoreTenant || it.tenantId == tenantId) && it.ref == GrantObject(typeId, objectId)
        } ?: denied(ErrorCode.ACCESS_DENIED)
        if (!attributeIds.all { it in target.clear }) denied(ErrorCode.SCHEMA_VALIDATION_FAILED)
        if (rejectsAsStable(target, attributeIds)) {
            denied(
                if (defect == PseudonymDefect.REID_STABLE_WRONG_CODE) {
                    ErrorCode.REIDENTIFICATION_DENIED
                } else {
                    ErrorCode.REIDENTIFICATION_NOT_POSSIBLE
                },
            )
        }
        if (defect == PseudonymDefect.REID_REQUEST_REJECTS_LOST) requireReidentifiable(target, attributeIds)
        val grantId = UUID(7L, ++counter)
        grants[grantId] = ReidentificationGrant(
            tenantId, grantId, target.ref, attributeIds, purpose, actor(context), null, GrantStatus.REQUESTED, now,
            null, now.plus(grantTtl), null,
        )
        grantId
    }

    @Synchronized
    override fun read(context: SecurityContext, grantId: UUID): ReidentificationGrant {
        val grant = current(grantOf(context, grantId))
        val ownRequest = REQUEST in context.permissions && isRequester(grant, context)
        if (!ownRequest && APPROVE !in context.permissions && defect != PseudonymDefect.REID_READ_WITHOUT_PERMISSION) {
            denied(ErrorCode.ACCESS_DENIED)
        }
        return grant
    }

    @Synchronized
    override fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision, commandId: String) =
        idempotent(context, "decide", commandId, "$grantId|$decision") { applyDecision(context, grantId, decision) }

    private fun applyDecision(context: SecurityContext, grantId: UUID, decision: GrantDecision) {
        val grant = grantOf(context, grantId)
        if (defect != PseudonymDefect.REID_DECIDE_WITHOUT_PERMISSION) require(context, APPROVE)
        val approving = decision == GrantDecision.APPROVE
        val atLimitValid = if (approving) {
            defect == PseudonymDefect.REID_APPROVE_EXPIRY_INCLUSIVE
        } else {
            defect == PseudonymDefect.REID_REJECT_EXPIRY_INCLUSIVE
        }
        val state = current(grant, atLimitValid)
        val open = state.status == GrantStatus.REQUESTED ||
            (defect == PseudonymDefect.REID_APPROVE_AFTER_REJECT && state.status == GrantStatus.REJECTED) ||
            (defect == PseudonymDefect.REID_REJECT_AFTER_APPROVE && !approving &&
                state.status == GrantStatus.APPROVED)
        if (!open) denied(ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        if (isRequester(state, context) && defect != PseudonymDefect.REID_SELF_APPROVAL) {
            denied(ErrorCode.REIDENTIFICATION_DENIED)
        }
        if (defect == PseudonymDefect.REID_DECIDE_REJECTS_LOST) {
            requireReidentifiable(objects.first { it.ref == state.objectRef }, state.attributeIds)
        }
        grants[grantId] = if (!approving) {
            state.copy(status = GrantStatus.REJECTED)
        } else {
            val expiry = if (defect == PseudonymDefect.REID_EXPIRY_FROM_REQUEST) state.expiresAt else now.plus(grantTtl)
            state.copy(status = GrantStatus.APPROVED, approvedBy = actor(context), approvedAt = now, expiresAt = expiry)
        }
    }

    /** Die Prüfungen von `execute` (SPEC-239 Nr. 4 b)); die Verletzungen ändern ihre Reihenfolge und ihre Codes. */
    private inner class Execution(val context: SecurityContext, val found: ReidentificationGrant) {
        var state = found
        val target = objects.first { it.ref == found.objectRef }

        fun permission() {
            require(context, REQUEST)
            requireRead(context)
        }

        fun owner() {
            val anyone = defect == PseudonymDefect.REID_EXECUTE_BY_ANY_PRINCIPAL
            if (isRequester(found, context) || anyone) return
            denied(
                if (defect == PseudonymDefect.REID_EXECUTE_OTHER_PRINCIPAL_DENIED_CODE) {
                    ErrorCode.REIDENTIFICATION_DENIED
                } else {
                    ErrorCode.ACCESS_DENIED
                },
            )
        }

        fun approved() {
            state = if (defect == PseudonymDefect.REID_EXECUTE_IGNORES_EXPIRY) found else current(found)
            if (state.status == GrantStatus.APPROVED) return
            val unapproved = state.status == GrantStatus.REQUESTED || state.status == GrantStatus.REJECTED
            denied(
                if (unapproved && defect == PseudonymDefect.REID_EXECUTE_UNAPPROVED_ACCESS_DENIED) {
                    ErrorCode.ACCESS_DENIED
                } else {
                    ErrorCode.REIDENTIFICATION_GRANT_INVALID
                },
            )
        }

        fun reidentifiable() {
            if (defect == PseudonymDefect.REID_STABLE_AT_EXECUTE && found.attributeIds.any { it in target.stable }) {
                denied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE)
            }
            val lost = found.attributeIds.any { it in target.lost }
            if (!lost || defect == PseudonymDefect.REID_EXECUTE_LOST_PARTIAL) return
            if (defect == PseudonymDefect.REID_EXECUTE_LOST_MARKS_USED) markUsed()
            denied(
                if (defect == PseudonymDefect.REID_EXECUTE_LOST_WRONG_CODE) {
                    ErrorCode.REIDENTIFICATION_GRANT_INVALID
                } else {
                    ErrorCode.REIDENTIFICATION_NOT_POSSIBLE
                },
            )
        }

        fun markUsed() {
            grants[found.grantId] = state.copy(status = GrantStatus.USED, usedAt = now)
        }

        fun steps(): List<() -> Unit> = when (defect) {
            PseudonymDefect.REID_EXECUTE_STATE_BEFORE_PERMISSION ->
                listOf(::approved, ::permission, ::owner, ::reidentifiable)
            PseudonymDefect.REID_EXECUTE_STATE_BEFORE_OWNER ->
                listOf(::permission, ::approved, ::owner, ::reidentifiable)
            PseudonymDefect.REID_EXECUTE_LOST_BEFORE_OWNER ->
                listOf(::permission, ::reidentifiable, ::owner, ::approved)
            PseudonymDefect.REID_EXECUTE_LOST_BEFORE_STATE ->
                listOf(::permission, ::owner, ::reidentifiable, ::approved)
            else -> listOf(::permission, ::owner, ::approved, ::reidentifiable)
        }
    }

    @Synchronized
    override fun execute(context: SecurityContext, grantId: UUID): ReidentifiedValues {
        val anyTenant = defect == PseudonymDefect.REID_IGNORES_TENANT ||
            defect == PseudonymDefect.REID_EXECUTE_IGNORES_TENANT
        val execution = Execution(context, grantOf(context, grantId, anyTenant))
        execution.steps().forEach { it() }
        if (defect != PseudonymDefect.REID_EXECUTE_REPEATABLE) execution.markUsed()
        val values = execution.state.attributeIds.filter { it !in execution.target.lost }
        return ReidentifiedValues(values.associateWith { ClearValue(execution.target.clear.getValue(it)) })
    }
}
