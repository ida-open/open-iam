package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TYPE
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.util.UUID

/** Fehlende Eingaben in Regelpaketen und unzulässige Validierungen am gespeicherten Stand je Mandant. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FehlendeWerteDurchstichTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("missing_values", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("missing-values-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())

    /**
     * Die zweite Identität trägt nur Vorname und Abteilung. Das Schreiben ändert allein die Abteilung.
     *
     * @spec REG-E2E-005 Wirkung REJECT
     * @spec SPEC-461 Nr. 3 b)
     */
    @Test
    fun `fehlende Bedingung weist ab und der Ersatzwert entscheidet die Validierung`() {
        for ((key, condition) in conditions()) {
            fixture("missing-reject-$key").use { test ->
                test.activateBytes(MutationRightsModel.background())
                val effect = """{"kind":"REJECT","code":"NameDenied"}"""
                test.activateBytes(identityRule(condition, effect))
                val other = test.otherIdentity
                fun change() = test.updateIdentity(other, "x_department", "neu", "department", test.context)
                if (key == "b") {
                    change()
                    assertEquals(2L, test.versionOf("identity", other))
                } else {
                    val before = test.rowsOutsideAudit()
                    val denied = assertThrows<ValidationRulesRejected> { change() }
                    assertEquals(listOf(RuleRejection("missing", "1", "check", "NameDenied")), denied.rejections)
                    assertEquals(before, test.rowsOutsideAudit())
                }
            }
        }
    }

    /**
     * Jeder Zweig schreibt einen eigenen Namen. Ein ausgebliebener Befehl lässt den Ausgangswert stehen.
     *
     * @spec REG-E2E-005 Wirkung DECIDE
     * @spec SPEC-461 Nr. 4
     */
    @Test
    fun `fehlende Entscheidung nimmt den anderen Zweig und der Ersatzwert bestimmt den Befehl`() {
        for ((key, condition) in conditions()) {
            fixture("missing-decide-$key").use { test ->
                test.activateBytes(MutationRightsModel.background(probeUpdate = true))
                val effect = """{"kind":"DECIDE","decision":"YES","explanation":"Name ist a"}"""
                test.activateBytes(identityRule(condition, effect, process(test.probe)))
                val other = test.otherIdentity
                test.updateIdentity(other, "x_department", "neu", "department", test.context)
                test.drainProcesses()
                assertEquals(listOf("COMPLETED"), test.instances("missing_name", other))
                val name = if (key == "a") "ja" else "nein"
                assertEquals(TypedValue.Text(name), test.probeNames().getValue(test.probe))
            }
        }
    }

    /**
     * Nach dem Entfernen der Beziehung fehlt das Attribut am Ende des Pfads auch im ungewählten Zweig.
     *
     * @spec REG-E2E-005 Berechnung und striktes if
     * @spec SPEC-461 Nr. 2
     * @spec SPEC-460 Nr. 10
     */
    @Test
    fun `fehlender Pfad loescht den berechneten Wert oder setzt den Ersatzwert`() {
        val missing = """{"op":"attr","source":"resource","name":"x_given_name","path":["$LINK"]}"""
        val variants = listOf(
            Triple("plain", missing, null),
            Triple("fallback", call("coalesce", missing, text("Ersatz")), TypedValue.Text("Ersatz")),
            Triple("branch", call("if", call("eq", text("a"), text("a")), text("gesetzt"), missing), null),
        )
        for ((key, expression, expected) in variants) {
            fixture("missing-calc-$key").use { test ->
                test.activate("1", null)
                test.activateBytes("""
                    {"formatVersion":"1","packageId":"missing","version":"1","schemaRefs":["$TYPE","identity"],
                     "rules":[{"ruleId":"summary","typeId":"$TYPE","effect":{
                      "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary","value":$expression}}]}
                """.trimIndent().toByteArray())
                test.drainActivations()
                test.app.commands.update(test.context, test.update())
                test.drainCalculations()
                val initial = if (key == "branch") "gesetzt" else "nachher"
                assertEquals(TypedValue.Text(initial) to false, test.summary(test.probe))
                val link = checkNotNull(test.state().relation)
                test.app.commands.deleteRelation(
                    test.context, RelationDeletion("unlink", LINK, link.relationId, link.version),
                )
                test.drainCalculations()
                assertEquals(expected to false, test.summary(test.probe))
            }
        }
    }

    /**
     * Die Rolle ist ein registrierter verwalteter Typ. Schon die Übergabe der Validierung scheitert.
     *
     * @spec REG-E2E-006 verwalteter Typ
     * @spec SPEC-461 Nr. 3
     */
    @Test
    fun `die Uebergabe weist eine Validierung auf role mit der Regelkennung und ohne gespeicherten Stand ab`() {
        fixture("managed-validation").use { test ->
            test.activate("1", null)
            val bytes = """
                {"formatVersion":"1","packageId":"managed","version":"1","schemaRefs":["role"],
                 "rules":[{"ruleId":"forbidden","typeId":"role","effect":{"kind":"REJECT","code":"Managed"}}]}
            """.trimIndent().toByteArray()
            val before = test.rowsOutsideAudit()
            val failure = assertThrows<BlfException> { test.submitBytes(bytes) }
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
            assertTrue(failure.message.orEmpty().contains("managed/forbidden"), failure.message)
            assertEquals(before, test.rowsOutsideAudit())
        }
    }

    private fun conditions(): Map<String, String> {
        val input = """{"op":"attr","source":"resource","name":"x_family_name"}"""
        fun equal(value: String) = call("eq", value, text("a"))
        return mapOf(
            "plain" to equal(input),
            "a" to equal(call("coalesce", input, text("a"))),
            "b" to equal(call("coalesce", input, text("b"))),
        )
    }

    private fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString(",")}]}"""

    private fun text(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""

    private fun identityRule(condition: String, effect: String, process: String = "") = """
        {"formatVersion":"1","packageId":"missing","version":"1","schemaRefs":["identity","$TYPE"],
         "rules":[{"ruleId":"check","typeId":"identity","when":$condition,"effect":$effect}]$process}
    """.trimIndent().toByteArray()

    private fun process(probe: UUID): String {
        fun write(id: String, name: String) = """
            {"stepId":"$id","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","next":"END","fields":{
              "typeId":${text(TYPE)},"objectId":{"op":"literal","type":"UUID","value":"$probe"},
              "properties":{"name":${text(name)}}}}
        """.trimIndent()
        return """
            ,"processes":[{"id":"missing_name",
             "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
             "retryPolicy":{"maxAttempts":"1"},
             "steps":[{"stepId":"lesen","type":"EVALUATE_RULE","ruleId":"check"},
               {"stepId":"wahl","type":"BRANCH","on":"lesen","then":"ja","otherwise":"nein"},
               ${write("ja", "ja")},${write("nein", "nein")}]}]
        """.trimIndent()
    }
}
