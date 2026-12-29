package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.VerifiedBrokerEvent
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.memory.MemoryBroker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Brokerweg der Rolle `process` mit dem Prozesskern als Handler, wie die Komposition ihn bindet: Ein Inhalt, den der
 * Kern nicht lesen kann, ist eine endgültige Abweisung als `unreadable`.
 */
internal class ProcessBrokerIntakeTest {
    private val world = EngineWorld(TENANT)
    private val declared = listOf(EventTypeDeclaration(MESSAGE, declared = true))
    private val processes = ProcessWorld(eventTypes = declared)
    private data class Entry(val operation: String, val tx: Transaction)
    private val accesses = mutableListOf<Entry>()
    private val observedCounters = object : CounterStore by world.counters {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
            val result = world.counters.lock(tx, tenantId, counter, mode, expected)
            if (counter == CounterKey.Rights) accesses += Entry(mode.name, tx)
            return result
        }
    }
    private val observedOutbox = object : OutboxStore by world.outbox {
        override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? {
            accesses += Entry("trace", tx)
            return world.outbox.trace(tx, tenantId, eventId)
        }
    }
    private val kernel = processes.kernel(counters = observedCounters)
    private val observability = MemoryObservability(null)
    private val brokers = mutableListOf<MemoryBroker>()

    /** Sperrt einen Zähler, dessen Stand nach dem Commit zeigt, ob die Empfangstransaktion festgeschrieben wurde. */
    private val handler = object : BrokerRoleHandler {
        override fun beforeTrace(tx: Transaction, tenantId: TenantId) {
            observedCounters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
        }
        override fun receive(tx: Transaction, event: VerifiedBrokerEvent): IntakeResult {
            world.counters.lock(tx, event.tenantId, CounterKey.Package("process"), CounterMode.ADVANCE)
            kernel.receive(tx, event.tenantId, event.eventId, event.type, event.body, event.occurredAt, event.causes)
            return IntakeResult.ACKNOWLEDGE
        }
    }

    @AfterEach
    fun close() {
        brokers.forEach { it.close() }
        observability.close()
    }

    /**
     * Eine Outbox-Zeile ohne `aggregateVersion` mit passendem Prüfwert: quittiert, in `blf.events.rejected` mit
     * `unreadable` gezählt, die Empfangstransaktion zurückgerollt. Dieselbe Zeile mit dem Feld wird verarbeitet.
     *
     * @spec SPEC-429 Nr. 6
     * @spec SPEC-465 Nr. 1
     */
    @Test
    fun `ein Umschlag ohne aggregateVersion wird auf dem Brokerweg der Prozessrolle als nicht lesbar abgewiesen`() {
        val port = port()
        val without = persist(row { it - "aggregateVersion" })
        val with = persist(row { it })

        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, without))
        val labels = mapOf("code" to "unreadable", "event_type" to "unreadable")
        assertEquals(listOf(ReceivedSignal.Counter("blf.events.rejected", 1, labels)), counters())
        assertEquals(0L, committed())

        accesses.clear()
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, with))
        assertEquals(listOf("SHARED", "trace", "SHARED"), accesses.map { it.operation })
        assertTrue(accesses.all { it.tx === accesses.first().tx })
        assertEquals(1, counters().size)
        assertEquals(1L, committed())
    }

    /**
     * @spec SPEC-440 Nr. 6 h)
     * @spec SPEC-429 Nr. 6
     */
    @Test
    fun `fehlende oder ungültige Kennungen eines deklarierten Typs werden als unreadable quittiert`() {
        val port = port()
        val instance = mapOf("instanceId" to UUID.randomUUID().toString())
        val changes = listOf<(Map<String, Any?>) -> Map<String, Any?>>(
            { (it + ("payload" to instance)) - "aggregateId" },
            { it + ("payload" to instance) + ("aggregateId" to "ungueltig") },
            { it + ("payload" to (instance + ("typeId" to 7))) },
            { it + ("payload" to emptyMap<String, String>()) },
            { it + ("payload" to mapOf("instanceId" to "ungueltig")) },
        )
        for (change in changes) {
            assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, persist(row(MESSAGE, change))))
            assertEquals(0L, committed())
        }
        val labels = mapOf("code" to "unreadable", "event_type" to "unreadable")
        assertEquals(List(changes.size) { ReceivedSignal.Counter("blf.events.rejected", 1, labels) }, counters())
    }

    private fun port(): BrokerMessageIntake {
        val binding = BrokerIntakeBinding(
            INSTALLATION, ProcessDeclarations(emptyList(), declared), InitializationRequest(),
            mapOf(BrokerKernelRole.PROCESS to handler),
        )
        val lifecycle = LifecycleWorkAdmission().apply { transitionTo(LifecycleState.READY) }
        val port = BrokerMessageIntake(binding, world.memoryUnitOfWork, observedOutbox, { NOW }, observability, lifecycle)
        port.verifyBroker(MemoryBroker(port, null).also { brokers += it }, Durability.REQUIRED)
        port.startWorkers()
        return port
    }

    /** Eine Zeile `ObjectChanged.v2`, deren Umschlag [change] umformt; Prüfwert über den umgeformten Inhalt. */
    private fun row(type: String = OBJECT, change: (Map<String, Any?>) -> Map<String, Any?>): OutboxEntry {
        val id = UUID.randomUUID()
        val subject = UUID.randomUUID()
        val draft = EventDraft(id, OBJECT, subject, 1, NOW, "c-$id", subject.toString(),
            mapOf("typeId" to ModellWelt.TYPE, "change" to "CREATED"), CAUSES)
        val stored = brokerEventRow(TENANT, draft, checkNotNull(ModellWelt.REGISTRY.snapshot(ModellWelt.TYPE)).version)
        val envelope = (JsonReader.read(stored.body.decodeToString()) as Map<*, *>).entries
            .associate { (key, value) -> key as String to value }
        val body = CanonicalJson.bytes(change(envelope + ("type" to type)))
        return OutboxEntry(stored.eventId, stored.aggregateId, stored.occurredAt, type, stored.key,
            stored.headers, stored.traceContext, body, brokerFixtureDigest(type, TENANT, id.toString(), body),
            stored.causes)
    }

    private fun persist(row: OutboxEntry): InboundMessage =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.outbox.append(tx, TENANT, row)
            val stored = world.outbox.unhandled(tx, TENANT, 100).single { it.eventId == row.eventId }
            InboundMessage(stored.type, stored.headers, stored.body)
        }

    private fun counters(): List<ReceivedSignal> {
        observability.export()
        return observability.received().filterIsInstance<ReceivedSignal.Counter>()
    }

    private fun committed(): Long = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) {
        world.counters.lock(it, TENANT, CounterKey.Package("process"), CounterMode.READ)
    }

    private companion object {
        const val INSTALLATION = "Broker_Prozess"
        const val OBJECT = "ObjectChanged.v2"
        const val MESSAGE = "Gemeldet.v1"
        const val PROCESS = "blf_Broker_Prozess_process"
        val TENANT = TenantId("intake-process")
        val NOW: Instant = Instant.parse("2030-01-02T03:04:05.123Z")
        val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "fixture")))
    }
}
