package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.OrderDecision
import io.github.pt9912.openiam.iam.api.OrderFilter
import io.github.pt9912.openiam.iam.api.ProvisioningOrderPage
import io.github.pt9912.openiam.iam.api.ProvisioningOrderPort
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState
import io.github.pt9912.openiam.iam.api.ProvisioningOrderView
import io.github.pt9912.openiam.iam.api.ReleasableTargets
import io.github.pt9912.openiam.iam.api.ResumeResult
import io.github.pt9912.openiam.iam.testing.AccessFixture
import io.github.pt9912.openiam.iam.testing.IdentitySeed
import io.github.pt9912.openiam.iam.testing.OrderSeed
import io.github.pt9912.openiam.iam.testing.ORDER_OBJECT_READ
import io.github.pt9912.openiam.iam.testing.ORDER_READ
import io.github.pt9912.openiam.iam.testing.ResourceRef
import io.github.pt9912.openiam.iam.testing.PairKind
import io.github.pt9912.openiam.iam.testing.ProvisioningOrderTypeFixture
import io.github.pt9912.openiam.iam.testing.ProvisioningReleaseObservation
import io.github.pt9912.openiam.iam.testing.ReleaseAccountSnapshot
import io.github.pt9912.openiam.iam.testing.ReleasePairSnapshot
import io.github.pt9912.openiam.iam.testing.ReleaseRecord
import java.time.Instant
import java.util.UUID

/** Ein Provisionierungsauftrag im Speicher. */
class OrderEntry(
    val id: UUID,
    val targetId: String,
    val subjectId: UUID,
    var state: ProvisioningOrderState,
    var attempts: Int,
    var readRetries: Int,
    val reasonCode: String?,
    val superseded: Boolean,
    val readable: Boolean,
    val createdAt: Instant,
    var version: Long,
    val decidable: Boolean = true,
    val sourceTypeId: String = "identity",
)

/** Ein Paar aus Identität und Ziel der Fixture für die Freigabe zum Löschen. */
class PairEntry(var kind: PairKind, val orderPersons: Set<String>, identityId: UUID, targetId: String) {
    var targetBindingId: String? = "binding-$targetId".takeUnless {
        kind in setOf(PairKind.REMOVED, PairKind.REMOVED_NEVER_MANAGED, PairKind.CONFIRMED_AND_REMOVED)
    }
    val everManaged = kind in setOf(PairKind.REMOVED, PairKind.REMOVED_AND_GRANTED_AGAIN, PairKind.CONFIRMED,
        PairKind.CONFIRMED_AND_REMOVED, PairKind.ACTIVE)
    val externalId = "account-$identityId".takeIf { everManaged }
    val stableId = "stable-$identityId".takeIf { everManaged }
    var version: Long = 1
    var account = externalId?.let { ReleaseAccountSnapshot(targetId, it, stableId, "ACTIVE", null, false) }
}

/** Der Zustand der Testdoubles der Aufträge im Speicher, zugleich die Fixture des Aufrufers. */
class MemoryOrderWorld(
    val access: MemoryAccessWorld = MemoryAccessWorld(),
    val startVersion: Long = 1,
    private val typePermissionNeedsOrder: Boolean = false,
) :
    ProvisioningOrderTypeFixture, ProvisioningReleaseObservation, AccessFixture by access {
    val orders = LinkedHashMap<UUID, OrderEntry>()
    private val sources = LinkedHashMap<UUID, String>()
    val mappings = LinkedHashMap<String, Set<String>>()
    val mappingsB = LinkedHashSet<String>()
    val deleted = LinkedHashSet<UUID>()
    val pairs = LinkedHashMap<Pair<UUID, String>, PairEntry>()
    val releases = HashMap<Pair<UUID, String>, ReleaseRecord>()
    val releaseActors = HashMap<Pair<UUID, String>, ActorRecord>()

    override fun reset() {
        access.reset()
        orders.clear()
        sources.clear()
        mappings.clear()
        mappingsB.clear()
        deleted.clear()
        pairs.clear()
        releases.clear()
        releaseActors.clear()
    }

    override fun storedMapping(targetId: String) = storedMapping(targetId, setOf("identity"))

    override fun storedMapping(targetId: String, sourceTypeIds: Set<String>) {
        mappings[targetId] = sourceTypeIds.toSet()
    }

    override fun storedMappingInTenantB(targetId: String) {
        mappingsB.add(targetId)
    }

    override fun deleted(identityId: UUID) {
        deleted.add(identityId)
    }

    override fun pair(identityId: UUID, targetId: String, kind: PairKind, orderPersons: Set<String>) {
        pairs[identityId to targetId] = PairEntry(kind, orderPersons, identityId, targetId)
    }

    override fun release(identityId: UUID, targetId: String) = releases[identityId to targetId]

    override fun confirmedBy(identityId: UUID, targetId: String) = releaseActors[identityId to targetId]

    override fun releasePairSnapshot(identityId: UUID, targetId: String) = pairs[identityId to targetId]?.let {
        ReleasePairSnapshot(it.targetBindingId, it.kind, it.version, it.externalId, it.stableId,
            it.everManaged, it.account)
    }

    override fun identity(seed: IdentitySeed) {
        access.identity(seed)
        source(seed.identityId, "identity")
    }

    override fun source(sourceId: UUID, sourceTypeId: String) {
        sources[sourceId] = sourceTypeId
    }

    fun sourceTypeIds() = sources.values.toSet() + "identity"

    override fun order(seed: OrderSeed) = order(seed, "identity")

    override fun order(seed: OrderSeed, sourceTypeId: String): ProvisioningOrderView {
        source(seed.subjectId, sourceTypeId)
        val entry = OrderEntry(seed.orderId, seed.targetId, seed.subjectId, seed.state, seed.attempts, seed.readRetries,
            seed.reasonCode,
            seed.superseded, seed.readable, seed.createdAt, startVersion, seed.decidable, sourceTypeId)
        orders[entry.id] = entry
        return view(entry)
    }

    override fun orderState(orderId: UUID) = orders[orderId]?.state

    fun permission(c: SecurityContext, action: String, subjectId: UUID) =
        action in c.permissions || (access.inTenantA(c) && access.allowsObject(access.actorOf(c), action, subjectId))

    fun typePermission(c: SecurityContext, action: String, sourceTypeId: String): Boolean {
        if (action in c.permissions) return true
        if (!access.inTenantA(c)) return false
        val objects = if (typePermissionNeedsOrder) orders.values.map { it.subjectId to it.sourceTypeId }
        else sources.entries.map { it.key to it.value }
        return objects.any { (id, type) -> type == sourceTypeId && permission(c, action, id) }
    }

    fun bothListRightsAtOneObject(c: SecurityContext): Boolean = sources.keys.any {
        permission(c, ORDER_READ, it) && permission(c, ORDER_OBJECT_READ, it)
    }

    fun readable(c: SecurityContext, e: OrderEntry) = e.readable &&
        permission(c, ORDER_READ, e.subjectId) && permission(c, ORDER_OBJECT_READ, e.subjectId)

    fun ownPerson(c: SecurityContext, e: OrderEntry): Boolean {
        val subject = access.identities[e.subjectId] ?: return false
        if (subject.kind == IdentityKind.PERSON) {
            val linked = access.links[access.actorOf(c)]
            return c.identityId == e.subjectId.toString() || linked == e.subjectId
        }
        return subject.person in setOfNotNull(access.personOf(c), access.personOf(access.actorOf(c)))
    }

    fun view(e: OrderEntry) = ProvisioningOrderView(
        e.id, e.targetId, e.sourceTypeId, e.subjectId, e.state, e.attempts, e.readRetries, null, null, e.reasonCode,
        false, e.superseded, e.createdAt, e.version,
    )
}

/** Eingespielte Verletzung von `ProvisioningOrderPort` (SPEC-483, SPEC-119 Nr. 3); ohne sie gilt der Vertrag. */
enum class OrderDefect {
    ORDER_STARTS_AT_ZERO,
    TYPE_PERMISSION_NEEDS_ORDER,
    LIST_REQUIRES_SHARED_OBJECT,
    READ_UNCHECKED,
    READ_DECIDE_PERMISSION_ACCEPTED,
    READ_FOREIGN_TENANT,
    READ_UNREADABLE_VISIBLE,
    READ_UNKNOWN_AS_NOT_FOUND,
    READ_HIDDEN_AS_NOT_FOUND,
    VIEW_REASON_DROPPED,
    VIEW_SUPERSEDED_DROPPED,
    VIEW_ATTEMPTS_ZEROED,
    VIEW_READ_RETRIES_SWAPPED,
    VIEW_TYPE_DROPPED,
    VIEW_CREATED_AT_EPOCH,
    LIST_LSB_SIGNED,
    LIST_IGNORES_SHARED_TYPE,
    LIST_REQUIRES_TYPE_WIDE_READ,
    LIST_LIMIT_BEFORE_PERMISSION,
    DECIDE_ORDER_PERMISSION_IGNORED,
    LIST_UNCHECKED,
    LIST_DECIDE_PERMISSION_ACCEPTED,
    LIST_FOREIGN_TENANT,
    FILTER_IGNORES_TARGET,
    FILTER_IGNORES_STATE,
    FILTER_IGNORES_SUBJECT,
    FILTER_ANY_OF,
    UNREADABLE_LISTED,
    RESTRICTED_NEVER_SET,
    RESTRICTED_ALWAYS_SET,
    LIMIT_COUNTS_UNREADABLE,
    DECIDE_UNCHECKED,
    DECIDE_EXISTENCE_BEFORE_PERMISSION,
    DECIDE_FOREIGN_TENANT,
    DECIDE_CONDITION_BEFORE_PERMISSION,
    RENEW_PAIR_BY_TARGET_ONLY,
    RENEW_PAIR_BY_SUBJECT_ONLY,
    RENEW_NEWEST_IGNORES_RENEWED,
    FOUR_EYES_BEFORE_CONDITION,
    RESUME_ONLY_RETRIES_EXHAUSTED,
    DECIDE_READ_PERMISSION_ACCEPTED,
    VERSION_UNCHECKED,
    RESUME_ANY_STATE,
    DISCARD_ANY_STATE,
    RENEW_ANY_STATE,
    RESUME_KEEPS_STATE,
    RESUME_KEEPS_ATTEMPTS,
    DISCARD_KEEPS_STATE,
    DECISION_KEEPS_VERSION,
    DECISION_CHANGES_OTHERS,
    RENEW_NOT_NEWEST_ALLOWED,
    RENEW_NO_NEW_ORDER,
    RENEW_NEW_ORDER_NOT_PENDING,
    RENEW_CHANGES_OLD,
    PRIVILEGE_RESUME_ALLOWED,
    SCOPE_RESUME_ALLOWED,
    SUPERSEDED_RESUME_ALLOWED,
    PRIVILEGE_DISCARD_REJECTED,
    CONDITION_BEFORE_VERSION,
    CONDITION_BEFORE_STATE,
    NO_IDENTITY_ACCEPTED,
    CONDITION_IGNORES_KIND,
    CONDITION_IGNORES_STATE,
    CONDITION_IGNORES_EVER_ACTIVE,
    OWN_PERSON_ALLOWED,
    OWN_IDENTITY_ONLY,
    OWN_PERSON_LABEL_MATCH,
    OWN_PERSON_ONLY_RESUME,
    OWN_PERSON_AFTER_REASON,
}

private enum class Step { VERSION, STATE, CONDITION, PERSON, REASON }

/** `ProvisioningOrderPort` im Speicher nach SPEC-483; `resumeTarget` und die Freigabe führen eigene Klassen. */
class MemoryProvisioningOrders(
    private val world: MemoryOrderWorld,
    private val defect: OrderDefect? = null,
    command: CommandDefect? = null,
    private val paging: PageDefect? = null,
    batch: BatchDefect? = null,
    release: ReleaseDefect? = null,
) : ProvisioningOrderPort {
    private val access get() = world.access
    private val commands = CommandGuard<Any>(command)
    private val batches = MemoryOrderBatch(world, batch, commands)
    private val releases = MemoryAccountRelease(world, release, commands)

    private fun on(x: OrderDefect) = defect == x

    private fun has(c: SecurityContext, permission: String, alsoAccepted: Pair<OrderDefect, String>): Boolean =
        permission in c.permissions || (on(alsoAccepted.first) && alsoAccepted.second in c.permissions)

    private fun inTenant(c: SecurityContext, ignored: OrderDefect) = access.inTenantA(c) || on(ignored)

    private fun shown(c: SecurityContext, e: OrderEntry, list: Boolean = false): Boolean {
        if (world.readable(c, e)) return true
        if (on(OrderDefect.READ_UNREADABLE_VISIBLE) && ORDER_READ in c.permissions && ORDER_OBJECT_READ in c.permissions) {
            return true
        }
        if (list) return e.readable && (on(OrderDefect.LIST_UNCHECKED) ||
            (on(OrderDefect.LIST_DECIDE_PERMISSION_ACCEPTED) && DECIDE in c.permissions))
        return e.readable && (on(OrderDefect.READ_UNCHECKED) ||
            (on(OrderDefect.READ_DECIDE_PERMISSION_ACCEPTED) && DECIDE in c.permissions))
    }

    private fun view(e: OrderEntry): ProvisioningOrderView {
        val v = world.view(e)
        val reason = if (on(OrderDefect.VIEW_REASON_DROPPED)) null else v.lastReasonCode
        return v.copy(
            lastReasonCode = reason,
            superseded = v.superseded && !on(OrderDefect.VIEW_SUPERSEDED_DROPPED),
            attempts = if (on(OrderDefect.VIEW_ATTEMPTS_ZEROED)) 0 else v.attempts,
            readRetries = if (on(OrderDefect.VIEW_READ_RETRIES_SWAPPED)) v.attempts else v.readRetries,
            subjectTypeId = if (on(OrderDefect.VIEW_TYPE_DROPPED)) "" else v.subjectTypeId,
            createdAt = if (on(OrderDefect.VIEW_CREATED_AT_EPOCH)) Instant.EPOCH else v.createdAt,
        )
    }

    override fun read(context: SecurityContext, orderId: UUID): ProvisioningOrderView {
        val entry = world.orders[orderId]
        if (entry != null && inTenant(context, OrderDefect.READ_FOREIGN_TENANT) && shown(context, entry)) {
            return view(entry)
        }
        val missing = entry == null && on(OrderDefect.READ_UNKNOWN_AS_NOT_FOUND)
        val hidden = entry != null && !entry.readable && on(OrderDefect.READ_HIDDEN_AS_NOT_FOUND)
        throw rejected(if (missing || hidden) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED)
    }

    private fun matches(e: OrderEntry, f: OrderFilter): Boolean {
        val target = f.targetId == null || e.targetId == f.targetId || on(OrderDefect.FILTER_IGNORES_TARGET)
        val state = f.state == null || e.state == f.state || on(OrderDefect.FILTER_IGNORES_STATE)
        val subject = f.subjectId == null || e.subjectId == f.subjectId || on(OrderDefect.FILTER_IGNORES_SUBJECT)
        if (!on(OrderDefect.FILTER_ANY_OF)) return target && state && subject
        val given = listOfNotNull(
            f.targetId?.let { e.targetId == it }, f.state?.let { e.state == it },
            f.subjectId?.let { e.subjectId == it },
        )
        return given.isEmpty() || given.any { it }
    }

    override fun list(context: SecurityContext, filter: OrderFilter, cursor: String?, limit: Int?):
        ProvisioningOrderPage {
        if (on(OrderDefect.LIST_LIMIT_BEFORE_PERMISSION)) limitRulesOf(paging).validate(limit)
        needList(context)
        limitRulesOf(paging).validate(limit)
        val inTenant = inTenant(context, OrderDefect.LIST_FOREIGN_TENANT)
        val matching = if (inTenant) world.orders.values.filter { matches(it, filter) } else emptyList()
        val allowed = matching.filter { shown(context, it, list = true) }
        val chosen = if (on(OrderDefect.LIMIT_COUNTS_UNREADABLE)) matching else allowed
        val ordered = if (on(OrderDefect.LIST_LSB_SIGNED)) chosen.sortedWith(MIXED_ORDER)
        else byId(chosen, { it.id }, paging)
        val page = pageOf(ordered, { it.id.toString() }, cursor, limit, paging)
        val restricted = when {
            on(OrderDefect.RESTRICTED_NEVER_SET) -> false
            on(OrderDefect.RESTRICTED_ALWAYS_SET) -> true
            else -> allowed.size != matching.size
        }
        val items = page.items.filter { shown(context, it, list = true) }.map(::view)
        return ProvisioningOrderPage(items, page.nextCursor, restricted && !on(OrderDefect.UNREADABLE_LISTED))
    }

    private fun needList(c: SecurityContext) {
        if (on(OrderDefect.LIST_UNCHECKED) || (on(OrderDefect.LIST_DECIDE_PERMISSION_ACCEPTED) &&
                DECIDE in c.permissions)) return
        val types = world.sourceTypeIds()
        val orderTypes = types.filter { world.typePermission(c, READ, it) }
        val readableTypes = types.filter { world.typePermission(c, ORDER_OBJECT_READ, it) }
        val allowed = when {
            on(OrderDefect.LIST_REQUIRES_TYPE_WIDE_READ) -> READ in c.permissions && ORDER_OBJECT_READ in c.permissions
            on(OrderDefect.LIST_REQUIRES_SHARED_OBJECT) -> world.bothListRightsAtOneObject(c)
            on(OrderDefect.LIST_IGNORES_SHARED_TYPE) -> orderTypes.isNotEmpty() && readableTypes.isNotEmpty()
            else -> orderTypes.any { it in readableTypes }
        }
        if (!allowed) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    override fun decide(
        context: SecurityContext,
        orderId: UUID,
        decision: OrderDecision,
        expectedVersion: Long,
        commandId: String,
    ) {
        if (on(OrderDefect.DECIDE_EXISTENCE_BEFORE_PERMISSION) && orderId !in world.orders) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        if (on(OrderDefect.DECIDE_CONDITION_BEFORE_PERMISSION) && context.identityId == null) {
            throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        val permit = {
            val entry = world.orders[orderId]
            val scoped = entry != null && world.permission(context, DECIDE, entry.subjectId)
            val granted = scoped || has(context, DECIDE, OrderDefect.DECIDE_READ_PERMISSION_ACCEPTED to READ)
            val allowedOrder = entry == null || entry.decidable || on(OrderDefect.DECIDE_ORDER_PERMISSION_IGNORED)
            if (!on(OrderDefect.DECIDE_UNCHECKED) && !(granted && allowedOrder)) throw rejected(ErrorCode.ACCESS_DENIED)
        }
        commands.once(context, "decide", commandId, listOf(orderId, decision, expectedVersion), permit) {
            decided(context, orderId, decision, expectedVersion)
            Unit
        }
    }

    private fun steps(): List<Step> = when {
        on(OrderDefect.CONDITION_BEFORE_VERSION) -> listOf(Step.CONDITION, Step.VERSION, Step.STATE, Step.PERSON,
            Step.REASON)
        on(OrderDefect.CONDITION_BEFORE_STATE) -> listOf(Step.VERSION, Step.CONDITION, Step.STATE, Step.PERSON,
            Step.REASON)
        on(OrderDefect.FOUR_EYES_BEFORE_CONDITION) -> listOf(Step.VERSION, Step.STATE, Step.PERSON, Step.CONDITION,
            Step.REASON)
        on(OrderDefect.OWN_PERSON_AFTER_REASON) -> listOf(Step.VERSION, Step.STATE, Step.CONDITION, Step.REASON,
            Step.PERSON)
        else -> listOf(Step.VERSION, Step.STATE, Step.CONDITION, Step.PERSON, Step.REASON)
    }

    private fun decided(c: SecurityContext, orderId: UUID, decision: OrderDecision, expected: Long) {
        val entry = world.orders[orderId]
        val tenant = access.inTenantA(c) || on(OrderDefect.DECIDE_FOREIGN_TENANT)
        if (entry == null || !tenant) throw rejected(ErrorCode.ACCESS_DENIED)
        for (step in steps()) {
            when (step) {
                Step.VERSION -> if (expected != entry.version && !on(OrderDefect.VERSION_UNCHECKED)) {
                    throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
                }
                Step.STATE -> checkState(entry, decision)
                Step.CONDITION -> condition(c)
                Step.PERSON -> checkPerson(c, entry, decision)
                Step.REASON -> checkReason(entry, decision)
            }
        }
        apply(entry, decision)
    }

    private fun checkState(e: OrderEntry, decision: OrderDecision) {
        val any = when (decision) {
            OrderDecision.RESUME -> on(OrderDefect.RESUME_ANY_STATE)
            OrderDecision.DISCARD -> on(OrderDefect.DISCARD_ANY_STATE)
            OrderDecision.RENEW -> on(OrderDefect.RENEW_ANY_STATE)
        }
        val required = if (decision == OrderDecision.RENEW) ProvisioningOrderState.DISCARDED
        else ProvisioningOrderState.QUARANTINED
        if (e.state != required && !any) throw rejectedByRule("PROVISIONING_ORDER_STATE_INVALID")
        if (decision == OrderDecision.RENEW && !newest(e) && !on(OrderDefect.RENEW_NOT_NEWEST_ALLOWED)) {
            throw rejectedByRule("PROVISIONING_ORDER_STATE_INVALID")
        }
    }

    private fun newest(e: OrderEntry) = world.orders.values.none {
        val target = it.targetId == e.targetId
        val subject = it.subjectId == e.subjectId
        val samePair = when {
            on(OrderDefect.RENEW_PAIR_BY_TARGET_ONLY) -> target
            on(OrderDefect.RENEW_PAIR_BY_SUBJECT_ONLY) -> subject
            else -> target && subject
        }
        val counted = !(on(OrderDefect.RENEW_NEWEST_IGNORES_RENEWED) && it.state == ProvisioningOrderState.PENDING)
        samePair && counted && it.createdAt.isAfter(e.createdAt)
    }

    private fun condition(c: SecurityContext) {
        val own = c.identityId?.let(UUID::fromString)
        if (own == null) {
            if (on(OrderDefect.NO_IDENTITY_ACCEPTED)) return
            throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        val seed = access.identities[own] ?: throw rejected(ErrorCode.ACCESS_DENIED)
        val active = seed.assignable || on(OrderDefect.CONDITION_IGNORES_STATE)
        val ever = seed.everActive || on(OrderDefect.CONDITION_IGNORES_EVER_ACTIVE)
        val person = seed.kind == IdentityKind.PERSON || on(OrderDefect.CONDITION_IGNORES_KIND)
        if (!active || !ever || !person) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun checkPerson(c: SecurityContext, e: OrderEntry, decision: OrderDecision) {
        if (on(OrderDefect.OWN_PERSON_ALLOWED)) return
        if (on(OrderDefect.OWN_PERSON_ONLY_RESUME) && decision != OrderDecision.RESUME) return
        val own = c.identityId?.let(UUID::fromString)
        val sameIdentity = own != null && own == e.subjectId
        val principal = access.links.entries.firstOrNull { it.key.principalId == c.principalId }?.value
        val same = if (on(OrderDefect.OWN_IDENTITY_ONLY)) sameIdentity || principal == e.subjectId
        else world.ownPerson(c, e)
        if (same || (on(OrderDefect.OWN_PERSON_LABEL_MATCH) && matchesPersonLabel(c, e))) {
            throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        }
    }

    private fun matchesPersonLabel(c: SecurityContext, entry: OrderEntry): Boolean {
        val subject = access.identities[entry.subjectId] ?: return false
        return subject.kind == IdentityKind.PERSON && subject.person == access.personOf(c)
    }

    private fun checkReason(e: OrderEntry, decision: OrderDecision) {
        if (decision != OrderDecision.RESUME && !on(OrderDefect.PRIVILEGE_DISCARD_REJECTED)) return
        val onlyExhausted = on(OrderDefect.RESUME_ONLY_RETRIES_EXHAUSTED) && e.reasonCode != "RETRIES_EXHAUSTED"
        val privilege = e.reasonCode == "PRIVILEGE_EXCEEDED" && !on(OrderDefect.PRIVILEGE_RESUME_ALLOWED)
        val barred = onlyExhausted || privilege ||
            (e.reasonCode == "SCOPE_VIOLATION" && !on(OrderDefect.SCOPE_RESUME_ALLOWED)) ||
            (e.superseded && !on(OrderDefect.SUPERSEDED_RESUME_ALLOWED))
        if (barred) throw rejectedByRule("PROVISIONING_RESUME_REJECTED")
    }

    private fun apply(e: OrderEntry, decision: OrderDecision) {
        val targets = if (on(OrderDefect.DECISION_CHANGES_OTHERS)) {
            world.orders.values.filter { it.targetId == e.targetId && it.state == e.state }
        } else {
            listOf(e)
        }
        for (t in targets) {
            if (decision != OrderDecision.RENEW && !on(OrderDefect.DECISION_KEEPS_VERSION)) t.version++
            when (decision) {
                OrderDecision.RESUME -> resume(t)
                OrderDecision.DISCARD -> if (!on(OrderDefect.DISCARD_KEEPS_STATE)) {
                    t.state = ProvisioningOrderState.DISCARDED
                }
                OrderDecision.RENEW -> renew(t)
            }
        }
    }

    private fun resume(e: OrderEntry) {
        if (!on(OrderDefect.RESUME_KEEPS_STATE)) e.state = ProvisioningOrderState.RECONCILING
        if (!on(OrderDefect.RESUME_KEEPS_ATTEMPTS)) {
            e.attempts = 0
            e.readRetries = 0
        }
    }

    private fun renew(e: OrderEntry) {
        if (on(OrderDefect.RENEW_CHANGES_OLD)) e.state = ProvisioningOrderState.PENDING
        if (on(OrderDefect.RENEW_NO_NEW_ORDER)) return
        val state = if (on(OrderDefect.RENEW_NEW_ORDER_NOT_PENDING)) ProvisioningOrderState.RETRYABLE
        else ProvisioningOrderState.PENDING
        val id = access.nextId()
        val created = OrderEntry(id, e.targetId, e.subjectId, state, 0, 0, null, false, true, access.now, world.startVersion,
            sourceTypeId = e.sourceTypeId)
        world.orders[created.id] = created
    }

    override fun resumeTarget(context: SecurityContext, targetId: String, commandId: String): ResumeResult =
        batches.resume(context, targetId, commandId)

    override fun releasableTargets(context: SecurityContext, identityId: UUID): ReleasableTargets =
        releases.list(context, identityId)

    override fun confirmAccountRelease(
        context: SecurityContext,
        identityId: UUID,
        targetIds: List<String>,
        commandId: String,
    ) = releases.confirm(context, identityId, targetIds, commandId)

    private companion object {
        /** Das höherwertige Wort vorzeichenlos, das niederwertige vorzeichenbehaftet. */
        val MIXED_ORDER: Comparator<OrderEntry> = Comparator { a, b ->
            java.lang.Long.compareUnsigned(a.id.mostSignificantBits, b.id.mostSignificantBits).takeIf { it != 0 }
                ?: a.id.leastSignificantBits.compareTo(b.id.leastSignificantBits)
        }

        const val READ = "provisioning.order.read"
        const val DECIDE = "provisioning.order.decide"
    }
}
