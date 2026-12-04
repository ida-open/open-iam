package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotForm
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows

/**
 * Die Sammlung weist das Hinzufügen und, bei einer Liste, das Ersetzen eines Elements ab; allein das Hinzufügen
 * träfe eine Liste fester Größe nicht.
 */
internal fun assertImmutable(collection: Collection<*>) {
    val raw = collection as MutableCollection<Any?>
    assertThrows<UnsupportedOperationException> { raw.add(null) }
    if (collection is List<*> && collection.isNotEmpty()) {
        assertThrows<UnsupportedOperationException> { (collection as MutableList<Any?>).set(0, null) }
    }
}

/** Die Abbildung weist das Setzen, das Entfernen und das Leeren ab. */
internal fun assertImmutable(map: Map<*, *>) {
    val raw = map as MutableMap<Any?, Any?>
    assertThrows<UnsupportedOperationException> { raw.put("x", null) }
    assertThrows<UnsupportedOperationException> { raw.clear() }
}

/**
 * Jede Ebene eines Snapshots ist unveränderlich (SPEC-002): die Listen der Attribute und Relationen, die `enumValues`
 * jedes Attributs und die Sicht `attributes`; die Versionskennung gleicht danach der Form des Inhalts.
 */
internal fun assertDeeplyImmutable(snapshot: SchemaSnapshot) {
    assertImmutable(snapshot.propertyDefinitions)
    assertImmutable(snapshot.relationDefinitions)
    snapshot.propertyDefinitions.forEach { property -> property.enumValues?.let { assertImmutable(it) } }
    assertImmutable(snapshot.attributes)
    assertEquals(SnapshotForm.versionOf(snapshot), snapshot.version, snapshot.typeId)
}
