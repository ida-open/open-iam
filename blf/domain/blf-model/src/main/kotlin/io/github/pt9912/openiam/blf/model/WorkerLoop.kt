package io.github.pt9912.openiam.blf.model

import java.time.Duration

/**
 * Zustand eines Workers mit unterbrechbarer Pause. Im Fehlerfall beendet [halt] die Pausen sofort,
 * ohne auf laufende Aufrufe zu warten. Nur [close] von außen wartet auf das Ende der Fäden.
 * Der Driving Adapter hält beim Eintragen und Starten der Fäden die Sperre dieses Objekts.
 */
class WorkerLoop {
    val errors = WorkerErrors()
    private val threads = mutableListOf<Thread>()
    private val waiting = mutableSetOf<Thread>()

    @Volatile
    private var stopped = false

    @Synchronized
    fun open() {
        check(threads.isEmpty()) { "der Worker läuft schon" }
        errors.open()
        stopped = false
    }

    /** Der Adapter startet [next] noch unter derselben Sperre, bevor ein Schließen ihn erreichen kann. */
    @Synchronized
    fun register(next: Thread, before: Thread? = null) {
        if (before == null) threads += next
        else threads[threads.indexOf(before)] = next
    }

    /** Der neue Faden wartet auf das Ende seines Vorgängers, bevor er den Port aufrufen darf. */
    fun ready(before: Thread?): Boolean = try {
        before?.join()
        active()
    } catch (_: InterruptedException) {
        Thread.currentThread().interrupt()
        false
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
