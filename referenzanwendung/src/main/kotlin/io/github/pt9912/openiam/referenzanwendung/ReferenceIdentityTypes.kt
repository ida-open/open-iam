package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.TypeModuleProvider

/** Registriert die Attribute, die Befehle und feste Zielbindungen der Referenzanwendung lesen. */
internal object ReferenceIdentityTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(ReferenceIdentity::class.java)
}

@ExtendsType("identity")
internal data class ReferenceIdentity(
    val x_given_name: String?,
    val x_family_name: String?,
    val x_email: String?,
    val x_department: String?,
    @Calculated val x_display_name: String?,
)
