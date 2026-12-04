package io.github.pt9912.openiam.blf.catalog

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
