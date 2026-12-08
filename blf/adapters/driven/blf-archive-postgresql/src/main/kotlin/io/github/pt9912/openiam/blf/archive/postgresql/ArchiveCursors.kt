package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.ArchivePage
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.Base64

/** Positionsmarke einer Seite. Die SQL-Abfrage bindet Mandant und Sortiergruppe bei jedem Aufruf erneut. */
internal object ArchiveCursors {
    fun key(cursor: String?, scope: List<String>, fields: Int): List<String>? = cursor?.let {
        val decoded = try {
            val bytes = Base64.getUrlDecoder().decode(it)
            val values = JsonReader.read(bytes.decodeToString(throwOnInvalidSequence = true)) as List<*>
            values.map { part -> part as String }
        } catch (_: RuntimeException) {
            throw IllegalArgumentException("Ungültiger Ablagecursor")
        }
        require(decoded.size == scope.size + fields && decoded.take(scope.size) == scope) { "Ungültiger Ablagecursor" }
        decoded.drop(scope.size)
    }

    fun <T> page(items: List<T>, limit: Int, scope: List<String>, key: (T) -> List<String>): ArchivePage<T> {
        if (items.size <= limit) return ArchivePage(items, null)
        val visible = items.take(limit)
        val cursor = CanonicalJson.bytes(scope + key(visible.last()))
        return ArchivePage(visible, Base64.getUrlEncoder().withoutPadding().encodeToString(cursor))
    }
}
