package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.State
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Die Ereignisgrundlage liest das geschützte Feld aus der eigenen ersten Schreibung. */
internal class ProcessOriginalPseudonymTest {
    private fun start(
        mode: Pseudonymization = Pseudonymization.DETERMINISTIC, peer: String = OLD, initial: String? = null,
        expression: String = call("eq", secret, remote), steps: String = copy(), then: String = end, otherwise: String = keep,
        addedIdentity: Boolean = true,
    ) = ProcessPseudonymKernelWorld("secret", original = OriginalPseudonymProcess(
        mode, peer, initial, content(expression, steps, then, otherwise), addedIdentity,
    )).apply {
        order(OLD)
        world.rotate(KeyPurpose.MAC, "mac-2")
        foreign(NEW)
    }

    private fun ProcessPseudonymKernelWorld.entry(attribute: String): Map<*, *> {
        val entries = JsonReader.read(evidence()) as List<*>
        return entries.map { it as Map<*, *> }.last { it["attributeId"] == attribute }
    }

    private fun ProcessPseudonymKernelWorld.origin(attribute: String) = entry(attribute)["value"] as Map<*, *>

    private fun ProcessPseudonymKernelWorld.toChoice() {
        assertEquals("frage", advance().step)
        assertTrue("inputs" in origin("secret"), evidence())
        assertEquals("behalten", advance().step)
    }

    private fun ProcessPseudonymKernelWorld.revoke() {
        assertEquals(State("beenden", "RUNNING", 0), advance())
        assertEquals(0, ended)
        assertEquals(AuditProcessSelection.Reason.ADDED_IDENTITY to ProcessDecisionBasis.Candidate.O, selections().last())
        assertEquals("COMPLETED", advance().status)
        advance()
        assertEquals(1, ended)
    }

    private fun ProcessPseudonymKernelWorld.noDisclosure(checkRotation: Boolean = false) {
        val output = signals()
        val forms = world.fixture.state.history.flatMap { it.properties.values.filterIsInstance<PseudonymizedValue>() }
            .map { it.form }
        assertTrue(forms.isNotEmpty())
        if (checkRotation) assertTrue(calculatedForms.any { it.startsWith("D1.mac-2.") && it !in forms })
        for (sensitive in forms + calculatedForms + listOf(OLD, NEW)) assertFalse(sensitive in output)
    }

    /**
     * Die Eingaben des Felds beziehen sich auf Versionen mit gleichem Klartext aus der Zeit vor dem Schutz.
     * Die Position ist offen. Ein Schreibbefehl wird abgewiesen, die Zuweisung endet im Zweifel.
     *
     * @spec SPEC-401 Nr. 4 a) (5) O2
     * @spec SPEC-241 Nr. 1
     */
    @Test
    fun `gespeicherter Klartext laesst das ueber einen Vergleich gesetzte Feld offen`() {
        val value = call("if", call("eq", secret, remote), attr("wert"), literal("andere"))
        fun openPosition(then: String) = start(initial = OLD, steps = update("kopieren", "note", value),
            expression = call("eq", attr("note"), literal(OLD)), then = then).apply {
            assertEquals("frage", advance().step)
            assertTrue("inputs" in origin("note"))
            beforeProtection = true
            assertEquals("behalten", advance().step)
        }
        openPosition(update("beenden", "note", literal("fertig"))).apply {
            assertEquals("FAILED", advance().status)
            assertEquals(AuditProcessSelection.Reason.PROVENANCE_MISSING to null, selections().last())
            assertEquals(0, ended)
        }
        openPosition(end).apply {
            assertEquals(State("beenden", "RUNNING", 0), advance())
            assertEquals(0, ended)
            assertEquals("COMPLETED", advance().status)
            assertEquals(1, ended)
            val chosen = AuditProcessSelection.Reason.REVOKED_IN_DOUBT to ProcessDecisionBasis.Candidate.O
            assertEquals(listOf(chosen, chosen), selections().takeLast(2))
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 c), d) O6 Vergleich gegen die Partnerform unter dem abgelösten Schlüssel bzw. das Token
     * @spec SPEC-457 Nr. 5 a) O22
     * @spec LH-FA-33 Boundary Gleichheit über den Wechsel
     */
    @Test
    fun `der Weg des Ereignisses folgt dem ausgerechneten Wert`() {
        for (mode in listOf(Pseudonymization.DETERMINISTIC, Pseudonymization.TOKENIZED)) {
            for (same in listOf(true, false)) {
                val peer = if (same) "cafe\u0301-ereignis" else NEW
                start(mode, peer, expression = call(if (same) "eq" else "ne", secret, remote)).apply {
                    toChoice()
                    revoke()
                    noDisclosure(checkRotation = same && mode == Pseudonymization.DETERMINISTIC)
                }
            }
        }
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (5), (8) O4
     * @spec SPEC-124 Wiederholung ohne gezählten Versuch
     * @spec SPEC-457 Nr. 5 a) O22 auch bei Ausfall
     */
    @Test
    fun `der Ausfall bei der Wahl hinterlaesst keine Wirkung`() {
        for (mode in listOf(Pseudonymization.DETERMINISTIC, Pseudonymization.TOKENIZED)) {
            start(mode).apply {
                toChoice()
                val before = world.effects()
                val prior = selections()
                val keys = world.pseudonyms.keys
                if (mode == Pseudonymization.DETERMINISTIC) keys.faults.fail(TENANT, "keys") { IllegalStateException(OLD) }
                else world.pseudonyms.vault.faults.fail(TENANT, "find") { IllegalStateException(OLD) }
                assertEquals(State("behalten", "RUNNING", 0, 1), advance())
                assertEquals(prior, selections())
                assertEquals(before, world.effects())
                assertEquals(0, ended)
                noDisclosure()
                revoke()
            }
        }
    }

    /**
     * @spec PSEUDO-E2E-024 (f) O14 Rollenbefehl am Speicherhandler
     * @spec SPEC-238 Nr. 1 c)
     */
    @Test
    fun `ohne Eintrag ist das Ereignis ungleich und die Folgeinstanz entzieht nichts`() {
        start(Pseudonymization.TOKENIZED, NEW, expression = call("ne", secret, remote)).apply {
            toChoice()
            fun references() = world.pseudonyms.entries(TENANT).filter { it.context.attributeId == "secret" }
                .map { world.opened(it) to it.refCount }
            assertEquals(listOf(NEW to 2L), references())
            revoke()
            assertEquals(listOf(NEW to 2L), references())
            advanceChild()
            assertEquals(1, ended)
            assertEquals(listOf(NEW to 3L), references())
            noDisclosure()
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 c) O19 ohne Eintrag am selben Attribut
     * @spec SPEC-457 Nr. 5 a) O22
     */
    @Test
    fun `ein tokenisierter Wert ohne Eintrag ist vorhanden und sich selbst gleich`() {
        for ((op, expected) in mapOf("eq" to true, "ne" to false, "exists" to true, "isNull" to false)) {
            val condition = if (op in listOf("eq", "ne")) call(op, secret, secret) else call(op, secret)
            start(Pseudonymization.TOKENIZED, NEW, expression = condition).apply {
                advance()
                assertEquals(if (expected) "beenden" else "behalten", advance().step)
                fun references() = world.pseudonyms.entries(TENANT)
                    .filter { it.context.attributeId == "secret" }.map { it.token to it.refCount }
                val before = references()
                assertEquals("COMPLETED", advance().status, op)
                assertEquals(if (expected) 1 else 0, ended, op)
                assertEquals(before, references())
                noDisclosure()
            }
        }
    }

    /**
     * Die Schlüsselliste des Vergleichs kommt erst nach Ablauf der Frist zurück.
     *
     * @spec SPEC-393 Frist für keys beim Regelvergleich ohne Policy
     * @spec SPEC-238 Nr. 1 f) O19 Selbstvergleich ohne lesbare Schlüsselliste
     * @spec SPEC-124 O4 Verschiebung ohne gezählten Versuch
     */
    @Test
    fun `zu spaete Schluessel beim Selbstvergleich verhindern die Wahl`() {
        start(Pseudonymization.TOKENIZED, NEW, expression = call("eq", secret, secret)).apply {
            assertEquals("frage", advance().step)
            assertEquals("beenden", advance().step)
            val prior = selections()
            val before = world.effects()
            val release = CountDownLatch(1)
            val caller = Thread.currentThread()
            beforeRuleKeys = {
                if (Thread.currentThread() !== caller) try {
                    release.await()
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                }
            }
            try {
                assertEquals(State("beenden", "RUNNING", 0, 1), advance())
            } finally {
                release.countDown()
                beforeRuleKeys = {}
            }
            assertEquals(prior, selections())
            assertEquals(before, world.effects())
            assertEquals(0, ended)
            assertEquals("COMPLETED", advance().status)
            assertEquals(1, ended)
            noDisclosure()
        }
    }

    /**
     * @spec SPEC-457 Nr. 6 h) O21
     * @spec SPEC-401 Nr. 4 a) (2)
     */
    @Test
    fun `ein weiteres Feld wertet die Eingaben des ersten Vergleichs erneut aus`() {
        val decide = call("if", call("eq", secret, remote), literal("ja"), literal("nein"))
        start(expression = call("eq", attr("note"), literal("ja")),
            steps = copy() + "," + update("merke", "note", decide)).apply {
            assertEquals("merke", advance().step)
            assertEquals("frage", advance().step)
            assertEquals(TypedValue.Text("nein"), note())
            assertTrue("inputs" in origin("note"))
            assertEquals("behalten", advance().step)
            revoke()
        }
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (5), (8) O20 Mögliche Schreibung und Auslassen
     */
    @Test
    fun `der moegliche Schreibschritt haelt nur einen entscheidbar gleichen Wert fest`() {
        for (source in listOf("gespeichert", "ausgerechnet", "vernichtet")) for (equal in listOf(true, false)) {
            val computed = source == "ausgerechnet"
            val first = update("kopieren", "note", call("concat", attr("wert", true), attr("wert")),
                extra = if (computed) ""","secret":${attr("wert")}""" else "")
            val final = update("beenden", "secret", literal(if (equal) "cafe\u0301-ereignis" else "anders"))
            start(initial = if (computed) null else OLD, steps = first, then = final, otherwise = "",
                expression = call("eq", attr("note"), literal(OLD + NEW))).apply {
                assertEquals("frage", advance().step)
                removePeer()
                if (source == "vernichtet") with(world.pseudonyms.keys) {
                    val stock = stock(TENANT)
                    set(TENANT, KernelKeyStock(stock.keys.map {
                        if (it.keyId == "mac-1") it.copy(destroyedAt = Instant.EPOCH.plusSeconds(5)) else it
                    }, stock.active))
                }
                assertEquals("beenden", advance().step)
                assertEquals("COMPLETED", advance().status, "$source $equal")
                val expected = if (equal && source != "vernichtet") mapOf("version" to noteVersion()) else mapOf("open" to true)
                assertEquals(expected, origin("secret"), "$source $equal")
                val causes = entry("secret")["causes"].toString()
                assertTrue("ausloesend" in causes, causes)
                assertTrue("partner" in causes, causes)
                assertFalse(signals().contains("REVOKED_IN_DOUBT"))
            }
        }
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (1), (5) O20 Ein gewöhnliches Feld eines anderen Objekts berührt den Auslöser nicht.
     * @spec SPEC-238 Nr. 1 b), f) Kein Schlüsselabruf für das gleichnamige Feld am Auslöser.
     */
    @Test
    fun `fremde Schreibung auf einem moeglichen Weg braucht keine Schluessel des Ausloesers`() {
        val first = update("kopieren", "note", call("concat", attr("wert", true), attr("wert")))
        val condition = call("eq", attr("note"), literal(OLD + NEW))
        for (objectId in listOf(attr("target"), call("if", condition, attr("target"), attr("\$id")), null)) {
            val type = if (objectId == null) "CREATE_OBJECT" else "UPDATE_OBJECT"
            val id = if (objectId == null) "" else """"objectId":$objectId,"""
            val final = """{"stepId":"beenden","type":"APPLY_COMMAND","commandType":"$type","next":"END",
                "fields":{"typeId":${literal("account")},${id}"properties":{"secret":${literal("fremd")}}}}"""
            start(initial = OLD, steps = first, then = final, otherwise = "",
                expression = condition, addedIdentity = false).apply {
                assertEquals("frage", advance().step)
                removePeer()
                assertEquals("beenden", advance().step)
                val prior = evidence()
                world.pseudonyms.keys.faults.fail(TENANT, "keys") { IllegalStateException(OLD) }
                assertEquals("COMPLETED", advance().status, final)
                assertEquals(prior, evidence(), final)
                val written = world.fixture.state.objects.values.single { it.properties["secret"] == TypedValue.Text("fremd") }
                assertEquals("account", written.typeId)
                assertEquals(objectId != null, written.id == target)
            }
        }
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (2), (8) O23
     */
    @Test
    fun `die Ereignisversion traegt den Wert auch nach Loeschung des gelesenen Partners`() {
        val value = call("if", call("eq", attr("wert"), literal(OLD)), attr("wert", true), attr("wert"))
        start(initial = OLD, steps = update("kopieren", "secret", value),
            expression = call("exists", secret), then = update("beenden", "note", literal("fertig"))).apply {
            assertEquals("frage", advance().step)
            assertEquals(mapOf("version" to 1L), origin("secret"))
            removePeer()
            assertEquals("beenden", advance().step)
            assertEquals("COMPLETED", advance().status)
            assertEquals(TypedValue.Text("fertig"), note())
            assertEquals(1, selections().size)
        }
    }

    /**
     * Die erste Schreibung setzt das Pseudonym aus dem Auftragswert. Dieser ist auf O und N verschieden.
     * Das Konto auf N bringt eigenen Vorteil. Auf O schreibt der Befehl eine Notiz am Auftrag.
     * Ruht der Pfad, bleibt der Treffer in beiden Fällen aus und beide Wege führen zur Notiz.
     *
     * @spec SPEC-238 Nr. 1 O6 auf der Ereignisgrundlage bei REQUEST_ACTION
     * @spec SPEC-401 Nr. 3 a), Nr. 4 d) und e) Entscheidung des wirksamen Wegs nach eigenem Vorteil
     * @spec SPEC-123 Ausgewertete Regeln a) und b)
     * @spec SPEC-340 Nr. 3 d) (3) Treffer nur in beiden Sichten
     */
    @Test
    fun `nur die wirksame Aktion aus dem Vergleich auf O steht am Befehl`() {
        for (dormant in listOf(false, true)) for (same in listOf(true, false)) {
            val hit = same && !dormant
            val partner = if (same) "cafe\u0301-ereignis" else NEW
            val final = update("beenden", "note", literal("fertig"))
            val rule = """{"kind":"REQUEST_ACTION","action":"Send"}"""
            val file = content(call("eq", secret, remote), copy(), final, keep, rule, hit)
            val original = OriginalPseudonymProcess(Pseudonymization.DETERMINISTIC, partner, null, file,
                addedIdentity = false, dormant = dormant)
            ProcessPseudonymKernelWorld("secret", original = original).apply {
                order(OLD)
                world.rotate(KeyPurpose.MAC, "mac-2")
                foreign(NEW)
                assertEquals("frage", advance().step)
                assertTrue("inputs" in origin("secret"))
                steps.advantage = { it.after?.properties?.get("title") == TypedValue.Text("bleibt") }
                assertEquals(if (dormant) "beenden" else "behalten", advance().step)
                val before = world.effects()
                val first = decision()
                assertEquals(!dormant && !same, first["matched"])
                val seen = world.fixture.state.audit.size
                fun later() = world.fixture.state.audit.drop(seen)
                if (!dormant) {
                    world.pseudonyms.keys.faults.fail(TENANT, "keys") { IllegalStateException(OLD) }
                    assertEquals(State("behalten", "RUNNING", 0, 1), advance())
                    assertEquals(before, world.effects())
                    assertEquals(State("beenden", "RUNNING", 0), advance())
                    assertEquals(listOf("PROCESS_STEP_SELECTION"), later().map { it.action })
                    assertEquals(AuditProcessSelection.Reason.OWN_ADVANTAGE_FALLBACK, selections().last().first)
                }
                assertEquals("COMPLETED", advance().status)
                assertEquals(TypedValue.Text("fertig"), note())
                val result = decision()
                assertEquals("O", (result["processBasis"] as Map<*, *>)["candidate"])
                assertEquals(hit, result["matched"])
                assertFalse(first["decisionId"] == result["decisionId"])
                val decision = UUID.fromString(result["decisionId"] as String)
                val event = later().single { it.action == "OBJECT_UPDATE" }
                assertEquals(decision, event.decisionId)
                assertEquals(listOf(AuditEvaluation("pflege", "1", decision, if (hit) listOf("test") else emptyList())),
                    event.evaluations.orEmpty().filter { it.packageId == "pflege" })
                noDisclosure()
            }
        }
    }

    private fun ProcessPseudonymKernelWorld.decision() =
        (JsonReader.read(results()) as List<*>).single() as Map<*, *>

    private companion object {
        const val OLD = "café-ereignis"
        const val NEW = "spaeter-1642"
        fun attr(name: String, path: Boolean = false) =
            """{"op":"attr","source":"resource","name":"$name"${if (path) ""","path":["partner"]""" else ""}}"""
        fun literal(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""
        fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString(",")}]}"""
        val secret = attr("secret")
        val remote = attr("secret", true)
        val end = """{"stepId":"beenden","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT","next":"END",
            "fields":{"identityId":${attr("target")},"roleId":{"op":"literal","type":"UUID",
            "value":"00000000-0000-0000-0000-000000000022"}}}"""
        val keep = """{"stepId":"behalten","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
            "typeId":${literal("account")},"objectId":${attr("target")},"properties":{"title":${literal("bleibt")}}}}"""

        fun copy() = update("kopieren", "secret", attr("wert"))

        fun update(id: String, attribute: String, value: String, extra: String = "") =
            """{"stepId":"$id","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT",
            ${if (id == "beenden") """"next":"END",""" else ""}"fields":{
            "typeId":${literal("auftrag")},"objectId":${attr("\$id")},"properties":{"$attribute":$value$extra}}}"""

        fun content(
            condition: String, first: String, then: String, otherwise: String,
            effect: String = """{"kind":"DECIDE","decision":"JA","explanation":"ok"}""", finishOnMatch: Boolean = true,
        ): String {
            val alternative = if (otherwise.isEmpty()) "END" else "behalten"
            val yes = if (finishOnMatch) "beenden" else alternative
            val no = if (finishOnMatch) alternative else "beenden"
            val tail = if (otherwise.isEmpty()) "" else ",$otherwise"
            return """{"formatVersion":"1","packageId":"pflege","version":"1","schemaRefs":["account","auftrag"],
              "rules":[{"ruleId":"test","typeId":"auftrag","when":$condition,"effect":$effect}],
              "processes":[{"id":"pflegen",
                "trigger":{"eventType":"ObjectChanged.v2","typeId":"auftrag","change":"CREATED"},
                "steps":[$first,{"stepId":"frage","type":"EVALUATE_RULE","ruleId":"test"},
                  {"stepId":"weg","type":"BRANCH","on":"frage","then":"$yes","otherwise":"$no"},$then$tail]}]}"""
        }
    }
}

/** [onEvent] sind Werte der Ereignisversion, sobald `beforeProtection` gilt; [limits] gelten für jede Auswertung. */
internal class OriginalPseudonymProcess(
    val mode: Pseudonymization, val peer: String, val initial: String?, val content: String,
    val addedIdentity: Boolean = true, val dormant: Boolean = false,
    val limits: EngineLimits = EngineLimits(), val onEvent: Map<String, ObjectValue> = emptyMap(),
)
