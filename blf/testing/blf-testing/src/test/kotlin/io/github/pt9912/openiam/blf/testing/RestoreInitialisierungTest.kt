package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionFailed.Kind
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.VerificationResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die Schritte der Initialisierung mit Restore-Angabe (`RestoreInitialization`) über der Kette im Speicher. */
class RestoreInitialisierungTest {
    /**
     * Jede Kette rechnet mit ihrer Angabe, Mandanten aufsteigend, die Installation zuletzt.
     *
     * @spec SPEC-428 Nr. 3 d)
     */
    @Test
    fun `jede Kette rechnet mit ihrer Nummer, die Installation zuletzt`() {
        val welt = world(B, A)

        welt.start(notice(mapOf(A.value to 3L), installation = 6L))

        assertEquals(listOf(scope(A), scope(B), TransactionScope.Installation), welt.signer.signed.map { it.first })
        assertEquals(4L, welt.gapCheckpoints(scope(A)).single().sequence)
        assertEquals(restoreAt.epochSecond + 1, welt.gapCheckpoints(scope(B)).single().sequence)
        assertEquals(7L, welt.gapCheckpoints(TransactionScope.Installation).single().sequence)
    }

    /**
     * Die Prüfung nennt jede Kette, die Installation zuletzt; je `MANIPULATION` und je `NOT_EXECUTED` ein Eintrag, und
     * kein Befund hält den Start an.
     *
     * @spec SPEC-428 Nr. 3 g)
     * @spec SPEC-482 Nr. 5
     */
    @Test
    fun `die Prüfung nennt jede Kette und meldet Manipulation und nicht ausgeführte Prüfung`() {
        val clean = world(B, A)
        val report = clean.start(notice(mapOf(A.value to 3L, B.value to 3L), installation = 6L)).verified
        assertEquals(listOf(A, B, null), report.map { it.tenantId })
        assertTrue(report.all { it.findingCodes() == listOf(FindingCode.RESTORE_GAP) }, report.toString())
        assertTrue(clean.signals.logs.none { it.level == LogLevel.ERROR })

        val damaged = world(B, A)
        for (scope in listOf(scope(A), TransactionScope.Installation)) {
            damaged.db.delete(scope, damaged.db.chain(scope).first().event.draft.auditId)
        }
        damaged.db.setVerificationKeysLoaded(scope(B), false)
        val found = damaged.start(notice(emptyMap())).verified
        assertTrue(FindingCode.CHAIN_BROKEN in found[0].manipulations())
        assertEquals(VerificationResult.NOT_EXECUTED, found[1].result)
        val expected = found[0].manipulations().map { mapOf("code" to it.name, "tenant_id" to "a") } +
            mapOf("code" to "NOT_EXECUTED", "tenant_id" to "b") +
            found[2].manipulations().map { mapOf("code" to it.name, "scope" to "installation") }
        val pending = damaged.signals.logs.filter { it.level == LogLevel.WARN }.map { it.fields }
        assertEquals(listOf(mapOf("tenant_id" to "b")), pending)
        assertEquals(expected, damaged.signals.logs.filter { it.level == LogLevel.ERROR }.map { it.fields })
    }

    /** @spec SPEC-222 Nr. 5 Die entfernte Kette eines Mandanten in `DELETED` steht in der Prüfung und hält nicht an. */
    @Test
    fun `die entfernte Kette eines gelöschten Mandanten steht in der Prüfung`() {
        val welt = world(A)
        welt.db.tenant(B, TenantState.DELETED, restoreAt.minusSeconds(1))
        welt.history(scope(B), checkpoints = 1)
        welt.db.clear(scope(B))
        val run = welt.start(notice(emptyMap()))
        assertEquals(listOf(A, B, null), run.verified.map { it.tenantId })
        assertTrue(FindingCode.CHAIN_BROKEN in run.verified[1].manipulations())
        assertTrue(welt.restores(scope(B)).isEmpty())
    }

    /** @spec SPEC-222 Nr. 5 Ein nicht erreichbarer Schlüssel betrifft allein seine Kette. */
    @Test
    fun `ein fehlender Schlüssel lässt allein seinen Prüfpunkt ausstehen`() {
        for (missing in listOf(scope(A), TransactionScope.Installation)) {
            val welt = world(A, B)
            welt.signer.failing += missing
            val run = welt.start(notice(mapOf(A.value to 3L, B.value to 3L), installation = 6L))
            assertTrue(run.verified.all { it.manipulations().isEmpty() }, run.verified.toString())
            for (scope in listOf(scope(A), scope(B), TransactionScope.Installation)) {
                assertEquals(1, welt.restores(scope).size)
                assertEquals(if (scope == missing) 0 else 1, welt.gapCheckpoints(scope).size, "$missing, $scope")
            }
        }
    }

    /** @spec SPEC-428 Nr. 6 Eine Nummer zu einem nicht geführten Mandanten ergibt genau eine Warnung. */
    @Test
    fun `eine Nummer zu einem nicht geführten Mandanten wird gemeldet`() {
        val welt = world(A)
        val run = welt.start(notice(mapOf(A.value to 3L, "gone" to 9L)))
        assertEquals(4L, welt.gapCheckpoints(scope(A)).single().sequence)
        assertEquals(listOf(A, null), run.verified.map { it.tenantId })
        assertEquals(listOf(scope(A), TransactionScope.Installation), welt.signer.signed.map { it.first })
        val warnings = welt.signals.logs.filter { it.level == LogLevel.WARN }.map { it.fields }
        assertEquals(listOf(mapOf("tenant_id" to "gone")), warnings)
    }

    /**
     * Teilnehmer erhalten nach dem Erfassen jeder Kette die Mandanten des wiederhergestellten Bestands, keinen danach
     * angelegten und keinen, der zwischen Erfassen und Anwenden entsteht; die Installation gehört stets dazu.
     *
     * @spec SPEC-222 Nr. 5
     * @spec SPEC-428 Nr. 3 d)
     */
    @Test
    fun `Teilnehmer erhalten allein die wiederhergestellten Mandanten`() {
        val welt = world(A)
        welt.db.tenant(C, TenantState.ACTIVE)
        welt.db.signer(scope(C))
        welt.event(scope(C), restoreAt.plusSeconds(1))
        welt.signer.failing += TransactionScope.Installation
        val late = Teilnehmer { welt.db.tenant(TenantId("late"), TenantState.ACTIVE) }
        val seen = Teilnehmer { assertEquals(1, welt.restores(TransactionScope.Installation).size) }

        val run = welt.start(notice(mapOf(A.value to 3L), installation = 6L), late, seen)

        assertEquals(listOf(setOf(A)), seen.tenants)
        assertTrue(welt.restores(scope(C)).isEmpty() && welt.db.checkpoints(scope(C)).isEmpty())
        assertTrue(C in run.verified.map { it.tenantId })

        welt.signer.failing.clear()
        welt.start(notice(mapOf(A.value to 3L), installation = 6L), seen)
        assertEquals(1, welt.restores(TransactionScope.Installation).size)
        assertEquals(7L, welt.gapCheckpoints(TransactionScope.Installation).single().sequence)
        assertTrue(welt.restores(scope(C)).isEmpty() && C !in seen.tenants.last())
    }

    /**
     * Ein gescheiterter Teilnehmer beendet den Start mit seinem Code; derselbe Restore wirkt danach auf ihn, ohne
     * zweites Ereignis.
     *
     * @spec SPEC-428 Nr. 3 d)
     */
    @Test
    fun `ein gescheiterter Teilnehmer wirkt beim nächsten Start`() {
        val welt = world(A)
        var fails = true
        val participant = Teilnehmer { if (fails) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE) }
        val failure = assertThrows<InitializationFailed> { welt.start(notice(emptyMap()), participant) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        fails = false
        welt.start(notice(emptyMap()), participant)
        assertEquals(listOf(setOf(A)), participant.tenants)
        assertEquals(1, welt.restores(scope(A)).size)
    }

    /**
     * Das Erfassen wiederholt die ganze Transaktion bei `CONFLICT` und erfasst einmal; nach dem letzten Versuch und bei
     * jedem anderen Fehler der Datenhaltung endet es mit `PERSISTENCE_UNAVAILABLE` und ohne Ereignis.
     *
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-445
     */
    @Test
    fun `ein Konflikt beim Erfassen wird bis zum Budget wiederholt`() {
        for ((kind, failures, attempts) in listOf(
            Triple(Kind.CONFLICT, 1, 2), Triple(Kind.CONFLICT, 4, 5), Triple(Kind.CONFLICT, 5, 5),
            Triple(Kind.UNAVAILABLE, 1, 1),
        )) {
            val welt = world(A)
            val unit = Scheiternd(welt.db.unit, kind, failures)
            val recovery = welt.db.recovery(welt.signer, welt.signals, unit = unit)
            val name = "$kind $failures"
            if (attempts > failures) {
                assertTrue(recovery.recordRestore(A, "restore-1", restoreAt, 3), name)
            } else {
                val failure = assertThrows<BlfException>(name) { recovery.recordRestore(A, "restore-1", restoreAt, 3) }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
            }
            assertEquals(attempts, unit.calls, name)
            assertEquals(if (attempts > failures) 1 else 0, welt.restores(scope(A)).size, name)
            assertEquals(if (attempts > failures) 1 else 0, welt.gapCheckpoints(scope(A)).size, name)
        }
    }

    /** @spec SPEC-428 Nr. 4 Ein Fehler der Datenhaltung im Schritt trägt Code und Ursache. */
    @Test
    fun `ein Fehler der Datenhaltung beendet den Start mit Code`() {
        val welt = world(A)
        val unit = Scheiternd(welt.db.unit, Kind.UNAVAILABLE, 1)
        val steps = welt.db.restoreInitialization(welt.recovery(), welt.signals, unit)
        val failure = assertThrows<InitializationFailed> { steps.record(notice(emptyMap()), emptyList()) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(Kind.UNAVAILABLE, (failure.cause as TransactionFailed).kind)
        assertTrue(welt.restores(scope(A)).isEmpty())
    }

    /** Lässt die ersten [failures] Transaktionen nach ihrer Arbeit mit [kind] scheitern; nichts davon bleibt. */
    private class Scheiternd(
        private val inner: UnitOfWork, private val kind: Kind, private val failures: Int,
    ) : UnitOfWork {
        var calls = 0

        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = inner.execute(scope) { tx ->
            work(tx).also { if (++calls <= failures) throw TransactionFailed(kind) }
        }
    }

    /**
     * Ohne `INSTALLATION_ID` entfällt die nie geführte Kette der Installation; eine bestehende beendet den Start vor
     * dem ersten Ereignis.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ohne Kennung der Installation entscheidet ihr Kettenkopf`() {
        val absent = RestoreWelt(A).also { it.history(scope(A)) }
        val run = absent.start(notice(emptyMap()), installationId = null)
        assertEquals(listOf<TenantId?>(A), run.verified.map { it.tenantId })
        assertEquals(1, absent.restores(scope(A)).size)
        assertTrue(absent.db.chain(TransactionScope.Installation).isEmpty())

        val present = world(A)
        val failure = assertThrows<InitializationFailed> { present.start(notice(emptyMap()), installationId = null) }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID to "INSTALLATION_ID", failure.code to failure.parameter)
        assertTrue(present.restores(scope(A)).isEmpty())
    }

    private class Run(val verified: List<ChainVerification>)

    private class Teilnehmer(private val before: () -> Unit) : InitializationParticipant {
        val tenants = mutableListOf<Set<TenantId>>()

        override fun applyRestore(restore: RestoreNotice, restoredTenants: Set<TenantId>) {
            before()
            tenants += restoredTenants
        }
    }

    private fun RestoreWelt.start(
        notice: RestoreNotice, vararg participants: InitializationParticipant,
        installationId: String? = PRUEF_INSTALLATION,
    ): Run {
        val steps = db.restoreInitialization(recovery(installationId = installationId), signals)
        val recorded = steps.record(notice, participants.toList())
        return Run(steps.verify(recorded))
    }

    /** Je Mandant und Installation eine Kette ohne Prüfpunkt mit ihrem Schlüssel. */
    private fun world(vararg tenants: TenantId) = RestoreWelt(*tenants).also { welt ->
        (tenants.map(::scope) + TransactionScope.Installation).forEach { welt.history(it) }
    }

    private fun notice(known: Map<String, Long>, installation: Long? = null) =
        RestoreNotice("restore-1", restoreAt, known, installation)

    private companion object {
        val A = TenantId("a")
        val B = TenantId("b")
        val C = TenantId("c")

        fun scope(tenantId: TenantId): TransactionScope = TransactionScope.Tenant(tenantId)
    }
}
