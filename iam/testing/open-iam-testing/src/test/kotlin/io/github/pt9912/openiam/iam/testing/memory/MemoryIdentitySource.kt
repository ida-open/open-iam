package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.iam.api.FieldKey
import io.github.pt9912.openiam.iam.api.IdentitySource
import io.github.pt9912.openiam.iam.api.SourceRecord
import io.github.pt9912.openiam.iam.api.SourceRequest
import io.github.pt9912.openiam.iam.api.SourceSnapshot
import io.github.pt9912.openiam.iam.testing.SourceFixture
import java.security.MessageDigest

/** Eingespielte Verletzung des Vertrags von `IdentitySource`; ohne sie erfüllt das Double ihn. */
enum class SourceDefect {
    /** Der Datensatz mit der höchsten `position` fehlt. */
    DROP_LAST_RECORD,

    /** `columns` nennt die letzte Spalte nicht. */
    COLUMNS_INCOMPLETE,

    /** `digest` ist für jeden Inhalt derselbe. */
    DIGEST_CONSTANT,

    /** `digest` bildet allein die Spalten. */
    DIGEST_COLUMNS_ONLY,

    /** `digest` bildet allein den ersten Datensatz. */
    DIGEST_FIRST_RECORD_ONLY,

    /** `digest` bildet allein den letzten Datensatz. */
    DIGEST_LAST_RECORD_ONLY,

    /** `digest` ist bei jedem Lesen ein anderer. */
    DIGEST_UNSTABLE,

    /** Eine leere Quelle ist `SOURCE_UNAVAILABLE`, auch außerhalb von `successfactors`. */
    EMPTY_IS_ERROR,

    /** Eine leere Quelle ist auch bei `successfactors` kein Fehler. */
    EMPTY_OK_FOR_SUCCESSFACTORS,

    /** Eine nicht erreichbare Quelle ergibt einen leeren Inhalt statt eines Codes. */
    UNREACHABLE_EMPTY,

    /** Eine nicht lesbare Quelle ist `SOURCE_UNAVAILABLE`. */
    UNREADABLE_AS_UNAVAILABLE,

    /** Eine Quelle über der Grenze ist `SOURCE_UNAVAILABLE`. */
    LIMIT_AS_UNAVAILABLE,

    /** Ein Abbruch beim Lesen endet ohne Fehler mit den bisher gelesenen Datensätzen. */
    ABORT_PARTIAL,

    /** Die Meldung eines Fehlers nennt den Pfad der Quelle. */
    MESSAGE_LEAKS_PATH,

    /** Die Meldung eines Fehlers nennt einen gelesenen Wert. */
    MESSAGE_LEAKS_VALUE,

    /** Eine nicht erreichbare Quelle ist `SOURCE_LIMIT_EXCEEDED`. */
    UNREACHABLE_AS_LIMIT,

    /** Ein Abbruch beim Lesen ist `ACCESS_DENIED`, kein Code der Quelle. */
    ABORT_OTHER_CODE,

    /** Ein Abbruch beim Lesen ist `SOURCE_FORMAT_INVALID`, ein anderer Code der Quelle als `SOURCE_UNAVAILABLE`. */
    ABORT_AS_FORMAT_INVALID,

    /** `position` beginnt bei 0. */
    POSITION_FROM_ZERO,

    /** `position` lässt nach dem ersten Datensatz eine Stelle aus. */
    POSITION_GAP,

    /** Der letzte Datensatz trägt die `position` seines Vorgängers. */
    POSITION_DUPLICATE_AT_END,

    /** Ein Datensatz mit `defect` trägt die `position` seines Vorgängers. */
    POSITION_DUPLICATE_AT_DEFECT,

    /** `fieldKeys` braucht die Verbindung. */
    FIELD_KEYS_NEEDS_CONNECTION,

    /** `fieldKeys` liefert bei jedem Aufruf etwas anderes. */
    FIELD_KEYS_UNSTABLE,

    /** `open` ohne `exitDateColumn` lässt die Spalte `name` weg. */
    NO_EXIT_COLUMN_DROPS_NAME,

    /** `open` liest die Systemuhr und bezieht den Tag in den `digest` ein. */
    READS_SYSTEM_CLOCK,

    /** Ein nicht eindeutiger Wert setzt `defect` nicht. */
    AMBIGUOUS_NOT_FLAGGED,

    /** Ein Datensatz mit `defect` behält den nicht eindeutigen Wert. */
    AMBIGUOUS_VALUE_KEPT,
}

/** Vergleiche von Feldschlüsseln, die SPEC-509 Nr. 1 verletzen; [CORRECT] ist die Fassung ohne Verletzung. */
enum class SameAsDefect(val compare: (FieldKey, FieldKey) -> Boolean) {
    CORRECT(FieldKey::sameAs),
    NO_FOLDING({ a, b -> a.system == b.system && a.field == b.field && selectors(a, b) }),
    LOWER_ONLY({ a, b -> lower(a.system) == lower(b.system) && lower(a.field) == lower(b.field) && selectors(a, b) }),
    DEFAULT_LOCALE({ a, b -> localized(a.system) == localized(b.system) && localized(a.field) == localized(b.field) &&
        selectors(a, b) }),
    FULL_CASE_FOLDING({ a, b -> upper(a.system) == upper(b.system) && upper(a.field) == upper(b.field) && selectors(a,
        b) }),
    NORMALIZING({ a, b -> nfc(a.system).equals(nfc(b.system), true) && nfc(a.field).equals(nfc(b.field), true) &&
        selectors(a, b) }),
    SELECTOR_IGNORED({ a, b -> a.system.equals(b.system, true) && a.field.equals(b.field, true) }),
    SELECTOR_VALUE_IGNORES_CASE(
        { a, b ->
            a.system.equals(b.system, true) && a.field.equals(b.field, true) &&
                a.selector.none { (name, value) -> b.selector[name]?.let { !it.equals(value, true) } ?: false }
        },
    ),
    SELECTOR_EMPTY_IS_ABSENT(
        { a, b ->
            a.system.equals(b.system, true) && a.field.equals(b.field, true) &&
                a.selector.filterValues { it.isNotEmpty() }.none { (name, value) ->
                    b.selector[name]?.takeIf { it.isNotEmpty() }?.let { it != value } ?: false
                }
        },
    ),
    SELECTOR_MISSING_IS_DIFFERENT(
        { a, b ->
            a.system.equals(b.system, true) && a.field.equals(b.field, true) &&
                a.selector.keys.let { it == b.selector.keys && selectors(a, b) } || a.selector.isEmpty() &&
                    b.selector.isEmpty()
        },
    ),
    SELECTOR_ASYMMETRIC(
        { a, b ->
            a.system.equals(b.system, true) && a.field.equals(b.field, true) &&
                !(a.selector.isEmpty() && b.selector.isNotEmpty()) && selectors(a, b)
        },
    ),
    ;

    companion object {
        private fun selectors(a: FieldKey, b: FieldKey) =
            a.selector.none { (name, value) -> b.selector[name]?.let { it != value } ?: false }

        private fun lower(text: String) = text.map { it.lowercaseChar() }.joinToString("")

        private fun upper(text: String) = text.uppercase(java.util.Locale.ROOT).lowercase(java.util.Locale.ROOT)

        private fun localized(text: String) = text.map { char ->
            val upper = char.toString().uppercase(java.util.Locale.getDefault()).takeIf { it.length == 1 }
                ?: char.toString()
            upper.lowercase(java.util.Locale.getDefault()).takeIf { it.length == 1 } ?: upper
        }.joinToString("")

        private fun nfc(text: String) = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFC)
    }
}

/** Quelle im Speicher mit ihren Störungen. */
class MemorySourceFixture(override val supportsAmbiguousValue: Boolean = true) : SourceFixture {
    private enum class Mode { READABLE, UNREACHABLE, UNREADABLE, OVER_LIMIT }

    override val location = "/srv/quellen/mandant-a/personal.csv"
    internal var columns = emptyList<String>()
        private set
    internal var records = emptyList<Map<String, String>>()
        private set
    private var mode = Mode.READABLE
    internal var abortAfter: Int? = null
        private set
    private var ambiguous: Pair<Int, String>? = null
    internal var clockDay = 0L
        private set

    override fun setContent(columns: List<String>, records: List<Map<String, String>>) {
        this.columns = columns
        this.records = records
        mode = Mode.READABLE
        abortAfter = null
        ambiguous = null
    }

    override fun makeUnreachable() {
        mode = Mode.UNREACHABLE
    }

    override fun makeUnreadable() {
        mode = Mode.UNREADABLE
    }

    override fun makeOverLimit() {
        mode = Mode.OVER_LIMIT
    }

    override fun abortAfter(records: Int) {
        abortAfter = records
    }

    override fun shiftSystemClock(days: Long) {
        clockDay += days
    }

    override fun restoreSystemClock() {
        clockDay = 0
    }

    override fun makeValueAmbiguous(index: Int, column: String) {
        ambiguous = index to column
    }

    internal val unreachable get() = mode == Mode.UNREACHABLE
    internal val unreadable get() = mode == Mode.UNREADABLE
    internal val overLimit get() = mode == Mode.OVER_LIMIT
    internal val ambiguousValue get() = ambiguous
}

/** `IdentitySource` über der Quelle im Speicher. */
class MemoryIdentitySource(
    private val fixture: MemorySourceFixture,
    private val defect: SourceDefect?,
    override val adapterType: String = "memory",
    private val detail: String = "",
) : IdentitySource {
    private var calls = 0

    override fun fieldKeys(columns: List<String>): List<FieldKey> {
        if (defect == SourceDefect.FIELD_KEYS_NEEDS_CONNECTION) check(!fixture.unreachable) { "keine Verbindung" }
        return if (defect == SourceDefect.FIELD_KEYS_UNSTABLE) listOf(FieldKey("memory",
            "call-${calls++}")) else emptyList()
    }

    private fun failure(code: ErrorCode): BlfException {
        val detail = when (defect) {
            SourceDefect.MESSAGE_LEAKS_PATH -> " ${fixture.location}"
            SourceDefect.MESSAGE_LEAKS_VALUE -> " ${fixture.records.firstOrNull()?.get("name")}"
            else -> ""
        }
        return BlfException(code, "${code.name}$detail${this.detail}")
    }

    override fun open(tenantId: TenantId, binding: OperatorBinding, request: SourceRequest): SourceSnapshot {
        when {
            fixture.unreachable && defect == SourceDefect.UNREACHABLE_EMPTY -> return snapshot(emptyList(), request)
            fixture.unreachable -> throw failure(
                if (defect == SourceDefect.UNREACHABLE_AS_LIMIT) ErrorCode.SOURCE_LIMIT_EXCEEDED
                else ErrorCode.SOURCE_UNAVAILABLE,
            )
            fixture.unreadable -> throw failure(
                if (defect == SourceDefect.UNREADABLE_AS_UNAVAILABLE) ErrorCode.SOURCE_UNAVAILABLE
                    else ErrorCode.SOURCE_FORMAT_INVALID,
            )
            fixture.overLimit -> throw failure(
                if (defect == SourceDefect.LIMIT_AS_UNAVAILABLE) ErrorCode.SOURCE_UNAVAILABLE
                    else ErrorCode.SOURCE_LIMIT_EXCEEDED,
            )
        }
        val empty = fixture.records.isEmpty()
        val emptyIsError = if (adapterType == "successfactors") defect != SourceDefect.EMPTY_OK_FOR_SUCCESSFACTORS
        else defect == SourceDefect.EMPTY_IS_ERROR
        if (empty && emptyIsError) throw failure(ErrorCode.SOURCE_UNAVAILABLE)
        return snapshot(fixture.records, request)
    }

    private fun snapshot(rows: List<Map<String, String>>, request: SourceRequest): SourceSnapshot {
        val shown = if (defect == SourceDefect.DROP_LAST_RECORD) rows.dropLast(1) else rows
        val columns = if (defect == SourceDefect.COLUMNS_INCOMPLETE) fixture.columns.dropLast(1) else fixture.columns
        val digest = digest(rows, request)
        val flagged = fixture.ambiguousValue
        val built = shown.mapIndexed { index, row ->
            var fields = if (request.exitDateColumn == null &&
                defect == SourceDefect.NO_EXIT_COLUMN_DROPS_NAME) row - "name" else row
            var defective = false
            if (flagged != null && flagged.first == index) {
                defective = defect != SourceDefect.AMBIGUOUS_NOT_FLAGGED
                if (defect != SourceDefect.AMBIGUOUS_VALUE_KEPT) fields = fields - flagged.second
            }
            SourceRecord(position(index, shown.size, defective), fields, defective)
        }
        val limit = fixture.abortAfter
        return object : SourceSnapshot {
            override val digest = digest
            override val columns = columns

            override fun records(): Sequence<SourceRecord> = sequence {
                for ((index, record) in built.withIndex()) {
                    if (limit != null && index >= limit) {
                        if (defect == SourceDefect.ABORT_PARTIAL) return@sequence
                        throw failure(
                            when (defect) {
                                SourceDefect.ABORT_OTHER_CODE -> ErrorCode.ACCESS_DENIED
                                SourceDefect.ABORT_AS_FORMAT_INVALID -> ErrorCode.SOURCE_FORMAT_INVALID
                                else -> ErrorCode.SOURCE_UNAVAILABLE
                            },
                        )
                    }
                    yield(record)
                }
            }
        }
    }

    private fun position(index: Int, count: Int, defective: Boolean): Long = when {
        defect == SourceDefect.POSITION_FROM_ZERO -> index.toLong()
        defect == SourceDefect.POSITION_GAP && index >= 1 -> index + 2L
        defect == SourceDefect.POSITION_DUPLICATE_AT_END && index == count - 1 && index >= 1 -> index.toLong()
        defect == SourceDefect.POSITION_DUPLICATE_AT_DEFECT && defective && index >= 1 -> index.toLong()
        else -> index + 1L
    }

    private fun digest(rows: List<Map<String, String>>, request: SourceRequest): String {
        val text = when (defect) {
            SourceDefect.DIGEST_CONSTANT -> "konstant"
            SourceDefect.DIGEST_COLUMNS_ONLY -> fixture.columns.toString()
            SourceDefect.DIGEST_FIRST_RECORD_ONLY -> rows.firstOrNull().toString()
            SourceDefect.DIGEST_LAST_RECORD_ONLY -> rows.lastOrNull().toString()
            SourceDefect.DIGEST_UNSTABLE -> "${fixture.columns}$rows${calls++}"
            SourceDefect.READS_SYSTEM_CLOCK -> "${fixture.columns}$rows${fixture.clockDay}"
            else -> "${fixture.columns}$rows"
        }
        return MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
