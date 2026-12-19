package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.call
import io.github.pt9912.openiam.blf.policy.DecisionFixture.decide
import io.github.pt9912.openiam.blf.policy.DecisionFixture.grant
import io.github.pt9912.openiam.blf.policy.DecisionFixture.model
import io.github.pt9912.openiam.blf.policy.DecisionFixture.objectResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.outcome
import io.github.pt9912.openiam.blf.policy.DecisionFixture.process
import io.github.pt9912.openiam.blf.policy.DecisionFixture.relationResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.DecisionFixture.state
import io.github.pt9912.openiam.blf.policy.DecisionFixture.subject
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.PRINCIPAL
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ROLE
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.time
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Entscheidung des aktiven Modells über `PolicyPort.decide` (SPEC-382 Nr. 1) nach SPEC-385 Nr. 1 bis 4, Nr. 7 und
 * Nr. 8, dem Typfehler nach Nr. 6 und den Ausdrucksregeln von SPEC-460 Nr. 6, Nr. 8 und Nr. 10 ([LH-FA-50] b) bis
 * d)).
 *
 * Grenze: Beziehungswege, Aufwand, Grenzen und ruhende Beziehungen (SPEC-385 Nr. 5, Nr. 6, Nr. 9) belegt
 * [ModelPathDecisionTest]; Laden, Mandant und Ausnahmen [TenantModelPolicyTest]. Von den Quellen `principal.*` prüft
 * die Klasse `principal.issuer`, die übrigen nimmt der Parser nicht an; pseudonymisierte Attribute und die Familien
 * `if`, `UUID`, `DATE`, `ENUM` und `LIST<TEXT>` belegt [ModelExpressionValuesTest].
 */
class ModelDecisionTest {
    private val readAll = rule("read_all", "object.read")
    private val viaUnit = listOf(step("document_unit"), step("identity_unit", "REVERSE"))

    private fun allowIf(condition: Map<String, Any>, vararg actions: String = arrayOf("object.read")) =
        rule("allow_if", *actions) + ("condition" to condition)

    private fun denyIf(condition: Map<String, Any>, vararg actions: String = arrayOf("object.read")) =
        rule("deny_if", *actions, effect = "PROHIBITION") + ("condition" to condition)

    /** Ausgangslage mit dem Dokument, dessen `name` `offen` ist, sofern [values] ihn nicht ersetzt. */
    private fun document(vararg values: Pair<String, ObjectValue>) =
        state().put("document", DOCUMENT, "name" to TypedValue.Text("offen"), *values)

    /** Ausgang einer Erlaubnis allein mit [condition] am Dokument mit den Werten [values]. */
    private fun allowedIf(condition: Map<String, Any>, vararg values: Pair<String, ObjectValue>) =
        outcome(model(allowIf(condition)), state = document(*values))

    private fun allowedIf(condition: Map<String, Any>, call: io.github.pt9912.openiam.blf.api.Call?) =
        outcome(model(allowIf(condition)), request(call = call))

    private fun eq(left: Map<String, Any>, right: Map<String, Any>) = op("eq", left, right)

    private val name = attr("resource", "name")
    private val rank = attr("resource", "rank")
    private val five = TypedValue.Integer(5)

    /**
     * SPEC-385 Nr. 1: Eine Regel trifft nur bei genannter Aktion und passendem Typ der Ressource.
     *
     * @spec SPEC-385 Nr. 1
     */
    @Test
    fun `Regel greift allein bei genannter Aktion und gleichem Typ`() {
        val roleState = state().put("role", ROLE)
        assertEquals(Outcome.ALLOW, outcome(model(readAll)))
        assertEquals(Outcome.DENY, outcome(model(readAll), request("object.update")))
        assertEquals(Outcome.DENY, outcome(model(readAll), request(resource = objectResource("role", ROLE)), roleState))
    }

    /**
     * SPEC-385 Nr. 1, SPEC-384 Nr. 1 (Ressource `TENANT` einer Regel): Eine Regel mit `TENANT` passt allein auf die
     * Frage nach dem Mandanten.
     *
     * @spec SPEC-385 Nr. 1
     * @spec SPEC-384 Nr. 1 Ressource TENANT
     */
    @Test
    fun `Regel des Mandanten passt allein auf die Frage nach dem Mandanten`() {
        val tenantRule = rule("schema", "schema.read", resource = "TENANT")
        val tenant = Resource(ResourceKind.TENANT, null)
        assertEquals(Outcome.ALLOW, outcome(model(tenantRule), request("schema.read", tenant)))
        assertEquals(Outcome.DENY, outcome(model(tenantRule), request("schema.read")))
        assertEquals(Outcome.DENY, outcome(model(readAll), request(resource = tenant)))
    }

    /**
     * Eine Regel `{ recordKind }` passt allein auf einen Datensatz derselben Art (SPEC-385 Nr. 1, SPEC-384 Nr. 1);
     * an einem Datensatz einer anderen Art, an einem Objekt und an der Frage nach dem Mandanten entscheidet sie nicht,
     * und eine Regel des Mandanten passt nicht auf einen Datensatz.
     *
     * @spec SPEC-385 Nr. 1
     * @spec SPEC-384 Nr. 1 Ressource recordKind
     */
    @Test
    fun `Regel ueber Datensaetze passt allein auf ihre Art`() {
        val assignRule = rule("assign", "role.assign", resource = mapOf("recordKind" to "ASSIGNMENT"))
        fun record(kind: RecordKind) =
            Resource(ResourceKind.RECORD, null, recordKind = kind, recordId = "00000000-0000-4000-8000-000000000061")
        assertEquals(Outcome.ALLOW, outcome(model(assignRule), request("role.assign", record(RecordKind.ASSIGNMENT))))
        for (other in listOf(RecordKind.ACCESS_REQUEST, RecordKind.CAMPAIGN)) {
            assertEquals(Outcome.DENY, outcome(model(assignRule), request("role.assign", record(other))), "$other")
        }
        assertEquals(Outcome.DENY, outcome(model(assignRule), request("role.assign")))
        val tenant = Resource(ResourceKind.TENANT, null)
        assertEquals(Outcome.DENY, outcome(model(assignRule), request("role.assign", tenant)))
        val tenantRule = rule("tenant", "schema.read", resource = "TENANT")
        assertEquals(Outcome.DENY, outcome(model(tenantRule), request("schema.read", record(RecordKind.ASSIGNMENT))))
    }

    /**
     * Eine Bedingung liest `resource.<field>` aus `fields` der Anfrage (SPEC-383 Nr. 2 b), SPEC-385 Nr. 4): mit Wert
     * `ALLOW`, ohne Feld `DENY`. Liest eine Regel einen Wert außerhalb der Textform seines Typs (keine Konstante der
     * Art), scheitert sie mit `POLICY_UNAVAILABLE`, auch neben einer zutreffenden Erlaubnis (SPEC-385 Nr. 2); ein
     * solcher Wert, den keine Regel liest, entscheidet nichts.
     *
     * Grenze: `resource.offerId` und `resource.relationTypeId` nimmt der Leser der Ausdrücke in `blf-model` nicht als
     * `name`; die Fälle lesen `state`.
     *
     * @spec SPEC-383 Nr. 2 b) Wert außerhalb der Textform
     * @spec SPEC-385 Nr. 2 und 4
     */
    @Test
    fun `Bedingung liest fields der Anfrage und scheitert an fremder Textform`() {
        val requests = mapOf("recordKind" to "ACCESS_REQUEST")
        val state = attr("resource", "state")
        val byState = rule("state", "access.request.read", resource = requests) +
            ("condition" to op("eq", state, state))
        val anyRequest = rule("any", "access.request.read", resource = requests)
        fun asked(fields: Map<String, String>?) = request(
            "access.request.read",
            Resource(ResourceKind.RECORD, null, recordKind = RecordKind.ACCESS_REQUEST, recordId = RECORD_ID,
                fields = fields),
        )
        assertEquals(Outcome.ALLOW, outcome(model(byState), asked(mapOf("state" to "APPROVED"))))
        assertEquals(Outcome.DENY, outcome(model(byState), asked(mapOf("kind" to "ASSIGN"))))
        assertEquals(Outcome.DENY, outcome(model(byState), asked(null)))
        val failed = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
        for (bad in listOf("approved", "RUNNING", "OFFEN")) {
            val decision = decide(model(anyRequest, byState), asked(mapOf("state" to bad))).copy(model = null)
            assertEquals(failed, decision, bad)
        }
        assertEquals(Outcome.ALLOW, outcome(model(byState), asked(mapOf("state" to "APPROVED", "kind" to "GRANT"))))
        assertEquals(Outcome.ALLOW, outcome(model(anyRequest), asked(mapOf("state" to "OFFEN"))))
    }

    /**
     * SPEC-385 Nr. 1, SPEC-384 Nr. 2 e): `attributes` und `relationTypes` begrenzen, auf welche Frage eine Regel passt;
     * das Verbot eines nicht geschützten Attributs ergibt beim Lesen `HIDE` (SPEC-385 Nr. 7 b)).
     *
     * @spec SPEC-385 Nr. 1 und 7 b)
     * @spec SPEC-384 Nr. 2 e) Wirkung der angegebenen Attribut- und Relationsarten
     */
    @Test
    fun `attributes und relationTypes begrenzen die Regel`() {
        val hideRank = rule("hide_rank", "attribute.read", effect = "PROHIBITION") + ("attributes" to listOf("rank"))
        val attribute = { id: String ->
            request("attribute.read", Resource(ResourceKind.OBJECT, "document", DOCUMENT, attributeId = id))
        }
        assertEquals(Outcome.ALLOW, outcome(model(hideRank), attribute("name")))
        assertEquals(Outcome.HIDE, outcome(model(hideRank), attribute("rank")))
        val link = { types: List<String> ->
            rule("link", "relation.create") + mapOf("relationTypes" to types, "target" to "ANY")
        }
        val create = request("relation.create", relationResource())
        assertEquals(Outcome.DENY, outcome(model(link(listOf("document_owner"))), create))
        assertEquals(Outcome.ALLOW, outcome(model(link(listOf("document_unit"))), create))
    }

    /**
     * SPEC-385 Nr. 1: Bei der Frage eines Prozesses passt eine Erlaubnis nur mit gleichem `process`, ein Verbot ohne
     * `process` oder mit gleichem; bei jeder anderen Frage passt keine Regel mit `process`.
     *
     * @spec SPEC-385 Nr. 1
     */
    @Test
    fun `Regeln mit process passen allein auf die Frage desselben Prozesses`() {
        fun link(id: String, effect: String = "ALLOWANCE", definition: String? = null) =
            rule(id, "relation.create", effect = effect) + ("target" to "ANY") +
                (definition?.let { mapOf("process" to mapOf("packageId" to "flow.v1", "definitionId" to it)) }
                    ?: emptyMap())
        val asked = request("relation.create", relationResource(), process())
        val allowed = link("allow_approve", definition = "approve")
        assertEquals(Outcome.ALLOW, outcome(model(allowed), asked))
        assertEquals(Outcome.DENY, outcome(model(link("allow_other", definition = "other")), asked))
        assertEquals(Outcome.DENY, outcome(model(link("allow_plain")), asked))
        assertEquals(Outcome.DENY, outcome(model(allowed, link("deny_plain", "PROHIBITION")), asked))
        assertEquals(Outcome.ALLOW, outcome(model(allowed, link("deny_other", "PROHIBITION", "other")), asked))
        assertEquals(Outcome.DENY, outcome(model(allowed, link("deny_same", "PROHIBITION", "approve")), asked))
        val principal = request("relation.create", relationResource())
        assertEquals(Outcome.DENY, outcome(model(allowed), principal))
        assertEquals(Outcome.ALLOW, outcome(model(link("allow_plain")), principal))
    }

    /**
     * SPEC-385 Nr. 2: Ein zutreffendes Verbot schlägt jede Erlaubnis; ohne zutreffende Erlaubnis ist es `DENY`.
     *
     * @spec SPEC-385 Nr. 2
     * @spec LH-FA-50 c) Vorrang des Verbots und Verweigerung ohne Erlaubnis
     */
    @Test
    fun `Verbot schlaegt Erlaubnis und ohne Erlaubnis ist es DENY`() {
        val deny = rule("deny_read", "object.read", effect = "PROHIBITION")
        assertEquals(Outcome.DENY, outcome(model(readAll, deny)))
        assertEquals(Outcome.DENY, outcome(model(rule("update_all", "object.update"))))
    }

    /**
     * Das Fixture übergibt `identity.active` in beiden Ständen. Die Policy entscheidet bei `false` mit `DENY`
     * (SPEC-385 Nr. 2).
     *
     * @spec SPEC-385 Nr. 2
     * @spec LH-FA-50 d) Verweigerung bei als inaktiv übergebener Identität
     */
    @Test
    fun `inaktive Identitaet ergibt DENY`() {
        assertEquals(Outcome.DENY, outcome(model(readAll), request(subject = subject(active = false))))
        assertEquals(Outcome.ALLOW, outcome(model(readAll), request(subject = subject(active = true))))
    }

    /**
     * SPEC-385 Nr. 2 und Nr. 6: Scheitert die Auswertung einer Regel (Division durch null), ist das Ergebnis `FAILED`
     * mit `POLICY_UNAVAILABLE`, auch neben einer zutreffenden Erlaubnis oder einem zutreffenden Verbot.
     *
     * @spec SPEC-385 Nr. 2 und 6
     * @spec LH-FA-50 g) Auswertungsfehler trotz Erlaubnis
     */
    @Test
    fun `Scheitern einer Regel ergibt FAILED auch neben Erlaubnis und Verbot`() {
        val failing = allowIf(eq(op("div", rank, integer("0")), integer("1")))
        val values = document("rank" to TypedValue.Integer(5)).view()
        val failed = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
        assertEquals(failed, decide(model(readAll, failing), view = values).copy(model = null))
        assertEquals(failed, decide(model(failing, readAll), view = values).copy(model = null))
        val deny = rule("deny_read", "object.read", effect = "PROHIBITION")
        assertEquals(failed, decide(model(deny, failing), view = values).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 3: Ohne Identität treffen `permission` und `path` nicht zu, auch nicht bei einem Verbot, und eine
     * Bedingung mit `subject.*` ist unbekannt, auch unter `isNull`. Eine Erlaubnis ohne `permission`, `path` und
     * `condition` trifft zu, weil alle angegebenen Teile zutreffen (SPEC-384 Nr. 2).
     *
     * @spec SPEC-385 Nr. 3
     * @spec LH-FA-50 d) fehlende Identität
     * @spec SPEC-384 Nr. 2 angegebene Regelteile
     */
    @Test
    fun `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt`() {
        val anonymous = request(subject = subject(identity = null, roles = listOf(grant())))
        val unknown = op("isNull", attr("subject", "department"))
        assertEquals(Outcome.ALLOW, outcome(model(readAll), anonymous))
        assertEquals(Outcome.DENY, outcome(model(ModelFixture.readRule()), anonymous))
        assertEquals(Outcome.DENY, outcome(model(rule("by_path", "object.read") + ("path" to viaUnit)), anonymous))
        val pathDeny = rule("deny_path", "object.read", effect = "PROHIBITION") + ("path" to viaUnit)
        val linked = state().link("document_unit", DOCUMENT, UNIT).link("identity_unit", IDENTITY, UNIT)
        assertEquals(Outcome.ALLOW, outcome(model(readAll, pathDeny), anonymous, linked))
        assertEquals(Outcome.DENY, outcome(model(readAll, pathDeny), request(), linked))
        assertEquals(Outcome.DENY, outcome(model(allowIf(unknown)), anonymous))
        assertEquals(Outcome.DENY, outcome(model(readAll, denyIf(unknown)), anonymous))
        assertEquals(Outcome.ALLOW, outcome(model(ModelFixture.readRule()), request()))
        assertEquals(Outcome.ALLOW, outcome(model(allowIf(unknown))))
    }

    /**
     * SPEC-385 Nr. 3: Ohne `call` ist jede Bedingung mit `call.*` unbekannt, auch unter `exists`.
     *
     * @spec SPEC-385 Nr. 3
     */
    @Test
    fun `ohne call ist eine Bedingung mit call unbekannt`() {
        val exists = op("exists", attr("call", "time"))
        assertEquals(Outcome.ALLOW, allowedIf(exists, call()))
        assertEquals(Outcome.DENY, allowedIf(exists, null))
        val listed = op("containsItem", attr("call", "permissions"), text("x"))
        assertEquals(Outcome.DENY, outcome(model(readAll, denyIf(listed)), request(call = null)))
        assertEquals(Outcome.ALLOW, outcome(model(readAll, denyIf(listed)), request(call = call("y"))))
    }

    /**
     * SPEC-385 Nr. 3: Ohne `principal` ist jede Bedingung mit `principal.*` unbekannt, auch unter `exists`; die Frage
     * eines Prozesses kommt aus dem Fixture ohne `principal` (SPEC-382 Nr. 1 i)), ein Verbot ohne `process` mit
     * `exists(principal.issuer)` trifft dort zu. Mit `principal` liest `principal.issuer` den Aussteller
     * (SPEC-460 Nr. 3 b)).
     *
     * @spec SPEC-385 Nr. 3
     * @spec SPEC-460 Nr. 3 b) principal.issuer
     */
    @Test
    fun `ohne principal ist eine Bedingung mit principal unbekannt`() {
        val issuer = attr("principal", "issuer")
        val allowed = rule("allow_approve", "relation.create") + mapOf(
            "target" to "ANY", "process" to mapOf("packageId" to "flow.v1", "definitionId" to "approve"),
        )
        val denyIssued = rule("deny_issued", "relation.create", effect = "PROHIBITION") +
            ("condition" to op("exists", issuer))
        val asked = request("relation.create", relationResource(), process())
        assertEquals(Outcome.ALLOW, outcome(model(allowed), asked))
        assertEquals(Outcome.DENY, outcome(model(allowed, denyIssued), asked))
        assertEquals(Outcome.ALLOW, allowedIf(eq(issuer, text(ISSUER)), call()))
        assertEquals(Outcome.DENY, allowedIf(eq(issuer, text(PRINCIPAL)), call()))
    }

    /**
     * SPEC-385 Nr. 4, SPEC-460 Nr. 10 d): Ein unbestimmter Wert macht die Bedingung unbekannt, auch unter `exists`
     * und `coalesce`; eine Erlaubnis trifft dann nicht zu, ein Verbot zu.
     *
     * @spec SPEC-385 Nr. 4
     * @spec SPEC-460 Nr. 10 d)
     */
    @Test
    fun `unbestimmter Wert macht die Bedingung unbekannt`() {
        val undetermined = "name" to UndeterminedValue
        assertEquals(Outcome.DENY, allowedIf(eq(name, text("offen")), undetermined))
        assertEquals(Outcome.DENY, allowedIf(op("exists", name), undetermined))
        assertEquals(Outcome.DENY, allowedIf(eq(op("coalesce", name, text("x")), text("x")), undetermined))
        assertEquals(Outcome.ALLOW, allowedIf(op("exists", name)))
        val closed = denyIf(eq(name, text("zu")))
        assertEquals(Outcome.DENY, outcome(model(readAll, closed), state = document(undetermined)))
        assertEquals(Outcome.ALLOW, outcome(model(readAll, closed)))
    }

    /**
     * SPEC-385 Nr. 4, SPEC-460 Nr. 10 a) bis c): Ein fehlender Wert macht die Bedingung außerhalb von `exists`,
     * `isNull` und `coalesce` unbekannt, ohne Kurzschluss; eine Rechnung mit fehlendem Argument fehlt, mit
     * vorhandenen liefert sie ihren Wert.
     *
     * @spec SPEC-385 Nr. 4
     * @spec SPEC-460 Nr. 10 a) bis c)
     */
    @Test
    fun `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt`() {
        assertEquals(Outcome.DENY, allowedIf(eq(rank, integer("1"))))
        assertEquals(Outcome.DENY, outcome(model(readAll, denyIf(eq(rank, integer("1"))))))
        assertEquals(Outcome.DENY, allowedIf(op("exists", rank)))
        assertEquals(Outcome.ALLOW, allowedIf(op("isNull", rank)))
        assertEquals(Outcome.ALLOW, allowedIf(eq(op("coalesce", rank, integer("5")), integer("5"))))
        assertEquals(Outcome.ALLOW, allowedIf(op("isNull", op("add", rank, integer("1")))))
        assertEquals(Outcome.DENY, allowedIf(eq(op("add", rank, integer("1")), integer("1"))))
        assertEquals(Outcome.ALLOW, allowedIf(eq(op("add", rank, integer("1")), integer("6")), "rank" to five))
        assertEquals(Outcome.DENY, allowedIf(op("or", eq(name, text("offen")), eq(rank, integer("1")))))
        assertEquals(Outcome.ALLOW, allowedIf(op("exists", rank), "rank" to TypedValue.Integer(1)))
    }

    /**
     * SPEC-385 Nr. 4: Ein fehlender Wert reicht durch geschachtelte Funktionen; `isNull(eq(rank, 1))` und
     * `coalesce(eq(rank, 1), true)` sind wahr, `eq(rank, 1)` unbekannt. Unter einem Verbot neben `read_all` greift
     * `isNull(eq(rank, 1))` ebenso.
     *
     * @spec SPEC-385 Nr. 4 fehlender Wert in geschachtelten Funktionen
     * @spec SPEC-460 Nr. 10 a) und c)
     */
    @Test
    fun `fehlender Wert reicht durch geschachtelte Funktionen`() {
        val missing = eq(rank, integer("1"))
        assertEquals(Outcome.ALLOW, allowedIf(op("isNull", missing)))
        assertEquals(Outcome.ALLOW, allowedIf(op("coalesce", missing, ModelFixture.bool(true))))
        assertEquals(Outcome.DENY, allowedIf(missing))
        assertEquals(Outcome.DENY, outcome(model(readAll, denyIf(op("isNull", missing)))))
        assertEquals(Outcome.DENY, allowedIf(op("isNull", missing), "rank" to TypedValue.Integer(1)))
    }

    /**
     * SPEC-460 Nr. 7 a): Ein gelesener `DECIMAL` mit 38 und mit 39 Stellen innerhalb von `precision` seines Attributs
     * wird exakt gelesen und verglichen, auch unter `isNull`, `coalesce`, `if`, `min` und `max`, die ihn unverändert
     * liefern. `add` berechnet einen Wert; mit 39 Stellen ist er `FAILED` mit `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-460 Nr. 7 a) gelesener Wert über 38 Stellen
     * @spec SPEC-385 Nr. 6 Auswertungsfehler eines berechneten Werts
     */
    @Test
    fun `gelesener DECIMAL ueber 38 Stellen wird exakt verglichen`() {
        val total = attr("resource", "total")
        val zero = integer("0")
        val passing = mapOf(
            "eq" to eq(total, total),
            "gt" to op("gt", total, zero),
            "isNull" to op("not", op("isNull", total)),
            "coalesce" to eq(op("coalesce", total, zero), total),
            "if" to eq(op("if", op("gt", total, zero), total, zero), total),
            "max" to eq(op("max", total, zero), total),
            "min" to eq(op("min", total, total), total),
        )
        for (digits in listOf(38, 39)) {
            val read = "total" to ObjectValue.Decimal(BigDecimal("9".repeat(digits)))
            for ((label, condition) in passing) {
                assertEquals(Outcome.ALLOW, allowedIf(condition, read), "$label mit $digits Stellen")
            }
            val sum = decide(model(allowIf(eq(op("add", total, zero), total))), view = document(read).view())
            val expected = if (digits == 38) PolicyDecision(Outcome.ALLOW) else
                PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
            assertEquals(expected, sum.copy(model = null), "add mit $digits Stellen")
        }
    }

    /**
     * SPEC-385 Nr. 4 (ohne Kurzschluss, jeder genannte Wert zählt), SPEC-460 Nr. 10 b): Ein fehlender Wert hinter dem
     * Glied, das `and` oder `or` schon entscheidet, macht die Bedingung unbekannt, auch unter `not`. Unbekannt trifft
     * ein Verbot zu und eine Erlaubnis nicht: `and(falsch, fehlend)` und `not(or(wahr, fehlend))` unter einem Verbot
     * ergeben `DENY`, `or(wahr, fehlend)` und `not(and(falsch, fehlend))` unter einer Erlaubnis ebenso; mit
     * vorhandenem Wert `ALLOW`.
     *
     * @spec SPEC-385 Nr. 4
     * @spec SPEC-460 Nr. 10 b)
     * @spec LH-FA-50 c) fehlender Bedingungswert
     */
    @Test
    fun `ohne Kurzschluss zaehlt ein fehlender Wert hinter dem entscheidenden Glied`() {
        val closed = eq(name, text("zu"))
        val open = eq(name, text("offen"))
        val missing = eq(rank, integer("1"))
        val present = document("rank" to five)
        assertEquals(Outcome.DENY, outcome(model(readAll, denyIf(op("and", closed, missing)))))
        assertEquals(Outcome.ALLOW, outcome(model(readAll, denyIf(op("and", closed, missing))), state = present))
        val negatedOr = model(readAll, denyIf(op("not", op("or", open, missing))))
        assertEquals(Outcome.DENY, outcome(negatedOr))
        assertEquals(Outcome.ALLOW, outcome(negatedOr, state = present))
        assertEquals(Outcome.DENY, allowedIf(op("or", open, missing)))
        assertEquals(Outcome.ALLOW, allowedIf(op("or", open, missing), "rank" to five))
        assertEquals(Outcome.DENY, allowedIf(op("not", op("and", closed, missing))))
        assertEquals(Outcome.ALLOW, allowedIf(op("not", op("and", closed, missing)), "rank" to five))
    }

    /**
     * SPEC-460 Nr. 10 b) (jedes Argument wird ausgewertet, ein Fehler darin zählt), SPEC-385 Nr. 2 und Nr. 6: Hinter
     * einem fehlenden Argument scheitert die Division durch null; die Entscheidung ist `FAILED` mit
     * `POLICY_UNAVAILABLE`, nicht die Verweigerung einer unbekannten Bedingung.
     *
     * @spec SPEC-460 Nr. 10 b)
     * @spec SPEC-385 Nr. 2 und 6
     */
    @Test
    fun `ein Fehler hinter einem fehlenden Argument ergibt FAILED`() {
        val failing = model(allowIf(eq(rank, op("div", attr("resource", "amount"), integer("0")))))
        val failed = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
        val values = document("amount" to TypedValue.Integer(1)).view()
        assertEquals(failed, decide(failing, view = values).copy(model = null))
    }

    /**
     * SPEC-460 Nr. 10 c): `exists` ist bei einer leeren Sammlung falsch, bei einem Element wahr.
     *
     * @spec SPEC-460 Nr. 10 c)
     */
    @Test
    fun `exists ist bei leerer Sammlung falsch`() {
        val codes = op("exists", attr("resource", "codes"))
        val rates = op("exists", attr("resource", "rates"))
        assertEquals(Outcome.DENY, allowedIf(codes, "codes" to ObjectValue.IntegerList(emptyList())))
        assertEquals(Outcome.ALLOW, allowedIf(codes, "codes" to ObjectValue.IntegerList(listOf(1))))
        assertEquals(Outcome.DENY, allowedIf(rates, "rates" to ObjectValue.DecimalList(emptyList())))
        assertEquals(Outcome.ALLOW, allowedIf(rates, "rates" to ObjectValue.DecimalList(listOf(BigDecimal.ONE))))
        val permissions = op("exists", attr("call", "permissions"))
        assertEquals(Outcome.DENY, allowedIf(permissions, call()))
        assertEquals(Outcome.ALLOW, allowedIf(permissions, call("doc.write")))
    }

    /**
     * SPEC-460 Nr. 8: Die Ordnung von Text vergleicht Codepunkte.
     *
     * @spec SPEC-460 Nr. 8
     */
    @Test
    fun `Ordnung von Text vergleicht Codepunkte`() {
        val below = { value: String, bound: String ->
            allowedIf(op("lt", name, text(bound)), "name" to TypedValue.Text(value))
        }
        assertEquals(Outcome.ALLOW, below("z", "é"))
        assertEquals(Outcome.DENY, below("é", "z"))
        assertEquals(Outcome.ALLOW, below("￿", "😀"))
        assertEquals(Outcome.DENY, below("😀", "￿"))
        assertEquals(Outcome.DENY, below("a", "a"))
    }

    /**
     * SPEC-460 Nr. 6: `lt` und `gt` ordnen zwei `DATETIME`.
     *
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `Zeitpunkte sind geordnet`() {
        val due = "due" to ObjectValue.DateTime(Instant.parse("2026-06-01T00:00:00Z"))
        val before = op("lt", attr("resource", "due"), time("2026-06-02T00:00:00Z"))
        val after = op("gt", attr("resource", "due"), time("2026-06-02T00:00:00Z"))
        assertEquals(Outcome.ALLOW, allowedIf(before, due))
        assertEquals(Outcome.DENY, allowedIf(after, due))
    }

    /**
     * SPEC-460 Nr. 6, SPEC-186 Nr. 2 und Nr. 3: `eq`, `ne`, `not`, `and`, `or` und `containsItem` liefern ihren
     * Wahrheitswert.
     *
     * @spec SPEC-460 Nr. 6
     * @spec SPEC-186 Nr. 2 und 3 benutzte Operatoren und containsItem
     */
    @Test
    fun `Vergleich und Verknuepfung liefern ihren Wahrheitswert`() {
        val open = eq(name, text("offen"))
        val closed = eq(name, text("zu"))
        assertEquals(Outcome.ALLOW, allowedIf(open))
        assertEquals(Outcome.DENY, allowedIf(closed))
        assertEquals(Outcome.ALLOW, allowedIf(op("ne", name, text("zu"))))
        assertEquals(Outcome.DENY, allowedIf(op("ne", name, text("offen"))))
        assertEquals(Outcome.ALLOW, allowedIf(op("not", closed)))
        assertEquals(Outcome.DENY, allowedIf(op("not", open)))
        assertEquals(Outcome.DENY, allowedIf(op("and", open, closed)))
        assertEquals(Outcome.ALLOW, allowedIf(op("and", open, open)))
        assertEquals(Outcome.ALLOW, allowedIf(op("or", closed, open)))
        assertEquals(Outcome.DENY, allowedIf(op("or", closed, closed)))
        val listed = op("containsItem", attr("call", "permissions"), text("doc.write"))
        assertEquals(Outcome.ALLOW, allowedIf(listed, call("doc.read", "doc.write")))
        assertEquals(Outcome.DENY, allowedIf(listed, call("doc.read")))
    }

    /**
     * SPEC-385 Nr. 6, SPEC-460 Nr. 6: Ein Wert der Sicht, der nicht zur Signatur passt, ist ein Typfehler und ergibt
     * `FAILED` mit `POLICY_UNAVAILABLE`, beim Ordnen wie beim Verknüpfen.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `Typfehler ueber einen Wert der Sicht ergibt FAILED`() {
        val failed = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
        val ordered = model(allowIf(op("lt", name, text("x"))))
        assertEquals(Outcome.ALLOW, outcome(ordered, state = document()))
        assertEquals(failed, decide(ordered, view = document("name" to five).view()).copy(model = null))
        val negated = model(allowIf(op("not", attr("resource", "open"))))
        assertEquals(Outcome.ALLOW, outcome(negated, state = document("open" to TypedValue.Bool(false))))
        val text = document("open" to TypedValue.Text("nein")).view()
        assertEquals(failed, decide(negated, view = text).copy(model = null))
    }

    private fun attributeRequest(action: String, id: String, explicit: Boolean = false) =
        request(action, Resource(ResourceKind.OBJECT, "document", DOCUMENT, attributeId = id, explicit = explicit))

    private fun attributeRule(id: String, action: String, effect: String = "ALLOWANCE", vararg names: String) =
        rule(id, action, effect = effect) +
            (if (names.isEmpty()) emptyMap() else mapOf("attributes" to names.toList()))

    private fun protect(onDenied: String) =
        listOf(mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to onDenied))

    /**
     * SPEC-385 Nr. 7 a): Mit `explicit` ist ein Attribut geschützt; beim Lesen gilt `ALLOW` allein mit einer
     * Erlaubnis, die es nennt, und ohne Verbot, sonst ohne Eintrag in `protectedAttributes` `HIDE`.
     *
     * @spec SPEC-385 Nr. 7 a)
     */
    @Test
    fun `explicit schuetzt ein Attribut beim Lesen`() {
        val plain = attributeRule("read_any", "attribute.read")
        val named = attributeRule("read_name", "attribute.read", "ALLOWANCE", "name")
        val denied = attributeRule("hide_name", "attribute.read", "PROHIBITION", "name")
        val asked = attributeRequest("attribute.read", "name", explicit = true)
        assertEquals(Outcome.HIDE, outcome(model(plain), asked))
        assertEquals(Outcome.ALLOW, outcome(model(named), asked))
        assertEquals(Outcome.HIDE, outcome(model(named, denied), asked))
        assertEquals(Outcome.ALLOW, outcome(model(plain), attributeRequest("attribute.read", "name")))
    }

    /**
     * Ohne Erlaubnis, die das Attribut nennt, ergibt das Lesen eines mit `explicit` geschützten Attributs das
     * `onDenied` seines Eintrags in `protectedAttributes` (`DENY` bzw. `HIDE`), ohne Eintrag `HIDE`.
     *
     * @spec SPEC-385 Nr. 7 a)
     */
    @Test
    fun `beim Lesen gilt onDenied des Eintrags und ohne Eintrag HIDE`() {
        val plain = attributeRule("read_any", "attribute.read")
        val asked = attributeRequest("attribute.read", "name", explicit = true)
        assertEquals(Outcome.DENY, outcome(model(plain, protected = protect("DENY")), asked))
        assertEquals(Outcome.HIDE, outcome(model(plain, protected = protect("HIDE")), asked))
        assertEquals(Outcome.HIDE, outcome(model(plain), asked))
    }

    /**
     * SPEC-385 Nr. 7 a): Für ein in `protectedAttributes` geführtes Attribut gilt beim Lesen trotz einer Erlaubnis,
     * die es nennt, bei einem zutreffenden Verbot das `onDenied` seines Eintrags.
     *
     * @spec SPEC-385 Nr. 7 a)
     */
    @Test
    fun `Verbot neben benannter Erlaubnis ergibt onDenied des Eintrags`() {
        val named = attributeRule("read_name", "attribute.read", "ALLOWANCE", "name")
        val denied = attributeRule("deny_name", "attribute.read", "PROHIBITION", "name")
        val asked = attributeRequest("attribute.read", "name")
        assertEquals(Outcome.DENY, outcome(model(named, denied, protected = protect("DENY")), asked))
        assertEquals(Outcome.ALLOW, outcome(model(named, protected = protect("DENY")), asked))
    }

    /**
     * SPEC-385 Nr. 7 a): Ein geschütztes Attribut schreibt allein eine Erlaubnis, die es nennt; sonst `DENY`. Ein
     * nicht geschütztes folgt dem Objekt (Nr. 7 b)).
     *
     * @spec SPEC-385 Nr. 7 a) und b)
     */
    @Test
    fun `geschuetztes Attribut verlangt beim Schreiben eine benannte Erlaubnis`() {
        val plain = attributeRule("write_any", "attribute.write")
        val named = attributeRule("write_name", "attribute.write", "ALLOWANCE", "name")
        val write = attributeRequest("attribute.write", "name")
        assertEquals(Outcome.DENY, outcome(model(plain, protected = protect("HIDE")), write))
        assertEquals(Outcome.ALLOW, outcome(model(named, protected = protect("HIDE")), write))
        assertEquals(Outcome.DENY, outcome(model(plain), attributeRequest("attribute.write", "name", explicit = true)))
        assertEquals(Outcome.ALLOW, outcome(model(plain), write))
    }

    /**
     * SPEC-385 Nr. 7 b): Ein nicht geschütztes Attribut folgt dem Objekt; ein zutreffendes Verbot ergibt beim Lesen
     * `HIDE`, beim Schreiben `DENY`.
     *
     * @spec SPEC-385 Nr. 7 b)
     */
    @Test
    fun `nicht geschuetztes Attribut folgt dem Objekt bis auf ein Verbot`() {
        val read = attributeRequest("attribute.read", "rank")
        val write = attributeRequest("attribute.write", "rank")
        assertEquals(Outcome.ALLOW, outcome(model(readAll), read))
        assertEquals(Outcome.ALLOW, outcome(model(readAll), write))
        val hide = attributeRule("hide_rank", "attribute.read", "PROHIBITION", "rank")
        val lock = attributeRule("lock_rank", "attribute.write", "PROHIBITION", "rank")
        assertEquals(Outcome.HIDE, outcome(model(hide), read))
        assertEquals(Outcome.DENY, outcome(model(lock), write))
    }

    /**
     * SPEC-385 Nr. 7 c): Eine Relation mit `explicit` erlaubt allein eine Erlaubnis, deren `relationTypes` sie nennt.
     *
     * @spec SPEC-385 Nr. 7 c)
     */
    @Test
    fun `Relation mit explicit verlangt relationTypes`() {
        val any = rule("link_any", "relation.create") + ("target" to "ANY")
        val named = any + ("relationTypes" to listOf("document_unit"))
        val explicit = request("relation.create", relationResource(explicit = true))
        assertEquals(Outcome.DENY, outcome(model(any), explicit))
        assertEquals(Outcome.ALLOW, outcome(model(named), explicit))
        assertEquals(Outcome.ALLOW, outcome(model(any), request("relation.create", relationResource())))
    }

    /**
     * SPEC-382 Nr. 1 h): Ein Ziel der Relationsfrage, das die Sicht des Mandanten nicht führt, ergibt `DENY`, unter
     * einer Erlaubnis für jedes Ziel und unter einem Verbot mit Weg vom Ziel zur Identität, das ohne Ziel nicht träfe,
     * neben dieser Erlaubnis. Mit vorhandenem Ziel erlaubt die Erlaubnis, und das Verbot greift über den Weg. Eine
     * Art, die das Schema nicht registriert, ergibt `DENY`; eine Frage ohne Ziel lässt sich nicht bilden.
     *
     * @spec SPEC-382 Nr. 1 h) unbekanntes und fehlendes Ziel
     * @spec SPEC-385 Nr. 7 c) Relationsfrage ohne Ziel
     */
    @Test
    fun `Relationsfrage mit unbekanntem Ziel ergibt DENY und ohne Ziel laesst sie sich nicht bilden`() {
        val any = rule("link_any", "relation.create") + ("target" to "ANY")
        val member = mapOf("path" to listOf(step("identity_unit", "REVERSE")))
        val denyMember = rule("deny_member", "relation.create", effect = "PROHIBITION") + ("target" to member)
        val unknownTarget = UUID(9, 9)
        val linked = { target: UUID -> state().link("identity_unit", IDENTITY, target) }
        val known = request("relation.create", relationResource())
        val unknown = request("relation.create", relationResource(target = unknownTarget))
        assertEquals(Outcome.ALLOW, outcome(model(any), known))
        assertEquals(Outcome.DENY, outcome(model(any, denyMember), known, linked(UNIT)))
        assertEquals(Outcome.ALLOW, outcome(model(any, denyMember), known))
        assertEquals(Outcome.DENY, outcome(model(any), unknown))
        assertEquals(Outcome.DENY, outcome(model(any, denyMember), unknown, linked(unknownTarget)))
        assertEquals(Outcome.DENY, outcome(model(any, denyMember), unknown))
        val unregistered = request("relation.create", relationResource(relation = "document_nowhere"))
        assertEquals(Outcome.DENY, outcome(model(any), unregistered))
        val withoutTarget = Resource(ResourceKind.OBJECT, "document", DOCUMENT, relationTypeId = "document_unit")
        assertThrows<IllegalArgumentException> { request("relation.create", withoutTarget) }
    }

    /**
     * SPEC-382 Nr. 1 c): Eine Identität, die die Sicht des Mandanten nicht führt, ergibt `DENY` bei `active` wahr und
     * falsch, unter einer Erlaubnis ohne Bezug zur Identität und unter einem Verbot mit Weg zur Identität, das ohne
     * Identität nicht träfe, neben ihr. Mit vorhandener Identität erlaubt die Erlaubnis, und das Verbot greift über den
     * Weg.
     *
     * @spec SPEC-382 Nr. 1 c) unbekannte Identität bei jedem active
     * @spec LH-FA-50 d) Identität, die im Mandanten nicht vorhanden ist
     */
    @Test
    fun `unbekannte Identitaet ergibt DENY bei jedem active`() {
        val pathDeny = rule("deny_path", "object.read", effect = "PROHIBITION") + ("path" to viaUnit)
        val stranger = UUID(9, 1)
        val linked = { identity: UUID ->
            state().link("document_unit", DOCUMENT, UNIT).link("identity_unit", identity, UNIT)
        }
        assertEquals(Outcome.ALLOW, outcome(model(readAll)))
        assertEquals(Outcome.ALLOW, outcome(model(readAll, pathDeny)))
        assertEquals(Outcome.DENY, outcome(model(readAll, pathDeny), state = linked(IDENTITY)))
        for (active in listOf(true, false)) {
            val unknown = request(subject = subject(identity = stranger, active = active))
            assertEquals(Outcome.DENY, outcome(model(readAll), unknown), "Erlaubnis, active $active")
            assertEquals(Outcome.DENY, outcome(model(readAll, pathDeny), unknown), "Verbot, active $active")
            assertEquals(Outcome.DENY, outcome(model(readAll, pathDeny), unknown, linked(stranger)), "Weg, $active")
        }
    }

    /**
     * SPEC-385 Nr. 1, SPEC-384 Nr. 2 f): Bei `relation.*` gehören Typ, Weg vom Ziel zur Identität und Bedingung über
     * `target.*` von `target` zur Regel; ohne Identität trifft der Weg nicht zu (SPEC-385 Nr. 3).
     *
     * @spec SPEC-385 Nr. 1 und 3
     * @spec SPEC-384 Nr. 2 f)
     */
    @Test
    fun `target pruefen Typ Weg und Bedingung`() {
        fun link(target: Map<String, Any>) = rule("link", "relation.create") + ("target" to target)
        val create = request("relation.create", relationResource())
        assertEquals(Outcome.DENY, outcome(model(link(mapOf("typeId" to "identity"))), create))
        assertEquals(Outcome.ALLOW, outcome(model(link(mapOf("typeId" to "org_unit"))), create))
        val member = link(mapOf("path" to listOf(step("identity_unit", "REVERSE"))))
        val linked = state().link("identity_unit", IDENTITY, UNIT)
        assertEquals(Outcome.ALLOW, outcome(model(member), create, linked))
        assertEquals(Outcome.DENY, outcome(model(member), create))
        val anonymous = request("relation.create", relationResource(), subject(identity = null))
        assertEquals(Outcome.DENY, outcome(model(member), anonymous, linked))
        val named = link(mapOf("typeId" to "org_unit", "condition" to eq(attr("target", "name"), text("Einheit"))))
        val unit = { value: String -> state().put("org_unit", UNIT, "name" to TypedValue.Text(value)) }
        assertEquals(Outcome.ALLOW, outcome(model(named), create, unit("Einheit")))
        assertEquals(Outcome.DENY, outcome(model(named), create, unit("Andere")))
    }

    /**
     * Z1 in der Bedingung von `target`: `if` mit dem größten `INTEGER` und einem Zweig `DECIMAL` wählt nach dem Namen
     * des Ziels; der gewählte `INTEGER`-Wert ist ein `DECIMAL`, sodass `add` darüber eine Summe über 64 Bit ergibt und
     * die Erlaubnis gilt. Mit dem anderen Namen wählt `if` den Zweig `DECIMAL`, und die Bedingung ist falsch.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei if
     * @spec SPEC-384 Nr. 2 f)
     */
    @Test
    fun `gewaehlter INTEGER-Wert in der Bedingung des Ziels ist DECIMAL`() {
        val chosen = op("if", eq(attr("target", "name"), text("Einheit")), integer("${Long.MAX_VALUE}"),
            ModelFixture.decimal("-2.5"))
        val condition = op("gt", op("add", chosen, integer("1")), integer("0"))
        val target = mapOf("typeId" to "org_unit", "condition" to condition)
        val sized = rule("link", "relation.create") + ("target" to target)
        val unit = { value: String -> state().put("org_unit", UNIT, "name" to TypedValue.Text(value)) }
        val create = request("relation.create", relationResource())
        assertEquals(Outcome.ALLOW, outcome(model(sized), create, unit("Einheit")))
        assertEquals(Outcome.DENY, outcome(model(sized), create, unit("Andere")))
    }

    private val allOfType = Resource(ResourceKind.ALL_OF_TYPE, "document")
    private val anyOfType = Resource(ResourceKind.ANY_OF_TYPE, "document")
    private val einkauf = state().put("identity", IDENTITY, "department" to TypedValue.Text("Einkauf"))

    private fun ofType(resource: Resource, vararg rules: Map<String, Any>) =
        outcome(model(*rules), request(resource = resource), einkauf)

    /**
     * SPEC-385 Nr. 8 a): Bei `ALL_OF_TYPE` zählt eine Erlaubnis nur ohne `path` und ohne `resource.*`; ein Verbot mit
     * `path` oder `resource.*`, dessen `permission` zutrifft, gilt als zutreffend.
     *
     * @spec SPEC-385 Nr. 8 a)
     */
    @Test
    fun `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`() {
        val permitted = ModelFixture.readRule()
        assertEquals(Outcome.ALLOW, ofType(allOfType, permitted))
        assertEquals(Outcome.DENY, ofType(allOfType, permitted + ("path" to viaUnit)))
        assertEquals(Outcome.DENY, ofType(allOfType, allowIf(op("isNull", name))))
        assertEquals(Outcome.ALLOW, ofType(allOfType, allowIf(eq(attr("subject", "department"), text("Einkauf")))))
        val pathDeny = rule("deny_path", "object.read", effect = "PROHIBITION") + ("path" to viaUnit)
        assertEquals(Outcome.DENY, ofType(allOfType, permitted, pathDeny + ("permission" to "doc.read")))
        assertEquals(Outcome.ALLOW, ofType(allOfType, permitted, pathDeny + ("permission" to "doc.other")))
        assertEquals(Outcome.DENY, ofType(allOfType, permitted, denyIf(op("exists", name))))
    }

    /**
     * SPEC-385 Nr. 8 b): Bei `ANY_OF_TYPE` zählt eine Erlaubnis mit zutreffender `permission`, gleich ob mit `path`
     * oder `resource.*`; ein Verbot zählt nur ohne `path` und ohne `resource.*`.
     *
     * @spec SPEC-385 Nr. 8 b)
     */
    @Test
    fun `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie`() {
        val permitted = ModelFixture.readRule()
        assertEquals(Outcome.ALLOW, ofType(anyOfType, permitted + ("path" to viaUnit)))
        assertEquals(Outcome.ALLOW, ofType(anyOfType, allowIf(op("exists", name))))
        val mixed = op("and", op("exists", name), eq(attr("subject", "department"), text("Einkauf")))
        assertEquals(Outcome.ALLOW, ofType(anyOfType, allowIf(mixed)))
        val other = allowIf(op("exists", name)) + ("permission" to "doc.other")
        assertEquals(Outcome.DENY, ofType(anyOfType, other))
        val pathDeny = rule("deny_path", "object.read", effect = "PROHIBITION") + ("path" to viaUnit)
        assertEquals(Outcome.ALLOW, ofType(anyOfType, readAll, pathDeny))
        assertEquals(Outcome.ALLOW, ofType(anyOfType, readAll, denyIf(op("isNull", name))))
        assertEquals(Outcome.DENY, ofType(anyOfType, readAll, rule("deny_all", "object.read", effect = "PROHIBITION")))
    }

    private fun proposal(vararg relations: Pair<String, UUID>, values: Map<String, ObjectValue> = emptyMap()) =
        Resource(
            ResourceKind.NEW, "document", proposed = values,
            proposedRelations = relations.map { (type, target) -> ProposedRelation(type, target) },
        )

    private val createAll = rule("create_all", "object.create")

    private fun create(resource: Resource, state: DecisionFixture.State, vararg rules: Map<String, Any>) =
        outcome(model(*rules), request("object.create", resource), state)

    /**
     * SPEC-385 Nr. 8 c): Bei `NEW` liest `resource.*` die vorgeschlagenen Werte; eine Erlaubnis mit `path` trifft
     * nicht.
     *
     * @spec SPEC-385 Nr. 8 c)
     */
    @Test
    fun `NEW liest vorgeschlagene Werte und Erlaubnis mit Weg trifft nicht`() {
        val named = allowIf(eq(name, text("neu")), "object.create")
        assertEquals(Outcome.ALLOW, create(proposal(values = mapOf("name" to TypedValue.Text("neu"))), state(), named))
        assertEquals(Outcome.DENY, create(proposal(values = mapOf("name" to TypedValue.Text("alt"))), state(), named))
        val owned = createAll + ("path" to listOf(step("document_owner")))
        assertEquals(Outcome.DENY, create(proposal("document_owner" to IDENTITY), state(), owned))
    }

    /**
     * SPEC-385 Nr. 8 c): Für ein Attribut in `proposedProtected` ist bei `NEW` `exists` wahr und `isNull` falsch;
     * jede Verwendung seines Werts macht die Bedingung unbekannt (Nr. 4), sodass eine Erlaubnis nicht und ein Verbot
     * zutrifft.
     *
     * @spec SPEC-385 Nr. 4 und Nr. 8 c)
     */
    @Test
    fun `NEW mit geschuetztem Vorschlag kennt das Dasein und nicht den Wert`() {
        val hidden = Resource(ResourceKind.NEW, "document", proposed = emptyMap(), proposedProtected = setOf("name"))
        val ask = { rules: List<Map<String, Any>> -> create(hidden, state(), *rules.toTypedArray()) }
        assertEquals(Outcome.ALLOW, ask(listOf(allowIf(op("exists", name), "object.create"))))
        assertEquals(Outcome.DENY, ask(listOf(allowIf(op("isNull", name), "object.create"))))
        assertEquals(Outcome.DENY, ask(listOf(allowIf(op("ne", name, text("x")), "object.create"))))
        val fallback = eq(op("coalesce", name, text("x")), text("x"))
        assertEquals(Outcome.DENY, ask(listOf(allowIf(fallback, "object.create"))))
        val proposedToo = hidden.copy(proposed = mapOf("name" to TypedValue.Text("x")))
        val named = allowIf(eq(name, text("x")), "object.create")
        assertEquals(Outcome.DENY, create(proposedToo, state(), named))
        assertEquals(Outcome.DENY, ask(listOf(createAll, denyIf(eq(name, text("x")), "object.create"))))
        assertEquals(Outcome.ALLOW, ask(listOf(createAll, denyIf(op("isNull", name), "object.create"))))
    }

    /**
     * SPEC-385 Nr. 8 c): Ein Verbot mit `path` wertet bei `NEW` die vorgeschlagenen Beziehungen als Anfang der Kette;
     * eine vorgeschlagene Beziehung anderer Art beginnt sie nicht. Ein erster Schritt `REVERSE` folgt keiner
     * vorgeschlagenen Beziehung, deren Quelle das neue Objekt ist (`FORWARD` führt von der Quelle zum Ziel, SPEC-384
     * Nr. 2 c)); `ONCE` und `ONE_OR_MORE` folgen ihrem `repeat` (SPEC-384 Nr. 1).
     *
     * @spec SPEC-385 Nr. 8 c) vorgeschlagene Beziehung der Art des ersten Schritts
     * @spec SPEC-384 Nr. 1 und Nr. 2 c) Richtung und Wiederholungsmaß des ersten Schritts
     */
    @Test
    fun `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen`() {
        val unitDeny = rule("deny_unit", "object.create", effect = "PROHIBITION") + ("path" to viaUnit)
        val member = state().link("identity_unit", IDENTITY, UNIT)
        assertEquals(Outcome.DENY, create(proposal("document_unit" to UNIT), member, createAll, unitDeny))
        assertEquals(Outcome.ALLOW, create(proposal(), member, createAll, unitDeny))
        assertEquals(Outcome.ALLOW, create(proposal("document_editor" to IDENTITY), member, createAll, unitDeny))
        val editorDeny = rule("deny_editor", "object.create", effect = "PROHIBITION") +
            ("path" to listOf(step("document_editor")))
        assertEquals(Outcome.DENY, create(proposal("document_editor" to IDENTITY), state(), createAll, editorDeny))
        assertEquals(Outcome.ALLOW, create(proposal("document_owner" to IDENTITY), state(), createAll, editorDeny))
        val parent = UUID(0x200, 2)
        val grand = UUID(0x200, 3)
        val chain = state().link("document_parent", parent, grand).link("document_editor", grand, IDENTITY)
        val upward = { first: Map<String, Any> ->
            rule("deny_chain", "object.create", effect = "PROHIBITION") +
                ("path" to listOf(first, step("document_editor")))
        }
        val proposed = proposal("document_parent" to parent)
        assertEquals(Outcome.DENY, create(proposed, chain, createAll, upward(step("document_parent", "FORWARD",
            "ONE_OR_MORE"))))
        assertEquals(Outcome.ALLOW, create(proposed, chain, createAll, upward(step("document_parent"))))
        val reverse = state().link("document_editor", parent, IDENTITY)
        assertEquals(Outcome.ALLOW, create(proposed, reverse, createAll, upward(step("document_parent", "REVERSE"))))
        assertEquals(Outcome.DENY, create(proposed, reverse, createAll, upward(step("document_parent"))))
    }

    private companion object {
        const val RECORD_ID = "00000000-0000-4000-8000-000000000061"
    }
}
