package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId

/** Die Aufrufe, deren Ausfall die Szenarien bei gültigem Schlüsselstand auslösen. */
enum class PseudonymOperation { MAC, VAULT_FIND, VAULT_INSERT, VAULT_ADD_REF }

/**
 * Ausfallsteuerung, Tresorbeobachtung und beobachtete Wächter hinter dem ObjectCommandPort (SPEC-236 Nr. 5, Nr. 7 und
 * Nr. 8, SPEC-366 Nr. 1 a)).
 * Ein frischer Mandant in diesem Aufbau hat vor dem ersten Token-Schreiben oder vor [recordKeys] keine Siegelzeile.
 */
interface ObjectPseudonymFixture : ObjectPortFixture {
    /** Zahl aller bisherigen `PseudonymVault.find`-Aufrufe für den Mandanten, auch der fehlgeschlagenen. */
    fun vaultFindCalls(tenantId: TenantId): Int

    /** Die nächsten [attempts] Aufrufe von [operation] des Mandanten werfen die Adapterausnahme mit [message]. */
    fun failPseudonymization(tenantId: TenantId, operation: PseudonymOperation, attempts: Int, message: String)

    /**
     * Die nächsten [attempts] Einfügungen neuer Tokens treffen einen doppelten Suchschlüssel (SPEC-237 Nr. 4).
     * Bei [winner] bleibt der konkurrierend eingefügte Eintrag beim ersten Konflikt sichtbar. Liefert dessen Form
     * oder `null`, wenn jeder Versuch ohne nutzbaren Eintrag endet.
     */
    fun conflictOnLookup(tenantId: TenantId, attempts: Int, winner: Boolean): PseudonymizedValue?

    /**
     * Je gebundenem `MutationGuard` die Änderungen, die er bisher erhielt. Der Aufbau bindet mindestens zwei; sie
     * lassen jede Änderung zu.
     */
    fun guardedChanges(): List<List<MutationChange>>

    /** Ob der Vergleich eines Klartexts mit der gespeicherten Form ein Ergebnis liefert; anfangs liefert er keines. */
    fun comparePseudonyms(enabled: Boolean)
}
