package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RekeyAttemptTest {
    /**
     * C6a · Nach der Übernahme unterbricht ein Port die Gruppe. Der nächste Mandant ist ebenfalls fällig.
     * @spec SPEC-486 Nr. 1 b)
     * @spec SPEC-241 Nr. 2 a), b)
     */
    @Test
    fun `nach Fadenabbruch in der Gruppe bleibt der nächste Mandant unberührt`() {
        for (operation in listOf("getForUpdate", "open", "mac", "seal", "reseal")) with(RekeyWorld()) {
            val token = checkNotNull(put(1))
            val original = entry(token)
            rotate()
            val next = nextTenant()
            val before = source.runs(next)
            assertEquals(TypedValue.Text("PENDING"), before.single()["status"])
            val failure = InterruptedException(operation)
            beforeCall = { if (it == operation) throw failure }
            val caught = try {
                assertThrows<InterruptedException> { all() }
            } finally {
                assertTrue(Thread.interrupted(), operation)
            }
            assertSame(failure, caught)
            assertEquals(setOf(owner), queried)
            assertEquals(before, source.runs(next))
            assertEquals(PseudonymizationRunStatus.RUNNING, current().status)
            assertEquals(1L, attempts())
            assertEquals(0L, current().processed)
            assertNull(current().total)
            assertTrue(original.sealed.contentEquals(entry(token).sealed))
            beforeCall = {}
            advance()
            all()
            assertEquals(PseudonymizationRunStatus.COMPLETED, current().status)
            assertEquals(TypedValue.Text("COMPLETED"), source.runs(next).single()["status"])
        }
    }

    /**
     * C6 · Jedes Mal übernimmt die Instanz mit vollständigem Bestand und abweichender aktiver Kennung.
     * @spec SPEC-241 Nr. 2 b)
     * @spec SPEC-236 Nr. 5
     * @spec SPEC-495
     * @spec SPEC-004 b)
     */
    @Test
    fun `nur die Abweichung ohne fehlenden Schlüssel gibt den Versuch bis zum nächsten Abgleich zurück`() {
        for (old in listOf("m0", "v0")) with(RekeyWorld()) {
            put(1)
            rotate()
            stale = old
            missing = if (old == "v0") "v2" else "m2"
            group()
            assertEquals(1L, attempts())
            missing = null
            advance()
            repeat(10) {
                group()
                assertEquals(PseudonymizationRunStatus.PENDING, current().status)
                assertEquals(1L, attempts())
                assertEquals(RecordValue.DateTime(source.now.plusSeconds(60)), row()["next_run_at"])
                assertNull(row()["lease_until"])
                assertTrue(pages.isEmpty())
                assertNull(current().total)
                assertNull(current().unreadable)
                source.now = source.now.plusSeconds(60)
            }
            stale = null
            group()
            assertEquals(PseudonymizationRunStatus.COMPLETED, current().status)
            assertEquals(listOf(1L), migrations())
        }
    }

    /**
     * M2 a) bis e) · Ein abgelaufener letzter Versuch ersetzt den Code des vorherigen.
     * @spec SPEC-241 Nr. 2 b), c)
     * @spec SPEC-236 Nr. 5 und 8
     * @spec SPEC-004 e)
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-246
     * @spec LH-RB-12 · Fehleraudit ohne Inhalt der Ausnahme
     */
    @Test
    fun `die Quarantäne trägt nur den letzten Fehlercode und keine internen Ursachen`() {
        val persistent = "PERSISTENCE_UNAVAILABLE"
        val unavailable = "PSEUDONYMIZATION_UNAVAILABLE"
        for (kind in TransactionFailed.Kind.entries) verify(kind.name, kind.name, persistent)
        verify("PROVIDER", "PROVIDER", unavailable)
        verify("LIMIT", "LIMIT", unavailable)
        verify("LIMIT", "UNAVAILABLE", persistent)
        verify("UNAVAILABLE", "PROVIDER", unavailable)
        verify("UNAVAILABLE", "LEASE", "RECALCULATION_ATTEMPTS_EXHAUSTED")
    }

    private fun verify(first: String, last: String, expected: String) {
        with(RekeyWorld()) {
            val token = checkNotNull(put(1))
            rotate()
            var conflicts = 0
            repeat(8) { i ->
                val defect = if (i == 7) last else first
                keys.setReachable(defect != "PROVIDER")
                limit = defect == "LIMIT"
                beforeBind = {
                    when (defect) {
                        "LEASE" -> throw AssertionError("Abbruch")
                        "LIMIT" -> Unit
                        else -> {
                            if (defect == "CONFLICT") conflicts++
                            throw TransactionFailed(TransactionFailed.Kind.valueOf(defect), IllegalStateException("geheim"))
                        }
                    }
                }
                if (defect == "LEASE") assertThrows<AssertionError> { group() } else group()
                assertEquals(i + 1L, attempts())
                advance()
            }
            if (last == "LEASE") group()
            if (last == "CONFLICT") assertEquals(8 * 5, conflicts)
            assertEquals(PseudonymizationRunStatus.QUARANTINED, current().status)
            assertEquals(0L, current().processed)
            assertNull(current().total)
            assertNull(current().unreadable)
            assertEquals(listOf(0L), migrations())
            val failed = events().single { it.outcome == "QUARANTINED" }
            assertEquals(expected, failed.reasonCode)
            assertEquals("PSEUDONYMIZATION_RUN", failed.action)
            assertTrue(events().none { "geheim" in it.toString() || "synthetic-" in it.toString() || token in it.toString() })
        }
    }
}
