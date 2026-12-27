package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Erfassen eines Restores in der gespeicherten Kette (`StoredAuditRecovery`) über der Kette im Speicher. */
class RestoreErfassungTest {
    /** @spec SPEC-222 Nr. 5 (a) · ein fremdes Restore erfasst die Angabe der Installation nicht */
    @Test
    fun `hinter einem fremden Restore derselben Kennung entstehen das eigene Restore und sein Prüfpunkt`() {
        val scope = TransactionScope.Installation
        val welt = RestoreWelt()
        welt.history(scope)
        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 4)
        val foreign = welt.restores(scope).single().draft.auditId
        welt.db.change(scope, foreign) { it.copy(installationId = "other") }

        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 4)

        val own = welt.restores(scope).single { it.draft.installationId == PRUEF_INSTALLATION }
        assertEquals("restore-1", own.restoreData().restoreId)
        assertEquals(own.draft.auditId, welt.gapCheckpoints(scope).last().headAuditId)
        assertEquals(2, welt.gapCheckpoints(scope).size)
    }

    /** @spec SPEC-222 Nr. 5 (b) · der Zeitpunkt eines fremden Glieds am Kopf trägt den Lückenbeginn nicht */
    @Test
    fun `die Lücke beginnt bei der Epoche wenn der Kopf auf ein fremdes Ereignis zeigt`() {
        val scope = TransactionScope.Installation
        val welt = RestoreWelt()
        welt.history(scope)
        val id = checkNotNull(welt.head(scope).auditId)
        welt.db.change(scope, id) { it.copy(installationId = "other") }

        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 4)

        assertEquals(AuditGap(1, 4, Instant.EPOCH, restoreAt.millis()), welt.gapCheckpoints(scope).single().gap)
    }

    /**
     * Mit bekannter Nummer folgt der Prüfpunkt auf die größere aus ihr und der jüngsten vorhandenen; die Lücke reicht
     * vom Zeitpunkt des Kettenkopfs bis zum Restore. Eine verlorene Nummer hinter dem neuen Prüfpunkt fällt auf.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `bekannte Nummer über, gleich und unter der jüngsten bestimmt den Prüfpunkt`() {
        for ((lastKnown, sequence) in listOf(8L to 9L, 5L to 6L, 3L to 6L)) {
            val welt = RestoreWelt()
            welt.history(checkpoints = 5)
            val headTime = welt.db.chain(restoreScope).last().event.draft.occurredAt

            assertTrue(welt.record(lastKnown = lastKnown))

            val checkpoint = welt.db.checkpoints(restoreScope).last()
            assertEquals(sequence, checkpoint.sequence)
            assertEquals(AuditGap(6, sequence - 1, headTime.millis(), restoreAt.millis()), checkpoint.gap)
            assertEquals(listOf(FindingCode.RESTORE_GAP), welt.verify().findingCodes())
            val expected = if (sequence > 7) emptyList() else listOf(FindingCode.CHECKPOINT_NEWEST_MISSING)
            assertEquals(expected, welt.verify(lastKnown = 7).manipulations(), "bekannte Nummer $lastKnown")
        }
    }

    /**
     * Der höchste Prüfpunkt trägt 2^53 − 1. Lässt die gespeicherte Nummer keine höhere zu, endet das Erfassen einer
     * neuen `restoreId` mit Code und Gegenstand, und an der Kette ändert sich nichts.
     *
     * @spec SPEC-222 Nr. 5 (d)
     * @spec SPEC-428 Nr. 4
     */
    @Test
    fun `eine beschädigte Nummer ohne höhere beendet das Erfassen mit Code`() {
        val highest = 9_007_199_254_740_991L
        for (scope in listOf(restoreScope, TransactionScope.Installation)) {
            val tenantId = (scope as? TransactionScope.Tenant)?.tenantId
            fun world(sequence: Long) = RestoreWelt().apply {
                history(scope, checkpoints = 1)
                damageNumber(sequence, scope)
            }
            fun RestoreWelt.recordNew() {
                if (tenantId != null) record() else recovery().recordInstallationRestore("restore-1", restoreAt, null)
            }

            val last = world(highest - 1)
            last.recordNew()
            assertEquals(highest, last.gapCheckpoints(scope).single().sequence)

            for (sequence in listOf(highest, Long.MAX_VALUE)) {
                val welt = world(sequence)
                val before = welt.db.chain(scope) to welt.db.checkpoints(scope)
                val failure = assertThrows<InitializationFailed>("$scope $sequence") { welt.recordNew() }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
                assertEquals("sequence" to tenantId, failure.parameter to failure.tenantId)
                assertEquals(before, welt.db.chain(scope) to welt.db.checkpoints(scope))
            }
        }
    }

    /**
     * Ohne bekannte Nummer reicht die Lücke bis zu den Sekunden des Restores, mindestens bis zur jüngsten vorhandenen
     * Nummer; der danach gelöschte Prüfpunkt fällt auf.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ohne bekannte Nummer bestimmen die Sekunden des Restores den Prüfpunkt`() {
        val seconds = restoreAt.epochSecond
        for (newest in listOf(3L, seconds + 10)) {
            val welt = RestoreWelt()
            welt.history(checkpoints = 1)
            welt.db.save(restoreScope, welt.db.checkpoint(restoreScope, newest, restoreAt, welt.db.signer(restoreScope)))

            assertTrue(welt.record())

            val sequence = maxOf(newest, seconds) + 1
            val checkpoint = welt.db.checkpoints(restoreScope).last()
            assertEquals(sequence, checkpoint.sequence)
            assertEquals(newest + 1 to sequence - 1, checkNotNull(checkpoint.gap).let { it.fromSequence to it.toSequence })
            assertFalse(FindingCode.CHECKPOINT_NEWEST_MISSING in welt.verify(lastKnown = sequence - 1).findingCodes())
            welt.db.replaceCheckpoints(restoreScope) { all -> all.filter { it.sequence != sequence } }
            assertTrue(FindingCode.CHECKPOINT_NEWEST_MISSING in welt.verify(lastKnown = sequence).manipulations())
        }
    }

    /**
     * `AUDIT_RESTORE` und `AUDIT_CHECKPOINT` in ihrer Form für Mandant und Installation; signiert wird mit dem
     * Schlüssel des Geltungsraums, und der Anker ist der des vorigen Prüfpunkts.
     *
     * @spec SPEC-222 Nr. 5
     * @spec SPEC-123
     */
    @Test
    fun `Ereignisse und Prüfpunkt tragen Angabe, Lücke, Kopf, Schlüssel und Anker`() {
        val welt = RestoreWelt()
        for (scope in listOf(restoreScope, TransactionScope.Installation)) {
            welt.db.signWith(scope, welt.db.introduce(scope, "key-of-$scope", AuditKeyAlgorithm.ED25519))
            welt.history(scope, checkpoints = 2)
        }
        val heads = listOf(restoreScope, TransactionScope.Installation).associateWith { welt.head(it).auditId }

        welt.record(lastKnown = 4)
        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 4)

        for ((scope, id) in listOf(restoreScope to restoreTenant.value, TransactionScope.Installation to PRUEF_INSTALLATION)) {
            val (restore, created) = welt.db.chain(scope).takeLast(2).map { it.event }
            val checkpoint = welt.db.checkpoints(scope).last()
            assertEquals("AUDIT_RESTORE" to "AUDIT_CHECKPOINT", restore.draft.action to created.draft.action)
            for (event in listOf(restore, created)) {
                assertEquals("AUDIT_CHAIN", event.draft.objectRef.kind)
                assertEquals(id, event.draft.objectRef.id)
                assertEquals(5L, event.draft.objectRef.version)
                assertEquals("EXECUTED", event.draft.outcome)
                assertNull(event.draft.bindingChange)
            }
            val data = restore.restoreData()
            assertEquals("restore-1", data.restoreId)
            assertEquals(checkpoint.gap, data.gap)
            assertEquals(heads[scope], data.headAuditId)
            assertEquals(5L, checkpoint.sequence)
            assertEquals("key-of-$scope", checkpoint.keyId)
            assertEquals(restore.draft.auditId to restore.eventHash, checkpoint.headAuditId to checkpoint.headHash)
            assertEquals(created.previousHash, checkpoint.headHash)
            assertEquals(root(scope), checkpoint.anchorHash)
        }
        assertEquals(listOf(restoreScope, TransactionScope.Installation).map { it to "key-of-$it" }, welt.signer.signed)
        assertEquals(emptyList<FindingCode>(), welt.verify().manipulations())
        assertEquals(emptyList<FindingCode>(), welt.db.verifier().verifyInstallationChain(null).manipulations())
    }

    /**
     * Eine gekürzte Kette beginnt hinter dem Anker des vorigen Prüfpunkts, und ihn übernimmt der neue.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `der Anker einer gekürzten Kette stammt vom vorigen Prüfpunkt`() {
        val welt = RestoreWelt()
        welt.history(checkpoints = 2)
        val anchor = welt.shorten()

        welt.record(lastKnown = 9)

        assertEquals(anchor, welt.db.checkpoints(restoreScope).last().anchorHash)
        assertEquals(emptyList<FindingCode>(), welt.verify().manipulations())
    }

    /**
     * Dieselbe Angabe wirkt je Kette einmal, eine andere erneut.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `dieselbe Angabe wirkt einmal, eine andere erneut`() {
        val welt = RestoreWelt()
        welt.history(checkpoints = 1)
        repeat(2) { assertTrue(welt.record(lastKnown = 3)) }
        assertEquals(1 to 1, welt.restores().size to welt.gapCheckpoints().size)

        assertTrue(welt.record(restoreId = "restore-2", lastKnown = 3))

        assertEquals(listOf("restore-1", "restore-2"), welt.restores().map { it.restoreData().restoreId })
        assertEquals(listOf(4L, 5L), welt.gapCheckpoints().map { it.sequence })
    }

    /**
     * Eine Kennung außerhalb der signierten Form scheitert vor `sign` und lässt nichts zurück.
     *
     * @spec SPEC-222 Nr. 2
     */
    @Test
    fun `unzulässige Zeichenkette im Prüfpunkt scheitert vor dem Signieren ohne Spur`() {
        val welt = RestoreWelt()
        welt.history()
        welt.db.key(restoreScope, "key-\uD800", restoreAt)
        val before = welt.db.chain(restoreScope)

        assertThrows<IllegalArgumentException> { welt.record(lastKnown = 3) }

        assertEquals(before, welt.db.chain(restoreScope))
        assertTrue(welt.db.checkpoints(restoreScope).isEmpty())
        assertTrue(welt.signer.signed.isEmpty())
        assertTrue(welt.signals.logs.isEmpty())
    }

    /**
     * Je Prüfpunkt Zähler und Eintrag mit `sequence` und Geltungsraum, ohne Inhalte.
     *
     * @spec SPEC-222 Nr. 3
     * @spec SPEC-128
     */
    @Test
    fun `jeder Prüfpunkt des Restores wird gezählt und gemeldet`() {
        val welt = RestoreWelt()
        welt.history()
        welt.history(TransactionScope.Installation)
        welt.record(lastKnown = 3)
        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 6)

        val fields = listOf(
            mapOf("tenant_id" to restoreTenant.value, "sequence" to "4"),
            mapOf("scope" to "installation", "sequence" to "7"),
        )
        assertEquals(fields.map { "blf.audit.checkpoint" to it }, welt.signals.counts)
        assertEquals(fields.map { LogLevel.INFO to it }, welt.signals.logs.map { it.level to it.fields })
    }

    /** @spec SPEC-455 Nr. 5 Ohne Adapter gehen die Einträge mit denselben Feldern an `System.Logger`. */
    @Test
    fun `ohne Observability-Adapter meldet das Systemlog`() {
        val welt = RestoreWelt()
        welt.history()
        welt.history(TransactionScope.Installation)
        val lines = systemLog("open-iam.audit") {
            welt.recovery(observer = null).recordRestore(restoreTenant, "restore-1", restoreAt, 3)
            welt.recovery(observer = null).recordInstallationRestore("restore-1", restoreAt, 6)
        }
        assertEquals(listOf(Level.INFO, Level.INFO), lines.map { it.first })
        assertTrue(lines[0].second.endsWith(" sequence=4 tenant_id=restored"), lines[0].second)
        assertTrue(lines[1].second.endsWith(" scope=installation sequence=7"), lines[1].second)
    }

    /** @spec SPEC-222 Nr. 5 Eine Kette ohne Prüfpunkt beginnt die Lücke bei 1. */
    @Test
    fun `ohne früheren Prüfpunkt beginnt die Lücke bei eins`() {
        for (lastKnown in listOf(null, 4L)) {
            val welt = RestoreWelt()
            welt.history()
            welt.record(lastKnown = lastKnown)
            val checkpoint = welt.db.checkpoints(restoreScope).single()
            assertEquals((lastKnown ?: restoreAt.epochSecond) + 1, checkpoint.sequence)
            assertEquals(1L, checkNotNull(checkpoint.gap).fromSequence)
            assertEquals(Sha256.hex(restoreTenant.value), checkpoint.anchorHash)
        }
    }

    /**
     * Sind bei einem Mandanten in `ACTIVE` alle Zeilen entfernt und der Kopf steht, wird der Restore erfasst; die
     * Prüfung meldet die Entfernung.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `eine geleerte Kette mit stehendem Kopf wird erfasst und fällt auf`() {
        val welt = RestoreWelt()
        welt.history(checkpoints = 2)
        val head = welt.head()
        welt.db.clear(restoreScope)

        assertTrue(welt.record(lastKnown = 4))

        val data = welt.restores().single().restoreData()
        assertEquals(AuditGap(1, 4, Instant.EPOCH, restoreAt.millis()), data.gap)
        assertEquals(head.auditId, data.headAuditId)
        assertEquals(Sha256.hex(restoreTenant.value), welt.db.checkpoints(restoreScope).single().anchorHash)
        assertTrue(FindingCode.CHAIN_BROKEN in welt.verify().manipulations())
    }

    /** @spec SPEC-222 Nr. 5 An die leere Kette der Installation tritt `AUDIT_RESTORE` als erstes Ereignis. */
    @Test
    fun `die nie geführte Kette der Installation beginnt mit dem Restore`() {
        val welt = RestoreWelt()
        welt.db.signer(TransactionScope.Installation)

        welt.recovery().recordInstallationRestore("restore-1", restoreAt, null)

        val first = welt.db.chain(TransactionScope.Installation).first().event
        assertEquals("AUDIT_RESTORE", first.draft.action)
        assertNull(first.restoreData().headAuditId)
        assertEquals(Instant.EPOCH, checkNotNull(first.restoreData().gap).from)
        val checkpoint = welt.db.checkpoints(TransactionScope.Installation).single()
        assertEquals(AuditJson.installationRoot(PRUEF_INSTALLATION), checkpoint.anchorHash)
        assertEquals(first.draft.auditId, checkpoint.headAuditId)
        assertEquals(emptyList<FindingCode>(), welt.db.verifier().verifyInstallationChain(null).manipulations())
    }

    /**
     * Die entfernte Kette eines Mandanten in `DELETED` bleibt unverändert und gehört zum Bestand; eine bestehende wird
     * erfasst wie jede andere.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ein gelöschter Mandant wird mit bestehender Kette erfasst, ohne sie nicht`() {
        val deleted = TenantId("deleted")
        val scope = TransactionScope.Tenant(deleted)
        for (removed in listOf(true, false)) {
            val welt = RestoreWelt()
            welt.db.tenant(deleted, TenantState.DELETED, restoreAt.minusSeconds(1))
            welt.history(scope, checkpoints = 1)
            if (removed) welt.db.clear(scope)

            assertTrue(welt.record(lastKnown = 3, tenantId = deleted))

            assertEquals(if (removed) 0 else 1, welt.restores(scope).size)
            assertEquals(if (removed) 0 else 1, welt.signer.signed.size)
            assertEquals(if (removed) 0 else 1, welt.gapCheckpoints(scope).size)
            val manipulations = welt.db.verifier().verifyChain(deleted, null).manipulations()
            assertEquals(removed, FindingCode.CHAIN_BROKEN in manipulations)
        }
    }

    /**
     * Von mehreren Schlüsseln signiert der verwendbare mit dem spätesten `validFrom`, bei Gleichstand der mit der
     * kleinsten `keyId`; gelesen wird vor dem Signieren.
     *
     * @spec SPEC-458 Nr. 2
     */
    @Test
    fun `die Wahl des Schlüssels übergeht jeden nicht verwendbaren`() {
        val welt = RestoreWelt()
        welt.history()
        val day = pruefZeit.minus(1, ChronoUnit.DAYS)
        with(welt.db) {
            key(restoreScope, "z-early", day)
            key(restoreScope, "b-late", day.plusSeconds(10))
            key(restoreScope, "revoked", day.plusSeconds(20))
            custody.revoke(restoreScope, "revoked", pruefZeit)
            key(restoreScope, "compromised", day.plusSeconds(20))
            custody.compromise(restoreScope, "compromised", pruefZeit)
            key(restoreScope, "expired", day.plusSeconds(20), pruefZeit)
            key(restoreScope, "future", pruefZeit.plusNanos(1))
        }
        val foreign = welt.db.keys.keys(restoreScope).first()
        welt.signer.added += foreign.copy(tenantId = TenantId("foreign"), validFrom = day.plusSeconds(20))
        welt.record(lastKnown = 3)
        welt.db.key(restoreScope, "a-late", day.plusSeconds(10))
        welt.db.key(restoreScope, "c-late", day.plusSeconds(10))
        welt.record(restoreId = "restore-2", lastKnown = 9)

        assertEquals(listOf("b-late", "a-late"), welt.signer.signed.map { it.second })
        assertEquals(listOf("keys", "sign", "keys", "sign"), welt.signer.calls)
    }

    /** @spec SPEC-222 Nr. 5 Liegt der Kettenkopf nach dem Restore, beginnt und endet die Lücke mit ihm. */
    @Test
    fun `ein Kopf nach dem Restore ergibt eine Lücke ohne Dauer`() {
        val welt = RestoreWelt()
        welt.history(checkpoints = 1)
        welt.event(restoreScope, restoreAt.plusSeconds(60))
        welt.record(lastKnown = 3)
        val gap = checkNotNull(welt.db.checkpoints(restoreScope).last().gap)
        assertEquals(restoreAt.millis() to restoreAt.millis(), gap.from to gap.to)
        assertEquals(listOf(FindingCode.RESTORE_GAP), welt.verify().findingCodes())
    }

    /**
     * Beginnt die Kette nach dem Restore, gehört der Mandant nicht zum wiederhergestellten Bestand, auch bei
     * wiederholter Angabe. Ein Beginn genau zum Restore und ein späterer Zustandswechsel ändern daran nichts.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ein nach dem Restore angelegter Mandant bleibt unberührt`() {
        val created = TenantId("created")
        val scope = TransactionScope.Tenant(created)
        for ((begin, restored) in listOf(restoreAt.plusNanos(1) to false, restoreAt to true)) {
            val welt = RestoreWelt()
            welt.db.tenant(created, TenantState.ACTIVE, restoreAt.plusSeconds(100))
            welt.db.signer(scope)
            welt.event(scope, begin)
            repeat(2) { assertEquals(restored, welt.record(lastKnown = 3, tenantId = created)) }
            assertEquals(if (restored) 1 else 0, welt.restores(scope).size)
            assertEquals(if (restored) 1 else 0, welt.db.checkpoints(scope).size)
        }
    }

    /**
     * Den Beginn nach dem Restore belegt allein das erste Ereignis eines Mandanten an der Kettenwurzel: Eine Kette ohne
     * ihren Anfang und die der Installation werden erfasst.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `eine Kette ohne Anfang und die der Installation zählen als wiederhergestellt`() {
        val welt = RestoreWelt()
        for (scope in listOf(restoreScope, TransactionScope.Installation)) {
            welt.db.signer(scope)
            repeat(2) { welt.event(scope, restoreAt.plusSeconds(1L + it)) }
        }
        welt.db.delete(restoreScope, welt.db.chain(restoreScope).first().event.draft.auditId)

        assertTrue(welt.record(lastKnown = 3))
        welt.recovery().recordInstallationRestore("restore-1", restoreAt, 3)

        assertEquals(1, welt.restores().size)
        assertEquals(1, welt.restores(TransactionScope.Installation).size)
    }

    private fun root(scope: TransactionScope) =
        if (scope == TransactionScope.Installation) AuditJson.installationRoot(PRUEF_INSTALLATION)
        else Sha256.hex(restoreTenant.value)

    private fun Instant.millis() = truncatedTo(ChronoUnit.MILLIS)

    private fun systemLog(name: String, action: () -> Unit): List<Pair<Level, String>> {
        val lines = mutableListOf<Pair<Level, String>>()
        val handler = object : Handler() {
            override fun publish(record: LogRecord) {
                lines += record.level to record.message
            }

            override fun flush() = Unit

            override fun close() = Unit
        }
        val logger = Logger.getLogger(name)
        logger.addHandler(handler)
        try {
            action()
        } finally {
            logger.removeHandler(handler)
        }
        return lines
    }
}
