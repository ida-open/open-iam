package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.policy.DecisionFixture.decide
import io.github.pt9912.openiam.blf.policy.DecisionFixture.objectResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Entscheidung über `eq` und `ne` zweier pseudonymisierter Werte desselben Attributs (SPEC-385 Nr. 4 a)) in einer Sicht
 * außerhalb eines Prüffalls, deren `equalityForms` die Formen je Objekt nennt (SPEC-388 Nr. 7 b)). Jeder Fall stellt
 * die Gleichheit über vier Regeln fest: Erlaubnis mit `eq`, Erlaubnis mit `ne`, Verbot mit `eq` und Verbot mit `ne`
 * neben einer Erlaubnis ohne Bedingung. Wahr, falsch und unbekannt ergeben je eine andere Folge der vier Ausgänge;
 * keiner ist `FAILED`, und keine Form steht in der Entscheidung.
 */
class PseudonymEqualityDecisionTest {
    private val resourceAlias = attr("resource", "alias")
    private val subjectAlias = attr("subject", "alias")

    private fun d1(key: String, tag: String) = PseudonymizedValue("D1.$key.$tag")

    private fun form(key: String, tag: String) = EqualityForm(key, "D1.$key.$tag")

    private fun allow(condition: Map<String, Any>) =
        rule("allow_alias", "object.read", resource = typed("identity")) + ("condition" to condition)

    private fun prohibit(condition: Map<String, Any>) =
        rule("deny_alias", "object.read", resource = typed("identity"), effect = "PROHIBITION") +
            ("condition" to condition)

    private val readAll = rule("read_all", "object.read", resource = typed("identity"))

    /** Werte und Formen des Falls: `alias` der Ressource [OTHER_IDENTITY] und des Aufrufers [IDENTITY]. */
    private class Stand(
        val resource: ObjectValue?,
        val subject: ObjectValue?,
        val resourceForms: List<EqualityForm> = emptyList(),
        val subjectForms: List<EqualityForm> = emptyList(),
    )

    private fun view(stand: Stand): DecisionFixture.WithForms {
        val state = DecisionFixture.state()
            .put("identity", IDENTITY, *listOfNotNull(stand.subject?.let { "alias" to it }).toTypedArray())
            .put("identity", OTHER_IDENTITY, *listOfNotNull(stand.resource?.let { "alias" to it }).toTypedArray())
        return DecisionFixture.WithForms(
            state.view(),
            mapOf(
                Triple("identity", IDENTITY, "alias") to stand.subjectForms,
                Triple("identity", OTHER_IDENTITY, "alias") to stand.resourceForms,
            ),
        )
    }

    private fun decided(stand: Stand, vararg rules: Map<String, Any>): PolicyDecision {
        val decision = decide(
            DecisionFixture.model(*rules), request(resource = objectResource("identity", OTHER_IDENTITY)), view(stand),
        ).copy(model = null)
        assertTrue(listOf("D1.", "T1.").none { it in decision.toString() }, "$decision")
        return decision
    }

    /** Die vier Ausgänge, wie sie [equal] (wahr, falsch, unbekannt `null`) verlangt. */
    private fun assertCompares(equal: Boolean?, stand: Stand) {
        val eq = op("eq", resourceAlias, subjectAlias)
        val ne = op("ne", resourceAlias, subjectAlias)
        val expected = listOf(
            if (equal == true) Outcome.ALLOW else Outcome.DENY,
            if (equal == false) Outcome.ALLOW else Outcome.DENY,
            if (equal == false) Outcome.ALLOW else Outcome.DENY,
            if (equal == true) Outcome.ALLOW else Outcome.DENY,
        )
        val actual = listOf(
            decided(stand, allow(eq)), decided(stand, allow(ne)),
            decided(stand, readAll, prohibit(eq)), decided(stand, readAll, prohibit(ne)),
        ).map { it.outcome }
        assertEquals(expected, actual)
    }

    /**
     * P1: gleiche Form im Objektzustand; Formen im Objektzustand unter verschiedenen Schlüsseln mit gemeinsamer
     * Gleichheitsform unter dem früheren Schlüssel. Beide sind gleich.
     *
     * @spec SPEC-385 Nr. 4 a) zwei Formen `D1` gleich bei derselben Gleichheitsform unter einem Schlüssel
     * @spec SPEC-388 Nr. 7 b) `equalityForms`
     */
    @Test
    fun `P1 gemeinsame Gleichheitsform ist gleich`() {
        assertCompares(true, Stand(d1("k1", "a"), d1("k1", "a"), listOf(form("k1", "a")), listOf(form("k1", "a"))))
        assertCompares(
            true,
            Stand(d1("k1", "a"), d1("k2", "b"), listOf(form("k1", "a")), listOf(form("k1", "a"), form("k2", "b"))),
        )
    }

    /**
     * P2: Unter einem gemeinsamen Schlüssel verschiedene Gleichheitsformen sind ungleich, auch wenn beide weitere
     * Schlüssel tragen, die der andere nicht hat.
     *
     * @spec SPEC-385 Nr. 4 a) ungleich bei verschiedenen Formen unter einem gemeinsamen Schlüssel
     */
    @Test
    fun `P2 verschiedene Gleichheitsform unter gemeinsamem Schluessel ist ungleich`() {
        assertCompares(false, Stand(d1("k1", "a"), d1("k1", "c"), listOf(form("k1", "a")), listOf(form("k1", "c"))))
        assertCompares(
            false,
            Stand(
                d1("k1", "a"), d1("k1", "c"), listOf(form("k1", "a"), form("k3", "d")),
                listOf(form("k1", "c"), form("k2", "b")),
            ),
        )
    }

    /**
     * P3: ohne gemeinsamen Schlüssel, `D1` neben `T1`, ein Klartext aus dem Bestand und ein `D1` ohne Formen der Sicht:
     * unbekannt, kein Auswertungsfehler.
     *
     * @spec SPEC-385 Nr. 4 a) unbekannt ohne gemeinsamen Schlüssel, bei `D1` neben `T1` und bei einem Wert ohne Form
     */
    @Test
    fun `P3 ohne gemeinsamen Schluessel und ohne Form ist unbekannt`() {
        assertCompares(null, Stand(d1("k1", "a"), d1("k2", "a"), listOf(form("k1", "a")), listOf(form("k2", "a"))))
        assertCompares(null, Stand(PseudonymizedValue("T1.tok"), d1("k1", "a"), subjectForms = listOf(form("k1", "a"))))
        assertCompares(null, Stand(TypedValue.Text("klartext"), d1("k1", "a"), subjectForms = listOf(form("k1", "a"))))
        assertCompares(null, Stand(d1("k1", "a"), d1("k1", "a")))
    }

    /**
     * P4: Zwei Formen `T1` sind genau bei gleicher Form gleich; die Gleichheitsformen der Sicht liest der Vergleich
     * nicht.
     *
     * @spec SPEC-385 Nr. 4 a) zwei Formen `T1` genau bei gleicher Form gleich
     * @spec SPEC-237 Nr. 4
     */
    @Test
    fun `P4 rueckfuehrbare Formen vergleichen die Form`() {
        assertCompares(true, Stand(PseudonymizedValue("T1.tok"), PseudonymizedValue("T1.tok")))
        assertCompares(false, Stand(PseudonymizedValue("T1.tok"), PseudonymizedValue("T1.other")))
        val view = view(Stand(PseudonymizedValue("T1.tok"), PseudonymizedValue("T1.tok")))
        decide(
            DecisionFixture.model(allow(op("eq", resourceAlias, subjectAlias))),
            request(resource = objectResource("identity", OTHER_IDENTITY)), view,
        )
        assertEquals(emptyList<Any>(), view.asked)
    }

    /**
     * P5: Fehlt einer der beiden Werte, ist der Vergleich unbekannt.
     *
     * @spec SPEC-385 Nr. 4 fehlender Wert außerhalb von `exists`, `isNull` und `coalesce`
     */
    @Test
    fun `P5 fehlender Wert ist unbekannt`() {
        assertCompares(null, Stand(null, d1("k1", "a"), subjectForms = listOf(form("k1", "a"))))
        assertCompares(null, Stand(d1("k1", "a"), null, resourceForms = listOf(form("k1", "a"))))
    }

    /**
     * P6 und `SEC-530` (a): Ein vorgeschlagener Wert bei `NEW` hat keine Gleichheitsformen; `eq` und `ne` mit dem
     * gespeicherten Wert des Aufrufers sind unbekannt, auch bei gleicher Form, und keine Anfrage an die Sicht trägt
     * ihn. Erlaubnis `DENY`, Verbot trifft zu; keine Form in der Entscheidung.
     *
     * @spec SPEC-385 Nr. 4 a) vorgeschlagener Wert unbekannt
     * @spec SPEC-385 Nr. 8 c)
     * @spec SEC-530 (a)
     */
    @Test
    fun `P6 vorgeschlagener Wert ist unbekannt`() {
        val value = d1("k1", "a")
        val state = DecisionFixture.state().put("identity", IDENTITY, "alias" to value)
        val forms = mapOf(Triple("identity", IDENTITY, "alias") to listOf(form("k1", "a")))
        val view = DecisionFixture.WithForms(state.view(), forms)
        val proposal = Resource(ResourceKind.NEW, "identity", proposed = mapOf("alias" to value))
        val create = { rules: List<Map<String, Any>> ->
            decide(DecisionFixture.model(*rules.toTypedArray()), request("object.create", proposal), view)
                .copy(model = null).also { assertTrue("D1." !in it.toString(), "$it") }.outcome
        }
        fun creating(rule: Map<String, Any>) = rule + ("actions" to listOf("object.create"))
        val all = creating(readAll)
        for (name in listOf("eq", "ne")) {
            val condition = op(name, resourceAlias, subjectAlias)
            assertEquals(Outcome.DENY, create(listOf(creating(allow(condition)))), name)
            assertEquals(Outcome.DENY, create(listOf(all, creating(prohibit(condition)))), name)
        }
        assertEquals(Outcome.ALLOW, create(listOf(all)))
        assertEquals(emptyList<Any>(), view.asked)
    }

    /**
     * P6: `resource.*` gegen `target.*` desselben Attributs am selben Typ entscheidet wie P1 und P2 über die Formen
     * beider Objekte.
     *
     * @spec SPEC-186 Nr. 5
     * @spec SPEC-385 Nr. 4 a)
     */
    @Test
    fun `P6 Ressource gegen Ziel desselben Attributs`() {
        val parent = UUID.fromString("00000000-0000-4000-8000-000000000012")
        val secret = { source: String -> attr(source, "secret") }
        val link = rule("link", "relation.create") + (
            "target" to mapOf("typeId" to "document", "condition" to op("eq", secret("resource"), secret("target")))
            )
        fun outcome(targetForm: EqualityForm): Outcome {
            val state = DecisionFixture.state()
                .put("document", DOCUMENT, "secret" to d1("k1", "a"))
                .put("document", parent, "secret" to PseudonymizedValue(targetForm.form))
            val view = DecisionFixture.WithForms(
                state.view(),
                mapOf(
                    Triple("document", DOCUMENT, "secret") to listOf(form("k1", "a")),
                    Triple("document", parent, "secret") to listOf(targetForm),
                ),
            )
            val create = request("relation.create", DecisionFixture.relationResource("document_parent", parent))
            return decide(DecisionFixture.model(link), create, view).outcome
        }
        assertEquals(Outcome.ALLOW, outcome(form("k1", "a")))
        assertEquals(Outcome.DENY, outcome(form("k1", "c")))
    }

    /**
     * P6: Dieselbe `attributeId` an zwei verschiedenen Typen ist kein Vergleich desselben Attributs; beide Argumente
     * sind ein Verstoß `RULE_PACKAGE_REJECTED` an ihrem Knoten.
     *
     * @spec SPEC-186 Nr. 5
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `P6 gleiches Attribut an verschiedenen Typen wird abgewiesen`() {
        val types = DecisionFixture.snapshots.map { type ->
            if (type.typeId != "ticket") type else type.copy(
                relationDefinitions =
                    type.relationDefinitions + RelationDefinition("ticket_document", "document", 0, null),
            )
        }
        val compiler = TenantModelPolicy(
            { error("die Modellprüfung liest den Katalog nicht") }, { id -> types.firstOrNull { it.typeId == id } },
            { _, _, _ -> error("checkCandidate löst keinen Stand auf") }, types,
        )
        val condition = op("eq", attr("resource", "secret"), attr("target", "secret"))
        val link = rule("link", "relation.create", resource = typed("ticket")) +
            ("target" to mapOf("typeId" to "document", "condition" to condition))
        val pkg = mapOf(
            "formatVersion" to "1", "packageId" to "model", "version" to "1",
            "policyModel" to ModelFixture.model(rules = listOf(link), cases = emptyList()),
        )
        val content = CanonicalJson.write(pkg)
        val ref = PackageRef("model", "1", "sha256:" + Sha256.hex(content))
        val report = compiler.checkCandidate(DecisionFixture.tx(), DecisionFixture.tx().scope, ref, content)
        val node = "$.policyModel.rules[0].target.condition"
        assertEquals(
            listOf("$node.args[0]", "$node.args[1]").map {
                ModelContentError(ErrorCode.RULE_PACKAGE_REJECTED, "link", it)
            },
            report.contentErrors,
        )
    }

    /**
     * P3v (Teil der Policy) und `SEC-530` (d): Wirft `equalityForms`, wie der Dekorator bei einem Ausfall von `keys`,
     * ist die Entscheidung `FAILED` mit `POLICY_UNAVAILABLE`, nie ein Ausgang über unbekannt; unter einer Erlaubnis und
     * unter einem Verbot gleich.
     *
     * @spec SPEC-388 Nr. 7 b) Ausfall von `keys` ergibt `POLICY_UNAVAILABLE`
     * @spec SEC-530 (d)
     */
    @Test
    fun `P3v Ausfall der Gleichheitsformen ist POLICY_UNAVAILABLE`() {
        val stand = Stand(d1("k1", "a"), d1("k1", "a"), listOf(form("k1", "a")), listOf(form("k1", "a")))
        val eq = op("eq", resourceAlias, subjectAlias)
        for (rules in listOf(listOf(allow(eq)), listOf(readAll, prohibit(eq)))) {
            val view = view(stand).apply { failure = { BlfException(ErrorCode.POLICY_UNAVAILABLE) } }
            val decision = decide(
                DecisionFixture.model(*rules.toTypedArray()),
                request(resource = objectResource("identity", OTHER_IDENTITY)), view,
            ).copy(model = null)
            assertEquals(PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE), decision)
        }
    }
}
