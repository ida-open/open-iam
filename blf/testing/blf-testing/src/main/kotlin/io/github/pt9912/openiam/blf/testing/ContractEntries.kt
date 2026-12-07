package io.github.pt9912.openiam.blf.testing

/**
 * Prüft, dass [actual] genau die Einträge von [expected] nennt, jeden einmal; eine Reihenfolge legt die Spezifikation
 * für die Antworten der Verträge nach SPEC-388 Nr. 1 nicht fest.
 */
internal fun <T> sameEntries(what: String, actual: List<T>, expected: Set<T>) =
    oracle(actual.size == expected.size && actual.toSet() == expected) {
        "$what liefert $actual, erwartet die Einträge $expected, je einmal"
    }
