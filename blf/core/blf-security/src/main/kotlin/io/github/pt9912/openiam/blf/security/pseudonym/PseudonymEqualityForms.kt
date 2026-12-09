package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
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
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.model.isWellFormedUtf16
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Base64

/** Erfasste, gebrauchte und noch nicht als vernichtet erfasste MAC-Kennungen (SPEC-236 Nr. 4 und 5). */
fun interface RecordedMacKeys {
    fun read(tx: Transaction, tenantId: TenantId): Set<String>
}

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

    /** Prüft die Schlüsselreferenzen der tatsächlich gespeicherten Form und vergleicht anhand der Leseschlüssel. */
    fun matches(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization,
        persisted: PseudonymizedValue, proposed: TypedValue.Text,
    ): Boolean = read(tx, attribute, mode, proposed) { stock ->
        checkStoredForm(tx, attribute, mode, persisted, stock)
        val stored = persisted.form.toByteArray(Charsets.UTF_8)
        forms(tx, attribute, mode, proposed, stock).any {
            MessageDigest.isEqual(stored, it.form.toByteArray(Charsets.UTF_8))
        }
    }

    private inline fun <T> read(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, proposed: TypedValue.Text,
        use: (Map<String, PseudonymKeyState>) -> T,
    ): T {
        if (tx.scope != TransactionScope.Tenant(attribute.tenantId)) throw ScopeViolation()
        if (mode == Pseudonymization.NONE || !proposed.value.isWellFormedUtf16()) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val required = recorded.read(tx, attribute.tenantId)
        return try {
            use(keyStock(attribute.tenantId, required))
        } catch (_: Exception) {
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        }
    }

    private fun keyStock(tenantId: TenantId, required: Set<String>): Map<String, PseudonymKeyState> {
        val active = keys.activeKeyId(tenantId, KeyPurpose.MAC)
        val states = keys.keys(tenantId)
        val byId = states.associateBy { it.keyId }
        check(states.size == byId.size && states.all { KEY_ID.matches(it.keyId) })
        val macKeys = byId.filterValues { it.purpose == KeyPurpose.MAC }
        check(macKeys.keys.containsAll(required))
        val state = checkNotNull(macKeys[active])
        check(state.bits >= MIN_KEY_BITS && state.retiredAt == null && state.revokedAt == null &&
            state.compromisedFrom == null && state.destroyedAt == null)
        return macKeys
    }

    private fun forms(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, proposed: TypedValue.Text,
        stock: Map<String, PseudonymKeyState>,
    ): Set<PseudonymizedValue> {
        val input = macInput(attribute, if (mode == Pseudonymization.DETERMINISTIC) "D" else "L", proposed.value)
        return try {
            val readable = stock.values.filter { it.destroyedAt == null }
            if (mode == Pseudonymization.DETERMINISTIC) {
                readable.mapTo(linkedSetOf()) { key ->
                    PseudonymizedValue("D1.${key.keyId}.${ENCODER.encodeToString(mac(attribute, key.keyId, input))}")
                }
            } else {
                tokens(tx, attribute, input, stock, readable).mapTo(linkedSetOf()) { PseudonymizedValue("T1.$it") }
            }
        } finally {
            input.fill(0)
        }
    }

    private fun tokens(
        tx: Transaction, attribute: AttributeContext, input: ByteArray, stock: Map<String, PseudonymKeyState>,
        readable: List<PseudonymKeyState>,
    ): Set<String> {
        val matches = readable.mapNotNullTo(linkedSetOf()) { key ->
            val mac = mac(attribute, key.keyId, input)
            vault.find(tx, attribute.tenantId, attribute, key.keyId, mac)?.let { entry ->
                checkEntry(entry, attribute, stock)
                check(entry.lookups.any { it.keyId == key.keyId && MessageDigest.isEqual(it.mac, mac) })
                entry.token
            }
        }
        check(matches.size <= 1)
        return matches
    }

    private fun checkStoredForm(
        tx: Transaction, attribute: AttributeContext, mode: Pseudonymization, persisted: PseudonymizedValue,
        stock: Map<String, PseudonymKeyState>,
    ) {
        if (mode == Pseudonymization.DETERMINISTIC) {
            val match = checkNotNull(DETERMINISTIC.matchEntire(persisted.form))
            check(match.groupValues[1] in stock && isCanonicalBytes(match.groupValues[2]))
        } else {
            val token = checkNotNull(TOKENIZED.matchEntire(persisted.form)).groupValues[1]
            check(isCanonicalBytes(token))
            val entry = checkNotNull(vault.get(tx, attribute.tenantId, attribute, token))
            check(entry.token == token)
            checkEntry(entry, attribute, stock)
        }
    }

    private fun checkEntry(entry: VaultEntry, attribute: AttributeContext, stock: Map<String, PseudonymKeyState>) {
        check(entry.context == attribute && entry.refCount > 0 && isCanonicalBytes(entry.token))
        val lookups = entry.lookups.map { lookup ->
            check(KEY_ID.matches(lookup.keyId) && lookup.mac.size == FORM_BYTES)
            lookup.keyId
        }
        check(lookups.isNotEmpty() && lookups.toSet().size == lookups.size)
        check(lookups.all { it in stock } || lookups.any { stock[it]?.let { key -> key.destroyedAt == null } == true })
    }

    private fun mac(attribute: AttributeContext, keyId: String, input: ByteArray): ByteArray =
        keys.mac(attribute.tenantId, keyId, input).also { check(it.size == FORM_BYTES) }

    private fun isCanonicalBytes(value: String): Boolean {
        if (value.length != FORM_LENGTH) return false
        val bytes = DECODER.decode(value)
        return bytes.size == FORM_BYTES && ENCODER.encodeToString(bytes) == value
    }

    private fun macInput(attribute: AttributeContext, label: String, clear: String): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            for (value in listOf(DOMAIN, label, attribute.tenantId.value, attribute.typeId, attribute.attributeId,
                Normalizer.normalize(clear, Normalizer.Form.NFC))) {
                val field = value.toByteArray(Charsets.UTF_8)
                output.writeInt(field.size)
                output.write(field)
            }
        }
        return bytes.toByteArray()
    }

    private companion object {
        const val DOMAIN = "open-iam/pseudonym/v1"
        const val MIN_KEY_BITS = 128
        const val FORM_BYTES = 32
        const val FORM_LENGTH = 43
        val ENCODER: Base64.Encoder = Base64.getUrlEncoder().withoutPadding()
        val DECODER: Base64.Decoder = Base64.getUrlDecoder()
        val KEY_ID = Regex("[A-Za-z0-9_-]{1,64}")
        val DETERMINISTIC = Regex("D1\\.([A-Za-z0-9_-]{1,64})\\.([A-Za-z0-9_-]{43})")
        val TOKENIZED = Regex("T1\\.([A-Za-z0-9_-]{43})")
    }
}
