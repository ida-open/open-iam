package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AccessRequestState
import io.github.pt9912.openiam.iam.api.AccessRequestView
import java.util.UUID

/** Die Szenarien von `AccessRequestPort.get` und `list` (SPEC-310 Nr. 7, SPEC-314 Nr. 8 e)). */
internal object ReadScenarios {
    private val denied = ErrorCode.ACCESS_DENIED

    /** SPEC-310 Nr. 7 a) bis d): wer lesen darf, vor der Existenz; dazu `list` und der Mandant B. */
    fun readsAndLists(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        val named = run.person()
        val second = run.person()
        val view = run.submit(run.role(listOf(owners(1), named(2, named.actor, second.actor))))
        readsAsRequesterOwnerAndReader(run, view)
        readsAsNamedApprover(run, named, second, view)
        readsAsManager(run)
        readsUnknownAndForeign(run, view)
        listsWhatTheCallerMayRead(run)
        limitsTheList(run)
    }

    private fun get(run: RequestRun, view: AccessRequestView, who: Member, vararg permissions: String) =
        run.get(view.requestId, who, *permissions)

    /** Antragsteller ohne Berechtigung; Verantwortliche und Vorgesetzte allein mit `access.request.approve`. */
    private fun readsAsRequesterOwnerAndReader(run: RequestRun, view: AccessRequestView) {
        oracle(get(run, view, run.requester) == view) { "get durch den Antragsteller" }
        oracle(get(run, view, run.approver, REQ_APPROVE) == view) { "get durch einen Verantwortlichen" }
        oracle(get(run, view, run.reader, REQ_READ) == view) { "get durch einen Leser mit access.request.read" }
        expectCode(denied, "get durch einen Verantwortlichen ohne access.request.approve") {
            get(run, view, run.approver)
        }
        expectCode(denied, "get durch einen Verantwortlichen mit anderen Erlaubnissen") {
            get(run, view, run.approver, REQ_SELF, REQ_OTHER)
        }
        expectCode(denied, "get durch eine Person ohne Stellung mit access.request.approve") {
            get(run, view, run.person(), REQ_APPROVE)
        }
        expectCode(denied, "get durch eine Person ohne Stellung mit access.request.self und .other") {
            get(run, view, run.reader, REQ_SELF, REQ_OTHER)
        }
        expectCode(denied, "get durch einen zweiten Principal der Person des Antragstellers") {
            get(run, view, run.cast.sameAsProposer, REQ_SELF, REQ_OTHER)
        }
        val beneficiary = run.submit(run.role(), who = run.approver, identity = run.requester.identityId)
        expectCode(denied, "get durch den Begünstigten") { get(run, beneficiary, run.requester) }
        oracle(get(run, beneficiary, run.approver) == beneficiary) { "get durch den Antragsteller eines anderen" }
    }

    /** SPEC-310 Nr. 7 d): wer die Anfrage jetzt entscheiden darf, auch als benannter Genehmigender. */
    private fun readsAsNamedApprover(run: RequestRun, named: Member, second: Member, view: AccessRequestView) {
        expectCode(denied, "get durch einen benannten Genehmigenden der zweiten Stufe in der ersten") {
            get(run, view, named, REQ_APPROVE)
        }
        listsNamed(run, view, named, false)
        val first = run.approve(view)
        oracle(get(run, first, run.approver, REQ_APPROVE) == first) { "get durch den Verantwortlichen nach Zustimmung" }
        expectCode(denied, "get durch einen benannten Genehmigenden der zweiten Stufe ohne access.request.approve") {
            get(run, first, named)
        }
        oracle(get(run, first, named, REQ_APPROVE) == first) { "get durch den Genehmigenden der offenen Stufe" }
        listsNamed(run, first, named, true)
        run.fixture.setNow(first.dueAt.minusSeconds(1))
        oracle(get(run, first, named, REQ_APPROVE) == first) { "get eine Sekunde vor dueAt" }
        listsNamed(run, first, named, true)
        run.fixture.setNow(first.dueAt)
        expectCode(denied, "get durch den benannten Genehmigenden ab dueAt") { get(run, first, named, REQ_APPROVE) }
        listsNamed(run, first, named, false)
        run.fixture.setNow(FIXED_NOW)
        val middle = run.approve(first, named)
        oracle(middle.state == AccessRequestState.REQUESTED) { "approve der ersten von zwei Zustimmungen: $middle" }
        expectCode(denied, "get durch den benannten Genehmigenden nach seiner Zustimmung") {
            get(run, middle, named, REQ_APPROVE)
        }
        oracle(get(run, middle, second, REQ_APPROVE) == middle) { "get durch den zweiten benannten Genehmigenden" }
        listsNamed(run, middle, named, false)
        listsNamed(run, middle, second, true)
        val stages = listOf(owners(1), named(1, named.actor))
        val ended = run.reject(run.approve(run.submit(run.role(stages))), named)
        expectCode(denied, "get durch den benannten Genehmigenden nach dem Ende der Anfrage") {
            get(run, ended, named, REQ_APPROVE)
        }
        listsNamed(run, ended, named, false)
        oracle(get(run, ended, run.requester) == ended) { "get des Antragstellers nach dem Ende der Anfrage" }
    }

    private fun listsNamed(run: RequestRun, view: AccessRequestView, who: Member, expected: Boolean) {
        val listed = run.page(who, REQ_APPROVE).items.any { it.requestId == view.requestId }
        oracle(listed == expected) { "list für ${who.name}: Antrag ${view.requestId}, Sichtbarkeit erwartet $expected" }
    }

    /** SPEC-310 Nr. 7 b): die wirksame Vorgesetzte des Begünstigten mit `access.request.approve`. */
    private fun readsAsManager(run: RequestRun) {
        val staff = run.person()
        val current = run.person()
        val former = run.person()
        run.fixture.manager(staff.identityId, former.identityId)
        run.fixture.manager(staff.identityId, current.identityId)
        val view = run.submit(run.role(listOf(owners(1))), who = staff)
        oracle(get(run, view, current, REQ_APPROVE) == view) { "get durch die Vorgesetzte des Begünstigten" }
        expectCode(denied, "get durch die Vorgesetzte ohne access.request.approve") { get(run, view, current) }
        expectCode(denied, "get durch eine frühere Vorgesetzte") { get(run, view, former, REQ_APPROVE) }
    }

    /** SPEC-126: ohne Leserecht `ACCESS_DENIED` vor jeder Aussage über Existenz; SPEC-300 Nr. 6: Mandant B. */
    private fun readsUnknownAndForeign(run: RequestRun, view: AccessRequestView) {
        val unknown = uuid(0x777)
        expectCode(denied, "get einer unbekannten Kennung ohne access.request.read") {
            run.get(unknown, run.person(), REQ_SELF, REQ_OTHER)
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get einer unbekannten Kennung mit access.request.read") {
            run.get(unknown, run.reader, REQ_READ)
        }
        val inB = run.reader.context(REQ_READ, tenant = TENANT_B, identified = false)
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get einer unbekannten Kennung im Mandanten B") {
            run.port.get(inB, unknown)
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get im Mandanten B") { run.port.get(inB, view.requestId) }
        expectCode(denied, "get im Mandanten B ohne access.request.read") {
            run.port.get(run.reader.context(tenant = TENANT_B, identified = false), view.requestId)
        }
    }

    /** Eine Liste enthält allein, was der Aufrufer lesen darf; Mandant B sieht nichts, die Form kommt zuerst. */
    private fun listsWhatTheCallerMayRead(run: RequestRun) {
        val own = (1..2).map { run.submit(run.role(listOf(owners(1)), listOf(run.approver.actor))) }
        val owned = run.submit(run.role(listOf(owners(1)), listOf(run.third.actor)), who = run.approver)
        val foreignOwner = run.submit(run.role(listOf(owners(1)), listOf(run.third.actor)), who = run.reader)
        val everything = run.all()
        oracle(everything.size >= own.size + 2) { "list mit access.request.read: ${everything.size} Anfragen" }
        val ownIds = own.map { it.requestId }.toSet()
        val mine = run.page(run.requester).items
        val mineOnly = mine.all { it.requester.principalId == run.requester.name }
        oracle(mine.map { it.requestId }.containsAll(ownIds) && mineOnly) {
            "list des Antragstellers nennt fremde Anfragen oder lässt eigene aus: ${mine.map { it.requestId }}"
        }
        oracle(run.page(run.person()).items.isEmpty()) { "list einer Person ohne Stellung nennt Anfragen" }
        val asOwner = run.page(run.approver, REQ_APPROVE).items.map { it.requestId }.toSet()
        oracle(asOwner.containsAll(ownIds + owned.requestId) && foreignOwner.requestId !in asOwner) {
            "list der Verantwortlichen mit access.request.approve: $asOwner"
        }
        val withoutApprove = run.page(run.approver).items
        oracle(withoutApprove.any { it.requestId == owned.requestId } &&
            withoutApprove.all { it.requester.principalId == run.approver.name }) {
            "list der Verantwortlichen ohne access.request.approve nennt Anfragen anderer Antragsteller"
        }
        val asSecond = run.page(run.third, REQ_APPROVE).items.map { it.requestId }.toSet()
        oracle(asSecond.containsAll(setOf(owned.requestId, foreignOwner.requestId)) && asSecond.none { it in ownIds }) {
            "list des zweiten Verantwortlichen: $asSecond"
        }
        val inB = run.reader.context(REQ_READ, tenant = TENANT_B, identified = false)
        oracle(run.port.list(inB, null, null, null).items.isEmpty()) {
            "list im Mandanten B nennt Anfragen des Mandanten A"
        }
        val schema = ErrorCode.SCHEMA_VALIDATION_FAILED
        expectCode(schema, "list ohne Erlaubnis mit limit 0") { run.page(run.person(), limit = 0) }
        expectCode(schema, "list im Mandanten B mit limit 0") {
            run.port.list(run.reader.context(tenant = TENANT_B, identified = false), null, null, 0)
        }
    }

    /** SPEC-288: Ordnung, `limit` und Cursor zählen allein lesbare Einträge; `limit` am Rand. */
    private fun limitsTheList(run: RequestRun) {
        repeat(DEFAULT_LIMIT + 1) {
            run.submit(run.role(listOf(owners(1)), listOf(run.third.actor)), who = run.reader)
        }
        val everything = run.page(run.reader, REQ_READ, limit = MAX_LIMIT).items
        oracle(everything.map { it.requestId } == everything.map { it.requestId }.sortedWith(UNSIGNED_ID_ORDER)) {
            "list nicht aufsteigend nach requestId als vorzeichenlose Bytefolge"
        }
        checksTheLimit("list von access-request", everything.size) { limit ->
            val page = run.page(run.reader, REQ_READ, limit = limit)
            page.items.size to (page.nextCursor != null)
        }
        val exact = run.page(run.reader, REQ_READ, limit = everything.size)
        oracle(exact.items.size == everything.size && exact.nextCursor == null) {
            "list mit limit gleich der Zahl der Anfragen"
        }
        val owned = run.page(run.third, REQ_APPROVE, limit = MAX_LIMIT).items.map { it.requestId }
        var cursor: String? = null
        val seen = ArrayList<UUID>()
        do {
            val page = run.page(run.third, REQ_APPROVE, cursor = cursor, limit = 1)
            oracle(page.items.size == 1) { "list mit limit 1 liefert ${page.items.size} Einträge" }
            seen += page.items.map { it.requestId }
            cursor = page.nextCursor
        } while (cursor != null && seen.size <= owned.size)
        oracle(seen == owned) { "list mit limit 1 und Cursor: $seen, erwartet $owned" }
    }
}
