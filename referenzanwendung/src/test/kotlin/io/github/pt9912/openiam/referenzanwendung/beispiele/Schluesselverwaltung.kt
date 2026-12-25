package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import java.security.SecureRandom
import java.util.concurrent.CopyOnWriteArrayList
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** Beispiel: löst eine Referenz über [tresor] auf, die Abfrage Ihres Secret-Speichers. */
class TresorSecretProvider(private val tresor: (SecretRef) -> SecretValue?) : SecretProvider {
    override fun resolve(ref: SecretRef): SecretValue =
        tresor(ref) ?: throw NoSuchElementException("Kein Secret zu ${ref.scope}/${ref.name}")
}

/** Ein Suchschlüssel mit 256 Bit; er gehört einem Mandanten und dient einem Zweck. */
class Suchschluessel(val tenantId: TenantId, val purpose: LookupPurpose, val keyId: String, val wert: ByteArray)

/** Beispiel: [bestand] liefert alle Suchschlüssel Ihrer Verwaltung, den aktiven je Zweck zuletzt, oder wirft. */
class BestandLookupKeyProvider(private val bestand: () -> List<Suchschluessel>) : LookupKeyProvider {
    override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String =
        readableKeyIds(tenantId, purpose).last()

    override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String> =
        bestand().filter { it.tenantId == tenantId && it.purpose == purpose }.map { it.keyId }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        val schluessel = bestand().first { it.tenantId == tenantId && it.keyId == keyId }
        return Mac.getInstance("HmacSHA256").run {
            init(SecretKeySpec(schluessel.wert, algorithm))
            doFinal(input)
        }
    }
}

/**
 * Zufällige Suchschlüssel im Speicher, allein für die Beispiele: Nach einem Neustart sind sie weg. Eine Anwendung liest
 * den Bestand aus ihrer Schlüsselverwaltung.
 */
class SuchschluesselImSpeicher {
    private val schluessel = CopyOnWriteArrayList<Suchschluessel>()

    fun aktivieren(tenantId: TenantId, purpose: LookupPurpose, keyId: String) {
        val wert = ByteArray(SCHLUESSEL_BYTES).also(SecureRandom()::nextBytes)
        schluessel += Suchschluessel(tenantId, purpose, keyId, wert)
    }

    fun bestand(): List<Suchschluessel> = schluessel.toList()

    private companion object {
        const val SCHLUESSEL_BYTES = 32
    }
}
