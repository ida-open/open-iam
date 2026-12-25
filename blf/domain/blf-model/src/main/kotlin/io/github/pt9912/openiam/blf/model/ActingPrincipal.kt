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
        hasPermittedCharacters(it) && it.issuer.isNotBlank() && it.principalId.isNotBlank() &&
            it.issuer != SYSTEM_ISSUER
    }

    /**
     * Ob [actor] kein Zeichen trägt, das für einen Principal ausgeschlossen ist (SPEC-382 Nr. 4): in beiden Feldern ein
     * einzelnes Surrogat oder ein Nichtzeichen, in `issuer` außerdem U+0000. Leere Felder und `system` weist
     * allein [of] ab.
     */
    fun hasPermittedCharacters(actor: Actor): Boolean =
        AuditJson.isIJsonText(actor.issuer) && AuditJson.isIJsonText(actor.principalId) && '\u0000' !in actor.issuer
}
