package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Attributkontext: die Domäne, in der ein Pseudonym gilt (SPEC-235 Nr. 2). */
data class AttributeContext(val tenantId: TenantId, val typeId: String, val attributeId: String)

/** Suchschlüssel eines Tresoreintrags: der `MAC` des Klartexts unter dem Schlüssel [keyId] (SPEC-236 Nr. 2). */
class VaultLookup(val keyId: String, val mac: ByteArray)

/**
 * Tresoreintrag (SPEC-236 Nr. 2). Eindeutig sind `(context, token)` und je Suchschlüssel `(context, keyId, mac)`;
 * [sealed] ist die Siegelung des Klartexts, [refCount] zählt die gespeicherten Objektversionen, die das Token tragen.
 */
class VaultEntry(
    val context: AttributeContext,
    val token: String,
    val lookups: List<VaultLookup>,
    val sealKeyId: String,
    val sealed: ByteArray,
    val refCount: Long,
)

/**
 * Driven Port des Tresors (SPEC-236 Nr. 1): jede Operation nimmt `tenantId` und läuft in der Transaktion des
 * Aufrufers, sodass ein Eintrag bei Abbruch verschwindet. Der Tresor hält den Klartext nur gesiegelt.
 *
 * Ein zum Geltungsraum unpassender Aufrufmandant oder ein abweichender [AttributeContext.tenantId] ergibt
 * [ScopeViolation] vor Zugriff auf die Datenhaltung. Die Kontextprüfung gilt auch in `INSTALLATION` und für einen
 * Kontext in [VaultEntry]. Meldungen nennen keine betroffenen Mandantenkennungen, Daten oder Schlüsselkennungen.
 * Das Framework behandelt Ausfälle ohne definierten Ausnahmetyp als `PSEUDONYMIZATION_UNAVAILABLE` (SPEC-236 Nr. 8).
 */
interface PseudonymVault {
    /** Der Eintrag zu einem Suchschlüssel `(context, keyId, mac)`; bei gültigem Geltungsraum `null` für unbekannte. */
    fun find(tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray): VaultEntry?

    /** Der Eintrag zu `(context, token)`; bei gültigem Geltungsraum `null` für unbekannte. */
    fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry?

    /**
     * Der gebundene Eintrag einer Mutation (SPEC-236 Nr. 8 j)): sperrt den Eintrag zu `(context, token)` ausschließlich
     * bis zum Ende der Transaktion und liefert danach seinen vollständigen aktuellen Stand, auch wenn der vorige Halter
     * ihn geändert hat. `null` für einen unbekannten und für einen während des Wartens entfernten Eintrag. [addRef],
     * [release], [reseal] und [eraseTenant] warten auf dieselbe Sperre, [find] und [get] nicht. Gewährt die
     * Datenhaltung die Sperre oder den aktuellen Stand nicht, ist das `CONFLICT` (SPEC-441 Nr. 2 c) und d)).
     */
    fun getForUpdate(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry?

    /**
     * Legt den Eintrag mit seinem `refCount` an. Ein `refCount` unter 1 ergibt [IllegalArgumentException] vor
     * Zugriff auf die Datenhaltung. Trifft der Eintrag `(context, token)` oder einen Suchschlüssel
     * `(context, keyId, mac)` eines vorhandenen Eintrags, wirft er [StoreViolation] mit
     * [StoreViolationCode.UNIQUENESS_VIOLATED], `typeId` und `attributeId` des Kontexts; nichts wird angelegt.
     */
    fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry)

    /** Erhöht `refCount` um 1; für einen unbekannten Eintrag eine Ausnahme ohne Änderung. */
    fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String)

    /**
     * Senkt `refCount` um 1; bei 0 wird der Eintrag entfernt (SPEC-236 Nr. 2). Für einen unbekannten Eintrag ein
     * Erfolg ohne Wirkung.
     */
    fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String)

    /**
     * Ersetzt Siegelung und alle Suchschlüssel des Eintrags (Lauf `REKEY_VAULT`, SPEC-241 Nr. 2); `context`, `token`
     * und `refCount` bleiben. Für einen unbekannten Eintrag eine Ausnahme ohne Änderung; verletzt ein neuer
     * Suchschlüssel die Eindeutigkeit, [StoreViolation] wie bei [insert] und der Eintrag bleibt unverändert.
     */
    fun reseal(
        tx: Transaction,
        tenantId: TenantId,
        context: AttributeContext,
        token: String,
        sealKeyId: String,
        sealed: ByteArray,
        lookups: List<VaultLookup>,
    )

    /**
     * Entfernt höchstens [limit] Einträge des Mandanten und nennt ihre Zahl. Bei gültigem [limit] meldet 0 einen
     * leeren Tresor des Mandanten. Ein [limit] unter 1 ergibt [IllegalArgumentException] vor Zugriff.
     */
    fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int
}

/** Vergleich für den Quellschutz im Lesestand des Schreibers (SPEC-236, SPEC-356 Nr. 7). */
fun interface PseudonymValueEquality {
    /** `null`, wenn der Quellwächter den Wert dieses Objekts nicht als geführt liest. */
    fun matches(
        tx: Transaction, attribute: AttributeContext, objectId: UUID, mode: Pseudonymization,
        stored: PseudonymizedValue, proposed: TypedValue.Text,
    ): Boolean?
}
