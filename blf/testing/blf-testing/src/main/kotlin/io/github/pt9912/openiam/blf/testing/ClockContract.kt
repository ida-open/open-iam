package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Clock
import java.time.Instant

/** Aufbau der Fälle von `Clock`: die Uhr und das Mittel des Aufrufers, ihre Zeitquelle zu stellen. */
class ClockSubject(val clock: Clock, val setSource: (Instant) -> Unit)

/** Fälle des Ports `Clock` (`portId` [PORT_ID]) nach SPEC-500. */
object ClockContract {
    const val PORT_ID = "clock"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ClockSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, listOf(ContractCase("CLK-CT-01", ::nowFollowsTheSource)))

    /** Zeitquelle auf einen Zeitpunkt, einen späteren und einen früheren gestellt: `now` liefert je den gestellten. */
    private fun nowFollowsTheSource(subject: ClockSubject) = with(subject) {
        val first = Instant.parse("2030-03-01T10:00:00Z")
        val later = Instant.parse("2030-03-01T10:00:01.000001Z")
        val earlier = Instant.parse("2029-12-31T23:59:59Z")
        for ((step, time) in listOf(first, later, earlier, first).withIndex()) {
            setSource(time)
            val read = clock.now()
            oracle(read == time) { "Schritt ${step + 1}: now liefert $read, gestellt war $time" }
            oracle(clock.now() == time) {
                "Schritt ${step + 1}: ein zweiter Aufruf von now liefert einen anderen Zeitpunkt"
            }
        }
    }
}
