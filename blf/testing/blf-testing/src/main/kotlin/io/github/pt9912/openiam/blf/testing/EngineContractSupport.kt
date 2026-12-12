package io.github.pt9912.openiam.blf.testing

import java.time.Duration

/**
 * Wartet bis zu [ContractTiming.deadline] auf der Uhr von [timing], dass [condition] wahr wird; wahr, wenn sie es
 * wurde.
 */
internal fun awaitTrue(timing: ContractTiming, condition: () -> Boolean): Boolean =
    timing.clock.awaitUntil(timing.deadline, condition)

/**
 * Wartet, dass [count] den Wert [target] erreicht; die Frist gilt je Fortschritt, nicht für den ganzen Weg, denn ein
 * Adapter wartet zwischen zwei Wiederholungen (SPEC-454 Nr. 5, SPEC-429 Nr. 6 a)).
 */
internal fun awaitCount(timing: ContractTiming, target: Int, count: () -> Int): Boolean {
    var seen = count()
    while (seen < target) {
        val before = seen
        if (!timing.clock.awaitUntil(timing.deadline) { count() > before }) return false
        seen = count()
    }
    return true
}

/** Beobachtet [ContractTiming.waitWindow] lang auf der Uhr von [timing], dass nichts geschieht. */
internal fun observeQuiet(timing: ContractTiming) = timing.clock.sleep(timing.waitWindow)

/** Beobachtet [duration] lang auf der Uhr von [timing]. */
internal fun observeQuiet(timing: ContractTiming, duration: Duration) = timing.clock.sleep(duration)
