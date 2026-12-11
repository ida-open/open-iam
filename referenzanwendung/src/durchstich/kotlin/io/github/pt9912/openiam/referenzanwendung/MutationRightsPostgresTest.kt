package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.OTHER_LINK
import java.nio.file.Path
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Objekt- und Relationsbefehle und Modellwechsel über die produktive Komposition und PostgreSQL. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MutationRightsPostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("mutation_rights", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("mutation-rights-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    @Test
    fun `gültiger Befehl schreibt Wert und eingebettete Relation im selben Versuch`() {
        fixture("rights-allowed").use { test ->
            test.activate("1", false)
            test.installCalculation()
            val before = test.state()
            val command = test.update()
            val result = test.app.commands.update(test.context, command)
            val after = test.state()
            assertEquals(2L, result.version)
            assertEquals(before.revision + 1, after.revision)
            assertNotNull(after.relation)
            assertEquals(LINK, after.relation?.relationTypeId)
            assertEquals(1L, after.relation?.version)
            assertNotNull(after.command)
            assertTrue((after.jobs - before.jobs).isNotEmpty())
            assertTrue((after.outbox - before.outbox).isNotEmpty())
            assertNull(after.value?.properties?.get("summary"))
            assertEquals(result, test.app.commands.update(test.context, command))
            assertEquals(after, test.state())
            assertEquals("EXECUTED", test.outcome())
        }
    }

    @Test
    fun `fachlich abgewiesener Befehl hinterlässt genau sein Abweisungsaudit`() {
        fixture("rights-denied").use { test ->
            test.activate("1", true)
            test.installCalculation()
            val before = test.state()
            val error = assertThrows<BlfException> { test.app.commands.update(test.context, test.update()) }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, error.code)
            assertEquals(before, test.state())
            assertNull(before.relation)
            assertNull(before.command)
            assertEquals("REJECTED", test.outcome())
        }
    }

    @Test
    fun `Modellwechsel zwischen Vorbereitung und Sperre wiederholt den Befehl mit neuer Sperrwahl`() {
        fixture("rights-model-switch").use { test ->
            test.activate("1", null)
            test.installCalculation()
            val candidate = test.submit("2", false)
            val probe = MutationRightsLockProbe { if (it == 0) test.activate(candidate) }
            val before = test.state()
            test.replica(probe).use { writer ->
                assertEquals(2L, writer.commands.update(test.context, test.update()).version)
            }
            assertEquals(listOf("SHARED", "ADVANCE"), probe.modes)
            val after = test.state()
            assertEquals(before.revision + 2, after.revision)
            assertNotNull(after.relation)
            assertTrue((after.jobs - before.jobs).isNotEmpty())
            assertTrue((after.outbox - before.outbox).isNotEmpty())
            assertNotNull(after.command)
            assertEquals("EXECUTED", test.outcome())
        }
    }

    @Test
    fun `Aktivierung eines Regelpakets zwischen Vorbereitung und Sperre wiederholt den Befehl`() {
        fixture("rights-rule-switch").use { test ->
            test.activate("1", false)
            val probe = MutationRightsLockProbe { if (it == 0) test.installCalculation() }
            val before = test.state()
            test.replica(probe).use { writer ->
                assertEquals(2L, writer.commands.update(test.context, test.update()).version)
            }
            assertEquals(listOf("ADVANCE", "ADVANCE"), probe.modes)
            val after = test.state()
            assertEquals(before.revision + 2, after.revision)
            assertNotNull(after.relation)
            assertTrue((after.jobs - before.jobs).isNotEmpty())
            assertTrue((after.outbox - before.outbox).isNotEmpty())
            assertEquals("EXECUTED", test.outcome())
        }
    }

    /** Ein in der Änderung angelegtes Objekt zählt nicht als Gegenstand eines Vorteils (SPEC-386 Nr. 4 e) Satz 1). */
    @Test
    fun `Anlegen mit eingebetteter Relation, das allein am neuen Objekt ein Recht gibt, gelingt`() {
        fixture("rights-create").use { test ->
            test.activate(test.submit("1", null, plainRead = true))
            test.installCalculation()
            val before = test.state()
            val count = test.probeObjects()
            val result = test.app.commands.create(test.context, test.createLinked())
            assertEquals(listOf(LINK), result.relations.map { it.relationTypeId })
            assertEquals(count + 1, test.probeObjects())
            val after = test.state()
            assertEquals(before.revision + 1, after.revision)
            assertTrue((after.jobs - before.jobs).isNotEmpty())
            assertTrue((after.outbox - before.outbox).isNotEmpty())
            assertNotNull(test.createCommand())
            assertEquals("EXECUTED", test.createOutcome(result.objectId))
        }
    }

    @Test
    fun `wiederholter Standwechsel endet an der Versuchsschranke ohne Fachschreibvorgang`() {
        fixture("rights-attempts").use { test ->
            test.activate("1", null)
            val limit = ObjectComponent.TRANSACTION_MAX_ATTEMPTS
            val candidates = (2..limit + 1).map { test.submit(it.toString(), false) }
            val probe = MutationRightsLockProbe { test.activate(candidates[it]) }
            val before = test.state()
            test.replica(probe).use { writer ->
                val error = assertThrows<BlfException> { writer.commands.update(test.context, test.update()) }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
            }
            assertEquals(listOf("SHARED") + List(limit - 1) { "ADVANCE" }, probe.modes)
            assertEquals(before.copy(revision = before.revision + limit), test.state())
            assertNull(test.outcome())
        }
    }

    @Test
    fun `Rückschreiben führt den offenen Urheber allein der gelesenen Kante`() {
        fixture("rights-inputs").use { test ->
            test.activate("1", false)
            test.installCalculation()
            test.app.commands.update(test.context, test.update())
            test.addOpenEdgeCauses()
            val before = test.state()
            assertEquals(JobOutcome.COMPLETED, test.calculate())
            val after = test.state()
            assertEquals(TypedValue.Text("nachher"), after.value?.properties?.get("summary"))
            val authors = test.eventActors(after.outbox - before.outbox)
            assertTrue(MutationRightsFixture.READ_AUTHOR in authors)
            assertFalse(MutationRightsFixture.OTHER_AUTHOR in authors)
        }
    }

    /** Ein bestehendes Objekt hinter dem angelegten zählt als Gegenstand (SPEC-386 Nr. 4 d), e)). */
    @Test
    fun `Anlegen mit Relationen, das über das neue Objekt ein Recht an einer Identität gibt, wird abgewiesen`() {
        fixture("rights-group").use { test ->
            test.activate(test.submit("1", null, group = true))
            test.installCalculation()
            val before = test.state()
            val count = test.probeObjects()
            val failure = assertThrows<BlfException> { test.app.commands.create(test.context, test.createGroup()) }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, failure.code)
            assertEquals(count, test.probeObjects())
            assertEquals(before, test.state())
            assertNull(test.createCommand())
            assertEquals("OWN_ADVANTAGE_REJECTED", test.createRejection())
        }
    }

    /** Erste Bestimmung aus der Anlage mit allein deren Urhebern zählt das Objekt als angelegt (Nr. 4 e) Satz 2). */
    @Test
    fun `Rückschreiben der Erstbestimmung aus der Anlage gibt das Recht am neuen Objekt`() {
        fixture("rights-first").use { test ->
            test.activate("1", true)
            test.installCalculation()
            val created = test.app.commands.create(test.context, test.createLinked())
            assertEquals(setOf(JobOutcome.COMPLETED), test.calculateAll()[created.objectId]?.toSet())
            assertEquals(TypedValue.Text("nachher") to false, test.summary(created.objectId))
        }
    }

    @Test
    fun `Rückschreiben führt den offenen Urheber allein des gelesenen Endobjekts`() {
        fixture("rights-end").use { test ->
            test.activate("1", false)
            test.installCalculation()
            test.app.commands.update(test.context, test.update())
            test.addOpenEndCauses()
            val before = test.state()
            assertEquals(JobOutcome.COMPLETED, test.calculate())
            val after = test.state()
            assertEquals(TypedValue.Text("nachher"), after.value?.properties?.get("summary"))
            val authors = test.eventActors(after.outbox - before.outbox)
            assertTrue(MutationRightsFixture.READ_END_AUTHOR in authors)
            assertFalse(MutationRightsFixture.OTHER_AUTHOR in authors)
        }
    }

    /** Eine Relation an eine andere Identität gibt dem Handelnden über die Leseregel nichts (SPEC-386 Nr. 4 d)). */
    @Test
    fun `Anlegen einer Relation an eine andere Identität gelingt mit Auftrag, Outbox und Audit`() {
        fixture("relation-create").use { test ->
            test.activate(test.submit("1", null, plainRead = true))
            test.installCalculation()
            val edge = listOf(Triple(LINK, test.probe, test.otherIdentity))
            val before = test.holdings(listOf(test.probe), edge)
            val result = test.createRelation(LINK, test.probe, test.otherIdentity)
            val after = test.holdings(listOf(test.probe), edge)
            assertNull(before.relations.single())
            assertEquals(result.relationId, after.relations.single()?.relationId)
            assertChanged(before, after)
            assertEquals(listOf("EXECUTED" to null), test.audit("RELATION_CREATE"))
        }
    }

    /** Die Leseregel über [LINK] gibt dem Handelnden mit der Relation an sich ein Recht (SPEC-386 Nr. 4, Nr. 5). */
    @Test
    fun `Anlegen einer Relation an die eigene Identität wird ohne Zustandsänderung abgewiesen`() {
        fixture("relation-create-own").use { test ->
            test.activate(test.submit("1", null, plainRead = true))
            test.installCalculation()
            val edge = listOf(Triple(LINK, test.probe, test.actorIdentity))
            val before = test.holdings(listOf(test.probe), edge)
            val error = assertThrows<BlfException> { test.createRelation(LINK, test.probe, test.actorIdentity) }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, error.code)
            assertEquals(before, test.holdings(listOf(test.probe), edge))
            assertNull(before.relations.single())
            assertNull(before.command)
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audit("RELATION_CREATE"))
        }
    }

    /** Das Verbot über [LINK] trifft eine andere Identität; ihr Entfallen ist kein Vorteil des Handelnden. */
    @Test
    fun `Entfernen einer Relation an eine andere Identität gelingt mit Auftrag, Outbox und Audit`() {
        fixture("relation-delete").use { test ->
            test.activate(test.submit("1", null, prohibitions = true))
            test.installCalculation()
            val relation = test.seedRelation(LINK, test.probe, test.otherIdentity)
            val edge = listOf(Triple(LINK, test.probe, test.otherIdentity))
            val before = test.holdings(listOf(test.probe), edge)
            assertEquals(2L, test.deleteRelation(relation).version)
            val after = test.holdings(listOf(test.probe), edge)
            assertEquals(relation, before.relations.single())
            assertNull(after.relations.single())
            assertEquals(before.objects, after.objects)
            assertChanged(before, after)
            assertEquals(listOf("EXECUTED" to null), test.audit("RELATION_DELETE"))
        }
    }

    /** Ohne die Relation entfällt das Verbot, das Objekt zu lesen, für den Handelnden (SPEC-386 Nr. 4). */
    @Test
    fun `Entfernen einer Relation, das ein Verbot des Handelnden entfallen lässt, wird abgewiesen`() {
        fixture("relation-delete-own").use { test ->
            test.activate(test.submit("1", null, prohibitions = true))
            test.installCalculation()
            val relation = test.seedRelation(LINK, test.probe, test.actorIdentity)
            val edge = listOf(Triple(LINK, test.probe, test.actorIdentity))
            val before = test.holdings(listOf(test.probe), edge)
            val error = assertThrows<BlfException> { test.deleteRelation(relation) }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, error.code)
            assertEquals(before, test.holdings(listOf(test.probe), edge))
            assertEquals(relation, before.relations.single())
            assertNull(before.command)
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audit("RELATION_DELETE"))
        }
    }

    /**
     * Das gelöschte Objekt zeigt über [LINK] auf die zweite Identität; das Verbot über [LINK] trifft sie, nicht den
     * Handelnden. Einen Auftrag belegt der Fall nicht: Ein anderes Objekt liest das gelöschte allein über eine
     * eingehende Relation, und eine solche weist das Löschen mit `OBJECT_REFERENCED` ab (SPEC-125).
     */
    @Test
    fun `Löschen eines Objekts ohne Weg zum Handelnden gelingt mit Relation, Outbox und Audit`() {
        fixture("object-delete").use { test ->
            test.activate(test.submit("1", null, prohibitions = true))
            test.installCalculation()
            val removed = test.seedProbe("weg")
            test.seedRelation(LINK, removed, test.otherIdentity)
            val edge = listOf(Triple(LINK, removed, test.otherIdentity))
            val before = test.holdings(listOf(removed), edge)
            assertEquals(2L, test.deleteProbe(removed).version)
            val after = test.holdings(listOf(removed), edge)
            assertNotNull(before.objects.single())
            assertNotNull(before.relations.single())
            assertNull(after.objects.single())
            assertNull(after.relations.single())
            assertChanged(before, after, jobs = false)
            assertEquals(listOf("EXECUTED" to null), test.audit("OBJECT_DELETE"))
            assertEquals(listOf("EXECUTED" to null), test.audit("RELATION_DELETE"))
        }
    }

    /**
     * Das gelöschte Objekt zeigt über [LINK] auf die zweite Identität und über [OTHER_LINK] auf den Handelnden; mit ihm
     * entfällt das Verbot, die zweite Identität zu ändern (SPEC-386 Nr. 4 d)).
     */
    @Test
    fun `Löschen eines Objekts, das ein Verbot des Handelnden trägt, wird abgewiesen`() {
        fixture("object-delete-own").use { test ->
            test.activate(test.submit("1", null, prohibitions = true))
            test.installCalculation()
            val group = test.seedProbe("gruppe")
            test.seedRelation(LINK, group, test.otherIdentity)
            test.seedRelation(OTHER_LINK, group, test.actorIdentity)
            val edges = listOf(Triple(LINK, group, test.otherIdentity), Triple(OTHER_LINK, group, test.actorIdentity))
            val before = test.holdings(listOf(group), edges)
            val error = assertThrows<BlfException> { test.deleteProbe(group) }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, error.code)
            assertEquals(before, test.holdings(listOf(group), edges))
            assertNotNull(before.objects.single())
            assertTrue(before.relations.all { it != null })
            assertNull(before.command)
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audit("OBJECT_DELETE"))
        }
    }

    /**
     * Erhöhter Rechtezähler (`ADVANCE`), neue Outbox-Einträge, mit [jobs] neue Aufträge, und die Aufzeichnung des
     * Befehls.
     */
    private fun assertChanged(
        before: MutationRightsFixture.Holdings, after: MutationRightsFixture.Holdings, jobs: Boolean = true,
    ) {
        assertEquals(before.revision + 1, after.revision)
        if (jobs) assertTrue((after.jobs - before.jobs).isNotEmpty())
        assertTrue((after.outbox - before.outbox).isNotEmpty())
        assertNull(before.command)
        assertNotNull(after.command)
    }

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())
}
