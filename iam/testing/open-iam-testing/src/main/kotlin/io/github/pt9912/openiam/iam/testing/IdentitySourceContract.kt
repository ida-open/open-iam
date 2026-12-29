package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractEnvironment
import io.github.pt9912.openiam.blf.testing.ContractError
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.FieldKey
import io.github.pt9912.openiam.iam.api.IdentitySource
import io.github.pt9912.openiam.iam.api.SourceRecord
import io.github.pt9912.openiam.iam.api.SourceRequest
import java.time.LocalDate
import java.util.Locale

/** Die Mittel des Aufrufers, die Quelle hinter dem Adapter herzustellen und zu stören (SPEC-299 Nr. 2 d), SPEC-087). */
interface SourceFixture {
    /** Ersetzt den Inhalt der Quelle: die Spalten und je Datensatz die Werte je Spalte; die Quelle ist wieder lesbar.
    * */
    fun setContent(columns: List<String>, records: List<Map<String, String>>)

    /** Die Quelle ist nicht erreichbar. */
    fun makeUnreachable()

    /** Der Inhalt der Quelle ist nicht lesbar (Format). */
    fun makeUnreadable()

    /** Der Inhalt der Quelle liegt über einer Grenze der Spezifikation (SPEC-358 Nr. 5). */
    fun makeOverLimit()

    /** Das Lesen bricht ab, nachdem [records] Datensätze geliefert sind. */
    fun abortAfter(records: Int)

    /** Verschiebt die Systemuhr, die der Adapter nicht lesen darf, um [days] Tage. */
    fun shiftSystemClock(days: Long)

    /** Nimmt [shiftSystemClock] zurück. */
    fun restoreSystemClock()

    /** Macht den Wert der Spalte [column] im Datensatz [index] (ab 0) nicht eindeutig; nur wenn
    * [supportsAmbiguousValue]. */
    fun makeValueAmbiguous(index: Int, column: String)

    /** Wahr, wenn die Quelle einen nicht eindeutigen Wert zulässt (SPEC-500 `SRC-CT-04`). */
    val supportsAmbiguousValue: Boolean

    /** Pfad oder Adresse der Quelle; keine Meldung des Adapters nennt sie (SPEC-358 Nr. 1). */
    val location: String
}

/**
 * Aufbau der Fälle von `IdentitySource`: der Adapter, die Quelle dahinter, Mandant und Bindung des Aufrufs und der
 * Vergleich von Feldschlüsseln, den `SRC-CT-05` prüft ([sameAs]; die Voreinstellung ist die des Frameworks).
 */
class IdentitySourceSubject(
    val source: IdentitySource,
    val fixture: SourceFixture,
    val tenantId: TenantId,
    val binding: OperatorBinding,
    val sameAs: (FieldKey, FieldKey) -> Boolean = FieldKey::sameAs,
) : ContractEnvironment {
    override fun reachable(): Boolean = (fixture as? ContractEnvironment)?.reachable() ?: true
}

internal fun <R> fixtureCall(call: () -> R): R = try {
    call()
} catch (failure: Throwable) {
    throw ContractError("Mittel des Aufrufers: ${failure::class.java.simpleName}: ${failure.message}", failure)
}

/** Fälle des Driven Ports `IdentitySource` (`portId` [PORT_ID]) nach SPEC-500 und SPEC-509 Nr. 1. */
object IdentitySourceContract {
    const val PORT_ID = "identity-source"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> IdentitySourceSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("SRC-CT-01", ::readsTheWholeContent),
            ContractCase("SRC-CT-02", ::readsAnEmptySource),
            ContractCase("SRC-CT-03", ::reportsFailuresAsCodes),
            ContractCase(
                "SRC-CT-04",
                { if (it.fixture.supportsAmbiguousValue) null else AMBIGUOUS_REMARK },
                ::isPureAndIgnoresTheClock,
            ),
            ContractCase("SRC-CT-05", ::comparesFieldKeys),
        ),
    )

    private const val AMBIGUOUS_REMARK = "ohne Datensatz mit defect: die Quelle lässt keinen zu"

    private val columns = listOf("id", "name", "exit")
    private val records = listOf(
        mapOf("id" to "1", "name" to "Alice Ä", "exit" to "2031-01-01"),
        mapOf("id" to "2", "name" to "Bob", "exit" to "2031-02-02"),
        mapOf("id" to "3", "name" to "Carol", "exit" to "2031-03-03"),
    )
    private val runDate = LocalDate.of(2030, 3, 1)

    private val IdentitySourceSubject.request get() = SourceRequest(columns, "exit", runDate)

    /** Der gelesene Inhalt in der Folge von `records()`; eine Ausnahme beim Öffnen oder Durchlaufen bleibt eine. */
    private class Content(val digest: String, val columns: List<String>, val records: List<SourceRecord>)

    private fun IdentitySourceSubject.read(request: SourceRequest = this.request): Content {
        val snapshot = source.open(tenantId, binding, request)
        return Content(snapshot.digest, snapshot.columns, snapshot.records().toList())
    }

    /** `position` beginnt bei 1, wächst je Datensatz um 1; keine fehlt, keine kommt doppelt vor (SPEC-358 Nr. 1). */
    private fun Content.positionsAreOneToN() = records.map { it.position } == (1L..records.size).toList()

    private fun Content.fieldsOf(wanted: List<String>) = records.map { it.fields.filterKeys { key -> key in wanted } }

    /**
     * Zweimal gleicher Inhalt, dann geänderter: `columns` und Datensätze vollständig (je Datensatz genau die Werte der
     * Quelle, kein Datensatz `defect`), `position` je Datensatz 1 bis n ohne Lücke und Doppel, `digest` gleich, dann
     * verschieden.
     */
    private fun readsTheWholeContent(subject: IdentitySourceSubject) = with(subject) {
        fixtureCall { fixture.setContent(columns, records) }
        val first = read()
        val second = read()
        for ((step, content) in listOf("erstes" to first, "zweites" to second)) {
            oracle(content.columns.toSet() == columns.toSet()) { "$step Lesen: columns ${content.columns}, erwartet " +
                "$columns" }
            oracle(content.records.map { it.fields } == records && content.records.none { it.defect }) {
                "$step Lesen: Datensätze ${content.records.map { it.fields }}, erwartet die Werte der Quelle"
            }
            oracle(content.positionsAreOneToN()) {
                "$step Lesen: position ${content.records.map { it.position }}, erwartet 1 bis ${records.size}"
            }
        }
        oracle(first.digest.isNotBlank() && first.digest == second.digest) {
            "digest bei gleichem Inhalt: '${first.digest}' und '${second.digest}', erwartet gleich"
        }
        val changed = records.mapIndexed { index, row -> if (index == 1) row + ("name" to "Bobby") else row }
        fixtureCall { fixture.setContent(columns, changed) }
        val third = read()
        oracle(third.records.map { it.fields } == changed && third.positionsAreOneToN()) {
            "Lesen nach der Änderung: ${third.records.map { it.fields }} mit position " +
                "${third.records.map { it.position }}"
        }
        oracle(third.digest != first.digest) { "digest nach geändertem Inhalt gleich dem davor: '${third.digest}'" }
    }

    /**
     * Leere Quelle: null Datensätze, kein Fehler; beim Adapter `successfactors` ist eine leere Grundmenge
     * `SOURCE_UNAVAILABLE` (SPEC-506 Nr. 3).
     */
    private fun readsAnEmptySource(subject: IdentitySourceSubject) = with(subject) {
        fixtureCall { fixture.setContent(columns, emptyList()) }
        if (source.adapterType == "successfactors") {
            expectCode(ErrorCode.SOURCE_UNAVAILABLE, "leere Grundmenge") { read() }
        } else {
            val content = read()
            oracle(content.records.isEmpty()) { "leere Quelle: ${content.records.size} Datensätze, erwartet keinen" }
        }
    }

    /**
     * Quelle nicht erreichbar, Inhalt unlesbar, über einer Grenze, Abbruch während des Lesens: `SOURCE_UNAVAILABLE`,
     * `SOURCE_FORMAT_INVALID`, `SOURCE_LIMIT_EXCEEDED`, beim Abbruch `SOURCE_UNAVAILABLE`; nie ein Teilinhalt
     * als vollständig, und die Meldung nennt weder einen gelesenen Wert noch den Pfad. Die Werte des Falls sind
     * eindeutig, damit eine Meldung mit Ziffer („Spaltenposition 2“, SPEC-358 Nr. 2) kein Treffer ist.
     */
    private fun reportsFailuresAsCodes(subject: IdentitySourceSubject) = with(subject) {
        val unique = listOf("a", "b", "c").map { "Zq-Wert-4711-$it" }.map { mapOf("id" to it, "name" to it) }
        val secrets = unique.flatMap { it.values } + fixtureCall { fixture.location }
        val setups = listOf<Triple<String, () -> Unit, ErrorCode>>(
            Triple("Quelle nicht erreichbar", fixture::makeUnreachable, ErrorCode.SOURCE_UNAVAILABLE),
            Triple("Inhalt unlesbar", fixture::makeUnreadable, ErrorCode.SOURCE_FORMAT_INVALID),
            Triple("über einer Grenze", fixture::makeOverLimit, ErrorCode.SOURCE_LIMIT_EXCEEDED),
            Triple("Abbruch während des Lesens", { fixture.abortAfter(1) }, ErrorCode.SOURCE_UNAVAILABLE),
        )
        for ((what, setup, code) in setups) {
            fixtureCall { fixture.setContent(listOf("id", "name"), unique) }
            val reset = AutoCloseable { fixtureCall { fixture.setContent(columns, records) } }
            val failure = reset.use {
                fixtureCall(setup)
                runCatching { read() }
            }.let { attempt ->
                attempt.exceptionOrNull() ?: throw io.github.pt9912.openiam.blf.testing.ContractViolation(
                    "$what: ein Lesen ohne Ausnahme mit ${attempt.getOrThrow().records.size} Datensätzen, erwartet " +
                        "einen Code",
                )
            }
            oracle(failure is BlfException && failure.code == code) { "$what: $failure, erwartet $code" }
            val message = failure.message.orEmpty()
            oracle(secrets.none { message.contains(it) }) {
                "$what: die Meldung nennt einen gelesenen Wert oder den Pfad"
            }
        }
    }

    /**
     * `fieldKeys` rein, ohne Verbindung (die Quelle ist nicht erreichbar); `open` mit und ohne `exitDateColumn` liest
     * dieselben Werte der übrigen Spalten; `open` mit gleichem `runDate` bei verschobener Systemuhr liefert dasselbe
     * Ergebnis; ein Datensatz mit nicht eindeutigem Wert ist `defect`, seine Spalte bleibt leer, und seine `position`
     * reiht sich in 1 bis n ein.
     */
    private fun isPureAndIgnoresTheClock(subject: IdentitySourceSubject) = with(subject) {
        fixtureCall { fixture.setContent(columns, records) }
        val with = read()
        val without = read(SourceRequest(columns, null, runDate))
        val others = columns - "exit"
        oracle(with.fieldsOf(others) == without.fieldsOf(others) && with.records.size == without.records.size) {
            "open ohne exitDateColumn liest andere Werte als mit"
        }
        fixtureCall { fixture.shiftSystemClock(1) }
        try {
            val shifted = read()
            oracle(shifted.digest == with.digest && shifted.records == with.records) {
                "open mit gleichem runDate bei verschobener Systemuhr liefert ein anderes Ergebnis"
            }
        } finally {
            fixtureCall { fixture.restoreSystemClock() }
        }
        AutoCloseable { fixtureCall { fixture.setContent(columns, records) } }.use {
            fixtureCall { fixture.makeUnreachable() }
            val keys = runCatching { source.fieldKeys(columns) }
            oracle(keys.isSuccess && keys.getOrNull() == source.fieldKeys(columns)) {
                "fieldKeys ohne Verbindung: ${keys.exceptionOrNull() ?: "verschiedene Ergebnisse bei gleichen Spalten"}"
            }
        }
        if (fixtureCall { fixture.supportsAmbiguousValue }) readsAnAmbiguousRecord(subject)
    }

    private fun readsAnAmbiguousRecord(subject: IdentitySourceSubject) = with(subject) {
        fixtureCall { fixture.setContent(columns, records) }
        fixtureCall { fixture.makeValueAmbiguous(1, "name") }
        val read = read().records
        val flagged = read.filter { it.defect }
        oracle(read.map { it.position } == (1L..read.size).toList()) {
            "Datensatz mit nicht eindeutigem Wert: position ${read.map { it.position }}, erwartet 1 bis ${read.size}"
        }
        oracle(flagged.size == 1 && flagged[0].fields["name"].isNullOrEmpty()) {
            "Datensatz mit nicht eindeutigem Wert: defect bei ${flagged.size} Datensätzen, Wert " +
                "'${flagged.firstOrNull()?.fields?.get("name")}'"
        }
        oracle(read.filterNot { it.defect }.all { it.fields["name"] in records.map { row -> row["name"] } }) {
            "ein Datensatz ohne defect trägt einen anderen Wert als die Quelle"
        }
    }

    private fun key(system: String, field: String, vararg selector: Pair<String, String>) =
        FieldKey(system, field, selector.toMap())

    /**
     * `sameAs` auf Paaren von Schlüsseln ohne Verbindung und ohne Adapter (SPEC-509 Nr. 1), je in beiden Richtungen
     * mit gleichem Ergebnis; Fall (6) im Prozess mit türkischer Ländereinstellung, dazu das Paar `ID` und `id`, das
     * jeden Vergleich mit Ländereinstellung trennt (SPEC-509 Nr. 1 b): das Ergebnis hängt nicht von ihr ab).
     */
    private fun comparesFieldKeys(subject: IdentitySourceSubject) = with(subject) {
        fun check(what: String, a: FieldKey, b: FieldKey, expected: Boolean) {
            for ((left, right) in listOf(a to b, b to a)) {
                oracle(sameAs(left, right) == expected) { "sameAs $what: ${sameAs(left, right)}, erwartet $expected" }
            }
        }
        val mail = key("successfactors", "User.Email") to key("SUCCESSFACTORS", "user.email")
        val dotless = key("s", "Id") to key("s", "ıd")
        check("(1) Groß- und Kleinschreibung", mail.first, mail.second, true)
        check("(2) punktloses i", dotless.first, dotless.second, true)
        check("(3) Kelvin-Zeichen", key("s", "Kelvin"), key("s", "Kelvin"), true)
        check("(4) ß gegen SS", key("s", "Straße"), key("s", "STRASSE"), false)
        check("(5) NFC gegen NFD", key("s", "é"), key("s", "é"), false)
        val previous = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("tr-TR"))
        try {
            check("(6) türkische Ländereinstellung, (1)", mail.first, mail.second, true)
            check("(6) türkische Ländereinstellung, (2)", dotless.first, dotless.second, true)
            check("(6) türkische Ländereinstellung, großes I gegen i", key("s", "ID"), key("s", "id"), true)
        } finally {
            Locale.setDefault(previous)
        }
        val a = key("s", "f", "type" to "A")
        check("(7) type A gegen a", a, key("s", "f", "type" to "a"), false)
        check("(7) type A gegen leer", a, key("s", "f", "type" to ""), false)
        check("(7) type A gegen anderen Namen", a, key("s", "f", "kind" to "A"), true)
        check("(7) type A gegen keinen", a, key("s", "f"), true)
        check("(8) type A gegen keinen", a, key("s", "f"), true)
        check("(8) keinen gegen type B", key("s", "f"), key("s", "f", "type" to "B"), true)
        check("(8) type A gegen type B, nicht transitiv", a, key("s", "f", "type" to "B"), false)
    }
}
