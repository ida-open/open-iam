package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.security.rejection.IssuerRejections
import io.github.pt9912.openiam.iam.provisioning.OrderProcessor
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir

/** Rückruf, Beobachtungsadapter und Sperre des Replikats an den Worker-Fabriken beider Kompositionen. */
@Timeout(120)
internal class WorkerErrorCompositionTest {
    private val short = Duration.ofMillis(1)

    /** @spec SPEC-486 Nr. 5 a) und d) Rückruf mit Status 1 und Logzeile an jeder Fabrik. */
    @Test
    fun `jede Worker Fabrik ruft nach einem VM Fehler genau einmal das Ende der JVM mit Status 1`() {
        checkFatal(RecalculationRunner::class.java, "RECALCULATION") { base(it) { worker(idleWait = short).start() } }
        checkFatal(ProcessKernel::class.java, "PROCESS_") { base(it) { processWorker(short).start() } }
        checkFatal(IssuerRejections::class.java, "ISSUER_REJECTION_SUMMARY") {
            base(it) { issuerRejectionWorker().start() }
        }
        checkFatal(PseudonymKeyWork::class.java, "PSEUDONYMIZATION_RUN") {
            base(it) { checkNotNull(pseudonymizationWorker(short)).start() }
        }
        checkFatal(OrderProcessor::class.java, "PROVISIONING_ORDER") {
            base(it) { AutoCloseable {}.also { assertEquals(0, provisioningWorker().runOnce()) } }
        }
        checkFatal(RecalculationRunner::class.java, "RECALCULATION") { endJvm ->
            val app = model(endJvm)
            Running(app.worker().start(), app)
        }
    }

    private fun WorkerProbe.base(endJvm: (Int) -> Unit, start: Basiskomposition.() -> AutoCloseable): Running {
        val app = base(endJvm)
        return Running(app.start(), app)
    }

    private fun checkFatal(target: Class<*>, operation: String, start: WorkerProbe.((Int) -> Unit) -> Running) {
        val ended = CopyOnWriteArrayList<Int>()
        val probe = WorkerProbe(target, OutOfMemoryError("geheim"))
        probe.start { ended += it }
            .use { assertTrue(WorkerProbe.await { ended.isNotEmpty() }, "kein Rückruf für $operation") }
        assertEquals(listOf(1), ended, operation)
        assertTrue(probe.lines.isNotEmpty(), operation)
        for (line in probe.lines) {
            assertEquals(setOf("operation", "error"), line.fields.keys)
            assertEquals("VIRTUAL_MACHINE_ERROR", line.fields["error"])
            assertTrue(line.fields.getValue("operation").startsWith(operation), line.fields.toString())
        }
    }

    /**
     * Die Voreinstellung in einer eigenen JVM je Komposition. Ihr Shutdown-Hook läuft nicht.
     *
     * @spec SPEC-486 Nr. 5 a) `Runtime.halt(1)`
     */
    @Test
    fun `ohne Angabe endet die JVM mit Status 1 und ohne Shutdown Hook`(@TempDir directory: Path) {
        for (composition in listOf("base", "model")) {
            val output = directory.resolve(composition)
            val process = ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-Xmx192m",
                "-cp", System.getProperty("java.class.path"), HaltChild::class.java.name, composition,
            ).redirectErrorStream(true).redirectOutput(output.toFile()).start()
            try {
                assertTrue(process.waitFor(50, TimeUnit.SECONDS), "$composition läuft weiter")
            } finally {
                process.destroyForcibly()
            }
            val text = Files.readString(output)
            assertEquals(1, process.exitValue(), text)
            assertTrue(HaltChild.STARTED in text, text)
            assertTrue(HaltChild.HOOK !in text, text)
        }
    }

    /**
     * Sperre im Replikat bis zum Neustart, an beiden Kompositionen.
     *
     * @spec SPEC-486 Nr. 5 c)
     * @spec SPEC-992 Momentwert 1 mit `work`
     */
    @Test
    fun `eine angehaltene Arbeit bleibt für jeden Worker des Replikats gesperrt und für kein anderes`() {
        checkHalted { probe ->
            val app = probe.base { error("kein VM-Fehler") }
            Replica({ app.worker(idleWait = short) }, app)
        }
        checkHalted { probe ->
            val app = probe.model { error("kein VM-Fehler") }
            Replica(app::worker, app)
        }
    }

    private fun checkHalted(open: (WorkerProbe) -> Replica) {
        val probe = WorkerProbe(RuleActivationWork::class.java, LinkageError("Probe"))
        open(probe).use { replica ->
            val existing = replica.worker()
            val first = replica.worker().start()
            assertTrue(probe.reached())
            assertTrue(probe.continues(), "die übrigen Arbeiten halten an")
            val halted = listOf("blf.work.halted" to Sample(1.0, mapOf("work" to "RULE_ACTIVATION")))
            assertEquals(halted, probe.halted())
            existing.start()
            first.close()
            assertEquals(halted, probe.halted())
            assertTrue(probe.continues(), "der zweite Worker läuft nicht")
            existing.close()
            replica.worker().start().use { assertTrue(probe.continues(), "der neue Worker läuft nicht") }
            assertEquals(1, probe.calls.get())
            assertEquals(halted, probe.halted())
            checkAccepted(open)
        }
        assertTrue(probe.halted().isEmpty())
        checkAccepted(open)
    }

    /** Ein weiteres Replikat, neben dem ersten oder nach dessen Ende, nimmt die Arbeit an. */
    private fun checkAccepted(open: (WorkerProbe) -> Replica) {
        val probe = WorkerProbe(RuleActivationWork::class.java)
        open(probe).use { replica ->
            replica.worker().start().use { assertTrue(probe.reached(), "das andere Replikat nimmt die Arbeit nicht an") }
        }
    }

    /**
     * Die IAM-Arbeit vor ihrer Übernahme, Sperre im Replikat bis zum Neustart.
     *
     * @spec SPEC-531 Nr. 5
     * @spec SPEC-993 Momentwert 1 mit `work`
     */
    @Test
    fun `eine angehaltene Provisionierung bleibt für jeden Worker des Replikats gesperrt`() {
        val probe = WorkerProbe(OrderProcessor::class.java, LinkageError("Probe"))
        probe.base { error("kein VM-Fehler") }.use { app ->
            val existing = app.provisioningWorker()
            val first = app.provisioningWorker()
            assertEquals(0, first.runOnce())
            assertEquals(1, probe.calls.get())
            val halted = listOf("iam.work.halted" to Sample(1.0, mapOf("work" to "PROVISIONING_ORDER")))
            first.runOnce()
            existing.runOnce()
            app.provisioningWorker().runOnce()
            assertEquals(1, probe.calls.get())
            assertEquals(halted, probe.halted())
            app.worker(idleWait = short).start().use { assertTrue(probe.continues(), "die Neuberechnung hält an") }
            checkProvisioned()
        }
        assertTrue(probe.halted().isEmpty())
        checkProvisioned()
    }

    private fun checkProvisioned() {
        val probe = WorkerProbe(OrderProcessor::class.java)
        probe.base { error("kein VM-Fehler") }.use { it.provisioningWorker().runOnce() }
        assertEquals(1, probe.calls.get())
    }

    private class Running(private val worker: AutoCloseable, private val app: AutoCloseable) : AutoCloseable {
        override fun close() = worker.use { app.use { } }
    }

    private class Replica(val worker: () -> RecalculationWorker, private val app: AutoCloseable) : AutoCloseable by app
}
