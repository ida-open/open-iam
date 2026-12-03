package io.github.pt9912.openiam.blf.api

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
 */
interface PseudonymVault {
    /** Der Eintrag zu einem Suchschlüssel `(context, keyId, mac)`. */
    fun find(tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray): VaultEntry?

    fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry?

    /** Legt den Eintrag an; ein Eintrag mit gleichem `(context, token)` oder gleichem Suchschlüssel wird abgewiesen. */
    fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry)

    fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String)

    /** Senkt `refCount`; bei 0 wird der Eintrag entfernt (SPEC-236 Nr. 2). */
    fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String)

    /** Ersetzt Siegelung und Suchschlüssel des Eintrags (Lauf `REKEY_VAULT`, SPEC-241 Nr. 2). */
    fun reseal(
        tx: Transaction,
        tenantId: TenantId,
        context: AttributeContext,
        token: String,
        sealKeyId: String,
        sealed: ByteArray,
        lookups: List<VaultLookup>,
    )

    /** Entfernt alle Einträge des Mandanten. */
    fun eraseTenant(tx: Transaction, tenantId: TenantId)
}
