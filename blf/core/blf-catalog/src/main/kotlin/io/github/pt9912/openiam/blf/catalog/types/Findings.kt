package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode

/**
 * Die Fehler einer Registrierung. Sie scheitert als Ganzes (SPEC-253 Nr. 4 f)); gemeldet wird der Fehler mit dem
 * kleinsten Feldpfad, damit dieselben Typen unabhängig von der Reihenfolge der Module denselben Fehler nennen. Pfad
 * (`typeId` oder `typeId.attributeId`) und Grund tragen nie einen Wert.
 */
internal class Findings {
    private val items = mutableListOf<Pair<String, String>>()

    val count: Int get() = items.size

    fun add(path: String, reason: String) {
        items += path to reason
    }

    fun failIfAny() {
        val first = items.minWithOrNull(compareBy({ it.first }, { it.second })) ?: return
        throw BlfException(ErrorCode.TYPE_REGISTRATION_INVALID, "${first.first}: ${first.second}")
    }
}
