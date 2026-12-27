package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/**
 * Ergebnis der Prüfung einer Kette (SPEC-222 Nr. 4 g)). `FINDINGS` enthält mindestens einen Befund, auch wenn alle
 * Befunde `NOTICE` sind. `OK` ist eine ausgeführte Prüfung ohne Befunde.
 */
enum class VerificationResult { OK, FINDINGS, NOT_EXECUTED }

/** Schwere eines Befunds (SPEC-222 Nr. 4 e) und f)). */
enum class FindingSeverity { MANIPULATION, NOTICE }

/** Befundcodes der Prüfung, eine geschlossene Menge (SPEC-222 Nr. 4 d)); [severity] folgt Nr. 4 e) und f). */
enum class FindingCode(val severity: FindingSeverity) {
    TENANT_RECORD_MISSING(FindingSeverity.MANIPULATION),
    HASH_MISMATCH(FindingSeverity.MANIPULATION),
    CHAIN_BROKEN(FindingSeverity.MANIPULATION),
    CHECKPOINT_HEAD_MISMATCH(FindingSeverity.MANIPULATION),
    CHECKPOINT_SIGNATURE_INVALID(FindingSeverity.MANIPULATION),
    CHECKPOINT_KEY_UNKNOWN(FindingSeverity.MANIPULATION),
    CHECKPOINT_SEQUENCE_GAP(FindingSeverity.MANIPULATION),
    CHECKPOINT_NEWEST_MISSING(FindingSeverity.MANIPULATION),
    RESTORE_GAP(FindingSeverity.NOTICE),
    CHECKPOINT_OVERDUE(FindingSeverity.NOTICE),
    KEY_COMPROMISED_WINDOW(FindingSeverity.NOTICE),
}

/**
 * Ein Befund der Prüfung (SPEC-222 Nr. 4). [sequence] und [auditId] nennen die Stelle der Kette, [windowFrom] und
 * [windowTo] das Fenster eines Befunds, der eines hat.
 */
data class Finding(
    val code: FindingCode,
    val sequence: Long? = null,
    val auditId: UUID? = null,
    val windowFrom: Instant? = null,
    val windowTo: Instant? = null,
    val tenantId: TenantId? = null,
) {
    val severity: FindingSeverity get() = code.severity
}

/**
 * Ergebnis der Prüfung der Kette eines Mandanten; [tenantId] fehlt bei der Kette der Installation (SPEC-482 Nr. 5).
 * Bei `NOT_EXECUTED` (Datenhaltung nicht lesbar oder Schlüsselbestand nicht geladen) fehlen alle Felder außer
 * [tenantId], und [findings] ist leer (SPEC-222 Nr. 4 g)). [unprotectedFromAuditId] nennt das erste Ereignis nach dem
 * jüngsten Prüfpunkt (SPEC-222 Nr. 4 c)).
 */
data class ChainVerification(
    val tenantId: TenantId?,
    val result: VerificationResult,
    val checkedFromAuditId: UUID? = null,
    val checkedToAuditId: UUID? = null,
    val unprotectedFromAuditId: UUID? = null,
    val findings: List<Finding> = emptyList(),
) {
    init {
        require(
            result != VerificationResult.NOT_EXECUTED ||
                (
                    checkedFromAuditId == null && checkedToAuditId == null && unprotectedFromAuditId == null &&
                        findings.isEmpty()
                    ),
        ) { "bei NOT_EXECUTED fehlen alle Felder außer tenantId (SPEC-222 Nr. 4 g))" }
    }
}

/** Befund eines Laufs des Aufbewahrungsverfahrens: der Prüfpunkt ließ sich nicht signieren (SPEC-222 Nr. 3). */
enum class RetentionFinding { CHECKPOINT_SIGNING_UNAVAILABLE }

/**
 * Ergebnis eines Laufs (SPEC-482 Nr. 4): [archived] und [removed] zählen die überführten und entfernten Ereignisse;
 * [verification] ist die Prüfung nach dem Commit und fehlt, wenn nichts festgeschrieben wurde oder die gesamte Kette
 * entfernt ist.
 */
data class RetentionReport(
    val archived: Long,
    val removed: Long,
    val finding: RetentionFinding? = null,
    val verification: ChainVerification? = null,
)

/**
 * Driving Port der Prüfung der Audit-Ketten (SPEC-482; Umsetzung `blf-security`). Er nimmt keinen Sicherheitskontext
 * und fragt keine Policy; wer aufruft, prüft das Framework nicht (SPEC-300 Nr. 3 f)). Ein gesperrter und ein
 * gelöschter Mandant sind zulässig, ein nie angelegter ist `TENANT_UNKNOWN`. [lastKnownSequence] ist die letzte
 * bekannte `sequence` der Kette (SPEC-222 Nr. 4 e)).
 *
 * Fehler als [BlfException]: `NOT_INITIALIZED`, `TENANT_UNKNOWN`, `PERSISTENCE_UNAVAILABLE`.
 */
interface AuditVerifier {
    fun verifyChain(tenantId: TenantId, lastKnownSequence: Long?): ChainVerification

    fun verifyInstallationChain(lastKnownSequence: Long?): ChainVerification
}

/**
 * Driving Port des Aufbewahrungsverfahrens (SPEC-482; Umsetzung `blf-security`). Überführt und entfernt wird allein in
 * einem Aufruf; das Framework plant keinen Lauf. Wie [AuditVerifier] ohne Sicherheitskontext.
 *
 * Fehler als [BlfException]: `NOT_INITIALIZED`, `TENANT_UNKNOWN`, `PERSISTENCE_UNAVAILABLE`, beim Entfernen der Kette
 * eines gelöschten Mandanten auch `INSTALLATION_CONFIGURATION_INVALID` (SPEC-123 e)).
 */
interface AuditRetention {
    fun run(tenantId: TenantId): RetentionReport

    fun runInstallation(): RetentionReport
}

/**
 * Vertrag der Restore-Erfassung (SPEC-482 Nr. 6; Umsetzung `blf-security`), den allein die Initialisierung ruft, und
 * zwar jede mit Restore-Angabe; kein Driving Port. Je `restoreId` und Kette einmal (SPEC-222 Nr. 5): Lücke bestimmen,
 * `AUDIT_RESTORE` anfügen und den Prüfpunkt mit `gap` erzeugen. Bei schon erfasster `restoreId` entsteht kein Ereignis;
 * ein ausstehender Prüfpunkt wird nachgeholt.
 * Lässt sich für eine neue `restoreId` keine höhere Nummer vergeben, ist das [InitializationFailed] mit
 * `PERSISTENCE_UNAVAILABLE` und `sequence`; an diese Kette ist nichts angefügt (SPEC-222 Nr. 5 (d)).
 */
interface AuditRecovery {
    /**
     * `false` allein für einen Mandanten, der nach [restoredAt] angelegt ist und nicht zum wiederhergestellten Bestand
     * gehört; seine Kette bleibt unverändert. Eine Wiederholung liefert denselben Wert.
     */
    fun recordRestore(
        tenantId: TenantId, restoreId: String, restoredAt: Instant, lastKnownSequence: Long?,
    ): Boolean

    fun recordInstallationRestore(restoreId: String, restoredAt: Instant, lastKnownSequence: Long?)
}
