package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/** Die Isolationsfälle `ISO-01` bis `ISO-04` von `RecordStore` (SPEC-304 Nr. 1). */
internal object RecordStoreIsolation {
    private fun key(id: String) = listOf<TypedValue>(recText(id))

    private fun at(value: Long, inclusive: Boolean) = Bound(TypedValue.Integer(value), inclusive)

    /** `ISO-01`: Dieselbe Kennung in A und B, Lesen unter A; weder Anzahl noch Cursor verraten B. */
    fun readsStayInTheTenant(subject: RecordStoreSubject) = with(subject) {
        insert(A, recRecord("shared", "g1", 1, "aus A"))
        insert(B, recRecord("shared", "g1", 1, "aus B"), recRecord("only-b", "g1", 2, "nur B"))
        insert(B, recRecord("more-b", "g1", 3), recRecord("most-b", "g1", 4))
        oracle(getRecord(A, "shared") == recRecord("shared", "g1", 1, "aus A").set()) {
            "unter A erscheint nicht der Datensatz von A"
        }
        oracle(getRecord(A, "only-b") == null) { "die Kennung nur in B ist unter A nicht wie nicht vorhanden" }
        val locked = unitOfWork.read(A) { tx -> store.get(tx, A, table.name, key("only-b"), LockMode.SHARED) }
        oracle(locked == null) { "get mit Sperre unter A liefert die Kennung nur in B" }
        val counted = count(A, index("g1"))
        oracle(counted == 1L) { "count unter A zählt $counted statt 1 (B trägt vier Datensätze der Gruppe)" }
        val page = page(A, index("g1", limit = 1))
        oracle(idsOf(page) == listOf("shared") && page.next == null) {
            "find unter A mit limit 1 nennt ${idsOf(page)} und next ${page.next}; ein Datensatz von B bestimmt next"
        }
        val pageInB = page(B, index("g1", limit = 2))
        oracle(idsOf(pageInB) == listOf("shared", "only-b") && pageInB.next != null) {
            "find unter B nennt ${idsOf(pageInB)}"
        }
    }

    /** `ISO-02`: Gleichheitsauswahl, Grenzen, Ordnung, Seiten und `count` mit demselben Wert in A und B. */
    fun selectionStaysInTheTenant(subject: RecordStoreSubject) = with(subject) {
        insert(A, recRecord("a1", "g1", 1), recRecord("dup", "g1", 2))
        insert(B, recRecord("b1", "g1", 1), recRecord("dup", "g1", 2))
        insert(B, recRecord("b2", "g1", 3), recRecord("b0", "g1", 0))
        fun expectIds(query: io.github.pt9912.openiam.blf.api.RecordQuery, expected: List<String>, what: String) {
            val found = find(A, query)
            oracle(found == expected) { "$what unter A: $found, erwartet $expected" }
        }
        expectIds(index("g1"), listOf("a1", "dup"), "equals g1")
        expectIds(index(), listOf("a1", "dup"), "ohne equals")
        expectIds(primary("b1"), emptyList(), "Primärschlüssel auf die Kennung nur in B")
        expectIds(index("g1", from = at(2, true)), listOf("dup"), "from 2")
        expectIds(index("g1", to = at(1, true)), listOf("a1"), "to 1")
        expectIds(index("g1", descending = true), listOf("dup", "a1"), "absteigend")
        expectIds(primary(descending = true), listOf("dup", "a1"), "Primärschlüssel absteigend")
        val first = page(A, index("g1", limit = 1))
        val second = page(A, index("g1", limit = 1, after = first.next))
        val paged = idsOf(first) == listOf("a1") && idsOf(second) == listOf("dup")
        oracle(paged && first.next != null && second.next == null) {
            "Seiten unter A: ${idsOf(first)}, ${idsOf(second)}, next ${second.next}"
        }
        oracle(count(A, index("g1")) == 2L) { "count equals g1 unter A zählt ${count(A, index("g1"))}" }
        oracle(count(A, index("g1", from = at(1, false))) == 1L) { "count mit from unter A zählt andere als die von A" }
        oracle(count(A, primary("b1")) == 0L) { "count auf die Kennung nur in B zählt den Datensatz von B" }
        oracle(count(A, index()) == 2L) { "count ohne equals unter A zählt ${count(A, index())}" }
    }

    /**
     * `ISO-03`: `update`, `delete`, `insertIfAbsent` und `eraseTenant` unter A mit einer Kennung, die nur B trägt, und
     * mit einer Kennung in A und B; B bleibt unverändert.
     */
    fun changesStayInTheTenant(subject: RecordStoreSubject) = with(subject) {
        val onlyB = recRecord("only-b", "g1", 1, "nur B")
        val sharedB = recRecord("shared", "g1", 2, "gemeinsam B")
        insert(B, onlyB, sharedB)
        insert(A, recRecord("shared", "g1", 2, "gemeinsam A"))
        unitOfWork.inTenant(A) { tx ->
            val changed = store.update(tx, A, table.name, key("only-b"), recNote("nur B"), recNote("von A"))
            oracle(!changed) { "update unter A änderte einen Datensatz aus B" }
            oracle(!store.delete(tx, A, table.name, key("only-b"), recNote("nur B"))) { "delete unter A entfernte B" }
        }
        oracle(getRecord(B, "only-b") == onlyB.set()) { "B ist nach update und delete unter A verändert" }
        oracle(getRecord(A, "only-b") == null) { "unter A entstand ein Datensatz mit dem Schlüssel aus B" }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.delete(tx, A, table.name, key("shared"), recNote("gemeinsam A"))) { "delete in A ist false" }
        }
        oracle(getRecord(A, "shared") == null && getRecord(B, "shared") == sharedB.set()) {
            "delete in A entfernte den Datensatz von B oder ließ den von A stehen"
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.insertIfAbsent(tx, A, table.name, recRecord("only-b", "g1", 7, "neu in A"))) {
                "insertIfAbsent in A auf eine Kennung, die nur B trägt, ist false"
            }
        }
        oracle(getRecord(A, "only-b")?.get("note") == recText("neu in A") && getRecord(B, "only-b") == onlyB.set()) {
            "insertIfAbsent in A legte den Datensatz nicht an oder änderte B"
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.eraseTenant(tx, A, LIMIT) == 1) { "eraseTenant von A nennt nicht 1" }
        }
        oracle(getRecord(B, "only-b") == onlyB.set() && getRecord(B, "shared") == sharedB.set()) {
            "eraseTenant von A änderte B"
        }
    }

    /**
     * `ISO-04`: Derselbe Primärschlüssel und derselbe Wert des eindeutigen Index in A und B sind zulässig, danach ein
     * zweites Mal in A eine [io.github.pt9912.openiam.blf.api.RecordViolation] ohne Hinweis auf B.
     */
    fun keysAreUniquePerTenant(subject: RecordStoreSubject) = with(subject) {
        insert(A, recRecord("dup", "g1", 1, "aus A", "c1"))
        insert(B, recRecord("dup", "g1", 1, "aus B", "c1"), recRecord("only-b", "g1", 2, "nur B", "cb"))
        oracle(getRecord(A, "dup")?.get("note") == recText("aus A")) {
            "der Schlüssel in A ist nach dem Anlegen in B verändert"
        }
        oracle(getRecord(B, "dup")?.get("note") == recText("aus B")) { "der Schlüssel in B fehlt" }
        val hints = listOf(B.value, "aus B", "nur B")
        expectViolation("zweiter Wert des eindeutigen Index in A", table.name, table.uniqueIndexName, hints) { tx ->
            store.insert(tx, A, table.name, recRecord("other", "g1", 3, code = "c1"))
        }
        expectViolation("zweiter Primärschlüssel in A", table.name, PRIMARY_KEY_CONSTRAINT, hints) { tx ->
            store.insert(tx, A, table.name, recRecord("dup", "g2", 4, code = "c4"))
        }
        expectViolation("insertIfAbsent mit dem Wert des Index in A", table.name, table.uniqueIndexName, hints) { tx ->
            store.insertIfAbsent(tx, A, table.name, recRecord("other", "g1", 3, code = "c1"))
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.insertIfAbsent(tx, A, table.name, recRecord("ia-a", code = "cb"))) {
                "insertIfAbsent in A mit einem Wert des Index, den nur B trägt, ist false"
            }
        }
        oracle(getRecord(A, "other") == null && getRecord(A, "ia-a") != null) {
            "ein abgewiesener Datensatz entstand in A"
        }
        oracle(getRecord(B, "only-b")?.get("code") == recText("cb")) { "B ist nach den Verletzungen in A verändert" }
    }

    private const val LIMIT = 100
}
