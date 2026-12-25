package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import java.time.Duration

/**
 * Beendet [workers] nacheinander mit einer gemeinsamen Frist (SPEC-428 Nr. 7): Jeder erhält den Rest von [timeout] nach
 * [nanoTime], mindestens 0. Geliefert wird die Summe der Aufrufe, die danach noch laufen.
 */
internal fun closeWithin(timeout: Duration, nanoTime: () -> Long, workers: List<(Duration) -> Int>): Int {
    val begun = nanoTime()
    return workers.sumOf { close -> close(maxOf(Duration.ZERO, timeout.minusNanos(nanoTime() - begun))) }
}

/** Weist jeden Aufruf außerhalb von [ready] mit `NOT_INITIALIZED` ab, bevor er Arbeit übernimmt (SPEC-428 Nr. 2). */
internal fun BackgroundWorkPort.admittedWhen(ready: () -> Boolean) = BackgroundWorkPort { work, scope ->
    requireReady(ready)
    runDue(work, scope)
}

/** Wie [admittedWhen] für die Arbeiten der IAM-Module. */
internal fun IamBackgroundWorkPort.admittedWhen(ready: () -> Boolean) = IamBackgroundWorkPort { work, scope ->
    requireReady(ready)
    runDue(work, scope)
}

private fun requireReady(ready: () -> Boolean) {
    if (!ready()) throw BlfException(ErrorCode.NOT_INITIALIZED)
}
