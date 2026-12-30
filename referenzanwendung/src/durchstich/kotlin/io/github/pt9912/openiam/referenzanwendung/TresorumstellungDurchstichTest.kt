package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditReidentificationPhase
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PseudonymizationRunKind
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus.COMPLETED
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus.PENDING
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus.QUARANTINED
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus.RUNNING
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.registry
import java.nio.file.Path
import java.sql.SQLException
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Ein eigener Mandant je Lauf. Die Objekte tragen je einen rückführbaren Wert in pin.
 *
 * @spec PSEUDO-E2E-009 rückführbar
 * @spec SPEC-242 Scanner und steuerbare Uhr
 * @spec LH-QA-33 Schlüsselwechsel und Laufereignisse in der Basiskomposition
 * @spec LH-RB-12 Audit und Ausgaben
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class TresorumstellungDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("vault_migration", Referenzschema.registry(registry), work)
        ProtectedValuesFixture.install(url)
    }

    /**
     * Die Stichprobe umfasst beide Seiten der Gruppengrenze. Nach der Vernichtung des alten Siegelschlüssels
     * liefern Abfrage und Rückführung für jedes Objekt dieselbe Kennung und denselben Klartext.
     *
     * @spec LH-FA-33 Boundary Wechsel des Schlüssels, rückführbar
     * @spec SPEC-241 Nr. 2 a), b), e) und Nr. 3
     * @spec SPEC-239 Nr. 7 b)
     * @spec SPEC-484 Nr. 3
     */
    @Test
    fun `die Umstellung erhält den Objektstand und die Treffer auch zwischen beiden Gruppen`() =
        scannedRekey(url, "migration-full") { scan ->
            val values = populate(scan)
            val state = objectRows()
            val sample = listOf(values.first(), values[499], values.last())
            fun checkValues() {
                assertEquals(state, objectRows())
                for ((id, plain) in sample) {
                    assertEquals(setOf(id), selectByText("pin", plain))
                    assertEquals(ClearValue(plain), recover(id, "pin"))
                }
            }
            checkValues()
            val run = start()
            assertEquals(PENDING, run.status)
            assertEquals(0L, run.processed)
            assertNull(run.total)
            assertNull(run.unreadable)
            checkValues()
            heldAtCommit({ step() }, Regex("reseal_entry"), after = true) {
                val running = readRun(run)
                assertEquals(RUNNING, running.status)
                assertEquals(500L, running.processed)
                assertEquals(501L, running.total)
                assertEquals("vault-2", entry(values[499].first, "pin")?.sealKeyId)
                assertEquals("vault-1", entry(values.last().first, "pin")?.sealKeyId)
                checkValues()
            }
            step()
            val complete = readRun(run)
            assertEquals(COMPLETED, complete.status)
            assertEquals(501L, complete.processed)
            assertEquals(501L, complete.total)
            assertEquals(0L, complete.unreadable)
            checkValues()
            migrations(run, 501L)
            now = now.plusSeconds(86400)
            finish()
            val runs = runsOf()
            assertEquals(setOf("phone", "pin"), runs.map { it.attributeId }.toSet())
            assertTrue(runs.all { it.sealKeyId == "vault-2" && it.status == COMPLETED })
            val destroyed = AbweichendeSicht(stand).apply {
                shown = { if (it.keyId == "vault-1") it.copy(destroyedAt = now) else it }
            }
            replica(destroyed).use { on ->
                finish(on)
                for ((id, plain) in values) {
                    assertEquals(setOf(id), selectByText("pin", plain, on))
                    assertEquals(ClearValue(plain), recover(id, "pin", on))
                }
            }
            assertEquals(state, objectRows())
            migrations(run, 501L)
        }

    /**
     * Der Ausfall trifft schon die erste Gruppe. Erst nach berechtigter Wiederaufnahme wird der Eintrag geöffnet.
     *
     * @spec SPEC-484 Nr. 3 und 4
     * @spec SPEC-239 Nr. 7 b)
     */
    @Test
    fun `ohne Recht bleibt der Lauf in Quarantäne mit Recht schließt er ab`() =
        scannedRekey(url, "migration-rights") { scan ->
            val (id, plain) = populate(scan, 1).single()
            val run = start()
            outage(run)
            migrations(run, 0L)
            val denied = assertThrows<BlfException> { app.pseudonymizationRuns.resume(caller, run.runId, "denied") }
            scan.error(denied)
            assertEquals(ErrorCode.ACCESS_DENIED, denied.code)
            assertEquals(QUARANTINED, readRun(run).status)
            resume(run)
            migrations(run, 0L, 1L)
            assertEquals(ClearValue(plain), recover(id, "pin"))
        }

    /**
     * Die erste Gruppe ist festgeschrieben, bevor die zweite den Tresor nicht mehr erreicht.
     *
     * @spec LH-FA-33 Boundary Wechsel des Schlüssels, Anzahl der Objekte je Lauf
     * @spec SPEC-239 Nr. 7 b)
     * @spec SPEC-241 Nr. 2 a), e)
     * @spec SPEC-484 Nr. 4
     */
    @Test
    fun `nach Ausfall an der zweiten Gruppe öffnet die Wiederaufnahme genau ein Objekt`() =
        scannedRekey(url, "migration-resume") { scan ->
            val values = populate(scan)
            val run = start()
            step()
            assertEquals(500L, readRun(run).processed)
            outage(run)
            migrations(run, 500L)
            resume(run)
            assertEquals(501L, readRun(run).processed)
            migrations(run, 500L, 1L)
            val (id, plain) = values.last()
            assertEquals(ClearValue(plain), recover(id, "pin"))
        }

    private fun populate(scan: ReidentificationScanner, count: Int = 501) = (1..count).map {
        val plain = "Tresorprobe-$it-Ende"
        scan.create(mapOf("pin" to plain)) to plain
    }.sortedBy { it.first.toString() }

    private fun ProtectedValuesFixture.start(): PseudonymizationRunView {
        step()
        stand.introduce(tenant, "mac-2", KeyPurpose.MAC, 256, now)
        stand.introduce(tenant, "vault-2", KeyPurpose.VAULT, 256, now)
        reconcile()
        pinFirst()
        return runsOf().single { it.attributeId == "pin" }.also {
            assertEquals(PseudonymizationRunKind.REKEY_VAULT, it.kind)
            assertEquals("vault-2", it.sealKeyId)
        }
    }

    private fun ProtectedValuesFixture.readRun(run: PseudonymizationRunView) =
        app.pseudonymizationRuns.read(caller.copy(permissions = setOf("runs")), run.runId)

    private fun ProtectedValuesFixture.outage(run: PseudonymizationRunView) {
        repeat(8) {
            var failed = false
            observed({ _, sql ->
                if ("get_entry_for_update" in sql) {
                    failed = true
                    throw SQLException("Tresor", "08000")
                }
            }) { step() }
            assertTrue(failed)
            now = now.plusSeconds(301)
        }
        assertEquals(QUARANTINED, readRun(run).status)
    }

    private fun ProtectedValuesFixture.resume(run: PseudonymizationRunView) {
        app.pseudonymizationRuns.resume(caller.copy(permissions = setOf("runs")), run.runId, "again")
        assertEquals(PENDING, readRun(run).status)
        finish()
        assertEquals(COMPLETED, readRun(run).status)
    }

    private fun ProtectedValuesFixture.migrations(run: PseudonymizationRunView, vararg counts: Long) {
        val events = grantEvents().filter { it.objectRef.id == run.runId.toString() }
        assertEquals(counts.toList(), events.map { it.reidentification?.objectCount })
        for (event in events) {
            assertEquals(ObjectRef("PSEUDONYMIZATION_RUN", null, run.runId.toString(), null), event.objectRef)
            assertEquals("EXECUTED", event.outcome)
            assertEquals(AuditReidentificationPhase.MIGRATION, event.reidentification?.phase)
        }
    }
}

internal fun scannedRekey(url: String, name: String, run: ProtectedValuesFixture.(ReidentificationScanner) -> Unit) =
    ProtectedValuesFixture(url, name).use { world ->
        val random = Random(242)
        world.keys.tokenBytes = { random.nextBytes(it) }
        val scan = ReidentificationScanner(world)
        val outputs = recordOutputs { world.run(scan) }
        scan.checkOutputs(outputs)
    }
