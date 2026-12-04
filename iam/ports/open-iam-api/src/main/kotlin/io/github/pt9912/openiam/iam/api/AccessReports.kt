package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/** Art eines Eintrags des Berichts, geschlossene Menge (SPEC-313 Nr. 2). */
enum class ReportEntryKind { ROLE, ACCESS }

/** Herkunft eines Eintrags des Berichts, geschlossene Menge; `PREEXISTING` ist eine Beziehung ohne Datensatz. */
enum class ReportOriginKind { DIRECT, RULE, REQUEST, PREEXISTING }

/** Verantwortliche einer Dienstidentität; [effective] ist falsch, wo keine wirksam ist (SPEC-312 Nr. 6). */
data class ResponsibleView(val identityId: UUID?, val effective: Boolean)

/** Die vertretene Identität in der Ausgabe: `represented { identityId }` (SPEC-312 Nr. 6, SPEC-313 Nr. 2). */
data class RepresentedIdentity(val identityId: UUID)

/** Zustimmende einer Anfrage im Bericht; [represented] steht bei einer Vertretung, sonst fehlt es (SPEC-313 Nr. 2). */
data class ReportApprover(val issuer: String, val principalId: String, val represented: RepresentedIdentity?)

/**
 * `origin` eines Eintrags (SPEC-313 Nr. 2): [approvers] steht allein bei `REQUEST`, [rulePackageVersion] und
 * [decisionId] bei `RULE`.
 */
data class ReportOrigin(
    val kind: ReportOriginKind,
    val principal: Actor?,
    val requestId: UUID?,
    val approvers: List<ReportApprover>?,
    val rulePackageVersion: String?,
    val decisionId: String?,
)

/** Eine Ausnahme, die die Zuweisung nennt oder deckt (SPEC-313 Nr. 2). */
data class ReportException(val exceptionId: UUID, val packageId: String, val sodRuleId: String, val validUntil: Instant)

/** Die jüngste Rezertifizierung einer Zuweisung (SPEC-313 Nr. 2); [represented] steht bei Vertretung. */
data class LastRecertification(
    val campaignId: UUID,
    val status: RecertificationItemStatus,
    val decidedBy: ActorRecord?,
    val decidedAt: Instant?,
    val represented: RepresentedIdentity?,
)

/**
 * Eintrag des Berichts (SPEC-313 Nr. 2). Bei `ACCESS` ist [assignmentId] die `accessId`, [roleId], [roleName] und
 * [exceptions] fehlen bzw. sind leer; [state] ist `SCHEDULED` oder `ACTIVE` (SPEC-313 Nr. 4). [identityAttributes]
 * trägt allein, was der Aufrufer lesen darf, ein pseudonymisiertes Attribut als Form (SPEC-313 Nr. 3). [version] ist
 * die `version` des Datensatzes der Zuweisung bzw. des Zugriffs, fehlt bei `PREEXISTING` und ist `expectedVersion` von
 * `RoleAssignmentPort.revoke` und `AccessGrantPort.revoke` (SPEC-313 Nr. 2).
 */
data class AccessReportEntry(
    val identityId: UUID,
    val identityKind: IdentityKind,
    val responsible: ResponsibleView?,
    val identityAttributes: Map<String, TypedValue>,
    val kind: ReportEntryKind,
    val roleId: UUID?,
    val roleName: String?,
    val offerId: UUID?,
    val offerName: String?,
    val targetId: UUID?,
    val relationTypeId: String?,
    val assignmentId: UUID,
    val state: AssignmentState,
    val validFrom: Instant?,
    val validTo: Instant?,
    val origin: ReportOrigin,
    val exceptions: List<ReportException>,
    val lastRecertification: LastRecertification?,
    val version: Long?,
)

/**
 * Filter eines Berichts: genau eines der Felder ist gesetzt (SPEC-332); kein oder mehr als ein Feld ist
 * `SCHEMA_VALIDATION_FAILED` (SPEC-314 Nr. 8 a)). Der Typ prüft das nicht.
 */
data class AccessReportFilter(val identityId: UUID?, val roleId: UUID?, val offerId: UUID?)

/** Der Export (SPEC-313 Nr. 5); [entries] aufsteigend nach `identityId`, `kind`, `roleId` bzw. `offerId`. */
data class AccessReport(
    val tenantId: TenantId,
    val generatedAt: Instant,
    val filter: AccessReportFilter,
    val entries: List<AccessReportEntry>,
)

/**
 * Driving Port der Berechtigungsberichte (SPEC-314 Nr. 1; Umsetzung `open-iam-governance`): `access.report.read`
 * (SPEC-313 Nr. 1). Die Operationen ändern nichts; ohne Zuweisung und ohne Zugriff ist das Ergebnis leer. Eine
 * Abweisung wirft `BlfException`.
 */
interface AccessReportPort {
    /** Zuweisungen und Zugriffe der Identität, seitenweise (SPEC-313 Nr. 5). */
    fun byIdentity(context: SecurityContext, identityId: UUID, cursor: String?, limit: Int?): IamPage<AccessReportEntry>

    /** Die Zuweisungen der Rolle, seitenweise. */
    fun byRole(context: SecurityContext, roleId: UUID, cursor: String?, limit: Int?): IamPage<AccessReportEntry>

    /** Die Zugriffe der Beziehungsart des Angebots, seitenweise (SPEC-424 Nr. 1). */
    fun byOffer(context: SecurityContext, offerId: UUID, cursor: String?, limit: Int?): IamPage<AccessReportEntry>

    /** Alle Einträge des Filters aus einem konsistenten Lesestand (SPEC-313 Nr. 5). */
    fun export(context: SecurityContext, filter: AccessReportFilter): AccessReport
}
