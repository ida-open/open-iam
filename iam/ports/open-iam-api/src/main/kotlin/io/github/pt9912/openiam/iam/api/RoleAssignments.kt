package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.util.UUID

/** Grund, aus dem eine Zuweisung endet, geschlossene Menge (SPEC-309 Nr. 1 a)). */
enum class AssignmentEndReason { REVOKED, EXPIRED, LIFECYCLE, RECERTIFICATION }

/** Herkunft einer Zuweisung, geschlossene Menge (SPEC-309 Nr. 1); `REQUEST` entsteht allein über `AssignmentGate`. */
enum class AssignmentOriginKind { DIRECT, RULE, REQUEST }

/**
 * `origin` einer Zuweisung (SPEC-309 Nr. 1): [principal] nennt bei `DIRECT` den Handelnden, [requestId] steht bei
 * `REQUEST`, [packageId], [definitionId], [rulePackageVersion] und [decisionId] stehen bei `RULE` (SPEC-309 Nr. 4).
 *
 * Grenze: Die Spezifikation nennt die Typen der Felder nicht; `packageId`, `definitionId`,
 * `rulePackageVersion` und `decisionId` sind Text.
 */
data class AssignmentOrigin(
    val kind: AssignmentOriginKind,
    val principal: Actor?,
    val requestId: UUID?,
    val packageId: String?,
    val definitionId: String?,
    val rulePackageVersion: String?,
    val decisionId: String?,
    val causes: CauseSet,
    val exceptionIds: List<UUID>,
)

/** Lesesicht einer Zuweisung (SPEC-309 Nr. 1) ohne `tenantId`; [endReason] steht bei `ENDED`. */
data class RoleAssignmentView(
    val assignmentId: UUID,
    val identityId: UUID,
    val roleId: UUID,
    val validFrom: Instant,
    val validTo: Instant?,
    val state: AssignmentState,
    val endReason: AssignmentEndReason?,
    val origin: AssignmentOrigin,
    val version: Long,
)

/**
 * Driving Port der direkten Zuweisung und des direkten Entzugs von Rollen (SPEC-314 Nr. 1; Umsetzung
 * `open-iam-access`). Die Herkunft nimmt kein Parameter an: `origin` einer direkten Zuweisung ist `DIRECT`, `REQUEST`
 * entsteht über `AssignmentGate` (SPEC-309 Nr. 4). Schreibende Aufrufe tragen `commandId` und liefern bei Wiederholung
 * das erste Ergebnis. Eine Abweisung wirft `BlfException`.
 *
 * Grenze: Die Spezifikation nennt den Port, keinen Block seiner Operationen. Name, Parameter und Ergebnis
 * folgen SPEC-309 Nr. 4 und Nr. 5, SPEC-315 Nr. 3 e) und den Zeilen der Schnittstelle (SPEC-328).
 */
interface RoleAssignmentPort {
    /**
     * `role.assign` (SPEC-309 Nr. 4). [validFrom] fehlt: Beginn ist der Zeitpunkt der Ausführung (SPEC-315 Nr. 1). Eine
     * bestehende Zuweisung verlängert dieser Aufruf nicht (SPEC-315 Nr. 3 e)).
     */
    fun assign(
        context: SecurityContext,
        identityId: UUID,
        roleId: UUID,
        validFrom: Instant?,
        validTo: Instant?,
        commandId: String,
    ): RoleAssignmentView

    /** `role.revoke`; beendet eine Zuweisung in `SCHEDULED` oder `ACTIVE` mit `REVOKED` (SPEC-309 Nr. 5). */
    fun revoke(
        context: SecurityContext,
        identityId: UUID,
        assignmentId: UUID,
        expectedVersion: Long,
        commandId: String,
    ): RoleAssignmentView

    /** Die Zuweisungen der Identität, seitenweise (SPEC-288). */
    fun assignments(
        context: SecurityContext,
        identityId: UUID,
        cursor: String?,
        limit: Int?,
    ): IamPage<RoleAssignmentView>
}
