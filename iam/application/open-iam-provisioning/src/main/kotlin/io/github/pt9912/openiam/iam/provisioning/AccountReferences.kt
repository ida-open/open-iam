package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.util.Base64

/** Eingang und Länge der Suchwerte eines Kontos (SPEC-364 Nr. 5). */
internal object AccountSearchInput {
    const val ID = "ID"
    const val MATCH = "MATCH"
    const val MAC_BYTES = 32
    private const val DOMAIN = "account-exemption"

    fun bytes(tenantId: TenantId, targetId: String, kind: String, value: Any): ByteArray =
        CanonicalJson.bytes(listOf(DOMAIN, tenantId.value, targetId, kind, value))
}

/**
 * Suchwerte der `externalId` für `accountRef` und `foundAccountRef` eines `DRIFT_REPORTED` (SPEC-123 g)) in der Form
 * `ID`, als Base64url ohne Füllzeichen und unter dem aktiven Schlüssel. Ohne [keys] und bei jedem Fehler der
 * Schlüsselverwahrung fehlen sie.
 */
internal class AccountReferences(private val keys: LookupKeyProvider?) {
    /** Die Suchwerte zu [externalIds] in deren Reihenfolge, alle unter demselben Schlüssel, oder keiner. */
    fun of(tenantId: TenantId, targetId: String, externalIds: List<String>): List<String>? {
        val provider = keys ?: return null
        return try {
            val keyId = provider.activeKeyId(tenantId, LookupPurpose.ACCOUNT_EXEMPTION)
            externalIds.map { externalId ->
                val input = AccountSearchInput.bytes(tenantId, targetId, AccountSearchInput.ID, externalId)
                val mac = provider.mac(tenantId, keyId, input)
                if (mac.size != AccountSearchInput.MAC_BYTES) return null
                Base64.getUrlEncoder().withoutPadding().encodeToString(mac)
            }
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Ein verschwundenes verwaltetes Konto (SPEC-450 Nr. 2 g)): [found] sagt, ob an seiner Stelle ein anderes gefunden ist;
 * die Suchwerte fehlen ohne verfügbaren Schlüssel.
 */
internal data class MissingAccount(val found: Boolean, val accountRef: String?, val foundAccountRef: String?)
