package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.testing.PseudonymOperation
import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect.*
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.text.Normalizer
import java.time.Instant
import java.util.Base64

private const val SEAL_LIMIT = 4294967296L
private const val MINIMUM_BITS = 128

/** Was das Framework von einem Schlüssel erfasst hat (SPEC-236 Nr. 4). */
private class RecordedKey(val purpose: KeyPurpose) {
    var activated = false
    var retired = false
    var revoked = false
    var compromised = false
    var destroyed = false

    fun ended() = retired || revoked || compromised || destroyed
}

/** Der Schlüsselsatz eines Mandanten: was `keys` nennt, das Ergebnis von `activeKeyId` je Zweck, der erfasste Stand. */
private class KeyStock(var keys: List<PseudonymKeyState>, var active: Map<KeyPurpose, String>) {
    val recorded = HashMap<String, RecordedKey>()
    val seen = HashSet<String>()

    fun state(keyId: String) = keys.firstOrNull { it.keyId == keyId }
}

/**
 * Schlüsselstand und Wahl der Pseudonymisierungsoperation für die Objekt-Ports im Speicher (SPEC-236 Nr. 5 und
 * Nr. 7). Siegelzeile und Tresor teilen eine Transaktion. Der Siegelzähler des Providers zählt über deren Abbruch
 * hinaus (SPEC-246). Die Modellform trägt keinen Klartext.
 */
internal class MemoryObjectPseudonyms(private val defect: ObjectPortDefect?) {
    private val declared = HashMap<String, Map<String, PseudonymizationMode>>()
    private val stocks = HashMap<TenantId, KeyStock>()
    private val seals = HashMap<Pair<String, String>, Long>()
    val faults = PseudonymFaults()
    val vault = MemoryObjectVault(defect, faults)

    private fun d(candidate: ObjectPortDefect) = defect == candidate

    fun declare(typeId: String, modes: Map<String, PseudonymizationMode>) {
        declared[typeId] = modes
    }

    /** Die pseudonymisierten Attribute des Typs mit ihrer Art. */
    fun modes(typeId: String): Map<String, PseudonymizationMode> = declared[typeId].orEmpty()

    private fun stock(tenantId: TenantId) = stocks.getOrPut(tenantId) {
        val keys = listOf(
            PseudonymKeyState("mac-1", KeyPurpose.MAC, 256, Instant.EPOCH),
            PseudonymKeyState("vault-1", KeyPurpose.VAULT, 256, Instant.EPOCH),
        )
        KeyStock(keys, mapOf(KeyPurpose.MAC to "mac-1", KeyPurpose.VAULT to "vault-1")).also { stock ->
            stock.seen += keys.map { it.keyId }
            stock.keys.forEach { stock.recorded.getOrPut(it.keyId) { RecordedKey(it.purpose) }.activated = true }
        }
    }

    fun setKeys(tenantId: TenantId, keys: List<PseudonymKeyState>, active: Map<KeyPurpose, String>) {
        val stock = stock(tenantId)
        stock.keys = keys
        stock.active = active
        stock.seen += keys.map { it.keyId }
    }

    fun recordKeys(tenantId: TenantId) {
        val stock = stock(tenantId)
        for (key in stock.keys) {
            val record = stock.recorded.getOrPut(key.keyId) { RecordedKey(key.purpose) }
            record.retired = record.retired || key.retiredAt != null
            record.revoked = record.revoked || key.revokedAt != null
            record.compromised = record.compromised || key.compromisedFrom != null
            record.destroyed = record.destroyed || key.destroyedAt != null
            if (stock.active[key.purpose] == key.keyId && !record.ended()) record.activated = true
        }
        val state = stock.active[KeyPurpose.VAULT]?.let(stock::state) ?: return
        if (!isUsable(state) || stock.recorded.getValue(state.keyId).ended()) return
        vault.reconcile(tenantId) { tx ->
            val previous = vault.sealRow(tx, tenantId)
            if (previous == null || state.validFrom > previous.validFrom) {
                vault.recordSeal(tx, tenantId, SealRow(state.keyId, state.validFrom))
            }
        }
    }

    fun limitSeals(tenantId: TenantId, remaining: Long) {
        seals[sealKey(tenantId, stock(tenantId).active.getValue(KeyPurpose.VAULT))] = remaining
    }

    private fun sealKey(tenantId: TenantId, keyId: String) = Pair(
        if (d(CMD_PSEUDO_LIMIT_SHARED_ACROSS_TENANTS)) "" else tenantId.value,
        if (d(CMD_PSEUDO_NEW_KEY_KEEPS_LIMIT)) "" else keyId,
    )

    /**
     * Die Werte, die [properties] dem Objekt gibt: jeder genannte Klartext der pseudonymisierten Attribute ersetzt
     * durch seine Form; ein Text, der wie eine Form aussieht, ist Klartext (SPEC-235 Nr. 3).
     */
    fun pseudonymize(
        tenantId: TenantId,
        typeId: String,
        properties: Map<String, ObjectValue>,
        retained: (Map<String, ObjectValue>) -> Map<String, ObjectValue> = { emptyMap() },
    ): Map<String, ObjectValue> {
        val modes = modes(typeId)
        if (modes.isEmpty() && !d(CMD_PSEUDO_BLOCKS_PLAIN_MUTATIONS)) return properties
        val named = properties.filterKeys { it in modes }
        val clear = named.mapValues { (_, value) ->
            (value as? TypedValue.Text)?.value ?: throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        if (named.isEmpty() && retained(properties).isEmpty() && !d(CMD_PSEUDO_BLOCKS_PLAIN_MUTATIONS)) {
            return properties
        }
        fun unavailable(): Nothing {
            val message = if (d(CMD_PSEUDO_MESSAGE_NAMES_CLEAR_TEXT)) {
                "PSEUDONYMIZATION_UNAVAILABLE: ${clear.values.firstOrNull().orEmpty()}"
            } else {
                ErrorCode.PSEUDONYMIZATION_UNAVAILABLE.name
            }
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, message)
        }
        return try {
            vault.mutation(tenantId) { tx ->
                val formed = properties + form(tx, tenantId, typeId, clear, ::unavailable)
                for ((attributeId, value) in retained(formed)) {
                    val token = (value as? PseudonymizedValue)?.form?.removePrefix("T1.") ?: continue
                    vault.retain(tx, AttributeContext(tenantId, typeId, attributeId), token)
                }
                formed
            }
        } catch (failure: RuntimeException) {
            handleFailure(failure, ::unavailable)
            properties
        }
    }

    private fun handleFailure(failure: RuntimeException, unavailable: () -> Nothing) {
        val mapped = when (failure) {
            is PseudonymCallFailure -> canMapAdapterFailure(failure)
            is StoreViolation -> true
            is BlfException -> {
                if (failure.code == ErrorCode.PSEUDONYMIZATION_UNAVAILABLE &&
                    d(CMD_PSEUDO_FALLS_BACK_TO_CLEAR_TEXT)
                ) return
                throw failure
            }
            else -> false
        }
        if (!mapped) throw failure
        unavailable()
    }

    private fun canMapAdapterFailure(failure: PseudonymCallFailure): Boolean {
        if (d(CMD_PSEUDO_FAILURE_EXPOSES_ADAPTER_MESSAGE)) {
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.message.orEmpty())
        }
        return when (failure.operation) {
            PseudonymOperation.MAC -> !d(CMD_PSEUDO_PROVIDER_FAILURE_UNMAPPED)
            else -> !d(CMD_PSEUDO_VAULT_FAILURE_UNMAPPED)
        }
    }

    private fun form(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        clear: Map<String, String>,
        unavailable: () -> Nothing,
    ): Map<String, ObjectValue> {
        val stock = stock(tenantId)
        val modes = modes(typeId)
        val stable = clear.keys.any { modes.getValue(it) == PseudonymizationMode.DETERMINISTIC }
        if (clear.isNotEmpty() || d(CMD_PSEUDO_BLOCKS_PLAIN_MUTATIONS)) {
            if (stable || !d(CMD_PSEUDO_TOKENIZED_WITHOUT_MAC)) requireMac(stock, unavailable)
            if (stable || !d(CMD_PSEUDO_MISSING_ONLY_STABLE)) requireRecordedKeys(stock, unavailable)
            if (clear.isEmpty() && limitReached(tenantId, stock)) unavailable()
            if (clear.isNotEmpty()) faults.check(tenantId, PseudonymOperation.MAC)
        }
        return clear.mapValues { (attributeId, plain) ->
            val context = AttributeContext(tenantId, typeId, attributeId)
            when (modes.getValue(attributeId)) {
                PseudonymizationMode.DETERMINISTIC -> stableForm(context, plain, stock, unavailable)
                PseudonymizationMode.TOKENIZED -> tokenForm(tx, context, plain, stock, unavailable)
            }
        }
    }

    fun activeMac(tenantId: TenantId): String? = stock(tenantId).active[KeyPurpose.MAC]

    fun replayMac(tenantId: TenantId, recorded: String): String {
        if (d(CMD_PSEUDO_REPLAY_WITHOUT_RECORDED_MAC)) return recorded
        val key = if (d(CMD_PSEUDO_REPLAY_WITH_CURRENT_MAC)) activeMac(tenantId) else recorded
        val state = key?.let(stock(tenantId)::state)
        if (state?.purpose != KeyPurpose.MAC || state.destroyedAt != null) unavailableWithoutPayload()
        try {
            faults.check(tenantId, PseudonymOperation.MAC)
        } catch (_: PseudonymCallFailure) {
            unavailableWithoutPayload()
        }
        return state.keyId
    }

    fun commandMac(tenantId: TenantId, typeId: String, attributeId: String, keyId: String, plain: String): String =
        encoding("command", AttributeContext(tenantId, typeId, attributeId), keyId, plain)

    /** Ob [stored] die stabile Form von [plain] unter dem Schlüssel ist, den sie nennt. */
    fun isStableForm(context: AttributeContext, stored: PseudonymizedValue, plain: String): Boolean {
        val (method, keyId) = stored.form.split('.')
        return method == "D1" && stored.form == "D1.$keyId.${encoding("D", context, keyId, normalize(plain))}"
    }

    fun checkEarlyCommandMac(tenantId: TenantId, typeId: String, properties: Map<String, ObjectValue>) {
        if (d(CMD_PSEUDO_COMMAND_MAC_BEFORE_CHECKS) && properties.keys.any { it in modes(typeId) }) {
            requireMac(stock(tenantId), ::unavailableWithoutPayload)
        }
    }

    fun checkUnchangedOrRemoved(
        tenantId: TenantId,
        typeId: String,
        stored: Set<String>,
        changes: Map<String, ObjectValue?>,
    ) {
        val affected = when (defect) {
            CMD_PSEUDO_REQUIRES_KEY_FOR_RETAINED -> stored - changes.keys
            CMD_PSEUDO_REQUIRES_KEY_FOR_REMOVAL -> stored intersect changes.filterValues { it == null }.keys
            else -> return
        }
        val modes = modes(typeId)
        val values = affected.mapNotNull(modes::get)
        if (values.isNotEmpty()) requireMac(stock(tenantId), ::unavailableWithoutPayload)
        if (PseudonymizationMode.TOKENIZED in values) {
            requireUsable(stock(tenantId), KeyPurpose.VAULT, ::unavailableWithoutPayload)
        }
    }

    private fun unavailableWithoutPayload(): Nothing = throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)

    private fun stableForm(
        context: AttributeContext,
        plain: String,
        stock: KeyStock,
        unavailable: () -> Nothing,
    ): TypedValue {
        if (d(CMD_PSEUDO_LIMIT_ALSO_DETERMINISTIC)) consumeSeal(context.tenantId, stock, unavailable)
        if (d(CMD_PSEUDO_STABLE_NEEDS_VAULT)) requireUsable(stock, KeyPurpose.VAULT, unavailable)
        val keyId = stock.active[KeyPurpose.MAC] ?: "none"
        return PseudonymizedValue("D1.$keyId.${encoding("D", context, keyId, normalize(plain))}")
    }

    private fun tokenForm(
        tx: Transaction,
        context: AttributeContext,
        plain: String,
        stock: KeyStock,
        unavailable: () -> Nothing,
    ): TypedValue {
        val tenantId = context.tenantId
        val normalized = normalize(plain)
        val keys = stock.keys.filter { it.purpose == KeyPurpose.MAC && it.destroyedAt == null }.map { it.keyId }
        val lookups = keys.map { VaultLookup(it, modelDigest("L", context, it, normalized)) }
        if (d(CMD_PSEUDO_REUSE_WITHOUT_VAULT)) {
            val known = vault.find(tx, context, lookups)
            if (known != null) return vault.retain(tx, context, known.token)
        }
        val readsEarly = d(CMD_PSEUDO_VAULT_FIND_BEFORE_SEAL_ROW)
        val beforeSealRow = if (readsEarly) vault.find(tx, context, lookups) else null
        val row = requireSealRow(tx, tenantId, stock, unavailable)
        val known = if (readsEarly) beforeSealRow else vault.find(tx, context, lookups)
        val needsSeal = known == null || known.sealKeyId != row.keyId
        if (needsSeal || d(CMD_PSEUDO_LIMIT_ALSO_ON_REUSE)) consumeSeal(tenantId, stock, unavailable)
        if (known != null) {
            if (needsSeal) vault.reseal(tx, known, lookups, row)
            return vault.retain(tx, context, known.token)
        }
        return insert(tx, context, lookups, row)
    }

    private fun requireSealRow(
        tx: Transaction,
        tenantId: TenantId,
        stock: KeyStock,
        unavailable: () -> Nothing,
    ): SealRow {
        val active = stock.active[KeyPurpose.VAULT]?.let(stock::state)
        val row = vault.sealRow(tx, tenantId)
        if (d(CMD_PSEUDO_VAULT_NOT_NEEDED)) return row ?: SealRow("none", Instant.EPOCH)
        requireUsable(stock, KeyPurpose.VAULT, unavailable)
        val current = active ?: unavailable()
        val proposed = SealRow(current.keyId, current.validFrom)
        if (d(CMD_PSEUDO_SEAL_ROW_IGNORED)) return proposed
        if (row != null && row.keyId != current.keyId) unavailable()
        if (stock.recorded[current.keyId]?.ended() == true && !d(CMD_PSEUDO_SEAL_ROW_END_IGNORED)) unavailable()
        if (row == null) vault.recordSeal(tx, tenantId, proposed)
        return row ?: proposed
    }

    private fun insert(
        tx: Transaction,
        context: AttributeContext,
        lookups: List<VaultLookup>,
        row: SealRow,
    ): PseudonymizedValue = try {
        vault.insert(tx, context, lookups, row)
    } catch (failure: PseudonymCallFailure) {
        if (d(CMD_PSEUDO_SEAL_BUDGET_ROLLED_BACK)) {
            val key = sealKey(context.tenantId, row.keyId)
            seals[key] = seals.getValue(key) + 1
        }
        throw failure
    }

    private fun normalize(value: String) = Normalizer.normalize(value, Normalizer.Form.NFC)

    private fun encoding(label: String, context: AttributeContext, keyId: String, value: String): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(modelDigest(label, context, keyId, value))

    /** Modellwert über längenkodierte Felder; das Double verwendet keine Schlüsselbytes. */
    private fun modelDigest(label: String, context: AttributeContext, keyId: String, value: String): ByteArray {
        val hash = MessageDigest.getInstance("SHA-256")
        for (field in listOf(label, context.tenantId.value, context.typeId, context.attributeId, keyId, value)) {
            val bytes = field.toByteArray(Charsets.UTF_8)
            hash.update(ByteBuffer.allocate(Int.SIZE_BYTES).putInt(bytes.size).array())
            hash.update(bytes)
        }
        return hash.digest()
    }

    private fun limitReached(tenantId: TenantId, stock: KeyStock): Boolean =
        stock.active[KeyPurpose.VAULT]?.let { (seals[sealKey(tenantId, it)] ?: SEAL_LIMIT) <= 0 } ?: false

    private fun consumeSeal(tenantId: TenantId, stock: KeyStock, unavailable: () -> Nothing) {
        val key = stock.active[KeyPurpose.VAULT] ?: return
        val counter = sealKey(tenantId, key)
        val left = seals[counter] ?: SEAL_LIMIT
        val refused = when {
            d(CMD_PSEUDO_LIMIT_UNCHECKED) -> false
            d(CMD_PSEUDO_LIMIT_ONE_EARLY) -> left <= 1
            d(CMD_PSEUDO_LIMIT_ONE_LATE) -> left < 0
            else -> left <= 0
        }
        if (refused) unavailable()
        seals[counter] = left - 1
    }

    private fun requireMac(stock: KeyStock, unavailable: () -> Nothing) {
        if (d(CMD_PSEUDO_NO_ACTIVE_MAC_ACCEPTED) && stock.active[KeyPurpose.MAC] == null) return
        requireUsable(stock, KeyPurpose.MAC, unavailable)
    }

    /** Der aktive Schlüssel steht verwendbar und hinreichend lang in der gemeldeten Provider-Sicht. */
    private fun requireUsable(stock: KeyStock, purpose: KeyPurpose, unavailable: () -> Nothing) {
        val state = stock.active[purpose]?.let(stock::state) ?: unavailable()
        if (!isUsable(state)) unavailable()
    }

    private fun isUsable(state: PseudonymKeyState): Boolean {
        val retired = state.retiredAt != null && !d(CMD_PSEUDO_RETIRED_KEY_ACCEPTED)
        val revoked = state.revokedAt != null && !d(CMD_PSEUDO_REVOKED_KEY_ACCEPTED)
        val compromised = state.compromisedFrom != null && !d(CMD_PSEUDO_COMPROMISED_KEY_ACCEPTED)
        val destroyed = state.destroyedAt != null && !d(CMD_PSEUDO_DESTROYED_KEY_ACCEPTED)
        val minimum = if (d(CMD_PSEUDO_SHORT_KEY_BOUNDARY)) MINIMUM_BITS + 1 else MINIMUM_BITS
        val short = state.bits < minimum && !d(CMD_PSEUDO_SHORT_KEY_ACCEPTED)
        return !(retired || revoked || compromised || destroyed || short)
    }

    /** Ein erfasster, gebrauchter und nicht vernichteter `MAC`-Schlüssel fehlt in `keys` (SPEC-236 Nr. 4 und Nr. 5). */
    private fun requireRecordedKeys(stock: KeyStock, unavailable: () -> Nothing) {
        val listed = stock.keys.map { it.keyId }.toSet()
        val used = stock.recorded.filterValues {
            val needed = it.purpose == KeyPurpose.MAC || d(CMD_PSEUDO_MISSING_OLD_VAULT_BLOCKS)
            needed && (!it.destroyed || d(CMD_PSEUDO_MISSING_DESTROYED_COUNTS)) && usedBy(it)
        }.keys
        val counted = if (d(CMD_PSEUDO_MISSING_UNRECORDED_COUNTS)) used + stock.seen else used
        if (counted.any { it !in listed }) unavailable()
    }

    private fun usedBy(record: RecordedKey) =
        (record.activated && !d(CMD_PSEUDO_MISSING_ACTIVATED_IGNORED)) ||
            (record.retired && !d(CMD_PSEUDO_MISSING_RETIRED_IGNORED)) ||
            (record.revoked && !d(CMD_PSEUDO_MISSING_REVOKED_IGNORED)) ||
            (record.compromised && !d(CMD_PSEUDO_MISSING_COMPROMISED_IGNORED)) ||
            d(CMD_PSEUDO_MISSING_UNUSED_COUNTS)
}
