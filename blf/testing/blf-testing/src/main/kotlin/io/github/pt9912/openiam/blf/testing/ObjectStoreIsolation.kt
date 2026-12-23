package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/** Die Isolationsfälle `ISO-02`, `ISO-03`, `ISO-04` und `ISO-06` von `ObjectStore` (SPEC-304 Nr. 1). */
internal object ObjectStoreIsolation {
    private const val LIMIT = OBJECT_LIMIT
    private val OLDEST = OBJECT_OLDEST

    /**
     * `ISO-02`: Gleichheitsauswahl mit demselben Wert in A und B: `pageByValue` unter A nennt allein Treffer aus A,
     * über die Spalte und über die Formtabelle, aufsteigend, einmal je Objekt, in Seiten. Die Formen folgen `insert`,
     * `update`, `removeForms` und `delete` (SPEC-235 Nr. 7).
     */
    internal fun selectionsStayInTheTenant(subject: ObjectStoreSubject) = with(subject) {
        columnSelection()
        val one = contractId(46)
        val two = contractId(47)
        formSelection(one, two)
        formLifecycle(one)
        removeForms(two)
    }

    private fun ObjectStoreSubject.columnSelection() {
        val ofA = unsigned(listOf(contractId(40), contractId(41), contractId(42), highId(3)))
        ofA.forEach { insert(A, it, "gleich") }
        insert(A, contractId(43), "anders")
        insert(B, contractId(44), "gleich", null, "a")
        insert(B, contractId(45), "nur B")
        val expected = ofA.map { ObjectEntry(it, 1) }
        oracle(byColumn(A, null, LIMIT, "name", "gleich") == expected) {
            "pageByValue COLUMN unter A nennt ${byColumn(A, null, LIMIT, "name", "gleich")}, erwartet $expected"
        }
        oracle(byColumn(A, null, LIMIT, "name", "nur B").isEmpty()) {
            "pageByValue COLUMN unter A nennt einen Treffer nur in B"
        }
        oracle(collect(A, 2) { after, size -> byColumn(A, after, size, "name", "gleich") } == expected) {
            "pageByValue COLUMN in Seiten zu 2 weicht ab"
        }
        oracle(byColumn(A, null, 3, "name", "gleich") == expected.take(3)) {
            "pageByValue COLUMN mit limit 3 weicht ab"
        }
        oracle(byColumn(A, ofA[1], 2, "name", "gleich") == expected.subList(2, 4)) {
            "pageByValue COLUMN mit after liefert nicht die Einträge dahinter"
        }
        oracle(byColumn(A, null, LIMIT, "name", "anders") == entries(contractId(43))) {
            "pageByValue COLUMN findet den Wert nicht"
        }
    }

    private fun ObjectStoreSubject.formSelection(one: UUID, two: UUID) {
        val formA = contractForm(KEY_ONE, "a").form
        unitOfWork.inTenant(A) { tx ->
            val forms = formsOf(contractForm(KEY_ONE, "a"), contractForm(KEY_TWO, "a"))
            store.insertFixture(tx, A, contractObjectWith(one, 1, "eins").carrying(forms), forms)
            val other = formsOf(contractForm(KEY_ONE, "b"))
            store.insertFixture(tx, A, contractObjectWith(two, 1, "zwei").carrying(other), other)
        }
        oracle(byForm(A, formA) == entries(one)) {
            "pageByValue FORM_TABLE unter A nennt nicht allein den Treffer aus A"
        }
        val both = unsigned(listOf(one, two)).map { ObjectEntry(it, 1) }
        oracle(byForm(A, formA, contractForm(KEY_ONE, "b").form) == both) {
            "pageByValue FORM_TABLE mit zwei Werten weicht ab"
        }
        oracle(byForm(A, formA, contractForm(KEY_TWO, "a").form) == entries(one)) {
            "pageByValue FORM_TABLE nennt ein Objekt mit zwei treffenden Formen nicht genau einmal"
        }
        oracle(byForm(A, contractForm(KEY_ONE, "c").form).isEmpty()) {
            "pageByValue FORM_TABLE nennt eine unbekannte Form"
        }
        oracle(byForm(A, null, 1, formA, contractForm(KEY_ONE, "b").form).size == 1) {
            "pageByValue FORM_TABLE ohne limit"
        }
        val sorted = unsigned(listOf(one, two))
        oracle(byForm(A, sorted[0], 5, formA, contractForm(KEY_ONE, "b").form).map { it.id } == listOf(sorted[1])) {
            "pageByValue FORM_TABLE mit after liefert nicht den Eintrag dahinter"
        }
        oracle(byColumn(A, null, LIMIT, FORM_ATTRIBUTE, formA).isEmpty()) {
            "pageByValue COLUMN sucht in der Formtabelle"
        }
        oracle(byForm(B, formA) == entries(contractId(44))) { "B ist nach dem Lesen unter A verändert" }
    }

    /** Die Formen von [one] folgen `update`: ersetzt, bei nicht genanntem Attribut gleich, bei leerer Liste weg. */
    private fun ObjectStoreSubject.formLifecycle(one: UUID) {
        val formA = contractForm(KEY_ONE, "a").form
        val renewed = formsOf(contractForm(KEY_ONE, "n"))
        unitOfWork.inTenant(A) { tx ->
            val next = contractObjectWith(one, 2, "eins").carrying(renewed)
            oracle(store.updateFixture(tx, A, next, 1, renewed)) {
                "update mit gültiger Version ist false"
            }
        }
        oracle(byForm(A, formA).isEmpty() && byForm(A, contractForm(KEY_ONE, "n").form) == entries(one, version = 2)) {
            "update ersetzte die Gleichheitsformen nicht"
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.updateFixture(tx, A, contractObjectWith(one, 3, "eins").carrying(renewed), 2)) {
                "update mit gültiger Version ist false"
            }
        }
        oracle(byForm(A, contractForm(KEY_ONE, "n").form) == entries(one, version = 3)) {
            "ein update, das das Attribut nicht nennt, änderte seine Gleichheitsformen"
        }
        unitOfWork.inTenant(A) { tx ->
            val cleared = contractObjectWith(one, 4, "eins")
            oracle(store.updateFixture(tx, A, cleared, 3, formsOf(), removedProperties = setOf(FORM_ATTRIBUTE))) {
                "update mit gültiger Version ist false"
            }
        }
        oracle(byForm(A, contractForm(KEY_ONE, "n").form).isEmpty()) {
            "update mit leerer Liste entfernte die Formen nicht"
        }
    }

    /**
     * `removeForms` entfernt höchstens `limit` Formen eines Schlüssels und zählt die des geltenden Stands und die je
     * Wert abgelegten zusammen; andere Schlüssel und B bleiben. [leftover] verliert vorher seinen Wert, dessen Form bleibt
     * abgelegt, ebenso die beiden früheren Werte aus [formLifecycle].
     */
    private fun ObjectStoreSubject.removeForms(leftover: UUID) {
        unitOfWork.inTenant(A) { tx ->
            val cleared = contractObjectWith(leftover, 2, "zwei")
            oracle(store.updateFixture(tx, A, cleared, 1, formsOf(), removedProperties = setOf(FORM_ATTRIBUTE))) {
                "update mit gültiger Version"
            }
        }
        val ids = (1L..3L).map { contractId(70 + it) }
        unitOfWork.inTenant(A) { tx ->
            ids.forEach {
                val forms = formsOf(contractForm(KEY_ONE, "k$it"), contractForm(KEY_TWO, "k$it"))
                store.insertFixture(tx, A, contractObjectWith(it, 1, "f", "c-$it").carrying(forms), forms)
            }
        }
        insert(B, ids[0], "f", null, "k${ids[0]}")
        val otherKey = countForms(A, KEY_TWO)
        val ofB = countForms(B, KEY_ONE)
        fun remove(limit: Int) = unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            store.removeForms(tx, A, STORE_OBJECT_TYPE, FORM_ATTRIBUTE, KEY_ONE, limit)
        }
        // Drei geltende Formen und sechs je Wert abgelegte: drei der neuen Objekte, drei früherer Werte.
        val removed = listOf(remove(2), remove(2), remove(5), remove(1))
        oracle(removed == listOf(2, 2, 5, 0)) {
            "removeForms mit limit 2, 2, 5 und 1 nannte $removed statt [2, 2, 5, 0]"
        }
        oracle(countForms(A, KEY_TWO) == otherKey && countForms(B, KEY_ONE) == ofB) {
            "removeForms entfernte je Wert abgelegte Formen eines anderen Schlüssels oder von B"
        }
        val remaining = ids.map { contractForm(KEY_TWO, "k$it").form }
        oracle(byForm(A, *remaining.toTypedArray()).map { it.id } == unsigned(ids)) {
            "removeForms entfernte Formen eines anderen Schlüssels"
        }
        oracle(byForm(A, *ids.map { contractForm(KEY_ONE, "k$it").form }.toTypedArray()).isEmpty()) {
            "removeForms ließ Formen des Schlüssels stehen"
        }
        oracle(byForm(B, contractForm(KEY_ONE, "k${ids[0]}").form) == entries(ids[0])) {
            "removeForms unter A änderte B"
        }
    }

    /**
     * `ISO-03`: Ändern, Löschen, `removeForms`, `confirmArchived` und `eraseTenant` unter A mit einer Kennung, die
     * nur B trägt: wie nicht vorhanden, und B bleibt unverändert (Version, Historie, Formen, ausstehende Einträge).
     */
    internal fun changesStayInTheTenant(subject: ObjectStoreSubject) = with(subject) {
        val onlyB = contractId(6)
        val formB = contractForm(KEY_ONE, "z")
        val ofB = contractObjectWith(onlyB, 1, "nur B", "b-6", B).carrying(formsOf(formB))
        unitOfWork.inTenant(B) { tx ->
            store.insertFixture(tx, B, ofB, formsOf(formB))
            store.recordDeletion(tx, B, DeletionEntry(B, onlyB, OLDEST))
        }
        val before = stand(B, listOf(onlyB), listOf(formB.form))
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.updateFixture(tx, A, contractObjectWith(onlyB, 2, "von A"), 1)) {
                "update unter A änderte eine Kennung nur in B"
            }
            oracle(!store.delete(tx, A, STORE_OBJECT_TYPE, onlyB, 1)) { "delete unter A löschte eine Kennung nur in B" }
            oracle(store.removeForms(tx, A, STORE_OBJECT_TYPE, FORM_ATTRIBUTE, KEY_ONE, LIMIT) == 0) {
                "removeForms unter A entfernte Formen von B"
            }
            store.confirmArchived(tx, A, DeletionEntry(A, onlyB, OLDEST))
            oracle(store.eraseTenant(tx, A, LIMIT) == 0) {
                "eraseTenant unter A nannte Datensätze, obwohl A keine trägt"
            }
        }
        oracle(stand(B, listOf(onlyB), listOf(formB.form)) == before) { "B ist nach den Aufrufen unter A verändert" }
        oracle(find(A, onlyB) == null && page(A, null, LIMIT).isEmpty()) {
            "unter A entstand ein Objekt mit der Kennung aus B"
        }
        oracle(find(B, onlyB) == ofB) {
            "B trägt nicht mehr den Stand von B"
        }

        insert(A, contractId(7), "eigen")
        oracle(drain(A, 1).size == 2) { "eraseTenant mit limit 1 nannte nicht genau ein Objekt, dann 0" }
        oracle(find(A, contractId(7)) == null && versions(A, contractId(7)).isEmpty()) {
            "eraseTenant ließ Objekt oder Historie von A"
        }
        oracle(stand(B, listOf(onlyB), listOf(formB.form)) == before) { "eraseTenant unter A änderte B" }

        val many = (1L..3L).map { contractId(80 + it) }
        many.forEach { insert(A, it, "viele", "c-$it", "f$it") }
        val counts = drain(A, 2)
        oracle(counts.size >= 2 && counts.dropLast(1).all { it > 0 }) { "eraseTenant mit limit 2 nannte $counts" }
        oracle(many.all { find(A, it) == null && versions(A, it).isEmpty() }) {
            "eraseTenant ließ Objekte oder Historie stehen"
        }
        oracle(byForm(A, *many.map { contractForm(KEY_ONE, "f$it").form }.toTypedArray()).isEmpty()) {
            "eraseTenant ließ Gleichheitsformen stehen"
        }
        oracle(countForms(A, KEY_ONE) == 0) { "eraseTenant ließ Formen eines Werts stehen" }
        oracle(stand(B, listOf(onlyB), listOf(formB.form)) == before) {
            "eraseTenant unter A änderte B oder das Löschprotokoll"
        }
        val again = many.map { UUID(0L, it.leastSignificantBits + 100) }
        many.zip(again).forEach { (old, new) -> insert(A, new, "wieder", "c-$old", "f$old") }
        oracle(page(A, null, LIMIT).map { it.id } == unsigned(again)) {
            "nach eraseTenant sind Werte und Formen für andere Objekte nicht wieder frei"
        }
    }

    /**
     * `ISO-04`: Derselbe `@Unique`-Wert und dieselbe Form in A und in B ist je Mandant einmal zulässig; das zweite
     * Mal in A ist `UNIQUENESS_VIOLATED` ohne Hinweis auf B (nur Typ und Attribut).
     */
    internal fun uniquenessIsPerTenant(subject: ObjectStoreSubject) = with(subject) {
        val inA = contractId(90)
        val inB = contractId(91)
        insert(A, inA, "A", "dup", "dup")
        insert(B, inB, "B", "dup", "dup")
        oracle(find(A, inA) != null && find(B, inB) != null) {
            "derselbe Wert in A und B ist je Mandant nicht einmal zulässig"
        }
        expectViolation("zweiter Wert in A", StoreViolationCode.UNIQUENESS_VIOLATED, STORE_OBJECT_TYPE, CODE_ATTRIBUTE) {
            insert(A, contractId(92), "A2", "dup")
        }
        expectViolation("zweite Form in A", StoreViolationCode.UNIQUENESS_VIOLATED, STORE_OBJECT_TYPE, FORM_ATTRIBUTE) {
            val forms = formsOf(contractForm(KEY_TWO, "dup"), contractForm(KEY_ONE, "dup"))
            unitOfWork.inTenant(A) { tx ->
                store.insertFixture(tx, A, contractObjectWith(contractId(93), 1, "A3", "other").carrying(forms), forms)
            }
        }
        oracle(find(A, contractId(92)) == null && find(A, contractId(93)) == null) {
            "ein abgewiesenes insert ließ ein Objekt zurück"
        }
        oracle(page(A, null, LIMIT) == entries(inA) && page(B, null, LIMIT) == entries(inB)) {
            "A oder B trägt ein Objekt zu viel"
        }
        updateToValueOfTheOther()
    }

    /** `update` auf einen Wert und eine Form, die nur B trägt, ist unter A zulässig (Eindeutigkeit je Mandant). */
    private fun ObjectStoreSubject.updateToValueOfTheOther() {
        val own = contractId(94)
        insert(A, own, "A4", "own", "own")
        insert(B, contractId(95), "B4", "foreign", "foreign")
        val forms = formsOf(contractForm(KEY_ONE, "foreign"))
        val next = contractObjectWith(own, 2, "A4", "foreign").carrying(forms)
        unitOfWork.inTenant(A) { tx ->
            oracle(store.updateFixture(tx, A, next, 1, forms)) {
                "update auf einen Wert und eine Form, die nur B trägt, ist false"
            }
        }
        oracle(find(A, own) == next) {
            "update auf einen Wert, den nur B trägt, wurde nicht gespeichert"
        }
    }

    /**
     * `ISO-06` (Löschprotokoll): Einträge von A sind unter B nicht auffindbar, auch bei gleicher Kennung des Objekts;
     * `pendingDeletions` nennt die ältesten zuerst, höchstens `limit`; `confirmArchived` entfernt allein den Eintrag;
     * ein Mandant ohne `objectId` führt einen eigenen Eintrag; `eraseTenant` lässt die ausstehenden Einträge stehen.
     */
    internal fun deletionLogIsPerTenant(subject: ObjectStoreSubject) = with(subject) {
        val shared = contractId(100)
        val atA = DeletionEntry(A, shared, OLDEST.plusSeconds(3600))
        val ofTenantA = DeletionEntry(A, null, OLDEST)
        val atA2 = DeletionEntry(A, contractId(101), OLDEST.plusSeconds(7200))
        val atB = DeletionEntry(B, shared, OLDEST.plusSeconds(60))
        val ofTenantB = DeletionEntry(B, null, OLDEST.plusSeconds(120))
        unitOfWork.inTenant(A) { tx ->
            store.recordDeletion(tx, A, atA2)
            store.recordDeletion(tx, A, atA)
        }
        unitOfWork.inTenant(A) { tx -> store.recordDeletion(tx, A, ofTenantA) }
        unitOfWork.inTenant(B) { tx ->
            store.recordDeletion(tx, B, ofTenantB)
            store.recordDeletion(tx, B, atB)
        }
        oracle(pending(A) == listOf(ofTenantA, atA, atA2)) {
            "pendingDeletions unter A: ${pending(A)}, erwartet die ältesten zuerst"
        }
        oracle(pending(B) == listOf(atB, ofTenantB)) {
            "pendingDeletions unter B nennt nicht allein die Einträge von B: ${pending(B)}"
        }
        oracle(pendingCount(A) == 3L && pendingCount(B) == 2L) { "Rückstand je Mandant" }
        oracle(pending(A, 1) == listOf(ofTenantA)) { "pendingDeletions mit limit 1 nennt nicht den ältesten" }
        oracle(pending(A, 3).size == 3 && pending(A, 4).size == 3) { "pendingDeletions mit limit 3 und 4 weicht ab" }

        unitOfWork.inTenant(B) { tx ->
            store.confirmArchived(tx, B, DeletionEntry(B, atA2.objectId, atA2.deletedAt))
            store.confirmArchived(tx, B, atB)
        }
        oracle(pending(A) == listOf(ofTenantA, atA, atA2)) { "confirmArchived unter B entfernte einen Eintrag von A" }
        oracle(pending(B) == listOf(ofTenantB)) {
            "confirmArchived unter B entfernte nicht genau den Eintrag: ${pending(B)}"
        }

        oracle(pendingCount(A) == 3L && pendingCount(B) == 1L) { "Bestätigung zählt allein im eigenen Mandanten" }
        insert(A, contractId(102), "eigen")
        unitOfWork.inTenant(A) { tx ->
            oracle(store.eraseTenant(tx, A, LIMIT) > 0) { "eraseTenant entfernte kein Objekt" }
        }
        oracle(pending(A) == listOf(ofTenantA, atA, atA2) && pending(B) == listOf(ofTenantB)) {
            "eraseTenant änderte ausstehende Einträge"
        }
        oracle(pendingCount(A) == 3L && pendingCount(B) == 1L) { "Tilgung erhält ausstehende Einträge" }
        unitOfWork.inTenant(A) { tx -> store.confirmArchived(tx, A, ofTenantA) }
        oracle(pendingCount(A) == 2L && pendingCount(B) == 1L) { "Bestätigter Mandanteneintrag ist ausgebucht" }
        oracle(pending(A) == listOf(atA, atA2)) {
            "confirmArchived des Eintrags ohne objectId wirkte nicht genau darauf: ${pending(A)}"
        }
    }
}
