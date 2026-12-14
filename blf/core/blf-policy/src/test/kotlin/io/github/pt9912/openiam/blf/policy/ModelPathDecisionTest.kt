package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.Recording
import io.github.pt9912.openiam.blf.policy.DecisionFixture.call
import io.github.pt9912.openiam.blf.policy.DecisionFixture.decide
import io.github.pt9912.openiam.blf.policy.DecisionFixture.model
import io.github.pt9912.openiam.blf.policy.DecisionFixture.outcome
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.DecisionFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import java.math.BigDecimal
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Beziehungswege, Aufwand, Wertgrößen und ruhende Beziehungen einer Entscheidung über `PolicyPort.decide` nach
 * SPEC-385 Nr. 5, Nr. 6, Nr. 8 c) und Nr. 9 mit `POLICY_MAX_DEPTH` (SPEC-390), `POLICY_MAX_EFFORT` (SPEC-391) und
 * `ENGINE_MAX_VALUE_BYTES` (SPEC-208, Größe nach SPEC-043 b)); [LH-FA-50] g).
 *
 * Grenze: Die Wahl der Seite belegt die Reihenfolge, in der die Sicht Beziehungen liefert, nicht der Aufwand. Die
 * Fälle zum Aufwand zählen je Ausdrucksknoten einen Schritt und bei `containsItem` einen je Element (SPEC-172).
 */
class ModelPathDecisionTest {
    private val viaUnit = listOf(step("document_unit"), step("identity_unit", "REVERSE"))
    private val viaLinks = { repeat: String ->
        listOf(step("document_unit"), step("org_unit_link", "FORWARD", repeat), step("identity_unit", "REVERSE"))
    }
    private val readAll = rule("read_all", "object.read")
    private val limit = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_LIMIT_EXCEEDED)

    private fun unit(index: Int) = UUID(0x100, index.toLong())

    private fun byPath(path: List<Map<String, Any>>, effect: String = "ALLOWANCE", action: String = "object.read") =
        rule(if (effect == "ALLOWANCE") "allow_path" else "deny_path", action, effect = effect) + ("path" to path)

    /** Erlaubnis mit `containsItem` über `call.permissions` mit [size] Einträgen: 3 Knoten und [size] Elemente. */
    private fun listing(id: String = "allow_listed") =
        rule(id, "object.read") + ("condition" to op("containsItem", attr("call", "permissions"), text("p0")))

    private fun permissions(size: Int) = call(*Array(size) { "p$it" })

    /** Kette `org_unit_link` von `unit(1)` bis `unit(n)`. */
    private fun DecisionFixture.State.chain(n: Int) = apply {
        for (index in 1 until n) link("org_unit_link", unit(index), unit(index + 1))
    }

    /**
     * SPEC-385 Nr. 5: Bei Gleichstand erweitert die Auswertung zuerst die Seite des Objekts, sonst die Seite, deren
     * nächster Schritt weniger Beziehungen zu prüfen hat.
     *
     * @spec SPEC-385 Nr. 5
     */
    @Test
    fun `Gleichstand erweitert die Seite des Objekts und sonst die mit weniger Beziehungen`() {
        val tie = Recording(state().link("document_unit", DOCUMENT, unit(1)).link("identity_unit", IDENTITY, unit(1))
            .view())
        assertEquals(Outcome.ALLOW, decide(model(byPath(viaUnit)), view = tie).outcome)
        assertEquals(DOCUMENT to RelationEnd.SOURCE, tie.expanded.first())
        val wide = Recording(state().link("document_unit", DOCUMENT, unit(1)).link("document_unit", DOCUMENT, unit(2))
            .link("identity_unit", IDENTITY, unit(1)).view())
        assertEquals(Outcome.ALLOW, decide(model(byPath(viaUnit)), view = wide).outcome)
        assertEquals(IDENTITY to RelationEnd.SOURCE, wide.expanded.first())
    }

    /**
     * SPEC-385 Nr. 6, SPEC-382 Nr. 1 b): Eine unbrauchbare Zahl der Datenhaltung ist `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-382 Nr. 1 b)
     */
    @Test
    fun `negative Zahl der Datenhaltung ist POLICY_UNAVAILABLE`() {
        val view = Recording(state().link("identity_unit", IDENTITY, unit(1)).view(), mapOf(DOCUMENT to -1L))
        val decision = decide(model(byPath(viaUnit)), view = view)
        assertEquals(PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE), decision.copy(model = null))
    }

    /**
     * SPEC-385 Nr. 5 und Nr. 8 c): Die Zahl der Beziehungen mehrerer Anfangsknoten summiert sich ohne Überlauf; die
     * Seite mit der kleineren Summe wird zuerst erweitert.
     *
     * @spec SPEC-385 Nr. 5
     */
    @Test
    fun `Summe der Beziehungen laeuft nicht ueber`() {
        val starts = listOf(ProposedRelation("document_unit", unit(1)), ProposedRelation("document_unit", unit(2)))
        val resource = Resource(ResourceKind.NEW, "document", proposed = emptyMap(), proposedRelations = starts)
        val view = Recording(
            state().link("identity_unit", IDENTITY, unit(1)).view(),
            mapOf(unit(1) to Long.MAX_VALUE, unit(2) to Long.MAX_VALUE),
        )
        val rules = model(rule("create_all", "object.create"), byPath(viaUnit, "PROHIBITION", "object.create"))
        assertEquals(Outcome.DENY, decide(rules, request("object.create", resource), view).outcome)
        assertEquals(IDENTITY to RelationEnd.SOURCE, view.expanded.first())
    }

    /**
     * SPEC-385 Nr. 5, SPEC-390: Die Summe der Tiefen beider Seiten darf 16 erreichen; eine Beziehung zu einem
     * unbesuchten Paar darüber ist `POLICY_LIMIT_EXCEEDED`. Hier wächst zuletzt die Seite der Identität und trägt die
     * Tiefe der Seite des Objekts mit.
     *
     * @spec SPEC-385 Nr. 5
     * @spec SPEC-390 POLICY_MAX_DEPTH
     * @spec LH-FA-50 g) Tiefengrenze im Wegvergleich
     */
    @Test
    fun `Tiefe zaehlt beide Seiten wenn die Seite der Identitaet zuletzt waechst`() {
        fun graph(n: Int) = state().link("document_unit", DOCUMENT, unit(1))
            .also { s -> (1..3).forEach { s.link("org_unit_link", unit(1), UUID(0x300, it.toLong())) } }
            .chain(n).link("identity_unit", IDENTITY, unit(n)).link("identity_unit", IDENTITY, UUID(0x400, 1))
        val rules = model(byPath(viaLinks("ONE_OR_MORE")))
        assertEquals(Outcome.ALLOW, outcome(rules, state = graph(15)))
        assertEquals(limit, decide(rules, view = graph(16).view()).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 5, SPEC-390: wie oben, hier wächst zuletzt die Seite des Objekts und trägt die Tiefe der Seite
     * der Identität mit.
     *
     * @spec SPEC-385 Nr. 5
     * @spec SPEC-390 POLICY_MAX_DEPTH
     */
    @Test
    fun `Tiefe zaehlt beide Seiten wenn die Seite des Objekts zuletzt waechst`() {
        fun graph(n: Int) = state().link("document_unit", DOCUMENT, unit(1))
            .link("document_unit", DOCUMENT, UUID(0x300, 1)).link("document_unit", DOCUMENT, UUID(0x300, 2))
            .also { s -> (1..5).forEach { s.link("document_unit", UUID(0x500, it.toLong()), unit(2)) } }
            .chain(n).link("identity_unit", IDENTITY, unit(n))
        val rules = model(byPath(viaLinks("ONE_OR_MORE")))
        assertEquals(Outcome.ALLOW, outcome(rules, state = graph(15)))
        assertEquals(limit, decide(rules, view = graph(16).view()).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 5, SPEC-390: Die Tiefe eines Paars zählt auf dem kürzesten Weg, auch wenn ein längerer Zweig über
     * Knoten mit kleineren Kennungen dasselbe Paar erreicht. Über den kurzen Weg reicht die Kette genau bis zur Summe
     * 16, eine Beziehung mehr ist `POLICY_LIMIT_EXCEEDED`.
     *
     * @spec SPEC-385 Nr. 5
     * @spec SPEC-390 POLICY_MAX_DEPTH
     */
    @Test
    fun `Tiefe zaehlt auf dem kuerzesten Weg`() {
        val short = UUID(0x900, 1)
        val joint = UUID(0x20, 1)
        val detour = List(3) { UUID(0x10, it + 1L) }
        fun graph(length: Int) = state().link("document_unit", DOCUMENT, unit(1))
            .link("org_unit_link", unit(1), short).link("org_unit_link", short, joint)
            .link("org_unit_link", unit(1), detour[0]).link("org_unit_link", detour[0], detour[1])
            .link("org_unit_link", detour[1], detour[2]).link("org_unit_link", detour[2], joint)
            .link("org_unit_link", joint, unit(2))
            .also { s -> (2 until length + 1).forEach { s.link("org_unit_link", unit(it), unit(it + 1)) } }
            .link("identity_unit", IDENTITY, unit(length + 1)).link("identity_unit", IDENTITY, UUID(0x400, 1))
        val rules = model(byPath(viaLinks("ONE_OR_MORE")))
        assertEquals(Outcome.ALLOW, outcome(rules, state = graph(12)))
        assertEquals(limit, decide(rules, view = graph(13).view()).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 5 und Nr. 8 c): Bei `NEW` zählt die vorgeschlagene Beziehung zur Tiefe der Seite des Objekts.
     *
     * @spec SPEC-385 Nr. 5 und 8 c)
     */
    @Test
    fun `vorgeschlagene Beziehung zaehlt zur Tiefe`() {
        fun graph(n: Int) = state().chain(n).link("identity_unit", IDENTITY, unit(n))
        val resource = Resource(
            ResourceKind.NEW, "document", proposed = emptyMap(),
            proposedRelations = listOf(ProposedRelation("document_unit", unit(1))),
        )
        val rules = model(
            rule("create_all", "object.create"), byPath(viaLinks("ONE_OR_MORE"), "PROHIBITION", "object.create"),
        )
        val create = request("object.create", resource)
        assertEquals(Outcome.DENY, decide(rules, create, graph(15).view()).outcome)
        assertEquals(limit, decide(rules, create, graph(16).view()).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 5: Ein schon erreichtes Paar löst die Grenze nicht aus, und ein Zyklus endet, ohne allein zu
     * erlauben oder zu verbieten.
     *
     * @spec SPEC-385 Nr. 5
     * @spec LH-FA-50 g) Zyklen in Beziehungen
     */
    @Test
    fun `Zyklus endet und ein erreichtes Paar loest die Grenze nicht aus`() {
        val cycle = { target: UUID ->
            state().link("document_unit", DOCUMENT, unit(1)).chain(16).link("org_unit_link", unit(16), unit(2))
                .link("identity_unit", IDENTITY, target)
        }
        val rules = model(byPath(viaLinks("ONE_OR_MORE")))
        assertEquals(Outcome.ALLOW, outcome(rules, state = cycle(unit(2))))
        assertEquals(Outcome.DENY, outcome(rules, state = cycle(UUID(0x700, 1))))
    }

    /**
     * SPEC-384 Nr. 1 (`repeat` eines `PathStep`), SPEC-385 Nr. 5 (wiederholter Schritt als Breitensuche):
     * `ZERO_OR_MORE` lässt den Schritt aus, `ONE_OR_MORE` verlangt ihn mindestens einmal, `ONCE` folgt ihm genau
     * einmal.
     *
     * @spec SPEC-384 Nr. 1 Wiederholungsmaß
     * @spec SPEC-385 Nr. 5
     */
    @Test
    fun `Wiederholung folgt ihrem Mass`() {
        val direct = state().link("document_unit", DOCUMENT, unit(1)).link("identity_unit", IDENTITY, unit(1))
        assertEquals(Outcome.ALLOW, outcome(model(byPath(viaLinks("ZERO_OR_MORE"))), state = direct))
        assertEquals(Outcome.DENY, outcome(model(byPath(viaLinks("ONE_OR_MORE"))), state = direct))
        val far = {
            state().link("document_unit", DOCUMENT, unit(1)).chain(3).link("identity_unit", IDENTITY, unit(3))
        }
        assertEquals(Outcome.DENY, outcome(model(byPath(viaLinks("ONCE"))), state = far()))
        assertEquals(Outcome.ALLOW, outcome(model(byPath(viaLinks("ONE_OR_MORE"))), state = far()))
    }

    /**
     * SPEC-385 Nr. 5: Ein Schritt wird ganz verfolgt, auch über mehr Beziehungen, als eine Seite der Sicht liefert.
     *
     * @spec SPEC-385 Nr. 5
     */
    @Test
    fun `Schritt folgt jeder Beziehung eines Knotens`() {
        val wide = state()
        (1..70).forEach { wide.link("document_unit", DOCUMENT, unit(it)) }
        (1..79).forEach { wide.link("identity_unit", IDENTITY, UUID(0x600, it.toLong())) }
        wide.link("identity_unit", IDENTITY, unit(70))
        assertEquals(Outcome.ALLOW, outcome(model(byPath(viaUnit)), state = wide))
    }

    /**
     * SPEC-385 Nr. 6, SPEC-391: 10000 Schritte sind erlaubt, der nächste ist `POLICY_LIMIT_EXCEEDED`.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-172 Aufwand je Knoten und Sammlungselement
     * @spec SPEC-391 POLICY_MAX_EFFORT
     * @spec LH-FA-50 g) Aufwandgrenze
     */
    @Test
    fun `Aufwand bis 10000 erlaubt und darueber Grenze`() {
        val rules = model(listing())
        assertEquals(Outcome.ALLOW, decide(rules, request(call = permissions(9997))).outcome)
        assertEquals(limit, decide(rules, request(call = permissions(9998))).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 6: Der Aufwand zählt je Entscheidung für jede Regel, die ihn braucht.
     *
     * @spec SPEC-385 Nr. 6
     */
    @Test
    fun `Aufwand zaehlt ueber alle Regeln der Entscheidung`() {
        val rules = model(listing("allow_first"), listing("allow_second"))
        assertEquals(Outcome.ALLOW, decide(rules, request(call = permissions(4997))).outcome)
        assertEquals(limit, decide(rules, request(call = permissions(4998))).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 6: Jede geprüfte Beziehung eines Wegs zählt zum Aufwand.
     *
     * @spec SPEC-385 Nr. 6
     */
    @Test
    fun `gepruefte Beziehungen zaehlen zum Aufwand`() {
        val linked = state().link("document_unit", DOCUMENT, unit(1)).link("identity_unit", IDENTITY, unit(1))
        val rules = model(byPath(viaUnit) + ("condition" to op("containsItem", attr("call", "permissions"),
            text("p0"))))
        assertEquals(Outcome.ALLOW, decide(rules, request(call = permissions(9995)), linked.view()).outcome)
        assertEquals(limit, decide(rules, request(call = permissions(9996)), linked.view()).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 5 und Nr. 6: Je Seite wird ein Paar aus Knoten und Schritt höchstens einmal erweitert; ein über
     * zwei Wege erreichter Knoten zählt seine Beziehungen einmal (hier 7 geprüfte Beziehungen).
     *
     * @spec SPEC-385 Nr. 5 und 6
     */
    @Test
    fun `ein Paar wird je Seite hoechstens einmal erweitert`() {
        val diamond = state().link("document_unit", DOCUMENT, unit(1))
            .link("org_unit_link", unit(1), unit(2)).link("org_unit_link", unit(1), unit(3))
            .link("org_unit_link", unit(2), unit(4)).link("org_unit_link", unit(3), unit(4))
            .link("org_unit_link", unit(4), unit(5))
            .link("identity_unit", IDENTITY, unit(4)).link("identity_unit", IDENTITY, UUID(0x900, 1))
            .link("identity_unit", IDENTITY, UUID(0x900, 2))
        val rules = model(byPath(viaLinks("ONE_OR_MORE")) + ("condition" to op("containsItem",
            attr("call", "permissions"), text("p0"))))
        assertEquals(Outcome.ALLOW, decide(rules, request(call = permissions(9990)), diamond.view()).outcome)
        assertEquals(limit, decide(rules, request(call = permissions(9991)), diamond.view()).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 6 und Nr. 8 c): Jede geprüfte vorgeschlagene Beziehung zählt zum Aufwand.
     *
     * @spec SPEC-385 Nr. 6 und 8 c) Aufwand der geprüften vorgeschlagenen Beziehung
     */
    @Test
    fun `vorgeschlagene Beziehungen zaehlen zum Aufwand`() {
        val resource = Resource(
            ResourceKind.NEW, "document", proposed = emptyMap(),
            proposedRelations = listOf(ProposedRelation("document_unit", unit(1))),
        )
        val listed = rule("create_listed", "object.create") +
            ("condition" to op("containsItem", attr("call", "permissions"), text("p0")))
        val rules = model(listed, byPath(viaUnit, "PROHIBITION", "object.create"))
        val linked = state().link("identity_unit", IDENTITY, unit(2)).view()
        val create = { size: Int -> request("object.create", resource, call = permissions(size)) }
        assertEquals(Outcome.ALLOW, decide(rules, create(9996), linked).outcome)
        assertEquals(limit, decide(rules, create(9997), linked).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 2 und Nr. 6: Eine Regel über der Grenze ergibt `FAILED` auch neben einer zutreffenden Erlaubnis.
     *
     * @spec SPEC-385 Nr. 2 und 6
     * @spec LH-FA-50 g) Grenze trotz Erlaubnis
     */
    @Test
    fun `Grenze einer Regel schlaegt eine Erlaubnis`() {
        assertEquals(limit, decide(model(readAll, listing()), request(call = permissions(9998))).copy(model = null))
    }

    private fun sized(condition: Map<String, Any>, vararg values: Pair<String, ObjectValue>) =
        decide(model(rule("allow_sized", "object.read") + ("condition" to condition)),
            view = state().put("document", DOCUMENT, *values).view())

    /**
     * SPEC-385 Nr. 6, SPEC-208, SPEC-043 b), SPEC-460 Nr. 4: Ein Wert von genau 1048576 Bytes ist erlaubt, ein Byte
     * darüber `POLICY_LIMIT_EXCEEDED`; Text zählt in UTF-8-Bytes, eine Zahl 8 Bytes, eine Liste die Summe ihrer
     * Elemente.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-208 ENGINE_MAX_VALUE_BYTES
     * @spec SPEC-043 b) Wertgröße
     * @spec SPEC-460 Nr. 4 Größe nach Werttyp
     * @spec LH-FA-50 g) Grenze der Wertgröße
     */
    @Test
    fun `Wertgroesse bis 1 MiB erlaubt und darueber Grenze`() {
        val name = op("exists", attr("resource", "name"))
        assertEquals(Outcome.ALLOW, sized(name, "name" to TypedValue.Text("ä".repeat(524_288))).outcome)
        assertEquals(limit, sized(name, "name" to TypedValue.Text("ä".repeat(524_288) + "a")).copy(model = null))
        val codes = op("exists", attr("resource", "codes"))
        val integers = { n: Int -> "codes" to ObjectValue.IntegerList(List(n) { 1L }) }
        assertEquals(Outcome.ALLOW, sized(codes, integers(131_072)).outcome)
        assertEquals(limit, sized(codes, integers(131_073)).copy(model = null))
        val rates = op("exists", attr("resource", "rates"))
        val decimals = { n: Int -> "rates" to ObjectValue.DecimalList(List(n) { BigDecimal.ONE }) }
        assertEquals(Outcome.ALLOW, sized(rates, decimals(131_072)).outcome)
        assertEquals(limit, sized(rates, decimals(131_073)).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 6, SPEC-043 b): Eine Liste von Texten misst die Summe ihrer UTF-8-Bytes.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-043 b) Wertgröße
     */
    @Test
    fun `Liste von Texten misst die Summe ihrer Bytes`() {
        val texts = Array(16) { "ä".repeat(32_767) + "%02x".format(it) }
        val rules =
            model(rule("allow_listed", "object.read") + ("condition" to op("exists", attr("call", "permissions"))))
        assertEquals(Outcome.ALLOW, decide(rules, request(call = call(*texts))).outcome)
        assertEquals(limit, decide(rules, request(call = call(*texts, "x"))).copy(model = null))
    }

    /**
     * SPEC-385 Nr. 9: Erreicht die Auswertung eine ruhende Beziehung, verweigert ein Verbot, das allein mit ihr
     * zutrifft; beim Lesen eines nicht geschützten Attributs ist das `HIDE` (Nr. 7 b)).
     *
     * @spec SPEC-385 Nr. 7 b) und Nr. 9
     */
    @Test
    fun `ruhende Beziehung im Verbot verweigert`() {
        val dormant = state().link("document_unit", DOCUMENT, unit(1)).link("identity_unit", IDENTITY, unit(1), true)
        assertEquals(Outcome.DENY, outcome(model(readAll, byPath(viaUnit, "PROHIBITION")), state = dormant))
        val hide = rule("hide_rank", "attribute.read", effect = "PROHIBITION") +
            mapOf("attributes" to listOf("rank"), "path" to viaUnit)
        val read = request(
            "attribute.read", Resource(ResourceKind.OBJECT, "document", DOCUMENT, attributeId = "rank"),
        )
        assertEquals(Outcome.HIDE, outcome(model(hide), read, dormant))
    }

    /**
     * SPEC-385 Nr. 9: `ALLOW` gilt nur, wenn die Entscheidung mit und ohne die ruhenden Beziehungen erlaubt.
     *
     * @spec SPEC-385 Nr. 9
     */
    @Test
    fun `ruhende Beziehung allein erlaubt nicht`() {
        val active = state().link("document_unit", DOCUMENT, unit(1)).link("identity_unit", IDENTITY, unit(1))
        val dormant = state().link("document_unit", DOCUMENT, unit(1)).link("identity_unit", IDENTITY, unit(1), true)
        assertEquals(Outcome.ALLOW, outcome(model(byPath(viaUnit)), state = active))
        assertEquals(Outcome.DENY, outcome(model(byPath(viaUnit)), state = dormant))
    }

    /**
     * SPEC-385 Nr. 9 und Nr. 6: Eine erreichte ruhende Beziehung, die kein Ergebnis ändert, lässt `ALLOW` stehen; die
     * Grenze des Aufwands gilt je Durchlauf.
     *
     * @spec SPEC-385 Nr. 6 und 9 Ergebnis und Aufwandgrenze je Durchlauf
     */
    @Test
    fun `ruhende Beziehung ohne Wirkung laesst ALLOW und Grenzen gelten je Durchlauf`() {
        val graph = state().link("document_unit", DOCUMENT, unit(1)).link("document_unit", DOCUMENT, unit(2), true)
            .link("identity_unit", IDENTITY, unit(1)).link("identity_unit", IDENTITY, unit(3))
            .link("identity_unit", IDENTITY, unit(4))
        assertEquals(Outcome.ALLOW, decide(model(byPath(viaUnit)), view = graph.view()).outcome)
        val rules = model(byPath(viaUnit), listing())
        val recording = Recording(graph.view())
        assertEquals(Outcome.ALLOW, decide(rules, request(call = permissions(9994)), recording).outcome)
        assertEquals(DOCUMENT to RelationEnd.SOURCE, recording.expanded.first())
        assertEquals(limit, decide(rules, request(call = permissions(9995)), graph.view()).copy(model = null))
    }
}
