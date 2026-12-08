package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId

/** Die Aufrufe, deren Ausfall die Szenarien bei gültigem Schlüsselstand auslösen. */
enum class PseudonymOperation { MAC, VAULT_FIND, VAULT_INSERT, VAULT_ADD_REF }

/**
 * Aufbau der Fehlerfälle von Provider und Tresor hinter dem ObjectCommandPort (SPEC-236 Nr. 5 und Nr. 8).
 * Ein frischer Mandant in diesem Aufbau hat vor dem ersten Token-Schreiben oder vor [recordKeys] keine Siegelzeile.
 */
interface ObjectPseudonymFixture : ObjectPortFixture {
    /** Die nächsten [attempts] Aufrufe von [operation] des Mandanten werfen eine Adapterausnahme. */
    fun failPseudonymization(tenantId: TenantId, operation: PseudonymOperation, attempts: Int)

    /**
     * Die nächsten [attempts] Einfügungen neuer Tokens treffen einen doppelten Suchschlüssel (SPEC-237 Nr. 4).
     * Bei [winner] bleibt der konkurrierend eingefügte Eintrag beim ersten Konflikt sichtbar. Liefert dessen Form
     * oder `null`, wenn jeder Versuch ohne nutzbaren Eintrag endet.
     */
    fun conflictOnLookup(tenantId: TenantId, attempts: Int, winner: Boolean): PseudonymizedValue?
}
