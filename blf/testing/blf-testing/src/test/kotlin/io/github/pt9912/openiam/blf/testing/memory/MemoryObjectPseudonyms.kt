package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect.*
import java.time.Instant

private const val SEAL_LIMIT = 4294967296L
private const val MINIMUM_BITS = 128

/** Was das Framework von einem Schlüssel erfasst hat (SPEC-236 Nr. 4). */
private class RecordedKey(val purpose: KeyPurpose) {
    var activated = false
    var retired = false
    var revoked = false
    var compromised = false
    var destroyed = false
}

/** Der Schlüsselsatz eines Mandanten: was `keys` nennt, das Ergebnis von `activeKeyId` je Zweck, der erfasste Stand. */
private class KeyStock(var keys: List<PseudonymKeyState>, var active: Map<KeyPurpose, String>) {
    val recorded = HashMap<String, RecordedKey>()
    val seen = HashSet<String>()

    fun state(keyId: String) = keys.firstOrNull { it.keyId == keyId }
}

/**
 * Schlüsselsatz, Siegelzähler und Pseudonymisierung hinter den Objekt-Ports im Speicher: Das Pseudonymisieren der
 * genannten Werte einer Mutation endet mit `PSEUDONYMIZATION_UNAVAILABLE`, wenn der `MAC`-Schlüssel (jeder genannte
 * Wert, SPEC-443 Nr. 3) oder der `VAULT`-Schlüssel (neuer Tresoreintrag, SPEC-236 Nr. 7 a)) nicht aktiv ist, der
 * aktive nicht taugt (SPEC-236 Nr. 5), ein erfasster `MAC`-Schlüssel in `keys` fehlt (SPEC-236 Nr. 5) oder die
 * Siegelungsgrenze erreicht ist (SPEC-246). Eine Mutation ohne genannten pseudonymisierten Wert fragt nichts davon.
 * Ohne Ausfall eines Aufrufs von Provider und Tresor, ohne Siegelzeile (SPEC-236 Nr. 7) und ohne `SPEC-440` Nr. 2 d).
 */
internal class MemoryObjectPseudonyms(private val defect: ObjectPortDefect?) {
    private val declared = HashMap<String, Map<String, PseudonymizationMode>>()
    private val stocks = HashMap<TenantId, KeyStock>()
    private val tokens = HashMap<List<String>, String>()
    private val seals = HashMap<Pair<String, String>, Long>()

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
            val ended = record.retired || record.revoked || record.compromised || record.destroyed
            if (stock.active[key.purpose] == key.keyId && !ended) record.activated = true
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
    fun pseudonymize(tenantId: TenantId, typeId: String, properties: Map<String, TypedValue>): Map<String, TypedValue> {
        val modes = modes(typeId)
        val named = properties.filterKeys { it in modes }
        if (named.isEmpty() && !d(CMD_PSEUDO_BLOCKS_PLAIN_MUTATIONS)) return properties
        return try {
            properties + form(tenantId, typeId, modes, named)
        } catch (failure: BlfException) {
            if (failure.code == ErrorCode.PSEUDONYMIZATION_UNAVAILABLE && d(CMD_PSEUDO_FALLS_BACK_TO_CLEAR_TEXT)) {
                properties
            } else {
                throw failure
            }
        }
    }

    private fun form(
        tenantId: TenantId,
        typeId: String,
        modes: Map<String, PseudonymizationMode>,
        named: Map<String, TypedValue>,
    ): Map<String, TypedValue> {
        val stock = stock(tenantId)
        val clear = named.mapValues { (_, value) ->
            (value as? TypedValue.Text)?.value ?: throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        fun unavailable(): Nothing {
            val message = if (d(CMD_PSEUDO_MESSAGE_NAMES_CLEAR_TEXT)) {
                "PSEUDONYMIZATION_UNAVAILABLE: ${clear.values.firstOrNull().orEmpty()}"
            } else {
                ErrorCode.PSEUDONYMIZATION_UNAVAILABLE.name
            }
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, message)
        }
        val stable = named.filterKeys { modes.getValue(it) == PseudonymizationMode.DETERMINISTIC }
        if (stable.isNotEmpty() || !d(CMD_PSEUDO_TOKENIZED_WITHOUT_MAC)) requireMac(stock, ::unavailable)
        if (stable.isNotEmpty() || !d(CMD_PSEUDO_MISSING_ONLY_STABLE)) requireRecordedKeys(stock, ::unavailable)
        if (named.isEmpty() && limitReached(tenantId, stock)) unavailable()
        val fresh = HashMap<List<String>, String>()
        val formed = named.mapValues { (attributeId, _) ->
            val plain = clear.getValue(attributeId)
            when (modes.getValue(attributeId)) {
                PseudonymizationMode.DETERMINISTIC ->
                    stableForm(tenantId, listOf(tenantId.value, typeId, attributeId, plain), stock, ::unavailable)
                PseudonymizationMode.TOKENIZED ->
                    tokenForm(tenantId, listOf(tenantId.value, typeId, attributeId, plain), stock, fresh, ::unavailable)
            }
        }
        tokens += fresh
        return formed
    }

    fun checkEarlyCommandMac(tenantId: TenantId, typeId: String, properties: Map<String, TypedValue>) {
        if (d(CMD_PSEUDO_COMMAND_MAC_BEFORE_CHECKS) && properties.keys.any { it in modes(typeId) }) {
            requireMac(stock(tenantId), ::unavailableWithoutPayload)
        }
    }

    fun checkUnchangedOrRemoved(
        tenantId: TenantId,
        typeId: String,
        stored: Set<String>,
        changes: Map<String, TypedValue?>,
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
        tenantId: TenantId,
        context: List<String>,
        stock: KeyStock,
        unavailable: () -> Nothing,
    ): TypedValue {
        if (d(CMD_PSEUDO_LIMIT_ALSO_DETERMINISTIC)) consumeSeal(tenantId, stock, unavailable)
        if (d(CMD_PSEUDO_STABLE_NEEDS_VAULT)) requireUsable(stock, KeyPurpose.VAULT, unavailable)
        val mac = Integer.toHexString(context.hashCode())
        return PseudonymizedValue("D1.${stock.active[KeyPurpose.MAC] ?: "none"}.$mac")
    }

    private fun tokenForm(
        tenantId: TenantId,
        context: List<String>,
        stock: KeyStock,
        fresh: MutableMap<List<String>, String>,
        unavailable: () -> Nothing,
    ): TypedValue {
        val known = tokens[context] ?: fresh[context]
        if (known != null) {
            if (d(CMD_PSEUDO_LIMIT_ALSO_ON_REUSE)) seal(tenantId, stock, unavailable)
            return PseudonymizedValue("T1.$known")
        }
        seal(tenantId, stock, unavailable)
        val token = "token-${tokens.size + fresh.size + 1}"
        fresh[context] = token
        return PseudonymizedValue("T1.$token")
    }

    /** Siegelt unter dem aktiven `VAULT`-Schlüssel: Er muss aktiv sein und taugen, und die Grenze gilt (SPEC-246). */
    private fun seal(tenantId: TenantId, stock: KeyStock, unavailable: () -> Nothing) {
        if (!d(CMD_PSEUDO_VAULT_NOT_NEEDED)) requireUsable(stock, KeyPurpose.VAULT, unavailable)
        consumeSeal(tenantId, stock, unavailable)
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
        seals[counter] = left - 1
        if (refused) unavailable()
    }

    private fun requireMac(stock: KeyStock, unavailable: () -> Nothing) {
        if (d(CMD_PSEUDO_NO_ACTIVE_MAC_ACCEPTED) && stock.active[KeyPurpose.MAC] == null) return
        requireUsable(stock, KeyPurpose.MAC, unavailable)
    }

    /** Der aktive Schlüssel steht verwendbar und hinreichend lang in der gemeldeten Provider-Sicht. */
    private fun requireUsable(stock: KeyStock, purpose: KeyPurpose, unavailable: () -> Nothing) {
        val state = stock.active[purpose]?.let(stock::state) ?: unavailable()
        val retired = state.retiredAt != null && !d(CMD_PSEUDO_RETIRED_KEY_ACCEPTED)
        val revoked = state.revokedAt != null && !d(CMD_PSEUDO_REVOKED_KEY_ACCEPTED)
        val compromised = state.compromisedFrom != null && !d(CMD_PSEUDO_COMPROMISED_KEY_ACCEPTED)
        val destroyed = state.destroyedAt != null && !d(CMD_PSEUDO_DESTROYED_KEY_ACCEPTED)
        val minimum = if (d(CMD_PSEUDO_SHORT_KEY_BOUNDARY)) MINIMUM_BITS + 1 else MINIMUM_BITS
        val short = state.bits < minimum && !d(CMD_PSEUDO_SHORT_KEY_ACCEPTED)
        if (retired || revoked || compromised || destroyed || short) unavailable()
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
