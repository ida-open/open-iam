package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.security.AuditIssuerKeyRecord
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * `AuditIssuerKeyRecord` über der Kette im Speicher ([AuditPruefBestand]). Die
 * Leseverträge der Kette in PostgreSQL prüft die Integration der Persistenz.
 */
class AuditIssuerKeyRecordTest {
    /**
     * @spec SPEC-300 Nr. 5 kein fremder Treffer und Warnung ohne Daten
     * @spec SPEC-480 Nr. 6 f) (1) Ereignis des genannten Mandanten
     */
    @Test
    fun `die einzige passende Abweichung eines fremden Mandanten zählt nicht`() {
        val pages = pages(1, hit = 1, foreign = 1..1)
        assertStoreWarning("Die Datenhaltung lieferte fremde Audit-Einträge") {
            assertFalse(pages.recorded())
        }
        assertEquals(listOf<UUID?>(null), pages.cursors)
    }

    /**
     * Die gelieferte Position der letzten Zeile bleibt als interner Cursor erhalten, auch bei einer
     * vollständig fremden Seite. Erst die nächste Lesung liefert den eigenen Treffer oder das Ende.
     *
     * @spec SPEC-300 Nr. 5 Weiterlesen hinter fremden Einträgen
     * @spec SPEC-441 Nr. 7 a) after
     * @spec SPEC-480 Nr. 6 f) (1) eigener Treffer
     */
    @Test
    fun `hinter gemischter und vollständig fremder Seite folgt die Lesung ab dem gelieferten Ende`() {
        for (foreign in listOf(100..100, 1..100)) {
            for (hit in listOf(true, false)) {
                val count = if (hit) 101 else 100
                val pages = pages(count, hit = 101, foreign = foreign, reads = 2)
                assertEquals(hit, pages.recorded())
                assertEquals(listOf(null, UUID(0, 100)), pages.cursors)
            }
        }
    }

    /**
     * Die erste Seite kehrt unmittelbar oder hinter einer zweiten vollen fremden Seite wieder.
     *
     * @spec SPEC-441 Nr. 1 a) und Nr. 7 a) Fortschritt der Kettenlesung
     * @spec SPEC-480 Nr. 6 f) (2) Lesefehler
     */
    @Test
    fun `Wiederkehr einer vollen fremden Seite beendet die Suche beim ersten wiederholten Cursor`() {
        for (count in listOf(100, 200)) {
            val pages = pages(count, hit = 0, foreign = 1..count, reads = count / 100 + 1, fault = Fault.REPEATED_PAGE)
            val failure = assertThrows(BlfException::class.java) { pages.recorded() }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
            assertEquals(listOf(null) + (100..count step 100).map { UUID(0, it.toLong()) }, pages.cursors)
        }
    }

    /**
     * Die erste Seite enthält allein fremde Zeilen. Eine kurze Seite endet an derselben Position
     * und enthält vor ihr einen eigenen Treffer.
     *
     * @spec SPEC-441 Nr. 1 a) und Nr. 7 a) Fortschritt vor Auswertung
     * @spec SPEC-480 Nr. 6 f) (2) Lesefehler statt Treffer
     */
    @Test
    fun `ein eigener Treffer vor dem wiederholten Cursor bestätigt die Abweichung nicht`() {
        val pages = pages(101, hit = 101, foreign = 1..100, reads = 2, fault = Fault.REPEATED_END)
        val failure = assertThrows(BlfException::class.java) { pages.recorded() }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(listOf(null, UUID(0, 100)), pages.cursors)
    }

    /**
     * Vor der Grenze liegen eine fremde Zeile und ein eigener Treffer. Die Grenze gilt für die gelieferte Seite.
     *
     * @spec SPEC-441 Nr. 1 a) und Nr. 7 a) Höchstzahl
     * @spec SPEC-480 Nr. 6 f) (1) und (2) eigener Treffer oder Lesefehler
     */
    @Test
    fun `die gelieferte Seite wird vor Filterung und Treffer auf Überlänge geprüft`() {
        val full = pages(100, hit = 2, foreign = 1..1)
        assertTrue(full.recorded())
        assertEquals(listOf<UUID?>(null), full.cursors)

        val extra = pages(101, hit = 2, foreign = 1..1, fault = Fault.EXTRA_ROW)
        assertStoreWarning("Die Datenhaltung antwortete vertragswidrig") {
            val failure = assertThrows(BlfException::class.java) { extra.recorded() }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        }
        assertEquals(listOf<UUID?>(null), extra.cursors)
    }

    /**
     * @spec SPEC-441 Nr. 1 a) doppelte eigene Kennung innerhalb einer Antwort
     * @spec SPEC-480 Nr. 6 f) (2) Lesefehler trotz früherem Treffer
     */
    @Test
    fun `eine doppelte Kennung auf derselben Seite entwertet auch einen früheren eigenen Treffer`() {
        for (hit in listOf(0, 2)) {
            val pages = pages(2, hit = hit, foreign = IntRange.EMPTY, fault = Fault.DUPLICATE)
            assertUnavailable(pages, listOf(null))
        }
    }

    /**
     * @spec SPEC-441 Nr. 1 a) und Nr. 7 a) alle Einträge liegen hinter after
     * @spec SPEC-480 Nr. 6 f) (2) Lesefehler statt Treffer
     */
    @Test
    fun `der eigene Cursor vor einem neuen Treffer auf der nächsten Seite ist ein Portausfall`() {
        val pages = pages(101, hit = 101, foreign = IntRange.EMPTY, reads = 2, fault = Fault.REPEATED_CURSOR)
        assertUnavailable(pages, listOf(null, UUID(0, 100)))
    }

    /**
     * Die erste Seite endet mit einer fremden 100. Auf der letzten Seite steht die eigene 100
     * vor oder hinter dem Treffer oder ist selbst der Treffer. Die Schlusszeile hat eine neue Kennung.
     *
     * @spec SPEC-441 Nr. 1 a) und Nr. 7 a) eigene Einträge hinter jedem verwendeten after
     * @spec SPEC-480 Nr. 6 f) (2) Lesefehler statt Treffer
     */
    @Test
    fun `ein Cursor aus einer fremden Zeile darf auf keiner Folgeseite als eigenes Ereignis wiederkehren`() {
        for (start in listOf(100, 200)) {
            val expected = listOf(null) + (100..start step 100).map { UUID(0, it.toLong()) }
            for (fault in listOf(Fault.REPEATED_CURSOR, Fault.CURSOR_AFTER_FIRST)) {
                for (hit in listOf(100, start + 1)) {
                    val pages = pages(start + 2, hit, foreign = 100..100, reads = expected.size, fault = fault)
                    val failure = assertThrows(BlfException::class.java) { pages.recorded() }
                    assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
                    assertEquals(expected, pages.cursors)
                }
            }
        }
    }

    /**
     * Die erste Seite enthält die eigenen 1 bis 99 und dazwischen eine fremde 100.
     * Erst auf die Anfrage hinter 99 liefert die Kette die eigene 100.
     *
     * @spec SPEC-300 Nr. 5 und 7 gleiche Kennung in zwei Mandanten ohne Cursorbezug
     * @spec SPEC-441 Nr. 7 a) Fortsetzung hinter dem letzten gelesenen Ereignis
     * @spec SPEC-480 Nr. 6 f) (1) eigener Treffer auf einer späteren Seite
     */
    @Test
    fun `eine fremde Innenposition sperrt den eigenen Treffer auf der Folgeseite nicht`() {
        val pages = pages(100, hit = 100, foreign = IntRange.EMPTY, reads = 2, fault = Fault.SHARED_INTERIOR)
        assertStoreWarning("Die Datenhaltung lieferte fremde Audit-Einträge") {
            assertTrue(pages.recorded())
        }
        assertEquals(listOf(null, UUID(0, 99)), pages.cursors)
    }

    /**
     * @spec SPEC-441 Nr. 1 a) und Nr. 7 a) doppelte eigene Kennung über Seiten hinweg
     * @spec SPEC-480 Nr. 6 f) (2) Lesefehler statt Treffer
     */
    @Test
    fun `ein Eintrag aus der Mitte der ersten Seite darf vor dem Treffer auf der dritten Seite nicht wiederkehren`() {
        val pages = pages(201, hit = 201, foreign = IntRange.EMPTY, reads = 3, fault = Fault.REPEATED_INTERIOR)
        assertUnavailable(pages, listOf(null, UUID(0, 100), UUID(0, 200)))
    }

    /**
     * @spec SPEC-300 Nr. 5 und 7 gleiche Kennung in zwei Mandanten
     * @spec SPEC-480 Nr. 6 f) (1) eigener Treffer
     */
    @Test
    fun `eine fremde Kennung sperrt den eigenen Treffer mit derselben Kennung nicht`() {
        val pages = pages(2, hit = 1, foreign = IntRange.EMPTY, fault = Fault.SHARED_ID)
        assertStoreWarning("Die Datenhaltung lieferte fremde Audit-Einträge") {
            assertTrue(pages.recorded())
        }
        assertEquals(listOf<UUID?>(null), pages.cursors)
    }

    private fun assertUnavailable(pages: Pages, expected: List<UUID?>) {
        assertStoreWarning("Die Datenhaltung antwortete vertragswidrig") {
            val failure = assertThrows(BlfException::class.java) { pages.recorded() }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        }
        assertEquals(expected, pages.cursors)
    }

    private enum class Fault {
        NONE, REPEATED_PAGE, REPEATED_END, EXTRA_ROW, DUPLICATE, REPEATED_CURSOR, CURSOR_AFTER_FIRST,
        REPEATED_INTERIOR, SHARED_ID, SHARED_INTERIOR,
    }

    private fun pages(
        count: Int, hit: Int, foreign: IntRange, reads: Int = 1, fault: Fault = Fault.NONE,
    ): Pages {
        val db = AuditPruefBestand()
        val tenant = TenantId("audit-own")
        val scope = TransactionScope.Tenant(tenant)
        for (number in 1..count) {
            val draft = if (number == hit) {
                policy(db, scope, number.toLong(), PolicyChangeParameter.TOKEN_RSA_MIN_BITS)
            } else {
                db.draft(scope, number.toLong())
            }
            db.append(draft, COMMITTED)
        }
        return Pages(db, tenant, foreign, reads, fault)
    }

    /** Am Ereignis tauscht die Probe nur den Mandanten aus. [fault] steuert die Seitenbildung. */
    private class Pages(
        private val db: AuditPruefBestand,
        private val tenant: TenantId,
        private val foreign: IntRange,
        private val reads: Int,
        private val fault: Fault,
    ) : AuditChainStore by db.store {
        val cursors = mutableListOf<UUID?>()

        fun recorded() = AuditIssuerKeyRecord(db.unit, this) { true }.isRecorded(tenant, ISSUER, BITS)

        override fun records(
            tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
        ): List<AuditRecord> {
            cursors += after
            assertTrue(cursors.size <= reads, "Unerwartete weitere Lesung")
            assertEquals(100, limit)
            val page = when (fault) {
                Fault.NONE -> db.store.records(tx, scope, after, limit)
                Fault.EXTRA_ROW -> db.store.records(tx, scope, after, limit + 1)
                Fault.DUPLICATE -> db.store.records(tx, scope, after, limit).let { it + it.first() }
                Fault.SHARED_ID, Fault.SHARED_INTERIOR -> withSharedId(db.store.records(tx, scope, after, limit), after)
                Fault.REPEATED_CURSOR, Fault.CURSOR_AFTER_FIRST, Fault.REPEATED_INTERIOR -> {
                    val rows = db.store.records(tx, scope, after, limit)
                    if (cursors.size == reads) return withRepetition(rows, db.store.records(tx, scope, null, limit))
                    rows
                }
                Fault.REPEATED_PAGE ->
                    db.store.records(tx, scope, if (cursors.size == reads) null else after, limit)
                Fault.REPEATED_END -> {
                    val rows = db.store.records(tx, scope, after, limit)
                    if (after == null) rows else rows + db.store.records(tx, scope, null, limit).last()
                }
            }
            return page.map { row ->
                if (row.event.draft.auditId.leastSignificantBits.toInt() in foreign) row.foreign() else row
            }
        }

        /** Bei voller Seite verschiebt die zusätzliche fremde Zeile den eigenen Treffer auf die Folgeseite. */
        private fun withSharedId(rows: List<AuditRecord>, after: UUID?): List<AuditRecord> {
            if (after != null) return rows
            if (fault == Fault.SHARED_ID) return listOf(rows.first().foreign()) + rows
            return rows.dropLast(1).toMutableList().apply { add(rows.size / 2, rows.last().foreign()) }
        }

        /** Die Wiederholung stammt aus der eigenen Kette, auch bei fremder erster Antwort. */
        private fun withRepetition(rows: List<AuditRecord>, first: List<AuditRecord>): List<AuditRecord> {
            val repeated = if (fault == Fault.REPEATED_INTERIOR) first[first.size / 2] else first.last()
            val index = if (fault == Fault.CURSOR_AFTER_FIRST) 1 else 0
            return rows.toMutableList().apply { add(index, repeated) }
        }

        private fun AuditRecord.foreign() =
            copy(event = event.copy(draft = event.draft.copy(tenantId = TenantId("audit-foreign"))))
    }

    /**
     * Vertragsfälle `IKR-SC-01` (Treffer online und im Archiv) und `IKR-SC-02` (Lesestörung); dazu die Suche über die
     * erste Seite hinaus, an einem fremden Parameter vorbei, und die Abweisung vor der Initialisierung.
     * `SPEC-480` Nr. 6 f) (1) nennt den Port und seine Lesegrenzen, nicht die Abweisung vor der Initialisierung.
     *
     * @spec SPEC-480 Nr. 6 f) Vertragsfälle IKR-SC-01 und IKR-SC-02 am Ende von f)
     * @spec SPEC-480 Nr. 6 f) (1) liest allein die Kette des genannten Mandanten
     */
    @Test
    fun `Ausstellerleser besteht die Vertragsfälle über der Kette im Speicher, liest über Seiten und Archiv und weist vor der Initialisierung ab`() {
        val report = IssuerKeyRecordContract.run("memory-chain-issuer-key-record") {
            val db = AuditPruefBestand()
            IssuerKeyRecordSubject(AuditIssuerKeyRecord(db.unit, db.store) { true }, db)
        }
        report.assertPassed()
        assertEquals(setOf("IKR-SC-01", "IKR-SC-02"), report.cases.map { it.fixtureId }.toSet())

        val db = AuditPruefBestand()
        val notReady = AuditIssuerKeyRecord(db.unit, db.store) { false }
        val failure = assertThrows(BlfException::class.java) {
            notReady.isRecorded(TenantId("audit-missing"), ISSUER, BITS)
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, failure.code)

        val tenant = TenantId("audit-paged")
        val scope = TransactionScope.Tenant(tenant)
        (1L..100L).forEach { db.append(db.draft(scope, it), COMMITTED) }
        db.append(policy(db, scope, 102, PolicyChangeParameter.TRANSPORT_TLS_RSA_MIN_BITS), COMMITTED)
        val port = AuditIssuerKeyRecord(db.unit, db.store) { true }
        assertFalse(port.isRecorded(tenant, ISSUER, BITS))
        db.append(policy(db, scope, 103, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED, archived = true)
        assertTrue(port.isRecorded(tenant, ISSUER, BITS))
    }

    /**
     * `CONFLICT` startet eine neue Transaktion bis zur Grenze; jede andere Störung bricht sofort ab.
     *
     * @spec SPEC-445
     */
    @Test
    fun `Ausstellerleser wiederholt nach Konflikt mit neuer Transaktion bis zur Grenze`() {
        val db = AuditPruefBestand()
        val tenant = TenantId("audit-conflict")
        val scope = TransactionScope.Tenant(tenant)
        db.append(policy(db, scope, 1, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED)
        val oneConflict = ReadFaults(db.unit, TransactionFailed.Kind.CONFLICT, 1)
        val recovered = AuditIssuerKeyRecord(oneConflict, db.store, maxAttempts = 2) { true }
        assertTrue(recovered.isRecorded(tenant, ISSUER, BITS))
        assertEquals(2, oneConflict.attempts.size)
        assertNotSame(oneConflict.attempts[0], oneConflict.attempts[1])

        for ((kind, count) in listOf(
            TransactionFailed.Kind.CONFLICT to 2,
            TransactionFailed.Kind.UNAVAILABLE to 1,
            TransactionFailed.Kind.OUTCOME_UNKNOWN to 1,
        )) {
            val faults = ReadFaults(db.unit, kind, failures = 3)
            val port = AuditIssuerKeyRecord(faults, db.store, maxAttempts = 2) { true }
            val failure = assertThrows(BlfException::class.java) { port.isRecorded(tenant, ISSUER, BITS) }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
            assertEquals(count, faults.attempts.size)
        }
    }

    /**
     * Ein Treffer ist ein Ereignis `SECURITY_POLICY_RELAXED` mit `parameter`
     * `TOKEN_RSA_MIN_BITS`, `scope = "issuer:<issuer>"` und `newValue` gleich `minBits`. Ein Ereignis anderer `action`
     * (ohne `policyChange`, das allein `SECURITY_POLICY_RELAXED` trägt) und je eines, dem allein `scope` oder
     * `newValue` fehlt, ist kein Treffer; das mit allen Gliedern ist einer.
     *
     * @spec SPEC-480 Nr. 6 f) mit b)
     */
    @Test
    fun `ein Ereignis anderer action oder mit anderem scope oder newValue ist kein Treffer`() {
        val db = AuditPruefBestand()
        val tenant = TenantId("audit-members")
        val scope = TransactionScope.Tenant(tenant)
        val port = AuditIssuerKeyRecord(db.unit, db.store) { true }
        val matching = policy(db, scope, 1, PolicyChangeParameter.TOKEN_RSA_MIN_BITS)
        val change = checkNotNull(matching.policyChange)
        val partial = listOf(
            db.draft(scope, 5),
            matching.copy(auditId = UUID(0, 2), policyChange = change.copy(scope = "issuer:https://other.example")),
            matching.copy(
                auditId = UUID(0, 3), policyChange = change.copy(newValue = PolicyChangeValue.RsaMinBits(BITS + 1)),
            ),
        )
        for (draft in partial) {
            db.append(draft, COMMITTED)
            assertFalse(port.isRecorded(tenant, ISSUER, BITS), draft.toString())
        }
        db.append(matching.copy(auditId = UUID(0, 4)), COMMITTED)
        assertTrue(port.isRecorded(tenant, ISSUER, BITS))
    }

    /**
     * Lässt sich die Kette nicht lesen, endet der Aufruf mit `PERSISTENCE_UNAVAILABLE`
     * und liefert nie ein `Boolean`; hier fehlt der Cursor zwischen der ersten und der zweiten Seite.
     *
     * @spec SPEC-480 Nr. 6 f) (2) und (3)
     */
    @Test
    fun `ein zwischen zwei Seiten entfernter Cursor ist PERSISTENCE_UNAVAILABLE`() {
        val db = AuditPruefBestand()
        val tenant = TenantId("audit-cursor")
        val scope = TransactionScope.Tenant(tenant)
        (1L..100L).forEach { db.append(db.draft(scope, it), COMMITTED) }
        db.append(policy(db, scope, 101, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED)
        assertTrue(AuditIssuerKeyRecord(db.unit, db.store) { true }.isRecorded(tenant, ISSUER, BITS))
        val cursorGone = object : AuditChainStore by db.store {
            override fun records(
                tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
            ): List<AuditRecord> =
                if (after == null) db.store.records(tx, scope, null, limit) else throw AuditCursorNotFound()
        }
        val failure = assertThrows(BlfException::class.java) {
            AuditIssuerKeyRecord(db.unit, cursorGone) { true }.isRecorded(tenant, ISSUER, BITS)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
    }

    /**
     * `TRANSACTION_MAX_ATTEMPTS` ist mindestens 1; ein kleinerer Wert ist
     * `INSTALLATION_CONFIGURATION_INVALID`.
     *
     * @spec SPEC-445
     */
    @Test
    fun `eine Grenze von einem Versuch gilt, null Versuche sind INSTALLATION_CONFIGURATION_INVALID`() {
        val db = AuditPruefBestand()
        val tenant = TenantId("audit-attempts")
        db.append(policy(db, TransactionScope.Tenant(tenant), 1, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED)
        assertTrue(AuditIssuerKeyRecord(db.unit, db.store, maxAttempts = 1) { true }.isRecorded(tenant, ISSUER, BITS))
        val failure = assertThrows(BlfException::class.java) {
            AuditIssuerKeyRecord(db.unit, db.store, maxAttempts = 0) { true }
        }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
    }

    private fun policy(
        db: AuditPruefBestand, scope: TransactionScope, number: Long, parameter: PolicyChangeParameter,
    ): AuditEventDraft = db.draft(scope, number).copy(
        action = "SECURITY_POLICY_RELAXED",
        policyChange = PolicyChange(
            parameter, "issuer:$ISSUER", PolicyChangeValue.RsaMinBits(3_000), PolicyChangeValue.RsaMinBits(BITS),
            "test:decision",
        ),
    )

    /** Lässt die ersten [failures] Transaktionen nach ihrer Arbeit mit [kind] scheitern und merkt jede Transaktion. */
    private class ReadFaults(
        private val unit: UnitOfWork,
        private val kind: TransactionFailed.Kind,
        private var failures: Int,
    ) : UnitOfWork {
        val attempts = mutableListOf<Transaction>()

        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
            unit.execute(scope) { tx ->
                attempts += tx
                val result = work(tx)
                if (failures > 0) {
                    failures--
                    throw TransactionFailed(kind)
                }
                result
            }
    }

    private companion object {
        const val ISSUER = "https://idp.example"
        const val BITS = 2_048
        val COMMITTED = pruefZeit
    }
}
