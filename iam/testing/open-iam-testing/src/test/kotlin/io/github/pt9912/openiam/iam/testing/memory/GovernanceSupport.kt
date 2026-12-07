package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.testing.UNSIGNED_ID_ORDER
import java.time.Duration
import java.util.UUID

/** Die Höchstdauer einer Vertretung und einer Ausnahme der Funktionstrennung: 90 Tage (SPEC-433, SPEC-324). */
internal val NINETY_DAYS: Duration = Duration.ofHours(24L * 90)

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
    REPLAY_SKIPS_PERMISSION,
    PERMISSION_BEFORE_COMPARE,
}

private val COMMAND_FORM = Regex("[A-Za-z0-9_.:-]{1,128}")

/** Form, Wiederholung und Berechtigung der `commandId` einer schreibenden Operation, Ergebnis vom Typ [T]. */
internal class CommandGuard<T : Any>(private val defect: CommandDefect?) {
    private val seen = HashMap<List<Any?>, Pair<Any?, T>>()

    private fun accepted(commandId: String): Boolean {
        val tooShort = defect == CommandDefect.MAXIMUM_TOO_SHORT && commandId.length >= 128
        val form = COMMAND_FORM.matches(commandId) ||
            (defect == CommandDefect.EMPTY_ACCEPTED && commandId.isEmpty()) ||
            (defect == CommandDefect.ANY_CHARACTERS && commandId.length in 1..128) ||
            (defect == CommandDefect.NO_MAXIMUM && COMMAND_FORM.matches(commandId.take(128)))
        return form && !tooShort
    }

    /**
     * Bei bekannter Kennung läuft [beforeReplayComparison] vor dem Inhaltsvergleich. Dann folgen Berechtigung
     * ([permit]) und [replayCheck] vor dem gespeicherten Ergebnis (SPEC-443 Nr. 4). Ein neuer Aufruf läuft [run].
     * [replayReruns] wertet eine Wiederholung erneut aus.
     */
    fun once(
        c: SecurityContext,
        op: String,
        commandId: String,
        content: Any?,
        permit: () -> Unit,
        replayReruns: Boolean = false,
        replayCheck: () -> Unit = {},
        beforeReplayComparison: () -> Unit = {},
        run: () -> T,
    ): T {
        if (!accepted(commandId)) throw rejected(ErrorCode.SCHEMA_VALIDATION_FAILED)
        if (defect == CommandDefect.PERMISSION_BEFORE_COMPARE) permit()
        val shared = defect == CommandDefect.SHARED_BETWEEN_PRINCIPALS
        val key = listOf(
            c.tenantId, if (shared) "" else c.issuer, if (shared) "" else c.principalId,
            if (defect == CommandDefect.SHARED_BETWEEN_OPERATIONS) "" else op, commandId,
        )
        val known = seen[key]
        if (known != null && defect != CommandDefect.NOT_REPLAYED) {
            beforeReplayComparison()
            if (known.first == content) {
                if (defect != CommandDefect.REPLAY_SKIPS_PERMISSION) permit()
                replayCheck()
                return if (replayReruns) run() else known.second
            }
            if (defect != CommandDefect.CONFLICT_UNCHECKED) throw rejected(ErrorCode.COMMAND_ID_CONFLICT)
        }
        permit()
        return run().also { seen[key] = content to it }
    }
}

/** Eingespielte Verletzung einer Liste (SPEC-314 Nr. 8 e), SPEC-288). */
enum class PageDefect {
    UNSORTED,
    SIGNED_ORDER,
    LIMIT_IGNORED,
    CURSOR_AT_LIMIT,
    NO_CURSOR,
    DEFAULT_UNBOUNDED,
    ZERO_ACCEPTED,
    NEGATIVE_ACCEPTED,
    ABOVE_MAX_ACCEPTED,
    MAX_REJECTED,
    ONE_REJECTED,
    LIMIT_BEFORE_PERMISSION,
    LIMIT_AFTER_EXISTENCE,
}

/** Die Einträge aufsteigend nach der Kennung ([id]); eine Verletzung ordnet nach Anlegen bzw. mit Vorzeichen. */
internal fun <T> byId(entries: List<T>, id: (T) -> UUID, defect: PageDefect?): List<T> = when (defect) {
    PageDefect.UNSORTED -> entries
    PageDefect.SIGNED_ORDER -> entries.sortedBy(id)
    else -> entries.sortedWith(compareBy(UNSIGNED_ID_ORDER, id))
}

/** Die Regeln für `limit` mit der Verletzung von [defect]. */
internal fun limitRulesOf(defect: PageDefect?) = LimitRules(
    defect == PageDefect.DEFAULT_UNBOUNDED, defect == PageDefect.ZERO_ACCEPTED,
    defect == PageDefect.NEGATIVE_ACCEPTED, defect == PageDefect.ABOVE_MAX_ACCEPTED,
    defect == PageDefect.MAX_REJECTED, defect == PageDefect.ONE_REJECTED,
)

/** `limit` nach der Berechtigung ([permit]) und vor der Existenz ([exists]); SPEC-314 Nr. 8 e). */
internal fun <T> limitBetween(defect: PageDefect?, limit: Int?, permit: () -> Unit, exists: () -> T): T {
    val rules = limitRulesOf(defect)
    if (defect == PageDefect.LIMIT_BEFORE_PERMISSION) rules.validate(limit)
    permit()
    if (defect != PageDefect.LIMIT_AFTER_EXISTENCE) rules.validate(limit)
    return exists().also { if (defect == PageDefect.LIMIT_AFTER_EXISTENCE) rules.validate(limit) }
}

/** Die Seite ab [cursor] aus der geordneten Liste [ordered]; [key] ist der Schlüssel des Eintrags für den Cursor. */
internal fun <T> pageOf(ordered: List<T>, key: (T) -> String, cursor: String?, limit: Int?, defect: PageDefect?):
    IamPage<T> {
    val rest = if (cursor == null) ordered else ordered.dropWhile { key(it) != cursor }.drop(1)
    val rules = limitRulesOf(defect)
    val size = if (defect == PageDefect.LIMIT_IGNORED) rest.size else rules.pageSize(limit, rest.size)
    val page = rest.take(size)
    val atLimit = defect == PageDefect.CURSOR_AT_LIMIT && limit != null && page.size == limit && page.isNotEmpty()
    val more = rest.size > page.size && defect != PageDefect.NO_CURSOR
    return IamPage(page, if ((more || atLimit) && page.isNotEmpty()) key(page.last()) else null)
}
