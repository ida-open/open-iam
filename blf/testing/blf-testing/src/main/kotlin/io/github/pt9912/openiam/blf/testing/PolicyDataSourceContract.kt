package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Aufbau der Fälle von `PolicyDataSource`: die `UnitOfWork`, die Sicht und die Speicher desselben Adapters
 * (SPEC-441 Nr. 1), über die jeder Fall den Zustand herstellt; [seed] legt Objekte mit Werten an, die der
 * `ObjectStore` nicht entgegennehmen muss. Der Aufrufer legt die Mandanten [ContractTenants.A] und
 * [ContractTenants.B] an.
 */
class PolicyDataSourceSubject(
    val unitOfWork: UnitOfWork,
    val dataSource: PolicyDataSource,
    val objects: ObjectStore,
    val relations: RelationStore,
    val seed: ObjectSeed,
)

/** Fälle des Ports `PolicyDataSource` (`portId` [PORT_ID]) nach SPEC-388 Nr. 7 f) (`PDS-CT`). */
object PolicyDataSourceContract {
    const val PORT_ID = "policy-data-source"
    private const val LINK = "contract-link"
    private const val OTHER_LINK = "contract-other-link"
    private const val PAGE = 2
    private const val MAX_PAGES = 20

    /** Kennung mit gesetztem höchstem Bit: nach der vorzeichenlosen Bytefolge (SPEC-441 Nr. 4 e)) die größte. */
    private val high = UUID(Long.MIN_VALUE, 1)

    private val unsignedOrder = Comparator<UUID> { left, right ->
        val first = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
        if (first != 0) first else java.lang.Long.compareUnsigned(left.leastSignificantBits, right.leastSignificantBits)
    }

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PolicyDataSourceSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PDS-CT-01", ::objectsStayInTheTenant),
        ContractCase("PDS-CT-02", ::relationsPageWithoutGapsAndDuplicates),
        ContractCase("PDS-CT-03", ::dormantFollowsTheSource),
        ContractCase("PDS-CT-04", ::undeterminedAndPseudonymizedStayWhatTheyAre),
        ContractCase("PDS-CT-05", ::viewsSeeCommittedChangesAndInstallationSeesNothing),
    )

    private fun <T> PolicyDataSourceSubject.view(
        tenantId: TenantId,
        restricted: RestrictedRelationSource? = null,
        work: (PolicyReadView) -> T,
    ): T = unitOfWork.read(tenantId) { tx -> work(dataSource.view(tx, TransactionScope.Tenant(tenantId), restricted)) }

    private fun relation(tenantId: TenantId, id: UUID, source: UUID, target: UUID, type: String = LINK) =
        RelationInstance(tenantId, id, type, source, target, 1)

    private fun PolicyDataSourceSubject.insertRelations(tenantId: TenantId, toInsert: List<RelationInstance>) =
        unitOfWork.inTenant(tenantId) { tx -> toInsert.forEach { relations.insert(tx, tenantId, it) } }

    private fun PolicyDataSourceSubject.insertObjects(tenantId: TenantId, toInsert: List<ObjectInstance>) =
        unitOfWork.inTenant(tenantId) { tx -> toInsert.forEach { objects.insert(tx, tenantId, it) } }

    /** Objekte in A und B mit gleicher Kennung; `find` und `page` unter A: allein A, aufsteigend, genau einmal. */
    private fun objectsStayInTheTenant(subject: PolicyDataSourceSubject) = with(subject) {
        val shared = listOf(1L, 2L, 3L).map(::contractId)
        val ofA = shared + listOf(contractId(4), contractId(5), high)
        insertObjects(A, ofA.map { contractObject(it, 1, "aus A") })
        insertObjects(B, (shared + contractId(9)).map { contractObject(it, 7, "aus B", B) })
        view(A) { view ->
            oracle(view.find(OBJECT_TYPE, shared[0]) == contractObject(shared[0], 1, "aus A")) {
                "find unter A liefert nicht den Stand von A für die gemeinsame Kennung"
            }
            oracle(view.find(OBJECT_TYPE, contractId(9)) == null) { "find unter A liefert die Kennung nur in B" }
            oracle(view.find("contract-unknown-type", shared[0]) == null) { "find liefert ein Objekt eines Typs" }
            val expected = ofA.sortedWith(unsignedOrder)
            val paged = collectObjects(view).map { it.id }
            oracle(paged == expected) { "page unter A liefert $paged, erwartet $expected (aufsteigend, einmal)" }
            oracle(view.page(OBJECT_TYPE, high, PAGE).isEmpty()) { "page hinter der letzten Kennung liefert Objekte" }
        }
    }

    /** Sammelt Seiten ab `after = null`, bis eine leer ist; jede Seite hat höchstens [PAGE] Einträge. */
    private fun collectObjects(view: PolicyReadView): List<ObjectInstance> {
        val collected = ArrayList<ObjectInstance>()
        var after: UUID? = null
        repeat(MAX_PAGES) {
            val page = view.page(OBJECT_TYPE, after, PAGE)
            oracle(page.size <= PAGE) { "eine Seite mit limit $PAGE trägt ${page.size} Einträge" }
            if (page.isEmpty()) return collected
            collected += page
            after = page.last().id
        }
        throw ContractViolation("die Seiten von page enden nicht nach $MAX_PAGES Abrufen")
    }

    /** Beziehungen eines Knotens in beiden Richtungen, mehr als eine Seite; Rauschen zählt nicht. */
    private fun relationsPageWithoutGapsAndDuplicates(subject: PolicyDataSourceSubject) = with(subject) {
        val node = contractId(100)
        val asSource = listOf(contractId(201), contractId(202), contractId(203), high, contractId(205))
        val asTarget = listOf(contractId(211), contractId(212), contractId(213))
        val noise = listOf(
            relation(A, contractId(221), node, contractId(320), OTHER_LINK),
            relation(A, contractId(222), contractId(401), contractId(402)),
        )
        insertRelations(
            A,
            asSource.mapIndexed { index, id -> relation(A, id, node, contractId(300L + index)) } +
                asTarget.mapIndexed { index, id -> relation(A, id, contractId(400L + index), node) } + noise,
        )
        insertRelations(
            B,
            listOf(
                relation(B, contractId(301), node, contractId(300)),
                relation(B, contractId(302), contractId(5), node),
            ),
        )
        view(A) { view ->
            expectRelations(view, node, RelationEnd.SOURCE, asSource)
            expectRelations(view, node, RelationEnd.TARGET, asTarget)
        }
    }

    private fun expectRelations(view: PolicyReadView, node: UUID, end: RelationEnd, expected: List<UUID>) {
        val collected = ArrayList<ViewRelation>()
        var after: UUID? = null
        repeat(MAX_PAGES) {
            val page = view.relations(LINK, node, end, after, PAGE)
            oracle(page.size <= PAGE) { "relations($end) mit limit $PAGE liefert ${page.size} Einträge" }
            if (page.isEmpty()) {
                val ids = collected.map { it.relation.relationId }
                val sorted = expected.sortedWith(unsignedOrder)
                oracle(ids == sorted) { "relations($end) liefert über alle Seiten $ids, erwartet $sorted" }
                val counted = view.count(LINK, node, end)
                oracle(counted == ids.size.toLong()) { "count($end) liefert $counted, die Seiten trugen ${ids.size}" }
                return
            }
            collected += page
            after = page.last().relation.relationId
        }
        throw ContractViolation("die Seiten von relations($end) enden nicht nach $MAX_PAGES Abrufen")
    }

    /** Quelle der ruhenden Beziehungen mit einer ruhenden: `dormant` allein an ihr; ohne Quelle überall falsch. */
    private fun dormantFollowsTheSource(subject: PolicyDataSourceSubject) = with(subject) {
        val node = contractId(100)
        val links = (1L..3L).map { relation(A, contractId(500 + it), node, contractId(600 + it)) }
        insertRelations(A, links)
        val dormant = links[1]
        val asked = ArrayList<TenantId>()
        val source = RestrictedRelationSource { _, tenantId, refs ->
            asked += tenantId
            refs.map { it == RelationRef(dormant.relationTypeId, dormant.sourceId, dormant.targetId) }
        }
        val all = { view: PolicyReadView -> view.relations(LINK, node, RelationEnd.SOURCE, null, links.size) }
        val withSource = view(A, source) { all(it).map { item -> item.relation.relationId to item.dormant } }
        oracle(withSource == links.map { it.relationId to (it == dormant) }) {
            "dormant mit Quelle liefert $withSource, ruhend ist allein ${dormant.relationId}"
        }
        oracle(asked.all { it == A }) { "die Quelle wurde für $asked statt für $A gefragt" }
        val without = view(A) { all(it).map { item -> item.dormant } }
        oracle(without == links.map { false }) { "dormant ohne Quelle liefert $without, erwartet überall falsch" }
    }

    /** Unbestimmter berechneter Wert und pseudonymisiertes Attribut: nie fehlend, nie als Klartext. */
    private fun undeterminedAndPseudonymizedStayWhatTheyAre(subject: PolicyDataSourceSubject) = with(subject) {
        val id = contractId(700)
        val stored = ObjectInstance(
            A, id, OBJECT_TYPE, OBJECT_SCHEMA, 1,
            mapOf(
                "calculated" to UndeterminedValue,
                "pseudonym" to PseudonymizedValue("D1.contract-key.c2VhbGVk"),
                "name" to TypedValue.Text("sichtbar"),
            ),
        )
        unitOfWork.inTenant(A) { tx -> seed.insert(tx, A, stored) }
        view(A) { view ->
            expectProperties("find", view.find(OBJECT_TYPE, id))
            expectProperties("page", view.page(OBJECT_TYPE, null, PAGE).singleOrNull())
        }
    }

    private fun expectProperties(source: String, read: ObjectInstance?) {
        val properties = read?.properties ?: throw ContractViolation("$source liefert das Objekt nicht")
        oracle(properties["calculated"] == UndeterminedValue) {
            "$source liefert den unbestimmten Wert als ${properties["calculated"]}, erwartet UndeterminedValue"
        }
        oracle(properties["pseudonym"] == PseudonymizedValue("D1.contract-key.c2VhbGVk")) {
            "$source liefert das pseudonymisierte Attribut als ${properties["pseudonym"]}, erwartet seine Form"
        }
        oracle(properties["name"] == TypedValue.Text("sichtbar")) { "$source liefert das Klartextattribut nicht" }
    }

    /** Festgeschrieben, danach neue Sicht in neuer Transaktion: sichtbar; Sicht mit `INSTALLATION`: nichts. */
    private fun viewsSeeCommittedChangesAndInstallationSeesNothing(subject: PolicyDataSourceSubject) = with(subject) {
        val id = contractId(800)
        val node = contractId(801)
        oracle(view(A) { it.find(OBJECT_TYPE, id) == null }) { "vor der Änderung ist das Objekt schon sichtbar" }
        insertObjects(A, listOf(contractObject(id, 1, "neu")))
        insertRelations(A, listOf(relation(A, contractId(802), node, contractId(803))))
        view(A) { view ->
            oracle(view.find(OBJECT_TYPE, id) == contractObject(id, 1, "neu")) {
                "eine neue Sicht nach dem Commit liefert das festgeschriebene Objekt nicht"
            }
            oracle(view.count(LINK, node, RelationEnd.SOURCE) == 1L) { "eine neue Sicht zählt die Beziehung nicht" }
        }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            val view = dataSource.view(tx, TransactionScope.Installation, null)
            oracle(view.scope == TransactionScope.Installation) { "die Sicht der Installation nennt ${view.scope}" }
            oracle(view.find(OBJECT_TYPE, id) == null) { "die Sicht der Installation führt ein Objekt" }
            oracle(view.page(OBJECT_TYPE, null, PAGE).isEmpty()) { "die Sicht der Installation führt Objekte" }
            oracle(view.count(LINK, node, RelationEnd.SOURCE) == 0L) { "die Sicht der Installation zählt Beziehungen" }
            oracle(view.relations(LINK, node, RelationEnd.SOURCE, null, PAGE).isEmpty()) {
                "die Sicht der Installation führt Beziehungen"
            }
        }
    }
}
