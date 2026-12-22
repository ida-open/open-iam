package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class PostgresOutboxWriteTest {
    private val tenant = TenantId("werkstatt")
    private val transaction = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val firstId = UUID(0, 10)
    private val secondId = UUID(0, 11)
    private val handledAt = Instant.parse("2030-01-02T03:04:05.123456789Z")
    private val sentAt = handledAt.plusNanos(7)
    private val sentUntil = sentAt.plusNanos(12)
    private val access = WriteProbe()
    private var bindings = 0
    private val writer = OutboxWriter { bound, boundTenant ->
        assertSame(transaction, bound)
        assertEquals(tenant, boundTenant)
        bindings++
        access
    }

    /** @spec SPEC-441 Nr. 5 Die Markierungen geben die Wirkung auf genau eine Zeile an. */
    @Test
    fun `Beide Markierungen binden volle Zeit und Ereigniskennung und melden ihre Wirkung`() {
        access.handledRows = 1
        access.sentRows = 0
        assertEquals(true, writer.markHandled(transaction, tenant, firstId, handledAt))
        assertEquals(false, writer.markSent(transaction, tenant, secondId, sentAt))

        access.handledRows = 0
        access.sentRows = 1
        assertEquals(false, writer.markHandled(transaction, tenant, firstId, handledAt))
        assertEquals(true, writer.markSent(transaction, tenant, secondId, sentAt))

        assertEquals(List(2) { firstId to handledAt }, access.handled)
        assertEquals(List(2) { secondId to sentAt }, access.sent)
        assertEquals(4, bindings)
    }

    /**
     * @spec SPEC-441 Nr. 5 a) Die Versandlöschung gibt Stichtag und Limit weiter und meldet die Anzahl.
     * @spec SPEC-441 Nr. 4 d) Die Mandantenlöschung gibt das Limit weiter und meldet die Anzahl.
     */
    @Test
    fun `Löschen bindet die gewählte Grenze und gibt die tatsächliche Löschzahl zurück`() {
        access.purgedRows = 2
        access.erasedRows = 1
        assertEquals(2, writer.purgeSent(transaction, tenant, sentUntil, 3))
        assertEquals(1, writer.eraseTenant(transaction, tenant, 2))

        access.purgedRows = 0
        access.erasedRows = 0
        assertEquals(0, writer.purgeSent(transaction, tenant, sentUntil, 3))
        assertEquals(0, writer.eraseTenant(transaction, tenant, 2))

        assertEquals(List(2) { sentUntil to 3 }, access.purges)
        assertEquals(listOf(2, 2), access.erasures)
        assertEquals(4, bindings)
    }

    /** @spec SPEC-441 Nr. 4 d) · ein `limit` unter 1 ist ein Programmfehler vor jedem Zugriff */
    @Test
    fun `Nichtpositives Löschlimit bindet die Transaktion und erreicht keine Anweisung`() {
        for (limit in listOf(0, -1)) {
            val purge = assertThrows<IllegalArgumentException> {
                writer.purgeSent(transaction, tenant, sentUntil, limit)
            }
            val erase = assertThrows<IllegalArgumentException> { writer.eraseTenant(transaction, tenant, limit) }
            for (failure in listOf(purge, erase)) {
                assertEquals(IllegalArgumentException::class.java, failure.javaClass)
                assertEquals("limit muss positiv sein", failure.message)
            }
        }
        assertEquals(4, bindings)
        assertTrue(access.purges.isEmpty())
        assertTrue(access.erasures.isEmpty())

        val jdbcStore = PostgresOutboxStore()
        val purge = assertThrows<IllegalStateException> { jdbcStore.purgeSent(transaction, tenant, sentUntil, 0) }
        val erase = assertThrows<IllegalStateException> { jdbcStore.eraseTenant(transaction, tenant, -1) }
        for (failure in listOf(purge, erase)) {
            assertEquals("Transaktion stammt nicht aus PostgresUnitOfWork", failure.message)
        }
    }

    /**
     * Der Speicher gibt Markierungen und Löschungen mit Transaktion, Mandant und Argumenten an den gebundenen
     * Schreiber und meldet dessen Ergebnis; der Leser bleibt unberührt.
     *
     * @spec SPEC-441 Nr. 5 · Markierungen und Löschgrenzen der Outbox im Mandanten des Aufrufs
     */
    @Test
    fun `der Speicher gibt Markierungen und Löschungen an den gebundenen Schreiber`() {
        val store = PostgresOutboxStore(OutboxReader { _, _ -> error("ohne Lesen") }, writer)
        access.handledRows = 1
        access.sentRows = 0
        access.purgedRows = 2
        access.erasedRows = 1

        assertEquals(true, store.markHandled(transaction, tenant, firstId, handledAt))
        assertEquals(false, store.markSent(transaction, tenant, secondId, sentAt))
        assertEquals(2, store.purgeSent(transaction, tenant, sentUntil, 3))
        assertEquals(1, store.eraseTenant(transaction, tenant, 2))

        assertEquals(listOf(firstId to handledAt), access.handled)
        assertEquals(listOf(secondId to sentAt), access.sent)
        assertEquals(listOf(sentUntil to 3), access.purges)
        assertEquals(listOf(2), access.erasures)
        assertEquals(4, bindings)
    }
    private class WriteProbe : OutboxWriteAccess {
        var handledRows = 0
        var sentRows = 0
        var purgedRows = 0
        var erasedRows = 0
        val handled = mutableListOf<Pair<UUID, Instant>>()
        val sent = mutableListOf<Pair<UUID, Instant>>()
        val purges = mutableListOf<Pair<Instant, Int>>()
        val erasures = mutableListOf<Int>()

        override fun markHandled(eventId: UUID, handledAt: Instant): Int {
            handled += eventId to handledAt
            return handledRows
        }

        override fun markSent(eventId: UUID, sentAt: Instant): Int {
            sent += eventId to sentAt
            return sentRows
        }

        override fun purgeSent(sentUntil: Instant, limit: Int): Int {
            purges += sentUntil to limit
            return purgedRows
        }

        override fun eraseTenant(limit: Int): Int {
            erasures += limit
            return erasedRows
        }
    }
}
