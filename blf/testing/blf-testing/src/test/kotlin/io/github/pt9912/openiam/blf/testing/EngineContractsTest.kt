package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.testing.memory.EngineDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryBroker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.MemoryProcessEngine
import java.io.IOException
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

/** Die Fälle von Prozess, Messaging und Observability bestehen gegen das vertragskonforme Testdouble. */
class EngineContractsTest {
    private val report: ContractReport by lazy {
        MemoryEngineContracts.ports.values.map { it(null, ContractTiming()) }.reduce(ContractReport::plus)
    }

    /**
     * @spec SPEC-454 Nr. 12 f)
     * @spec SPEC-087
     */
    @Test
    fun `werfende Mittel der Engine machen den jeweiligen Fall nicht ausfuehrbar`() {
        val result = ProcessExecutionContract.run("fehlerhafter Aufbau") { steps ->
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val engine = MemoryProcessEngine(steps, null, clock = timing.clock)
            val controls = object : ProcessEngineFixture {
                override fun restart() = error("Neustart")
                override fun setReachable(reachable: Boolean) = error("Erreichbarkeit")
            }
            ProcessExecutionSubject(engine, controls, timing, engine::close)
        }
        assertEquals(listOf("PRC-CT-04", "PRC-CT-06"), result.errors.map { it.fixtureId })
        assertTrue(result.errors.first().detail.orEmpty().contains("Neustart"))
        assertTrue(result.errors.last().detail.orEmpty().contains("Erreichbarkeit"))
        assertTrue(result.failures.isEmpty())
    }

    /**
     * @spec SPEC-087
     * @spec SPEC-455 Nr. 7
     */
    @Test
    fun `Ausnahmen aus Export und Kontextmittel sind auch im Hintergrund Fehler des Aufbaus`() {
        val result = ObservabilityContract.run("fehlende Mittel") {
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val adapter = MemoryObservability(null, timing.clock)
            ObservabilitySubject(
                adapter, adapter, MemoryObservability.CAPACITY,
                export = { error("Export") },
                withCurrentContext = { _, _ -> error("Kontext") },
                timing = timing, onClose = adapter::close,
            )
        }
        val errors = result.errors.associateBy { it.fixtureId }
        for (id in listOf("OBS-CT-01", "OBS-CT-03", "OBS-CT-04")) {
            assertTrue(errors[id]?.detail.orEmpty().contains("IllegalStateException: Export"), id)
        }
        assertTrue(errors["OBS-CT-02"]?.detail.orEmpty().contains("IllegalStateException: Kontext"))
    }

    /**
     * @spec SPEC-087
     * @spec SPEC-455 Nr. 7
     */
    @Test
    fun `eine Ausnahme des Adapters im laufenden Kontext bleibt FAIL`() {
        val result = ObservabilityContract.run("fehlerhafter Adapter") {
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val adapter = MemoryObservability(null, timing.clock)
            val port = object : ObservabilityPort by adapter {
                override fun currentTraceContext(): Nothing = error("Adapter")
            }
            ObservabilitySubject(
                port, adapter, MemoryObservability.CAPACITY, adapter::export, adapter::withCurrentContext,
                timing, adapter::close,
            )
        }
        assertEquals("OBS-CT-02", result.failures.single().fixtureId)
        assertEquals("IllegalStateException: Adapter", result.failures.single().detail)
        assertTrue(result.errors.isEmpty())
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `jeder Fall besteht gegen das vertragskonforme Testdouble`() = report.assertPassed()

    /**
     * @spec SPEC-454 Nr. 12
     * @spec SPEC-429 Nr. 11 g)
     * @spec SPEC-455 Nr. 7
     */
    @Test
    fun `der Bericht fuehrt je Port genau die Fixture-Kennungen der Liste`() {
        val byPort = report.cases.groupBy { it.portId }.mapValues { (_, cases) -> cases.map { it.fixtureId } }
        assertEquals(MemoryEngineContracts.expectedFixtures, byPort)
    }

    /**
     * @spec SPEC-454 Nr. 12 b)
     * @spec SPEC-429 Nr. 11 h)
     */
    @Test
    fun `jeder Fall besteht gegen einen vertragskonformen Adapter mit doppeltem Aufruf und doppelter Zustellung`() {
        MemoryEngineContracts.duplicatingPorts.values.map { it(null, MemoryEngineContracts.fastTiming) }
            .reduce(ContractReport::plus).assertPassed()
    }

    /** @spec SPEC-429 Nr. 11 j) */
    @Test
    fun `jeder Fall besteht gegen einen vertragskonformen Adapter mit Abonnement je Ziel`() {
        val report = MessagingContract.run("memory-per-target") { intake ->
            MemoryEngineContracts.broker(intake, null, MemoryEngineContracts.fastTiming, perTarget = true)
        }
        report.assertPassed()
    }

    @Test
    fun `nach einem Lauf bleibt kein Faden eines Testdoubles zurueck`() {
        MemoryEngineContracts.ports.values.forEach { it(null, MemoryEngineContracts.fastTiming).assertPassed() }
        val leftover = awaitNoThreads()
        assertEquals(emptyList<String>(), leftover, "Fäden der Testdoubles nach dem Lauf")
    }

    /**
     * Beim blockierenden Double schlägt allein `OBS-CT-03` fehl. Nach dem Fall wartet kein Aufrufer mehr
     * am Puffer. Die Uhr des Falls begrenzt das Warten auf die Freigabe.
     *
     * @spec SPEC-299 Nr. 2 c)
     * @spec SPEC-455 Nr. 7
     */
    @Test
    fun `nach dem Fall haelt ein voller Puffer keinen Aufrufer des Testdoubles mehr`() {
        val adapters = mutableListOf<Pair<MemoryObservability, ContractClock>>()
        val report = ObservabilityContract.run("memory-blocking") {
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val adapter = MemoryObservability(EngineDefect.BLOCKS_WHEN_FULL, timing.clock)
            adapters += adapter to timing.clock
            ObservabilitySubject(
                port = adapter,
                receiver = adapter,
                bufferCapacity = MemoryObservability.CAPACITY,
                export = adapter::export,
                withCurrentContext = adapter::withCurrentContext,
                timing = timing,
                onClose = adapter::close,
            )
        }
        assertEquals(setOf("OBS-CT-03"), report.failures.map { it.fixtureId }.toSet())
        val released = adapters.map { (adapter, clock) -> clock.awaitUntil(RELEASE) { adapter.blocked() == 0 } }
        assertEquals(List(adapters.size) { true }, released, "Freigabe gemeldet je Fall")
        val held = adapters.map { (adapter, _) -> adapter.blocked() }
        assertEquals(List(adapters.size) { 0 }, held, "gehaltene Aufrufer je Fall")
    }

    /**
     * Ein voller Puffer hält vor `close` den Aufrufer, der ihn überläuft, und zählt ihn; danach zählt kein Durchlauf
     * mehr, auch nicht für die Dauer des Durchlaufs. Das Testdouble trägt die Zählung, keine Festlegung der
     * Spezifikation. `close` und der gehaltene Aufrufer melden je eine Änderung (`changed`) an die Uhr; der Fall zählt
     * die Meldungen aus dem Faden des Falls und aus dem des Aufrufers.
     */
    @Test
    fun `nach close zaehlt ein voller Puffer keinen Aufrufer des Testdoubles mehr`() {
        val wall = ContractClock.wall()
        val seen = AtomicInteger()
        val reportedByCaller = AtomicInteger()
        val reportedByClose = AtomicInteger()
        val testThread = Thread.currentThread()
        lateinit var adapter: MemoryObservability
        lateinit var caller: Thread
        val clock = object : ContractClock by wall {
            override fun awaitUntil(timeout: Duration, condition: () -> Boolean): Boolean {
                seen.accumulateAndGet(adapter.blocked(), ::maxOf)
                return wall.awaitUntil(timeout, condition)
            }

            override fun changed() {
                if (Thread.currentThread() === caller) reportedByCaller.incrementAndGet()
                if (Thread.currentThread() === testThread) reportedByClose.incrementAndGet()
                wall.changed()
            }
        }
        adapter = MemoryObservability(EngineDefect.BLOCKS_WHEN_FULL, clock)
        repeat(MemoryObservability.CAPACITY) { adapter.count("blf.events.rejected", 1, emptyMap()) }
        caller = Thread { adapter.count("blf.events.rejected", 1, emptyMap()) }.apply {
            name = "memory-held-caller"
            isDaemon = true
        }
        caller.start()
        val holding = wall.awaitUntil(RELEASE) { adapter.blocked() == 1 }
        assertTrue(holding, "der volle Puffer hält den Aufrufer vor close")

        adapter.close()
        caller.join(JOIN_LIMIT_MILLIS)
        assertFalse(caller.isAlive, "der Aufrufer ist nach close frei")
        assertEquals(1, reportedByCaller.get(), "Meldungen der Freigabe aus dem Faden des Aufrufers")
        assertEquals(1, reportedByClose.get(), "Meldungen von close aus dem Faden des Falls")
        assertEquals(0, adapter.blocked(), "gehaltene Aufrufer nach close")

        seen.set(0)
        repeat(OVERRUN) { adapter.count("blf.events.rejected", 1, emptyMap()) }
        assertEquals(0, seen.get(), "gezählte Aufrufer während eines Durchlaufs nach close")
        assertEquals(0, adapter.blocked(), "gehaltene Aufrufer nach den Durchläufen")
    }

    /**
     * @spec SPEC-299 Nr. 2 d) (1)
     * @spec SPEC-429 Nr. 11 e)
     */
    @Test
    fun `die Nachprobe erreicht alle verbliebenen Brokerknoten auch nach einem Vertragsbruch`() {
        fun run(defect: EngineDefect?) = MessagingContract.run("Brokerprobe") { intake ->
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val broker = MemoryBroker(intake, defect, clock = timing.clock)
            MessagingSubject(broker, broker, timing = timing, onClose = broker::close)
        }
        val passed = run(null)
        assertEquals(listOf("MSG-CT-15"), passed.errors.map { it.fixtureId })
        assertTrue(passed.failures.isEmpty())
        val failed = run(EngineDefect.CONFIRMS_WITH_ONE_COPY).failures.single { it.fixtureId == "MSG-CT-13" }
        assertFalse(failed.detail.orEmpty().contains("Testinstanz"), failed.detail)
    }

    /**
     * @spec SPEC-299 Nr. 2 d) (1)
     * @spec SPEC-087
     */
    @Test
    fun `die Nachprobe sieht freien Speicher auch wenn das Sperren nach der Aenderung wirft`() {
        val result = brokerWithFaultyControls { broker ->
            object : BrokerFixture by broker {
                override fun setStorageFull(full: Boolean) {
                    broker.setStorageFull(full)
                    if (full) error("Speichersperre")
                }
            }
        }
        assertRestored(result, mapOf("MSG-CT-02" to "Speichersperre"))
    }

    /**
     * @spec SPEC-299 Nr. 2 d) (1)
     * @spec SPEC-087
     */
    @Test
    fun `die Nachprobe erreicht den Broker auch wenn die Steuerung erst nach dem Abschalten wirft`() {
        val result = brokerWithFaultyControls { broker ->
            object : BrokerFixture by broker {
                override fun setReachable(reachable: Boolean) {
                    broker.setReachable(reachable)
                    if (!reachable) error("Verbindung")
                }

                override fun setNodeRunning(index: Int, running: Boolean) {
                    broker.setNodeRunning(index, running)
                    if (!running && index == 2) error("Knoten 2")
                }

                override fun setConsumersRunning(running: Boolean) {
                    broker.setConsumersRunning(running)
                    if (!running) error("Verbraucher")
                }

                override fun setReadRight(granted: Boolean) {
                    broker.setReadRight(granted)
                    if (!granted) error("Leserecht")
                }
            }
        }
        assertRestored(result, mapOf(
            "MSG-CT-02" to "Verbindung",
            "MSG-CT-06" to "Verbraucher",
            "MSG-CT-07" to "Verbraucher",
            "MSG-CT-10" to "Leserecht",
            "MSG-CT-12" to "Verbindung",
            "MSG-CT-13" to "Knoten 2",
            "MSG-CT-14" to "Verbraucher",
        ))
    }

    private fun brokerWithFaultyControls(controls: (MemoryBroker) -> BrokerFixture) =
        MessagingContract.run("Brokersteuerung") { intake ->
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val broker = MemoryBroker(intake, null, clock = timing.clock)
            val fixture = object : BrokerFixture by controls(broker), ContractEnvironment by broker {}
            MessagingSubject(broker, fixture, timing = timing, onClose = broker::close)
        }

    private fun assertRestored(result: ContractReport, expected: Map<String, String>) {
        val errors = result.errors.associateBy { it.fixtureId }
        for ((id, cause) in expected) {
            assertTrue(errors[id]?.detail.orEmpty().contains("IllegalStateException: $cause"), id)
        }
        val unavailable = errors.filterValues { it.detail.orEmpty().contains("Testinstanz") }
        assertTrue(unavailable.isEmpty(), "Nachprobe gescheitert bei ${unavailable.keys}")
    }

    /**
     * Ohne Umsetzung des Eingangs und anstehende Verarbeitung steht `MSG-CT-15` im Bericht als `ERROR` mit dem Grund
     * „nicht ausführbar“. Weder dieser Fall noch das vollständige Double führen einen Teil-Vermerk.
     *
     * @spec SPEC-299 Nr. 2 c)
     * @spec SPEC-429 Nr. 11 i)
     * @spec SPEC-081
     */
    @Test
    fun `ohne Mittel fuehrt der Bericht MSG-CT-15 als nicht ausfuehrbar und gegen das Double keinen Teil-Vermerk`() {
        val without = MessagingContract.run("memory-without-pending") { intake ->
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val broker = MemoryBroker(intake, null, clock = timing.clock)
            MessagingSubject(broker, broker, timing = timing, onClose = broker::close)
        }
        val fifteen = without.cases.single { it.fixtureId == "MSG-CT-15" }
        assertEquals(Verdict.ERROR, fifteen.verdict, "${fifteen.detail}")
        assertEquals(null, fifteen.partial)
        assertTrue(fifteen.detail.orEmpty().contains("nicht ausführbar"), "${fifteen.detail}")
        assertEquals(listOf("MSG-CT-15"), (without.failures + without.errors).map { it.fixtureId })
        assertEquals(Verdict.PASS, report.cases.single { it.fixtureId == "MSG-CT-15" }.verdict)
        assertTrue(report.cases.none { it.partial != null }, "${report.cases.filter { it.partial != null }}")
    }

    /**
     * @spec SPEC-429 Nr. 14 b)
     * @spec SPEC-299 Nr. 2 c)
     */
    @Test
    fun `ein Broker ohne Dauerhaftigkeit fuehrt MSG-CT-10 mit Vermerk im Bericht`() {
        val result = MessagingContract.run("memory-without-durability") { intake ->
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val broker = MemoryBroker(intake, null, clock = timing.clock)
            MessagingSubject(WithoutDurability(broker), broker, false, timing, onClose = broker::close)
        }
        val ten = result.cases.single { it.fixtureId == "MSG-CT-10" }
        assertTrue(ten.partial.orEmpty().startsWith("bei einem Broker ohne Nr. 12"), "${ten.partial}")
    }

    /**
     * @spec SPEC-299 Nr. 2 c)
     * @spec SPEC-429 Nr. 14 b)
     */
    @Test
    fun `MSG-CT-10 nennt die ausgelassenen Teile auch bei zu Unrecht bestaetigtem REQUIRED`() {
        val result = MessagingContract.run("fehlende Dauerhaftigkeit") { intake ->
            val timing = MemoryEngineContracts.fastTiming.onManualClock()
            val broker = MemoryBroker(intake, null, clock = timing.clock)
            MessagingSubject(broker, broker, false, timing, onClose = broker::close)
        }
        val ten = result.cases.single { it.fixtureId == "MSG-CT-10" }
        assertEquals(Verdict.FAIL, ten.verdict)
        assertTrue(ten.detail.orEmpty().contains("VERIFIED"), ten.detail)
        assertTrue(ten.partial.orEmpty().startsWith("bei einem Broker ohne Nr. 12"), ten.partial)
        assertTrue(result.toJUnitXml().contains("MSG-CT-10 (Teil)"))
    }

    private val outages = listOf(
        TransactionFailed(TransactionFailed.Kind.UNAVAILABLE),
        TransactionFailed(TransactionFailed.Kind.OUTCOME_UNKNOWN),
    )

    /**
     * @spec SPEC-087
     * @spec SPEC-299 Nr. 2 c)
     */
    @Test
    fun `verify unterscheidet den Adapterfehler mit Teilvermerk von einer gestoerten Transaktion`() {
        val ids = listOf("MSG-CT-10", "MSG-CT-12", "MSG-CT-13", "MSG-CT-14")
        val failures = outages + IllegalStateException("kaputt") + TransactionFailed(TransactionFailed.Kind.CONFLICT)
        assertAll(failures.map { failure ->
            {
                val result = MessagingContract.run("verify") { intake ->
                    val timing = MemoryEngineContracts.fastTiming.onManualClock()
                    val broker = MemoryBroker(intake, null, clock = timing.clock)
                    val publisher = object : MessagePublisher by broker {
                        override fun verify(request: BrokerVerification): BrokerVerdict {
                            if (request.durability == Durability.REQUIRED && broker.reachable()) throw failure
                            return broker.verify(request)
                        }
                    }
                    MessagingSubject(publisher, broker, false, timing, broker::close)
                }
                val verdict = if (failure in outages) Verdict.ERROR else Verdict.FAIL
                assertAll(ids.map { id ->
                    {
                        val case = result.cases.single { it.fixtureId == id }
                        assertEquals(verdict, case.verdict, "$failure · $case")
                        assertEquals("${failure.javaClass.simpleName}: ${failure.message}", case.detail, id)
                        assertEquals(id == "MSG-CT-10" && verdict == Verdict.FAIL, case.partial != null, id)
                    }
                })
            }
        })
    }

    /** @spec SPEC-087 */
    @Test
    fun `publish bei vollem Broker oder einem Knoten akzeptiert nur den erwarteten Laufzeitfehler`() {
        val failures = outages + IOException("Versand") + IllegalStateException("voll")
        assertAll(failures.map { failure ->
            {
                val result = MessagingContract.run("publish") { intake ->
                    val timing = MemoryEngineContracts.fastTiming.onManualClock()
                    val broker = MemoryBroker(intake, null, clock = timing.clock)
                    val publisher = object : MessagePublisher by broker {
                        override fun publish(message: OutboundMessage) {
                            try {
                                broker.publish(message)
                            } catch (_: IllegalStateException) {
                                throw failure
                            }
                        }
                    }
                    MessagingSubject(publisher, broker, timing = timing, onClose = broker::close)
                }
                val expected = when (failure) {
                    is IOException -> Verdict.FAIL
                    is TransactionFailed -> Verdict.ERROR
                    else -> Verdict.PASS
                }
                assertAll(listOf("MSG-CT-02", "MSG-CT-13").map { id ->
                    {
                        val case = result.cases.single { it.fixtureId == id }
                        assertEquals(expected, case.verdict, "$failure · $id")
                        if (failure is IOException) assertEquals("IOException: Versand", case.detail, id)
                    }
                })
            }
        })
    }

    /** @spec SPEC-087 */
    @Test
    fun `das zweite Abmelden erhaelt die Ausnahme des Adapters im Bericht`() {
        assertAll((outages + IllegalStateException("kaputt")).map { failure ->
            {
                val result = ObservabilityContract.run("Abmeldung") {
                    val subject = MemoryEngineContracts.observability(null, MemoryEngineContracts.fastTiming)
                    val port = object : ObservabilityPort by subject.port {
                        override fun gauge(name: String, read: () -> List<Sample>): Registration {
                            val registration = subject.port.gauge(name, read)
                            var removed = false
                            return Registration {
                                if (removed) throw failure
                                registration.unregister()
                                removed = true
                            }
                        }
                    }
                    ObservabilitySubject(
                        port, subject.receiver, subject.bufferCapacity, subject.export, subject.withCurrentContext,
                        subject.timing, subject::close,
                    )
                }
                val case = result.cases.single { it.fixtureId == "OBS-CT-04" }
                assertEquals(if (failure in outages) Verdict.ERROR else Verdict.FAIL, case.verdict, "$failure")
                assertEquals("${failure.javaClass.simpleName}: ${failure.message}", case.detail)
            }
        })
    }

    /** Ein Adapter, dessen Broker Nr. 12 nicht erfüllt: `verify` mit `REQUIRED` scheitert stets (Nr. 14 b)). */
    private class WithoutDurability(private val delegate: MemoryBroker) : MessagePublisher by delegate {
        override fun verify(request: BrokerVerification): BrokerVerdict =
            delegate.verify(request.copy(durability = Durability.DEVIATION)).also {
                if (request.durability == Durability.REQUIRED && it == BrokerVerdict.VERIFIED) {
                    throw BlfException(ErrorCode.MESSAGING_CONFIGURATION_INVALID, "Ziel t, Einstellung r.f")
                }
            }
    }

    /** Wartet ohne Frist auf das Ende jedes Fadens der Testdoubles; gegen einen Hänger hält die Vorgabe des Testlaufs. */
    private fun awaitNoThreads(): List<String> {
        engineThreads().forEach(Thread::join)
        return engineThreads().map { it.name }
    }

    private fun engineThreads() = Thread.getAllStackTraces().keys.filter { it.name.startsWith("memory-") }

    private companion object {
        val RELEASE: Duration = Duration.ofSeconds(5)
        const val JOIN_LIMIT_MILLIS = 20_000L
        const val OVERRUN = 3
    }
}
