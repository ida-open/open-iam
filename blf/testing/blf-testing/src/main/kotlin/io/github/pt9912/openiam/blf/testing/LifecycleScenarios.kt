package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BrokerConsumers
import io.github.pt9912.openiam.blf.api.DeliveryReturn
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FrameworkLifecycle
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Duration
import java.time.Instant

/** Ein angehaltener Schritt der Initialisierung (SPEC-087: Haltepunkt); [reached] ist wahr, sobald sie dort steht. */
interface InitializationHold {
    val reached: Boolean

    /** Lässt die Initialisierung weiterlaufen. */
    fun release()
}

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: ein Aufruf eines anderen Driving Ports, die
 * Fehlerinjektion der Initialisierung, offene Arbeit beim Abschalten und der Haltepunkt.
 */
interface LifecycleFixture {
    /**
     * Ein Aufruf eines anderen Driving Ports (etwa `ObjectQueryPort.get`): Er endet mit `NOT_INITIALIZED`, solange
     * `state` nicht `READY` ist, und wirkt danach ohne Fehler.
     */
    fun probe()

    /** Die nächste Initialisierung scheitert mit [failure]; die folgende gelingt wieder. */
    fun failNextInitialization(failure: InitializationFailed)

    /** [count] Einheiten Arbeit bleiben beim Abschalten offen (SPEC-428 Nr. 7). */
    fun leaveWorkOpen(count: Int)

    /** Hält die nächste Initialisierung in einem Schritt an, bis [InitializationHold.release] ruft. */
    fun holdNextInitialization(): InitializationHold
}

/** Aufbau der Szenarien von `FrameworkLifecycle`: der Driving Port und die Fixture dahinter. */
class LifecycleSubject(
    val port: FrameworkLifecycle,
    val fixture: LifecycleFixture,
    val timing: ContractTiming = ContractTiming(),
)

/**
 * Szenarien des Driving Ports `FrameworkLifecycle` (SPEC-428 Nr. 1, Nr. 2, Nr. 4, Nr. 5, Nr. 7), soweit sie am Port
 * sichtbar sind; `portId` [PORT_ID]. Die Fixture-Kennung `FLC-SC-nn` zählt die Szenarien des Abschnitts.
 */
object LifecycleScenarios {
    const val PORT_ID = "framework-lifecycle"
    private const val SEEN = "ohne die Schritte nach Nr. 3, Restore, Abbruch zwischen Schritten, Abschalten beim Start"
    private val started = Instant.parse("2030-01-01T00:00:00Z")
    private val initial = InitializationRequest()
    private val other = InitializationRequest(deliveryReturn = DeliveryReturn("DEC-2030-01"))

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> LifecycleSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("FLC-SC-01", SEEN, ::refusesBeforeInitialize),
        ContractCase("FLC-SC-02", SEEN, ::initializesOnce),
        ContractCase("FLC-SC-03", SEEN, ::refusesAnotherRequestAfterReady),
        ContractCase("FLC-SC-04", SEEN, ::failsBackToCreated),
        ContractCase("FLC-SC-05", SEEN, ::shutsDownAndCountsUnfinishedWork),
        ContractCase("FLC-SC-06", SEEN, ::shutsDownWithoutOpenWork),
        ContractCase("FLC-SC-07", SEEN, ::refusesAnInitializationDuringInitializing),
        ContractCase("FLC-SC-08", SEEN, ::reportsTheRequest),
    )

    private fun LifecycleSubject.expectNotInitialized(what: String) =
        expectCode(ErrorCode.NOT_INITIALIZED, what) { fixture.probe() }

    private fun LifecycleSubject.expectState(expected: LifecycleState, what: String) {
        val actual = port.state()
        oracle(actual == expected) { "$what: state ist $actual statt $expected" }
    }

    private fun LifecycleSubject.expectStateInvalid(what: String, request: InitializationRequest) =
        expectCode(ErrorCode.INITIALIZATION_STATE_INVALID, what) { port.initialize(request) }

    /** Vor `initialize` ist `state` `CREATED`, und jeder andere Driving Port ist `NOT_INITIALIZED`. */
    private fun refusesBeforeInitialize(subject: LifecycleSubject) = with(subject) {
        expectState(LifecycleState.CREATED, "vor initialize")
        expectNotInitialized("ein Aufruf eines anderen Ports vor initialize")
    }

    /** `initialize` bringt `READY`; der zweite Aufruf mit derselben Anfrage liefert den ersten Bericht. */
    private fun initializesOnce(subject: LifecycleSubject) = with(subject) {
        val report = port.initialize(initial)
        expectState(LifecycleState.READY, "nach initialize")
        fixture.probe()
        oracle(report.restoreId == null && report.brokerConsumers == null) {
            "der Bericht ohne Angabe nennt restoreId oder brokerConsumers"
        }
        val again = port.initialize(initial)
        oracle(again == report) { "der zweite Aufruf liefert nicht den ersten Bericht: $again statt $report" }
        expectState(LifecycleState.READY, "nach dem zweiten initialize")
    }

    /** Nach `READY` ist eine andere Anfrage `INITIALIZATION_STATE_INVALID`; der Zustand bleibt `READY`. */
    private fun refusesAnotherRequestAfterReady(subject: LifecycleSubject) = with(subject) {
        port.initialize(initial)
        expectStateInvalid("initialize mit anderer Anfrage nach READY", other)
        expectState(LifecycleState.READY, "nach der abgewiesenen Anfrage")
        fixture.probe()
    }

    /** Ein Fehler nennt Code und Gegenstand, lässt `CREATED`; dieselbe Komposition ruft erneut und gelingt. */
    private fun failsBackToCreated(subject: LifecycleSubject) = with(subject) {
        val failures = listOf(
            InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "UnitOfWork"),
            InitializationFailed(
                ErrorCode.MESSAGING_CONFIGURATION_INVALID, parameter = "retention", target = "orders",
                tenantId = TenantId("contract-a"),
            ),
        )
        for (failure in failures) {
            fixture.failNextInitialization(failure)
            val thrown = runCatching { port.initialize(initial) }.exceptionOrNull()
            oracle(thrown is InitializationFailed) { "initialize endet mit $thrown statt InitializationFailed" }
            val seen = thrown as InitializationFailed
            oracle(seen.code == failure.code && seen.port == failure.port && seen.parameter == failure.parameter) {
                "InitializationFailed nennt Code, Port oder Parameter nicht: " +
                    "${seen.code}, ${seen.port}, ${seen.parameter}"
            }
            oracle(seen.target == failure.target && seen.tenantId == failure.tenantId) {
                "InitializationFailed nennt Ziel oder Mandanten nicht: ${seen.target} ${seen.tenantId}"
            }
            expectState(LifecycleState.CREATED, "nach dem Fehler ${failure.code}")
            expectNotInitialized("ein Aufruf eines anderen Ports nach dem Fehler ${failure.code}")
        }
        port.initialize(initial)
        expectState(LifecycleState.READY, "nach dem erneuten Aufruf")
        fixture.probe()
    }

    /** `shutdown` zählt die offene Arbeit in `unfinished`, setzt `CLOSED`; ein weiterer Aufruf wirkt nicht. */
    private fun shutsDownAndCountsUnfinishedWork(subject: LifecycleSubject) = with(subject) {
        port.initialize(initial)
        fixture.leaveWorkOpen(2)
        val report = port.shutdown(Duration.ofSeconds(5))
        oracle(report.unfinished == 2) { "shutdown zählt ${report.unfinished} offene Einheiten statt 2" }
        expectState(LifecycleState.CLOSED, "nach shutdown")
        expectNotInitialized("ein Aufruf eines anderen Ports nach shutdown")
        port.shutdown()
        expectState(LifecycleState.CLOSED, "nach dem zweiten shutdown")
        expectStateInvalid("initialize nach CLOSED", initial)
        expectState(LifecycleState.CLOSED, "nach initialize in CLOSED")
    }

    /** Ohne offene Arbeit ist `unfinished` 0, auch ohne Frist. */
    private fun shutsDownWithoutOpenWork(subject: LifecycleSubject) = with(subject) {
        port.initialize(initial)
        val report = port.shutdown()
        oracle(report.unfinished == 0) { "shutdown ohne offene Arbeit zählt ${report.unfinished} Einheiten" }
        expectState(LifecycleState.CLOSED, "nach shutdown")
    }

    /** Ein Aufruf während `INITIALIZING` ist `INITIALIZATION_STATE_INVALID`; die erste endet `READY`. */
    private fun refusesAnInitializationDuringInitializing(subject: LifecycleSubject) = with(subject) {
        val hold = fixture.holdNextInitialization()
        val first = Background(timing) { port.initialize(initial) }
        oracle(awaitTrue(timing) { hold.reached }) { "die Initialisierung erreicht den Haltepunkt nicht" }
        try {
            expectState(LifecycleState.INITIALIZING, "am Haltepunkt")
            expectStateInvalid("initialize während INITIALIZING", initial)
            expectNotInitialized("ein Aufruf eines anderen Ports während INITIALIZING")
        } finally {
            hold.release()
        }
        first.result()
        expectState(LifecycleState.READY, "nach der Fortsetzung")
        fixture.probe()
    }

    /** Der Bericht nennt `restoreId` und die erklärten Verbraucher der Anfrage. */
    private fun reportsTheRequest(subject: LifecycleSubject) = with(subject) {
        val restore = RestoreNotice("restore-1", started, mapOf("contract-a" to 3L), installationSequence = 7L)
        val request = InitializationRequest(restore = restore, brokerConsumers = BrokerConsumers(listOf("c1", "c2")))
        val report = port.initialize(request)
        oracle(report.restoreId == "restore-1") { "der Bericht nennt restoreId ${report.restoreId} statt restore-1" }
        oracle(report.brokerConsumers == listOf("c1", "c2")) {
            "der Bericht nennt brokerConsumers ${report.brokerConsumers} statt [c1, c2]"
        }
    }
}
