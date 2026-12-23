package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.api.ValueMatch
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

/** Die Fälle `PERS-CT-20` bis `PERS-CT-22` von `ObjectStore` (SPEC-441 Nr. 9). */
internal object ObjectStoreRules {
    private const val LIMIT = OBJECT_LIMIT
    private val OLDEST = OBJECT_OLDEST

    /**
     * `PERS-CT-20`: `page` und `pageByValue` ordnen vier Objekte, deren Kennungen sich im ersten Byte unterscheiden
     * (`0x00`, `0x7f`, `0x80`, `0xff`), vorzeichenlos; jede Seite führt ein Objekt genau einmal und nie die
     * `after`-Kennung, auch nicht die eines gelöschten Objekts; `versions` nennt jede Version aufsteigend und danach,
     * bei fremdem Typ und ohne Objekt, nichts.
     */
    internal fun orderAndHistory(subject: ObjectStoreSubject) = with(subject) {
        val ids = listOf(byteId(0x00, 1), byteId(0x7f, 1), byteId(0x80, 1), byteId(0xff, 1))
        val (low, mid, high, top) = ids
        listOf(high, low, top, mid).forEach { insert(A, it, if (it == mid) "anders" else "gleich") }
        val all = ids.map { ObjectEntry(it, 1) }
        oracle(page(A, null, 3) == all.take(3)) {
            "page mit limit 3 nannte ${page(A, null, 3)}, erwartet ${all.take(3)}"
        }
        oracle(page(A, high, 3) == all.drop(3)) { "page mit after der dritten Kennung nannte ${page(A, high, 3)}" }
        val between = UUID(0x7fffffffffffffffL, 0)
        oracle(page(A, between, LIMIT) == all.drop(2)) {
            "page mit after ohne Objekt beginnt nicht hinter der nächstgrößeren Kennung: ${page(A, between, LIMIT)}"
        }
        oracle(collect(A, 1) { after, size -> page(A, after, size) } == all) {
            "die Seiten zu 1 führen nicht jedes Objekt genau einmal aufsteigend"
        }
        val carriers = listOf(low, high, top).map { ObjectEntry(it, 1) }
        oracle(byColumn(A, null, LIMIT, "name", "gleich") == carriers) {
            "pageByValue COLUMN nannte ${byColumn(A, null, LIMIT, "name", "gleich")}, erwartet allein die Träger"
        }
        versionsAndDeletion(mid, all)
        columnNamesTheAttribute()
        columnMatchesPortableValues()
        objectVersionProvenance()
    }

    /** Die native COLUMN-Suche vergleicht den portablen Wert vor der Seitengrenze (SPEC-441 Nr. 4 a)). */
    private fun ObjectStoreSubject.columnMatchesPortableValues() {
        val first = byteId(0x10, 2)
        val second = byteId(0x20, 2)
        val fields = mapOf(
            "amount" to (ObjectValue.Decimal(BigDecimal("7.400")) to ObjectValue.Decimal(BigDecimal("7.41"))),
            "dueDate" to (ObjectValue.Date(LocalDate.parse("2026-01-03")) to ObjectValue.Date(LocalDate.parse("2026-01-04"))),
            "scheduledAt" to (ObjectValue.DateTime(OBJECT_OLDEST) to ObjectValue.DateTime(OBJECT_OLDEST.plusNanos(1000))),
        )
        unitOfWork.inTenant(A) { tx ->
            store.insertFixture(tx, A, contractObjectWith(first, 1, "first").let {
                it.copy(properties = it.properties + fields.mapValues { (_, pair) -> pair.first })
            })
            store.insertFixture(tx, A, contractObjectWith(second, 1, "second").let {
                it.copy(properties = it.properties + fields.mapValues { (_, pair) -> pair.second })
            })
        }
        for ((attribute, values) in fields) {
            unitOfWork.read(A) { tx ->
                val hit = store.pageByValue(tx, A, STORE_OBJECT_TYPE, attribute, ValueMatch.COLUMN, listOf(values.first), null, 1)
                oracle(hit == listOf(ObjectEntry(first, 1))) { "COLUMN überspringt den Treffer für $attribute" }
                val after = store.pageByValue(tx, A, STORE_OBJECT_TYPE, attribute, ValueMatch.COLUMN, listOf(values.first), first, 1)
                oracle(after.isEmpty()) { "COLUMN hält after für $attribute nicht" }
                val next = store.pageByValue(tx, A, STORE_OBJECT_TYPE, attribute, ValueMatch.COLUMN, listOf(values.second), first, 1)
                oracle(next == listOf(ObjectEntry(second, 1))) { "COLUMN findet den zweiten Wert für $attribute nicht" }
            }
        }
    }

    /** `pageByValue` mit `COLUMN` vergleicht den Wert des genannten Attributs, nicht den eines anderen. */
    private fun ObjectStoreSubject.columnNamesTheAttribute() {
        val first = byteId(0x10, 1)
        val second = byteId(0x20, 1)
        unitOfWork.inTenant(A) { tx ->
            store.insertFixture(tx, A, contractObjectWith(first, 1, "alpha", "beta"))
            store.insertFixture(tx, A, contractObjectWith(second, 1, "beta", "gamma"))
        }
        val byCode = byColumn(A, null, LIMIT, CODE_ATTRIBUTE, "beta")
        val byName = byColumn(A, null, LIMIT, "name", "beta")
        oracle(byCode == entries(first)) { "pageByValue COLUMN mit dem Attribut $CODE_ATTRIBUTE nannte $byCode" }
        oracle(byName == entries(second)) { "pageByValue COLUMN mit dem Attribut name nannte $byName" }
    }

    private fun ObjectStoreSubject.versionsAndDeletion(mid: UUID, all: List<ObjectEntry>) {
        unitOfWork.inTenant(A) { tx ->
            oracle(store.updateFixture(tx, A, contractObjectWith(mid, 2, "anders"), 1)) {
                "update mit gültiger Version"
            }
        }
        oracle(versions(A, mid).map { it.version } == listOf(1L, 2L)) {
            "versions nannte ${versions(A, mid).map { it.version }}, erwartet [1, 2] aufsteigend, auch die aktuelle"
        }
        oracle(versionsOfOtherType(mid).isEmpty()) { "versions mit dem Typ eines anderen Objekts ist nicht leer" }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.delete(tx, A, STORE_OBJECT_TYPE, mid, 2)) { "delete mit gültiger Version ist false" }
        }
        oracle(versions(A, mid).isEmpty() && versionsOfOtherType(mid).isEmpty()) {
            "versions nach delete nennt noch Versionen"
        }
        oracle(page(A, mid, LIMIT) == all.drop(2)) {
            "page mit after einer gelöschten Kennung nannte ${page(A, mid, LIMIT)}, erwartet ${all.drop(2)}"
        }
    }

    private fun ObjectStoreSubject.versionsOfOtherType(id: UUID) =
        unitOfWork.read(A) { tx -> store.versions(tx, A, OTHER_OBJECT_TYPE, id) }

    /**
     * `PERS-CT-21`: Jede Gleichheitsform findet ihr Objekt über `pageByValue` mit `FORM_TABLE`, auch als
     * `PseudonymizedValue`; `update` ersetzt die Formen der genannten Attribute, lässt die nicht genannten stehen und
     * entfernt bei leerer Liste; `removeForms` entfernt bei `limit` 1 genau eine Form des Schlüssels. Die je Wert
     * abgelegten Formen zählt [countForms]: Sie bleiben bei neuem Wert, leerer Liste und nicht genanntem Attribut.
     * Formen ohne Form im Datensatz sind ein Programmfehler vor jedem Zugriff.
     * `COLUMN` findet ein Attribut mit `TOKENIZED` über seine Form; unzulässige Suchwerte sind ein Programmfehler.
     */
    internal fun equalityForms(subject: ObjectStoreSubject) = with(subject) {
        val one = contractId(120)
        val first = contractForm(KEY_ONE, "a")
        val second = contractForm(KEY_TWO, "a")
        val phone = contractForm(KEY_ONE, "p")
        unitOfWork.inTenant(A) { tx ->
            val forms = formsOf(first, second) + formsOf(SECOND_FORM_ATTRIBUTE, phone)
            store.insertFixture(tx, A, contractObjectWith(one, 1, "eins").carrying(forms), forms)
        }
        formCounts("insert", 2, 2, 0, phone = 2)
        fun finds(attribute: String, form: EqualityForm, version: Long) =
            byFormValues(A, attribute, null, LIMIT, listOf(TypedValue.Text(form.form))) ==
                entries(one, version = version)
        oracle(
            finds(FORM_ATTRIBUTE, first, 1) && finds(FORM_ATTRIBUTE, second, 1) &&
                finds(SECOND_FORM_ATTRIBUTE, phone, 1),
        ) { "nicht jede Gleichheitsform findet das Objekt" }
        oracle(byFormValues(A, FORM_ATTRIBUTE, null, LIMIT, listOf(PseudonymizedValue(first.form))) == entries(one)) {
            "pageByValue FORM_TABLE nennt zu einer PseudonymizedValue nicht ihre Form"
        }

        val renewed = contractForm(KEY_ONE, "q")
        unitOfWork.inTenant(A) { tx ->
            val forms = formsOf(SECOND_FORM_ATTRIBUTE, renewed)
            val next = contractObjectWith(one, 2, "eins").carrying(formsOf(first) + forms)
            oracle(store.updateFixture(tx, A, next, 1, forms)) {
                "update mit gültiger Version"
            }
        }
        oracle(finds(FORM_ATTRIBUTE, first, 2) && finds(FORM_ATTRIBUTE, second, 2)) {
            "update ohne das Attribut in equalityForms änderte dessen Formen"
        }
        oracle(!finds(SECOND_FORM_ATTRIBUTE, phone, 2) && finds(SECOND_FORM_ATTRIBUTE, renewed, 2)) {
            "update ersetzte die Formen des genannten Attributs nicht"
        }
        formCounts("update mit neuem Wert des zweiten Attributs", 2, 2, 0, phone = 3)
        unitOfWork.inTenant(A) { tx ->
            val next = contractObjectWith(one, 3, "eins").carrying(formsOf(SECOND_FORM_ATTRIBUTE, renewed))
            oracle(store.updateFixture(tx, A, next, 2, formsOf(), removedProperties = setOf(FORM_ATTRIBUTE))) {
                "update ist false"
            }
        }
        oracle(byForm(A, first.form, second.form).isEmpty() && finds(SECOND_FORM_ATTRIBUTE, renewed, 3)) {
            "update mit leerer Liste entfernte nicht genau die Formen des Attributs"
        }
        formCounts("update mit leerer Liste", 1, 1, 0, phone = 3)
        repeatedValues(one, formsOf(SECOND_FORM_ATTRIBUTE, renewed))
        formsNeedAStoredValue(one)
        removeOneForm()
        searchValuesFitTheAttribute()
    }

    /** Die Formen des ersten Attributs je Schlüssel und die von [phone], geltender Stand und je Wert zusammen. */
    private fun ObjectStoreSubject.formCounts(after: String, vararg email: Int, phone: Int) {
        val found = listOf(KEY_ONE, KEY_TWO, KEY_THREE).map { countForms(A, it) } +
            countForms(A, KEY_ONE, SECOND_FORM_ATTRIBUTE)
        oracle(found == email.toList() + phone) {
            "nach $after nennt removeForms $found Formen, erwartet ${email.toList() + phone}"
        }
    }

    /**
     * Derselbe Wert erneut ergänzt die Form eines weiteren Schlüssels unter der alten Ablageform und lässt die dort
     * nicht mehr genannte stehen; seine Rückkehr unter einem neuen aktiven Schlüssel bildet einen eigenen Satz.
     */
    private fun ObjectStoreSubject.repeatedValues(one: UUID, other: Map<String, List<EqualityForm>>) {
        val first = contractForm(KEY_ONE, "a")
        val third = contractForm(KEY_THREE, "a")
        for ((version, forms) in listOf(4L to formsOf(first, third), 5L to formsOf(third, first))) {
            unitOfWork.inTenant(A) { tx ->
                val next = contractObjectWith(one, version, "eins").carrying(other + forms)
                oracle(store.updateFixture(tx, A, next, version - 1, forms)) { "update ist false" }
            }
            if (version == 4L) formCounts("demselben Wert unter demselben Schlüssel", 2, 1, 2, phone = 3)
        }
        formCounts("demselben Wert unter einem neuen Schlüssel", 3, 1, 3, phone = 3)
    }

    /**
     * Formen zu einem Attribut, das der übergebene Datensatz nicht als Form trägt, sind ein Programmfehler vor jedem
     * Zugriff (SPEC-441 Nr. 4 a) (1)): Die Transaktion fängt ihn und schreibt fest, ohne dass etwas entsteht, und eine
     * veraltete Version ergibt ihn statt `false`. [stored] liegt in Version 5 vor.
     */
    private fun ObjectStoreSubject.formsNeedAStoredValue(stored: UUID) {
        val forms = formsOf(contractForm(KEY_ONE, "ohne Wert"))
        val fresh = contractId(126)
        val before = Triple(find(A, stored), versions(A, stored), countForms(A, KEY_ONE))
        unitOfWork.inTenant(A) { tx ->
            expectProgramError("insert mit Formen ohne Form im Datensatz") {
                store.insertFixture(tx, A, contractObjectWith(fresh, 1, "neu"), forms)
            }
        }
        oracle(find(A, fresh) == null && versions(A, fresh).isEmpty()) {
            "insert mit Formen ohne Form im Datensatz schrieb das Objekt vor der Prüfung"
        }
        for (expected in listOf(4L, 5L)) {
            unitOfWork.inTenant(A) { tx ->
                expectProgramError("update mit Formen ohne Form im Datensatz und Version $expected") {
                    val next = contractObjectWith(stored, expected + 1, "neu")
                    store.updateFixture(tx, A, next, expected, forms, removedProperties = setOf(FORM_ATTRIBUTE))
                }
            }
        }
        oracle(Triple(find(A, stored), versions(A, stored), countForms(A, KEY_ONE)) == before) {
            "update mit Formen ohne Form im Datensatz änderte Objekt, Historie oder Formen"
        }
    }

    /**
     * `COLUMN` nimmt bei `TOKENIZED` allein Formen, sonst allein Klartext; ein unbestimmter Wert ist überall ein
     * Programmfehler. `FORM_TABLE` findet zu einem Wert, der keine Form nennt, nichts (SPEC-441 Nr. 4 a) (3)).
     */
    private fun ObjectStoreSubject.searchValuesFitTheAttribute() {
        val id = contractId(125)
        val form = PseudonymizedValue("T1." + "A".repeat(43))
        unitOfWork.inTenant(A) { tx ->
            val instance = contractObjectWith(id, 1, "klar")
            store.insertFixture(tx, A, instance.copy(properties = instance.properties + (TOKEN_ATTRIBUTE to form)))
        }
        fun search(attribute: String, match: ValueMatch, value: ObjectValue) = unitOfWork.read(A) { tx ->
            store.pageByValue(tx, A, STORE_OBJECT_TYPE, attribute, match, listOf(value), null, LIMIT)
        }
        oracle(search(TOKEN_ATTRIBUTE, ValueMatch.COLUMN, form) == entries(id)) {
            "pageByValue COLUMN findet das Attribut $TOKEN_ATTRIBUTE nicht über seine Form"
        }
        oracle(search("name", ValueMatch.COLUMN, TypedValue.Text("klar")) == entries(id)) {
            "pageByValue COLUMN findet das Attribut name nicht über seinen Klartext"
        }
        oracle(search(FORM_ATTRIBUTE, ValueMatch.FORM_TABLE, TypedValue.Integer(1)).isEmpty()) {
            "pageByValue FORM_TABLE findet zu einem Wert ohne Form etwas"
        }
        val unfit = listOf(
            Triple(TOKEN_ATTRIBUTE, ValueMatch.COLUMN, TypedValue.Text("a")),
            Triple(TOKEN_ATTRIBUTE, ValueMatch.COLUMN, UndeterminedValue),
            Triple("name", ValueMatch.COLUMN, form),
            Triple("name", ValueMatch.COLUMN, UndeterminedValue),
            Triple(FORM_ATTRIBUTE, ValueMatch.FORM_TABLE, UndeterminedValue),
        )
        for ((attribute, match, value) in unfit) {
            expectProgramError("pageByValue $match an $attribute mit ${value::class.java.simpleName}") {
                search(attribute, match, value)
            }
        }
    }

    private fun ObjectStoreSubject.removeOneForm() {
        val two = contractId(121)
        val three = contractId(122)
        val keptTwo = contractForm(KEY_ONE, "b")
        val keptThree = contractForm(KEY_ONE, "c")
        val removable = listOf(contractForm(KEY_TWO, "b"), contractForm(KEY_TWO, "c"))
        unitOfWork.inTenant(A) { tx ->
            val given = listOf(two to formsOf(keptTwo, removable[0]), three to formsOf(keptThree, removable[1]))
            for ((id, forms) in given) {
                store.insertFixture(tx, A, contractObjectWith(id, 1, "zwei").carrying(forms), forms)
            }
        }
        val before = listOf(KEY_ONE, KEY_TWO).map { countForms(A, it) }
        val removed = unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            store.removeForms(tx, A, STORE_OBJECT_TYPE, FORM_ATTRIBUTE, KEY_TWO, 1)
        }
        oracle(removed == 1) { "removeForms mit limit 1 nannte $removed" }
        oracle(listOf(KEY_ONE, KEY_TWO).map { countForms(A, it) } == listOf(before[0], before[1] - 1)) {
            "removeForms mit limit 1 entfernte nicht genau eine Form des Schlüssels"
        }
        oracle(byForm(A, keptTwo.form) == entries(two) && byForm(A, keptThree.form) == entries(three)) {
            "removeForms entfernte Formen eines anderen Schlüssels"
        }
    }

    /**
     * `PERS-CT-22`: `pendingDeletions` ordnet bei gleichem `deletedAt` nach `objectId` vorzeichenlos, der Eintrag des
     * Mandanten zuerst; ein weiteres `recordDeletion` und ein `confirmArchived` ohne ausstehenden Eintrag wirken
     * nicht, ein bestätigter Eintrag wird nicht erneut ausstehend; `eraseTenant` zählt Objekte, nicht Versionen und
     * Formen, und lässt Löschprotokoll und ausstehende Einträge stehen.
     */
    internal fun deletionLogAndErase(subject: ObjectStoreSubject) = with(subject) {
        val (low, mid, top) = listOf(byteId(0x7f, 1), byteId(0x80, 1), byteId(0xff, 1))
        fun entry(id: UUID?, plus: Long = 0) = DeletionEntry(A, id, OLDEST.plusSeconds(plus))
        val ofTenant = entry(null)
        oracle(pendingCount(A) == 0L) { "anfangs leerer Rückstand" }
        unitOfWork.inTenant(A) { tx -> listOf(top, mid, low).forEach { store.recordDeletion(tx, A, entry(it)) } }
        unitOfWork.inTenant(A) { tx -> store.recordDeletion(tx, A, ofTenant) }
        val ordered = listOf(ofTenant, entry(low), entry(mid), entry(top))
        oracle(pending(A) == ordered) { "pendingDeletions nannte ${pending(A)}, erwartet $ordered" }
        oracle(pendingCount(A) == 4L) { "vollständiger Rückstand einschließlich Mandanteneintrag" }
        oracle(pending(A, 2) == ordered.take(2)) { "pendingDeletions mit limit 2 nannte ${pending(A, 2)}" }

        unitOfWork.inTenant(A) { tx -> store.recordDeletion(tx, A, entry(low, 3600)) }
        oracle(pending(A) == ordered) { "ein zweites recordDeletion änderte die ausstehenden Einträge: ${pending(A)}" }

        submicrosecondsPrecedeUuid(ordered)
        val rest = ordered.drop(1)
        unitOfWork.inTenant(A) { tx -> store.confirmArchived(tx, A, ofTenant) }
        oracle(pending(A) == rest) { "confirmArchived entfernte nicht genau den ersten Eintrag: ${pending(A)}" }
        unitOfWork.inTenant(A) { tx ->
            store.confirmArchived(tx, A, ofTenant)
            store.confirmArchived(tx, A, entry(byteId(0x01, 9)))
        }
        oracle(pending(A) == rest) { "confirmArchived ohne ausstehenden Eintrag wirkte: ${pending(A)}" }
        unitOfWork.inTenant(A) { tx -> store.recordDeletion(tx, A, ofTenant) }
        oracle(pending(A) == rest) { "ein bestätigter Eintrag wurde durch recordDeletion erneut ausstehend" }

        oracle(pendingCount(A) == 3L) { "Bestätigung und Wiederholung ändern nur den bestätigten Bestand" }
        eraseCountsObjects(rest, ofTenant)
        oracle(pendingCount(A) == 3L) { "Objekttilgung erhält ausstehenden Archivbestand" }
    }

    /** Zwei Zeitpunkte im selben PostgreSQL-Mikrointervall behalten ihre Reihenfolge vor der UUID. */
    private fun ObjectStoreSubject.submicrosecondsPrecedeUuid(existing: List<DeletionEntry>) {
        val later = DeletionEntry(A, byteId(0x10, 5), OLDEST.plusNanos(900))
        val earlier = DeletionEntry(A, byteId(0xff, 5), OLDEST.plusNanos(100))
        unitOfWork.inTenant(A) { tx ->
            store.recordDeletion(tx, A, later)
            store.recordDeletion(tx, A, earlier)
            store.recordDeletion(tx, A, earlier.copy(deletedAt = later.deletedAt))
        }
        oracle(pending(A) == existing + listOf(earlier, later)) { "Löschprotokoll verliert den Rest der Mikrosekunde" }
        unitOfWork.inTenant(A) { tx ->
            store.confirmArchived(tx, A, earlier.copy(deletedAt = later.deletedAt))
            store.confirmArchived(tx, A, later)
        }
    }

    private fun ObjectStoreSubject.eraseCountsObjects(rest: List<DeletionEntry>, confirmed: DeletionEntry) {
        val ids = (130L..132L).map { contractId(it) }
        val formsOfFirst = listOf(contractForm(KEY_ONE, "e"), contractForm(KEY_TWO, "e"))
        unitOfWork.inTenant(A) { tx ->
            val forms = formsOf(*formsOfFirst.toTypedArray())
            store.insertFixture(tx, A, contractObjectWith(ids[0], 1, "v1").carrying(forms), forms)
            store.updateFixture(tx, A, contractObjectWith(ids[0], 2, "v2").carrying(forms), 1)
            store.updateFixture(tx, A, contractObjectWith(ids[0], 3, "v3").carrying(forms), 2)
            store.insertFixture(tx, A, contractObjectWith(ids[1], 1, "zwei"))
            store.insertFixture(tx, A, contractObjectWith(ids[2], 1, "drei"))
        }
        val otherForm = contractForm(KEY_ONE, "z")
        insert(B, contractId(133), "von B", null, "z")
        val beforeB = stand(B, listOf(contractId(133)), listOf(otherForm.form))
        val counts = drain(A, 2)
        oracle(counts == listOf(2, 1, 0)) { "eraseTenant mit limit 2 nannte $counts statt [2, 1, 0]" }
        oracle(ids.all { find(A, it) == null && versions(A, it).isEmpty() } && page(A, null, LIMIT).isEmpty()) {
            "eraseTenant ließ ein Objekt oder seine Historie stehen"
        }
        oracle(byForm(A, *formsOfFirst.map { it.form }.toTypedArray()).isEmpty()) {
            "eraseTenant ließ Gleichheitsformen stehen"
        }
        oracle(formsOfFirst.all { countForms(A, it.keyId) == 0 }) { "eraseTenant ließ Formen eines Werts stehen" }
        insert(A, contractId(134), "wieder", null, "e")
        oracle(byForm(A, formsOfFirst[0].form) == entries(contractId(134))) {
            "nach eraseTenant ist die Gleichheitsform nicht wieder frei für ein anderes Objekt"
        }
        oracle(pending(A) == rest) { "eraseTenant änderte die ausstehenden Einträge: ${pending(A)}" }
        unitOfWork.inTenant(A) { tx -> store.recordDeletion(tx, A, confirmed) }
        oracle(pending(A) == rest) { "eraseTenant entfernte das Löschprotokoll: ein bestätigter Eintrag steht an" }
        oracle(stand(B, listOf(contractId(133)), listOf(otherForm.form)) == beforeB) { "eraseTenant unter A änderte B" }
    }
}
