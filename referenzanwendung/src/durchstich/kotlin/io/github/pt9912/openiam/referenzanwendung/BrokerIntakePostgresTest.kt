package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BrokerConsumers
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LocalEventConsumer
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.CAUSES
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.CONSUMER
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.DECLARED
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.OBJECT
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.OCCURRED
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.OTHER
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.PROCESS
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.RECALCULATION
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.RELATION
import io.github.pt9912.openiam.referenzanwendung.BrokerIntakePostgresFixture.Companion.eventId
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Empfang am Driving Port mit produktivem Writer, realem Trace und transaktionalen Test-Rollen. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BrokerIntakePostgresTest {
    private lateinit var url: String

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("broker_intake", Referenzschema.registry(Basiskomposition.registry()), work)
        DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT count(*) FROM blf_outbox").use { rows ->
                    assertTrue(rows.next())
                    assertEquals(0L, rows.getLong(1))
                }
            }
        }
    }

    @Test
    fun `vor Versand und nach Nutzinhaltentfall bis zur exakten Frist rollenbezogen zustellen`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-priority")
        val message = fixture.message()
        val expected = independentBrokerDigest(OBJECT, fixture.tenant.value, eventId(message).toString(), message.body)
        assertEquals(expected, fixture.trace(message)?.messageDigest)
        val port = fixture.port(mapOf(
            BrokerKernelRole.PROCESS to fixture.handler("process") { delivery ->
                assertEquals(CAUSES, delivery.causes)
                assertEquals(OCCURRED, delivery.occurredAt)
                assertEquals(eventId(message), delivery.eventId)
                assertArrayEquals(message.body, delivery.body)
                IntakeResult.ACKNOWLEDGE
            },
            BrokerKernelRole.RECALCULATION to fixture.handler("recalculation"),
        ))
        port.startWorkers()
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, message))
        assertEquals(OCCURRED, fixture.trace(message)?.occurredAt)
        assertNull(fixture.trace(message)?.sentAt)
        assertEquals(1L, fixture.committed("process"))
        fixture.markSent(message)
        fixture.unit.execute(fixture.scope) { tx -> assertTrue(fixture.outbox.unsent(tx, fixture.tenant, null, 100).isEmpty()) }

        fixture.now = OCCURRED.plus(Duration.ofDays(30)).minusNanos(1)
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(RECALCULATION, message))
        assertEquals(1L, fixture.committed("recalculation"))
        fixture.now = fixture.now.plusNanos(1)
        rejection(fixture, port, RECALCULATION, message, "CAUSES_MISSING", OBJECT)
        assertEquals(1L, fixture.committed("recalculation"))
        assertEquals(1L, fixture.committed("process"))
        assertEquals(expected, fixture.trace(message)?.messageDigest)
        assertEquals(OCCURRED, fixture.trace(message)?.sentAt)
    }

    @Test
    fun `Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-check")
        val foreign = BrokerIntakePostgresFixture(url, "intake-foreign")
        val message = fixture.message(id = UUID.fromString("abcdef00-0000-0000-0000-000000000001"))
        val port = fixture.port(mapOf(
            BrokerKernelRole.PROCESS to fixture.handler("process"),
            BrokerKernelRole.RECALCULATION to fixture.handler("recalculation"),
        ))
        port.startWorkers()
        val altered = message.body.copyOf().also { it[0] = 0 }
        rejection(fixture, port, PROCESS, InboundMessage(OBJECT, message.headers, altered), "EVENT_MESSAGE_MISMATCH", OBJECT)
        rejection(fixture, port, PROCESS, InboundMessage(RELATION, message.headers, message.body),
            "EVENT_MESSAGE_MISMATCH", RELATION)
        val upper = message.headers + ("messageId" to eventId(message).toString().uppercase())
        rejection(fixture, port, PROCESS, InboundMessage(OBJECT, upper, message.body), "EVENT_MESSAGE_MISMATCH", OBJECT)
        val wrongTenant = message.headers + ("tenantId" to foreign.tenant.value)
        rejection(fixture, port, PROCESS, InboundMessage(OBJECT, wrongTenant, message.body), "CAUSES_MISSING", OBJECT)

        val foreignSameId = foreign.message(id = eventId(message))
        val writerDigest = checkNotNull(fixture.trace(message)?.messageDigest)
        foreign.storedDigest(foreignSameId, writerDigest)
        rejection(fixture, port, PROCESS, InboundMessage(OBJECT, wrongTenant, message.body), "EVENT_MESSAGE_MISMATCH", OBJECT)
        rejection(fixture, port, PROCESS, InboundMessage(OBJECT, message.headers - "tenantId", message.body),
            "TENANT_CONTEXT_MISSING", OBJECT)
        rejection(fixture, port, PROCESS, InboundMessage(OBJECT, message.headers + ("messageId" to "1-0-0-0-1"), message.body),
            "unreadable", "unreadable")
        rejection(fixture, port, PROCESS, InboundMessage("unregistered-type", message.headers, message.body),
            "unreadable", "unreadable")

        fixture.storedDigest(message, "wrong-digest-in-persistence")
        rejection(fixture, port, PROCESS, message, "EVENT_MESSAGE_MISMATCH", OBJECT)
        val withoutDigest = object : OutboxStore by fixture.outbox {
            override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID) =
                fixture.outbox.trace(tx, tenantId, eventId)?.copy(messageDigest = null)
        }
        val portWithoutDigest = fixture.port(
            mapOf(BrokerKernelRole.PROCESS to fixture.handler("process")), adapter = withoutDigest,
        )
        portWithoutDigest.startWorkers()
        rejection(fixture, portWithoutDigest, PROCESS, message, "EVENT_MESSAGE_MISMATCH", OBJECT)
        fixture.unreadableCauses(message)
        rejection(fixture, port, PROCESS, InboundMessage(OBJECT, message.headers, altered), "CAUSES_MISSING", OBJECT)
        assertEquals(0L, fixture.committed("process"))
        assertEquals(0L, fixture.committed("recalculation"))
        val before = fixture.observed.counts.size
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(RECALCULATION, InboundMessage(OTHER, emptyMap(), altered)))
        assertEquals(IntakeResult.RETRY, port.receive("blf_wrong_process", message))
        assertEquals(before, fixture.observed.counts.size)
    }

    @Test
    fun `historischer Body Digest bleibt erhalten und wird im Intake abgewiesen`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-legacy")
        val pending = fixture.message()
        val sent = fixture.message()
        val current = fixture.message()
        for (old in listOf(pending, sent)) {
            fixture.storedDigest(old, Sha256.hex(old.body))
            fixture.unit.execute(fixture.scope) { tx ->
                assertTrue(fixture.outbox.markHandled(tx, fixture.tenant, eventId(old), fixture.now))
            }
        }
        fixture.markSent(sent)
        val port = fixture.port(mapOf(BrokerKernelRole.PROCESS to fixture.handler("process")))
        port.startWorkers()
        for (old in listOf(pending, sent)) {
            rejection(fixture, port, PROCESS, old, "EVENT_MESSAGE_MISMATCH", OBJECT)
            assertEquals(Sha256.hex(old.body), fixture.trace(old)?.messageDigest)
        }
        assertNull(fixture.trace(pending)?.sentAt)
        assertEquals(OCCURRED, fixture.trace(sent)?.sentAt)
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, current))
        assertEquals(1L, fixture.committed("process"))
    }

    @Test
    fun `erklaerte Verbraucher erhalten eigene gepruefte Huellen und koennen eigene Transaktionen oeffnen`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-consumers")
        val message = fixture.message()
        val firstFails = AtomicBoolean(true)
        val calls = mutableListOf<String>()
        val traceparent = "00-0123456789abcdef0123456789abcdef-0123456789abcdef-01"
        val first = consumer("first", setOf(OBJECT)) { received ->
            assertEquals(traceparent, received.headers["traceparent"])
            assertEquals(setOf("tenantId", "messageId", "traceparent"), received.headers.keys)
            assertArrayEquals(message.body, received.body)
            received.body[0] = 0
            calls += "first"
            if (firstFails.getAndSet(false)) IntakeResult.RETRY else IntakeResult.ACKNOWLEDGE
        }
        val second = consumer("second", setOf(OBJECT, OTHER)) {
            assertArrayEquals(message.body, it.body)
            fixture.unit.execute(fixture.scope) { assertEquals(fixture.scope, it.scope) }
            calls += "second"
            IntakeResult.ACKNOWLEDGE
        }
        val valid = InitializationRequest(brokerConsumers = BrokerConsumers(listOf("first", "second")))
        val binding = BrokerIntakePostgresFixture.binding(emptyMap(), valid, listOf(first, second))
        assertEquals(mapOf(CONSUMER to listOf(OBJECT, OTHER).sorted()),
            binding.verification(Durability.REQUIRED).subscriptions.associate { it.name to it.types })
        val invalid = listOf(null, listOf("first"), listOf("first", "unexpected"), listOf("first", "first"))
        for (ids in invalid) {
            val request = InitializationRequest(brokerConsumers = ids?.let(::BrokerConsumers))
            assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, assertThrows<InitializationFailed> {
                BrokerIntakePostgresFixture.binding(emptyMap(), request, listOf(first, second))
            }.code)
        }
        val port = fixture.port(emptyMap(), valid, listOf(first, second))
        port.startWorkers()
        val received = InboundMessage(OBJECT, message.headers + mapOf(
            "traceparent" to traceparent, "untrusted-cause" to "fixture-secret",
        ), message.body)
        assertEquals(IntakeResult.RETRY, port.receive(CONSUMER, received))
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(CONSUMER, received))
        assertEquals(listOf("first", "second", "first", "second"), calls)
        assertEquals(listOf(BrokerSignalsProbe.Count("blf.events.delivery.failed",
            mapOf("consumer" to "first", "event_type" to OBJECT))), fixture.observed.counts)
        assertEquals("fixture-correlation", fixture.observed.logs.single().fields["correlation_id"])
        assertNull(fixture.trace(message)?.sentAt)
    }

    @Test
    fun `Speicherfehler bleibt wiederholbar und erreicht keinen Rollenhandler`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-read-failure")
        val message = fixture.message()
        val broken = object : OutboxStore by fixture.outbox {
            override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID) =
                throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        }
        val port = fixture.port(mapOf(BrokerKernelRole.PROCESS to fixture.handler("process")), adapter = broken)
        port.startWorkers()
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        assertTrue(fixture.observed.counts.isEmpty())
        assertEquals(0L, fixture.committed("process"))
    }

    @Test
    fun `Annahme wartet auf Commit und der Stopp laesst laufende Zustellung zu Ende gehen`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-commit")
        val message = fixture.message()
        val enteredCommit = CountDownLatch(1)
        val finishCommit = CountDownLatch(1)
        val borrowed = AtomicInteger()
        val lifecycle = LifecycleWorkAdmission()
        val work = PostgresUnitOfWork {
            check(borrowed.incrementAndGet() == 1) { "Keine weitere Transaktion nach dem Aufnahmestopp" }
            holdCommit(fixture.connection(), enteredCommit, finishCommit)
        }
        val port = fixture.port(
            mapOf(BrokerKernelRole.PROCESS to fixture.handler("process")), work = work, lifecycle = lifecycle,
        )
        val malformed = InboundMessage("missing", emptyMap(), byteArrayOf())
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, malformed))
        assertEquals(0, borrowed.get())
        assertTrue(fixture.observed.counts.isEmpty())

        lifecycle.transitionTo(LifecycleState.READY)
        port.startWorkers()
        Executors.newSingleThreadExecutor().use { worker ->
            val response = worker.submit<IntakeResult> { port.receive(PROCESS, message) }
            try {
                assertTrue(enteredCommit.await(COMMIT_DEADLINE, TimeUnit.SECONDS))
                assertFalse(response.isDone)
                assertEquals(0L, fixture.committed("process"))
                assertEquals(1, port.pendingDeliveries())
                lifecycle.transitionTo(LifecycleState.SHUTTING_DOWN)
                assertEquals(LifecycleState.SHUTTING_DOWN, lifecycle.state())
                assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
                assertEquals(1, borrowed.get(), "der wirksame Lifecycle-Wechsel geht dem Stoppsignal voraus")
                port.stopWorkers()
                port.startWorkers()
                assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
                assertEquals(1, borrowed.get())
            } finally {
                finishCommit.countDown()
            }
            assertEquals(IntakeResult.ACKNOWLEDGE, response.get(COMMIT_DEADLINE, TimeUnit.SECONDS))
        }
        assertEquals(0, port.pendingDeliveries())
        assertEquals(1L, fixture.committed("process"))
        assertTrue(fixture.observed.counts.isEmpty())
    }

    @Test
    fun `Commit nach der Abschaltfrist bleibt ohne Quittung und die Wiederholung wirkt einmal`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-closed")
        val message = fixture.message()
        val lifecycle = LifecycleWorkAdmission().apply { transitionTo(LifecycleState.READY) }
        val enteredCommit = CountDownLatch(1)
        val finishCommit = CountDownLatch(1)
        val work = PostgresUnitOfWork {
            holdCommit(fixture.connection(), enteredCommit, finishCommit)
        }
        val counters = PostgresCounterStore()
        val receipt = CounterKey.Package("receipt-${eventId(message)}")
        fun committed() = fixture.unit.execute(fixture.scope) {
            counters.lock(it, fixture.tenant, receipt, CounterMode.READ)
        }
        val handlers = mapOf(BrokerKernelRole.PROCESS to BrokerRoleHandler { tx, event ->
            assertEquals(eventId(message), event.eventId)
            if (counters.lock(tx, event.tenantId, receipt, CounterMode.EXCLUSIVE) == 0L) {
                counters.lock(tx, event.tenantId, receipt, CounterMode.ADVANCE)
            }
            IntakeResult.ACKNOWLEDGE
        })

        val port = fixture.port(handlers, work = work, lifecycle = lifecycle)
        port.startWorkers()
        Executors.newSingleThreadExecutor().use { worker ->
            val response = worker.submit<IntakeResult> { port.receive(PROCESS, message) }
            try {
                assertTrue(enteredCommit.await(COMMIT_DEADLINE, TimeUnit.SECONDS))
                lifecycle.transitionTo(LifecycleState.SHUTTING_DOWN)
                port.stopWorkers()
                lifecycle.transitionTo(LifecycleState.CLOSED)
                assertFalse(response.isDone)
                assertEquals(1, port.pendingDeliveries())
                assertEquals(0L, committed())
            } finally {
                finishCommit.countDown()
            }
            assertEquals(IntakeResult.RETRY, response.get(COMMIT_DEADLINE, TimeUnit.SECONDS))
        }
        assertEquals(0, port.pendingDeliveries())
        assertEquals(1L, committed())

        val restarted = fixture.port(handlers)
        restarted.startWorkers()
        assertEquals(IntakeResult.ACKNOWLEDGE, restarted.receive(PROCESS, message))
        assertEquals(1L, committed())
    }

    @Test
    fun `Rollen RETRY rollt zurueck und ein unbekannter Commit bleibt wiederholbar`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-rollback")
        val message = fixture.message()
        val firstFails = AtomicBoolean(true)
        val handlers = mapOf(BrokerKernelRole.PROCESS to fixture.handler("process") {
            if (firstFails.getAndSet(false)) IntakeResult.RETRY else IntakeResult.ACKNOWLEDGE
        })
        val lostConfirmation = AtomicBoolean(true)
        val work = PostgresUnitOfWork {
            val connection = fixture.connection()
            object : Connection by connection {
                override fun commit() {
                    connection.commit()
                    if (lostConfirmation.getAndSet(false)) throw SQLException("Commit-Bestätigung entzogen", "08006")
                }
            }
        }
        val port = fixture.port(handlers, work = work)
        port.startWorkers()
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        assertEquals(0L, fixture.committed("process"))
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        assertEquals(1L, fixture.committed("process"))
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, message))
        assertEquals(2L, fixture.committed("process"))
        assertTrue(fixture.observed.counts.isEmpty())
    }


    @Test
    fun `Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-broker-binding")
        val message = fixture.message(DECLARED)
        val port = fixture.port(mapOf(
            BrokerKernelRole.PROCESS to fixture.handler("process"),
            BrokerKernelRole.RECALCULATION to fixture.handler("recalculation"),
        ), verified = false)
        val intake: MessageIntakePort = port
        val lifecycle: InitializationParticipant = port
        val adapter = ProbeBrokerPublisher(BrokerVerdict.UNREACHABLE)
        val before = fixture.connections.get()

        lifecycle.startWorkers()
        assertEquals(BrokerVerdict.UNREACHABLE, port.verifyBroker(adapter, Durability.REQUIRED))
        assertEquals(IntakeResult.RETRY, intake.receive(PROCESS, message))
        assertEquals(before, fixture.connections.get())

        adapter.verdict = BrokerVerdict.VERIFIED
        assertEquals(BrokerVerdict.VERIFIED, port.verifyBroker(adapter, Durability.REQUIRED))
        assertEquals(BrokerVerdict.VERIFIED, port.verifyBroker(adapter, Durability.REQUIRED))
        assertEquals(2, adapter.requests.size)
        val verification = adapter.requests.last()
        assertEquals(Durability.REQUIRED, verification.durability)
        assertEquals(
            mapOf(PROCESS to listOf(OBJECT, RELATION, OTHER, DECLARED).sorted(),
                RECALCULATION to listOf(OBJECT, RELATION).sorted()),
            verification.subscriptions.associate { it.name to it.types },
        )
        assertEquals(IntakeResult.ACKNOWLEDGE, intake.receive(PROCESS, message))
        assertEquals(IntakeResult.ACKNOWLEDGE, intake.receive(RECALCULATION, message))
        assertEquals(1L, fixture.committed("process"))
        assertEquals(0L, fixture.committed("recalculation"))
        lifecycle.stopWorkers()
        assertEquals(IntakeResult.RETRY, intake.receive(PROCESS, message))
    }


    @Test
    fun `gleichzeitige Brokerpruefungen teilen den ersten bestaetigten Erfolg`() {
        val fixture = BrokerIntakePostgresFixture(url, "intake-verify-race")
        val port = fixture.port(mapOf(BrokerKernelRole.PROCESS to fixture.handler("process")), verified = false)
        val inAdapter = CountDownLatch(1)
        val finish = CountDownLatch(1)
        val secondStarted = CountDownLatch(1)
        val attempts = AtomicInteger()
        val adapter = object : MessagePublisher {
            override fun verify(request: BrokerVerification): BrokerVerdict {
                if (attempts.incrementAndGet() == 1) {
                    inAdapter.countDown()
                    check(finish.await(COMMIT_DEADLINE, TimeUnit.SECONDS))
                }
                return BrokerVerdict.VERIFIED
            }

            override fun publish(message: OutboundMessage) = error("Kein ausgehender Versand im Eingangstest")
        }
        Executors.newFixedThreadPool(2).use { workers ->
            val first = workers.submit<BrokerVerdict> { port.verifyBroker(adapter, Durability.REQUIRED) }
            try {
                assertTrue(inAdapter.await(COMMIT_DEADLINE, TimeUnit.SECONDS))
                val second = workers.submit<BrokerVerdict> {
                    secondStarted.countDown()
                    port.verifyBroker(adapter, Durability.REQUIRED)
                }
                assertTrue(secondStarted.await(COMMIT_DEADLINE, TimeUnit.SECONDS))
                assertThrows<TimeoutException> { second.get(200, TimeUnit.MILLISECONDS) }
                assertEquals(1, attempts.get())
                finish.countDown()
                assertEquals(BrokerVerdict.VERIFIED, first.get(COMMIT_DEADLINE, TimeUnit.SECONDS))
                assertEquals(BrokerVerdict.VERIFIED, second.get(COMMIT_DEADLINE, TimeUnit.SECONDS))
                assertEquals(1, attempts.get())
            } finally {
                finish.countDown()
            }
        }
    }


    private fun holdCommit(connection: Connection, entered: CountDownLatch, finish: CountDownLatch): Connection =
        object : Connection by connection {
            override fun commit() {
                entered.countDown()
                check(finish.await(COMMIT_DEADLINE, TimeUnit.SECONDS))
                connection.commit()
            }
        }

    private fun rejection(
        fixture: BrokerIntakePostgresFixture,
        port: BrokerMessageIntake,
        subscription: String,
        message: InboundMessage,
        code: String,
        label: String,
    ) {
        val before = fixture.observed.counts.size
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(subscription, message))
        val expected = mapOf("code" to code, "event_type" to label)
        assertEquals(listOf(BrokerSignalsProbe.Count("blf.events.rejected", expected)),
            fixture.observed.counts.drop(before))
        assertEquals(expected, fixture.observed.logs.last().fields)
        assertEquals(LogLevel.WARN, fixture.observed.logs.last().level)
    }

    private fun consumer(id: String, accepted: Set<String>, call: (InboundMessage) -> IntakeResult) =
        object : LocalEventConsumer {
            override val consumerId = id
            override val types = accepted
            override fun receive(message: InboundMessage) = call(message)
        }
    private companion object {
        const val COMMIT_DEADLINE = 12L
    }

}
