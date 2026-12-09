package io.github.pt9912.openiam.blf.engine

import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.HexFormat

/** Prüfdigest der Broker-Nachricht nach SPEC-402 Nr. 3 g) und h). */
internal object OutboxMessageDigest {
    fun hex(type: String, tenantId: String, messageId: String, body: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val prefix = ByteBuffer.allocate(Long.SIZE_BYTES)
        val parts = listOf(type.encodeToByteArray(), tenantId.encodeToByteArray(), messageId.encodeToByteArray(), body)
        for (part in parts) {
            prefix.clear().putLong(part.size.toLong())
            digest.update(prefix.array())
            digest.update(part)
        }
        return HexFormat.of().formatHex(digest.digest())
    }
}
