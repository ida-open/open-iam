package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditInventory
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.AccountExemptionView
import io.github.pt9912.openiam.iam.api.ExemptionState
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.InventoryRunState
import io.github.pt9912.openiam.iam.api.InventoryRunView
import io.github.pt9912.openiam.iam.testing.AccessFixture
import io.github.pt9912.openiam.iam.testing.InventoryAccountSeed
import io.github.pt9912.openiam.iam.testing.InventoryAdoptionRecord
import io.github.pt9912.openiam.iam.testing.InventoryFixture
import io.github.pt9912.openiam.iam.testing.InventoryIdentityVersions
import io.github.pt9912.openiam.iam.testing.InventoryOrderRecord
import io.github.pt9912.openiam.iam.testing.InventoryReportEntrySeed
import io.github.pt9912.openiam.iam.testing.TENANT_B
import java.util.UUID

/** Je Mutation eine verletzte Zusage der Bestandsaufnahme (SPEC-363, SPEC-364 und SPEC-366 Nr. 11). */
internal enum class InventoryDefect {
    REQUEST_SECOND_ACTIVE, REQUEST_NO_MAPPING, REQUEST_FOREIGN_TARGET, REQUEST_REPLAY_AS_NEW,
    REPORT_EMPTY_WITHOUT_RUN, REPORT_NEWEST_RUN, REPORT_TEXT_ORDER, REPORT_EXPOSES_HIDDEN, REPORT_MASKS_ORPHAN,
    PREVIEW_REORDERS, PREVIEW_ONLY_ADDS, PREVIEW_EXPOSES_HIDDEN, PREVIEW_WRITES,
    DIGEST_IGNORES_ACCOUNT_CHANGE, DIGEST_IGNORES_MAPPING_VERSION, DIGEST_IGNORES_DESIRED_VERSION,
    DIGEST_IGNORES_IDENTITY_VERSION, DIGEST_IGNORES_LIFECYCLE_VERSION, DIGEST_IGNORES_CHANGES,
    ASSIGN_PARTIAL_BATCH, ASSIGN_WRONG_DIGEST, ASSIGN_DUPLICATE, ASSIGN_SAME_PERSON, ASSIGN_NO_ATTRIBUTE_READ,
    ASSIGN_DROPS_CHANGES,
    EXEMPT_OWN_PERSON, EXEMPT_EMPTY_REASON, EXEMPT_NOW, EXEMPT_DUPLICATE, EXEMPT_AUDIT_REASON,
    LIFT_DELETES_RECORD, LIFT_RETAINS_REASON, LIFT_DEMANDS_PERSON, LIFT_ACCEPTS_ENDED, LIFT_IGNORES_VERSION,
    EXEMPTIONS_DROPS_ENDED, EXEMPTIONS_UNSORTED, EXEMPTIONS_SIGNED_ORDER, EXEMPTIONS_OTHER_TARGET,
    EXEMPTIONS_SKIPS_OWN_PERMISSION, EXEMPTIONS_EXISTENCE_BEFORE_PERMISSION,
}

internal class InventoryTarget(val definition: TargetState) {
    val accounts = LinkedHashMap<String, InventoryAccountSeed>()
    val runs = LinkedHashMap<UUID, InventoryRunView>()
    val reports = HashMap<UUID, List<InventoryReportEntrySeed>>()
    val adoptions = ArrayList<InventoryAdoptionRecord>()
    val orders = ArrayList<InventoryOrderRecord>()
    val desiredVersions = HashMap<UUID, Long>()
}

/** Die Aufbaumittel und die je Mandant gespeicherten Zustände des InventoryPort-Doubles. */
internal class MemoryInventoryWorld private constructor(
    private val shared: MutableMap<String, MemoryInventoryWorld>,
    val access: MemoryAccessWorld,
) : InventoryFixture, AccessFixture by access {
    constructor() : this(linkedMapOf(), MemoryAccessWorld()) {
        shared[access.tenantId.value] = this
    }

    private val configuration = MemoryTargetWorld(access)
    val targets = LinkedHashMap<String, InventoryTarget>()
    val exemptions = LinkedHashMap<UUID, AccountExemptionView>()
    private val attributeGrants = HashSet<Triple<Actor, UUID, String>>()
    private val responsibilities = HashMap<UUID, UUID>()
    private val identityVersions = HashMap<UUID, InventoryIdentityVersions>()
    val now get() = access.now

    override fun forTenant(tenantId: String): MemoryInventoryWorld =
        shared.getOrPut(tenantId) { MemoryInventoryWorld(shared, access.forTenant(tenantId)) }

    override fun reset() {
        access.reset()
        shared.values.forEach {
            it.targets.clear()
            it.exemptions.clear()
            it.attributeGrants.clear()
            it.responsibilities.clear()
            it.identityVersions.clear()
        }
    }

    override fun target(targetId: String, mappingVersion: Long?) {
        val state = targets.getOrPut(targetId) { InventoryTarget(TargetState(autoAdoption = false)) }.definition
        state.mappingVersion = mappingVersion ?: 0L
        state.mapping = mappingVersion?.let { configuration.mapping(1) }
    }

    fun targetOf(targetId: String, readForeign: Boolean = false): InventoryTarget {
        val foreign = if (readForeign) forTenant(TENANT_B).targets[targetId] else null
        return targets[targetId] ?: foreign ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
    }

    override fun account(targetId: String, seed: InventoryAccountSeed) {
        targetOf(targetId).accounts[seed.externalId] = seed
    }

    override fun storedRun(run: InventoryRunView, report: List<InventoryReportEntrySeed>) {
        val target = targetOf(run.targetId)
        target.runs[run.runId] = run
        if (run.state == InventoryRunState.COMPLETED) target.reports[run.runId] = report
    }

    override fun storedExemption(exemption: AccountExemptionView) {
        targetOf(exemption.targetId)
        exemptions[exemption.exemptionId] = exemption
    }

    override fun storedDesiredVersion(targetId: String, identityId: UUID, version: Long) {
        targetOf(targetId).desiredVersions[identityId] = version
    }

    override fun storedIdentityVersions(identityId: UUID, versions: InventoryIdentityVersions) {
        require(identityId in access.identities)
        identityVersions[identityId] = versions
    }

    fun identityVersions(identityId: UUID): InventoryIdentityVersions =
        identityVersions[identityId] ?: InventoryIdentityVersions(identity = 1L, lifecycle = 1L)

    override fun responsible(serviceId: UUID, personId: UUID) {
        responsibilities[serviceId] = personId
    }

    override fun allowAttributeRead(actor: Actor, identityId: UUID, attributeId: String) {
        attributeGrants += Triple(actor, identityId, attributeId)
    }

    fun mayRead(context: SecurityContext, identityId: UUID, attributeId: String) =
        Triple(access.actorOf(context), identityId, attributeId) in attributeGrants

    fun requireDecidingPerson(context: SecurityContext): UUID {
        val id = access.links[access.actorOf(context)] ?: throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        val actor = access.identities[id]
        if (actor?.kind != IdentityKind.PERSON || !actor.everActive || !actor.assignable) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
        return id
    }

    fun personOf(identityId: UUID) = responsibilities[identityId] ?: identityId

    fun activeExemption(targetId: String, externalId: String): AccountExemptionView? =
        exemptions.values.firstOrNull {
            it.targetId == targetId && it.externalId == externalId && it.state == ExemptionState.ACTIVE
        }

    override fun runs(targetId: String) = targets[targetId]?.runs?.values?.toList().orEmpty()
    override fun account(targetId: String, externalId: String) = targets[targetId]?.accounts?.get(externalId)
    override fun adoptions(targetId: String) = targets[targetId]?.adoptions.orEmpty().toList()
    override fun orders(targetId: String) = targets[targetId]?.orders.orEmpty().toList()
    override fun desiredVersion(targetId: String, identityId: UUID) =
        targets[targetId]?.desiredVersions?.get(identityId) ?: 0L

    fun actorRecord(context: SecurityContext): ActorRecord {
        val actor = access.actorOf(context)
        val identityId = access.links[actor]
        return ActorRecord(actor.issuer, actor.principalId, identityId, identityId?.let(::personOf))
    }

    fun causes(context: SecurityContext): CauseSet =
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actorRecord(context)))

    fun runAudit(context: SecurityContext, transition: String, run: InventoryRunView) {
        executed(context, "INVENTORY_RUN", ObjectRef("INVENTORY_RUN", null, run.runId.toString(), run.version),
            AuditInventory(transition, run.targetId))
    }

    fun exemptionAudit(
        context: SecurityContext,
        transition: String,
        view: AccountExemptionView,
        discloseReason: Boolean = false,
    ) = executed(
        context, "INVENTORY_ACTION", ObjectRef("ACCOUNT_EXEMPTION", null, view.exemptionId.toString(), view.version),
        AuditInventory(transition, view.targetId, exemptionId = view.exemptionId),
        if (discloseReason) view.justification else null,
    )

    fun assignmentAudit(context: SecurityContext, targetId: String, adoption: InventoryAdoptionRecord) {
        executed(context, "INVENTORY_ACTION", ObjectRef("OBJECT", "identity", adoption.identityId.toString(), null),
            AuditInventory("ASSIGNED", targetId, identityId = adoption.identityId))
    }

    private fun executed(
        context: SecurityContext,
        action: String,
        ref: ObjectRef,
        data: AuditInventory,
        reasonCode: String? = null,
    ) {
        access.effects.audit += AuditEventDraft(access.tenantId, access.nextId(), access.actorOf(context), action, ref,
            now, context.correlationId, "EXECUTED", reasonCode = reasonCode, inventory = data)
    }

    fun <T> audited(context: SecurityContext, action: String, writesAccount: Boolean = false, call: () -> T): T {
        try {
            return call()
        } catch (failure: BlfException) {
            if (writesAccount || failure.code == ErrorCode.ACCESS_DENIED) {
                val reason = if (failure.code == ErrorCode.SCHEMA_VALIDATION_FAILED) {
                    failure.message
                } else failure.code.name
                access.effects.audit += AuditEventDraft(
                    access.tenantId, access.nextId(), access.actorOf(context), action,
                    ObjectRef("UNRESOLVED", null, "-", null), now, context.correlationId, "REJECTED",
                    reasonCode = reason,
                )
            }
            throw failure
        }
    }
}

internal fun requireInventoryPermission(context: SecurityContext, permission: String) {
    if (permission !in context.permissions) throw rejected(ErrorCode.ACCESS_DENIED)
}
