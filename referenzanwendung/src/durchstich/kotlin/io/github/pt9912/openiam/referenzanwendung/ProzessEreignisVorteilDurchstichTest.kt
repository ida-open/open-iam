package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.CREATED_NAME
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.PathToLink
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_VALUE
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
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
internal class ProzessEreignisVorteilDurchstichTest {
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

    /**
     * @spec POL-E2E-033 P1, P2, P4 und P7
     * @spec SPEC-386 Nr. 9 b)
     * @spec SPEC-402 Nr. 3 und Nr. 7
     * @spec SPEC-462 Nr. 6
     */
    @ParameterizedTest
    @EnumSource(PathToLink::class)
    fun `der Befehl für eine andere Person wirkt und der für den eigenen Vorteil scheitert`(path: PathToLink) {
        for (person in listOf(ACTOR, OTHER_PRINCIPAL)) {
            fixture("aus-${path.name.lowercase()}-$person").use { test ->
                val link = start(test, path, person)
                test.drainProcesses()
                assertOutcome(test, link, path, person)
                if (path == PathToLink.COMMAND) assertCommandChange(test, link)
            }
        }
    }

    /**
     * @spec POL-E2E-033 P5
     * @spec SPEC-386 Nr. 9 b)
     */
    @Test
    fun `der Befehl für den eigenen berechneten Vorteil scheitert und für eine andere Person wirkt`() {
        fixture("berechnung-befehl").use { test ->
            test.prepareBenefitCalculation()
            val holder = test.otherIdentity
            val before = checkNotNull(test.versionOf("identity", holder))
            val audit = test.updateAudits(holder)
            val error = assertThrows<BlfException> {
                test.updateIdentity(holder, "x_department", TEAM_VALUE, "vorteil-eigen", test.contextOf(OTHER_PRINCIPAL))
            }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, error.code)
            assertEquals(before, test.versionOf("identity", holder))
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.updateAudits(holder).drop(audit.size))

            test.updateIdentity(holder, "x_department", TEAM_VALUE, "vorteil-anderer", test.context)
            assertEquals(before + 1, test.versionOf("identity", holder))
            test.drainCalculations()
            assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.calculated("identity", holder, "x_display_name"))
        }
    }

    /**
     * @spec POL-E2E-033 P6
     * @spec SPEC-382 Nr. 7
     */
    @Test
    fun `ein fehlendes Modell verschiebt den Befehl ohne Versuch für beide Auslöser`() {
        for (person in listOf(ACTOR, OTHER_PRINCIPAL)) {
            fixture("ausfall-$person").use { test ->
                val link = start(test, PathToLink.START, person)
                val id = test.stepUntil("vorteil", link.subject, "link")
                val before = test.probeNames()
                assertEquals(0L to 1L, test.deferLink(id))
                assertEquals(before, test.probeNames())
                assertEquals(emptyList<UUID>(), test.probeLinks(link.probe))
                assertEquals(emptyList<Any>(), test.audit("RELATION_CREATE"))
                test.drainProcesses()
                assertOutcome(test, link, PathToLink.START, person)
            }
        }
    }

    private fun start(test: MutationRightsFixture, path: PathToLink, person: String): MutationRightsFixture.EmittedLink {
        val link = test.prepareBenefit(path)
        if (path == PathToLink.RECALCULATE) assertEquals(null to false, test.summary(link.trigger))
        val actor = test.contextOf(person)
        val uninvolved = test.contextOf(UNINVOLVED_PRINCIPAL)
        if (path == PathToLink.WAIT) {
            test.renameProbe(link.trigger, "wartet", "warten", uninvolved)
            test.drainProcesses()
            assertEquals(listOf(Triple("RUNNING", "warten", setOf(UNINVOLVED_PRINCIPAL))), test.progress("vorteil"))
        }
        if (path == PathToLink.COMMAND) {
            test.renameProbe(link.trigger, "befehl", "anweisen", actor)
            test.drainProcesses()
            assertEquals("COMPLETED" to setOf(person),
                test.progress("abteilung_setzen").single().let { it.first to it.third })
            assertCommandChange(test, link)
        } else {
            test.updateIdentity(link.subject, "x_department", TEAM_VALUE, "aendern",
                actor.copy(correlationId = uninvolved.correlationId))
        }
        if (path == PathToLink.RECALCULATE) {
            assertEquals(emptyList<Any>(), test.progress("vorteil"))
            assertEquals(mapOf(link.trigger to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.summary(link.trigger))
        }
        test.processEvents()
        return link
    }

    private fun assertCommandChange(test: MutationRightsFixture, link: MutationRightsFixture.EmittedLink) {
        assertEquals(2L, test.versionOf("identity", link.subject))
        assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.calculated("identity", link.subject, "x_department"))
    }

    private fun assertOutcome(
        test: MutationRightsFixture, link: MutationRightsFixture.EmittedLink, path: PathToLink, person: String,
    ) {
        val actors = if (path == PathToLink.WAIT) setOf(UNINVOLVED_PRINCIPAL, person) else setOf(person)
        val progress = test.progress("vorteil").single()
        assertEquals(actors, progress.third)
        val following = test.probeNames().values.count { it == TypedValue.Text(CREATED_NAME) }
        if (person == OTHER_PRINCIPAL) {
            assertEquals(emptyList<UUID>(), test.probeLinks(link.probe))
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audit("RELATION_CREATE"))
            assertEquals("FAILED", progress.first)
            assertEquals(0, following)
        } else {
            assertEquals(listOf(test.otherIdentity), test.probeLinks(link.probe))
            assertEquals(listOf("EXECUTED" to null), test.audit("RELATION_CREATE"))
            assertEquals("COMPLETED", progress.first)
            assertEquals(1, following)
        }
    }

    private fun outcome(test: MutationRightsFixture) =
        test.progress(EMITTED_LINK_PROCESS).single().let { it.first to it.third }

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())

    private companion object {
        /** Principal des Handelnden; seine Identität ist nicht Ziel der Beziehung. */
        const val ACTOR = "operator"
    }
}
