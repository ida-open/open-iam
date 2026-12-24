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
    ITEMS_KEEP_INSERTION_ORDER,
    ACCEPT_KEEPS_VERSION,
    REQUIRES_READ_FOR_RESUME,
    EMPTY_SET_SKIPS_CONDITION,
    TYPE_PERMISSION_NOT_BOUND_TO_MAPPING,
    TYPE_REQUIRES_WHOLE_TYPE,
    SET_IGNORES_REASON,
    SET_ONLY_RETRIES_EXHAUSTED,
    SET_ALL_PERMANENT_REASONS,
    SET_ALL_TARGETS,
    SUPERSEDED_RESUMED,
    SUPERSEDED_TRANSPORT_RESUMED,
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
                inSet(it.reasonCode)
        }
    }

    /** Die Gründe der Menge nach Nr. 6. */
    private fun inSet(reason: String?) = when {
        on(BatchDefect.SET_IGNORES_REASON) || reason == RETRIES -> true
        on(BatchDefect.SET_ALL_PERMANENT_REASONS) -> reason in PERMANENT
        else -> reason == TRANSPORT && !on(BatchDefect.SET_ONLY_RETRIES_EXHAUSTED)
    }

    /** Nr. 6 a): `provisioning.order.decide` und eine gespeicherte Abbildung des Ziels im Mandanten. */
    private fun permit(c: SecurityContext, targetId: String) {
        if (on(BatchDefect.CONDITION_BEFORE_PERMISSION)) access.checkCondition(c, flaws)
        val types = sourceTypes(c, targetId)
        val decide = allowedType(c, types) || (on(BatchDefect.READ_PERMISSION_ACCEPTED) && READ in c.permissions)
        val mapped = types.isNotEmpty() || on(BatchDefect.MAPPING_NOT_REQUIRED)
        val skipped = on(BatchDefect.PERMISSION_UNCHECKED) ||
            (on(BatchDefect.EMPTY_SET_NEEDS_NO_PERMISSION) && members(c, targetId).isEmpty())
        if (!skipped && !(decide && mapped)) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun sourceTypes(c: SecurityContext, targetId: String): Set<String> = when {
        access.inTenantA(c) || on(BatchDefect.FOREIGN_TENANT) -> world.mappings[targetId].orEmpty()
        targetId in world.mappingsB -> setOf("identity")
        else -> emptySet()
    }

    private fun allowedType(c: SecurityContext, types: Set<String>) = when {
        DECIDE in c.permissions -> true
        on(BatchDefect.TYPE_REQUIRES_WHOLE_TYPE) -> false
        on(BatchDefect.TYPE_PERMISSION_NOT_BOUND_TO_MAPPING) -> world.sourceTypeIds().any {
            world.typePermission(c, DECIDE, it)
        }
        else -> types.any { world.typePermission(c, DECIDE, it) }
    }

    private fun permitted(c: SecurityContext, e: OrderEntry) =
        (e.decidable && world.permission(c, DECIDE, e.subjectId)) || on(BatchDefect.ORDER_PERMISSION_IGNORED)

    private fun own(c: SecurityContext, e: OrderEntry) = world.ownPerson(c, e)

    private fun resumed(c: SecurityContext, targetId: String): ResumeResult {
        val set = members(c, targetId)
        if (set.isNotEmpty() && set.none { permitted(c, it) } && !on(BatchDefect.NONE_PERMITTED_AS_RESULT)) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
        if (on(BatchDefect.PERSON_BEFORE_CONDITION)) person(c, set)
        if (set.isNotEmpty() || !on(BatchDefect.EMPTY_SET_SKIPS_CONDITION)) access.checkCondition(c, flaws)
        if (!on(BatchDefect.PERSON_BEFORE_CONDITION)) person(c, set)
        val ordered = if (on(BatchDefect.ITEMS_KEEP_INSERTION_ORDER)) set else byId(set, { it.id }, null)
        val items = ordered.map { item(c, it) }
        val restricted = (set.any { !world.readable(c, it) } || on(BatchDefect.RESTRICTED_ALWAYS_SET)) &&
            !on(BatchDefect.RESTRICTED_NEVER_SET)
        val shown = ordered.zip(items).filter { (e, i) -> shown(c, e, i) }.map { it.second }
        return ResumeResult(shown, restricted)
    }

    private fun shown(c: SecurityContext, e: OrderEntry, item: ResumeItem) =
        (world.readable(c, e) || on(BatchDefect.UNREADABLE_LISTED)) &&
            !(on(BatchDefect.REJECTED_NOT_LISTED) && item.result == ResumeOutcome.REJECTED)

    /** Nr. 6 d): betrifft jeder Auftrag der Menge die eigene Person, ist der Aufruf `FOUR_EYES_VIOLATION`. */
    private fun person(c: SecurityContext, set: List<OrderEntry>) {
        if (on(BatchDefect.OWN_PERSON_ALLOWED) || on(BatchDefect.OWN_PERSON_AS_RESULT)) return
        val own = set.count { own(c, it) }
        val all = set.isNotEmpty() && own == set.size
        if (all || (on(BatchDefect.OWN_PERSON_ABORTS_ALL) && own > 0)) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
    }

    /** SPEC-119 Nr. 3 d): ein überholter Auftrag wird nicht aufgenommen. */
    private fun stale(e: OrderEntry) = e.superseded && !on(BatchDefect.SUPERSEDED_RESUMED) &&
        !(on(BatchDefect.SUPERSEDED_TRANSPORT_RESUMED) && e.reasonCode == TRANSPORT)

    /** Nr. 6 c): ein abgewiesener Auftrag trägt `REJECTED` und seinen Code, ein aufgenommener keinen. */
    private fun item(c: SecurityContext, e: OrderEntry): ResumeItem {
        val own = own(c, e) && !on(BatchDefect.OWN_PERSON_ALLOWED)
        // Der überholte Auftrag trägt `PROVISIONING_RESUME_REJECTED`, den ErrorCode nicht führt: kein Code.
        val code: ErrorCode? = when {
            own && on(BatchDefect.OWN_PERSON_BEFORE_ORDER_PERMISSION) -> ErrorCode.FOUR_EYES_VIOLATION
            !permitted(c, e) -> ErrorCode.ACCESS_DENIED
            on(BatchDefect.REQUIRES_READ_FOR_RESUME) && !world.readable(c, e) -> ErrorCode.ACCESS_DENIED
            own && !on(BatchDefect.OWN_PERSON_AFTER_REASON) -> ErrorCode.FOUR_EYES_VIOLATION
            stale(e) -> null
            own -> ErrorCode.FOUR_EYES_VIOLATION
            else -> return accept(e)
        }
        return ResumeItem(e.id, ResumeOutcome.REJECTED, code.takeUnless { on(BatchDefect.REJECTED_CODE_DROPPED) })
    }

    private fun accept(e: OrderEntry): ResumeItem {
        if (!on(BatchDefect.ACCEPT_KEEPS_VERSION)) e.version++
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
        const val RETRIES = "RETRIES_EXHAUSTED"
        const val TRANSPORT = "TRANSPORT_NOT_SECURED"

        /** Die Gründe mit dem Audit-Ergebnis `PERMANENT_FAILURE` (SPEC-139). */
        val PERMANENT = setOf(
            "CREDENTIALS_INVALID", "INSUFFICIENT_RIGHTS", "OPERATION_REJECTED", "OPERATION_UNSUPPORTED",
            "TARGET_DEFINITION_MISSING", "PRIVILEGE_EXCEEDED", TRANSPORT, "MAPPING_VIOLATION",
            "MATCH_VALUE_UNDETERMINED", "SCOPE_VIOLATION", "BINDING_VIOLATION",
        )
    }
}
