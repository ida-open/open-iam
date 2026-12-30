package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.model.isWellFormedUtf16
import io.github.pt9912.openiam.blf.security.frist.KeysWithinDeadline
import java.security.MessageDigest
import java.text.Normalizer

/** Gleichheitsformen aus dem verfügbaren Schlüsselbestand und dem Tresor desselben Mandanten (SPEC-236/237). */
class PseudonymEqualityForms(
    private val keys: PseudonymKeyProvider,
    private val vault: PseudonymVault,
    private val recorded: RecordedMacKeys,
) {
    /** Liefert die lesbaren Formen des Klartexts. Die Tresorsuche erhält einen bestehenden Eintrag unverändert. */
    fun forms(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, proposed: TypedValue.Text,
    ): Set<PseudonymizedValue> = read(tx, attribute, mode, proposed) { stock ->
        forms(tx, attribute, mode, proposed, stock)
    }

    /** Beim Regelvergleich gilt für den Abruf von `keys` die Frist aus SPEC-393, auch ohne Policy. */
    fun ruleForms(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, proposed: TypedValue.Text,
    ): Set<PseudonymizedValue> = read(tx, attribute, mode, proposed, KeysWithinDeadline(keys)) { stock ->
        forms(tx, attribute, mode, proposed, stock)
    }

    /** Speicherform und Gleichheitsformen der Mutation stammen aus demselben Schlüsselbestand (SPEC-236 Nr. 1). */
    internal fun deterministicForWrite(
        tx: Transaction, attribute: AttributeContext, proposed: TypedValue.Text,
    ): PseudonymWriteResult = read(tx, attribute, Pseudonymization.DETERMINISTIC, proposed) { stock ->
        val forms = deterministicForms(attribute, proposed, stock)
        PseudonymWriteResult(forms.getValue(stock.active), forms.map { EqualityForm(it.key, it.value.form) })
    }

    /** Prüft die Schlüsselreferenzen der tatsächlich gespeicherten Form und vergleicht anhand der Leseschlüssel. */
    fun matches(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization,
        persisted: PseudonymizedValue, proposed: TypedValue.Text,
    ): Boolean = read(tx, attribute, mode, proposed) { stock ->
        checkStoredForm(tx, attribute, mode, persisted, stock.keys)
        val stored = persisted.form.toByteArray(Charsets.UTF_8)
        forms(tx, attribute, mode, proposed, stock).any {
            MessageDigest.isEqual(stored, it.form.toByteArray(Charsets.UTF_8))
        }
    }

    internal fun <T> read(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, proposed: TypedValue.Text,
        bounded: KeysWithinDeadline? = null, use: (MacStock) -> T,
    ): T {
        if (tx.scope != TransactionScope.Tenant(attribute.tenantId)) throw ScopeViolation()
        if (mode == Pseudonymization.NONE || !proposed.value.isWellFormedUtf16()) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val required = recorded.read(tx, attribute.tenantId)
        return pseudonymOperation {
            use(keyStock(attribute.tenantId, required, bounded))
        }
    }

    private fun keyStock(tenantId: TenantId, required: Set<String>, bounded: KeysWithinDeadline?): MacStock {
        val active = keys.activeKeyId(tenantId, KeyPurpose.MAC)
        val states = if (bounded == null) keys.keys(tenantId) else checkNotNull(bounded.read(tenantId))
        val byId = states.associateBy { it.keyId }
        check(states.size == byId.size && states.all { KEY_ID.matches(it.keyId) })
        val macKeys = byId.filterValues { it.purpose == KeyPurpose.MAC }
        check(macKeys.keys.containsAll(required))
        val state = checkNotNull(macKeys[active])
        check(state.bits >= MIN_KEY_BITS && state.retiredAt == null && state.revokedAt == null &&
            state.compromisedFrom == null && state.destroyedAt == null)
        return MacStock(active, macKeys)
    }

    private fun forms(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, proposed: TypedValue.Text,
        stock: MacStock,
    ): Set<PseudonymizedValue> =
        if (mode == Pseudonymization.DETERMINISTIC) {
            deterministicForms(attribute, proposed, stock).values.toSet()
        } else {
            val entry = findEntry(tx, attribute, stock, tokenLookups(attribute, proposed, stock))
            if (entry == null) emptySet() else setOf(PseudonymizedValue("T1.${entry.token}"))
        }

    private fun deterministicForms(
        attribute: AttributeContext, proposed: TypedValue.Text, stock: MacStock,
    ): Map<String, PseudonymizedValue> =
        lookups(attribute, proposed, stock, "D").associate { lookup ->
            lookup.keyId to PseudonymizedValue("D1.${lookup.keyId}.${encodeForm(lookup.mac)}")
        }

    internal fun tokenLookups(
        attribute: AttributeContext, proposed: TypedValue.Text, stock: MacStock,
    ): List<VaultLookup> = lookups(attribute, proposed, stock, "L")

    private fun lookups(
        attribute: AttributeContext, proposed: TypedValue.Text, stock: MacStock, label: String,
    ): List<VaultLookup> {
        val input = macInput(attribute, label, proposed.value)
        return try {
            stock.keys.values.filter { it.destroyedAt == null }.map { key ->
                VaultLookup(key.keyId, mac(attribute, key.keyId, input))
            }
        } finally {
            input.fill(0)
        }
    }

    internal fun findEntry(
        tx: Transaction, attribute: AttributeContext, stock: MacStock, lookups: List<VaultLookup>,
    ): VaultEntry? {
        val matches = lookups.mapNotNull { lookup ->
            vault.find(tx, attribute.tenantId, attribute, lookup.keyId, lookup.mac)?.also { entry ->
                checkEntry(entry, attribute, stock.keys)
                check(entry.lookups.any { it.keyId == lookup.keyId && MessageDigest.isEqual(it.mac, lookup.mac) })
            }
        }
        check(matches.map { it.token }.distinct().size <= 1)
        return matches.firstOrNull()
    }

    private fun checkStoredForm(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, persisted: PseudonymizedValue,
        stock: Map<String, PseudonymKeyState>,
    ) {
        if (mode == Pseudonymization.DETERMINISTIC) {
            val match = checkNotNull(DETERMINISTIC.matchEntire(persisted.form))
            check(match.groupValues[1] in stock && isCanonicalFormBytes(match.groupValues[2]))
        } else {
            val token = checkNotNull(TOKENIZED.matchEntire(persisted.form)).groupValues[1]
            check(isCanonicalFormBytes(token))
            val entry = checkNotNull(vault.get(tx, attribute.tenantId, attribute, token))
            check(entry.token == token)
            checkEntry(entry, attribute, stock)
        }
    }

    internal fun checkEntry(entry: VaultEntry, attribute: AttributeContext, stock: Map<String, PseudonymKeyState>) {
        check(entry.context == attribute && entry.refCount > 0 && isCanonicalFormBytes(entry.token))
        val lookups = entry.lookups.map { lookup ->
            check(KEY_ID.matches(lookup.keyId) && lookup.mac.size == FORM_BYTES)
            lookup.keyId
        }
        check(lookups.isNotEmpty() && lookups.toSet().size == lookups.size)
        check(lookups.all { it in stock } || lookups.any { stock[it]?.let { key -> key.destroyedAt == null } == true })
    }

    private fun mac(attribute: AttributeContext, keyId: String, input: ByteArray): ByteArray =
        keys.mac(attribute.tenantId, keyId, input).also { check(it.size == FORM_BYTES) }

    private fun macInput(attribute: AttributeContext, label: String, clear: String): ByteArray =
        lengthPrefixedUtf8(listOf(DOMAIN, label, attribute.tenantId.value, attribute.typeId, attribute.attributeId,
            Normalizer.normalize(clear, Normalizer.Form.NFC)))

    private companion object {
        const val DOMAIN = "open-iam/pseudonym/v1"
        const val MIN_KEY_BITS = 128
        val KEY_ID = Regex("[A-Za-z0-9_-]{1,64}")
        val DETERMINISTIC = Regex("D1\\.([A-Za-z0-9_-]{1,64})\\.([A-Za-z0-9_-]{43})")
        val TOKENIZED = Regex("T1\\.([A-Za-z0-9_-]{43})")
    }
}

internal class MacStock(val active: String, val keys: Map<String, PseudonymKeyState>)

/** Die Hintergrundarbeit reicht den Abbruch unverändert an TenantRun weiter (SPEC-486 Nr. 1 b)). */
internal inline fun <T> pseudonymOperation(
    propagateInterruption: Boolean = false, operation: () -> T,
): T = try {
    operation()
} catch (failure: TransactionFailed) {
    throw failure
} catch (failure: ScopeViolation) {
    throw failure
} catch (failure: Exception) {
    if (propagateInterruption && failure is InterruptedException) throw failure
    throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
}
