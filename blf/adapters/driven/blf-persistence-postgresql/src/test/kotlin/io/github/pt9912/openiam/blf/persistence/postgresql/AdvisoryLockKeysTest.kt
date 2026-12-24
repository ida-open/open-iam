package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.nio.ByteBuffer
import java.security.MessageDigest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class AdvisoryLockKeysTest {
    /**
     * Jeder Schlüssel sind die ersten acht Bytes von SHA-256 über die Kennung der Sperre in UTF-8, gelesen als 64-Bit-
     * Zahl mit Vorzeichen; die Kennung trennt Art, Mandant und Paket durch ein Nullzeichen.
     */
    @Test
    fun `Schlüssel folgen der Kennung der Sperre`() {
        val tenant = TenantId("werkstatt")

        assertEquals(expected("open-iam/tenant-registry/v1\u0000werkstatt"), AdvisoryLockKeys.tenant(tenant))
        assertEquals(
            expected("open-iam/counter/v1\u0000rights\u0000werkstatt\u0000"),
            AdvisoryLockKeys.counter(tenant, null),
        )
        assertEquals(
            expected("open-iam/counter/v1\u0000package\u0000werkstatt\u0000paket-1"),
            AdvisoryLockKeys.counter(tenant, "paket-1"),
        )
        assertEquals(expected("open-iam/value-form-upgrade/v1"), AdvisoryLockKeys.valueFormUpgrade())
    }

    /** Rechtezähler, leere Paketkennung, Pakete und Mandanten sperren je eigenen Schlüssel. */
    @Test
    fun `Art Mandant und Paket trennen die Schlüssel`() {
        val first = TenantId("a")
        val keys = listOf(
            AdvisoryLockKeys.tenant(first),
            AdvisoryLockKeys.counter(first, null),
            AdvisoryLockKeys.counter(first, ""),
            AdvisoryLockKeys.counter(first, "p"),
            AdvisoryLockKeys.counter(TenantId("b"), "p"),
            AdvisoryLockKeys.counter(TenantId("b"), null),
        )

        assertEquals(keys.size, keys.toSet().size)
    }

    private fun expected(identity: String): Long =
        ByteBuffer.wrap(MessageDigest.getInstance("SHA-256").digest(identity.toByteArray())).long
}
