package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.ZielKonfiguration

/** Beispiel: ein Keycloak-Ziel eines Mandanten, für die Komposition und für die Übergabe des Betreibers. */
class KeycloakAnbindung(private val mandant: TenantId, private val adresse: Endpoint) {
    /** Zielkonfiguration für den Bau der Komposition; sie nennt kein Secret. */
    fun ziel(): ZielKonfiguration = Basiskomposition.keycloak(mandant, adresse, targetId = ZIEL)

    /** Übergibt nach der Initialisierung den vollständigen Stand des Mandanten; [betreiber] ist, wer handelt. */
    fun uebergeben(anwendung: Basiskomposition, betreiber: Actor) {
        val bindung = Basiskomposition.keycloakOperatorBinding(
            mandant, adresse, secret = SecretRef("standort-west", "idm-client"), targetId = ZIEL,
        )
        anwendung.operatorBindings.apply(mandant, listOf(bindung), emptyList(), changedBy = betreiber)
    }

    private companion object {
        const val ZIEL = "idm-west"
    }
}
