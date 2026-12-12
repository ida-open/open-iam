package io.github.pt9912.openiam.blf.testing

import java.time.Duration
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Uhr der Fälle (ADR-0106 Nr. 1 a)): Zeitpunkt, Warten mit Frist und Start von Hintergrundarbeit. Jedes Warten des
 * Testkits und der Doubles geht über eine Uhr; [wall] wartet auf der Wanduhr, [ManualContractClock] auf einer Uhr, die
 * vorgestellt wird, sobald alle über sie gestarteten Fäden auf ihr warten. Die Uhr der Fälle ist nicht die fachliche Uhr
 * eines Adapters (`setNow`).
 *
 * Diese Datei ist der einzige Ort des Testkits, der auf der Wanduhr wartet (`SOLID-ZEIT-01`, ADR-0106 Nr. 3 c)).
 */
interface ContractClock {
    /** Zeitpunkt der Uhr in Nanosekunden; allein Differenzen zweier Werte derselben Uhr tragen Bedeutung. */
    fun nanoTime(): Long

    /**
     * Wartet bis zu [timeout], dass [condition] wahr wird; wahr, wenn sie es wurde. Der wartende Faden wertet
     * [condition] aus, nach jeder Änderung, die [changed] meldet, und nach jedem Vorstellen der Uhr.
     */
    fun awaitUntil(timeout: Duration, condition: () -> Boolean): Boolean

    /** Wartet [duration] auf der Uhr. */
    fun sleep(duration: Duration) {
        awaitUntil(duration) { false }
    }

    /** Meldet eine Änderung an einem Zustand, auf den ein Warten über [awaitUntil] blickt. */
    fun changed()

    /** Startet [work] als Hintergrundarbeit in einem eigenen Daemon-Faden namens [name]. */
    fun start(name: String, work: () -> Unit): Thread

    companion object {
        /** Die Wanduhr: Fälle gegen echte Adapter (ADR-0106 Nr. 2). */
        fun wall(): ContractClock = WallContractClock
    }
}

private object WallContractClock : ContractClock {
    private val lock = ReentrantLock()
    private val wake = lock.newCondition()
    private var version = 0L

    override fun nanoTime(): Long = System.nanoTime()

    override fun awaitUntil(timeout: Duration, condition: () -> Boolean): Boolean {
        val limit = System.nanoTime() + saturatedNanos(timeout)
        while (true) {
            val seen = lock.withLock { version }
            if (condition()) return true
            val remaining = limit - System.nanoTime()
            if (remaining <= 0) return false
            lock.withLock {
                if (version == seen) wake.awaitNanos(minOf(remaining, POLL_NANOS))
            }
        }
    }

    override fun changed() = lock.withLock {
        version++
        wake.signalAll()
    }

    override fun start(name: String, work: () -> Unit): Thread = Thread({
        try {
            work()
        } finally {
            changed()
        }
    }, name).apply { isDaemon = true }.also { it.start() }

    /** Eine Änderung am Zustand eines echten Adapters meldet niemand; das Warten sieht in diesem Abstand nach. */
    private const val POLL_NANOS = 1_000_000L
}

/**
 * Uhr der Fälle gegen Doubles (ADR-0106 Nr. 1 b) und c)). Die Zeit steht, bis ein Faden sie vorstellt: [advance] oder
 * ein Warten über [awaitUntil] in einem Faden, den diese Uhr nicht gestartet hat (etwa der Faden des Falls). Vorgestellt
 * wird erst, wenn jeder über [start] gestartete Faden auf der Uhr wartet oder fertig ist, und je Schritt höchstens bis zur
 * nächsten fälligen Frist eines wartenden Fadens; dann wacht jeder wartende Faden auf und wertet seine Bedingung neu aus.
 *
 * Ein gestarteter Faden, der außerhalb der Uhr blockiert oder ohne Warten auf ihr kreist, hält das Vorstellen an; vergeht
 * [wallLimit] Wandzeit, ohne dass die Uhr vorgestellt wurde, endet das Warten mit [ContractError] (`ERROR` nach SPEC-087),
 * nie mit einem Ergebnis. Bis dahin schläft der vorstellende Faden auf jeder Änderung. Die Zeit läuft nie zurück, und
 * nur ein Vorstellen setzt die Wandzeit-Schranke zurück.
 */
class ManualContractClock(private val wallLimit: Duration = Duration.ofSeconds(DEFAULT_WALL_LIMIT_SECONDS)) :
    ContractClock {
    private val lock = ReentrantLock()
    private val wake = lock.newCondition()
    private var now = 0L

    /** Zählt Änderungen, die wartende Fäden wecken: [changed] und das Vorstellen. */
    private var changes = 0L

    /** Zählt jeden Übergang eines gestarteten Fadens; ein vorstellender Faden wertet danach seine Bedingung neu aus. */
    private var epoch = 0L

    /** Gestartete, nicht beendete Fäden; der Wert ist die Frist, solange der Faden auf der Uhr wartet, sonst `null`. */
    private val started = HashMap<Thread, Long?>()

    override fun nanoTime(): Long = lock.withLock { now }

    /** Stellt die Uhr um [by] vor, Schritt für Schritt über die Fristen der wartenden Fäden. */
    fun advance(by: Duration) {
        check(Thread.currentThread() !in lock.withLock { started.keys }) {
            "advance aus einem Faden der Uhr hielte die Uhr an"
        }
        drive(by) { false }
    }

    override fun awaitUntil(timeout: Duration, condition: () -> Boolean): Boolean {
        val own = lock.withLock { Thread.currentThread() in started }
        return if (own) wait(timeout, condition) else drive(timeout, condition)
    }

    override fun changed() = lock.withLock {
        changes++
        epoch++
        wakeAll()
    }

    override fun start(name: String, work: () -> Unit): Thread {
        val thread = Thread({
            try {
                work()
            } finally {
                lock.withLock {
                    started.remove(Thread.currentThread())
                    changes++
                    epoch++
                    wakeAll()
                }
            }
        }, name).apply { isDaemon = true }
        lock.withLock {
            started[thread] = null
            epoch++
        }
        thread.start()
        return thread
    }

    /** Warten eines gestarteten Fadens: Er schläft, bis eine Änderung oder das Vorstellen ihn weckt. */
    private fun wait(timeout: Duration, condition: () -> Boolean): Boolean {
        val me = Thread.currentThread()
        val deadline = lock.withLock { plus(now, timeout) }
        while (true) {
            val seen = lock.withLock { changes }
            if (condition()) return true
            lock.withLock {
                if (now >= deadline) return false
                if (changes != seen) return@withLock
                started[me] = deadline
                epoch++
                wake.signalAll()
                try {
                    while (started[me] != null) wake.await()
                } finally {
                    started[me] = null
                }
            }
        }
    }

    /** Warten eines fremden Fadens: Er stellt die Uhr vor, sobald alle gestarteten Fäden auf ihr warten. */
    private fun drive(timeout: Duration, condition: () -> Boolean): Boolean {
        val deadline = lock.withLock { plus(now, timeout) }
        var advanced = System.nanoTime()
        while (true) {
            val seen = lock.withLock { epoch }
            if (condition()) return true
            lock.withLock {
                val left = saturatedNanos(wallLimit) - (System.nanoTime() - advanced)
                if (left <= 0) throw ContractError("die Uhr steht, ein Faden kommt nicht zur Ruhe: ${running()}")
                if (epoch != seen) return@withLock
                if (quiet()) {
                    if (now >= deadline) return false
                    val next = minOf(deadline, started.values.filterNotNull().minOrNull() ?: deadline)
                    if (next > now) {
                        now = next
                        advanced = System.nanoTime()
                    }
                    changes++
                    epoch++
                    wakeAll()
                    return@withLock
                }
                wake.awaitNanos(left)
            }
        }
    }

    private fun quiet() = started.values.all { it != null }

    private fun running() = started.filterValues { it == null }.keys.map { it.name }

    private fun wakeAll() {
        started.keys.toList().forEach { started[it] = null }
        wake.signalAll()
    }

    private fun plus(base: Long, duration: Duration): Long {
        val nanos = saturatedNanos(duration)
        return if (Long.MAX_VALUE - base < nanos) Long.MAX_VALUE else base + nanos
    }

    private companion object {
        const val DEFAULT_WALL_LIMIT_SECONDS = 5L
    }
}

private fun saturatedNanos(duration: Duration): Long = try {
    maxOf(0L, duration.toNanos())
} catch (_: ArithmeticException) {
    if (duration.isNegative) 0L else Long.MAX_VALUE
}
