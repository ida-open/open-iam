package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import java.security.MessageDigest
import java.text.Normalizer

/** Speicherform einer Objektversion samt ihren Gleichheitsformen bei D1 (SPEC-235 Nr. 7). */
class PseudonymWriteResult internal constructor(
    val value: PseudonymizedValue,
    val equalityForms: List<EqualityForm>,
)

/** Ein gesetzter Wert einer Objektversion: Klartext und Verfahren seines Attributs. */
class PseudonymWriteValue(val mode: Pseudonymization, val clear: TypedValue.Text)

/**
 * Formbildung und Tresorverweise einer Objektversion in der Transaktion des Schreibers (SPEC-236 Nr. 1 und 2). Ein
 * T1-Ergebnis zählt bereits den Verweis der Version: Der Aufrufer schreibt sie in derselben Transaktion fest oder
 * bricht ab. Trifft das Anlegen der Siegelzeile oder eines Eintrags auf eine parallele Mutation, trägt der `CONFLICT`
 * das Kennzeichen `PseudonymConflict` (SPEC-237 Nr. 4).
 */
class PseudonymWriteForms(
    private val keys: PseudonymKeyProvider,
    private val vault: PseudonymVault,
    recorded: RecordPseudonymKeyStore,
) {
    private val equality = PseudonymEqualityForms(keys, vault, recorded)
    private val sealBinding = PseudonymSealBinding(recorded, keys)

    /**
     * Bildet die Formen der gesetzten Werte [set] und zählt die unverändert fortgeführten Token [carried], je
     * `attributeId`. Die Siegelzeile steht vor dem ersten Tresoraufruf und wird einmal erworben (SPEC-236 Nr. 7 a)),
     * der Tresor folgt aufsteigend nach `attributeId` (SPEC-236 Nr. 2). Ohne gesetzten `TOKENIZED`-Wert bleibt die
     * Siegelzeile unberührt, ohne gesetzten Wert auch die Schlüsselverwaltung.
     */
    fun formsForVersion(
        tx: Transaction, tenantId: TenantId, typeId: String,
        set: Map<String, PseudonymWriteValue>, carried: Map<String, PseudonymizedValue>,
    ): Map<String, PseudonymWriteResult> {
        requireKeyScope(tx, tenantId)
        val seal = if (set.values.none { it.mode == Pseudonymization.TOKENIZED }) null
            else sealOperation { sealBinding.acquire(tx, tenantId) }
        val formed = LinkedHashMap<String, PseudonymWriteResult>()
        for (attributeId in (set.keys + carried.keys).sorted()) {
            val attribute = AttributeContext(tenantId, typeId, attributeId)
            val value = set[attributeId]
            if (value == null) retainToken(tx, attribute, carried.getValue(attributeId))
            else formed[attributeId] = form(tx, attribute, value, seal)
        }
        return formed
    }

    /** Die Form eines einzelnen gesetzten Werts, sonst wie [formsForVersion]. */
    fun formForVersion(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, proposed: TypedValue.Text,
    ): PseudonymWriteResult {
        val set = mapOf(attribute.attributeId to PseudonymWriteValue(mode, proposed))
        return formsForVersion(tx, attribute.tenantId, attribute.typeId, set, emptyMap())
            .getValue(attribute.attributeId)
    }

    /**
     * Die Siegelzeile liest und schreibt der `RecordStore`. Ein SQL-Fehler ist dort keine `RuntimeException` und geht
     * unverändert an die Einstufung der `UnitOfWork`; eine unlesbare Zeile ist ein Ausfall der Pseudonymisierung.
     */
    private inline fun <T> sealOperation(operation: () -> T): T = try {
        operation()
    } catch (failure: RuntimeException) {
        if (failure is TransactionFailed || failure is ScopeViolation) throw failure
        throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
    }

    private fun form(
        tx: Transaction, attribute: AttributeContext, set: PseudonymWriteValue, acquired: PseudonymSealState?,
    ): PseudonymWriteResult = when (set.mode) {
        Pseudonymization.DETERMINISTIC -> equality.deterministicForWrite(tx, attribute, set.clear)
        Pseudonymization.TOKENIZED -> equality.read(tx, attribute, set.mode, set.clear) { stock ->
            val seal = checkNotNull(acquired)
            val proposed = set.clear
            val lookups = equality.tokenLookups(attribute, proposed, stock)
            val found = equality.findEntry(tx, attribute, stock, lookups)
            val token = if (found == null) create(tx, attribute, proposed, stock, seal, lookups)
            else reuse(tx, attribute, proposed, stock, seal, lookups, found)
            PseudonymWriteResult(PseudonymizedValue("T1.$token"), emptyList())
        }
        Pseudonymization.NONE -> throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    /** Zählt eine neue Version mit unverändert fortgeführtem T1-Wert ohne Schlüsselzugriff (SPEC-236 Nr. 5 c)). */
    fun retainToken(tx: Transaction, attribute: AttributeContext, stored: PseudonymizedValue) {
        requireKeyScope(tx, attribute.tenantId)
        pseudonymOperation {
            val token = stored.form.removePrefix("T1.")
            check(stored.form.startsWith("T1.") && isCanonicalFormBytes(token))
            vault.addRef(tx, attribute.tenantId, attribute, token)
        }
    }

    private fun create(
        tx: Transaction, attribute: AttributeContext, proposed: TypedValue.Text,
        stock: MacStock, seal: PseudonymSealState, lookups: List<VaultLookup>,
    ): String {
        while (true) {
            val bytes = keys.randomBytes(FORM_BYTES)
            check(bytes.size == FORM_BYTES)
            val token = encodeForm(bytes)
            val entry = VaultEntry(attribute, token, lookups, seal.keyId, sealed(attribute, proposed, seal, token), 1)
            try {
                vault.insert(tx, attribute.tenantId, entry)
                return token
            } catch (failure: StoreViolation) {
                if (failure.code != StoreViolationCode.UNIQUENESS_VIOLATED ||
                    failure.typeId != attribute.typeId || failure.attributeId != attribute.attributeId) throw failure
                // Eine Tokenkollision bekommt ein neues Token samt Siegelung; jede andere Verletzung stammt vom
                // Suchschlüssel einer parallelen Mutation und wiederholt den ganzen Aufruf.
                if (equality.findEntry(tx, attribute, stock, lookups) != null ||
                    vault.get(tx, attribute.tenantId, attribute, token) == null) throw pseudonymConflict()
            }
        }
    }

    /**
     * Verwendet den Eintrag auf dem gebundenen Stand (SPEC-236 Nr. 8 j)): [found] nennt allein sein Token. Ist der
     * Eintrag verschwunden oder trägt er keinen der Suchschlüssel mehr, ist das ein `CONFLICT` ohne Kennzeichen.
     */
    private fun reuse(
        tx: Transaction, attribute: AttributeContext, proposed: TypedValue.Text, stock: MacStock,
        seal: PseudonymSealState, lookups: List<VaultLookup>, found: VaultEntry,
    ): String {
        val entry = vault.getForUpdate(tx, attribute.tenantId, attribute, found.token) ?: throw changedEntry()
        check(entry.token == found.token)
        equality.checkEntry(entry, attribute, stock.keys)
        if (lookups.none { entry.carries(it) }) throw changedEntry()
        if (entry.sealKeyId != seal.keyId) {
            val previous = entry.lookups.filter { stock.keys[it.keyId]?.destroyedAt == null }
            val combined = (previous + lookups).associateBy { it.keyId }.values.toList()
            vault.reseal(tx, attribute.tenantId, attribute, entry.token, seal.keyId,
                sealed(attribute, proposed, seal, entry.token), combined)
        }
        vault.addRef(tx, attribute.tenantId, attribute, entry.token)
        return entry.token
    }

    private fun VaultEntry.carries(lookup: VaultLookup): Boolean =
        lookups.any { it.keyId == lookup.keyId && MessageDigest.isEqual(it.mac, lookup.mac) }

    private fun changedEntry() = TransactionFailed(TransactionFailed.Kind.CONFLICT)

    private fun sealed(
        attribute: AttributeContext, proposed: TypedValue.Text, seal: PseudonymSealState, token: String,
    ): ByteArray {
        val clear = Normalizer.normalize(proposed.value, Normalizer.Form.NFC).toByteArray(Charsets.UTF_8)
        return try {
            keys.seal(attribute.tenantId, seal.keyId, clear, vaultAssociatedData(attribute, token))
        } finally {
            clear.fill(0)
        }
    }
}
