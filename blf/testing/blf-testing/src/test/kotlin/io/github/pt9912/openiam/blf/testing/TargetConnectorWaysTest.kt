package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.ResourceRef
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession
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
}
