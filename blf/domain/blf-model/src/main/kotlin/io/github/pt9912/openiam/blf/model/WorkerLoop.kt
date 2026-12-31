package io.github.pt9912.openiam.blf.model

import java.time.Duration

/**
 * Daemon-Fäden eines Workers mit unterbrechbarer Pause. Im Fehlerfall beendet [halt] die Pausen sofort,
 * ohne auf laufende Aufrufe zu warten. Nur [close] von außen wartet auf das Ende der Fäden.
 */
class WorkerLoop {
    val errors = WorkerErrors()
    private val threads = mutableListOf<Thread>()
    private val waiting = mutableSetOf<Thread>()

    @Volatile
    private var stopped = false

    @Synchronized
    fun start(count: Int, name: (Int) -> String, loop: () -> Unit, prepare: () -> Unit = {}) {
        check(threads.isEmpty()) { "der Worker läuft schon" }
        errors.open()
        prepare()
        stopped = false
        repeat(count) { index ->
            val thread = Thread(loop, name(index)).apply { isDaemon = true }
            threads += thread
            thread.start()
        }
    }

    fun active(): Boolean = !stopped && !Thread.currentThread().isInterrupted

    @Synchronized
    fun halt() {
        stopped = true
        waiting.forEach { it.interrupt() }
    }

    fun pause(delay: Duration, wait: (Duration) -> Unit = Thread::sleep): Boolean {
        val thread = Thread.currentThread()
        synchronized(this) {
            if (!active()) return false
            waiting += thread
        }
        try {
            wait(delay)
            return active()
        } catch (_: InterruptedException) {
            thread.interrupt()
            return false
        } finally {
            synchronized(this) { waiting -= thread }
        }
    }

    /** Der Nachfolger wird nach der Pause eingetragen und beginnt erst nach Ende des Vorgängers. */
    fun replaceAfter(delay: Duration, loop: () -> Unit) {
        if (!pause(delay)) return
        val before = Thread.currentThread()
        synchronized(this) {
            if (!active()) return
            val index = threads.indexOf(before)
            if (index < 0) return
            val next = Thread({
                try {
                    before.join()
                    if (active()) loop()
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                }
            }, before.name).apply { isDaemon = true }
            threads[index] = next
            next.start()
        }
    }

    fun close() {
        val ending = synchronized(this) {
            halt()
            if (Thread.currentThread() in threads) emptyList() else threads.toList()
        }
        errors.close()
        ending.forEach { it.interrupt() }
        ending.forEach { it.join() }
        synchronized(this) { threads.removeAll(ending.toSet()) }
    }
}
