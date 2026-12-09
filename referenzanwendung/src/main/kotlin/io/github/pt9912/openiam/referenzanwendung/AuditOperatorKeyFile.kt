package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyFactory
import java.security.PublicKey
import java.security.interfaces.ECPublicKey
import java.security.interfaces.EdECPublicKey
import java.security.spec.X509EncodedKeySpec
import java.time.Instant
import java.util.Base64

internal class AuditOperatorKeyFile private constructor(
    private val scopes: Map<TransactionScope, ScopeKeys>,
) : AuditKeyProvider {
    override fun keys(scope: TransactionScope): List<AuditSigningKey> = checkNotNull(scopes[scope]).keys.toList()

    override fun sign(scope: TransactionScope, keyId: String, data: ByteArray): ByteArray =
        error("Der Betreiberbestand enthält öffentliche Schlüssel")

    fun lastKnownSequence(scope: TransactionScope): Long? = scopes[scope]?.lastKnown

    private class ScopeKeys(val lastKnown: Long?, val keys: MutableList<AuditSigningKey> = mutableListOf())

    companion object {
        /** Eine geladene leere Sicht benötigt eine Scope-Zeile. Ein unlesbarer Bestand bleibt ungeladen. */
        fun load(path: Path): AuditOperatorKeyFile = try {
            Files.newBufferedReader(path, Charsets.UTF_8).useLines(::parse)
        } catch (_: Exception) {
            AuditOperatorKeyFile(emptyMap())
        }

        private fun parse(lines: Sequence<String>): AuditOperatorKeyFile {
            val scopes = linkedMapOf<TransactionScope, ScopeKeys>()
            val keyOwners = mutableMapOf<List<Any>, TransactionScope>()
            for (line in lines) {
                if (line.isBlank() || line.startsWith("#")) continue
                val fields = line.split('\t')
                when (fields.first()) {
                    "scope" -> {
                        require(fields.size == 4)
                        val scope = scope(fields[1], fields[2])
                        val lastKnown = fields[3].takeUnless { it == "-" }?.toLong()?.also { require(it > 0) }
                        require(scopes.putIfAbsent(scope, ScopeKeys(lastKnown)) == null)
                    }
                    "key" -> {
                        require(fields.size == 10)
                        val scope = scope(fields[1], fields[2])
                        val list = scopes.getValue(scope).keys
                        val key = key(scope, fields)
                        require(list.none { it.keyId == key.keyId })
                        val publicKey = identity(key.publicKey)
                        val previousOwner = keyOwners.putIfAbsent(publicKey, scope)
                        require(previousOwner == null || previousOwner == scope)
                        list += key
                    }
                    else -> error("Unbekannte Zeilenart")
                }
            }
            return AuditOperatorKeyFile(scopes)
        }

        private fun scope(kind: String, id: String): TransactionScope = when (kind) {
            "INSTALLATION" -> TransactionScope.Installation.also { require(id == "-") }
            "TENANT" -> TransactionScope.Tenant(TenantId(id))
            else -> error("Unbekannter Geltungsraum")
        }

        private fun key(scope: TransactionScope, fields: List<String>): AuditSigningKey {
            val algorithm = AuditKeyAlgorithm.valueOf(fields[4])
            val jcaName = if (algorithm == AuditKeyAlgorithm.ED25519) "Ed25519" else "EC"
            val encoded = X509EncodedKeySpec(Base64.getDecoder().decode(fields[5]))
            return AuditSigningKey(
                (scope as? TransactionScope.Tenant)?.tenantId, fields[3], algorithm,
                KeyFactory.getInstance(jcaName).generatePublic(encoded), Instant.parse(fields[6]),
                optionalInstant(fields[7]), optionalInstant(fields[8]), optionalInstant(fields[9]),
            )
        }

        private fun identity(key: PublicKey): List<Any> = when (key) {
            is EdECPublicKey -> listOf(key.params.name, key.point.y, key.point.isXOdd)
            is ECPublicKey -> listOf("EC", key.params.curve, key.params.generator, key.params.order,
                key.params.cofactor, key.w)
            else -> error("Unbekanntes Prüfverfahren")
        }

        private fun optionalInstant(value: String): Instant? = value.takeUnless { it == "-" }?.let(Instant::parse)
    }
}
