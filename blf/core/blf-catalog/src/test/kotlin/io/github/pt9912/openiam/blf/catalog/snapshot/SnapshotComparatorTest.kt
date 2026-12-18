package io.github.pt9912.openiam.blf.catalog.snapshot

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RangeDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.ReleaseOne
import io.github.pt9912.openiam.blf.catalog.types.ReleaseThree
import io.github.pt9912.openiam.blf.catalog.types.ReleaseTwo
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.ATTRIBUTE_ADDED
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.ATTRIBUTE_CHANGED
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.ATTRIBUTE_REMOVED
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.RELATION_ADDED
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.RELATION_CHANGED
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.RELATION_REMOVED
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.TYPE_ADDED
import io.github.pt9912.openiam.blf.catalog.snapshot.ChangeKind.TYPE_REMOVED
import io.github.pt9912.openiam.blf.catalog.snapshot.Classification.COMPATIBLE
import io.github.pt9912.openiam.blf.catalog.snapshot.Classification.INCOMPATIBLE
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Vergleich zweier Snapshots: je Regel von a) und b) ein Fall, Grenzen eingeschlossen.
 *
 * @spec SPEC-255 Nr. 3
 */
class SnapshotComparatorTest {
    private fun snapshot(
        properties: List<PropertyDefinition> = emptyList(),
        relations: List<RelationDefinition> = emptyList(),
        version: String = "",
        typeId: String = "t",
    ) = SchemaSnapshot(typeId, version, properties, relations)

    private fun text(id: String = "a", change: (PropertyDefinition) -> PropertyDefinition = { it }) =
        change(PropertyDefinition(id, DataType.TEXT))

    private fun compareProperty(old: PropertyDefinition, new: PropertyDefinition) =
        SnapshotComparator.compare(snapshot(listOf(old)), snapshot(listOf(new)))

    /** Ein Fall: Merkmal, Einordnung und Zustand davor und danach; der Test sammelt jede Abweichung. */
    private class Case(
        val name: String,
        val old: PropertyDefinition,
        val new: PropertyDefinition,
        val property: String,
        val classification: Classification,
    )

    private fun check(cases: List<Case>) {
        val deviations = cases.mapNotNull { case ->
            val result = compareProperty(case.old, case.new)
            val expected = SnapshotChange("t", "a", null, ATTRIBUTE_CHANGED, case.property, case.classification)
            if (result.changes == listOf(expected) && result.classification == case.classification) null
            else "${case.name}: erwartet $expected, war $result"
        }
        assertEquals(emptyList<String>(), deviations)
    }

    private fun integer(range: RangeDefinition?) = PropertyDefinition("a", DataType.INTEGER, range = range)

    private fun range(min: String, max: String) = RangeDefinition(min, max)

    private fun sized(min: Int?, max: Int?) =
        PropertyDefinition("a", DataType.TEXT, size = if (min == null && max == null) null else SizeDefinition(min, max))

    private fun decimal(precision: Int, scale: Int) =
        PropertyDefinition("a", DataType.DECIMAL, decimal = DecimalDefinition(precision, scale))

    private fun enum(vararg values: String) = PropertyDefinition("a", DataType.ENUM, enumValues = values.toList())

    @Test
    fun `ein neuer und ein entfernter Typ, beide fehlend oder verschiedene typeId ist ein Programmfehler`() {
        val type = snapshot(listOf(text()))
        assertEquals(
            SnapshotComparison(COMPATIBLE, listOf(SnapshotChange("t", null, null, TYPE_ADDED, null, COMPATIBLE))),
            SnapshotComparator.compare(null, type),
        )
        assertEquals(
            SnapshotComparison(INCOMPATIBLE, listOf(SnapshotChange("t", null, null, TYPE_REMOVED, null, INCOMPATIBLE))),
            SnapshotComparator.compare(type, null),
        )
        assertThrows<IllegalArgumentException> { SnapshotComparator.compare(null, null) }
        assertThrows<IllegalArgumentException> { SnapshotComparator.compare(type, snapshot(typeId = "other")) }
    }

    /**
     * Zwei Snapshots mit gleicher, nicht leerer `version` sind trotz verschiedenem Inhalt kompatibel mit leerer Liste;
     * zwei mit leerer `version` vergleicht die Funktion nach ihrem Inhalt.
     */
    @Test
    fun `gleiche version ist kompatibel mit leerer Liste, ohne version zählt der Inhalt`() {
        val same = SnapshotComparator.compare(
            snapshot(listOf(text()), version = "sha256:x"), snapshot(listOf(text("b")), version = "sha256:x"),
        )
        assertEquals(SnapshotComparison(COMPATIBLE, emptyList()), same)
        val unversioned = SnapshotComparator.compare(snapshot(listOf(text())), snapshot(listOf(text("b"))))
        assertEquals(INCOMPATIBLE, unversioned.classification)
        assertEquals(
            SnapshotComparison(COMPATIBLE, emptyList()),
            SnapshotComparator.compare(snapshot(listOf(text())), snapshot(listOf(text()))),
        )
    }

    @Test
    fun `ein neues Attribut ist kompatibel, wenn es nullbar ist, ein neues Pflichtattribut nicht`() {
        val nullable = SnapshotComparator.compare(snapshot(), snapshot(listOf(text("n"))))
        assertEquals(
            SnapshotComparison(COMPATIBLE, listOf(SnapshotChange("t", "n", null, ATTRIBUTE_ADDED, null, COMPATIBLE))),
            nullable,
        )
        val required = SnapshotComparator.compare(snapshot(), snapshot(listOf(text("n") { it.copy(required = true) })))
        assertEquals(
            SnapshotComparison(INCOMPATIBLE, listOf(SnapshotChange("t", "n", null, ATTRIBUTE_ADDED, null, INCOMPATIBLE))),
            required,
        )
    }

    @Test
    fun `ein entferntes Attribut ist inkompatibel, ein Umbenennen ein entferntes und ein neues`() {
        val removed = SnapshotComparator.compare(snapshot(listOf(text("a"))), snapshot())
        assertEquals(
            listOf(SnapshotChange("t", "a", null, ATTRIBUTE_REMOVED, null, INCOMPATIBLE)),
            removed.changes,
        )
        val renamed = SnapshotComparator.compare(snapshot(listOf(text("a"))), snapshot(listOf(text("b"))))
        assertEquals(
            listOf(
                SnapshotChange("t", "a", null, ATTRIBUTE_REMOVED, null, INCOMPATIBLE),
                SnapshotChange("t", "b", null, ATTRIBUTE_ADDED, null, COMPATIBLE),
            ),
            renamed.changes,
        )
        assertEquals(INCOMPATIBLE, renamed.classification)
    }

    @Test
    fun `Datentyp, Elementtyp, calculated und pseudonymization ändern inkompatibel, nullbar ist kompatibel`() {
        val list = PropertyDefinition("a", DataType.LIST, DataType.TEXT)
        check(
            listOf(
                Case("Datentyp", text(), PropertyDefinition("a", DataType.INTEGER), "dataType", INCOMPATIBLE),
                Case("Elementtyp", list, list.copy(elementType = DataType.INTEGER), "elementType", INCOMPATIBLE),
                Case("calculated an", text(), text { it.copy(calculated = true) }, "calculated", INCOMPATIBLE),
                Case("calculated aus", text { it.copy(calculated = true) }, text(), "calculated", INCOMPATIBLE),
                Case(
                    "pseudonymization an", text(), text { it.copy(pseudonymization = Pseudonymization.TOKENIZED) },
                    "pseudonymization", INCOMPATIBLE,
                ),
                Case(
                    "pseudonymization aus", text { it.copy(pseudonymization = Pseudonymization.DETERMINISTIC) },
                    text(), "pseudonymization", INCOMPATIBLE,
                ),
                Case(
                    "pseudonymization gewechselt",
                    text { it.copy(pseudonymization = Pseudonymization.DETERMINISTIC) },
                    text { it.copy(pseudonymization = Pseudonymization.TOKENIZED) }, "pseudonymization", INCOMPATIBLE,
                ),
                Case("nullbar zu Pflicht", text(), text { it.copy(required = true) }, "required", INCOMPATIBLE),
                Case("Pflicht zu nullbar", text { it.copy(required = true) }, text(), "required", COMPATIBLE),
            ),
        )
    }

    @Test
    fun `Eindeutigkeit - ein neues unique ist inkompatibel, sein Entfernen und indexed sind kompatibel`() {
        check(
            listOf(
                Case("unique an", text(), text { it.copy(unique = true) }, "unique", INCOMPATIBLE),
                Case("unique aus", text { it.copy(unique = true) }, text(), "unique", COMPATIBLE),
                Case("indexed an", text(), text { it.copy(indexed = true) }, "indexed", COMPATIBLE),
                Case("indexed aus", text { it.copy(indexed = true) }, text(), "indexed", COMPATIBLE),
            ),
        )
    }

    @Test
    fun `Wertebereich - ein weiterer ist kompatibel, ein engerer, verschobener oder neuer nicht`() {
        check(
            listOf(
                Case("weiter beidseitig", integer(range("1", "5")), integer(range("0", "6")), "range", COMPATIBLE),
                Case("gleiches min, weiteres max", integer(range("1", "5")), integer(range("1", "6")), "range", COMPATIBLE),
                Case("weiteres min, gleiches max", integer(range("1", "5")), integer(range("0", "5")), "range", COMPATIBLE),
                Case("entfallen", integer(range("1", "5")), integer(null), "range", COMPATIBLE),
                Case("gleiches min, engeres max", integer(range("1", "5")), integer(range("1", "4")), "range", INCOMPATIBLE),
                Case("engeres min, gleiches max", integer(range("1", "5")), integer(range("2", "5")), "range", INCOMPATIBLE),
                Case("verschoben", integer(range("1", "5")), integer(range("2", "6")), "range", INCOMPATIBLE),
                Case("neu", integer(null), integer(range("1", "5")), "range", INCOMPATIBLE),
                Case("Dezimalgrenzen", integer(range("0.5", "1.5")), integer(range("0.25", "1.5")), "range", COMPATIBLE),
                Case("Dezimalgrenzen enger", integer(range("0.5", "1.5")), integer(range("0.5", "1.25")), "range", INCOMPATIBLE),
            ),
        )
    }

    @Test
    fun `Größe - längere Höchstlänge und kleinere Mindestlänge sind kompatibel, ihr Gegenteil und ein neues max nicht`() {
        check(
            listOf(
                Case("max größer", sized(null, 5), sized(null, 6), "size", COMPATIBLE),
                Case("max entfallen", sized(null, 5), sized(null, null), "size", COMPATIBLE),
                Case("min kleiner", sized(2, null), sized(1, null), "size", COMPATIBLE),
                Case("min entfallen", sized(2, null), sized(null, null), "size", COMPATIBLE),
                Case("min kleiner, max gleich", sized(2, 5), sized(1, 5), "size", COMPATIBLE),
                Case("min gleich, max größer", sized(2, 5), sized(2, 6), "size", COMPATIBLE),
                Case("max kleiner", sized(null, 5), sized(null, 4), "size", INCOMPATIBLE),
                Case("neues max", sized(null, null), sized(null, 5), "size", INCOMPATIBLE),
                Case("min größer", sized(2, null), sized(3, null), "size", INCOMPATIBLE),
                Case("neues min", sized(null, null), sized(1, null), "size", INCOMPATIBLE),
                Case("min kleiner, max kleiner", sized(2, 5), sized(1, 4), "size", INCOMPATIBLE),
                Case("min größer, max größer", sized(2, 5), sized(3, 6), "size", INCOMPATIBLE),
            ),
        )
    }

    @Test
    fun `Decimal - scale nicht kleiner und nicht weniger Stellen vor dem Komma sind kompatibel, sonst nicht`() {
        check(
            listOf(
                Case("scale größer, Vorkommastellen gleich", decimal(5, 2), decimal(6, 3), "decimal", COMPATIBLE),
                Case("scale gleich, Vorkommastellen mehr", decimal(5, 2), decimal(6, 2), "decimal", COMPATIBLE),
                Case("scale kleiner", decimal(5, 2), decimal(5, 1), "decimal", INCOMPATIBLE),
                Case("Vorkommastellen weniger", decimal(5, 2), decimal(6, 4), "decimal", INCOMPATIBLE),
                Case("Vorkommastellen weniger, scale gleich", decimal(5, 2), decimal(4, 2), "decimal", INCOMPATIBLE),
            ),
        )
    }

    @Test
    fun `ENUM - zusätzliche Werte und eine andere Reihenfolge sind kompatibel, ein entfernter oder umbenannter nicht`() {
        check(
            listOf(
                Case("Wert hinzu", enum("A", "B"), enum("A", "B", "C"), "enumValues", COMPATIBLE),
                Case("Wert hinzu am Anfang", enum("A", "B"), enum("C", "A", "B"), "enumValues", COMPATIBLE),
                Case("andere Reihenfolge", enum("A", "B"), enum("B", "A"), "enumValues", COMPATIBLE),
                Case("Wert entfernt", enum("A", "B"), enum("A"), "enumValues", INCOMPATIBLE),
                Case("Wert umbenannt", enum("A", "B"), enum("A", "C"), "enumValues", INCOMPATIBLE),
                Case("entfernt und umgeordnet", enum("A", "B", "C"), enum("C", "A"), "enumValues", INCOMPATIBLE),
            ),
        )
    }

    @Test
    fun `mehrere geänderte Merkmale eines Attributs stehen je für sich, in der Reihenfolge der Felder`() {
        val result = compareProperty(
            text { it.copy(required = true, unique = true, indexed = false) },
            text { it.copy(required = false, unique = false, indexed = true, calculated = true) },
        )
        assertEquals(
            listOf("required" to COMPATIBLE, "unique" to COMPATIBLE, "indexed" to COMPATIBLE, "calculated" to INCOMPATIBLE),
            result.changes.map { it.property to it.classification },
        )
        assertEquals(INCOMPATIBLE, result.classification)
    }

    private fun relation(id: String = "r", target: String = "x", min: Int = 0, max: Int? = null) =
        RelationDefinition(id, target, min, max)

    private fun compareRelations(old: List<RelationDefinition>, new: List<RelationDefinition>) =
        SnapshotComparator.compare(snapshot(relations = old), snapshot(relations = new))

    @Test
    fun `eine neue Relation mit min 0 ist kompatibel, mit min über 0 nicht, eine entfernte inkompatibel`() {
        assertEquals(
            SnapshotComparison(COMPATIBLE, listOf(SnapshotChange("t", null, "r", RELATION_ADDED, null, COMPATIBLE))),
            compareRelations(emptyList(), listOf(relation())),
        )
        assertEquals(
            SnapshotComparison(INCOMPATIBLE, listOf(SnapshotChange("t", null, "r", RELATION_ADDED, null, INCOMPATIBLE))),
            compareRelations(emptyList(), listOf(relation(min = 1))),
        )
        assertEquals(
            SnapshotComparison(INCOMPATIBLE, listOf(SnapshotChange("t", null, "r", RELATION_REMOVED, null, INCOMPATIBLE))),
            compareRelations(listOf(relation()), emptyList()),
        )
    }

    @Test
    fun `Relation - weitere Kardinalität ist kompatibel, engere und anderer Zieltyp nicht, ohne max ist größer als jede Zahl`() {
        data class RelationCase(val name: String, val old: RelationDefinition, val new: RelationDefinition)

        fun changes(case: RelationCase) =
            compareRelations(listOf(case.old), listOf(case.new)).changes.map { it.property to it.classification }
        val cases = listOf(
            RelationCase("min kleiner", relation(min = 2, max = 3), relation(min = 1, max = 3)) to
                listOf("min" to COMPATIBLE),
            RelationCase("max größer", relation(max = 3), relation(max = 4)) to listOf("max" to COMPATIBLE),
            RelationCase("max entfallen", relation(max = 3), relation(max = null)) to listOf("max" to COMPATIBLE),
            RelationCase("min größer", relation(min = 1, max = 3), relation(min = 2, max = 3)) to
                listOf("min" to INCOMPATIBLE),
            RelationCase("max kleiner", relation(max = 3), relation(max = 2)) to listOf("max" to INCOMPATIBLE),
            RelationCase("max neu", relation(max = null), relation(max = 3)) to listOf("max" to INCOMPATIBLE),
            RelationCase("Zieltyp", relation(target = "x"), relation(target = "y")) to
                listOf("targetTypeId" to INCOMPATIBLE),
            RelationCase("min und max enger", relation(min = 0, max = 3), relation(min = 1, max = 2)) to
                listOf("min" to INCOMPATIBLE, "max" to INCOMPATIBLE),
            RelationCase("gleich", relation(min = 1, max = 3), relation(min = 1, max = 3)) to emptyList(),
        )
        val deviations = cases.mapNotNull { (case, expected) ->
            changes(case).takeIf { it != expected }?.let { "${case.name}: erwartet $expected, war $it" }
        }
        assertEquals(emptyList<String>(), deviations)
    }

    @Test
    fun `die Änderungen stehen aufsteigend nach attributeId, dann nach relationId, und tragen die typeId`() {
        val old = snapshot(
            listOf(text("c"), text("a")), listOf(relation("s"), relation("p")), typeId = "kind",
        )
        val new = snapshot(
            listOf(text("b"), text("a") { it.copy(required = true) }), listOf(relation("q"), relation("p", min = 1)),
            typeId = "kind",
        )
        val result = SnapshotComparator.compare(old, new)
        assertEquals(
            listOf(
                Triple("a", null, ATTRIBUTE_CHANGED),
                Triple("b", null, ATTRIBUTE_ADDED),
                Triple("c", null, ATTRIBUTE_REMOVED),
                Triple(null, "p", RELATION_CHANGED),
                Triple(null, "q", RELATION_ADDED),
                Triple(null, "s", RELATION_REMOVED),
            ),
            result.changes.map { Triple(it.attributeId, it.relationId, it.kind) },
        )
        assertEquals(setOf("kind"), result.changes.map { it.typeId }.toSet())
    }

    @Test
    fun `die Merkmale einer Änderung decken jedes Feld der Definitionen, ein neues Feld bräuchte einen Fall`() {
        val base = text()
        val attribute = mapOf(
            "dataType" to base.copy(dataType = DataType.UUID),
            "elementType" to base.copy(elementType = DataType.TEXT),
            "required" to base.copy(required = true),
            "range" to base.copy(range = range("1", "2")),
            "size" to base.copy(size = SizeDefinition(1, 2)),
            "decimal" to base.copy(decimal = DecimalDefinition(2, 1)),
            "enumValues" to base.copy(enumValues = listOf("A")),
            "unique" to base.copy(unique = true),
            "indexed" to base.copy(indexed = true),
            "calculated" to base.copy(calculated = true),
            "pseudonymization" to base.copy(pseudonymization = Pseudonymization.TOKENIZED),
        )
        assertEquals(fieldsOf(PropertyDefinition::class.java) - "attributeId", attribute.keys)
        attribute.forEach { (name, changed) ->
            assertEquals(listOf(name), compareProperty(base, changed).changes.map { it.property }, name)
        }
        val origin = relation(max = 3)
        val relations = mapOf(
            "targetTypeId" to origin.copy(targetTypeId = "y"),
            "min" to origin.copy(min = 1),
            "max" to origin.copy(max = 4),
        )
        assertEquals(fieldsOf(RelationDefinition::class.java) - "relationId", relations.keys)
        relations.forEach { (name, changed) ->
            assertEquals(listOf(name), compareRelations(listOf(origin), listOf(changed)).changes.map { it.property })
        }
    }

    private fun fieldsOf(type: Class<*>): Set<String> =
        type.declaredFields.filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }.map { it.name }.toSet()

    @Test
    fun `eine Änderung von precision, scale oder max zwischen abgeleiteten Snapshots ist sichtbar`() {
        fun derived(precision: Int, max: Int?) = SnapshotForm.derive(
            "t", listOf(PropertyDefinition("p", DataType.DECIMAL, decimal = DecimalDefinition(precision, 2))),
            listOf(relation(max = max)),
        )
        assertEquals(
            listOf("decimal" to COMPATIBLE),
            SnapshotComparator.compare(derived(5, 3), derived(6, 3)).changes.map { it.property to it.classification },
        )
        assertEquals(
            listOf("max" to INCOMPATIBLE),
            SnapshotComparator.compare(derived(5, null), derived(5, 3)).changes.map { it.property to it.classification },
        )
    }

    private fun release(type: Class<*>) = TypeRegistry.register(
        listOf(
            object : TypeModuleProvider {
                override val types: List<Class<*>> = listOf(type)
            },
        ),
    ).snapshot("release")!!

    /** @spec LH-FA-07 Boundary Vollständige Änderungsberichte und unveränderte Eingabesnapshots. */
    @Test
    fun `zwei Release-Stände der Typen - ein neues nullbares Feld ist kompatibel, ein neues Pflichtfeld nicht`() {
        val one = release(ReleaseOne::class.java)
        val two = release(ReleaseTwo::class.java)
        val three = release(ReleaseThree::class.java)
        assertNotEquals(one.version, two.version)
        assertUnchangedComparison(one, two, SnapshotChange("release", "b", null, ATTRIBUTE_ADDED, null, COMPATIBLE))
        assertUnchangedComparison(
            two, three, SnapshotChange("release", "a", null, ATTRIBUTE_CHANGED, "required", INCOMPATIBLE),
        )
        assertEquals(one, release(ReleaseOne::class.java))
        assertEquals(SnapshotComparison(COMPATIBLE, emptyList()), SnapshotComparator.compare(one, release(ReleaseOne::class.java)))

        val label = text()
        val number = integer(range("1", "5")).copy(attributeId = "n")
        val previous = SnapshotForm.derive("t", listOf(label, number), emptyList())
        val changes = listOf(
            listOf(label.copy(dataType = DataType.UUID), number) to
                SnapshotChange("t", "a", null, ATTRIBUTE_CHANGED, "dataType", INCOMPATIBLE),
            listOf(label, number, text("b") { it.copy(required = true) }) to
                SnapshotChange("t", "b", null, ATTRIBUTE_ADDED, null, INCOMPATIBLE),
            listOf(label, number.copy(range = range("2", "5"))) to
                SnapshotChange("t", "n", null, ATTRIBUTE_CHANGED, "range", INCOMPATIBLE),
            listOf(number) to SnapshotChange("t", "a", null, ATTRIBUTE_REMOVED, null, INCOMPATIBLE),
            listOf(label.copy(pseudonymization = Pseudonymization.TOKENIZED), number) to
                SnapshotChange("t", "a", null, ATTRIBUTE_CHANGED, "pseudonymization", INCOMPATIBLE),
            listOf(label, number, text("b")) to SnapshotChange("t", "b", null, ATTRIBUTE_ADDED, null, COMPATIBLE),
        )
        for ((properties, change) in changes) {
            assertUnchangedComparison(previous, SnapshotForm.derive("t", properties, emptyList()), change)
        }
    }

    private fun assertUnchangedComparison(previous: SchemaSnapshot, next: SchemaSnapshot, change: SnapshotChange) {
        val previousBytes = SnapshotForm.canonical(previous).encodeToByteArray()
        val nextBytes = SnapshotForm.canonical(next).encodeToByteArray()
        val previousVersion = previous.version
        val nextVersion = next.version

        val expected = SnapshotComparison(change.classification, listOf(change))
        assertEquals(expected, SnapshotComparator.compare(previous, next))
        assertEquals(previousVersion, previous.version)
        assertEquals(nextVersion, next.version)
        assertArrayEquals(previousBytes, SnapshotForm.canonical(previous).encodeToByteArray())
        assertArrayEquals(nextBytes, SnapshotForm.canonical(next).encodeToByteArray())
    }
}
