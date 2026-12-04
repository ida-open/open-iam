package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Instant

/** Zustand einer Öffnung des Startzustands (SPEC-347 Nr. 2 d)), geschlossene Menge. */
enum class PrincipalOpeningState { OPEN, CLOSED }

/** Datensatz einer Öffnung (SPEC-347 Nr. 2 d)); sie wirkt, solange sie `OPEN` ist und `now` vor [until] liegt. */
data class PrincipalOpening(
    val tenantId: TenantId,
    val openingId: String,
    val until: Instant,
    val state: PrincipalOpeningState,
    val openedAt: Instant,
    val closedAt: Instant?,
)

/**
 * Driving Port, über den der Betreiber den Startzustand der Zuordnung wieder öffnet (SPEC-347 Nr. 1; Umsetzung
 * `open-iam-identity`). Er nimmt keinen Sicherheitskontext und keine Berechtigung; den Mandanten trägt der Parameter
 * (SPEC-300 Nr. 3 f)). [openingId] ist ein Bezeichner nach SPEC-347 Nr. 2 b), ein ungültiger Wert ist
 * `PRINCIPAL_OPENING_INVALID` und wird von der Umsetzung abgewiesen. Eine Abweisung wirft `BlfException`.
 *
 * Grenze: Der Parameter `TenantId` ist eine Value Class; ein Java-Aufrufer ruft den Port nicht.
 */
interface PrincipalBootstrapPort {
    /** Liefert bei derselben [openingId] mit demselben [until] den gespeicherten Stand ohne weitere Wirkung. */
    fun open(tenantId: TenantId, openingId: String, until: Instant): PrincipalOpening

    /** Setzt jede Öffnung des Mandanten im Zustand `OPEN` auf `CLOSED`; ohne offene Öffnung ohne Wirkung. */
    fun close(tenantId: TenantId)
}
