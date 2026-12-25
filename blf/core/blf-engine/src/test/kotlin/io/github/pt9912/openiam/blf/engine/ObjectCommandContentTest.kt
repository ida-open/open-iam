package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyDestruction
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import io.github.pt9912.openiam.blf.model.Sha256
import java.math.BigDecimal
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ObjectCommandContentTest {
    private val tenant = TenantId("t1")
    private val macCalls = mutableListOf<Pair<String, List<String>>>()
    /** Mandant jedes Aufrufs der Schlüsselverwahrung, in der Reihenfolge der Aufrufe. */
    private val keyTenants = mutableListOf<TenantId>()
    private var active = "key-1"
    private var shown: (PseudonymKeyState) -> PseudonymKeyState = { it }
    private val keys = object : PseudonymKeyProvider {
        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
            keyTenants += tenantId
            return active
        }
        override fun keyState(tenantId: TenantId, keyId: String): PseudonymKeyState {
            keyTenants += tenantId
            return shown(PseudonymKeyState(keyId, KeyPurpose.MAC, 256, Instant.EPOCH,
                retiredAt = Instant.EPOCH.takeIf { keyId != active }))
        }

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
            keyTenants += tenantId
            val fields = DataInputStream(ByteArrayInputStream(input)).use { data ->
                buildList { while (data.available() > 0) add(data.readNBytes(data.readInt()).decodeToString()) }
            }
            macCalls += keyId to fields
            return ByteArray(32) { keyId.last().code.toByte() }
        }

        override fun keys(tenantId: TenantId): List<PseudonymKeyState> = error("nicht gebraucht")
        override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray) = error("nicht gebraucht")
        override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) = error("nicht gebraucht")
        override fun randomBytes(n: Int) = error("nicht gebraucht")
        override fun destroyKeys(tenantId: TenantId): KeyDestruction = error("nicht gebraucht")
    }

    @Test
    fun `Neuaufruf bildet den MAC mit aktivem und Wiederholung mit gespeichertem Schluessel`() {
        val request = ObjectCommandContent(tenant, "identity", mapOf("typeId" to "identity", "expectedVersion" to 1),
            mapOf("protected" to TypedValue.Text("e\u0301")))
        val protected = setOf("protected")
        val first = request.fresh(protected, keys)
        active = "key-2"
        assertEquals("key-1", first.macKeyId)
        assertEquals(first.digest, request.replay(protected, keys, first.macKeyId))
        assertNotEquals(first.digest, request.fresh(protected, keys).digest)
        val input = listOf("open-iam/command/v1", "t1", "identity", "protected", "é")
        assertEquals(listOf("key-1" to input, "key-1" to input, "key-2" to input), macCalls)
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, assertThrows<BlfException> {
            request.replay(protected, null, first.macKeyId)
        }.code)
    }

    /**
     * Neuer Aufruf und Wiederholung nennen der Schlüsselverwahrung bei jedem Aufruf (aktiver Schlüssel, Zustand,
     * `mac`) den Mandanten des Befehls und bilden den MAC über denselben Mandanten. Die Zahl der Aufrufe (sechs) ist
     * der Ist-Stand beider Wege; kein Satz nennt sie, sie stellt sicher, dass jede Stelle des Codes gesehen wird.
     *
     * @spec SPEC-443 Nr. 3
     * @spec SPEC-236 Nr. 1
     */
    @Test
    fun `jeder Aufruf der Schluesselverwahrung nennt den Mandanten des Befehls`() {
        val request = ObjectCommandContent(tenant, "identity", mapOf("typeId" to "identity"),
            mapOf("protected" to TypedValue.Text("x")))
        val first = request.fresh(setOf("protected"), keys)
        request.replay(setOf("protected"), keys, first.macKeyId)
        assertEquals(List(6) { tenant }, keyTenants)
        assertEquals(listOf("t1", "t1"), macCalls.map { it.second[1] })
    }

    /**
     * Ein neuer Aufruf bildet den MAC weder mit einem markierten noch mit einem zu kurzen oder fremden Schlüssel; eine
     * Wiederholung nutzt den gespeicherten auch nach Ablösung, Widerruf und Kompromittierung.
     *
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `ein markierter, zu kurzer oder fremder Schluessel bildet keinen Inhalt`() {
        val request = ObjectCommandContent(tenant, "identity", mapOf("typeId" to "identity"),
            mapOf("protected" to TypedValue.Text("x")))
        val protected = setOf("protected")
        val marked = listOf<(PseudonymKeyState) -> PseudonymKeyState>(
            { it.copy(retiredAt = Instant.EPOCH) }, { it.copy(revokedAt = Instant.EPOCH) },
            { it.copy(compromisedFrom = Instant.EPOCH) },
        )
        val unusable = listOf<(PseudonymKeyState) -> PseudonymKeyState>(
            { it.copy(destroyedAt = Instant.EPOCH) }, { it.copy(bits = 127) }, { it.copy(purpose = KeyPurpose.VAULT) },
        )
        for (state in marked + unusable) {
            shown = state
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
                assertThrows<BlfException> { request.fresh(protected, keys) }.code)
        }
        assertEquals(emptyList<Pair<String, List<String>>>(), macCalls)
        shown = { it.copy(bits = 128) }
        val first = request.fresh(protected, keys)
        for (state in marked) {
            shown = state
            assertEquals(first.digest, request.replay(protected, keys, first.macKeyId))
        }
    }

    @Test
    fun `Entfernen und fehlendes Feld erzeugen verschiedene Inhalte`() {
        val kept = ObjectCommandContent(tenant, "identity", mapOf("typeId" to "identity"), emptyMap())
        val removed = ObjectCommandContent(tenant, "identity", mapOf("typeId" to "identity"), mapOf("protected" to null))
        assertNotEquals(kept.fresh(setOf("protected"), null), removed.fresh(setOf("protected"), null))
        assertEquals(emptyList<Pair<String, List<String>>>(), macCalls)
    }

    @Test
    fun `Dezimallisten verwenden den Wert, die Reihenfolge und die Anzahl im Replay`() {
        val first = decimals("1.0", "9007199254740992.02")
        val normalized = decimals("1", "9007199254740992.020")
        val result = digest(first)
        assertEquals(first, normalized)
        assertEquals(result, digest(normalized))
        assertEquals(
            Sha256.hex("""{"properties":{"values":{"decimalList":[1,9007199254740992.02]}}}"""),
            result,
        )
        assertNotEquals(result, digest(decimals("9007199254740992.02", "1")))
        assertNotEquals(result, digest(decimals("1", "9007199254740992.02", "1")))
        assertNotEquals(result, digest(decimals("1", "9007199254740992.01")))
        val emptyDigests = listOf(decimals(), ObjectValue.TextList(emptyList()), ObjectValue.IntegerList(emptyList()))
        assertEquals(3, emptyDigests.map(::digest).toSet().size)
    }

    @Test
    fun `kanonische Befehlsbytes der Text- und Ganzzahllisten bleiben gleich`() {
        val text = """{"properties":{"values":{"textList":["9","10"]}}}"""
        val integer = """{"properties":{"values":{"integerList":[9,10]}}}"""
        assertEquals("4c4dcaad80206669e9c40e3b6af05212f65893a2c2d32a1c232a39f487cadb85", Sha256.hex(text))
        assertEquals("c277175da8e7f7b84e35a6b222816ab0cd72b3f56aefcb46be6e9647aad3e851", Sha256.hex(integer))
        assertEquals(Sha256.hex(text), digest(ObjectValue.TextList(listOf("9", "10"))))
        assertEquals(Sha256.hex(integer), digest(ObjectValue.IntegerList(listOf(9L, 10L))))
    }

    private fun digest(value: ObjectValue): String =
        ObjectCommandContent(tenant, "item", emptyMap(), mapOf("values" to value)).fresh(emptySet(), null).digest

    private fun decimals(vararg values: String): ObjectValue.DecimalList =
        ObjectValue.DecimalList(values.map(::BigDecimal))
}
