package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode.ACCESS_DENIED
import io.github.pt9912.openiam.blf.api.ErrorCode.FOUR_EYES_VIOLATION
import io.github.pt9912.openiam.blf.api.ErrorCode.IDENTITY_CONTEXT_MISSING
import io.github.pt9912.openiam.blf.api.ErrorCode.OBJECT_NOT_FOUND
import io.github.pt9912.openiam.blf.api.ErrorCode.OBJECT_VERSION_CONFLICT
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AccountExemptionView
import io.github.pt9912.openiam.iam.api.ExemptionState.ACTIVE
import io.github.pt9912.openiam.iam.api.ExemptionState.ENDED
import java.time.Instant
import java.util.UUID

/** Ausnehmen, Aufheben und Lesen der Sichten (SPEC-364 Nr. 5 bis 7, SPEC-366 Nr. 11 d)). */
internal object InventoryExemptionScenarios {
    fun exempt(subject: InventorySubject) {
        val run = InventoryCase(subject)
        val first = InventoryAccountSeed("known-account-external-id", run.cast.proposer.identityId)
        val second = InventoryAccountSeed("second-account-external-id", run.cast.third.identityId)
        run.fixture.account(INVENTORY_TARGET, first)
        run.fixture.account(INVENTORY_TARGET, second)
        val now = FIXED_NOW.plusSeconds(73)
        run.fixture.setNow(now)
        exemptDenials(run, first, now)
        val before = observed(run, first.externalId, second.externalId)
        val reason = "private-exemption-reason".padEnd(1024, 'x')
        val until = now.plusSeconds(1)
        exempt(run, first.externalId, reason, until, "with-until")
        exempt(run, first.externalId, reason, until, "with-until")
        expectRejected("zweite geltende Ausnehmung") {
            exempt(run, first.externalId, "another reason", null, "duplicate-exemption")
        }
        exempt(run, second.externalId, "x", null, "without-until")
        val views = listAll(run)
        oracle(views.size == 2 && views.map { it.exemptionId }.distinct().size == 2) { "Ausnehmungen: $views" }
        val bounded = views.singleOrNull { it.until == until }
        val unbounded = views.singleOrNull { it.until == null }
        oracle(bounded?.justification == reason && bounded.externalId in listOf(null, first.externalId) &&
            unbounded?.justification == "x" && unbounded.externalId in listOf(null, second.externalId) && views.all {
                it.targetId == INVENTORY_TARGET && it.state == ACTIVE && it.exemptedBy == actorRecord(run.caller)
            }) { "Geltende Ausnehmungen mit und ohne Befristung: $views" }
        val audit = run.executed("EXEMPTED")
        oracle(audit.size == 2 && views.all { view ->
            audit.any { it.matchesInventory(run.caller, "INVENTORY_ACTION", "ACCOUNT_EXEMPTION", view.exemptionId) &&
                it.inventory?.exemptionId == view.exemptionId }
        } && audit.none { reason in it.toString() || first.externalId in it.toString() ||
            second.externalId in it.toString() }) { "Audit erfasst Kennung ohne Begründung oder externe Kontonummer" }
        oracle(observed(run, first.externalId, second.externalId) == before) {
            "Ausnehmen änderte den Zielstand oder erzeugte eine Zuordnung bzw. einen Auftrag"
        }
    }

    private fun exemptDenials(run: InventoryCase, account: InventoryAccountSeed, now: Instant) {
        val id = account.externalId
        val before = observed(run, id)
        expectCode(ACCESS_DENIED, "Ausnehmen ohne inventory.exempt") {
            run.port.exempt(run.caller.context(INVENTORY_READ), INVENTORY_TARGET, id, "reason", null, "denied")
        }
        expectCode(IDENTITY_CONTEXT_MISSING, "Ausnehmen ohne aktive PERSON") {
            run.port.exempt(run.cast.stranger.context(INVENTORY_EXEMPT, identified = false), INVENTORY_TARGET,
                id, "reason", null, "missing-person")
        }
        expectCode(FOUR_EYES_VIOLATION, "Ausnehmen der eigenen Person mit zweitem Principal") {
            run.port.exempt(run.cast.sameAsProposer.context(INVENTORY_EXEMPT), INVENTORY_TARGET,
                id, "reason", null, "own-exemption")
        }
        expectRejected("leere Begründung") { exempt(run, id, "", null, "empty-reason") }
        expectRejected("zu lange Begründung") { exempt(run, id, "x".repeat(1025), null, "long-reason") }
        expectRejected("Befristung auf now") { exempt(run, id, "reason", now, "not-future") }
        run.fixture.account(INVENTORY_TARGET, account.copy(managed = true))
        expectRejected("verwaltetes Konto") { exempt(run, id, "reason", null, "managed") }
        run.fixture.account(INVENTORY_TARGET, account.copy(adoptionInProgress = true))
        expectRejected("laufende Übernahme") { exempt(run, id, "reason", null, "adopting") }
        run.fixture.account(INVENTORY_TARGET, account)
        oracle(listAll(run).isEmpty() && observed(run, id) == before && run.executed("EXEMPTED").isEmpty()) {
            "Abweisung hinterließ eine Ausnehmung, Kontowirkung, Zuordnung oder Erfolgs-Audit"
        }
    }

    fun lift(subject: InventorySubject) {
        val run = InventoryCase(subject)
        val account = InventoryAccountSeed("exempt-account", run.cast.proposer.identityId)
        val seed = run.exemptionSeed(uuid(70), externalId = account.externalId)
        run.fixture.account(INVENTORY_TARGET, account)
        run.fixture.storedExemption(seed)
        val actor = run.cast.stranger
        val context = actor.context(INVENTORY_LIFT, identified = false)
        val before = observed(run, account.externalId)
        expectCode(ACCESS_DENIED, "Aufheben ohne Recht vor Versionsprüfung") {
            run.port.liftExemption(actor.context(INVENTORY_EXEMPT, identified = false), seed.exemptionId,
                seed.version - 1, "denied")
        }
        expectCode(OBJECT_VERSION_CONFLICT, "Aufheben mit alter Version") {
            run.port.liftExemption(context, seed.exemptionId, seed.version - 1, "old-version")
        }
        oracle(listAll(run) == listOf(seed) && run.executed("LIFTED").isEmpty()) { "Abweisung ändert Ausnehmung" }

        val lifted = runCatching { run.port.liftExemption(context, seed.exemptionId, seed.version, "lift") }
        oracle(lifted.isSuccess) { "Aufheben mit Recht und ohne PERSON: ${lifted.exceptionOrNull()}" }
        val ended = listAll(run).singleOrNull()
        oracle(ended != null && ended.exemptionId == seed.exemptionId && ended.targetId == seed.targetId &&
            ended.state == ENDED && ended.justification == null && ended.version > seed.version) {
            "Aufgehobener Datensatz bleibt ohne Begründung erhalten: $ended"
        }
        run.port.liftExemption(context, seed.exemptionId, seed.version, "lift")
        expectRejected("bereits beendete Ausnehmung mit neuer commandId") {
            run.port.liftExemption(context, seed.exemptionId, requireNotNull(ended).version, "already-ended")
        }
        val event = run.executed("LIFTED").singleOrNull()
        oracle(event?.matchesInventory(actor, "INVENTORY_ACTION", "ACCOUNT_EXEMPTION", seed.exemptionId) == true &&
            event.inventory?.exemptionId == seed.exemptionId) { "Genau ein Aufhebe-Audit: $event" }
        oracle(listAll(run) == listOf(ended) && observed(run, account.externalId) == before) {
            "Aufheben oder Wiederholung änderte den Zielstand, die Zuordnung oder den beendeten Datensatz"
        }
    }

    fun list(subject: InventorySubject) {
        val run = InventoryCase(subject)
        run.foreignTarget()
        run.fixture.target(INVENTORY_OTHER, MAPPING_VERSION)
        val low = run.exemptionSeed(UUID(0L, 3L))
        val highLowBits = run.exemptionSeed(UUID(0L, -4L), state = ENDED)
        val restored = run.exemptionSeed(UUID(Long.MIN_VALUE, 1L), externalId = null, justification = null)
        listOf(restored, low, highLowBits, run.exemptionSeed(uuid(92), INVENTORY_OTHER)).forEach {
            run.fixture.storedExemption(it)
        }
        val foreign = run.exemptionSeed(uuid(93), INVENTORY_FOREIGN)
        run.fixture.forTenant(TENANT_B).storedExemption(foreign)
        oracle(listAll(run) == listOf(low, highLowBits, restored)) { "Ausnehmungen in vorzeichenloser UUID-Ordnung" }
        listPages(run, listOf(low, highLowBits, restored))
        for (permissions in listOf(emptyArray(), arrayOf(INVENTORY_EXEMPT), arrayOf(INVENTORY_LIFT))) {
            expectCode(ACCESS_DENIED, "Eigenes Ziel ohne inventory.read mit ${permissions.toList()}") {
                run.port.exemptions(run.caller.context(*permissions), INVENTORY_TARGET, null, null)
            }
        }
        expectCode(OBJECT_NOT_FOUND, "Ausnehmungen am fremden Ziel") {
            run.port.exemptions(run.caller.context(INVENTORY_READ), INVENTORY_FOREIGN, null, null)
        }
        run.deniedWithoutTarget(run.caller) {
            run.port.exemptions(run.caller.context(INVENTORY_EXEMPT, INVENTORY_LIFT), INVENTORY_FOREIGN, null, null)
        }
    }

    private fun listPages(run: InventoryCase, expected: List<AccountExemptionView>) {
        var cursor: String? = null
        for ((index, entry) in expected.withIndex()) {
            val page = run.port.exemptions(run.caller.context(INVENTORY_READ), INVENTORY_TARGET, cursor, 1)
            oracle(page.items == listOf(entry) && (page.nextCursor == null) == (index == expected.lastIndex)) {
                "Ausnehmungen auf Seite ${index + 1}: $page"
            }
            cursor = page.nextCursor
        }
    }

    private fun listAll(run: InventoryCase): List<AccountExemptionView> =
        run.port.exemptions(run.caller.context(INVENTORY_READ), INVENTORY_TARGET, null, null).items

    private fun exempt(run: InventoryCase, id: String, reason: String, until: Instant?, commandId: String) =
        run.port.exempt(run.caller.context(INVENTORY_EXEMPT), INVENTORY_TARGET, id, reason, until, commandId)

    private fun observed(run: InventoryCase, vararg externalIds: String) =
        Triple(externalIds.map { run.fixture.account(INVENTORY_TARGET, it) },
            run.fixture.orders(INVENTORY_TARGET), run.fixture.adoptions(INVENTORY_TARGET))
}
