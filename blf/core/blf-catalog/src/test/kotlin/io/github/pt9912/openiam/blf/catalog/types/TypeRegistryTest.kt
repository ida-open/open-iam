package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RangeDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.assertDeeplyImmutable
import io.github.pt9912.openiam.blf.catalog.assertImmutable
import java.net.URLClassLoader
import java.nio.file.Files
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Typregistratur über einem Testtypmodul: Laden, Datentypen und Ergänzungen. */
class TypeRegistryTest {
    private val registry = TypeRegistry.register(listOf(ScalarsModule()))

    private fun property(id: String) = registry.snapshot("scalars")!!.propertyDefinitions.single { it.attributeId == id }

    /** @spec SPEC-255 Nr. 2 */
    @Test
    fun `die Snapshots stehen aufsteigend nach typeId, jeder mit Version der Form sha256`() {
        assertEquals(
            listOf("cardinalities", "destination", "java_record", "optionals", "scalars", "supplements"),
            registry.snapshots.map { it.typeId },
        )
        assertTrue(registry.snapshots.all { Regex("sha256:[0-9a-f]{64}").matches(it.version) })
        assertEquals(registry.snapshots.size, registry.snapshots.map { it.version }.toSet().size)
        assertNull(registry.snapshot("unknown"))
    }

    /**
     * @spec SPEC-254
     * @spec SPEC-253 Nr. 2
     */
    @Test
    fun `jeder Datentyp nach SPEC-254 ergibt seinen Datentyp, ein Pflichtattribut ist nicht nullbar`() {
        val expected = mapOf(
            "text" to DataType.TEXT, "long" to DataType.INTEGER, "int" to DataType.INTEGER,
            "short" to DataType.INTEGER, "money" to DataType.DECIMAL, "flag" to DataType.BOOLEAN,
            "day" to DataType.DATE, "moment" to DataType.DATETIME, "uid" to DataType.UUID, "level" to DataType.ENUM,
            "names" to DataType.LIST, "numbers" to DataType.LIST,
        )
        for (typeId in listOf("scalars", "optionals")) {
            val properties = registry.snapshot(typeId)!!.propertyDefinitions
            assertEquals(expected.keys.sorted(), properties.map { it.attributeId }, typeId)
            assertEquals(expected, properties.associate { it.attributeId to it.dataType }, typeId)
            assertEquals(typeId == "scalars", properties.all { it.required }, typeId)
            assertEquals(typeId == "optionals", properties.none { it.required }, typeId)
        }
    }

    /** @spec SPEC-255 Nr. 1 und Nr. 2 */
    @Test
    fun `eine Liste führt ihren Elementtyp, ein ENUM seine Werte in der Reihenfolge der Deklaration`() {
        assertEquals(DataType.TEXT, property("names").elementType)
        assertEquals(DataType.INTEGER, property("numbers").elementType)
        assertEquals(listOf("LOW", "HIGH", "MID"), property("level").enumValues)
        assertEquals(DecimalDefinition(10, 2), property("money").decimal)
        val others = registry.snapshot("scalars")!!.propertyDefinitions.filter { it.dataType != DataType.LIST }
        assertTrue(others.all { it.elementType == null })
        assertTrue(registry.snapshot("scalars")!!.propertyDefinitions.filter { it.dataType != DataType.ENUM }
            .all { it.enumValues == null })
    }

    /**
     * @spec SPEC-253 Nr. 3
     * @spec SPEC-255 Nr. 1
     */
    @Test
    fun `jede Ergänzung steht im Snapshot, die Voreinstellungen von Size nicht`() {
        val actual = registry.snapshot("supplements")!!.propertyDefinitions
        fun text(id: String, vararg change: (PropertyDefinition) -> PropertyDefinition) =
            change.fold(PropertyDefinition(id, DataType.TEXT)) { property, step -> step(property) }
        assertEquals(
            listOf(
                text("both", { it.copy(unique = true, indexed = true) }),
                text("capped", { it.copy(size = SizeDefinition(null, 9)) }),
                text("display", { it.copy(calculated = true) }),
                text("email", { it.copy(unique = true, pseudonymization = Pseudonymization.DETERMINISTIC) }),
                text("loose"),
                text("name", { it.copy(required = true, unique = true, size = SizeDefinition(1, 255)) }),
                text("phone", { it.copy(pseudonymization = Pseudonymization.TOKENIZED) }),
                PropertyDefinition(
                    "price", DataType.DECIMAL, range = RangeDefinition("0.5", "99.5"), decimal = DecimalDefinition(5, 2),
                ),
                PropertyDefinition("rank", DataType.INTEGER, indexed = true, range = RangeDefinition("-5", "5")),
                text("renamed"),
                PropertyDefinition("tags", DataType.LIST, DataType.TEXT, size = SizeDefinition(2, 4)),
                text("unbounded"),
            ),
            actual,
        )
    }

    /**
     * @spec SPEC-253 Nr. 2
     * @spec SPEC-255 Nr. 1
     */
    @Test
    fun `eine Relation führt Ziel und Kardinalität, ohne Obergrenze steht kein max`() {
        assertEquals(
            listOf(
                RelationDefinition("to_bounded", "destination", 1, 3),
                RelationDefinition("to_default", "destination", 0, null),
                RelationDefinition("to_explicit_max", "destination", 2, null),
                RelationDefinition("to_self", "cardinalities", 0, 1),
            ),
            registry.snapshot("cardinalities")!!.relationDefinitions,
        )
        assertEquals(emptyList<RelationDefinition>(), registry.snapshot("scalars")!!.relationDefinitions)
    }

    /** @spec SPEC-253 Nr. 2 */
    @Test
    fun `eine attributeId in der Schreibweise der Typartefakte (SPEC-253 Nr 10) wird angenommen`() {
        assertEquals(
            listOf("displayName", "label"),
            registry.snapshot("destination")!!.propertyDefinitions.map { it.attributeId },
        )
    }

    /** @spec SPEC-253 Nr. 2 */
    @Test
    fun `ein Typ in Java - Record mit Required, primitivem und nullbarem Feld`() {
        assertEquals(
            listOf(
                PropertyDefinition("code", DataType.TEXT, required = true),
                PropertyDefinition("count", DataType.INTEGER, required = true),
                PropertyDefinition("maybe", DataType.INTEGER),
                PropertyDefinition("ranged", DataType.INTEGER, required = true, range = RangeDefinition("1", "9")),
            ),
            registry.snapshot("java_record")!!.propertyDefinitions,
        )
    }

    /** @spec SPEC-002 */
    @Test
    fun `Snapshots und Listen sind unveränderlich`() {
        assertImmutable(registry.snapshots)
        registry.snapshots.forEach(::assertDeeplyImmutable)
        assertTrue(registry.snapshot("scalars")!!.propertyDefinitions.any { it.enumValues != null })
        assertTrue(registry.snapshot("scalars")!!.attributes.isNotEmpty())
        assertTrue(registry.snapshot("cardinalities")!!.relationDefinitions.isNotEmpty())
    }

    /** @spec SPEC-253 Nr. 4 */
    @Test
    fun `die Typregistratur lädt die Typmodule über ServiceLoader aus dem Klassenpfad`() {
        val directory = Files.createTempDirectory("typmodule")
        val services = Files.createDirectories(directory.resolve("META-INF/services"))
        Files.writeString(services.resolve(TypeModuleProvider::class.java.name), ScalarsModule::class.java.name + "\n")
        val loader = URLClassLoader(arrayOf(directory.toUri().toURL()), javaClass.classLoader)
        assertEquals(registry.snapshots, TypeRegistry.load(loader).snapshots)
    }

    /**
     * Ein Provider, den der `ServiceLoader` nicht laden kann, endet mit `TYPE_REGISTRATION_INVALID` und dem Feldpfad
     * `TypeModuleProvider`.
     *
     * @spec SPEC-253 Nr. 4 f) (1) und (2)
     */
    @Test
    fun `ein Provider, der sich nicht laden lässt, scheitert wie ein Fehler der Deklaration`() {
        val directory = Files.createTempDirectory("typmodule")
        val services = Files.createDirectories(directory.resolve("META-INF/services"))
        Files.writeString(services.resolve(TypeModuleProvider::class.java.name), "no.such.Provider\n")
        val failure = assertThrows<BlfException> {
            TypeRegistry.load(URLClassLoader(arrayOf(directory.toUri().toURL()), javaClass.classLoader))
        }
        assertEquals(ErrorCode.TYPE_REGISTRATION_INVALID, failure.code)
        assertTrue(failure.message!!.startsWith("TypeModuleProvider: "), failure.message)
    }

    /**
     * Ein Provider, dessen Liste der Typklassen sich nicht lesen lässt, endet neben einem gültigen Typmodul mit
     * `TYPE_REGISTRATION_INVALID` und dem binären Namen der Providerklasse (`Class.getName`) als Feldpfad.
     *
     * @spec SPEC-253 Nr. 4 f) (1) und (2)
     */
    @Test
    fun `ein Provider, dessen Liste sich nicht lesen lässt, scheitert als Ganzes`() {
        val broken = object : TypeModuleProvider {
            override val types: List<Class<*>> get() = error("kaputt")
        }
        val failure = assertThrows<BlfException> { TypeRegistry.register(listOf(ScalarsModule(), broken)) }
        assertEquals(ErrorCode.TYPE_REGISTRATION_INVALID, failure.code)
        assertTrue(failure.message!!.startsWith("${broken.javaClass.name}: "), failure.message)
    }
}
