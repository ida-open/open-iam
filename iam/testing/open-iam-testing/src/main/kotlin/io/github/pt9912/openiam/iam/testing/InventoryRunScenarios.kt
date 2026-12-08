package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode.ACCESS_DENIED
import io.github.pt9912.openiam.blf.api.ErrorCode.CONNECTOR_CONFIGURATION_INVALID
import io.github.pt9912.openiam.blf.api.ErrorCode.OBJECT_NOT_FOUND
import io.github.pt9912.openiam.blf.api.TypedValue.Text
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.InventoryAttribute
import io.github.pt9912.openiam.iam.api.InventoryClassification
import io.github.pt9912.openiam.iam.api.InventoryEntryView
import io.github.pt9912.openiam.iam.api.InventoryRunState.COMPLETED
import io.github.pt9912.openiam.iam.api.InventoryRunState.FAILED
import io.github.pt9912.openiam.iam.api.InventoryRunState.RUNNING
import java.util.UUID

/** Anforderung und Lesen des jüngsten abgeschlossenen Berichts (SPEC-363, SPEC-366 Nr. 11 a) und b)). */
internal object InventoryRunScenarios {
    fun request(subject: InventorySubject) {
        val run = InventoryCase(subject)
        val context = run.caller.context(INVENTORY_RUN)
        val old = run.runSeed(31, COMPLETED)
        run.fixture.storedRun(old)
        run.fixture.target(INVENTORY_OTHER, MAPPING_VERSION)
        run.fixture.storedRun(run.runSeed(32, RUNNING, targetId = INVENTORY_OTHER))
        val requestedAt = FIXED_NOW.plusSeconds(5)
        run.fixture.setNow(requestedAt)
        val created = run.port.request(context, INVENTORY_TARGET, "run")
        oracle(created.targetId == INVENTORY_TARGET && created.mappingVersion == MAPPING_VERSION &&
            created.state == RUNNING && created.startedAt == requestedAt && created.endedAt == null &&
            created.failureReason == null && created.requestedBy == actorRecord(run.caller) &&
            created.runId != old.runId) {
            "Angeforderter Lauf: $created"
        }

        run.fixture.target(INVENTORY_TARGET, MAPPING_VERSION + 1)
        val replay = runCatching { run.port.request(context, INVENTORY_TARGET, "run") }.getOrNull()
        oracle(replay == created) { "Wiederholung mit geändertem Abbildungsstand: $replay" }
        expectRejected("zweiter laufender Lauf desselben Ziels") {
            run.port.request(context, INVENTORY_TARGET, "another")
        }
        oracle(run.fixture.runs(INVENTORY_TARGET).toSet() == setOf(old, created) &&
            run.fixture.runs(INVENTORY_TARGET).size == 2) { "Anforderung oder Wiederholung änderte den Laufbestand" }
        val events = run.executed("REQUEST")
        oracle(events.size == 1 && events.single().matchesInventory(
            run.caller, "INVENTORY_RUN", "INVENTORY_RUN", created.runId,
        )) { "Anforderung muss genau einmal den neuen Lauf erfassen: $events" }
        requestDenials(run)
    }

    private fun requestDenials(run: InventoryCase) {
        run.foreignTarget()
        run.fixture.target("without-mapping", null)
        val context = run.caller.context(INVENTORY_RUN)
        expectCode(CONNECTOR_CONFIGURATION_INVALID, "Ziel ohne freigegebene Abbildung") {
            run.port.request(context, "without-mapping", "run-invalid")
        }
        for (target in listOf(INVENTORY_FOREIGN, "missing")) {
            expectCode(OBJECT_NOT_FOUND, "Ziel $target im eigenen Mandanten") {
                run.port.request(context, target, "run-missing")
            }
        }
        run.deniedWithoutTarget(run.caller) {
            run.port.request(run.caller.context(INVENTORY_READ), INVENTORY_FOREIGN, "run-denied")
        }
        oracle(run.fixture.runs("without-mapping").isEmpty() &&
            run.fixture.forTenant(TENANT_B).runs(INVENTORY_FOREIGN).isEmpty()) { "Abweisung hinterließ einen Lauf" }
    }

    fun report(subject: InventorySubject) {
        val run = InventoryCase(subject)
        reportDenials(run)
        val archived = run.runSeed(40, COMPLETED, startedAt = FIXED_NOW.minusSeconds(60))
        val completed = run.runSeed(41, COMPLETED)
        val newer = run.runSeed(42, FAILED, startedAt = FIXED_NOW.minusSeconds(10))
        val service = run.cast.member("report-service", "service-person", IdentityKind.SERVICE)
        val record = reportEntry(2, service.identityId)
        val orphan = reportEntry(10)
        val last = reportEntry(11, run.cast.third.identityId)
        run.fixture.storedRun(archived)
        run.fixture.storedRun(completed, listOf(orphan, last, record))
        run.fixture.storedRun(newer)
        val pages = pages(run, completed.runId)
        val value = record.view.attributes.single()
        oracle(pages == listOf(record.view.copy(attributes = listOf(value.copy(value = null, masked = true))),
            orphan.view, last.view)) { "Bericht, Reihenfolge, Flags oder Auslieferungsmaskierung weichen ab: $pages" }
        val reader = run.cast.third
        run.fixture.allowAttributeRead(reader.actor, service.identityId, "source-label")
        val visible = run.port.report(reader.context(INVENTORY_READ), INVENTORY_TARGET, null, 1)
        oracle(visible.entries.items == listOf(record.view)) { "Berechtigter Leser sieht das Feld nicht: $visible" }
        val audit = run.executed("READ_REPORT")
        oracle(audit.size == 4 && audit.take(3).all {
            it.matchesInventory(run.caller, "INVENTORY_RUN", "INVENTORY_RUN", completed.runId)
        } && audit.last().matchesInventory(reader, "INVENTORY_RUN", "INVENTORY_RUN", completed.runId)) {
            "Lesen erfasst den tatsächlich gelesenen Lauf und Aufrufer: $audit"
        }
    }

    private fun pages(run: InventoryCase, expectedRunId: UUID): List<InventoryEntryView> {
        val context = run.caller.context(INVENTORY_READ)
        val first = run.port.report(context, INVENTORY_TARGET, null, 1)
        oracle(first.runId == expectedRunId && first.entries.items.size == 1 && first.entries.nextCursor != null) {
            "Erste Berichtsseite: $first"
        }
        val second = run.port.report(context, INVENTORY_TARGET, first.entries.nextCursor, 1)
        oracle(second.runId == expectedRunId && second.entries.items.size == 1 && second.entries.nextCursor != null) {
            "Zweite Berichtsseite: $second"
        }
        val last = run.port.report(context, INVENTORY_TARGET, second.entries.nextCursor, 1)
        oracle(last.runId == expectedRunId && last.entries.items.size == 1 && last.entries.nextCursor == null) {
            "Letzte Berichtsseite: $last"
        }
        return first.entries.items + second.entries.items + last.entries.items
    }

    private fun reportDenials(run: InventoryCase) {
        run.foreignTarget()
        run.fixture.forTenant(TENANT_B).storedRun(run.runSeed(48, COMPLETED, targetId = INVENTORY_FOREIGN))
        val context = run.caller.context(INVENTORY_READ)
        expectCode(OBJECT_NOT_FOUND, "Ziel ohne Lauf") { run.port.report(context, INVENTORY_TARGET, null, null) }
        run.fixture.storedRun(run.runSeed(39, RUNNING))
        run.fixture.target(INVENTORY_OTHER, MAPPING_VERSION)
        run.fixture.storedRun(run.runSeed(44, FAILED, targetId = INVENTORY_OTHER))
        for (target in listOf(INVENTORY_TARGET, INVENTORY_OTHER, INVENTORY_FOREIGN, "missing")) {
            expectCode(OBJECT_NOT_FOUND, "kein erreichbarer abgeschlossener Bericht für $target") {
                run.port.report(context, target, null, null)
            }
        }
        run.deniedWithoutTarget(run.caller) {
            run.port.report(run.caller.context(INVENTORY_RUN), INVENTORY_FOREIGN, null, null)
        }
        expectCode(ACCESS_DENIED, "Bericht ohne inventory.read") {
            run.port.report(run.caller.context(INVENTORY_RUN), INVENTORY_TARGET, null, null)
        }
    }

    private fun reportEntry(number: Long, identity: UUID? = null): InventoryReportEntrySeed {
        val orphan = identity == null
        val attribute = InventoryAttribute("label", Text("value-$number"), false)
        val classification = when {
            orphan -> InventoryClassification.ORPHANED
            number == 11L -> InventoryClassification.NOT_ASSIGNABLE
            else -> InventoryClassification.ASSIGNABLE
        }
        val view = InventoryEntryView(
            number, "account-$number", "name-$number", classification, listOfNotNull(identity),
            emptyList(), listOf(attribute), null, serviceAccount = number == 2L, administrativeRights = number == 11L,
        )
        return InventoryReportEntrySeed(view, if (number == 11L) emptyMap() else mapOf("label" to "source-label"))
    }
}
