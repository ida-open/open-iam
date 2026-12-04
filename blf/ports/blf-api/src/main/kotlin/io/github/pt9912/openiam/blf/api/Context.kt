package io.github.pt9912.openiam.blf.api

import java.time.Instant

/**
 * Mandant: 1 bis 64 Zeichen aus `[A-Za-z0-9_-]` (SPEC-301 Nr. 1 a)); einen Nullwert kennt der Typ nicht. Eine finale
 * Klasse mit Wertgleichheit und keine Value Class: Ein Java-Aufrufer bildet sie mit `new TenantId(...)` (SPEC-104).
 */
class TenantId(val value: String) {
    init {
        require(PATTERN.matches(value)) { "tenantId hat nicht die Form nach SPEC-301 Nr. 1 a)" }
    }

    override fun equals(other: Any?): Boolean = other is TenantId && other.value == value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value

    companion object {
        private val PATTERN = Regex("[A-Za-z0-9_-]{1,64}")

        @JvmStatic
        fun isValid(value: String): Boolean = PATTERN.matches(value)
    }
}

/** Sicherheitskontext eines Driving Ports (SPEC-042); `tenantId` fehlt allein im Verwaltungskontext. */
data class SecurityContext(
    val principalId: String,
    val principalType: String,
    val issuer: String,
    val tenantId: String?,
    val identityId: String?,
    val permissions: Set<String>,
    val authenticatedAt: Instant,
    val correlationId: String,
)

/** Uhr des Frameworks (SPEC-226 Nr. 4). */
fun interface Clock {
    fun now(): Instant
}
