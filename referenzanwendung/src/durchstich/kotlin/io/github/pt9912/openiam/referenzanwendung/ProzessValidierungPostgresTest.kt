package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Audit
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Validierungen am produktiven Prozessschritt gegen PostgreSQL mit aktivem Modell: Vorrang des eigenen Vorteils und
 * Rückgriff auf den Stand des Ereignisses, Urheber der gelesenen Stände, Wiederholung und die Rollenbefehle.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessValidierungPostgresTest {
    private lateinit var url: String
    private lateinit var objektUrl: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_validierung", ProzessRechteFixture.schema(), work)
        objektUrl = installDerivedSchema("prozess_validierung_objekt", ObjektFallbackFixture.schema(), work)
        ObjektFallbackFixture.install(objektUrl)
        archive = ArchivePostgresFixture(work.resolve("prozess-validierung-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /** Was der Prozess am Prüfobjekt schreibt: [ObjektFallbackFixture.NAME] mit `UPDATE_OBJECT` oder die Beziehung. */
    private enum class Wirkung { OBJEKT, BEZIEHUNG }

    /**
     * Eine Probe mit dem Befehl [kind]. Bei `BEZIEHUNG` verknüpft der Prozess das Subjekt [source] über
     * [ObjektFallbackFixture.SHARE] mit dem Ziel aus `x_target`; die Beziehung zur Identität des Operators gibt ihm ein
     * Recht am Subjekt.
     */
    private inner class Probe(val kind: Wirkung, url: String, name: String) : AutoCloseable {
        val test = ObjektFallbackFixture(url, name, archive.archive(),
            ObjektFallbackFixture.PACKAGE.takeIf { kind == Wirkung.OBJEKT })
        private val source: UUID? = if (kind == Wirkung.OBJEKT) null else test.createSubject("quelle").also {
            test.activate(linking(it))
        }

        /** Beziehung der Quelle zu der Identität, an der ihr Recht hängt. */
        val path = if (kind == Wirkung.OBJEKT) ObjektFallbackFixture.LINK else ObjektFallbackFixture.SHARE

        /** Das Ziel, dessen Wahl dem Operator nützt, und eines, das ihm nicht nützt. */
        val own = if (kind == Wirkung.OBJEKT) test.probeOwn else test.own
        val other = if (kind == Wirkung.OBJEKT) test.probeOther else test.delegate

        /** Trifft an der Quelle des Befehls zu, wenn er [own] wählt. */
        val choosesOwn = equal(if (kind == Wirkung.OBJEKT) attr("${'$'}id") else attr("${'$'}id", path), uuid(own))

        /** Paket `check` mit der Validierung [condition] am Typ der Quelle. */
        fun validation(condition: String) =
            validation(condition, if (kind == Wirkung.OBJEKT) "identity" else ObjektFallbackFixture.SUBJECT_TYPE)

        /** Die Ziele, an denen der Befehl wirkte. */
        fun effects(): List<UUID> = source?.let(test::shares) ?: listOf(
            own to ObjektFallbackFixture.TOKEN_OWN, other to ObjektFallbackFixture.TOKEN_OTHER,
        ).filter { (probe, token) -> test.probeState(probe, token).name == TypedValue.Text(ObjektFallbackFixture.OPEN) }
            .map { it.first }

        override fun close() = test.close()
    }

    /**
     * Das Ereignis nennt ein zugelassenes Ziel, die spätere fremde Änderung eines, das die Validierung verbietet. Löste
     * der Operator aus, nützt ihm das verbotene Ziel: O wirkt, und sein Ereignis nennt die Validierung ohne Treffer.
     * Löste der andere Principal aus, nützt es niemandem unter den Urhebern: Der Versuch scheitert an der Validierung.
     *
     * @spec SPEC-401 Nr. 3 b)
     * @spec SPEC-401 Nr. 4 d) der eigene Vorteil geht der Validierung vor
     * @spec SPEC-461 Nr. 3 a)
     * @spec SPEC-123 Ausgewertete Regeln c)
     */
    @Test
    fun `eine verletzte Validierung fuehrt allein mit eigenem Vorteil zum Stand des Ereignisses`() {
        for (kind in Wirkung.entries) for (advantage in listOf(true, false)) {
            val what = "$kind $advantage"
            Probe(kind, objektUrl, "validierung-${kind.name.lowercase()}-$advantage").use { probe ->
                val test = probe.test
                test.activate(probe.validation(probe.choosesOwn))
                test.target(if (advantage) test.operatorContext else test.otherContext, probe.other, "ereignis")
                test.target(test.otherContext, probe.own, "fremd")
                val (instance, later) = test.running()
                test.postpone(later)
                test.drain()

                val event = test.processAudits().single()
                val evaluated = checkNotNull(event.evaluations).single { it.packageId == "check" }
                if (advantage) {
                    assertEquals("COMPLETED", test.instanceStatus(instance), what)
                    assertEquals(listOf(probe.other), probe.effects(), what)
                    assertEquals("EXECUTED" to emptyList<String>(), event.outcome to evaluated.matchedRuleIds, what)
                    assertTrue(test.payloads(SELECTION).single()?.contains("OWN_ADVANTAGE_FALLBACK") == true, what)
                } else {
                    assertEquals("RUNNING" to 1L, test.instanceAttempts(instance), what)
                    assertEquals(emptyList<UUID>(), probe.effects(), what)
                    assertEquals("VALIDATION_RULE_REJECTED" to listOf("r"),
                        event.reasonCode to evaluated.matchedRuleIds, what)
                    assertEquals(emptyList<String?>(), test.payloads(SELECTION), what)
                }
            }
        }
    }

    /**
     * Die Validierung verbietet jedes Ziel der Abteilung `gesperrt`. Einer der beiden Principals öffnet sie; danach
     * löst der andere Principal den Prozess aus, dessen Ergebnis dem Operator ein Recht gibt. Öffnete der Operator,
     * zählt er als Urheber, und die Instanz endet ohne Wiederholung; öffnete der andere, wirkt derselbe Befehl.
     *
     * @spec SPEC-402 Nr. 7 f) die Validierungen
     * @spec SPEC-401 Nr. 3 e) (3)
     */
    @Test
    fun `wer die Validierung zu seinen Gunsten oeffnete, erhaelt das Recht nicht aus einem fremden Prozess`() {
        for (kind in Wirkung.entries) for (byOperator in listOf(true, false)) {
            val what = "$kind $byOperator"
            Probe(kind, objektUrl, "urheber-${kind.name.lowercase()}-$byOperator").use { probe ->
                val test = probe.test
                test.rename(test.otherContext, test.own, "gesperrt")
                test.activate(probe.validation(
                    equal(attr(ObjektFallbackFixture.NAME, probe.path), text("gesperrt"))))
                test.rename(if (byOperator) test.operatorContext else test.otherContext, test.own, "frei")
                test.target(test.otherContext, probe.own, "ereignis")
                val instance = test.running().single()
                test.drain()

                val event = test.processAudits().single()
                if (byOperator) {
                    assertEquals("FAILED" to 1L, test.instanceAttempts(instance), what)
                    assertEquals(emptyList<UUID>(), probe.effects(), what)
                    assertEquals("OWN_ADVANTAGE_REJECTED", event.reasonCode, what)
                } else {
                    assertEquals("COMPLETED", test.instanceStatus(instance), what)
                    assertEquals(listOf(probe.own), probe.effects(), what)
                    assertEquals("EXECUTED", event.outcome, what)
                }
            }
        }
    }

    /**
     * Zwei Identitäten verletzen eine Validierung ihres Typs, bevor `ASSIGN_ROLE` der einen und `END_ASSIGNMENT` der
     * anderen läuft. Beide wirken, und ihr Audit nennt keine Auswertung der Validierung; ein Objektbefehl an der ersten
     * scheitert an ihr.
     *
     * @spec SPEC-461 Nr. 3 a) und c) Rollenbefehle ändern kein Objekt des geprüften Typs
     */
    @Test
    fun `Rollenbefehle wirken an einer Identitaet, die eine Validierung verletzt`() {
        ProzessRechteFixture(url, "prozess-validierung-rollen", archive.archive()).use { test ->
            val holder = test.create(test.otherContext, "berichte", "traeger")
            val receiver = test.create(test.otherContext, "einkauf", "empfaenger")
            test.drain()
            assertEquals(listOf(holder), test.state().assignments.filter { it.state == "ACTIVE" }.map { it.identity })
            test.move(test.otherContext, holder, "einkauf", "abgang")
            test.move(test.otherContext, receiver, "berichte", "zugang")
            test.activate(validation("""{"op":"exists","args":[${attr("x_department")}]}"""))
            test.drain()

            val states = test.state().assignments.associate { it.identity to it.state }
            assertEquals(mapOf(holder to "ENDED", receiver to "ACTIVE"), states)
            assertTrue(test.payloads("ROLE_ASSIGNMENT_CHANGE").none { it.orEmpty().contains("\"check\"") })
            val rejected = assertThrows<ValidationRulesRejected> {
                test.move(test.otherContext, receiver, "vertrieb", "geprueft")
            }
            assertEquals(listOf("check"), rejected.rejections.map { it.packageId })
        }
    }

    /**
     * Der Prozess markiert eine angelegte Identität; die Validierung verbietet die Markierung in der Abteilung
     * `gesperrt`. Ohne Änderung endet die Instanz nach zwei Versuchen; wechselt die Abteilung nach dem ersten, wirkt
     * der zweite genau einmal.
     *
     * @spec SPEC-401 Nr. 3 e) Wiederholung nach `retryPolicy`
     * @spec SPEC-461 Nr. 3 a)
     */
    @Test
    fun `eine Verletzung endet nach dem letzten Versuch FAILED und eine behobene wirkt einmal`() {
        for (repaired in listOf(false, true)) {
            ProzessRechteFixture(url, "prozess-validierung-versuche-$repaired", archive.archive(), paket = MARKING)
                .use { test ->
                    test.activate(validation("""{"op":"and","args":[${equal(attr("x_marker"), text("belegt"))},
                        ${equal(attr("x_department"), text("gesperrt"))}]}"""))
                    val subject = test.create(test.otherContext, "gesperrt", "anlage")
                    val instance = test.running("markieren", subject).single()
                    test.drain()
                    assertEquals("RUNNING" to 1L, test.instanceAttempts(instance))
                    assertEquals(1L, test.objectState(subject).version)
                    if (repaired) test.move(test.otherContext, subject, "frei", "behoben")
                    test.advance()
                    test.drain()

                    val marker = test.objectState(subject).properties["x_marker"]
                    if (repaired) {
                        assertEquals("COMPLETED", test.instanceStatus(instance))
                        assertEquals(TypedValue.Text("belegt") to 3L, marker to test.objectState(subject).version)
                        assertEquals(listOf("REJECTED", "EXECUTED"), test.processAudits().map { it.outcome })
                    } else {
                        assertEquals("FAILED" to 2L, test.instanceAttempts(instance))
                        assertEquals(null to 1L, marker to test.objectState(subject).version)
                        assertEquals(List(2) { "VALIDATION_RULE_REJECTED" }, test.processAudits().map { it.reasonCode })
                    }
                }
        }
    }

    private companion object {
        const val SELECTION = "PROCESS_STEP_SELECTION"

        fun attr(name: String, vararg path: String): String {
            val steps = if (path.isEmpty()) "" else path.joinToString(",", ",\"path\":[", "]") { "\"$it\"" }
            return """{"op":"attr","source":"resource","name":"$name"$steps}"""
        }

        fun text(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""

        fun uuid(value: UUID) = """{"op":"literal","type":"UUID","value":"$value"}"""

        /** Gleichheit mit dem Text bzw. der UUID [second]; ohne [first] nicht erfüllt statt ohne Ergebnis. */
        fun equal(first: String, second: String): String {
            val missing = if ("UUID" in second) uuid(UUID(0, 0)) else text("")
            return """{"op":"eq","args":[{"op":"coalesce","args":[$first,$missing]},$second]}"""
        }

        /** Paket `check` mit der Validierung `r` an [type]. */
        fun validation(condition: String, type: String = "identity"): ByteArray = """
            {"formatVersion":"1","packageId":"check","version":"1",
             "schemaRefs":[${setOf(type, "identity").joinToString { "\"$it\"" }}],
             "rules":[{"ruleId":"r","typeId":"$type","when":$condition,"effect":{"kind":"REJECT","code":"Denied"}}]}
        """.trimIndent().toByteArray()

        /** Der Prozess der Fallback-Probe, der [source] mit dem Ziel aus `x_target` verknüpft. */
        fun linking(source: UUID): ByteArray = """
            {"formatVersion":"1","packageId":"objekt-fallback","version":"1",
             "schemaRefs":["${ObjektFallbackFixture.SUBJECT_TYPE}","identity"],"rules":[],
             "processes":[{"id":"${ObjektFallbackFixture.DEFINITION}",
               "trigger":{"eventType":"ObjectChanged.v2","typeId":"${ObjektFallbackFixture.SUBJECT_TYPE}",
                 "change":"UPDATED"},
               "steps":[{"stepId":"setzen","type":"APPLY_COMMAND","commandType":"CREATE_RELATION","fields":{
                 "relationTypeId":${text(ObjektFallbackFixture.SHARE)},"sourceId":${uuid(source)},
                 "targetId":${attr("x_target")}}}]}]}
        """.trimIndent().toByteArray()

        /** Markiert jede angelegte Identität, mit zwei Versuchen. */
        val MARKING = """
            {"formatVersion":"1","packageId":"markieren","version":"1","schemaRefs":["identity"],"rules":[],
             "processes":[{"id":"markieren","retryPolicy":{"maxAttempts":"2"},
               "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
               "steps":[{"stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                 "typeId":${text("identity")},"objectId":${attr("${'$'}id")},
                 "properties":{"x_marker":${text("belegt")}}}}]}]}
        """.trimIndent().toByteArray()
    }
}
