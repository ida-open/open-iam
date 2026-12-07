package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.CampaignState
import io.github.pt9912.openiam.iam.api.CampaignView
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RecertificationItemStatus
import java.util.UUID

/** Die Szenarien von `RecertificationPort.get` und `report` (SPEC-312 Nr. 6 und 9, SPEC-314 Nr. 8 e)). */
internal object ReportScenarios {
    private val denied = ErrorCode.ACCESS_DENIED
    private val schema = ErrorCode.SCHEMA_VALIDATION_FAILED
    private const val POSITIONS = DEFAULT_LIMIT + 5

    /** Wer lesen darf, vor der Existenz; Kopf und Positionen des Berichts; Ordnung, `limit` und Cursor. */
    fun reads(subject: RecertificationSubject) {
        val run = CampaignRun(subject)
        val role = run.role()
        repeat(POSITIONS) { run.holder(role) }
        val view = run.started(listOf(role))
        readsWhatMayBeRead(run, view)
        readsTheReport(run, view)
        limitsTheReport(run, view)
    }

    private fun readsWhatMayBeRead(run: CampaignRun, view: CampaignView) {
        val officer = run.person()
        val stranger = run.person()
        oracle(run.get(view.campaignId, run.reader, CAMPAIGN_READ) == view) { "get mit recertification.read" }
        oracle(run.get(view.campaignId, run.reviewer, CAMPAIGN_DECIDE) == view) { "get durch einen Prüfenden" }
        oracle(run.get(view.campaignId, officer, CAMPAIGN_ESCALATION) == view) {
            "get mit recertification.escalation.decide"
        }
        for ((label, who, permissions) in listOf(
            Triple("einen Prüfenden ohne recertification.decide", run.reviewer, emptyList<String>()),
            Triple("eine Person mit recertification.decide ohne Benennung", stranger, listOf(CAMPAIGN_DECIDE)),
            Triple("die Anlegende mit recertification.manage", run.creator, listOf(CAMPAIGN_MANAGE)),
            Triple("eine Person mit anderen Erlaubnissen", stranger, listOf(CAMPAIGN_MANAGE, REQ_READ, REQ_APPROVE)),
        )) {
            expectCode(denied, "get durch $label") { run.get(view.campaignId, who, *permissions.toTypedArray()) }
            expectCode(denied, "report durch $label") { run.report(view.campaignId, who, *permissions.toTypedArray()) }
        }
        oracle(run.get(view.campaignId, stranger, CAMPAIGN_APPROVE) == view) {
            "get allein mit recertification.approve"
        }
        expectCode(denied, "report allein mit recertification.approve") {
            run.report(view.campaignId, stranger, CAMPAIGN_APPROVE)
        }
        val unknown = uuid(0x777)
        expectCode(denied, "get einer unbekannten Kennung ohne Erlaubnis") { run.get(unknown, stranger) }
        expectCode(denied, "report einer unbekannten Kennung ohne Erlaubnis") { run.report(unknown, stranger) }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get einer unbekannten Kennung") {
            run.get(unknown, run.reader, CAMPAIGN_READ)
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "report einer unbekannten Kennung") {
            run.report(unknown, run.reader, CAMPAIGN_READ)
        }
        val inB = run.reader.context(CAMPAIGN_READ, tenant = TENANT_B, identified = false)
        for (id in listOf(unknown, view.campaignId)) {
            expectCode(ErrorCode.OBJECT_NOT_FOUND, "get im Mandanten B für $id") { run.port.get(inB, id) }
            expectCode(ErrorCode.OBJECT_NOT_FOUND, "report im Mandanten B für $id") {
                run.port.report(inB, id, null, null)
            }
        }
        expectCode(denied, "get im Mandanten B ohne Erlaubnis") {
            run.port.get(run.reader.context(tenant = TENANT_B, identified = false), view.campaignId)
        }
    }

    /** SPEC-312 Nr. 6: Kopf in jeder Seite gleich, Positionen aufsteigend nach `assignmentId`, ihre Felder. */
    private fun readsTheReport(run: CampaignRun, view: CampaignView) {
        val before = run.peek(view)
        val all = run.report(view.campaignId, run.reader, CAMPAIGN_READ, limit = MAX_LIMIT)
        val headOk = all.campaignId == view.campaignId && all.state == CampaignState.RUNNING
        oracle(headOk && all.autoRevokeBlocked == null) {
            "Kopf des Berichts: ${all.campaignId} ${all.state} ${all.autoRevokeBlocked}"
        }
        val items = all.items.items
        oracle(items.size == POSITIONS && all.items.nextCursor == null) { "Positionen: ${items.size}" }
        oracle(items.map { it.assignmentId } == items.map { it.assignmentId }.sortedWith(UNSIGNED_ID_ORDER)) {
            "Positionen nicht aufsteigend nach assignmentId als vorzeichenlose Bytefolge"
        }
        oracle(items.all { it.status == RecertificationItemStatus.OPEN && it.identityKind == IdentityKind.PERSON &&
            it.responsible == null && it.represented == null && it.decidedBy == null && it.overdueAt == null }) {
            "Felder der Positionen: ${items.first()}"
        }
        oracle(run.peek(view) == before) { "report ändert die Kampagne" }
        val head = run.report(view.campaignId, run.reviewer, CAMPAIGN_DECIDE, limit = 7)
        oracle(head.campaignId == all.campaignId && head.state == all.state && head.items.items == items.take(7)) {
            "erste Seite des Prüfenden: ${head.items}"
        }
        val decided = run.decide(view, items[3])
        val after = run.report(view.campaignId, run.reader, CAMPAIGN_READ, limit = MAX_LIMIT).items.items[3]
        oracle(after.status == RecertificationItemStatus.CONFIRMED && after.version == decided.version &&
            after.decidedBy == decided.decidedBy && after.decidedAt == decided.decidedAt) {
            "Bericht nach decide: $after"
        }
    }

    /** `limit` nach der Berechtigung und vor der Existenz; Rand von `limit`, Cursor über alle Seiten. */
    private fun limitsTheReport(run: CampaignRun, view: CampaignView) {
        val stranger = run.person()
        expectCode(denied, "report mit limit 0 ohne Erlaubnis") { run.report(view.campaignId, stranger, limit = 0) }
        expectCode(schema, "report einer unbekannten Kennung mit limit 0") {
            run.report(uuid(0x777), run.reader, CAMPAIGN_READ, limit = 0)
        }
        val inB = run.reader.context(CAMPAIGN_READ, tenant = TENANT_B, identified = false)
        expectCode(schema, "report im Mandanten B mit limit 0") { run.port.report(inB, view.campaignId, null, 0) }
        expectCode(denied, "report im Mandanten B mit limit 0 ohne Erlaubnis") {
            run.port.report(run.reader.context(tenant = TENANT_B, identified = false), view.campaignId, null, 0)
        }
        checksTheLimit("report von recertification", POSITIONS) { limit ->
            val page = run.report(view.campaignId, run.reader, CAMPAIGN_READ, limit = limit).items
            page.items.size to (page.nextCursor != null)
        }
        val exact = run.report(view.campaignId, run.reader, CAMPAIGN_READ, limit = POSITIONS).items
        oracle(exact.items.size == POSITIONS && exact.nextCursor == null) {
            "report mit limit gleich der Zahl der Positionen"
        }
        val expected = run.items(view).map { it.assignmentId }
        val seen = ArrayList<UUID>()
        val progress = CampaignPageProgress()
        var cursor: String? = null
        do {
            val report = run.report(view.campaignId, run.reader, CAMPAIGN_READ, cursor = cursor, limit = 10)
            oracle(report.state == CampaignState.RUNNING && report.autoRevokeBlocked == null) {
                "Kopf des Berichts auf der Seite ab $cursor: ${report.state}"
            }
            progress.check(report.items)
            seen += report.items.items.map { it.assignmentId }
            cursor = report.items.nextCursor
        } while (cursor != null && seen.size <= POSITIONS)
        oracle(seen == expected) { "report mit limit 10 und Cursor: ${seen.size} statt ${expected.size} Positionen" }
    }
}
