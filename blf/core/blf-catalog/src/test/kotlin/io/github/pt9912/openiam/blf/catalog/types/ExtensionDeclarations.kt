package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.Managed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ParticipantRequired
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique

/** Framework: der freigegebene Typ `identity`, mit einem Attribut und ohne Erweiterung. */
@ObjectType("identity")
@Extensible
data class BaseIdentity(val name: String)

/** Anwendung: zwei Erweiterungen von `identity` in einem Typmodul. */
@ExtendsType("identity")
data class DepartmentExtension(val x_department: String?, @Size(max = 5) @Indexed val x_code: String?)

@ExtendsType("identity")
data class PhoneExtension(@Unique val x_phone: String?)

/** Dieselben Attribute in einer Klasse, wie das Framework sie in einem Schritt deklarierte. */
@ObjectType("identity")
@Extensible
data class FlatIdentity(
    val name: String,
    @Indexed @Size(max = 5) val x_code: String?,
    val x_department: String?,
    @Unique val x_phone: String?,
)

@ObjectType("role")
@Managed
@Extensible
data class BaseRole(val title: String)

@ExtendsType("role")
data class RoleExtension(val x_note: String?)

/** Typmodul des Frameworks und Typmodul der Anwendung getrennt, wie zwei Artefakte. */
class FrameworkModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(BaseIdentity::class.java, BaseRole::class.java)
}

class ApplicationModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(
        PhoneExtension::class.java, DepartmentExtension::class.java, RoleExtension::class.java,
    )
}

class FlatModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(FlatIdentity::class.java)
}

// Kennzeichnungen nach SPEC-253 Nr. 12 d), wie die Typartefakte der IAM-Module sie setzen.

@ObjectType("identity")
@Extensible
@ParticipantRequired
@Relation(id = "identity_unit", target = "org_unit", min = 0, max = 1, managed = true, readableViaObjectPorts = false)
@Relation(
    id = "identity_manager", target = "identity", min = 0, max = 1, managed = true, removedWithTarget = true,
    readableViaObjectPorts = false,
)
@Relation(
    id = "identity_responsible", target = "identity", min = 0, max = 1, managed = true, removedWithTarget = true,
    readableViaObjectPorts = false,
)
class MarkedIdentity

@ObjectType("org_unit")
@Managed
@Relation(id = "org_unit_parent", target = "org_unit", min = 0, max = 1, managed = true, readableViaObjectPorts = false)
data class MarkedOrgUnit(@Size(min = 1, max = 255) val name: String)

@ObjectType("role")
@Managed
@Extensible
@Relation(id = "role_assignment", target = "identity", managed = true, readableViaObjectPorts = false)
data class MarkedRole(val name: String)

@ObjectType("account")
@Managed
@Extensible
@Relation(id = "account_of", target = "identity", min = 1, max = 1, managed = true)
data class MarkedAccount(val state: String)

@ObjectType("access_offer")
@Managed
@Extensible
data class MarkedAccessOffer(val name: String)

/** Ein Typ der Anwendung mit Relation ohne Kennzeichnung. */
@ObjectType("plain")
@Relation(id = "plain_to_identity", target = "identity")
data class PlainType(val label: String?)

/** `role` mit derselben Relation, aber ohne Kennzeichnung. */
@ObjectType("role")
@Extensible
@Relation(id = "role_assignment", target = "identity")
data class UnmarkedRole(val name: String)

class MarkedModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(
        MarkedIdentity::class.java, MarkedOrgUnit::class.java, MarkedRole::class.java, MarkedAccount::class.java,
        MarkedAccessOffer::class.java, PlainType::class.java,
    )
}

class UnmarkedModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(
        MarkedIdentity::class.java, MarkedOrgUnit::class.java, UnmarkedRole::class.java,
    )
}
