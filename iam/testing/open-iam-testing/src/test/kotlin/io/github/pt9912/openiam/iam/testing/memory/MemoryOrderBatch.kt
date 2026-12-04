package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState
import io.github.pt9912.openiam.iam.api.ResumeItem
import io.github.pt9912.openiam.iam.api.ResumeOutcome
import io.github.pt9912.openiam.iam.api.ResumeResult
import java.util.UUID

/** Eingespielte Verletzung von `resumeTarget` (SPEC-483 Nr. 6, SPEC-119 Nr. 3 d) bis f)); ohne sie gilt der Vertrag. */
enum class BatchDefect {
    SET_IGNORES_STATE,
    SET_IGNORES_REASON,
    SET_ALL_TARGETS,
    SUPERSEDED_RESUMED,
    COUNTERS_KEPT,
    STATE_KEPT,
    REJECTED_NOT_LISTED,
    REJECTED_CODE_DROPPED,
    UNREADABLE_LISTED,
    RESTRICTED_NEVER_SET,
    PERMISSION_UNCHECKED,
    READ_PERMISSION_ACCEPTED,
    MAPPING_NOT_REQUIRED,
    EMPTY_SET_NEEDS_NO_PERMISSION,
    FOREIGN_TENANT,
    ORDER_PERMISSION_IGNORED,
    NONE_PERMITTED_AS_RESULT,
    CONDITION_BEFORE_PERMISSION,
    NO_IDENTITY_ACCEPTED,
    CONDITION_IGNORES_KIND,
    CONDITION_IGNORES_STATE,
    CONDITION_IGNORES_EVER_ACTIVE,
    OWN_PERSON_ALLOWED,
    OWN_PERSON_AS_RESULT,
    OWN_PERSON_ABORTS_ALL,
    OWN_PERSON_AFTER_REASON,
    PERSON_BEFORE_CONDITION,
    REPLAY_RERUNS,
    SET_ACROSS_TENANTS,
    OWN_PERSON_BEFORE_ORDER_PERMISSION,
    RESTRICTED_ALWAYS_SET,
}

/** Die Verletzungen der Bedingung nach SPEC-348 Nr. 2 (Identität des Principals). */
internal class ConditionFlaws(
    val noIdentityAccepted: Boolean = false,
    val ignoresKind: Boolean = false,
    val ignoresState: Boolean = false,
    val ignoresEverActive: Boolean = false,
)

/** Die Bedingung entscheidender Handlungen: `IDENTITY_CONTEXT_MISSING` ohne Identität, sonst `ACCESS_DENIED`. */
internal fun MemoryAccessWorld.checkCondition(c: SecurityContext, flaws: ConditionFlaws) {
    val own = c.identityId?.let(UUID::fromString)
    if (own == null) {
        if (flaws.noIdentityAccepted) return
        throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
    }
    val seed = identities[own] ?: throw rejected(ErrorCode.ACCESS_DENIED)
    val active = seed.assignable || flaws.ignoresState
    val ever = seed.everActive || flaws.ignoresEverActive
    val person = seed.kind == IdentityKind.PERSON || flaws.ignoresKind
    if (!active || !ever || !person) throw rejected(ErrorCode.ACCESS_DENIED)
}

/** `resumeTarget` im Speicher nach SPEC-483 Nr. 6; der Aufbau führt keinen Worker. */
internal class MemoryOrderBatch(
    private val world: MemoryOrderWorld,
    private val defect: BatchDefect?,
    private val commands: CommandGuard<Any>,
) {
    private val access get() = world.access

    private fun on(x: BatchDefect) = defect == x

    private val flaws = ConditionFlaws(
        on(BatchDefect.NO_IDENTITY_ACCEPTED), on(BatchDefect.CONDITION_IGNORES_KIND),
        on(BatchDefect.CONDITION_IGNORES_STATE), on(BatchDefect.CONDITION_IGNORES_EVER_ACTIVE),
    )

    fun resume(c: SecurityContext, targetId: String, commandId: String): ResumeResult =
        commands.once(c, "resumeTarget", commandId, listOf(targetId), { permit(c, targetId) },
            on(BatchDefect.REPLAY_RERUNS)) { resumed(c, targetId) } as ResumeResult

    /** Die Aufträge des Ziels im Mandanten des Aufrufs, die zur Menge nach Nr. 6 gehören. */
    private fun members(c: SecurityContext, targetId: String): List<OrderEntry> {
        val across = on(BatchDefect.FOREIGN_TENANT) || on(BatchDefect.SET_ACROSS_TENANTS)
        if (!access.inTenantA(c) && !across) return emptyList()
        return world.orders.values.filter {
            (it.targetId == targetId || on(BatchDefect.SET_ALL_TARGETS)) &&
                (it.state == ProvisioningOrderState.QUARANTINED || on(BatchDefect.SET_IGNORES_STATE)) &&
                (it.reasonCode == "RETRIES_EXHAUSTED" || on(BatchDefect.SET_IGNORES_REASON))
        }
    }

    /** Nr. 6 a): `provisioning.order.decide` und eine gespeicherte Abbildung des Ziels im Mandanten. */
    private fun permit(c: SecurityContext, targetId: String) {
        if (on(BatchDefect.CONDITION_BEFORE_PERMISSION)) access.checkCondition(c, flaws)
        val decide = DECIDE in c.permissions || (on(BatchDefect.READ_PERMISSION_ACCEPTED) && READ in c.permissions)
        val own = if (access.inTenantA(c)) world.mappings else world.mappingsB
        val mapped = targetId in own || on(BatchDefect.MAPPING_NOT_REQUIRED) ||
            (on(BatchDefect.FOREIGN_TENANT) && targetId in world.mappings)
        val skipped = on(BatchDefect.PERMISSION_UNCHECKED) ||
            (on(BatchDefect.EMPTY_SET_NEEDS_NO_PERMISSION) && members(c, targetId).isEmpty())
        if (!skipped && !(decide && mapped)) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun permitted(e: OrderEntry) = e.decidable || on(BatchDefect.ORDER_PERMISSION_IGNORED)

    private fun own(c: SecurityContext, e: OrderEntry): Boolean {
        val identity = c.identityId?.let(UUID::fromString)
        val principal = access.links.entries.firstOrNull { it.key.principalId == c.principalId }?.value
        return identity == e.subjectId || principal == e.subjectId
    }

    private fun resumed(c: SecurityContext, targetId: String): ResumeResult {
        val set = members(c, targetId)
        if (set.isNotEmpty() && set.none(::permitted) && !on(BatchDefect.NONE_PERMITTED_AS_RESULT)) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
        if (on(BatchDefect.PERSON_BEFORE_CONDITION)) person(c, set)
        access.checkCondition(c, flaws)
        if (!on(BatchDefect.PERSON_BEFORE_CONDITION)) person(c, set)
        val items = set.map { item(c, it) }
        val restricted = (set.any { !it.readable } || on(BatchDefect.RESTRICTED_ALWAYS_SET)) &&
            !on(BatchDefect.RESTRICTED_NEVER_SET)
        val shown = set.zip(items).filter { (e, i) -> shown(e, i) }.map { it.second }
        return ResumeResult(shown, restricted)
    }

    private fun shown(e: OrderEntry, item: ResumeItem) =
        (e.readable || on(BatchDefect.UNREADABLE_LISTED)) &&
            !(on(BatchDefect.REJECTED_NOT_LISTED) && item.result == ResumeOutcome.REJECTED)

    /** Nr. 6 d): betrifft jeder Auftrag der Menge die eigene Person, ist der Aufruf `FOUR_EYES_VIOLATION`. */
    private fun person(c: SecurityContext, set: List<OrderEntry>) {
        if (on(BatchDefect.OWN_PERSON_ALLOWED) || on(BatchDefect.OWN_PERSON_AS_RESULT)) return
        val own = set.count { own(c, it) }
        val all = set.isNotEmpty() && own == set.size
        if (all || (on(BatchDefect.OWN_PERSON_ABORTS_ALL) && own > 0)) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
    }

    /** Nr. 6 c): ein abgewiesener Auftrag trägt `REJECTED` und seinen Code, ein aufgenommener keinen. */
    private fun item(c: SecurityContext, e: OrderEntry): ResumeItem {
        val own = own(c, e) && !on(BatchDefect.OWN_PERSON_ALLOWED)
        val stale = e.superseded && !on(BatchDefect.SUPERSEDED_RESUMED)
        // Der überholte Auftrag trägt `PROVISIONING_RESUME_REJECTED`, den ErrorCode nicht führt: kein Code.
        val code: ErrorCode? = when {
            own && on(BatchDefect.OWN_PERSON_BEFORE_ORDER_PERMISSION) -> ErrorCode.FOUR_EYES_VIOLATION
            !permitted(e) -> ErrorCode.ACCESS_DENIED
            own && !on(BatchDefect.OWN_PERSON_AFTER_REASON) -> ErrorCode.FOUR_EYES_VIOLATION
            stale -> null
            own -> ErrorCode.FOUR_EYES_VIOLATION
            else -> return accept(e)
        }
        return ResumeItem(e.id, ResumeOutcome.REJECTED, code.takeUnless { on(BatchDefect.REJECTED_CODE_DROPPED) })
    }

    private fun accept(e: OrderEntry): ResumeItem {
        e.version++
        if (!on(BatchDefect.STATE_KEPT)) e.state = ProvisioningOrderState.RECONCILING
        if (!on(BatchDefect.COUNTERS_KEPT)) {
            e.attempts = 0
            e.readRetries = 0
        }
        return ResumeItem(e.id, ResumeOutcome.RESUMED, null)
    }

    private companion object {
        const val READ = "provisioning.order.read"
        const val DECIDE = "provisioning.order.decide"
    }
}
