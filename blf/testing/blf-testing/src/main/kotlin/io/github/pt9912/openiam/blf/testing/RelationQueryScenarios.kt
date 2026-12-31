package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.ObjectModel.HIDDEN
import io.github.pt9912.openiam.blf.testing.ObjectModel.ITEM
import io.github.pt9912.openiam.blf.testing.ObjectModel.LINK
import io.github.pt9912.openiam.blf.testing.ObjectModel.NEEDS
import io.github.pt9912.openiam.blf.testing.ObjectModel.NEEDY
import io.github.pt9912.openiam.blf.testing.ObjectModel.SINGLE
import java.util.UUID

/**
 * Szenarien des Lesens von Relationen und der Zustände der Lese-Operationen (SPEC-440 Nr. 4 c) bis e), SPEC-126,
 * SPEC-288), `OQP-SC-05` bis `OQP-SC-07`.
 */
internal object RelationQueryScenarios {
    private const val MAX_LIMIT = 1000

    val cases: List<ContractCase<ObjectPortsSubject>> = listOf(
        ContractCase("OQP-SC-05", ::getsARelation),
        ContractCase("OQP-SC-06", ::listsRelations),
        ContractCase("OQP-SC-07", ::refusesBeforeReadyAndInANonActiveTenant),
    )

    /**
     * `getRelation` nennt die Relation, wenn der Principal Quelle und Ziel lesen darf, sonst `ACCESS_DENIED`; eine
     * Relation, deren Deklaration das Lesen über die Objekt-Ports ausschließt, ist `ACCESS_DENIED`; für eine fehlende
     * Kennung gilt die Berechtigung am Typ der Quelle und an dem des Ziels, für eine Relationsart ohne Deklaration die
     * an der genannten Kennung (SPEC-440 Nr. 4 c) bis e), SPEC-383 Nr. 4 b)).
     */
    private fun getsARelation(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val source = create(admin, "s").objectId
        val target = create(admin, "t").objectId
        val other = create(admin, "u").objectId
        val relation = link(admin, source, target)
        val hidden = link(admin, source, target, HIDDEN)
        val read = queries.getRelation(admin, LINK, relation.relationId)
        oracle(read == RelationInstance(A, relation.relationId, LINK, source, target, 1)) {
            "getRelation nennt nicht Mandant, Kennung, Art, Quelle, Ziel und version 1: $read"
        }
        val both = fixture.principal(A, "both", ObjectRights(readObjects = setOf(source, target)))
        oracle(queries.getRelation(both, LINK, relation.relationId) == read) {
            "getRelation mit Recht an Quelle und Ziel nennt nicht die Relation"
        }
        val unreadable = listOf(
            "nur die Quelle" to setOf(source, other),
            "nur das Ziel" to setOf(target, other),
            "keines von beiden" to setOf(other),
        ).map { (what, readable) ->
            val who = fixture.principal(A, "reads-$what", ObjectRights(readObjects = readable))
            what to runCatching { queries.getRelation(who, LINK, relation.relationId) }.exceptionOrNull()
        }
        for ((what, failure) in unreadable) {
            oracle(failure is BlfException && failure.code == ErrorCode.ACCESS_DENIED) {
                "getRelation mit Recht an $what endet mit $failure, erwartet ACCESS_DENIED"
            }
        }
        expectCode(ErrorCode.ACCESS_DENIED, "getRelation einer Relation, die die Objekt-Ports nicht lesen") {
            queries.getRelation(admin, HIDDEN, hidden.relationId)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "getRelation einer fehlenden Relation der Art ohne Objekt-Ports") {
            queries.getRelation(admin, HIDDEN, lowId(404))
        }
        refusesMissingRelationsByTheTypesOfBothEnds(relation.relationId)
    }

    private fun ObjectPortsSubject.refusesMissingRelationsByTheTypesOfBothEnds(id: UUID) {
        val itemReader = fixture.principal(A, "item-reader", ObjectRights(readTypes = setOf(ITEM)))
        val narrow = fixture.principal(A, "narrow", ObjectRights(readObjects = setOf(lowId(1))))
        val nobody = fixture.principal(A, "nobody", ObjectRights())
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "getRelation einer fehlenden Relation mit Recht am Quelltyp") {
            queries.getRelation(itemReader, LINK, lowId(404))
        }
        for ((what, who) in listOf("allein an einzelnen Objekten" to narrow, "ohne Recht" to nobody)) {
            expectCode(ErrorCode.ACCESS_DENIED, "getRelation einer fehlenden Relation $what") {
                queries.getRelation(who, LINK, lowId(404))
            }
        }
        for (readable in listOf(setOf(NEEDY), setOf(ITEM), setOf(NEEDY, ITEM))) {
            val who = fixture.principal(A, "reads-${readable.joinToString("-")}", ObjectRights(readTypes = readable))
            val code = if (readable.size == 2) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED
            expectCode(code, "getRelation einer fehlenden Relation mit Lesen von $readable") {
                queries.getRelation(who, NEEDS, lowId(404))
            }
        }
        val undeclared = ObjectModel.UNDECLARED_LINK
        val named = fixture.principal(A, "reads-undeclared", ObjectRights(readTypes = setOf(undeclared)))
        for ((who, code) in listOf(admin() to ErrorCode.ACCESS_DENIED, named to ErrorCode.SCHEMA_VALIDATION_FAILED)) {
            expectCode(code, "getRelation einer Relationsart ohne Deklaration, ${who.principalId}") {
                queries.getRelation(who, undeclared, lowId(404))
            }
        }
        val inB = admin(B).let { link(it, create(it, "s").objectId, create(it, "t").objectId) }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "getRelation einer Relation des Mandanten B im Mandanten A") {
            queries.getRelation(itemReader, LINK, inB.relationId)
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "getRelation unter einer anderen Relationsart") {
            queries.getRelation(itemReader, SINGLE, id)
        }
        val messages = listOf(nobody to id, nobody to lowId(404)).map { (who, target) ->
            runCatching { queries.getRelation(who, LINK, target) }.exceptionOrNull()?.message
        }
        oracle(messages.toSet().size == 1) {
            "die Meldungen für vorhandene und fehlende Relation ohne Recht unterscheiden sich"
        }
    }

    /**
     * `listRelations` nennt genau eines von `sourceId` und `targetId`, aufsteigend nach der vorzeichenlosen Folge der
     * `relationId`, mit `nextCursor` allein, wo eine weitere folgt; Einträge mit nicht lesbarem anderen Ende fehlen;
     * ohne Recht an dem genannten Ende ist es `ACCESS_DENIED` (SPEC-440 Nr. 4 c), SPEC-288).
     */
    private fun listsRelations(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val source = create(admin, "s").objectId
        val targets = (1..3).map { create(admin, "t$it").objectId }
        val outsider = create(admin, "u").objectId
        fixture.nextIds(lowId(30), highId(1), lowId(10))
        targets.forEach { link(admin, source, it) }
        link(admin, outsider, targets[0])
        link(admin, source, targets[0], SINGLE)
        val bySource = RelationQuery(LINK, sourceId = source)
        val all = relationsFrom(admin, source)
        oracle(all.map { it.targetId } == listOf(targets[2], targets[0], targets[1])) {
            "listRelations nennt nicht aufsteigend nach der vorzeichenlosen relationId: ${all.map { it.relationId }}"
        }
        val pages = relationPagesOf(admin, bySource.copy(limit = 2))
        val cursors = listOf(lowId(30).toString(), null)
        oracle(pages.map { it.items.size } == listOf(2, 1) && pages.map { it.nextCursor } == cursors) {
            "listRelations mit limit 2 bildet nicht die Seiten zu 2 und 1 mit nextCursor allein auf der ersten"
        }
        oracle(relationPagesOf(admin, bySource.copy(limit = 3)).let { it.size == 1 && it[0].nextCursor == null }) {
            "listRelations mit limit gleich der Zahl der Relationen bildet nicht genau eine Seite ohne nextCursor"
        }
        val between = bySource.copy(cursor = lowId(20).toString())
        val afterBetween = relationPagesOf(admin, between).flatMap { it.items }.map { it.relationId }
        oracle(afterBetween == all.drop(1).map { it.relationId }) {
            "listRelations nach einem cursor ohne Relation beginnt nicht hinter der nächstgrößeren relationId"
        }
        val last = bySource.copy(cursor = highId(1).toString())
        oracle(queries.listRelations(admin, last).let { it.items.isEmpty() && it.nextCursor == null }) {
            "listRelations nach der letzten relationId nennt Relationen oder einen nextCursor"
        }
        oracle(relationsTo(admin, targets[0]).map { it.sourceId } == listOf(source, outsider)) {
            "listRelations nach dem Ziel nennt nicht die beiden Relationen der Art in der Ordnung der relationId"
        }
        checksTheFormOfTheQuery(admin, source, targets[0])
        omitsWhatTheEndsHide(source, targets)
        holdsRelationAdmission(source, targets[0])
        hiddenRelationsDoNotMakePages(admin, source, targets)
    }

    private fun ObjectPortsSubject.checksTheFormOfTheQuery(admin: SecurityContext, source: UUID, target: UUID) {
        val bySource = RelationQuery(LINK, sourceId = source)
        val forms = listOf(
            "ohne sourceId und targetId" to RelationQuery(LINK),
            "mit sourceId und targetId" to RelationQuery(LINK, sourceId = source, targetId = target),
            "mit limit 0" to bySource.copy(limit = 0),
            "mit limit ${MAX_LIMIT + 1}" to bySource.copy(limit = MAX_LIMIT + 1),
            "mit limit -1" to bySource.copy(limit = -1),
            "mit cursor 'x'" to bySource.copy(cursor = "x"),
        )
        for ((what, query) in forms) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "listRelations $what") {
                queries.listRelations(admin, query)
            }
        }
        for (limit in listOf(1, MAX_LIMIT)) {
            oracle(queries.listRelations(admin, bySource.copy(limit = limit)).items.isNotEmpty()) {
                "listRelations mit limit $limit wird abgewiesen"
            }
        }
        expectCode(ErrorCode.ACCESS_DENIED, "listRelations einer Art ohne Objekt-Ports") {
            queries.listRelations(admin, RelationQuery(HIDDEN, sourceId = source))
        }
        val inB = admin(B)
        fixture.nextIds(source, target)
        val sourceInB = create(inB, "s").objectId
        val targetInB = create(inB, "t").objectId
        link(inB, sourceInB, targetInB)
        oracle(relationsFrom(admin, source).size == 3 && relationsFrom(inB, sourceInB).size == 1) {
            "listRelations nennt die Relation eines anderen Mandanten, dessen Objekte dieselben Kennungen tragen"
        }
        oracle(relationsTo(admin, target).size == 2 && relationsTo(inB, targetInB).size == 1) {
            "listRelations nach dem Ziel nennt die Relation eines anderen Mandanten mit derselben Kennung"
        }
    }

    private fun ObjectPortsSubject.omitsWhatTheEndsHide(source: UUID, targets: List<UUID>) {
        val readable = setOf(source, targets[0], targets[2])
        val partial = fixture.principal(A, "partial", ObjectRights(readObjects = readable))
        val shown = relationsFrom(partial, source)
        oracle(shown.map { it.targetId } == listOf(targets[2], targets[0])) {
            "listRelations nennt nicht genau die Relationen mit lesbarem anderen Ende: ${shown.map { it.targetId }}"
        }
        val blind = fixture.principal(A, "blind", ObjectRights(readObjects = setOf(targets[0])))
        expectCode(ErrorCode.ACCESS_DENIED, "listRelations nach einer Quelle ohne Recht") {
            queries.listRelations(blind, RelationQuery(LINK, sourceId = source))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "listRelations nach einem Ziel ohne Recht") {
            queries.listRelations(partial, RelationQuery(LINK, targetId = targets[1]))
        }
    }

    private fun ObjectPortsSubject.holdsRelationAdmission(source: UUID, target: UUID) {
        val nobody = fixture.principal(A, "no-relation-read", ObjectRights())
        val restricted = fixture.principal(A, "reads-end", ObjectRights(readObjects = setOf(source, target)))
        val request = RelationQuery(LINK, sourceId = source)
        val categories = listOf(
            request.copy(relationTypeId = "LINK") to ErrorCode.SCHEMA_VALIDATION_FAILED,
            request.copy(relationTypeId = "") to ErrorCode.SCHEMA_VALIDATION_FAILED,
            request.copy(relationTypeId = "a".repeat(41)) to ErrorCode.SCHEMA_VALIDATION_FAILED,
            request.copy(sourceId = null) to ErrorCode.SCHEMA_VALIDATION_FAILED,
            request.copy(targetId = target) to ErrorCode.SCHEMA_VALIDATION_FAILED,
            request.copy(relationTypeId = "a".repeat(40)) to ErrorCode.ACCESS_DENIED,
            request.copy(relationTypeId = "unbekannt") to ErrorCode.ACCESS_DENIED,
            request.copy(cursor = "x") to ErrorCode.ACCESS_DENIED,
            request.copy(limit = 0) to ErrorCode.ACCESS_DENIED,
        )
        for ((query, code) in categories) {
            expectCode(code, "listRelations ohne Leserecht, Typ, Ende und Seiteneingaben") {
                queries.listRelations(nobody, query)
            }
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "listRelations mit lesbarem Ende und unbekannter Relationsart") {
            queries.listRelations(restricted, request.copy(relationTypeId = "unbekannt"))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "listRelations nach unlesbarem Ziel mit ungültiger Seitengröße") {
            queries.listRelations(nobody, RelationQuery(LINK, targetId = target, limit = 0))
        }
    }

    private fun ObjectPortsSubject.hiddenRelationsDoNotMakePages(
        admin: SecurityContext,
        source: UUID,
        targets: List<UUID>,
    ) {
        val anotherHiddenTarget = create(admin, "unsichtbares-ziel").objectId
        fixture.nextIds(lowId(5))
        link(admin, source, anotherHiddenTarget)
        val sourceReader = fixture.principal(
            A, "sources-page", ObjectRights(readObjects = setOf(source, targets[0], targets[2])),
        )
        assertTwoReadableRelations(sourceReader, RelationQuery(LINK, sourceId = source), listOf(lowId(10), lowId(30)))

        val target = create(admin, "seitenziel").objectId
        val sources = (1..4).map { create(admin, "quelle-$it").objectId }
        fixture.nextIds(lowId(51), lowId(52), lowId(53), lowId(54))
        sources.forEach { link(admin, it, target) }
        val targetReader = fixture.principal(
            A, "targets-page", ObjectRights(readObjects = setOf(target, sources[1], sources[2])),
        )
        assertTwoReadableRelations(targetReader, RelationQuery(LINK, targetId = target), listOf(lowId(52), lowId(53)))
    }

    private fun ObjectPortsSubject.assertTwoReadableRelations(
        reader: SecurityContext,
        query: RelationQuery,
        visibleIds: List<UUID>,
    ) {
        val singlePage = queries.listRelations(reader, query.copy(limit = 2))
        oracle(singlePage.items.map { it.relationId } == visibleIds && singlePage.nextCursor == null) {
            "unsichtbare Relationen dürfen weder Seitenplatz noch Folgecursor begründen: $singlePage"
        }
        val firstPage = queries.listRelations(reader, query.copy(limit = 1))
        oracle(firstPage.items.map { it.relationId } == visibleIds.take(1) &&
            firstPage.nextCursor == visibleIds.first().toString()) {
            "der Folgecursor einer Seite zu 1 muss auf den letzten lesbaren Eintrag zeigen: $firstPage"
        }
        val secondPage = queries.listRelations(reader, query.copy(limit = 1, cursor = firstPage.nextCursor))
        oracle(secondPage.items.map { it.relationId } == visibleIds.drop(1) && secondPage.nextCursor == null) {
            "nach dem letzten lesbaren Eintrag darf kein Folgecursor stehen: $secondPage"
        }
    }

    /**
     * Vor `READY` ist jede lesende Operation `NOT_INITIALIZED`; in `SUSPENDED` und `DELETION_PENDING`
     * `TENANT_SUSPENDED`, in `DELETED` `TENANT_UNKNOWN`; ohne Mandant im Kontext `TENANT_CONTEXT_MISSING` (SPEC-428
     * Nr. 2, SPEC-301 Nr. 6).
     */
    private fun refusesBeforeReadyAndInANonActiveTenant(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val source = create(admin, "s").objectId
        val target = create(admin, "t").objectId
        val relation = link(admin, source, target)
        val calls = mapOf<String, (SecurityContext) -> Any?>(
            "get" to { who -> queries.get(who, ITEM, source) },
            "list" to { who -> queries.list(who, ITEM, null, null) },
            "getRelation" to { who -> queries.getRelation(who, LINK, relation.relationId) },
            "listRelations" to { who -> queries.listRelations(who, RelationQuery(LINK, sourceId = source)) },
        )
        fixture.setReady(false)
        for ((name, call) in calls) expectCode(ErrorCode.NOT_INITIALIZED, "$name vor READY") { call(admin) }
        fixture.setReady(true)
        val states = mapOf(
            TenantState.SUSPENDED to ErrorCode.TENANT_SUSPENDED,
            TenantState.DELETION_PENDING to ErrorCode.TENANT_SUSPENDED,
            TenantState.DELETED to ErrorCode.TENANT_UNKNOWN,
        )
        for ((state, code) in states) {
            fixture.setTenantState(A, state)
            for ((name, call) in calls) expectCode(code, "$name im Zustand $state") { call(admin) }
        }
        fixture.setTenantState(A, TenantState.ACTIVE)
        for ((name, call) in calls) {
            expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "$name ohne Mandanten im Kontext") {
                call(admin.copy(tenantId = null))
            }
        }
        for ((name, call) in calls) {
            oracle(runCatching { call(admin) }.isSuccess) { "$name nach dem Entsperren des Mandanten wirkt nicht" }
        }
    }
}
