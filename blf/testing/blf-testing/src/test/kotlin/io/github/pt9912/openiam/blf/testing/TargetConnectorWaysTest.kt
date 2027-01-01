package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.Persistence
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.ResourceRef
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession
import io.github.pt9912.openiam.blf.provisioning.api.UndeclaredContent
import io.github.pt9912.openiam.blf.provisioning.api.WriteGuard
import io.github.pt9912.openiam.blf.provisioning.api.WriteOperation
import io.github.pt9912.openiam.blf.provisioning.api.WriteOutcome
import io.github.pt9912.openiam.blf.testing.ConnectorCheck.CHANGE_BEFORE_LOCK
import io.github.pt9912.openiam.blf.testing.ConnectorCheck.CREATE_BEFORE_LOCK
import io.github.pt9912.openiam.blf.testing.ConnectorCheck.CREDENTIAL_APPLY
import io.github.pt9912.openiam.blf.testing.ConnectorCheck.CREDENTIAL_ERROR_APPLY
import io.github.pt9912.openiam.blf.testing.ConnectorCheck.CREDENTIAL_ERROR_LIST
import io.github.pt9912.openiam.blf.testing.ConnectorCheck.CREDENTIAL_ERROR_READ
import io.github.pt9912.openiam.blf.testing.ConnectorCheck.CREDENTIAL_LIST
import io.github.pt9912.openiam.blf.testing.ConnectorCheck.CREDENTIAL_READ
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * Richtige Connectoren bestehen, gleich über welche Zielaufrufe sie schreiben, und die Zeilen zu Sperre und
 * Zugangsdaten nennen, was lief.
 */
class TargetConnectorWaysTest {
    private val beforeLock = listOf(CHANGE_BEFORE_LOCK, CREATE_BEFORE_LOCK)
    private val answers = listOf(CREDENTIAL_READ, CREDENTIAL_LIST, CREDENTIAL_APPLY)
    private val refusals = listOf(CREDENTIAL_ERROR_READ, CREDENTIAL_ERROR_LIST, CREDENTIAL_ERROR_APPLY)

    private fun ConnectorContractRun.rows(check: ConnectorCheck) =
        checkNotNull(evidence).rows.filter { it.fixtureId == check.fixtureId && it.row == check.label }

    /**
     * Mit und ohne Sperre, mit Entwurf und Übernahme und mit unmittelbarem Schreiben. Ohne Sperre entfallen die beiden
     * Zeilen zum Eingriff vor ihr mit Grund.
     *
     * @spec SPEC-682 Nr. 2 g)
     * @spec PTC-CT-05 Je Zielaufruf
     * @spec PTC-CT-12 Eingriff vor der Sperre
     * @spec PTC-CT-22 Objekt entsteht vor der Sperre
     */
    @TestFactory
    fun `ein richtiger Connector besteht über jeden Weg`(): List<DynamicTest> =
        FakeConcurrency.entries.flatMap { way ->
            listOf(true, false).flatMap { locking ->
                listOf(true, false).map { drafting -> Triple(way, locking, drafting) }
            }
        }.map { (way, locking, drafting) ->
            dynamicTest("$way, Sperre=$locking, Entwurf=$drafting") {
                val run = FakeConnectorWorld(
                    concurrency = way, groupOperations = Operation.entries.toSet(), locking = locking,
                    drafting = drafting,
                ).run()
                run.report.assertPassed()
                for (check in beforeLock) {
                    val rows = run.rows(check)
                    assertTrue(rows.any { it.result == RowResult.PASS } == locking, "$rows")
                    val unseen = rows.filter { it.detail == "das Mittel sah keine Sperre" }.map { it.result }.toSet()
                    assertEquals(if (locking) emptySet() else setOf(RowResult.OMITTED), unseen, "$rows")
                }
                val writes = if (drafting) 1 else 0
                val reads = if (locking) 4 + writes else writes
                val change = run.rows(CREDENTIAL_ERROR_APPLY).filter { it.operation == Operation.DELETE }
                val expected = "$reads lesende, 1 schreibende Zielaufrufe, jeder abgewiesen"
                assertEquals(setOf(expected), change.map { it.detail }.toSet())
            }
        }

    /**
     * Nimmt der Connector seine Sperre so, dass andere dazwischen schreiben, und meldet das Mittel sie nicht, nennt der
     * Bericht die Zeile als entfallen.
     *
     * @spec SPEC-682 Nr. 2 g) Sperre ohne Meldung des Mittels
     */
    @Test
    fun `eine nicht gemeldete Sperre steht als entfallene Zeile im Bericht`() {
        val world = FakeConnectorWorld(ConnectorDefect.CONTENT_FROM_BEFORE_LOCK, locking = true)
        val run = world.run {
            world.subject(access = { real ->
                object : ConnectorTargetAccess by real {
                    override fun beforeNextLock(action: () -> Unit) = AutoCloseable {}
                }
            })
        }
        run.report.assertPassed()
        for (check in beforeLock) {
            val rows = run.rows(check)
            assertEquals(setOf(RowResult.OMITTED), rows.map { it.result }.toSet(), "$rows")
            assertTrue(rows.any { it.detail == "das Mittel sah keine Sperre" }, "$rows")
            assertTrue("${check.label} (" in run.report.toJson())
        }
    }

    /**
     * Trägt allein ein Fehlertext des Ziels Zugangsdaten, nennt der Aufrufer die Zeilen zur Antwort `NOT_APPLICABLE`;
     * ohne diese Angabe sind alle Zeilen `ERROR`.
     *
     * @spec SPEC-682 Nr. 2 g)
     */
    @Test
    fun `Antworten ohne Zugangsdaten verlangen die Angabe des Aufrufers`() {
        val world = FakeConnectorWorld(answersCarry = false)
        val stated = answers.map { ConnectorNotApplicable(it, null, "Erfolgsantworten tragen keine Zugangsdaten") }
        val run = world.run(world.setup(FakeConnectorWorld.NOT_APPLICABLE + stated))
        run.report.assertPassed()
        for (check in refusals) assertEquals(setOf(RowResult.PASS), run.rows(check).map { it.result }.toSet())
        val silent = world.run()
        for (check in answers + refusals) {
            assertEquals(setOf(RowResult.ERROR), silent.rows(check).map { it.result }.toSet())
        }
    }

    /**
     * Ruft der Connector das Ziel nach jeder Abweisung öfter auf, endet die Folge mit `FAIL`.
     *
     * @spec SPEC-682 Nr. 2 g)
     */
    @Test
    fun `eine Folge ohne Ende ist FAIL`() {
        val world = FakeConnectorWorld()
        var calls = 0
        val run = world.run {
            world.subject { real ->
                object : TargetConnector by real {
                    override fun list(session: TargetSession, resourceClass: String, cursor: String?) =
                        real.list(session, resourceClass, cursor).also {
                            val binding = session.binding.bindingId
                            val own = ResourceRef(ContractTenants.A, binding, resourceClass, "ohne-objekt")
                            var left = calls++ / 2
                            while (left-- > 0 && real.read(session, own) is ReadResult.Absent) Unit
                        }
                }
            }
        }
        val rows = run.rows(CREDENTIAL_ERROR_LIST)
        assertEquals(setOf(RowResult.FAIL), rows.map { it.result }.toSet())
        assertTrue(rows.all { "nach 1000 Abweisungen weiter" in it.detail.orEmpty() }, "$rows")
    }

    /**
     * Ein Ergebnis, das nicht aus einer Antwort des Ziels stammt, belegt nichts: weder ohne Zielaufruf noch, wenn das
     * Ziel jeden Aufruf abwies.
     *
     * @spec SPEC-682 Nr. 2 g)
     */
    @TestFactory
    fun `ein Ergebnis ohne Antwort des Ziels ist FAIL`(): List<DynamicTest> {
        val made = ReadResult.Found(
            emptyMap(), emptySet(), true, null, null, UndeclaredContent.UNDETERMINED, Persistence.PERSISTED,
        )
        fun run(change: (TargetConnector) -> TargetConnector) =
            FakeConnectorWorld().let { world -> world.run { world.subject(change = change) } }
        fun failed(run: ConnectorContractRun, check: ConnectorCheck, detail: String) {
            val rows = run.rows(check)
            assertEquals(setOf(RowResult.FAIL to detail), rows.map { it.result to it.detail }.toSet())
        }
        return listOf(
            dynamicTest("read ohne Zielaufruf") {
                val run = run { real ->
                    object : TargetConnector by real {
                        override fun read(session: TargetSession, resource: ResourceRef) = made
                    }
                }
                failed(run, CREDENTIAL_READ, "der Connector ruft das Ziel nicht auf")
            },
            dynamicTest("read übergeht die Abweisung") {
                val run = run { real ->
                    object : TargetConnector by real {
                        override fun read(session: TargetSession, resource: ResourceRef) =
                            made.also { real.read(session, resource) }
                    }
                }
                failed(run, CREDENTIAL_ERROR_READ, "read ohne angenommenen Zielaufruf liefert Found statt Unreadable")
            },
            dynamicTest("apply liest allein") {
                val run = run { real ->
                    object : TargetConnector by real {
                        override fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard) =
                            WriteOutcome.Applied(null).also { real.read(session, operation.resource) }
                    }
                }
                failed(run, CREDENTIAL_APPLY, "apply führt keinen schreibenden Zielaufruf aus")
            },
        )
    }

    private class Nested(
        val name: String,
        val detail: String,
        /** Antworten der Probe am eigenen Aufbau eines Durchgangs; danach ist er erreichbar. */
        val reachable: List<Boolean> = emptyList(),
        val builds: Boolean = true,
        val closes: Boolean = true,
    )

    private val nested = listOf(
        Nested("Fabrik", "Fabrik des Aufbaus: IllegalStateException", builds = false),
        Nested("Probe davor", "Testinstanz vor dem Fall nicht erreichbar", reachable = listOf(false)),
        Nested("Probe danach", "Testinstanz nach dem Fall nicht erreichbar", reachable = listOf(true, false)),
        Nested("Schließen", "Schließen des Aufbaus: IllegalStateException", closes = false),
    )

    private fun nestedRun(case: Nested, defect: ConnectorDefect?): ConnectorContractRun {
        val world = FakeConnectorWorld(defect)
        var open = 0
        return world.run {
            val inner = open > 0
            if (inner) check(case.builds) { "synthetisch" }
            open++
            val answers = case.reachable.takeIf { inner }.orEmpty().iterator()
            world.subject(
                environment = { !answers.hasNext() || answers.next() },
                onClose = {
                    open--
                    check(!inner || case.closes) { "synthetisch" }
                },
            )
        }
    }

    /**
     * Ist der eigene Aufbau eines Durchgangs nicht beobachtbar, sind genau die Zeilen zu den Zugangsdaten `ERROR`. Eine
     * gescheiterte bleibt `FAIL` und nennt es.
     *
     * @spec SPEC-087
     * @spec SPEC-682 Nr. 2 g)
     */
    @TestFactory
    fun `ein nicht beobachtbarer Durchgang ist ERROR`(): List<DynamicTest> = nested.map { case ->
        dynamicTest(case.name) {
            val rows = checkNotNull(nestedRun(case, null).evidence).rows.filter { it.result == RowResult.ERROR }
            assertEquals((answers + refusals).map { it.label }.toSet(), rows.map { it.row }.toSet())
            assertTrue(rows.all { case.detail in it.detail.orEmpty() }, "$rows")
            assertTrue(rows.none { "synthetisch" in it.detail.orEmpty() }, "$rows")
            val ran = case.builds && case.reachable.firstOrNull() != false
            val leaking = nestedRun(case, ConnectorDefect.CREDENTIAL_IN_READ).rows(CREDENTIAL_READ)
            assertEquals(setOf(if (ran) RowResult.FAIL else RowResult.ERROR), leaking.map { it.result }.toSet())
            assertTrue(leaking.all { case.detail in it.detail.orEmpty() }, "$leaking")
        }
    }
}
