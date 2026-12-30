package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.MEMBER
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.PERSON_LINK
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.ROLE
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.UNIT
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.UNIT_LINK
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.actors
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.io.TempDir

/**
 * Wirkung einer eigenen Schreibung auf der Ereignisgrundlage gegen PostgreSQL mit aktivem Modell (LH-FA-04). Der erste
 * Befehl der Instanz schreibt `marke`; steht dort `berichte`, führt der Weg zu `wirken`, sonst zu `sonst`. U ist die
 * Person des Eintrags, V legt ihn an, X den Bestand.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessEreignisgrundlageDurchstichTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_ereignisgrundlage", ProzessUrheberFixture.schema(), work)
        ProzessUrheberFixture.install(url)
        archive = ArchivePostgresFixture(work.resolve("prozess-ereignisgrundlage-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    private fun fixture(name: String, paket: ByteArray) =
        ProzessUrheberFixture(url, "grundlage-$name", archive.archive(), paket)

    /**
     * U ändert die Quelle. Bei einer Kopie ohne Wirkung hat X das Ziel schon auf denselben Wert gesetzt.
     * Die folgende Schreibung eines Literals ist auf O und N gleich. V löst sie aus, U zählt allein bei der Wahl
     * des Rollenbefehls. Vor dem ersten Schritt der Folgeinstanz zeigt der Bestand die Wirkung der Elterninstanz.
     *
     * @spec SPEC-401 Nr. 4 a) (5) O12: Die eigene Kopie übernimmt U auch bei einer Schreibung ohne Wirkung.
     * @spec SPEC-402 Nr. 7 e) Nur die Wahl zählt die übernommenen Urheber.
     * @spec SPEC-124 followUpOf
     */
    @Test
    fun `der Entzug zaehlt U auch nach wirkungsloser Kopie und das Literal auf O traegt allein V`() {
        val probe = """
            {"stepId":"spur","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
              "typeId":${literal(MEMBER)},"objectId":${own("\$id")},
              "properties":{"ziel":${literal(ROLE.toString(), "UUID")}}}},
        """
        for (same in listOf(false, true)) {
            fixture("kopieren-$same", paket(own("anstoss"), END, ASSIGN, afterCopy = probe)).use { test ->
                val member = roleHolder(test, test.unit(test.x, "berichte"))
                test.write(test.u, MEMBER, member, "anstoss", "neu")
                if (same) test.write(test.x, MEMBER, member, "marke", "neu")
                val version = test.state(MEMBER, member).version
                test.step()
                assertEquals(if (same) version else version + 1, test.state(MEMBER, member).version)
                test.step()
                assertEquals(setOf("v"), actors(test.causes(StandKey.Position(MEMBER, member, "ziel"))))
                repeat(3) { test.step() }
                assertEquals(listOf("COMPLETED", "RUNNING"), test.instances(PROCESS, member).map { it.first })
                assertEquals(emptyList<UUID>(), test.assigned())
            }
        }
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (5) O1, O8, O9 und O11 a): Der gespeicherte Pfad verliert sein Ziel.
     * @spec SPEC-123 PROVENANCE_MISSING
     * @spec SPEC-124 followUpOf
     */
    @Test
    fun `nach Loeschung des Pfadziels entscheiden Entzug und Betroffenheit ueber die Wirkung`() {
        for ((name, command, affected) in listOf(
            Triple("entzug", END, true), Triple("fremd", ASSIGN, false), Triple("betroffen", ASSIGN, true),
        )) {
            val expression = call("concat", path("name", UNIT_LINK), own("anstoss"))
            fixture("offen-$name", paket(expression, command, ASSIGN)).use { test ->
                val unit = test.unit(test.x, "ber")
                val member = if (command == END) roleHolder(test, unit)
                    else test.member(test.v, test.person, unit, mapOf("anstoss" to "alt", "marke" to "alt"))
                test.write(if (affected) test.u else test.x, MEMBER, member, "anstoss", "ichte")
                test.step()
                assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["marke"], name)
                test.unrelate(test.x, member, UNIT_LINK)
                test.relate(test.x, member, UNIT_LINK, test.unit(test.x, "buero"))
                test.delete(test.x, UNIT, unit)
                repeat(3) { test.step() }
                val status = test.instances(PROCESS, member).map { it.first }
                if (affected && command == ASSIGN) {
                    assertEquals(listOf("FAILED", "RUNNING"), status, name)
                    assertTrue(test.audits("PROCESS_STEP_SELECTION").any { it.first == "REJECTED" })
                } else assertEquals(listOf("COMPLETED"), status, name)
                assertEquals(if (command == END || affected) emptyList() else listOf(test.person), test.assigned())
            }
        }
    }


    /**
     * Die Folgeinstanz würde die Marke „neu“ schreiben. U setzt sie bereits auf diesen Wert. Beim Entzug gilt
     * damit dieselbe Objektversion wie beim Wegwechsel, auch wenn die Folgeinstanz zuerst läuft.
     *
     * @spec LH-FA-04 Entzug bei gelöschtem Pfadziel
     * @spec LH-FA-50 g) Entzug nach Änderung durch U
     * @spec SPEC-401 Nr. 4 a) (5), f), h) drittens Z1 Gelöschtes Pfadziel, U ändert die gelesene Position.
     * @spec SPEC-123 REVOKED_IN_DOUBT beim Wegwechsel und beim Entzug
     */
    @Test
    fun `nach Loeschung des Pfadziels endet die Rolle im Zweifel`() {
        fixture("zweifel", paket(EXPRESSIONS.getValue("max"), END, ASSIGN)).use { test ->
            val unit = test.unit(test.x, "a")
            val member = roleHolder(test, unit)
            test.write(test.u, MEMBER, member, "anstoss", "neu")
            test.step()
            assertEquals(TypedValue.Text("leer"), test.state(MEMBER, member).properties["marke"])
            test.unrelate(test.x, member, UNIT_LINK)
            test.relate(test.x, member, UNIT_LINK, test.unit(test.x, "berichte"))
            test.delete(test.x, UNIT, unit)
            test.write(test.u, MEMBER, member, "marke", "neu")
            val locked = test.state(MEMBER, member).version
            repeat(2) { test.step() }
            assertEquals(listOf(test.person), test.assigned())
            assertEquals(listOf("RUNNING", "RUNNING"), test.instances(PROCESS, member).map { it.first })
            assertEquals(1, test.revocationChoices())
            test.step()
            assertEquals(emptyList<UUID>(), test.assigned())
            assertEquals(listOf("COMPLETED", "RUNNING"), test.instances(PROCESS, member).map { it.first })
            assertEquals(locked, test.state(MEMBER, member).version)
            assertEquals(2, test.revocationChoices())
        }
    }

    /**
     * Das Ereignis führt zum Entzug der Rolle von U. U ändert danach eine Angabe, die der Weg liest, und schreibt
     * `marke` um; auch die Einheit heißt anders. Auf der Ereignisgrundlage steht der Wert, den der Schritt dort ergab:
     * Der Entzug wirkt. Die Folgeinstanz mit dem Stand von U gibt die Rolle nicht zurück.
     *
     * @spec SPEC-401 Nr. 4 a) (1), (2) Kopie, Literal, `max` und Pfadwert
     * @spec LH-FA-04
     */
    @Test
    fun `eine Änderung von U nach dem Ereignis verhindert den Entzug seiner Rolle nicht`() {
        assertAll(EXPRESSIONS.map { (name, value) ->
            {
                fixture("wert-$name", paket(value, END, ASSIGN)).use { test ->
                    val unit = test.unit(test.x, "berichte")
                    val member = roleHolder(test, unit)
                    test.write(test.u, MEMBER, member, "anstoss", "neu")
                    test.step()
                    test.write(test.x, UNIT, unit, "name", "einkaufsabteilung")
                    test.write(test.u, MEMBER, member, "marke", "haus")
                    test.drain()
                    assertTrue("COMPLETED" in test.instances(PROCESS, member).map { it.first }, name)
                    assertEquals(emptyList<UUID>(), test.assigned(), name)
                }
            }
        })
    }

    /**
     * U ändert den Weg zum Schreibschritt; beide Wege schreiben dasselbe Literal. Auf der Ereignisgrundlage gilt es,
     * nicht der alte Wert, nach dem U die Rolle behielte.
     *
     * @spec SPEC-401 Nr. 4 a) (2) gleicher Wert auf verschiedenen Wegen
     */
    @Test
    fun `derselbe Wert auf einem anderen Weg gilt auf der Ereignisgrundlage`() {
        val direct = listOf(decide("weg", equal(own("anstoss"), "berichte")))
        fixture("weg", paket(literal("berichte"), END, ASSIGN, direct, """
            {"stepId":"weg","type":"EVALUATE_RULE","ruleId":"weg"},
            {"stepId":"gabel","type":"BRANCH","on":"weg","then":"umweg","otherwise":"setzen"},
            {"stepId":"umweg","type":"EVALUATE_RULE","ruleId":"weg"},""")).use { test ->
            val member = roleHolder(test, test.unit(test.x, "berichte"))
            test.write(test.u, MEMBER, member, "anstoss", "neu")
            repeat(2) { test.step() }
            assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["marke"])
            test.drain()
            assertTrue("COMPLETED" in test.instances(PROCESS, member).map { it.first })
            assertEquals(emptyList<UUID>(), test.assigned())
        }
    }

    /**
     * Allein der Weg des Ereignisstands liest den Einheitsnamen, den U schrieb; beide Wege schreiben denselben Wert.
     * Danach liest kein Weg mehr eine Angabe von U. Die Urheber des Eintrags halten U die Rolle vor; hat X den Namen
     * geschrieben, entsteht sie.
     *
     * @spec SPEC-401 Nr. 4 a) (3)
     * @spec SPEC-402 Nr. 7 d), e)
     */
    @Test
    fun `die allein auf der Ereignisgrundlage gelesene Angabe von U gibt U keine Rolle`() {
        val rules = listOf(decide("weg", equal(own("anstoss"), "an")),
            decide("einheit", equal(path("name", UNIT_LINK), "berichte")))
        val steps = """
            {"stepId":"weg","type":"EVALUATE_RULE","ruleId":"weg"},
            {"stepId":"gabel","type":"BRANCH","on":"weg","then":"einheit","otherwise":"setzen"},
            {"stepId":"einheit","type":"EVALUATE_RULE","ruleId":"einheit"},
            {"stepId":"tor","type":"BRANCH","on":"einheit","then":"setzen","otherwise":"END"},"""
        for (own in listOf(true, false)) {
            fixture("urheber-$own", paket(literal("berichte"), ASSIGN, ASSIGN, rules, steps)).use { test ->
                val unit = test.unit(test.x, "haus")
                test.write(if (own) test.u else test.x, UNIT, unit, "name", "berichte")
                val member = test.member(test.v, test.person, unit, mapOf("anstoss" to "an"))
                test.write(test.x, MEMBER, member, "anstoss", "aus")
                repeat(2) { test.step() }
                assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["marke"])

                test.write(test.x, MEMBER, member, "anstoss", "an")
                test.unrelate(test.x, member, UNIT_LINK)
                test.relate(test.x, member, UNIT_LINK, test.unit(test.x, "berichte"))
                test.drain()
                assertEquals(if (own) emptyList() else listOf(test.person), test.assigned())
                assertEquals(listOf(if (own) "FAILED" else "COMPLETED"), test.instances(PROCESS, member).map { it.first })
            }
        }
    }

    /**
     * Schritt 1 schreibt den schon vorhandenen Wert aus dem Namen der Einheit und erzeugt keine Version. Danach wirkt
     * der gesperrte Stand, weil eine Angabe von X den Weg ändert: Er liest die Position zur selben Version und zählt den
     * mit, der die Einheit benannt hat. Bei X entsteht die Rolle.
     *
     * @spec SPEC-401 Nr. 4 a) (3) die Lesungen des gesperrten Stands berührt der Eintrag nicht
     * @spec SPEC-402 Nr. 7 c) (3)
     */
    @Test
    fun `der gesperrte Stand liest nach einer Schreibung ohne Wirkung die gewachsenen Urheber`() {
        val rules = listOf(decide("lage", equal(own("anstoss"), "neu")))
        val route = """
            {"stepId":"lage","type":"EVALUATE_RULE","ruleId":"lage"},
            {"stepId":"gabel","type":"BRANCH","on":"lage","then":"wirken","otherwise":"umweg"},
            {"stepId":"umweg","type":"EVALUATE_RULE","ruleId":"lage"},"""
        for (own in listOf(true, false)) {
            fixture("gesperrt-$own", paket(path("name", UNIT_LINK), ASSIGN, ASSIGN, rules, before = route)).use { test ->
                val unit = test.unit(test.x, "haus")
                test.write(if (own) test.u else test.x, UNIT, unit, "name", "berichte")
                val member = test.member(test.v, test.person, unit, mapOf("marke" to "berichte"))
                test.write(test.x, MEMBER, member, "anstoss", "neu")
                val version = test.state(MEMBER, member).version
                test.step()
                assertEquals(version, test.state(MEMBER, member).version)
                test.drain()
                assertEquals(if (own) emptyList() else listOf(test.person), test.assigned())
                assertEquals(listOf(if (own) "FAILED" else "COMPLETED"), test.instances(PROCESS, member).map { it.first })
            }
        }
    }

    /** Ein Eintrag von V zu [unit] mit `anstoss` = `berichte`, dessen Person die Rolle aus dem Paket schon trägt. */
    private fun roleHolder(test: ProzessUrheberFixture, unit: UUID): UUID {
        val first = test.member(test.x, test.person, test.unit(test.x, "haus"), mapOf("anstoss" to "leer"))
        test.drain()
        test.write(test.x, MEMBER, first, "anstoss", "geben")
        test.drain()
        assertEquals(listOf(test.person), test.assigned())
        return test.member(test.v, test.person, unit, mapOf("anstoss" to "berichte", "marke" to "alt"))
    }

    private companion object {
        const val PROCESS = "ablauf"
        const val ASSIGN = "ASSIGN_ROLE"
        const val END = "END_ASSIGNMENT"

        fun path(name: String, relation: String) =
            """{"op":"attr","source":"resource","name":"$name","path":["$relation"]}"""

        fun own(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""

        fun literal(value: String, type: String = "TEXT") = """{"op":"literal","type":"$type","value":"$value"}"""

        fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString(",")}]}"""

        fun equal(left: String, value: String) = call("eq", left, literal(value))

        fun decide(id: String, condition: String) = """{"ruleId":"$id","typeId":"$MEMBER","when":$condition,
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"Bedingung trifft zu"}}"""

        val STANDARD = listOf(decide("trifft", equal(own("marke"), "berichte")),
            decide("geben", equal(own("anstoss"), "geben")))

        /** Ausdrücke von `marke`, die auf dem Ereignisstand `berichte` ergeben. */
        val EXPRESSIONS = mapOf(
            "kopie" to own("anstoss"),
            "literal" to literal("berichte"),
            "max" to call("if", call("eq", call("max", call("length", path("name", UNIT_LINK)),
                call("length", own("anstoss"))), literal("8", "INTEGER")),
                call("concat", own("anstoss"), literal("")), literal("leer")),
            "pfad" to path("name", UNIT_LINK),
        )

        /**
         * Schritt [steps], dann `marke` = [value], bei `berichte` [before] und [then], sonst [otherwise]. Daneben weist der
         * Prozess `geben` die Rolle zu, wenn eine Änderung `anstoss` auf `geben` setzt.
         */
        fun paket(
            value: String, then: String, otherwise: String, rules: List<String> = emptyList(), steps: String = "",
            before: String = "", afterCopy: String = "",
        ) = """{"formatVersion":"1","packageId":"grundlage","version":"1","schemaRefs":["$MEMBER","$UNIT","identity"],
            "rules":[${(rules + STANDARD).joinToString(",")}],
            "processes":[{"id":"$PROCESS",
              "trigger":{"eventType":"ObjectChanged.v2","typeId":"$MEMBER","change":"CREATED"},"steps":[$steps
              {"stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                "typeId":${literal(MEMBER)},"objectId":${own("\$id")},"properties":{"marke":$value}}},$afterCopy
              {"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"trifft"},
              {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"${if (before.isEmpty()) "wirken" else "lage"}",
                "otherwise":"sonst"},$before
              ${role("wirken", then, "END")},${role("sonst", otherwise)}]},
              {"id":"geben","trigger":{"eventType":"ObjectChanged.v2","typeId":"$MEMBER","change":"UPDATED"},"steps":[
              {"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"geben"},
              {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"wirken","otherwise":"END"},
              ${role("wirken", ASSIGN)}]}]}""".toByteArray()

        private fun role(id: String, command: String, next: String? = null) =
            """{"stepId":"$id","type":"APPLY_COMMAND","commandType":"$command",
              ${next?.let { "\"next\":\"$it\"," }.orEmpty()}"fields":{
              "identityId":${path("\$id", PERSON_LINK)},"roleId":${literal(ROLE.toString(), "UUID")}}}"""
    }
}
