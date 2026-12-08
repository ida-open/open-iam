package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode.ACCESS_DENIED
import io.github.pt9912.openiam.blf.api.ErrorCode.FOUR_EYES_VIOLATION
import io.github.pt9912.openiam.blf.api.ErrorCode.IDENTITY_CONTEXT_MISSING
import io.github.pt9912.openiam.blf.api.ErrorCode.OBJECT_NOT_FOUND
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue.Text
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AssignmentChange
import io.github.pt9912.openiam.iam.api.AssignmentEntry
import io.github.pt9912.openiam.iam.api.AssignmentPreview
import io.github.pt9912.openiam.iam.api.DifferenceKind.ATTRIBUTE
import io.github.pt9912.openiam.iam.api.DifferenceKind.DEACTIVATE
import io.github.pt9912.openiam.iam.api.DifferenceKind.DELETE
import io.github.pt9912.openiam.iam.api.DifferenceKind.REVOKE
import io.github.pt9912.openiam.iam.api.ExemptionState
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.TargetGrant

/** Vorschau und Bestätigung prüfen das ganze Paket (SPEC-364 Nr. 2 bis 4). */
internal object InventoryAssignmentScenarios {
    fun preview(subject: InventorySubject) {
        val batch = InventoryBatch(subject)
        val run = batch.run
        run.fixture.allowAttributeRead(run.caller.actor, batch.first.identityId, "source-label")
        val before = batch.snapshot()
        val preview = batch.preview()
        oracle(preview.entries.map { AssignmentEntry(it.externalId, it.identityId) } == batch.entries) {
            "Vorschau nennt die Einträge in Anfragereihenfolge: $preview"
        }
        checkChanges(preview.entries[0].changes, preview.entries[1].changes)
        oracle(batch.snapshot() == before) { "Die Vorschau ändert Aufträge, Sollversion, Zuordnung oder Konten" }
        oracle(preview.previewDigest.isNotBlank() && batch.preview() == preview) {
            "Die gleiche Auswahl im selben Stand liefert denselben Digest: $preview"
        }

        checkDigestInputs(batch, preview)
        deletionInPreview(batch)
        unavailableForPreview(batch)
        expectCode(ACCESS_DENIED, "Vorschau ohne inventory.assign") {
            run.port.previewAssignment(run.caller.context(INVENTORY_READ), INVENTORY_TARGET, batch.entries)
        }
    }

    private fun checkDigestInputs(batch: InventoryBatch, original: AssignmentPreview) {
        val fixture = batch.run.fixture
        val identity = batch.second.identityId
        val originalVersions = InventoryIdentityVersions(identity = 5L, lifecycle = 11L)
        fixture.storedIdentityVersions(identity, originalVersions)
        fixture.storedDesiredVersion(INVENTORY_TARGET, identity, 9L)
        val baseline = batch.preview()
        oracle(baseline.entries == original.entries) { "Die Versionen verändern die gezeigten Änderungen" }

        batch.changedSecond()
        digestChanged(batch, baseline, "gelesene stabile Kontokennung")
        fixture.account(INVENTORY_TARGET, batch.secondAccount)
        fixture.target(INVENTORY_TARGET, MAPPING_VERSION + 1)
        digestChanged(batch, baseline, "Abbildungsversion")
        fixture.target(INVENTORY_TARGET, MAPPING_VERSION)
        fixture.storedDesiredVersion(INVENTORY_TARGET, identity, 17L)
        digestChanged(batch, baseline, "Sollversion")
        fixture.storedDesiredVersion(INVENTORY_TARGET, identity, 9L)
        fixture.storedIdentityVersions(identity, originalVersions.copy(identity = 6L))
        digestChanged(batch, baseline, "Identitätsversion")
        fixture.storedIdentityVersions(identity, originalVersions.copy(lifecycle = 12L))
        digestChanged(batch, baseline, "Lebenszyklusversion")
        fixture.storedIdentityVersions(identity, originalVersions)
        oracle(batch.preview() == baseline) { "Die Rückkehr zum Ausgangsstand stellt denselben Digest her" }

        val desired = batch.secondAccount.copy(desiredGrants = setOf(TargetGrant("role", "new-role")))
        fixture.account(INVENTORY_TARGET, desired)
        val changed = batch.preview()
        oracle(changed.entries != baseline.entries && changed.previewDigest != baseline.previewDigest) {
            "Eine andere Solländerung bei unverändertem gelesenem Konto ändert den Digest: $changed"
        }
    }

    private fun digestChanged(batch: InventoryBatch, baseline: AssignmentPreview, input: String) {
        val changed = batch.preview()
        oracle(changed.entries == baseline.entries && changed.previewDigest != baseline.previewDigest) {
            "$input muss den Digest bei gleichen gezeigten Änderungen ändern: $changed"
        }
    }

    private fun checkChanges(first: List<AssignmentChange>, second: List<AssignmentChange>) {
        val visible = AssignmentChange(
            ATTRIBUTE, "labels", listOf(Text("old-a"), Text("old-b")), listOf(Text("new-a"), Text("new-b")), false,
        )
        val absent = AssignmentChange(ATTRIBUTE, "description", null, listOf(Text("provided")), false)
        val hidden = AssignmentChange(ATTRIBUTE, "secret", null, null, true)
        oracle(first.filter { it.kind == ATTRIBUTE }.toSet() == setOf(visible, absent) &&
            first.any { it.kind == REVOKE && it.name == "legacy" } && first.any { it.kind == DEACTIVATE } &&
            second.filter { it.kind == ATTRIBUTE } == listOf(hidden)) {
            "Vorschau mit mehrwertiger, fehlender und verborgener Attributsicht sowie Entzügen: $first / $second"
        }
    }

    private fun deletionInPreview(batch: InventoryBatch) {
        val run = batch.run
        val entry = AssignmentEntry("unneeded-account", run.cast.other.identityId)
        run.fixture.account(INVENTORY_TARGET, InventoryAccountSeed(entry.externalId, entry.identityId,
            desiredPresent = false))
        val preview = run.port.previewAssignment(run.caller.context(INVENTORY_ASSIGN), INVENTORY_TARGET, listOf(entry))
        val changes = preview.entries.singleOrNull()?.changes.orEmpty()
        oracle(changes.any { it.kind == DELETE && it.name == entry.externalId }) {
            "Die Vorschau enthält das zu löschende Konto: $preview"
        }
    }

    private fun unavailableForPreview(batch: InventoryBatch) {
        val run = batch.run
        run.fixture.account(INVENTORY_TARGET, batch.secondAccount.copy(technical = true))
        expectRejected("Vorschau für technisches Konto") { batch.preview() }
        run.fixture.account(INVENTORY_TARGET, batch.secondAccount)
        run.fixture.storedExemption(run.exemptionSeed(uuid(90), state = ExemptionState.ACTIVE,
            externalId = batch.second.externalId))
        expectRejected("Vorschau für ausgenommenes Konto") { batch.preview() }
    }

    fun assign(subject: InventorySubject) {
        val batch = InventoryBatch(subject)
        assignDenials(batch)
        invalidBatch(batch)
        val fresh = InventoryBatch(subject)
        fresh.grantReads(fresh.run.caller)
        fresh.run.fixture.storedDesiredVersion(INVENTORY_TARGET, fresh.first.identityId, 3L)
        fresh.run.fixture.storedDesiredVersion(INVENTORY_TARGET, fresh.second.identityId, 9L)
        val before = fresh.snapshot()
        val preview = fresh.preview()
        fresh.assign(preview.previewDigest, "confirm")
        val after = fresh.snapshot()
        oracle(after.accounts == before.accounts && after.versions == before.versions.map { it + 1 } &&
            after.orders.size == 2 && after.adoptions.size == 2) { "Zuordnungswirkung für zwei Konten: $after" }
        assertConfirmed(fresh, after, preview)
        fresh.assign(preview.previewDigest, "confirm")
        oracle(fresh.snapshot() == after && fresh.run.executed("ASSIGNED").size == 2) {
            "Wiederholung verändert Zuordnung, Aufträge, Konten oder Audit"
        }
    }

    private fun assertConfirmed(batch: InventoryBatch, after: InventoryBatchState, preview: AssignmentPreview) {
        val run = batch.run
        for ((entry, version) in batch.entries.zip(after.versions)) {
            val adoption = after.adoptions.singleOrNull { it.identityId == entry.identityId }
            val order = after.orders.singleOrNull { it.identityId == entry.identityId }
            val events = run.executed("ASSIGNED").filter {
                it.matchesInventory(run.caller, "INVENTORY_ACTION", "OBJECT", entry.identityId) &&
                    it.inventory?.identityId == entry.identityId
            }
            oracle(adoption != null && adoption.externalId == entry.externalId &&
                adoption.previewDigest == preview.previewDigest &&
                adoption.confirmedBy == actorRecord(run.caller) && order != null && order.orderId == adoption.orderId &&
                adoption.desiredVersion == version && order.desiredVersion == version && events.size == 1) {
                "Zuordnung, Auftrag, Version und Audit für ${entry.identityId}: $adoption / $order / $events"
            }
            val shown = preview.entries.single {
                it.identityId == entry.identityId && it.externalId == entry.externalId
            }.changes.map { InventoryAdoptionChange(it.kind, it.name) }
            val stored = requireNotNull(adoption).changes
            oracle(shown.isNotEmpty() && stored.groupingBy { it }.eachCount() == shown.groupingBy { it }.eachCount()) {
                "Gespeicherte Änderungsposten für ${entry.identityId}: $stored, in der Vorschau: $shown"
            }
        }
        oracle(after.orders.map { it.orderId }.distinct().size == 2) { "Je Eintrag entsteht ein eigener Auftrag" }
    }

    private fun invalidBatch(batch: InventoryBatch) {
        val run = batch.run
        batch.grantReads(run.caller)
        val digest = batch.preview().previewDigest
        val duplicate = listOf(batch.first, batch.first)
        val duplicateDigest = run.port.previewAssignment(run.caller.context(INVENTORY_ASSIGN), INVENTORY_TARGET,
            duplicate).previewDigest
        val differentSelection = run.port.previewAssignment(run.caller.context(INVENTORY_ASSIGN), INVENTORY_TARGET,
            listOf(batch.first))
        batch.unchanged {
            expectRejected("Digest einer anderen Auswahl") {
                batch.assign(differentSelection.previewDigest, "foreign-digest")
            }
            expectRejected("doppeltes Konto und doppelte Identität") {
                batch.assign(duplicateDigest, "duplicate", selection = duplicate)
            }
        }
        batch.changedSecond()
        batch.unchanged {
            expectRejected("zweiter Eintrag seit der Vorschau geändert") { batch.assign(digest, "stale") }
        }
        val fresh = batch.preview().previewDigest
        run.fixture.account(INVENTORY_TARGET, batch.secondAccount.copy(technical = true))
        batch.unchanged {
            expectRejected("zweiter Eintrag ist jetzt technisch") { batch.assign(fresh, "technical") }
        }
    }

    private fun assignDenials(batch: InventoryBatch) {
        val run = batch.run
        val before = batch.snapshot()
        val digest = batch.preview().previewDigest
        oracle(batch.snapshot() == before) { "Vor der Bestätigung hat bereits die Vorschau Zuordnungen erzeugt" }
        batch.unchanged {
            expectCode(ACCESS_DENIED, "Zuordnen ohne inventory.assign") {
                batch.assign(digest, "denied", run.caller.context(INVENTORY_EXEMPT))
            }
            run.foreignTarget()
            expectCode(OBJECT_NOT_FOUND, "Zuordnen im fremden Mandanten") {
                run.port.assign(run.caller.context(INVENTORY_ASSIGN), INVENTORY_FOREIGN, batch.entries, digest,
                    "foreign")
            }
            expectCode(IDENTITY_CONTEXT_MISSING, "Zuordnen ohne aktive PERSON") {
                batch.assign(digest, "unidentified", run.cast.stranger.context(INVENTORY_ASSIGN, identified = false))
            }
            batch.grantReads(run.cast.sameAsProposer)
            expectCode(FOUR_EYES_VIOLATION, "Zuordnen der eigenen Person mit zweitem Principal") {
                batch.assign(digest, "own", run.cast.sameAsProposer.context(INVENTORY_ASSIGN))
            }
            expectCode(ACCESS_DENIED, "Zuordnen ohne Attributleserecht") { batch.assign(digest, "no-attribute") }
            ownService(batch)
        }
    }

    private fun ownService(batch: InventoryBatch) {
        val run = batch.run
        val service = run.cast.member("service", "service-person", IdentityKind.SERVICE)
        run.fixture.responsible(service.identityId, run.caller.identityId)
        run.fixture.account(INVENTORY_TARGET, InventoryAccountSeed("service-account", service.identityId,
            serviceAccount = true))
        val entries = listOf(AssignmentEntry("service-account", service.identityId))
        val digest = run.port.previewAssignment(run.caller.context(INVENTORY_ASSIGN), INVENTORY_TARGET, entries)
        expectCode(FOUR_EYES_VIOLATION, "Zuordnung einer selbst verantworteten Dienstidentität") {
            batch.assign(digest.previewDigest, "own-service", selection = entries)
        }
    }
}

internal data class InventoryBatchState(
    val accounts: List<InventoryAccountSeed?>,
    val versions: List<Long>,
    val orders: List<InventoryOrderRecord>,
    val adoptions: List<InventoryAdoptionRecord>,
)

internal class InventoryBatch(subject: InventorySubject) {
    val run = InventoryCase(subject)
    val first = AssignmentEntry("z-account", run.cast.proposer.identityId)
    val second = AssignmentEntry("a-account", run.cast.third.identityId)
    val entries = listOf(first, second)
    private val firstAccount = InventoryAccountSeed(
        first.externalId, first.identityId,
        listOf(
            InventoryFieldSeed("labels", "source-label", listOf(Text("old-a"), Text("old-b")),
                listOf(Text("new-a"), Text("new-b"))),
            InventoryFieldSeed("description", "source-label", null, listOf(Text("provided"))),
        ),
        actualGrants = setOf(TargetGrant("role", "legacy")), desiredActive = false,
    )
    val secondAccount = InventoryAccountSeed(
        second.externalId, second.identityId,
        listOf(InventoryFieldSeed("secret", "source-secret", listOf(Text("original")), listOf(Text("revised")))),
    )

    init {
        run.fixture.account(INVENTORY_TARGET, firstAccount)
        run.fixture.account(INVENTORY_TARGET, secondAccount)
    }

    fun grantReads(member: Member) {
        run.fixture.allowAttributeRead(member.actor, first.identityId, "source-label")
        run.fixture.allowAttributeRead(member.actor, second.identityId, "source-secret")
    }

    fun changedSecond() {
        run.fixture.account(INVENTORY_TARGET, secondAccount.copy(stableId = "second-stable-id"))
    }

    fun preview() = run.port.previewAssignment(run.caller.context(INVENTORY_ASSIGN), INVENTORY_TARGET, entries)

    fun assign(
        digest: String,
        commandId: String,
        context: SecurityContext = run.caller.context(INVENTORY_ASSIGN),
        selection: List<AssignmentEntry> = entries,
    ) = run.port.assign(context, INVENTORY_TARGET, selection, digest, commandId)

    fun snapshot() = InventoryBatchState(
        entries.map { run.fixture.account(INVENTORY_TARGET, it.externalId) },
        entries.map { run.fixture.desiredVersion(INVENTORY_TARGET, it.identityId) },
        run.fixture.orders(INVENTORY_TARGET),
        run.fixture.adoptions(INVENTORY_TARGET),
    )

    fun unchanged(reject: () -> Unit) {
        val before = snapshot()
        val audit = run.executed("ASSIGNED")
        reject()
        oracle(snapshot() == before && run.executed("ASSIGNED") == audit) {
            "Abweisung hinterließ eine Zuordnung, Änderung, einen Auftrag oder ein Erfolgs-Audit"
        }
    }
}
