package io.github.pt9912.openiam.blf.engine

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class OutboxMessageDigestTest {
    @Test
    fun `Längenpräfix zählt UTF-8-Bytes und übernimmt den Body unverändert`() {
        val body = "{\"tenantId\":\"A\"}".encodeToByteArray()
        val messageId = "00000000-0000-0000-0000-000000000001"
        assertEquals(
            "abed5189664554e60bd16530805ec5934df01a06581f993a4146b3923192469f",
            OutboxMessageDigest.hex("ObjectChanged.v2", "A", messageId, body),
        )
        assertEquals(
            "85c6872b94e2c6c587dccc9ab5b07fb4582de2ac65f51d8f82227dd4af73cf92",
            OutboxMessageDigest.hex("Événement.v2", "A", messageId, byteArrayOf(0, -1, 10)),
        )
    }
}
