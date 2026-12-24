package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.TenantId
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** Liest die zugeordnete Verwahrung je Operation. Jede Schlüsselkennung gehört innerhalb ihres Mandanten einem Zweck. */
class MessLookup(private val files: Map<TenantId, Path>) : LookupKeyProvider {
    private data class Key(val purpose: LookupPurpose, val id: String, val active: Boolean, val material: SecretKeySpec)

    private fun storedKeys(tenant: TenantId): List<Key> {
        val records = Files.readAllLines(files.getValue(tenant)).map { line ->
            val fields = line.split('\t')
            require(fields.size == 5 && fields[0] == tenant.value && fields[2].isNotBlank())
            val bytes = Base64.getDecoder().decode(fields[4])
            require(bytes.size == KEY_BYTES)
            Key(LookupPurpose.valueOf(fields[1]), fields[2], fields[3].toBooleanStrict(), SecretKeySpec(bytes, ALGORITHM))
        }
        require(records.distinctBy { it.id }.size == records.size)
        require(records.groupBy { it.purpose }.values.all { group -> group.count { it.active } == 1 })
        return records
    }

    override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String =
        storedKeys(tenantId).single { it.purpose == purpose && it.active }.id

    override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String> =
        storedKeys(tenantId).filter { it.purpose == purpose }.map { it.id }.also { require(it.isNotEmpty()) }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        val key = storedKeys(tenantId).single { it.id == keyId }
        return Mac.getInstance(ALGORITHM).run {
            init(key.material)
            doFinal(input)
        }
    }

    companion object {
        val MANDANT = TenantId("t-messung")
        private const val ALGORITHM = "HmacSHA256"
        private const val KEY_BYTES = 32

        fun open(path: Path): MessLookup = MessLookup(mapOf(MANDANT to path)).also { provider ->
            for (purpose in LookupPurpose.entries) provider.activeKeyId(MANDANT, purpose)
        }

        fun provision(path: Path) {
            val perms = PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------"))
            val staged = Files.createTempFile(path.parent, ".lookup-", ".tmp", perms)
            try {
                Files.newBufferedWriter(staged).use { writer ->
                    for (purpose in LookupPurpose.entries) {
                        writer.appendLine("${MANDANT.value}\t${purpose.name}\t${UUID.randomUUID()}\ttrue\t${randomMaterial()}")
                    }
                }
                open(staged)
                Files.createLink(path, staged)
            } finally {
                Files.delete(staged)
            }
        }

        fun randomMaterial(): String = Base64.getEncoder().encodeToString(ByteArray(KEY_BYTES).also(SecureRandom()::nextBytes))
    }
}
