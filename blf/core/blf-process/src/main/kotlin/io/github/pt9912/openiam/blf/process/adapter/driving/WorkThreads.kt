package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.model.WorkerErrors
import java.time.Duration
import java.util.concurrent.locks.Condition
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/** Zeitpunkt und Warten der Fäden eines Workers. */
internal interface WorkerTime {
    fun nanoTime(): Long

    /** Wartet als Halter von [lock] auf ein Signal an [changed], höchstens [nanos]. */
    fun await(lock: ReentrantLock, changed: Condition, nanos: Long)
}

internal object SystemWorkerTime : WorkerTime {
    override fun nanoTime(): Long = System.nanoTime()

    override fun await(lock: ReentrantLock, changed: Condition, nanos: Long) {
        changed.awaitNanos(nanos)
    }
}

/**
 * Die Daemon-Fäden eines Workerlaufs: Jeder ruft [run] mit der nächsten fälligen Arbeit aus [rounds]. Ein Faden,
 * dessen Unterbrechungszeichen gesetzt ist, beginnt keine Arbeit mehr und endet.
 */
internal class WorkThreads(
    private val rounds: WorkRounds,
    private val time: WorkerTime,
    private val idleWait: Duration,
    private val errors: WorkerErrors,
    private val failed: (RuntimeException) -> Unit,
    private val run: (BackgroundWork) -> WorkResult,
) {
    private val lock = ReentrantLock()
    private val changed = lock.newCondition()
    private var stopped = false
    private var running = 0
    private var threads = mutableListOf<Thread>()

    fun start(count: Int) = lock.withLock {
        threads = MutableList(count) { index -> Thread(::loop, "process-step-$index").apply { isDaemon = true } }
        threads.forEach { it.start() }
    }

    /**
     * Ab dem Aufruf beginnt kein Faden mehr eine Arbeit. Wartet höchstens [timeout] auf die laufenden Aufrufe, ohne
     * ihre Fäden zu unterbrechen, und nennt die Zahl derer, die danach noch laufen. Eine Unterbrechung des aufrufenden
     * Fadens beendet das Warten; sein Unterbrechungszeichen bleibt gesetzt. Läuft kein Aufruf mehr, wartet sie im Rest
     * der Frist auch auf das Ende der Fäden.
     */
    fun stop(timeout: Duration): Int {
        val begun = time.nanoTime()
        val limit = minOf(timeout, LONGEST).toNanos()
        fun left() = limit - (time.nanoTime() - begun)
        val unfinished = lock.withLock {
            halt()
            if (Thread.currentThread() in threads) return running
            while (running > 0 && left() > 0) if (!await(left())) break
            running
        }
        if (unfinished == 0) joinAll(::left)
        return unfinished
    }

    /** Ein anderer Faden darf seinen schon begonnenen Aufruf beenden. */
    private fun halt() = lock.withLock {
        stopped = true
        changed.signalAll()
    }

    private fun joinAll(left: () -> Long) = try {
        threads.forEach { it.join(Duration.ofNanos(maxOf(0, left()))) }
    } catch (interrupted: InterruptedException) {
        Thread.currentThread().interrupt()
    }

    private fun loop() {
        while (true) {
            val call = next() ?: return
            var rest: Boolean? = null
            var replace = false
            try {
                val result = errors.run(call.work.name, ::halt) { run(call.work) }
                rest = result?.more
                replace = result == null && errors.allowed(call.work.name)
            } catch (failure: RuntimeException) {
                failed(failure)
            } finally {
                lock.withLock {
                    running--
                    rounds.finish(call, rest, time.nanoTime(), replace)
                    changed.signalAll()
                }
            }
            if (replace) {
                replaceAfterWait()
                return
            }
        }
    }

    /** [stop] und der Fadenwechsel entscheiden unter derselben Sperre, wer noch anfangen darf. */
    private fun replaceAfterWait(): Unit = lock.withLock {
        val before = Thread.currentThread()
        val until = time.nanoTime() + idleWait.toNanos()
        while (!stopped && !before.isInterrupted) {
            val left = until - time.nanoTime()
            if (left <= 0) {
                val next = Thread({ follow(before) }, before.name).apply { isDaemon = true }
                threads[threads.indexOf(before)] = next
                next.start()
                return
            }
            if (!await(left)) return
        }
    }

    private fun follow(before: Thread) {
        try {
            before.join()
            loop()
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    /** Der nächste Aufruf dieses Fadens; `null`, wenn er enden soll. */
    private fun next(): WorkRounds.Call? = lock.withLock {
        while (!stopped && !Thread.currentThread().isInterrupted) {
            val now = time.nanoTime()
            val call = rounds.begin(now)
            if (call != null) {
                running++
                return call
            }
            if (!await(rounds.wait(now))) break
        }
        null
    }

    /** Falsch, wenn der Faden unterbrochen wurde. */
    private fun await(nanos: Long): Boolean = try {
        time.await(lock, changed, nanos)
        true
    } catch (interrupted: InterruptedException) {
        Thread.currentThread().interrupt()
        false
    }

    private companion object {
        /** Größte Frist, deren Nanosekunden ein `Long` hält. */
        val LONGEST: Duration = Duration.ofNanos(Long.MAX_VALUE)
    }
}
