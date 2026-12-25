package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.policy.DecisionFixture.Catalog
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.SetNanos
import io.github.pt9912.openiam.blf.policy.DecisionFixture.State
import io.github.pt9912.openiam.blf.policy.DecisionFixture.TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.model
import io.github.pt9912.openiam.blf.policy.DecisionFixture.policy
import io.github.pt9912.openiam.blf.policy.DecisionFixture.relationResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.DecisionFixture.stand
import io.github.pt9912.openiam.blf.policy.DecisionFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.identity
import io.github.pt9912.openiam.blf.policy.ModelFixture.objectResource
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/**
 * Entscheidung über eine Lesesicht, die Zeilen eines anderen Mandanten oder eine vertragswidrige Antwort liefert
 * (SPEC-300 Nr. 5 und 6, SPEC-441 Nr. 1). Die Zeitquelle steht, soweit ein Fall sie nicht vorstellt.
 */
class ForeignRowsDecisionTest {
    private val readAll = rule("read_all", "object.read")
    private val owners = rule("owners", "object.read") + ("path" to listOf(step("document_owner")))
    private val editors = rule("editors", "object.read") + ("path" to listOf(step("document_editor")))
    private val noEditors = rule("no_editors", "object.read", effect = "PROHIBITION") +
        ("path" to listOf(step("document_editor")))
    private val failed = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)

    private fun decide(
        view: PolicyReadView, vararg rules: Map<String, Any>, request: PolicyRequest = request(),
    ): PolicyDecision = policy(Catalog(mapOf(request.tenantId to stand(model(*rules)))), SetNanos(0))
        .decide(view, request).copy(model = null)

    private fun State.lastEdge(): UUID = edges.last().id

    /**
     * P1, Q4: Die einzige Beziehung des Wegs `document_owner` ist fremd und gibt kein Recht; der Weg über die eigene
     * `document_editor` gibt es. Eine Antwort mit fremder Zeile ergibt einen Logeintrag ohne Angabe zur Zeile.
     *
     * @spec SPEC-300 Nr. 5 fremde Beziehung bei einer Entscheidung
     */
    @Test
    fun `eine fremde Beziehung gibt kein Recht, der eigene Weg daneben schon`() {
        val state = state().link("document_owner", DOCUMENT, IDENTITY)
        val foreign = setOf(state.lastEdge())
        state.link("document_editor", DOCUMENT, IDENTITY)
        assertEquals(PolicyDecision(Outcome.ALLOW), decide(MixedView(state.view()), owners))
        val log = viewLog {
            assertEquals(PolicyDecision(Outcome.DENY), decide(MixedView(state.view(), foreign), owners))
        }
        assertEquals(listOf(FOREIGN_ROW), log)
        viewLog {
            assertEquals(PolicyDecision(Outcome.ALLOW), decide(MixedView(state.view(), foreign), owners, editors))
        }
    }

    /**
     * Mandantentrennung: Dieselbe Datenhaltung liefert beiden Mandanten die Beziehungen beider. Jeder folgt allein
     * seiner.
     *
     * @spec SPEC-300 Nr. 5 je Mandant allein die eigenen Zeilen
     */
    @Test
    fun `zwei Mandanten folgen je allein ihrer Beziehung aus derselben Antwort`() {
        val state = state().put("identity", OTHER_IDENTITY)
            .link("document_editor", DOCUMENT, IDENTITY).link("document_editor", DOCUMENT, OTHER_IDENTITY)
        val tenants = mapOf(state.edges[0].id to TENANT, state.edges[1].id to OTHER_TENANT)
        fun outcome(tenant: TenantId, identity: UUID): Outcome {
            val view = MixedView(state.view(tenant), rows = { page ->
                page.map { it.copy(relation = it.relation.copy(tenantId = tenants.getValue(it.relation.relationId))) }
            })
            val asked = request(subject = DecisionFixture.subject(identity), tenant = tenant)
            return decide(view, editors, request = asked).outcome
        }
        val outcomes = mutableListOf<Outcome>()
        viewLog {
            for (tenant in listOf(TENANT, OTHER_TENANT)) for (identity in listOf(IDENTITY, OTHER_IDENTITY)) {
                outcomes += outcome(tenant, identity)
            }
        }
        assertEquals(listOf(Outcome.ALLOW, Outcome.DENY, Outcome.DENY, Outcome.ALLOW), outcomes)
    }

    /**
     * P2: Das Zwischenobjekt eines Wegs aus zwei eigenen Beziehungen ist vorhanden, fremd oder fehlt. Erlaubnis und
     * Verbot über den Weg treffen jeweils zu, und niemand liest das Zwischenobjekt.
     *
     * @spec SPEC-441 Nr. 1 b) Zwischenobjekt eines Beziehungswegs der Policy
     */
    @Test
    fun `ein fremdes oder fehlendes Zwischenobjekt beendet den Weg nicht`() {
        val path = "path" to listOf(step("document_unit"), step("identity_unit", "REVERSE"))
        val allowed = rule("allowed", "object.read") + path
        val prohibited = rule("prohibited", "object.read", effect = "PROHIBITION") + path
        fun linked() = state().link("document_unit", DOCUMENT, UNIT).link("identity_unit", IDENTITY, UNIT)
        val views = mapOf(
            "vorhanden" to { MixedView(linked().view()) },
            "fremd" to { MixedView(linked().view(), setOf(UNIT)) },
            "fehlt" to { MixedView(linked().apply { objects.remove("org_unit" to UNIT) }.view()) },
        )
        for ((kind, view) in views) {
            val read = view()
            assertEquals(Outcome.ALLOW, decide(read, allowed).outcome, kind)
            assertEquals(Outcome.DENY, decide(read, readAll, prohibited).outcome, kind)
            assertFalse(UNIT in read.asked, kind)
        }
        assertEquals(Outcome.DENY, decide(MixedView(state().view()), allowed).outcome)
        assertEquals(Outcome.ALLOW, decide(MixedView(state().view()), readAll, prohibited).outcome)
    }

    /**
     * P3, Q4: Zur Kennung von Subjekt, Ressource und Ziel liefert die Sicht ein fremdes Objekt; die Entscheidung
     * gleicht der bei einer unbenutzten Kennung.
     *
     * @spec SPEC-300 Nr. 6 fremdes Subjekt, fremde Ressource und fremdes Ziel wie eine unbenutzte Kennung
     */
    @Test
    fun `ein fremdes Objekt gleicht einer unbenutzten Kennung`() {
        val link = rule("link", "relation.create") + ("target" to "ANY")
        val asked = request("relation.create", relationResource())
        assertEquals(Outcome.ALLOW, decide(MixedView(state().view()), link, request = asked).outcome)
        for (read in listOf("identity" to IDENTITY, "document" to DOCUMENT, "org_unit" to UNIT)) {
            val unused = decide(MixedView(state().apply { objects.remove(read) }.view()), link, request = asked)
            assertEquals(PolicyDecision(Outcome.DENY), unused, "$read")
            val log = viewLog {
                val view = MixedView(state().view(), setOf(read.second))
                assertEquals(unused, decide(view, link, request = asked), "$read")
            }
            assertEquals(listOf(FOREIGN_ROW), log, "$read")
        }
    }

    /**
     * P4: Vor der eigenen Beziehung des Verbots stehen fremde: eine volle Seite und mehr, als der Aufwand einer
     * Entscheidung zulässt. Das Verbot trifft zu.
     *
     * @spec SPEC-300 Nr. 5 Seite liest hinter fremden Zeilen weiter
     * @spec SPEC-385 Nr. 6 verworfene Zeilen zählen nicht zum Aufwand
     */
    @Test
    fun `ein Verbot hinter fremden Beziehungen trifft zu`() {
        for (count in listOf(PAGE, MAX_EFFORT + 1)) {
            val state = state()
            repeat(count) { state.link("document_editor", DOCUMENT, IDENTITY) }
            val foreign = state.edges.mapTo(mutableSetOf()) { it.id }
            viewLog {
                val without = MixedView(state.view(), foreign)
                assertEquals(PolicyDecision(Outcome.ALLOW), decide(without, readAll, noEditors), "$count ohne eigene")
                val view = MixedView(state.link("document_editor", DOCUMENT, IDENTITY).view(), foreign)
                assertEquals(PolicyDecision(Outcome.DENY), decide(view, readAll, noEditors), "$count")
            }
        }
    }

    /**
     * P9, Q4: Jede vertragswidrige Antwort auf eine Seite des Wegs ist `POLICY_UNAVAILABLE` mit einem Logeintrag ohne
     * Angabe zur Zeile; unverändert gibt dieselbe Seite das Recht.
     *
     * @spec SPEC-441 Nr. 1 a) vertragswidrige Seite bei einer Entscheidung
     */
    @Test
    fun `eine vertragswidrige Seite ist ein Ausfall der Entscheidung`() {
        val state = state().put("document", OTHER_DOCUMENT).put("identity", OTHER_IDENTITY)
            .link("document_editor", DOCUMENT, OTHER_IDENTITY).link("document_editor", DOCUMENT, IDENTITY)
            .link("document_editor", OTHER_DOCUMENT, IDENTITY)
        fun List<ViewRelation>.last(change: (RelationInstance) -> RelationInstance) =
            dropLast(1) + last().let { it.copy(relation = change(it.relation)) }
        val broken = mapOf<String, (List<ViewRelation>) -> List<ViewRelation>>(
            "doppelte Kennung" to { it.take(1) + it },
            "falsche Ordnung" to { it.reversed() },
            "mehr als limit" to { page ->
                page + List(PAGE) { page.last { row -> row.copy(relationId = UUID(1, it + 1L)) }.last() }
            },
            "andere Art" to { it.last { row -> row.copy(relationTypeId = "document_owner") } },
            "anderer Knoten" to { it.last { row -> row.copy(sourceId = OTHER_DOCUMENT) } },
        )
        val same = viewLog {
            assertEquals(PolicyDecision(Outcome.ALLOW), decide(MixedView(state.view()), editors))
        }
        assertEquals(emptyList<String>(), same)
        for ((kind, rows) in broken) {
            val log = viewLog { assertEquals(failed, decide(MixedView(state.view(), rows = rows), editors), kind) }
            assertEquals(listOf(BROKEN), log, kind)
        }
    }

    /**
     * P9, Q4: Ein Objekt mit anderer Kennung oder anderem Typ als gefragt ist `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-441 Nr. 1 a) anderes Objekt als gefragt bei einer Entscheidung
     */
    @Test
    fun `ein anderes Objekt als gefragt ist ein Ausfall der Entscheidung`() {
        val broken = mapOf<String, (ObjectInstance) -> ObjectInstance>(
            "andere Kennung" to { if (it.id == DOCUMENT) it.copy(id = OTHER_DOCUMENT) else it },
            "anderer Typ" to { if (it.id == DOCUMENT) it.copy(typeId = "org_unit") else it },
        )
        assertEquals(PolicyDecision(Outcome.ALLOW), decide(MixedView(state().view()), readAll))
        for ((kind, found) in broken) {
            val log = viewLog { assertEquals(failed, decide(MixedView(state().view(), found = found), readAll), kind) }
            assertEquals(listOf(BROKEN), log, kind)
        }
    }

    /** Sicht, deren Lesen eines Objekts [cost] Millisekunden dauert und nach Ablauf der Frist scheitert. */
    private class Slow(private val inner: PolicyReadView, private val cost: Long) :
        BudgetedPolicyReadView, PolicyReadView by inner {
        private var now = 0L
        private var deadline: Long? = null

        override fun find(typeId: String, objectId: UUID): ObjectInstance? {
            now += cost
            deadline?.let { if (now > it) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE) }
            return inner.find(typeId, objectId)
        }

        override fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T {
            deadline = now + timeoutMillis
            return try {
                work()
            } finally {
                deadline = null
            }
        }
    }

    /**
     * P8 a): Die Frist der gelieferten Sicht gilt für die Lesungen der Entscheidung.
     *
     * @spec SPEC-385 Nr. 6 Zeitgrenze der Entscheidung
     */
    @Test
    fun `eine Lesung ueber der Frist der Sicht ist ein Ausfall`() {
        assertEquals(PolicyDecision(Outcome.ALLOW), decide(Slow(MixedView(state().view()), 1), readAll))
        assertEquals(failed, decide(Slow(MixedView(state().view()), 1_001), readAll))
    }

    /**
     * P10 a): Eine Sicht mit Zeitgrenze liefert innerhalb der Frist eine fremde Beziehung; sie gibt kein Recht.
     *
     * @spec SPEC-300 Nr. 5 fremde Beziehung einer Sicht mit Zeitgrenze
     */
    @Test
    fun `eine Sicht mit Zeitgrenze gibt ueber eine fremde Beziehung kein Recht`() {
        val state = state().link("document_editor", DOCUMENT, IDENTITY)
        val foreign = setOf(state.lastEdge())
        assertEquals(PolicyDecision(Outcome.ALLOW), decide(Slow(MixedView(state.view()), 0), editors))
        val dropped = viewLog {
            val view = Slow(MixedView(state.view(), foreign), 0)
            assertEquals(PolicyDecision(Outcome.DENY), decide(view, editors))
        }
        assertEquals(listOf(FOREIGN_ROW), dropped)
    }

    /**
     * P10 b): Eine Sicht mit Zeitgrenze liefert innerhalb der Frist eine Seite mit doppelter Kennung; die Entscheidung
     * fällt aus.
     *
     * @spec SPEC-441 Nr. 1 a) vertragswidrige Seite einer Sicht mit Zeitgrenze
     */
    @Test
    fun `eine vertragswidrige Seite einer Sicht mit Zeitgrenze laesst die Entscheidung ausfallen`() {
        val state = state().link("document_editor", DOCUMENT, IDENTITY)
        val broken = viewLog {
            assertEquals(failed, decide(Slow(MixedView(state.view(), rows = { it + it }), 0), editors))
        }
        assertEquals(listOf(BROKEN), broken)
    }

    /**
     * P8 b): Im Prüffall sind zwei Pseudonyme genau bei gleicher Textform gleich.
     *
     * @spec SPEC-385 Nr. 4 a) Gleichheit im Prüffall
     */
    @Test
    fun `ein Prueffall vergleicht Pseudonyme nach ihrer Textform`() {
        fun compared(name: String, other: String, expected: String): Map<String, Any> {
            val rule = rule("compared", "object.read", resource = typed("identity")) +
                ("condition" to op(name, attr("resource", "alias"), attr("subject", "alias")))
            val identities = listOf(
                identity(attributes = mapOf("alias" to "a")),
                identity(OTHER_IDENTITY, attributes = mapOf("alias" to other)),
            )
            val asked = ModelFixture.request(resource = objectResource("identity", OTHER_IDENTITY))
            val case = case(expected = expected, state = ModelFixture.state(identities), request = asked)
            return ModelFixture.model(listOf(rule), cases = listOf(case))
        }
        ModelFixture.check(compared("eq", "a", "ALLOW")).accepted()
        ModelFixture.check(compared("eq", "b", "DENY")).accepted()
        ModelFixture.check(compared("ne", "a", "DENY")).accepted()
        ModelFixture.check(compared("ne", "b", "ALLOW")).accepted()
    }

    private companion object {
        /** Seitengröße eines Beziehungswegs. */
        const val PAGE = 64

        /** `POLICY_MAX_EFFORT` (SPEC-391). */
        const val MAX_EFFORT = 10_000
        val OTHER_DOCUMENT: UUID = UUID.fromString("00000000-0000-4000-8000-000000000012")
    }
}
