package io.github.pt9912.openiam.iam.types.identity

import io.github.pt9912.openiam.blf.api.TypeModuleProvider

/** Typen des Artefakts `open-iam-identity-types` (SPEC-253 Nr. 7). */
class IdentityTypeModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(Identity::class.java, OrgUnit::class.java)
}
