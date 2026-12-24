package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.EqualityForm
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
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Optionale Facette von [PolicyDataSource] für die Vertragsfälle. [setFindFailure] steuert den Objektlesefehler;
 * der Aufbau öffnet weiter Sichten und löst den Fehler erst bei `find` aus. `null` stellt den Lesepfad wieder her.
 */
fun interface PolicyFindFailureControl {
    fun setFindFailure(failure: Throwable?)
}

internal fun missingFindFailureControl(source: PolicyDataSource): String? =
    if (source is PolicyFindFailureControl) null else "Lesefehler bei find ist in diesem Aufbau nicht injizierbar"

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

/**
 * Fälle des Ports `PolicyDataSource` (`portId` [PORT_ID]) nach SPEC-388 Nr. 7 f) (`PDS-CT`) und SPEC-304 Nr. 1
 * (`ISO-01`).
 */
object PolicyDataSourceContract {
    const val PORT_ID = "policy-data-source"
    private const val LINK = "contract-link"
    private const val OTHER_LINK = "contract-other-link"
    private const val PAGE = 2
    private const val MAX_PAGES = 20
    private const val LARGE_PAGE = 10
    private val NODE = contractId(100)
    private val ONLY_B_NODE = contractId(110)

    /** Kennung mit gesetztem höchstem Bit: nach der vorzeichenlosen Bytefolge (SPEC-441 Nr. 4 e)) die größte. */
    private val high = UUID(Long.MIN_VALUE, 1)

    private const val PLAIN = "klartext@example.org"
    private const val STORED_FORM = "D1.contract-key.DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDM"
    private const val FORM_K1 = "D1.contract-k1.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
    private const val FORM_K2 = "D1.contract-k2.BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBE"
    private const val TOKEN = "T1.CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCI"

    private val unsignedOrder = Comparator<UUID> { left, right ->
        val first = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
        if (first != 0) first else java.lang.Long.compareUnsigned(left.leastSignificantBits, right.leastSignificantBits)
    }

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PolicyDataSourceSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PDS-CT-01", { missingFindFailureControl(it.dataSource) }) { subject ->
            objectsStayInTheTenant(subject)
            findThrowsWhenUnreadable(subject)
        },
        ContractCase("PDS-CT-02", ::relationsPageWithoutGapsAndDuplicates),
        ContractCase("PDS-CT-03", ::dormantFollowsTheSource),
        ContractCase("PDS-CT-04", ::undeterminedAndPseudonymizedStayWhatTheyAre),
        ContractCase("PDS-CT-05", ::viewsSeeCommittedChangesAndInstallationSeesNothing),
        ContractCase("PDS-CT-06", ::equalityFormsOfTheStoredValue),
        ContractCase("PDS-CT-07") { subject -> PolicyValueFormsCase(subject).run() },
        ContractCase("ISO-01", ::readsStayInTheTenant),
    )

    private fun <T> PolicyDataSourceSubject.view(
        tenantId: TenantId,
        restricted: RestrictedRelationSource? = null,
        work: (PolicyReadView) -> T,
    ): T = unitOfWork.read(tenantId) { tx -> work(dataSource.view(tx, TransactionScope.Tenant(tenantId), restricted)) }

    private fun relation(tenantId: TenantId, id: UUID, source: UUID, target: UUID, type: String = LINK) =
        RelationInstance(tenantId, id, type, source, target, 1)

    private fun PolicyDataSourceSubject.insertRelations(tenantId: TenantId, toInsert: List<RelationInstance>) =
        unitOfWork.inTenant(tenantId) { tx -> toInsert.forEach { relations.insert(tx, tenantId, it, fixtureOperationCauses) } }

    private fun PolicyDataSourceSubject.insertObjects(tenantId: TenantId, toInsert: List<ObjectInstance>) =
        unitOfWork.inTenant(tenantId) { tx -> toInsert.forEach { objects.insertFixture(tx, tenantId, it) } }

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

    /** Eine geöffnete Sicht unterscheidet einen Lesefehler von der Abwesenheit eines zuvor gelesenen Objekts. */
    private fun findThrowsWhenUnreadable(subject: PolicyDataSourceSubject) = with(subject) {
        val control = dataSource as? PolicyFindFailureControl ?: return
        view(A) { view ->
            val id = contractId(1)
            oracle(view.find(OBJECT_TYPE, id) != null) { "find liefert das vorbereitete Objekt nicht" }
            control.setFindFailure(IllegalStateException("Datenhaltung nicht lesbar"))
            try {
                val attempt = attemptWithException("find", includeErrorMessage = false) { view.find(OBJECT_TYPE, id) }
                val failure = attempt.exceptionOrNull()
                oracle(failure != null && failure !is TransactionFailed && failure !is ScopeViolation) {
                    "find bei nicht lesbarer Datenhaltung liefert keine gewöhnliche Ausnahme"
                }
            } finally {
                control.setFindFailure(null)
            }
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
                "pseudonym" to PseudonymizedValue(STORED_FORM),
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
        oracle(properties["pseudonym"] == PseudonymizedValue(STORED_FORM)) {
            "$source liefert das pseudonymisierte Attribut als ${properties["pseudonym"]}, erwartet seine Form"
        }
        oracle(properties["name"] == TypedValue.Text("sichtbar")) { "$source liefert das Klartextattribut nicht" }
    }

    /**
     * `PDS-CT-06`: Ein stabil pseudonymisierter Wert mit Gleichheitsformen unter zwei Schlüsseln, abgelegt in
     * absteigender Folge der `keyId`. `equalityForms` nennt beide aufsteigend; unter dem anderen Mandanten, für eine
     * unbekannte Kennung, für das nicht pseudonymisierte Attribut desselben Objekts und für einen rückführbaren Wert
     * die leere Liste. Keine Form ist der Klartext eines Werts.
     */
    private fun equalityFormsOfTheStoredValue(subject: PolicyDataSourceSubject) = with(subject) {
        val stable = contractId(900)
        val tokenized = contractId(901)
        val forms = listOf(EqualityForm("contract-k1", FORM_K1), EqualityForm("contract-k2", FORM_K2))
        unitOfWork.inTenant(A) { tx ->
            val values = mapOf("name" to TypedValue.Text(PLAIN), "pseudonym" to PseudonymizedValue(FORM_K2))
            objects.insertFixture(tx, A, ObjectInstance(A, stable, OBJECT_TYPE, OBJECT_SCHEMA, 1, values),
                mapOf("pseudonym" to forms.reversed()))
            val token = mapOf("name" to TypedValue.Text(PLAIN), "token" to PseudonymizedValue(TOKEN))
            objects.insertFixture(tx, A, ObjectInstance(A, tokenized, OBJECT_TYPE, OBJECT_SCHEMA, 1, token))
        }
        view(A) { view ->
            val read = view.equalityForms(OBJECT_TYPE, stable, "pseudonym")
            oracle(read == forms) { "equalityForms nennt $read, erwartet beide Formen aufsteigend nach keyId" }
            oracle(read.none { it.form == PLAIN || it.keyId == PLAIN }) { "equalityForms nennt Klartext" }
            oracle(view.equalityForms(OBJECT_TYPE, contractId(902), "pseudonym").isEmpty()) {
                "equalityForms nennt für eine unbekannte Kennung Formen"
            }
            oracle(view.equalityForms(OBJECT_TYPE, stable, "name").isEmpty()) {
                "equalityForms nennt für ein nicht pseudonymisiertes Attribut Formen"
            }
            oracle(view.equalityForms(OBJECT_TYPE, tokenized, "token").isEmpty()) {
                "equalityForms nennt für einen rückführbaren Wert Formen"
            }
        }
        view(B) { view ->
            oracle(view.equalityForms(OBJECT_TYPE, stable, "pseudonym").isEmpty()) {
                "equalityForms nennt unter einem anderen Mandanten die Formen von A"
            }
        }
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

    /**
     * `ISO-01`: Objekte und Beziehungen mit gleichen Kennungen in A und B, dazu Kennungen nur in B vor, zwischen und
     * hinter denen von A. Die Sicht nennt unter A (und unter B) allein den Bestand des eigenen Mandanten; ein `after`
     * mit einer Kennung nur in B setzt hinter ihr fort wie hinter einer, die nirgends besteht, und keine Zahl nennt B.
     */
    private fun readsStayInTheTenant(subject: PolicyDataSourceSubject) = with(subject) {
        val objectsOfA = listOf(1L, 3L, 5L).map { contractObject(contractId(it), 1, "aus A") }
        val objectsOfB = listOf(1L, 2L, 3L, 4L, 6L).map { contractObject(contractId(it), 2, "aus B", B) }
        insertObjects(A, objectsOfA)
        insertObjects(B, objectsOfB)
        val linksOfA = linksAtNode(A, 201L to 301L, 203L to 303L)
        val linksOfB = linksAtNode(B, 201L to 302L, 202L to 302L, 204L to 304L)
        insertRelations(A, linksOfA)
        insertRelations(B, linksOfB + relation(B, contractId(205), ONLY_B_NODE, contractId(305)))
        view(A) { view ->
            expectObjectsOf(view, A, objectsOfA)
            expectLinksOf(view, A, linksOfA)
            expectNoNodeOnlyInB(view, A)
        }
        view(B) { view ->
            expectObjectsOf(view, B, objectsOfB)
            expectLinksOf(view, B, linksOfB)
        }
    }

    /** Beziehungen von [NODE] zu den Zielen, je Paar aus Kennung der Beziehung und Kennung des Ziels. */
    private fun linksAtNode(tenantId: TenantId, vararg pairs: Pair<Long, Long>) =
        pairs.map { (id, target) -> relation(tenantId, contractId(id), NODE, contractId(target)) }

    /** `find` für jede Kennung von 0 bis 7 und `page` hinter jeder, mit zwei Seitengrößen: allein [own]. */
    private fun expectObjectsOf(view: PolicyReadView, tenantId: TenantId, own: List<ObjectInstance>) {
        val ids = (0L..7L).map(::contractId)
        for (id in ids) {
            val found = view.find(OBJECT_TYPE, id)
            oracle(found == own.firstOrNull { it.id == id }) { "find($id) unter $tenantId liefert $found" }
        }
        for (limit in listOf(1, LARGE_PAGE)) {
            for (after in listOf<UUID?>(null) + ids) {
                val expected = own.filter { after == null || unsignedOrder.compare(it.id, after) > 0 }.take(limit)
                val paged = view.page(OBJECT_TYPE, after, limit)
                oracle(paged == expected) {
                    "page(after $after, limit $limit) unter $tenantId liefert ${paged.map { it.id }}, " +
                        "erwartet ${expected.map { it.id }}"
                }
            }
        }
    }

    /** `relations` hinter jeder Kennung von 200 bis 206 und `count` am Ziel und an der Quelle: allein [own]. */
    private fun expectLinksOf(view: PolicyReadView, tenantId: TenantId, own: List<RelationInstance>) {
        for (limit in listOf(1, LARGE_PAGE)) {
            for (after in listOf<UUID?>(null) + (200L..206L).map(::contractId)) {
                val expected = own.filter { after == null || unsignedOrder.compare(it.relationId, after) > 0 }
                    .take(limit)
                val read = view.relations(LINK, NODE, RelationEnd.SOURCE, after, limit)
                oracle(read == expected.map { ViewRelation(it, false) }) {
                    "relations(after $after, limit $limit) unter $tenantId liefert ${read.map { it.relation }}"
                }
            }
        }
        oracle(view.count(LINK, NODE, RelationEnd.SOURCE) == own.size.toLong()) {
            "count unter $tenantId liefert ${view.count(LINK, NODE, RelationEnd.SOURCE)}, erwartet ${own.size}"
        }
        for (target in own.map { it.targetId }.distinct()) {
            val expected = own.filter { it.targetId == target }
            val read = view.relations(LINK, target, RelationEnd.TARGET, null, LARGE_PAGE)
            oracle(read == expected.map { ViewRelation(it, false) }) {
                "relations am Ziel $target unter $tenantId liefert ${read.map { it.relation }}"
            }
            oracle(view.count(LINK, target, RelationEnd.TARGET) == expected.size.toLong()) {
                "count am Ziel $target unter $tenantId liefert ${view.count(LINK, target, RelationEnd.TARGET)}"
            }
        }
    }

    /** Ein Knoten, dessen Beziehungen allein B trägt, hat unter A keine und die Zahl 0, am Anfang und hinter ihnen. */
    private fun expectNoNodeOnlyInB(view: PolicyReadView, tenantId: TenantId) {
        for (after in listOf<UUID?>(null, contractId(205))) {
            oracle(view.relations(LINK, ONLY_B_NODE, RelationEnd.SOURCE, after, LARGE_PAGE).isEmpty()) {
                "relations eines Knotens nur in B unter $tenantId nennt Beziehungen (after $after)"
            }
        }
        val counted = view.count(LINK, ONLY_B_NODE, RelationEnd.SOURCE)
        oracle(counted == 0L) {
            "count eines Knotens nur in B unter $tenantId liefert $counted"
        }
        oracle(view.count(LINK, contractId(305), RelationEnd.TARGET) == 0L) {
            "count am Ziel nur in B unter $tenantId verrät eine Beziehung"
        }
    }
}
