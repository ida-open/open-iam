package io.github.pt9912.openiam.iam.types.provisioning

import io.github.pt9912.openiam.blf.api.TypeModuleProvider

/** Typen des Artefakts `open-iam-provisioning-types` (SPEC-253 Nr. 7). */
class ProvisioningTypeModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(Account::class.java)
}
