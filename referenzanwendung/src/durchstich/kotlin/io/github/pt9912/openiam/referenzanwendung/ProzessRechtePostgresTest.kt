package io.github.pt9912.openiam.referenzanwendung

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
 * sie beendet eine fremde Zuweisung und keine, deren Ende ein Verbot gegen die auslösende Person aufhebt. Je Fall
 * Zuweisung, Relation `role_assignment`, `RoleAssignmentChanged.v1`, Audit, Instanz, Meldung an den Sollzustand und
 * `assignmentRevision`.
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

    private fun fixture(name: String) = ProzessRechteFixture(url, name, archive.archive())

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

    @Test
    fun `die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt`() {
        fixture("prozess-entzug").use { test ->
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
        }
    }

    @Test
    fun `eine wiederholte Zuweisung und ein wiederholter Entzug haben keine zweite Wirkung`() {
        fixture("prozess-wiederholung").use { test ->
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.drain()
            val assigned = test.state()
            test.rename(test.operatorContext, other, "Ada", "erneut-berichte")
            test.drain()
            val repeated = test.state()
            assertEquals(assigned.assignments, repeated.assignments)
            assertEquals(assigned.events, repeated.events)
            assertEquals(assigned.audits, repeated.audits)
            assertEquals(listOf("rolle_bei_aenderung" to "COMPLETED", "rolle_bei_anlage" to "COMPLETED"),
                repeated.instances.map { it.definition to it.status })

            test.move(test.operatorContext, other, "vertrieb", "entzug")
            test.drain()
            test.move(test.operatorContext, other, "einkauf", "entzug-erneut")
            test.drain()
            val ended = test.state()
            assertEquals(listOf(Assignment(other, "ENDED", "REVOKED", "RULE")), ended.assignments)
            assertEquals(2, ended.events.size)
            assertEquals(emptyList<UUID>(), ended.relations)
            assertEquals(listOf("EXECUTED" to "CREATE", "EXECUTED" to "END"), ended.audits.map { it.outcome to it.transition })
            assertEquals(4, ended.instances.count { it.status == "COMPLETED" })
        }
    }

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
