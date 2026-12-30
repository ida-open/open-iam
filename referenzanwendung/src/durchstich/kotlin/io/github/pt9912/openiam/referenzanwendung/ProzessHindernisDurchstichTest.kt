package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.MEMBER
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.PERSON_LINK
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.ROLE
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.UNIT
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.UNIT_LINK
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/**
 * V verknüpft den Eintrag mit der Person von U. Allein diese Kante startet den Prozess. Ein späterer Rollenbefehl
 * liest die Identität über die Kante. Die Uhr rückt erst nach dem gezählten Fehlversuch vor.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessHindernisDurchstichTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_hindernis", ProzessUrheberFixture.schema(), work)
        ProzessUrheberFixture.install(url)
        archive = ArchivePostgresFixture(work.resolve("prozess-hindernis-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * @spec SEC-53 (n) Regel ohne Verwendung, vor und nach dem ersten Versuch
     * @spec SPEC-402 Nr. 7 e) Regelresultat abseits des Wegs zur Wirkung
     */
    @Test
    fun `die von U ermöglichte Division trägt nicht zur unabhängigen Zuweisung bei`() = division(false)

    /** @spec SEC-53 (n) Gegenprobe mit BRANCH am Ergebnis der Division */
    @Test
    fun `der Zweig über das Divisionsergebnis bringt U zur Prüfung der Zuweisung`() = division(true)

    /**
     * @spec LH-FA-50 Boundary (Hintergrundverarbeitung) g) Eigener Vorteil und Gegenprobe mit X
     * @spec SEC-53 (n) Regelbezug im Feld vor und nach dem ersten Fehlversuch
     * @spec SPEC-402 Nr. 7 e) U bzw. X ermöglicht die Division.
     */
    @Test
    fun `der Regelbezug im Feld verhindert die eigene Rolle und lässt die von X ermöglichte zu`() {
        for (retry in listOf(false, true)) for (own in listOf(true, false)) {
            ProzessUrheberFixture(url, "feld-$own-$retry", archive.archive(), withResult(), divisor = 0).use { test ->
                val member = test.withAlternative(test.identity(test.x))
                test.clearObstacle(member, retry) { test.divisor(test.person, 1, if (own) test.u else test.x) }
                test.outcome(member, own)
            }
        }
    }

    /**
     * @spec LH-FA-04 Happy Teil der Prozessausführung mit aus dem Ergebnis bestimmtem Ziel
     * @spec LH-FA-50 Boundary (Hintergrundverarbeitung) g) Zulässige Zuweisung mit den Urhebern der Regel
     * @spec SEC-53 (n) Variante mit X und mit einem anderen Empfänger beim negativen Ergebnis
     * @spec SPEC-462 Nr. 3 und 4
     * @spec SPEC-402 Nr. 7 e) Auch ein negatives Ergebnis gibt die Urheber weiter.
     */
    @Test
    fun `das Divisionsergebnis wählt den Empfänger und trägt seine Urheber zur Zuweisung`() {
        for (matched in listOf(true, false)) {
            ProzessUrheberFixture(url, "auswahl-$matched", archive.archive(), withResult(), divisor = 0).use { test ->
                val other = test.identity(test.x)
                val member = test.withAlternative(other)
                if (matched) test.divisor(test.person, 1, test.x) else test.divisor(test.person, 2, test.u)
                test.drain()
                val recipient = if (matched) test.person else other
                assertEquals(listOf("COMPLETED"), test.instances(PROCESS, member).map { it.first })
                assertEquals(listOf(recipient), test.assigned())
                assertEquals(listOf("EXECUTED" to null), test.audits("ROLE_ASSIGNMENT_CHANGE"))
                assertEquals(if (matched) setOf("v", "x") else setOf("v", "x", "u"), test.assignmentActors(recipient))
            }
        }
    }

    private fun ProzessUrheberFixture.withAlternative(other: UUID): UUID {
        val member = member(x, null, null, mapOf("ziel" to other.toString()))
        relate(v, member, PERSON_LINK, person)
        return member
    }

    private fun division(branch: Boolean) {
        val branchStep = if (branch) """
            {"stepId":"weg","type":"BRANCH","on":"teilen","then":"geben","otherwise":"END"},
        """ else ""
        val start = """{"stepId":"teilen","type":"EVALUATE_RULE","ruleId":"teilen"},$branchStep"""
        for (retry in listOf(false, true)) {
            ProzessUrheberFixture(url, "teiler-$branch-$retry", archive.archive(), paket(start, rule), divisor = 0)
                .use { test ->
                    val member = test.start()
                    test.clearObstacle(member, retry) { test.divisor(test.person, 1) }
                    test.outcome(member, branch)
                }
        }
    }

    /**
     * @spec SEC-53 (o) geprüfte Kantenmenge vor und nach dem ersten Versuch
     * @spec SPEC-402 Nr. 7 f) Prüfung am ersten Befehl
     */
    @Test
    fun `U räumt den Platz in der Einheit frei und erhält die unabhängig vergebene Rolle`() = relation(false)

    /** @spec SEC-53 (o) Gegenprobe mit der Kantenmenge im Feld des Rollenbefehls */
    @Test
    fun `die im Befehl gelesene Beziehung bringt U zur Prüfung der Zuweisung`() = relation(true)

    private fun relation(read: Boolean) {
        val start = """{"stepId":"anlegen","type":"APPLY_COMMAND","commandType":"CREATE_RELATION","fields":{
            "relationTypeId":$unitType,"sourceId":${own("\$id")},"targetId":${own("ziel")}}},"""
        for (retry in listOf(false, true)) {
            ProzessUrheberFixture(url, "einheit-$read-$retry", archive.archive(), paket(start, read = read)).use { test ->
                val old = test.unit(test.x, "alt")
                val new = test.unit(test.x, "berichte")
                val member = test.member(test.x, null, old, mapOf("ziel" to new.toString()))
                test.relate(test.v, member, PERSON_LINK, test.person)
                test.clearObstacle(member, retry) { test.unrelate(test.u, member, UNIT_LINK) }
                test.outcome(member, read)
                assertEquals(listOf(new), test.targets(member, UNIT_LINK))
            }
        }
    }

    /** @spec SEC-53 (p) Ereignis von U mit der Korrelation der Instanz */
    @Test
    fun `U beendet das Warten und erhält die Rolle nicht`() = event(true)

    /** @spec SEC-53 (p) Gegenprobe mit X als Urheber des Ereignisses */
    @Test
    fun `X beendet das Warten und U erhält die Rolle`() = event(false)

    private fun event(own: Boolean) {
        val wait = """{"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
            "change":"UPDATED","timeoutSeconds":"3600"},"""
        ProzessUrheberFixture(url, "ereignis-$own", archive.archive(), paket(wait)).use { test ->
            val other = test.unit(test.x, "vorher")
            val member = test.start()
            test.drain()
            assertEquals(test.v.correlationId, test.waiting(PROCESS, member))
            assertEquals(setOf("v"), test.instanceActors(PROCESS, member))
            val author = if (own) test.u else test.x
            test.write(author.copy(correlationId = test.v.correlationId), UNIT, other, "name", "nachher")
            test.processEvents()
            test.outcome(member, own)
            assertEquals(setOf("v", author.principalId), test.instanceActors(PROCESS, member))
        }
    }

    private fun ProzessUrheberFixture.start(): UUID {
        val entry = member(x, null, null)
        relate(v, entry, PERSON_LINK, person)
        return entry
    }

    private fun ProzessUrheberFixture.clearObstacle(member: UUID, retry: Boolean, change: () -> Unit) {
        assertEquals(listOf("RUNNING" to 0L), instances(PROCESS, member))
        if (retry) {
            step()
            assertEquals(listOf("RUNNING" to 1L), instances(PROCESS, member))
        }
        change()
        if (retry) afterBackoff()
    }

    private fun ProzessUrheberFixture.outcome(member: UUID, rejected: Boolean) {
        drain()
        if (rejected) {
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), audits("ROLE_ASSIGNMENT_CHANGE"))
            assertEquals(listOf("FAILED" to 1L), instances(PROCESS, member))
            assertEquals(emptyList<UUID>(), assigned())
        } else {
            assertEquals(listOf("COMPLETED"), instances(PROCESS, member).map { it.first })
            assertEquals(listOf(person), assigned())
            assertEquals(listOf("EXECUTED" to null), audits("ROLE_ASSIGNMENT_CHANGE"))
            assertEquals(setOf("v", "x"), assignmentActors(person))
        }
    }

    private companion object {
        const val PROCESS = "hindernis"
        const val unitType = """{"op":"literal","type":"TEXT","value":"$UNIT_LINK"}"""

        fun own(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""

        fun path(name: String, link: String) =
            """{"op":"attr","source":"resource","name":"$name","path":["$link"]}"""

        val rule = """{"ruleId":"teilen","typeId":"$MEMBER","when":{"op":"eq","args":[{"op":"div","args":[
            {"op":"literal","type":"INTEGER","value":"1"},${path("x_teiler", PERSON_LINK)}]},
            {"op":"literal","type":"INTEGER","value":"1"}]},"effect":{"kind":"DECIDE","decision":"JA",
            "explanation":"Quotient ist eins"}}"""

        fun withResult() = paket("""{"stepId":"teilen","type":"EVALUATE_RULE","ruleId":"teilen"},""", rule,
            result = true)

        fun paket(start: String, rules: String = "", read: Boolean = false, result: Boolean = false): ByteArray {
            val person = path("\$id", PERSON_LINK)
            val chosen = when {
                result -> """{"op":"if","args":[{"op":"result","stepId":"teilen"},$person,${own("ziel")}]}"""
                read -> """{"op":"if","args":[{"op":"eq","args":[${path("name", UNIT_LINK)},
                    {"op":"literal","type":"TEXT","value":"berichte"}]},$person,${own("ziel")}]}"""
                else -> person
            }
            return """{"formatVersion":"1","packageId":"hindernis","version":"1",
                "schemaRefs":["$MEMBER","$UNIT","identity"],"rules":[$rules],
                "processes":[{"id":"$PROCESS","trigger":{"eventType":"RelationChanged.v2","relationTypeId":"$PERSON_LINK",
                  "change":"CREATED"},"steps":[$start
                  {"stepId":"geben","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                  "identityId":$chosen,"roleId":{"op":"literal","type":"UUID","value":"$ROLE"}}}]}]}""".toByteArray()
        }
    }
}
