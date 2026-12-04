package io.github.pt9912.openiam.blf.api

import java.time.Duration
import java.time.Instant

/** Zustand des Frameworks (SPEC-428 Nr. 1). Solange er nicht `READY` ist, ist jeder andere Port `NOT_INITIALIZED`. */
enum class LifecycleState { CREATED, INITIALIZING, READY, SHUTTING_DOWN, CLOSED }

/**
 * Angabe des Betreibers, dass die Datenhaltung zurückgesetzt wurde (SPEC-428 Nr. 6): [restoreId] besteht aus 1 bis 64
 * Zeichen `[A-Za-z0-9_-]`. [lastKnownSequences] nennt je `tenantId` die letzte bekannte `sequence` der Kette.
 */
data class RestoreNotice(
    val restoreId: String,
    val restoredAt: Instant,
    val lastKnownSequences: Map<String, Long>,
    val installationSequence: Long? = null,
) {
    init {
        require(RESTORE_ID.matches(restoreId)) { "restoreId hat nicht die Form nach SPEC-428 Nr. 6" }
    }

    private companion object {
        val RESTORE_ID = Regex("[A-Za-z0-9_-]{1,64}")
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
 * Port bei `PORT_NOT_CONFIGURED`, [parameter] den Konfigurationswert, [target] das Ziel beim Messaging.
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
 * `CLOSED` oder nach `READY` mit anderer Anfrage ist eine [BlfException] mit `INITIALIZATION_STATE_INVALID`; [state]
 * bleibt, wie er ist (SPEC-428 Nr. 5).
 *
 * Grenze: Der Vertrag `InitializationParticipant` (SPEC-428 Nr. 1) ist nicht deklariert.
 */
interface FrameworkLifecycle {
    fun initialize(request: InitializationRequest): InitializationReport

    /** [timeout] fehlt: die Frist `FRAMEWORK_SHUTDOWN_TIMEOUT` (SPEC-428 Nr. 7). */
    fun shutdown(timeout: Duration? = null): ShutdownReport

    fun state(): LifecycleState
}
