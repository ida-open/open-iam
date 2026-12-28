package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import java.io.IOException
import java.nio.ByteBuffer
import java.security.SecureRandom
import java.time.Instant
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Aufrufprüfungen der Formbildung mit synthetischen Schlüssel- und Tresor-Sichten. */
class PseudonymWriteFormsTest {
    private val tenant = TenantId("fictional")
    private val context = AttributeContext(tenant, "identity", "contact")
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val now = Instant.parse("2026-12-22T00:00:00Z")
    private val calls = mutableListOf<String>()
    private val faults = HashMap<String, Exception>()
    private val keys = FixtureKeys()
    private val records = RecordPseudonymKeyStore(SealRows())
    private val vault = VaultCalls()
    private val writer = PseudonymWriteForms(keys, vault, records)
    private val reader = GrantVault(vault, keys, records)
    private val id = UUID.randomUUID()
    private val actor = ActorRecord("issuer", "first")
    private val grant = ReidentificationGrant(
        tenant, UUID.randomUUID(), GrantObject(context.typeId, id), listOf(context.attributeId),
        ReidentificationPurpose.SECURITY_INCIDENT, actor, ActorRecord("issuer", "second"), GrantStatus.APPROVED,
        now, now, now.plusSeconds(60), null,
    )

    /** @spec SPEC-237 Nr. 5 · der gespeicherte Stand wirkt auch bei unauffälligem Anbieter */
    @Test
    fun `allein der Datenbestand sperrt oder vernichtet den Schlüssel`() {
        val state = current("heute")
        val key = keys.states.single { it.keyId == keys.sealId }
        val record = PseudonymKeyRecord(key.keyId, KeyPurpose.VAULT, activatedAt = key.validFrom, version = 1)
        assertTrue(records.compareAndSetKey(tx, tenant, null, record))
        val revoked = record.copy(revokedAt = now, version = 2)
        assertTrue(records.compareAndSetKey(tx, tenant, record, revoked))
        rejected(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, state)
        val destroyed = revoked.copy(destroyedAt = now, version = 3)
        assertTrue(records.compareAndSetKey(tx, tenant, revoked, destroyed))
        rejected(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, state)
    }

    /** @spec SPEC-237 Nr. 5 · der erfasste Kompromittierungszeitpunkt allein verhindert die Öffnung */
    @Test
    fun `eine allein vermerkte Kompromittierung genügt`() {
        val state = current("heute")
        val key = keys.states.single { it.keyId == keys.sealId }
        val record = PseudonymKeyRecord(key.keyId, KeyPurpose.VAULT, activatedAt = key.validFrom, version = 1)
        assertTrue(records.compareAndSetKey(tx, tenant, null, record))
        assertTrue(records.compareAndSetKey(tx, tenant, record, record.copy(compromisedFrom = now, version = 2)))
        rejected(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, state)
    }

    /** @spec SPEC-237 Nr. 5 · der ruhende Schlüssel bleibt lesbar */
    @Test
    fun `eine reguläre Ablösung sperrt keine frühere Siegelung`() {
        val state = current("ruhend")
        val retired = keys.sealId
        keys.states = keys.states.map { if (it.keyId == retired) it.copy(retiredAt = now) else it }
        assertEquals("ruhend", reader.recover(tx, grant, state).values.getValue(context.attributeId).value)
    }

    /** @spec SPEC-239 Nr. 4 c) · dauerhafter Verlust hat Vorrang vor einem gesperrten ersten Attribut */
    @Test
    fun `die Rückgabe über zwei Attribute ist unteilbar und erkennt den endgültigen Verlust`() {
        val state = current("fehlend")
        val combined = grant.copy(attributeIds = listOf(context.attributeId, "another"))
        keys.states = keys.states.map { if (it.keyId == keys.sealId) it.copy(revokedAt = now) else it }
        val failure = runCatching { reader.recover(tx, combined, state) }.exceptionOrNull()
        assertEquals(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, (failure as? BlfException)?.code)
    }

    private fun current(value: String): ObjectInstance {
        val result = writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text(value))
        return ObjectInstance(tenant, id, context.typeId, "v1", 1, mapOf(context.attributeId to result.value))
    }

    private fun rejected(code: ErrorCode, current: ObjectInstance) {
        val failure = runCatching { reader.recover(tx, grant, current) }.exceptionOrNull()
        assertEquals(code, (failure as? BlfException)?.code)
    }

    /** @spec SPEC-237 Nr. 5 · nur das gültige Token der heutigen Version erreicht den Tresor */
    @Test
    fun `aktuelle Form und fehlender Eintrag sind getrennt`() {
        val state = current("heutiger-Wert")
        val response = reader.recover(tx, grant, state)
        assertEquals("heutiger-Wert", response.values.getValue(context.attributeId).value)
        assertTrue("heutiger-Wert" !in response.toString())
        vault.entry = null
        rejected(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, state)
    }

    /** @spec SPEC-239 Nr. 4 c) · ohne belegtes Attribut erfolgt kein Tresorzugriff */
    @Test
    fun `ohne Wert gibt die Version kein Token her`() {
        val state = current("alt")
        calls.clear()
        rejected(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, state.copy(properties = emptyMap()))
        assertTrue(calls.isEmpty())
    }

    /** @spec SPEC-237 Nr. 5 · Sperrung, Kompromittierung und Vernichtung vor der Öffnung */
    @Test
    fun `der Schlüsselstand entscheidet vor dem Öffnen`() {
        val state = current("probe")
        val before = keys.states
        for (key in listOf(
            keys.keys(tenant).single { it.keyId == keys.sealId }.copy(revokedAt = now),
            keys.keys(tenant).single { it.keyId == keys.sealId }.copy(compromisedFrom = now),
        )) {
            keys.states = before.map { if (it.keyId == key.keyId) key else it }
            rejected(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, state)
        }
        keys.states = before.map { if (it.keyId == keys.sealId) it.copy(destroyedAt = now) else it }
        rejected(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, state)
    }

    /** @spec SPEC-236 Nr. 8 · auch ein Fehler beim Lesen des Tresors bleibt ein Transaktionsfehler */
    @Test
    fun `der Ausfall der Datenhaltung bleibt vom Ausfall der Verwahrung getrennt`() {
        val state = current("probe")
        val failure = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        faults["get"] = failure
        assertSame(failure, runCatching { reader.recover(tx, grant, state) }.exceptionOrNull())
        faults["get"] = IOException("Tresor")
        rejected(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, state)
        faults.remove("get")
        assertEquals("probe", reader.recover(tx, grant, state).values.getValue(context.attributeId).value)
    }


    /**
     * @spec SPEC-237 Nr. 1 und Nr. 4 · NFC, reguläre Tokenanlage mit allen lesbaren Suchschlüsseln
     * @spec SPEC-236 Nr. 1 · die Tresoraufrufe laufen in der übergebenen Transaktion
     * @spec SPEC-236 Nr. 2 · gesiegelter Wert, Suchschlüssel und ein Versionsverweis
     * @spec SPEC-236 Nr. 7 b) · die fehlende Siegelzeile wird mit dem aktiven Schlüssel angelegt
     */
    @Test
    fun `der neue Token bindet Siegelzeile Suchschlüssel und gespeicherten Versionsverweis`() {
        val result = writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text("A\u030a"))
        val entry = checkNotNull(vault.entry)

        assertTrue(result.value.form == "T1.${entry.token}")
        assertEquals(43, entry.token.length)
        assertTrue(result.equalityForms.isEmpty())
        assertEquals(1L, entry.refCount)
        assertEquals(context, entry.context)
        assertEquals(keys.sealId, entry.sealKeyId)
        assertEquals(PseudonymSealState(keys.sealId, now), records.readSeal(tx, tenant))
        assertEquals(setOf("older-mac", "active-mac"), entry.lookups.map { it.keyId }.toSet())
        val input = prefixedFields("open-iam/pseudonym/v1", "L", tenant.value, context.typeId, context.attributeId, "Å")
        for (lookup in entry.lookups) {
            assertTrue(keys.mac(tenant, lookup.keyId, input).contentEquals(lookup.mac))
        }
        val addData = prefixedFields(tenant.value, context.typeId, context.attributeId, entry.token)
        assertTrue(keys.open(tenant, entry.sealKeyId, entry.sealed, addData).contentEquals("Å".toByteArray()))
        assertTrue(calls.indexOf("insert-seal-row") in 0 until calls.indexOf("vault-find"))
        assertEquals(1, calls.count { it == "vault-insert" })
        assertEquals(0, calls.count { it == "vault-addRef" })
    }

    /**
     * @spec SPEC-237 Nr. 1 und Nr. 4 · erneutes Schreiben desselben NFC-Werts verwendet das vorhandene Token
     * @spec SPEC-236 Nr. 7 a) · Wiedererfassung unter der geteilten Siegelzeilensperre
     * @spec SPEC-236 Nr. 2 · die weitere Version zählt einen zusätzlichen Verweis
     */
    @Test
    fun `die reguläre Wiedererfassung nutzt denselben Token und zählt die weitere Version`() {
        val first = writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text("Å"))
        calls.clear()
        val next = writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text("A\u030a"))

        assertTrue(first.value == next.value)
        assertEquals(2L, vault.entry?.refCount)
        assertTrue(calls.indexOf("seal-row-SHARED") in 0 until calls.indexOf("vault-find"))
        assertEquals(listOf("vault-find", "vault-find", "vault-getForUpdate", "vault-addRef"), calls.filter { it.startsWith("vault-") })
        assertTrue("seal" !in calls && "random" !in calls)
    }

    /**
     * @spec SPEC-236 Nr. 5 c)
     * @spec SPEC-236 Nr. 2 · die unverändert fortgeführte Version hat einen eigenen Tresorverweis
     */
    @Test
    fun `die unveränderte Tokenform zählt einen Versionsverweis ohne Zugriff auf Schlüssel oder Siegelzeile`() {
        val first = writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text("Probe"))
        calls.clear()
        writer.retainToken(tx, context, first.value)

        assertEquals(2L, vault.entry?.refCount)
        assertEquals(listOf("vault-addRef"), calls)
    }

    /**
     * @spec SPEC-236 Nr. 7 c) · Neusiegelung aus dem Wert der Mutation bei gewechselter Siegelzeile
     * @spec SPEC-237 Nr. 4 · dasselbe Token und eine weitere Versionsreferenz
     * @spec SPEC-241 Nr. 2 b) · bisherige lesbare Suchschlüssel und die Form unter dem neuen MAC-Schlüssel
     */
    @Test
    fun `erneutes Schreiben nach regulärem Schlüsselwechsel erneuert die Siegelung und erhält die Suchschlüssel`() {
        val first = writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text("Probe"))
        val previous = checkNotNull(vault.entry)
        val oldSeal = checkNotNull(records.readSeal(tx, tenant))
        val nextSeal = keys.rotate()
        assertTrue(records.compareAndSetKey(tx, tenant, null,
            PseudonymKeyRecord(nextSeal.keyId, KeyPurpose.VAULT, activatedAt = nextSeal.validFrom, version = 1)))
        assertTrue(records.compareAndSetSeal(tx, tenant, oldSeal, nextSeal))
        calls.clear()
        val written = writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text("Probe"))
        val current = checkNotNull(vault.entry)

        assertTrue(first.value == written.value)
        assertEquals(nextSeal.keyId, current.sealKeyId)
        assertEquals(2L, current.refCount)
        assertEquals(setOf("older-mac", "active-mac", "next-mac"), current.lookups.map { it.keyId }.toSet())
        assertTrue(previous.lookups.all { prior ->
            current.lookups.any { it.keyId == prior.keyId && it.mac.contentEquals(prior.mac) }
        })
        val aad = prefixedFields(tenant.value, context.typeId, context.attributeId, current.token)
        assertTrue(keys.open(tenant, current.sealKeyId, current.sealed, aad).contentEquals("Probe".toByteArray()))
        assertEquals(
            listOf("vault-find", "vault-find", "vault-find", "vault-getForUpdate", "vault-reseal", "vault-addRef"),
            calls.filter { it.startsWith("vault-") })
    }

    /**
     * Der Satzspeicher meldet einen Fehler der Datenbank als Ausnahme außerhalb von `RuntimeException`. Beim Lesen,
     * Binden und Anlegen der Siegelzeile geht er unverändert weiter; eine unlesbare Zeile und ein Fehler der
     * Schlüsselverwaltung derselben Art sind ein Ausfall der Pseudonymisierung.
     *
     * @spec SPEC-236 Nr. 7 a) und b)
     * @spec SPEC-441 Nr. 2 d)
     */
    @Test
    fun `ein Datenbankfehler an der Siegelzeile bleibt unverändert und eine unlesbare Zeile ist ein Ausfall`() {
        fun write() = writer.formForVersion(tx, context, Pseudonymization.TOKENIZED, TypedValue.Text("Probe"))
        fun failing(operation: String, failure: Exception): Throwable? {
            faults[operation] = failure
            return runCatching { write() }.exceptionOrNull().also { faults.clear() }
        }
        val fault = IOException("Datenbank")
        for (operation in listOf("seal-row-NONE", "seal-row-EXCLUSIVE", "insert-seal-row")) {
            assertSame(fault, failing(operation, fault), operation)
        }
        write()
        assertSame(fault, failing("seal-row-SHARED", fault))
        for (failed in listOf(failing("seal-row-SHARED", IllegalStateException("unlesbar")),
            failing("active-VAULT", fault), failing("mac", fault))) {
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, (failed as BlfException).code)
        }
    }

    /**
     * SPEC-236 Nr. 2 bindet den vollständigen Kontext und Token. Die feste UTF-8-LP-Folge ist der interne
     * Formatvertrag zwischen Siegelung, Rückführung und Erneuerung einer Siegelung.
     *
     * @spec SPEC-236 Nr. 2 · authentisierte Kontext- und Tokenbindung
     */
    @Test
    fun `die persistente AAD-Folge trägt die UTF-8-Bytefelder der Kontextbindung und des Tokens`() {
        val attribute = AttributeContext(tenant, "identity", "kontakt_A")
        val token = "A".repeat(43)
        val expected = prefixedFields(tenant.value, attribute.typeId, attribute.attributeId, token)
        assertTrue(expected.contentEquals(vaultAssociatedData(attribute, token)))
    }

    private fun call(operation: String) {
        calls += operation
        faults[operation]?.let { throw it }
    }

    private fun prefixedFields(vararg values: String): ByteArray {
        val fields = values.map { it.toByteArray(Charsets.UTF_8) }
        return ByteBuffer.allocate(fields.sumOf { it.size + Int.SIZE_BYTES }).apply {
            fields.forEach { field ->
                putInt(field.size)
                put(field)
            }
        }.array()
    }

    private inner class FixtureKeys : PseudonymKeyProvider {
        val sealId: String get() = active(KeyPurpose.VAULT).keyId
        var states = listOf(
            PseudonymKeyState("older-mac", KeyPurpose.MAC, 256, now.minusSeconds(1), retiredAt = now),
            PseudonymKeyState("active-mac", KeyPurpose.MAC, 256, now),
            PseudonymKeyState("active-seal", KeyPurpose.VAULT, 256, now),
        )
        private val random = SecureRandom()

        fun rotate(): PseudonymSealState {
            val later = now.plusSeconds(1)
            states = states.map { state ->
                if (state.retiredAt == null) state.copy(retiredAt = later) else state
            } + listOf(
                PseudonymKeyState("next-mac", KeyPurpose.MAC, 256, later),
                PseudonymKeyState("next-seal", KeyPurpose.VAULT, 256, later),
            )
            return PseudonymSealState(sealId, later)
        }

        private fun active(purpose: KeyPurpose) = states.single { it.purpose == purpose && it.retiredAt == null }

        override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
            check(tenantId == tenant)
            calls += "keys"
            return states
        }

        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
            check(tenantId == tenant)
            call("active-$purpose")
            return active(purpose).keyId
        }

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
            check(tenantId == tenant)
            val seed = when (keyId) {
                "older-mac" -> 1
                "active-mac" -> 2
                "next-mac" -> 3
                else -> error("nicht erwartet")
            }
            call("mac")
            return Mac.getInstance("HmacSHA256").apply {
                init(SecretKeySpec(ByteArray(32) { seed.toByte() }, "HmacSHA256"))
            }.doFinal(input)
        }

        override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray {
            check(tenantId == tenant && keyId == sealId)
            calls += "seal"
            val iv = ByteArray(12).also(random::nextBytes)
            return iv + cipher(Cipher.ENCRYPT_MODE, keyId, iv, aad).doFinal(plaintext)
        }

        override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray): ByteArray {
            check(tenantId == tenant && states.any { it.keyId == keyId && it.purpose == KeyPurpose.VAULT })
            return cipher(Cipher.DECRYPT_MODE, keyId, sealed.copyOfRange(0, 12), aad)
                .doFinal(sealed.copyOfRange(12, sealed.size))
        }

        private fun cipher(mode: Int, keyId: String, iv: ByteArray, aad: ByteArray): Cipher =
            Cipher.getInstance("AES/GCM/NoPadding").apply {
                val seed: Byte = if (keyId == "active-seal") 4 else 5
                init(mode, SecretKeySpec(ByteArray(32) { seed }, "AES"), GCMParameterSpec(128, iv))
                updateAAD(aad)
            }

        override fun randomBytes(n: Int): ByteArray {
            calls += "random"
            return ByteArray(n).also(random::nextBytes)
        }

        override fun keyState(tenantId: TenantId, keyId: String) = error("nicht erwartet")
        override fun destroyKeys(tenantId: TenantId) = error("nicht erwartet")
    }

    /** @spec SPEC-239 Nr. 3 d) · die Schreibbedingung schützt auch bei veraltetem Freigabestand */
    @Test
    fun `eine schon verbrauchte Zeile weist einen zweiten Verbrauch mit altem Stand zurück`() {
        val consumed = grant.copy(status = GrantStatus.USED, usedAt = now)
        var state = grant.status
        val store = object : RecordStore by SealRows() {
            override fun update(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>,
                expected: Record, changes: Record,
            ): Boolean {
                assertEquals("blf_reidentification_grant", table)
                assertEquals(listOf(RecordValue.Uuid(grant.grantId)), key)
                assertEquals(TypedValue.Text("USED"), changes.fields["status"])
                val row = mapOf("status" to TypedValue.Text(state.name))
                if (expected.fields.any { row[it.key] != it.value }) return false
                state = consumed.status
                return true
            }
        }
        val grants = GrantRecords(store)
        grants.change(tx, grant, consumed)
        assertEquals(GrantStatus.USED, state)
        val failure = assertThrows<TransactionFailed> { grants.change(tx, grant, consumed) }
        assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
    }

    private inner class SealRows : RecordStore {
        private var seal: Record? = null
        private val keyRecords = mutableMapOf<RecordValue, Record>()

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
            check(tx === this@PseudonymWriteFormsTest.tx && tenantId == tenant && table == "blf_pseudonym_key")
            return RecordPage(keyRecords.values.toList())
        }

        override fun get(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
        ): Record? {
            check(tx === this@PseudonymWriteFormsTest.tx && tenantId == tenant)
            if (table == "blf_pseudonym_key") return keyRecords[key.single()]
            check(table == "blf_pseudonym_seal_state" && key == listOf(TypedValue.Text("seal")))
            call("seal-row-$lock")
            return seal
        }

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean {
            check(tx === this@PseudonymWriteFormsTest.tx && tenantId == tenant)
            if (table == "blf_pseudonym_key") {
                val id = checkNotNull(record.fields["key_id"])
                check(id !in keyRecords)
                keyRecords[id] = record
                return true
            }
            check(table == "blf_pseudonym_seal_state")
            check(seal == null)
            call("insert-seal-row")
            seal = record
            return true
        }

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) =
            error("nicht erwartet")

        override fun update(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>,
            expected: Record, changes: Record,
        ): Boolean {
            if (table == "blf_pseudonym_key") {
                check(tx === this@PseudonymWriteFormsTest.tx && tenantId == tenant)
                val row = keyRecords.getValue(key.single())
                check(expected.fields.all { row.fields[it.key] == it.value })
                keyRecords[key.single()] = Record(row.fields + changes.fields)
                return true
            }
            check(tx === this@PseudonymWriteFormsTest.tx && tenantId == tenant && table == "blf_pseudonym_seal_state")
            val current = checkNotNull(seal)
            check(expected.fields.all { current.fields[it.key] == it.value })
            seal = Record(current.fields + changes.fields)
            return true
        }

        override fun delete(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
        ) = error("nicht erwartet")

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery) =
            error("nicht erwartet")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht erwartet")
    }

    private inner class VaultCalls : PseudonymVault {
        var entry: VaultEntry? = null

        private fun checkCall(tx: Transaction, tenantId: TenantId, attribute: AttributeContext, operation: String) {
            check(tx === this@PseudonymWriteFormsTest.tx && tenantId == tenant && attribute == context)
            calls += "vault-$operation"
        }

        override fun find(
            tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray,
        ): VaultEntry? {
            checkCall(tx, tenantId, context, "find")
            return entry?.takeIf { candidate ->
                candidate.lookups.any { it.keyId == keyId && it.mac.contentEquals(mac) }
            }
        }

        override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) {
            checkCall(tx, tenantId, entry.context, "insert")
            check(this.entry == null)
            this.entry = entry
        }

        override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
            checkCall(tx, tenantId, context, "addRef")
            val existing = checkNotNull(entry)
            check(existing.token == token)
            entry = VaultEntry(existing.context, existing.token, existing.lookups, existing.sealKeyId, existing.sealed,
                existing.refCount + 1)
        }

        override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? {
            checkCall(tx, tenantId, context, "get")
            faults["get"]?.let { throw it }
            return entry?.takeIf { it.token == token }
        }

        override fun getForUpdate(
            tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String,
        ): VaultEntry? {
            checkCall(tx, tenantId, context, "getForUpdate")
            return entry?.takeIf { it.token == token }
        }

        override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("nicht erwartet")

        override fun reseal(
            tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String, sealKeyId: String,
            sealed: ByteArray, lookups: List<VaultLookup>,
        ) {
            checkCall(tx, tenantId, context, "reseal")
            val existing = checkNotNull(entry)
            check(existing.token == token)
            entry = VaultEntry(existing.context, existing.token, lookups, sealKeyId, sealed, existing.refCount)
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht erwartet")
    }
}
