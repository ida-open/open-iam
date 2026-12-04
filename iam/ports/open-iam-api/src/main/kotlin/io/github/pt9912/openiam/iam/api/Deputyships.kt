package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.util.UUID

/** Zustand einer Vertretung, geschlossene Menge (SPEC-412 Nr. 1). */
enum class DeputyshipState { ACTIVE, EXPIRED, ENDED }

/** Grund, aus dem eine Vertretung endet, geschlossene Menge (SPEC-412 Nr. 1). */
enum class DeputyshipEndReason { TERMINATED, LIFECYCLE, MANAGER_CHANGED }

/** Stellung der Festlegenden: `SELF` ist die vertretene Person, sonst `MANAGER` (SPEC-412 Nr. 1). */
enum class DeputyshipAppointedAs { SELF, MANAGER }

/**
 * Lesesicht einer Vertretung (SPEC-412 Nr. 1) ohne `tenantId`. [endReason], [endedBy] und [endedAt] stehen bei einer
 * beendeten Vertretung.
 *
 * Grenze: Die Spezifikation nennt den Typ von `endedBy` nicht; es ist ein `ActorRecord` wie `appointedBy`.
 */
data class DeputyshipView(
    val deputyshipId: UUID,
    val representedIdentityId: UUID,
    val deputyIdentityId: UUID,
    val validFrom: Instant,
    val validTo: Instant,
    val appointedBy: ActorRecord,
    val appointedAt: Instant,
    val appointedAs: DeputyshipAppointedAs,
    val state: DeputyshipState,
    val endReason: DeputyshipEndReason?,
    val endedBy: ActorRecord?,
    val endedAt: Instant?,
    val version: Long,
)

/**
 * Driving Port der Vertretung beim Genehmigen und Rezertifizieren (SPEC-412 Nr. 2; Umsetzung
 * `open-iam-governance`). Eine Wiederholung mit derselben `commandId` liefert das erste Ergebnis. Eine Abweisung
 * wirft `BlfException`.
 *
 * Grenze: Der Block der Spezifikation führt keinen Sicherheitskontext; jeder Port trägt den Mandantenkontext
 * (SPEC-314 Nr. 6), und der Kontext steht wie bei den Ports der Identität als erster Parameter.
 */
interface DeputyPort {
    /**
     * Legt eine Vertretung fest, eine entscheidende Handlung (SPEC-412 Nr. 3); [validFrom] fehlt: Beginn ist `now`.
     */
    fun appoint(
        context: SecurityContext,
        representedIdentityId: UUID,
        deputyIdentityId: UUID,
        validFrom: Instant?,
        validTo: Instant,
        commandId: String,
    ): DeputyshipView

    /** Beendet die Vertretung mit `TERMINATED`; keine entscheidende Handlung (SPEC-412 Nr. 4 a)). */
    fun end(context: SecurityContext, deputyshipId: UUID, expectedVersion: Long, commandId: String): DeputyshipView

    /** Die beteiligten Personen lesen ihre Vertretung, andere mit `deputy.read` (SPEC-412 Nr. 7). */
    fun get(context: SecurityContext, deputyshipId: UUID): DeputyshipView

    /** Die Vertretungen von [identityId], als vertretene oder vertretende Identität, seitenweise (SPEC-288). */
    fun list(context: SecurityContext, identityId: UUID, cursor: String?, limit: Int?): IamPage<DeputyshipView>
}
