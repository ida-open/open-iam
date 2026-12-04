package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.util.UUID

/** Art eines Eintrags der Zuordnung (SPEC-346 Nr. 4), geschlossene Menge. */
enum class PrincipalLinkOp { LINK, RELINK, UNLINK }

/**
 * Ein Eintrag einer Änderung (SPEC-346 Nr. 4): `LINK` nennt [issuer], [principalId] und [identityId], `RELINK`
 * [linkId], [identityId] und [expectedVersion], `UNLINK` [linkId] und [expectedVersion]. Der Typ prüft die Felder
 * nicht: Fehlende oder zusätzliche sind `PRINCIPAL_LINK_INVALID` und gehören der Umsetzung.
 */
data class PrincipalLinkEntry(
    val op: PrincipalLinkOp,
    val issuer: String? = null,
    val principalId: String? = null,
    val linkId: String? = null,
    val identityId: UUID? = null,
    val expectedVersion: Long? = null,
)

/** Lesesicht einer Zuordnung (SPEC-349 Nr. 1); [issuer] und [principalId] fehlen, wo die Identität nicht besteht. */
data class PrincipalLinkView(
    val linkId: String,
    val issuer: String?,
    val principalId: String?,
    val identityId: UUID,
    val identityExists: Boolean,
    val version: Long,
)

/** Ergebnis einer Änderung: die Zeile nach der Wirkung, bei `UNLINK` nur `linkId`. */
data class PrincipalLinkWriteResult(val linkId: String, val version: Long?)

/** Zustand einer Anforderung (SPEC-346 Nr. 5), geschlossene Menge. */
enum class PrincipalChangeState { OPEN, APPLIED, REJECTED, WITHDRAWN, EXPIRED, LAPSED }

/** Die Identität, der zugeordnet wird, und die, von der gelöst wird, mit ihrer Person (SPEC-346 Nr. 5). */
data class AffectedIdentity(val identityId: UUID, val personId: UUID)

data class PrincipalChangeEntryView(val entry: PrincipalLinkEntry, val affected: List<AffectedIdentity>)

/** Lesesicht einer Anforderung (SPEC-346 Nr. 5) ohne `tenantId`. */
data class PrincipalChangeRequestView(
    val requestId: String,
    val entries: List<PrincipalChangeEntryView>,
    val requestedBy: ActorRecord,
    val requestedAt: Instant,
    val dueAt: Instant,
    val state: PrincipalChangeState,
    val decidedBy: ActorRecord?,
    val version: Long,
)

/**
 * Driving Port der Zuordnung von Principals zu Identitäten (SPEC-346, SPEC-349 Nr. 1; Umsetzung `open-iam-identity`).
 * Schreibende Aufrufe tragen `commandId`. Eine Abweisung wirft `BlfException`. Die Öffnung des Startzustands führt der
 * eigene Port [PrincipalBootstrapPort], nicht dieser.
 */
interface PrincipalLinkPort {
    /** Ändert ohne Zustimmung, im Startzustand oder während einer Öffnung (SPEC-346 Nr. 4). */
    fun change(context: SecurityContext, commandId: String, entry: PrincipalLinkEntry): PrincipalLinkWriteResult

    fun requestChange(
        context: SecurityContext,
        commandId: String,
        entries: List<PrincipalLinkEntry>,
    ): PrincipalChangeRequestView

    fun approveChange(
        context: SecurityContext,
        commandId: String,
        requestId: String,
        expectedVersion: Long,
    ): PrincipalChangeRequestView

    fun rejectChange(
        context: SecurityContext,
        commandId: String,
        requestId: String,
        expectedVersion: Long,
    ): PrincipalChangeRequestView

    fun withdrawChange(
        context: SecurityContext,
        commandId: String,
        requestId: String,
        expectedVersion: Long,
    ): PrincipalChangeRequestView

    fun get(context: SecurityContext, linkId: String): PrincipalLinkView

    fun list(context: SecurityContext, identityId: UUID?, cursor: String?, limit: Int?): IamPage<PrincipalLinkView>

    fun listRequests(
        context: SecurityContext,
        state: PrincipalChangeState?,
        cursor: String?,
        limit: Int?,
    ): IamPage<PrincipalChangeRequestView>
}
