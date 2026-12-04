package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.util.UUID

/** Art einer Zugriffsanfrage, geschlossene Menge (SPEC-310 Nr. 1). */
enum class AccessRequestKind { ASSIGN, REVOKE }

/** Zustand einer Zugriffsanfrage, geschlossene Menge; offen sind `REQUESTED` und `APPROVED` (SPEC-310 Nr. 2). */
enum class AccessRequestState { REQUESTED, APPROVED, REJECTED, WITHDRAWN, EXPIRED, EXECUTED, FAILED }

/** Eigenschaft, aus der eine Zustimmung zählte, geschlossene Menge (SPEC-310 Nr. 1). */
enum class ApprovalCapacity { OWNER, MANAGER, NAMED }

/** Grund eines Scheiterns, geschlossene Menge (SPEC-310 Nr. 6 a) und SPEC-425 Nr. 4). */
enum class AccessRequestFailure {
    IDENTITY_NOT_ASSIGNABLE,
    SOD_CONFLICT,
    ROLE_CHANGED,
    VALIDITY_EXPIRED,
    ASSIGNMENT_STATE_CHANGED,
    OWN_ADVANTAGE_REJECTED,
    TARGET_UNAVAILABLE,
    OFFER_CHANGED,
}

/** Vertretene Person einer Entscheidung in Vertretung (SPEC-310 Nr. 1); [issuer] und [principalId] stehen optional. */
data class Representation(val identityId: UUID, val personId: UUID, val issuer: String?, val principalId: String?)

/** Eine Zustimmung (SPEC-310 Nr. 1); [represented], [deputyshipId] und [appointedBy] stehen bei Vertretung. */
data class AccessApproval(
    val issuer: String,
    val principalId: String,
    val identityId: UUID,
    val personId: UUID,
    val capacities: List<ApprovalCapacity>,
    val stage: Int,
    val sequence: Int,
    val decidedAt: Instant,
    val represented: Representation?,
    val deputyshipId: UUID?,
    val appointedBy: ActorRecord?,
)

/** Die Ablehnung (SPEC-310 Nr. 1); [represented], [deputyshipId] und [appointedBy] stehen bei Vertretung. */
data class AccessRejection(
    val issuer: String,
    val principalId: String,
    val identityId: UUID,
    val personId: UUID,
    val reason: String,
    val stage: Int,
    val decidedAt: Instant,
    val represented: Representation?,
    val deputyshipId: UUID?,
    val appointedBy: ActorRecord?,
)

/**
 * Antrag (SPEC-310 Nr. 3, SPEC-425 Nr. 2): genau `roleId`, oder `offerId` mit `targetId`. [validFrom] und [validTo]
 * stehen nur bei `ASSIGN`.
 */
data class AccessRequestSubmission(
    val kind: AccessRequestKind,
    val identityId: UUID,
    val roleId: UUID?,
    val offerId: UUID?,
    val targetId: UUID?,
    val justification: String,
    val validFrom: Instant?,
    val validTo: Instant?,
)

/** Lesesicht einer Anfrage (SPEC-310 Nr. 1, SPEC-425 Nr. 1) ohne `tenantId`; `grantId` steht nach der Ausführung. */
data class AccessRequestView(
    val requestId: UUID,
    val kind: AccessRequestKind,
    val requester: ActorRecord,
    val identityId: UUID,
    val beneficiaryPersonId: UUID,
    val roleId: UUID?,
    val offerId: UUID?,
    val targetId: UUID?,
    val grantId: UUID?,
    val bundleId: UUID?,
    val justification: String?,
    val validFrom: Instant?,
    val validTo: Instant?,
    val state: AccessRequestState,
    val requestedAt: Instant,
    val dueAt: Instant,
    val approvals: List<AccessApproval>,
    val rejection: AccessRejection?,
    val failureReason: AccessRequestFailure?,
    val executedAt: Instant?,
    val assignmentId: UUID?,
    val version: Long,
)

/**
 * Driving Port der Zugriffsanfragen, des Bestellkatalogs und der Sammelanfragen (SPEC-314 Nr. 1; Umsetzung
 * `open-iam-governance`). Schreibende Aufrufe tragen `commandId`; eine Wiederholung liefert das erste Ergebnis
 * (SPEC-436 Nr. 5). Eine Abweisung wirft `BlfException`. Die Ausführung einer genehmigten Anfrage ist keine Operation
 * des Ports (SPEC-329).
 *
 * Grenze: `catalog` und `catalogTargets` (SPEC-413 Nr. 1), `previewBundle`, `submitBundle` und `withdrawBundle`
 * (SPEC-436 Nr. 1) stehen mit Signatur, `decide` mit Parametern (SPEC-310 Nr. 4). `submit`, `withdraw`, `get` und
 * `list` stehen als Prosa (SPEC-310 Nr. 3, Nr. 5, Nr. 7) und als Zeile der Schnittstelle (SPEC-329), ohne Parameter
 * und Ergebnis; das Ergebnis von `decide` nennt keine Stelle. Der Filter von `list` nennt allein `bundleId`
 * (SPEC-436 Nr. 6); weitere Filter nennt die Spezifikation nicht.
 */
interface AccessRequestPort {
    /** `access.request.self` bzw. `access.request.other` (SPEC-310 Nr. 3). */
    fun submit(context: SecurityContext, request: AccessRequestSubmission, commandId: String): AccessRequestView

    /**
     * Entscheidende Handlung (SPEC-310 Nr. 4): `REJECT` verlangt [reason]; [representedIdentityId] nennt die vertretene
     * Person bei einer Entscheidung in Vertretung (SPEC-412 Nr. 6). [expectedVersion] ist die `version` der Anfrage.
     */
    fun decide(
        context: SecurityContext,
        requestId: UUID,
        decision: ApprovalDecision,
        reason: String?,
        representedIdentityId: UUID?,
        expectedVersion: Long,
        commandId: String,
    ): AccessRequestView

    /**
     * Nur der Antragsteller nimmt eine Anfrage in `REQUESTED` zurück; eine Anfrage der Verarbeitung nimmt niemand
     * zurück (SPEC-310 Nr. 5).
     */
    fun withdraw(context: SecurityContext, requestId: UUID, expectedVersion: Long, commandId: String): AccessRequestView

    /** Wer eine Anfrage lesen darf, regelt SPEC-310 Nr. 7. */
    fun get(context: SecurityContext, requestId: UUID): AccessRequestView

    /** Die Anfragen, die der Aufrufer lesen darf; [bundleId] filtert auf eine Sammelanfrage (SPEC-436 Nr. 6). */
    fun list(context: SecurityContext, bundleId: UUID?, cursor: String?, limit: Int?): IamPage<AccessRequestView>

    /**
     * Der Bestellkatalog für [identityId] (SPEC-413 Nr. 1): ändert nichts und ist keine entscheidende Handlung.
     * [search] und [filters] folgen SPEC-413 Nr. 6.
     */
    fun catalog(
        context: SecurityContext,
        identityId: UUID,
        search: String?,
        filters: List<CatalogFilter>?,
        cursor: String?,
        limit: Int?,
    ): IamPage<CatalogEntry>

    /** Die Zielobjekte des Angebots [offerId] im Katalog für [identityId] (SPEC-413 Nr. 1). */
    fun catalogTargets(
        context: SecurityContext,
        identityId: UUID,
        offerId: UUID,
        search: String?,
        cursor: String?,
        limit: Int?,
    ): IamPage<CatalogTarget>

    /** Prüft die Posten ohne Wirkung und ohne Audit-Ereignis (SPEC-436 Nr. 4). */
    fun previewBundle(context: SecurityContext, bundle: AccessBundle): BundlePreview

    /** Reicht alle Posten in einer Transaktion ein oder keinen (SPEC-436 Nr. 5). */
    fun submitBundle(context: SecurityContext, bundle: AccessBundle, commandId: String): BundleSubmission

    /** Zieht jede Anfrage der [bundleId] im Zustand `REQUESTED` zurück; nur der Antragsteller (SPEC-436 Nr. 7). */
    fun withdrawBundle(context: SecurityContext, bundleId: UUID, commandId: String): BundleWithdrawal
}
