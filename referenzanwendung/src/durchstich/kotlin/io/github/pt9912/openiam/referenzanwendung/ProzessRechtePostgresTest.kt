package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Assignment
import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Audit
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
 * Zuweisungsschranke und Entzug am Prozessbefehl gegen PostgreSQL mit aktivem Modell (LH-FA-50 g) und h)): Die
 * Verarbeitung weist der Identität eines fremden Auslösers die Rolle zu und keiner Identität der auslösenden Person;
 * sie beendet eine fremde Zuweisung und keine, deren Ende ein Verbot gegen die auslösende Person aufhebt. Zuweisungs-
 * und Entzugsfall prüfen Zuweisung, Relation `role_assignment`, `RoleAssignmentChanged.v1`, Audit, Instanz, Meldung an
 * den Sollzustand und `assignmentRevision`. Die Wiederholung läuft denselben Schritt mit derselben `commandId` erneut
 * und vergleicht den ganzen Stand samt Meldungen; der Rollback prüft alles außer der Meldung, die dort scheitert. Die
 * Erlaubnis prüft den Ausgang des Beendens.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessRechtePostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_rechte", ProzessRechteFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("prozess-rechte-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    private fun fixture(
        name: String, forbidden: String = Basiskomposition.REPORTS_READ, hold: Boolean = false,
        independentlyCreatedIdentity: Boolean = false,
    ) = ProzessRechteFixture(url, name, archive.archive(), forbidden, hold,
        independentlyCreatedIdentity = independentlyCreatedIdentity)

    /** @spec SPEC-401 Nr. 2 Zuweisungsschranke */
    @Test
    fun `die Verarbeitung weist einer fremden Identitaet die Rolle zu, der eigenen nicht`() {
        fixture("prozess-zuweisung").use { test ->
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.drain()
            val allowed = test.state()
            assertEquals(listOf(Assignment(other, "ACTIVE", null, "RULE")), allowed.assignments)
            assertEquals(listOf(other), allowed.relations)
            assertEquals(1, allowed.events.size)
            assertEquals(listOf(Audit("EXECUTED", null, "CREATE")), allowed.audits)
            assertEquals(listOf(listOf(other)), test.reported)
            assertEquals(1L, allowed.revisions[other])

            test.move(test.operatorContext, test.own, "berichte", "eigene-abteilung")
            test.drain()
            val rejected = test.state()
            assertEquals(allowed.assignments, rejected.assignments)
            assertEquals(allowed.relations, rejected.relations)
            assertEquals(allowed.events, rejected.events)
            assertEquals(listOf(listOf(other)), test.reported)
            assertEquals(Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "CREATE"), rejected.audits.last())
            val instance = rejected.instances.single { it.subject == test.own }
            assertEquals(listOf("rolle_bei_aenderung", "FAILED", 1L), listOf(instance.definition, instance.status,
                instance.attempts))
            assertEquals(null, rejected.revisions[test.own], "die Abweisung rollt assignmentRevision zurück")
        }
    }

    /**
     * Der Principal `operator` legt eine Identität der Abteilung `berichte` an, solange ihm die Identität `own` einer
     * anderen Person zugeordnet ist; vor dem Schritt wird er der neuen Identität zugeordnet. Die beim Auslösen
     * festgehaltene Person ist nicht die der Identität, die heutige ist es: Das Zuweisen endet mit
     * `OWN_ADVANTAGE_REJECTED`, Instanz `FAILED` nach einem Versuch, Audit `REJECTED`, ohne Zuweisung, Relation,
     * Ereignis, Meldung und `assignmentRevision`.
     *
     * @spec SPEC-309 Nr. 3 h) heute zur Person eines auslösenden Urhebers
     * @spec SPEC-348 Nr. 5 Person der heutigen Zuordnung des Urhebers
     */
    @Test
    fun `die Verarbeitung weist keine Rolle zu, wenn der Urheber nach dem Ausloesen der Identitaet zugeordnet ist`() {
        fixture("prozess-zuordnung-gewechselt").use { test ->
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.relinkOperator(other)
            test.drain()
            val rejected = test.state()
            assertEquals(emptyList<Assignment>(), rejected.assignments)
            assertEquals(emptyList<UUID>(), rejected.relations)
            assertEquals(emptyList<String>(), rejected.events)
            assertEquals(emptyList<List<UUID>>(), test.reported)
            assertEquals(listOf(Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "CREATE")), rejected.audits)
            val instance = rejected.instances.single { it.subject == other }
            assertEquals(listOf("rolle_bei_anlage", "FAILED", 1L), listOf(instance.definition, instance.status,
                instance.attempts))
            assertEquals(null, rejected.revisions[other], "die Abweisung rollt assignmentRevision zurück")
        }
    }

    /** @spec SPEC-402 Nr. 7 k) Die spätere fremde Änderung erhält die Urheber der Anlage. */
    @Test
    fun `eine fremde Fortschreibung erhält den Schutz der zuvor selbst angelegten Identität`() {
        fixture("prozess-anlageursache").use { test ->
            val before = test.state()
            val anchor = test.standCause(StandKey.Position("identity", test.own))
            test.move(test.otherContext, test.own, "berichte", "fremde-abteilung")
            test.drain()
            val after = test.state()
            assertEquals(before.assignments, after.assignments)
            assertEquals(before.relations, after.relations)
            assertEquals(before.events, after.events)
            assertEquals(before.revisions, after.revisions)
            assertEquals(emptyList<List<UUID>>(), test.reported)
            assertEquals(listOf(Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "CREATE")), after.audits - before.audits)
            val instance = after.instances.single { it.subject == test.own }
            assertEquals("FAILED", instance.status)
            assertEquals(1L, instance.attempts)
            assertEquals(anchor, test.standCause(StandKey.Position("identity", test.own)))
        }
    }

    /** @spec SPEC-386 Nr. 7 b) Ende einer Zuweisung */
    @Test
    fun `die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt`() {
        fixture("prozess-entzug", independentlyCreatedIdentity = true).use { test ->
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.move(test.otherContext, test.own, "berichte", "fremde-abteilung")
            test.drain()
            val assigned = test.state()
            assertEquals(setOf(other, test.own), assigned.assignments.map { it.identity }.toSet())
            assertTrue(assigned.assignments.all { it.state == "ACTIVE" })

            test.move(test.operatorContext, other, "vertrieb", "entzug-fremd")
            test.drain()
            val ended = test.state()
            assertEquals(setOf(Assignment(other, "ENDED", "REVOKED", "RULE"), Assignment(test.own, "ACTIVE", null, "RULE")),
                ended.assignments.toSet())
            assertEquals(listOf(test.own), ended.relations)
            assertEquals(Audit("EXECUTED", null, "END"), ended.audits.last())
            assertEquals(assigned.events.size + 1, ended.events.size)
            assertEquals(setOf(listOf(other), listOf(test.own)), test.reported.take(2).toSet())
            assertEquals(listOf(listOf(other)), test.reported.drop(2))
            assertEquals(checkNotNull(assigned.revisions[other]) + 1, ended.revisions[other])

            test.move(test.operatorContext, test.own, "vertrieb", "entzug-eigen")
            test.drain()
            val rejected = test.state()
            assertEquals(ended.assignments, rejected.assignments)
            assertEquals(ended.relations, rejected.relations)
            assertEquals(ended.events, rejected.events)
            assertEquals(Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "END"), rejected.audits.last())
            val own = rejected.instances.filter { it.subject == test.own }
            assertEquals(listOf("COMPLETED", "FAILED"), own.map { it.status }.sorted())
            assertEquals(1L, own.single { it.status == "FAILED" }.attempts, "ohne Wiederholung")
            assertEquals(ended.revisions, rejected.revisions)
            assertEquals(3, test.reported.size)
        }
    }

    /** @spec SPEC-386 Nr. 7 b) Erlaubnis am Berechtigungsnamen */
    @Test
    fun `eine Erlaubnis mit dem Berechtigungsnamen der Rolle ist kein Verbot, die eigene Zuweisung endet`() {
        fixture("prozess-erlaubnis", forbidden = "reports.export", independentlyCreatedIdentity = true).use { test ->
            test.move(test.otherContext, test.own, "berichte", "fremde-abteilung")
            test.drain()
            assertEquals(listOf(Assignment(test.own, "ACTIVE", null, "RULE")), test.state().assignments)

            test.move(test.operatorContext, test.own, "vertrieb", "entzug-eigen")
            test.drain()
            val ended = test.state()
            assertEquals(listOf(Assignment(test.own, "ENDED", "REVOKED", "RULE")), ended.assignments)
            assertEquals(Audit("EXECUTED", null, "END"), ended.audits.last())
            assertTrue(ended.instances.all { it.status == "COMPLETED" })
        }
    }

    /** @spec SPEC-443 Nr. 6 a) Wiederholung einer Zuweisung und eines Entzugs */
    @Test
    fun `derselbe Schritt mit derselben commandId hat keine zweite Wirkung`() {
        fixture("prozess-wiederholung", hold = true).use { test ->
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.drain()
            val assigned = test.state()
            assertEquals(listOf(Assignment(other, "ACTIVE", null, "RULE")), assigned.assignments)
            assertEquals(1L, assigned.revisions[other])

            test.repeat("rolle_bei_anlage", other, "assign")
            assertEquals(assigned, test.state())
            assertEquals(listOf(listOf(other)), test.reported)

            test.move(test.operatorContext, other, "vertrieb", "entzug")
            test.drain()
            val ended = test.state()
            assertEquals(listOf(Assignment(other, "ENDED", "REVOKED", "RULE")), ended.assignments)
            assertEquals(2L, ended.revisions[other])

            test.repeat("rolle_bei_aenderung", other, "revoke")
            assertEquals(ended, test.state())
            assertEquals(listOf(listOf(other), listOf(other)), test.reported)
        }
    }

    /** @spec SPEC-441 Nr. 2 a) und c) Rollback nach Fehler des Zuweisungsteilnehmers */
    @Test
    fun `ein scheiternder Mitschreiber rollt Zuweisung, Relation, Revision, Ereignis und Audit zurueck`() {
        fixture("prozess-rollback").use { test ->
            test.failNext = true
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.drain()
            val failed = test.state()
            assertEquals(emptyList<Assignment>(), failed.assignments)
            assertEquals(emptyList<UUID>(), failed.relations)
            assertEquals(emptyList<String>(), failed.events)
            assertEquals(emptyList<Audit>(), failed.audits)
            assertEquals(null, failed.revisions[other])
            assertEquals("RUNNING", failed.instances.single().status)

            test.advance()
            test.drain()
            val done = test.state()
            assertEquals(listOf(Assignment(other, "ACTIVE", null, "RULE")), done.assignments)
            assertEquals(listOf(other), done.relations)
            assertEquals(1, done.events.size)
            assertEquals(1L, done.revisions[other])
        }
    }
}
