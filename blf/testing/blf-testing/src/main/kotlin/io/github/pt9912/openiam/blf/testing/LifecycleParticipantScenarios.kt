package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IssuerKeyPolicy
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.PermittedTenants
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TokenKeyDeviation
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationObservation.Phase
import java.time.Duration
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList

internal val lifecycleParticipantCases = listOf(
    ContractCase("FLC-SC-13", ::bindsAndChecksConfiguration),
    ContractCase("FLC-SC-14", ::requiresBoundPort),
    ContractCase("FLC-SC-15", ::appliesRestoreAfterAudit),
    ContractCase("FLC-SC-16", ::appliesArchiveWithoutRestore),
    ContractCase("FLC-SC-17", ::stopsAtArchiveFailure),
    ContractCase("FLC-SC-18", ::recordsThePoliciesReadForThisAttempt),
    ContractCase("FLC-SC-19", ::doesNotAcknowledgeFailedAudit),
    ContractCase("FLC-SC-20", ::preventsLateWorkerStart),
    ContractCase("FLC-SC-21", ::acceptsNeutralParticipant),
    ContractCase("FLC-SC-22", ::closesAdmissionForStartedWorkers),
    ContractCase("FLC-SC-23", ::rejectsInvalidPoliciesDuringConfiguration),
)

private val initial = InitializationRequest()
private val restore = RestoreNotice("participant-restore", Instant.parse("2030-01-01T00:00:00Z"), mapOf(A.value to 4L))
private const val REQUIRED_PORT = "ParticipantStore"
private const val DEFAULT_BITS = 3000
private val deviating = IssuerKeyPolicy(
    "https://issuer-a.example", 3072, "DEC-2030-01", PermittedTenants.Only(setOf(A)),
)
private val standard = IssuerKeyPolicy("https://issuer-b.example", DEFAULT_BITS, null, PermittedTenants.All)

private enum class Action { REQUIRED, VALIDATE, POLICIES, STORED, RESTORE, RECORD, MARKS, ACKNOWLEDGE, START, STOP }

private data class Call(
    val participant: String,
    val action: Action,
    val state: LifecycleState,
    val tenantId: TenantId? = null,
    val restore: RestoreNotice? = null,
)

private class Participation(
    private val subject: LifecycleParticipationSubject,
) {
    val events = CopyOnWriteArrayList<Any>()

    init {
        subject.participation.observe { events += it }
    }

    fun participant(
        name: String,
        required: Set<String> = emptySet(),
        policies: () -> List<IssuerKeyPolicy> = { emptyList() },
        readMark: (TenantId) -> Unit = {},
    ): InitializationParticipant = object : InitializationParticipant {
        override fun requiredPorts(): Set<String> = required.also { call(Action.REQUIRED) }

        override fun validateConfiguration() = call(Action.VALIDATE)

        override fun checkStoredConfiguration() = call(Action.STORED)

        override fun applyRestore(restore: RestoreNotice, restoredTenants: Set<TenantId>) =
            call(Action.RESTORE, restore = restore)

        override fun recordInstallationSettings() = call(Action.RECORD)

        override fun applyArchivedMarks(tenantId: TenantId) {
            call(Action.MARKS, tenantId = tenantId)
            readMark(tenantId)
        }

        override fun issuerKeyPolicies(): List<IssuerKeyPolicy> = policies().also { call(Action.POLICIES) }

        override fun issuerKeyPoliciesRecorded() = call(Action.ACKNOWLEDGE)

        override fun startWorkers() = call(Action.START)

        override fun stopWorkers() = call(Action.STOP)

        private fun call(action: Action, tenantId: TenantId? = null, restore: RestoreNotice? = null) {
            events += Call(name, action, subject.port.state(), tenantId, restore)
        }
    }

    fun calls(action: Action): List<Call> = events.filterIsInstance<Call>().filter { it.action == action }

    fun precedes(first: Any, second: Any) {
        val before = events.indexOf(first)
        val after = events.indexOf(second)
        oracle(before >= 0 && after > before) { "erwartet [$first] vor [$second], beobachtet: $events" }
    }
}

private fun bindsAndChecksConfiguration(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    participation.configureArchive(true, listOf(A, B))
    participation.bind(
        listOf(trace.participant("first", setOf(REQUIRED_PORT)), trace.participant("second")), setOf(REQUIRED_PORT),
    )
    oracle(trace.events.isEmpty() && port.state() == LifecycleState.CREATED) {
        "die Komposition initialisiert bereits beim Binden: ${trace.events}"
    }
    oracle(!participation.tryTakeWork()) { "vor initialize wurde Arbeit übernommen" }
    val report = port.initialize(initial)
    for (action in listOf(Action.REQUIRED, Action.VALIDATE, Action.STORED)) {
        oracle(trace.calls(action).map { it.participant } == listOf("first", "second")) {
            "$action folgt nicht der Bindungsreihenfolge: ${trace.events}"
        }
    }
    trace.precedes(trace.calls(Action.REQUIRED).first(), trace.calls(Action.VALIDATE).first())
    trace.precedes(trace.calls(Action.VALIDATE).last(), Phase.TYPES_REGISTERED)
    trace.precedes(Phase.PERSISTENCE_CHECKED, trace.calls(Action.STORED).first())
    trace.precedes(Phase.ARCHIVE_CHECKED, trace.calls(Action.STORED).first())
    oracle(trace.calls(Action.RESTORE).isEmpty()) { "Restore ohne Betreiberangabe" }
    val recorded = trace.events.toList()
    oracle(port.initialize(initial) == report && trace.events == recorded) {
        "derselbe Aufruf in READY wiederholt Teilnahme"
    }
}

private fun requiresBoundPort(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    participation.bind(listOf(trace.participant("required", setOf(REQUIRED_PORT))), emptySet())
    val failure = initializationFailure(this, initial, ErrorCode.PORT_NOT_CONFIGURED)
    oracle(failure.port == REQUIRED_PORT) { "fehlender Port: ${failure.port} statt $REQUIRED_PORT" }
    oracle(trace.events == trace.calls(Action.REQUIRED) && trace.events.size == 1) {
        "nach der Portprüfung kam ein weiterer Schritt: ${trace.events}"
    }
}

private fun appliesRestoreAfterAudit(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    participation.bind(listOf(trace.participant("first"), trace.participant("second")), emptySet())
    port.initialize(InitializationRequest(restore = restore))
    val restored = trace.calls(Action.RESTORE)
    oracle(restored.map { it.participant to it.restore } == listOf("first" to restore, "second" to restore)) {
        "Restore-Angabe oder Bindungsreihenfolge stimmt nicht: $restored"
    }
    val stored = trace.calls(Action.STORED)
    val settings = trace.calls(Action.RECORD)
    oracle(stored.size == 2 && settings.size == 2) { "Bestand oder Einstellungen fehlen: ${trace.events}" }
    trace.precedes(stored.last(), Phase.AUDIT_RESTORE_COMMITTED)
    trace.precedes(Phase.AUDIT_RESTORE_COMMITTED, restored.first())
    trace.precedes(restored.last(), settings.first())
    oracle(participation.readEffects().auditRestoreIds == setOf(restore.restoreId)) {
        "die Audit-Erfassung trägt die Restore-Kennung nicht"
    }
}

private fun appliesArchiveWithoutRestore(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    participation.configureArchive(true, listOf(A, B))
    participation.bind(listOf(trace.participant("marks")), emptySet())
    port.initialize(initial)
    val marks = trace.calls(Action.MARKS)
    oracle(marks.mapNotNull { it.tenantId }.toSet() == setOf(A, B) && marks.size == 2) {
        "Vermerke ohne Restore kamen nicht für beide Mandanten: $marks"
    }
    marks.forEach { trace.precedes(LifecycleParticipationObservation.DeletionApplied(it.tenantId!!), it) }
    oracle(participation.readEffects().replayedDeletionLogs == setOf(A, B)) {
        "der festgeschriebene Stand enthält die Wiedergabe für A und B nicht vollständig"
    }
}

private fun stopsAtArchiveFailure(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    var fail = true
    participation.configureArchive(true, listOf(A, B))
    participation.bind(listOf(trace.participant("marks", policies = { listOf(deviating) }, readMark = {
        if (fail) throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE, tenantId = it)
    })), emptySet())
    val request = InitializationRequest(restore = restore)
    initializationFailure(this, request, ErrorCode.ARCHIVE_UNAVAILABLE)
    oracle(Phase.AUDIT_VERIFIED !in trace.events && trace.calls(Action.START).isEmpty() &&
        trace.calls(Action.ACKNOWLEDGE).isEmpty()) { "Ablagefehler ließ spätere Schritte zu: ${trace.events}" }
    fail = false
    trace.events.clear()
    port.initialize(request)
    oracle(port.state() == LifecycleState.READY && trace.calls(Action.MARKS).size == 2 &&
        Phase.AUDIT_VERIFIED in trace.events) { "erneuter Versuch endet nicht nach beiden Mandanten in READY" }
}

private fun recordsThePoliciesReadForThisAttempt(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    var reads = 0
    participation.configureArchive(false, listOf(A, B))
    participation.bind(listOf(trace.participant("deviation", policies = {
        reads += 1
        listOf(if (reads == 1) deviating else deviating.copy(minBits = 4096))
    }), trace.participant("standard", policies = { listOf(standard) })), emptySet())
    val report = port.initialize(initial)
    oracle(trace.calls(Action.POLICIES).map { it.participant } == listOf("deviation", "standard")) {
        "Aussteller werden je Versuch nicht genau einmal gelesen: ${trace.events}"
    }
    trace.precedes(trace.calls(Action.POLICIES).last(), Phase.TYPES_REGISTERED)
    trace.precedes(trace.calls(Action.POLICIES).last(), Phase.PERSISTENCE_CHECKED)
    oracle(trace.calls(Action.MARKS).isEmpty()) { "bei abgeschalteter Ablage wurden Vermerke gelesen" }
    val settings = LifecycleParticipationObservation.IssuerSettingsCommitted(listOf(deviating, standard))
    val recorded = trace.events.filterIsInstance<LifecycleParticipationObservation.IssuerDeviationAudited>()
    oracle(recorded.size == 2 && recorded.map { it.tenantId }.toSet() == setOf(A, null) &&
        recorded.all { it.issuer == deviating.issuer && it.minBits == deviating.minBits &&
            it.justification == deviating.justification }) { "Audit erfasst eine andere Abweichung: $recorded" }
    val persisted = participation.readEffects()
    val sameAudit = persisted.issuerAudit.size == recorded.size && persisted.issuerAudit.toSet() == recorded.toSet()
    oracle(persisted.issuerDeviations == listOf(deviating) && sameAudit) {
        "Erfassung und Audit stehen nicht im festgeschriebenen Stand: $persisted"
    }
    val expected = TokenKeyDeviation(deviating.issuer, deviating.minBits, DEFAULT_BITS, deviating.justification!!)
    oracle(report.tokenKeyDeviations == listOf(expected)) { "Bericht erfasst eine andere Abweichung: $report" }
    val acknowledged = trace.calls(Action.ACKNOWLEDGE)
    oracle(acknowledged == listOf(Call("deviation", Action.ACKNOWLEDGE, LifecycleState.READY))) {
        "Quittierung fehlt, kommt vor READY oder geht an falschen Teilnehmer: $acknowledged"
    }
    recorded.forEach {
        trace.precedes(settings, it)
        trace.precedes(it, acknowledged.single())
    }
}

private fun doesNotAcknowledgeFailedAudit(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    participation.bind(listOf(trace.participant("issuer", policies = { listOf(deviating) })), emptySet())
    participation.failNextIssuerAudit()
    initializationFailure(this, initial, ErrorCode.PERSISTENCE_UNAVAILABLE)
    oracle(trace.calls(Action.ACKNOWLEDGE).isEmpty() && trace.calls(Action.START).isEmpty() &&
        !participation.tryTakeWork()) { "fehlendes Audit erlaubt Quittierung oder Arbeitsaufnahme: ${trace.events}" }
    trace.events.clear()
    port.initialize(initial)
    oracle(trace.calls(Action.POLICIES).size == 1 && trace.calls(Action.ACKNOWLEDGE).size == 1) {
        "Wiederholung liest oder quittiert nicht erneut: ${trace.events}"
    }
}

private fun preventsLateWorkerStart(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    participation.bind(listOf(trace.participant("worker")), emptySet())
    val start = participation.holdBeforeStartSignal()
    val stop = participation.holdBeforeStopSignal()
    val initializing = Background(timing) { port.initialize(initial) }
    try {
        oracle(awaitTrue(timing) { start.reached }) { "Initialisierung erreicht den Haltepunkt vor Start nicht" }
        oracle(port.state() == LifecycleState.READY && trace.calls(Action.START).isEmpty() &&
            !participation.tryTakeWork()) {
            "vor dem Startsignal ist bereits Arbeitsaufnahme möglich oder READY fehlt"
        }
        fixture.leaveWorkOpen(2)
        val shutting = Background(timing) { port.shutdown(Duration.ZERO) }
        oracle(awaitTrue(timing) { stop.reached }) { "Abschalten erreicht den Haltepunkt vor Stopp nicht" }
        oracle(port.state() == LifecycleState.SHUTTING_DOWN && !participation.tryTakeWork()) {
            "der Übergang nach SHUTTING_DOWN sperrt keine neue Arbeit"
        }
        start.release()
        initializing.result()
        oracle(trace.calls(Action.START).isEmpty()) { "nach SHUTTING_DOWN wurde das Startsignal übermittelt" }
        oracle(!participation.tryTakeWork()) { "ein ausstehendes Startsignal öffnet die gesperrte Aufnahme erneut" }
        stop.release()
        oracle(shutting.result().unfinished == 2 && port.state() == LifecycleState.CLOSED) {
            "Abschalten zählt bereits übernommene Arbeit nicht bis CLOSED"
        }
        oracle(trace.calls(Action.STOP) == listOf(Call("worker", Action.STOP, LifecycleState.SHUTTING_DOWN))) {
            "Stoppsignal fehlt oder kommt außerhalb SHUTTING_DOWN: ${trace.events}"
        }
    } finally {
        start.release()
        stop.release()
    }
}

private fun acceptsNeutralParticipant(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    val neutral = object : InitializationParticipant {}
    oracle(neutral.requiredPorts().isEmpty() && neutral.issuerKeyPolicies().isEmpty()) {
        "Standardmethoden liefern Anforderungen oder Aussteller"
    }
    participation.bind(listOf(neutral, trace.participant("worker")), emptySet())
    oracle(port.initialize(initial).tokenKeyDeviations.isEmpty()) { "neutraler Teilnehmer erzeugt Abweichungen" }
    oracle(trace.calls(Action.START) == listOf(Call("worker", Action.START, LifecycleState.READY))) {
        "Startsignal kommt nicht genau einmal in READY: ${trace.events}"
    }
    oracle(participation.tryTakeWork()) { "wirksames Startsignal erlaubt in READY keine Arbeitsaufnahme" }
    oracle(port.shutdown(Duration.ZERO).unfinished == 1) { "bereits übernommene Arbeit fehlt im Abschlussbericht" }
}

private fun closesAdmissionForStartedWorkers(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    participation.bind(listOf(trace.participant("worker")), emptySet())
    port.initialize(initial)
    oracle(participation.tryTakeWork()) { "nach Freigabe wurde keine Arbeit übernommen" }
    val hold = participation.holdBeforeStopSignal()
    val shutting = Background(timing) { port.shutdown(Duration.ZERO) }
    try {
        oracle(awaitTrue(timing) { hold.reached }) { "Abschalten erreicht den Haltepunkt vor Stopp nicht" }
        oracle(port.state() == LifecycleState.SHUTTING_DOWN && !participation.tryTakeWork()) {
            "ein gestarteter Worker übernimmt Arbeit nach dem Übergang nach SHUTTING_DOWN"
        }
    } finally {
        hold.release()
    }
    oracle(shutting.result().unfinished == 1) { "die zuvor übernommene Arbeit fehlt im Abschlussbericht" }
}

private fun rejectsInvalidPoliciesDuringConfiguration(subject: LifecycleParticipationSubject) = with(subject) {
    val trace = Participation(this)
    val invalidSize = deviating.copy(minBits = 2047)
    val missingReason = deviating.copy(justification = null)
    var configuration = invalidSize
    participation.bind(listOf(trace.participant("issuer", policies = { listOf(configuration) })), emptySet())
    val configurationActions = setOf(Action.REQUIRED, Action.VALIDATE, Action.POLICIES)
    for ((invalid, parameter) in listOf(invalidSize to "rsaMinBits", missingReason to "rsaMinBitsJustification")) {
        configuration = invalid
        val error = initializationFailure(this, initial, ErrorCode.OIDC_CONFIGURATION_INVALID)
        oracle(error.parameter == parameter && trace.calls(Action.POLICIES).size == 1) {
            "ungültige Ausstellerangaben: erwartet $parameter nach einmaligem Lesen, bekam ${error.parameter}"
        }
        oracle(trace.events.all { it is Call && it.action in configurationActions }) {
            "ungültige Ausstellerangaben erreichen eine spätere Phase: ${trace.events}"
        }
        trace.events.clear()
    }
    configuration = deviating
    val report = port.initialize(initial)
    oracle(port.state() == LifecycleState.READY && trace.calls(Action.POLICIES).size == 1 &&
        report.tokenKeyDeviations.singleOrNull()?.value == configuration.minBits) {
        "der neue Versuch verwendet die korrigierten Ausstellerangaben nicht: $report"
    }
}

private fun initializationFailure(
    subject: LifecycleParticipationSubject,
    request: InitializationRequest,
    code: ErrorCode,
): InitializationFailed {
    val failure = runCatching { subject.port.initialize(request) }.exceptionOrNull()
    oracle(failure is InitializationFailed && failure.code == code) { "erwartet $code statt $failure" }
    oracle(subject.port.state() == LifecycleState.CREATED) { "$code lässt den Zustand nicht auf CREATED zurückkehren" }
    expectCode(ErrorCode.NOT_INITIALIZED, "Aufruf nach $code") { subject.fixture.probe() }
    return failure as InitializationFailed
}
