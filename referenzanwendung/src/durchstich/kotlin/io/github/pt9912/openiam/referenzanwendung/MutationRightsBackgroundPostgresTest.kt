package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TEAM_VALUE
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TYPE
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
 * Hintergrundverarbeitung unter einem aktiven Modell ohne Erlaubnis für sie, über die Basiskomposition und PostgreSQL.
 * Der Prozess weist eine Rolle zu und meldet die Zuweisung an einen Teilnehmer im Speicher.
 * Der Befehl der auslösenden Person setzt `x_department` einer Identität. Der erste
 * Schritt schreibt deren `x_display_name` zurück; aus dem Ereignis dieses Rückschreibens startet der Prozess, der die
 * Rolle `team` zuweist. Der zweite Schritt schreibt `summary` des Prüfobjekts zurück, das auf die Identität zeigt. Die
 * Fälle führen Prozessschritte und Neuberechnung in fester Reihenfolge aus, sodass die Instanz aus dem Ereignis des
 * Befehls vor dem ersten Rückschreiben endet. Zwei Fälle mit dem Regelpaket [MutationRightsModel.backgroundLinkRules]
 * legen statt der Zuweisung eine Beziehung an, zwei mit [MutationRightsModel.backgroundObjectRules] ändern und legen
 * Objekte an.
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
     * @spec SPEC-386 Nr. 8 d) Urheber in den Ereignissen beider Rückschreiben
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
     * Die spätere Änderung einer anderen Person belässt die Anlage- und Schreibursachen am gelesenen Stand. Auch
     * dieser Prozessbefehl wird abgewiesen. Zuweisung, Relation und Sollzustandsmeldung bleiben aus.
     *
     * @spec SPEC-402 Nr. 7 k) Fortdauer der Urheber gelesener Stände
     */
    @Test
    fun `die Prozesszuweisung bleibt auch nach einer fremden Fortschreibung abgewiesen`() {
        fixture("background-own").use { test ->
            test.prepareBackground()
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
            assertEquals(emptyList<Any>(), test.teamAssignments())
            assertEquals(emptyList<UUID>(), test.teamRelations())
            assertEquals(emptyList<List<UUID>>(), test.reported)
            assertEquals(List(2) { "REJECTED" to "OWN_ADVANTAGE_REJECTED" }, test.audit("ROLE_ASSIGNMENT_CHANGE"))
            assertEquals(listOf("COMPLETED", "FAILED", "FAILED"), test.instances(own))
        }
    }

    /**
     * Eine gewöhnliche fachliche Rollenvergabe begründet die bestehende Berechtigung der zweiten Person. Die
     * gewöhnliche Änderung ohne Vorteil durchläuft beide Rückschreibungen. Die unmittelbare Vorteilsprüfung weist
     * den weiteren Befehl ab. Eine ordnungsgemäß freigegebene Änderung der Berechnungsregel erzeugt danach reguläre
     * Aktivierungsaufträge. Die eigene begünstigende Berechnung wird mit unbestimmtem Wert, Vermerk und Audit
     * zurückgewiesen.
     *
     * @spec SPEC-386 Nr. 9 a) Eigenbegünstigter Wert wird unbestimmt
     */
    @Test
    fun `bei einer bestehenden regulären Rolle wird die eigene begünstigende Berechnung zurückgehalten`() {
        fixture("background-existing-role").use { test ->
            val probes = test.prepareBackground()
            val holder = test.otherIdentity
            test.updateIdentity(holder, "x_department", TEAM_VALUE, "abteilung-fremd", test.context)
            test.drainProcesses()
            assertEquals(mapOf(holder to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            test.drainProcesses()
            val assigned = listOf(Triple(holder, "ACTIVE", "RULE"))
            assertEquals(assigned, test.teamAssignments())
            assertEquals(listOf(holder), test.teamRelations())
            assertEquals(listOf(listOf(holder)), test.reported)
            assertEquals(listOf("EXECUTED" to null), test.audit("ROLE_ASSIGNMENT_CHANGE"))
            assertEquals(mapOf(probes.foreign to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.summary(probes.foreign))

            val holderContext = test.contextOf(MutationRightsFixture.OTHER_PRINCIPAL)
            test.updateIdentity(holder, "x_department", "vertrieb", "abteilung-wechsel", holderContext)
            test.drainProcesses()
            assertEquals(mapOf(holder to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            test.drainProcesses()
            assertEquals(mapOf(probes.foreign to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            assertEquals(TypedValue.Text("vertrieb") to false, test.summary(probes.foreign))
            assertEquals(assigned, test.teamAssignments())

            val beforeCommand = test.holdingsOf(listOf("identity" to holder, TYPE to probes.foreign), emptyList())
            val priorAudits = test.updateAudits(holder)
            val rejected = assertThrows<BlfException> {
                test.updateIdentity(holder, "x_department", TEAM_VALUE, "abteilung-rueckkehr", holderContext)
            }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, rejected.code)
            assertEquals(beforeCommand, test.holdingsOf(listOf("identity" to holder, TYPE to probes.foreign), emptyList()))
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), added(priorAudits, test.updateAudits(holder)))
            assertActivatedProtection(test, probes.foreign, holder)
            assertEquals(assigned, test.teamAssignments())
            assertEquals(listOf(holder), test.teamRelations())
        }
    }

    /** Beobachtet die tatsächliche nächste Aktivierungsherkunft und die Schutzwirkung des regulären Worker-Auftrags. */
    private fun assertActivatedProtection(test: MutationRightsFixture, probe: UUID, holder: UUID) {
        test.updateIdentity(holder, "x_given_name", TEAM_VALUE, "name-fremd", test.context)
        test.drainProcesses()
        test.drainActivations()
        test.drainCalculations()
        assertEquals(TypedValue.Text("vertrieb") to false, test.summary(probe))
        val stand = test.activateBackgroundRevision(test.contextOf(MutationRightsFixture.OTHER_PRINCIPAL))
        test.drainActivations()
        val job = test.jobsFor(probe).single { it.causeVersion == stand.sequence &&
            it.cause == RecalculationCause.Activation(stand.packageId) }
        assertEquals(RecalculationStatus.PENDING, job.status)
        assertEquals(setOf(CauseOrigin.ACTIVATION), job.causes.origins)
        assertEquals(setOf(MutationRightsFixture.OTHER_PRINCIPAL, Freigabe.ERSTELLER, Freigabe.FREIGEBER),
            job.causes.actors.map { it.principalId }.toSet())
        assertTrue(job.causes.actors.all { it.onlyBy == null })
        assertEquals(false, job.causes.unknown)
        val target = StandKey.Position(TYPE, probe, "summary")
        val input = listOf(target, StandKey.Position("identity", holder, "x_given_name"), StandKey.Edges(TYPE, probe, LINK))
            .map(test::standCause) + job.causes
        val expected = CauseSet.of(input.flatMap { it.origins }.toSet(), input.flatMap { it.actors }.toSet(),
            input.any { it.unknown })
        val priorAudits = test.updateAudits(probe)
        val oldJobs = test.jobsFor(probe).map { it.jobId }.toSet()
        assertEquals(listOf(JobOutcome.COMPLETED), test.calculateAll()[probe])
        assertEquals(RecalculationStatus.COMPLETED, test.jobsFor(probe).single { it.jobId == job.jobId }.status)
        assertEquals(UndeterminedValue to true, test.summary(probe))
        assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), added(priorAudits, test.updateAudits(probe)))
        assertEquals(expected, test.standCause(target))
        assertEquals(oldJobs, test.jobsFor(probe).map { it.jobId }.toSet())
    }

    /**
     * U trägt die Rolle `team` aus einem Prozess. Beim Ereignis steht das berechnete `x_display_name` auf „gesperrt“,
     * die Regel des Entzugs ergibt „nein“, und er ist fällig. Danach aktiviert U eine Fassung der Berechnung, deren
     * Wert U ein Recht an der eigenen Identität gäbe: Die Berechnung weist ihn ab, speichert ihn als unbestimmt mit
     * Vermerk, und keine Aufgabe steht aus. Die Rolle endet aus dem Wert der Ereignisversion ohne gescheiterten
     * Versuch. U ist hinzugekommen und betroffen: Das Audit nennt `ADDED_IDENTITY`, und eine Folgeinstanz aus dem
     * Ereignis der abgewiesenen Berechnung entsteht.
     *
     * @spec SPEC-401 Nr. 4 a) (7)
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-401 Nr. 4 h) neuntens
     */
    @Test
    fun `nach der abgewiesenen eigenen Berechnung endet die Rolle aus dem Stand des Ereignisses`() {
        fixture("background-revocation").use { test ->
            test.prepareRevocation()
            val holder = test.otherIdentity
            test.updateIdentity(holder, "x_given_name", MutationRightsModel.GRANT_VALUE, "rolle-geben", test.context)
            test.drainProcesses()
            assertEquals(listOf(Triple(holder, "ACTIVE", "RULE")), test.teamAssignments())
            assertEquals(emptyMap<UUID, List<JobOutcome>>(), test.calculateAll())

            test.updateIdentity(holder, "x_given_name", TEAM_VALUE, "ereignis", test.context)
            val event = checkNotNull(test.versionOf("identity", holder))
            val instance = test.stepUntil(MutationRightsModel.REVOKE_PROCESS, holder, "revoke")
            assertEquals(TypedValue.Text("gesperrt") to false, test.calculated("identity", holder, "x_display_name"))

            val priorAudits = test.updateAudits(holder)
            test.activateNameRevision(test.contextOf(MutationRightsFixture.OTHER_PRINCIPAL))
            test.drainActivations()
            assertEquals(listOf(JobOutcome.COMPLETED), test.calculateAll()[holder])
            assertEquals(UndeterminedValue to true, test.calculated("identity", holder, "x_display_name"))
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), added(priorAudits, test.updateAudits(holder)))
            assertTrue(test.jobsFor(holder).none { it.status == RecalculationStatus.PENDING })
            val locked = checkNotNull(test.versionOf("identity", holder))
            val provenance = checkNotNull(test.provenance(holder, locked))
            assertEquals(event + 1, locked)
            assertTrue(provenance.causes.actors.any { it.principalId == MutationRightsFixture.OTHER_PRINCIPAL })

            test.drainProcesses()
            assertEquals(listOf(Triple(holder, "ENDED", "RULE")), test.teamAssignments())
            assertEquals("COMPLETED" to 0L, test.attempts(instance))
            val selection = test.selections("EXECUTED").single()
            for (part in listOf("\"stepId\":\"revoke\"", "\"candidate\":\"O\"", "ADDED_IDENTITY")) {
                assertTrue(part in selection, selection)
            }
            assertEquals(listOf(locked to provenance.objectEvent?.eventId), test.followUps(instance))
        }
    }

    /**
     * Ein Prozess legt eine Beziehung an, das aktive Modell erlaubt sie niemandem. Der Handelnde setzt `x_department`
     * der zweiten Identität; das Rückschreiben ihres `x_display_name` ist der erste Schritt, aus seinem Ereignis legt der
     * Prozess im zweiten [MutationRightsModel.LINK] vom Prüfobjekt zur zweiten Identität an. Die Beziehung gibt der
     * zweiten Identität das Leserecht, dem Handelnden keines: Sie entsteht, mit Audit `EXECUTED`.
     *
     * @spec SPEC-401 Nr. 3 b) Relationsbefehl in der Referenzkomposition
     * @spec SPEC-386 Nr. 4 d) Beziehung zugunsten einer anderen Person
     */
    @Test
    fun `ein Prozess legt nach zwei Schritten eine Beziehung zugunsten einer anderen Person an`() {
        fixture("background-link-other").use { test ->
            val probe = test.prepareLinkBackground()
            val other = test.otherIdentity
            test.updateIdentity(other, "x_department", TEAM_VALUE, "abteilung-fremd", test.context)
            test.drainProcesses()
            assertEquals(listOf("COMPLETED"), test.linkInstances(other))

            assertEquals(mapOf(other to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.calculated("identity", other, "x_display_name"))
            test.drainProcesses()

            assertEquals(listOf(other), test.probeLinks(probe))
            assertEquals(listOf("EXECUTED" to null), test.audit("RELATION_CREATE"))
            assertEquals(listOf("COMPLETED", "COMPLETED"), test.linkInstances(other))
        }
    }

    /**
     * Wie zuvor, mit dem eigenen `x_department` des Handelnden: Die Beziehung zu seiner Identität gäbe ihm mit der Rolle
     * `team` und dem berechneten `summary` das Leserecht am Prüfobjekt. Der Prozessschritt wird mit den Urhebern der
     * Instanz abgewiesen: Instanz `FAILED` ohne weiteren Versuch, Audit `REJECTED`, keine Beziehung.
     *
     * @spec SPEC-401 Nr. 3 e) (3)
     * @spec SPEC-386 Nr. 9 b)
     */
    @Test
    fun `ein Prozess legt nach zwei Schritten keine Beziehung zugunsten der ausloesenden Person an`() {
        fixture("background-link-own").use { test ->
            val probe = test.prepareLinkBackground()
            val own = test.actorIdentity
            test.updateIdentity(own, "x_department", TEAM_VALUE, "abteilung-eigen", test.context)
            test.drainProcesses()

            assertEquals(mapOf(own to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            assertEquals(TypedValue.Text(TEAM_VALUE) to false, test.calculated("identity", own, "x_display_name"))
            test.drainProcesses()

            assertEquals(emptyList<UUID>(), test.probeLinks(probe))
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audit("RELATION_CREATE"))
            assertEquals(listOf("COMPLETED", "FAILED"), test.linkInstances(own))
        }
    }

    /**
     * Ein Prozess ändert mit `UPDATE_OBJECT` `name` eines Objekts des Prüftyps, das über [MutationRightsModel.LINK] auf
     * die zweite Identität zeigt; `name` gleich [TEAM_VALUE] gibt ihr mit der Rolle `team` das Leserecht, dem
     * Handelnden keines. Die Änderung wirkt mit Audit `EXECUTED`, neben denen des Befehls und des Rückschreibens. Der
     * zweite Schritt jeder Instanz legt vor dem `BRANCH` mit `CREATE_OBJECT` ein Objekt des Prüftyps an, das danach in
     * PostgreSQL steht; zwei Instanzen legen zwei an. Gemessen wird der Zuwachs gegen den [Bestand] nach dem Aufbau, der
     * schon Objekte des Prüftyps und ihre Audits trägt.
     *
     * @spec SPEC-462 Nr. 1 a) Anlage vor dem Rückkehrbereich
     *
     * @spec SPEC-401 Nr. 3 b) Objektbefehle in der Referenzkomposition
     * @spec SPEC-401 Nr. 1 e)
     * @spec LH-FA-50 Boundary (Hintergrundverarbeitung)
     */
    @Test
    fun `ein Prozess aendert und legt nach zwei Schritten Objekte zugunsten einer anderen Person an`() {
        fixture("background-object-other").use { test ->
            val other = test.otherIdentity
            val probe = test.prepareObjectBackground(other)
            val before = Bestand.of(test)
            test.updateIdentity(other, "x_department", TEAM_VALUE, "abteilung-fremd", test.context)
            test.drainProcesses()
            assertEquals(listOf("COMPLETED"), test.objectInstances(other))

            assertEquals(mapOf(other to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            test.drainProcesses()

            val after = Bestand.of(test)
            assertEquals(before.names + (probe to TypedValue.Text(TEAM_VALUE)),
                after.names.filterKeys(before.names::containsKey))
            assertEquals(List(2) { TypedValue.Text(MutationRightsModel.CREATED_NAME) },
                after.names.filterKeys { it !in before.names }.values.toList())
            assertEquals(List(3) { "EXECUTED" to null }, added(before.updates, after.updates))
            assertEquals(List(2) { "EXECUTED" to null }, added(before.creates, after.creates))
            assertEquals(listOf("COMPLETED", "COMPLETED"), test.objectInstances(other))
        }
    }

    /**
     * Wie zuvor, mit dem Objekt des Prüftyps auf die Identität des Handelnden und seinem eigenen `x_department`: `name`
     * gleich [TEAM_VALUE] gäbe ihm das Leserecht. Der Schritt wird mit den Urhebern der Instanz abgewiesen: Instanz
     * `FAILED` ohne weiteren Versuch, Audit `REJECTED`, `name` unverändert. Die Anlagen vor dem `BRANCH` geben
     * niemandem ein Recht und wirken in beiden Instanzen.
     *
     * @spec SPEC-401 Nr. 3 e) (3)
     * @spec SPEC-401 Nr. 4 d)
     * @spec LH-FA-50 Boundary (Hintergrundverarbeitung)
     */
    @Test
    fun `ein Prozess aendert nach zwei Schritten kein Objekt zugunsten der ausloesenden Person`() {
        fixture("background-object-own").use { test ->
            val own = test.actorIdentity
            val probe = test.prepareObjectBackground(own)
            val before = Bestand.of(test)
            assertEquals(TypedValue.Text("vorher"), before.names[probe])
            test.updateIdentity(own, "x_department", TEAM_VALUE, "abteilung-eigen", test.context)
            test.drainProcesses()

            assertEquals(mapOf(own to listOf(JobOutcome.COMPLETED)), test.calculateAll())
            test.drainProcesses()

            val after = Bestand.of(test)
            assertEquals(before.names, after.names.filterKeys(before.names::containsKey))
            assertEquals(List(2) { TypedValue.Text(MutationRightsModel.CREATED_NAME) },
                after.names.filterKeys { it !in before.names }.values.toList())
            assertEquals(List(2) { "EXECUTED" to null } + ("REJECTED" to "OWN_ADVANTAGE_REJECTED"),
                added(before.updates, after.updates).sortedBy { it.first })
            assertEquals(List(2) { "EXECUTED" to null }, added(before.creates, after.creates))
            assertEquals(listOf("COMPLETED", "FAILED"), test.objectInstances(own))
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

    /**
     * Bestand des Mandanten, gegen den die Fälle mit Objektbefehlen ihren Zuwachs messen: `name` jedes Objekts des
     * Prüftyps und die Audit-Ereignisse `OBJECT_UPDATE` und `OBJECT_CREATE`. Der Aufbau legt schon Objekte des Prüftyps
     * und ihre Audits an.
     */
    private data class Bestand(
        val names: Map<UUID, ObjectValue?>,
        val updates: List<Pair<String, String?>>,
        val creates: List<Pair<String, String?>>,
    ) {
        companion object {
            fun of(test: MutationRightsFixture) =
                Bestand(test.probeNames(), test.audit("OBJECT_UPDATE"), test.audit("OBJECT_CREATE"))
        }
    }

    /**
     * Die Einträge von [after], die über [before] hinausgehen, je Eintrag einmal abgezogen; die Reihenfolge der Audits
     * bei gleicher Uhrzeit legt nichts fest.
     */
    private fun added(
        before: List<Pair<String, String?>>, after: List<Pair<String, String?>>,
    ): List<Pair<String, String?>> =
        after.toMutableList().also { rest -> before.forEach { check(rest.remove(it)) { "Audit $it fehlt danach" } } }

    private fun fixture(name: String) = MutationRightsFixture(url, name, archive.archive())
}
