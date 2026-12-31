package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Takt der Arbeiten mit gestellter Zeit: Jede Runde beginnt, wenn die vorige es nennt. */
class WorkRoundsTest {
    /** Beginn jedes Aufrufs je Arbeit, in Sekunden seit [ORIGIN]. */
    private val calls = mutableMapOf<BackgroundWork, MutableList<Long>>()

    /** Backoff der Fälle: 2 s, 4 s, 8 s und so fort ohne Grenze. */
    private fun shared(intervals: Map<BackgroundWork, Duration>) =
        WorkRounds(intervals, setOf(BackgroundWork.PROCESS_STEP)) { Duration.ofSeconds(1L shl it.toInt()) }

    /** Ein einzelner Faden: Er ruft je Runde die fälligen Arbeiten ohne Dauer und schläft bis zur nächsten. */
    private fun rounds(
        intervals: Map<BackgroundWork, Duration>, run: (BackgroundWork, Int) -> Boolean?,
    ): () -> Long {
        var now = ORIGIN
        val rounds = shared(intervals)
        return {
            while (true) {
                val call = rounds.begin(now) ?: break
                val seen = calls.getOrPut(call.work) { mutableListOf() }
                seen += Duration.ofNanos(now - ORIGIN).toSeconds()
                rounds.finish(call, run(call.work, seen.size), now)
            }
            now += rounds.wait(now)
            Duration.ofNanos(now - ORIGIN).toSeconds()
        }
    }

    private fun at(seconds: Long) = ORIGIN + Duration.ofSeconds(seconds).toNanos()

    /**
     * M15: Die ersten vier Aufrufe der Arbeit scheitern, die späteren gelingen; der Abstand beträgt eine Stunde. Die
     * gescheiterte Arbeit wartet 2, 4, 8 und 16 Sekunden, die beiden anderen laufen in ihrem Takt.
     *
     * @spec SPEC-486 Nr. 1 b) Backoff statt Abstand nach einem gescheiterten Aufruf
     * @spec SPEC-166
     */
    @Test
    fun `eine gescheiterte Arbeit wartet das Backoff und danach wieder ihren Abstand`() {
        for (failing in listOf(BackgroundWork.PROCESS_CLEANUP, BackgroundWork.PROCESS_STEP)) {
            calls.clear()
            val next = rounds(ALL.associateWith { Duration.ofHours(1) }) { work, call ->
                if (work == failing && call <= 4) null else false
            }
            while (next() < 3 * HOUR) continue

            assertEquals(listOf(0L, 2, 6, 14, 30, 30 + HOUR, 30 + 2 * HOUR), calls.getValue(failing), "$failing")
            for (other in ALL - failing) assertEquals(listOf(0L, HOUR, 2 * HOUR), calls.getValue(other), "$other")
        }
    }

    /** @spec SPEC-486 Nr. 1 b) spätestens nach seinem Abstand; ein Erfolg beginnt das Backoff neu */
    @Test
    fun `das Backoff bleibt unter dem Abstand und beginnt nach einem Erfolg neu`() {
        val failed = setOf(1, 2, 3, 5)
        val next = rounds(mapOf(BackgroundWork.PROCESS_STEP to Duration.ofSeconds(5))) { _, call ->
            if (call in failed) null else false
        }
        while (next() < 25) continue
        assertEquals(listOf(0L, 2, 6, 11, 16, 18, 23), calls.getValue(BackgroundWork.PROCESS_STEP))
    }

    /** @spec SPEC-486 Nr. 5 b) Das Backoff eines älteren Aufrufs verkürzt die Pause bis zum Fadenwechsel nicht. */
    @Test
    fun `der Prozess wartet nach einem gezählten Fehler auch bei einer späteren Ausnahme`() {
        val work = BackgroundWork.PROCESS_STEP
        val rounds = shared(mapOf(work to Duration.ofSeconds(60)))
        val older = checkNotNull(rounds.begin(at(0)))
        val failing = checkNotNull(rounds.begin(at(60)))
        rounds.finish(failing, null, at(61), replace = true)
        rounds.finish(older, null, at(62))
        assertEquals(Duration.ofSeconds(59).toNanos(), rounds.wait(at(62)))
        assertNull(rounds.begin(at(121) - 1))
        assertEquals(work, rounds.begin(at(121))?.work)
    }

    /** @spec SPEC-486 Nr. 1 `more` */
    @Test
    fun `ein Rest ist sofort wieder fällig und ändert den Takt der übrigen nicht`() {
        val next = rounds(ALL.associateWith { Duration.ofSeconds(10) }) { work, call ->
            work == BackgroundWork.PROCESS_STEP && call < 3
        }
        assertEquals(10, next())
        assertEquals(listOf(0L, 0, 0), calls.getValue(BackgroundWork.PROCESS_STEP))
        assertEquals(listOf(0L), calls.getValue(BackgroundWork.PROCESS_ABORT))
    }

    /**
     * Neben einem laufenden Aufruf beginnt nach dem Abstand allein `PROCESS_STEP` einen zweiten; eine andere Arbeit
     * wartet auf das Ende ihres laufenden.
     *
     * @spec SPEC-454 Nr. 7 mehrere Fäden
     */
    @Test
    fun `allein PROCESS_STEP beginnt neben seinem laufenden Aufruf`() {
        for (work in ALL) {
            val rounds = shared(mapOf(work to Duration.ofSeconds(10)))
            val first = checkNotNull(rounds.begin(at(0)))
            assertNull(rounds.begin(at(9)), "$work vor dem Abstand")
            val second = rounds.begin(at(10))
            assertEquals(work.takeIf { it == BackgroundWork.PROCESS_STEP }, second?.work)
            if (second != null) continue
            assertEquals(Long.MAX_VALUE, rounds.wait(at(10)), "$work wartet auf das Ende")
            rounds.finish(first, false, at(12))
            assertEquals(work, rounds.begin(at(12))?.work)
        }
    }

    /**
     * Zwei gleichzeitige Aufrufe, einer scheitert: Ein Erfolg oder ein weiteres Scheitern des anderen, der schon vorher
     * begann, verkürzt die Wartezeit von 2 Sekunden nicht und erhöht die Zahl der Wiederholungen nicht; der nächste
     * gescheiterte Aufruf wartet 4 Sekunden.
     *
     * @spec SPEC-486 Nr. 1 b) Backoff nach einem gescheiterten Aufruf über mehrere Fäden
     */
    @Test
    fun `das Ende eines älteren Aufrufs verkürzt das Backoff nicht`() {
        for (late in listOf(true, false, null)) {
            val rounds = shared(mapOf(BackgroundWork.PROCESS_STEP to Duration.ofSeconds(60)))
            val older = checkNotNull(rounds.begin(at(0)))
            val failing = checkNotNull(rounds.begin(at(60)))
            rounds.finish(failing, null, at(61))
            rounds.finish(older, late, at(61))
            assertNull(rounds.begin(at(62)), "Ende des älteren: $late")
            val retry = checkNotNull(rounds.begin(at(63)))
            rounds.finish(retry, null, at(63))
            assertNull(rounds.begin(at(66)), "Ende des älteren: $late")
            assertEquals(BackgroundWork.PROCESS_STEP, rounds.begin(at(67))?.work)
        }
    }

    /** Arbeiten mit ständigem Rest wechseln sich ab; ein einzelner Faden erreicht jede. */
    @Test
    fun `ein ständiger Rest einer Arbeit verdrängt keine andere`() {
        val rounds = shared(ALL.associateWith { Duration.ofHours(1) })
        val order = List(6) {
            checkNotNull(rounds.begin(at(0))).also { rounds.finish(it, true, at(0)) }.work
        }
        assertEquals(ALL + ALL, order)
    }

    private companion object {
        /** Nahe am Überlauf von `System.nanoTime`. */
        const val ORIGIN = Long.MAX_VALUE - 1_000_000_000L
        const val HOUR = 3600L
        val ALL = listOf(BackgroundWork.PROCESS_CLEANUP, BackgroundWork.PROCESS_ABORT, BackgroundWork.PROCESS_STEP)
    }
}
