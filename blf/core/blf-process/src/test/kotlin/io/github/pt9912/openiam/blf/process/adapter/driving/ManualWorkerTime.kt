package io.github.pt9912.openiam.blf.process.adapter.driving

import java.time.Duration
import java.util.concurrent.locks.Condition
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Zeit der Fäden, die allein [advance] vorstellt; ein Warten endet durch ein Signal, nie durch die Wanduhr. Jedes
 * Warten des Falls endet mit der Zeitgrenze des Falls.
 */
internal class ManualWorkerTime : WorkerTime {
    private val own = ReentrantLock()
    private val arrived = own.newCondition()
    private var now = Long.MAX_VALUE - 1_000_000_000L
    private var epoch = 0

    /** Je wartendem Faden seine Sperre, sein Signal und die Vorstellung, in der er zu warten begann. */
    private val waiting = mutableMapOf<Thread, Triple<ReentrantLock, Condition, Int>>()

    override fun nanoTime(): Long = own.withLock { now }

    override fun await(lock: ReentrantLock, changed: Condition, nanos: Long) {
        own.withLock {
            waiting[Thread.currentThread()] = Triple(lock, changed, epoch)
            arrived.signalAll()
        }
        try {
            changed.await()
        } finally {
            own.withLock {
                waiting.remove(Thread.currentThread())
                arrived.signalAll()
            }
        }
    }

    fun advance(by: Duration) {
        val sleepers = own.withLock {
            now += by.toNanos()
            epoch++
            waiting.values.toList()
        }
        sleepers.forEach { (lock, changed, _) -> lock.withLock { changed.signalAll() } }
    }

    /** Wartet, bis genau ein Faden wartet und [expected] ihn trifft. */
    fun awaitOnly(expected: (Thread) -> Boolean) = own.withLock {
        while (waiting.size != 1 || !expected(waiting.keys.single())) arrived.await()
    }

    /** Wartet, bis [threads] Fäden den Zeitpunkt nach dem letzten [advance] gesehen haben und warten. */
    fun awaitWaiting(threads: Int) = own.withLock {
        while (waiting.values.count { it.third == epoch } < threads) arrived.await()
    }
}
