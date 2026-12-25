package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant

/**
 * Angaben eines Access Tokens, das **bereits geprüft ist**: Signatur, Aussteller, Audience, Typ und Laufzeit, dazu ein
 * nicht leeres `sub`. Diese Klasse prüft nichts davon. [principalId] ist `sub`, [ausgestelltUm] `iat`, [angemeldetUm]
 * `auth_time`.
 */
class GeprueftesToken(
    val issuer: String,
    val principalId: String,
    val ausgestelltUm: Instant,
    val angemeldetUm: Instant?,
    val claims: Map<String, Any>,
)

/**
 * Beispiel: bildet aus einem geprüften Token den Sicherheitskontext. [mandantClaim] und [berechtigungClaim] nennen die
 * Claims des Providers; ohne [berechtigungClaim] sind die Berechtigungen leer.
 */
class Anmeldung(
    private val bindung: Mandantenbindung,
    private val mandantClaim: String,
    private val berechtigungClaim: String?,
) {
    fun kontext(token: GeprueftesToken, correlationId: String): SecurityContext {
        val mandant = mandant(token.claims[mandantClaim])
        val rechte = berechtigungen(berechtigungClaim?.let(token.claims::get))
        bindung.pruefen(Angemeldet(token.issuer, token.principalId, setOf(mandant)), mandant, correlationId)
        return SecurityContext(
            principalId = token.principalId,
            principalType = "unknown",
            issuer = token.issuer,
            tenantId = mandant,
            identityId = null,
            permissions = rechte,
            authenticatedAt = token.angemeldetUm ?: token.ausgestelltUm,
            correlationId = correlationId,
        )
    }

    private fun mandant(claim: Any?): String {
        val werte = claim as? List<*> ?: listOfNotNull(claim)
        if (werte.size > 1) throw BlfException(ErrorCode.TENANT_CONTEXT_AMBIGUOUS)
        val einziger = werte.singleOrNull() as? String
        return einziger?.ifEmpty { null } ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
    }

    /** Ein Text wird am Leerzeichen getrennt; ein Array ergibt je Text eine Berechtigung. */
    private fun berechtigungen(claim: Any?): Set<String> {
        val werte = when (claim) {
            null -> emptyList()
            is String -> claim.split(' ')
            is List<*> -> claim.map { it as? String ?: throw BlfException(ErrorCode.ACCESS_DENIED) }
            else -> throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        return werte.filter(String::isNotEmpty).toSet()
    }
}
