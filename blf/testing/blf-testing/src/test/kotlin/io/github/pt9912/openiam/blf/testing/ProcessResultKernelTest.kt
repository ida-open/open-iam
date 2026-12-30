package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Die Instanz beginnt mit dem Wert alt. Vor dem ersten Schritt schreibt eine andere Person neu. */
internal class ProcessResultKernelTest {
    private val no = """{"op":"literal","type":"BOOLEAN","value":false}"""
    private val yes = """{"op":"literal","type":"BOOLEAN","value":true}"""
    private fun attr(name: String, peer: Boolean = false) =
        """{"op":"attr","source":"resource","name":"$name"${if (peer) ""","path":["partner"]""" else ""}}"""
    private fun text(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""
    private fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""
    private fun result(id: String) = """{"op":"result","stepId":"$id"}"""
    private fun show(expr: String) = call("if", expr, text("ja"), text("nein"))
    private fun rule(id: String, condition: String) =
        """{"ruleId":"$id","typeId":"auftrag","when":$condition,
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"ok"}}"""
    private fun evaluate(id: String) = """{"stepId":"$id","type":"EVALUATE_RULE","ruleId":"$id"}"""
    private fun branch(id: String, then: String, otherwise: String) =
        """{"stepId":"weg$id","type":"BRANCH","on":"$id","then":"$then","otherwise":"$otherwise"}"""
    private fun update(id: String, name: String, value: String, extra: String = "") =
        """{"stepId":"$id","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
          "typeId":${text("auftrag")},"objectId":${attr("\$id")},"properties":{"$name":$value$extra}}}"""
    private val revoke = """{"stepId":"ende","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT","next":"END",
        "fields":{"identityId":${attr("target")},"roleId":{"op":"literal","type":"UUID",
        "value":"00000000-0000-0000-0000-000000000022"}}}"""
    private val keep = """{"stepId":"weiter","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
        "typeId":${text("account")},"objectId":${attr("target")},"properties":{"title":${text("bleibt")}}}}"""

    private fun start(rules: List<String>, vararg steps: String): ProcessPseudonymKernelWorld {
        val content = """{"formatVersion":"1","packageId":"pflege","version":"1","schemaRefs":["account","auftrag"],
            "rules":[${rules.joinToString()}],"processes":[{"id":"pflegen",
              "trigger":{"eventType":"ObjectChanged.v2","typeId":"auftrag","change":"CREATED"},
              "steps":[${steps.joinToString()}]}]}"""
        val original = OriginalPseudonymProcess(Pseudonymization.DETERMINISTIC, "alt", null, content)
        return ProcessPseudonymKernelWorld("note", original = original).apply {
            order("alt")
            foreign("neu")
        }
    }

    private fun ProcessPseudonymKernelWorld.origin(attribute: String): Map<*, *> =
        (JsonReader.read(evidence()) as List<*>).map { it as Map<*, *> }
            .last { it["attributeId"] == attribute }["value"] as Map<*, *>

    /**
     * Die Kante zum Partner geht allein über das Regelresultat in den Befehl ein.
     *
     * @spec SPEC-402 Nr. 7 e) und Nr. 8
     * @spec SPEC-457 Nr. 6 d)
     */
    @Test
    fun `die Lesung der Regel traegt auch aus dem nicht gewaehlten Zweig zur Wirkung bei`() {
        val rules = listOf(rule("frage", call("eq", attr("wert", true), text("alt"))))
        val value = call("if", yes, text("gesetzt"), show(result("frage")))
        for (unknown in listOf(false, true)) {
            start(rules, evaluate("frage"), update("merken", "note", value, ""","wert":$value""")).apply {
                if (unknown) unknownPeer()
                assertEquals("merken", advance().step)
                if (unknown) {
                    assertEquals("FAILED", advance().status)
                    assertTrue("CAUSES_MISSING" in signals())
                    assertEquals(2L, noteVersion())
                } else {
                    assertEquals("COMPLETED", advance().status)
                    assertEquals(TypedValue.Text("gesetzt"), note())
                    assertEquals(1, writeProvenance().causes.actors.count { it.principalId == "partner" })
                    val fields = writeProvenance().processWrite!!.fields.associate {
                        it.attributeId to it.decisions.map { proof -> proof.stepId }
                    }
                    assertEquals(mapOf("wert" to listOf("frage"), "note" to listOf("frage")), fields)
                }
            }
        }
    }

    /**
     * Die Regel zusatz läuft je nach Verzweigung nur auf O oder nur auf N. Die gespeicherte Notiz
     * stammt von N, die Eingaben der Ereignisgrundlage von O.
     *
     * @spec SPEC-124 originalState.inputs
     * @spec SPEC-457 Nr. 5 a) und Nr. 6 h)
     * @spec SPEC-441 Nr. 4 f)
     * @spec SPEC-401 Nr. 4 a) (2)
     */
    @Test
    fun `jeder Kandidat liest seine Regelresultate beim Schreiben der Notiz`() {
        val optional = show(call("coalesce", result("zusatz"), no))
        val first = show(result("frage"))
        val value = call("concat", optional, attr("wert"), first, optional)
        for (onNew in listOf(false, true)) {
            val expected = if (onNew) "neinaltneinnein" else "jaaltneinja"
            val rules = listOf(rule("frage", call("eq", attr("wert"), text("neu"))), rule("zusatz", yes),
                rule("wahl", call("eq", attr("note"), text(expected))))
            val path = if (onNew) branch("frage", "zusatz", "merken") else branch("frage", "merken", "zusatz")
            start(rules, evaluate("frage"), path, evaluate("zusatz"), update("merken", "note", value),
                evaluate("wahl"), branch("wahl", "ende", "weiter"), revoke, keep).apply {
                assertEquals(if (onNew) "zusatz" else "merken", advance().step)
                if (onNew) assertEquals("merken", advance().step)
                assertEquals("wahl", advance().step)
                assertEquals(TypedValue.Text(if (onNew) "janeujaja" else "neinneujanein"), note())
                val decisions = writeProvenance().processWrite!!.fields.single().decisions
                val state = if (onNew) ProvenanceRuleState.MATCHED else ProvenanceRuleState.NOT_EVALUATED
                assertEquals(state, decisions.single { it.stepId == "zusatz" }.ruleState)
                val inputs = (origin("note")["inputs"] as List<*>).map { it as Map<*, *> }
                assertEquals(3, inputs.size)
                val extra = if (onNew) emptyMap() else mapOf("matched" to true)
                assertEquals(mapOf("stepId" to "zusatz") + extra, inputs[0])
                assertEquals("args[1]", inputs[1]["expressionPath"])
                assertEquals(mapOf("stepId" to "frage", "matched" to false), inputs[2])
                assertEquals("weiter", advance().step)
            }
        }
    }

    /**
     * Die feste Verzweigung überspringt zusatz auf beiden Wegen. Die Notiz auf O entsteht beim
     * Zurücklesen aus dem negativen Ergebnis und dem Ersatz für das fehlende Ergebnis.
     *
     * @spec SPEC-124 originalState.inputs
     * @spec SPEC-457 Nr. 6 h)
     * @spec SPEC-401 Nr. 4 a) (2)
     */
    @Test
    fun `der Entzug folgt der aus den gespeicherten Ergebnissen errechneten Notiz`() {
        val value = call("concat", show(result("frage")), show(call("coalesce", result("zusatz"), yes)))
        val rules = listOf(rule("frage", call("eq", attr("wert"), text("neu"))), rule("fest", yes),
            rule("zusatz", no), rule("wahl", call("eq", attr("note"), text("neinja"))))
        start(rules, evaluate("frage"), evaluate("fest"), branch("fest", "merken", "zusatz"),
            evaluate("zusatz"), update("merken", "note", value), evaluate("wahl"),
            branch("wahl", "ende", "weiter"), revoke, keep).apply {
            assertEquals("fest", advance().step)
            assertEquals("merken", advance().step)
            assertEquals("wahl", advance().step)
            assertEquals(TypedValue.Text("jaja"), note())
            assertEquals(listOf(mapOf("stepId" to "frage", "matched" to false), mapOf("stepId" to "zusatz")),
                origin("note")["inputs"])
            assertEquals("weiter", advance().step)
            assertEquals("ende", advance().step)
            assertEquals(AuditProcessSelection.Reason.ADDED_IDENTITY, selections().last().first)
            assertEquals("COMPLETED", advance().status)
            assertEquals(1, ended)
        }
    }

    /**
     * Der fehlende Partner lässt die erste Notiz auf O offen. Im ersten Fall kann einer der beiden Wege
     * zusatz erreichen, im zweiten überspringt ihn die feststehende Verzweigung.
     *
     * @spec SPEC-401 Nr. 4 a) (5) O16 d), O18 c), Z1 und Z6 mit offener Angabe aus einem Regelresultat
     * @spec SPEC-123 REVOKED_IN_DOUBT bei Wahl und Ausführung
     */
    @Test
    fun `nur auf einem Weg ausgefuehrt und auf keinem Weg ausgefuehrt unterscheiden sich`() {
        val first = update("kopieren", "note", call("concat", attr("wert", true), attr("wert")))
        val value = show(call("coalesce", result("zusatz"), no))
        val question = rule("frage", call("eq", attr("note"), text("altneu")))
        for ((possible, revokes) in listOf(true to true, true to false, false to true)) {
            val ending = if (revokes) revoke else update("ende", "note", text("gesperrt"))
            val rules = listOf(question, rule("fest", yes), rule("zusatz", yes),
                rule("wahl", call("eq", attr("wert"), text("ja"))))
            val path = if (possible) branch("frage", "merken", "zusatz")
                else evaluate("fest") + "," + branch("fest", "merken", "zusatz")
            start(rules, first, evaluate("frage"), path, evaluate("zusatz"), update("merken", "wert", value),
                evaluate("wahl"), branch("wahl", "ende", "weiter"), ending, keep).apply {
                assertEquals("frage", advance().step)
                assertTrue("inputs" in origin("note"))
                removePeer()
                if (!possible) assertEquals("fest", advance().step)
                assertEquals("merken", advance().step)
                assertEquals("wahl", advance().step)
                val expected = if (possible) mapOf("open" to true) else mapOf("version" to noteVersion())
                assertEquals(expected, origin("wert"))
                assertEquals("weiter", advance().step)
                if (possible && revokes) {
                    assertEquals("ende", advance().step)
                    assertEquals(0, ended)
                    assertEquals("COMPLETED", advance().status)
                    assertEquals(1, ended)
                    val chosen = AuditProcessSelection.Reason.REVOKED_IN_DOUBT to ProcessDecisionBasis.Candidate.O
                    assertEquals(listOf(chosen, chosen), selections().takeLast(2))
                } else if (possible) {
                    assertEquals("FAILED", advance().status)
                    assertEquals(AuditProcessSelection.Reason.PROVENANCE_MISSING, selections().last().first)
                }
            }
        }
    }
}
