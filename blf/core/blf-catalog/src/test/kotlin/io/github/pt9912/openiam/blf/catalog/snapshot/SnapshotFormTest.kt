package io.github.pt9912.openiam.blf.catalog.snapshot

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.assertDeeplyImmutable
import io.github.pt9912.openiam.blf.catalog.assertImmutable
import io.github.pt9912.openiam.blf.catalog.types.EnumOrderA
import io.github.pt9912.openiam.blf.catalog.types.EnumOrderB
import io.github.pt9912.openiam.blf.catalog.types.Golden
import io.github.pt9912.openiam.blf.catalog.types.OrderedA
import io.github.pt9912.openiam.blf.catalog.types.OrderedB
import io.github.pt9912.openiam.blf.catalog.types.ScalarsModule
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import java.math.BigDecimal
import java.security.MessageDigest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Kanonische Form, Version und Reihenfolge-Unabhängigkeit der Ableitung. */
class SnapshotFormTest {
    private fun registry(vararg classes: Class<*>) = TypeRegistry.register(
        listOf(
            object : TypeModuleProvider {
                override val types: List<Class<*>> = classes.toList()
            },
        ),
    )

    /** @spec SPEC-255 Nr. 2 */
    @Test
    fun `die kanonische Form ist JSON ohne Leerraum mit sortierten Schlüsseln und ohne version`() {
        val golden = registry(Golden::class.java).snapshot("golden")!!
        assertEquals(GOLDEN_FORM, SnapshotForm.canonical(golden))
        assertFalse(SnapshotForm.canonical(golden).contains("version"))
    }

    /**
     * @spec SPEC-255 Nr. 2
     * @spec SPEC-259 · Versionskennung aus SHA-256 über die kanonischen Bytes ohne Versionsfeld
     */
    @Test
    fun `die Version ist sha256 und die 64 Hexziffern von SHA-256 über die kanonische Form`() {
        val golden = registry(Golden::class.java).snapshot("golden")!!
        val digest = MessageDigest.getInstance("SHA-256").digest(GOLDEN_FORM.toByteArray(Charsets.UTF_8))
        assertEquals("sha256:" + digest.joinToString("") { "%02x".format(it) }, golden.version)
        assertEquals("sha256:4582702c90f725627bdb3643a0851206937b0141704e40364b4ba297c5340f39", golden.version)
        assertEquals(golden.version, SnapshotForm.versionOf(golden.copy(version = "irgendwas")))
    }

    /** @spec SPEC-255 Nr. 1 */
    @Test
    fun `registrierte Elementtypen unterscheiden die Snapshots bei stabilen Bestandsvektoren`() {
        val text = checkNotNull(registry(TextListType::class.java).snapshot("listenbestand"))
        val integer = checkNotNull(registry(IntegerListType::class.java).snapshot("listenbestand"))
        val decimal = checkNotNull(registry(DecimalListType::class.java).snapshot("listenbestand"))
        assertEquals("sha256:7b66aab1cda5cd22b47fe63968804809d7f76e8d539d04f1e46948c4b9495cfc", text.version)
        assertEquals("sha256:82fa85956e2a166c27830e9fa82f4844955af501c933b0f1479967b1eb8047d2", integer.version)
        assertEquals(
            PropertyDefinition("values", DataType.LIST, DataType.DECIMAL, decimal = DecimalDefinition(4, 2)),
            decimal.propertyDefinitions.single(),
        )
        for (old in listOf(text, integer)) {
            assertEquals(Classification.INCOMPATIBLE, SnapshotComparator.compare(old, decimal).classification)
        }
    }

    @ObjectType("listenbestand")
    private data class TextListType(val values: List<String>?)

    @ObjectType("listenbestand")
    private data class IntegerListType(val values: List<Long>?)

    @ObjectType("listenbestand")
    private data class DecimalListType(@Decimal(4, 2) val values: List<BigDecimal>?)

    /** @spec SPEC-255 Nr. 2 */
    @Test
    fun `zwei Läufe ergeben dieselben Bytes und dieselbe Version`() {
        val first = TypeRegistry.register(listOf(ScalarsModule()))
        val second = TypeRegistry.register(listOf(ScalarsModule()))
        assertEquals(
            first.snapshots.map { SnapshotForm.canonical(it).toByteArray().toList() },
            second.snapshots.map { SnapshotForm.canonical(it).toByteArray().toList() },
        )
        assertEquals(first.snapshots.map { it.version }, second.snapshots.map { it.version })
    }

    /**
     * @spec SPEC-253 Nr. 4 d)
     * @spec SPEC-255 Nr. 2
     */
    @Test
    fun `die Reihenfolge der Konstruktorfelder, Annotationen und Relationen geht nicht in die Version ein`() {
        val a = registry(OrderedA::class.java).snapshot("ordered")!!
        val b = registry(OrderedB::class.java).snapshot("ordered")!!
        assertEquals(a.version, b.version)
        assertEquals(a, b)
        assertEquals(listOf("a", "b"), a.propertyDefinitions.map { it.attributeId })
        assertEquals(listOf("r_a", "r_b"), a.relationDefinitions.map { it.relationId })
    }

    /** @spec SPEC-255 Nr. 2 */
    @Test
    fun `eine andere Reihenfolge der Konstanten eines ENUM ergibt eine andere Version`() {
        val a = registry(EnumOrderA::class.java).snapshot("enum_order")!!
        val b = registry(EnumOrderB::class.java).snapshot("enum_order")!!
        assertEquals(listOf("LOW", "HIGH", "MID"), a.propertyDefinitions.single().enumValues)
        assertEquals(listOf("MID", "LOW", "HIGH"), b.propertyDefinitions.single().enumValues)
        assertNotEquals(a.version, b.version)
    }

    /** @spec SPEC-255 Nr. 2 */
    @Test
    fun `die Form sortiert Attribute und Relationen, auch wenn der Snapshot es nicht ist`() {
        val sorted = SchemaSnapshot(
            "t", "", listOf(PropertyDefinition("a", DataType.TEXT), PropertyDefinition("b", DataType.TEXT)),
            listOf(RelationDefinition("r1", "t", 0, null), RelationDefinition("r2", "t", 0, null)),
        )
        val unsorted = sorted.copy(
            propertyDefinitions = sorted.propertyDefinitions.reversed(),
            relationDefinitions = sorted.relationDefinitions.reversed(),
        )
        assertEquals(SnapshotForm.canonical(sorted), SnapshotForm.canonical(unsorted))
        assertEquals(SnapshotForm.versionOf(sorted), SnapshotForm.versionOf(unsorted))
    }

    /** @spec SPEC-255 Nr. 2 */
    @Test
    fun `derive sortiert und die Listen sind unveränderlich`() {
        val derived = SnapshotForm.derive(
            "t",
            listOf(PropertyDefinition("b", DataType.TEXT), PropertyDefinition("a", DataType.TEXT)),
            listOf(RelationDefinition("r2", "t", 0, null), RelationDefinition("r1", "t", 0, null)),
        )
        assertEquals(listOf("a", "b"), derived.propertyDefinitions.map { it.attributeId })
        assertEquals(listOf("r1", "r2"), derived.relationDefinitions.map { it.relationId })
        assertTrue(derived.version.startsWith("sha256:"))
        assertImmutable(derived.propertyDefinitions)
        assertImmutable(derived.relationDefinitions)
    }

    @Test
    fun `derive kopiert die enumValues, eine spätere Änderung der Liste des Aufrufers erreicht den Snapshot nicht`() {
        val values = mutableListOf("A", "B")
        val derived = SnapshotForm.derive(
            "t", listOf(PropertyDefinition("e", DataType.ENUM, enumValues = values)), emptyList(),
        )
        values.add("C")
        assertEquals(listOf("A", "B"), derived.propertyDefinitions.single().enumValues)
        assertDeeplyImmutable(derived)
    }

    /** @spec SPEC-255 Nr. 1 */
    @Test
    fun `decimal steht mit precision und scale in der Form, ein Maximum der Relation nur, wenn es gesetzt ist`() {
        val snapshot = SchemaSnapshot(
            "t", "",
            listOf(PropertyDefinition("p", DataType.DECIMAL, decimal = DecimalDefinition(5, 2))),
            listOf(RelationDefinition("r", "t", 0, null), RelationDefinition("s", "t", 1, 7)),
        )
        assertEquals(
            """{"propertyDefinitions":[{"attributeId":"p","calculated":false,"dataType":"DECIMAL",""" +
                """"decimal":{"precision":5,"scale":2},"indexed":false,"pseudonymization":"NONE",""" +
                """"required":false,"unique":false}],""" +
                """"relationDefinitions":[{"min":0,"relationId":"r","targetTypeId":"t"},""" +
                """{"max":7,"min":1,"relationId":"s","targetTypeId":"t"}],"typeId":"t"}""",
            SnapshotForm.canonical(snapshot),
        )
    }

    /** @spec SPEC-255 Nr. 2 */
    @Test
    fun `eine andere precision oder scale ergibt eine andere Version`() {
        fun version(precision: Int, scale: Int) = SnapshotForm.derive(
            "t", listOf(PropertyDefinition("p", DataType.DECIMAL, decimal = DecimalDefinition(precision, scale))),
            emptyList(),
        ).version
        assertEquals(3, setOf(version(5, 2), version(6, 2), version(5, 3)).size)
    }

    private companion object {
        val GOLDEN_FORM =
            """{"propertyDefinitions":[""" +
                """{"attributeId":"code","calculated":false,"dataType":"TEXT","indexed":false,""" +
                """"pseudonymization":"NONE","required":true,"size":{"max":9,"min":1},"unique":true},""" +
                """{"attributeId":"level","calculated":false,"dataType":"ENUM","enumValues":["LOW","HIGH","MID"],""" +
                """"indexed":false,"pseudonymization":"NONE","required":false,"unique":false},""" +
                """{"attributeId":"n","calculated":false,"dataType":"INTEGER","indexed":false,""" +
                """"pseudonymization":"NONE","range":{"max":"2","min":"1"},"required":false,"unique":false},""" +
                """{"attributeId":"tags","calculated":false,"dataType":"LIST","elementType":"TEXT","indexed":false,""" +
                """"pseudonymization":"NONE","required":false,"unique":false}],""" +
                """"relationDefinitions":[{"max":2,"min":1,"relationId":"golden_peer","targetTypeId":"golden"}],""" +
                """"typeId":"golden"}"""
    }
}
