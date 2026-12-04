package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * Ein Ereignis der Kette mit der Angabe, ob geschützte Angaben fehlen (SPEC-481 Nr. 4): [restricted] ist wahr, wenn die
 * Policy dem Principal das Lesen einer Angabe nicht erlaubt hat und sie deshalb fehlt; ein so gekürztes Ereignis lässt
 * sich nicht gegen `eventHash` nachrechnen.
 */
data class AuditEntry(val event: AuditEvent, val restricted: Boolean)

/** [nextCursor] steht genau dann, wenn weitere Ereignisse folgen (SPEC-481 Nr. 3). */
data class AuditPage(val items: List<AuditEntry>, val nextCursor: UUID?)

/**
 * Driving Port zum Lesen der Audit-Ereignisse (SPEC-481; Umsetzung `blf-security`): allein die Kette des Mandanten des
 * Sicherheitskontexts, Online-Speicher und Archiv in der Reihenfolge der Kette, ohne Filter. Verlangt `audit.read`
 * (Deny-by-default); das Audit der Installation liest kein Driving Port. [cursor] ist die `auditId` des letzten
 * gelieferten Ereignisses; ein Cursor, den die Kette nicht führt, ist `SCHEMA_VALIDATION_FAILED`. [limit] folgt
 * SPEC-288, fehlt er, gilt die Voreinstellung dort.
 *
 * Fehler: `NOT_INITIALIZED`, die Codes nach SPEC-300 Nr. 3, `ACCESS_DENIED`, `POLICY_UNAVAILABLE`,
 * `POLICY_LIMIT_EXCEEDED`, `SCHEMA_VALIDATION_FAILED`, `PERSISTENCE_UNAVAILABLE`, als [BlfException].
 *
 * Grenze: [AuditEvent] führt nicht alle Felder von SPEC-123; `lifecycle` mit `fromReason` und `toReason`
 * (SPEC-481 Nr. 4) ist darin nicht ausdrückbar.
 */
interface AuditQueryPort {
    fun list(context: SecurityContext, cursor: UUID?, limit: Int?): AuditPage
}
