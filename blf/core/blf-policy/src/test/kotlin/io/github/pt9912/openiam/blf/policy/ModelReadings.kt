package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError

/**
 * Stand einer Lese-Regel aus SPEC-387 Nr. 9 b) (4): [cause] nimmt dem gelesenen Feld den Wert, [reads] stellt den Fall,
 * in dem die Prüfung, die es liest, einen Verstoß fände, [free] den Fall, in dem eine Prüfung am selben Ort, die es
 * nicht liest, einen Verstoß findet.
 */
internal data class Cell(val cause: Boolean, val reads: Boolean, val free: Boolean) {
    /** [whenReads], wenn die lesende Prüfung geprüft wird, [whenFree] bei der freien, sonst [otherwise]. */
    fun <T> pick(whenReads: T, whenFree: T, otherwise: T): T = when {
        reads -> whenReads
        free -> whenFree
        else -> otherwise
    }
}

/**
 * Eine Lese-Regel mit ihrem Bericht in den vier Ständen des Zustandsraums (gelesenes Feld mit und ohne Wert, mit einer
 * Prüfung, die es liest, und einer, die es nicht liest); [cause], [reads] und [free] sind die Verstöße, die ein Stand
 * nennt.
 */
internal class Reading(
    val name: String,
    val cause: List<ModelContentError>,
    val reads: List<ModelContentError>,
    val free: List<ModelContentError>,
    val build: (Cell) -> ModelCheckReport,
)

private fun ordered(errors: List<ModelContentError>) =
    errors.sortedWith(compareBy({ it.ruleId ?: "" }, { it.fieldPath ?: "" }, { it.code.name }))

/**
 * Jede Lese-Regel in vier Ständen: Mit Wert meldet die lesende Prüfung ihren Verstoß, ohne Wert entfällt sie und der
 * Bericht nennt allein [Reading.cause]; die Prüfung, die das Feld nicht liest, meldet ihren Verstoß mit und ohne Wert,
 * ohne Wert neben [Reading.cause] (SPEC-387 Nr. 9 b) (4)). Der Bericht jedes Stands ist die ganze Liste in der Ordnung
 * nach Nr. 10 c); der Lauf nennt jeden roten Stand.
 */
internal fun assertReadings(readings: List<Reading>) {
    val failed = mutableListOf<String>()
    fun cell(reading: Reading, label: String, cell: Cell, expected: List<ModelContentError>) {
        val report = reading.build(cell)
        if (report.contentErrors != expected || report.testResults.isNotEmpty()) {
            failed += "${reading.name} / $label: erwartet $expected, war ${report.contentErrors}"
        }
    }
    for (reading in readings) {
        cell(reading, "mit Wert, liest", Cell(cause = false, reads = true, free = false), reading.reads)
        cell(reading, "ohne Wert, liest", Cell(cause = true, reads = true, free = false), reading.cause)
        cell(reading, "mit Wert, liest nicht", Cell(cause = false, reads = false, free = true), reading.free)
        cell(
            reading, "ohne Wert, liest nicht", Cell(cause = true, reads = false, free = true),
            ordered(reading.cause + reading.free),
        )
    }
    org.junit.jupiter.api.Assertions.assertTrue(failed.isEmpty(), failed.joinToString("\n"))
}
