package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.HaltedWork
import io.github.pt9912.openiam.blf.model.WorkerErrors
import io.github.pt9912.openiam.blf.process.adapter.driving.ProcessWorker
import io.github.pt9912.openiam.blf.security.adapter.driving.PseudonymizationRunWorker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue

/** Fehler gezielt nur bei der Meldung des Aufschubs. Der Worker hat eine eigene Logzeile. */
internal class WorkerSignals(
    private val point: String = "", private val problem: Throwable? = null,
    private val stopped: CountDownLatch? = null, expectedLines: Int = 1,
) : ObservabilityPort by MemoryObservability(null) {
    val reports = CopyOnWriteArrayList<String>()
    val tenants = CopyOnWriteArrayList<String>()
    val lines = CopyOnWriteArrayList<LogEntry>()
    val reported = CountDownLatch(expectedLines)
    private val readers = ConcurrentHashMap<() -> List<Sample>, String>()

    /** Ein Replikat für alle über [bind] gebundenen Worker. */
    val replica = HaltedWork()

    override fun count(name: String, delta: Long, attributes: Map<String, String>) {
        if (name.endsWith(".work.tenant.failed")) tenants += name
        if (name == "blf.process.step.deferred") signal("count")
    }

    override fun log(entry: LogEntry) {
        if (entry.message == "Prozessschritt wird ohne Versuch wiederholt") signal("log")
        if (entry.message == "Hintergrundarbeit im Mandanten gescheitert") tenants += "log"
        if ("error" in entry.fields) {
            lines += entry
            reported.countDown()
            if (point == "worker" && problem != null) throw problem
        }
    }

    override fun gauge(name: String, read: () -> List<Sample>): Registration {
        readers[read] = name
        stopped?.countDown()
        return Registration { readers.remove(read) }
    }

    fun values() = readers.flatMap { (read, name) -> read().map { name to it } }

    fun bind(errors: WorkerErrors, callback: ((VirtualMachineError) -> Unit)? = null) {
        errors.bind(replica, FrameworkLog(this, Clock { Instant.EPOCH }, "worker"), callback)
    }

    /**
     * Hält den zweiten Faden eines Prozessworkers in `PROCESS_ABORT` fest, bis der Fehler gemeldet ist. Der erste Aufruf
     * von `PROCESS_STEP` bleibt so unabhängig von seiner Dauer allein.
     */
    fun alone(port: BackgroundWorkPort) = BackgroundWorkPort { work, scope ->
        if (work == BackgroundWork.PROCESS_ABORT) reported.await()
        port.runDue(work, scope)
    }

    /** Führt den echten Port im Worker aus. Eine andere Prozessarbeit belegt den Weiterlauf nach dem Anhalten. */
    fun checkStopped(port: BackgroundWorkPort, work: BackgroundWork, failure: Error) {
        val delay = Duration.ofMillis(100)
        val fatal = AtomicReference<VirtualMachineError>()
        val thrown = AtomicReference<Error>()
        val calls = AtomicInteger()
        val failing = AtomicReference<Thread>()
        val continued = CountDownLatch(2)
        val wrapped = BackgroundWorkPort { type, scope ->
            if (type != work) {
                if (reported.count == 0L && type == BackgroundWork.PROCESS_ABORT) continued.countDown()
                WorkResult(0, false)
            } else {
                calls.incrementAndGet()
                try {
                    port.runDue(type, scope)
                } catch (problem: Error) {
                    failing.set(Thread.currentThread())
                    thrown.set(problem)
                    throw problem
                }
            }
        }
        val step = work == BackgroundWork.PROCESS_STEP
        val worker = if (step) {
            ProcessWorker(alone(wrapped), delay).also { bind(it.errors, fatal::set) }.start()
        } else {
            PseudonymizationRunWorker(wrapped, delay).also { bind(it.errors, fatal::set) }.start()
        }
        worker.use {
            reported.await()
            if (failure !is VirtualMachineError) {
                if (step) continued.await() else failing.get().join()
            }
        }
        val halted = listOf("blf.work.halted" to Sample(1.0, mapOf("work" to work.name)))
        assertEquals(if (failure is VirtualMachineError) emptyList() else halted, values())
        replica.close()
        assertEquals(1, calls.get())
        assertSame(failure, thrown.get())
        assertSame(failure as? VirtualMachineError, fatal.get())
        assertTrue(values().isEmpty())
    }

    private fun signal(name: String) {
        reports += name
        if (name == point && problem != null) throw problem
    }
}
