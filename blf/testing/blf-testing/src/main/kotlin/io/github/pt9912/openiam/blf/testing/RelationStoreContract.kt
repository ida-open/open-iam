package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Aufbau der Fälle von `RelationStore`: die `UnitOfWork`, der Speicher und der `ObjectStore`, über den der Fall die
 * Enden der Relationen anlegt. Den Zustand stellt jeder Fall über `insert` her und liest ihn über `find`, `between`,
 * `bySource` und `byTarget`; der Aufrufer legt die Mandanten [ContractTenants.A] und [ContractTenants.B] an.
 *
 * Der Aufrufer deklariert den Typ `contract_object` und die Relationsarten `contract_relation` und
 * `contract_relation_single` (`max` 1) von `contract_object` nach `contract_object`, mit Fremdschlüsseln auf den Typ.
 */
class RelationStoreSubject(val unitOfWork: UnitOfWork, val store: RelationStore, val objects: ObjectStore)

/** Fälle des Ports `RelationStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 4 und Nr. 9 und SPEC-304 Nr. 1. */
object RelationStoreContract {
    const val PORT_ID = "relation-store"
    private const val TYPE = RELATION_MANY
    private const val LIMIT = 100
    private const val MAX_PAGES = 20
    private const val MAX_ERASE_CALLS = 20

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RelationStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-04", ::violationsAreReported).partial(
            "ohne UNIQUENESS_VIOLATED und OBJECT_REFERENCED (Fälle des ObjectStore)",
        ),
        ContractCase("PERS-CT-18", ::scopeIsChecked),
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-03", ::changesStayInTheTenant),
        ContractCase("ISO-05", ::targetsStayInTheTenant).partial("ohne die Aussage zu Ereignissen (Anwendungsfall)"),
        ContractCase("PERS-CT-28", AbortedTransactions::relationAfterViolation)
            .partial(AbortedTransactions.PARTIAL_RELATION),
    )

    private fun relation(
        tenantId: TenantId,
        id: Long,
        source: Long,
        target: Long,
        version: Long = 1,
        type: String = TYPE,
    ) = RelationInstance(tenantId, contractId(id), type, contractId(source), contractId(target), version)

    /** Legt die Objekte mit den Kennungen [ids] im Mandanten an: die Enden der Relationen. */
    private fun RelationStoreSubject.seed(tenantId: TenantId, vararg ids: UUID) =
        unitOfWork.inTenant(tenantId) { tx ->
            ids.forEach { objects.insertFixture(tx, tenantId, contractObjectWith(it, 1, "Ende", tenantId = tenantId)) }
        }

    private fun RelationStoreSubject.seed(tenantId: TenantId, vararg numbers: Long) =
        seed(tenantId, *numbers.map(::contractId).toTypedArray())

    private fun RelationStoreSubject.insert(tenantId: TenantId, relation: RelationInstance) =
        unitOfWork.inTenant(tenantId) { tx -> store.insert(tx, tenantId, relation, fixtureOperationCauses) }

    private fun RelationStoreSubject.find(tenantId: TenantId, relation: RelationInstance) =
        unitOfWork.read(tenantId) { tx -> store.find(tx, tenantId, relation.relationTypeId, relation.relationId) }

    private fun RelationStoreSubject.bySource(
        tenantId: TenantId,
        source: UUID,
        after: UUID? = null,
        limit: Int = LIMIT,
    ) =
        unitOfWork.read(tenantId) { tx -> store.bySource(tx, tenantId, TYPE, source, after, limit) }

    private fun RelationStoreSubject.byTarget(
        tenantId: TenantId,
        target: UUID,
        after: UUID? = null,
        limit: Int = LIMIT,
    ) =
        unitOfWork.read(tenantId) { tx -> store.byTarget(tx, tenantId, TYPE, target, after, limit) }

    private fun RelationStoreSubject.between(tenantId: TenantId, source: UUID, target: UUID) =
        unitOfWork.read(tenantId) { tx -> store.between(tx, tenantId, TYPE, source, target) }

    private fun unsigned(relations: List<RelationInstance>) = relations.sortedWith { left, right ->
        val (l, r) = left.relationId to right.relationId
        val high = java.lang.Long.compareUnsigned(l.mostSignificantBits, r.mostSignificantBits)
        if (high != 0) high else java.lang.Long.compareUnsigned(l.leastSignificantBits, r.leastSignificantBits)
    }

    /** Sammelt Seiten zu [size] ab `after = null`, bis eine leer ist; keine Seite hat mehr als [size] Einträge. */
    private fun collect(size: Int, fetch: (UUID?, Int) -> List<RelationInstance>) = buildList {
        var after: UUID? = null
        repeat(MAX_PAGES) {
            val next = fetch(after, size)
            oracle(next.size <= size) { "eine Seite mit limit $size trägt ${next.size} Einträge" }
            if (next.isEmpty()) return@buildList
            addAll(next)
            after = next.last().relationId
        }
        throw ContractViolation("die Seiten enden nicht nach $MAX_PAGES Abrufen")
    }

    /** Abbruch nach `insert`, `delete` und `eraseTenant` lässt den Zustand vor der Transaktion; Festes bleibt. */
    private fun abortKeepsNothing(subject: RelationStoreSubject) = with(subject) {
        seed(A, 10L, 20L)
        val created = relation(A, 1, 10, 20)
        val insert: (Transaction) -> Unit = { tx -> store.insert(tx, A, created, fixtureOperationCauses) }
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), listOf(insert), "RelationStore") {
            bySource(A, created.sourceId).isEmpty() && byTarget(A, created.targetId).isEmpty() &&
                between(A, created.sourceId, created.targetId) == null
        }
        unitOfWork.inTenant(A) { tx -> insert(tx) }
        oracle(bySource(A, created.sourceId) == listOf(created)) {
            "festgeschriebene Relation ist über bySource nicht sichtbar"
        }
        oracle(byTarget(A, created.targetId) == listOf(created)) {
            "festgeschriebene Relation ist über byTarget nicht sichtbar"
        }
        oracle(find(A, created) == created) { "festgeschriebene Relation ist über find nicht sichtbar" }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            oracle(store.delete(tx, A, TYPE, created.relationId, 1, fixtureOperationCauses)) { "delete mit gültiger Version ist false" }
        }
        oracle(bySource(A, created.sourceId) == listOf(created)) { "abgebrochenes delete entfernte die Relation" }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            oracle(store.eraseTenant(tx, A, LIMIT) == 1) { "eraseTenant nannte nicht die eine Relation" }
        }
        oracle(find(A, created) == created) { "abgebrochenes eraseTenant entfernte die Relation" }
    }

    /**
     * `PERS-CT-04`: Eine veraltete `expectedVersion` ist bei `delete` `false` ohne Wirkung; eine zweite Relation bei
     * `max` 1, eine fehlende Quelle und ein fehlendes Ziel sind `RELATION_INVALID`, ohne Werte oder fremde
     * Kennungen. Die abgewiesenen Relationen werden nicht angelegt.
     */
    private fun violationsAreReported(subject: RelationStoreSubject) = with(subject) {
        seed(A, 1L, 2L, 3L, 4L)
        val stale = relation(A, 2, 1, 2, version = 2)
        insert(A, stale)
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.delete(tx, A, TYPE, stale.relationId, 1, fixtureOperationCauses)) { "delete mit veralteter Version ist true" }
        }
        oracle(find(A, stale) == stale) { "delete mit veralteter Version entfernte die Relation" }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.delete(tx, A, TYPE, stale.relationId, 2, fixtureOperationCauses)) { "delete mit gültiger Version ist false" }
        }
        oracle(find(A, stale) == null) { "delete mit gültiger Version ließ die Relation stehen" }

        val single = relation(A, 3, 1, 2, type = RELATION_SINGLE)
        insert(A, single)
        val second = relation(A, 4, 1, 3, type = RELATION_SINGLE)
        val invalid = StoreViolationCode.RELATION_INVALID
        expectViolation("zweite Relation bei max 1", invalid, relationTypeId = RELATION_SINGLE) { insert(A, second) }
        oracle(find(A, second) == null) { "die zweite Relation bei max 1 blieb stehen" }
        insert(A, relation(A, 5, 2, 3, type = RELATION_SINGLE))
        insert(A, relation(A, 6, 1, 3, type = RELATION_MANY))
        unitOfWork.inTenant(A) { tx ->
            oracle(store.delete(tx, A, RELATION_SINGLE, single.relationId, 1, fixtureOperationCauses)) {
                "delete der Relation bei max 1 mit gültiger Version ist false"
            }
        }
        insert(A, second)
        oracle(find(A, second) == second) { "nach dem Entfernen der Relation ist eine neue bei max 1 nicht zulässig" }

        refusesMissingEnd(relation(A, 7, 1, 99), "Ziel")
        refusesMissingEnd(relation(A, 8, 99, 2), "Quelle")
    }

    private fun RelationStoreSubject.refusesMissingEnd(relation: RelationInstance, end: String) {
        expectViolation("eine Relation ohne $end", StoreViolationCode.RELATION_INVALID, relationTypeId = TYPE) {
            insert(A, relation)
        }
        val bySource = bySource(A, relation.sourceId)
        val byTarget = byTarget(A, relation.targetId)
        oracle(find(A, relation) == null && (bySource + byTarget).none { it.relationId == relation.relationId }) {
            "die Relation mit fehlendem Ende blieb stehen: $end"
        }
    }

    /** Alle Operationen mit dem Mandanten [t] und den Objekten 1 und 2, in einer Folge, die überall gelingt. */
    private fun RelationStoreSubject.operations(t: TenantId): List<Pair<String, (Transaction) -> Unit>> {
        val created = relation(t, 1, 1, 2)
        return listOf(
            "insert" to { tx -> store.insert(tx, t, created, fixtureOperationCauses) },
            "find" to { tx -> store.find(tx, t, TYPE, created.relationId) },
            "between" to { tx -> store.between(tx, t, TYPE, created.sourceId, created.targetId) },
            "bySource" to { tx -> store.bySource(tx, t, TYPE, created.sourceId, null, 1) },
            "byTarget" to { tx -> store.byTarget(tx, t, TYPE, created.targetId, null, 1) },
            "delete" to { tx -> store.delete(tx, t, TYPE, created.relationId, 1, fixtureOperationCauses) },
            "eraseTenant" to { tx -> store.eraseTenant(tx, t, 1) },
        )
    }

    /**
     * `PERS-CT-18`: In `TENANT(A)` ist jede Operation mit dem Mandanten B eine `ScopeViolation` ohne Kennung in der
     * Meldung, ohne Wirkung auf B und ohne Spur in A; ebenso eine Relation mit dem Mandanten B in A, auch in der
     * Installation (SPEC-441 Nr. 2 g) (3)). In der Installation gelingt jede Operation, ebenso die Aufrufe mit A.
     */
    private fun scopeIsChecked(subject: RelationStoreSubject) = with(subject) {
        seed(A, 1L, 2L)
        seed(B, 1L, 2L)
        val keptInB = relation(B, 9, 1, 2)
        insert(B, keptInB)
        val marker = relation(A, 8, 1, 2)
        for ((name, call) in operations(B)) {
            expectScopeViolation("$name mit B in TENANT(A)", listOf(B.value)) {
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    store.insert(tx, A, marker, fixtureOperationCauses)
                    call(tx)
                }
            }
            oracle(find(A, marker) == null) { "$name mit B in TENANT(A) rollte die Transaktion nicht zurück" }
            oracle(bySource(B, keptInB.sourceId) == listOf(keptInB)) { "$name mit B in TENANT(A) änderte B" }
        }
        for (scope in listOf(TransactionScope.Tenant(A), TransactionScope.Installation)) {
            expectScopeViolation("insert mit der Relation von B und tenantId A in $scope", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.insert(tx, A, relation(B, 7, 1, 2), fixtureOperationCauses) }
            }
        }
        oracle(bySource(A, contractId(1)).isEmpty() && bySource(B, contractId(1)) == listOf(keptInB)) {
            "eine Relation mit fremdem Mandanten wirkte"
        }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            operations(B).forEach { (_, call) -> call(tx) }
        }
        unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> operations(A).forEach { (_, call) -> call(tx) } }
        oracle(bySource(B, contractId(1)).isEmpty() && bySource(A, contractId(1)).isEmpty()) {
            "eraseTenant in der Installation und in TENANT(A) entfernte nicht alle Relationen"
        }
    }

    /**
     * `ISO-01`: Lesen nach Kennung und Auflisten unter A: `find`, `between`, `bySource` und `byTarget` nennen allein
     * Relationen von A, auch bei gleicher Kennung und gleichen Enden in B; Seiten mit `after` aufsteigend nach der
     * vorzeichenlosen Kennung, auch an einer unbelegten Startposition. Die Antwort hängt nicht von B ab.
     */
    private fun readsStayInTheTenant(subject: RelationStoreSubject) = with(subject) {
        seed(A, 12L, 22L)
        seed(B, 12L, 22L, 13L, 23L)
        val inA = relation(A, 3, 12, 22)
        val inB = relation(B, 3, 12, 22, version = 5)
        val onlyB = relation(B, 4, 13, 23)
        insert(A, inA)
        insert(B, inB)
        insert(B, onlyB)
        oracle(bySource(A, inA.sourceId) == listOf(inA)) { "bySource unter A nennt nicht allein die Relation von A" }
        oracle(byTarget(A, inA.targetId) == listOf(inA)) { "byTarget unter A nennt nicht allein die Relation von A" }
        oracle(bySource(A, onlyB.sourceId).isEmpty()) { "bySource unter A nennt eine Relation, die nur B trägt" }
        oracle(byTarget(A, onlyB.targetId).isEmpty()) { "byTarget unter A nennt eine Relation, die nur B trägt" }
        oracle(find(A, inA) == inA) { "find unter A liefert nicht die Relation von A" }
        oracle(find(A, onlyB) == null) { "find unter A liefert eine Relation, die nur B trägt" }
        oracle(between(A, inA.sourceId, inA.targetId) == inA) { "between unter A liefert nicht die Relation von A" }
        oracle(between(A, onlyB.sourceId, onlyB.targetId) == null) {
            "between unter A liefert eine Relation, die nur B trägt"
        }
        oracle(between(A, inA.targetId, inA.sourceId) == null) {
            "between liefert die Relation in der umgekehrten Richtung"
        }
        oracle(find(B, inB) == inB && bySource(B, inB.sourceId) == listOf(inB)) {
            "B ist nach dem Lesen unter A verändert"
        }
        pagesAreOrderedAndComplete()
    }

    /** Fünf Relationen mit derselben Quelle und fünf mit demselben Ziel in A, dazu weitere in B; Seiten und `after`. */
    private fun RelationStoreSubject.pagesAreOrderedAndComplete() {
        val source = 50L
        val target = 70L
        seed(A, source, target)
        seed(B, source, target)
        val numbers = listOf(60L, 61L, 62L, 63L)
        val targets = (51L..55L).toList()
        val sources = (56L..59L).toList()
        seed(A, *(targets + sources).toLongArray())
        val fromSource = numbers.mapIndexed { index, id -> relation(A, id, source, targets[index]) } +
            RelationInstance(A, highId(1), TYPE, contractId(source), contractId(targets[4]), 1)
        val toTarget = numbers.mapIndexed { index, id -> relation(A, id + 10, sources[index], target) } +
            RelationInstance(A, highId(2), TYPE, contractId(55), contractId(target), 1)
        (fromSource + toTarget).forEach { insert(A, it) }
        oracle((fromSource + toTarget).all { between(A, it.sourceId, it.targetId) == it }) {
            "between nennt nicht für jedes Paar aus Quelle und Ziel genau die Relation"
        }
        oracle(between(A, contractId(source), contractId(target)) == null) {
            "between liefert zu einem Paar ohne Relation eine Relation mit gleicher Quelle oder gleichem Ziel"
        }
        seed(B, 51L, 52L, 56L)
        insert(B, relation(B, 90, source, 51))
        insert(B, relation(B, 91, 56, target))
        val expectedBySource = unsigned(fromSource)
        val expectedByTarget = unsigned(toTarget)
        oracle(collect(2) { after, size -> bySource(A, contractId(source), after, size) } == expectedBySource) {
            "bySource in Seiten zu 2 weicht von der Ordnung der Kennung ab"
        }
        oracle(collect(2) { after, size -> byTarget(A, contractId(target), after, size) } == expectedByTarget) {
            "byTarget in Seiten zu 2 weicht von der Ordnung der Kennung ab"
        }
        val fetchBySource = { after: UUID?, size: Int -> bySource(A, contractId(source), after, size) }
        val fetchByTarget = { after: UUID?, size: Int -> byTarget(A, contractId(target), after, size) }
        for ((name, expected, fetch) in listOf(
            Triple("bySource", expectedBySource, fetchBySource),
            Triple("byTarget", expectedByTarget, fetchByTarget),
        )) {
            val ids = expected.map { it.relationId }
            oracle(fetch(null, expected.size) == expected) {
                "$name mit limit gleich der Zahl der Relationen weicht ab"
            }
            oracle(fetch(null, expected.size + 1) == expected) {
                "$name mit limit über der Zahl der Relationen weicht ab"
            }
            oracle(fetch(null, 2) == expected.take(2)) { "$name mit limit 2 weicht ab" }
            oracle(fetch(ids[1], 2) == expected.subList(2, 4)) { "$name mit after liefert nicht die Einträge dahinter" }
            val between = contractId(ids[3].leastSignificantBits + 1)
            oracle(fetch(between, LIMIT) == expected.takeLast(1)) {
                "$name nach einer unbelegten Kennung nennt nicht die nächste vorhandene Relation"
            }
            oracle(fetch(ids.last(), LIMIT).isEmpty()) { "$name hinter der letzten Relation ist nicht leer" }
        }
    }

    /** Ruft `eraseTenant` mit [limit], bis es 0 nennt; jede Zahl ist höchstens [limit] (SPEC-441 Nr. 4 d)). */
    private fun RelationStoreSubject.erasedWithLimit(tenantId: TenantId, limit: Int): List<Int> = buildList {
        repeat(MAX_ERASE_CALLS) {
            val erased = unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
                store.eraseTenant(tx, tenantId, limit)
            }
            oracle(erased <= limit) { "eraseTenant mit limit $limit nannte $erased" }
            add(erased)
            if (erased == 0) return@buildList
        }
        throw ContractViolation("eraseTenant nennt nach $MAX_ERASE_CALLS Aufrufen weiter Relationen")
    }

    /**
     * `ISO-03`: `delete` und `eraseTenant` unter A mit einer Relation, die nur B trägt, wirken nicht auf B;
     * `eraseTenant` entfernt höchstens `limit` Relationen des Mandanten und nennt ihre Zahl.
     */
    private fun changesStayInTheTenant(subject: RelationStoreSubject) = with(subject) {
        seed(A, 30L, 31L, 32L, 33L)
        seed(B, 14L, 24L, 34L, 35L)
        val onlyB = relation(B, 5, 14, 24)
        insert(B, onlyB)
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.delete(tx, A, TYPE, onlyB.relationId, onlyB.version, fixtureOperationCauses)) {
                "delete unter A entfernte eine Relation aus B"
            }
            oracle(store.eraseTenant(tx, A, LIMIT) == 0) {
                "eraseTenant unter A nannte Relationen, obwohl A keine trägt"
            }
        }
        oracle(find(B, onlyB) == onlyB && bySource(B, onlyB.sourceId) == listOf(onlyB)) {
            "B ist nach dem Aufruf unter A verändert"
        }
        val own = (1L..3L).map { relation(A, 40 + it, 29 + it, 30 + it) }
        own.forEach { insert(A, it) }
        val counts = erasedWithLimit(A, 2)
        oracle(counts.sum() == own.size) { "eraseTenant mit limit 2 nannte $counts, zusammen nicht ${own.size}" }
        oracle(own.all { find(A, it) == null }) { "eraseTenant ließ Relationen von A stehen" }
        oracle(find(B, onlyB) == onlyB) { "eraseTenant unter A entfernte eine Relation aus B" }
    }

    /**
     * `ISO-05`: Eine Relation unter A auf ein Objekt, das nur B trägt, ist `RELATION_INVALID`; keine Relation entsteht.
     * Dasselbe Ziel in B ist zulässig.
     */
    private fun targetsStayInTheTenant(subject: RelationStoreSubject) = with(subject) {
        seed(A, 15L)
        seed(B, 25L, 15L)
        val toB = relation(A, 6, 15, 25)
        expectViolation("Ziel nur in B", StoreViolationCode.RELATION_INVALID, relationTypeId = TYPE) { insert(A, toB) }
        oracle(find(A, toB) == null && bySource(A, toB.sourceId).isEmpty() && byTarget(A, toB.targetId).isEmpty()) {
            "unter A entstand eine Relation auf ein Objekt aus B"
        }
        val inB = relation(B, 6, 15, 25)
        insert(B, inB)
        oracle(find(B, inB) == inB) { "dieselbe Relation in B ist nicht zulässig" }
        oracle(find(A, toB) == null) { "die Relation in B erschien unter A" }
    }
}
