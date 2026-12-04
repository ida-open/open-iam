package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.RelationMarking
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Typ der Anwendung, der `identity` erweitert (SPEC-253 Nr. 8). */
@ExtendsType("identity")
data class DepartmentExtension(val x_department: String?)

class ApplicationTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(DepartmentExtension::class.java)
}

/**
 * Die drei Typartefakte der IAM-Module gegen die Typregistratur (SPEC-253 Nr. 7 und Nr. 10, Nr. 12 d)): Der Test
 * liegt hier, weil die Build-Datei eines Typartefakts allein `blf-api` kennt (SPEC-076 d)) und die Registratur zum
 * Kern gehört. Die Typregistratur prüft nicht, dass ein Typ seine Kennzeichnung trägt; das hält dieser Test.
 */
class TypartefakteTest {
    private val registry = TypeRegistry.load(javaClass.classLoader)

    private fun text(id: String, required: Boolean = true, size: SizeDefinition? = null, unique: Boolean = false) =
        PropertyDefinition(id, DataType.TEXT, required = required, size = size, unique = unique)

    private fun list(id: String, size: SizeDefinition? = null) =
        PropertyDefinition(id, DataType.LIST, DataType.TEXT, required = true, size = size)

    private fun properties(typeId: String) = registry.snapshot(typeId)!!.propertyDefinitions

    private fun relations(typeId: String) = registry.snapshot(typeId)!!.relationDefinitions

    @Test
    fun `die Typartefakte nennen genau die Typen identity, org_unit, role, access_offer und account`() {
        assertEquals(
            listOf("access_offer", "account", "identity", "org_unit", "role"),
            registry.snapshots.map { it.typeId },
        )
    }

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

    @Test
    fun `eine Erweiterung der Anwendung ergibt mit identity einen Snapshot`() {
        val providers = java.util.ServiceLoader.load(TypeModuleProvider::class.java, javaClass.classLoader).toList()
        val extended = TypeRegistry.register(providers + ApplicationTypes())
        assertEquals(listOf("x_department"), extended.snapshot("identity")!!.propertyDefinitions.map { it.attributeId })
        assertEquals(registry.snapshot("role"), extended.snapshot("role"))
    }
}
