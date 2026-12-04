package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.testing.UNSIGNED_ID_ORDER
import java.util.UUID

/** Eingespielte Verletzung der `commandId` (SPEC-443 Nr. 1 bis 4) eines Ports der Governance. */
enum class CommandDefect {
    NOT_REPLAYED,
    CONFLICT_UNCHECKED,
    SHARED_BETWEEN_PRINCIPALS,
    SHARED_BETWEEN_OPERATIONS,
    EMPTY_ACCEPTED,
    ANY_CHARACTERS,
    NO_MAXIMUM,
    MAXIMUM_TOO_SHORT,
}

private val COMMAND_FORM = Regex("[A-Za-z0-9_.:-]{1,128}")

/** Form und Wiederholung der `commandId` einer schreibenden Operation, Ergebnis vom Typ [T]. */
internal class CommandGuard<T : Any>(private val defect: CommandDefect?) {
    private val log = CommandLog<T>(
        defect != CommandDefect.NOT_REPLAYED, defect != CommandDefect.CONFLICT_UNCHECKED,
        defect == CommandDefect.SHARED_BETWEEN_PRINCIPALS, defect == CommandDefect.SHARED_BETWEEN_OPERATIONS,
    )

    private fun accepted(commandId: String): Boolean {
        val tooShort = defect == CommandDefect.MAXIMUM_TOO_SHORT && commandId.length >= 128
        val form = COMMAND_FORM.matches(commandId) ||
            (defect == CommandDefect.EMPTY_ACCEPTED && commandId.isEmpty()) ||
            (defect == CommandDefect.ANY_CHARACTERS && commandId.length in 1..128) ||
            (defect == CommandDefect.NO_MAXIMUM && COMMAND_FORM.matches(commandId.take(128)))
        return form && !tooShort
    }

    fun once(c: SecurityContext, op: String, commandId: String, content: Any?, run: () -> T): T {
        if (!accepted(commandId)) throw rejected(ErrorCode.SCHEMA_VALIDATION_FAILED)
        return log.once(c, op, commandId, content, run)
    }
}

/** Eingespielte Verletzung einer Liste (SPEC-314 Nr. 8 e), SPEC-288). */
enum class PageDefect { UNSORTED, SIGNED_ORDER, LIMIT_IGNORED, CURSOR_AT_LIMIT, NO_CURSOR }

/** Die Einträge aufsteigend nach der Kennung ([id]); eine Verletzung ordnet nach Anlegen bzw. mit Vorzeichen. */
internal fun <T> byId(entries: List<T>, id: (T) -> UUID, defect: PageDefect?): List<T> = when (defect) {
    PageDefect.UNSORTED -> entries
    PageDefect.SIGNED_ORDER -> entries.sortedBy(id)
    else -> entries.sortedWith(compareBy(UNSIGNED_ID_ORDER, id))
}

/** Die Seite ab [cursor] aus der geordneten Liste [ordered]; [key] ist der Schlüssel des Eintrags für den Cursor. */
internal fun <T> pageOf(ordered: List<T>, key: (T) -> String, cursor: String?, limit: Int?, defect: PageDefect?):
    IamPage<T> {
    val rest = if (cursor == null) ordered else ordered.dropWhile { key(it) != cursor }.drop(1)
    val size = if (defect == PageDefect.LIMIT_IGNORED) rest.size else limit ?: rest.size
    val page = rest.take(size)
    val atLimit = defect == PageDefect.CURSOR_AT_LIMIT && limit != null && page.size == limit && page.isNotEmpty()
    val more = rest.size > page.size && defect != PageDefect.NO_CURSOR
    return IamPage(page, if (more || atLimit) key(page.last()) else null)
}
