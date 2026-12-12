package beispiel

import java.time.Duration

// Thread.sleep(1) im Kommentar
class Z05(private val latch: java.util.concurrent.CountDownLatch, private val clock: Uhr) {
    val text = "Thread.sleep(1)"

    fun warten() {
        latch.await()
        clock.sleep(Duration.ofSeconds(1))
        clock.awaitUntil(Duration.ofSeconds(1)) { true }
    }

    interface Uhr {
        fun sleep(duration: Duration)

        fun awaitUntil(timeout: Duration, condition: () -> Boolean): Boolean
    }
}
