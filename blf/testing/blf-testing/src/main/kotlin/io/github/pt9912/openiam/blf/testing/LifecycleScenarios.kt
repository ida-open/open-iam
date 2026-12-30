package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerConsumers
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.DeliveryReturn
import io.github.pt9912.openiam.blf.api.DurabilityReport
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.FrameworkLifecycle
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationReport
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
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

    /** Der wiederhergestellte Mandantensatz, dessen Ketten die Initialisierung mit `RestoreNotice` prüft. */
    fun restoredTenants(tenants: List<TenantId>)

    /**
     * Ändert ein aufbewahrtes Ereignis der Kette von [tenantId] (`null`: der Installation) im wiederhergestellten Stand
     * so, dass die Prüfoperation `HASH_MISMATCH` meldet (SPEC-222 Nr. 4 e)).
     */
    fun tamperChain(tenantId: TenantId?)

    /** Der Schlüsselbestand der Kette von [tenantId] (`null`: der Installation) ist nicht geladen (SPEC-222 Nr. 3). */
    fun leaveKeysUnloaded(tenantId: TenantId?)
}

/**
 * Konfigurationsmittel für die beobachtbare Prüfung von Ablage und Verbrauchern durch `initialize`
 * (SPEC-428 Nr. 3 a), SPEC-411 Nr. 10, SPEC-492 Nr. 8).
 */
interface LifecycleConfigurationFixture : LifecycleFixture {
    /** Schaltet die Ablage mit der angegebenen Begründung ab oder bindet sie mit [enabled] wieder an. */
    fun configureArchive(enabled: Boolean, justification: String?)

    /** Bindet einen Broker mit Standard-Dauerhaftigkeit und den angemeldeten Verbrauchern; `null` löst die Bindung. */
    fun configureBrokerConsumers(registered: Set<String>?)
}

/** Aufbau der Szenarien von `FrameworkLifecycle`: der Driving Port und die Fixture dahinter. */
class LifecycleSubject(
    val port: FrameworkLifecycle,
    val fixture: LifecycleFixture,
    val timing: ContractTiming = ContractTiming(),
)

/**
 * Szenarien des Driving Ports `FrameworkLifecycle` (SPEC-428 Nr. 1, Nr. 2, Nr. 4, Nr. 5, Nr. 7), soweit sie am Port
 * sichtbar sind; `portId` [PORT_ID] und Kennungen `FLC-SC-nn` (SPEC-428 Nr. 9).
 */
object LifecycleScenarios {
    const val PORT_ID = "framework-lifecycle"
    private const val SEEN = "ohne die Schritte nach Nr. 3, die Restore-Erfassung, die Logeinträge zu Befunden, " +
        "Abbruch zwischen Schritten, Abschalten beim Start"
    private val started = Instant.parse("2030-01-01T00:00:00Z")
    private val initial = InitializationRequest()
    private val other = InitializationRequest(deliveryReturn = DeliveryReturn("DEC-2030-01"))

    /** Führt die Basisszenarien gegen [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> LifecycleSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    /** Führt den vollständigen Katalog gegen [adapterId] aus, je Fall mit einem frischen Aufbau aus [factory]. */
    fun runWithParticipants(adapterId: String, factory: () -> LifecycleParticipationSubject): ContractReport =
        run(adapterId) { factory().baseline() } + runCases(PORT_ID, adapterId, factory, lifecycleParticipantCases)

    private val scenarios = listOf(
        ContractCase("FLC-SC-01", SEEN, ::refusesBeforeInitialize),
        ContractCase("FLC-SC-02", SEEN, ::initializesOnce),
        ContractCase("FLC-SC-03", SEEN, ::refusesAnotherRequestAfterReady),
        ContractCase("FLC-SC-04", ::configurationCoverage, ::failsBackToCreated),
        ContractCase("FLC-SC-05", SEEN, ::shutsDownAndCountsUnfinishedWork),
        ContractCase("FLC-SC-06", SEEN, ::shutsDownWithoutOpenWork),
        ContractCase("FLC-SC-07", SEEN, ::refusesAnInitializationDuringInitializing),
        ContractCase("FLC-SC-08", ::restoreReportCoverage, ::reportsTheRequest),
        ContractCase("FLC-SC-09", SEEN, ::verifiesEveryChainOfTheRestoredSet),
        ContractCase("FLC-SC-10", SEEN, ::reportsAFindingOfATenantWithoutFailing),
        ContractCase("FLC-SC-11", SEEN, ::reportsAFindingOfTheInstallationWithoutFailing),
        ContractCase("FLC-SC-12", SEEN, ::reportsAChainWithoutLoadedKeysAsNotExecuted),
    )

    private fun LifecycleSubject.expectNotInitialized(what: String) =
        expectCode(ErrorCode.NOT_INITIALIZED, what) { fixture.probe() }

    private fun LifecycleSubject.expectState(expected: LifecycleState, what: String) {
        val actual = port.state()
        oracle(actual == expected) { "$what: state ist $actual statt $expected" }
    }

    private fun LifecycleSubject.expectStateInvalid(what: String, request: InitializationRequest) {
        val failure = attemptWithException(what) { port.initialize(request) }.exceptionOrNull()
        oracle(failure is BlfException && failure.code == ErrorCode.INITIALIZATION_STATE_INVALID &&
            failure !is InitializationFailed) {
            "$what liefert $failure statt INITIALIZATION_STATE_INVALID als Zustandsfehler"
        }
    }

    private fun configurationCoverage(subject: LifecycleSubject): String =
        if (subject.fixture is LifecycleConfigurationFixture) SEEN
        else "$SEEN; die Konfiguration der Ablage und der Verbraucher wurde nicht übergeben"

    /** Vor `initialize` ist `state` `CREATED`, und jeder andere Driving Port ist `NOT_INITIALIZED`. */
    private fun refusesBeforeInitialize(subject: LifecycleSubject) = with(subject) {
        expectState(LifecycleState.CREATED, "vor initialize")
        expectNotInitialized("ein Aufruf eines anderen Ports vor initialize")
    }

    /** `initialize` bringt `READY`; der zweite Aufruf mit derselben Anfrage liefert den ersten Bericht. */
    private fun initializesOnce(subject: LifecycleSubject) = with(subject) {
        (fixture as? LifecycleConfigurationFixture)?.configureBrokerConsumers(null)
        val report = port.initialize(initial)
        expectState(LifecycleState.READY, "nach initialize")
        fixture.probe()
        oracle(report.restoreId == null && report.brokerConsumers == null) {
            "der Bericht ohne Angabe nennt restoreId oder brokerConsumers"
        }
        oracle(report.auditVerification == null) { "der Bericht ohne RestoreNotice nennt auditVerification" }
        oracle(report.deliveryReturn == null) { "der Bericht ohne beantragte Rückkehr nennt deliveryReturn" }
        if (fixture is LifecycleConfigurationFixture) {
            oracle(report.brokerDurability == null) { "der Bericht ohne Messaging-Adapter nennt brokerDurability" }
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
        val configuration = fixture as? LifecycleConfigurationFixture
        configuration?.configureBrokerConsumers(null)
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
        if (configuration == null) port.initialize(initial) else checksConfiguration(configuration)
        expectState(LifecycleState.READY, "nach dem erneuten Aufruf")
        fixture.probe()
    }

    private fun LifecycleSubject.checksConfiguration(configuration: LifecycleConfigurationFixture) {
        for (invalid in listOf(null, "", "x".repeat(129), "mit Abstand", "ä")) {
            configuration.configureArchive(enabled = false, justification = invalid)
            expectConfigurationFailure(
                initial, ErrorCode.ARCHIVE_CONFIGURATION_INVALID, "archive.disabledJustification",
            )
        }
        configuration.configureArchive(enabled = true, justification = "x")
        expectConfigurationFailure(initial, ErrorCode.ARCHIVE_CONFIGURATION_INVALID, "archive.disabledJustification")
        configuration.configureBrokerConsumers(setOf("registered"))
        val invalidConsumer = InitializationRequest(brokerConsumers = BrokerConsumers(listOf("different")))
        configuration.configureArchive(enabled = false, justification = "x")
        expectConfigurationFailure(invalidConsumer, ErrorCode.EVENT_CONFIGURATION_INVALID, "brokerConsumers")
        val justification = "aZ9._:/-".repeat(16)
        configuration.configureArchive(enabled = false, justification = justification)
        expectConfigurationFailure(invalidConsumer, ErrorCode.EVENT_CONFIGURATION_INVALID, "brokerConsumers")
        val valid = InitializationRequest(brokerConsumers = BrokerConsumers(listOf("registered")))
        val report = port.initialize(valid)
        oracle(report.archive == ArchiveReport.Disabled(justification) && report.pendingArchiveEntries >= 0L) {
            "der Bericht nennt die Abschaltung der Ablage oder den Zähler ihrer ausstehenden Einträge nicht"
        }
        oracle(report.brokerDurability == DurabilityReport.Required && report.brokerConsumers == listOf("registered")) {
            "der Bericht nennt Standard-Dauerhaftigkeit und erklärten Verbraucher des Brokers nicht"
        }
    }

    private fun LifecycleSubject.expectConfigurationFailure(
        request: InitializationRequest,
        code: ErrorCode,
        parameter: String,
    ) {
        val failure = attemptWithException("initialize mit ungültiger Konfiguration $parameter") {
            port.initialize(request)
        }.exceptionOrNull()
        oracle(failure is InitializationFailed && failure.code == code && failure.parameter == parameter) {
            "initialize meldet $failure statt InitializationFailed mit $code und Parameter $parameter"
        }
        expectState(LifecycleState.CREATED, "nach dem Konfigurationsfehler $code")
        expectNotInitialized("ein Aufruf eines anderen Ports nach dem Fehler $code")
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

    private fun restoreReportCoverage(subject: LifecycleSubject): String =
        if (subject.fixture is LifecycleConfigurationFixture) SEEN
        else "$SEEN; die Erklärung ohne gebundenen Broker wurde nicht geprüft"

    /** Der Bericht nennt `restoreId` und lässt die Erklärung ohne gebundenen Broker aus. */
    private fun reportsTheRequest(subject: LifecycleSubject) = with(subject) {
        val upper = TenantId("Z-Audit")
        val lower = TenantId("a-Audit")
        val restore = RestoreNotice("restore-1", started, mapOf(lower.value to 3L), installationSequence = 7L)
        fixture.restoredTenants(listOf(lower, upper))
        val configuration = fixture as? LifecycleConfigurationFixture
        configuration?.configureBrokerConsumers(null)
        val consumers = configuration?.let { BrokerConsumers(listOf("c1", "c2")) }
        val report = port.initialize(InitializationRequest(restore = restore, brokerConsumers = consumers))
        oracle(report.restoreId == "restore-1") { "der Bericht nennt restoreId ${report.restoreId} statt restore-1" }
        if (configuration != null) {
            oracle(report.brokerConsumers == null) { "der Bericht nennt Verbraucher ohne gebundenen Broker" }
        }
        val chainOrder = verificationsOf(report).keys.toList()
        oracle(chainOrder == listOf(upper, lower, null)) {
            "auditVerification ordnet Mandantenkennungen nach ihrer UTF-8-Bytefolge vor der Installation"
        }
    }

    private fun LifecycleSubject.verificationsOf(report: InitializationReport): Map<TenantId?, ChainVerification> {
        val list = report.auditVerification
            ?: throw ContractViolation("der Bericht mit RestoreNotice nennt keine auditVerification")
        oracle(list.map { it.tenantId }.toSet().size == list.size) {
            "auditVerification nennt eine Kette mehrfach: ${list.map { it.tenantId }}"
        }
        return list.associateBy { it.tenantId }
    }

    /**
     * Mit `RestoreNotice` nennt der Bericht je Mandant des wiederhergestellten Mandantensatzes eine Prüfung, auch für
     * einen Mandanten ohne Angabe in `lastKnownSequences`, und eine für die Installation, auch ohne
     * `installationSequence` (SPEC-482 Nr. 5); eine unversehrte Kette trägt keinen Befund `MANIPULATION`, wohl aber
     * `RESTORE_GAP` (`NOTICE`), den die Lücke des Restore ausweist (SPEC-222 Nr. 5).
     */
    private fun verifiesEveryChainOfTheRestoredSet(subject: LifecycleSubject) = with(subject) {
        val notice = RestoreNotice("restore-2", started, mapOf(A.value to 3L))
        fixture.restoredTenants(listOf(A, B))
        val report = port.initialize(InitializationRequest(restore = notice))
        val byTenant = verificationsOf(report)
        oracle(byTenant.keys == setOf(A, B, null)) {
            "auditVerification nennt die Ketten ${byTenant.keys}, erwartet A, B und die Installation"
        }
        byTenant.keys.forEach { expectIntact(byTenant, it) }
    }

    /** Ein Befund `MANIPULATION` in der Kette von A lässt die Initialisierung nicht scheitern und steht bei A. */
    private fun reportsAFindingOfATenantWithoutFailing(subject: LifecycleSubject) = with(subject) {
        fixture.restoredTenants(listOf(A, B))
        fixture.tamperChain(A)
        val report = port.initialize(InitializationRequest(restore = RestoreNotice("restore-3", started, emptyMap())))
        expectState(LifecycleState.READY, "nach einem Befund der Prüfung")
        val byTenant = verificationsOf(report)
        expectManipulation(byTenant.getValue(A), "A")
        expectIntact(byTenant, B)
        expectIntact(byTenant, null)
    }

    /** Ein Befund `MANIPULATION` in der Kette der Installation ebenso; die Ketten der Mandanten bleiben unberührt. */
    private fun reportsAFindingOfTheInstallationWithoutFailing(subject: LifecycleSubject) = with(subject) {
        fixture.restoredTenants(listOf(A))
        fixture.tamperChain(null)
        val report = port.initialize(InitializationRequest(restore = RestoreNotice("restore-4", started, emptyMap())))
        expectState(LifecycleState.READY, "nach einem Befund der Prüfung der Installation")
        val byTenant = verificationsOf(report)
        expectManipulation(byTenant.getValue(null), "der Installation")
        expectIntact(byTenant, A)
    }

    private fun nameOf(tenantId: TenantId?) = tenantId?.value ?: "die Installation"

    private fun expectManipulation(verification: ChainVerification, name: String) {
        val codes = verification.findings.map { it.code to it.severity }
        oracle(verification.result == VerificationResult.FINDINGS) {
            "die Prüfung von $name ist ${verification.result}"
        }
        oracle((FindingCode.HASH_MISMATCH to FindingSeverity.MANIPULATION) in codes) {
            "die Prüfung von $name nennt die Befunde $codes ohne HASH_MISMATCH als MANIPULATION"
        }
    }

    private fun expectIntact(byTenant: Map<TenantId?, ChainVerification>, tenantId: TenantId?) {
        val verification = byTenant[tenantId]
            ?: throw ContractViolation("auditVerification nennt ${nameOf(tenantId)} nicht")
        val manipulation = verification.findings.filter { it.severity == FindingSeverity.MANIPULATION }
        oracle(verification.result != VerificationResult.NOT_EXECUTED && manipulation.isEmpty()) {
            "die Prüfung von ${nameOf(tenantId)} ist ${verification.result} mit den Befunden $manipulation"
        }
    }

    /**
     * Eine Kette, deren Schlüsselbestand nicht geladen ist, ist `NOT_EXECUTED` ohne Befund und weitere Felder; die
     * Initialisierung wird `READY`, die übrigen Ketten bleiben unberührt (SPEC-222 Nr. 4 g), SPEC-482 Nr. 5).
     */
    private fun reportsAChainWithoutLoadedKeysAsNotExecuted(subject: LifecycleSubject) = with(subject) {
        fixture.restoredTenants(listOf(A, B))
        fixture.leaveKeysUnloaded(A)
        fixture.leaveKeysUnloaded(null)
        val report = port.initialize(InitializationRequest(restore = RestoreNotice("restore-5", started, emptyMap())))
        expectState(LifecycleState.READY, "nach NOT_EXECUTED")
        val byTenant = verificationsOf(report)
        for (tenantId in listOf(A, null)) {
            val verification = byTenant[tenantId]
                ?: throw ContractViolation("auditVerification nennt ${nameOf(tenantId)} nicht")
            oracle(verification == ChainVerification(tenantId, VerificationResult.NOT_EXECUTED)) {
                "die Prüfung von ${nameOf(tenantId)} ist $verification statt NOT_EXECUTED ohne weitere Felder"
            }
        }
        expectIntact(byTenant, B)
    }
}
