package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.SQLException
import java.sql.Timestamp
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresAuditChainStoreTest {
    private val tenant = TenantId("werkstatt")
    private val scope = TransactionScope.Tenant(tenant)
    private val tx = ProbeTransaction(scope)
    private val probe = ReadAccessProbe(tenant)
    private val store = probe.store()
    private val head = AuditHead(UUID(0, 100), "kopf-hash")
    private val eventId = UUID(0, 101)
    private val checkpoint = AuditCheckpoint(
        tenant, 3L, eventId, "ereignis-hash", "anker", Instant.parse("2026-03-05T07:02:00.123456789Z"),
        "schluessel-a", AuditGap(1L, 2L, Instant.EPOCH, Instant.parse("1970-01-01T00:00:01Z")), "AQID",
    )

    /** @spec SPEC-441 Nr. 7 · Leerer oder vorhandener Kopf am gebundenen Leseauftrag */
    @Test
    fun `Kopflesen liefert leeren oder vorhandenen Kopf ohne Sperrauftrag`() {
        assertEquals(AuditHead(null, null), store.readHead(tx, scope))
        probe.head = head
        assertEquals(head, store.readHead(tx, scope))
        assertEquals(listOf("readHead", "readHead"), probe.operations)
        assertEquals(listOf(Binding(tx, scope, null), Binding(tx, scope, null)), probe.bindings)

        assertEquals(head, store.lockHead(tx, scope))
        assertEquals("lockHead", probe.operations.last())
    }

    /**
     * Ohne `INSTALLATION_ID` nennt das Kopflesen der Installation, ob ihre Kette besteht.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `Kopf der Installation ist ohne Kennung lesbar`() {
        val installation = ProbeTransaction(TransactionScope.Installation)
        for (expected in listOf(head, null)) {
            val unbound = PostgresAuditChainStore(null, unboundHead = { expected }, openAccess = { _, _, _ -> probe })
            assertEquals(expected ?: AuditHead(null, null), unbound.readHead(installation, TransactionScope.Installation))
        }
        assertTrue(probe.operations.isEmpty())
    }

    /** @spec SPEC-441 Nr. 7 a) · Cursor, Seitengröße und gelieferte Felder bleiben getrennt */
    @Test
    fun `Seite reicht Cursor und Limit durch und erhält den vollständigen Eintrag`() {
        val cursor = UUID(0, 88)
        probe.page = listOf(eventRow())

        assertEquals(listOf(record(tenant)), store.records(tx, scope, cursor, 2))
        assertEquals(listOf(Page(cursor, 2)), probe.pages)

        probe.page = listOf(Row(mapOf("cursor_sequence" to 4L)))
        assertTrue(store.records(tx, scope, eventId, 1).isEmpty())
        assertEquals(Page(eventId, 1), probe.pages.last())
    }

    /** @spec SPEC-441 Nr. 7 a) · unbekannter Cursor ist von einer leeren Seite unterscheidbar */
    @Test
    fun `Unbekannter Cursor meldet AuditCursorNotFound`() {
        val cursor = UUID(0, 99)
        probe.page = listOf(Row(emptyMap()))

        assertThrows<AuditCursorNotFound> { store.records(tx, scope, cursor, 2) }
        assertThrows<AuditCursorNotFound> { store.verificationRecords(tx, scope, cursor, 2) }
        assertEquals(listOf(Page(cursor, 2), Page(cursor, 2, verification = true)), probe.pages)
    }

    /** @spec SPEC-441 Nr. 7 · Installationsereignis behält den ausdrücklich gewählten Kontext */
    @Test
    fun `Installationsseite erhält Kennung und Nutzdaten aus der gebundenen Zeile`() {
        val installationId = "werkstatt-installation"
        val installationTx = ProbeTransaction(TransactionScope.Installation)
        val installation = ReadAccessProbe(null)
        val installationStore = installation.store(installationId)
        installation.page = listOf(eventRow(
            mapOf(
                "installation_id" to installationId,
                "payload" to """{"actor":{"issuer":"system","principalId":"worker"},"objectRef":{"kind":"ROLE","id":"profil","version":2}}""",
            ),
        ))

        val actual = installationStore.records(installationTx, TransactionScope.Installation, null, 2)

        assertEquals(listOf(record(null, installationId)), actual)
        assertEquals(listOf(Binding(installationTx, TransactionScope.Installation, installationId)), installation.bindings)
    }

    /** @spec SPEC-441 Nr. 7 · Prüfsicht unterscheidet vollständige und unlesbare Speicherzeilen */
    @Test
    fun `Beschädigte Ereignisstruktur liefert in der Prüfsicht allein ihre Kennung`() {
        probe.page = listOf(eventRow(), eventRow(mapOf("audit_id" to UUID(0, 102), "payload" to "[]")))

        assertEquals(
            listOf(AuditVerificationRecord.Readable(record(tenant)), AuditVerificationRecord.Damaged(UUID(0, 102))),
            store.verificationRecords(tx, scope, null, 2),
        )
        assertThrows<SQLException> { store.records(tx, scope, null, 2) }
    }

    /**
     * Ein Ereignis ohne gespeicherten Zeitpunkt ist in der Prüfsicht beschädigt und in der Lesesicht unlesbar.
     *
     * @spec SPEC-441 Nr. 7 · eine beschädigte Ereignisstruktur liefert in der Prüfsicht allein die `auditId`
     */
    @Test
    fun `Ereignis ohne Zeitpunkt ist in der Prüfsicht beschädigt`() {
        probe.page = listOf(eventRow(mapOf("audit_id" to UUID(0, 103), "occurred_at" to null)))

        assertEquals(
            listOf(AuditVerificationRecord.Damaged(UUID(0, 103))),
            store.verificationRecords(tx, scope, null, 1),
        )
        assertThrows<SQLException> { store.records(tx, scope, null, 1) }
    }

    /** @spec SPEC-441 Nr. 7 · Datenzugriffsfehler bleibt ein Speicherfehler */
    @Test
    fun `Fehler beim Datenzugriff liefert keinen beschädigten Eintrag`() {
        val error = SQLException("nicht lesbare Speichereinheit")
        val event = eventRow().also { it.unreadable = "action" to error }
        val checkpoint = checkpointRow(3L).also { it.unreadable = "head_hash" to error }
        probe.page = listOf(event)
        probe.checkpoints = listOf(checkpoint)

        assertSame(error, assertThrows<SQLException> { store.verificationRecords(tx, scope, null, 2) })
        assertSame(error, assertThrows<SQLException> { store.verificationCheckpoints(tx, scope) })
        assertEquals(listOf("audit_id", "action"), event.columns.takeLast(2))
        assertEquals("sequence", checkpoint.columns.first())
        assertEquals("head_hash", checkpoint.columns.last())
    }

    /** @spec SPEC-441 Nr. 7 b) · Prüfpunkte, Sequenz und gespeicherter Gap werden abgebildet */
    @Test
    fun `Prüfpunkte behalten Folge und Signaturdaten und unterscheiden beschädigte Struktur`() {
        probe.checkpoints = listOf(checkpointRow(2L), checkpointRow(3L), checkpointRow(10L))
        assertEquals(listOf(checkpoint.copy(sequence = 2L), checkpoint, checkpoint.copy(sequence = 10L)),
            store.checkpoints(tx, scope))

        probe.checkpoints = listOf(checkpointRow(3L), checkpointRow(10L, gap = "[]"))
        assertEquals(
            listOf(AuditVerificationCheckpoint.Readable(checkpoint), AuditVerificationCheckpoint.Damaged(10L)),
            store.verificationCheckpoints(tx, scope),
        )
        assertThrows<SQLException> { store.checkpoints(tx, scope) }
    }

    /** Die Schreibprojektion erhält die vorgegebenen Sequenz- und Zeitgrenzen. */
    @Test
    fun `Die Audit-Gap-Schreibprojektion erhält Long-Grenzen und Nanosekunden`() {
        val gap = AuditGap(
            fromSequence = 9_007_199_254_740_991L,
            toSequence = 9_007_199_254_740_993L,
            from = Instant.parse("2026-03-05T07:02:00.123456789Z"),
            to = Instant.parse("2026-03-05T07:02:00.123456790Z"),
        )

        val json = encodeAuditGap(gap)

        assertEquals(mapOf(
            "from" to "2026-03-05T07:02:00.123456789Z",
            "fromSequence" to 9_007_199_254_740_991L,
            "to" to "2026-03-05T07:02:00.123456790Z",
            "toSequence" to 9_007_199_254_740_993L,
        ), JsonReader.read(json))
    }

    /** @spec SPEC-441 Nr. 7 b) und c) · Prüfpunktauftrag folgt Mandant und Kopfbindung */
    @Test
    fun `Prüfpunktänderung fordert den passenden Kopf vor dem Schreibauftrag an`() {
        val foreign = checkpoint.copy(tenantId = TenantId("labor"))
        assertThrows<ScopeViolation> { store.saveCheckpoint(tx, scope, foreign) }
        assertTrue(probe.operations.isEmpty())

        store.saveCheckpoint(tx, scope, checkpoint)
        store.removeCheckpoints(tx, scope)

        assertEquals(listOf("lockHead", "saveCheckpoint", "lockHead", "removeCheckpoints"), probe.operations)
        assertEquals(listOf(checkpoint), probe.saved)
    }

    /**
     * Ein Geltungsraum außerhalb der Transaktion wird vor dem Zugriff auf die Audit-Tabellen abgewiesen.
     *
     * @spec SPEC-441 Nr. 2 g) · der Mandant muss im Geltungsraum der Transaktion liegen
     */
    @Test
    fun `fremder Geltungsraum wird vor dem Zugriff auf die Kette abgewiesen`() {
        val foreign = TransactionScope.Tenant(TenantId("fremd"))

        assertThrows<ScopeViolation> { PostgresAuditChainStore().lockHead(tx, foreign) }
        assertThrows<ScopeViolation> { PostgresAuditChainStore().readHead(tx, TransactionScope.Installation) }
    }

    /** @spec SPEC-441 Nr. 7 d) und e) · Präfixauftrag erhält die aufgelöste Folge der gesperrten Kette */
    @Test
    fun `Präfixauflösung lässt eine leere oder unbekannte Kette ohne Auftrag`() {
        assertThrows<IllegalArgumentException> { store.archive(tx, scope, eventId) }
        assertEquals(listOf("lockExistingHead"), probe.operations)

        probe.head = head
        assertThrows<IllegalArgumentException> { store.remove(tx, scope, eventId) }
        assertEquals(listOf(eventId), probe.lookups)
        assertTrue(probe.archives.isEmpty())
        assertTrue(probe.removals.isEmpty())

        probe.prefix = 3L
        store.archive(tx, scope, eventId)
        store.remove(tx, scope, eventId)
        assertEquals(listOf(3L), probe.archives)
        assertEquals(listOf(3L), probe.removals)
        assertEquals(
            listOf("lockExistingHead", "sequenceFor", "archiveThrough", "lockExistingHead", "sequenceFor", "removeThrough"),
            probe.operations.takeLast(6),
        )
    }

    private fun record(owner: TenantId?, installationId: String? = null) = AuditRecord(
        AuditEvent(
            AuditEventDraft(
                owner, eventId, Actor("system", "worker"), "ROLE_CHANGE", ObjectRef("ROLE", null, "profil", 2L),
                Instant.parse("2026-03-05T07:00:00.123456789Z"), "corr", "EXECUTED", installationId = installationId,
            ),
            "vorher-hash", "ereignis-hash",
        ),
        Instant.parse("2026-03-05T07:01:00.985654321Z"),
    )

    private fun eventRow(overrides: Map<String, Any?> = emptyMap()) = Row(
        mapOf(
            "cursor_sequence" to 4L, "audit_id" to eventId, "action" to "ROLE_CHANGE",
            "occurred_at" to "2026-03-05T07:00:00.123Z", "occurred_at_submillis" to 456789L,
            "appended_at" to Timestamp.from(Instant.parse("2026-03-05T07:01:00.985654Z")),
            "appended_at_submicro" to 321L, "correlation_id" to "corr", "outcome" to "EXECUTED",
            "payload" to "{}", "actor_issuer" to "system", "actor_principal_id" to "worker",
            "object_kind" to "ROLE", "object_id" to "profil", "object_version" to 2L,
            "previous_hash" to "vorher-hash", "event_hash" to "ereignis-hash",
        ) + overrides,
    )

    private fun checkpointRow(
        sequence: Long,
        gap: String = """{"fromSequence":1,"toSequence":2,"from":"1970-01-01T00:00:00Z","to":"1970-01-01T00:00:01Z"}""",
    ) = Row(
        mapOf(
            "sequence" to sequence, "head_audit_id" to eventId, "head_hash" to "ereignis-hash", "anchor_hash" to "anker",
            "signed_at" to OffsetDateTime.parse("2026-03-05T07:02:00.123456Z"), "signed_at_submicro" to 789L,
            "key_id" to "schluessel-a", "gap" to gap, "signature" to "AQID",
        ),
    )

    private data class Binding(val tx: Transaction, val scope: TransactionScope, val installationId: String?)
    private data class Page(val after: UUID?, val limit: Int, val verification: Boolean = false)

    private class Row(private val fields: Map<String, Any?>) : AuditRow {
        val columns = mutableListOf<String>()
        var unreadable: Pair<String, SQLException>? = null

        override fun raw(column: String): Any? = field(column)
        override fun text(column: String): String? = field(column) as String?
        override fun integer(column: String): Long = field(column) as Long? ?: 0L
        override fun flag(column: String): Boolean = field(column) as Boolean? ?: false
        override fun <T : Any> value(column: String, type: Class<T>): T? = type.cast(field(column))

        private fun field(column: String): Any? {
            columns += column
            unreadable?.let { (name, failure) -> if (column == name) throw failure }
            return fields[column]
        }
    }

    private class ReadAccessProbe(override val tenantId: TenantId?) : AuditStoreAccess {
        override fun chainTenantIds(): List<String> = emptyList()

        val operations = mutableListOf<String>()
        val bindings = mutableListOf<Binding>()
        val pages = mutableListOf<Page>()
        val saved = mutableListOf<AuditCheckpoint>()
        val lookups = mutableListOf<UUID>()
        val removals = mutableListOf<Long>()
        val archives = mutableListOf<Long>()
        var page: List<AuditRow> = emptyList()
        var checkpoints: List<AuditRow> = emptyList()
        var head: AuditHead? = null
        var prefix: Long? = null

        fun store(installationId: String? = null) = PostgresAuditChainStore(installationId) { tx, scope, id ->
            bindings += Binding(tx, scope, id)
            this
        }

        override fun readHead(): AuditHead? {
            operations += "readHead"
            return head
        }

        override fun lockHead(): AuditHead {
            operations += "lockHead"
            return head ?: AuditHead(null, null)
        }

        override fun lockExistingHead(): Boolean {
            operations += "lockExistingHead"
            return head != null
        }

        override fun eventRows(after: UUID?, limit: Int, verification: Boolean, read: (AuditRow) -> Unit) {
            pages += Page(after, limit, verification)
            page.forEach(read)
        }

        override fun checkpointRows(read: (AuditRow) -> Unit) {
            checkpoints.forEach(read)
        }

        override fun saveCheckpoint(checkpoint: AuditCheckpoint) {
            operations += "saveCheckpoint"
            saved += checkpoint
        }

        override fun removeCheckpoints() {
            operations += "removeCheckpoints"
        }

        override fun sequenceFor(auditId: UUID): Long? {
            operations += "sequenceFor"
            lookups += auditId
            return prefix
        }

        override fun archiveThrough(sequence: Long) {
            operations += "archiveThrough"
            archives += sequence
        }

        override fun removeThrough(sequence: Long) {
            operations += "removeThrough"
            removals += sequence
        }
    }
}
