package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * Änderung rechterelevanter Werte und Beziehungen, die [RightsChangeGuard.open] bekommt (SPEC-388 Nr. 1): die
 * vorgesehene Änderung und, bei Antrag und Zustimmung zu einem Zugriff, die ausgenommenen Personen (SPEC-425 Nr. 3 f)).
 */
data class RightsChange(val change: PlannedChange, val exemptPersonIds: Set<UUID> = emptySet())

/** Undurchsichtiger Griff, den [RightsChangeGuard.open] liefert; er gehört dem Mandanten, in dem er geöffnet wurde. */
interface RightsChangeHandle {
    val tenantId: TenantId
}

/** Ergebnis von [RightsChangeGuard.check]: `ALLOW` oder `REJECT(code)` (SPEC-386 Nr. 5). */
sealed interface RightsCheck {
    data object Allow : RightsCheck

    data class Reject(val code: ErrorCode) : RightsCheck
}

/**
 * Vertrag der Prüfung auf eigene Vorteile (SPEC-388 Nr. 1, SPEC-386), Umsetzung `blf-policy`; jede Operation läuft in
 * der Transaktion [Transaction] des Aufrufers und gilt allein für Modell, Objekte und Beziehungen des Mandanten
 * `tenantId` (SPEC-388 Nr. 4). Die Signaturen sind eine Lesart von SPEC-388 Nr. 1: Die Zeile nennt Inhalt, keine Form.
 */
interface RightsChangeGuard {
    /** Öffnet die Prüfung der Änderung vor dem ersten Lesen von Objekten und Relationen. */
    fun open(tx: Transaction, tenantId: TenantId, change: RightsChange): RightsChangeHandle

    /** Entscheidet vor dem Commit, ob die Änderung für die [actors] zu Gunsten wirkt. */
    fun check(tx: Transaction, handle: RightsChangeHandle, actors: List<ActorRecord>): RightsCheck
}
