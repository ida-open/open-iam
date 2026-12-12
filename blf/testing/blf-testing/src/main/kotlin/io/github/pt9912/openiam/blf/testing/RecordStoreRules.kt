package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A

/** Die Fälle `PERS-CT-09` und `PERS-CT-14` von `RecordStore` (SPEC-441 Nr. 9, SPEC-446 Nr. 3 d) bis g) und j)). */
internal object RecordStoreRules {
    private fun key(id: String) = listOf<TypedValue>(recText(id))

    /**
     * `PERS-CT-09`: `update` und `delete` mit abweichendem `expected`, eindeutiger Index und Primärschlüssel,
     * `required` und Fremdschlüssel als [io.github.pt9912.openiam.blf.api.RecordViolation], `insertIfAbsent` zweimal,
     * Index `type: equality` und `max_length` über die Probetabellen ([RecordStoreProbes.constraints]), Sperren ohne
     * Datensatz, Warten, Vorrang und Wiedereintritt.
     */
    fun compareAndSetViolationsAndLocks(subject: RecordStoreSubject) {
        compareAndSet(subject)
        deletes(subject)
        uniqueAndPrimaryKey(subject)
        requiredAndReferences(subject)
        insertIfAbsent(subject)
        RecordStoreProbes.constraints(subject)
        locks(subject)
    }

    /** `update` mit abweichendem `expected`: eine Spalte, die zweite von zwei Spalten, ein fehlender Wert. */
    private fun compareAndSet(subject: RecordStoreSubject) = with(subject) {
        val original = recRecord("cas", "g1", null, "alt")
        insert(A, original)
        val key = key("cas")
        unitOfWork.inTenant(A) { tx ->
            val stale = store.update(tx, A, table.name, key, recNote("anders"), recNote("neu"))
            oracle(!stale) { "update mit abweichendem expected ist true" }
            val second = Record(linkedMapOf("note" to recText("alt"), "grp" to recText("g2")))
            oracle(!store.update(tx, A, table.name, key, second, recNote("neu"))) {
                "update mit abweichender zweiter Spalte in expected ist true"
            }
            val missing = Record(linkedMapOf("rank" to TypedValue.Integer(1), "note" to recText("alt")))
            oracle(!store.update(tx, A, table.name, key, missing, recNote("neu"))) {
                "update mit einem Wert in expected, wo der Datensatz keinen führt, ist true"
            }
        }
        oracle(getRecord(A, "cas") == original.set()) { "update mit abweichendem expected änderte den Datensatz" }
        unitOfWork.inTenant(A) { tx ->
            val expected = Record(mapOf("note" to recText("alt"), "rank" to null))
            val matching = store.update(tx, A, table.name, key, expected, recNote("neu"))
            oracle(matching) { "ein fehlender Wert in expected gleicht dem fehlenden nicht" }
        }
        oracle(getRecord(A, "cas")?.get("note") == recText("neu")) { "update mit passendem expected schrieb nicht" }
        unitOfWork.inTenant(A) { tx ->
            val absent = Record(mapOf("rank" to null))
            val created = store.update(tx, A, table.name, key("absent"), absent, recNote("angelegt"))
            oracle(!created) { "update auf einen Schlüssel ohne Datensatz ist true" }
        }
        oracle(getRecord(A, "absent") == null) { "update legte einen Datensatz an" }
    }

    /** `delete`: abweichendes `expected`, zweite Spalte, fehlender Wert, fehlender Schlüssel, Wiederholung. */
    private fun deletes(subject: RecordStoreSubject) = with(subject) {
        insert(A, recRecord("del", "g1", 1, "x"))
        insert(A, recRecord("del2", "g1", 2, "y"))
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.delete(tx, A, table.name, key("del"), recNote("anders"))) {
                "delete mit abweichendem expected ist true"
            }
            val second = Record(linkedMapOf("note" to recText("x"), "rank" to TypedValue.Integer(9)))
            oracle(!store.delete(tx, A, table.name, key("del"), second)) {
                "delete mit abweichender zweiter Spalte in expected ist true"
            }
            val missing = Record(mapOf("code" to recText("c")))
            oracle(!store.delete(tx, A, table.name, key("del"), missing)) {
                "delete mit einem Wert in expected, wo der Datensatz keinen führt, ist true"
            }
            oracle(!store.delete(tx, A, table.name, key("absent"), recNote(null))) {
                "delete auf einen Schlüssel ohne Datensatz ist true"
            }
        }
        oracle(getRecord(A, "del") == recRecord("del", "g1", 1, "x").set()) {
            "delete ohne Wirkung änderte den Datensatz"
        }
        unitOfWork.inTenant(A) { tx ->
            val absentValue = Record(linkedMapOf("code" to null, "note" to recText("y")))
            oracle(store.delete(tx, A, table.name, key("del2"), absentValue)) {
                "ein fehlender Wert in expected gleicht dem fehlenden beim delete nicht"
            }
            oracle(store.delete(tx, A, table.name, key("del"), recNote("x"))) {
                "delete mit passendem expected ist false"
            }
        }
        oracle(getRecord(A, "del") == null && getRecord(A, "del2") == null) { "delete entfernte den Datensatz nicht" }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.delete(tx, A, table.name, key("del"), recNote("x"))) {
                "die Wiederholung des delete ist true"
            }
        }
    }

    /**
     * Zweiter Datensatz mit gleichem Wert des eindeutigen Index ist [io.github.pt9912.openiam.blf.api.RecordViolation]
     * mit dem Namen des Index, zwei Datensätze ohne Wert gelingen; derselbe Schlüssel zweimal nennt `primary_key`.
     */
    private fun uniqueAndPrimaryKey(subject: RecordStoreSubject) = with(subject) {
        insert(A, recRecord("u1", "g1", 1, "eins", "c1"))
        expectViolation("insert mit gleichem Wert des eindeutigen Index", table.name, table.uniqueIndexName) { tx ->
            store.insert(tx, A, table.name, recRecord("u2", "g1", 2, "zwei", "c1"))
        }
        oracle(getRecord(A, "u2") == null) { "der abgewiesene insert legte den Datensatz an" }
        insert(A, recRecord("n1", "g1", 3), recRecord("n2", "g1", 4))
        oracle(getRecord(A, "n1") != null && getRecord(A, "n2") != null) { "zwei Datensätze ohne Wert fehlen" }
        insert(A, recRecord("u3", "g1", 5, "drei", "c2"))
        expectViolation("update auf den Wert eines anderen Datensatzes", table.name, table.uniqueIndexName) { tx ->
            store.update(tx, A, table.name, key("u3"), recNote("drei"), Record(mapOf("code" to recText("c1"))))
        }
        oracle(getRecord(A, "u3")?.get("code") == recText("c2")) { "der abgewiesene update änderte den Datensatz" }
        unitOfWork.inTenant(A) { tx ->
            val same = Record(mapOf("code" to recText("c1"), "note" to recText("neu")))
            oracle(store.update(tx, A, table.name, key("u1"), recNote("eins"), same)) {
                "update, der den eigenen Wert des eindeutigen Index setzt, ist false"
            }
        }
        expectViolation("insert mit belegtem Primärschlüssel", table.name, PRIMARY_KEY_CONSTRAINT) { tx ->
            store.insert(tx, A, table.name, recRecord("u1", "g2", 9, "anders", "c9"))
        }
        oracle(getRecord(A, "u1")?.get("note") == recText("neu")) { "der abgewiesene insert überschrieb den Datensatz" }
    }

    /** `required` und Fremdschlüssel beim `insert`, `update` und `delete`. */
    private fun requiredAndReferences(subject: RecordStoreSubject) = with(subject) {
        insert(A, recRecord("p1", "g1", 6))
        insertChildren(A, recChild("c1", "p1"))
        val child = table.childName
        expectViolation("insert ohne Wert der required-Spalte", child, CHILD_REQUIRED_COLUMN) { tx ->
            store.insert(tx, A, child, recChild("c0", null))
        }
        expectViolation("insert mit fehlendem verwiesenen Datensatz", child, table.childReference) { tx ->
            store.insert(tx, A, child, recChild("c0", "missing"))
        }
        val parentOf = Record(mapOf(CHILD_REQUIRED_COLUMN to recText("p1")))
        expectViolation("update auf einen fehlenden verwiesenen Datensatz", child, table.childReference) { tx ->
            store.update(tx, A, child, key("c1"), parentOf, Record(mapOf(CHILD_REQUIRED_COLUMN to recText("missing"))))
        }
        expectViolation("update, der die required-Spalte entfernt", child, CHILD_REQUIRED_COLUMN) { tx ->
            store.update(tx, A, child, key("c1"), parentOf, Record(mapOf(CHILD_REQUIRED_COLUMN to null)))
        }
        expectViolation("delete eines verwiesenen Datensatzes", null, table.childReference) { tx ->
            store.delete(tx, A, table.name, key("p1"), recRecord("p1", "g1", 6))
        }
        oracle(getRecord(A, "p1") != null && getRecord(A, "c1", child)?.get(CHILD_REQUIRED_COLUMN) == recText("p1")) {
            "eine abgewiesene Änderung wirkte auf den verwiesenen oder den verweisenden Datensatz"
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.delete(tx, A, child, key("c1"), parentOf)) { "delete des verweisenden Datensatzes ist false" }
            oracle(store.delete(tx, A, table.name, key("p1"), recRecord("p1", "g1", 6))) {
                "delete des Datensatzes ohne Verweis ist false"
            }
        }
    }

    /** `insertIfAbsent` zweimal: `true`, dann `false` ohne Wirkung; ein belegter Wert des Index ist eine Verletzung. */
    private fun insertIfAbsent(subject: RecordStoreSubject) = with(subject) {
        val first = recRecord("ia", "g1", 1, "erste")
        unitOfWork.inTenant(A) { tx ->
            oracle(store.insertIfAbsent(tx, A, table.name, first)) {
                "insertIfAbsent auf einen freien Schlüssel ist false"
            }
        }
        unitOfWork.inTenant(A) { tx ->
            val again = store.insertIfAbsent(tx, A, table.name, recRecord("ia", "g2", 2, "zweite"))
            oracle(!again) { "insertIfAbsent auf einen belegten Schlüssel ist true" }
        }
        oracle(getRecord(A, "ia") == first.set()) {
            "insertIfAbsent auf einen belegten Schlüssel änderte den Datensatz"
        }
        unitOfWork.inTenant(A) { tx ->
            val added = store.insertIfAbsent(tx, A, table.name, recRecord("ib", note = "eigen"))
            oracle(added) { "insertIfAbsent auf einen freien Schlüssel ist false" }
            oracle(!store.insertIfAbsent(tx, A, table.name, recRecord("ib", note = "andere"))) {
                "zweiter insertIfAbsent derselben Transaktion ist true"
            }
        }
        oracle(getRecord(A, "ib")?.get("note") == recText("eigen")) {
            "der zweite insertIfAbsent überschrieb den ersten"
        }
        val taken = "insertIfAbsent mit belegtem Wert des eindeutigen Index"
        expectViolation(taken, table.name, table.uniqueIndexName) { tx ->
            store.insertIfAbsent(tx, A, table.name, recRecord("ic", code = "c1"))
        }
        oracle(getRecord(A, "ic") == null) { "der abgewiesene insertIfAbsent legte den Datensatz an" }
    }

    private fun RecordStoreSubject.lockSubject(key: String) = LockSubject(
        unitOfWork, A, timing, conflictAllowed = true, reentry = true,
        acquire = { tx, mode -> store.get(tx, A, table.name, key(key), mode) },
        acquireOther = { tx, mode ->
            store.find(tx, A, table.name, RecordQuery(null, listOf(recText(key)), limit = 1, lock = mode))
        },
    )

    /** Sperren: Schlüssel ohne Datensatz, Warten, Vorrang und Wiedereintritt, für `get` und `find`. */
    private fun locks(subject: RecordStoreSubject) = with(subject) {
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
        val created = recRecord("fresh", "g1", 1, "von der ersten")
        val key = key("fresh")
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

    private const val UPPER = "3F2504E0-4F89-11D3-9A0C-0305E82C3301"

    /**
     * `PERS-CT-14`: Zwei Schreibweisen derselben Zeichen sind zwei Datensätze, auch für Schlüssel, eindeutigen Index,
     * `equals`, `insertIfAbsent` und Sperre; in einer Spalte `uuid` ist dieselbe UUID in beiden Schreibweisen ein
     * Schlüssel ([RecordStoreProbes.uuidIsOneKey]).
     */
    fun textIsCaseSensitive(subject: RecordStoreSubject) = with(subject) {
        val upper = recRecord("Abc-1", "G", 1, "gross", UPPER)
        val lower = recRecord("abc-1", "g", 1, "klein", UPPER.lowercase())
        insert(A, upper, lower)
        oracle(getRecord(A, "Abc-1") == upper.set()) { "get auf Abc-1 trifft nicht allein Abc-1" }
        oracle(getRecord(A, "abc-1") == lower.set()) { "get auf abc-1 trifft nicht allein abc-1" }
        val byKey = find(A, RecordQuery(null, listOf(recText("Abc-1")), limit = 100))
        oracle(byKey == listOf("Abc-1")) { "equals auf den Schlüssel Abc-1 trifft $byKey" }
        val byGroup = find(A, index("G"))
        oracle(byGroup == listOf("Abc-1")) { "equals G trifft $byGroup" }
        val byUpper = find(A, unique(UPPER))
        oracle(byUpper == listOf("Abc-1")) { "equals auf den Wert des Index in Großschreibung trifft $byUpper" }
        val byLower = find(A, unique(UPPER.lowercase()))
        oracle(byLower == listOf("abc-1")) { "equals auf den Wert des Index in Kleinschreibung trifft $byLower" }
        caseOfInsertIfAbsent(subject)
        caseOfLock(subject)
        RecordStoreProbes.uuidIsOneKey(subject, UPPER)
    }

    private fun caseOfInsertIfAbsent(subject: RecordStoreSubject) = with(subject) {
        unitOfWork.inTenant(A) { tx ->
            oracle(store.insertIfAbsent(tx, A, table.name, recRecord("Zed-1"))) { "insertIfAbsent Zed-1 ist false" }
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.insertIfAbsent(tx, A, table.name, recRecord("Zed-1"))) {
                "insertIfAbsent mit derselben Schreibweise ist true"
            }
            oracle(store.insertIfAbsent(tx, A, table.name, recRecord("zed-1"))) {
                "insertIfAbsent mit anderer Schreibweise ist false"
            }
        }
    }

    private fun caseOfLock(subject: RecordStoreSubject) = with(subject) {
        val held = Signal(timing)
        val finish = Signal(timing.holding())
        val holder = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                store.get(tx, A, table.name, key("Abc-1"), LockMode.EXCLUSIVE)
                held.release()
                finish.await()
            }
        }
        try {
            held.await()
            val other = Background(timing) {
                unitOfWork.inTenant(A) { tx -> store.get(tx, A, table.name, key("abc-1"), LockMode.EXCLUSIVE) }
            }
            oracle(other.outcomeWhileHeld("die Sperre auf Abc-1 hält abc-1 auf").isSuccess) {
                "get auf abc-1 endete mit einem Fehler"
            }
        } finally {
            finish.release()
        }
        holder.result()
    }
}
