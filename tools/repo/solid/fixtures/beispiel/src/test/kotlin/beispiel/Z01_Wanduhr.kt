package beispiel

import java.time.Duration
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeUnit.SECONDS

class Z01(private val latch: java.util.concurrent.CountDownLatch) {
    fun schlafen() {
        Thread.sleep(10)
        java.lang.Thread.sleep(10)
        TimeUnit.MILLISECONDS.sleep(10)
        settle(10)
    }

    fun fristen(queue: java.util.concurrent.BlockingQueue<Int>, future: java.util.concurrent.Future<Int>) {
        latch.await(1, TimeUnit.SECONDS)
        latch.await(1, SECONDS)
        future.get(Duration.ofSeconds(1).toMillis(), TimeUnit.MILLISECONDS)
        queue.poll(
            1,
            TimeUnit.SECONDS,
        )
        java.util.concurrent.Semaphore(1).tryAcquire(1, TimeUnit.SECONDS)
        java.util.concurrent.locks.ReentrantLock().tryLock(1, TimeUnit.SECONDS)
        java.util.concurrent.Executors.newSingleThreadExecutor().awaitTermination(1, TimeUnit.SECONDS)
    }

    private fun settle(millis: Long) = millis
}
