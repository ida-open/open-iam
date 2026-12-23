package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Abschnitte der Fälle von `RecordStore` über die Probetabellen der Probe-Deklaration
 * ([RecordStoreContract.probeDeclaration], SPEC-441 Nr. 9): je Form, die das Double hält, eine Tabelle.
 */
object RecordStoreProbes {
    /** Schlüssel `(part text, seq biginteger)`. */
    const val COMPOSITE = "blf_probe_composite"

    /** Schlüssel `id uuid`. */
    const val UUIDS = "blf_probe_uuid"

    /** Index [AT_INDEX] über `at datetime`. */
    const val DATETIMES = "blf_probe_datetime"

    /** `doc json` mit eindeutigem Index `type: equality` [DOC_EQUALITY]. */
    const val JSONS = "blf_probe_json"

    /** `label text` mit `max_length` 4, `amount decimal(10, 2)`, `day date`, `flag boolean`. */
    const val LENGTHS = "blf_probe_length"

    /** Schlüssel allein aus `tenant_id`: ein Satz je Mandant mit `revision biginteger` (`required`) und `note text`. */
    const val SINGLE = "blf_probe_single"

    const val AT_INDEX = "blf_probe_datetime_by_at"
    const val DOC_EQUALITY = "blf_probe_json_doc"

    /** Die Probetabellen neben den Tabellen der Fälle; jede schreiben und lesen die Fälle. */
    val TABLES = listOf(COMPOSITE, UUIDS, DATETIMES, JSONS, LENGTHS, SINGLE)

    private fun RecordStoreSubject.put(tenantId: TenantId, table: String, vararg records: Record) =
        unitOfWork.inTenant(tenantId) { tx -> records.forEach { store.insert(tx, tenantId, table, it) } }

    private fun RecordStoreSubject.read(table: String, vararg key: RecordValue) =
        unitOfWork.read(A) { tx -> store.get(tx, A, table, key.toList(), LockMode.NONE) }.set()

    private fun RecordStoreSubject.select(table: String, query: RecordQuery, column: String) =
        page(A, query, table).records.map { it.fields[column] }

    private fun record(vararg fields: Pair<String, RecordValue?>) = Record(fields.toMap())

    private fun text(value: String) = TypedValue.Text(value)

    // --- PERS-CT-09 ---------------------------------------------------------------------------------------------

    /**
     * `PERS-CT-09`, Probetabellen: `json` als Wert im eindeutigen Index `type: equality` (SPEC-446 Nr. 3 c),
     * SPEC-470 Nr. 6 a)), `json` und `biginteger` ohne `required` mit und ohne Wert und `max_length` mit Speicherform
     * von `decimal`, `date` und `boolean` (SPEC-470 Nr. 4).
     */
    fun constraints(subject: RecordStoreSubject) {
        equality(subject)
        absence(subject)
        lengths(subject)
    }

    private fun doc(id: String, value: String?) = record("id" to text(id), "doc" to value?.let { RecordValue.Json(it) })

    /**
     * Derselbe `json`-Wert zweimal ist eine [RecordViolation] mit dem Namen des Index, bei `insert` wie bei `update`,
     * auch in anderer Schlüsselfolge und mit Leerraum; gelesen wird der kanonische Text, und `expected` trifft den Wert
     * in jeder Schreibweise. Datensätze ohne Wert kollidieren nicht, ein anderer Mandant nicht.
     */
    private fun equality(subject: RecordStoreSubject) = with(subject) {
        val value = """{"a":1,"b":[1,2]}"""
        val written = """{ "b": [1, 2], "a": 1 }"""
        val spaced = """{"a" : 1 , "b" : [ 1 , 2 ]}"""
        put(A, JSONS, doc("q1", written), doc("q3", null), doc("q4", null))
        oracle(read(JSONS, text("q1"))?.get("doc") == RecordValue.Json(value)) {
            "json liest nicht den kanonischen Text: ${read(JSONS, text("q1"))?.get("doc")}"
        }
        expectViolation("insert mit gleichem Wert des Index type: equality", JSONS, DOC_EQUALITY) { tx ->
            store.insert(tx, A, JSONS, doc("q2", value))
        }
        expectViolation("insert mit gleichem Wert in anderer Schreibweise", JSONS, DOC_EQUALITY) { tx ->
            store.insert(tx, A, JSONS, doc("q5", spaced))
        }
        oracle(read(JSONS, text("q2")) == null) { "der abgewiesene insert legte den Datensatz an" }
        put(B, JSONS, doc("q1", value))
        expectViolation("update auf den Wert eines anderen Datensatzes", JSONS, DOC_EQUALITY) { tx ->
            val taken = doc("q3", value).without("id")
            store.update(tx, A, JSONS, listOf(text("q3")), doc("q3", null).without("id"), taken)
        }
        oracle(read(JSONS, text("q3"))?.get("doc") == null) { "der abgewiesene update änderte den Datensatz" }
        unitOfWork.inTenant(A) { tx ->
            val other = doc("q3", """{"a":2}""").without("id")
            oracle(store.update(tx, A, JSONS, listOf(text("q3")), doc("q3", null).without("id"), other)) {
                "update auf einen freien Wert des Index type: equality ist false"
            }
            val expected = doc("q1", spaced).without("id")
            oracle(store.update(tx, A, JSONS, listOf(text("q1")), expected, doc("q1", """{"a":3}""").without("id"))) {
                "expected in anderer Schreibweise trifft den gespeicherten json-Wert nicht"
            }
        }
    }

    /**
     * Fehlen, leere Liste und Liste mit Eintrag sind an einer `json`-Spalte drei Stände, Fehlen, 0 und eine andere Zahl
     * an einer `biginteger`-Spalte ebenso (SPEC-446 Nr. 3 b) und e)).
     */
    private fun absence(subject: RecordStoreSubject) = with(subject) {
        val lists = listOf(null, "[]", """[{"a":1},{"a":0}]""")
        states(JSONS, "doc", lists.map { value -> value?.let { RecordValue.Json(it) } })
        states(table.name, "rank", listOf(null, 0L, 7L).map { value -> value?.let { TypedValue.Integer(it) } })
    }

    /**
     * `insert` hält jeden der drei Stände [values] der Spalte [column]. `update` und `delete` treffen einen Datensatz
     * allein mit dem eigenen Stand in `expected`; jeder andere ergibt `false` ohne Wirkung. `update` führt von jedem
     * Stand in jeden anderen.
     */
    private fun RecordStoreSubject.states(table: String, column: String, values: List<RecordValue?>) {
        fun state(value: RecordValue?) = record(column to value)
        fun named(value: RecordValue?) = "$table.$column ${value ?: "ohne Wert"}"
        fun expectStored(id: String, value: RecordValue?, what: String) {
            val found = read(table, text(id))
            oracle(found != null && found.get(column) == value) { "$what ${named(value)} liest $found" }
        }
        val scope = TransactionScope.Tenant(A)
        fun update(id: String, expected: RecordValue?, value: RecordValue?) = unitOfWork.execute(scope) { tx ->
            store.update(tx, A, table, listOf(text(id)), state(expected), state(value))
        }
        fun delete(id: String, expected: RecordValue?) = unitOfWork.execute(scope) { tx ->
            store.delete(tx, A, table, listOf(text(id)), state(expected))
        }
        val rows = values.mapIndexed { index, value -> "a$index" to value }
        put(A, table, *rows.map { (id, value) -> Record(state(value).fields + ("id" to text(id))) }.toTypedArray())
        for ((id, value) in rows) {
            expectStored(id, value, "insert:")
            for (other in values - value) {
                oracle(!update(id, other, value)) { "update: expected ${named(other)} trifft ${named(value)}" }
                oracle(!delete(id, other)) { "delete: expected ${named(other)} trifft ${named(value)}" }
                expectStored(id, value, "abgewiesene Änderung:")
            }
        }
        for ((id, value) in rows) {
            oracle(delete(id, value)) { "delete: expected ${named(value)} trifft den eigenen Stand nicht" }
        }
        put(A, table, Record(state(values[0]).fields + ("id" to text("a0"))))
        for ((from, to) in listOf(0, 1, 2, 0, 2, 1, 0).map(values::get).zipWithNext()) {
            oracle(update("a0", from, to)) { "update: expected ${named(from)} trifft den eigenen Stand nicht" }
            expectStored("a0", to, "update:")
        }
    }

    private fun Record.without(column: String) = Record(fields - column)

    /**
     * `max_length` 4 zählt Zeichen: vier Zeichen mit einem außerhalb der BMP und der leere Wert gelingen, fünf sind
     * eine Ausnahme ohne [RecordViolation] und ohne Wirkung; `decimal` liest der Speicher auf der Skala der Spalte.
     */
    private fun lengths(subject: RecordStoreSubject) = with(subject) {
        val four = "ab😀c"
        val values = record(
            "id" to text("l1"), "label" to text(four), "amount" to RecordValue.Decimal(BigDecimal("12.5")),
            "day" to RecordValue.Date(LocalDate.of(2030, 2, 3)), "flag" to TypedValue.Bool(true),
        )
        val exact = record("id" to text("l2"), "label" to text("abcd"))
        put(A, LENGTHS, values, exact, record("id" to text("l3"), "label" to text("")))
        val stored = read(LENGTHS, text("l1"))
        oracle(stored?.get("label") == text(four)) {
            "vier Zeichen mit einem außerhalb der BMP: ${stored?.get("label")}"
        }
        oracle(stored?.get("amount") == RecordValue.Decimal(BigDecimal("12.50"))) {
            "decimal liest nicht auf der Skala der Spalte: ${stored?.get("amount")}"
        }
        oracle(stored?.get("day") == values.fields["day"] && stored?.get("flag") == TypedValue.Bool(true)) {
            "date oder boolean lesen nicht den geschriebenen Wert"
        }
        oracle(read(LENGTHS, text("l2"))?.get("label") == text("abcd")) { "genau max_length Zeichen fehlen" }
        oracle(read(LENGTHS, text("l3"))?.get("label") == text("")) { "der leere Wert fehlt" }
        expectRejected("insert mit fünf Zeichen") { tx ->
            store.insert(tx, A, LENGTHS, record("id" to text("l4"), "label" to text("abcde")))
        }
        oracle(read(LENGTHS, text("l4")) == null) { "der abgewiesene insert legte den Datensatz an" }
        expectRejected("update auf fünf Zeichen") { tx ->
            val longer = record("label" to text("abcde"))
            store.update(tx, A, LENGTHS, listOf(text("l2")), record("label" to text("abcd")), longer)
        }
        oracle(read(LENGTHS, text("l2"))?.get("label") == text("abcd")) {
            "der abgewiesene update änderte den Datensatz"
        }
    }

    /** Der Schreibaufruf endet mit einer Ausnahme, die keine [RecordViolation] ist (SPEC-446 Nr. 3 h)). */
    private fun RecordStoreSubject.expectRejected(what: String, call: (Transaction) -> Unit) {
        val failure = runCatching { unitOfWork.execute(TransactionScope.Tenant(A), call) }.exceptionOrNull()
        oracle(failure != null) { "$what: kein Fehler" }
        oracle(failure !is RecordViolation) { "$what: RecordViolation statt eines Programmfehlers" }
    }

    // --- PERS-CT-10 ---------------------------------------------------------------------------------------------

    /**
     * `PERS-CT-10`, Probetabellen: Schlüssel aus zwei Spalten, Ordnung und Grenzen von `uuid` und `datetime`, Schlüssel
     * allein aus `tenant_id`.
     */
    fun orders(subject: RecordStoreSubject) {
        composite(subject)
        uuids(subject)
        datetimes(subject)
        tenantKey(subject)
    }

    private fun part(part: String, seq: Long, note: String? = null) =
        record("part" to text(part), "seq" to TypedValue.Integer(seq), "note" to note?.let(::text))

    private fun composite(subject: RecordStoreSubject) = with(subject) {
        put(A, COMPOSITE, part("a", 10), part("a", 2, "zwei"), part("a", 1), part("B", 7))
        fun keys(query: RecordQuery) = page(A, query, COMPOSITE).records.map {
            (it.fields["part"] as TypedValue.Text).value + (it.fields["seq"] as TypedValue.Integer).value
        }
        fun expect(query: RecordQuery, expected: List<String>, what: String) {
            val found = keys(query)
            oracle(found == expected) { "$COMPOSITE $what: $found, erwartet $expected" }
        }
        val all = listOf("B7", "a1", "a2", "a10")
        expect(RecordQuery(limit = 10), all, "nach Schlüssel (text buchstabengenau, biginteger als Zahl)")
        expect(RecordQuery(equals = listOf(text("a")), limit = 10), all.drop(1), "equals auf die erste Spalte")
        val from = Bound(TypedValue.Integer(2), true)
        expect(RecordQuery(equals = listOf(text("a")), from = from, limit = 10), listOf("a2", "a10"), "from 2")
        val one = RecordQuery(equals = listOf(text("a")), from = Bound(TypedValue.Integer(1), false), limit = 1)
        val next = page(A, one, COMPOSITE)
        expect(one, listOf("a2"), "erster Satz nach offener Untergrenze")
        oracle(next.next != null) { "$COMPOSITE: Fortsetzung nach a2 fehlt" }
        val last = one.copy(after = next.next)
        expect(last, listOf("a10"), "Fortsetzung des Präfixbereichs")
        oracle(page(A, last, COMPOSITE).next == null) { "$COMPOSITE: weitere Seite nach a10" }
        val noMatch = one.copy(from = Bound(TypedValue.Integer(10), false))
        expect(noMatch, emptyList(), "leerer Präfixbereich")
        oracle(page(A, noMatch, COMPOSITE).next == null) { "$COMPOSITE: Fortsetzung eines leeren Bereichs" }
        val to = Bound(TypedValue.Integer(10), false)
        expect(RecordQuery(equals = listOf(text("a")), to = to, limit = 10), listOf("a1", "a2"), "to 10 ausschließlich")
        expect(RecordQuery(descending = true, limit = 10), all.reversed(), "absteigend")
        val first = page(A, RecordQuery(limit = 3), COMPOSITE)
        val second = keys(RecordQuery(limit = 3, after = first.next))
        oracle(second == listOf("a10")) { "$COMPOSITE: Seite hinter dem next $second" }
        oracle(read(COMPOSITE, text("a"), TypedValue.Integer(2))?.get("note") == text("zwei")) {
            "$COMPOSITE: get auf (a, 2) trifft nicht"
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.insertIfAbsent(tx, A, COMPOSITE, part("a", 2, "neu"))) {
                "insertIfAbsent auf (a, 2) ist true"
            }
            oracle(store.insertIfAbsent(tx, A, COMPOSITE, part("a", 3))) { "insertIfAbsent auf (a, 3) ist false" }
        }
        oracle(count(A, RecordQuery(equals = listOf(text("a")), limit = 10), COMPOSITE) == 4L) {
            "$COMPOSITE: count auf part a zählt nicht 4"
        }
    }

    /** Fünf UUIDs aufsteigend als vorzeichenlose Folge der 16 Bytes. */
    private val UUID_ORDER = listOf(
        "00000000-0000-0000-7f00-000000000000", "00000000-0000-0000-8000-000000000000",
        "7f000000-0000-0000-0000-000000000000", "80000000-0000-0000-0000-000000000000",
        "ff000000-0000-0000-0000-000000000000",
    ).map { RecordValue.Uuid(UUID.fromString(it)) }

    private fun uuids(subject: RecordStoreSubject) = with(subject) {
        val notes = UUID_ORDER.indices.map { "u$it" }
        val shuffled = listOf(3, 0, 4, 1, 2).map { record("id" to UUID_ORDER[it], "note" to text(notes[it])) }
        put(A, UUIDS, *shuffled.toTypedArray())
        fun expect(query: RecordQuery, expected: List<String>, what: String) {
            val found = select(UUIDS, query, "note").map { (it as TypedValue.Text).value }
            oracle(found == expected) { "$UUIDS $what: $found, erwartet $expected" }
        }
        expect(RecordQuery(limit = 10), notes, "nach Schlüssel (Bytes ohne Vorzeichen)")
        expect(RecordQuery(descending = true, limit = 10), notes.reversed(), "absteigend")
        expect(RecordQuery(from = Bound(UUID_ORDER[2], false), limit = 10), notes.drop(3), "from u2 ausschließlich")
        expect(RecordQuery(to = Bound(UUID_ORDER[1], true), limit = 10), notes.take(2), "to u1 einschließlich")
        val first = page(A, RecordQuery(limit = 2), UUIDS)
        val second = select(UUIDS, RecordQuery(limit = 2, after = first.next), "note")
        oracle(second == listOf(text("u2"), text("u3"))) { "$UUIDS: Seite hinter dem next $second" }
    }

    private val EPOCH = Instant.parse("2030-01-01T00:00:00Z")

    private fun at(nanos: Long) = RecordValue.DateTime(EPOCH.plusNanos(nanos))

    private fun datetimes(subject: RecordStoreSubject) = with(subject) {
        put(
            A, DATETIMES,
            record("id" to text("e1"), "at" to at(1_500)), record("id" to text("e2"), "at" to at(1_000)),
            record("id" to text("e3"), "at" to at(2_000)), record("id" to text("e4")),
            record("id" to text("e5"), "at" to at(999)),
        )
        oracle(read(DATETIMES, text("e1"))?.get("at") == at(1_000)) { "datetime kürzt 1500 ns nicht auf 1 µs" }
        oracle(read(DATETIMES, text("e5"))?.get("at") == at(0)) { "datetime kürzt 999 ns nicht auf 0 µs, es rundet" }
        fun expect(query: RecordQuery, expected: List<String>, what: String) {
            val found = page(A, query, DATETIMES).records.map { (it.fields["id"] as TypedValue.Text).value }
            oracle(found == expected) { "$DATETIMES $what: $found, erwartet $expected" }
        }
        fun index(vararg equals: RecordValue, from: Bound? = null, to: Bound? = null) =
            RecordQuery(AT_INDEX, equals.toList(), from, to, limit = 10)
        expect(index(), listOf("e5", "e1", "e2", "e3", "e4"), "nach Mikrosekunden, Gleichstand nach Schlüssel")
        expect(index(at(1_700)), listOf("e1", "e2"), "equals auf dieselbe Mikrosekunde")
        expect(index(from = Bound(at(1_900), true)), listOf("e1", "e2", "e3"), "from in derselben Mikrosekunde")
        expect(index(to = Bound(at(1_000), false)), listOf("e5"), "to 1 µs ausschließlich")
    }

    private fun revision(value: Long, note: String? = null) =
        record("revision" to TypedValue.Integer(value), "note" to note?.let(::text))

    private fun revisionOnly(value: Long) = record("revision" to TypedValue.Integer(value))

    private fun RecordStoreSubject.single(tenantId: TenantId) =
        unitOfWork.read(tenantId) { tx -> store.get(tx, tenantId, SINGLE, emptyList(), LockMode.NONE) }.set()

    private fun RecordStoreSubject.singles(tenantId: TenantId) =
        page(tenantId, RecordQuery(limit = 10), SINGLE).let { found -> found.records.map { it.set() } to found.next }

    /**
     * Schlüssel allein aus `tenant_id` (SPEC-446 Nr. 3 b)): `get`, `update` und `delete` mit leerem Schlüssel treffen
     * den Satz des eigenen Mandanten; ein zweiter Satz desselben Mandanten ist eine [RecordViolation] des
     * Primärschlüssels ohne Wirkung, `insertIfAbsent` ist `false`; `find` ohne Index und `count` liefern genau diesen
     * Satz; ohne eigenen Satz liest A nichts, obwohl B einen hat; `eraseTenant` von A lässt den Satz von B stehen.
     */
    private fun tenantKey(subject: RecordStoreSubject) = with(subject) {
        put(A, SINGLE, revision(1, "a"))
        put(B, SINGLE, revision(7, "b"))
        val first = revision(1, "a").set()
        oracle(single(A) == first) { "$SINGLE: get mit leerem Schlüssel liest ${single(A)}, erwartet $first" }
        oracle(singles(A) == (listOf(first) to null)) { "$SINGLE: find ohne Index liefert ${singles(A)}" }
        oracle(count(A, RecordQuery(limit = 10), SINGLE) == 1L) { "$SINGLE: count zählt nicht 1" }
        expectViolation("zweiter Satz desselben Mandanten", SINGLE, PRIMARY_KEY_CONSTRAINT) { tx ->
            store.insert(tx, A, SINGLE, revision(2, "zwei"))
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.insertIfAbsent(tx, A, SINGLE, revision(3))) { "$SINGLE: insertIfAbsent auf belegt ist true" }
        }
        oracle(single(A) == first) { "$SINGLE: der abgewiesene zweite Satz änderte den ersten: ${single(A)}" }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.update(tx, A, SINGLE, emptyList(), revisionOnly(9), revisionOnly(2))) {
                "$SINGLE: update mit veraltetem expected ist true"
            }
            oracle(store.update(tx, A, SINGLE, emptyList(), revisionOnly(1), revisionOnly(2))) {
                "$SINGLE: update mit passendem expected ist false"
            }
        }
        oracle(single(A) == revision(2, "a").set()) { "$SINGLE: update ergibt ${single(A)}" }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.delete(tx, A, SINGLE, emptyList(), revisionOnly(2))) { "$SINGLE: delete ist false" }
        }
        oracle(single(A) == null) { "$SINGLE: get ohne Satz von A liest ${single(A)}" }
        oracle(singles(A) == (emptyList<Map<String, RecordValue?>>() to null)) {
            "$SINGLE: find ohne Satz von A liefert ${singles(A)}"
        }
        oracle(count(A, RecordQuery(limit = 10), SINGLE) == 0L) { "$SINGLE: count ohne Satz von A ist nicht 0" }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.insertIfAbsent(tx, A, SINGLE, revision(4))) { "$SINGLE: insertIfAbsent ohne Satz ist false" }
        }
        oracle(single(A) == revision(4).set()) { "$SINGLE: insertIfAbsent legte ${single(A)} an" }
        do {
            val removed = unitOfWork.read(A) { tx -> store.eraseTenant(tx, A, ERASE_LIMIT) }
        } while (removed > 0)
        oracle(single(A) == null) { "$SINGLE: eraseTenant von A ließ ${single(A)} stehen" }
        oracle(single(B) == revision(7, "b").set()) { "$SINGLE: der Satz von B ist ${single(B)}" }
    }

    private const val ERASE_LIMIT = 100

    // --- PERS-CT-14 ---------------------------------------------------------------------------------------------

    /** `PERS-CT-14`, `uuid`: dieselbe UUID in beiden Schreibweisen ist derselbe Schlüssel (SPEC-446 Nr. 3 j)). */
    fun uuidIsOneKey(subject: RecordStoreSubject, upper: String) = with(subject) {
        put(A, UUIDS, record("id" to RecordValue.Uuid(UUID.fromString(upper)), "note" to text("gross")))
        val lower = RecordValue.Uuid(UUID.fromString(upper.lowercase()))
        oracle(read(UUIDS, lower)?.get("note") == text("gross")) { "get in Kleinschreibung trifft die UUID nicht" }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.insertIfAbsent(tx, A, UUIDS, record("id" to lower, "note" to text("klein")))) {
                "insertIfAbsent in Kleinschreibung auf eine belegte UUID ist true"
            }
        }
        val found = select(UUIDS, RecordQuery(equals = listOf(lower), limit = 10), "note")
        oracle(found == listOf(text("gross"))) { "equals auf die UUID in Kleinschreibung trifft $found" }
    }
}
