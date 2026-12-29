package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWork.AUDIT_CHECKPOINT
import io.github.pt9912.openiam.blf.api.BackgroundWork.EVENT_PROCESSING
import io.github.pt9912.openiam.blf.api.BackgroundWork.CLEANUP
import io.github.pt9912.openiam.blf.api.BackgroundWork.EVENT_DELIVERY
import io.github.pt9912.openiam.blf.api.BackgroundWork.ISSUER_REJECTION_SUMMARY
import io.github.pt9912.openiam.blf.api.BackgroundWork.PROCESS_ABORT
import io.github.pt9912.openiam.blf.api.BackgroundWork.PROCESS_CLEANUP
import io.github.pt9912.openiam.blf.api.BackgroundWork.PROCESS_STEP
import io.github.pt9912.openiam.blf.api.BackgroundWork.PROCESS_WAKE
import io.github.pt9912.openiam.blf.api.BackgroundWork.PSEUDONYMIZATION_RUN
import io.github.pt9912.openiam.blf.api.BackgroundWork.RECALCULATION
import io.github.pt9912.openiam.blf.api.BackgroundWork.RECALCULATION_CATCHUP
import io.github.pt9912.openiam.blf.api.BackgroundWork.RULE_ACTIVATION
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope

/** Eine bearbeitete Einheit: im Kontext von [tenantId] bearbeitet, gehörig zu [ownerTenantId] (SPEC-486 Nr. 1 a)). */
data class ProcessedUnit(val tenantId: TenantId, val ownerTenantId: TenantId, val unitId: String)

/** Ein angehaltener Aufruf von `runDue` (SPEC-087: Haltepunkt); [reached] ist wahr, sobald er dort steht. */
interface ProcessingHold {
    val reached: Boolean

    /** Lässt den Aufruf weiterlaufen. */
    fun release()
}

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: Mandanten, fällige Einheiten, Ausfall eines
 * Mandanten, Haltepunkt und Zustand der Initialisierung. [ownedWork] ist die Arbeit, die die Umsetzung nach der Spalte
 * „Umsetzung“ von SPEC-486 führt; jede andere weist sie ab.
 */
interface BackgroundWorkFixture {
    val ownedWork: Set<BackgroundWork>

    /** Zahl der Einheiten einer Gruppe: so viele bearbeitet ein Aufruf höchstens (SPEC-486 Nr. 1). */
    fun groupSize(work: BackgroundWork): Int

    /** Legt den Mandanten in [state] an oder setzt seinen Zustand. In `DELETION_PENDING` fehlt `erasureStartedAt`. */
    fun tenant(tenantId: TenantId, state: TenantState)

    /**
     * Legt [count] fällige Einheiten der Arbeit [work] im Mandanten an. Für [PSEUDONYMIZATION_RUN] sind dies Läufe
     * (SPEC-486 Nr. 4 a)).
     */
    fun makeDue(work: BackgroundWork, tenantId: TenantId, count: Int)

    /** Zahl der Einheiten der Arbeit [work] im Mandanten, die noch fällig sind. */
    fun due(work: BackgroundWork, tenantId: TenantId): Int

    /** Die bearbeiteten Einheiten der Arbeit [work] in der Reihenfolge, in der sie bearbeitet wurden. */
    fun processed(work: BackgroundWork): List<ProcessedUnit>

    /**
     * Hält den nächsten Aufruf von `runDue` für [work] an, nachdem er seine Gruppe übernommen hat und bevor er sie
     * abschließt, bis [ProcessingHold.release] ruft.
     */
    fun holdNextProcessing(work: BackgroundWork): ProcessingHold

    /** Stellt die Initialisierung auf `READY` (wahr) oder davor (falsch). */
    fun setReady(ready: Boolean)

    /** Macht die Datenhaltung des Mandanten nicht erreichbar oder wieder erreichbar (SPEC-087: Fehlerinjektion). */
    fun setUnavailable(tenantId: TenantId, unavailable: Boolean)

    /** Scheitert in der fälligen Gruppe dieses Mandanten mit [failure] (SPEC-486 Nr. 4). */
    fun failGroup(tenantId: TenantId, failure: RuntimeException)
}

/**
 * Zusätzliche Mittel für eine Umsetzung, die [ISSUER_REJECTION_SUMMARY] führt. Die Zählerzeilen im Bestand der
 * Installation sind fällig und tragen je eine eigene Kennung (SPEC-352 Nr. 7 g), SPEC-486 Nr. 1).
 */
interface IssuerRejectionSummaryFixture : BackgroundWorkFixture {
    /** Bereitet [count] fällige Zeilen vor und liefert deren Kennungen. */
    fun makeIssuerSummariesDue(count: Int): Set<String>

    /** Kennungen der noch fälligen Zeilen der Installation; Lesen ändert sie nicht. */
    fun dueIssuerSummaries(): Set<String>

    /** Die Kennungen der abgearbeiteten Zählerzeilen; mehrfache Bearbeitung erscheint mehrfach. */
    fun processedIssuerSummaries(): List<String>
}

/**
 * Zusätzliche Mittel für den fälligen Abgleich des Schlüsselbestands in [PSEUDONYMIZATION_RUN] (SPEC-486 Nr. 4 a)).
 * Der Test löst den Abgleich über [BackgroundWorkPort.runDue] aus.
 */
interface PseudonymKeyReconciliationFixture : BackgroundWorkFixture {
    /** Bereitet einen fälligen Abgleich im Mandanten unabhängig von den Läufen vor. */
    fun makeKeyReconciliationDue(tenantId: TenantId)

    /** Ob der vorbereitete Abgleich weiterhin fällig ist. */
    fun keyReconciliationDue(tenantId: TenantId): Boolean

    /** Zahl der seit dem Aufbau im Mandanten abgeschlossenen Abgleiche. */
    fun completedKeyReconciliations(tenantId: TenantId): Int
}
/** Eine Prüfung am Lauf liest den Endzustand aus dem Bestand unabhängig vom Aufruf der Formenlöschung. */
internal interface PseudonymRunCompletionFixture : PseudonymKeyReconciliationFixture {
    /** Abgeschlossene Läufe nach Mandant und vernichtetem Schlüssel aus dem Bestand der Umsetzung. */
    fun completedRuns(): List<ProcessedUnit>
}


/** Aufbau der Szenarien von `BackgroundWorkPort`: der Driving Port und die Fixture dahinter. */
class BackgroundWorkSubject(
    val port: BackgroundWorkPort,
    val fixture: BackgroundWorkFixture,
    val timing: ContractTiming = ContractTiming(),
)

/**
 * Szenarien des Driving Ports `BackgroundWorkPort` mit `portId` [PORT_ID] und Kennungen `BGW-SC-nn` (SPEC-486 Nr. 4).
 */
object BackgroundWorkScenarios {
    const val PORT_ID = "background-work"
    private const val SEEN = "Einheiten und Gruppengröße stellt die Fixture; die Wirkung der Arbeit bleibt ungeprüft"
    private const val SEEN_SUSPENDED = SEEN +
        "; ungeprüft bleibt das Ruhen von AUDIT_CHECKPOINT (SPEC-301 Nr. 6 a)) und die " +
        "Zustellung bei gesetztem erasureStartedAt (SPEC-301 Nr. 7 b))"

    /** [factory] liefert je Szenario einen frischen Aufbau der Installation ohne vorbereitete Mandanten. */
    fun run(adapterId: String, factory: () -> BackgroundWorkSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("BGW-SC-01", ::coverage, ::nothingDue),
        ContractCase("BGW-SC-02", ::coverage, ::oneGroupWithRest),
        ContractCase("BGW-SC-03", { subject: BackgroundWorkSubject ->
            tenantCoverage(subject, "$SEEN; parallele Aufrufe werden im Mandanten geprüft")
        }, ::twoConcurrentCalls),
        ContractCase("BGW-SC-04", ::suspensionCoverage, ::suspendedTenant),
        ContractCase("BGW-SC-05", ::coverage, ::foreignWorkAndScope),
        ContractCase("BGW-SC-06", ::tenantCoverage, ::allTenants),
        ContractCase("BGW-SC-07", ::tenantCoverage, ::failingTenantInAllTenants),
        ContractCase("BGW-SC-08", ::coverage, ::beforeReady),
        ContractCase("BGW-SC-09", ::tenantCoverage, ::unknownTenant),
    )

    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val C = TenantId("contract-c")
    private val D = TenantId("contract-d")
    private val unknown = TenantId("contract-unknown")
    private val nothing = WorkResult(0, false)

    /**
     * Arbeit, die im gesperrten Mandanten ruht (SPEC-301 Nr. 6 a)): Neuberechnung, Prozesse, Verarbeitung wartender
     * Instanzen (SPEC-492 Nr. 5), Pseudonymisierung.
     */
    private val resting = setOf(
        RECALCULATION, RECALCULATION_CATCHUP, RULE_ACTIVATION, EVENT_PROCESSING, PROCESS_STEP, PROCESS_WAKE,
        PROCESS_ABORT, PSEUDONYMIZATION_RUN,
    )

    /** Arbeit, die im gesperrten Mandanten weiterläuft (SPEC-301 Nr. 6 a)): Zustellung, Entfernen. */
    private val continuing = setOf(EVENT_DELIVERY, CLEANUP, PROCESS_CLEANUP)
    private const val NO_TENANT_WORK = "Keine Mandantenarbeit in dieser Umsetzung"

    private fun BackgroundWorkSubject.onlyInstallation() = fixture.ownedWork == setOf(ISSUER_REJECTION_SUMMARY)

    private fun tenantCoverage(subject: BackgroundWorkSubject) = tenantCoverage(subject, SEEN)

    private fun tenantCoverage(subject: BackgroundWorkSubject, note: String) =
        if (subject.onlyInstallation()) NO_TENANT_WORK else coverage(subject, note)

    private fun coverage(subject: BackgroundWorkSubject) = coverage(subject, SEEN)

    private fun coverage(subject: BackgroundWorkSubject, note: String): String? {
        val fixture = subject.fixture
        if (fixture !is PseudonymRunCompletionFixture || fixture.ownedWork != setOf(PSEUDONYMIZATION_RUN)) return note
        oracle(fixture.groupSize(PSEUDONYMIZATION_RUN) == 1) { "je Mandant ist eine Gruppe fällig" }
        val attempted = fixture.processed(PSEUDONYMIZATION_RUN).groupingBy { it }.eachCount()
        val completed = fixture.completedRuns().groupingBy { it }.eachCount()
        oracle(attempted == completed) { "Formenlöschung $attempted und abgeschlossene Läufe $completed weichen ab" }
        return null
    }


    private fun suspensionCoverage(subject: BackgroundWorkSubject): String? =
        if (subject.onlyInstallation()) {
            NO_TENANT_WORK
        } else if (PSEUDONYMIZATION_RUN in subject.fixture.ownedWork &&
            subject.fixture !is PseudonymKeyReconciliationFixture
        ) {
            "$SEEN_SUSPENDED; der getrennt fällige Schlüsselabgleich bleibt ungeprüft (SPEC-486 Nr. 4 a))"
        } else {
            coverage(subject, SEEN_SUSPENDED)
        }

    private fun BackgroundWorkSubject.tenantWork() =
        fixture.ownedWork.filter { it != ISSUER_REJECTION_SUMMARY }.sortedBy { it.ordinal }

    private fun BackgroundWorkSubject.issuerSummaries(): IssuerRejectionSummaryFixture? {
        if (ISSUER_REJECTION_SUMMARY !in fixture.ownedWork) return null
        oracle(fixture is IssuerRejectionSummaryFixture) {
            "die Fixture für fällige Zählerzeilen der Installation fehlt"
        }
        return fixture as IssuerRejectionSummaryFixture
    }

    private fun BackgroundWorkSubject.runIssuerSummaries() =
        port.runDue(ISSUER_REJECTION_SUMMARY, WorkScope.Installation)

    private fun BackgroundWorkSubject.setUp(vararg tenants: Pair<TenantId, TenantState>) =
        tenants.forEach { (id, state) -> fixture.tenant(id, state) }

    private fun BackgroundWorkSubject.tenantRun(work: BackgroundWork, tenantId: TenantId) =
        port.runDue(work, WorkScope.Tenant(tenantId))

    /** Ohne Fälliges ist das Ergebnis (0, falsch), für Mandantenarbeit und für die installationsweite Sammelarbeit. */
    private fun nothingDue(subject: BackgroundWorkSubject) = with(subject) {
        issuerSummaries()?.let { installation ->
            val result = runIssuerSummaries()
            oracle(result == nothing) { "ISSUER_REJECTION_SUMMARY ohne Fälliges liefert $result statt $nothing" }
            oracle(installation.dueIssuerSummaries().isEmpty() && installation.processedIssuerSummaries().isEmpty()) {
                "ohne Fälliges wurde eine Zeile angelegt oder bearbeitet"
            }
        }
        if (!onlyInstallation()) setUp(A to TenantState.ACTIVE, B to TenantState.ACTIVE)
        for (work in tenantWork()) {
            val single = tenantRun(work, A)
            oracle(single == nothing) { "runDue($work, TENANT) ohne Fälliges liefert $single statt (0, falsch)" }
            val all = port.runDue(work, WorkScope.AllTenants)
            oracle(all == nothing) { "runDue($work, ALL_TENANTS) ohne Fälliges liefert $all statt (0, falsch)" }
        }
        oracle(tenantWork().all { fixture.processed(it).isEmpty() }) {
            "ein Aufruf ohne Fälliges bearbeitet eine Einheit"
        }

    }

    /**
     * Bei genau einer Gruppe fällig ist `more` falsch; bei einer Einheit mehr bearbeitet der Aufruf genau die Gruppe,
     * `more` ist wahr, und der nächste Aufruf bearbeitet den Rest. Eine Einheit des Mandanten B bleibt unberührt.
     */
    private fun oneGroupWithRest(subject: BackgroundWorkSubject) = with(subject) {
        issuerSummaries()?.let { checkIssuerGroups(it) }
        if (!onlyInstallation()) setUp(A to TenantState.ACTIVE, B to TenantState.ACTIVE)
        for (work in tenantWork()) {
            val size = fixture.groupSize(work)
            fixture.makeDue(work, A, size)
            fixture.makeDue(work, B, 1)
            val exact = tenantRun(work, A)
            oracle(exact == WorkResult(size, false)) {
                "runDue($work) bei genau einer Gruppe ($size) fällig liefert $exact statt ($size, falsch)"
            }
            fixture.makeDue(work, A, size + 1)
            val first = tenantRun(work, A)
            oracle(first == WorkResult(size, true)) {
                "runDue($work) bei einer Gruppe und einer Einheit mehr liefert $first statt ($size, wahr)"
            }
            val rest = tenantRun(work, A)
            oracle(rest == WorkResult(1, false)) { "runDue($work) für den Rest liefert $rest statt (1, falsch)" }
            oracle(fixture.due(work, B) == 1) { "runDue($work, TENANT(A)) bearbeitet eine Einheit des Mandanten B" }
        }
    }

    private fun BackgroundWorkSubject.checkIssuerGroups(installation: IssuerRejectionSummaryFixture) {
        val size = installation.groupSize(ISSUER_REJECTION_SUMMARY)
        oracle(size in 1 until Int.MAX_VALUE) { "die Fixture meldet eine ungültige Gruppengröße: $size" }
        val exact = installation.makeIssuerSummariesDue(size)
        val processedExact = checkIssuerGroup(installation, exact, 0, WorkResult(size, false))
        val withRest = installation.makeIssuerSummariesDue(size + 1)
        val first = checkIssuerGroup(installation, withRest, processedExact.size, WorkResult(size, true))
        checkIssuerGroup(installation, withRest - first.toSet(), processedExact.size + first.size, WorkResult(1, false))
    }

    private fun BackgroundWorkSubject.checkIssuerGroup(
        installation: IssuerRejectionSummaryFixture,
        due: Set<String>,
        since: Int,
        expected: WorkResult,
    ): List<String> {
        oracle(due.size >= expected.processed && (due.size > expected.processed) == expected.more &&
            installation.dueIssuerSummaries() == due) {
            "der Aufbau meldet die fälligen Zählerzeilen der Installation nicht"
        }
        val result = runIssuerSummaries()
        oracle(result == expected) { "ISSUER_REJECTION_SUMMARY liefert $result statt $expected" }
        val processed = installation.processedIssuerSummaries().drop(since)
        oracle(processed.size == expected.processed && processed.toSet().size == processed.size &&
            due.containsAll(processed) && installation.dueIssuerSummaries() == due - processed.toSet()) {
            "bearbeitete oder noch fällige Zählerzeilen passen nicht zur erwarteten Gruppe"
        }
        return processed
    }

    /**
     * Zwei Aufrufe auf dieselbe Gruppe, der zweite, während der erste die Gruppe hält, wirken je Einheit einmal: Die
     * Summe von `processed` ist die Größe der Gruppe, keine Einheit steht zweimal unter den bearbeiteten, keine ist
     * fällig geblieben.
     */
    private fun twoConcurrentCalls(subject: BackgroundWorkSubject) = with(subject) {
        if (!onlyInstallation()) setUp(A to TenantState.ACTIVE)
        for (work in tenantWork()) {
            val size = fixture.groupSize(work)
            fixture.makeDue(work, A, size)
            val hold = fixture.holdNextProcessing(work)
            val first = Background(timing) { tenantRun(work, A) }
            oracle(awaitTrue(timing) { hold.reached }) { "der erste Aufruf von $work erreicht den Haltepunkt nicht" }
            val second = try {
                tenantRun(work, A)
            } finally {
                hold.release()
            }
            val sum = first.result().processed + second.processed
            oracle(sum == size) { "zwei überlappende Aufrufe von $work bearbeiten $sum Einheiten statt $size" }
            val units = fixture.processed(work).map { it.unitId }
            oracle(units.size == units.toSet().size) {
                "zwei überlappende Aufrufe von $work bearbeiten eine Einheit doppelt"
            }
            oracle(fixture.due(work, A) == 0) { "nach zwei überlappenden Aufrufen von $work ist noch Arbeit fällig" }
        }
    }

    /**
     * Gesperrter Mandant (`SUSPENDED` und `DELETION_PENDING`, SPEC-301 Nr. 6 a)): Je geführter Arbeit, die ruht,
     * ist das Ergebnis `WorkResult(0, false)`. Ein getrennt fälliger Schlüsselabgleich zählt als eine bearbeitete
     * Einheit; die Läufe ruhen weiter. Nach der Entsperrung wirkt der erhaltene Auftrag. Die Zustellung bestätigter
     * Ereignisse und das Entfernen abgelaufener Zeilen laufen weiter.
     */
    private fun suspendedTenant(subject: BackgroundWorkSubject) = with(subject) {
        for (state in listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            for (work in tenantWork()) {
                fixture.tenant(A, state)
                when (work) {
                    in resting -> restsInSuspendedTenant(work, state)
                    in continuing -> {
                        fixture.makeDue(work, A, 1)
                        oracle(tenantRun(work, A).processed == 1) { "$work ruht im Mandanten in $state" }
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun BackgroundWorkSubject.restsInSuspendedTenant(work: BackgroundWork, state: TenantState) {
        fixture.makeDue(work, A, 1)
        val resting = tenantRun(work, A)
        oracle(resting == nothing) { "$work im Zustand $state liefert $resting statt $nothing" }
        val all = port.runDue(work, WorkScope.AllTenants)
        oracle(all == nothing) { "$work mit ALL_TENANTS im Zustand $state liefert $all statt $nothing" }
        oracle(fixture.due(work, A) == 1) { "der Auftrag von $work im Zustand $state ist nicht geblieben" }
        if (work == PSEUDONYMIZATION_RUN) verifyKeyReconciliation(state)
        fixture.tenant(A, TenantState.ACTIVE)
        oracle(tenantRun(work, A).processed == 1) {
            "der Auftrag von $work aus dem Zustand $state wird nach der Entsperrung nicht bearbeitet"
        }
    }

    private fun BackgroundWorkSubject.verifyKeyReconciliation(state: TenantState) {
        val keys = fixture as? PseudonymKeyReconciliationFixture ?: return
        val before = keys.completedKeyReconciliations(A)
        val processedRuns = fixture.processed(PSEUDONYMIZATION_RUN)
        keys.makeKeyReconciliationDue(A)
        oracle(keys.keyReconciliationDue(A) && keys.completedKeyReconciliations(A) == before) {
            "der Aufbau meldet keinen getrennt fälligen Schlüsselabgleich im Zustand $state"
        }
        val result = tenantRun(PSEUDONYMIZATION_RUN, A)
        oracle(result == WorkResult(1, false)) {
            "Schlüsselabgleich im Zustand $state liefert $result statt (1, falsch)"
        }
        oracle(!keys.keyReconciliationDue(A) && keys.completedKeyReconciliations(A) == before + 1) {
            "runDue hat den fälligen Schlüsselabgleich im Zustand $state nicht genau einmal bearbeitet"
        }
        oracle(fixture.due(PSEUDONYMIZATION_RUN, A) == 1 && fixture.processed(PSEUDONYMIZATION_RUN) == processedRuns) {
            "der Schlüsselabgleich im Zustand $state hat einen ruhenden Lauf verändert"
        }
    }

    /** Die Arbeit der Umsetzung, die im gesperrten Mandanten ruht bei einer Umsetzung mit Mandantenarbeit. */
    private fun BackgroundWorkSubject.restingWork(): BackgroundWork {
        val work = tenantWork().firstOrNull { it in resting }
        oracle(work != null) { "die Umsetzung führt keine Arbeit, die im gesperrten Mandanten ruht" }
        return work!!
    }

    /**
     * Fremde Arbeit und fremder Geltungsraum: Arbeit, die die Umsetzung nicht führt, und `INSTALLATION` für eine Arbeit
     * ohne diesen Geltungsraum sind `SCHEMA_VALIDATION_FAILED`. Die Sammelarbeit ist allein für `INSTALLATION`
     * zulässig; ein Prüfpunkt kann auch im Mandanten entstehen.
     */
    private fun foreignWorkAndScope(subject: BackgroundWorkSubject) = with(subject) {
        if (!onlyInstallation()) setUp(A to TenantState.ACTIVE)
        val foreign = BackgroundWork.entries.filter { it !in fixture.ownedWork }
        oracle(foreign.isNotEmpty()) { "die Umsetzung führt jede Arbeit: kein Fall für fremde Arbeit" }
        for (work in foreign) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "runDue($work, TENANT) einer fremden Arbeit") {
                tenantRun(work, A)
            }
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "runDue($work, ALL_TENANTS) einer fremden Arbeit") {
                port.runDue(work, WorkScope.AllTenants)
            }
            if (work == ISSUER_REJECTION_SUMMARY) {
                expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "ISSUER_REJECTION_SUMMARY einer fremden Umsetzung") {
                    runIssuerSummaries()
                }
            }
        }
        for (work in tenantWork().filter { it != AUDIT_CHECKPOINT }) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "runDue($work, INSTALLATION)") {
                port.runDue(work, WorkScope.Installation)
            }
        }
        if (AUDIT_CHECKPOINT in fixture.ownedWork) {
            val result = port.runDue(AUDIT_CHECKPOINT, WorkScope.Installation)
            oracle(result == nothing) { "runDue(AUDIT_CHECKPOINT, INSTALLATION) ohne Fälliges liefert $result" }
        }
        issuerSummaries()?.let { rejectsIssuerTenantScopes(it) }
        oracle(BackgroundWork.entries.filter { it != ISSUER_REJECTION_SUMMARY }.all {
            fixture.processed(it).isEmpty()
        }) {
            "ein abgewiesener Aufruf bearbeitet eine Einheit"
        }
    }

    private fun BackgroundWorkSubject.rejectsIssuerTenantScopes(installation: IssuerRejectionSummaryFixture) {
        val due = installation.makeIssuerSummariesDue(1)
        oracle(due.size == 1 && installation.dueIssuerSummaries() == due) { "die Zählerzeile fehlt im Aufbau" }
        for (scope in listOf(WorkScope.Tenant(A), WorkScope.AllTenants)) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "ISSUER_REJECTION_SUMMARY mit $scope") {
                port.runDue(ISSUER_REJECTION_SUMMARY, scope)
            }
            oracle(installation.dueIssuerSummaries() == due && installation.processedIssuerSummaries().isEmpty()) {
                "der abgewiesene Aufruf mit $scope verändert den Bestand der Installation"
            }
        }
    }

    /**
     * `ALL_TENANTS` mit mehreren Mandanten, darunter ein gesperrter und ein gelöschter: in aufsteigender Reihenfolge
     * der Kennung je Mandant höchstens eine Gruppe im Kontext des eigenen Mandanten; `processed` ist die Summe,
     * `more` wahr, wenn bei einem Mandanten mehr fällig ist; der gesperrte ruht, der gelöschte bleibt unberührt.
     */
    private fun allTenants(subject: BackgroundWorkSubject) = with(subject) {
        if (onlyInstallation()) return@with
        val work = restingWork()
        val size = fixture.groupSize(work)
        setUp(D to TenantState.ACTIVE, C to TenantState.DELETED, B to TenantState.SUSPENDED, A to TenantState.ACTIVE)
        fixture.makeDue(work, D, 1)
        fixture.makeDue(work, C, 1)
        fixture.makeDue(work, B, 1)
        fixture.makeDue(work, A, size + 1)
        val result = port.runDue(work, WorkScope.AllTenants)
        oracle(result == WorkResult(size + 1, true)) {
            "ALL_TENANTS liefert $result statt (${size + 1}, wahr): eine Gruppe von A und die Einheit von D"
        }
        val units = fixture.processed(work)
        oracle(units.all { it.tenantId == it.ownerTenantId }) { "ALL_TENANTS vermischt Mandanten: $units" }
        val order = units.map { it.tenantId }
        oracle(order == List(size) { A } + D) { "ALL_TENANTS bearbeitet nicht erst die Gruppe von A, dann D: $order" }
        val rests = listOf(A, B, C).map { fixture.due(work, it) }
        oracle(rests == listOf(1, 1, 1)) { "ALL_TENANTS lässt die Reste von A, B und C nicht stehen: $rests" }
    }

    /**
     * Scheitert ein Mandant mit `PERSISTENCE_UNAVAILABLE`, bearbeitet der Aufruf die übrigen und endet danach mit
     * diesem Code (SPEC-486 Nr. 1 b)); die Einheit des ausgefallenen Mandanten bleibt.
     */
    private fun failingTenantInAllTenants(subject: BackgroundWorkSubject) = with(subject) {
        if (onlyInstallation()) return@with
        val work = tenantWork().first()
        setUp(C to TenantState.ACTIVE, B to TenantState.ACTIVE, A to TenantState.ACTIVE)
        listOf(A, B, C).forEach { fixture.makeDue(work, it, 1) }
        fixture.setUnavailable(B, true)
        expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "ALL_TENANTS mit einem ausgefallenen Mandanten") {
            port.runDue(work, WorkScope.AllTenants)
        }
        val owners = fixture.processed(work).map { it.ownerTenantId }
        oracle(owners == listOf(A, C)) { "ALL_TENANTS bearbeitet bei Ausfall von B nicht A und C: $owners" }
        oracle(fixture.due(work, B) == 1) { "die Einheit des ausgefallenen Mandanten ist nicht geblieben" }
        failureCodes(work)
    }

    /** Je Fehler endet jeder der beiden Bereiche mit dem Code des Ports (SPEC-486 Nr. 4). */
    private fun BackgroundWorkSubject.failureCodes(work: BackgroundWork) {
        val failures = listOf(
            BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE),
            BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE),
            IllegalStateException("Fehler in der Gruppe"),
        )
        for (failure in failures) {
            fixture.failGroup(B, failure)
            listOf(A, C).forEach { fixture.makeDue(work, it, 1) }
            for (scope in listOf(WorkScope.Tenant(B), WorkScope.AllTenants)) {
                expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "$work bei $scope und $failure") {
                    port.runDue(work, scope)
                }
                val due = listOf(A, B, C).map { fixture.due(work, it) }
                val rest = if (scope == WorkScope.AllTenants) 0 else 1
                oracle(due == listOf(rest, 1, rest)) { "$work bei $scope lässt $due Einheiten" }
            }
        }
    }

    /** Vor `READY` ist jeder Aufruf `NOT_INITIALIZED`, vor Mandant und Arbeit geprüft (SPEC-428 Nr. 2). */
    private fun beforeReady(subject: BackgroundWorkSubject) = with(subject) {
        if (onlyInstallation()) {
            val installation = checkNotNull(issuerSummaries())
            val due = installation.makeIssuerSummariesDue(1)
            fixture.setReady(false)
            expectCode(ErrorCode.NOT_INITIALIZED, "ISSUER_REJECTION_SUMMARY vor READY") { runIssuerSummaries() }
            expectCode(ErrorCode.NOT_INITIALIZED, "fremder Geltungsraum vor READY") {
                port.runDue(ISSUER_REJECTION_SUMMARY, WorkScope.AllTenants)
            }
            expectCode(ErrorCode.NOT_INITIALIZED, "fremde Arbeit vor READY") {
                port.runDue(AUDIT_CHECKPOINT, WorkScope.Installation)
            }
            oracle(due.size == 1 && installation.dueIssuerSummaries() == due &&
                installation.processedIssuerSummaries().isEmpty()) { "vor READY hat sich die Zählerzeile geändert" }
            fixture.setReady(true)
            checkIssuerGroup(installation, due, 0, WorkResult(1, false))
            return@with
        }
        val work = tenantWork().first()
        setUp(A to TenantState.ACTIVE)
        fixture.makeDue(work, A, 1)
        fixture.setReady(false)
        expectCode(ErrorCode.NOT_INITIALIZED, "runDue vor READY") { tenantRun(work, A) }
        expectCode(ErrorCode.NOT_INITIALIZED, "runDue für einen unbekannten Mandanten vor READY") {
            tenantRun(work, unknown)
        }
        BackgroundWork.entries.firstOrNull { it !in fixture.ownedWork }?.let { foreign ->
            expectCode(ErrorCode.NOT_INITIALIZED, "runDue einer fremden Arbeit vor READY") { tenantRun(foreign, A) }
        }
        oracle(fixture.processed(work).isEmpty() && fixture.due(work, A) == 1) { "runDue vor READY ändert den Zustand" }
        fixture.setReady(true)
        oracle(tenantRun(work, A).processed == 1) { "runDue nach READY bearbeitet die fällige Einheit nicht" }
    }

    /** Ein Mandant, den das Framework nicht führt oder der `DELETED` ist, ist `TENANT_UNKNOWN`. */
    private fun unknownTenant(subject: BackgroundWorkSubject) = with(subject) {
        if (onlyInstallation()) return@with
        val work = tenantWork().first()
        setUp(C to TenantState.DELETED)
        fixture.makeDue(work, C, 1)
        expectCode(ErrorCode.TENANT_UNKNOWN, "runDue für einen unbekannten Mandanten") { tenantRun(work, unknown) }
        expectCode(ErrorCode.TENANT_UNKNOWN, "runDue für einen gelöschten Mandanten") { tenantRun(work, C) }
        oracle(fixture.processed(work).isEmpty()) { "runDue für einen unbekannten Mandanten bearbeitet eine Einheit" }
    }
}
