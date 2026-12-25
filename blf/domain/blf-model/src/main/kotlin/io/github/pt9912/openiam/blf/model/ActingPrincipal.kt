package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor

/**
 * Ob eine Angabe des Betreibers einen handelnden Principal nennt (SPEC-357 Nr. 2). Leerraum folgt [isBlank], das in
 * der Zeichenmenge mit der Festlegung übereinstimmt; die Zeichen eines Audit-Ereignisses prüft [AuditJson].
 */
object ActingPrincipal {
    private const val SYSTEM_ISSUER = "system"

    /** [actor], wenn er einen handelnden Principal nennt, sonst `null`; U+0000 in `principalId` ist zulässig. */
    fun of(actor: Actor?): Actor? = actor?.takeIf {
        names(it.issuer) && names(it.principalId) && '\u0000' !in it.issuer && it.issuer != SYSTEM_ISSUER
    }

    private fun names(value: String) = value.isNotBlank() && AuditJson.isIJsonText(value)
}
