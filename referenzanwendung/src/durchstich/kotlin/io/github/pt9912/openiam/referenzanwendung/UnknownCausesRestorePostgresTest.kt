package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.BLOCKER_TYPE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.FREE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LOCKED
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.PLANNED
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.RESTORE_ATTRIBUTES
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.RESTORE_BLOCKER
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.RESTORE_TYPE
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Neuberechnung nach einer beim Start aus der Ablage angewendeten Löschung, über die Basiskomposition und PostgreSQL.
 * Der Aufbau stellt den Zustand nach einem Restore her: Das Objekt besteht in der Datenhaltung, seine Löschung steht in
 * der Ablage. Das Anwenden kennt keinen Urheber; die Aufträge daraus führen `unknown`.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UnknownCausesRestorePostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("unknown_causes_restore", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("unknown-causes-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * Der neue Wert gäbe der zweiten Identität das Lesen: Er wird unbestimmt, der Vermerk führt den Auftrag mit
     * unbekannten Urhebern, und das Lesen bleibt verweigert. Ergibt eine spätere Berechnung wieder den Wert davor,
     * endet der Vermerk.
     *
     * @spec SPEC-402 Nr. 8 Neuberechnung mit unbekannten Urhebern
     * @spec SPEC-386 Nr. 3 und Nr. 9 a)
     * @spec LH-FA-50 l) und m)
     * @spec LH-FA-02 Löschung nach Restore
     */
    @Test
    fun `erneut angewendete Loeschung gibt niemandem ein Recht aus einem berechneten Wert`() {
        fixture("restore-gain").use { test ->
            val restored = test.prepareRestore(listOf("via_path"), commands = true)
            assertEquals(text(LOCKED) to false, test.calculated(RESTORE_TYPE, restored.target, "via_path"))
            assertDenied(test, restored.target)
            val priorAudits = test.updateAudits(restored.target)

            test.restartWithArchivedDeletion(restored.blocker)
            assertNull(test.versionOf(BLOCKER_TYPE, restored.blocker))
            assertEquals(mapOf(restored.target to listOf(JobOutcome.COMPLETED)), test.calculateAll())

            assertEquals(UndeterminedValue to true, test.calculated(RESTORE_TYPE, restored.target, "via_path"))
            val block = checkNotNull(test.block(restored.target, "via_path"))
            assertEquals(text(LOCKED), block.baseline)
            assertTrue(block.causes.unknown)
            val job = block.jobs.single()
            assertTrue(job.causes.unknown && job.causes.actors.isEmpty())
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"),
                test.updateAudits(restored.target).drop(priorAudits.size))
            assertDenied(test, restored.target)

            val next = test.seedObject(BLOCKER_TYPE, LOCKED)
            test.app.commands.update(test.context, change(test, restored.target).copy(
                addRelations = listOf(RelationAddition(RESTORE_BLOCKER, next)),
            ))
            assertEquals(mapOf(restored.target to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            assertEquals(text(LOCKED) to false, test.calculated(RESTORE_TYPE, restored.target, "via_path"))
        }
    }

    /**
     * Gibt der neue Wert niemandem ein Recht, wird er trotz unbekannter Urheber ohne Vermerk geschrieben.
     *
     * @spec SPEC-402 Nr. 8 neuer Wert ohne Wirkung zu Gunsten
     */
    @Test
    fun `erneut angewendete Loeschung schreibt einen Wert ohne Gewinn`() {
        fixture("restore-neutral").use { test ->
            val restored = test.prepareRestore(listOf("neutral"), commands = false)
            assertEquals(text(LOCKED) to false, test.calculated(RESTORE_TYPE, restored.target, "neutral"))

            test.restartWithArchivedDeletion(restored.blocker)
            assertEquals(mapOf(restored.target to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            assertEquals(text(FREE) to false, test.calculated(RESTORE_TYPE, restored.target, "neutral"))
        }
    }

    /**
     * Entfernt die begünstigte Person die Beziehung selbst, weist der Befehl ab, und der Bestand bleibt.
     *
     * @spec SPEC-386 Nr. 3 und Nr. 6
     */
    @Test
    fun `dieselbe Aenderung als Befehl der beguenstigten Person ist abgewiesen`() {
        fixture("restore-command").use { test ->
            val restored = test.prepareRestore(listOf("via_path"), commands = true)
            val removal = change(test, restored.target).copy(
                removeRelations = listOf(
                    RelationToRemove(RESTORE_BLOCKER, restored.hold.relationId, restored.hold.version),
                ),
            )
            val favoured = test.contextOf(MutationRightsFixture.OTHER_PRINCIPAL)
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED,
                assertThrows<BlfException> { test.app.commands.update(favoured, removal) }.code)
            assertEquals(removal.expectedVersion, test.versionOf(RESTORE_TYPE, restored.target))
            assertEquals(text(LOCKED) to false, test.calculated(RESTORE_TYPE, restored.target, "via_path"))
        }
    }

    /**
     * Je Attribut ein Auftrag mit unbekannten Urhebern: Der Wert ohne Gewinn ist neu, die übrigen sind unbestimmt, mit
     * Weg, ohne Weg, über das Ziel ohne Weg und über eine allein vorgemerkte Beziehung. Die vorgemerkte Beziehung
     * besteht in einem eigenen Mandanten; in dem der übrigen Formen gibt es keine.
     *
     * @spec SPEC-386 Nr. 3 Suche nach jeder Identität
     * @spec SPEC-402 Nr. 8
     */
    @Test
    fun `jede Form der Regel haelt ihren berechneten Wert unbestimmt, der ohne Gewinn ist neu`() {
        assertForms("restore-forms", RESTORE_ATTRIBUTES - PLANNED)
        assertForms("restore-planned", listOf(PLANNED))
    }

    private fun assertForms(name: String, attributes: List<String>) = fixture(name).use { test ->
        val restored = test.prepareRestore(attributes, commands = false)
        fun stand() = attributes.associateWith { test.calculated(RESTORE_TYPE, restored.target, it) }
        assertEquals(attributes.associateWith { text(LOCKED) to false }, stand())

        test.restartWithArchivedDeletion(restored.blocker)
        assertEquals(mapOf(restored.target to attributes.map { JobOutcome.COMPLETED }), test.calculateAll())
        val held: Pair<ObjectValue?, Boolean> = UndeterminedValue to true
        assertEquals(attributes.associateWith { if (it == "neutral") text(FREE) to false else held }, stand())
        for (attribute in attributes - "neutral") {
            val jobs = checkNotNull(test.block(restored.target, attribute)) { attribute }.jobs
            assertNotNull(jobs.singleOrNull { it.causes.unknown }, attribute)
        }
    }

    /** Die begünstigte Person liest das Prüfobjekt [id] nicht; ihr Aufruf trägt keine Angabe des Änderungsrechts. */
    private fun assertDenied(test: MutationRightsFixture, id: UUID) {
        val reader = test.contextOf(MutationRightsFixture.OTHER_PRINCIPAL).copy(permissions = emptySet())
        assertEquals(ErrorCode.ACCESS_DENIED,
            assertThrows<BlfException> { test.app.queries.get(reader, RESTORE_TYPE, id) }.code)
    }

    /** Leere Änderung am Prüfobjekt [id] auf seiner gespeicherten Version. */
    private fun change(test: MutationRightsFixture, id: UUID) =
        ObjectUpdate("restore-change", RESTORE_TYPE, id, checkNotNull(test.versionOf(RESTORE_TYPE, id)), emptyMap())

    private fun text(value: String): ObjectValue? = TypedValue.Text(value)

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())
}
