package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.provisioning.api.ConnectorDescriptor

/** Bericht der Fälle und Nachweis des Connectors. Ohne lesbaren Deskriptor fehlen Kontext und Nachweis. */
class ConnectorContractRun(val report: ContractReport, val evidence: ConnectorEvidence?)

/**
 * Vertragsfälle des Ports `TargetConnector` (SPEC-682 Nr. 2): `PTC-CT-01`, `02`, `04` bis `07`, `12`, `19`, `22` und
 * `38`. Jeder Fall läuft mit frischem Aufbau aus der Fabrik des Aufrufers, jede Prüfung an eigenen Objekten; eine
 * gescheiterte hält die übrigen nicht auf. Die Aufbauten können dasselbe Ziel nutzen, das seine Objekte behält: Eine
 * Folge von Abweisungen setzt ihre Objekte dann erneut, statt neue anzulegen. Die Fabrik selbst darf den Bestand der
 * Klassen nicht mit jedem Aufbau vergrößern. Ein Ausgang trägt zu einer Ausnahme ihre Stelle, nicht ihren Text.
 */
object TargetConnectorContract {
    const val PORT_ID = "target-connector"

    private const val WITHOUT_FIELD_CHANGES = "ohne Setzen, Ändern und Entfernen je Feld"
    private const val WITHOUT_DESCRIPTION = "ohne Vergleich mit einer beigelegten Beschreibung"

    private class Case(val fixtureId: String, val remark: String? = null, val body: ConnectorCase.() -> Unit)

    private val cases = listOf(
        Case("PTC-CT-01", WITHOUT_FIELD_CHANGES) {
            operations()
            fields()
            emptyMembers()
        },
        Case("PTC-CT-02") { undescribedOperations() },
        Case("PTC-CT-04") { inventory() },
        Case("PTC-CT-05") { credentials() },
        Case("PTC-CT-06", WITHOUT_DESCRIPTION) { identity() },
        Case("PTC-CT-07") { evidenceContext() },
        Case("PTC-CT-12") { namedMembers() },
        Case("PTC-CT-19") { keptValues() },
        Case("PTC-CT-22") { creationBesideExisting() },
        Case("PTC-CT-38") { describedContent() },
    )

    fun run(adapterId: String, setup: ConnectorContractSetup, factory: () -> ConnectorSubject): ConnectorContractRun {
        val run = ConnectorRun(setup)
        val rows = cases.map { case -> case to run.observe(case.fixtureId, factory, case.body) }
        val report = ContractReport(rows.map { (case, found) -> caseOf(adapterId, case.fixtureId, found, case.remark) })
        val evidence = run.context?.let { context ->
            ConnectorEvidence(context, EvidenceGuarantees.UNPROVEN, rows.flatMap { it.second })
        }
        return ConnectorContractRun(report, evidence)
    }
}

/** Ein Lauf aller Fälle; [context] ist der des ersten gelesenen Deskriptors. */
internal class ConnectorRun(private val setup: ConnectorContractSetup) {
    var context: EvidenceContext? = null
        private set

    private fun contextOf(descriptor: ConnectorDescriptor) = EvidenceContext(
        descriptor.connectorId, descriptor.connectorVersion,
        setup.targetProduct, setup.targetProductVersion, setup.configurationDigest,
    )

    fun observe(fixtureId: String, factory: () -> ConnectorSubject, body: ConnectorCase.() -> Unit): List<EvidenceRow> {
        fun unbuilt(reason: String) = unobservable(fixtureId, emptyList(), reason)
        val subject = try {
            factory()
        } catch (failure: Throwable) {
            return unbuilt("Fabrik des Aufbaus: ${placeOf(failure)}")
        }
        val started = reachable(subject)
        var rows = if (started) execute(fixtureId, subject, factory, body)
        else unbuilt(LOST_BEFORE)
        if (started && !reachable(subject)) {
            rows = unobservable(fixtureId, rows, LOST_AFTER)
        }
        try {
            subject.close()
        } catch (failure: Throwable) {
            rows = unobservable(fixtureId, rows, "Schließen des Aufbaus: ${placeOf(failure)}")
        }
        return rows
    }

    private fun execute(
        fixtureId: String,
        subject: ConnectorSubject,
        factory: () -> ConnectorSubject,
        body: ConnectorCase.() -> Unit,
    ): List<EvidenceRow> {
        val rows = ConnectorRows(setup.notApplicable)
        rows.subject(fixtureId) { caseAt(subject, rows, factory).body() }
        return rows.rows
    }

    private fun caseAt(subject: ConnectorSubject, rows: ConnectorRows, factory: () -> ConnectorSubject): ConnectorCase {
        val descriptor = portCall("descriptor") { subject.connector.descriptor() }
        val current = contextOf(descriptor)
        val first = context ?: current.also { context = it }
        val session = meansCall("session") { subject.target.session() }
        return ConnectorCase(subject, setup, rows, descriptor, session, current, first) { body ->
            another(factory) { caseAt(it, rows, factory).body() }
        }
    }

    /**
     * Führt [body] an einem weiteren Aufbau aus. Machen Probe oder Schließen ihn nicht beobachtbar, ist die Zeile
     * `ERROR`; eine gescheiterte bleibt `FAIL` und nennt es (SPEC-087).
     */
    private fun another(factory: () -> ConnectorSubject, body: (ConnectorSubject) -> Unit) {
        val subject = observed("Fabrik des Aufbaus", factory)
        val started = reachable(subject)
        val failure = if (started) runCatching { body(subject) }.exceptionOrNull() else null
        val lost = listOfNotNull(
            if (!started) LOST_BEFORE else LOST_AFTER.takeUnless { reachable(subject) },
            runCatching { subject.close() }.exceptionOrNull()?.let { "Schließen des Aufbaus: ${placeOf(it)}" },
        ).joinToString(" · ")
        if (lost.isEmpty()) {
            if (failure != null) throw failure
            return
        }
        val failed = failure is CheckFailed || failure is ConnectorCallFailed && !failure.unobservable
        if (failed) throw CheckFailed("${failure?.message} · $lost")
        throw SetupIncomplete(lost)
    }

    private fun reachable(subject: ConnectorSubject): Boolean = runCatching { subject.reachable() }.getOrDefault(false)

    private companion object {
        const val LOST_BEFORE = "Testinstanz vor dem Fall nicht erreichbar"
        const val LOST_AFTER = "Testinstanz nach dem Fall nicht erreichbar"
    }
}
