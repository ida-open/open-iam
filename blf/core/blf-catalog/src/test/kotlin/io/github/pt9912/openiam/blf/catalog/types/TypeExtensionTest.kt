package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Erweiterung eines Framework-Typs und ihre Zusammenführung. */
class TypeExtensionTest {
    private val extended = TypeRegistry.register(listOf(FrameworkModule(), ApplicationModule()))

    private fun provider(vararg classes: Class<*>) = object : TypeModuleProvider {
        override val types: List<Class<*>> = classes.toList()
    }

    private fun failure(vararg classes: Class<*>): BlfException =
        assertThrows<BlfException> { TypeRegistry.register(listOf(provider(*classes))) }

    private fun outcome(vararg classes: Class<*>): BlfException? =
        try {
            TypeRegistry.register(listOf(provider(*classes)))
            null
        } catch (rejection: BlfException) {
            rejection
        }

    /** @spec SPEC-253 Nr. 9 */
    @Test
    fun `der erweiterte Typ ergibt einen Snapshot mit den Attributen des Frameworks und den Erweiterungen`() {
        assertEquals(listOf("identity", "role"), extended.snapshots.map { it.typeId })
        assertEquals(
            listOf(
                PropertyDefinition("name", DataType.TEXT, required = true),
                PropertyDefinition("x_code", DataType.TEXT, size = SizeDefinition(null, 5), indexed = true),
                PropertyDefinition("x_department", DataType.TEXT),
                PropertyDefinition("x_phone", DataType.TEXT, unique = true),
            ),
            extended.snapshot("identity")!!.propertyDefinitions,
        )
        assertEquals(
            listOf("title", "x_note"),
            extended.snapshot("role")!!.propertyDefinitions.map { it.attributeId },
        )
    }

    /** @spec SPEC-253 Nr. 9 */
    @Test
    fun `der Snapshot trägt keinen Hinweis auf die Herkunft, dieselbe Deklaration in einer Klasse hat dieselbe Version`() {
        val flat = TypeRegistry.register(listOf(FlatModule()))
        assertEquals(flat.snapshot("identity"), extended.snapshot("identity"))
    }

    /** @spec SPEC-253 Nr. 9 */
    @Test
    fun `die Erweiterungen gehen in die Version ein, die Reihenfolge der Module und Klassen nicht`() {
        val plain = TypeRegistry.register(listOf(FrameworkModule()))
        assertNotEquals(plain.snapshot("identity")!!.version, extended.snapshot("identity")!!.version)
        val reordered = TypeRegistry.register(listOf(ApplicationModule(), FrameworkModule()))
        assertEquals(extended.snapshots, reordered.snapshots)
        val onlyPhone = TypeRegistry.register(listOf(FrameworkModule(), provider(PhoneExtension::class.java)))
        assertNotEquals(onlyPhone.snapshot("identity")!!.version, extended.snapshot("identity")!!.version)
    }

    /** @spec SPEC-253 Nr. 8 c) */
    @Test
    fun `eine Erweiterung ohne Präfix, als Pflicht, doppelt, überschreibend oder ohne Ziel ist ungültig`() {
        val cases = listOf(
            listOf(BaseIdentity::class.java, ExtensionNoPrefix::class.java) to "identity.department",
            listOf(BaseIdentity::class.java, ExtensionRequired::class.java) to "identity.x_code",
            listOf(BaseIdentity::class.java, ExtensionDup1::class.java, ExtensionDup2::class.java) to "identity.x_dup",
            listOf(IdentityWithX::class.java, ExtensionOverride::class.java) to "identity.x_legacy",
            listOf(BaseIdentity::class.java, ExtensionOfUnknown::class.java) to "nobody",
            listOf(AppPlain::class.java, ExtensionOfPlain::class.java) to "app_plain",
            listOf(BaseIdentity::class.java, ExtensionWithRelation::class.java) to "identity",
            listOf(BaseIdentity::class.java, ExtensionManaged::class.java) to "identity",
            listOf(BaseIdentity::class.java, ExtensionExtensible::class.java) to "identity",
            listOf(BaseIdentity::class.java, ExtensionParticipant::class.java) to "identity",
            listOf(ExtensionOfUnknown::class.java) to "nobody",
        )
        val deviations = cases.mapNotNull { (classes, path) ->
            val failure = outcome(*classes.toTypedArray())
            val ok = failure?.code == ErrorCode.TYPE_REGISTRATION_INVALID && failure.message!!.startsWith("$path: ")
            if (ok) null
            else "${classes.map { it.simpleName }}: erwartet $path, war ${failure?.code ?: "keine Ablehnung"} ${failure?.message}"
        }
        assertEquals(emptyList<String>(), deviations)
    }

    /** @spec SPEC-253 Nr. 8 d) */
    @Test
    fun `ein Typ, den das Framework nicht mehr freigibt, lässt die Erweiterung scheitern`() {
        val failure = failure(AppPlain::class.java, DepartmentExtension::class.java)
        assertEquals("identity: Erweiterung eines unbekannten Typs", failure.message)
        val released = failure(AppPlain::class.java, ExtensionOfPlain::class.java)
        assertEquals("app_plain: Erweiterung eines Typs ohne @Extensible", released.message)
    }
}
