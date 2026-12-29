package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.security.rejection.RejectionLimits
import java.time.Duration
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class IssuerRejectionWindowTest {
    private val w = IssuerRejectionWorld()
    private val start = w.now
    private val end = start.plusSeconds(3600)

    /**
     * @spec SPEC-533
     * @spec SPEC-352 Nr. 7 b), c), d), e), k)
     */
    @Test
    fun `die erste Zahl über Int bleibt nach erneutem Öffnen bis zum Überhang erhalten`() {
        val limit = 2_147_483_648L
        w.record(target = w.core(RejectionLimits(limit)))
        w.window(start, end, limit, 1)
        val reopened = w.core(RejectionLimits(1))
        w.record(target = reopened)
        w.window(start, end, limit, 2)
        assertEquals(List(2) { "ISSUER_TENANT_REJECTED" }, w.events().map { it.action })

        setTotal(limit - 1)
        w.record(target = reopened)
        w.window(start, end, limit, limit)
        assertEquals(TypedValue.Integer(0), w.row()?.get("over_count"))
        w.record(target = reopened)
        w.window(start, end, limit, limit + 1)
        w.over(1, start, start)
        assertEquals(List(3) { "ISSUER_TENANT_REJECTED" }, w.events().map { it.action })
        w.setNow(end)
        assertEquals(WorkResult(1, false), w.run())
        assertEquals(IssuerRejectionSummary(1, start, start), w.events().last().rejectionSummary)
    }

    /**
     * @spec SPEC-533
     * @spec SPEC-352 Nr. 7 d), e), h), i), k)
     */
    @Test
    fun `die letzte darstellbare Abweisung gelingt und ein Zählerüberlauf bleibt ohne Wirkung`() {
        w.record(target = w.core(RejectionLimits(Long.MAX_VALUE)))
        setTotal(Long.MAX_VALUE - 1)
        w.record()
        w.window(start, end, Long.MAX_VALUE, Long.MAX_VALUE)
        val before = w.row()
        val events = w.events()
        val counts = w.counts()
        assertEquals(2, events.size)
        assertEquals(2, counts.size)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { w.record() }.code)
        assertEquals(before, w.row())
        assertEquals(events, w.events())
        assertEquals(counts, w.counts())
    }

    /** Der Aufbau setzt die Zeile unmittelbar vor die zu prüfende Grenze. */
    private fun setTotal(total: Long) {
        w.db.unit.execute(TransactionScope.Installation) { tx ->
            check(w.db.records.update(
                tx, null, IssuerRejectionWorld.TABLE, listOf(TypedValue.Text("I")),
                Record(emptyMap()), Record(mapOf("total" to TypedValue.Integer(total))),
            ))
        }
    }

    /**
     * @spec SPEC-352 Nr. 7 c), d), f), g)
     * @spec SPEC-500 CLK-CT-01
     */
    @Test
    fun `nach dem Sammelereignis öffnet eine nachgehende Uhr erst ab dem alten Ende ein neues Fenster`() {
        repeat(4) { w.record() }
        w.setNow(end)
        assertEquals(WorkResult(1, false), w.run())
        w.window(start, end, 3, 4)
        w.setNow(end.minusMillis(1))
        w.record()
        w.window(end, end.plusSeconds(3600), 3, 1)
        assertEquals("ISSUER_TENANT_REJECTED", w.events().last().action)
        assertEquals(w.now, w.events().last().occurredAt)
        w.setNow(end)
        assertEquals(WorkResult(0, false), w.run())
        assertEquals(listOf("I"), w.processedIssuerSummaries())
        w.setNow(end.minusSeconds(1))
        repeat(3) { w.record() }
        w.window(end, end.plusSeconds(3600), 3, 4)
        w.over(1, w.now, w.now)
        w.setNow(end.plusSeconds(3600))
        assertEquals(WorkResult(1, false), w.run())
        assertEquals(IssuerRejectionSummary(1, end.minusSeconds(1), end.minusSeconds(1)),
            w.events().last().rejectionSummary)
    }

    /**
     * @spec SPEC-352 Nr. 7 e), f), g)
     * @spec SPEC-500 CLK-CT-01
     */
    @Test
    fun `beide Wege sammeln alle Messwerte auch mit inneren Extremwerten`() {
        for (background in listOf(false, true)) {
            val world = IssuerRejectionWorld()
            repeat(3) { world.record() }
            for (seconds in listOf(2L, 1L, 4L, 3L)) {
                world.setNow(start.plusSeconds(seconds))
                world.record()
                if (seconds == 1L) world.over(2, start.plusSeconds(1), start.plusSeconds(2))
            }
            world.over(4, start.plusSeconds(1), start.plusSeconds(4))
            world.setNow(end)
            if (background) assertEquals(WorkResult(1, false), world.run()) else world.record()
            val summary = world.events().mapNotNull { it.rejectionSummary }.single()
            assertEquals(IssuerRejectionSummary(4, start.plusSeconds(1), start.plusSeconds(4)), summary)
        }
    }

    /** @spec SPEC-352 Nr. 7 b), c), d), e), f) */
    @Test
    fun `größere und kleinere Einstellungen gelten erst ab dem nächsten Fenster`() {
        for ((limit, seconds) in listOf(4 to 7200L, 2 to 1800L)) {
            val world = IssuerRejectionWorld()
            repeat(3) { world.record() }
            world.configure(world.db.installation, limit, Duration.ofSeconds(seconds))
            world.setNow(end.minusMillis(1))
            world.record()
            world.window(start, end, 3, 4)
            world.over(1, world.now, world.now)
            assertEquals(TypedValue.Text(end.toString()), world.row()?.get("summary_due_at"))
            assertEquals(3, world.events().size)
            world.setNow(end)
            assertEquals(WorkResult(1, false), world.run())
            world.record()
            world.window(end, end.plusSeconds(seconds), limit.toLong(), 1)
            assertEquals("ISSUER_TENANT_REJECTED", world.events().last().action)
        }
    }

    private fun IssuerRejectionWorld.window(begin: Instant, until: Instant, limit: Long, total: Long) {
        val fields = checkNotNull(row())
        assertEquals(TypedValue.Text(begin.toString()), fields["window_start"])
        assertEquals(TypedValue.Text(until.toString()), fields["window_end"])
        assertEquals(TypedValue.Integer(limit), fields["window_limit"])
        assertEquals(TypedValue.Integer(total), fields["total"])
    }

    private fun IssuerRejectionWorld.over(count: Long, from: Instant, to: Instant) {
        val fields = checkNotNull(row())
        assertEquals(TypedValue.Integer(count), fields["over_count"])
        assertEquals(TypedValue.Text(from.toString()), fields["over_from"])
        assertEquals(TypedValue.Text(to.toString()), fields["over_to"])
    }
}
