package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/** Serialisierung der Ereignisse in der Outbox und Aufruf des gebundenen `ProcessStarter`. */
class OutboxEventWriterTest {
    private val tenant = TenantId("a")
    private val tx = object : Transaction {
        override val scope: TransactionScope = TransactionScope.Tenant(tenant)
    }
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "p")))
    private val calls = mutableListOf<String>()
    private val appended = mutableListOf<OutboxEntry>()
    private val started = mutableListOf<Pair<Transaction, OutboxEntry>>()

    private val outbox = object : OutboxStore by UnusedOutbox {
        override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
            calls += "append"
            appended += entry
        }
    }
    private val startedTenants = mutableListOf<TenantId>()
    private val starter = ProcessStarter { tx, tenantId, entry ->
        calls += "start"
        startedTenants += tenantId
        started += tx to entry
    }

    private fun draft(version: Long = 3, occurredAt: Instant = Instant.parse("2026-12-03T10:00:00.123456Z")) = EventDraft(
        eventId = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        type = "RoleAssignmentChanged.v1",
        aggregateId = UUID.fromString("00000000-0000-0000-0000-0000000000c1"),
        aggregateVersion = version,
        occurredAt = occurredAt,
        correlationId = "corr",
        key = "00000000-0000-0000-0000-0000000000a1",
        payload = mapOf(
            "assignmentId" to "00000000-0000-0000-0000-0000000000c1",
            "identityId" to "00000000-0000-0000-0000-0000000000a1",
            "state" to "ACTIVE",
            "validFrom" to "2026-12-03T10:00:00.123Z",
        ),
        causes = causes,
    )

    /**
     * Der Ereignisrumpf enthält den Zeitstempel mit Millisekunden. Die Outbox-Zeile behält den ungekürzten Zeitpunkt.
     *
     * @spec SPEC-465 Nr. 1 und 2 JSON-Hülle und Nachrichtenfelder der Zeile
     * @spec SPEC-268 Millisekundenform von occurredAt im Ereignisrumpf
     */
    @Test
    fun `die Zeile traegt den DomainEvent in Huellform, occurredAt auf Millisekunden nach SPEC-268`() {
        OutboxEventWriter(outbox).append(tx, tenant, draft())

        val entry = appended.single()
        val expected = """{"aggregateId":"00000000-0000-0000-0000-0000000000c1","aggregateVersion":3,""" +
            """"correlationId":"corr","eventId":"00000000-0000-0000-0000-000000000001",""" +
            """"occurredAt":"2026-12-03T10:00:00.123Z","payload":{"assignmentId":"00000000-0000-0000-0000-0000000000c1",""" +
            """"identityId":"00000000-0000-0000-0000-0000000000a1","state":"ACTIVE","validFrom":"2026-12-03T10:00:00.123Z"},""" +
            """"tenantId":"a","type":"RoleAssignmentChanged.v1"}"""
        assertEquals(expected, String(entry.body, Charsets.UTF_8))
        assertEquals("cd31039de49340fcdc235ce934a4bf6bb4f16a2f7cb2cd6a26c43512153e9103", entry.messageDigest)
        assertEquals(
            listOf("RoleAssignmentChanged.v1", "00000000-0000-0000-0000-0000000000a1", causes),
            listOf(entry.type, entry.key, entry.causes),
        )
        assertEquals(mapOf("tenantId" to "a", "messageId" to draft().eventId.toString()), entry.headers)
        assertEquals(Instant.parse("2026-12-03T10:00:00.123456Z"), entry.occurredAt, "die Zeile führt den Zeitpunkt unverkürzt")
    }

    /**
     * Der Schreiber hängt die Zeile an und reicht sie danach an `ProcessStarter`. Der Starter erhält die
     * Transaktion des Aufrufers und dieselbe Zeileninstanz.
     *
     * @spec SPEC-440 Nr. 6 h) Append vor Start, Zeilenidentität und Aufrufertransaktion am Starter
     */
    @Test
    fun `mit Prozesskern ruft der Schreiber nach dem Anhaengen in derselben Transaktion ProcessStarter mit derselben Zeile`() {
        OutboxEventWriter(outbox, starter).append(tx, tenant, draft())

        assertEquals(listOf("append", "start"), calls)
        assertSame(tx, started.single().first)
        assertSame(appended.single(), started.single().second)
    }

    /**
     * Der Schreiber nennt dem `ProcessStarter` den Mandanten, den der Aufrufer dem Schreiber nennt.
     *
     * @spec SPEC-300 Nr. 2 b)
     */
    @Test
    fun `der Schreiber nennt dem ProcessStarter den Mandanten des Aufrufs`() {
        OutboxEventWriter(outbox, starter).append(tx, tenant, draft())

        assertEquals(listOf(tenant), startedTenants)
    }

    /**
     * Bei ungebundenem Prozesskern bleibt es beim Anhängen.
     *
     * @spec SPEC-440 Nr. 6 h) Append ohne gebundenen Prozesskern
     */
    @Test
    fun `ohne Prozesskern haengt der Schreiber allein an`() {
        OutboxEventWriter(outbox).append(tx, tenant, draft())

        assertEquals(listOf("append"), calls)
        assertTrue(started.isEmpty())
    }

    /**
     * Der Aufruf mit Version 1 gelingt. Version 0 ergibt `IllegalArgumentException`. Die Aufrufserie hinterlässt
     * eine angehängte Zeile.
     *
     * @spec SPEC-465 Nr. 1 Zulässige aggregateVersion 1 und zurückgewiesene Version 0
     */
    @Test
    fun `aggregateVersion ist eine Ganzzahl ab 1, die Null weist der Schreiber ab`() {
        OutboxEventWriter(outbox).append(tx, tenant, draft(version = 1))

        assertThrows<IllegalArgumentException> { OutboxEventWriter(outbox).append(tx, tenant, draft(version = 0)) }
        assertEquals(1, appended.size, "die Null hinterlässt keine Zeile")
    }

    /**
     * Im Aufbau mit werfendem Starter endet der Aufruf mit `IllegalStateException` und einer leeren Outbox.
     * Das Orakel liest die Ausnahmeart und den Outbox-Endbestand.
     */
    @Test
    fun `ein Fehler von ProcessStarter verlaesst den Schreiber, die Zeile geht mit der Transaktion zurueck`() {
        val state = InMemoryState()
        val failing = ProcessStarter { _, _, _ -> throw IllegalStateException("Instanz nicht angelegt") }
        val writer = OutboxEventWriter(InMemoryOutbox(state), failing)

        assertThrows<IllegalStateException> {
            InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { writer.append(it, tenant, draft()) }
        }
        assertTrue(state.outbox.isEmpty(), "die angehängte Zeile steht nicht ohne Instanz in der Outbox")
    }

    /**
     * Im Aufbau mit werfendem Append endet der Aufruf mit `IllegalStateException`. Der Starter-Aufrufbestand
     * bleibt leer.
     *
     * @spec SPEC-440 Nr. 6 h) Leerer Starter-Aufrufbestand beim Append-Fehler
     */
    @Test
    fun `scheitert das Anhaengen, laeuft ProcessStarter nicht`() {
        val failing = object : OutboxStore by UnusedOutbox {
            override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry): Unit =
                throw IllegalStateException("kein Platz")
        }

        assertThrows<IllegalStateException> { OutboxEventWriter(failing, starter).append(tx, tenant, draft()) }
        assertTrue(started.isEmpty(), "ohne Zeile keine Instanz")
    }
}
