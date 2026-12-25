package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.referenzanwendung.MutationRightsFixture.Companion.OTHER_PRINCIPAL
import io.github.pt9912.openiam.referenzanwendung.MutationRightsFixture.Companion.UNINVOLVED_PRINCIPAL
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.EMITTED_LINK_PROCESS
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.EMIT_PROCESS
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/**
 * Eine Person bewirkt über ein mit `EMIT_EVENT` erzeugtes Ereignis eine Beziehung, die niemandem erlaubt ist: Eine
 * unbeteiligte Person löst den wartenden Prozess aus, die jeweilige Person allein den, der das Ereignis erzeugt. Beide
 * Befehle tragen dieselbe Korrelation. Die Beziehung gäbe der zweiten Identität ein Leserecht.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessEreignisVorteilDurchstichTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_ereignis_vorteil", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("prozess-ereignis-vorteil-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * @spec POL-E2E-033 Teilfall `EMIT_EVENT`, andere Person
     * @spec SPEC-402 Nr. 3
     */
    @Test
    fun `über ein erzeugtes Ereignis entsteht die Beziehung zugunsten einer anderen Person`() =
        fixture("emit-other").use { test ->
            val links = run(test, ACTOR)
            assertEquals(listOf(test.otherIdentity), test.probeLinks(links.probe))
            assertEquals(listOf("EXECUTED" to null), test.audit("RELATION_CREATE"))
            assertEquals("COMPLETED" to setOf(UNINVOLVED_PRINCIPAL, ACTOR), outcome(test))
        }

    /**
     * @spec POL-E2E-033 Teilfall `EMIT_EVENT`, begünstigte Person
     * @spec SPEC-386 Nr. 8 c) Urheber über `EMIT_EVENT`
     * @spec SPEC-386 Nr. 9 b)
     */
    @Test
    fun `über ein erzeugtes Ereignis entsteht keine Beziehung zugunsten der auslösenden Person`() =
        fixture("emit-own").use { test ->
            val links = run(test, OTHER_PRINCIPAL)
            assertEquals(emptyList<UUID>(), test.probeLinks(links.probe))
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audit("RELATION_CREATE"))
            assertEquals("FAILED" to setOf(UNINVOLVED_PRINCIPAL, OTHER_PRINCIPAL), outcome(test))
        }

    /** Löst beide Prozesse aus, den erzeugenden als [person], und führt sie zu Ende. */
    private fun run(test: MutationRightsFixture, person: String): MutationRightsFixture.EmittedLink {
        val links = test.prepareEmittedLink()
        val uninvolved = test.contextOf(UNINVOLVED_PRINCIPAL)
        test.renameProbe(links.trigger, "ausgeloest", "ausloesen", uninvolved)
        test.drainProcesses()
        test.processEvents()
        assertEquals(listOf(Triple("RUNNING", "warten", setOf(UNINVOLVED_PRINCIPAL))),
            test.progress(EMITTED_LINK_PROCESS))

        test.updateIdentity(links.subject, "x_given_name", "neu", "erzeugen",
            test.contextOf(person).copy(correlationId = uninvolved.correlationId))
        test.drainProcesses()
        assertEquals(listOf("COMPLETED" to setOf(person)), test.progress(EMIT_PROCESS).map { it.first to it.third })
        test.processEvents()
        test.drainProcesses()
        return links
    }

    private fun outcome(test: MutationRightsFixture) =
        test.progress(EMITTED_LINK_PROCESS).single().let { it.first to it.third }

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())

    private companion object {
        /** Principal des Handelnden; seine Identität ist nicht Ziel der Beziehung. */
        const val ACTOR = "operator"
    }
}
