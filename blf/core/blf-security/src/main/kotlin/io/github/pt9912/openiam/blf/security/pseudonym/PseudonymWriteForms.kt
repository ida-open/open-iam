package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import java.text.Normalizer

/** Speicherform einer Objektversion samt ihren Gleichheitsformen bei D1 (SPEC-235 Nr. 7). */
class PseudonymWriteResult internal constructor(
    val value: PseudonymizedValue,
    val equalityForms: List<EqualityForm>,
)

/** Formbildung und Tresorverweis für eine Objektversion in der Transaktion des Schreibers (SPEC-236 Nr. 1 und 2). */
class PseudonymWriteForms(
    private val keys: PseudonymKeyProvider,
    private val vault: PseudonymVault,
    recorded: RecordPseudonymKeyStore,
) {
    private val equality = PseudonymEqualityForms(keys, vault, recorded)
    private val sealBinding = PseudonymSealBinding(recorded, keys)

    /**
     * Bildet den neuen Wert vor der Eindeutigkeits- und Regelprüfung (SPEC-235 Nr. 4). Ein T1-Ergebnis zählt
     * bereits einen Versionsverweis; der Aufrufer schreibt die Version in derselben Transaktion fest oder bricht
     * die Transaktion ab. Der Aufrufer führt die Tresoroperationen je Attribut in der vorgeschriebenen Reihenfolge
     * aus, bindet den aktuellen Tresoreintrag bei wiederverwendeter Form bis zum Commit konsistent und behandelt die
     * Wiederholung der Mutation nach SPEC-237 Nr. 4.
     */
    fun formForVersion(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, proposed: TypedValue.Text,
    ): PseudonymWriteResult = when (mode) {
        Pseudonymization.DETERMINISTIC -> equality.deterministicForWrite(tx, attribute, proposed)
        Pseudonymization.TOKENIZED -> equality.read(tx, attribute, mode, proposed) { stock ->
            val seal = sealBinding.acquire(tx, attribute.tenantId)
            val lookups = equality.tokenLookups(attribute, proposed, stock)
            val entry = equality.findEntry(tx, attribute, stock, lookups)
            val token = if (entry == null) create(tx, attribute, proposed, stock, seal, lookups)
            else reuse(tx, attribute, proposed, stock, seal, lookups, entry)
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
                // Ein konkurrierender Suchschlüssel verlangt die Wiederholung der gesamten Mutation.
                if (equality.findEntry(tx, attribute, stock, lookups) != null) {
                    throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                }
                // Bei einer Tokenkollision wird ein neues Token mit seiner zugehörigen Siegelung gebildet.
                checkNotNull(vault.get(tx, attribute.tenantId, attribute, token))
            }
        }
    }

    private fun reuse(
        tx: Transaction, attribute: AttributeContext, proposed: TypedValue.Text, stock: MacStock,
        seal: PseudonymSealState, lookups: List<VaultLookup>, entry: VaultEntry,
    ): String {
        if (entry.sealKeyId != seal.keyId) {
            val previous = entry.lookups.filter { stock.keys[it.keyId]?.destroyedAt == null }
            val combined = (previous + lookups).associateBy { it.keyId }.values.toList()
            vault.reseal(tx, attribute.tenantId, attribute, entry.token, seal.keyId,
                sealed(attribute, proposed, seal, entry.token), combined)
        }
        vault.addRef(tx, attribute.tenantId, attribute, entry.token)
        return entry.token
    }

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
