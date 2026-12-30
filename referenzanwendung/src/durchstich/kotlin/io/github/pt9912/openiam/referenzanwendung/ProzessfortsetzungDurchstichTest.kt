package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.process.StepOutcome
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.AssignmentAudit
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.ORDER
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.util.UUID
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/** Der erste Auftrag gibt dem Inhaber die Rolle. Der zweite muss dieselbe Rolle wieder beenden. */
@ExtendWith(ReferenzStartarchiv::class)
class ProzessfortsetzungDurchstichTest {
    private fun world(name: String, steps: String, rules: String = "", run: ProzessPseudonymFixture.(UUID, UUID) -> Unit) {
        val content = paket(steps, rules)
        ProzessPseudonymFixture(url, "fortsetzung-$name", ReferenzStartarchiv.archive, content).use { test ->
            val owner = test.identity()
            val partner = test.grant(owner, SECOND, THIRD.takeIf { name == "personal" })
            test.drain()
            assertEquals("ACTIVE", test.assignment(owner))
            test.run(owner, partner)
        }
    }

    private fun ProzessPseudonymFixture.start(owner: UUID, vararg fields: Pair<String, ObjectValue>): UUID =
        app.commands.create(caller, ObjectCreation("zweiter", ORDER, mapOf(
            "x_target" to TypedValue.Text(owner.toString()), "x_way" to TypedValue.Text("nehmen"),
            "x_value" to TypedValue.Text("frei"), *fields,
        ))).objectId

    private fun ProzessPseudonymFixture.alter(order: UUID, name: String, value: ObjectValue?) {
        app.commands.update(caller.copy(principalId = "inhaber"),
            ObjectUpdate("wechsel", ORDER, order, stored(ORDER, order).version, mapOf(name to value)))
    }

    private fun ProzessPseudonymFixture.complete(owner: UUID, order: UUID, rejected: Boolean = false) {
        assertEquals("COMPLETED" to 0L, instance(order))
        assertEquals("ENDED", assignment(owner))
        val old = Basiskomposition.ROLLE_BERICHTE.toString()
        assertEquals(listOf(old), assignedRoles(owner))
        val expected = buildList {
            add(AssignmentAudit("CREATE", "$owner", old, "EXECUTED", null))
            if (rejected) add(AssignmentAudit("CREATE", "$owner", "$SECOND", "REJECTED", "OWN_ADVANTAGE_REJECTED"))
            add(AssignmentAudit("END", "$owner", old, "EXECUTED", null))
        }
        assertEquals(expected, assignmentAudit())
    }

    private fun ProzessPseudonymFixture.choices(): List<Map<*, *>> =
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("SELECT payload FROM blf_audit WHERE tenant_id = ? " +
                "AND action = 'PROCESS_STEP_SELECTION' AND outcome = 'EXECUTED' ORDER BY sequence").use { statement ->
                statement.setString(1, tenant.value)
                statement.executeQuery().use { rows -> buildList {
                    while (rows.next()) add((JsonReader.read(rows.getString(1)) as Map<*, *>)["processSelection"] as Map<*, *>)
                } }
            }
        }

    private fun ProzessPseudonymFixture.assertOmitted(step: String, code: String?) {
        val choice = choices().single { it["stepId"] == step }
        assertEquals("REJECTED_FALLBACK", choice["basisReason"])
        assertEquals("O", choice["candidate"])
        assertEquals(true, choice["omitted"])
        assertEquals(code, choice["rejectedCode"])
        assertFalse(choice.toString().contains("belegt"))
        assertTrue(choice.keys.all { it in setOf("stepId", "basisReason", "candidate", "omitted", "rejectedCode",
            "lockedObjectVersion", "eventObjectVersion", "followUpInstanceId") })
    }

    /**
     * R1 und R7. Der Inhaber belegt die Kopie mit einer schon vergebenen Angabe. Der Tresor bleibt unverändert.
     * @spec POL-E2E-064 P1
     * @spec LH-FA-50 Boundary (Scheitern durch spätere Änderung)
     * @spec SPEC-401 Nr. 4 k) (2)
     * @spec LH-FA-04
     */
    @Test
    fun `nach einer Kollision bleibt auch eine fremde Änderung bestehen und die Rolle endet einmal`() {
        for (field in listOf("x_unique", "x_hash", "x_token")) {
            for (manual in listOf(false, true)) world("kopie-$field-$manual", copy(field)) { owner, partner ->
                change(partner, field to "belegt")
                val order = start(owner)
                alter(order, "x_value", TypedValue.Text("belegt"))
                if (manual) change(order, field to "vonhand")
                val before = stored(ORDER, order)
                val entries = vaultEntries()
                drain()
                complete(owner, order)
                assertOmitted("kopie", "UNIQUENESS_VIOLATED")
                assertEquals(before, stored(ORDER, order))
                assertEquals(entries, vaultEntries())
            }
        }
    }

    /**
     * R4. Bei einer entfernten Eingabe scheitert der Befehl, bei der Division durch 0 der Regelschritt.
     * @spec POL-E2E-064 P1 Entfernen
     * @spec LH-FA-50 Boundary (Scheitern durch spätere Änderung)
     * @spec LH-FA-04
     * @spec SPEC-401 Nr. 4 k) (4)
     */
    @Test
    fun `die entfernte Eingabe und der Divisor null verhindern den Entzug nicht`() {
        world("entfernt", copy("x_unique")) { owner, _ ->
            val order = start(owner)
            alter(order, "x_value", null)
            drain()
            complete(owner, order)
            assertOmitted("kopie", "EVALUATION_ERROR")
            assertFalse("x_unique" in stored(ORDER, order).properties)
        }
        val one = literal("1", "INTEGER")
        val divide = """{"op":"div","args":[$one,${own("x_divisor")}]}"""
        world("teiler", question("nehmen", "END"), decision("frage", divide, one)) { owner, _ ->
            val order = start(owner, "x_divisor" to TypedValue.Integer(1))
            alter(order, "x_divisor", TypedValue.Integer(0))
            drain()
            complete(owner, order)
            val chosen = choices().single { it["stepId"] == "frage" }
            assertEquals("REJECTED_FALLBACK", chosen["basisReason"])
            assertEquals("EVALUATION_ERROR", chosen["rejectedCode"])
            assertFalse("omitted" in chosen)
        }
    }

    /**
     * R9. Der Inhaber setzt das Rollenziel auf eine andere, ungültige oder dieselbe Kennung oder entfernt es.
     * @spec POL-E2E-064 P2
     * @spec LH-FA-50 Boundary (Scheitern durch spätere Änderung)
     * @spec LH-FA-04
     */
    @Test
    fun `der Inhaber kann die eigene Versetzung nicht zu seinem Vorteil ändern`() {
        val steps = role("vergabe", "ASSIGN_ROLE", own("x_target"), own("x_other"), "nehmen")
        val invalid = UUID(0, 57)
        val cases = listOf("gueltig" to SECOND, "ungueltig" to invalid, "gleich" to SECOND, "entfernt" to null)
        for ((name, value) in cases) world("versetzung-$name", steps) { owner, _ ->
            val original = if (name == "gueltig") UUID(0, 56) else SECOND
            val byOwner = caller.copy(principalId = "inhaber")
            val order = app.commands.create(byOwner, ObjectCreation("zweiter", ORDER, mapOf(
                "x_target" to TypedValue.Text(owner.toString()), "x_way" to TypedValue.Text("nehmen"),
                "x_other" to TypedValue.Text(original.toString()),
            ))).objectId
            alter(order, "x_other", value?.let { TypedValue.Text(it.toString()) })
            drain()
            complete(owner, order, rejected = name == "gleich")
            val code = when (name) {
                "gleich" -> "OWN_ADVANTAGE_REJECTED"
                "entfernt" -> "EVALUATION_ERROR"
                else -> "OBJECT_NOT_FOUND"
            }
            assertOmitted("vergabe", code)
        }
    }

    /**
     * R9. Die Personalstelle nennt die vorhandene Zusatzrolle. U setzt eine andere vorhandene Rolle ein.
     * Die erste Abweisung betrifft den Ereignisstand, die der Folgeinstanz die geänderte Rolle.
     * @spec POL-E2E-064 P2
     * @spec LH-FA-50 Boundary (Scheitern durch spätere Änderung)
     * @spec LH-FA-04
     * @spec SPEC-401 Nr. 4 c), f) und k)
     */
    @Test
    fun `die neu hinzugekommene Person erhält weder die ursprüngliche noch die geänderte Rolle`() {
        val steps = role("vergabe", "ASSIGN_ROLE", own("x_target"), own("x_other"), "nehmen")
        world("personal", steps) { owner, _ ->
            val order = start(owner, "x_other" to TypedValue.Text("$SECOND"))
            alter(order, "x_other", TypedValue.Text("$THIRD"))
            val kernel = app.processes
            val initial = kernel.claim(tenant).single()
            val parent = initial.instanceId
            assertEquals(StepOutcome.STEPPED, kernel.step(initial))
            assertEquals(StepOutcome.STEPPED, kernel.step(kernel.claim(tenant).single()))
            assertOmitted("vergabe", "OWN_ADVANTAGE_REJECTED")
            val followUp = choices().single { it["stepId"] == "vergabe" }["followUpInstanceId"] as String
            val claimed = kernel.claim(tenant)
            val child = claimed.single { it.instanceId.toString() == followUp }
            assertEquals(parent, child.followUpOf?.instanceId)
            assertEquals(StepOutcome.STEPPED, kernel.step(claimed.single { it.instanceId == parent }))
            assertEquals(StepOutcome.STEPPED, kernel.step(child))
            drain()
            val completed = "COMPLETED" to 0L
            assertEquals(mapOf("$parent" to completed, followUp to completed), runs(order))
            val old = Basiskomposition.ROLLE_BERICHTE.toString()
            assertEquals(listOf(old), assignedRoles(owner))
            assertEquals("ENDED", assignment(owner))
            assertEquals(listOf(
                AssignmentAudit("CREATE", "$owner", old, "EXECUTED", null),
                AssignmentAudit("CREATE", "$owner", "$SECOND", "REJECTED", "OWN_ADVANTAGE_REJECTED"),
                AssignmentAudit("END", "$owner", old, "EXECUTED", null),
                AssignmentAudit("CREATE", "$owner", "$THIRD", "REJECTED", "OWN_ADVANTAGE_REJECTED"),
            ), assignmentAudit())
        }
    }

    /**
     * R11 und R15. Ein neuer Kern liest die Rückwechselsperre oder das ausgelassene Feld.
     * Die weitere Person könnte die Rolle ohne diese Prüfung erhalten.
     * @spec LH-FA-04
     * @spec LH-FA-50 Boundary (Scheitern durch spätere Änderung)
     * @spec SPEC-401 Nr. 4 k) (5), (7)
     * @spec SPEC-124 branchReturns und originalState
     */
    @Test
    fun `nach dem Neustart bleibt die Vergabe an die weitere Person aus`() {
        for (case in listOf("wechsel", "feld", "allein")) {
            val branch = case == "wechsel"
            val give = case != "allein"
            val grant = if (give) role("dritte", "ASSIGN_ROLE", own("x_other"), ROLE, "nehmen") else ""
            val steps = if (branch) listOf(question("kopie", "dritte"), copy("x_unique", "END"), grant)
                else listOf(copy("x_unique", "frage"), question(if (give) "dritte" else "nehmen", "END"), grant)
            val rule = if (branch) decision("frage", own("x_value"), literal("belegt"))
                else decision("frage", own("x_unique"), literal("frei"))
            world(case, steps.filter { it.isNotEmpty() }.joinToString(","), rule) { owner, partner ->
                change(partner, "x_unique" to "belegt")
                val order = start(owner, "x_other" to TypedValue.Text(identity().toString()),
                    "x_unique" to TypedValue.Text("alt"))
                change(order, "x_value" to "belegt")
                val kernel = app.processes
                repeat(if (branch) 3 else 2) { assertEquals(StepOutcome.STEPPED, kernel.step(kernel.claim(tenant).single())) }
                assertEquals("ACTIVE", assignment(owner))
                assertEquals("RUNNING" to 0L, instance(order))
                replica().use { fresh ->
                    val resumed = fresh.processes
                    repeat(if (branch || !give) 2 else 3) {
                        assertEquals(StepOutcome.STEPPED, resumed.step(resumed.claim(tenant).single()))
                    }
                }
                complete(owner, order)
                if (branch) {
                    val choice = choices().single { it["stepId"] == "dritte" }
                    assertEquals("RETURN_LIMIT", choice["basisReason"])
                    assertEquals(true, choice["omitted"])
                    assertFalse("rejectedCode" in choice)
                } else {
                    assertOmitted("kopie", "UNIQUENESS_VIOLATED")
                    if (give) assertOmitted("dritte", null)
                }
                assertEquals(TypedValue.Text("alt"), stored(ORDER, order).properties["x_unique"])
            }
        }
    }

    /**
     * R12. Zwischen Vorprüfung und Update belegt der Partner den Wert in einer eigenen Transaktion.
     * @spec SPEC-401 Nr. 4 k) (6)
     * @spec LH-FA-04
     */
    @Test
    fun `ein Schreibkonflikt zählt einen Versuch und erst der nächste Lauf setzt fort`() {
        world("rennbedingung", copy("x_unique")) { owner, partner ->
            val order = start(owner)
            change(order, "x_value" to "belegt")
            val before = stored(ORDER, order)
            val kernel = app.processes
            assertEquals(StepOutcome.STEPPED, kernel.step(kernel.claim(tenant).single()))
            val race = CompetingUpdate { change(partner, "x_unique" to "belegt") }
            replica(race::wrap).use { other ->
                assertEquals(StepOutcome.RETRY, other.processes.step(other.processes.claim(tenant).single()))
            }
            assertTrue(race.used)
            assertEquals("RUNNING" to 1L, instance(order))
            assertEquals("ACTIVE", assignment(owner))
            assertEquals(before, stored(ORDER, order))
            assertTrue(choices().isEmpty())
            later()
            drain()
            complete(owner, order)
            assertOmitted("kopie", "UNIQUENESS_VIOLATED")
            assertEquals(before, stored(ORDER, order))
        }
    }

    private class CompetingUpdate(private val occupy: () -> Unit) {
        var used = false
            private set

        fun wrap(connection: Connection): Connection = object : Connection by connection {
            override fun prepareStatement(sql: String): PreparedStatement {
                val statement = connection.prepareStatement(sql)
                if (!used && sql.trimStart().startsWith("UPDATE", ignoreCase = true) && "obj_$ORDER" in sql) {
                    used = true
                    FutureTask(occupy, Unit).also { Thread(it).start() }.get(20, TimeUnit.SECONDS)
                }
                return statement
            }
        }
    }

    companion object {
        private lateinit var url: String
        private val SECOND = UUID(0, 55)
        private val THIRD = UUID(0, 58)
        private val ROLE = literal(Basiskomposition.ROLLE_BERICHTE.toString(), "UUID")

        @BeforeAll
        @JvmStatic
        fun install(@TempDir work: Path) {
            url = installDerivedSchema("prozess_fortsetzung", ProzessPseudonymFixture.schema(), work)
            ProzessPseudonymFixture.install(url)
        }

        private fun own(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""
        private fun literal(value: String, type: String = "TEXT") = """{"op":"literal","type":"$type","value":"$value"}"""

        private fun copy(field: String, next: String = "nehmen") =
            """{"stepId":"kopie","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","next":"$next",
              "fields":{"objectId":${own("\$id")},"typeId":${literal(ORDER)},"properties":{"$field":${own("x_value")}}}}"""

        private fun role(id: String, kind: String, target: String, role: String, next: String) =
            """{"stepId":"$id","type":"APPLY_COMMAND","commandType":"$kind","next":"$next",
              "fields":{"identityId":$target,"roleId":$role}}"""

        private fun decision(id: String, left: String, right: String) =
            """{"ruleId":"$id","typeId":"$ORDER","when":{"op":"eq","args":[$left,$right]},
              "effect":{"kind":"DECIDE","decision":"JA","explanation":"Zweig"}}"""

        private fun question(positive: String, negative: String) =
            """{"stepId":"frage","type":"EVALUATE_RULE","ruleId":"frage"},
              {"stepId":"abzweig","type":"BRANCH","on":"frage","then":"$positive","otherwise":"$negative"}"""

        private fun paket(steps: String, rule: String): String {
            val first = decision("auftrag", own("x_way"), literal("geben"))
            val rules = listOf(first, rule).filter { it.isNotEmpty() }.joinToString(",")
            val grant = role("geben", "ASSIGN_ROLE", own("x_target"), ROLE, "END")
            val end = role("nehmen", "END_ASSIGNMENT", own("x_target"), ROLE, "END")
            val entry = (JsonReader.read("[$steps]") as List<*>).first() as Map<*, *>
            return """{"formatVersion":"1","packageId":"weiter","version":"1","schemaRefs":["$ORDER","identity"],
                "rules":[$rules],"processes":[{"id":"auftrag",
                "trigger":{"eventType":"ObjectChanged.v2","typeId":"$ORDER","change":"CREATED"},"steps":[
                {"stepId":"start","type":"EVALUATE_RULE","ruleId":"auftrag"},
                {"stepId":"weg","type":"BRANCH","on":"start","then":"geben","otherwise":"${entry["stepId"]}"},
                $grant,$steps,$end]}]}"""
        }
    }
}
