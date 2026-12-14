package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.testing.memory.EngineDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryBroker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Die Fälle von Prozess, Messaging und Observability bestehen gegen das vertragskonforme Testdouble. */
class EngineContractsTest {
    private val report: ContractReport by lazy {
        MemoryEngineContracts.ports.values.map { it(null, ContractTiming()) }.reduce(ContractReport::plus)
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
     * Der Tag trägt, dass `OBS-CT-03` bei der Verletzung als einziger Fall fehlschlägt. Dass danach kein Aufrufer des
     * Testdoubles mehr gehalten wird, nennt kein Satz.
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
        val held = adapters.map { (adapter, clock) ->
            clock.awaitUntil(RELEASE) { adapter.blocked() == 0 }
            adapter.blocked()
        }
        assertEquals(List(adapters.size) { 0 }, held, "gehaltene Aufrufer je Fall")
    }

    /**
     * Der Tag trägt, dass `MSG-CT-15` nicht ausführbar ist und nicht als bestanden gilt (Nr. 11 i)); dass der Bericht
     * gegen das Double keinen Teil-Vermerk trägt, nennt kein Satz.
     *
     * @spec SPEC-429 Nr. 11 i)
     */
    @Test
    fun `der Bericht fuehrt MSG-CT-15 nicht und traegt gegen das Double ohne Einschraenkung keinen Teil-Vermerk`() {
        assertTrue(report.cases.none { it.fixtureId == "MSG-CT-15" })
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
    }
}
