package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Tabelle der Fälle von `RecordStore`, die der Aufrufer in seiner Datenhaltung deklariert hat (SPEC-446 Nr. 2,
 * Nr. 3 h)):
 * [name] mit `tenant_id` und den Spalten `id` (`TEXT`, Primärschlüssel nach `tenant_id`), `grp` (`TEXT`, ohne
 * `required`), `rank` (`BIGINTEGER`, ohne `required`) und `note` (`TEXT`, ohne `required`), dazu der Index [indexName]
 * ohne Eindeutigkeit über `(grp, rank)`.
 */
data class RecordContractTable(val name: String, val indexName: String)

/**
 * Aufbau der Fälle von `RecordStore`: die `UnitOfWork`, der Speicher und die Tabelle. Den Zustand stellt jeder Fall
 * über `insert` her und liest ihn über `get` und `find`; der Aufrufer legt die Mandanten [ContractTenants.A] und
 * [ContractTenants.B] an.
 */
class RecordStoreSubject(
    val unitOfWork: UnitOfWork,
    val store: RecordStore,
    val table: RecordContractTable,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `RecordStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9, SPEC-446 Nr. 3 und SPEC-304 Nr. 1. */
object RecordStoreContract {
    const val PORT_ID = "record-store"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RecordStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-09", ::compareAndSetAndLocks).partial(
            "ohne delete, insertIfAbsent und RecordViolation (nicht im Port)",
        ),
        ContractCase("PERS-CT-10", ::queriesOrderTheRecords).partial(
            "ohne from, after, descending, Seiten, count und eraseTenant (nicht im Port)",
        ),
        ContractCase("PERS-CT-14", ::textIsCaseSensitive).partial(
            "ohne insertIfAbsent und den Typ uuid (nicht im Port)",
        ),
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-02", ::selectionStaysInTheTenant),
        ContractCase("ISO-03", ::changesStayInTheTenant),
        ContractCase("ISO-04", ::keysAreUniquePerTenant).partial(
            "nur je Mandant einmal zulässig; ohne das zweite Mal in A als RecordViolation (nicht im Port)",
        ),
    )

    private fun text(value: String) = TypedValue.Text(value)

    private fun record(id: String, grp: String? = null, rank: Long? = null, note: String? = null) = Record(
        listOfNotNull(
            "id" to text(id),
            grp?.let { "grp" to text(it) },
            rank?.let { "rank" to TypedValue.Integer(it) },
            note?.let { "note" to text(it) },
        ).toMap(),
    )

    private fun note(value: String?) = Record(mapOf("note" to value?.let(::text)))

    /** Ein fehlender Wert gleicht einem `null` (SPEC-446 Nr. 3 e)); verglichen wird allein, was gesetzt ist. */
    private fun Record?.set() = this?.fields?.filterValues { it != null }

    private fun RecordStoreSubject.get(tenantId: TenantId, id: String) =
        unitOfWork.read(tenantId) { tx -> store.get(tx, tenantId, table.name, listOf(text(id)), LockMode.NONE) }.set()

    private fun RecordStoreSubject.find(tenantId: TenantId, query: RecordQuery): List<String> =
        unitOfWork.read(tenantId) { tx -> store.find(tx, tenantId, table.name, query).records }
            .map { (it.fields["id"] as TypedValue.Text).value }

    private fun RecordStoreSubject.insert(tenantId: TenantId, vararg records: Record) =
        unitOfWork.inTenant(tenantId) { tx -> records.forEach { store.insert(tx, tenantId, table.name, it) } }

    private fun RecordStoreSubject.index(vararg equals: String?, to: Bound? = null, limit: Int = 100) =
        RecordQuery(table.indexName, equals.map { value -> value?.let(::text) }, to, limit)

    /** Abbruch nach `insert` und nach `update` lässt den Zustand vor der Transaktion. */
    private fun abortKeepsNothing(subject: RecordStoreSubject) = with(subject) {
        val created = record("r1", "g1", 1, "eins")
        val change: (Transaction) -> Unit = { tx ->
            val updated = store.update(tx, A, table.name, listOf(text("r1")), note("eins"), note("zwei"))
            oracle(updated) { "update mit passendem expected ist false" }
        }
        val create: (Transaction) -> Unit = { tx -> store.insert(tx, A, table.name, created) }
        val scope = TransactionScope.Tenant(A)
        abortAfterEachWrite(unitOfWork, scope, listOf(create, change), PORT_ID) { get(A, "r1") == null }
        insert(A, created)
        oracle(get(A, "r1") == created.set()) { "der festgeschriebene Datensatz ist nicht unverändert sichtbar" }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx -> change(tx) }
        oracle(get(A, "r1") == created.set()) { "abgebrochenes update blieb sichtbar" }
    }

    private fun RecordStoreSubject.lockSubject(key: String, conflictAllowed: Boolean = true) = LockSubject(
        unitOfWork, A, timing, conflictAllowed, reentry = true,
        acquire = { tx, mode -> store.get(tx, A, table.name, listOf(text(key)), mode) },
        acquireOther = { tx, mode ->
            store.find(tx, A, table.name, RecordQuery(null, listOf(text(key)), null, 1, mode))
        },
    )

    /**
     * `update` mit abweichendem `expected`; Sperren: Schlüssel ohne Datensatz, Warten, Vorrang, Wiedereintritt
     * (Teil von `PERS-CT-09`: ohne `delete`, `insertIfAbsent` und `RecordViolation`, die der Port nicht trägt).
     */
    private fun compareAndSetAndLocks(subject: RecordStoreSubject) = with(subject) {
        val original = record("cas", "g1", null, "alt")
        insert(A, original)
        val key = listOf(text("cas"))
        unitOfWork.inTenant(A) { tx ->
            val stale = store.update(tx, A, table.name, key, note("anders"), note("neu"))
            oracle(!stale) { "update mit abweichendem expected ist true" }
        }
        oracle(get(A, "cas") == original.set()) { "update mit abweichendem expected änderte den Datensatz" }
        unitOfWork.inTenant(A) { tx ->
            val expected = Record(mapOf("note" to text("alt"), "rank" to null))
            val missing = store.update(tx, A, table.name, key, expected, note("neu"))
            oracle(missing) { "ein fehlender Wert in expected gleicht dem fehlenden nicht" }
        }
        oracle(get(A, "cas")?.get("note") == text("neu")) { "update mit passendem expected schrieb nicht" }
        unitOfWork.inTenant(A) { tx ->
            val absent = Record(mapOf("rank" to null))
            val created = store.update(tx, A, table.name, listOf(text("absent")), absent, note("angelegt"))
            oracle(!created) { "update auf einen Schlüssel ohne Datensatz ist true" }
        }
        oracle(get(A, "absent") == null) { "update legte einen Datensatz an" }
        lockWithoutRecord()
        val locks = lockSubject("cas")
        locks.sharedHoldsExclusive()
        locks.exclusiveHoldsShared()
        locks.exclusivePriority()
    }

    /** Zwei Transaktionen sperren denselben Schlüssel ohne Datensatz, die erste schreibt einen. */
    private fun RecordStoreSubject.lockWithoutRecord() {
        val acquired = Signal(timing)
        val finish = Signal(timing)
        val created = record("fresh", "g1", 1, "von der ersten")
        val key = listOf(text("fresh"))
        val first = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                oracle(store.get(tx, A, table.name, key, LockMode.EXCLUSIVE) == null) { "der Schlüssel ist belegt" }
                acquired.release()
                finish.await()
                store.insert(tx, A, table.name, created)
            }
        }
        try {
            acquired.await()
            var seen: Record? = null
            val second = Background(timing) { arrival ->
                unitOfWork.inTenant(A) { tx ->
                    arrival.reached()
                    seen = store.get(tx, A, table.name, key, LockMode.EXCLUSIVE)
                }
            }
            oracle(second.stillWaiting()) { "die zweite Sperre auf den Schlüssel ohne Datensatz wartet nicht" }
            finish.release()
            first.result()
            if (!second.isConflict()) {
                oracle(seen.set() == created.set()) {
                    "die zweite erhielt nach dem Commit der ersten den Datensatz nicht"
                }
            }
        } finally {
            finish.release()
        }
    }

    /**
     * `find` über Primärschlüssel und Index mit `equals`, `to`, `limit`, fehlenden Werten und der Ordnung (Teil von
     * `PERS-CT-10`: ohne `from`, `after`, `descending`, Seiten, `count` und `eraseTenant`, die der Port nicht trägt).
     */
    private fun queriesOrderTheRecords(subject: RecordStoreSubject) = with(subject) {
        insert(
            A,
            record("r1", "g1", 3), record("r2", "g1", 1), record("r3", "g1", 2), record("r4", "g1"),
            record("r5", "g2", 1), record("r6"), record("r7", rank = 5),
        )
        val primary = find(A, RecordQuery(null, emptyList(), null, 100))
        oracle(primary == listOf("r1", "r2", "r3", "r4", "r5", "r6", "r7")) { "Primärschlüssel ohne equals: $primary" }
        val one = find(A, RecordQuery(null, listOf(text("r3")), null, 100))
        oracle(one == listOf("r3")) { "Primärschlüssel mit equals auf r3: $one" }
        expectIndex(subject, index("g1"), listOf("r2", "r3", "r1", "r4"), "equals g1 (fehlende Werte zuletzt)")
        expectIndex(subject, index("g1", limit = 2), listOf("r2", "r3"), "equals g1 mit limit 2")
        val two = TypedValue.Integer(2)
        expectIndex(subject, index("g1", to = Bound(two, true)), listOf("r2", "r3"), "to 2 einschließlich")
        expectIndex(subject, index("g1", to = Bound(two, false)), listOf("r2"), "to 2 ausschließlich")
        expectIndex(subject, index(null), listOf("r7", "r6"), "equals ohne Wert")
        val all = listOf("r2", "r3", "r1", "r4", "r5", "r7", "r6")
        expectIndex(subject, index(), all, "ohne equals (fehlende Werte zuletzt)")
        val untilG1 = Bound(text("g1"), true)
        expectIndex(subject, index(to = untilG1), listOf("r2", "r3", "r1", "r4"), "to g1 schließt ohne Wert aus")
    }

    private fun expectIndex(subject: RecordStoreSubject, query: RecordQuery, expected: List<String>, what: String) {
        val found = subject.find(A, query)
        oracle(found == expected) { "Index $what: $found, erwartet $expected" }
    }

    /**
     * Zwei Schreibweisen derselben Zeichen sind zwei Datensätze, auch für Schlüssel, `equals` und Sperre (Teil von
     * `PERS-CT-14`: ohne `insertIfAbsent` und den Typ `uuid`, die der Port nicht trägt).
     */
    private fun textIsCaseSensitive(subject: RecordStoreSubject) = with(subject) {
        insert(A, record("Abc-1", "G", 1, "gross"), record("abc-1", "g", 1, "klein"))
        oracle(get(A, "Abc-1") == record("Abc-1", "G", 1, "gross").set()) { "get auf Abc-1 trifft nicht allein Abc-1" }
        oracle(get(A, "abc-1") == record("abc-1", "g", 1, "klein").set()) { "get auf abc-1 trifft nicht allein abc-1" }
        val byKey = find(A, RecordQuery(null, listOf(text("Abc-1")), null, 100))
        oracle(byKey == listOf("Abc-1")) { "equals auf den Schlüssel Abc-1 trifft $byKey" }
        expectIndex(subject, index("G"), listOf("Abc-1"), "equals G trifft allein G")
        val locks = lockSubject("Abc-1")
        val held = Signal(timing)
        val finish = Signal(timing)
        val holder = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                locks.acquire(tx, LockMode.EXCLUSIVE)
                held.release()
                finish.await()
            }
        }
        try {
            held.await()
            val other = Background(timing) {
                unitOfWork.inTenant(A) { tx -> store.get(tx, A, table.name, listOf(text("abc-1")), LockMode.EXCLUSIVE) }
            }
            oracle(other.outcomeWhileHeld("die Sperre auf Abc-1 hält abc-1 auf").isSuccess) {
                "get auf abc-1 endete mit einem Fehler"
            }
        } finally {
            finish.release()
        }
        holder.result()
    }

    /** Dieselbe Kennung in A und B; Lesen unter A. */
    private fun readsStayInTheTenant(subject: RecordStoreSubject) = with(subject) {
        insert(A, record("shared", "g1", 1, "aus A"))
        insert(B, record("shared", "g1", 1, "aus B"), record("only-b", "g1", 2, "nur B"))
        oracle(get(A, "shared") == record("shared", "g1", 1, "aus A").set()) {
            "unter A erscheint nicht der Datensatz von A"
        }
        oracle(get(A, "only-b") == null) { "die Kennung nur in B ist unter A nicht wie nicht vorhanden" }
        val locked = unitOfWork.read(A) { tx -> store.get(tx, A, table.name, listOf(text("only-b")), LockMode.SHARED) }
        oracle(locked == null) { "get mit Sperre unter A liefert die Kennung nur in B" }
    }

    /** Gleichheitsauswahl mit demselben Wert in A und B. */
    private fun selectionStaysInTheTenant(subject: RecordStoreSubject) = with(subject) {
        insert(A, record("a1", "g1", 1), record("dup", "g1", 2))
        insert(B, record("b1", "g1", 1), record("dup", "g1", 2), record("b2", "g1", 3))
        expectIndex(subject, index("g1"), listOf("a1", "dup"), "equals g1 unter A")
        expectIndex(subject, index(), listOf("a1", "dup"), "ohne equals unter A")
        val byKey = find(A, RecordQuery(null, listOf(text("b1")), null, 100))
        oracle(byKey.isEmpty()) { "Primärschlüssel unter A trifft den Datensatz von B: $byKey" }
    }

    /** `update` unter A mit einem Schlüssel, den nur B trägt, ist `false`, und B bleibt unverändert. */
    private fun changesStayInTheTenant(subject: RecordStoreSubject) = with(subject) {
        insert(B, record("only-b", "g1", 1, "nur B"))
        unitOfWork.inTenant(A) { tx ->
            val changed = store.update(tx, A, table.name, listOf(text("only-b")), note("nur B"), note("von A"))
            oracle(!changed) { "update unter A änderte einen Datensatz aus B" }
        }
        oracle(get(B, "only-b") == record("only-b", "g1", 1, "nur B").set()) {
            "B ist nach dem update unter A verändert"
        }
        oracle(get(A, "only-b") == null) { "unter A entstand ein Datensatz mit dem Schlüssel aus B" }
    }

    /** Derselbe Schlüssel ist je Mandant einmal zulässig (nur dieser Teil von `ISO-04`). */
    private fun keysAreUniquePerTenant(subject: RecordStoreSubject) = with(subject) {
        insert(A, record("dup", "g1", 1, "aus A"))
        insert(B, record("dup", "g1", 1, "aus B"))
        oracle(get(A, "dup")?.get("note") == text("aus A")) { "der Schlüssel in A ist nach dem Anlegen in B verändert" }
        oracle(get(B, "dup")?.get("note") == text("aus B")) { "der Schlüssel in B fehlt" }
    }
}
