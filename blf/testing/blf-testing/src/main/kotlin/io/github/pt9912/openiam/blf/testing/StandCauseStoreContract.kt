package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/** Der Aufbau verwendet denselben Objekt-, Relations- und Ursachenspeicher in der [unitOfWork]. */
class StandCauseStoreSubject(
    val unitOfWork: UnitOfWork,
    val store: StandCauseStore,
    val objects: ObjectStore,
    val relations: RelationStore,
    val timing: ContractTiming = ContractTiming(),
    val legacyObject: (Transaction, ObjectInstance) -> Unit,
)

/** Vertragsfälle zu den Urheberträgern (SPEC-441 Nr. 4 g)/9 und SPEC-304 Nr. 1). */
object StandCauseStoreContract {
    const val PORT_ID = "stand-cause-store"
    private const val TYPE = STORE_OBJECT_TYPE
    private const val MEMBER = "name"
    private const val ADDED = "later"
    private val ID = contractId(1)
    private val ID_ONLY_IN_B = contractId(2)
    private val actor = ActorRecord("https://example.invalid/contract", "writer")
    private val first = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor))
    private val second = CauseSet.of(setOf(CauseOrigin.APPROVAL), setOf(actor.copy(checked = true)))
    private val operation = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val unknown = CauseSet.of(operation.origins, operation.actors, unknown = true)
    private val position = StandKey.Position(TYPE, ID, MEMBER)
    private val anchor = StandKey.Position(TYPE, ID)

    /** Führt die Fälle gegen den benannten Adapter aus, mit einem frischen Aufbau je Fall. */
    fun run(adapterId: String, factory: () -> StandCauseStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-29", ::baseCases).partial(
            "ohne Objekt-/Relationsspeicherschreiben, Zuweisungsschreiber, Link (315), Offers (561), Protection (563), " +
                "Bestätigung (562)",
        ),
        ContractCase("PERS-CT-18", ::scopeIsChecked),
        ContractCase("ISO-01", ::readsStayInTenant),
        ContractCase("ISO-03", ::writesStayInTenant),
    )

    private fun StandCauseStoreSubject.seedLegacy(tenantId: TenantId, id: Long = 1) =
        unitOfWork.inTenant(tenantId) { tx ->
            legacyObject(tx, ObjectInstance(tenantId, contractId(id), TYPE, "", 1,
                mapOf(MEMBER to TypedValue.Text("Bestand"))))
        }

    private fun StandCauseStoreSubject.setup(tenantId: TenantId) = unitOfWork.inTenant(tenantId) { tx ->
        store.recordSetup(tx, tenantId, TYPE, setOf(MEMBER, RELATION_MANY, "code"))
    }

    private fun StandCauseStoreSubject.read(tenantId: TenantId, stand: StandKey) =
        unitOfWork.read(tenantId) { tx -> store.read(tx, tenantId, stand) }

    private fun StandCauseStoreSubject.unite(tenantId: TenantId, stand: StandKey, causes: CauseSet) =
        unitOfWork.inTenant(tenantId) { tx -> store.unite(tx, tenantId, stand, causes) }

    private fun union(left: CauseSet, right: CauseSet) = CauseSet.of(
        left.origins + right.origins, left.actors + right.actors, left.unknown || right.unknown,
    )

    /** @spec PERS-CT-29 Einrichtungsstand, erstmaliges Lesen und Vereinigen, Wiederholung, Abbruch und Transaktion */
    private fun baseCases(subject: StandCauseStoreSubject) = with(subject) {
        seedLegacy(A)
        oracle(read(A, position) == unknown) { "fehlende Position liefert unknown" }
        setup(A)
        val added = StandKey.Position(TYPE, ID, ADDED)
        val edge = StandKey.Edges(TYPE, ID, RELATION_MANY)
        oracle(read(A, anchor) == unknown && read(A, position) == unknown && read(A, edge) == unknown) {
            "Einrichtung übernimmt unbekannte Urheber von Bestandsposition und Kantenmenge"
        }
        oracle(read(A, added) == operation) { "später hinzugefügte Position übernimmt OPERATION" }
        unite(A, position, first)
        unite(A, edge, first)
        unite(A, added, second)
        oracle(read(A, position) == union(unknown, first) && read(A, edge) == union(unknown, first)) {
            "erste Vereinigung erhält die unbekannte Ersatzmenge"
        }
        oracle(read(A, added) == union(operation, second)) { "OPERATION bleibt bei erster Vereinigung erhalten" }
        unitOfWork.inTenant(A) { tx -> store.recordSetup(tx, A, TYPE, setOf(ADDED)) }
        oracle(read(A, position) == union(unknown, first)) { "erneute Einrichtung erhält bestehende Mengen" }
        oracle(read(A, StandKey.Position(TYPE, ID, "code")) == unknown) { "die erneute Einrichtung änderte die Mitglieder" }
        oracle(read(A, StandKey.Position(TYPE, ID, "another")) == operation) { "fehlende Position ist OPERATION" }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            store.unite(tx, A, position, second)
            oracle(store.read(tx, A, position) == union(union(unknown, first), second)) {
                "die schreibende Transaktion liest ihre eigene Vereinigung"
            }
        }
        oracle(read(A, position) == union(unknown, first)) { "Abbruch hat die Urhebermenge verändert" }
        concurrentUnion(subject)
        eraseBounded(subject)
        assignmentRemoval(subject)
    }

    private fun concurrentUnion(subject: StandCauseStoreSubject) = with(subject) {
        val additional = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN),
            setOf(ActorRecord("https://example.invalid/contract", "source")))
        lateinit var other: Background<Unit>
        unitOfWork.inTenant(A) { tx ->
            store.unite(tx, A, position, second)
            other = Background(timing) { arrival ->
                unitOfWork.inTenant(A) { otherTx ->
                    arrival.reached()
                    store.unite(otherTx, A, position, additional)
                }
            }
            oracle(other.stillWaiting()) { "zweite Vereinigung wartet nicht auf den festgeschriebenen Stand" }
        }
        other.result()
        oracle(read(A, position) == union(union(union(unknown, first), second), additional)) {
            "die beiden festgeschriebenen Transaktionen haben einen Urheber verloren"
        }
    }

    private fun eraseBounded(subject: StandCauseStoreSubject) = with(subject) {
        unitOfWork.inTenant(A) { tx ->
            for (limit in listOf(0, -1)) {
                val result = runCatching { store.eraseTenant(tx, A, limit) }
                oracle(result.exceptionOrNull() is IllegalArgumentException) { "nichtpositive Grenze wurde angenommen" }
            }
            oracle(store.eraseTenant(tx, A, 2) == 2) { "erste Erasure-Seite zählt zwei Träger" }
            oracle(store.eraseTenant(tx, A, 20) == 3) { "restliche drei Träger einschließlich Einrichtung fehlen" }
            oracle(store.eraseTenant(tx, A, 20) == 0) { "nach Erasure ist ein Träger übrig" }
        }
    }

    private fun assignmentRemoval(subject: StandCauseStoreSubject) = with(subject) {
        val identity = contractId(10)
        val role = contractId(11)
        val otherRole = contractId(12)
        val assignment = StandKey.Assignments(identity, role)
        val otherAssignment = StandKey.Assignments(identity, otherRole)
        for (tenantId in listOf(A, B)) {
            unitOfWork.inTenant(tenantId) { tx ->
                legacyObject(tx, ObjectInstance(tenantId, identity, "identity", "", 1, emptyMap()))
                legacyObject(tx, ObjectInstance(tenantId, role, "role", "", 1, emptyMap()))
                legacyObject(tx, ObjectInstance(tenantId, otherRole, "role", "", 1, emptyMap()))
                store.recordSetup(tx, tenantId, "identity", emptySet())
                store.recordSetup(tx, tenantId, "role", emptySet())
            }
        }
        oracle(read(A, assignment) == unknown) { "Zuweisungslage übernimmt den Träger der Identität" }
        unite(A, assignment, first)
        unite(A, otherAssignment, second)
        unite(B, assignment, second)
        unitOfWork.inTenant(A) { tx ->
            oracle(!objects.delete(tx, A, "role", role, 2)) { "veraltete Rolle wurde gelöscht" }
        }
        oracle(read(A, assignment) == union(unknown, first)) { "veraltete Löschung entfernte Urheber" }
        unitOfWork.inTenant(A) { tx ->
            oracle(objects.delete(tx, A, "role", role, 1)) { "Rolle wurde nicht gelöscht" }
        }
        oracle(read(A, assignment) == unknown && read(A, otherAssignment) == union(unknown, second)) {
            "Rollenlöschung entfernt genau ihre Zuweisungslage"
        }
        oracle(read(B, assignment) == union(unknown, second)) { "Rollenlöschung verändert einen anderen Mandanten" }
        unitOfWork.inTenant(A) { tx ->
            oracle(objects.delete(tx, A, "identity", identity, 1)) { "Identität wurde nicht gelöscht" }
        }
        oracle(read(A, otherAssignment) == unknown) { "Identitätslöschung lässt einen Urheberträger bestehen" }
        unitOfWork.inTenant(B) { tx ->
            oracle(objects.eraseTenant(tx, B, 20) == 3) { "Mandantentilgung zählt die ganzen Objekte" }
            oracle(store.read(tx, B, assignment) == unknown) { "Objekttilgung lässt die Zuweisungslage bestehen" }
            oracle(store.eraseTenant(tx, B, 20) == 2) { "die zwei Einrichtungsstände bleiben bis zur eigenen Tilgung" }
            oracle(store.eraseTenant(tx, B, 20) == 0) { "ein Urheberträger bleibt nach Tilgung bestehen" }
        }
    }

    /** @spec ISO-01 */
    private fun readsStayInTenant(subject: StandCauseStoreSubject) = with(subject) {
        seedLegacy(A)
        seedLegacy(B)
        seedLegacy(B, 2)
        setup(A)
        setup(B)
        unite(A, position, first)
        unite(B, position, second)
        val onlyB = StandKey.Position(TYPE, ID_ONLY_IN_B, MEMBER)
        unite(B, onlyB, second)
        oracle(read(A, position) == union(unknown, first) && read(B, position) == union(unknown, second)) {
            "Lesung vermischt Träger der beiden Mandanten"
        }
        oracle(read(A, onlyB) == read(A, StandKey.Position(TYPE, contractId(3), MEMBER))) {
            "fehlende Kennung unterscheidet sich von einer allein in B vorhandenen"
        }
    }

    /** @spec ISO-03 */
    private fun writesStayInTenant(subject: StandCauseStoreSubject) = with(subject) {
        seedLegacy(A)
        seedLegacy(B)
        setup(A)
        setup(B)
        unite(B, position, second)
        oracle(read(A, position) == unknown) { "vor der Schreibung gilt die eigene Ersatzmenge" }
        unite(A, position, first)
        oracle(read(A, position) == union(unknown, first) && read(B, position) == union(unknown, second)) {
            "Fortschreibung verwendet den eigenen Ausgangsstand"
        }
        unitOfWork.inTenant(A) { tx -> oracle(store.eraseTenant(tx, A, 20) == 3) { "drei Datensätze in A erwartet" } }
        oracle(read(B, position) == union(unknown, second)) { "Erasure in A veränderte Urheber in B" }
        oracle(read(A, position) == unknown) { "Erasure in A hat den Träger nicht entfernt" }
    }

    /** @spec PERS-CT-18 */
    private fun scopeIsChecked(subject: StandCauseStoreSubject) = with(subject) {
        seedLegacy(A)
        seedLegacy(B)
        setup(A)
        val operations: List<(Transaction) -> Unit> = listOf(
            { tx -> store.read(tx, B, position) },
            { tx -> store.unite(tx, B, position, second) },
            { tx -> store.recordSetup(tx, B, TYPE, setOf(ADDED)) },
            { tx -> store.eraseTenant(tx, B, 20) },
        )
        operations.forEach { operation ->
            expectScopeViolation("StandCauseStore mit fremdem Mandanten", listOf(B.value)) {
                unitOfWork.inTenant(A) { tx ->
                    store.unite(tx, A, position, first)
                    operation(tx)
                }
            }
            oracle(read(B, position) == unknown && read(A, position) == unknown) {
                "ScopeViolation hat einen Träger verändert"
            }
        }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            store.recordSetup(tx, B, TYPE, setOf(MEMBER, RELATION_MANY))
            oracle(store.read(tx, B, StandKey.Position(TYPE, ID, ADDED)) == operation) { "Installation richtet B nicht ein" }
            store.unite(tx, B, position, second)
            oracle(store.read(tx, B, position) == union(unknown, second)) { "Installation liest B nicht" }
            oracle(store.eraseTenant(tx, B, 20) == 3) { "Installation entfernt nicht den Bestand von B" }
        }
    }
}
