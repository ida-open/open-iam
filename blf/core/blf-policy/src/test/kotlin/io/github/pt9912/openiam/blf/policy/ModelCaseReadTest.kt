package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PRINCIPAL
import io.github.pt9912.openiam.blf.policy.ModelFixture.PARENT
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
 * SPEC-384 Nr. 4, Verstöße nach Nr. 4 d) mit dem Bericht nach SPEC-387 Nr. 9 b) und das Ergebnis je Fall.
 *
 * Grenze: Dass die Ausgangslage gelesen wird, zeigt ein Fall über das Ergebnis einer Auswertung; deren Regeln
 * (SPEC-385) setzen die Fälle voraus und belegen sie nicht. Die Kennung der Korrelation im Aufruf und die Kennungen
 * der Beziehungen der Ausgangslage sind nicht beobachtbar und nicht geprüft.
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

    /** `expected` ist `ALLOW`, `DENY` oder `HIDE`; `FAILED` ist nicht erwartbar und besteht so nie (SPEC-384 Nr. 4). */
    @Test
    fun `FAILED und unbekannte Erwartung werden abgewiesen`() {
        withCases(case(expected = "FAILED")).rejected("expected", value = "FAILED")
        withCases(case(expected = "allow")).rejected("expected", value = "allow")
        withCases(case() - "expected").rejected("expected")
        withCases(case() - "caseId").rejected("caseId")
    }

    /** `request` nennt genau eines von `principal` und `process` (SPEC-384 Nr. 4 c)). */
    @Test
    fun `genau eines von principal und process`() {
        val process = mapOf("process" to mapOf("packageId" to "flow.v1", "definitionId" to "approve"))
        withRequest(request() + process).rejected("request")
        withRequest(request() - "principal").rejected("request")
    }

    /**
     * Die Frage eines Prozesses trägt `process` und keinen Principal; eine Erlaubnis mit `process` gilt allein für
     * die Frage desselben Prozesses (SPEC-384 Nr. 2 g), Nr. 4 c), SPEC-385 Nr. 1 und Nr. 2). `process.packageId` ist
     * eine Paketkennung nach SPEC-463 Nr. 1 a).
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
            .rejected("packageId", value = "a b")
    }

    /**
     * Ein nicht in `principals` geführter Principal hat keine Identität und damit keine Rolle; ein geführter ohne
     * `identityId` ebenso, und ein `path` endet bei keiner seiner Identität (SPEC-384 Nr. 2 b), Nr. 4 c),
     * SPEC-385 Nr. 3).
     * Grenze: Dass ein geführter Principal seine Systemrollen trägt, ist nicht beobachtbar, weil der Ausdruck
     * `principal.systemRoles` gegen SPEC-460 Nr. 3 b) nicht annimmt (Abweichung im Plan, §6).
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
     * Identität: Art `PERSON` oder `SERVICE`, `active` als Wahrheitswert, Attribute des Typs `identity` (SPEC-384
     * Nr. 4, Nr. 4 a) und d)). Eine nicht aktive Identität ergibt `DENY` (SPEC-385 Nr. 2), ihr Attribut ist lesbar.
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
        withState(state(identities = listOf(identity() + ("kind" to "ROBOT")))).rejected("kind", value = "ROBOT")
        withState(state(identities = listOf(identity() + ("active" to "true")))).rejected("active")
        withState(state(identities = listOf(identity(attributes = mapOf("nope" to "x"))))).rejected("nope")
    }

    /**
     * Kennungen sind `UUID` in der Textform nach SPEC-460 Nr. 4: 8-4-4-4-12 Hexziffern in Kleinschreibung (SPEC-384
     * Nr. 4 a)). Eine andere Kodierung desselben Werts wird vor jedem Vergleich abgewiesen.
     */
    @Test
    fun `Kennungen sind kanonische UUID`() {
        val lower = "abcdef00-0000-4000-8000-000000000011"
        val document = obj("document", UUID.fromString(lower))
        withCases(case(state = state(objects = listOf(document)), request = request(resource = objectResource() +
            ("objectId" to lower)))).accepted()
        for (id in listOf(lower.uppercase(), "abcdef0-0-4000-8000-11", "nope")) {
            runCatching { withState(state(objects = listOf(document + ("objectId" to id)))).rejected("objectId") }
                .onFailure { throw AssertionError(id, it) }
        }
        withState(state(identities = listOf(identity() + ("identityId" to lower.uppercase()))))
            .rejected("identityId")
    }

    /** Werte stehen in der Textform ihres Typs nach SPEC-460 Nr. 4 (SPEC-384 Nr. 4 a)); ein Wert falschen Typs ist ein Verstoß (d)). */
    @Test
    fun `Attributwerte in der Textform ihres Typs`() {
        fun document(values: Map<String, Any>) = withState(state(objects = listOf(obj("document", DOCUMENT, values))))
        document(
            mapOf(
                "name" to "x", "rank" to "-1", "amount" to "1.50", "due" to "2026-01-01T00:00:00.123456Z",
                "codes" to listOf("1", "2"), "rates" to listOf("1.5"),
            ),
        ).accepted()
        val invalid = mapOf(
            "rank" to "01", "amount" to "1.", "due" to "2026-01-01T00:00:00.1234567Z",
            "codes" to listOf("x"), "rates" to listOf("a"), "nope" to "x",
        )
        for ((key, value) in invalid) {
            runCatching { document(mapOf(key to value)).rejected(key) }.onFailure { throw AssertionError(key, it) }
        }
        document(mapOf("rank" to "1.5")).rejected("rank", value = "1.5")
        document(mapOf("due" to "2026-01-01")).rejected("due", value = "2026-01-01")
        document(mapOf("codes" to "1")).rejected("codes")
        document(mapOf("codes" to listOf("1.5"))).rejected("codes", value = "1.5")
    }

    /**
     * Zwei zulässige Kodierungen desselben Werts (`DECIMAL` 1.5 und 1.50, `DATETIME` ohne und mit Nachkommastellen)
     * erfüllen denselben Vergleich (SPEC-460 Nr. 4, SPEC-384 Nr. 4 a)).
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
     */
    @Test
    fun `unbestimmter Wert wird als unbestimmt gelesen`() {
        val absent = rule("absent", "object.read") + ("condition" to op("not", op("exists", attr("resource", "name"))))
        fun named(id: String, expected: String, undetermined: List<String>) = case(
            id, expected, state(objects = listOf(obj("document", DOCUMENT, undetermined = undetermined)), roles = emptyList()),
        )
        withCases(named("missing", "ALLOW", emptyList()), named("undetermined", "DENY", listOf("name")), rules = listOf(absent))
            .accepted()
        withState(state(objects = listOf(obj("document", DOCUMENT, undetermined = listOf("nope"))))).rejected("undetermined")
    }

    /** Eine ruhende Beziehung der Ausgangslage wird als ruhend gelesen (SPEC-384 Nr. 4, SPEC-385 Nr. 9). */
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

    /** `call` trägt Zeitpunkt und Berechtigungen; ohne `call` ist eine Bedingung über `call.*` unbekannt (SPEC-385 Nr. 3). */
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
        withCases(case() + ("call" to call + ("time" to "gestern"))).rejected("time", value = "gestern")
    }

    /**
     * Jedes Feld eines Prüffalls, das die Struktur in SPEC-384 Nr. 4 ohne `?` führt und der Leser als Pflicht liest,
     * fehlt einzeln und ist ein Verstoß mit seinem Schlüssel im Feldpfad: Fall, Identität, Principal, Objekt,
     * Beziehung, Rolle, Verantwortlicher, `call`, Anfrage mit `principal` oder `process`, Ressource und vorgeschlagene
     * Beziehung.
     * Grenze: Die Listen der Ausgangslage, `undetermined` eines Objekts, `systemRoles` eines Principals und `owners`
     * einer Rolle fehlen in keinem Fall, weil der Code sie gegen die Struktur optional liest (Abweichung im Plan, §6).
     */
    @Test
    fun `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen`() {
        fun missing(key: String, report: ModelCheckReport) =
            runCatching { report.rejected(key) }.onFailure { throw AssertionError(key, it) }
        for (key in case().keys) missing(key, withCases(case() - key))
        for (key in identity().keys) missing(key, withState(state(identities = listOf(identity() - key))))
        for (key in listOf("issuer", "principalId")) {
            missing(key, withState(state(principals = listOf(principal() - key))))
        }
        val document = obj("document", DOCUMENT)
        for (key in listOf("typeId", "objectId", "attributes")) {
            missing(key, withState(state(objects = listOf(document - key, obj("org_unit", UNIT)))))
        }
        val link = edge("document_unit", DOCUMENT, UNIT)
        for (key in link.keys) missing(key, withState(state(relations = listOf(link - key))))
        for (key in listOf("roleId", "permissions", "assignedTo")) {
            missing(key, withState(state(roles = listOf(role() - key))))
        }
        val owner = mapOf("issuer" to ISSUER, "principalId" to "p")
        for (key in owner.keys) missing(key, withState(state(roles = listOf(role() + ("owners" to listOf(owner - key))))))
        val call = mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to emptyList<Any>())
        for (key in call.keys) missing(key, withCases(case() + ("call" to call - key)))
        for (key in listOf("action", "resource")) missing(key, withRequest(request() - key))
        val asker = mapOf("issuer" to ISSUER, "principalId" to PRINCIPAL)
        for (key in asker.keys) missing(key, withRequest(request(subject = mapOf("principal" to asker - key))))
        val process = mapOf("packageId" to "flow.v1", "definitionId" to "approve")
        for (key in process.keys) missing(key, withRequest(request(subject = mapOf("process" to process - key))))
        missing("kind", withRequest(request(resource = objectResource() - "kind")))
        val proposed = mapOf("relationTypeId" to "document_unit", "targetId" to UNIT.toString())
        val created = mapOf("kind" to "NEW", "typeId" to "document")
        for (key in proposed.keys) {
            missing(key, withRequest(request("object.create", created + ("proposedRelations" to listOf(proposed - key)))))
        }
    }

    /** Eine leere Liste `records` ist zulässig (SPEC-384 Nr. 4 `TestState`); die Standard-Ausgangslage führt sie. */
    @Test
    fun `leere records werden angenommen`() {
        withState(state() + ("records" to emptyList<Any>())).accepted()
    }

    /** Ein unbekanntes Feld ist an jeder Stelle eines Prüffalls ein Verstoß mit seinem Pfad (SPEC-463 Nr. 2). */
    @Test
    fun `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen`() {
        val extra = "extra" to "x"
        withCases(case() + extra).rejected("extra")
        withState(state() + extra).rejected("extra")
        withRequest(request() + extra).rejected("extra")
        withRequest(request(resource = objectResource() + extra)).rejected("extra")
        withState(state(identities = listOf(identity() + extra))).rejected("extra")
        withState(state(principals = listOf(principal() + extra))).rejected("extra")
        withState(state(objects = listOf(obj("document", DOCUMENT) + extra))).rejected("extra")
        withState(state(relations = listOf(edge("document_unit", DOCUMENT, UNIT) + extra))).rejected("extra")
        withState(state(roles = listOf(role() + extra))).rejected("extra")
        withState(state(roles = listOf(role() + ("owners" to listOf(mapOf("issuer" to "i", "principalId" to "p", extra))))))
            .rejected("extra")
        withCases(case() + ("call" to mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to emptyList<Any>(), extra)))
            .rejected("extra")
        withRequest(request() + ("principal" to mapOf("issuer" to ISSUER, "principalId" to "p", extra))).rejected("extra")
    }

    /**
     * Rollen: Berechtigungen als Namen ohne Doppelte (SPEC-308 Nr. 1 a), SPEC-384 Nr. 2 a)), `owners` mit `issuer`
     * und `principalId` und wahlweise `dormant` als Wahrheitswert, `assignedTo` allein geführte Identitäten (Nr. 4,
     * Nr. 4 a) und d)).
     */
    @Test
    fun `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen`() {
        val owner = mapOf("issuer" to "i", "principalId" to "p", "dormant" to true)
        withState(state(roles = listOf(role() + ("owners" to listOf(owner))))).accepted()
        withState(state(roles = listOf(role(permissions = listOf("a b"))))).rejected("permissions", value = "a b")
        withState(state(roles = listOf(role(permissions = listOf("a", "b", "a"))))).rejected("roles")
        withState(state(roles = listOf(role() + ("owners" to listOf(owner - "principalId"))))).rejected("principalId")
        withState(state(roles = listOf(role() + ("owners" to listOf(owner + ("dormant" to "ja")))))).rejected("dormant")
        withState(state(roles = listOf(role(assignedTo = listOf(OTHER_IDENTITY))))).rejected("assignedTo")
    }

    /**
     * Ausgangslage: Eine unbekannte Relationskennung, ein Relationsende, das nicht als Objekt des Typs geführt ist, eine
     * unbekannte Identität eines Principals und eine unbekannte Systemrolle sind Verstöße (SPEC-384 Nr. 4 d)).
     */
    @Test
    fun `Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen`() {
        fun relation(vararg edges: Map<String, Any>) = withState(state(relations = edges.toList()))
        relation(edge("nope", DOCUMENT, UNIT)).rejected("relationTypeId", value = "nope")
        relation(edge("document_unit", PARENT, UNIT)).rejected("relations")
        relation(edge("document_unit", DOCUMENT, PARENT)).rejected("relations")
        relation(edge("document_unit", UNIT, UNIT)).rejected("relations")
        withState(state(principals = listOf(principal(OTHER_IDENTITY)))).rejected("principals")
        withState(state(principals = listOf(principal(systemRoles = listOf("admin"))))).rejected("systemRoles", value = "admin")
        withState(state(objects = listOf(obj("nope", DOCUMENT)))).rejected("typeId", value = "nope")
    }

    /**
     * Anfrage: `kind` aus SPEC-382 Nr. 1 h); ein `OBJECT` nennt ein geführtes Objekt mit seiner Kennung; Attribut,
     * Relation und Ziel sind bekannt bzw. geführt, Relation und Ziel stehen zusammen (SPEC-382 Nr. 1 h), SPEC-384
     * Nr. 4 c) und d)).
     */
    @Test
    fun `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen`() {
        val unit = UNIT.toString()
        withRequest(request(resource = objectResource() + ("kind" to "THING"))).rejected("kind", value = "THING")
        withRequest(request(resource = objectResource(id = UNIT))).rejected("resource")
        withRequest(request(resource = objectResource() - "objectId")).rejected("resource")
        withRequest(request(resource = objectResource("nope"))).rejected("typeId", value = "nope")
        withRequest(request("attribute.read", objectResource()) + ("attributeId" to "nope")).rejected("attributeId")
        val relate = request("relation.create")
        withRequest(relate + mapOf("relationTypeId" to "org_unit_parent", "targetRef" to unit)).rejected("relationTypeId")
        withRequest(relate + mapOf("relationTypeId" to "document_unit", "targetRef" to PARENT.toString()))
            .rejected("request")
        withRequest(relate + mapOf("relationTypeId" to "document_unit", "targetRef" to DOCUMENT.toString())).rejected("request")
        withRequest(relate + ("relationTypeId" to "document_unit")).rejected("request")
        withRequest(relate + ("targetRef" to unit)).rejected("request")
        val tenant = request("schema.read", mapOf("kind" to "TENANT"))
        withRequest(tenant + mapOf("relationTypeId" to "nope", "targetRef" to unit)).rejected("relationTypeId")
        withRequest(tenant + ("attributeId" to "name")).rejected("attributeId")
    }

    /**
     * Ein neues Objekt nennt vorgeschlagene Werte in der Textform ihres Typs und vorgeschlagene Beziehungen mit
     * bekannter Relation und geführtem Ziel (SPEC-382 Nr. 1 h), SPEC-384 Nr. 4 a) und d)).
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
        proposing("proposed" to mapOf("rank" to "x")).rejected("rank", value = "x")
        proposing("proposedRelations" to relation("nope", UNIT)).rejected("relationTypeId", value = "nope")
        proposing("proposedRelations" to relation("document_unit", PARENT)).rejected("proposedRelations")
        proposing("proposedRelations" to relation("document_unit", DOCUMENT)).rejected("proposedRelations")
        val extra = relation("document_unit", UNIT).map { it + ("x" to "1") }
        proposing("proposedRelations" to extra).rejected("x")
    }
}
