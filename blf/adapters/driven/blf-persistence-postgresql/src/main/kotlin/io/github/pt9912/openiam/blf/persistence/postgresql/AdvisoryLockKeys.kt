package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.Sha256

/**
 * Schlüssel der Advisory-Sperren: die ersten 16 Hexziffern von SHA-256 über die Kennung der Sperre, als 64-Bit-Zahl mit
 * Vorzeichen. Kopplung: Replikate verschiedener Stände sperren nur dann gegeneinander, wenn sie denselben Schlüssel
 * bilden.
 */
internal object AdvisoryLockKeys {
    fun tenant(tenantId: TenantId): Long = key("open-iam/tenant-registry/v1\u0000${tenantId.value}")

    fun counter(tenantId: TenantId, packageId: String?): Long {
        val kind = if (packageId == null) "rights" else "package"
        return key("open-iam/counter/v1\u0000$kind\u0000${tenantId.value}\u0000${packageId.orEmpty()}")
    }

    fun standCause(tenantId: TenantId, stand: String): Long =
        key("open-iam/stand-cause/v1\u0000${tenantId.value}\u0000$stand")

    fun standCauseUpgrade(): Long = key("open-iam/stand-cause-upgrade/v1")

    fun valueFormUpgrade(): Long = key("open-iam/value-form-upgrade/v1")

    fun moduleSchema(): Long = key("open-iam/module-schema/v1")

    fun modulePublication(): Long = key("open-iam/module-publication/v1")

    fun module(artifact: String): Long = key("open-iam/module-use/v1\u0000$artifact")

    private fun key(identity: String): Long = Sha256.hex(identity).take(16).toULong(16).toLong()
}
