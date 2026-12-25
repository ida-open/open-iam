package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.policy.ModelFixture.CASE
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.MEASURE
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PRINCIPAL
import io.github.pt9912.openiam.blf.policy.ModelFixture.PARENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.REQUEST
import io.github.pt9912.openiam.blf.policy.ModelFixture.STATE
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.decimal
import io.github.pt9912.openiam.blf.policy.ModelFixture.edge
import io.github.pt9912.openiam.blf.policy.ModelFixture.identity
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.objectResource
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.principal
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation
import io.github.pt9912.openiam.blf.policy.ModelFixture.request
import io.github.pt9912.openiam.blf.policy.ModelFixture.role
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.time
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Lesen der Prüffälle eines Modells über `PolicyModelCompiler.checkCandidate` (SPEC-388 Nr. 1 c)): Form nach
 * SPEC-384 Nr. 4, Verstöße nach Nr. 4 d) mit dem Bericht nach SPEC-387 Nr. 9 b) (Feldpfad nach (1), ohne `ruleId`
 * nach (2)) und das Ergebnis je Fall.
 *
 * Grenze: Dass die Ausgangslage gelesen wird, zeigt ein Fall über das Ergebnis einer Auswertung; deren Regeln
 * (SPEC-385) setzen die Fälle voraus und belegen sie nicht. Die Kennung der Korrelation im Aufruf und die Kennungen
 * der Beziehungen der Ausgangslage sind nicht beobachtbar und nicht geprüft.
 *
 * @spec SPEC-388 Nr. 1 c) Bericht für die Prüffälle aus checkCandidate
 */
class ModelCaseReadTest {
    private val stranger = mapOf("principal" to mapOf("issuer" to ISSUER, "principalId" to "stranger"))

    private fun withCases(vararg cases: Map<String, Any>, rules: List<Map<String, Any>> = listOf(readRule())) =
        check(model(rules = rules, cases = cases.toList()))

    private fun withState(state: Map<String, Any>): ModelCheckReport = withCases(case(state = state))

    private fun withRequest(request: Map<String, Any>): ModelCheckReport = withCases(case(request = request))

    private fun result(id: String, expected: TestExpectation, actual: TestOutcome) =
        ModelTestResult(id, expected, actual, expected.name == actual.name)

    /**
     * `passed` ist wahr genau dann, wenn das Ergebnis dem erwarteten gleicht, in der Reihenfolge der Fälle (SPEC-384
     * Nr. 4, SPEC-387 Nr. 9 b)). Die Rolle mit der Berechtigung wirkt nur an der Identität in `assignedTo` (Nr. 4 a)).
     *
     * @spec SPEC-384 Nr. 4 und 4 a)
     * @spec SPEC-387 Nr. 9 b) Prüffallergebnis
     * @spec LH-FA-50 e) erwartete Entscheidung aus der Ausgangslage
     */
    @Test
    fun `ein Fall besteht genau bei gleichem Ergebnis in der Reihenfolge der Faelle`() {
        val unassigned = state(roles = listOf(role(assignedTo = emptyList())))
        val allow = case("c_allow")
        val missed = case("c_missed", state = unassigned)
        val deny = case("c_deny", "DENY", state = unassigned)
        assertEquals(
            listOf(
                result("c_allow", TestExpectation.ALLOW, TestOutcome.ALLOW),
                ModelTestResult("c_missed", TestExpectation.ALLOW, TestOutcome.DENY, false),
                result("c_deny", TestExpectation.DENY, TestOutcome.DENY),
            ),
            withCases(allow, missed, deny).testResults,
        )
        assertEquals(listOf("c_deny", "c_allow"), withCases(deny, allow).testResults.map { it.caseId })
    }

    /**
     * Ein geschütztes Attribut ohne zutreffende Erlaubnis ergibt beim Lesen das `onDenied` seines Eintrags in
     * `protectedAttributes`, beim Schreiben `DENY` (SPEC-384 Nr. 1, SPEC-385 Nr. 7 a)); der Fall besteht bei diesem
     * Ergebnis (SPEC-387 Nr. 9 b)).
     *
     * @spec SPEC-384 Nr. 1
     * @spec SPEC-385 Nr. 7 a)
     * @spec SPEC-387 Nr. 9 b) Prüffallergebnis
     */
    @Test
    fun `geschuetztes Attribut ergibt beim Lesen sein onDenied`() {
        val protected = listOf(
            mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "HIDE"),
            mapOf("typeId" to "document", "attributeId" to "rank", "onDenied" to "DENY"),
        )
        fun ask(action: String, attribute: String) = request(action) + ("attributeId" to attribute)
        val cases = listOf(
            case("c_hide", "HIDE", request = ask("attribute.read", "name")),
            case("c_deny", "DENY", request = ask("attribute.read", "rank")),
            case("c_write", "DENY", request = ask("attribute.write", "name")),
        )
        assertEquals(
            listOf(
                result("c_hide", TestExpectation.HIDE, TestOutcome.HIDE),
                result("c_deny", TestExpectation.DENY, TestOutcome.DENY),
                result("c_write", TestExpectation.DENY, TestOutcome.DENY),
            ),
            check(model(protected = protected, cases = cases)).testResults,
        )
    }

    /**
     * `expected` ist `ALLOW`, `DENY` oder `HIDE`; `FAILED` ist nicht erwartbar und besteht so nie (SPEC-384 Nr. 4).
     *
     * @spec SPEC-384 Nr. 4
     */
    @Test
    fun `FAILED und unbekannte Erwartung werden abgewiesen`() {
        withCases(case(expected = "FAILED")).rejected("$CASE.expected")
        withCases(case(expected = "allow")).rejected("$CASE.expected")
        withCases(case() - "expected").rejected("$CASE.expected")
        withCases(case() - "caseId").rejected("$CASE.caseId")
    }

    /**
     * `request` nennt genau eines von `principal` und `process` (SPEC-384 Nr. 4 c)); der Feldpfad nennt `request`
     * (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-384 Nr. 4 c)
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `genau eines von principal und process`() {
        val process = mapOf("process" to mapOf("packageId" to "flow.v1", "definitionId" to "approve"))
        withRequest(request() + process).rejected(REQUEST)
        withRequest(request() - "principal").rejected(REQUEST)
    }

    /**
     * Die Frage eines Prozesses trägt `process` und keinen Principal; eine Erlaubnis mit `process` gilt allein für
     * die Frage desselben Prozesses (SPEC-384 Nr. 2 g), Nr. 4 c), SPEC-385 Nr. 1 und Nr. 2). `process.packageId` ist
     * eine Paketkennung nach SPEC-463 Nr. 1 a); Leerzeichen werden abgewiesen.
     *
     * @spec SPEC-384 Nr. 2 g) und Nr. 4 c) Prozesskennung der Anfrage und Bindung an die Regel
     * @spec SPEC-385 Nr. 1 und 2 Erlaubnis bei passender Paket- und Prozesskennung
     * @spec LH-FA-50 e) erwartete Prozessentscheidung aus der Ausgangslage
     * @spec SPEC-463 Nr. 1 a) Leerzeichen in einer Paketkennung der Prozessfrage
     */
    @Test
    fun `Prozessfrage wird mit ihrem Prozess gelesen`() {
        val processRule = rule("proc", "relation.create") + mapOf(
            "target" to "ANY", "process" to mapOf("packageId" to "flow.v1", "definitionId" to "approve"),
        )
        fun asked(definition: String, packageId: String = "flow.v1") = request(
            "relation.create", objectResource(),
            mapOf("process" to mapOf("packageId" to packageId, "definitionId" to definition)),
        ) + mapOf("relationTypeId" to "document_unit", "targetRef" to UNIT.toString())
        withCases(
            case("same", request = asked("approve")), case("other", "DENY", request = asked("reject")),
            case("other_package", "DENY", request = asked("approve", "flow.v2")),
            rules = listOf(processRule),
        ).accepted()
        withCases(case(request = asked("approve", "a b")), rules = listOf(processRule))
            .rejected("$REQUEST.process.packageId")
    }

    /**
     * Ein nicht in `principals` geführter Principal hat keine Identität und damit keine Rolle; ein geführter ohne
     * `identityId` ebenso, und ein `path` endet bei keiner seiner Identität (SPEC-384 Nr. 2 b), Nr. 4 c),
     * SPEC-385 Nr. 3).
     *
     * @spec SPEC-384 Nr. 4 c)
     * @spec SPEC-385 Nr. 3
     */
    @Test
    fun `Principal ohne Eintrag hat keine Identitaet`() {
        withCases(
            case("linked"), case("stranger", "DENY", request = request(subject = stranger)),
            case("unlinked", "DENY", state(principals = listOf(principal(null)))),
        ).accepted()
        val owned = state(principals = listOf(principal(null)), relations = listOf(edge("document_owner", DOCUMENT, IDENTITY)))
        withCases(
            case("owner_linked", state = state(relations = listOf(edge("document_owner", DOCUMENT, IDENTITY)))),
            case("owner_unlinked", "DENY", owned),
            rules = listOf(rule("own", "object.read") + ("path" to listOf(step("document_owner")))),
        ).accepted()
    }

    /**
     * Kennung, Typ und Systemrollen eines Principals im Prüffall ergeben dasselbe wie in der Entscheidung, unter einer
     * Erlaubnis und unter einem Verbot; der Typ ist ohne `call` unbekannt. Ein Principal, den `principals` nicht führt,
     * hat keine Systemrolle, auch wenn ein anderer sie trägt.
     *
     * @spec SPEC-384 Nr. 4 c)
     * @spec SPEC-460 Nr. 3 b) principal.* im Prüffall
     */
    @Test
    fun `Quellen des Principals ergeben im Pruefall dasselbe wie in der Entscheidung`() {
        val officer = SystemRole.SECURITY_OFFICER
        val holds = op("containsItem", attr("principal", "systemRoles"), text(officer.roleId))
        val isUser = op("eq", attr("principal", "principalType"), text("USER"))
        val user = listOf(principal() + ("principalType" to "USER"))
        val time = mapOf("call" to mapOf("time" to "2026-06-01T00:00:00Z", "permissions" to emptyList<Any>()))
        val asked = DecisionFixture.request(subject = DecisionFixture.subject(), call = DecisionFixture.call())
        val unasked = DecisionFixture.request(subject = DecisionFixture.subject())
        fun byId(id: String) = op("eq", attr("principal", "principalId"), text(id))
        assertAsDecided(byId(PRINCIPAL), case(), unasked, "ALLOW", "DENY")
        assertAsDecided(byId("fremd"), case(), unasked, "DENY", "ALLOW")
        assertAsDecided(isUser, case(state = state(principals = user)) + time, asked, "ALLOW", "DENY")
        assertAsDecided(isUser, case(state = state(principals = user)), unasked, "DENY", "DENY")
        val held = state(principals = listOf(principal(systemRoles = listOf(officer.roleId))))
        val holder = DecisionFixture.request(subject = DecisionFixture.subject(systemRoles = setOf(officer)))
        assertAsDecided(holds, case(state = held), holder, "ALLOW", "DENY")
        assertAsDecided(holds, case(), unasked, "DENY", "ALLOW")
        assertAsDecided(holds, case(state = held, request = request(subject = stranger)), unasked, "DENY", "ALLOW")
    }

    /**
     * Der Prüffall [case] und die Entscheidung über [decided] ergeben [allowed] unter einer Erlaubnis mit [condition]
     * und [denied] unter einem Verbot mit ihr neben einer Erlaubnis.
     */
    private fun assertAsDecided(
        condition: Map<String, Any>, case: Map<String, Any>, decided: PolicyRequest, allowed: String, denied: String,
    ) {
        val allowance = rule("allow_if", "object.read") + ("condition" to condition)
        val prohibition = rule("deny_if", "object.read", effect = "PROHIBITION") + ("condition" to condition)
        val sides = listOf(listOf(allowance) to allowed, listOf(rule("read_all", "object.read"), prohibition) to denied)
        for ((rules, expected) in sides) {
            withCases(case + ("expected" to expected), rules = rules).accepted()
            val decision = DecisionFixture.outcome(DecisionFixture.model(*rules.toTypedArray()), decided)
            assertEquals(expected, decision.name, "$condition")
        }
    }

    /**
     * Identität: Art `PERSON` oder `SERVICE`, `active` als Wahrheitswert, Attribute des Typs `identity` (SPEC-384
     * Nr. 4, Nr. 4 a) und d)). Eine nicht aktive Identität ergibt `DENY` (SPEC-385 Nr. 2), ihr Attribut ist lesbar.
     *
     * @spec SPEC-384 Nr. 4 a) und d)
     * @spec SPEC-385 Nr. 2 Verweigerung bei active = false aus der Ausgangslage
     */
    @Test
    fun `Identitaet wird mit Art Aktivitaet und Attributen gelesen`() {
        val department = rule("dept", "object.read") +
            ("condition" to op("eq", attr("subject", "department"), text("review")))
        val inReview = state(identities = listOf(identity(attributes = mapOf("department" to "review"))))
        withCases(
            case("active"), case("inactive", "DENY", state(identities = listOf(identity(active = false)))),
            case("department", state = inReview.minus("roles") + ("roles" to emptyList<Any>())),
            rules = listOf(readRule(), department),
        ).accepted()
        val entry = "$STATE.identities[0]"
        withState(state(identities = listOf(identity() + ("kind" to "ROBOT")))).rejected("$entry.kind")
        withState(state(identities = listOf(identity() + ("active" to "true")))).rejected("$entry.active")
        withState(state(identities = listOf(identity(attributes = mapOf("nope" to "x"))))).rejected("$entry.attributes.nope")
    }

    /**
     * Kennungen sind `UUID` in der Textform nach SPEC-460 Nr. 4: 8-4-4-4-12 Hexziffern in Kleinschreibung (SPEC-384
     * Nr. 4 a)). Eine andere Kodierung desselben Werts wird vor jedem Vergleich abgewiesen.
     *
     * @spec SPEC-460 Nr. 4 UUID
     * @spec SPEC-384 Nr. 4 a)
     */
    @Test
    fun `Kennungen sind kanonische UUID`() {
        val lower = "abcdef00-0000-4000-8000-000000000011"
        val document = obj("document", UUID.fromString(lower))
        withCases(case(state = state(objects = listOf(document)), request = request(resource = objectResource() +
            ("objectId" to lower)))).accepted()
        for (id in listOf(lower.uppercase(), "abcdef0-0-4000-8000-11", "nope")) {
            runCatching { withState(state(objects = listOf(document + ("objectId" to id)))).rejected("$STATE.objects[0].objectId") }
                .onFailure { throw AssertionError(id, it) }
        }
        withState(state(identities = listOf(identity() + ("identityId" to lower.uppercase()))))
            .rejected("$STATE.identities[0].identityId")
    }

    /**
     * Werte stehen in der Textform ihres Typs nach SPEC-460 Nr. 4 (SPEC-384 Nr. 4 a)); ein Wert falschen Typs ist ein Verstoß (d)).
     *
     * @spec SPEC-460 Nr. 4
     * @spec SPEC-384 Nr. 4 a) und d)
     */
    @Test
    fun `Attributwerte in der Textform ihres Typs`() {
        fun document(values: Map<String, Any>) = withState(state(objects = listOf(obj("document", DOCUMENT, values))))
        document(
            mapOf(
                "name" to "x", "rank" to "-1", "amount" to "1.50", "due" to "2026-01-01T00:00:00.123456Z",
                "codes" to listOf("1", "2"), "rates" to listOf("1.5"),
            ),
        ).accepted()
        val values = "$STATE.objects[0].attributes"
        val invalid = mapOf(
            "rank" to ("01" to "rank"), "amount" to ("1." to "amount"),
            "due" to ("2026-01-01T00:00:00.1234567Z" to "due"), "codes" to (listOf("1", "x") to "codes[1]"),
            "rates" to (listOf("a") to "rates[0]"), "nope" to ("x" to "nope"),
        )
        for ((key, case) in invalid) {
            val (value, field) = case
            runCatching { document(mapOf(key to value)).rejected("$values.$field") }
                .onFailure { throw AssertionError(key, it) }
        }
        document(mapOf("rank" to "1.5")).rejected("$values.rank")
        document(mapOf("due" to "2026-01-01")).rejected("$values.due")
        document(mapOf("codes" to "1")).rejected("$values.codes")
        document(mapOf("codes" to listOf("1.5"))).rejected("$values.codes[0]")
    }

    /**
     * Zwei zulässige Kodierungen desselben Werts (`DECIMAL` 1.5 und 1.50, `DATETIME` ohne und mit Nachkommastellen)
     * erfüllen denselben Vergleich (SPEC-460 Nr. 4, SPEC-384 Nr. 4 a)).
     *
     * @spec SPEC-460 Nr. 4 DECIMAL und DATETIME
     * @spec SPEC-384 Nr. 4 a)
     */
    @Test
    fun `zwei Kodierungen desselben Werts werden gleich gelesen`() {
        val at = "2026-01-01T00:00:00Z"
        val same = rule("same", "object.read") + ("condition" to op(
            "and", op("eq", attr("resource", "amount"), decimal("1.5")), op("eq", attr("resource", "due"), time(at)),
        ))
        fun encoded(id: String, amount: String, due: String) = case(
            id, state = state(objects = listOf(obj("document", DOCUMENT, mapOf("amount" to amount, "due" to due))),
                roles = emptyList()),
        )
        withCases(
            encoded("short", "1.5", at), encoded("long", "1.50", "2026-01-01T00:00:00.000000Z"),
            rules = listOf(same),
        ).accepted()
    }

    /**
     * `undetermined` nennt unbestimmte Attribute (SPEC-384 Nr. 4 a)): Eine Bedingung, die einen unbestimmten Wert
     * nennt, ist unbekannt, auch in `exists`; ein fehlender Wert ist es dort nicht (SPEC-385 Nr. 4).
     *
     * @spec SPEC-384 Nr. 4 a)
     * @spec SPEC-385 Nr. 4
     */
    @Test
    fun `unbestimmter Wert wird als unbestimmt gelesen`() {
        val absent = rule("absent", "object.read") + ("condition" to op("not", op("exists", attr("resource", "name"))))
        fun named(id: String, expected: String, undetermined: List<String>) = case(
            id, expected, state(objects = listOf(obj("document", DOCUMENT, undetermined = undetermined)), roles = emptyList()),
        )
        withCases(named("missing", "ALLOW", emptyList()), named("undetermined", "DENY", listOf("name")), rules = listOf(absent))
            .accepted()
        withState(state(objects = listOf(obj("document", DOCUMENT, undetermined = listOf("nope")))))
            .rejected("$STATE.objects[0].undetermined[0]")
    }

    /**
     * Eine ruhende Beziehung der Ausgangslage wird als ruhend gelesen (SPEC-384 Nr. 4, SPEC-385 Nr. 9).
     *
     * @spec SPEC-384 Nr. 4
     * @spec SPEC-385 Nr. 9
     */
    @Test
    fun `ruhende Beziehung wird als ruhend gelesen`() {
        val path = rule("path", "object.read") +
            ("path" to listOf(step("document_unit"), step("identity_unit", "REVERSE")))
        fun linked(id: String, expected: String, dormant: Boolean?) = case(
            id, expected,
            state(
                relations = listOf(edge("document_unit", DOCUMENT, UNIT), edge("identity_unit", IDENTITY, UNIT, dormant)),
                roles = emptyList(),
            ),
        )
        withCases(linked("active", "ALLOW", null), linked("dormant", "DENY", true), rules = listOf(path)).accepted()
    }

    /**
     * `call` trägt Zeitpunkt und Berechtigungen; ohne `call` ist eine Bedingung über `call.*` unbekannt (SPEC-385 Nr. 3).
     *
     * @spec SPEC-384 Nr. 4 Zeitpunkt und Berechtigungen im call des Prüffalls
     * @spec SPEC-385 Nr. 3
     */
    @Test
    fun `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen`() {
        val permitted = rule("call", "object.read") + ("condition" to op(
            "and", op("containsItem", attr("call", "permissions"), text("x")),
            op("ge", attr("call", "time"), time("2026-01-01T00:00:00Z")),
        ))
        val call = mapOf("time" to "2026-06-01T00:00:00Z", "permissions" to listOf("x"))
        val noRole = state(roles = emptyList())
        withCases(
            case("with_call", state = noRole) + ("call" to call), case("without_call", "DENY", noRole),
            case("early", "DENY", noRole) + ("call" to call + ("time" to "2025-06-01T00:00:00Z")),
            rules = listOf(permitted),
        ).accepted()
        withCases(case() + ("call" to call + ("time" to "gestern"))).rejected("$CASE.call.time")
    }

    /**
     * Jedes Feld eines Prüffalls, das die Struktur in SPEC-384 Nr. 4 ohne `?` führt und der Leser als Pflicht liest,
     * fehlt einzeln und ist ein Verstoß, dessen Feldpfad das fehlende Feld nennt, auch einen Behälter (SPEC-387 Nr. 9 b)
     * (1)): Fall, Identität, Principal, Objekt, Beziehung, Rolle, Verantwortlicher, `call`, Anfrage mit `principal` oder
     * `process`, Ressource und vorgeschlagene Beziehung, jede Liste der Ausgangslage, `undetermined` eines Objekts,
     * `systemRoles` eines Principals und `owners` einer Rolle (SPEC-384 Nr. 4). Der Bericht nennt allein das fehlende
     * Feld (SPEC-387 Nr. 9 b) (4)).
     *
     * @spec SPEC-384 Nr. 4 Pflichtfelder
     * @spec SPEC-387 Nr. 9 b) (1) und (4)
     */
    @Test
    fun `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen`() {
        fun missing(path: String, report: ModelCheckReport) =
            runCatching { report.rejected(path) }.onFailure { throw AssertionError(path, it) }
        for (key in case().keys) missing("$CASE.$key", withCases(case() - key))
        for (key in state().keys) missing("$STATE.$key", withState(state() - key))
        for (key in identity().keys) {
            missing("$STATE.identities[0].$key", withState(state(identities = listOf(identity() - key))))
        }
        for (key in listOf("issuer", "principalId", "systemRoles")) {
            missing("$STATE.principals[0].$key", withState(state(principals = listOf(principal() - key))))
        }
        val document = obj("document", DOCUMENT)
        for (key in listOf("typeId", "objectId", "attributes", "undetermined")) {
            missing("$STATE.objects[1].$key", withState(state(objects = listOf(obj("org_unit", UNIT), document - key))))
        }
        val link = edge("document_unit", DOCUMENT, UNIT)
        for (key in link.keys) missing("$STATE.relations[0].$key", withState(state(relations = listOf(link - key))))
        for (key in listOf("roleId", "permissions", "owners", "assignedTo")) {
            missing("$STATE.roles[0].$key", withState(state(roles = listOf(role() - key))))
        }
        val owner = mapOf("issuer" to ISSUER, "principalId" to "p")
        for (key in owner.keys) {
            missing("$STATE.roles[0].owners[0].$key", withState(state(roles = listOf(role() + ("owners" to listOf(owner - key))))))
        }
        val call = mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to emptyList<Any>())
        for (key in call.keys) missing("$CASE.call.$key", withCases(case() + ("call" to call - key)))
        for (key in listOf("action", "resource")) missing("$REQUEST.$key", withRequest(request() - key))
        val asker = mapOf("issuer" to ISSUER, "principalId" to PRINCIPAL)
        for (key in asker.keys) {
            missing("$REQUEST.principal.$key", withRequest(request(subject = mapOf("principal" to asker - key))))
        }
        val process = mapOf("packageId" to "flow.v1", "definitionId" to "approve")
        for (key in process.keys) {
            missing("$REQUEST.process.$key", withRequest(request(subject = mapOf("process" to process - key))))
        }
        missing("$REQUEST.resource.kind", withRequest(request(resource = objectResource() - "kind")))
        val proposed = mapOf("relationTypeId" to "document_unit", "targetId" to UNIT.toString())
        val created = mapOf("kind" to "NEW", "typeId" to "document")
        for (key in proposed.keys) {
            missing(
                "$REQUEST.resource.proposedRelations[0].$key",
                withRequest(request("object.create", created + ("proposedRelations" to listOf(proposed - key)))),
            )
        }
    }

    /**
     * Eine leere Liste `records` ist zulässig (SPEC-384 Nr. 4 `TestState`); die Standard-Ausgangslage führt sie.
     *
     * @spec SPEC-384 Nr. 4 TestState
     */
    @Test
    fun `leere records werden angenommen`() {
        withState(state() + ("records" to emptyList<Any>())).accepted()
    }

    /**
     * Ein unbekanntes Feld ist an jeder Stelle eines Prüffalls ein Verstoß mit seinem Pfad (SPEC-463 Nr. 2).
     *
     * @spec SPEC-463 Nr. 2
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen`() {
        val extra = "extra" to "x"
        withCases(case() + extra).rejected("$CASE.extra")
        withState(state() + extra).rejected("$STATE.extra")
        withRequest(request() + extra).rejected("$REQUEST.extra")
        withRequest(request(resource = objectResource() + extra)).rejected("$REQUEST.resource.extra")
        withState(state(identities = listOf(identity() + extra))).rejected("$STATE.identities[0].extra")
        withState(state(principals = listOf(principal() + extra))).rejected("$STATE.principals[0].extra")
        withState(state(objects = listOf(obj("document", DOCUMENT) + extra))).rejected("$STATE.objects[0].extra")
        withState(state(relations = listOf(edge("document_unit", DOCUMENT, UNIT) + extra)))
            .rejected("$STATE.relations[0].extra")
        withState(state(roles = listOf(role() + extra))).rejected("$STATE.roles[0].extra")
        withState(state(roles = listOf(role() + ("owners" to listOf(mapOf("issuer" to "i", "principalId" to "p", extra))))))
            .rejected("$STATE.roles[0].owners[0].extra")
        withCases(case() + ("call" to mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to emptyList<Any>(), extra)))
            .rejected("$CASE.call.extra")
        withRequest(request() + ("principal" to mapOf("issuer" to ISSUER, "principalId" to "p", extra)))
            .rejected("$REQUEST.principal.extra")
    }

    /**
     * Rollen: Berechtigungen als Namen ohne Doppelte (SPEC-308 Nr. 1 a), SPEC-384 Nr. 2 a)), `owners` mit `issuer`
     * und `principalId` und wahlweise `dormant` als Wahrheitswert, `assignedTo` allein geführte Identitäten (Nr. 4,
     * Nr. 4 a) und d)). Eine doppelte Berechtigung nennt ihr späteres Vorkommen (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-308 Nr. 1 a) Berechtigungsnamen ohne Doppelte
     * @spec SPEC-384 Nr. 4 a) und d)
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen`() {
        val owner = mapOf("issuer" to "i", "principalId" to "p", "dormant" to true)
        withState(state(roles = listOf(role() + ("owners" to listOf(owner))))).accepted()
        val entry = "$STATE.roles[0]"
        withState(state(roles = listOf(role(permissions = listOf("a", "a b"))))).rejected("$entry.permissions[1]")
        withState(state(roles = listOf(role(permissions = listOf("a", "b", "a"))))).rejected("$entry.permissions[2]")
        withState(state(roles = listOf(role() + ("owners" to listOf(owner - "principalId")))))
            .rejected("$entry.owners[0].principalId")
        withState(state(roles = listOf(role() + ("owners" to listOf(owner + ("dormant" to "ja"))))))
            .rejected("$entry.owners[0].dormant")
        withState(state(roles = listOf(role(assignedTo = listOf(IDENTITY, OTHER_IDENTITY)))))
            .rejected("$entry.assignedTo[1]")
    }

    /**
     * Ausgangslage: Eine unbekannte Relationskennung, ein Relationsende, das nicht als Objekt des Typs geführt ist, eine
     * unbekannte Identität eines Principals und eine unbekannte Systemrolle sind Verstöße (SPEC-384 Nr. 4 d)). Der
     * Feldpfad nennt das Feld mit der Kennung (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-384 Nr. 4 d)
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen`() {
        fun relation(vararg edges: Map<String, Any>) = withState(state(relations = edges.toList()))
        val link = "$STATE.relations[0]"
        relation(edge("nope", DOCUMENT, UNIT)).rejected("$link.relationTypeId")
        relation(edge("document_unit", PARENT, UNIT)).rejected("$link.sourceId")
        relation(edge("document_unit", DOCUMENT, PARENT)).rejected("$link.targetId")
        relation(edge("document_unit", UNIT, UNIT)).rejected("$link.sourceId")
        relation(edge("document_unit", PARENT, PARENT)).rejected(violation("$link.sourceId"), violation("$link.targetId"))
        withState(state(principals = listOf(principal(OTHER_IDENTITY)))).rejected("$STATE.principals[0].identityId")
        withState(state(principals = listOf(principal(systemRoles = listOf("admin")))))
            .rejected("$STATE.principals[0].systemRoles[0]")
        withState(state(objects = listOf(obj("nope", DOCUMENT)))).rejected("$STATE.objects[0].typeId")
    }

    /**
     * Anfrage: `kind` aus SPEC-382 Nr. 1 h); ein `OBJECT` nennt ein geführtes Objekt mit seiner Kennung; Attribut,
     * Relation und Ziel sind bekannt bzw. geführt, Relation und Ziel stehen zusammen (SPEC-382 Nr. 1 h), SPEC-384
     * Nr. 4 c) und d)). Der Feldpfad nennt das Feld mit der Kennung, ein fehlendes `objectId` dieses Feld, Relation
     * ohne Ziel und Ziel ohne Relation `request` (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-382 Nr. 1 h) Art der Prüffallressource und Felder der Relationsfrage
     * @spec SPEC-384 Nr. 4 c) und d)
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen`() {
        val unit = UNIT.toString()
        val resource = "$REQUEST.resource"
        withRequest(request(resource = objectResource() + ("kind" to "THING"))).rejected("$resource.kind")
        withRequest(request(resource = objectResource(id = UNIT))).rejected("$resource.objectId")
        withRequest(request(resource = objectResource() - "objectId")).rejected("$resource.objectId")
        withRequest(request(resource = objectResource("nope"))).rejected("$resource.typeId")
        withRequest(request("attribute.read", objectResource()) + ("attributeId" to "nope")).rejected("$REQUEST.attributeId")
        val relate = request("relation.create")
        withRequest(relate + mapOf("relationTypeId" to "org_unit_parent", "targetRef" to unit))
            .rejected("$REQUEST.relationTypeId")
        withRequest(relate + mapOf("relationTypeId" to "document_unit", "targetRef" to PARENT.toString()))
            .rejected("$REQUEST.targetRef")
        withRequest(relate + mapOf("relationTypeId" to "document_unit", "targetRef" to DOCUMENT.toString()))
            .rejected("$REQUEST.targetRef")
        withRequest(relate + ("relationTypeId" to "document_unit")).rejected(REQUEST)
        withRequest(relate + ("targetRef" to unit)).rejected(violation(REQUEST), violation("$REQUEST.action"))
        val tenant = request("schema.read", mapOf("kind" to "TENANT"))
        withRequest(tenant + mapOf("relationTypeId" to "nope", "targetRef" to unit)).rejected("$REQUEST.relationTypeId")
        withRequest(tenant + ("attributeId" to "name")).rejected("$REQUEST.attributeId")
    }

    /**
     * Ein neues Objekt nennt vorgeschlagene Werte in der Textform ihres Typs und vorgeschlagene Beziehungen mit
     * bekannter Relation und geführtem Ziel (SPEC-382 Nr. 1 h), SPEC-384 Nr. 4 a) und d)). Ein nicht geführtes Ziel
     * nennt `targetId` der vorgeschlagenen Beziehung (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-382 Nr. 1 h) vorgeschlagene Werte und Beziehungen im NEW-Prüffall
     * @spec SPEC-384 Nr. 4 a) und d)
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen`() {
        val create = rule("create", "object.create")
        fun proposing(vararg extra: Pair<String, Any>) = withCases(
            case(request = request("object.create", mapOf("kind" to "NEW", "typeId" to "document", *extra))),
            rules = listOf(create),
        )
        fun relation(id: String, target: UUID) = listOf(mapOf("relationTypeId" to id, "targetId" to target.toString()))
        proposing("proposed" to mapOf("rank" to "2"), "proposedRelations" to relation("document_unit", UNIT)).accepted()
        val proposed = "$REQUEST.resource.proposedRelations[0]"
        proposing("proposed" to mapOf("rank" to "x")).rejected("$REQUEST.resource.proposed.rank")
        proposing("proposedRelations" to relation("nope", UNIT)).rejected("$proposed.relationTypeId")
        proposing("proposedRelations" to relation("document_unit", PARENT)).rejected("$proposed.targetId")
        proposing("proposedRelations" to relation("document_unit", DOCUMENT)).rejected("$proposed.targetId")
        val extra = relation("document_unit", UNIT).map { it + ("x" to "1") }
        proposing("proposedRelations" to extra).rejected("$proposed.x")
    }

    /** Der Bericht nennt keinen Verstoß; das Ergebnis der Fälle ist nicht Gegenstand. */
    private fun ModelCheckReport.clean() = assertEquals(emptyList<ModelContentError>(), contentErrors)

    /**
     * `caseId` trägt ein Zeichen außerhalb des Leerraums (Unicode-Kategorien `Zs`, `Zl`, `Zp`, U+0009 bis U+000D und
     * U+001C bis U+001F), und kein Fall trägt zeichengleich die `caseId` eines früheren (SPEC-384 Nr. 4 e) (1)). Ein
     * Doppel nennt `caseId` jedes späteren Falls (SPEC-387 Nr. 9 b) (1)); U+0085 ist kein Leerraum.
     *
     * @spec SPEC-384 Nr. 4 e) (1)
     * @spec LH-FA-50 e)
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `caseId traegt ein Zeichen ausserhalb des Leerraums und keinen Doppel`() {
        withCases(case("a"), case(" a "), case("\u0085"), case("A")).accepted()
        for (id in listOf("", " ", " ", " ", "\u2029", "\t\u001F", "\u000B", "\u000C", "\r", "\u001C")) {
            runCatching { withCases(case(id)).rejected("$CASE.caseId") }.onFailure { throw AssertionError(id, it) }
        }
        withCases(case("a"), case("b"), case("a")).rejected("$CASES[2].caseId")
        withCases(case("a"), case("a"), case("a"))
            .rejected(violation("$CASES[1].caseId"), violation("$CASES[2].caseId"))
    }

    /**
     * Die Ressource führt `typeId` genau bei einer Art außer `TENANT`, `objectId` genau bei `OBJECT`, `proposed` und
     * `proposedRelations` allein bei `NEW` (SPEC-384 Nr. 4 e) (2)). Der Feldpfad nennt das Feld; ohne `typeId` entfällt
     * die Prüfung von `objectId` gegen die geführten Objekte (SPEC-387 Nr. 9 b) (1) und (4)).
     *
     * @spec SPEC-384 Nr. 4 e) (2)
     * @spec LH-FA-50 e)
     * @spec SPEC-387 Nr. 9 b) (1) und (4)
     */
    @Test
    fun `Felder der Ressource stehen je Art`() {
        val resource = "$REQUEST.resource"
        fun asked(fields: Map<String, Any>, action: String = "object.read") = withRequest(request(action, fields))
        asked(objectResource() - "typeId").rejected("$resource.typeId")
        asked(mapOf("kind" to "TENANT", "typeId" to "document"), "schema.read").rejected("$resource.typeId")
        for (kind in listOf("NEW", "ALL_OF_TYPE", "ANY_OF_TYPE")) {
            runCatching { asked(mapOf("kind" to kind)).rejected("$resource.typeId") }
                .onFailure { throw AssertionError(kind, it) }
            runCatching { asked(mapOf("kind" to kind, "typeId" to "document")).clean() }
                .onFailure { throw AssertionError(kind, it) }
        }
        val document = DOCUMENT.toString()
        for (kind in listOf("NEW", "ALL_OF_TYPE")) {
            asked(mapOf("kind" to kind, "typeId" to "document", "objectId" to document)).rejected("$resource.objectId")
        }
        asked(objectResource() + ("proposed" to mapOf("rank" to "1"))).rejected("$resource.proposed")
        val proposed = listOf(mapOf("relationTypeId" to "document_unit", "targetId" to UNIT.toString()))
        asked(objectResource() + ("proposedRelations" to proposed)).rejected("$resource.proposedRelations")
        asked(mapOf("kind" to "ALL_OF_TYPE", "typeId" to "document", "proposed" to emptyMap<String, Any>()))
            .rejected("$resource.proposed")
    }

    /**
     * Eine Aktion außerhalb von SPEC-383 und eine, deren Ressource dort nicht zur Anfrage passt, ist ein Verstoß an
     * `action` (SPEC-384 Nr. 4 e) (3)): bei `TENANT` eine ohne `T`; bei einem Objekt mit `attributeId` eine ohne `O` mit
     * `attributeId` und `pseudonym.query` außer bei `ALL_OF_TYPE`, mit `relationTypeId` eine außer `relation.*`, ohne
     * beide eine allein mit `T`, `R(art)`, der Installation, `O` mit `attributeId` oder dem Quellobjekt einer Relation.
     * Jede Aktion an jeder Art der Anfrage prüft `ModelActionsTest`.
     *
     * @spec SPEC-384 Nr. 4 e) (3)
     * @spec LH-FA-50 e)
     * @spec SPEC-383 Aktionen und ihre Ressourcen
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Aktion passt zur Ressource der Anfrage`() {
        val tenant = mapOf("kind" to "TENANT")
        val named = mapOf("attributeId" to "name")
        val related = mapOf("relationTypeId" to "document_unit", "targetRef" to UNIT.toString())
        val fits = listOf(
            Triple("schema.read", tenant, emptyMap()), Triple("attribute.read", objectResource(), named),
            Triple("relation.create", objectResource(), related), Triple("object.update", objectResource(), emptyMap()),
            Triple("attribute.read", objectResource(), named + related),
        )
        for ((action, resource, extra) in fits) {
            runCatching { withRequest(request(action, resource) + extra).clean() }
                .onFailure { throw AssertionError(action, it) }
        }
        val misfits = listOf(
            Triple("object.read", tenant, emptyMap()), Triple("object.read", objectResource(), named),
            Triple("object.read", objectResource(), related), Triple("attribute.read", objectResource(), emptyMap()),
            Triple("relation.create", objectResource(), emptyMap()), Triple("schema.read", objectResource(), emptyMap()),
            Triple("pseudonym.query", objectResource(), named), Triple("object.nope", objectResource(), emptyMap()),
            Triple("object.nope", objectResource(), named), Triple("object.nope", objectResource(), related),
            Triple("object.nope", tenant, emptyMap()), Triple("role.assign", objectResource(), emptyMap()),
            Triple("tenant.manage", objectResource(), emptyMap()), Triple("tenant.manage", tenant, emptyMap()),
            Triple("calculated.value.read", objectResource(), emptyMap()),
        )
        for ((action, resource, extra) in misfits) {
            runCatching { withRequest(request(action, resource) + extra).rejected("$REQUEST.action") }
                .onFailure { throw AssertionError("$action $extra", it) }
        }
    }

    /**
     * Ein Wert hält die Grenzen seines Attributs (SPEC-384 Nr. 4 e) (4), SPEC-253 Nr. 3, SPEC-254 Nr. 2): `@Range` mit
     * eingeschlossenen Grenzen an `INTEGER` und `DECIMAL`, `@Decimal` am Wert und am Element einer `LIST<DECIMAL>`,
     * `@Size` als Zahl der Elemente einer Liste, auch in `proposed`. Der Feldpfad nennt das Element bzw. das Attribut;
     * neben einem Element mit Verstoß entfällt die Zahl (SPEC-387 Nr. 9 b) (4)). Ein Text über `@Size` ist kein
     * Verstoß.
     *
     * @spec SPEC-384 Nr. 4 e) (4)
     * @spec LH-FA-50 e)
     * @spec SPEC-253 Nr. 3
     * @spec SPEC-254 Nr. 2
     * @spec SPEC-387 Nr. 9 b) (1) und (4)
     */
    @Test
    fun `Werte halten die Grenzen ihres Attributs`() {
        fun measured(attribute: String, value: Any) = withState(
            state(
                objects = listOf(
                    obj("document", DOCUMENT, mapOf("name" to "offen")), obj("org_unit", UNIT),
                    obj("measure", MEASURE, mapOf(attribute to value)),
                ),
            ),
        )
        val values = "$STATE.objects[2].attributes"
        val within = listOf(
            "score" to "0", "score" to "10", "weight" to "-1.5", "weight" to "1.5", "slots" to listOf("1"),
            "slots" to listOf("1", "2"), "parts" to listOf("99.9"), "title" to "abcd",
        )
        for ((attribute, value) in within) {
            runCatching { measured(attribute, value).accepted() }.onFailure { throw AssertionError("$value", it) }
        }
        val outside = listOf(
            Triple("score", "-1", "score"), Triple("score", "11", "score"), Triple("weight", "-1.51", "weight"),
            Triple("weight", "1.51", "weight"), Triple("slots", emptyList<String>(), "slots"),
            Triple("slots", listOf("1", "2", "3"), "slots"), Triple("parts", listOf("100"), "parts[0]"),
            Triple("parts", listOf("0.05"), "parts[0]"), Triple("parts", listOf("1", "2"), "parts"),
            Triple("parts", listOf("1", "0.05"), "parts[1]"), Triple("parts", listOf("1", "2", "0.05"), "parts[2]"),
        )
        for ((attribute, value, field) in outside) {
            runCatching { measured(attribute, value).rejected("$values.$field") }
                .onFailure { throw AssertionError("$value", it) }
        }
        fun amount(value: String) = withState(state(objects = listOf(obj("document", DOCUMENT, mapOf("amount" to value)))))
        amount("9999.999999").accepted()
        amount("10000").rejected("$STATE.objects[0].attributes.amount")
        amount("0.0000001").rejected("$STATE.objects[0].attributes.amount")
        fun proposing(score: String) =
            withRequest(request("object.create", mapOf("kind" to "NEW", "typeId" to "measure", "proposed" to mapOf("score" to score))))
        proposing("10").clean()
        proposing("11").rejected("$REQUEST.resource.proposed.score")
    }

    /**
     * Die Ausgangslage nennt keine `identityId` und keine `roleId` zweimal, kein Paar aus `issuer` und `principalId`,
     * kein Paar aus `typeId` und `objectId`, kein Objekt des Typs `identity` mit der Kennung einer Identität und keine
     * Beziehung mit gleicher Art, Quelle und Ziel (SPEC-384 Nr. 4 e) (5)). Ein Doppel nennt die Kennung des späteren
     * Eintrags bzw. ihn selbst, das Objekt des Typs `identity` seinen Eintrag. Hat ein Objekt keinen Wert, haben die
     * Enden der Beziehungen keinen, und ihr Doppel entfällt (SPEC-387 Nr. 9 b) (1) und (4)).
     *
     * @spec SPEC-384 Nr. 4 e) (5)
     * @spec LH-FA-50 e)
     * @spec SPEC-387 Nr. 9 b) (1) und (4)
     */
    @Test
    fun `Ausgangslage nennt keinen Eintrag zweimal`() {
        withState(state(identities = listOf(identity(), identity()))).rejected("$STATE.identities[1].identityId")
        withState(state(roles = listOf(role(), role()))).rejected("$STATE.roles[1].roleId")
        withState(state(principals = listOf(principal(), principal()))).rejected("$STATE.principals[1]")
        withState(state(principals = listOf(principal(), principal() + ("principalId" to "other")))).accepted()
        withState(state(principals = listOf(principal(), principal() + ("issuer" to "https://other")))).accepted()
        val document = obj("document", DOCUMENT, mapOf("name" to "offen"))
        val unit = obj("org_unit", UNIT)
        withState(state(objects = listOf(document, unit, document))).rejected("$STATE.objects[2]")
        withState(state(objects = listOf(document, unit, obj("org_unit", DOCUMENT)))).accepted()
        withState(state(objects = listOf(document, unit, obj("identity", IDENTITY)))).rejected("$STATE.objects[2]")
        withState(state(objects = listOf(document, unit, obj("document", IDENTITY)))).accepted()
        val link = edge("document_unit", DOCUMENT, UNIT)
        fun linked(vararg edges: Map<String, Any>, objects: List<Map<String, Any>> = listOf(document, unit)) =
            withState(state(objects = objects, relations = edges.toList()))
        linked(link, link).rejected("$STATE.relations[1]")
        linked(link, link, link).rejected(violation("$STATE.relations[1]"), violation("$STATE.relations[2]"))
        linked(link, edge("document_unit", DOCUMENT, UNIT, true)).rejected("$STATE.relations[1]")
        linked(link, edge("document_unit", DOCUMENT, PARENT), objects = listOf(document, unit, obj("org_unit", PARENT)))
            .accepted()
        linked(link, link, objects = listOf(obj("nope", OTHER_IDENTITY), document, unit))
            .rejected("$STATE.objects[0].typeId")
    }

    /**
     * Eine Kennung ohne Wert hebt kein Doppel unter den übrigen Einträgen auf: Ein Doppel liest allein die Werte, die
     * es vergleicht (SPEC-384 Nr. 4 e) (5), SPEC-387 Nr. 9 b) (4)). Der Bericht nennt den Verstoß des ersten Eintrags
     * und das Doppel.
     *
     * @spec SPEC-384 Nr. 4 e) (5)
     * @spec LH-FA-50 e)
     * @spec SPEC-387 Nr. 9 b) (4)
     */
    @Test
    fun `Doppel bleibt neben einer Kennung ohne Wert`() {
        val nameless = identity() + ("identityId" to "x")
        withState(state(identities = listOf(nameless, identity(), identity())))
            .rejected(violation("$STATE.identities[0].identityId"), violation("$STATE.identities[2].identityId"))
        withState(state(roles = listOf(role() + ("roleId" to "x"), role(), role())))
            .rejected(violation("$STATE.roles[0].roleId"), violation("$STATE.roles[2].roleId"))
        withState(state(principals = listOf(principal() - "issuer", principal(), principal())))
            .rejected(violation("$STATE.principals[0].issuer"), violation("$STATE.principals[2]"))
        val document = obj("document", DOCUMENT, mapOf("name" to "offen"))
        val unit = obj("org_unit", UNIT)
        val unknown = obj("nope", OTHER_IDENTITY)
        withState(state(objects = listOf(unknown, document, unit, document)))
            .rejected(violation("$STATE.objects[0].typeId"), violation("$STATE.objects[3]"))
        withState(state(objects = listOf(unknown, document, unit, obj("identity", IDENTITY))))
            .rejected(violation("$STATE.objects[0].typeId"), violation("$STATE.objects[3]"))
        withState(
            state(
                identities = listOf(nameless, identity()),
                objects = listOf(document, unit, obj("identity", IDENTITY)),
            ),
        ).rejected(violation("$STATE.identities[0].identityId"), violation("$STATE.objects[2]"))
        val link = edge("document_unit", DOCUMENT, UNIT)
        withState(state(relations = listOf(link + ("sourceId" to "x"), link, link)))
            .rejected(violation("$STATE.relations[0].sourceId"), violation("$STATE.relations[2]"))
    }

    /**
     * `undetermined` nennt kein Attribut, das `attributes` desselben Objekts führt, und keines zweimal; der Feldpfad
     * nennt den Eintrag in `undetermined` (SPEC-384 Nr. 4 e) (6)).
     *
     * @spec SPEC-384 Nr. 4 e) (6)
     * @spec LH-FA-50 e)
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `ein Wert ist nicht zugleich konkret und unbestimmt`() {
        fun undetermined(values: Map<String, Any>, names: List<String>) =
            withState(state(objects = listOf(obj("document", DOCUMENT, values, names), obj("org_unit", UNIT))))
        undetermined(mapOf("name" to "x"), listOf("name")).rejected("$STATE.objects[0].undetermined[0]")
        undetermined(emptyMap(), listOf("name", "name")).rejected("$STATE.objects[0].undetermined[1]")
        undetermined(mapOf("name" to "x"), listOf("rank")).accepted()
        undetermined(emptyMap(), listOf("name", "rank")).accepted()
    }

    private companion object {
        const val CASES = "$.policyModel.testCases"
    }
}
