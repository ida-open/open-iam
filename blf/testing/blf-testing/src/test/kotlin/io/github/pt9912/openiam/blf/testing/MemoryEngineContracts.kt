package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.testing.memory.EngineDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryBroker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.MemoryProcessEngine
import java.time.Duration

internal typealias Entry = (EngineDefect?, ContractTiming) -> ContractReport

/** Die Einstiege von Prozess, Messaging und Observability gegen die Testdoubles im Speicher, je Fall frisch. */
internal object MemoryEngineContracts {
    val fastTiming = ContractTiming(waitWindow = Duration.ofMillis(150), deadline = Duration.ofSeconds(2))

    const val ADAPTER = "memory"

    /** `portId` und der Einstieg des Ports gegen das Testdouble mit der Verletzung. */
    val portEntries = entries(duplicates = false)
    val ports = portEntries.toMap()

    /** Dieselben Einstiege gegen Testdoubles, die jeden Aufruf und jede Zustellung doppelt ausführen (Nr. 3, Nr. 5). */
    val duplicatingPorts: Map<String, Entry> = entries(duplicates = true).toMap()

    private fun entries(duplicates: Boolean): List<Pair<String, Entry>> = listOf(
        ProcessExecutionContract.PORT_ID to { defect, timing ->
            ProcessExecutionContract.run(ADAPTER) { steps ->
                val case = timing.onManualClock()
                val engine = MemoryProcessEngine(steps, defect, duplicates, case.clock)
                ProcessExecutionSubject(engine, engine, case, engine::close)
            }
        },
        MessagingContract.PORT_ID to { defect, timing ->
            MessagingContract.run(ADAPTER) { intake -> broker(intake, defect, timing, duplicates = duplicates) }
        },
        ObservabilityContract.PORT_ID to { defect, timing ->
            ObservabilityContract.run(ADAPTER) { observability(defect, timing) }
        },
    )

    /**
     * Broker im Speicher auf einer eigenen Uhr je Fall, mit der Umsetzung des Eingangs aus `blf-engine` als Mittel von
     * `MSG-CT-15`; [defect] gilt für Broker und Umsetzung.
     */
    fun broker(
        intake: MessageIntakePort,
        defect: EngineDefect?,
        timing: ContractTiming,
        duplicates: Boolean = false,
        perTarget: Boolean = false,
    ): MessagingSubject {
        val case = timing.onManualClock()
        val broker = MemoryBroker(intake, defect, duplicates, perTarget, case.clock)
        val pending = MemoryPendingIntake(defect)
        return MessagingSubject(
            publisher = broker,
            broker = broker,
            timing = case,
            onClose = {
                broker.close()
                pending.close()
            },
            pendingIntake = pending,
        )
    }

    /** Observability im Speicher auf einer eigenen Uhr je Fall. */
    fun observability(defect: EngineDefect?, timing: ContractTiming): ObservabilitySubject {
        val case = timing.onManualClock()
        val adapter = MemoryObservability(defect, case.clock)
        return ObservabilitySubject(
            port = adapter,
            receiver = adapter,
            bufferCapacity = MemoryObservability.CAPACITY,
            export = adapter::export,
            withCurrentContext = adapter::withCurrentContext,
            timing = case,
            onClose = adapter::close,
        )
    }

    /** Die Fixture-Kennungen je Port nach SPEC-454 Nr. 12, SPEC-429 Nr. 11 und SPEC-455 Nr. 7. */
    val expectedFixtures: Map<String, List<String>> = linkedMapOf(
        ProcessExecutionContract.PORT_ID to (1..6).map { "PRC-CT-%02d".format(it) },
        MessagingContract.PORT_ID to (1..15).map { "MSG-CT-%02d".format(it) },
        ObservabilityContract.PORT_ID to (1..4).map { "OBS-CT-%02d".format(it) },
    )
}
