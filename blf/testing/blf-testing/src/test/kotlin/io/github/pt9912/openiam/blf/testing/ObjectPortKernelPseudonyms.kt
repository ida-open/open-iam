package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.engine.FormedPseudonym
import io.github.pt9912.openiam.blf.engine.ProposedVersionForms
import io.github.pt9912.openiam.blf.engine.PseudonymVersion
import io.github.pt9912.openiam.blf.engine.PseudonymVersionForms
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealState
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteForms
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteResult
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteValue
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymVault
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import java.time.Instant
import java.util.Base64

/**
 * Schlüsselverwaltung, Tresor und Formbildung hinter dem Objekt-Port im Speicher. Formbildung, Siegelzeile und erfasster
 * Stand sind die des Frameworks; Siegelzeile, Tresor und Objekte teilen die Transaktion des Aufrufs. [calls] hält jeden
 * Aufruf von Schlüsselverwaltung und Tresor fest.
 */
internal class ObjectPortKernelPseudonyms(private val database: MemoryDatabase, private val work: UnitOfWork) {
    val calls = mutableListOf<String>()
    val keys = KernelPseudonymKeys(calls)
    val vault = KernelVault(calls, work)
    val rows = KernelSealRows(MemoryRecordStore(null, SatzWelt.deklarationen))
    val recorded = RecordPseudonymKeyStore(rows)
    val writes = PseudonymWriteForms(keys, vault, recorded)
    val forms = object : PseudonymVersionForms {
        override fun form(tx: Transaction, version: PseudonymVersion) =
            formed(writes.formsForVersion(tx, version.tenantId, version.typeId, clear(version), version.carriedTokens))

        override fun propose(tx: Transaction, version: PseudonymVersion): ProposedVersionForms {
            val proposed = writes.propose(tx, version.tenantId, version.typeId, clear(version), version.carriedTokens)
            return object : ProposedVersionForms {
                override val formed = formed(proposed.values)

                override fun record(tx: Transaction) = writes.record(tx, proposed)
            }
        }
    }

    private fun clear(version: PseudonymVersion) =
        version.set.mapValues { (_, value) -> PseudonymWriteValue(value.mode, value.clear) }

    private fun formed(results: Map<String, PseudonymWriteResult>): Map<String, FormedPseudonym> =
        results.mapValues { (_, form) -> FormedPseudonym(form.value, form.equalityForms) }

    /** Die festgeschriebenen Einträge des Mandanten. */
    fun entries(tenantId: TenantId): List<VaultEntry> =
        database.committedEntries("vault").filterKeys { it.tenant == tenantId.value }.values.map { it as VaultEntry }

    fun seal(tenantId: TenantId): PseudonymSealState? =
        work.execute(TransactionScope.Tenant(tenantId)) { recorded.readSeal(it, tenantId) }

    /** Erfasst, was `keys` nennt, und stellt die Siegelzeile auf den später eingeführten aktiven Schlüssel. */
    fun reconcile(tenantId: TenantId): Unit = work.execute(TransactionScope.Tenant(tenantId)) { tx ->
        for (key in keys.stock(tenantId).keys) record(tx, tenantId, key)
        val active = keys.stock(tenantId).let { stock -> stock.keys.find { it.keyId == stock.active[KeyPurpose.VAULT] } }
        val usable = active != null && listOf(active.retiredAt, active.revokedAt, active.compromisedFrom,
            active.destroyedAt).all { it == null } && recordedCanSeal(tx, tenantId, active.keyId)
        if (usable) {
            val previous = recorded.readSeal(tx, tenantId)
            val next = PseudonymSealState(checkNotNull(active).keyId, active.validFrom)
            if (previous == null || next.validFrom > previous.validFrom) {
                check(recorded.compareAndSetSeal(tx, tenantId, previous, next))
            }
        }
    }

    private fun recordedCanSeal(tx: Transaction, tenantId: TenantId, keyId: String): Boolean {
        val key = checkNotNull(recorded.readKey(tx, tenantId, keyId))
        return listOf(key.retiredAt, key.revokedAt, key.compromisedFrom, key.destroyedAt).all { it == null }
    }

    private fun record(tx: Transaction, tenantId: TenantId, key: PseudonymKeyState) {
        val old = recorded.readKey(tx, tenantId, key.keyId)
        val base = old ?: PseudonymKeyRecord(key.keyId, key.purpose, version = 0)
        val marked = base.copy(
            retiredAt = base.retiredAt ?: key.retiredAt, revokedAt = base.revokedAt ?: key.revokedAt,
            compromisedFrom = listOfNotNull(base.compromisedFrom, key.compromisedFrom).minOrNull(),
            destroyedAt = base.destroyedAt ?: key.destroyedAt,
        )
        val ended = listOf(marked.retiredAt, marked.revokedAt, marked.compromisedFrom, marked.destroyedAt).any { it != null }
        val active = keys.stock(tenantId).active[key.purpose] == key.keyId && !ended
        val next = marked.copy(activatedAt = base.activatedAt ?: if (active) key.validFrom else null)
        if (old == null || next != old) {
            check(recorded.compareAndSetKey(tx, tenantId, old, next.copy(version = base.version + 1)))
        }
    }
}

/**
 * Satzspeicher der Schlüsselzustände. Die nächsten [hiddenSealReads] Lesungen der Siegelzeile finden keine, wie vor dem
 * Commit einer anderen Transaktion.
 */
internal class KernelSealRows(private val inner: RecordStore) : RecordStore by inner {
    var hiddenSealReads = 0

    override fun get(
        tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
    ): Record? {
        if (table != "blf_pseudonym_seal_state" || hiddenSealReads == 0) return inner.get(tx, tenantId, table, key, lock)
        hiddenSealReads--
        return null
    }
}

/** Was `keys` und `activeKeyId` eines Mandanten nennen. */
internal class KernelKeyStock(val keys: List<PseudonymKeyState>, val active: Map<KeyPurpose, String>)

/** Ein Ausfall der nächsten [remaining] Aufrufe mit [failure]. */
internal class KernelFault(var remaining: Int, val failure: () -> RuntimeException)

internal class KernelFaults {
    private val faults = HashMap<Pair<TenantId, String>, KernelFault>()

    fun fail(tenantId: TenantId, operation: String, attempts: Int = 1, failure: () -> RuntimeException) {
        faults[tenantId to operation] = KernelFault(attempts, failure)
    }

    fun check(tenantId: TenantId, operation: String) {
        val fault = faults[tenantId to operation]?.takeIf { it.remaining > 0 } ?: return
        fault.remaining--
        throw fault.failure()
    }
}

/**
 * Schlüsselverwaltung, deren Schlüsselsatz der Fall stellt; ein Mandant beginnt mit `mac-1` und `vault-1`. MAC und
 * Siegelung rechnet `MemoryPseudonymKeys`. Eine Siegelung zählt gegen den Rest ihres Schlüssels, auch wenn die
 * Transaktion abbricht (SPEC-246).
 */
internal class KernelPseudonymKeys(private val calls: MutableList<String>) : PseudonymKeyProvider {
    private val material = MemoryPseudonymKeys(null)
    private val known = HashSet<Pair<TenantId, String>>()
    private val stocks = HashMap<TenantId, KernelKeyStock>()
    private val seals = HashMap<Pair<TenantId, String>, Long>()
    val faults = KernelFaults()

    /** Die nächsten Zufallswerte; danach zieht `MemoryPseudonymKeys`. */
    val random = ArrayDeque<ByteArray>()

    fun stock(tenantId: TenantId): KernelKeyStock = stocks[tenantId] ?: KernelKeyStock(
        listOf(
            PseudonymKeyState("mac-1", KeyPurpose.MAC, FULL_BITS, Instant.EPOCH),
            PseudonymKeyState("vault-1", KeyPurpose.VAULT, FULL_BITS, Instant.EPOCH),
        ),
        mapOf(KeyPurpose.MAC to "mac-1", KeyPurpose.VAULT to "vault-1"),
    ).also { set(tenantId, it) }

    fun set(tenantId: TenantId, stock: KernelKeyStock) {
        stocks[tenantId] = stock
        for (key in stock.keys) {
            if (known.add(tenantId to key.keyId)) {
                material.introduce(tenantId, key.keyId, key.purpose, key.bits, key.validFrom)
            }
        }
    }

    fun limitSeals(tenantId: TenantId, remaining: Long) {
        seals[tenantId to stock(tenantId).active.getValue(KeyPurpose.VAULT)] = remaining
    }

    private fun usable(tenantId: TenantId, keyId: String) {
        val key = stock(tenantId).keys.single { it.keyId == keyId }
        check(key.destroyedAt == null) { "Schlüssel vernichtet" }
    }

    var callCount = 0L
        private set

    private fun called(operation: String) {
        callCount++
        calls += operation
    }

    override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
        called("keys")
        faults.check(tenantId, "keys")
        return stock(tenantId).keys
    }

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
        called("activeKeyId-$purpose")
        faults.check(tenantId, "activeKeyId-$purpose")
        return checkNotNull(stock(tenantId).active[purpose]) { "kein aktiver Schlüssel" }
    }

    override fun keyState(tenantId: TenantId, keyId: String): PseudonymKeyState {
        called("keyState")
        return stock(tenantId).keys.single { it.keyId == keyId }
    }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        called("mac")
        faults.check(tenantId, "mac")
        usable(tenantId, keyId)
        return material.mac(tenantId, keyId, input)
    }

    override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray {
        called("seal")
        faults.check(tenantId, "seal")
        usable(tenantId, keyId)
        val remaining = seals[tenantId to keyId] ?: Long.MAX_VALUE
        check(remaining > 0) { "Siegelungsgrenze" }
        seals[tenantId to keyId] = remaining - 1
        return material.seal(tenantId, keyId, plaintext, aad)
    }

    override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray): ByteArray {
        called("open")
        usable(tenantId, keyId)
        return material.open(tenantId, keyId, sealed, aad)
    }

    override fun randomBytes(n: Int): ByteArray {
        called("randomBytes")
        return random.removeFirstOrNull() ?: material.randomBytes(n)
    }

    override fun destroyKeys(tenantId: TenantId): Nothing {
        called("destroyKeys")
        error("Der Objektpfad vernichtet keine Schlüssel")
    }

    private companion object {
        const val FULL_BITS = 256
    }
}

/**
 * Tresor im Speicher mit Beobachtung und Eingriffen: ein Ausfall je Operation, ein konkurrierender Eintrag vor dem
 * Einfügen und eine Änderung zwischen dem Finden und dem Binden eines Eintrags.
 */
internal class KernelVault(
    private val calls: MutableList<String>, private val work: UnitOfWork,
) : PseudonymVault {
    private class Conflict(var remaining: Int, var winner: String?)

    private val store = MemoryPseudonymVault(null)
    private val finds = HashMap<TenantId, Int>()
    private val conflicts = HashMap<TenantId, Conflict>()
    private var sequence = 0
    val faults = KernelFaults()

    /** Läuft einmal vor dem nächsten `getForUpdate`, wie eine andere Transaktion, die vorher festschreibt. */
    var beforeBinding: ((Transaction, PseudonymVault, VaultEntry) -> Unit)? = null

    /** Der Eintrag, den `getForUpdate` anstelle des gebundenen liefert; `null` ist ein verschwundener. */
    var bound: (VaultEntry) -> VaultEntry? = { it }

    fun findCalls(tenantId: TenantId): Int = finds[tenantId] ?: 0

    fun conflict(tenantId: TenantId, attempts: Int, winner: Boolean): PseudonymizedValue? {
        val token = if (winner) nextToken() else null
        conflicts[tenantId] = Conflict(attempts, token)
        return token?.let { PseudonymizedValue("T1.$it") }
    }

    /** Kanonische Form von 32 Byte, die sich je Aufruf unterscheidet. */
    private fun nextToken(): String = Base64.getUrlEncoder().withoutPadding()
        .encodeToString(ByteArray(TOKEN_BYTES).also { it[0] = (++sequence).toByte() })

    var callCount = 0L
        private set

    private fun called(tenantId: TenantId, operation: String, context: AttributeContext? = null) {
        callCount++
        calls += "$operation ${context?.attributeId ?: "*"}"
        faults.check(tenantId, operation)
    }

    override fun find(
        tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray,
    ): VaultEntry? {
        finds[tenantId] = findCalls(tenantId) + 1
        called(tenantId, "find", context)
        return store.find(tx, tenantId, context, keyId, mac)
    }

    override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? {
        called(tenantId, "get", context)
        return store.get(tx, tenantId, context, token)
    }

    override fun getForUpdate(
        tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String,
    ): VaultEntry? {
        called(tenantId, "getForUpdate", context)
        beforeBinding?.let { other ->
            beforeBinding = null
            work.execute(TransactionScope.Tenant(tenantId)) { peer ->
                other(peer, store, checkNotNull(store.get(peer, tenantId, context, token)))
            }
        }
        return store.getForUpdate(tx, tenantId, context, token)?.let(bound)
    }

    override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) {
        called(tenantId, "insert", entry.context)
        conflicts[tenantId]?.takeIf { it.remaining > 0 }?.let { compete(tx, tenantId, entry, it) }
        store.insert(tx, tenantId, entry)
    }

    private fun compete(tx: Transaction, tenantId: TenantId, entry: VaultEntry, conflict: Conflict) {
        conflict.remaining--
        val winner = conflict.winner
        conflict.winner = null
        val peer = VaultEntry(entry.context, winner ?: nextToken(), entry.lookups, entry.sealKeyId, entry.sealed, 1)
        if (winner == null) store.insert(tx, tenantId, peer)
        else work.execute(TransactionScope.Tenant(tenantId)) { store.insert(it, tenantId, peer) }
    }

    override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
        called(tenantId, "addRef", context)
        store.addRef(tx, tenantId, context, token)
    }

    override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
        called(tenantId, "release", context)
        store.release(tx, tenantId, context, token)
    }

    override fun reseal(
        tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String, sealKeyId: String,
        sealed: ByteArray, lookups: List<VaultLookup>,
    ) {
        called(tenantId, "reseal", context)
        store.reseal(tx, tenantId, context, token, sealKeyId, sealed, lookups)
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        called(tenantId, "eraseTenant")
        return store.eraseTenant(tx, tenantId, limit)
    }

    private companion object {
        const val TOKEN_BYTES = 32
    }
}
