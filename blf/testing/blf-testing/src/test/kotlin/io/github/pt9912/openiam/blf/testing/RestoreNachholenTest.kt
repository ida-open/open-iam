package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Ausstehender Prüfpunkt eines Restores und schadhafte Ketten über der Kette im Speicher. */
class RestoreNachholenTest {
    /** @spec SPEC-222 Nr. 5 (a) · nach einer ganzen fremden Seite bleibt das eigene Restore erfasst */
    @Test
    fun `nach hundert fremden Ereignissen verhindert das eigene Restore eine zweite Erfassung`() {
        val scope = TransactionScope.Installation
        val welt = RestoreWelt()
        welt.db.signer(scope)
        repeat(100) { welt.event(scope, restoreAt.minusSeconds(1)) }
        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 4)
        welt.db.chain(scope).take(100).forEach { record ->
            welt.db.change(scope, record.event.draft.auditId) { it.copy(installationId = "other") }
        }
        val before = welt.db.chain(scope)
        assertEquals("AUDIT_RESTORE", before[100].event.draft.action)

        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 4)

        assertEquals(before, welt.db.chain(scope))
        assertEquals(1, welt.gapCheckpoints(scope).size)
    }

    /** Ein Weg, auf dem der Schlüssel nicht erreichbar ist, und seine Behebung. */
    private enum class Ausfall(val notExecuted: Boolean) {
        KEYS_THROWS(true) {
            override fun begin(welt: RestoreWelt) = welt.db.setVerificationKeysLoaded(restoreScope, false)
            override fun end(welt: RestoreWelt) = welt.db.setVerificationKeysLoaded(restoreScope, true)
        },
        NO_USABLE_KEY(false) {
            override fun begin(welt: RestoreWelt) =
                welt.db.custody.revoke(restoreScope, welt.db.signer(restoreScope).keyId, pruefZeit)

            override fun end(welt: RestoreWelt) = welt.db.key(restoreScope, "replacement", restoreAt)
        },
        SIGN_THROWS(false) {
            override fun begin(welt: RestoreWelt) {
                welt.signer.failing += restoreScope
            }

            override fun end(welt: RestoreWelt) {
                welt.signer.failing -= restoreScope
            }
        };

        abstract fun begin(welt: RestoreWelt)

        abstract fun end(welt: RestoreWelt)
    }

    /**
     * Ohne erreichbaren Schlüssel steht allein der Prüfpunkt aus; dieselbe Angabe holt ihn mit den Grenzen des
     * Ereignisses und dem jüngsten Kopf nach. Bis dahin weist nichts die verlorene Nummer aus.
     *
     * @spec SPEC-222 Nr. 5
     * @spec SPEC-222 Nr. 3
     */
    @Test
    fun `ohne erreichbaren Schlüssel steht der Prüfpunkt aus und wird nachgeholt`() {
        for (ausfall in Ausfall.entries) {
            val welt = RestoreWelt()
            welt.history(checkpoints = 1)
            ausfall.begin(welt)

            assertTrue(welt.record(lastKnown = 4))

            val restore = welt.restores().single()
            assertTrue(welt.gapCheckpoints().isEmpty(), ausfall.name)
            val warning = welt.signals.logs.single()
            assertEquals(LogLevel.WARN to mapOf("tenant_id" to "restored"), warning.level to warning.fields)
            assertFalse(ZaehlenderSigner.GEHEIMNIS in warning.message)
            assertTrue(welt.signals.counts.isEmpty())
            val open = welt.verify()
            assertEquals(ausfall.notExecuted, open.result == VerificationResult.NOT_EXECUTED, ausfall.name)
            assertFalse(FindingCode.CHECKPOINT_NEWEST_MISSING in open.manipulations())
            val newest = welt.event(restoreScope, restoreAt.plusSeconds(5))

            ausfall.end(welt)
            assertTrue(FindingCode.CHECKPOINT_NEWEST_MISSING in welt.verify(lastKnown = 4).manipulations())
            assertTrue(welt.record(lastKnown = 4))

            assertEquals(listOf(restore), welt.restores())
            val checkpoint = welt.gapCheckpoints().single()
            assertEquals(restore.restoreData().gap, checkpoint.gap)
            assertEquals(5L to newest.draft.auditId, checkpoint.sequence to checkpoint.headAuditId)
            assertEquals(listOf("sequence" to "5"), welt.signals.counts.single().second.toList() - ("tenant_id" to "restored"))
            assertFalse(FindingCode.CHECKPOINT_NEWEST_MISSING in welt.verify(lastKnown = 4).findingCodes())
        }
    }

    /**
     * Mit abweichender Nummer oder abweichendem Zeitpunkt wird nicht nachgeholt, auch nicht zu einem älteren Restore
     * oder hinter einem inzwischen entstandenen Prüfpunkt. Steht hinter der Lücke keiner, nennt ein `WARN` die
     * Abweichung, auch bei leerem Bereich.
     *
     * @spec SPEC-222 Nr. 5
     * @spec SPEC-222 Nr. 3
     */
    @Test
    fun `eine abweichende Angabe holt nicht nach`() {
        class Attempt(val name: String, val warns: Boolean, val recorded: Long = 4, val run: (RestoreWelt) -> Unit)
        val attempts = listOf(
            Attempt("andere Nummer", true) { it.record(lastKnown = 5) },
            Attempt("keine Nummer", true) { it.record() },
            Attempt("leerer Bereich", true, recorded = 1) { it.record(lastKnown = 5) },
            Attempt("anderer Zeitpunkt", true) { it.record(lastKnown = 4, at = restoreAt.plusMillis(1)) },
            Attempt("Prüfpunkt in der Lücke", true) {
                it.db.appendCheckpoint(restoreScope, pruefZeit)
                it.record(lastKnown = 4)
            },
            Attempt("Prüfpunkt dahinter", false) {
                it.db.save(restoreScope, it.db.checkpoint(restoreScope, 5, pruefZeit, it.db.signer(restoreScope)))
                it.record(lastKnown = 4)
            },
        )
        for (attempt in attempts) {
            val name = attempt.name
            val welt = pending(lastKnown = attempt.recorded)
            attempt.run(welt)
            assertEquals(if (attempt.warns) listOf(deviating("tenant_id" to "restored")) else emptyList(),
                welt.signals.logs.map { Triple(it.level, it.message, it.fields) }, name)
            assertEquals(1, welt.restores().size, name)
            assertTrue(welt.gapCheckpoints().isEmpty(), name)
            assertTrue(welt.signer.signed.isEmpty(), name)
        }
    }

    /**
     * Stehen `AUDIT_RESTORE` und der Kettenkopf hinter den ersten hundert Ereignissen, beginnt die Lücke beim Kopf, und
     * dieselbe Angabe erfasst den Restore nicht erneut.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `eine lange Kette wird bis zum Ende gelesen`() {
        val welt = RestoreWelt()
        welt.history(checkpoints = 1)
        repeat(120) { welt.event(restoreScope, restoreAt.minusSeconds(400L - it)) }
        val headTime = welt.db.chain(restoreScope).last().event.draft.occurredAt.truncatedTo(ChronoUnit.MILLIS)

        welt.record(lastKnown = 4)
        welt.record(lastKnown = 4)

        assertTrue(welt.db.chain(restoreScope).indexOfFirst { it.event.draft.action == "AUDIT_RESTORE" } > 100)
        assertEquals(headTime, checkNotNull(welt.restores().first().restoreData().gap).from)
        assertEquals(1, welt.restores().size)
        assertEquals(1, welt.gapCheckpoints().size)
    }

    /**
     * Zu einer erfassten `restoreId` hält eine beschädigte Nummer ohne höhere den Start nicht auf.
     *
     * @spec SPEC-222 Nr. 5 (d)
     */
    @Test
    fun `nach dem Erfassen hält eine beschädigte Nummer den Start nicht auf`() {
        for (sequence in listOf(9_007_199_254_740_991L, Long.MAX_VALUE)) {
            val welt = RestoreWelt()
            welt.history(checkpoints = 1)
            welt.record(lastKnown = 4)
            welt.damageNumber(sequence)
            val before = welt.db.chain(restoreScope) to welt.db.checkpoints(restoreScope)

            assertTrue(welt.record(lastKnown = 4))

            assertEquals(before, welt.db.chain(restoreScope) to welt.db.checkpoints(restoreScope))
            assertEquals(1, welt.restores().size)
        }
    }

    /** @spec SPEC-352 Nr. 4 Die Abweichung an der Kette der Installation nennt `scope` statt `tenant_id`. */
    @Test
    fun `eine abweichende Angabe zur Installation nennt deren Kette`() {
        val welt = RestoreWelt()
        welt.history(TransactionScope.Installation, checkpoints = 1)
        welt.signer.failing += TransactionScope.Installation
        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 4)
        welt.signer.failing.clear()
        welt.signals.logs.clear()

        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 5)

        assertEquals(listOf(deviating("scope" to "installation")),
            welt.signals.logs.map { Triple(it.level, it.message, it.fields) })
        assertTrue(welt.gapCheckpoints(TransactionScope.Installation).isEmpty())
    }

    /**
     * Allein der jüngste Restore holt nach: Ein neuer erfasst sich selbst und lässt den älteren ausstehend; die ältere
     * Angabe ergibt danach ein `WARN`.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ein jüngerer Restore schließt das Nachholen des älteren aus`() {
        val welt = pending()
        welt.signer.failing += restoreScope
        welt.record(restoreId = "restore-2", lastKnown = 4)
        welt.signer.signed.clear()
        welt.signer.failing -= restoreScope
        welt.signals.logs.clear()

        welt.record(lastKnown = 4)
        assertTrue(welt.signer.signed.isEmpty())
        assertEquals(listOf(LogLevel.WARN), welt.signals.logs.map { it.level })

        welt.record(restoreId = "restore-3", lastKnown = 4)
        assertEquals(listOf("restore-1", "restore-2", "restore-3"), welt.restores().map { it.restoreData().restoreId })
        assertEquals(welt.restores().last().restoreData().gap, welt.gapCheckpoints().single().gap)
        assertEquals(1, welt.signer.signed.size)
    }

    /**
     * Fehlt der erzeugte Prüfpunkt samt einem früheren, beginnt die errechnete Lücke anders, und er entsteht nicht
     * erneut.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `nach entferntem früherem Prüfpunkt wird nicht erneut signiert`() {
        val welt = pending(checkpoints = 2)
        welt.db.replaceCheckpoints(restoreScope) { it.take(1) }
        welt.record(lastKnown = 4)
        assertTrue(welt.signer.signed.isEmpty())
        assertTrue(welt.gapCheckpoints().isEmpty())
        assertEquals(listOf(LogLevel.WARN), welt.signals.logs.map { it.level })
    }

    /** @spec SPEC-222 Nr. 5 Grenzen auf Millisekunden, auch beim Vergleich mit der erneut übergebenen Angabe. */
    @Test
    fun `eine Angabe in Nanosekunden wird abgeschnitten und nachgeholt`() {
        val precise = restoreAt.truncatedTo(ChronoUnit.MILLIS).plusNanos(123_456)
        val welt = pending(at = precise)
        assertTrue(welt.record(lastKnown = 4, at = precise))
        val gap = checkNotNull(welt.gapCheckpoints().single().gap)
        assertEquals(restoreAt.truncatedTo(ChronoUnit.MILLIS), gap.to)
        assertEquals(gap.from.truncatedTo(ChronoUnit.MILLIS), gap.from)
    }

    /** @spec SPEC-222 Nr. 5 `AUDIT_RESTORE` als erstes Ereignis ist kein Beginn nach dem Restore. */
    @Test
    fun `ein Mandant ohne Ereignis bleibt beim zweiten Start wiederhergestellt`() {
        val welt = RestoreWelt()
        assertTrue(welt.record(lastKnown = 4))
        assertTrue(welt.gapCheckpoints().isEmpty())
        welt.db.signer(restoreScope)
        assertTrue(welt.record(lastKnown = 4))
        assertEquals(1 to 1, welt.restores().size to welt.gapCheckpoints().size)
    }

    /**
     * Ein beschädigter jüngster Prüfpunkt zählt mit seiner Nummer; der Anker stammt vom jüngsten mit gültiger Signatur,
     * ohne einen solchen ist er die Kettenwurzel.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ein beschädigter Prüfpunkt zählt mit seiner Nummer, aber nicht als Anker`() {
        for (valid in listOf(true, false)) {
            val welt = RestoreWelt()
            welt.history(checkpoints = 2)
            val anchor = welt.shorten()
            val newest = welt.db.appendCheckpoint(restoreScope, restoreAt.minusSeconds(1)).sequence
            welt.db.damageCheckpoint(newest)
            if (!valid) welt.db.damageCheckpoint(newest - 1)

            assertTrue(welt.record(lastKnown = newest))

            val checkpoint = welt.db.checkpoints(restoreScope).last()
            assertEquals(newest + 1, checkpoint.sequence)
            assertEquals(newest + 1, checkNotNull(checkpoint.gap).fromSequence)
            assertEquals(if (valid) anchor else Sha256.hex(restoreTenant.value), checkpoint.anchorHash)
            assertTrue(FindingCode.CHECKPOINT_SIGNATURE_INVALID in welt.verify().manipulations())
        }
    }

    /**
     * Ein gefälschter Anker unter ungültiger Signatur geht nicht in den neuen Prüfpunkt ein; die Kürzung davor fällt
     * jetzt und später auf.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ein gefälschter Anker deckt keine entfernten Ereignisse`() {
        val welt = RestoreWelt()
        welt.history(checkpoints = 2)
        val removed = welt.db.chain(restoreScope).first().event
        welt.db.delete(restoreScope, removed.draft.auditId)
        welt.db.replaceCheckpoints(restoreScope) { listOf(it.last().copy(anchorHash = removed.eventHash)) }

        assertTrue(welt.record(lastKnown = 4))

        assertEquals(Sha256.hex(restoreTenant.value), welt.gapCheckpoints().single().anchorHash)
        repeat(2) {
            val codes = welt.verify().manipulations()
            assertTrue(codes.containsAll(listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID, FindingCode.CHAIN_BROKEN)))
            welt.event(restoreScope, pruefZeit)
        }
    }

    /**
     * Mit beschädigtem Ereignis des Kopfs beginnt die Lücke bei `1970-01-01T00:00:00Z`, ein früheres beschädigtes
     * ändert sie nicht; beides hält das Erfassen nicht auf.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ein beschädigtes Ereignis hält das Erfassen nicht auf`() {
        for (position in listOf<(List<AuditEvent>) -> AuditEvent>({ it.last() }, { it.first() })) {
            val welt = RestoreWelt()
            welt.history(checkpoints = 1)
            val events = welt.db.chain(restoreScope).map { it.event }
            val damaged = position(events)
            welt.db.damageRecord(damaged.draft.auditId)

            assertTrue(welt.record(lastKnown = 4))

            val from = if (damaged == events.last()) Instant.EPOCH else events.last().draft.occurredAt
            val expected = AuditGap(2, 4, from.truncatedTo(ChronoUnit.MILLIS), restoreAt.truncatedTo(ChronoUnit.MILLIS))
            assertEquals(expected, welt.gapCheckpoints().single().gap)
            assertTrue(FindingCode.HASH_MISMATCH in welt.verify().manipulations())
        }
    }

    /**
     * Fehlt der Schlüssel des jüngsten Prüfpunkts im Bestand, gilt dessen Anker weiter; mit dem nachgereichten Schlüssel
     * bleibt kein Befund.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `der Anker eines Prüfpunkts mit fehlendem Schlüssel gilt weiter`() {
        val welt = RestoreWelt()
        welt.history(checkpoints = 2)
        val anchor = welt.shorten()
        val missing = restoreTenant to welt.db.signer(restoreScope).keyId
        welt.db.keys.hidden += missing
        welt.db.key(restoreScope, "current", restoreAt)

        assertTrue(welt.record(lastKnown = 4))

        assertEquals(anchor, welt.gapCheckpoints().single().anchorHash)
        val codes = welt.verify().findingCodes()
        assertTrue(FindingCode.CHECKPOINT_KEY_UNKNOWN in codes && FindingCode.CHAIN_BROKEN !in codes)
        welt.db.keys.hidden -= missing
        assertEquals(emptyList<FindingCode>(), welt.verify().manipulations())
    }

    /** @spec SPEC-222 Nr. 5 Der nachgeholte Prüfpunkt einer gekürzten Kette trägt den Anker des vorigen. */
    @Test
    fun `der nachgeholte Prüfpunkt trägt den Anker der gekürzten Kette`() {
        val welt = RestoreWelt()
        welt.history(checkpoints = 2)
        val anchor = welt.shorten()
        welt.db.setVerificationKeysLoaded(restoreScope, false)
        assertTrue(welt.record(lastKnown = 4))
        assertTrue(welt.gapCheckpoints().isEmpty())
        welt.db.setVerificationKeysLoaded(restoreScope, true)
        assertTrue(welt.record(lastKnown = 4))
        assertEquals(anchor, welt.gapCheckpoints().single().anchorHash)
        assertEquals(emptyList<FindingCode>(), welt.verify().manipulations())
    }

    private fun deviating(scope: Pair<String, String>) =
        Triple(LogLevel.WARN, "Audit-Prüfpunkt steht aus: Restore-Angabe passt nicht zum Stand der Kette", mapOf(scope))

    /** Bestand mit erfasstem Restore, dessen Prüfpunkt aussteht; der Schlüssel ist erreichbar, das Log geleert. */
    private fun pending(checkpoints: Int = 1, at: Instant = restoreAt, lastKnown: Long = 4): RestoreWelt {
        val welt = RestoreWelt()
        welt.history(checkpoints = checkpoints)
        welt.signer.failing += restoreScope
        welt.record(lastKnown = lastKnown, at = at)
        welt.signer.failing -= restoreScope
        welt.signer.signed.clear()
        welt.signals.logs.clear()
        return welt
    }
}
