package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.RelationMarking
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Typ der Anwendung, der `identity` erweitert (SPEC-253 Nr. 8). */
@ExtendsType("identity")
data class DepartmentExtension(val x_department: String?)

class ApplicationTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(DepartmentExtension::class.java)
}

/** Je eine Erweiterung der fünf Typen: Freigegeben sind genau vier (SPEC-253 Nr. 8). */
@ExtendsType("role")
data class RoleExtension(val x_note: String?)

@ExtendsType("access_offer")
data class AccessOfferExtension(val x_note: String?)

@ExtendsType("account")
data class AccountExtension(val x_note: String?)

@ExtendsType("org_unit")
data class OrgUnitExtension(val x_note: String?)

/**
 * Der Test liest die drei IAM-Typartefakte über die Typregistratur des Kerns. Die Build-Datei eines
 * Typartefakts kennt allein `blf-api` (SPEC-076 d)).
 */
class TypartefakteTest {
    private val registry = TypeRegistry.load(javaClass.classLoader)

    private fun text(id: String, required: Boolean = true, size: SizeDefinition? = null, unique: Boolean = false) =
        PropertyDefinition(id, DataType.TEXT, required = required, size = size, unique = unique)

    private fun list(id: String, size: SizeDefinition? = null) =
        PropertyDefinition(id, DataType.LIST, DataType.TEXT, required = true, size = size)

    private fun properties(typeId: String) = registry.snapshot(typeId)!!.propertyDefinitions

    private fun relations(typeId: String) = registry.snapshot(typeId)!!.relationDefinitions

    /**
     * @spec SPEC-253 Nr. 7 Die geladenen IAM-Typartefakte ergeben genau die fünf vorgesehenen Typkennungen.
     */
    @Test
    fun `die Typartefakte nennen genau die Typen identity, org_unit, role, access_offer und account`() {
        assertEquals(
            listOf("access_offer", "account", "identity", "org_unit", "role"),
            registry.snapshots.map { it.typeId },
        )
    }

    /**
     * @spec SPEC-253 Nr. 10 e) Die Typen führen die deklarierten Attribute und Relationen der Organisationseinheit.
     */
    @Test
    fun `identity hat keine Attribute und die drei Relationen, org_unit den Namen und die übergeordnete Einheit`() {
        assertEquals(emptyList<PropertyDefinition>(), properties("identity"))
        assertEquals(
            listOf(
                RelationDefinition("identity_manager", "identity", 0, 1),
                RelationDefinition("identity_responsible", "identity", 0, 1),
                RelationDefinition("identity_unit", "org_unit", 0, 1),
            ),
            relations("identity"),
        )
        assertEquals(listOf(text("name", size = SizeDefinition(1, 255))), properties("org_unit"))
        assertEquals(listOf(RelationDefinition("org_unit_parent", "org_unit", 0, 1)), relations("org_unit"))
    }

    /**
     * @spec SPEC-253 Nr. 10 a) Der Rollensnapshot enthält die Katalogattribute und die Zuweisungsrelation.
     */
    @Test
    fun `role trägt die Attribute des Rollenkatalogs und die Zuweisung`() {
        assertEquals(
            listOf(
                PropertyDefinition("approvalRequired", DataType.BOOLEAN, required = true),
                list("approvalStages", SizeDefinition(1, 3)),
                text("description", size = SizeDefinition(1, 1024)),
                list("identityKinds"),
                PropertyDefinition("maxAssignmentDays", DataType.INTEGER),
                text("name", size = SizeDefinition(1, 255), unique = true),
                list("owners"),
                list("permissions"),
            ),
            properties("role"),
        )
        assertEquals(listOf(RelationDefinition("role_assignment", "identity", 0, null)), relations("role"))
    }

    /**
     * @spec SPEC-253 Nr. 10 f) Der Angebotssnapshot enthält die Angebotsattribute und keine Relationen.
     */
    @Test
    fun `access_offer trägt die Attribute des Angebots und keine Relation`() {
        assertEquals(
            listOf(
                PropertyDefinition("approvalRequired", DataType.BOOLEAN, required = true),
                list("approvalStages", SizeDefinition(1, 3)),
                text("description", size = SizeDefinition(1, 1024)),
                text("displayAttributeId", required = false),
                list("identityKinds"),
                PropertyDefinition("maxAccessDays", DataType.INTEGER),
                text("name", size = SizeDefinition(1, 255)),
                text("relationTypeId", unique = true),
                text("responsibleRelationTypeId", required = false),
            ),
            properties("access_offer"),
        )
        assertEquals(emptyList<RelationDefinition>(), relations("access_offer"))
    }

    /**
     * @spec SPEC-253 Nr. 10 b) Der Kontosnapshot enthält die Kontoattribute und die Relation zur Identität.
     */
    @Test
    fun `account trägt die Attribute des Kontos und die Relation zur Identität`() {
        assertEquals(
            listOf(
                PropertyDefinition("activationPending", DataType.BOOLEAN),
                text("externalId"),
                PropertyDefinition("serviceAccount", DataType.BOOLEAN, required = true),
                PropertyDefinition("stableId", DataType.TEXT),
                PropertyDefinition("state", DataType.ENUM, required = true, enumValues = listOf("ACTIVE", "DISABLED")),
                text("targetId"),
            ),
            properties("account"),
        )
        assertEquals(listOf(RelationDefinition("account_of", "identity", 1, 1)), relations("account"))
    }

    /**
     * @spec SPEC-253 Nr. 10 d) und Nr. 12 d) Die Registratur hält die Deklarationsmarkierungen an Typen und Relationen.
     */
    @Test
    fun `die Kennzeichnungen stehen an genau den Typen und Relationen von SPEC-253 Nr 12 d`() {
        val markings = registry.markings
        assertEquals(setOf("role", "account", "org_unit", "access_offer"), markings.managedTypes)
        assertEquals(setOf("identity"), markings.participantRequiredTypes)
        val declared = registry.snapshots.flatMap { type -> type.relationDefinitions.map { type.typeId to it.relationId } }
        val hidden = RelationMarking(managed = true, removedWithTarget = false, readableViaObjectPorts = false)
        val expected = mapOf(
            ("role" to "role_assignment") to hidden,
            ("account" to "account_of") to RelationMarking(true, false, true),
            ("org_unit" to "org_unit_parent") to hidden,
            ("identity" to "identity_unit") to hidden,
            ("identity" to "identity_manager") to hidden.copy(removedWithTarget = true),
            ("identity" to "identity_responsible") to hidden.copy(removedWithTarget = true),
        )
        assertEquals(expected.keys, declared.toSet())
        assertEquals(expected, declared.associateWith { (typeId, relationId) -> markings.relation(typeId, relationId) })
    }

    /**
     * @spec SPEC-253 Nr. 8 und 8 c) (c) Vier Typen nehmen ihre Erweiterung an, bei org_unit scheitert die Registrierung.
     */
    @Test
    fun `erweiterbar sind genau identity, role, access_offer und account, nicht org_unit`() {
        val providers = java.util.ServiceLoader.load(TypeModuleProvider::class.java, javaClass.classLoader).toList()
        fun extended(vararg extensions: Class<*>) = TypeRegistry.register(
            providers + object : TypeModuleProvider {
                override val types: List<Class<*>> = extensions.toList()
            },
        )
        val extensions = mapOf(
            "identity" to (DepartmentExtension::class.java to "x_department"),
            "role" to (RoleExtension::class.java to "x_note"),
            "access_offer" to (AccessOfferExtension::class.java to "x_note"),
            "account" to (AccountExtension::class.java to "x_note"),
        )
        val deviations = extensions.mapNotNull { (typeId, extension) ->
            val (type, attributeId) = extension
            val outcome = runCatching { names(extended(type), typeId) }
            if (attributeId in outcome.getOrDefault(emptyList())) null else "$typeId: ${outcome.exceptionOrNull()?.message}"
        }
        assertEquals(emptyList<String>(), deviations)
        val failure = assertThrows<BlfException> { extended(OrgUnitExtension::class.java) }
        assertEquals(ErrorCode.TYPE_REGISTRATION_INVALID, failure.code)
        assertEquals("org_unit: Erweiterung eines Typs ohne @Extensible", failure.message)
    }

    private fun names(registry: TypeRegistry, typeId: String) =
        registry.snapshot(typeId)!!.propertyDefinitions.map { it.attributeId }

    /**
     * @spec SPEC-253 Nr. 8 b) und 9 Die Erweiterung ergänzt den Identitätssnapshot. Der Rollensnapshot bleibt gleich.
     */
    @Test
    fun `eine Erweiterung der Anwendung ergibt mit identity einen Snapshot`() {
        val providers = java.util.ServiceLoader.load(TypeModuleProvider::class.java, javaClass.classLoader).toList()
        val extended = TypeRegistry.register(providers + ApplicationTypes())
        assertEquals(listOf("x_department"), extended.snapshot("identity")!!.propertyDefinitions.map { it.attributeId })
        assertEquals(registry.snapshot("role"), extended.snapshot("role"))
    }
}
