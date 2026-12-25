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
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import java.nio.ByteBuffer
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PseudonymEqualityFormsTest {
    private val tenant = TenantId("probe")
    private val attribute = AttributeContext(tenant, "identity", "x_contact")
    private val tx = tenantTransaction(tenant)
    private val now = Instant.parse("2026-12-09T00:00:00Z")
    private val previous = PseudonymKeyState("previous", KeyPurpose.MAC, 256, now.minusSeconds(1), retiredAt = now)
    private val active = PseudonymKeyState("current", KeyPurpose.MAC, 256, now)
    private val keys = FixtureKeys()
    private val vault = ReadVault()
    private var recorded = emptySet<String>()
    private val equality = PseudonymEqualityForms(keys, vault) { tx, tenantId ->
        check(tx.scope == TransactionScope.Tenant(tenant) && tenantId == tenant)
        recorded
    }

    /**
     * @spec SPEC-237 Nr. 1 bis Nr. 3
     * @spec SPEC-236 Nr. 3 a)
     * @spec SPEC-235 Nr. 7
     */
    @Test
    fun `deterministische Formen stimmen bytegenau über aktive und frühere lesbare Schlüssel`() {
        val retired = expectedForm(previous.keyId, "Å")
        val current = expectedForm(active.keyId, "Å")
        val decomposed = TypedValue.Text("A\u030a")

        val forms = equality.forms(tx, attribute, Pseudonymization.DETERMINISTIC, decomposed)
        assertEquals(2, forms.size)
        assertTrue(retired in forms && current in forms)
        assertTrue(equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, retired, decomposed))
        assertFalse(equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, retired, TypedValue.Text("å")))
        keys.states = listOf(previous.copy(revokedAt = now, compromisedFrom = now), active)
        assertTrue(equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, retired, decomposed))
        assertTrue(vault.calls.isEmpty())
    }

    /**
     * @spec SPEC-235 Nr. 7 · die Speicherform unter dem aktiven MAC ist eine der Gleichheitsformen
     * @spec SPEC-236 Nr. 1 · eine Schlüsselstandslesung für beide Ergebnisse
     * @spec SPEC-237 Nr. 1 bis Nr. 3 · NFC und bytegenaue D1-Formen
     */
    @Test
    fun `die stabile Speicherform verwendet denselben Schlüsselbestand wie ihre Gleichheitsformen`() {
        val result = equality.deterministicForWrite(tx, attribute, TypedValue.Text("A\u030a"))
        val expected = listOf(previous, active).map { EqualityForm(it.keyId, expectedForm(it.keyId, "Å").form) }

        assertTrue(expectedForm(active.keyId, "Å") == result.value)
        assertTrue(expected.toSet() == result.equalityForms.toSet())
        assertEquals(1, keys.stockReads)
        assertEquals(1, keys.activeReads)
        assertTrue(vault.calls.isEmpty())
    }

    /** @spec SPEC-263 · vollständige D1-Gleichheitsform mit 64-Zeichen-Kennung und 111 Zeichen Gesamtlänge */
    @Test
    fun `Die längste reguläre D1-Gleichheitsform enthält die vollständige Kennung und den MAC`() {
        val keyId = "k".repeat(64)
        keys.activeId = keyId
        keys.states = listOf(active.copy(keyId = keyId))
        val form = equality.forms(tx, attribute, Pseudonymization.DETERMINISTIC, TypedValue.Text("Probe")).single()

        assertEquals(expectedForm(keyId, "Probe"), form)
        assertEquals(111, form.form.length)
        assertEquals(43, form.form.substringAfterLast('.').length)
    }

    /**
     * @spec SPEC-236 Nr. 3 a) und Nr. 5
     * @spec SPEC-235 Nr. 7 d)
     */
    @Test
    fun `ein unbekannter tatsächlich genutzter MAC-Schlüssel weist ab und ein vernichteter bildet keine Form`() {
        val former = expectedForm(previous.keyId, "Å")
        val proposed = TypedValue.Text("Å")
        keys.states = listOf(active)
        unavailable { equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, former, proposed) }

        keys.states = listOf(active, previous.copy(destroyedAt = now))
        assertFalse(equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, former, proposed))
        assertEquals(1, equality.forms(tx, attribute, Pseudonymization.DETERMINISTIC, proposed).size)
    }

    /**
     * Nennt die Schlüsselverwaltung als aktiven einen markierten, zu kurzen oder fremden Schlüssel, entsteht weder eine
     * Form noch ein Vergleich; mit 128 Bit ohne Marke entstehen beide.
     *
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `ein markierter, zu kurzer oder fremder aktiver Schlüssel bildet keine Form`() {
        val proposed = TypedValue.Text("Probe")
        val stored = expectedForm(active.keyId, "Probe")
        val refused = listOf(
            active.copy(retiredAt = now), active.copy(revokedAt = now), active.copy(compromisedFrom = now),
            active.copy(destroyedAt = now), active.copy(bits = 127), active.copy(purpose = KeyPurpose.VAULT),
        )
        for (state in refused) {
            keys.states = listOf(previous, state)
            unavailable { equality.deterministicForWrite(tx, attribute, proposed) }
            unavailable { equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, stored, proposed) }
        }
        keys.states = listOf(previous, active.copy(bits = 128))
        assertEquals(stored, equality.deterministicForWrite(tx, attribute, proposed).value)
        assertTrue(equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, stored, proposed))
    }

    /**
     * @spec SPEC-237 Nr. 4
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `TOKENIZED verwendet vorhandene Suchschlüssel und erkennt den gespeicherten Fremdstand`() {
        val value = TypedValue.Text("Probe")
        val token = encoded(ByteArray(32) { 9 })
        val stored = PseudonymizedValue("T1.$token")
        val lookup = VaultLookup(previous.keyId, testMac(previous.keyId, input("L", value.value)))
        vault.entry = VaultEntry(attribute, token, listOf(lookup), "seal", ByteArray(0), 2)

        assertTrue(equality.matches(tx, attribute, Pseudonymization.TOKENIZED, stored, value))
        assertEquals(listOf("get", "find", "find"), vault.calls)
        assertEquals(0, equality.forms(tx, attribute, Pseudonymization.TOKENIZED, TypedValue.Text("Andere Probe")).size)
        keys.states = listOf(active)
        unavailable { equality.matches(tx, attribute, Pseudonymization.TOKENIZED, stored, value) }
    }

    /**
     * @spec SPEC-237 Nr. 4
     * @spec SPEC-236 Nr. 3 d)
     */
    @Test
    fun `eine zusätzliche eingeführte Suchform beeinträchtigt eine vorhandene lesbare Tokenform nicht`() {
        val value = TypedValue.Text("Probe")
        val token = encoded(ByteArray(32) { 5 })
        val known = VaultLookup(active.keyId, testMac(active.keyId, input("L", value.value)))
        val introduced = VaultLookup("next", ByteArray(32) { 4 })
        vault.entry = VaultEntry(attribute, token, listOf(known, introduced), "seal", ByteArray(0), 2)

        assertTrue(equality.matches(tx, attribute, Pseudonymization.TOKENIZED, PseudonymizedValue("T1.$token"), value))
    }

    /** @spec SPEC-236 Nr. 5 */
    @Test
    fun `der erfasste frühere MAC-Schlüssel fehlt auch bei einem aktuellen gespeicherten Wert`() {
        val current = expectedForm(active.keyId, "Probe")
        keys.states = listOf(active)
        recorded = setOf(previous.keyId, active.keyId)
        unavailable { equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, current, TypedValue.Text("Probe")) }
        assertTrue(vault.calls.isEmpty())
    }

    /** @spec SPEC-236 Nr. 5 */
    @Test
    fun `unlesbarer früherer Schlüssel weist auch bei passender aktiver Form wertfrei ab`() {
        val current = expectedForm(active.keyId, "Probe")
        keys.unavailableKey = previous.keyId
        unavailable { equality.matches(tx, attribute, Pseudonymization.DETERMINISTIC, current, TypedValue.Text("Probe")) }
        assertTrue(vault.calls.isEmpty())
    }

    /** @spec SPEC-441 Nr. 2 g) */
    @Test
    fun `ein fremder Transaktionsmandant erreicht weder Verwahrung noch Tresor`() {
        assertThrows<ScopeViolation> {
            equality.forms(tenantTransaction(TenantId("andere")), attribute, Pseudonymization.TOKENIZED,
                TypedValue.Text("Probe"))
        }
        assertEquals(0, keys.calls)
        assertTrue(vault.calls.isEmpty())
    }

    private fun unavailable(operation: () -> Unit) {
        val failure = assertThrows<BlfException>(operation)
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.code)
        assertTrue(failure.message == ErrorCode.PSEUDONYMIZATION_UNAVAILABLE.name && failure.cause == null)
    }

    private fun expectedForm(keyId: String, value: String): PseudonymizedValue =
        PseudonymizedValue("D1.$keyId.${encoded(testMac(keyId, input("D", value)))}")

    private fun input(label: String, clear: String): ByteArray {
        val fields = listOf("open-iam/pseudonym/v1", label, tenant.value, attribute.typeId, attribute.attributeId, clear)
            .map { it.toByteArray(Charsets.UTF_8) }
        return ByteBuffer.allocate(fields.sumOf { it.size + Int.SIZE_BYTES }).apply {
            fields.forEach { field ->
                putInt(field.size)
                put(field)
            }
        }.array()
    }

    private fun testMac(keyId: String, input: ByteArray): ByteArray {
        val seed = if (keyId == previous.keyId) 4 else 8
        return Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(ByteArray(32) { seed.toByte() }, "HmacSHA256"))
        }.doFinal(input)
    }

    private fun encoded(bytes: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

    private fun tenantTransaction(tenantId: TenantId): Transaction = object : Transaction {
        override val scope = TransactionScope.Tenant(tenantId)
    }

    private inner class FixtureKeys : PseudonymKeyProvider {
        var states = listOf(previous, active)
        var activeId = active.keyId
        var unavailableKey: String? = null
        var calls = 0
        var stockReads = 0
        var activeReads = 0

        override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
            check(tenantId == tenant)
            calls++
            stockReads++
            return states
        }

        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
            check(tenantId == tenant && purpose == KeyPurpose.MAC)
            calls++
            activeReads++
            return activeId
        }

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
            check(tenantId == tenant)
            if (keyId == unavailableKey) error("simulierte nicht lesbare Verwahrung")
            calls++
            return testMac(keyId, input)
        }

        override fun keyState(tenantId: TenantId, keyId: String) = error("nicht erwartet")
        override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray) = error("nicht erwartet")
        override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) = error("nicht erwartet")
        override fun randomBytes(n: Int) = error("nicht erwartet")
        override fun destroyKeys(tenantId: TenantId) = error("nicht erwartet")
    }

    private class ReadVault : PseudonymVault {
        var entry: VaultEntry? = null
        val calls = mutableListOf<String>()

        override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? {
            check(tx.scope == TransactionScope.Tenant(tenantId) && context.tenantId == tenantId)
            calls += "get"
            return entry?.takeIf { it.context == context && it.token == token }
        }

        override fun find(
            tx: Transaction, tenantId: TenantId, context: AttributeContext, keyId: String, mac: ByteArray,
        ): VaultEntry? {
            check(tx.scope == TransactionScope.Tenant(tenantId) && context.tenantId == tenantId)
            calls += "find"
            return entry?.takeIf { entry ->
                entry.context == context && entry.lookups.any { it.keyId == keyId && it.mac.contentEquals(mac) }
            }
        }

        override fun getForUpdate(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("keine Bindung erwartet")
        override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) = error("keine Ablage erwartet")
        override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("kein Verweis erwartet")

        override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) =
            error("kein Entfernen erwartet")

        override fun reseal(
            tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String, sealKeyId: String,
            sealed: ByteArray, lookups: List<VaultLookup>,
        ) = error("keine Siegelung erwartet")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("keine Löschung erwartet")
    }
}
