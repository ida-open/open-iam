package io.github.pt9912.openiam.blf.api

import java.time.Instant

/** Zweck eines Pseudonymisierungsschlüssels; `MAC` und `VAULT` nutzen verschiedene Schlüssel (SPEC-236 Nr. 1). */
enum class KeyPurpose { MAC, VAULT }

/**
 * Zustand eines Schlüssels (SPEC-236 Nr. 3): [keyId] ist je Mandant eindeutig, [bits] die Länge, [validFrom] liegt bei
 * einem später eingeführten Schlüssel desselben Zwecks nach dem jedes früheren. Die übrigen Zeitpunkte stehen, sobald
 * der Zustand eintrat; ein Schlüssel mit [destroyedAt] ist nicht mehr nutzbar.
 */
data class PseudonymKeyState(
    val keyId: String,
    val purpose: KeyPurpose,
    val bits: Int,
    val validFrom: Instant,
    val retiredAt: Instant? = null,
    val revokedAt: Instant? = null,
    val compromisedFrom: Instant? = null,
    val destroyedAt: Instant? = null,
)

/** Ergebnis von `destroyKeys`: `PENDING`, bis der Betreiber die Vernichtung bestätigt hat (SPEC-236 Nr. 1 b)). */
enum class KeyDestruction { DESTROYED, PENDING }

/**
 * Driven Port der Pseudonymisierungsschlüssel (SPEC-236 Nr. 1): Schlüsselmaterial verlässt die Verwahrung hinter dem
 * Port nicht. Jeder Mandant hat eigene Schlüssel; ein Aufruf für einen Schlüssel eines anderen Mandanten wirft.
 */
interface PseudonymKeyProvider {
    /**
     * Jeder Schlüssel, den der Mandant je hatte, auch der vernichtete mit `destroyedAt`; ist die Verwahrung nicht
     * erreichbar, wirft sie, nie eine leere oder verkürzte Liste.
     */
    fun keys(tenantId: TenantId): List<PseudonymKeyState>

    /**
     * Die Kennung des aktiven Schlüssels des [purpose]. Die lokale Verwahrung wirft bei keinem oder mehreren
     * zugleich als aktiv bestimmten Schlüsseln dieses Zwecks. Ein ruhender Schlüssel ist lesbar. Verschiedene
     * Instanzen können beim Wechsel je eine in sich konsistente Wahl melden (SPEC-236 Nr. 3 d) und Nr. 8 h)).
     */
    fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String

    /**
     * Zustand des Schlüssels [keyId] des Mandanten, nie `null`: für den vernichteten der Zustand mit `destroyedAt`, für
     * einen Schlüssel, den der Mandant nie hatte, auch den eines anderen Mandanten, eine Ausnahme (wie [mac], [seal]
     * und [open]).
     */
    fun keyState(tenantId: TenantId, keyId: String): PseudonymKeyState

    fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray

    fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray

    fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray): ByteArray

    /** Zufall eines Generators der Klassen nach SPEC-236 Nr. 1. */
    fun randomBytes(n: Int): ByteArray

    /**
     * Vernichtet alle Schlüssel des Mandanten und berührt keinen anderen; idempotent. Danach tragen sie in [keys]
     * `destroyedAt`, und [mac], [seal] und [open] werfen.
     */
    fun destroyKeys(tenantId: TenantId): KeyDestruction
}
