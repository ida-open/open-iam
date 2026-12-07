package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.iam.api.AccessOfferDefinition
import io.github.pt9912.openiam.iam.api.AccessOfferView
import io.github.pt9912.openiam.iam.api.AssignmentEndReason
import io.github.pt9912.openiam.iam.api.AssignmentOrigin
import io.github.pt9912.openiam.iam.api.AssignmentOriginKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.RoleDefinition
import io.github.pt9912.openiam.iam.api.RoleView
import io.github.pt9912.openiam.iam.testing.AccessFixture
import io.github.pt9912.openiam.iam.testing.AccessRelation
import io.github.pt9912.openiam.iam.testing.FIXED_NOW
import io.github.pt9912.openiam.iam.testing.GrantRecord
import io.github.pt9912.openiam.iam.testing.IdentitySeed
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
)

/** Ein Zugriff im Speicher. */
class GrantEntry(
    val id: UUID,
    val identityId: UUID,
    val relationTypeId: String,
    val targetId: UUID,
    var state: AssignmentState,
    var endReason: String?,
    var version: Long,
)

/** Der Zustand der Testdoubles von Zugriff und Rollen im Speicher; zugleich die Fixture des Aufrufers. */
class MemoryAccessWorld : AccessFixture {
    var now: Instant = FIXED_NOW
        private set
    val identities = LinkedHashMap<UUID, IdentitySeed>()
    val links = HashMap<Actor, UUID>()
    val roles = LinkedHashMap<UUID, Stored<RoleDefinition>>()
    val offers = LinkedHashMap<UUID, Stored<AccessOfferDefinition>>()
    val relations = LinkedHashMap<String, AccessRelation>()
    val grants = LinkedHashMap<UUID, GrantEntry>()
    val assignments = LinkedHashMap<UUID, AssignmentEntry>()
    private var sequence = 0L

    /**
     * Die Kennungen fallen mit dem Anlegen, und jede dritte trägt das höchste Bit: Weder die Reihenfolge des Anlegens
     * noch die vorzeichenbehaftete Ordnung ist die aufsteigende der Bytefolge.
     */
    fun nextId(): UUID {
        val high = if (sequence % 3 == 0L) Long.MIN_VALUE else 0L
        return UUID(high, 0x7FFF_FFFFL - sequence++)
    }

    override fun setNow(at: Instant) {
        now = at
    }

    override fun reset() {
        sequence = 0
        now = FIXED_NOW
        identities.clear()
        links.clear()
        roles.clear()
        offers.clear()
        relations.clear()
        grants.clear()
        assignments.clear()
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

    override fun offer(definition: AccessOfferDefinition): AccessOfferView {
        val stored = Stored(nextId(), definition, 1L)
        offers[stored.id] = stored
        return AccessOfferView(stored.id, definition, stored.version)
    }

    override fun grant(identityId: UUID, relationTypeId: String, targetId: UUID, validFrom: Instant?): UUID {
        val state = if (validFrom != null && validFrom.isAfter(now)) AssignmentState.SCHEDULED
        else AssignmentState.ACTIVE
        val entry = GrantEntry(nextId(), identityId, relationTypeId, targetId, state, null, 1L)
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
            it.endReason = AssignmentEndReason.REVOKED
            it.version++
        }
    }

    override fun grantRecord(grantId: UUID): GrantRecord? =
        grants[grantId]?.let { GrantRecord(it.state, it.endReason, it.version) }

    /** Die Person der Identität des Principals im Mandanten A; `null`, wenn ihm keine Identität zugeordnet ist. */
    fun personOf(actor: Actor): String? = links[actor]?.let { identities[it]?.person }

    fun actorOf(context: SecurityContext) = Actor(context.issuer, context.principalId)

    /** Die Person des Aufrufers nach seiner Identität im Kontext (SPEC-348 Nr. 5). */
    fun personOf(context: SecurityContext): String? =
        context.identityId?.let { identities[UUID.fromString(it)]?.person }

    fun inTenantA(context: SecurityContext) = context.tenantId == ContractTenants.A.value
}

/** Abweisung mit dem Code [code]; [specCode] nennt den Code der Spezifikation, wo `ErrorCode` ihn nicht führt. */
internal fun rejected(code: ErrorCode, specCode: String = code.name): BlfException = BlfException(code, specCode)

/** Abweisung mit einem Code, den `ErrorCode` noch nicht führt (SPEC-314 Nr. 8 b)): [specCode] steht in der Meldung. */
internal fun rejectedByRule(specCode: String): BlfException = BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, specCode)
