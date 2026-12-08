package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.iam.api.AssignmentChange
import io.github.pt9912.openiam.iam.api.AssignmentEntry
import io.github.pt9912.openiam.iam.api.AssignmentPreview
import io.github.pt9912.openiam.iam.api.AssignmentPreviewEntry
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.DifferenceKind.ACTIVATE
import io.github.pt9912.openiam.iam.api.DifferenceKind.ASSIGN
import io.github.pt9912.openiam.iam.api.DifferenceKind.ATTRIBUTE
import io.github.pt9912.openiam.iam.api.DifferenceKind.DEACTIVATE
import io.github.pt9912.openiam.iam.api.DifferenceKind.DELETE
import io.github.pt9912.openiam.iam.api.DifferenceKind.REVOKE
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.testing.InventoryAccountSeed
import io.github.pt9912.openiam.iam.testing.InventoryAdoptionChange
import io.github.pt9912.openiam.iam.testing.InventoryAdoptionRecord
import io.github.pt9912.openiam.iam.testing.InventoryOrderRecord

/** Vorschau aus dem gelesenen Zustand und atomare Bestätigung im Speicher (SPEC-364 Nr. 2 bis 4). */
internal class MemoryInventoryAssignments(private val defect: InventoryDefect?) {
    fun preview(
        world: MemoryInventoryWorld,
        context: SecurityContext,
        targetId: String,
        entries: List<AssignmentEntry>,
    ): AssignmentPreview {
        val target = world.targetOf(targetId)
        val selected = entries.map { entry -> current(world, targetId, target, entry) }
        val digest = digest(world, targetId, target, entries, selected)
        val views = entries.zip(selected).map { (entry, account) ->
            AssignmentPreviewEntry(entry.externalId, entry.identityId, changes(world, context, entry, account))
        }
        if (defect == InventoryDefect.PREVIEW_WRITES && entries.isNotEmpty()) {
            record(world, context, targetId, target, entries.first(), digest)
        }
        return AssignmentPreview(
            if (defect == InventoryDefect.PREVIEW_REORDERS) views.sortedBy { it.externalId } else views, digest,
        )
    }

    fun assign(
        world: MemoryInventoryWorld,
        context: SecurityContext,
        targetId: String,
        entries: List<AssignmentEntry>,
        previewDigest: String,
    ) {
        val target = world.targetOf(targetId)
        val person = world.requireDecidingPerson(context)
        if (defect != InventoryDefect.ASSIGN_SAME_PERSON && entries.any { world.personOf(it.identityId) == person }) {
            throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        }
        if (defect != InventoryDefect.ASSIGN_NO_ATTRIBUTE_READ) checkRights(world, context, target, entries)
        if (defect != InventoryDefect.ASSIGN_DUPLICATE) checkUnique(entries)
        val selected = entries.mapIndexed { index, entry ->
            try {
                current(world, targetId, target, entry)
            } catch (failure: BlfException) {
                if (defect == InventoryDefect.ASSIGN_PARTIAL_BATCH && index > 0) {
                    record(world, context, targetId, target, entries.first(), previewDigest)
                }
                throw failure
            }
        }
        val currentDigest = digest(world, targetId, target, entries, selected)
        if (currentDigest != previewDigest && defect != InventoryDefect.ASSIGN_WRONG_DIGEST) {
            throw rejectedByRule("ADOPTION_STATE_CHANGED")
        }
        entries.forEach { record(world, context, targetId, target, it, previewDigest) }
    }

    private fun checkRights(
        world: MemoryInventoryWorld,
        context: SecurityContext,
        target: InventoryTarget,
        entries: List<AssignmentEntry>,
    ) {
        if (entries.any { entry ->
                target.accounts[entry.externalId]?.fields.orEmpty().any {
                    it.actual != it.desired && !world.mayRead(context, entry.identityId, it.sourceAttribute)
                }
            }) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
    }

    private fun checkUnique(entries: List<AssignmentEntry>) {
        if (entries.distinctBy { it.externalId }.size != entries.size ||
            entries.distinctBy { it.identityId }.size != entries.size) {
            throw rejectedByRule("ADOPTION_NOT_ALLOWED")
        }
    }

    private fun current(
        world: MemoryInventoryWorld,
        targetId: String,
        target: InventoryTarget,
        entry: AssignmentEntry,
    ): InventoryAccountSeed {
        val account = target.accounts[entry.externalId] ?: throw rejectedByRule("ADOPTION_NOT_ALLOWED")
        val identity = world.access.identities[entry.identityId]
        val ambiguous = target.accounts.values.count { it.match == entry.identityId } > 1
        val occupied = target.adoptions.any { it.identityId == entry.identityId || it.externalId == entry.externalId }
        val exempted = world.activeExemption(targetId, entry.externalId) != null
        if (target.definition.mapping == null || account.managed || account.technical || account.administrativeRights ||
            account.adoptionInProgress || account.match != entry.identityId || identity?.everActive != true ||
            (account.serviceAccount && identity.kind != IdentityKind.SERVICE) || ambiguous || occupied || exempted) {
            throw rejectedByRule("ADOPTION_NOT_ALLOWED")
        }
        return account
    }

    private fun digest(
        world: MemoryInventoryWorld,
        targetId: String,
        target: InventoryTarget,
        entries: List<AssignmentEntry>,
        accounts: List<InventoryAccountSeed>,
    ): String {
        val state = entries.zip(accounts).map { (entry, account) ->
            val versions = world.identityVersions(entry.identityId)
            val exemptions = world.exemptions.values
                .filter { it.targetId == targetId && it.externalId == account.externalId }
                .map { Triple(it.exemptionId, it.state, it.version) }.sortedBy { it.first }
            listOf(
                entry, readAccount(account),
                versions.identity.takeUnless { defect == InventoryDefect.DIGEST_IGNORES_IDENTITY_VERSION },
                versions.lifecycle.takeUnless { defect == InventoryDefect.DIGEST_IGNORES_LIFECYCLE_VERSION },
                target.desiredVersions[entry.identityId].takeUnless {
                    defect == InventoryDefect.DIGEST_IGNORES_DESIRED_VERSION
                },
                exemptions, differences(account).takeUnless { defect == InventoryDefect.DIGEST_IGNORES_CHANGES },
            )
        }
        val mappingVersion = target.definition.mappingVersion
            .takeUnless { defect == InventoryDefect.DIGEST_IGNORES_MAPPING_VERSION }
        return Sha256.hex(listOf(mappingVersion, state).toString())
    }

    private fun readAccount(account: InventoryAccountSeed): InventoryAccountSeed = account.copy(
        stableId = account.stableId.takeUnless { defect == InventoryDefect.DIGEST_IGNORES_ACCOUNT_CHANGE },
        fields = account.fields.map { it.copy(desired = null) },
        desiredGrants = emptySet(),
        desiredActive = true,
        desiredPresent = true,
    )

    private fun changes(
        world: MemoryInventoryWorld,
        context: SecurityContext,
        entry: AssignmentEntry,
        account: InventoryAccountSeed,
    ): List<AssignmentChange> {
        val sources = account.fields.associate { it.name to it.sourceAttribute }
        val changes = differences(account).map { change ->
            val source = sources[change.name].takeIf { change.kind == ATTRIBUTE }
            val hidden = source != null && !world.mayRead(context, entry.identityId, source) &&
                defect != InventoryDefect.PREVIEW_EXPOSES_HIDDEN
            if (hidden) change.copy(old = null, new = null, hidden = true) else change
        }
        return if (defect == InventoryDefect.PREVIEW_ONLY_ADDS) {
            changes.filterNot { it.kind in setOf(REVOKE, DEACTIVATE, DELETE) }
        } else changes
    }

    private fun differences(account: InventoryAccountSeed): List<AssignmentChange> = buildList {
        account.fields.filter { it.actual != it.desired }.forEach { field ->
            add(AssignmentChange(ATTRIBUTE, field.name, field.actual, field.desired, false))
        }
        (account.desiredGrants - account.actualGrants).forEach { add(action(ASSIGN, it.name)) }
        (account.actualGrants - account.desiredGrants).forEach { add(action(REVOKE, it.name)) }
        if (!account.desiredPresent) add(action(DELETE, account.externalId))
        else if (account.active != account.desiredActive) {
            add(action(if (account.desiredActive) ACTIVATE else DEACTIVATE, account.externalId))
        }
    }

    private fun action(kind: DifferenceKind, name: String) = AssignmentChange(kind, name, null, null, false)

    private fun record(
        world: MemoryInventoryWorld,
        context: SecurityContext,
        targetId: String,
        target: InventoryTarget,
        entry: AssignmentEntry,
        digest: String,
    ) {
        val version = (target.desiredVersions[entry.identityId] ?: 0L) + 1
        val order = InventoryOrderRecord(world.access.nextId(), entry.identityId, version)
        val changes = if (defect == InventoryDefect.ASSIGN_DROPS_CHANGES) emptyList() else {
            differences(target.accounts.getValue(entry.externalId)).map { InventoryAdoptionChange(it.kind, it.name) }
        }
        val adoption = InventoryAdoptionRecord(entry.identityId, entry.externalId, order.orderId, version, digest,
            world.actorRecord(context), changes)
        target.desiredVersions[entry.identityId] = version
        target.orders += order
        target.adoptions += adoption
        world.assignmentAudit(context, targetId, adoption)
    }
}
