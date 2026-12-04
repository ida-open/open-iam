package io.github.pt9912.openiam.blf.api

/**
 * Die Mandanten, die die Liste der Mandanten nennen darf (SPEC-301 Nr. 3 c)): `All` oder `Only` mit der Menge, für die
 * der Aussteller des Principals gilt (SPEC-300 Nr. 2 e)). Der Aufruf der Liste trägt keine Voreinstellung dafür.
 *
 * Grenze: `TenantId` ist eine Value Class; ein Java-Aufrufer bildet `Only` nicht, `All` allein erreicht er.
 */
sealed interface PermittedTenants {
    data object All : PermittedTenants

    data class Only(val tenantIds: Set<TenantId>) : PermittedTenants
}
