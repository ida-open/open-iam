package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyDestruction
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ObjectCommandContentTest {
    private val tenant = TenantId("t1")
    private val macCalls = mutableListOf<Pair<String, List<String>>>()
    private var active = "key-1"
    private val keys = object : PseudonymKeyProvider {
        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose) = active
        override fun keyState(tenantId: TenantId, keyId: String) = PseudonymKeyState(keyId, KeyPurpose.MAC, 256,
            Instant.EPOCH, retiredAt = Instant.EPOCH.takeIf { keyId != active })

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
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

    @Test
    fun `Entfernen und fehlendes Feld erzeugen verschiedene Inhalte`() {
        val kept = ObjectCommandContent(tenant, "identity", mapOf("typeId" to "identity"), emptyMap())
        val removed = ObjectCommandContent(tenant, "identity", mapOf("typeId" to "identity"), mapOf("protected" to null))
        assertNotEquals(kept.fresh(setOf("protected"), null), removed.fresh(setOf("protected"), null))
        assertEquals(emptyList<Pair<String, List<String>>>(), macCalls)
    }
}
