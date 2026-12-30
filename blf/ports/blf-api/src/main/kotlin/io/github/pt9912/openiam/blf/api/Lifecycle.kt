package io.github.pt9912.openiam.blf.api

import java.time.Duration
import java.time.Instant

/** Zustand des Frameworks (SPEC-428 Nr. 1). Solange er nicht `READY` ist, ist jeder andere Port `NOT_INITIALIZED`. */
enum class LifecycleState { CREATED, INITIALIZING, READY, SHUTTING_DOWN, CLOSED }

/**
 * Angabe des Betreibers, dass die Datenhaltung zurückgesetzt wurde (SPEC-428 Nr. 6): [restoreId] besteht aus 1 bis 64
 * Zeichen `[A-Za-z0-9_-]`, [restoredAt] liegt in den Jahren 1970 bis 9999 (UTC).
 * [lastKnownSequences] ordnet der textuellen `tenantId` die letzte bekannte `sequence` ihrer Kette zu.
 * Die Sequenz der Installationskette steht in [installationSequence]. Jede Nummer liegt von 0 bis 10^15; 0 heißt, dass
 * es für die Kette nie einen Prüfpunkt gab. Eine andere Angabe ist eine [IllegalArgumentException] bei der
 * Konstruktion, deren Text das Feld nennt, nicht den Wert.
 */
data class RestoreNotice(
    val restoreId: String,
    val restoredAt: Instant,
    val lastKnownSequences: Map<String, Long>,
    val installationSequence: Long? = null,
) {
    init {
        require(RESTORE_ID.matches(restoreId)) { "restoreId hat nicht die Form nach SPEC-428 Nr. 6" }
        require(restoredAt >= Instant.EPOCH && restoredAt < END) { "restoredAt liegt nicht in 1970 bis 9999" }
        require(lastKnownSequences.values.all { it in SEQUENCES }) { "lastKnownSequences liegt nicht in 0 bis 10^15" }
        require(installationSequence == null || installationSequence in SEQUENCES) {
            "installationSequence liegt nicht in 0 bis 10^15"
        }
    }

    private companion object {
        val RESTORE_ID = Regex("[A-Za-z0-9_-]{1,64}")
        val END: Instant = Instant.parse("+10000-01-01T00:00:00Z")
        val SEQUENCES = 0L..1_000_000_000_000_000L
    }
}

/** Rückkehr zur Zustellung im Prozess; [justification] ist ein Verweis auf die Entscheidung (SPEC-492 Nr. 7 e)). */
data class DeliveryReturn(val justification: String)

/** Verbraucher neben dem Broker, die der Betreiber erklärt (SPEC-492 Nr. 8). */
data class BrokerConsumers(val consumerIds: List<String>)

/** Eingabe von `initialize`; jede Angabe fehlt, wo der Betreiber sie nicht macht (SPEC-428 Nr. 1). */
data class InitializationRequest(
    val restore: RestoreNotice? = null,
    val deliveryReturn: DeliveryReturn? = null,
    val brokerConsumers: BrokerConsumers? = null,
)

/** Betriebsrichtlinie für die Ablage der ganzen Installation (SPEC-411 Nr. 10). */
data class ArchivePolicy(val disabled: Boolean = false, val justification: String? = null)

/** Zustand der Ablage im Bericht (SPEC-428 Nr. 1, SPEC-411 Nr. 10). */
sealed interface ArchiveReport {
    data class Enabled(val reenabled: Boolean) : ArchiveReport

    data class Disabled(val justification: String) : ArchiveReport
}

/** Dauerhaftigkeit im Broker im Bericht (SPEC-428 Nr. 1, SPEC-429 Nr. 13). */
sealed interface DurabilityReport {
    data object Required : DurabilityReport

    data class Deviation(val justification: String) : DurabilityReport
}

/** Rückkehr zur Zustellung im Prozess im Bericht (SPEC-428 Nr. 1, SPEC-492 Nr. 7 e)). */
sealed interface DeliveryReturnReport {
    data class Returned(val justification: String) : DeliveryReturnReport

    data object NoneRecorded : DeliveryReturnReport
}

/** Abweichung der Transportabsicherung (SPEC-428 Nr. 1, SPEC-267 Nr. 11 f) und g)). */
data class TlsDeviation(
    val parameter: String,
    val scope: String,
    val value: String,
    val defaultValue: String,
    val justification: String,
)

/** Abweichende Mindestlänge der Token-Schlüssel eines Ausstellers (SPEC-428 Nr. 1, SPEC-480 Nr. 6 b)). */
data class TokenKeyDeviation(val issuer: String, val value: Int, val defaultValue: Int, val justification: String)

/**
 * Bericht von `initialize` (SPEC-428 Nr. 1). [unreachable] nennt die Ports, die die Initialisierung nicht erreichte.
 * [auditVerification] steht allein mit `RestoreNotice`: je Mandant eine Prüfung, für die Kette der Installation eine
 * mit `tenantId` leer (SPEC-482 Nr. 5); ein Befund lässt die Initialisierung nicht scheitern.
 * [brokerDurability] fehlt ohne Messaging-Adapter, [deliveryReturn] ohne beantragte Rückkehr, [restoreId] ohne Restore.
 */
data class InitializationReport(
    val archive: ArchiveReport,
    val pendingArchiveEntries: Long,
    val brokerDurability: DurabilityReport? = null,
    val deliveryReturn: DeliveryReturnReport? = null,
    val brokerConsumers: List<String>? = null,
    val unreachable: List<String> = emptyList(),
    val restoreId: String? = null,
    val auditVerification: List<ChainVerification>? = null,
    val tlsDeviations: List<TlsDeviation> = emptyList(),
    val pendingTenantDeletions: List<TenantId> = emptyList(),
    val tokenKeyDeviations: List<TokenKeyDeviation> = emptyList(),
)

/** Bericht von `shutdown`: [unfinished] zählt die offene Arbeit, die nicht bestätigt wurde (SPEC-428 Nr. 7). */
data class ShutdownReport(val unfinished: Int)

/**
 * Fehler von `initialize` (SPEC-428 Nr. 4): Code und Gegenstand der Ursache, ohne Secrets und Werte. [port] nennt den
 * Port bei `PORT_NOT_CONFIGURED`, [parameter] den Bezeichner der fehlerhaften Konfiguration, die Kategorie eines
 * ungültigen Vermerks oder `sequence`, wenn sich beim Erfassen eines Restores nach einer beschädigten gespeicherten
 * Nummer keine höhere vergeben lässt (SPEC-222 Nr. 5 (d)). [target] nennt das Ziel bei der Prüfung gegen wirksame
 * Abbildungen (SPEC-453 Nr. 2), [tenantId] den betroffenen Mandanten; ohne ihn betrifft `sequence` die Installation.
 */
class InitializationFailed(
    code: ErrorCode,
    val port: String? = null,
    val parameter: String? = null,
    val target: String? = null,
    val tenantId: TenantId? = null,
) : BlfException(code)

/**
 * Driving Port der Initialisierung (SPEC-428; Umsetzung `blf-engine`). Das Framework startet nicht selbst: Die
 * Komposition ruft [initialize] je Prozess genau einmal (SPEC-428 Nr. 1). Ein Fehler der Schritte ist
 * [InitializationFailed] und lässt [state] auf `CREATED` (SPEC-428 Nr. 4). Ein Aufruf während `INITIALIZING`, nach
 * `CLOSED` oder nach `READY` mit anderer Anfrage wirft eine [BlfException] mit `INITIALIZATION_STATE_INVALID`.
 * [InitializationFailed] bezeichnet einen gescheiterten Schritt. Beim Zustandsfehler bleibt [state] erhalten, und
 * es läuft kein Schritt der Initialisierung (SPEC-428 Nr. 5).
 *
 * Die Komposition bindet [InitializationParticipant] ausdrücklich und übergibt den Teilnehmern ihre Abhängigkeiten.
 */
interface FrameworkLifecycle {
    fun initialize(request: InitializationRequest): InitializationReport

    /** [timeout] fehlt: die Frist `FRAMEWORK_SHUTDOWN_TIMEOUT` (SPEC-428 Nr. 7). */
    fun shutdown(timeout: Duration? = null): ShutdownReport

    fun state(): LifecycleState
}

/** Die bei der Initialisierung zu prüfende Schlüsselkonfiguration eines Ausstellers (SPEC-480 Nr. 6 a)). */
data class IssuerKeyPolicy(
    val issuer: String,
    val minBits: Int,
    val justification: String?,
    val tenants: PermittedTenants,
)

/**
 * Vertrag der Komposition (SPEC-428 Nr. 1). Der Lebenszyklus bestimmt die Phasen und die Aufrufreihenfolge.
 * Fachliche Fehler eines Schritts melden [InitializationFailed]. Die drei lokalen Signale kehren ohne
 * Verbindungsversuch, Warten auf Arbeit oder Ausnahme zurück.
 */
interface InitializationParticipant {
    /** Namen der von diesem Teilnehmer verlangten Ports und Verträge aus der gebundenen Konfiguration. */
    fun requiredPorts(): Set<String> = emptySet()

    /** Prüft die gebundene Konfiguration nach der Portprüfung und vor Verbindungsversuchen. */
    fun validateConfiguration() = Unit

    /** Liest den fachlich festgelegten Bestand nach der Prüfung von Datenhaltung und Ablage. */
    fun checkStoredConfiguration() = Unit

    /**
     * Wendet die zugewiesenen Schritte für [restore] nach der Audit-Restore-Erfassung an, je `restoreId` und Mandant
     * einmal. [restoredTenants] nennt die Mandanten des wiederhergestellten Bestands (SPEC-222 Nr. 5 (a)); allein bei
     * ihnen verwirft, schließt oder beendet der Teilnehmer etwas.
     */
    fun applyRestore(restore: RestoreNotice, restoredTenants: Set<TenantId>) = Unit

    /** Erfasst die dem Teilnehmer zugewiesenen Einstellungen der Installation. */
    fun recordInstallationSettings() = Unit

    /** Wendet die eigenen archivierten Vermerke nach dem Löschprotokoll des Mandanten an. */
    fun applyArchivedMarks(tenantId: TenantId) = Unit

    /** Liefert die zu Beginn eines Versuchs für Erfassung und Bericht gelesenen Ausstellerangaben. */
    fun issuerKeyPolicies(): List<IssuerKeyPolicy> = emptyList()

    /** Quittiert die Erfassung einer Abweichung beim Übergang nach `READY`. */
    fun issuerKeyPoliciesRecorded() = Unit

    /** Signalisiert nach `READY` die lokale Freigabe zur Arbeitsaufnahme. */
    fun startWorkers() = Unit

    /** Übermittelt die beim Übergang nach `SHUTTING_DOWN` wirksame Sperre an die lokalen Worker. */
    fun stopWorkers() = Unit
}
