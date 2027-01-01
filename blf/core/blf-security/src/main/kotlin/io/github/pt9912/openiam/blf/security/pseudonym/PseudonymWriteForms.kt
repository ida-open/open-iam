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

/**
 * Vorgesehene Formen einer Objektversion, je `attributeId` (SPEC-236 Nr. 1). Sie gelten für einen Aufruf von
 * [PseudonymWriteForms.record] in der Transaktion, in der sie entstanden; die Klartexte hält das Objekt bis dahin und
 * gibt sie in keiner Ausgabe preis.
 */
class ProposedPseudonyms internal constructor(
    val values: Map<String, PseudonymWriteResult>, internal var pending: PendingPseudonyms?,
) {
    override fun toString(): String = "ProposedPseudonyms(${values.keys})"
}

/** Was [PseudonymWriteForms.record] am Tresor noch schreibt; [seal] fehlt ohne gesetzten `TOKENIZED`-Wert. */
internal class PendingPseudonyms(
    val owner: PseudonymWriteForms, val tx: Transaction, val tenantId: TenantId, val typeId: String,
    val seal: ProposedSeal?, val tokens: Map<String, PendingToken>, val carried: Map<String, PseudonymizedValue>,
)

/** Vorgesehenes Token samt Klartext; [bound] ist der gebundene Eintrag, ohne ihn legt `record` einen an. */
internal class PendingToken(
    val clear: TypedValue.Text, val token: String, val stock: MacStock, val lookups: List<VaultLookup>,
    val bound: VaultEntry?,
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
     * Nennt die Formen, die [record] in dieser Transaktion schreibt, und schreibt nichts (SPEC-236 Nr. 1). Bei
     * `TOKENIZED` ist die Siegelzeile vor dem ersten Tresoraufruf geteilt gesperrt und geprüft; fehlt sie, ist es der
     * aktive Schlüssel. Ein Eintrag zum Klartext ist danach gebunden (SPEC-236 Nr. 8 j)), ohne ihn ist das Token neu
     * gezogen und im Tresor nicht vergeben.
     */
    fun propose(
        tx: Transaction, tenantId: TenantId, typeId: String,
        set: Map<String, PseudonymWriteValue>, carried: Map<String, PseudonymizedValue>,
    ): ProposedPseudonyms {
        requireKeyScope(tx, tenantId)
        val seal = if (set.values.none { it.mode == Pseudonymization.TOKENIZED }) null
            else sealOperation { sealBinding.propose(tx, tenantId) }
        val values = LinkedHashMap<String, PseudonymWriteResult>()
        val tokens = LinkedHashMap<String, PendingToken>()
        for ((attributeId, value) in set.toSortedMap()) {
            val attribute = AttributeContext(tenantId, typeId, attributeId)
            values[attributeId] = if (value.mode == Pseudonymization.TOKENIZED) {
                val pending = proposeToken(tx, attribute, value.clear)
                tokens[attributeId] = pending
                PseudonymWriteResult(PseudonymizedValue("T1.${pending.token}"), emptyList())
            } else form(tx, attribute, value, null)
        }
        return ProposedPseudonyms(values, PendingPseudonyms(this, tx, tenantId, typeId, seal, tokens, carried))
    }

    /**
     * Schreibt genau die Formen von [proposed]: legt eine fehlende Siegelzeile an, danach je Attribut aufsteigend den
     * Eintrag mit dem vorgesehenen Token oder den Verweis auf den gebundenen, und zählt die fortgeführten Token. Trifft
     * das Anlegen auf Vorhandenes, ist es ein `CONFLICT` mit Kennzeichen: Ein anderes Token entsteht erst in der
     * Wiederholung der Mutation (SPEC-237 Nr. 4).
     */
    fun record(tx: Transaction, proposed: ProposedPseudonyms) {
        val pending = requireNotNull(proposed.pending) { "Die vorgesehenen Formen sind bereits geschrieben" }
        require(pending.owner === this && pending.tx === tx) { "Vorgesehene Formen gehören zu einer Transaktion" }
        proposed.pending = null
        val seal = pending.seal?.let { sealOperation { sealBinding.record(tx, pending.tenantId, it) } }
        for (attributeId in (pending.tokens.keys + pending.carried.keys).sorted()) {
            val attribute = AttributeContext(pending.tenantId, pending.typeId, attributeId)
            val token = pending.tokens[attributeId]
            if (token == null) retainToken(tx, attribute, pending.carried.getValue(attributeId))
            else pseudonymOperation { recordToken(tx, attribute, token, checkNotNull(seal)) }
        }
    }

    private fun proposeToken(tx: Transaction, attribute: AttributeContext, clear: TypedValue.Text): PendingToken =
        equality.read(tx, attribute, Pseudonymization.TOKENIZED, clear) { stock ->
            val lookups = equality.tokenLookups(attribute, clear, stock)
            val found = equality.findEntry(tx, attribute, stock, lookups)
            val bound = found?.let { bind(tx, attribute, stock, lookups, it) }
            PendingToken(clear, bound?.token ?: unusedToken(tx, attribute), stock, lookups, bound)
        }

    private fun unusedToken(tx: Transaction, attribute: AttributeContext): String {
        while (true) {
            val token = newToken()
            if (vault.get(tx, attribute.tenantId, attribute, token) == null) return token
        }
    }

    private fun recordToken(
        tx: Transaction, attribute: AttributeContext, proposed: PendingToken, seal: PseudonymSealState,
    ) {
        if (proposed.bound != null) {
            addVersion(tx, attribute, proposed.clear, proposed.stock, seal, proposed.lookups, proposed.bound)
            return
        }
        val sealed = sealed(attribute, proposed.clear, seal, proposed.token)
        try {
            vault.insert(tx, attribute.tenantId,
                VaultEntry(attribute, proposed.token, proposed.lookups, seal.keyId, sealed, 1))
        } catch (failure: StoreViolation) {
            throw if (failure.isTaken(attribute)) pseudonymConflict() else failure
        }
    }

    /**
     * Die Siegelzeile liest und schreibt der `RecordStore`. Ein Fehler der Datenhaltung geht unverändert weiter: beim
     * Lesen als `TransactionFailed`, beim Schreiben als SQL-Fehler, der keine `RuntimeException` ist und den die
     * `UnitOfWork` einstuft. Eine unlesbare Zeile ist ein Ausfall der Pseudonymisierung.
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
            val token = newToken()
            val entry = VaultEntry(attribute, token, lookups, seal.keyId, sealed(attribute, proposed, seal, token), 1)
            try {
                vault.insert(tx, attribute.tenantId, entry)
                return token
            } catch (failure: StoreViolation) {
                if (!failure.isTaken(attribute)) throw failure
                // Eine Tokenkollision bekommt ein neues Token samt Siegelung; jede andere Verletzung stammt vom
                // Suchschlüssel einer parallelen Mutation und wiederholt den ganzen Aufruf.
                if (equality.findEntry(tx, attribute, stock, lookups) != null ||
                    vault.get(tx, attribute.tenantId, attribute, token) == null) throw pseudonymConflict()
            }
        }
    }

    private fun newToken(): String = encodeForm(keys.randomBytes(FORM_BYTES).also { check(it.size == FORM_BYTES) })

    /** Token oder Suchschlüssel des Attributs sind vergeben. */
    private fun StoreViolation.isTaken(attribute: AttributeContext): Boolean =
        code == StoreViolationCode.UNIQUENESS_VIOLATED && typeId == attribute.typeId &&
            attributeId == attribute.attributeId

    private fun reuse(
        tx: Transaction, attribute: AttributeContext, proposed: TypedValue.Text, stock: MacStock,
        seal: PseudonymSealState, lookups: List<VaultLookup>, found: VaultEntry,
    ): String {
        val entry = bind(tx, attribute, stock, lookups, found)
        addVersion(tx, attribute, proposed, stock, seal, lookups, entry)
        return entry.token
    }

    /**
     * Bindet den Eintrag, dessen Token [found] nennt, und liefert den gebundenen Stand (SPEC-236 Nr. 8 j)). Ist der
     * Eintrag verschwunden oder trägt er keinen der Suchschlüssel mehr, ist das ein `CONFLICT` ohne Kennzeichen.
     */
    private fun bind(
        tx: Transaction, attribute: AttributeContext, stock: MacStock, lookups: List<VaultLookup>, found: VaultEntry,
    ): VaultEntry {
        val entry = vault.getForUpdate(tx, attribute.tenantId, attribute, found.token) ?: throw changedEntry()
        check(entry.token == found.token)
        equality.checkEntry(entry, attribute, stock.keys)
        if (lookups.none { entry.carries(it) }) throw changedEntry()
        return entry
    }

    /** Siegelt den gebundenen [entry] unter dem Schlüssel der Zeile und zählt die weitere Version. */
    private fun addVersion(
        tx: Transaction, attribute: AttributeContext, proposed: TypedValue.Text, stock: MacStock,
        seal: PseudonymSealState, lookups: List<VaultLookup>, entry: VaultEntry,
    ) {
        if (entry.sealKeyId != seal.keyId) {
            val combined = entry.combined(stock, lookups)
            vault.reseal(tx, attribute.tenantId, attribute, entry.token, seal.keyId,
                sealed(attribute, proposed, seal, entry.token), combined)
        }
        vault.addRef(tx, attribute.tenantId, attribute, entry.token)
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

/** Die Instanz entfernt allein einen von ihrem Provider als vernichtet gemeldeten Suchschlüssel (SPEC-241 Nr. 2 b)). */
internal fun VaultEntry.combined(stock: MacStock, added: List<VaultLookup>): List<VaultLookup> {
    val previous = lookups.filter { stock.keys[it.keyId]?.destroyedAt == null }
    return (previous + added).associateBy { it.keyId }.values.toList()
}
