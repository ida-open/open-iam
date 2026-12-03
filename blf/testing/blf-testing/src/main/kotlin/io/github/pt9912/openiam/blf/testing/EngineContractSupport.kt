package io.github.pt9912.openiam.blf.testing

/** Wartet bis zu [ContractTiming.deadline], dass [condition] wahr wird; wahr, wenn sie es wurde. */
internal fun awaitTrue(timing: ContractTiming, condition: () -> Boolean): Boolean {
    val limit = System.nanoTime() + timing.deadline.toNanos()
    while (System.nanoTime() < limit) {
        if (condition()) return true
        Thread.sleep(POLL_MILLIS)
    }
    return condition()
}

/**
 * Wartet, dass [count] den Wert [target] erreicht; die Frist gilt je Fortschritt, nicht für den ganzen Weg, denn ein
 * Adapter wartet zwischen zwei Wiederholungen (SPEC-454 Nr. 5, SPEC-429 Nr. 6 a)).
 */
internal fun awaitCount(timing: ContractTiming, target: Int, count: () -> Int): Boolean {
    var seen = count()
    var limit = System.nanoTime() + timing.deadline.toNanos()
    while (seen < target && System.nanoTime() < limit) {
        Thread.sleep(POLL_MILLIS)
        val now = count()
        if (now > seen) limit = System.nanoTime() + timing.deadline.toNanos()
        seen = now
    }
    return seen >= target
}

/** Beobachtet [ContractTiming.waitWindow] lang, dass nichts geschieht. */
internal fun settle(timing: ContractTiming) = Thread.sleep(timing.waitWindow.toMillis())

/** Beobachtet [millis] lang. */
internal fun settle(millis: Long) = Thread.sleep(millis)

internal fun nowMillis(): Long = System.nanoTime() / NANOS_PER_MILLI

private const val POLL_MILLIS = 5L
private const val NANOS_PER_MILLI = 1_000_000L
