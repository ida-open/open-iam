package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/** Der Fall `PERS-CT-10` von `RecordStore` (SPEC-441 Nr. 9, SPEC-446 Nr. 3 f) und i)). */
internal object RecordStoreQueries {
    private val ASCENDING = listOf("d1", "d2", "d3", "d4", "r2", "r3", "r8", "r1", "r4", "r5", "r7", "r6")
    private val BY_KEY = listOf("d1", "d2", "d3", "d4", "r1", "r2", "r3", "r4", "r5", "r6", "r7", "r8")

    private fun at(value: Long, inclusive: Boolean) = Bound(TypedValue.Integer(value), inclusive)

    private fun text(value: String, inclusive: Boolean) = Bound(recText(value), inclusive)

    /**
     * `PERS-CT-10`: `find` über Primärschlüssel und Index mit `equals`, Grenzen, fehlenden Werten, `descending` und
     * Seiten zu einem Datensatz; `count`; `eraseTenant` von A mit Verweisen zwischen Tabellen, B bleibt unverändert,
     * danach `eraseTenant` von B; danach Schlüssel aus zwei Spalten, Ordnung je Typ und Schlüssel allein aus
     * `tenant_id` über die Probetabellen ([RecordStoreProbes.orders]).
     */
    fun orderBoundsPagesCountAndErase(subject: RecordStoreSubject) {
        insertData(subject)
        order(subject)
        bounds(subject)
        descending(subject)
        pages(subject)
        counts(subject)
        countsTakeNoLock(subject)
        erase(subject)
        RecordStoreProbes.orders(subject)
    }

    /**
     * Zwölf Datensätze in A: `r1` bis `r8` mit Werten in `grp` und `rank` und fehlenden Werten, `r3` und `r8` mit
     * gleichem `(grp, rank)`, und `d1` bis `d4` in der Gruppe `d`, alle mit `rank`, zwei davon mit gleichem Wert.
     */
    private fun insertData(subject: RecordStoreSubject) = with(subject) {
        insert(
            A,
            recRecord("r1", "g1", 3), recRecord("r2", "g1", 1), recRecord("r3", "g1", 2), recRecord("r4", "g1"),
            recRecord("r5", "g2", 1), recRecord("r6"), recRecord("r7", rank = 5), recRecord("r8", "g1", 2),
            recRecord("d1", "d", 1), recRecord("d2", "d", 2), recRecord("d3", "d", 2), recRecord("d4", "d", 3),
        )
    }

    private fun RecordStoreSubject.expectIds(query: RecordQuery, expected: List<String>, what: String) {
        val found = find(A, query)
        oracle(found == expected) { "$what: $found, erwartet $expected" }
    }

    /** Reihenfolge nach Index und Primärschlüssel, `equals`, `limit`, fehlende Werte zuletzt. */
    private fun order(subject: RecordStoreSubject) = with(subject) {
        expectIds(primary(), BY_KEY, "Primärschlüssel ohne equals")
        expectIds(primary("r3"), listOf("r3"), "Primärschlüssel mit equals auf r3")
        expectIds(index("g1"), listOf("r2", "r3", "r8", "r1", "r4"), "equals g1 (fehlende Werte zuletzt)")
        expectIds(index("g1", limit = 2), listOf("r2", "r3"), "equals g1 mit limit 2")
        expectIds(index(null), listOf("r7", "r6"), "equals ohne Wert")
        expectIds(index(), ASCENDING, "ohne equals (fehlende Werte zuletzt)")
        expectIds(index("g1", to = at(2, true)), listOf("r2", "r3", "r8"), "to 2 einschließlich")
        expectIds(index("g1", to = at(2, false)), listOf("r2"), "to 2 ausschließlich")
        val untilG1 = index(to = text("g1", true))
        expectIds(untilG1, listOf("d1", "d2", "d3", "d4", "r2", "r3", "r8", "r1", "r4"), "to g1 schließt ohne Wert aus")
        expectIds(index("none"), emptyList(), "equals ohne Treffer")
        expectIds(twoColumns("g1", null), listOf("r4"), "equals g1 und ohne rank")
        expectIds(twoColumns("g1", 2), listOf("r3", "r8"), "equals g1 und rank 2")
        expectIds(twoColumns(null, null), listOf("r6"), "equals ohne grp und ohne rank")
    }

    /** `equals` über beide Spalten des Index `(grp, rank)`; ein `null` nennt einen fehlenden Wert. */
    private fun RecordStoreSubject.twoColumns(grp: String?, rank: Long?) = RecordQuery(
        table.indexName, listOf(grp?.let(::recText), rank?.let { TypedValue.Integer(it) }), limit = 100,
    )

    /** `from` und `to` mit und ohne Gleichheit, ohne `equals`, ein fehlender Wert liegt außerhalb. */
    private fun bounds(subject: RecordStoreSubject) = with(subject) {
        expectIds(index("g1", from = at(2, true)), listOf("r3", "r8", "r1"), "from 2 einschließlich")
        expectIds(index("g1", from = at(2, false)), listOf("r1"), "from 2 ausschließlich")
        expectIds(index("g1", from = at(2, true), to = at(2, true)), listOf("r3", "r8"), "from 2 bis 2")
        expectIds(index("g1", from = at(1, false), to = at(3, false)), listOf("r3", "r8"), "von 1 bis 3 ausschließlich")
        val fromG1 = listOf("r2", "r3", "r8", "r1", "r4", "r5")
        expectIds(index(from = text("g1", true)), fromG1, "from g1 einschließlich, ohne Wert ausgeschlossen")
        expectIds(index(from = text("g1", false)), listOf("r5"), "from g1 ausschließlich")
        expectIds(
            index(from = text("d", true), to = text("d", true)), listOf("d1", "d2", "d3", "d4"), "von d bis d",
        )
    }

    /** `descending` kehrt die Ordnung um, auch bei Gleichstand der Spalten vor dem Primärschlüssel; mit `limit`. */
    private fun descending(subject: RecordStoreSubject) = with(subject) {
        expectIds(index("d", descending = true), listOf("d4", "d3", "d2", "d1"), "equals d absteigend")
        expectIds(index("d", descending = true, limit = 2), listOf("d4", "d3"), "equals d absteigend mit limit 2")
        expectIds(primary(descending = true), BY_KEY.reversed(), "Primärschlüssel absteigend")
        val tie = RecordQuery(
            subject.table.indexName, listOf(recText("g1"), TypedValue.Integer(2)), descending = true, limit = 100,
        )
        expectIds(tie, listOf("r8", "r3"), "equals g1 und 2 absteigend (Gleichstand nach dem Primärschlüssel)")
        val ascending = tie.copy(descending = false)
        expectIds(ascending, listOf("r3", "r8"), "equals g1 und 2 aufsteigend")
    }

    private fun RecordStoreSubject.expectPages(
        query: RecordQuery,
        expected: List<List<String>>,
        what: String,
    ) {
        val pages = pages(A, query)
        val ids = pages.map { idsOf(it) }
        oracle(ids == expected) { "$what: Seiten $ids, erwartet $expected" }
        oracle(pages.dropLast(1).all { it.next != null } && pages.last().next == null) {
            "$what: next steht nicht genau dann, wenn weitere Datensätze folgen"
        }
    }

    /** Seiten über `after` und `next`: jeder Datensatz genau einmal, `next` genau dann, wenn weitere folgen. */
    private fun pages(subject: RecordStoreSubject) = with(subject) {
        val all = ASCENDING
        expectPages(index(limit = 5), listOf(all.take(5), all.subList(5, 10), all.drop(10)), "Index, limit 5")
        expectPages(index(limit = 6), listOf(all.take(6), all.drop(6)), "Index, limit 6 (zwei volle Seiten)")
        expectPages(index(limit = 11), listOf(all.take(11), all.drop(11)), "Index, limit 11")
        expectPages(index(limit = 12), listOf(all), "Index, limit 12 (genau die Zahl der Datensätze)")
        expectPages(index(limit = 13), listOf(all), "Index, limit 13")
        expectPages(index("none"), listOf(emptyList()), "Index ohne Treffer")
        val byKey = listOf(BY_KEY.take(5), BY_KEY.subList(5, 10), BY_KEY.drop(10))
        expectPages(primary(limit = 5), byKey, "Primärschlüssel")
        val descendingPages = listOf(listOf("d4", "d3"), listOf("d2", "d1"))
        expectPages(index("d", descending = true, limit = 2), descendingPages, "absteigend")
        val reversed = BY_KEY.reversed()
        expectPages(
            primary(descending = true, limit = 5), listOf(reversed.take(5), reversed.subList(5, 10), reversed.drop(10)),
            "Primärschlüssel absteigend",
        )
        val first = page(A, index("g1", limit = 2))
        val next = page(A, index("g1", limit = 2, after = first.next))
        oracle(idsOf(next) == listOf("r8", "r1") && idsOf(first) == listOf("r2", "r3")) {
            "after liefert nicht die Seite hinter dem next: ${idsOf(first)}, ${idsOf(next)}"
        }
        val resized = page(A, index("g1", limit = 3, after = first.next))
        oracle(idsOf(resized) == listOf("r8", "r1", "r4")) { "after mit anderem limit liefert ${idsOf(resized)}" }
    }

    /** `count` zählt ohne `after`, `limit`, `descending` und `lock`; Gleichheit, Grenzen und fehlende Werte zählen. */
    private fun counts(subject: RecordStoreSubject) = with(subject) {
        fun expectCount(query: RecordQuery, expected: Long, what: String) {
            val counted = count(A, query)
            oracle(counted == expected) { "count $what: $counted, erwartet $expected" }
        }
        expectCount(index("g1"), 5, "equals g1")
        expectCount(index(), 12, "ohne equals")
        expectCount(index(null), 2, "equals ohne Wert")
        expectCount(index("none"), 0, "ohne Treffer")
        expectCount(primary("r3"), 1, "Primärschlüssel r3")
        expectCount(twoColumns("g1", null), 1, "equals g1 und ohne rank")
        expectCount(twoColumns("g1", 2), 2, "equals g1 und rank 2")
        expectCount(twoColumns(null, null), 1, "equals ohne grp und ohne rank")
        expectCount(index("g1", from = at(2, true)), 3, "from 2 einschließlich")
        expectCount(index("g1", to = at(2, false)), 1, "to 2 ausschließlich")
        expectCount(index("g1", from = at(2, true), to = at(2, true)), 2, "von 2 bis 2")
        expectCount(index(from = text("g1", true)), 6, "from g1, ohne Wert ausgeschlossen")
        val behind = page(A, index("g1", limit = 2)).next
        val shaped = index("g1", descending = true, after = behind, limit = 1)
        expectCount(shaped, 5, "mit after, limit 1 und descending")
        expectCount(shaped.copy(lock = LockMode.EXCLUSIVE), 5, "mit lock")
    }

    /** `count` mit `lock` sperrt nichts: Eine zweite Transaktion erhält den gezählten Datensatz ohne Warten. */
    private fun countsTakeNoLock(subject: RecordStoreSubject) = with(subject) {
        val held = Signal(timing)
        val finish = Signal(timing.holding())
        val holder = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                val query = index("g1", lock = LockMode.EXCLUSIVE)
                oracle(store.count(tx, A, table.name, query) == 5L) { "count mit lock zählt nicht 5" }
                held.release()
                finish.await()
            }
        }
        try {
            held.await()
            val other = Background(timing) {
                unitOfWork.inTenant(A) { tx ->
                    store.get(tx, A, table.name, listOf(recText("r2")), LockMode.EXCLUSIVE)
                    store.find(tx, A, table.name, index("g1", lock = LockMode.EXCLUSIVE))
                }
            }
            oracle(other.outcomeWhileHeld("count mit lock hält den gezählten Datensatz auf").isSuccess) {
                "get auf einen Datensatz, den count mit lock zählte, endete mit einem Fehler"
            }
        } finally {
            finish.release()
        }
        holder.result()
    }

    private fun RecordStoreSubject.remaining(tenantId: TenantId): Pair<Long, Long> =
        count(tenantId, primary(), table.name).let { parents ->
            parents to count(tenantId, primary(), table.childName)
        }

    /**
     * Alle Datensätze eines Mandanten in beiden Tabellen: `eraseTenant` nennt allein, was es entfernte. A wird mit
     * `limit` 4 über dem Bestand geleert, ab einem Bestand von 4 mit `limit` gleich dem Bestand, leer mit 1; B bleibt
     * dabei unverändert und wird danach mit `limit` 4 über seinem Bestand von 3 geleert.
     */
    private fun erase(subject: RecordStoreSubject) = with(subject) {
        insertChildren(A, recChild("k1", "r1"), recChild("k2", "r1"), recChild("k3", "r2"))
        insert(B, recRecord("r1", "g1", 1, "aus B"), recRecord("r2", "g1", 2, "aus B"))
        insertChildren(B, recChild("k1", "r1"))
        oracle(remaining(A) == (12L to 3L)) { "Aufbau von eraseTenant: ${remaining(A)}" }
        val removed = eraseAll(A) { stock -> stock.coerceIn(1L, LIMIT.toLong()).toInt() }
        oracle(remaining(A) == (0L to 0L)) { "eraseTenant ließ Datensätze von A stehen: ${remaining(A)}" }
        oracle(removed == 15L) { "eraseTenant entfernte $removed statt 15 Datensätze" }
        oracle(remaining(B) == (2L to 1L)) { "eraseTenant von A änderte B: ${remaining(B)}" }
        oracle(getRecord(B, "r1") == recRecord("r1", "g1", 1, "aus B").set()) {
            "eraseTenant von A änderte einen Datensatz von B"
        }
        val removedB = eraseAll(B) { LIMIT }
        oracle(remaining(B) == (0L to 0L) && removedB == 3L) {
            "eraseTenant von B mit limit über dem Bestand: ${remaining(B)} übrig, $removedB entfernt"
        }
    }

    /**
     * Ruft `eraseTenant` für [tenantId], bis ein Aufruf nichts entfernt; [limitFor] wählt `limit` aus dem Bestand vor
     * dem Aufruf. Je Aufruf: höchstens `limit` entfernt, die genannte Zahl ist die entfernte, kein Verweis ohne Ziel.
     */
    private fun RecordStoreSubject.eraseAll(tenantId: TenantId, limitFor: (Long) -> Int): Long {
        var removed = 0L
        for (attempt in 1..CALLS) {
            val before = remaining(tenantId)
            val limit = limitFor(before.first + before.second)
            val reported = unitOfWork.read(tenantId) { tx -> store.eraseTenant(tx, tenantId, limit) }
            val after = remaining(tenantId)
            val gone = before.first + before.second - after.first - after.second
            oracle(gone in 0..limit) { "eraseTenant entfernte $gone Datensätze bei limit $limit" }
            oracle(reported.toLong() == gone) { "eraseTenant nennt $reported, entfernt sind $gone" }
            val orphans = find(tenantId, primary(), table.childName).filter { child ->
                val parent = getRecord(tenantId, child, table.childName)?.get("parent") as TypedValue.Text
                getRecord(tenantId, parent.value) == null
            }
            oracle(orphans.isEmpty()) { "eraseTenant entfernte Datensätze, auf die $orphans noch verweisen" }
            removed += gone
            if (gone == 0L) break
        }
        return removed
    }

    private const val LIMIT = 4
    private const val CALLS = 20
}
