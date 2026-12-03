package io.github.pt9912.openiam.iam.types.access

import io.github.pt9912.openiam.blf.api.TypeModuleProvider

/** Typen des Artefakts `open-iam-access-types` (SPEC-253 Nr. 7). */
class AccessTypeModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(Role::class.java, AccessOffer::class.java)
}
