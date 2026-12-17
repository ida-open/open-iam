package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class PostgresOutboxReadTest {
    private val tenant = TenantId("outbox")
    private val transaction = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val access = ReadProbe()
    private var bindings = 0
    private val reader = OutboxReader { bound, boundTenant ->
        assertSame(transaction, bound)
        assertEquals(tenant, boundTenant)
        bindings++
        access
    }

    /** @spec SPEC-441 Nr. 5 · Die Seite zählt verwendbare Zeilen und gibt auch bearbeitete Zeilen zurück. */
    @Test
    fun `Fortsetzung überspringt fehlende Urheber und hält nach zwei verwendbaren Zeilen an`() {
        val after = OutboxPosition(OCCURRED.minusNanos(1), UUID(0, 7))
        val skipped = row(8).copy(causes = MISSING_CAUSES, payloadAvailable = false)
        val handled = row(9).copy(handledAt = STORED_HANDLED)
        val open = row(10)
        access.pendingRows = listOf(skipped, handled, open, row(11))

        val entries = reader.unsent(transaction, tenant, after, 2)

        assertEquals(listOf(Page(PageKind.UNSENT_AFTER, tenant, after, 2)), access.pages)
        assertEquals(listOf(handled.eventId, open.eventId), entries.map { it.eventId })
        val first = entries.first()
        assertEquals(handled.aggregateId, first.aggregateId)
        assertEquals(OCCURRED, first.occurredAt)
        assertEquals(Instant.parse("2030-01-02T03:04:06.123456001Z"), first.handledAt)
        assertNull(entries.last().handledAt)
        assertEquals("ObjectChanged.v2", first.type)
        assertEquals("identity", first.key)
        assertEquals(mapOf("messageId" to "evt=9"), first.headers)
        assertEquals(TRACE, first.traceContext)
        assertArrayEquals(byteArrayOf(-1, -128, 1), first.body)
        assertEquals(handled.digest, first.messageDigest)
        assertEquals(CAUSES, first.causes)
        assertEquals(3, access.pendingCursor.nextCalls)
        assertEquals(listOf(skipped.eventId, handled.eventId, open.eventId), access.pendingCursor.causeReads)
        assertEquals(listOf(handled.eventId, open.eventId), access.pendingCursor.entryReads)
    }

    /** @spec SPEC-441 Nr. 5 · Die erste unversandte Seite nimmt auch bereits bearbeitete Zeilen auf. */
    @Test
    fun `Erste unversandte Seite verwendet den Zugriff ohne Fortsetzungsanker`() {
        val handled = row(9).copy(handledAt = STORED_HANDLED)
        access.pendingRows = listOf(handled, row(10))

        val entry = reader.unsent(transaction, tenant, null, 1).single()

        assertEquals(listOf(Page(PageKind.UNSENT_FROM_START, tenant, null, 1)), access.pages)
        assertEquals(handled.eventId, entry.eventId)
        assertEquals(Instant.parse("2030-01-02T03:04:06.123456001Z"), entry.handledAt)
        assertEquals(1, access.pendingCursor.nextCalls)
    }

    /** @spec SPEC-441 Nr. 5 · Die Bearbeitungsseite behält die gespeicherten Werte aus Bestandsformen. */
    @Test
    fun `Bearbeitungsseite vom Anfang liest JSONB und beide Headerformen bei bytea`() {
        val historical = row(1).copy(
            causes = OutboxCauseValue(OLD_CAUSES, isTextColumn = false),
            headers = OutboxHeaderValue("content-type=application/json\n\nmessageId=alte=Kennung", true),
            body = OutboxBodyValue.Bytes(byteArrayOf(21, -1)),
            traceContext = null,
        )
        val migrated = row(2).copy(
            causes = OutboxCauseValue(OLD_CAUSES, isTextColumn = true),
            headers = OutboxHeaderValue("\n{\"messageId\":\"evt=2\"}", true),
            body = OutboxBodyValue.Bytes(byteArrayOf(1, -1)),
        )
        access.pendingRows = listOf(historical, migrated)

        val entries = reader.unhandled(transaction, tenant, 3)

        assertEquals(listOf(Page(PageKind.UNHANDLED, tenant, null, 3)), access.pages)
        assertEquals(listOf(historical.eventId, migrated.eventId), entries.map { it.eventId })
        assertEquals(listOf(CAUSES, CAUSES), entries.map { it.causes })
        assertEquals(mapOf("content-type" to "application/json", "messageId" to "alte=Kennung"), entries[0].headers)
        assertEquals(mapOf("messageId" to "evt=2"), entries[1].headers)
        assertArrayEquals(byteArrayOf(21, -1), entries[0].body)
        assertArrayEquals(byteArrayOf(1, -1), entries[1].body)
        assertNull(entries[0].traceContext)
        assertEquals(3, access.pendingCursor.nextCalls)
    }

    @Test
    fun `Limitprüfung folgt der Bindung und öffnet bei leerer oder negativer Grenze keinen Cursor`() {
        assertEquals(emptyList<Any>(), reader.unsent(transaction, tenant, null, 0))
        assertEquals(emptyList<Any>(), reader.unhandled(transaction, tenant, 0))
        assertThrows<IllegalArgumentException> { reader.unsent(transaction, tenant, null, -1) }
        assertThrows<IllegalArgumentException> { reader.unhandled(transaction, tenant, -1) }
        assertEquals(4, bindings)
        assertEquals(emptyList<Page>(), access.pages)

        val jdbcStore = PostgresOutboxStore()
        assertThrows<IllegalStateException> { jdbcStore.unsent(transaction, tenant, null, 0) }
        assertThrows<IllegalStateException> { jdbcStore.unhandled(transaction, tenant, -1) }
    }

    /** @spec SPEC-441 Nr. 5 · Die Spur bleibt ohne Nutzinhalt lesbar und darf fehlende Ursprünge tragen. */
    @Test
    fun `Einzelspur ohne Nutzinhalt hält Zeiten Digest und vorhandene Ursprünge`() {
        val sent = row(4).copy(sentAt = STORED_SENT, payloadAvailable = false)
        val open = row(5).copy(causes = MISSING_CAUSES, digest = null, payloadAvailable = false)
        val absent = UUID(0, 6)
        access.traceRows = listOf(sent, open).associateBy { it.eventId }

        assertEquals(
            OutboxTrace(sent.eventId, OCCURRED, CAUSES, Instant.parse("2030-01-02T03:04:07.123456500Z"), sent.digest),
            reader.trace(transaction, tenant, sent.eventId),
        )
        assertEquals(
            OutboxTrace(open.eventId, OCCURRED, null, null, null),
            reader.trace(transaction, tenant, open.eventId),
        )
        assertNull(reader.trace(transaction, tenant, absent))
        assertEquals(listOf(sent.eventId, open.eventId, absent).map { tenant to it }, access.traces)
        assertEquals(listOf(1, 1, 1), access.traceCursors.map { it.nextCalls })
        assertEquals(listOf(sent.eventId, open.eventId), access.traceCursors.flatMap { it.causeReads })
    }

    /**
     * Der Speicher liest Seiten und Spur über den gebundenen Leser, mit Transaktion, Mandant, Anker und Limit des
     * Aufrufs; der Schreiber bleibt unberührt.
     *
     * @spec SPEC-441 Nr. 5 · Seiten und Spur der Outbox im Mandanten des Aufrufs
     */
    @Test
    fun `der Speicher liest Seiten und Spur über den gebundenen Leser`() {
        val store = PostgresOutboxStore(reader, OutboxWriter { _, _ -> error("ohne Schreiben") })
        val after = OutboxPosition(OCCURRED, UUID(0, 7))
        val pending = row(8)
        val traced = row(4)
        access.pendingRows = listOf(pending)
        access.traceRows = mapOf(traced.eventId to traced)

        assertEquals(listOf(pending.eventId), store.unsent(transaction, tenant, after, 1).map { it.eventId })
        assertEquals(listOf(pending.eventId), store.unhandled(transaction, tenant, 2).map { it.eventId })
        assertEquals(traced.eventId, store.trace(transaction, tenant, traced.eventId)?.eventId)

        assertEquals(
            listOf(Page(PageKind.UNSENT_AFTER, tenant, after, 1), Page(PageKind.UNHANDLED, tenant, null, 2)),
            access.pages,
        )
        assertEquals(listOf(tenant to traced.eventId), access.traces)
        assertEquals(3, bindings)
    }

    /**
     * Ein Ursprungsfeld, das kein JSON ist, liest sich in beiden Spaltenformen als fehlender Ursprung.
     *
     * @spec SPEC-441 Nr. 5 · eine Zeile ohne gültiges `CauseSet` hat keine `causes`
     */
    @Test
    fun `Ursprung ohne gültiges JSON gilt als fehlend`() {
        for (textColumn in listOf(true, false)) {
            assertNull(OutboxCauseValue("{kein json", isTextColumn = textColumn).toCauseSet())
        }
    }

    private fun row(id: Long) = Row(
        eventId = UUID(0, id), aggregateId = UUID(1, id),
        causes = OutboxCauseValue(CauseSetCodec.write(CAUSES), isTextColumn = true),
        headers = OutboxHeaderValue("{\"messageId\":\"evt=$id\"}", false),
        body = OutboxBodyValue.Base64Url("_4AB"), digest = "digest-$id",
    )

    private data class Row(
        val eventId: UUID,
        val aggregateId: UUID,
        val causes: OutboxCauseValue,
        val headers: OutboxHeaderValue,
        val body: OutboxBodyValue,
        val digest: String?,
        val type: String = "ObjectChanged.v2",
        val key: String = "identity",
        val traceContext: String? = TRACE_JSON,
        val handledAt: PostgresTimestamp? = null,
        val sentAt: PostgresTimestamp? = null,
        val payloadAvailable: Boolean = true,
    )

    private enum class PageKind { UNSENT_FROM_START, UNSENT_AFTER, UNHANDLED }

    private data class Page(
        val kind: PageKind,
        val tenant: TenantId,
        val after: OutboxPosition?,
        val limit: Int,
    )

    private class ReadProbe : OutboxReadAccess {
        var pendingRows = emptyList<Row>()
        var traceRows = emptyMap<UUID, Row>()
        val pages = mutableListOf<Page>()
        val traces = mutableListOf<Pair<TenantId, UUID>>()
        lateinit var pendingCursor: Cursor
        val traceCursors = mutableListOf<Cursor>()

        override fun <T> unsentFromStart(tenantId: TenantId, limit: Int, consume: (OutboxPendingCursor) -> T): T =
            pending(Page(PageKind.UNSENT_FROM_START, tenantId, null, limit), consume)

        override fun <T> unsentAfter(
            tenantId: TenantId,
            after: OutboxPosition,
            limit: Int,
            consume: (OutboxPendingCursor) -> T,
        ): T = pending(Page(PageKind.UNSENT_AFTER, tenantId, after, limit), consume)

        override fun <T> unhandled(tenantId: TenantId, limit: Int, consume: (OutboxPendingCursor) -> T): T =
            pending(Page(PageKind.UNHANDLED, tenantId, null, limit), consume)

        private fun <T> pending(page: Page, consume: (OutboxPendingCursor) -> T): T {
            pages += page
            pendingCursor = Cursor(pendingRows)
            return consume(pendingCursor)
        }

        override fun <T> trace(tenantId: TenantId, eventId: UUID, consume: (OutboxTraceCursor) -> T): T {
            traces += tenantId to eventId
            val cursor = Cursor(listOfNotNull(traceRows[eventId]))
            traceCursors += cursor
            return consume(cursor)
        }
    }

    private class Cursor(private val rows: List<Row>) : OutboxPendingCursor, OutboxTraceCursor {
        var nextCalls = 0
        val causeReads = mutableListOf<UUID>()
        val entryReads = mutableListOf<UUID>()

        private val current get() = rows[nextCalls - 1]
        private val payload get() = current.also {
            check(it.payloadAvailable)
            check(causeReads.lastOrNull() == it.eventId)
        }

        override fun next() = ++nextCalls <= rows.size

        override val occurredAt get() = STORED_OCCURRENCE
        override val causes get() = current.causes.also { causeReads += current.eventId }
        override val eventId get() = payload.eventId.also { entryReads += it }
        override val aggregateId get() = payload.aggregateId
        override val type get() = payload.type
        override val key get() = payload.key
        override val headers get() = payload.headers
        override val traceContext get() = payload.traceContext
        override val body get() = payload.body
        override val messageDigest get() = checkNotNull(payload.digest)
        override val optionalMessageDigest get() = current.digest
        override val handledAt get() = payload.handledAt
        override val sentAt get() = current.sentAt
    }

    private companion object {
        val OCCURRED: Instant = Instant.parse("2030-01-02T03:04:05.123456999Z")
        val STORED_OCCURRENCE = PostgresTimestamp(OffsetDateTime.parse("2030-01-02T03:04:05.123456Z"), 999L)
        val STORED_HANDLED = PostgresTimestamp(OffsetDateTime.parse("2030-01-02T03:04:06.123456Z"), 1L)
        val STORED_SENT = PostgresTimestamp(OffsetDateTime.parse("2030-01-02T03:04:07.123456Z"), 500L)
        val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "p\nq")))
        val MISSING_CAUSES = OutboxCauseValue("{}", isTextColumn = true)
        const val OLD_CAUSES = """{"actors": [{"issuer": "https://idp", "principalId": "p\nq"}],""" +
            """ "origins": ["COMMAND"]}"""
        val TRACE = TraceContext("00-0123456789abcdef0123456789abcdef-0123456789abcdef-01", "tenant=local")
        val TRACE_JSON = """{"traceparent":"${TRACE.traceparent}","tracestate":"${TRACE.tracestate}"}"""
    }
}
