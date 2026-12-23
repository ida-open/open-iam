package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Aufbau der Fälle von `ObjectStore`: die `UnitOfWork`, der Speicher und der `RelationStore`, über den der Fall
 * `OBJECT_REFERENCED` eine eingehende Relation herstellt. Den Zustand stellt jeder Fall über die Operationen her und
 * liest ihn über `find`, `versions`, `page`, `pageByValue` und `pendingDeletions`; der Aufrufer legt die Mandanten
 * [ContractTenants.A] und [ContractTenants.B] an.
 *
 * Der Aufrufer deklariert den Typ `contract_object` mit den Attributen `name` (Text), `code` (Text, `@Unique`) und
 * `email` (Text, `DETERMINISTIC` und `@Unique`, Gleichheitsformen in der Formtabelle), `phone` (Text,
 * `DETERMINISTIC`, Gleichheitsformen in der Formtabelle), `amount` (DECIMAL(4,2)), `dueDate` (DATE) und
 * `scheduledAt` (DATETIME, UTC mit Mikrosekunden) sowie die Relationsarten
 * `contract_relation` und `contract_relation_single` (`max` 1) von `contract_object` nach `contract_object`.
 */
class ObjectStoreSubject(
    val unitOfWork: UnitOfWork, val store: ObjectStore, val relations: RelationStore,
    val versionProvenance: ObjectVersionProvenanceStore? = store as? ObjectVersionProvenanceStore,
    val openReader: (Set<String>, Set<String>) -> ObjectStoreReader,
)

/** Neue Lesekomposition über derselben Datenhaltung; die Kennungen stammen aus ihrer wirksamen Registrierung. */
class ObjectStoreReader(
    val unitOfWork: UnitOfWork, val store: ObjectStore, val registeredTypes: Set<String>,
    val registeredRelations: Set<String>,
)

/** Fälle des Ports `ObjectStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 4 und Nr. 9 und SPEC-304 Nr. 1. */
object ObjectStoreContract {
    const val PORT_ID = "object-store"
    private const val LIMIT = OBJECT_LIMIT
    private val OLDEST = OBJECT_OLDEST

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ObjectStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-04", ::violationsAreReported).partial(
            "ohne RELATION_INVALID für zweite Relation bei max 1 oder ein fehlendes Ende (Fall des RelationStore)",
        ),
        ContractCase("PERS-CT-18", ::scopeIsChecked),
        ContractCase("PERS-CT-20", ObjectStoreRules::orderAndHistory),
        ContractCase("PERS-CT-21", ObjectStoreRules::equalityForms),
        ContractCase("PERS-CT-22") { subject ->
            ObjectStoreRules.deletionLogAndErase(subject)
            replaySubjectContract(subject)
        },
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-02", ObjectStoreIsolation::selectionsStayInTheTenant),
        ContractCase("ISO-03", ObjectStoreIsolation::changesStayInTheTenant),
        ContractCase("ISO-04", ObjectStoreIsolation::uniquenessIsPerTenant),
        ContractCase("ISO-06", ObjectStoreIsolation::deletionLogIsPerTenant).partial(
            "nur das Löschprotokoll; Aufträge, Outbox, Audit-Kette, Tresor und Schlüsselsatz in den Fällen ihrer Ports",
        ),
    )

    /** Die Formen, die `abortKeepsNothing` anlegt und ersetzt. */
    private val abortForms = listOf(
        contractForm(KEY_ONE, "a").form, contractForm(KEY_ONE, "b").form, contractForm(KEY_TWO, "b").form,
    )

    /**
     * `PERS-CT-01`: Abbruch nach jedem Schreibvorgang lässt Objekt, Historie, Gleichheitsformen und Löschprotokoll wie
     * vor der Transaktion, auch die Formen je Wert; festgeschrieben sind sie sichtbar.
     */
    private fun abortKeepsNothing(subject: ObjectStoreSubject) = with(subject) {
        val id = contractId(1)
        val other = contractId(2)
        abortedCreation(id)
        abortedRemoval(id, other)
        abortedDeletionLog(other)
    }

    private fun ObjectStoreSubject.abortedCreation(id: UUID) {
        val creation = listOf<(Transaction) -> Unit>(
            { tx ->
                val forms = formsOf(contractForm(KEY_ONE, "a"), contractForm(KEY_TWO, "a"))
                store.insertFixture(tx, A, contractObjectWith(id, 1, "eins", "c1").carrying(forms), forms)
            },
            { tx ->
                val forms = formsOf(contractForm(KEY_ONE, "a"))
                oracle(store.updateFixture(tx, A, contractObjectWith(id, 2, "zwei", "c1").carrying(forms), 1, forms)) {
                    "update mit gültiger Version ist false"
                }
            },
            { tx ->
                val forms = formsOf(contractForm(KEY_ONE, "b"), contractForm(KEY_TWO, "b"))
                oracle(store.updateFixture(tx, A, contractObjectWith(id, 3, "drei", "c1").carrying(forms), 2, forms)) {
                    "update mit gültiger Version ist false"
                }
            },
        )
        val untouched = stand(A, listOf(id), abortForms)
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), creation, "ObjectStore") {
            stand(A, listOf(id), abortForms) == untouched
        }
        unitOfWork.inTenant(A) { tx -> creation.forEach { it(tx) } }
        oracle(find(A, id) == contractObjectWith(id, 3, "drei", "c1").carrying(formsOf(contractForm(KEY_ONE, "b")))) {
            "festgeschriebene Schreibvorgänge nicht sichtbar"
        }
        oracle(versions(A, id).map { it.version } == listOf(1L, 2L, 3L)) {
            "die Historie führt nicht die Versionen 1 bis 3"
        }
        oracle(byForm(A, contractForm(KEY_ONE, "b").form) == entries(id, version = 3)) { "die Form von update fehlt" }
        oracle(byForm(A, contractForm(KEY_ONE, "a").form).isEmpty()) { "die ersetzte Form ist noch auffindbar" }
    }

    private fun ObjectStoreSubject.abortedRemoval(id: UUID, other: UUID) {
        val entry = DeletionEntry(A, id, OLDEST)
        val committed = stand(A, listOf(id, other), abortForms)
        val removal = listOf<(Transaction) -> Unit>(
            { tx ->
                oracle(store.removeForms(tx, A, STORE_OBJECT_TYPE, FORM_ATTRIBUTE, KEY_ONE, LIMIT) == 3) {
                    "removeForms entfernte nicht die geltende Form von $KEY_ONE und je Wert eine"
                }
            },
            { tx -> oracle(store.delete(tx, A, STORE_OBJECT_TYPE, id, 3)) { "delete mit gültiger Version ist false" } },
            { tx -> store.recordDeletion(tx, A, entry) },
            { tx -> store.confirmArchived(tx, A, entry) },
        )
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), removal, "ObjectStore") {
            stand(A, listOf(id, other), abortForms) == committed
        }
        unitOfWork.inTenant(A) { tx -> removal.forEach { it(tx) } }
        oracle(find(A, id) == null && versions(A, id).isEmpty() && byForm(A, *abortForms.toTypedArray()).isEmpty()) {
            "delete festgeschrieben ließ Objekt, Historie oder Formen stehen"
        }
        oracle(countForms(A, KEY_TWO) == 0) { "delete ließ Formen eines Werts stehen" }
        oracle(pending(A).isEmpty()) { "recordDeletion und confirmArchived in einer Transaktion ließen einen Eintrag" }
    }

    private fun ObjectStoreSubject.abortedDeletionLog(other: UUID) {
        val entry = DeletionEntry(A, contractId(3), OLDEST)
        unitOfWork.inTenant(A) { tx -> store.recordDeletion(tx, A, entry) }
        oracle(pending(A) == listOf(entry)) { "festgeschriebenes recordDeletion ist nicht ausstehend" }
        oracle(pendingCount(A) == 1L) { "festgeschriebener Rückstand" }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            store.confirmArchived(tx, A, entry)
            oracle(store.countPendingDeletions(tx, A) == 0L) { "Bestätigung im eigenen Transaktionsbestand" }
        }
        oracle(pendingCount(A) == 1L) { "Abbruch erhält Rückstand" }
        oracle(pending(A) == listOf(entry)) { "abgebrochenes confirmArchived entfernte den ausstehenden Eintrag" }
        insert(A, other, "bleibt")
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            oracle(store.eraseTenant(tx, A, LIMIT) > 0) { "eraseTenant entfernte kein Objekt" }
        }
        oracle(find(A, other) != null && pending(A) == listOf(entry)) { "abgebrochenes eraseTenant wirkte" }
        unitOfWork.inTenant(A) { tx -> store.confirmArchived(tx, A, entry) }
        oracle(pending(A).isEmpty() && pendingCount(A) == 0L) {
            "confirmArchived festgeschrieben ließ den Eintrag ausstehend"
        }
    }

    /**
     * `PERS-CT-04`: Eine `expectedVersion` über der gespeicherten Version ist bei `update` und `delete` `false` und
     * lässt Stand, Historie und Gleichheitsformen unverändert; eine darunter ist `false` und lässt den Stand von `find`
     * unverändert, Historie und Gleichheitsformen prüft der Fall dabei nicht. Ein doppelter `@Unique`-Wert ist bei
     * `insert`, `update` und in den Gleichheitsformen `UNIQUENESS_VIOLATED`; das Löschen eines Objekts mit ein- oder
     * ausgehender Relation ist `OBJECT_REFERENCED`. Nach dem Entfernen der Relation entfernt `delete` Objekt, Historie
     * und Gleichheitsformen.
     */
    private fun violationsAreReported(subject: ObjectStoreSubject) = with(subject) {
        val first = contractId(10)
        val second = contractId(11)
        val third = contractId(12)
        insert(A, first, "erstes", "c-10", "x")
        insert(A, second, "zweites", "c-11")
        staleVersionsChangeNothing(first)
        duplicatesAreRefused(first, second, third)
        olderVersionsChangeNothing(first)
        referencedObjectsStay(first, second, third)
    }

    private fun ObjectStoreSubject.staleVersionsChangeNothing(first: UUID) {
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.updateFixture(tx, A, contractObjectWith(first, 2, "neu", "c-10"), 5)) {
                "update mit veralteter Version ist true"
            }
            oracle(!store.delete(tx, A, STORE_OBJECT_TYPE, first, 5)) { "delete mit veralteter Version ist true" }
        }
        val stored = contractObjectWith(first, 1, "erstes", "c-10").carrying(formsOf(contractForm(KEY_ONE, "x")))
        oracle(find(A, first) == stored && versions(A, first).size == 1) {
            "update oder delete mit veralteter Version änderte den Stand"
        }
        oracle(byForm(A, contractForm(KEY_ONE, "x").form) == entries(first)) {
            "delete mit veralteter Version änderte die Formen"
        }
    }

    private fun ObjectStoreSubject.olderVersionsChangeNothing(first: UUID) {
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.updateFixture(tx, A, contractObjectWith(first, 3, "neu", "c-10"), 1)) {
                "update mit einer Version unter der gespeicherten ist true"
            }
            oracle(!store.delete(tx, A, STORE_OBJECT_TYPE, first, 1)) {
                "delete mit einer Version unter der gespeicherten ist true"
            }
        }
        val stored = contractObjectWith(first, 2, "erstes", "c-10").carrying(formsOf(contractForm(KEY_ONE, "x")))
        oracle(find(A, first) == stored) {
            "update oder delete mit einer Version unter der gespeicherten änderte den Stand"
        }
    }

    private fun ObjectStoreSubject.duplicatesAreRefused(first: UUID, second: UUID, third: UUID) {
        fun unique(what: String, attribute: String, call: (Transaction) -> Unit) =
            expectViolation(what, StoreViolationCode.UNIQUENESS_VIOLATED, STORE_OBJECT_TYPE, attribute) {
                unitOfWork.inTenant(A) { tx -> call(tx) }
            }
        val formX = formsOf(contractForm(KEY_ONE, "x"))
        // Der eigene Wert steht unter KEY_TWO; allein die Form unter KEY_ONE gehört schon dem ersten Objekt.
        val alsoX = formsOf(contractForm(KEY_TWO, "x"), contractForm(KEY_ONE, "x"))
        unique("insert mit doppeltem Wert", CODE_ATTRIBUTE) { tx ->
            store.insertFixture(tx, A, contractObjectWith(third, 1, "drittes", "c-10"))
        }
        unique("update auf einen doppelten Wert", CODE_ATTRIBUTE) { tx ->
            store.updateFixture(tx, A, contractObjectWith(second, 2, "zweites", "c-10"), 1)
        }
        unique("insert mit doppelter Form", FORM_ATTRIBUTE) { tx ->
            store.insertFixture(tx, A, contractObjectWith(third, 1, "drittes", "c-12").carrying(alsoX), alsoX)
        }
        unique("update auf eine doppelte Form", FORM_ATTRIBUTE) { tx ->
            store.updateFixture(tx, A, contractObjectWith(second, 2, "zweites", "c-11").carrying(alsoX), 1, alsoX)
        }
        oracle(find(A, third) == null && find(A, second) == contractObjectWith(second, 1, "zweites", "c-11")) {
            "eine verletzte Eindeutigkeit ließ einen Schreibvorgang stehen"
        }
        val own = contractObjectWith(first, 2, "erstes", "c-10").carrying(formX)
        unitOfWork.inTenant(A) { tx ->
            oracle(store.updateFixture(tx, A, own, 1, formX)) {
                "update mit dem eigenen Wert und der eigenen Form ist false"
            }
        }
    }

    private fun ObjectStoreSubject.referencedObjectsStay(first: UUID, second: UUID, third: UUID) {
        val link = RelationInstance(A, contractId(13), RELATION_MANY, first, second, 1)
        unitOfWork.inTenant(A) { tx -> relations.insert(tx, A, link, fixtureOperationCauses) }
        rejectsDeleteWithRelation(second, 1, "eingehend")
        rejectsDeleteWithRelation(first, 2, "ausgehend")
        oracle(unitOfWork.read(A) { tx -> relations.find(tx, A, RELATION_MANY, link.relationId) } == link) {
            "ein abgewiesenes delete entfernte die Relation"
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(relations.delete(tx, A, RELATION_MANY, link.relationId, 1, fixtureOperationCauses)) { "delete der Relation ist false" }
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.delete(tx, A, STORE_OBJECT_TYPE, first, 2)) { "delete mit gültiger Version ist false" }
        }
        oracle(find(A, first) == null && versions(A, first).isEmpty()) { "delete ließ Objekt oder Historie stehen" }
        oracle(byForm(A, contractForm(KEY_ONE, "x").form).isEmpty()) { "delete ließ die Gleichheitsform stehen" }
        oracle(countForms(A, KEY_ONE) == 0) { "delete ließ Formen eines Werts stehen" }
        oracle(find(A, second) != null) { "delete entfernte ein anderes Objekt" }
        insert(A, third, "drittes", "c-10", "x")
        oracle(byForm(A, contractForm(KEY_ONE, "x").form) == entries(third)) {
            "nach delete ist der Wert oder die Form nicht wieder frei für ein anderes Objekt"
        }
    }

    private fun ObjectStoreSubject.rejectsDeleteWithRelation(id: UUID, version: Long, direction: String) {
        val before = find(A, id)
        val history = versions(A, id)
        expectViolation("delete mit Relation ($direction)", StoreViolationCode.OBJECT_REFERENCED, STORE_OBJECT_TYPE) {
            unitOfWork.inTenant(A) { tx -> store.delete(tx, A, STORE_OBJECT_TYPE, id, version) }
        }
        oracle(find(A, id) == before && versions(A, id) == history) {
            "OBJECT_REFERENCED bei Relation ($direction) änderte Objekt oder Historie"
        }
    }

    /** Alle Operationen mit dem Mandanten [t], in einer Folge, die in jedem Geltungsraum von [t] gelingt. */
    private fun ObjectStoreSubject.operations(
        t: TenantId,
        id: UUID,
        fresh: UUID,
    ): List<Pair<String, (Transaction) -> Unit>> {
        val entry = DeletionEntry(t, fresh, OLDEST.plusSeconds(1))
        return listOf(
            "typeOf" to { tx -> store.typeOf(tx, t, id) },
            "find" to { tx -> store.find(tx, t, STORE_OBJECT_TYPE, id, false) },
            "insert" to { tx ->
                val forms = formsOf(contractForm(KEY_ONE, "n"))
                store.insertFixture(tx, t, contractObjectWith(fresh, 1, "neu", tenantId = t).carrying(forms), forms)
            },
            "update" to { tx ->
                val forms = formsOf(contractForm(KEY_ONE, "m"))
                store.updateFixture(tx, t, contractObjectWith(fresh, 2, "neu", tenantId = t).carrying(forms), 1, forms)
            },
            "delete" to { tx -> store.delete(tx, t, STORE_OBJECT_TYPE, fresh, 2) },
            "versions" to { tx -> store.versions(tx, t, STORE_OBJECT_TYPE, id) },
            "page" to { tx -> store.page(tx, t, STORE_OBJECT_TYPE, null, 1) },
            "pageByValue COLUMN" to { tx ->
                store.pageByValue(tx, t, STORE_OBJECT_TYPE, "name", ValueMatch.COLUMN, listOf(TypedValue.Text("x")), null, 1)
            },
            "pageByValue FORM_TABLE" to { tx ->
                store.pageByValue(
                    tx, t, STORE_OBJECT_TYPE, FORM_ATTRIBUTE, ValueMatch.FORM_TABLE, listOf(TypedValue.Text("x")), null, 1,
                )
            },
            "removeForms" to { tx -> store.removeForms(tx, t, STORE_OBJECT_TYPE, FORM_ATTRIBUTE, KEY_ONE, 1) },
            "recordDeletion" to { tx -> store.recordDeletion(tx, t, entry) },
            "pendingDeletions" to { tx -> store.pendingDeletions(tx, t, 1) },
            "countPendingDeletions" to { tx -> store.countPendingDeletions(tx, t) },
            "confirmArchived" to { tx -> store.confirmArchived(tx, t, entry) },
            "eraseTenant" to { tx -> store.eraseTenant(tx, t, 1) },
        )
    }

    /**
     * `PERS-CT-18`: In `TENANT(A)` ist jede Operation mit dem Mandanten B eine `ScopeViolation` ohne Kennung in der
     * Meldung, ohne Wirkung auf B und ohne Spur in A; ebenso ein Eintrag des Löschprotokolls mit dem Mandanten B in A,
     * auch in der Installation (SPEC-441 Nr. 2 g) (3)); ebenso `insert` und `update` mit einem Datensatz des Mandanten
     * B im Mandanten A. In der Installation gelingt jede Operation, ebenso die Aufrufe mit A in `TENANT(A)`.
     */
    private fun scopeIsChecked(subject: ObjectStoreSubject) = with(subject) {
        val ownA = contractId(60)
        val ownB = contractId(61)
        val marker = contractId(62)
        insert(A, ownA, "x", "a-60", "x")
        insert(B, ownB, "x", "b-61", "x")
        val entryB = DeletionEntry(B, ownB, OLDEST)
        unitOfWork.inTenant(B) { tx -> store.recordDeletion(tx, B, entryB) }
        val beforeB = stand(B, listOf(ownB), listOf(contractForm(KEY_ONE, "x").form))
        val beforeA = stand(A, listOf(ownA, marker), listOf(contractForm(KEY_ONE, "x").form))

        for ((name, call) in operations(B, ownB, contractId(63))) {
            expectScopeViolation("$name mit B in TENANT(A)", listOf(B.value)) {
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    store.insertFixture(tx, A, contractObjectWith(marker, 1, "marker"))
                    call(tx)
                }
            }
            oracle(stand(A, listOf(ownA, marker), listOf(contractForm(KEY_ONE, "x").form)) == beforeA) {
                "$name mit B in TENANT(A) rollte die Transaktion nicht zurück"
            }
            oracle(stand(B, listOf(ownB), listOf(contractForm(KEY_ONE, "x").form)) == beforeB) {
                "$name mit B in TENANT(A) änderte B"
            }
        }
        for (scope in listOf(TransactionScope.Tenant(A), TransactionScope.Installation)) {
            expectScopeViolation("recordDeletion mit dem Eintrag von B und tenantId A in $scope", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.recordDeletion(tx, A, entryB) }
            }
            expectScopeViolation("confirmArchived mit dem Eintrag von B und tenantId A in $scope", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.confirmArchived(tx, A, entryB) }
            }
        }
        oracle(pending(A).isEmpty() && pending(B) == listOf(entryB)) { "ein Eintrag mit fremdem Mandanten wirkte" }

        unitOfWork.execute(TransactionScope.Installation) { tx ->
            operations(B, ownB, contractId(63)).forEach { (_, call) -> call(tx) }
        }
        unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            operations(A, ownA, contractId(64)).forEach { (_, call) -> call(tx) }
        }
        oracle(page(B, null, LIMIT).isEmpty() && page(A, null, LIMIT).isEmpty()) {
            "eraseTenant in der Installation und in TENANT(A) entfernte nicht alle Objekte"
        }
        ObjectStoreRecordTenantContract.refusesARecordOfAnotherTenant(subject)
    }

    /**
     * `ISO-01`: Lesen nach Kennung und Auflisten unter A: die Kennung nur in B ist wie nicht vorhanden (`find`,
     * `typeOf`, `versions`, `page`); eine Kennung in A und B liefert den Stand von A; Anzahl, Cursor und Reihenfolge
     * verraten B nicht.
     */
    private fun readsStayInTheTenant(subject: ObjectStoreSubject) = with(subject) {
        val shared = contractId(4)
        val onlyB = contractId(5)
        val inA = unsigned(listOf(shared, contractId(20), contractId(21), contractId(22), highId(1)))
        inA.forEach { insert(A, it, "aus A") }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.updateFixture(tx, A, contractObjectWith(shared, 2, "aus A, neu"), 1)) {
                "update mit gültiger Version"
            }
        }
        unitOfWork.inTenant(B) { tx ->
            store.insertFixture(tx, B, contractObjectWith(shared, 7, "aus B", tenantId = B))
            store.insertFixture(tx, B, contractObjectWith(onlyB, 1, "nur B", tenantId = B))
            store.insertFixture(tx, B, contractObjectWith(contractId(23), 1, "nur B", tenantId = B))
            store.insertFixture(tx, B, contractObjectWith(highId(2), 1, "nur B", tenantId = B))
        }
        oracle(find(A, shared) == contractObjectWith(shared, 2, "aus A, neu")) {
            "unter A erscheint nicht der Stand von A"
        }
        oracle(find(A, onlyB) == null) { "die Kennung nur in B ist unter A nicht wie nicht vorhanden" }
        oracle(unitOfWork.read(A) { tx -> store.find(tx, A, STORE_OBJECT_TYPE, onlyB, true) } == null) {
            "find mit forUpdate unter A liefert die Kennung nur in B"
        }
        oracle(unitOfWork.read(A) { tx -> store.typeOf(tx, A, shared) } == STORE_OBJECT_TYPE) {
            "typeOf unter A kennt die Kennung von A nicht"
        }
        oracle(unitOfWork.read(A) { tx -> store.typeOf(tx, A, onlyB) } == null) {
            "typeOf unter A liefert den Typ eines Objekts nur in B"
        }
        oracle(unitOfWork.read(B) { tx -> store.typeOf(tx, B, onlyB) } == STORE_OBJECT_TYPE) {
            "typeOf unter B kennt die Kennung von B nicht"
        }
        oracle(versions(A, shared).map { it.name() } == listOf("aus A", "aus A, neu")) {
            "versions unter A nennt nicht allein die Historie von A: ${versions(A, shared).map { it.name() }}"
        }
        oracle(versions(A, onlyB).isEmpty()) { "versions unter A nennt die Historie eines Objekts nur in B" }

        val everything = collect(A, 2) { after, size -> page(A, after, size) }
        oracle(everything.map { it.id } == inA) { "page unter A liefert ${everything.map { it.id }}, erwartet $inA" }
        oracle(everything.first { it.id == shared }.version == 2L) { "page nennt nicht die version von A" }
        oracle(page(A, null, inA.size).map { it.id } == inA) { "page mit limit gleich der Zahl der Objekte weicht ab" }
        oracle(page(A, null, inA.size + 1).map { it.id } == inA) {
            "page mit limit über der Zahl der Objekte weicht ab"
        }
        oracle(page(A, null, 2).map { it.id } == inA.take(2)) { "page mit limit 2 weicht ab" }
        oracle(page(A, inA[1], 2).map { it.id } == inA.subList(2, 4)) {
            "page mit after liefert nicht die Einträge dahinter"
        }
        oracle(page(A, inA.last(), LIMIT).isEmpty()) { "page hinter dem letzten Eintrag ist nicht leer" }
        oracle(page(B, null, LIMIT).size == 4 && find(B, shared)?.version == 7L) {
            "B ist nach dem Lesen unter A verändert"
        }
    }
}
