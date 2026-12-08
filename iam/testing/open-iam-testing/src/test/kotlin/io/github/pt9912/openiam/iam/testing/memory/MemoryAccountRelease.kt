package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState
import io.github.pt9912.openiam.iam.api.ReleasableTarget
import io.github.pt9912.openiam.iam.api.ReleasableTargets
import io.github.pt9912.openiam.iam.api.ReleaseBasis
import io.github.pt9912.openiam.iam.testing.PairKind
import io.github.pt9912.openiam.iam.testing.ReleaseRecord
import java.time.Instant
import java.util.UUID
import java.util.Arrays
import io.github.pt9912.openiam.iam.testing.memory.ReleaseStep.CONDITION
import io.github.pt9912.openiam.iam.testing.memory.ReleaseStep.INVALID
import io.github.pt9912.openiam.iam.testing.memory.ReleaseStep.PERSON

/** Eingespielte Verletzung von `releasableTargets` und `confirmAccountRelease` (SPEC-483 Nr. 9, 10). */
enum class ReleaseDefect {
    LIST_UNCHECKED,
    LIST_ORDER_PERMISSION_ACCEPTED,
    LIST_EXISTENCE_BEFORE_PERMISSION,
    LIST_FOREIGN_TENANT,
    LIST_UNKNOWN_EMPTY,
    LIST_NEEDS_CONDITION,
    LIST_UNSORTED,
    LIST_ORDERS_BY_UTF16,
    INCLUDES_RELEASED_TARGETS,
    DUPLICATE_TARGETS_ACCEPTED,
    RELEASE_ACTOR_CONTEXT_DROPPED,
    RELEASE_REMOVES_ACCOUNT,
    RELEASE_REMOVES_TARGET,
    RELEASE_CHANGES_PAIR,
    RELEASE_CHANGES_ACCOUNT_EXTERNAL_ID,
    RELEASE_CHANGES_TARGET_BINDING,
    RELEASE_CHANGES_PAIR_VERSION,
    LIST_NUMERIC_ORDER,
    LIST_NOT_DELETED_LISTED,
    SET_CONFIRMED_LISTED,
    SET_ACTIVE_LISTED,
    SET_OPEN_ORDER_LISTED,
    SET_REGRANTED_LISTED,
    SET_CONFIRMED_REMOVED_LISTED,
    SET_REMOVED_NEVER_AS_NEVER,
    LIST_OTHER_IDENTITIES,
    LIST_WRITES,
    CONFIRM_UNCHECKED,
    CONFIRM_ORDER_PERMISSION_ACCEPTED,
    CONFIRM_EXISTENCE_BEFORE_PERMISSION,
    CONFIRM_FOREIGN_TENANT,
    CONDITION_BEFORE_PERMISSION,
    NO_IDENTITY_ACCEPTED,
    CONDITION_IGNORES_KIND,
    CONDITION_IGNORES_STATE,
    CONDITION_IGNORES_EVER_ACTIVE,
    NOT_DELETED_ACCEPTED,
    SUBSET_ACCEPTED,
    SUPERSET_ACCEPTED,
    EMPTY_ACCEPTED,
    ANY_KIND_ACCEPTED,
    CONDITION_BEFORE_INVALID,
    PERSON_BEFORE_INVALID,
    PERSON_BEFORE_CONDITION,
    OWN_PERSON_ALLOWED,
    OWN_IDENTITY_ONLY,
    ORDER_PERSONS_IGNORED,
    ORDER_PERSONS_UNNAMED,
    RELEASE_ONLY_FIRST,
    BASIS_ALWAYS_REMOVED,
    CONFIRMED_BY_DROPPED,
    CONFIRMED_AT_EPOCH,
    CONFIRM_DISCARDS_ORDERS,
    REPLAY_RERUNS,
    CONTENT_AS_SET,
    RELEASE_FOR_ALL_IDENTITIES,
    LIST_REJECTS_OWN_PERSON,
}

internal enum class ReleaseStep { INVALID, CONDITION, PERSON }

/** `releasableTargets` und `confirmAccountRelease` im Speicher nach SPEC-483 Nr. 9 und Nr. 10. */
internal class MemoryAccountRelease(
    private val world: MemoryOrderWorld,
    private val defect: ReleaseDefect?,
    private val commands: CommandGuard<Any>,
) {
    private val access get() = world.access

    private fun on(x: ReleaseDefect) = defect == x

    private val flaws = ConditionFlaws(
        on(ReleaseDefect.NO_IDENTITY_ACCEPTED), on(ReleaseDefect.CONDITION_IGNORES_KIND),
        on(ReleaseDefect.CONDITION_IGNORES_STATE), on(ReleaseDefect.CONDITION_IGNORES_EVER_ACTIVE),
    )

    private fun allowed(c: SecurityContext, identityId: UUID, unchecked: ReleaseDefect, alsoOrders: ReleaseDefect): Boolean =
        on(unchecked) || world.permission(c, RELEASE, identityId) ||
            (on(alsoOrders) && (READ in c.permissions || DECIDE in c.permissions))

    private fun known(c: SecurityContext, identityId: UUID, foreign: ReleaseDefect) =
        (access.inTenantA(c) || on(foreign)) && identityId in access.identities

    /** Nr. 10: Berechtigung, dann Existenz; ohne Bedingung. */
    fun list(c: SecurityContext, identityId: UUID): ReleasableTargets {
        val exists = known(c, identityId, ReleaseDefect.LIST_FOREIGN_TENANT)
        if (on(ReleaseDefect.LIST_EXISTENCE_BEFORE_PERMISSION) && !exists) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        if (!allowed(c, identityId, ReleaseDefect.LIST_UNCHECKED, ReleaseDefect.LIST_ORDER_PERMISSION_ACCEPTED)) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
        if (on(ReleaseDefect.LIST_NEEDS_CONDITION)) access.checkCondition(c, ConditionFlaws())
        if (on(ReleaseDefect.LIST_REJECTS_OWN_PERSON) && exists && ownPerson(c, identityId)) {
            throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        }
        if (!exists) {
            if (on(ReleaseDefect.LIST_UNKNOWN_EMPTY)) return ReleasableTargets(emptyList())
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val everyone = on(ReleaseDefect.LIST_OTHER_IDENTITIES)
        val targets = releasable(identityId, everyone, on(ReleaseDefect.LIST_NOT_DELETED_LISTED))
        val listed = targets.map { ReleasableTarget(it.key, it.value) }
        if (on(ReleaseDefect.LIST_WRITES)) listed.forEach { record(identityId, it.targetId, it.basis, c) }
        return ReleasableTargets(ordered(listed))
    }

    private fun ordered(listed: List<ReleasableTarget>): List<ReleasableTarget> = when {
        on(ReleaseDefect.LIST_UNSORTED) -> listed
        on(ReleaseDefect.LIST_NUMERIC_ORDER) -> listed.sortedBy { it.targetId.substringAfterLast('-').toIntOrNull() }
        on(ReleaseDefect.LIST_ORDERS_BY_UTF16) -> listed.sortedBy { it.targetId }
        else -> listed.sortedWith { a, b ->
            Arrays.compareUnsigned(a.targetId.toByteArray(Charsets.UTF_8), b.targetId.toByteArray(Charsets.UTF_8))
        }
    }

    private fun basisOf(kind: PairKind): ReleaseBasis? = when (kind) {
        PairKind.REMOVED -> ReleaseBasis.REMOVED
        PairKind.NEVER_MANAGED -> ReleaseBasis.NEVER_MANAGED
        PairKind.REMOVED_NEVER_MANAGED ->
            if (on(ReleaseDefect.SET_REMOVED_NEVER_AS_NEVER)) ReleaseBasis.NEVER_MANAGED else ReleaseBasis.REMOVED
        PairKind.CONFIRMED -> ReleaseBasis.NEVER_MANAGED.takeIf { on(ReleaseDefect.SET_CONFIRMED_LISTED) }
        PairKind.ACTIVE -> ReleaseBasis.NEVER_MANAGED.takeIf { on(ReleaseDefect.SET_ACTIVE_LISTED) }
        PairKind.OPEN_ORDER -> ReleaseBasis.NEVER_MANAGED.takeIf { on(ReleaseDefect.SET_OPEN_ORDER_LISTED) }
        PairKind.REMOVED_AND_GRANTED_AGAIN -> ReleaseBasis.REMOVED.takeIf { on(ReleaseDefect.SET_REGRANTED_LISTED) }
        PairKind.CONFIRMED_AND_REMOVED ->
            ReleaseBasis.REMOVED.takeIf { on(ReleaseDefect.SET_CONFIRMED_REMOVED_LISTED) }
    }

    /** Die Ziele nach Nr. 9 b) mit Grundlage; für eine Identität, die nicht `DELETED` ist, keine. */
    private fun releasable(identityId: UUID, everyIdentity: Boolean, ignoresLifecycle: Boolean):
        Map<String, ReleaseBasis> {
        val identities = if (everyIdentity) world.deleted.toSet() else setOf(identityId)
        if (identityId !in world.deleted && !ignoresLifecycle) return emptyMap()
        val result = LinkedHashMap<String, ReleaseBasis>()
        for ((key, pair) in world.pairs) {
            val basis = basisOf(pair.kind)
            val unreleased = key !in world.releases || on(ReleaseDefect.INCLUDES_RELEASED_TARGETS)
            if (key.first in identities && basis != null && unreleased) result.putIfAbsent(key.second, basis)
        }
        return result
    }

    fun confirm(c: SecurityContext, identityId: UUID, targetIds: List<String>, commandId: String) {
        val gate = { permit(c, identityId) }
        commands.once(c, "confirmAccountRelease", commandId, listOf(identityId, content(targetIds)), gate,
            on(ReleaseDefect.REPLAY_RERUNS)) {
            confirmed(c, identityId, targetIds)
            Unit
        }
    }

    private fun content(targetIds: List<String>): Any =
        if (on(ReleaseDefect.CONTENT_AS_SET)) targetIds.toSet() else targetIds

    /** Nr. 9 a): `provisioning.account.release` an der Identität, dann ihre Existenz. */
    private fun permit(c: SecurityContext, identityId: UUID) {
        if (on(ReleaseDefect.CONDITION_BEFORE_PERMISSION)) access.checkCondition(c, flaws)
        val exists = known(c, identityId, ReleaseDefect.CONFIRM_FOREIGN_TENANT)
        if (on(ReleaseDefect.CONFIRM_EXISTENCE_BEFORE_PERMISSION) && !exists) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        if (!allowed(c, identityId, ReleaseDefect.CONFIRM_UNCHECKED, ReleaseDefect.CONFIRM_ORDER_PERMISSION_ACCEPTED)) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
        if (!exists) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
    }

    private fun steps(): List<ReleaseStep> = when {
        on(ReleaseDefect.CONDITION_BEFORE_INVALID) -> listOf(CONDITION, INVALID, PERSON)
        on(ReleaseDefect.PERSON_BEFORE_INVALID) -> listOf(CONDITION, PERSON, INVALID)
        on(ReleaseDefect.PERSON_BEFORE_CONDITION) -> listOf(INVALID, PERSON, CONDITION)
        else -> listOf(INVALID, CONDITION, PERSON)
    }

    private fun confirmed(c: SecurityContext, identityId: UUID, targetIds: List<String>) {
        val expected = releasable(identityId, false, on(ReleaseDefect.NOT_DELETED_ACCEPTED))
        for (step in steps()) {
            when (step) {
                INVALID -> checkTargets(identityId, targetIds, expected)
                CONDITION -> access.checkCondition(c, flaws)
                PERSON -> checkPerson(c, identityId, targetIds)
            }
        }
        val named = targetIds.filter { it in expected }
        val written = if (on(ReleaseDefect.RELEASE_ONLY_FIRST)) named.take(1) else named
        for (target in written) {
            val basis = if (on(ReleaseDefect.BASIS_ALWAYS_REMOVED)) ReleaseBasis.REMOVED else expected.getValue(target)
            record(identityId, target, basis, c)
            if (on(ReleaseDefect.RELEASE_FOR_ALL_IDENTITIES)) {
                world.pairs.keys.filter { it.second == target }.forEach { record(it.first, target, basis, c) }
            }
            if (on(ReleaseDefect.CONFIRM_DISCARDS_ORDERS)) discard(identityId, target)
            changeReleasePair(identityId, target)
        }
    }

    private fun changeReleasePair(identityId: UUID, target: String) {
        val pair = world.pairs[identityId to target] ?: return
        if (on(ReleaseDefect.RELEASE_REMOVES_ACCOUNT)) pair.account = null
        if (on(ReleaseDefect.RELEASE_REMOVES_TARGET)) pair.targetBindingId = null
        if (on(ReleaseDefect.RELEASE_CHANGES_PAIR)) pair.kind = PairKind.CONFIRMED
        if (on(ReleaseDefect.RELEASE_CHANGES_ACCOUNT_EXTERNAL_ID)) {
            pair.account = pair.account?.copy(externalId = "changed-account")
        }
        if (on(ReleaseDefect.RELEASE_CHANGES_TARGET_BINDING) && pair.targetBindingId != null) {
            pair.targetBindingId = "changed-binding"
        }
        if (on(ReleaseDefect.RELEASE_CHANGES_PAIR_VERSION)) pair.version++
    }

    /** Nr. 9 b): `targetIds` nennt genau die zu bestätigenden Ziele; sonst, auch ohne ein solches Ziel, abgewiesen. */
    private fun checkTargets(identityId: UUID, targetIds: List<String>, expected: Map<String, ReleaseBasis>) {
        val named = targetIds.toSet()
        val deleted = identityId in world.deleted || on(ReleaseDefect.NOT_DELETED_ACCEPTED)
        val unique = named.size == targetIds.size || on(ReleaseDefect.DUPLICATE_TARGETS_ACCEPTED)
        if (!deleted || !unique || !releaseSetMatches(identityId, named, expected.keys)) {
            throw rejectedByRule("ACCOUNT_RELEASE_INVALID")
        }
    }

    private fun releaseSetMatches(identityId: UUID, named: Set<String>, expected: Set<String>): Boolean = when {
        on(ReleaseDefect.ANY_KIND_ACCEPTED) -> named.isNotEmpty() && named.all { identityId to it in world.pairs }
        on(ReleaseDefect.SUBSET_ACCEPTED) -> named.isNotEmpty() && named.all { it in expected }
        on(ReleaseDefect.SUPERSET_ACCEPTED) -> expected.isNotEmpty() && named.containsAll(expected)
        on(ReleaseDefect.EMPTY_ACCEPTED) && named.isEmpty() -> true
        else -> expected.isNotEmpty() && named == expected
    }

    /** Nr. 9 c): die Identität gehört zur Person des Principals, oder Personen eines Auftrags eines genannten Paars. */
    private fun checkPerson(c: SecurityContext, identityId: UUID, targetIds: List<String>) {
        if (on(ReleaseDefect.OWN_PERSON_ALLOWED)) return
        val persons = personsOf(c)
        val person = access.identities[identityId]?.person
        val sameIdentity = c.identityId?.let(UUID::fromString) == identityId
        val isOwn = if (on(ReleaseDefect.OWN_IDENTITY_ONLY)) sameIdentity else person in persons
        val pairs = world.pairs.filter { it.key.first == identityId && (it.key.second in targetIds || unnamed()) }
        val ofOrders = pairs.values.any { p -> p.orderPersons.any { it in persons } }
        val orders = !on(ReleaseDefect.ORDER_PERSONS_IGNORED) && ofOrders
        if (isOwn || orders) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
    }

    private fun personsOf(c: SecurityContext) =
        listOfNotNull(access.personOf(c), access.personOf(access.actorOf(c))).toSet()

    private fun ownPerson(c: SecurityContext, identityId: UUID) = access.identities[identityId]?.person in personsOf(c)

    private fun unnamed() = on(ReleaseDefect.ORDER_PERSONS_UNNAMED)

    private fun record(identityId: UUID, target: String, basis: ReleaseBasis, c: SecurityContext) {
        val by = if (on(ReleaseDefect.CONFIRMED_BY_DROPPED)) "" else c.principalId
        val at = if (on(ReleaseDefect.CONFIRMED_AT_EPOCH)) Instant.EPOCH else access.now
        val key = identityId to target
        world.releases[key] = ReleaseRecord(basis, by, at)
        val actor = access.actorRecord(c).copy(principalId = by)
        world.releaseActors[key] = if (on(ReleaseDefect.RELEASE_ACTOR_CONTEXT_DROPPED)) {
            actor.copy(identityId = null, personId = null)
        } else actor
    }

    private fun discard(identityId: UUID, target: String) {
        world.orders.values.filter { it.subjectId == identityId && it.targetId == target }
            .forEach { it.state = ProvisioningOrderState.DISCARDED }
    }

    private companion object {
        const val RELEASE = "provisioning.account.release"
        const val READ = "provisioning.order.read"
        const val DECIDE = "provisioning.order.decide"
    }
}
