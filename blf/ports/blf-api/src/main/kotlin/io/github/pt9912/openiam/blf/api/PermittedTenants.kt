package io.github.pt9912.openiam.blf.api

/**
 * Die Mandanten, die [io.github.pt9912.openiam.iam.api.TenantAdministrationPort.list] nennen darf (SPEC-301 Nr. 3 c)):
 * `All` oder `Only` mit der Menge, für die der Aussteller des Principals gilt (SPEC-300 Nr. 2 e)). Der Aufruf hat keine
 * Voreinstellung.
 */
sealed interface PermittedTenants {
    data object All : PermittedTenants

    data class Only(val tenantIds: Set<TenantId>) : PermittedTenants
}
