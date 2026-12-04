package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.util.UUID

/** Art einer Änderung der Zielkonfiguration, geschlossene Menge (SPEC-408 Nr. 2). */
enum class TargetChangeKind { MAPPING, AUTO_ADOPT }

/** Zustand einer Änderung der Zielkonfiguration, geschlossene Menge (SPEC-408 Nr. 2 a)). */
enum class TargetChangeState { PENDING, APPLIED, REJECTED, WITHDRAWN, EXPIRED }

/** Anlass, aus dem eine Änderung `EXPIRED` ist, geschlossene Menge (SPEC-408 Nr. 2). */
enum class TargetChangeExpiry { TARGET_REMOVED, RESTORE, DISABLE }

/** Eine Freischaltung der vorgelegten Abbildung; [added] ist wahr, wenn die wirksame Abbildung sie nicht führt. */
data class ReleasedField(val sourceTypeId: String, val field: String, val added: Boolean)

/**
 * Änderung der Zielkonfiguration (SPEC-408 Nr. 2) ohne `tenantId`; [mapping] steht bei `MAPPING`,
 * [releasedFields] ist bei `AUTO_ADOPT` leer, [expiredBy] steht bei `EXPIRED`.
 */
data class TargetChangeView(
    val changeId: UUID,
    val targetId: String,
    val kind: TargetChangeKind,
    val baseVersion: Long,
    val mapping: TargetMapping?,
    val releasedFields: List<ReleasedField>,
    val requestedBy: ActorRecord,
    val requestedAt: Instant,
    val state: TargetChangeState,
    val decidedBy: ActorRecord?,
    val decidedAt: Instant?,
    val expiredBy: TargetChangeExpiry?,
    val version: Long,
)

/** Die wirksame Abbildung eines Ziels mit ihrer Version; ohne wirksamen Stand ist die Version 0 (SPEC-408 Nr. 2 c)). */
data class TargetMappingView(val mappingVersion: Long, val mapping: TargetMapping?)

/** Die Einstellung der automatischen Erstübernahme eines Ziels mit ihrer Version (SPEC-408 Nr. 3). */
data class TargetAdoptionView(val version: Long, val enabled: Boolean)

/** Zustand einer Neuableitung, geschlossene Menge (SPEC-408 Nr. 7 d)). */
enum class TargetDerivationState { RUNNING, COMPLETED, INCOMPLETE, SUPERSEDED }

/** Zustand eines Fehleintrags der Neuableitung, geschlossene Menge (SPEC-408 Nr. 7 d) (5)). */
enum class TargetDerivationFailureState { PENDING, QUARANTINED }

/** Fehleintrag eines Paars der Neuableitung. */
data class TargetDerivationFailureView(
    val subjectId: UUID,
    val state: TargetDerivationFailureState,
    val attempts: Int,
    val lastErrorCode: ErrorCode?,
)

/**
 * Sicht auf die jüngste Neuableitung einer Art (SPEC-408 Nr. 7 d) (7)): [failedCount] zählt alle Fehleinträge,
 * [failures] nennt allein die Subjekte, die der Principal lesen darf, sonst ist [restrictedToReadable] wahr.
 */
data class TargetDerivationView(
    val derivationId: UUID,
    val changeId: UUID,
    val kind: TargetChangeKind,
    val version: Long,
    val state: TargetDerivationState,
    val failedCount: Long,
    val failures: List<TargetDerivationFailureView>,
    val restrictedToReadable: Boolean,
    val nextCursor: String?,
)

/**
 * Driving Port der Abbildung eines Ziels (SPEC-408 Nr. 3; Umsetzung `open-iam-provisioning`). Jeder Port wirkt auf
 * die Änderungen seiner Art; eine `changeId` oder `derivationId` der anderen Art oder eines anderen Mandanten und ein
 * unbekanntes Ziel sind `OBJECT_NOT_FOUND`. [expectedVersion] ist beim Vorlegen die Version des wirksamen Stands,
 * sonst die `version` der Änderung. Schreibende Aufrufe liefern bei Wiederholung derselben `commandId` das erste
 * Ergebnis ohne zweite Wirkung. Systemkontexte weisen die Ports ab. Eine Abweisung wirft `BlfException`.
 */
interface TargetMappingPort {
    /** `provisioning.mapping.change` oder `provisioning.mapping.approve` (SPEC-408 Nr. 4). */
    fun read(context: SecurityContext, targetId: String): TargetMappingView

    fun openChange(context: SecurityContext, targetId: String): TargetChangeView?

    fun readDerivation(
        context: SecurityContext,
        targetId: String,
        cursor: String?,
        limit: Int?,
    ): TargetDerivationView?

    /** Legt die Abbildung zur Freigabe vor; liefert die `changeId` (SPEC-408 Nr. 3). */
    fun proposeMapping(
        context: SecurityContext,
        targetId: String,
        mapping: TargetMapping,
        expectedVersion: Long,
        commandId: String,
    ): UUID

    fun approve(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String)

    fun reject(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String)

    fun withdraw(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String)

    fun resumeDerivation(context: SecurityContext, derivationId: UUID, commandId: String)
}

/**
 * Driving Port der automatischen Erstübernahme eines Ziels (SPEC-408 Nr. 3; Umsetzung `open-iam-provisioning`);
 * Regeln wie [TargetMappingPort]. Das Ausschalten braucht keine Freigabe und wirkt sofort (SPEC-408 Nr. 4 a)).
 */
interface TargetAdoptionPort {
    /** `provisioning.adoption.configure` oder `provisioning.adoption.approve` (SPEC-408 Nr. 4). */
    fun read(context: SecurityContext, targetId: String): TargetAdoptionView

    fun openChange(context: SecurityContext, targetId: String): TargetChangeView?

    fun readDerivation(
        context: SecurityContext,
        targetId: String,
        cursor: String?,
        limit: Int?,
    ): TargetDerivationView?

    /** Legt das Einschalten zur Freigabe vor; liefert die `changeId` (SPEC-408 Nr. 3). */
    fun proposeAutomaticAdoption(
        context: SecurityContext,
        targetId: String,
        expectedVersion: Long,
        commandId: String,
    ): UUID

    fun disableAutomaticAdoption(context: SecurityContext, targetId: String, commandId: String)

    fun approve(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String)

    fun reject(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String)

    fun withdraw(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String)

    fun resumeDerivation(context: SecurityContext, derivationId: UUID, commandId: String)
}
