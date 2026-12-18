package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RangeDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Grenzen der Typdeklaration genau auf dem erlaubten Wert, Namen ohne Unterschied der Schreibweise, Ursache vor Folge
 * und Java-Klassen.
 */
class TypeRegistryBoundariesTest {
    /** Eine Klasse genau auf einer Grenze: ihre `typeId` und was ihr Snapshot an Attributen und Relationen trägt. */
    private class Accepted(
        val type: Class<*>,
        val typeId: String,
        val properties: List<PropertyDefinition>,
        val relations: List<RelationDefinition> = emptyList(),
    )

    /**
     * @spec SPEC-253 Nr. 2 und Nr. 3
     * @spec SPEC-262
     */
    @Test
    fun `jede Grenze genau auf dem erlaubten Wert wird angenommen, je Klasse für sich`() {
        assertEquals(40, FORTY.length)
        val cases = listOf(
            Accepted(BoundaryTypeId::class.java, FORTY, listOf(PropertyDefinition("a", DataType.TEXT))),
            Accepted(
                BoundaryAttributeId::class.java, "boundary_attribute_id", listOf(PropertyDefinition(FORTY, DataType.TEXT)),
            ),
            Accepted(
                BoundaryRelation::class.java, "boundary_relation", emptyList(),
                listOf(RelationDefinition(FORTY, "boundary_relation", 1, 1)),
            ),
            Accepted(
                BoundarySize::class.java, "boundary_size",
                listOf(
                    PropertyDefinition("exactList", DataType.LIST, DataType.TEXT, size = SizeDefinition(2, 2)),
                    PropertyDefinition("exactText", DataType.TEXT, size = SizeDefinition(3, 3)),
                    PropertyDefinition("oneChar", DataType.TEXT, size = SizeDefinition(null, 1)),
                ),
            ),
            Accepted(
                BoundaryRange::class.java, "boundary_range",
                listOf(PropertyDefinition("exact", DataType.INTEGER, range = RangeDefinition("1", "1"))),
            ),
            Accepted(
                BoundaryDecimal::class.java, "boundary_decimal",
                listOf(
                    PropertyDefinition(
                        "exact", DataType.DECIMAL, range = RangeDefinition("0.5", "0.5"),
                        decimal = DecimalDefinition(2, 2),
                    ),
                ),
            ),
        )
        val deviations = cases.mapNotNull { case ->
            val rejection = rejectionOf(case.type)
            if (rejection != null) return@mapNotNull "${case.type.simpleName}: abgewiesen, ${rejection.message}"
            val snapshot = TypeRegistry.register(listOf(providerOf(case.type))).snapshot(case.typeId)
            val actual = snapshot?.let { it.propertyDefinitions to it.relationDefinitions }
            val expected = case.properties to case.relations
            if (actual == expected) null else "${case.type.simpleName}: erwartet $expected, war $actual"
        }
        assertEquals(emptyList<String>(), deviations)
    }

    /**
     * @spec SPEC-253 Nr. 2 und Nr. 12 b)
     * @spec SPEC-262
     */
    @Test
    fun `ein Zeichen über der Grenze oder eine Dezimalzahl ohne Ziffer vor oder nach dem Punkt wird abgewiesen`() {
        assertRejections(
            listOf(
                listOf(RelationLongId::class.java) to "rel_long_id.${FORTY}a",
                listOf(RangeTrailingPoint::class.java) to "range_point.a",
                listOf(RangeLeadingPoint::class.java) to "range_leading_point.a",
            ),
        )
    }

    /** @spec SPEC-253 Nr. 2 */
    @Test
    fun `zwei attributeId, die sich nur in der Schreibweise unterscheiden, weist die Registrierung ab`() {
        assertRejections(
            listOf(
                listOf(CaseClash::class.java) to "case_clash.foobar",
                listOf(CaseClashReversed::class.java) to "case_clash_reversed.foobar",
                listOf(CaseClashNamed::class.java) to "case_clash_named.maxassignmentdays",
                listOf(IdentityWithXLower::class.java, ExtensionXUpper::class.java) to "identity.x_phone",
            ),
        )
    }

    /**
     * Eine Erweiterung und eine Relation, deren Ziel ein Typ mit fehlerhafter Klasse ist, ergeben keinen eigenen
     * Fehler: Die Meldung beginnt mit dem Feldpfad der Klasse und `: `, obwohl der Feldpfad eines Folgefehlers
     * (`identity` bzw. `follow_a.to_b`) kleiner wäre. Dass der Grund keinen Wert der Deklaration nennt, prüft
     * `TypeRegistryInvalidTest` „die Meldung nennt einen Grund und keinen Wert der Deklaration“.
     *
     * @spec SPEC-253 Nr. 4 f) (3) und (4)
     */
    @Test
    fun `der Fehler einer Klasse steht allein, auch wenn eine Erweiterung oder eine Relation auf sie zeigt`() {
        assertRejections(
            listOf(
                listOf(IdentityBroken::class.java, DepartmentExtension::class.java) to "identity.GivenName",
                listOf(FollowSource::class.java, FollowTarget::class.java) to "follow_b.1st",
            ),
        )
    }

    /**
     * Zwei Konstruktoren mit gleich vielen Parametern enden mit `TYPE_REGISTRATION_INVALID` und dem Feldpfad
     * `two_constructors`.
     *
     * @spec SPEC-253 Nr. 4 f)
     */
    @Test
    fun `zwei Konstruktoren mit gleich vielen Parametern sind kein eindeutiger Konstruktor`() {
        assertRejections(listOf(listOf(TwoConstructors::class.java) to "two_constructors"))
    }

    /** @spec SPEC-253 Nr. 4 g) */
    @Test
    fun `eine Java-Klasse mit Feldern verschiedenen Typs trägt die Annotationen ihrer Parameter`() {
        val snapshot = TypeRegistry.register(listOf(providerOf(JavaClassTypes.Distinct::class.java)))
            .snapshot("java_class")!!
        assertEquals(
            listOf(
                PropertyDefinition("code", DataType.TEXT, required = true, unique = true),
                PropertyDefinition("count", DataType.INTEGER, required = true),
                PropertyDefinition("tags", DataType.LIST, DataType.TEXT),
                PropertyDefinition("total", DataType.INTEGER, range = RangeDefinition("1", "9")),
            ),
            snapshot.propertyDefinitions,
        )
    }

    /**
     * Eine Java-Klasse, die kein Record ist, mit zwei Feldern gleichen Typs und eine, deren Felder im Typ nicht zu den
     * Parametern passen, enden mit `TYPE_REGISTRATION_INVALID` und ihrem Feldpfad `java_ambiguous` bzw.
     * `java_mismatch`.
     *
     * @spec SPEC-253 Nr. 4 g)
     */
    @Test
    fun `eine Java-Klasse mit vertauschten Parametern gleichen Typs ist nicht eindeutig, bei anderen Typen nicht lesbar`() {
        assertRejections(
            listOf(
                listOf(JavaClassTypes.Ambiguous::class.java) to "java_ambiguous",
                listOf(JavaClassTypes.Mismatch::class.java) to "java_mismatch",
            ),
        )
    }

    /**
     * Ein Provider, dessen Typklassen sich nicht laden lassen, endet mit `TYPE_REGISTRATION_INVALID` und dem binären
     * Namen der Providerklasse (`Class.getName`) als Feldpfad.
     *
     * @spec SPEC-253 Nr. 4 f) (1) und (2)
     */
    @Test
    fun `ein Provider, dessen Klassen sich nicht laden lassen, scheitert als Ganzes`() {
        val broken = object : TypeModuleProvider {
            override val types: List<Class<*>> get() = throw NoClassDefFoundError("fehlt")
        }
        val failure = assertThrows<BlfException> { TypeRegistry.register(listOf(broken)) }
        assertEquals(ErrorCode.TYPE_REGISTRATION_INVALID, failure.code)
        assertTrue(failure.message!!.startsWith("${broken.javaClass.name}: "), failure.message)
    }
}
