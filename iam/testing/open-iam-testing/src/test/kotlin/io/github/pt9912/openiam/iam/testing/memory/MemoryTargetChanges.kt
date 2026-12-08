package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ReleasedField
import io.github.pt9912.openiam.iam.api.TargetAdoptionPort
import io.github.pt9912.openiam.iam.api.TargetAdoptionView
import io.github.pt9912.openiam.iam.api.TargetChangeExpiry
import io.github.pt9912.openiam.iam.api.TargetChangeKind
import io.github.pt9912.openiam.iam.api.TargetChangeState
import io.github.pt9912.openiam.iam.api.TargetChangeView
import io.github.pt9912.openiam.iam.api.TargetDerivationState
import io.github.pt9912.openiam.iam.api.TargetDerivationView
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetMappingPort
import io.github.pt9912.openiam.iam.api.TargetMappingView
import io.github.pt9912.openiam.iam.testing.AccessFixture
import io.github.pt9912.openiam.iam.testing.FIXED_NOW
import io.github.pt9912.openiam.iam.testing.TargetConfigFixture
import java.time.Instant
import java.util.UUID

/** Der wirksame Stand eines Ziels im Speicher (SPEC-408 Nr. 2 c), Nr. 3). */
class TargetState(
    val autoAdoption: Boolean,
    var mappingVersion: Long = 0,
    var mapping: TargetMapping? = null,
    var adoptionVersion: Long = 0,
    var enabled: Boolean = false,
)

/** Eine Änderung der Zielkonfiguration im Speicher. */
class ChangeEntry(
    val id: UUID,
    val targetId: String,
    val kind: TargetChangeKind,
    val baseVersion: Long,
    val mapping: TargetMapping?,
    val requestedBy: ActorRecord,
    val requestedAt: Instant,
    var state: TargetChangeState,
    var decidedBy: ActorRecord?,
    var decidedAt: Instant?,
    var expiredBy: TargetChangeExpiry?,
    var version: Long,
)

/** Eine Neuableitung im Speicher; Fehleinträge führt das Testdouble nicht. */
class DerivationEntry(
    val id: UUID,
    val targetId: String,
    val changeId: UUID,
    val kind: TargetChangeKind,
    var state: TargetDerivationState,
    var version: Long,
)

/** Der Zustand der Testdoubles von Abbildung und Erstübernahme im Speicher, zugleich die Fixture des Aufrufers. */
class MemoryTargetWorld(val access: MemoryAccessWorld = MemoryAccessWorld()) :
    TargetConfigFixture, AccessFixture by access {
    val targets = LinkedHashMap<String, TargetState>()
    val changes = LinkedHashMap<UUID, ChangeEntry>()
    val derivations = LinkedHashMap<UUID, DerivationEntry>()

    override fun reset() {
        access.reset()
        targets.clear()
        changes.clear()
        derivations.clear()
    }

    override fun target(targetId: String, autoAdoption: Boolean) {
        targets[targetId] = TargetState(autoAdoption)
    }

    override fun mapping(n: Int): TargetMapping = TargetMapping(
        scope = emptyMap(),
        objects = listOf(
            ObjectMapping("identity", "user", AccountRule(AccountRule.Mode.ALL), Correlation("mail", "email"),
                "description"),
        ),
        entitlements = emptyList(),
        positiveList = listOf(TargetGrant("group", "g-$n")),
    )

    fun actorRecord(c: SecurityContext): ActorRecord {
        val identity = c.identityId?.let(UUID::fromString)
        val person = identity?.let { UUID.nameUUIDFromBytes("person/$it".toByteArray()) }
        return ActorRecord(c.issuer, c.principalId, identity, person)
    }
}

/** Eingespielte Verletzung von `TargetMappingPort` und `TargetAdoptionPort` (SPEC-408); ohne sie gilt der Vertrag. */
enum class TargetConfigDefect {
    PROPOSE_UNCHECKED,
    PROPOSE_EXISTENCE_BEFORE_PERMISSION,
    OTHER_KIND_PERMISSION_ACCEPTED,
    TENANT_IGNORED,
    REJECT_FOREIGN_TENANT,
    WITHDRAW_FOREIGN_TENANT,
    RESUME_FOREIGN_TENANT,
    DISABLE_FOREIGN_TENANT,
    APPROVE_CONDITION_BEFORE_PERMISSION,
    REJECT_CONDITION_BEFORE_PERMISSION,
    FOUR_EYES_BY_PERSON_LABEL,
    PROPOSE_NEEDS_IDENTITY,
    WITHDRAW_NEEDS_IDENTITY,
    DISABLE_NEEDS_IDENTITY,
    CONTENT_UNCHECKED,
    CONTENT_AFTER_VERSION,
    CONTENT_AFTER_PENDING,
    VERSION_UNCHECKED,
    VERSION_AFTER_PENDING,
    PENDING_UNCHECKED,
    PENDING_PER_KIND,
    PROPOSE_APPLIES,
    BASE_VERSION_ZERO,
    APPROVE_UNCHECKED,
    REJECT_UNCHECKED,
    APPROVE_EXISTENCE_BEFORE_PERMISSION,
    REJECT_EXISTENCE_BEFORE_PERMISSION,
    APPROVE_VERSION_UNCHECKED,
    REJECT_VERSION_UNCHECKED,
    WITHDRAW_VERSION_UNCHECKED,
    DECIDE_STATE_BEFORE_VERSION,
    WITHDRAW_STATE_BEFORE_VERSION,
    WITHDRAW_IGNORES_STATE,
    CHANGE_OF_OTHER_KIND_FOUND,
    APPROVE_IGNORES_STATE,
    REJECT_IGNORES_STATE,
    FOUR_EYES_UNCHECKED,
    FOUR_EYES_PRINCIPAL_ONLY,
    FOUR_EYES_BEFORE_STATE,
    FOUR_EYES_BEFORE_CONDITION,
    CONDITION_BEFORE_VERSION,
    NO_IDENTITY_ACCEPTED,
    REJECT_NO_IDENTITY_ACCEPTED,
    CONDITION_IGNORES_KIND,
    CONDITION_IGNORES_STATE,
    CONDITION_IGNORES_EVER_ACTIVE,
    APPROVE_KEEPS_STAND,
    APPROVE_VERSION_NOT_INCREMENTED,
    REJECT_APPLIES,
    APPROVE_CHANGES_OTHER_KIND,
    NO_DERIVATION,
    DERIVATION_OLDEST_RETURNED,
    MAPPING_CONTENT_CHANGED,
    REQUESTED_AT_EPOCH,
    REQUESTED_BY_WITHOUT_IDENTITY,
    ADOPT_RELEASED_FIELDS_NOT_EMPTY,
    DERIVATION_OF_OTHER_KIND,
    DERIVATION_AT_REJECT,
    WITHDRAW_UNCHECKED,
    WITHDRAW_EXISTENCE_BEFORE_PERMISSION,
    WITHDRAW_BY_PERSON,
    WITHDRAW_ANY_PRINCIPAL,
    WITHDRAW_AUTHOR_BEFORE_STATE,
    WITHDRAW_AUTHOR_BEFORE_VERSION,
    READ_UNCHECKED,
    READ_EXISTENCE_BEFORE_PERMISSION,
    OPEN_CHANGE_UNCHECKED,
    OPEN_CHANGE_EXISTENCE_BEFORE_PERMISSION,
    OPEN_CHANGE_OF_OTHER_KIND,
    OPEN_CHANGE_RETURNS_FINISHED,
    CHANGE_STARTS_AT_ZERO,
    CHANGE_VERSION_STAYS,
    SELF_REJECT_IS_BLOCKED,
    DERIVATION_LIMIT_BEFORE_PERMISSION,
    DERIVATION_LIMIT_AFTER_TARGET,
    DERIVATION_UNCHECKED,
    DERIVATION_EXISTENCE_BEFORE_PERMISSION,
    DERIVATION_READ_PROPOSE_DENIED,
    RESUME_UNCHECKED,
    RESUME_EXISTENCE_BEFORE_PERMISSION,
    RESUME_NEEDS_IDENTITY,
    RESUME_SUPERSEDED_ACCEPTED,
    RESUME_WITHOUT_FAILURES_ACCEPTED,
    RESUME_OF_OTHER_KIND_FOUND,
    DISABLE_UNCHECKED,
    DISABLE_ALLOWS_APPROVE_PERMISSION,
    DISABLE_KEEPS_ENABLED,
    DISABLE_KEEPS_VERSION,
    DISABLE_BUMPS_WHEN_OFF,
    DISABLE_KEEPS_PENDING,
    DISABLE_WHEN_OFF_KEEPS_PENDING,
    DISABLE_EXPIRES_MAPPING,
    DISABLE_KEEPS_DERIVATION,
    DISABLE_SUPERSEDES_MAPPING,
    DISABLE_EXISTENCE_BEFORE_PERMISSION,
}

/** Der Ablauf von Vorlegen, Entscheiden und Lesen, den beide Ports teilen (SPEC-408 Nr. 3 bis 7). */
internal class TargetChangeEngine(
    private val world: MemoryTargetWorld,
    private val defect: TargetConfigDefect?,
    command: CommandDefect?,
    private val paging: PageDefect?,
) {
    private val access get() = world.access
    private val commands = CommandGuard<Any>(command)

    private fun on(x: TargetConfigDefect) = defect == x

    private fun propose(kind: TargetChangeKind) =
        if (kind == TargetChangeKind.MAPPING) "provisioning.mapping.change" else "provisioning.adoption.configure"

    private fun approve(kind: TargetChangeKind) =
        if (kind == TargetChangeKind.MAPPING) "provisioning.mapping.approve" else "provisioning.adoption.approve"

    private fun other(kind: TargetChangeKind) =
        if (kind == TargetChangeKind.MAPPING) TargetChangeKind.AUTO_ADOPT else TargetChangeKind.MAPPING

    private fun has(c: SecurityContext, kind: TargetChangeKind, permission: String): Boolean {
        val otherPermissions = setOf(propose(other(kind)), approve(other(kind)))
        return permission in c.permissions ||
            (on(TargetConfigDefect.OTHER_KIND_PERMISSION_ACCEPTED) && c.permissions.any { it in otherPermissions })
    }

    private fun need(c: SecurityContext, kind: TargetChangeKind, permission: String, unchecked: TargetConfigDefect) {
        if (!on(unchecked) && !has(c, kind, permission)) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun needRead(c: SecurityContext, kind: TargetChangeKind, unchecked: TargetConfigDefect) {
        if (!on(unchecked) && !has(c, kind, propose(kind)) && !has(c, kind, approve(kind))) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
    }

    private fun inTenant(c: SecurityContext) = access.inTenantA(c) || on(TargetConfigDefect.TENANT_IGNORED)

    private fun inTenantFor(c: SecurityContext, own: TargetConfigDefect?) = inTenant(c) || (own != null && on(own))

    private fun known(c: SecurityContext, targetId: String) = inTenant(c) && targetId in world.targets

    private fun target(c: SecurityContext, targetId: String, own: TargetConfigDefect? = null): TargetState =
        if (inTenantFor(c, own)) world.targets[targetId] ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        else throw rejected(ErrorCode.OBJECT_NOT_FOUND)

    private fun base(t: TargetState, kind: TargetChangeKind) =
        if (kind == TargetChangeKind.MAPPING) t.mappingVersion else t.adoptionVersion

    private fun pendingOf(targetId: String, kind: TargetChangeKind) = world.changes.values.firstOrNull {
        it.targetId == targetId && it.state == TargetChangeState.PENDING &&
            (!on(TargetConfigDefect.PENDING_PER_KIND) || it.kind == kind)
    }

    fun propose(
        c: SecurityContext,
        kind: TargetChangeKind,
        targetId: String,
        mapping: TargetMapping?,
        expected: Long,
        commandId: String,
    ): UUID {
        if (on(TargetConfigDefect.PROPOSE_EXISTENCE_BEFORE_PERMISSION) && !known(c, targetId)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val permit = { need(c, kind, propose(kind), TargetConfigDefect.PROPOSE_UNCHECKED) }
        return commands.once(c, "propose-$kind", commandId, listOf(targetId, mapping, expected), permit) {
            create(c, kind, targetId, mapping, expected)
        } as UUID
    }

    private enum class Step { CONTENT, VERSION, PENDING, STATE, CONDITION, PERSON, AUTHOR }

    private fun proposalOrder(): List<Step> = when {
        on(TargetConfigDefect.CONTENT_AFTER_PENDING) -> listOf(Step.VERSION, Step.PENDING, Step.CONTENT)
        on(TargetConfigDefect.CONTENT_AFTER_VERSION) -> listOf(Step.VERSION, Step.CONTENT, Step.PENDING)
        on(TargetConfigDefect.VERSION_AFTER_PENDING) -> listOf(Step.CONTENT, Step.PENDING, Step.VERSION)
        else -> listOf(Step.CONTENT, Step.VERSION, Step.PENDING)
    }

    private fun checkContent(kind: TargetChangeKind, t: TargetState) {
        val refused = kind == TargetChangeKind.AUTO_ADOPT && !t.autoAdoption
        if (refused && !on(TargetConfigDefect.CONTENT_UNCHECKED)) {
            throw rejected(ErrorCode.CONNECTOR_CONFIGURATION_INVALID)
        }
    }

    private fun checkBase(expected: Long, base: Long) {
        if (expected != base && !on(TargetConfigDefect.VERSION_UNCHECKED)) {
            throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
        }
    }

    private fun checkPending(targetId: String, kind: TargetChangeKind) {
        if (!on(TargetConfigDefect.PENDING_UNCHECKED) && pendingOf(targetId, kind) != null) {
            throw rejectedByRule("TARGET_CHANGE_PENDING")
        }
    }

    private fun create(
        c: SecurityContext,
        kind: TargetChangeKind,
        targetId: String,
        mapping: TargetMapping?,
        expected: Long,
    ): UUID {
        if (on(TargetConfigDefect.PROPOSE_NEEDS_IDENTITY)) condition(c)
        val t = target(c, targetId)
        val base = base(t, kind)
        for (step in proposalOrder()) {
            when (step) {
                Step.CONTENT -> checkContent(kind, t)
                Step.VERSION -> checkBase(expected, base)
                else -> checkPending(targetId, kind)
            }
        }
        val entry = ChangeEntry(
            access.nextId(), targetId, kind, if (on(TargetConfigDefect.BASE_VERSION_ZERO)) 0 else base, mapping,
            requester(c), if (on(TargetConfigDefect.REQUESTED_AT_EPOCH)) Instant.EPOCH else access.now,
            TargetChangeState.PENDING, null, null, null, if (on(TargetConfigDefect.CHANGE_STARTS_AT_ZERO)) 0 else 1,
        )
        world.changes[entry.id] = entry
        if (on(TargetConfigDefect.PROPOSE_APPLIES)) applyStand(entry, t)
        return entry.id
    }

    private fun requester(c: SecurityContext): ActorRecord {
        val record = world.actorRecord(c)
        return if (on(TargetConfigDefect.REQUESTED_BY_WITHOUT_IDENTITY)) ActorRecord(record.issuer, record.principalId)
        else record
    }

    private fun load(
        c: SecurityContext,
        kind: TargetChangeKind,
        changeId: UUID,
        own: TargetConfigDefect?,
    ): ChangeEntry {
        val entry = world.changes[changeId]
        val visible = inTenantFor(c, own) && entry != null &&
            (entry.kind == kind || on(TargetConfigDefect.CHANGE_OF_OTHER_KIND_FOUND))
        return if (visible) entry else throw rejected(ErrorCode.OBJECT_NOT_FOUND)
    }

    fun decide(
        c: SecurityContext,
        kind: TargetChangeKind,
        changeId: UUID,
        expected: Long,
        commandId: String,
        approve: Boolean,
    ) {
        val early = if (approve) TargetConfigDefect.APPROVE_EXISTENCE_BEFORE_PERMISSION
        else TargetConfigDefect.REJECT_EXISTENCE_BEFORE_PERMISSION
        if (on(early) && !(inTenant(c) && world.changes[changeId]?.kind == kind)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val early2 = if (approve) TargetConfigDefect.APPROVE_CONDITION_BEFORE_PERMISSION
        else TargetConfigDefect.REJECT_CONDITION_BEFORE_PERMISSION
        if (on(early2) && c.identityId == null) throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        val unchecked = if (approve) TargetConfigDefect.APPROVE_UNCHECKED else TargetConfigDefect.REJECT_UNCHECKED
        val permit = { need(c, kind, approve(kind), unchecked) }
        val op = if (approve) "approve-$kind" else "reject-$kind"
        commands.once(c, op, commandId, listOf(changeId, expected), permit) {
            decided(c, kind, changeId, expected, approve)
            Unit
        }
    }

    private fun decideOrder(): List<Step> = when {
        on(TargetConfigDefect.DECIDE_STATE_BEFORE_VERSION) ->
            listOf(Step.STATE, Step.VERSION, Step.CONDITION, Step.PERSON)
        on(TargetConfigDefect.FOUR_EYES_BEFORE_STATE) ->
            listOf(Step.VERSION, Step.CONDITION, Step.PERSON, Step.STATE)
        on(TargetConfigDefect.CONDITION_BEFORE_VERSION) ->
            listOf(Step.CONDITION, Step.VERSION, Step.STATE, Step.PERSON)
        on(TargetConfigDefect.FOUR_EYES_BEFORE_CONDITION) ->
            listOf(Step.VERSION, Step.STATE, Step.PERSON, Step.CONDITION)
        else -> listOf(Step.VERSION, Step.STATE, Step.CONDITION, Step.PERSON)
    }

    private fun checkChangeVersion(change: ChangeEntry, expected: Long, skipped: Boolean) {
        if (expected != change.version && !skipped) throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
    }

    private fun checkChangeState(change: ChangeEntry, ignored: Boolean) {
        if (change.state != TargetChangeState.PENDING && !ignored) throw rejectedByRule("TARGET_CHANGE_STATE_INVALID")
    }

    private fun decided(c: SecurityContext, kind: TargetChangeKind, changeId: UUID, expected: Long, approve: Boolean) {
        val change = load(c, kind, changeId, if (approve) null else TargetConfigDefect.REJECT_FOREIGN_TENANT)
        val skipsVersion = if (approve) on(TargetConfigDefect.APPROVE_VERSION_UNCHECKED)
        else on(TargetConfigDefect.REJECT_VERSION_UNCHECKED)
        val ignoresState = if (approve) on(TargetConfigDefect.APPROVE_IGNORES_STATE)
        else on(TargetConfigDefect.REJECT_IGNORES_STATE)
        for (step in decideOrder()) {
            when (step) {
                Step.VERSION -> checkChangeVersion(change, expected, skipsVersion)
                Step.STATE -> checkChangeState(change, ignoresState)
                Step.CONDITION -> if (approve || !on(TargetConfigDefect.REJECT_NO_IDENTITY_ACCEPTED)) condition(c)
                else -> if (approve || on(TargetConfigDefect.SELF_REJECT_IS_BLOCKED)) fourEyes(c, change)
            }
        }
        finishDecision(c, change, approve)
    }

    private fun finishDecision(c: SecurityContext, change: ChangeEntry, approve: Boolean) {
        if (!on(TargetConfigDefect.CHANGE_VERSION_STAYS)) change.version++
        change.decidedBy = world.actorRecord(c)
        change.decidedAt = access.now
        if (approve) {
            change.state = TargetChangeState.APPLIED
            applyApproval(change, target(c, change.targetId))
            return
        }
        change.state = TargetChangeState.REJECTED
        if (on(TargetConfigDefect.REJECT_APPLIES)) applyStand(change, target(c, change.targetId))
        if (on(TargetConfigDefect.DERIVATION_AT_REJECT)) startDerivation(change)
    }

    /** SPEC-348 Nr. 2: dem Principal ist eine Identität zugeordnet, `ACTIVE`, einmal `ACTIVE` gewesen, von der Art `PERSON`. */
    private fun condition(c: SecurityContext) {
        val own = c.identityId?.let(UUID::fromString)
        if (own == null) {
            if (on(TargetConfigDefect.NO_IDENTITY_ACCEPTED)) return
            throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        val seed = access.identities[own] ?: throw rejected(ErrorCode.ACCESS_DENIED)
        val active = seed.assignable || on(TargetConfigDefect.CONDITION_IGNORES_STATE)
        val ever = seed.everActive || on(TargetConfigDefect.CONDITION_IGNORES_EVER_ACTIVE)
        val person = seed.kind == IdentityKind.PERSON || on(TargetConfigDefect.CONDITION_IGNORES_KIND)
        if (!active || !ever || !person) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun fourEyes(c: SecurityContext, change: ChangeEntry) {
        if (on(TargetConfigDefect.FOUR_EYES_UNCHECKED)) return
        val by = change.requestedBy
        if (by.issuer == c.issuer && by.principalId == c.principalId) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        if (on(TargetConfigDefect.FOUR_EYES_PRINCIPAL_ONLY)) return
        val own = world.actorRecord(c).personId
        if (own != null && own == by.personId) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        val label = access.personOf(c)
        val proposer = by.identityId?.let { access.identities[it]?.person }
        if (on(TargetConfigDefect.FOUR_EYES_BY_PERSON_LABEL) && label != null && label == proposer) {
            throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        }
    }

    private fun applyApproval(change: ChangeEntry, t: TargetState) {
        if (!on(TargetConfigDefect.APPROVE_KEEPS_STAND)) applyStand(change, t)
        if (on(TargetConfigDefect.APPROVE_CHANGES_OTHER_KIND)) {
            if (change.kind == TargetChangeKind.MAPPING) t.adoptionVersion++ else t.mappingVersion++
        }
        if (!on(TargetConfigDefect.NO_DERIVATION)) startDerivation(change)
    }

    private fun applyStand(change: ChangeEntry, t: TargetState) {
        val step = if (on(TargetConfigDefect.APPROVE_VERSION_NOT_INCREMENTED)) 0 else 1
        if (change.kind == TargetChangeKind.MAPPING) {
            t.mapping = if (on(TargetConfigDefect.MAPPING_CONTENT_CHANGED)) world.mapping(1) else change.mapping
            t.mappingVersion = change.baseVersion + step
        } else {
            t.enabled = true
            t.adoptionVersion = change.baseVersion + step
        }
    }

    private fun startDerivation(change: ChangeEntry) {
        world.derivations.values.filter { it.targetId == change.targetId && it.kind == change.kind }
            .forEach { it.state = TargetDerivationState.SUPERSEDED }
        val entry = DerivationEntry(access.nextId(), change.targetId, change.id, change.kind,
            TargetDerivationState.RUNNING, 1)
        world.derivations[entry.id] = entry
    }

    fun withdraw(c: SecurityContext, kind: TargetChangeKind, changeId: UUID, expected: Long, commandId: String) {
        if (on(TargetConfigDefect.WITHDRAW_EXISTENCE_BEFORE_PERMISSION) &&
            !(inTenant(c) && world.changes[changeId]?.kind == kind)) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        val permit = { need(c, kind, propose(kind), TargetConfigDefect.WITHDRAW_UNCHECKED) }
        commands.once(c, "withdraw-$kind", commandId, listOf(changeId, expected), permit) {
            withdrawn(c, kind, changeId, expected)
            Unit
        }
    }

    private fun withdrawOrder(): List<Step> = when {
        on(TargetConfigDefect.WITHDRAW_AUTHOR_BEFORE_STATE) -> listOf(Step.VERSION, Step.AUTHOR, Step.STATE)
        on(TargetConfigDefect.WITHDRAW_AUTHOR_BEFORE_VERSION) -> listOf(Step.AUTHOR, Step.VERSION, Step.STATE)
        on(TargetConfigDefect.WITHDRAW_STATE_BEFORE_VERSION) -> listOf(Step.STATE, Step.VERSION, Step.AUTHOR)
        else -> listOf(Step.VERSION, Step.STATE, Step.AUTHOR)
    }

    private fun checkAuthor(c: SecurityContext, change: ChangeEntry) {
        val by = change.requestedBy
        val samePrincipal = by.issuer == c.issuer && by.principalId == c.principalId
        val samePerson = on(TargetConfigDefect.WITHDRAW_BY_PERSON) && by.personId != null &&
            by.personId == world.actorRecord(c).personId
        if (!samePrincipal && !samePerson && !on(TargetConfigDefect.WITHDRAW_ANY_PRINCIPAL)) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
    }

    private fun withdrawn(c: SecurityContext, kind: TargetChangeKind, changeId: UUID, expected: Long) {
        if (on(TargetConfigDefect.WITHDRAW_NEEDS_IDENTITY)) condition(c)
        val change = load(c, kind, changeId, TargetConfigDefect.WITHDRAW_FOREIGN_TENANT)
        for (step in withdrawOrder()) {
            when (step) {
                Step.VERSION -> checkChangeVersion(change, expected, on(TargetConfigDefect.WITHDRAW_VERSION_UNCHECKED))
                Step.STATE -> checkChangeState(change, on(TargetConfigDefect.WITHDRAW_IGNORES_STATE))
                else -> checkAuthor(c, change)
            }
        }
        if (!on(TargetConfigDefect.CHANGE_VERSION_STAYS)) change.version++
        change.state = TargetChangeState.WITHDRAWN
    }

    fun state(c: SecurityContext, kind: TargetChangeKind, targetId: String): TargetState {
        if (on(TargetConfigDefect.READ_EXISTENCE_BEFORE_PERMISSION) && !known(c, targetId)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        needRead(c, kind, TargetConfigDefect.READ_UNCHECKED)
        return target(c, targetId)
    }

    fun openChange(c: SecurityContext, kind: TargetChangeKind, targetId: String): TargetChangeView? {
        if (on(TargetConfigDefect.OPEN_CHANGE_EXISTENCE_BEFORE_PERMISSION) && !known(c, targetId)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        needRead(c, kind, TargetConfigDefect.OPEN_CHANGE_UNCHECKED)
        target(c, targetId)
        val any = on(TargetConfigDefect.OPEN_CHANGE_OF_OTHER_KIND)
        val relevant = world.changes.values.filter { it.targetId == targetId && (any || it.kind == kind) }
        val pending = relevant.firstOrNull { it.state == TargetChangeState.PENDING }
        return (pending ?: relevant.lastOrNull().takeIf { on(TargetConfigDefect.OPEN_CHANGE_RETURNS_FINISHED) })
            ?.let(::view)
    }

    private fun released(e: ChangeEntry) =
        if (e.kind == TargetChangeKind.AUTO_ADOPT && on(TargetConfigDefect.ADOPT_RELEASED_FIELDS_NOT_EMPTY)) {
            listOf(ReleasedField("identity", "mail", true))
        } else {
            emptyList()
        }

    private fun view(e: ChangeEntry) = TargetChangeView(
        e.id, e.targetId, e.kind, e.baseVersion, e.mapping, released(e), e.requestedBy, e.requestedAt, e.state,
        e.decidedBy, e.decidedAt, e.expiredBy, e.version,
    )

    fun derivation(c: SecurityContext, kind: TargetChangeKind, targetId: String, limit: Int?): TargetDerivationView? {
        if (on(TargetConfigDefect.DERIVATION_EXISTENCE_BEFORE_PERMISSION) && !known(c, targetId)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val readable = !(on(TargetConfigDefect.DERIVATION_READ_PROPOSE_DENIED) && !has(c, kind, approve(kind)))
        if (!readable) throw rejected(ErrorCode.ACCESS_DENIED)
        if (on(TargetConfigDefect.DERIVATION_LIMIT_BEFORE_PERMISSION)) limitRulesOf(paging).validate(limit)
        needRead(c, kind, TargetConfigDefect.DERIVATION_UNCHECKED)
        if (on(TargetConfigDefect.DERIVATION_LIMIT_AFTER_TARGET)) target(c, targetId)
        limitRulesOf(paging).validate(limit)
        target(c, targetId)
        val any = on(TargetConfigDefect.DERIVATION_OF_OTHER_KIND)
        val own = world.derivations.values.filter { it.targetId == targetId && (any || it.kind == kind) }
        val chosen = if (on(TargetConfigDefect.DERIVATION_OLDEST_RETURNED)) own.firstOrNull() else own.lastOrNull()
        return chosen?.let {
            TargetDerivationView(it.id, it.changeId, it.kind, it.version, it.state, 0, emptyList(), false, null)
        }
    }

    fun resume(c: SecurityContext, kind: TargetChangeKind, derivationId: UUID, commandId: String) {
        if (on(TargetConfigDefect.RESUME_EXISTENCE_BEFORE_PERMISSION) && derivationId !in world.derivations) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val permit = { need(c, kind, approve(kind), TargetConfigDefect.RESUME_UNCHECKED) }
        commands.once(c, "resume-$kind", commandId, derivationId, permit) {
            val entry = world.derivations[derivationId]
            val visible = inTenantFor(c, TargetConfigDefect.RESUME_FOREIGN_TENANT) && entry != null &&
                (entry.kind == kind || on(TargetConfigDefect.RESUME_OF_OTHER_KIND_FOUND))
            if (!visible) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            if (on(TargetConfigDefect.RESUME_NEEDS_IDENTITY)) condition(c)
            val superseded = entry.state == TargetDerivationState.SUPERSEDED
            if (!(superseded && on(TargetConfigDefect.RESUME_SUPERSEDED_ACCEPTED)) &&
                !on(TargetConfigDefect.RESUME_WITHOUT_FAILURES_ACCEPTED)) {
                throw rejectedByRule("TARGET_CHANGE_STATE_INVALID")
            }
            Unit
        }
    }

    fun disable(c: SecurityContext, targetId: String, commandId: String) {
        if (on(TargetConfigDefect.DISABLE_EXISTENCE_BEFORE_PERMISSION) && !known(c, targetId)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val permit = {
            val kind = TargetChangeKind.AUTO_ADOPT
            val alsoApprove = on(TargetConfigDefect.DISABLE_ALLOWS_APPROVE_PERMISSION) &&
                approve(kind) in c.permissions
            if (!on(TargetConfigDefect.DISABLE_UNCHECKED) && !alsoApprove && propose(kind) !in c.permissions) {
                throw rejected(ErrorCode.ACCESS_DENIED)
            }
        }
        commands.once(c, "disable", commandId, targetId, permit) {
            if (on(TargetConfigDefect.DISABLE_NEEDS_IDENTITY)) condition(c)
            val t = target(c, targetId, TargetConfigDefect.DISABLE_FOREIGN_TENANT)
            disabled(t, targetId)
            Unit
        }
    }

    private fun disabled(t: TargetState, targetId: String) {
        val wasOn = t.enabled
        if (!on(TargetConfigDefect.DISABLE_KEEPS_ENABLED)) t.enabled = false
        if ((wasOn || on(TargetConfigDefect.DISABLE_BUMPS_WHEN_OFF)) && !on(TargetConfigDefect.DISABLE_KEEPS_VERSION)) {
            t.adoptionVersion++
        }
        world.changes.values.filter { it.targetId == targetId && it.state == TargetChangeState.PENDING }
            .filter { expiresWithDisable(it, wasOn) }.forEach {
                it.state = TargetChangeState.EXPIRED
                it.expiredBy = TargetChangeExpiry.DISABLE
                if (!on(TargetConfigDefect.CHANGE_VERSION_STAYS)) it.version++
            }
        if (on(TargetConfigDefect.DISABLE_KEEPS_DERIVATION)) return
        world.derivations.values.filter { it.targetId == targetId }.filter(::supersededByDisable)
            .forEach { it.state = TargetDerivationState.SUPERSEDED }
    }

    private fun expiresWithDisable(e: ChangeEntry, wasOn: Boolean) = if (e.kind == TargetChangeKind.AUTO_ADOPT) {
        !on(TargetConfigDefect.DISABLE_KEEPS_PENDING) && (wasOn || !on(TargetConfigDefect.DISABLE_WHEN_OFF_KEEPS_PENDING))
    } else {
        on(TargetConfigDefect.DISABLE_EXPIRES_MAPPING)
    }

    private fun supersededByDisable(d: DerivationEntry) =
        d.kind == TargetChangeKind.AUTO_ADOPT || on(TargetConfigDefect.DISABLE_SUPERSEDES_MAPPING)
}

/** `TargetMappingPort` im Speicher nach SPEC-408. */
internal class MemoryTargetMapping(private val engine: TargetChangeEngine) : TargetMappingPort {
    private val kind = TargetChangeKind.MAPPING

    override fun read(context: SecurityContext, targetId: String): TargetMappingView =
        engine.state(context, kind, targetId).let { TargetMappingView(it.mappingVersion, it.mapping) }

    override fun openChange(context: SecurityContext, targetId: String) = engine.openChange(context, kind, targetId)

    override fun readDerivation(context: SecurityContext, targetId: String, cursor: String?, limit: Int?) =
        engine.derivation(context, kind, targetId, limit)

    override fun proposeMapping(
        context: SecurityContext,
        targetId: String,
        mapping: TargetMapping,
        expectedVersion: Long,
        commandId: String,
    ): UUID = engine.propose(context, kind, targetId, mapping, expectedVersion, commandId)

    override fun approve(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        engine.decide(context, kind, changeId, expectedVersion, commandId, approve = true)

    override fun reject(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        engine.decide(context, kind, changeId, expectedVersion, commandId, approve = false)

    override fun withdraw(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        engine.withdraw(context, kind, changeId, expectedVersion, commandId)

    override fun resumeDerivation(context: SecurityContext, derivationId: UUID, commandId: String) =
        engine.resume(context, kind, derivationId, commandId)
}

/** `TargetAdoptionPort` im Speicher nach SPEC-408. */
internal class MemoryTargetAdoption(private val engine: TargetChangeEngine) : TargetAdoptionPort {
    private val kind = TargetChangeKind.AUTO_ADOPT

    override fun read(context: SecurityContext, targetId: String): TargetAdoptionView =
        engine.state(context, kind, targetId).let { TargetAdoptionView(it.adoptionVersion, it.enabled) }

    override fun openChange(context: SecurityContext, targetId: String) = engine.openChange(context, kind, targetId)

    override fun readDerivation(context: SecurityContext, targetId: String, cursor: String?, limit: Int?) =
        engine.derivation(context, kind, targetId, limit)

    override fun proposeAutomaticAdoption(
        context: SecurityContext,
        targetId: String,
        expectedVersion: Long,
        commandId: String,
    ): UUID = engine.propose(context, kind, targetId, null, expectedVersion, commandId)

    override fun disableAutomaticAdoption(context: SecurityContext, targetId: String, commandId: String) =
        engine.disable(context, targetId, commandId)

    override fun approve(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        engine.decide(context, kind, changeId, expectedVersion, commandId, approve = true)

    override fun reject(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        engine.decide(context, kind, changeId, expectedVersion, commandId, approve = false)

    override fun withdraw(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        engine.withdraw(context, kind, changeId, expectedVersion, commandId)

    override fun resumeDerivation(context: SecurityContext, derivationId: UUID, commandId: String) =
        engine.resume(context, kind, derivationId, commandId)
}
