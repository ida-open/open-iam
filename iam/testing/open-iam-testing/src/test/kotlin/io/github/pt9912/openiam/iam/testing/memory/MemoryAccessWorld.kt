package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.iam.api.AccessOfferDefinition
import io.github.pt9912.openiam.iam.api.AccessOfferView
import io.github.pt9912.openiam.iam.api.AssignmentEndReason
import io.github.pt9912.openiam.iam.api.AssignmentOrigin
import io.github.pt9912.openiam.iam.api.AssignmentOriginKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RoleDefinition
import io.github.pt9912.openiam.iam.api.RoleView
import io.github.pt9912.openiam.iam.testing.AccessFixture
import io.github.pt9912.openiam.iam.testing.AssignmentRecord
import io.github.pt9912.openiam.iam.testing.AccessRelation
import io.github.pt9912.openiam.iam.testing.FIXED_NOW
import io.github.pt9912.openiam.iam.testing.GrantRecord
import io.github.pt9912.openiam.iam.testing.IdentitySeed
import io.github.pt9912.openiam.iam.testing.ResourceRef
import java.time.Instant
import java.util.UUID

/** Ein Objekt mit Definition [def] und `version`. */
class Stored<D>(val id: UUID, var def: D, var version: Long)

/** Eine Zuweisung im Speicher. */
class AssignmentEntry(
    val id: UUID,
    val identityId: UUID,
    val roleId: UUID,
    val validFrom: Instant,
    val validTo: Instant?,
    var state: AssignmentState,
    var endReason: AssignmentEndReason?,
    val origin: AssignmentOrigin,
    var version: Long,
    var relationPresent: Boolean = state == AssignmentState.ACTIVE,
)

/** Ein Zugriff im Speicher. */
class GrantEntry(
    val id: UUID,
    val identityId: UUID,
    val relationTypeId: String,
    val targetId: UUID,
    val offerId: UUID?,
    val validFrom: Instant,
    val validTo: Instant?,
    var state: AssignmentState,
    var endReason: String?,
    var version: Long,
    var relationPresent: Boolean = state == AssignmentState.ACTIVE,
)

/** Der Zustand der Testdoubles von Zugriff und Rollen im Speicher; zugleich die Fixture des Aufrufers. */
class MemoryAccessWorld private constructor(internal val tenantId: TenantId, private val clock: ClockState) :
    AccessFixture {
    private class ClockState(var now: Instant = FIXED_NOW)

    constructor() : this(ContractTenants.A, ClockState())

    private var otherTenant: MemoryAccessWorld? = null
    private val rights = HashSet<Pair<Actor, Pair<String, ResourceRef>>>()
    internal val effects = MemoryAccessEffects(tenantId)
    internal val recalculation = MemoryRoleRecalculation(this)

    override fun forTenant(tenantId: String): MemoryAccessWorld {
        if (tenantId == this.tenantId.value || recalculation.defect == RoleRecalculationDefect.READS_FOREIGN_QUEUE) {
            return this
        }
        require(this.tenantId == ContractTenants.A && tenantId == ContractTenants.B.value)
        return otherTenant ?: MemoryAccessWorld(ContractTenants.B, clock).also { otherTenant = it }
    }

    override fun allow(actor: Actor, action: String, on: ResourceRef) {
        rights += actor to (action to on)
    }

    internal fun allowsObject(actor: Actor, action: String, id: UUID? = null) =
        rights.any { (principal, right) ->
            val (grantedAction, target) = right
            principal == actor && grantedAction == action && target is ResourceRef.Object &&
                (id == null || target.id == id)
        }

    internal fun allowsObject(actor: Actor, action: String, id: UUID) =
        actor to (action to ResourceRef.Object(id)) in rights

    internal fun allowsRelation(
        actor: Actor,
        action: String,
        relation: ResourceRef.Relation,
        matches: (ResourceRef.Relation, ResourceRef.Relation) -> Boolean,
    ) = rights.any { (principal, right) ->
        val (grantedAction, target) = right
        principal == actor && grantedAction == action && target is ResourceRef.Relation && matches(target, relation)
    }

    val now: Instant get() = clock.now
    val identities = LinkedHashMap<UUID, IdentitySeed>()
    val links = HashMap<Actor, UUID>()
    val roles = LinkedHashMap<UUID, Stored<RoleDefinition>>()
    val offers = LinkedHashMap<UUID, Stored<AccessOfferDefinition>>()
    val relations = LinkedHashMap<String, AccessRelation>()
    internal val existingRelations = LinkedHashMap<ResourceRef.Relation, UUID>()
    val grants = LinkedHashMap<UUID, GrantEntry>()
    val assignments = LinkedHashMap<UUID, AssignmentEntry>()
    private var sequence = 0L

    /**
     * Die Kennungen fallen mit dem Anlegen, und jede dritte trägt das höchste Bit: Weder die Reihenfolge des Anlegens
     * noch die vorzeichenbehaftete Ordnung ist die aufsteigende der Bytefolge.
     */
    fun nextId(): UUID {
        val high = if (sequence % 3 == 0L) Long.MIN_VALUE else 0L
        val base = if (tenantId == ContractTenants.A) 0x7FFF_FFFFL else 0x6FFF_FFFFL
        return UUID(high, base - sequence++)
    }

    override fun setNow(at: Instant) {
        clock.now = at
    }

    override fun reset() {
        sequence = 0
        clock.now = FIXED_NOW
        identities.clear()
        links.clear()
        roles.clear()
        offers.clear()
        relations.clear()
        existingRelations.clear()
        grants.clear()
        assignments.clear()
        rights.clear()
        effects.reset()
        recalculation.reset()
        otherTenant?.reset()
    }

    override fun identity(seed: IdentitySeed) {
        identities[seed.identityId] = seed
    }

    override fun link(actor: Actor, identityId: UUID) {
        links[actor] = identityId
    }

    override fun role(definition: RoleDefinition): RoleView {
        val stored = Stored(nextId(), definition, 1L)
        roles[stored.id] = stored
        return RoleView(stored.id, definition, stored.version)
    }

    override fun declareRelation(relation: AccessRelation) {
        relations[relation.relationTypeId] = relation
    }

    fun addExistingRelation(relation: ResourceRef.Relation) {
        require(relation.sourceId in identities && relation.relationTypeId in relations)
        existingRelations.getOrPut(relation, ::nextId)
    }

    override fun offer(definition: AccessOfferDefinition): AccessOfferView {
        val stored = Stored(nextId(), definition, 1L)
        offers[stored.id] = stored
        return AccessOfferView(stored.id, definition, stored.version)
    }

    override fun grant(
        identityId: UUID,
        relationTypeId: String,
        targetId: UUID,
        validFrom: Instant?,
        validTo: Instant?,
    ): UUID {
        val from = validFrom ?: now
        val scheduled = from.isAfter(now) || identities[identityId]?.everActive == false
        val state = if (scheduled) AssignmentState.SCHEDULED else AssignmentState.ACTIVE
        val offerId = offers.values.singleOrNull { it.def.relationTypeId == relationTypeId }?.id
        val entry = GrantEntry(nextId(), identityId, relationTypeId, targetId, offerId, from, validTo, state, null, 1L)
        grants[entry.id] = entry
        return entry.id
    }

    override fun assignment(identityId: UUID, roleId: UUID, validFrom: Instant?): UUID {
        val start = validFrom ?: now
        val state = if (start.isAfter(now)) AssignmentState.SCHEDULED else AssignmentState.ACTIVE
        val origin = AssignmentOrigin(
            AssignmentOriginKind.DIRECT, Actor("fixture", "fixture"), null, null, null, null, null,
            CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("fixture", "fixture"))), emptyList(),
        )
        val entry = AssignmentEntry(nextId(), identityId, roleId, start, null, state, null, origin, 1L)
        assignments[entry.id] = entry
        return entry.id
    }

    override fun endAssignment(assignmentId: UUID) {
        assignments[assignmentId]?.let {
            it.state = AssignmentState.ENDED
            it.relationPresent = false
            it.endReason = AssignmentEndReason.REVOKED
            it.version++
        }
    }

    override fun grantRecord(grantId: UUID): GrantRecord? =
        grants[grantId]?.let { GrantRecord(it.state, it.endReason, it.version) }

    override fun assignmentRecord(assignmentId: UUID) = assignments[assignmentId]?.let {
        AssignmentRecord(it.state, it.endReason, it.version)
    }

    override fun relationExists(relation: ResourceRef.Relation): Boolean =
        relation in existingRelations || if (relation.relationTypeId == "role_assignment") {
            assignments.values.any {
                it.roleId == relation.sourceId && it.identityId == relation.targetId && it.relationPresent
            }
        } else {
            grants.values.any {
                it.identityId == relation.sourceId && it.relationTypeId == relation.relationTypeId &&
                    it.targetId == relation.targetId && it.relationPresent
            }
        }

    override fun auditEvents() = effects.audit.toList()
    override fun outbox() = effects.outbox.toList()
    override fun pendingRoleRecalculationJobs() = recalculation.pending()

    /** Die Person der Identität des Principals im Mandanten A; `null`, wenn ihm keine Identität zugeordnet ist. */
    fun personOf(actor: Actor): String? = links[actor]?.let { identities[it]?.person }

    fun actorOf(context: SecurityContext) = Actor(context.issuer, context.principalId)

    /** Hält bei einer PERSON-Identität den Principal und die Identität als ihre eigene Person fest (SPEC-348). */
    fun actorRecord(context: SecurityContext): ActorRecord {
        val identityId = context.identityId?.let(UUID::fromString)
        val personId = identityId?.takeIf { identities[it]?.kind == IdentityKind.PERSON }
        return ActorRecord(context.issuer, context.principalId, identityId, personId)
    }

    /** Die Person des Aufrufers nach seiner Identität im Kontext (SPEC-348 Nr. 5). */
    fun personOf(context: SecurityContext): String? =
        context.identityId?.let { identities[UUID.fromString(it)]?.person }

    fun inTenantA(context: SecurityContext) = context.tenantId == ContractTenants.A.value
}

/** Abweisung mit dem Code [code]; [specCode] nennt den Code der Spezifikation, wo `ErrorCode` ihn nicht führt. */
internal fun rejected(code: ErrorCode, specCode: String = code.name): BlfException = BlfException(code, specCode)

/** Abweisung mit einem Code, den `ErrorCode` noch nicht führt (SPEC-314 Nr. 8 b)): [specCode] steht in der Meldung. */
internal fun rejectedByRule(specCode: String): BlfException = BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, specCode)
