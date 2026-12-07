package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.FrameworkLifecycle
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.IssuerKeyPolicy
import io.github.pt9912.openiam.blf.api.TenantId

/** Beobachtbare Anschlüsse der Initialisierung an Typregistrierung und gebundene Verträge. */
sealed interface LifecycleParticipationObservation {
    enum class Phase : LifecycleParticipationObservation {
        TYPES_REGISTERED, PERSISTENCE_CHECKED, ARCHIVE_CHECKED, AUDIT_RESTORE_COMMITTED, AUDIT_VERIFIED,
    }

    /** Das Löschprotokoll des Mandanten ist angewendet. */
    data class DeletionApplied(val tenantId: TenantId) : LifecycleParticipationObservation

    /** Die Ausstellerangaben dieses Versuchs sind festgeschrieben. */
    data class IssuerSettingsCommitted(val policies: List<IssuerKeyPolicy>) : LifecycleParticipationObservation

    /** Die Abweichung ist auditiert; ohne Mandant betrifft der Beleg die Installation. */
    data class IssuerDeviationAudited(
        val tenantId: TenantId?,
        val issuer: String,
        val minBits: Int,
        val justification: String,
    ) : LifecycleParticipationObservation
}

/** Festgeschriebene Effekte hinter den beobachteten Anschlüssen. */
data class LifecycleParticipationEffects(
    val auditRestoreIds: Set<String>,
    val replayedDeletionLogs: Set<TenantId>,
    val issuerDeviations: List<IssuerKeyPolicy>,
    val issuerAudit: List<LifecycleParticipationObservation.IssuerDeviationAudited>,
)

/** Mittel für die Teilnahmeszenarien am Driving Port (SPEC-428 Nr. 1 und 3 bis 7). */
interface LifecycleParticipationFixture {
    /** Bindet in der angegebenen Reihenfolge und stellt die benannten Ports zusätzlich zum Grundaufbau bereit. */
    fun bind(participants: List<InitializationParticipant>, availablePorts: Set<String>)

    /** Stellt die Mandanten und eine gültig konfigurierte, ein- oder ausgeschaltete Ablage bereit. */
    fun configureArchive(enabled: Boolean, tenants: List<TenantId>)

    /** Beobachtet die Anschlüsse ab der Bindung über die gebundenen Verträge. */
    fun observe(listener: (LifecycleParticipationObservation) -> Unit)

    /** Liest den festgeschriebenen Stand an Audit, Ablage und dem Speicher der Ausstellerabweichungen. */
    fun readEffects(): LifecycleParticipationEffects

    /** Lässt den nächsten Audit-Schreibschritt einer Ausstellerabweichung mit `PERSISTENCE_UNAVAILABLE` enden. */
    fun failNextIssuerAudit()

    /** Hält vor der Übermittlung des nächsten Startsignals an. */
    fun holdBeforeStartSignal(): InitializationHold

    /** Hält nach dem Übergang nach `SHUTTING_DOWN` vor dem nächsten Stoppsignal an. */
    fun holdBeforeStopSignal(): InitializationHold

    /** Bietet dem Worker fällige Arbeit an. Wahr bedeutet, dass er eine neue Einheit übernommen hat. */
    fun tryTakeWork(): Boolean
}

/** Frischer Aufbau für die vollständigen Szenarien des Lebenszyklus einschließlich Teilnahme. */
class LifecycleParticipationSubject(
    val port: FrameworkLifecycle,
    val fixture: LifecycleFixture,
    val participation: LifecycleParticipationFixture,
    val timing: ContractTiming = ContractTiming(),
) {
    internal fun baseline() = LifecycleSubject(port, fixture, timing)
}
