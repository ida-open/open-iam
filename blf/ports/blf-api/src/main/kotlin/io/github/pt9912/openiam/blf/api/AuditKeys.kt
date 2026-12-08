package io.github.pt9912.openiam.blf.api

import java.security.PublicKey
import java.time.Instant

/** Verfahren der Signatur eines Prüfpunkts (SPEC-222 Nr. 6 a), SPEC-207); ein weiteres ändert die Spezifikation. */
enum class AuditKeyAlgorithm { ED25519, ECDSA_P256 }

/**
 * Schlüssel im Bestand eines Mandanten oder der Installation (SPEC-222 Nr. 6 a)): [tenantId] fehlt allein bei einem
 * Schlüssel der Installation (SPEC-458 Nr. 1). [keyId] ist je Geltungsraum eindeutig. [revokedAt] und
 * [compromisedFrom] stehen, sobald der Betreiber sie setzte; ein widerrufener oder abgelaufener Schlüssel bleibt im
 * Bestand, weil die Prüfung mit ihm die früheren Prüfpunkte verifiziert. [publicKey] trägt beim Austausch ein
 * DER-kodiertes X.509 SubjectPublicKeyInfo mit der Verfahrenskennung und bei ECDSA mit der benannten Kurve P-256.
 */
data class AuditSigningKey(
    val tenantId: TenantId?,
    val keyId: String,
    val algorithm: AuditKeyAlgorithm,
    val publicKey: PublicKey,
    val validFrom: Instant,
    val validUntil: Instant? = null,
    val revokedAt: Instant? = null,
    val compromisedFrom: Instant? = null,
)

/**
 * Driven Port des Schlüsselbestands der Audit-Prüfpunkte (SPEC-458): Den Bestand führt allein der Port, außerhalb der
 * Datenhaltung; das Framework speichert keinen Schlüssel. Jeder Mandant und die Installation haben eigene Schlüssel;
 * der Bestand eines [TransactionScope] nennt keinen Schlüssel eines anderen.
 */
interface AuditKeyProvider {
    /**
     * Jeder Schlüssel des Geltungsraums mit seinem Zustand, auch der widerrufene, abgelaufene und kompromittierte; ist
     * die Schlüsselverwaltung nicht erreichbar, wirft sie, nie eine leere oder verkürzte Liste. Ein Geltungsraum ohne
     * angelegten Schlüssel liefert eine leere Liste.
     */
    fun keys(scope: TransactionScope): List<AuditSigningKey>

    /**
     * Signatur von [data] mit dem Schlüssel [keyId] des Geltungsraums; die Signatur besteht gegen den `publicKey`
     * desselben Schlüssels aus [keys]. ECDSA_P256 verwendet SHA-256 und gibt die ASN.1-DER-Sequenz aus `r` und `s` aus.
     * Fremde und unbekannte Kennungen ergeben dieselbe neutrale Ausnahmeart und Meldung ohne Fehlercode.
     * Bei nicht erreichbarer Schlüsselverwaltung wirft der Port.
     *
     * Grenze: Ob `sign` mit einem widerrufenen Schlüssel wirft, legt SPEC-458 nicht fest; die Wahl des Schlüssels
     * trifft das Framework (SPEC-458 Nr. 2).
     */
    fun sign(scope: TransactionScope, keyId: String, data: ByteArray): ByteArray
}
