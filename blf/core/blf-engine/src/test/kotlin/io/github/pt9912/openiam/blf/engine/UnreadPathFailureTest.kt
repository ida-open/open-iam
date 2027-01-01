package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Objektbefehl mit einer Validierung über zwei Pfade: Die zwei Abteilungen überschreiten `max` 1, und die Auswertung
 * endet am ersten Pfad mit `EVALUATION_ERROR`, bevor sie den zweiten zum Prüfer liest. Vorab gelesen werden beide.
 */
internal class UnreadPathFailureTest : ObjectValidationFixture() {
    private val article = seed("article", 1, "score" to TypedValue.Integer(1))
    private val reviewer = seed("unit", 2, "blank" to yes())

    init {
        for (number in 3L..4L) link("department", article, seed("unit", number), number)
        link("reviewers", article, reviewer, 1)
        activate("zwei-pfade", "1",
            call("and", call("exists", attr("blank", "department")), call("exists", attr("blank", "reviewers"))),
        )
    }

    private fun update() = port.update(
        context, ObjectUpdate("aendern", "article", article.id, 1, mapOf("score" to TypedValue.Integer(2))),
    )

    /**
     * Die Lesung des Prüfers scheitert am Speicher: Ein Konflikt beendet den Befehl nach allen Läufen, ein Ausfall nach
     * einem, beide ohne Wirkung und ohne Audit.
     *
     * @spec SPEC-461 Nr. 6 TransactionFailed beim Auflösen eines nicht gelesenen Pfads
     * @spec SPEC-441 Nr. 2 e) Ende nach der letzten Wiederholung
     */
    @Test
    fun `die gescheiterte Lesung eines nicht gelesenen Pfads beendet den Befehl`() {
        val runs = mapOf(TransactionFailed.Kind.CONFLICT to 5, TransactionFailed.Kind.UNAVAILABLE to 1)
        for ((kind, expected) in runs) {
            var reads = 0
            beforeFind = { read ->
                if (read.id == reviewer.id) {
                    reads++
                    throw TransactionFailed(kind)
                }
            }
            failed(ErrorCode.PERSISTENCE_UNAVAILABLE) { update() }
            assertEquals(expected, reads, "$kind")
        }
    }

    /**
     * Die Beziehung zum Prüfer hat kein Ende; der Ausdruck liest den Pfad nicht. Der Befehl endet im ersten Lauf mit
     * dem Fehler des gelesenen Pfads, wie mit dem Prüfer im Bestand.
     *
     * @spec SPEC-461 Nr. 6 Relation ohne Ende am nicht gelesenen Pfad
     */
    @Test
    fun `eine Relation ohne Ende am nicht gelesenen Pfad bleibt ohne Wirkung`() {
        failed(ErrorCode.EVALUATION_ERROR) { update() }
        state.objects.remove(Triple(tenant, "unit", reviewer.id))
        finds.clear()
        failed(ErrorCode.EVALUATION_ERROR) { update() }
        assertEquals(1, finds.count { it.id == reviewer.id })
    }
}
