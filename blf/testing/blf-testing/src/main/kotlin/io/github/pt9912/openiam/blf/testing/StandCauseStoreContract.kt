package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.ADDED
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.ID
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.MEMBER
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.TYPE
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.anchor
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.position
import java.math.BigDecimal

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
    private val ID_ONLY_IN_B = contractId(2)
    private val actor = ActorRecord("https://example.invalid/contract", "writer")
    private val first = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor))
    private val second = CauseSet.of(setOf(CauseOrigin.APPROVAL), setOf(actor.copy(checked = true)))
    private val operation = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val unknown = CauseSet.of(operation.origins, operation.actors, unknown = true)

    /** Führt die Fälle gegen den benannten Adapter aus, mit einem frischen Aufbau je Fall. */
    fun run(adapterId: String, factory: () -> StandCauseStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases(factory))

    private fun cases(factory: () -> StandCauseStoreSubject) = listOf(
        ContractCase<StandCauseStoreSubject>("PERS-CT-29") { subject ->
            baseCases(subject)
            val fixture = StandCauseConfirmationFixture(factory(), first, second, unknown)
            StandCauseConfirmationCases(fixture, first, unknown, operation).run()
        },
        ContractCase("PERS-CT-18", ::scopeIsChecked),
        ContractCase("ISO-01", ::readsStayInTenant),
        ContractCase("ISO-03", ::writesStayInTenant),
    )

    private fun StandCauseStoreSubject.read(tenantId: TenantId, stand: StandKey) =
        unitOfWork.read(tenantId) { tx -> store.read(tx, tenantId, stand, null) }

    private fun union(left: CauseSet, right: CauseSet) = CauseSet.of(
        left.origins + right.origins, left.actors + right.actors, left.unknown || right.unknown,
    )

    /** PERS-CT-29 Einrichtungsstand, erstmaliges Lesen und Vereinigen, Wiederholung, Abbruch und Transaktion */
    private fun baseCases(subject: StandCauseStoreSubject) = with(subject) {
        val fixture = StandCauseConfirmationFixture(subject, first, second, unknown)
        seedLegacy(A)
        oracle(read(A, position) == unknown) { "fehlende Position liefert unknown" }
        setup(A)
        val added = fixture.added
        val edge = fixture.edge
        oracle(read(A, anchor) == unknown && read(A, position) == unknown && read(A, edge) == unknown) {
            "Einrichtung übernimmt unbekannte Urheber von Bestandsposition und Kantenmenge"
        }
        oracle(read(A, added) == operation) { "später hinzugefügte Position übernimmt OPERATION" }
        fixture.writePositionsAndEdges()
        oracle(read(A, position) == union(unknown, first) && read(A, edge) == union(unknown, first)) {
            "erste Vereinigung erhält die unbekannte Ersatzmenge"
        }
        oracle(read(A, added) == union(operation, second)) { "OPERATION bleibt bei erster Vereinigung erhalten" }
        unitOfWork.inTenant(A) { tx -> store.recordSetup(tx, A, TYPE, setOf(ADDED)) }
        oracle(read(A, position) == union(unknown, first)) { "erneute Einrichtung erhält bestehende Mengen" }
        oracle(read(A, fixture.neighbor) == unknown) { "die erneute Einrichtung änderte die Mitglieder" }
        oracle(read(A, StandKey.Position(TYPE, ID, "another")) == operation) { "fehlende Position ist OPERATION" }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            store.unite(tx, A, position, second)
            oracle(store.read(tx, A, position, null) == union(union(unknown, first), second)) {
                "die schreibende Transaktion liest ihre eigene Vereinigung"
            }
        }
        oracle(read(A, position) == union(unknown, first)) { "Abbruch hat die Urhebermenge verändert" }
        concurrentUnion(subject)
        eraseBounded(subject)
        linkCases(fixture)
        assignmentRemoval(fixture)
        typedRemoval(subject)
        creation(subject)
        objectUpdate(subject)
        relationWrites(fixture)
        offerCases(fixture)
        protectionCases(fixture)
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

    /** PERS-CT-29 Angebotslage pro Art und Mandant, auch ohne Träger und nach Objektlöschung */
    private fun offerCases(fixture: StandCauseConfirmationFixture) = with(fixture.subject) {
        val offers = fixture.offers
        val other = fixture.otherOffers
        oracle(read(A, offers) == operation && read(B, offers) == operation) { "Ersatzmenge ohne Träger" }
        seedLegacy(A, 77)
        setup(A)
        oracle(read(A, offers) == operation) { "Einrichtung überträgt keinen Objektstand auf die Angebotslage" }
        unite(A, offers, first)
        oracle(read(A, other) == operation) { "Erste Vereinigung gilt nur für ihre Relationsart" }
        oracle(read(B, offers) == operation) { "Erste Vereinigung gilt nur für ihren Mandanten" }
        fixture.writeOffers()
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            store.unite(tx, A, offers, second)
            oracle(store.read(tx, A, offers, null) == union(union(first, unknown), second)) { "eigene Vereinigung" }
        }
        oracle(read(A, offers) == union(first, unknown)) { "Vereinigung, unknown und Abbruch" }
        oracle(read(A, other) == union(operation, second)) { "andere Art" }
        oracle(read(B, offers) == union(operation, second)) { "anderer Mandant" }
        unitOfWork.inTenant(A) { tx ->
            oracle(objects.delete(tx, A, TYPE, contractId(77), 1)) { "Objekt mit der Kennung der Art löschen" }
        }
        oracle(read(A, offers) == union(first, unknown)) { "Angebotslage bleibt beim Löschen erhalten" }
        unitOfWork.inTenant(A) { tx -> store.eraseTenant(tx, A, 20) }
        oracle(read(A, offers) == operation && read(B, offers) == union(operation, second)) { "Tilgung je Mandant" }
        concurrentFirstUnion(this, StandKey.Offers(RELATION_MANY))
    }

    /** PERS-CT-29 Schutzlage je Typ, Mitglied und Mandant, mit und ohne Einrichtung. */
    private fun protectionCases(fixture: StandCauseConfirmationFixture) = with(fixture.subject) {
        val name = fixture.nameProtection
        val relation = fixture.relationProtection
        val otherType = fixture.otherProtection
        oracle(read(A, name) == operation && read(B, name) == operation) { "Schutzlage ohne Einrichtung" }
        seedLegacy(A, 78)
        setup(A)
        oracle(read(A, name) == operation && read(A, relation) == operation) { "Schutzlage nach Einrichtung" }
        fixture.writeProtection()
        oracle(read(B, name) == operation) { "Schutzlage im anderen Mandanten" }
        unite(B, name, second)
        oracle(read(A, name) == union(operation, first)) { "Schutzlage des Attributs" }
        oracle(read(A, relation) == union(operation, second)) { "Schutzlage der Relationsart" }
        oracle(read(A, otherType) == unknown) { "gleichnamiges Attribut am anderen Typ" }
        unitOfWork.inTenant(A) { tx ->
            oracle(objects.delete(tx, A, TYPE, contractId(78), 1)) { "Objekt mit geschütztem Mitglied löschen" }
        }
        oracle(read(A, name) == union(operation, first)) { "Schutzlage bleibt beim Löschen erhalten" }
        unitOfWork.inTenant(A) { tx -> store.eraseTenant(tx, A, 20) }
        oracle(read(A, name) == operation && read(B, name) == union(operation, second)) { "Schutzlage nach Tilgung" }
        concurrentFirstUnion(this, name)
    }

    private fun concurrentFirstUnion(subject: StandCauseStoreSubject, key: StandKey) = with(subject) {
        val additional = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN),
            setOf(ActorRecord("https://example.invalid/contract", "source")))
        lateinit var other: Background<Unit>
        unitOfWork.inTenant(A) { tx ->
            store.unite(tx, A, key, second)
            other = Background(timing) { arrival ->
                unitOfWork.inTenant(A) { otherTx ->
                    arrival.reached()
                    store.unite(otherTx, A, key, additional)
                }
            }
            oracle(other.stillWaiting()) { "zweite Vereinigung wartet nicht auf den festgeschriebenen Stand" }
        }
        other.result()
        oracle(read(A, key) == union(union(operation, second), additional)) {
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

    private fun assignmentRemoval(fixture: StandCauseConfirmationFixture) = with(fixture.subject) {
        val assignment = fixture.assignment
        val otherAssignment = fixture.otherAssignment
        val role = assignment.roleId
        val identity = assignment.identityId
        fixture.setupAssignments()
        oracle(read(A, assignment) == unknown) { "Zuweisungslage übernimmt den Träger der Identität" }
        fixture.writeAssignments()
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
            oracle(store.read(tx, B, assignment, null) == unknown) { "Objekttilgung lässt die Zuweisungslage bestehen" }
            oracle(store.eraseTenant(tx, B, 20) == 2) { "die zwei Einrichtungsstände bleiben bis zur eigenen Tilgung" }
            oracle(store.eraseTenant(tx, B, 20) == 0) { "ein Urheberträger bleibt nach Tilgung bestehen" }
        }
    }

    /** PERS-CT-29 Verknüpfungslage, Ersatzmenge und Lebensdauer des Identitätsträgers. */
    private fun linkCases(fixture: StandCauseConfirmationFixture) = with(fixture.subject) {
        val link = fixture.link
        val laterLink = fixture.laterLink
        val id = link.identityId
        val later = laterLink.identityId
        oracle(read(A, link) == unknown && read(B, link) == unknown) { "fehlende Verknüpfungslage" }
        fixture.setupLinks()
        oracle(read(A, link) == unknown && read(B, link) == unknown) { "Ersatzmenge mit und ohne Einrichtung" }
        fixture.writeLinks()
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            store.unite(tx, A, link, second)
            oracle(store.read(tx, A, link, null) == union(union(unknown, first), second)) {
                "eigene Fortschreibung der Verknüpfungslage"
            }
        }
        oracle(read(A, link) == union(unknown, first) && read(B, link) == union(unknown, second)) {
            "Verknüpfungslagen bleiben nach Abbruch mandantenbezogen"
        }
        unitOfWork.inTenant(A) { tx ->
            fixture.insertLaterIdentity(tx)
            oracle(store.read(tx, A, laterLink, null) == first) { "später angelegte Identität erbt Erstursache" }
            store.unite(tx, A, laterLink, second)
        }
        oracle(read(A, laterLink) == union(first, second)) { "fortgeschriebene Verknüpfungslage" }
        unitOfWork.inTenant(A) { tx ->
            oracle(objects.delete(tx, A, "identity", id, 1)) { "Identität gelöscht" }
        }
        oracle(read(A, link) == unknown && read(B, link) == union(unknown, second) &&
            read(A, laterLink) == union(first, second)) { "Löschung entfernt genau den Träger der Identität" }
        unitOfWork.inTenant(A) { tx ->
            oracle(objects.delete(tx, A, "identity", later, 1)) { "zweite Identität gelöscht" }
            oracle(store.eraseTenant(tx, A, 20) == 1) { "nur der Einrichtungsdatensatz verbleibt" }
        }
        unitOfWork.inTenant(B) { tx ->
            oracle(objects.delete(tx, B, "identity", id, 1)) { "Identität in B gelöscht" }
            oracle(store.eraseTenant(tx, B, 20) == 0) { "Link-Träger ist mit der Identität beendet" }
        }
    }

    /** PERS-CT-29 tatsächliches Schreiben und Entfernen der Kantenmenge mit transaktionaler Urhebervereinigung */
    private fun relationWrites(fixture: StandCauseConfirmationFixture) = with(fixture.subject) {
        val relation = fixture.relation
        val stand = StandKey.Edges(TYPE, relation.sourceId, RELATION_MANY)
        fixture.insertRelation()
        oracle(read(A, stand) == union(unknown, first)) { "reguläre Kantenanlage vereinigt ihre Urheber" }
        unitOfWork.inTenant(A) { tx ->
            oracle(relations.find(tx, A, RELATION_MANY, relation.relationId) == relation) { "reguläre Kante fehlt" }
            oracle(!relations.delete(tx, A, RELATION_MANY, relation.relationId, 2, second)) {
                "Löschen einer nicht vorhandenen Version meldete einen Treffer"
            }
        }
        oracle(read(A, stand) == union(unknown, first)) { "fehlgeschlagene Löschung änderte den Stand" }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            oracle(relations.delete(tx, A, RELATION_MANY, relation.relationId, 1, second)) { "Kante ist löschbar" }
            oracle(store.read(tx, A, stand, null) == union(union(unknown, first), second)) {
                "Löschung vereinigt Urheber"
            }
        }
        oracle(read(A, stand) == union(unknown, first)) { "Rücklauf änderte die Kantenursache" }
        unitOfWork.inTenant(A) { tx ->
            oracle(relations.delete(tx, A, RELATION_MANY, relation.relationId, 1, second)) { "Kante ist löschbar" }
        }
        oracle(read(A, stand) == union(union(unknown, first), second)) { "entfernte Kante behält die Mengenherkunft" }
        oracle(unitOfWork.read(A) { tx -> relations.find(tx, A, RELATION_MANY, relation.relationId) } == null) {
            "entfernte Kante ist weiterhin gespeichert"
        }
    }

    /** PERS-CT-29 Die Objektlöschung bindet sämtliche Träger an den typisierten Objektschlüssel. */
    private fun typedRemoval(subject: StandCauseStoreSubject) = with(subject) {
        val id = contractId(30)
        val own = StandKey.Position(TYPE, id)
        val ownAttribute = StandKey.Position(TYPE, id, MEMBER)
        val ownEdges = StandKey.Edges(TYPE, id, RELATION_MANY)
        val other = StandKey.Position(OTHER_OBJECT_TYPE, id)
        val neighbor = ObjectInstance(A, id, OTHER_OBJECT_TYPE, "", 1, emptyMap())
        unitOfWork.inTenant(A) { tx ->
            legacyObject(tx, ObjectInstance(A, id, TYPE, "", 1, mapOf(MEMBER to TypedValue.Text("Typgebunden"))))
            legacyObject(tx, neighbor)
            store.recordSetup(tx, A, TYPE, emptySet())
            store.recordSetup(tx, A, OTHER_OBJECT_TYPE, emptySet())
        }
        unite(A, own, first)
        unite(A, ownAttribute, second)
        unite(A, ownEdges, first)
        unite(A, other, second)
        oracle(read(A, ownAttribute) != unknown && read(A, ownEdges) != unknown) {
            "Attributposition und deklarierte Kantenmenge tragen fortgeschriebene Urheber"
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(objects.delete(tx, A, TYPE, id, 1)) { "Objekt des genannten Typs ist löschbar" }
            oracle(objects.find(tx, A, OTHER_OBJECT_TYPE, id, false) == neighbor &&
                objects.versions(tx, A, OTHER_OBJECT_TYPE, id) == listOf(neighbor)) {
                "zweites typisiertes Objekt und Historie bleiben erhalten"
            }
        }
        oracle(read(A, own) == unknown && read(A, ownAttribute) == unknown && read(A, ownEdges) == unknown &&
            read(A, other) == union(unknown, second)) { "Objektträgerentfernung hält den zugehörigen Typ" }
        unitOfWork.inTenant(A) { tx ->
            oracle(objects.delete(tx, A, OTHER_OBJECT_TYPE, id, 1)) { "zweites typisiertes Objekt ist löschbar" }
        }
        oracle(read(A, other) == unknown) { "zweite Objektlöschung entfernt auch ihren Träger" }
    }

    /** PERS-CT-29 Die reguläre Objektanlage beginnt mit ihren tatsächlich gebundenen Urhebern. */
    private fun creation(subject: StandCauseStoreSubject) = with(subject) {
        val id = contractId(40)
        val instance = ObjectInstance(A, id, TYPE, "", 1, mapOf(MEMBER to TypedValue.Text("Anlage")))
        val anchor = StandKey.Position(TYPE, id)
        val attribute = StandKey.Position(TYPE, id, MEMBER)
        unitOfWork.inTenant(A) { tx ->
            val incomplete = runCatching { objects.insert(tx, A, instance, causes = mapOf("\$id" to first)) }
            oracle(incomplete.exceptionOrNull() is IllegalArgumentException) {
                "fehlende Anlageursache wurde angenommen"
            }
            oracle(objects.find(tx, A, TYPE, id, false) == null) { "unvollständige Anlage hatte eine Objektwirkung" }
            val additional = runCatching {
                objects.insert(tx, A, instance, causes = mapOf("\$id" to first, MEMBER to second, "code" to first))
            }
            oracle(additional.exceptionOrNull() is IllegalArgumentException) { "zusätzliche Anlageursache" }
            oracle(objects.find(tx, A, TYPE, id, false) == null) {
                "zusätzliche Anlageursache hatte eine Objektwirkung"
            }
        }
        unitOfWork.inTenant(A) { tx ->
            objects.insert(tx, A, instance, causes = mapOf("\$id" to first, MEMBER to second))
            oracle(store.read(tx, A, anchor, null) == first && store.read(tx, A, attribute, null) == second) {
                "die schreibende Transaktion liest die tatsächlichen Erstursachen"
            }
        }
        oracle(read(A, anchor) == first && read(A, attribute) == second) {
            "Anlageursachen sind vollständig gespeichert"
        }
        oracle(read(A, StandKey.Position(TYPE, id, ADDED)) == first) { "neue Position erbt die Ursache der Anlage" }
        oracle(read(A, StandKey.Edges(TYPE, id, RELATION_MANY)) == first) { "leere Kantenmenge erbt die Anlageursache" }
        val aborted = instance.copy(id = contractId(41))
        val abortedAnchor = StandKey.Position(TYPE, aborted.id)
        val abortedAttribute = StandKey.Position(TYPE, aborted.id, MEMBER)
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            objects.insert(tx, A, aborted, causes = mapOf("\$id" to first, MEMBER to second))
            oracle(objects.find(tx, A, TYPE, aborted.id, false) == aborted &&
                store.read(tx, A, abortedAnchor, null) == first &&
                store.read(tx, A, abortedAttribute, null) == second) {
                "Objekt und Erstträger sind in der schreibenden Transaktion vorhanden"
            }
        }
        oracle(unitOfWork.read(A) { tx -> objects.find(tx, A, TYPE, aborted.id, false) } == null &&
            read(A, abortedAnchor) == unknown && read(A, abortedAttribute) == unknown) {
            "Abbruch hat Objekt und Erstträger gemeinsam zurückgerollt"
        }
    }

    /** PERS-CT-29 tatsächliche benannte Werte, Nachbarposition, Historie und Rücklauf einer Änderung. */
    private fun objectUpdate(subject: StandCauseStoreSubject) = with(subject) {
        val id = contractId(42)
        val initial = ObjectInstance(A, id, TYPE, "", 1, mapOf(
            MEMBER to TypedValue.Text("Anlage"), "code" to TypedValue.Text("eigener-code"),
            "labels" to ObjectValue.TextList(listOf("a")), "amount" to ObjectValue.Decimal(BigDecimal("7.400")),
            "count" to TypedValue.Integer(3),
        ))
        val named = mapOf(
            MEMBER to initial.properties.getValue(MEMBER), "code" to null,
            "labels" to ObjectValue.TextList(emptyList()),
            "amount" to ObjectValue.Decimal(BigDecimal("7.4")), "summary" to UndeterminedValue,
        )
        val next = initial.copy(version = 2, properties = initial.properties - "code" +
            named.mapNotNull { (key, value) -> value?.let { key to it } }.toMap())
        unitOfWork.inTenant(A) { tx ->
            objects.insert(tx, A, initial, causes = (initial.properties.keys + "\$id").associateWith { first })
            oracle(objects.update(tx, A, next, 1, emptyMap(), named, named.keys.associateWith { second })) {
                "die reguläre benannte Schreibmenge muss eine Version schreiben"
            }
        }
        fun stand(attribute: String? = null) = StandKey.Position(TYPE, id, attribute)
        val expected = union(first, second)
        for (attribute in named.keys) oracle(read(A, stand(attribute)) == expected) {
            "geschriebene Position $attribute vereinigt ihre Ursachen"
        }
        oracle(read(A, stand()) == first && read(A, stand("count")) == first) {
            "Objektanker und ungenannte Eigenschaft bleiben erhalten"
        }
        val later = next.copy(version = 3, properties = next.properties + (MEMBER to TypedValue.Text("Danach")))
        rejectedObjectUpdates(subject, initial, next, later)
        unitOfWork.inTenant(A) { tx ->
            oracle(!objects.update(tx, A, later, 1, emptyMap(), mapOf(MEMBER to later.properties[MEMBER]),
                mapOf(MEMBER to operation))) { "abweichende erwartete Version schreibt nichts" }
        }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            oracle(objects.update(tx, A, later, 2, emptyMap(), mapOf(MEMBER to later.properties[MEMBER]),
                mapOf(MEMBER to operation))) { "reguläre Folgeversion unter der Transaktion" }
            oracle(store.read(tx, A, stand(MEMBER), null) == union(expected, operation)) {
                "die schreibende Transaktion liest die weitere Vereinigung"
            }
        }
        unitOfWork.read(A) { tx ->
            oracle(objects.find(tx, A, TYPE, id, false) == next && objects.versions(tx, A, TYPE, id) ==
                listOf(initial, next)) { "Objekt und Historie halten allein festgeschriebene Versionen" }
            oracle(store.read(tx, A, stand(MEMBER), null) == expected) {
                "Versionskonflikt und Abbruch erhalten Urheber"
            }
        }
    }

    /** Neutrale fehlerhafte Zuordnungen oder vollständige Nachzustände verändern weder Objekt noch seine Träger. */
    private fun rejectedObjectUpdates(subject: StandCauseStoreSubject, initial: ObjectInstance,
        previous: ObjectInstance, next: ObjectInstance,
    ) = with(subject) {
        val id = next.id
        val baseline = unitOfWork.read(A) { tx ->
            (previous.properties.keys + setOf("code", "email", "\$id")).associateWith { attribute ->
                store.read(tx, A, StandKey.Position(TYPE, id, attribute.takeUnless { it == "\$id" }), null)
            }
        }
        fun rejected(image: ObjectInstance, named: Map<String, ObjectValue?>, causes: StandCauses) {
            val result = runCatching { unitOfWork.inTenant(A) { tx ->
                objects.update(tx, A, image, previous.version, emptyMap(), named, causes)
            } }
            oracle(result.exceptionOrNull() is IllegalArgumentException) { "Widerspruch der Schreibeingabe" }
            unitOfWork.read(A) { tx ->
                oracle(objects.find(tx, A, TYPE, id, false) == previous &&
                    objects.versions(tx, A, TYPE, id) == listOf(initial, previous)) {
                    "Objekt und Historie unverändert"
                }
                for ((attribute, origin) in baseline) oracle(store.read(tx, A,
                    StandKey.Position(TYPE, id, attribute.takeUnless { it == "\$id" }), null) == origin) {
                    "Träger der Position $attribute blieb erhalten"
                }
            }
        }
        val named = mapOf(MEMBER to next.properties[MEMBER])
        val origins = mapOf(MEMBER to operation)
        rejected(next, named, emptyMap())
        rejected(next, named, origins + ("count" to operation))
        rejected(next, mapOf(MEMBER to TypedValue.Text("anderer Eingabewert")), origins)
        rejected(next.copy(properties = next.properties + ("count" to TypedValue.Integer(4))), named, origins)
        rejected(next, named + ("labels" to null), origins + ("labels" to operation))
        rejected(next, named + ("summary" to null), origins + ("summary" to operation))
        val form = PseudonymizedValue("D1.fixture.ungespeicherteForm")
        rejected(next.copy(properties = next.properties + ("email" to form)),
            named + ("email" to form), origins + ("email" to operation))
    }

    /** ISO-01 */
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

    /** ISO-03 */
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

    /** PERS-CT-18 */
    private fun scopeIsChecked(subject: StandCauseStoreSubject) = with(subject) {
        seedLegacy(A)
        seedLegacy(B)
        setup(A)
        val operations: List<(Transaction) -> Unit> = listOf(
            { tx -> store.read(tx, B, position, null) },
            { tx -> store.read(tx, B, position, 1) },
            { tx -> store.unknownSubjects(tx, B, null, 1) },
            { tx -> store.unknownStands(tx, B, CauseSubject.Object(ID), emptySet()) },
            { tx -> store.lockForConfirm(tx, B, listOf(position)) },
            { tx -> store.confirm(tx, B, position, first, ConfirmedFrom.Version(1), unknown) },
            { tx -> store.confirmers(tx, B, listOf(position)) },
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
            oracle(store.read(tx, B, StandKey.Position(TYPE, ID, ADDED), null) == operation) {
                "Installation richtet B nicht ein"
            }
            store.unite(tx, B, position, second)
            oracle(store.read(tx, B, position, null) == union(unknown, second)) { "Installation liest B nicht" }
            oracle(store.eraseTenant(tx, B, 20) == 3) { "Installation entfernt nicht den Bestand von B" }
        }
    }
}
