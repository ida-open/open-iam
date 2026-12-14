package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_VALUE
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/**
 * Hintergrundverarbeitung unter einem aktiven Modell ohne Erlaubnis für sie, über die Basiskomposition und PostgreSQL
 * (LH-FA-50 „Boundary (Hintergrundverarbeitung)“). Die Zuweisung meldet an einen Teilnehmer im Speicher statt an den
 * `DesiredStateRecorder`; mit diesem scheitert jede Prozess-Zuweisung der Rolle an einer `ClassCastException`, und die
 * Instanz bleibt `RUNNING` (slice-246). Der Prozess legt allein die Relation `role_assignment` einer Zuweisung an,
 * keine Beziehung des Objektmodells. Der Befehl der auslösenden Person setzt `x_department` einer Identität. Der erste
 * Schritt schreibt deren `x_display_name` zurück; aus dem Ereignis dieses Rückschreibens startet der Prozess, der die
 * Rolle `team` zuweist. Der zweite Schritt schreibt `summary` des Prüfobjekts zurück, das auf die Identität zeigt. Die
 * Fälle führen Prozessschritte und Neuberechnung in fester Reihenfolge aus, sodass die Instanz aus dem Ereignis des
 * Befehls vor dem ersten Rückschreiben endet.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MutationRightsBackgroundPostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("mutation_rights_background", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("mutation-rights-background-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * Der Handelnde setzt `x_department` der zweiten Identität. Beide Rückschreiben und die Zuweisung wirken, denn
     * keines gibt ihm ein Recht; das Ereignis jedes Rückschreibens trägt ihn als Urheber.
     *
     * @spec SPEC-386 Nr. 8 b) bis d) Urheber über mehrere Schritte
     */
    @Test
    fun `Neuberechnung und Prozess wirken nach zwei Schritten zugunsten einer anderen Person`() {
        fixture("background-other").use { test ->
            val probes = test.prepareBackground()
            val other = test.otherIdentity
            test.updateIdentity(other, "x_department", TEAM_VALUE, "abteilung-fremd", test.context)
            test.drainProcesses()
            assertEquals(listOf("COMPLETED"), test.instances(other))
            assertEquals(emptyList<Any>(), test.teamAssignments())

            val beforeFirst = holdings(test)
            assertEquals(mapOf(other to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            val afterFirst = holdings(test)
            assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.calculated("identity", other, "x_display_name"))
            assertStepWritten(test, beforeFirst, afterFirst)

            test.drainProcesses()
            assertEquals(listOf(Triple(other, "ACTIVE", "RULE")), test.teamAssignments())
            assertEquals(listOf(other), test.teamRelations())
            assertEquals(listOf(listOf(other)), test.reported)
            assertEquals(listOf("EXECUTED" to null), test.audit("ROLE_ASSIGNMENT_CHANGE"))
            assertEquals(listOf("COMPLETED", "COMPLETED"), test.instances(other))

            val beforeSecond = holdings(test)
            assertEquals(mapOf(probes.foreign to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            val afterSecond = holdings(test)
            assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.summary(probes.foreign))
            assertTrue((afterSecond.outbox - beforeSecond.outbox).isNotEmpty())
            assertTrue("operator" in test.eventActors(afterSecond.outbox - beforeSecond.outbox))
            assertEquals(List(3) { "EXECUTED" to null }, test.audit("OBJECT_UPDATE"))
        }
    }

    /**
     * Der Handelnde setzt sein eigenes `x_department`. Der erste Schritt gibt ihm kein Recht, denn er trägt
     * `probe:team` nicht; den Prozessbefehl aus dem Ereignis dieses Rückschreibens weist die Zuweisungsschranke ab.
     * Danach weist der Prozess aus einer Änderung der anderen Person ihm die Rolle zu. Der zweite Schritt trägt seine
     * Urheber, und `summary` gleich [TEAM_VALUE] gibt ihm mit der Rolle das Leserecht am Prüfobjekt: Die Prüfung weist
     * das Rückschreiben ab, `summary` wird unbestimmt, mit Vermerk und Audit `REJECTED`.
     *
     * @spec SPEC-386 Nr. 8 und Nr. 9 a) Eigener Vorteil und unbestimmter Wert
     */
    @Test
    fun `Rückschreiben und Prozessbefehl zugunsten der auslösenden Person werden nach zwei Schritten abgewiesen`() {
        fixture("background-own").use { test ->
            val probes = test.prepareBackground()
            val own = test.actorIdentity
            test.updateIdentity(own, "x_department", TEAM_VALUE, "abteilung-eigen", test.context)
            test.drainProcesses()
            assertEquals(listOf("COMPLETED"), test.instances(own))

            val beforeFirst = holdings(test)
            assertEquals(mapOf(own to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            val afterFirst = holdings(test)
            assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.calculated("identity", own, "x_display_name"))
            assertStepWritten(test, beforeFirst, afterFirst)

            test.drainProcesses()
            assertEquals(emptyList<Any>(), test.teamAssignments())
            assertEquals(emptyList<UUID>(), test.teamRelations())
            assertEquals(emptyList<List<UUID>>(), test.reported)
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audit("ROLE_ASSIGNMENT_CHANGE"))
            assertEquals(listOf("COMPLETED", "FAILED"), test.instances(own))

            val otherPerson = test.contextOf(MutationRightsFixture.OTHER_PRINCIPAL)
            test.updateIdentity(own, "x_given_name", "anders", "anstoss-fremd", otherPerson)
            test.drainProcesses()
            assertEquals(listOf(Triple(own, "ACTIVE", "RULE")), test.teamAssignments())
            assertEquals(listOf(own), test.teamRelations())
            assertEquals(listOf(listOf(own)), test.reported)
            assertEquals(listOf("EXECUTED" to null, "REJECTED" to "OWN_ADVANTAGE_REJECTED"),
                test.audit("ROLE_ASSIGNMENT_CHANGE").sortedBy { it.first })

            val beforeSecond = holdings(test)
            assertEquals(mapOf(probes.own to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            val afterSecond = holdings(test)
            assertEquals(UndeterminedValue to true, test.summary(probes.own))
            assertEquals(List(3) { "EXECUTED" to null } + ("REJECTED" to "OWN_ADVANTAGE_REJECTED"),
                test.audit("OBJECT_UPDATE").sortedBy { it.first })
            assertTrue((afterSecond.jobs - beforeSecond.jobs).isEmpty())
        }
    }

    /**
     * Das erste Rückschreiben legt den Auftrag des zweiten Schritts an und schreibt ein Ereignis, das den Handelnden
     * als Urheber trägt.
     */
    private fun assertStepWritten(
        test: MutationRightsFixture, before: MutationRightsFixture.Holdings, after: MutationRightsFixture.Holdings,
    ) {
        assertTrue((after.jobs - before.jobs).isNotEmpty())
        val events = after.outbox - before.outbox
        assertTrue(events.isNotEmpty())
        assertTrue("operator" in test.eventActors(events))
    }

    private fun holdings(test: MutationRightsFixture) = test.holdingsOf(emptyList(), emptyList())

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())
}
