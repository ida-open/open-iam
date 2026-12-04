package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.RuleEffect
import java.util.UUID

/**
 * `PQP-SC-23` bis `PQP-SC-37`: `objects` und `identities` (SPEC-387 Nr. 1, Nr. 4, Nr. 7, Nr. 9 f)). Jedes Szenario
 * läuft für beide Listen mit demselben Aufbau ([PolicyQueryKind]). `complete` liest ein Szenario nur dort, wo eine
 * unberücksichtigte Regel oder der Aufrufer selbst es bestimmt.
 */
internal object PolicyQueryListCases {
    private const val OK = "a-ok"
    private const val UPDATE_CALL = "attribute.write"
    private val allowance = RuleEffect.ALLOWANCE
    private val prohibition = RuleEffect.PROHIBITION

    private fun PolicyQueryKind.ids(numbers: Iterable<Long>) = numbers.map(::idOf)

    private fun PolicyQueryKind.ids(vararg numbers: Long) = ids(numbers.toList())

    private fun expectPage(
        what: String,
        page: Page,
        items: List<String>,
        complete: Boolean?,
        unconsidered: List<String>,
        model: PackageRef?,
    ) {
        oracle(page.items == items) { "$what: items ${page.items}, erwartet $items" }
        oracle(page.restricted) { "$what: restrictedToReadable ist falsch" }
        oracle(complete == null || page.complete == complete) {
            "$what: complete ${page.complete}, erwartet $complete"
        }
        oracle(page.unconsidered == unconsidered) {
            "$what: unconsidered ${page.unconsidered}, erwartet $unconsidered"
        }
        oracle(page.model == model) { "$what: model ${page.model}, erwartet $model" }
    }

    /** Folgt `nextCursor`, bis keiner mehr steht; so viele Seiten wie Kandidaten sind zu viele. */
    private fun PolicyQueryKind.walk(limit: Int?, guard: Int = 2000): List<Page> {
        val pages = ArrayList<Page>()
        var cursor: String? = null
        do {
            val page = list(ListCall(cursor = cursor, limit = limit))
            pages += page
            cursor = page.nextCursor
            oracle(pages.size <= guard) { "nextCursor endet nicht nach $guard Seiten" }
        } while (cursor != null)
        return pages
    }

    /**
     * Kandidaten sind alle Objekte bzw. Identitäten, aufsteigend nach Kennung, auch wenn sie in anderer Reihenfolge
     * entstanden; gelistet wird, was der Aufrufer lesen darf und dessen Entscheidung `ALLOW` ist (ein Verbot sticht).
     */
    fun listsReadableCandidatesInOrder(kind: PolicyQueryKind) {
        kind.candidates(listOf(6, 3, 5, 1, 2, 4))
        val active = kind.activate(
            kind.readable(setOf(1, 2, 3, 4, 5)), kind.decide(OK, allowance, setOf(5, 2, 6, 3)),
            kind.decide("p-ban", prohibition, setOf(3)),
        )
        val page = kind.list()
        expectPage("Kandidaten", page, kind.ids(2, 5), null, emptyList(), active)
        oracle(page.nextCursor == null) { "alle Kandidaten sind geprüft, und nextCursor steht" }
    }

    /**
     * Für eine abwesende Identität bleiben Regeln mit `call.*` oder `principal.*` unberücksichtigt (`unconsidered`,
     * aufsteigend, nur die der Aktion der Frage), `complete` ist falsch, auch wenn allein ein Verbot unberücksichtigt
     * bleibt; ein Kandidat steht mit `POSSIBLE`, nicht mit allein unberücksichtigter Erlaubnis. Über den Aufrufer
     * selbst gelten sie vollständig: bei `objects` die Liste über `SELF` und über die eigene Identität, bei
     * `identities` die Identität des Aufrufers unter den Kandidaten (`complete` bleibt dort falsch, weil die übrigen
     * Kandidaten abwesend sind).
     */
    fun listsPossibleCandidatesOfAnAbsentIdentity(kind: PolicyQueryKind) {
        kind.candidates(1L..4L)
        val active = kind.activate(
            kind.readable(), kind.decide(OK, allowance, setOf(1, 2, 4)), kind.decide("p-1", prohibition, setOf(1)),
            kind.decide("c-call", allowance, setOf(3)).copy(readsCaller = true),
            kind.decide("b-call", prohibition, setOf(4)).copy(readsCaller = true),
            kind.decide("w-call", allowance).copy(readsCaller = true, action = UPDATE_CALL),
            kind.decide("t-call", allowance).copy(readsCaller = true, typeId = "other-type"),
        )
        expectPage("Abwesende", kind.list(), kind.ids(2, 4), false, listOf("b-call", "c-call"), active)
        when (kind) {
            is ObjectsKind -> {
                expectPage("Handelnder", kind.list(ListCall(self = true)), kind.ids(2, 3), true, emptyList(), active)
                kind.callerIs(OWN_IDENTITY)
                val own = kind.list(ListCall(own = true))
                expectPage("eigene Identität", own, kind.ids(2, 3), true, emptyList(), active)
            }
            is IdentitiesKind -> {
                kind.callerIs(3)
                expectPage("Aufrufer", kind.list(), kind.ids(2, 3, 4), false, listOf("b-call", "c-call"), active)
            }
        }
        val banOnly = kind.activate(
            kind.readable(), kind.decide(OK, allowance, setOf(1, 2)),
            kind.decide("b-call", prohibition, setOf(4)).copy(readsCaller = true), packageId = "ban-only",
        )
        expectPage("allein unberücksichtigtes Verbot", kind.list(), kind.ids(1, 2), false, listOf("b-call"), banOnly)
    }

    /**
     * Über eine nicht aktive Identität ist die Entscheidung `DENY`: die Liste ist leer, über eine aktive nicht
     * (`objects`); eine nicht aktive Identität steht nicht in der Liste (`identities`).
     */
    fun skipsIdentitiesThatAreNotActive(kind: PolicyQueryKind) {
        val fixture = kind.setup.fixture
        val tenant = kind.setup.tenantId
        if (kind is IdentitiesKind) {
            kind.candidates(listOf(1, 2, 4))
            kind.inactiveCandidate(3)
        } else {
            kind.candidates(1L..3L)
            fixture.addIdentity(tenant, identityOf(GONE), active = false)
        }
        kind.activate(kind.readable(), kind.decide(OK, allowance))
        val listed = kind.list().items
        oracle(listed == kind.ids(if (kind is IdentitiesKind) listOf(1L, 2, 4) else listOf(1L, 2, 3))) {
            "die Liste einer aktiven Identität nennt $listed"
        }
        if (kind is ObjectsKind) {
            kind.subject = GONE
            oracle(kind.list().items.isEmpty()) { "die Liste einer nicht aktiven Identität nennt Objekte" }
        }
    }

    /**
     * Höchstens `limit` Einträge, ohne Angabe 100, und `nextCursor`, solange Kandidaten fehlen: bei genau `limit` und
     * bei mehr Kandidaten als `limit`; jeder Kandidat steht genau einmal; eine leere Liste ohne `nextCursor` ist kein
     * Fehler; ein `limit` unter 1 oder über der Grenze ist `SCHEMA_VALIDATION_FAILED`.
     */
    fun pagesThroughTheCandidates(kind: PolicyQueryKind) {
        kind.candidates(1L..5L)
        val active = kind.activate(kind.readable(), kind.decide(OK, allowance))
        val twos = kind.walk(2)
        oracle(twos.map { it.items } == listOf(kind.ids(1, 2), kind.ids(3, 4), kind.ids(5))) {
            "Seiten zu 2: ${twos.map { it.items }}"
        }
        oracle(twos.map { it.nextCursor != null } == listOf(true, true, false)) { "nextCursor je Seite zu 2" }
        oracle(twos.all { it.restricted && it.model == active }) { "restrictedToReadable oder model einer Seite" }
        val fours = kind.walk(4)
        oracle(fours.map { it.items } == listOf(kind.ids(1, 2, 3, 4), kind.ids(5))) { "Seiten zu 4" }
        for (limit in listOf(5, 6, kind.setup.fixture.maxLimit)) {
            val page = kind.list(ListCall(limit = limit))
            oracle(page.items == kind.ids(1, 2, 3, 4, 5) && page.nextCursor == null) {
                "limit $limit: items ${page.items}, nextCursor ${page.nextCursor}"
            }
        }
        val one = kind.list(ListCall(limit = 1))
        oracle(one.items == kind.ids(1) && one.nextCursor != null) { "limit 1: ${one.items}, ${one.nextCursor}" }
        for (limit in listOf(0, -1, kind.setup.fixture.maxLimit + 1)) {
            expectInvalid("Liste mit limit $limit") { kind.list(ListCall(limit = limit)) }
        }
        kind.candidates(6L..101L)
        val all = kind.walk(null)
        oracle(all.map { it.items.size } == listOf(DEFAULT_LIMIT, 1)) {
            "Seiten ohne limit: ${all.map { it.items.size }}"
        }
        oracle(all.flatMap { it.items } == kind.ids(1L..101L)) { "die Seiten nennen nicht jeden Kandidaten einmal" }
        kind.activate(kind.readable(), kind.decide(OK, allowance, emptySet()), packageId = "none")
        val none = kind.list()
        oracle(none.items.isEmpty() && none.nextCursor == null) { "leere Liste: ${none.items}, ${none.nextCursor}" }
    }

    /**
     * Eine Seite prüft höchstens `POLICY_QUERY_SCAN_SIZE` Kandidaten: Steht der erste gelistete an der Stelle der
     * Grenze, kommt er auf die erste Seite, der folgende auf die zweite; steht keiner in den geprüften, ist die Seite
     * leer und trägt `nextCursor`.
     */
    fun scansAtMostTheScanSize(kind: PolicyQueryKind) {
        val size = kind.setup.fixture.scanSize.toLong()
        kind.candidates(1L..size + 1)
        kind.activate(kind.readable(), kind.decide(OK, allowance, setOf(size, size + 1)))
        val both = kind.walk(null)
        oracle(both.map { it.items } == listOf(kind.ids(size), kind.ids(size + 1))) {
            "Seiten bei Kandidat $size und ${size + 1}: ${both.map { it.items }}"
        }
        kind.activate(kind.readable(), kind.decide(OK, allowance, setOf(size + 1)), packageId = "last")
        val last = kind.walk(null)
        oracle(last.map { it.items } == listOf(emptyList(), kind.ids(size + 1))) {
            "Seiten bei Kandidat ${size + 1}: ${last.map { it.items }}"
        }
        oracle(last.map { it.nextCursor != null } == listOf(true, false)) { "nextCursor der leeren Seite fehlt" }
    }

    /**
     * Scheitert bei einem lesbaren Kandidaten die Entscheidung oder bei einem Kandidaten die Lesbarkeit, scheitert der
     * Abruf als Ganzes mit dem Code, ohne Teilergebnis; die Entscheidung eines nicht lesbaren Kandidaten wird nicht
     * gestellt.
     */
    fun failsAsAWholeWithoutAPartialResult(kind: PolicyQueryKind) {
        kind.candidates(1L..4L)
        val unavailable = ErrorCode.POLICY_UNAVAILABLE
        kind.activate(
            kind.readable(setOf(1, 2, 3, 4)), kind.decide(OK, allowance),
            kind.decide("f-decide", allowance, setOf(3)).copy(fails = unavailable),
        )
        expectCode(unavailable, "Liste mit gescheiterter Entscheidung") { kind.list() }
        kind.activate(
            kind.readable(setOf(1, 2, 3)), kind.decide(OK, allowance, setOf(1, 2, 3)),
            kind.decide("f-decide", allowance, setOf(4)).copy(fails = unavailable), packageId = "unreadable",
        )
        val page = kind.list()
        oracle(page.items == kind.ids(1, 2, 3)) {
            "ein nicht lesbarer Kandidat mit scheiternder Entscheidung: ${page.items}"
        }
        val exceeded = ErrorCode.POLICY_LIMIT_EXCEEDED
        kind.activate(
            kind.readable(), kind.decide(OK, allowance), kind.readable(setOf(3), "f-read").copy(fails = exceeded),
            packageId = "unreadable-fails",
        )
        expectCode(exceeded, "Liste mit gescheiterter Lesbarkeit") { kind.list() }
    }

    /**
     * `attribute.*` und `calculated.value.*` verlangen `attributeId`, `relation.*` `relationTypeId` und `targetId`
     * (sonst `SCHEMA_VALIDATION_FAILED`); ohne `policy.query` am Identitätsobjekt bzw. Zielobjekt ist die Abfrage über
     * andere `ACCESS_DENIED`, über den Aufrufer selbst nicht.
     */
    fun checksTheFormAndPolicyQuery(kind: PolicyQueryKind) {
        kind.candidates(1L..2L)
        kind.activate(kind.readable(), kind.decide(OK, allowance))
        val node = UUID.nameUUIDFromBytes(byteArrayOf(1))
        for (action in listOf("attribute.read", "attribute.write", "calculated.value.read")) {
            expectInvalid("Liste zu $action ohne attributeId") { kind.list(ListCall(action = action)) }
            kind.list(ListCall(action = action, attributeId = "a"))
        }
        for (action in listOf("relation.create", "relation.delete")) {
            expectInvalid("Liste zu $action ohne relationTypeId") {
                kind.list(ListCall(action = action, targetId = node))
            }
            expectInvalid("Liste zu $action ohne targetId") {
                kind.list(ListCall(action = action, relationTypeId = "member"))
            }
            kind.list(ListCall(action = action, relationTypeId = "member", targetId = node))
        }
        kind.setup.activate(kind.readable(), kind.decide(OK, allowance), granted = false, packageId = "no-query")
        expectDenied("Liste ohne policy.query") { kind.list() }
        if (kind is ObjectsKind) {
            oracle(kind.list(ListCall(self = true)).items == kind.ids(1, 2)) {
                "die Liste über den Aufrufer braucht policy.query"
            }
        }
    }

    /**
     * Ohne aktives Modell ist jede Entscheidung `DENY` und `model` fehlt: der Aufrufer fragt über sich selbst und
     * bekommt eine leere Liste ohne `nextCursor` und ohne `model`, `check` ein `DENY` ohne `model`; mit einem Modell
     * stehen die Kandidaten und der aktive Stand.
     */
    fun answersWithoutAnActiveModel(subject: PolicyQuerySubject) = with(ObjectsKind(PolicyQuerySetup(subject))) {
        candidates(1L..2L)
        val none = list(ListCall(self = true))
        oracle(none.items.isEmpty() && none.nextCursor == null && none.restricted) {
            "Liste ohne Modell: ${none.items}"
        }
        oracle(none.model == null) { "Liste ohne Modell nennt model ${none.model}" }
        val asked = PolicyQueryCheckCases.ask(QuerySubject.Self, READ)
        val decided = setup.port.check(setup.caller, listOf(asked)).single()
        oracle(decided.outcome == QueryOutcome.DENY && decided.model == null) { "check ohne Modell: $decided" }
        val active = setup.activate(readable(), decide(OK, allowance), granted = false)
        expectPage("Liste mit Modell", list(ListCall(self = true)), ids(1, 2), true, emptyList(), active)
    }

    private const val READ = "object.read"
    private const val GONE = 3L
    private const val OWN_IDENTITY = 9L
    private const val DEFAULT_LIMIT = 100
}
