package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WrittenRelation
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.ObjectModel.ITEM
import io.github.pt9912.openiam.blf.testing.ObjectModel.LINK
import io.github.pt9912.openiam.blf.testing.ObjectModel.NAME
import io.github.pt9912.openiam.blf.testing.ObjectModel.NEEDS
import io.github.pt9912.openiam.blf.testing.ObjectModel.NEEDY
import io.github.pt9912.openiam.blf.testing.ObjectModel.NOTE
import java.util.UUID

/**
 * Szenarien der Änderungen an Objekten: Anlegen, Ändern und Löschen (SPEC-440 Nr. 1 und Nr. 2, SPEC-125 b)),
 * `OCP-SC-01` bis `OCP-SC-06`.
 */
internal object ObjectWriteScenarios {
    val cases: List<ContractCase<ObjectPortsSubject>> = listOf(
        ContractCase("OCP-SC-01", ::createsAtVersionOne),
        ContractCase("OCP-SC-02", ::createsWithRelations),
        ContractCase("OCP-SC-03", ::updatesTheValues),
        ContractCase("OCP-SC-04", ::checksTheExpectedVersionOfAnUpdate),
        ContractCase("OCP-SC-05", ::changesRelationsWithAnUpdate),
        ContractCase("OCP-SC-06", ::deletesAtTheNextVersion),
    )

    /** Ein angelegtes Objekt hat `version` 1; Ergebnis und gelesene Instanz nennen Kennung, Typ, Mandant, Version. */
    private fun createsAtVersionOne(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val result = commands.create(context, ObjectCreation(commandId(), ITEM, named("a")))
        oracle(result.version == 1L) { "create liefert version ${result.version}, erwartet 1" }
        oracle(result.schemaVersion == fixture.schemaVersion) {
            "create nennt nicht die schemaVersion der Installation: ${result.schemaVersion}"
        }
        oracle(result.relations.isEmpty() && result.decisions.isEmpty()) {
            "create ohne Relation und ohne Regel nennt Relationen oder Entscheidungen"
        }
        val read = queries.get(context, ITEM, result.objectId)
        oracle(read.id == result.objectId && read.tenantId == A && read.typeId == ITEM) {
            "get nennt nicht Kennung, Mandant und Typ des angelegten Objekts: $read"
        }
        oracle(read.version == 1L && read.schemaVersion == fixture.schemaVersion && read.properties == named("a")) {
            "get nennt nicht version 1, schemaVersion und Werte des angelegten Objekts: $read"
        }
        val same = commands.create(
            context,
            ObjectCreation(commandId(), ITEM, named("b"), schemaVersion = fixture.schemaVersion),
        )
        oracle(same.version == 1L && same.objectId != result.objectId) {
            "create mit der schemaVersion der Installation legt kein zweites Objekt an"
        }
        val before = listAll(context).size
        expectCode(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, "create mit fremder schemaVersion") {
            commands.create(context, ObjectCreation(commandId(), ITEM, named("c"), schemaVersion = "sha256:fremd"))
        }
        oracle(listAll(context).size == before) { "create mit fremder schemaVersion legt ein Objekt an" }
    }

    /**
     * `create` legt die Relationen mit dem Objekt als Quelle in derselben Transaktion an, eine doppelt genannte einmal;
     * Relationen ändern die `version` der Objekte nicht (SPEC-440 Nr. 2 b) und e)); eine abgewiesene Relation verwirft
     * die Anlage.
     */
    private fun createsWithRelations(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val first = create(context, "t1").objectId
        val second = create(context, "t2").objectId
        val additions = listOf(first, second, first).map { RelationAddition(LINK, it) }
        val created = commands.create(context, ObjectCreation(commandId(), ITEM, named("s"), relations = additions))
        oracle(created.relations.map { it.targetId } == listOf(first, second)) {
            "create nennt nicht je einmal die Relationen zu den beiden Zielen: ${created.relations}"
        }
        val distinct = created.relations.map { it.relationId }.toSet()
        oracle(created.relations.all { it.relationTypeId == LINK } && distinct.size == 2) {
            "create nennt nicht zwei Relationen der Art $LINK mit verschiedener Kennung"
        }
        oracle(created.version == 1L && versionOf(context, created.objectId) == 1L) {
            "Relationen bei der Anlage ändern die version des Objekts"
        }
        oracle(versionOf(context, first) == 1L && versionOf(context, second) == 1L) {
            "Relationen bei der Anlage ändern die version eines Ziels"
        }
        for (written in created.relations) {
            val stored = queries.getRelation(context, LINK, written.relationId)
            oracle(stored.version == 1L && stored.sourceId == created.objectId && stored.targetId == written.targetId) {
                "getRelation nennt nicht die angelegte Relation mit version 1: $stored"
            }
            oracle(stored.tenantId == A && stored.relationTypeId == LINK) { "getRelation nennt Mandant und Art falsch" }
        }
        oracle(relationsFrom(context, created.objectId).size == 2) { "listRelations nennt nicht genau zwei Relationen" }
        rejectsAnInvalidRelationWithTheCreation(context)
    }

    private fun ObjectPortsSubject.rejectsAnInvalidRelationWithTheCreation(context: SecurityContext) {
        val count = listAll(context).size
        val unknown = RelationAddition(LINK, lowId(404))
        expectCode(ErrorCode.RELATION_INVALID, "create mit Relation zu einem fehlenden Ziel") {
            commands.create(context, ObjectCreation(commandId(), ITEM, named("x"), relations = listOf(unknown)))
        }
        oracle(listAll(context).size == count) { "create mit abgewiesener Relation legt das Objekt an" }
        val foreign = create(admin(B), "foreign").objectId
        expectCode(ErrorCode.RELATION_INVALID, "create mit Relation zu einem Objekt des Mandanten B") {
            commands.create(
                context,
                ObjectCreation(commandId(), ITEM, named("x"), relations = listOf(RelationAddition(LINK, foreign))),
            )
        }
        oracle(listAll(context).size == count) { "create mit Ziel eines anderen Mandanten legt das Objekt an" }
    }

    /**
     * `update`: jede Änderung erhöht die `version` um 1; ein nicht genanntes Attribut bleibt, `null` entfernt den Wert;
     * gleichen alle genannten Werte den gespeicherten, entsteht keine Version und das Ergebnis nennt den Stand.
     */
    private fun updatesTheValues(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val id = create(context, "a").objectId
        val first = commands.update(context, update(id, 1, mapOf(NOTE to text("x"))))
        oracle(first.objectId == id && first.version == 2L && first.schemaVersion == fixture.schemaVersion) {
            "update nennt nicht version 2 und die schemaVersion: $first"
        }
        oracle(queries.get(context, ITEM, id).properties == named("a") + (NOTE to text("x"))) {
            "update lässt das nicht genannte Attribut nicht stehen"
        }
        val second = commands.update(context, update(id, 2, mapOf(NOTE to null)))
        oracle(second.version == 3L) { "update mit null erhöht die version nicht auf 3: ${second.version}" }
        oracle(queries.get(context, ITEM, id).properties == named("a")) { "update mit null entfernt den Wert nicht" }
        val absent = commands.update(context, update(id, 3, mapOf(NOTE to null)))
        oracle(absent.version == 3L && versionOf(context, id) == 3L) {
            "update mit null für ein fehlendes Attribut erzeugt eine Version"
        }
        val equal = commands.update(context, update(id, 3, named("a")))
        oracle(equal.objectId == id && equal.version == 3L && versionOf(context, id) == 3L) {
            "update mit gleichen Werten erzeugt eine Version oder nennt nicht den Stand: $equal"
        }
        val third = commands.update(context, update(id, 3, named("b")))
        oracle(third.version == 4L && queries.get(context, ITEM, id).properties == named("b")) {
            "update mit neuem Wert nach einer Änderung ohne Wirkung erhöht nicht auf 4"
        }
    }

    private fun ObjectPortsSubject.update(
        id: UUID,
        expected: Long,
        values: Map<String, TypedValue?>,
    ) = ObjectUpdate(commandId(), ITEM, id, expected, values)

    /**
     * Die erwartete Version ist eine Grenze: genau die gespeicherte gilt, eine darunter und eine darüber ist
     * `OBJECT_VERSION_CONFLICT`, auch für eine Änderung ohne neuen Wert; eine fehlende Kennung und ein Objekt eines
     * anderen Mandanten sind `OBJECT_NOT_FOUND`.
     */
    private fun checksTheExpectedVersionOfAnUpdate(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val id = create(context, "a").objectId
        commands.update(context, update(id, 1, mapOf(NOTE to text("x"))))
        for (expected in listOf(1L, 3L, 0L, Long.MAX_VALUE)) {
            expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "update mit erwarteter version $expected bei version 2") {
                commands.update(context, update(id, expected, mapOf(NOTE to text("y"))))
            }
        }
        expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "update ohne neuen Wert mit veralteter version") {
            commands.update(context, update(id, 1, mapOf(NOTE to text("x"))))
        }
        val stand = queries.get(context, ITEM, id)
        oracle(stand.version == 2L && stand.properties == named("a") + (NOTE to text("x"))) {
            "ein abgewiesenes update ändert das Objekt: $stand"
        }
        oracle(commands.update(context, update(id, 2, mapOf(NOTE to text("y")))).version == 3L) {
            "update mit der gespeicherten version wird abgewiesen"
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "update einer fehlenden Kennung") {
            commands.update(context, update(lowId(404), 1, named("z")))
        }
        val inB = create(admin(B), "b").objectId
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "update eines Objekts des Mandanten B im Mandanten A") {
            commands.update(context, update(inB, 1, named("z")))
        }
        oracle(versionOf(admin(B), inB) == 1L) { "update im Mandanten A ändert das Objekt von B" }
    }

    /**
     * `addRelations` und `removeRelations` wirken in derselben Transaktion und ändern die `version` des Objekts nicht;
     * eine bestehende Relation wird nicht ein zweites Mal angelegt, das Ergebnis nennt sie; eine abgewiesene Relation
     * oder veraltete Relationsversion verwirft die ganze Änderung.
     */
    private fun changesRelationsWithAnUpdate(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val source = create(context, "s").objectId
        val first = create(context, "t1").objectId
        val second = create(context, "t2").objectId
        val added = commands.update(context, withRelations(source, 1, add = listOf(RelationAddition(LINK, first))))
        val link = added.relations.single()
        oracle(added.version == 1L && versionOf(context, source) == 1L) {
            "Relationen in update ändern die version des Objekts: ${added.version}"
        }
        oracle(link.targetId == first && link.relationTypeId == LINK) {
            "update nennt die angelegte Relation nicht: $added"
        }
        val again = commands.update(context, withRelations(source, 1, add = listOf(RelationAddition(LINK, first))))
        oracle(again.relations == listOf(WrittenRelation(LINK, link.relationId, first))) {
            "update mit bestehender Relation nennt nicht die bestehende: ${again.relations}"
        }
        oracle(relationsFrom(context, source).size == 1) { "update legt eine bestehende Relation ein zweites Mal an" }
        val both = commands.update(
            context,
            withRelations(source, 1, mapOf(NOTE to text("x")), add = listOf(RelationAddition(LINK, second))),
        )
        oracle(both.version == 2L && relationsFrom(context, source).size == 2) {
            "update mit Wert und Relation erhöht nicht die version auf 2 und legt die Relation an"
        }
        removalKeepsUnknownRelationsNeutral(context, source, first)
        refusesRemovingRelationToHiddenTarget(source, link)
        removesAndKeepsAtomic(context, source, link)
    }

    /**
     * Eine fehlende, fremde oder mandantenfremde Kennung in `removeRelations` beantwortet allein das Lesen des
     * Quell- und des Zieltyps: mit ihm `OBJECT_NOT_FOUND`, auch ohne Recht zum Entfernen, mit Lesen einzelner Objekte
     * `ACCESS_DENIED` (SPEC-440 Nr. 2 c) und Nr. 4 e), SPEC-126).
     */
    private fun ObjectPortsSubject.removalKeepsUnknownRelationsNeutral(
        context: SecurityContext,
        source: UUID,
        target: UUID,
    ) {
        val otherSource = create(context, "andere-quelle").objectId
        val wrongSource = link(context, otherSource, target)
        val inB = admin(B)
        val foreignSource = create(inB, "fremde-quelle").objectId
        val foreignTarget = create(inB, "fremdes-ziel").objectId
        val foreign = link(inB, foreignSource, foreignTarget)
        val narrow = fixture.principal(
            A,
            "entfernt-mit-objektleserecht",
            ObjectRights(readObjects = setOf(source, target), update = setOf(ITEM), deleteRelation = setOf(LINK)),
        )
        val relationIds = listOf(lowId(404), wrongSource.relationId, foreign.relationId)
        refusesUnknownRemovals(context, source, relationIds, ErrorCode.OBJECT_NOT_FOUND)
        val reader = fixture.principal(A, "entfernt-ohne-relationsrecht-mit-typleserecht",
            ObjectRights(readTypes = setOf(ITEM), update = setOf(ITEM)))
        refusesUnknownRemovals(reader, source, relationIds, ErrorCode.OBJECT_NOT_FOUND)
        refusesUnknownRemovals(narrow, source, relationIds, ErrorCode.ACCESS_DENIED)
        oracle(relationsFrom(context, otherSource).single().relationId == wrongSource.relationId) {
            "update hat eine Relation einer anderen Quelle entfernt"
        }
        oracle(relationsFrom(inB, foreignSource).single().relationId == foreign.relationId) {
            "update hat eine Relation eines anderen Mandanten entfernt"
        }
    }

    private fun ObjectPortsSubject.refusesUnknownRemovals(
        principal: SecurityContext,
        source: UUID,
        ids: List<UUID>,
        code: ErrorCode,
    ) {
        val errors = ids.map { id ->
            val removal = RelationToRemove(LINK, id, 1)
            val update = withRelations(source, 2, mapOf(NOTE to text("y")), remove = listOf(removal))
            val failure = runCatching { commands.update(principal, update) }.exceptionOrNull()
            oracle(failure is BlfException && failure.code == code) {
                "removeRelations einer an der Quelle unbekannten Relation endet mit $failure, erwartet $code"
            }
            failure?.message?.replace(id.toString(), "<relationId>")
        }
        oracle(errors.distinct().size == 1) {
            "removeRelations unterscheidet im Fehlertext fehlende und fremde Relationen"
        }
    }

    private fun ObjectPortsSubject.refusesRemovingRelationToHiddenTarget(source: UUID, link: WrittenRelation) {
        val hidden = ObjectRights(readObjects = setOf(source), update = setOf(ITEM))
        val removes = hidden.copy(createRelation = setOf(LINK), deleteRelation = setOf(LINK))
        val readable = hidden.copy(readObjects = setOf(source, link.targetId))
        val missing = listOf(RelationAddition(LINK, lowId(404)))
        val probes = listOf(
            Triple("entfernt-ohne-zielleserecht", removes, emptyList()),
            Triple("entfernt-ohne-beide-rechte", hidden, emptyList()),
            Triple("entfernt-ohne-relationsrecht", readable, emptyList()),
            Triple("entfernt-ohne-zielleserecht-neben-fehlendem-ziel", removes, missing),
        )
        for ((principal, rights, add) in probes) {
            val context = fixture.principal(A, principal, rights)
            val removal = RelationToRemove(LINK, link.relationId, 1)
            expectCode(ErrorCode.ACCESS_DENIED, "removeRelations: $principal") {
                commands.update(context, withRelations(source, 2, add = add, remove = listOf(removal)))
            }
        }
        refusesRemovingAnUndeclaredRelation(source)
        val admin = admin()
        oracle(relationsFrom(admin, source).any { it.relationId == link.relationId } && versionOf(admin, source) == 2L) {
            "ein abgewiesenes removeRelations ändert die Relation oder die Quellversion"
        }
    }

    /** Neben dem lesbaren Objekt entscheidet das Lesen der genannten Kennung vor der Version (SPEC-383 Nr. 4 b)). */
    private fun ObjectPortsSubject.refusesRemovingAnUndeclaredRelation(source: UUID) {
        val undeclared = ObjectModel.UNDECLARED_LINK
        val readable = everything.copy(readTypes = ObjectModel.allTypes + undeclared)
        val answers = listOf(
            fixture.principal(A, "entfernt-nicht-deklariert", everything) to ErrorCode.ACCESS_DENIED,
            fixture.principal(A, "entfernt-nicht-deklariert-lesbar", readable) to ErrorCode.SCHEMA_VALIDATION_FAILED,
        )
        for ((context, code) in answers) {
            for (version in listOf(2L, 9L)) {
                expectCode(code, "removeRelations einer Relationsart ohne Deklaration bei version $version") {
                    val removal = listOf(RelationToRemove(undeclared, lowId(404), 1))
                    commands.update(context, withRelations(source, version, remove = removal))
                }
            }
        }
    }

    private fun ObjectPortsSubject.removesAndKeepsAtomic(
        context: SecurityContext,
        source: UUID,
        link: WrittenRelation,
    ) {
        expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "update mit veralteter Version der zu entfernenden Relation") {
            val stale = listOf(RelationToRemove(LINK, link.relationId, 2))
            commands.update(context, withRelations(source, 2, mapOf(NOTE to text("y")), remove = stale))
        }
        oracle(relationsFrom(context, source).size == 2 && versionOf(context, source) == 2L) {
            "ein update mit veralteter Relationsversion ändert Relationen oder Objekt"
        }
        expectCode(ErrorCode.RELATION_INVALID, "update mit Wert und Relation zu einem fehlenden Ziel") {
            commands.update(
                context,
                withRelations(source, 2, mapOf(NOTE to text("y")), add = listOf(RelationAddition(LINK, lowId(404)))),
            )
        }
        oracle(queries.get(context, ITEM, source).properties == named("s") + (NOTE to text("x"))) {
            "ein update mit abgewiesener Relation ändert die Werte"
        }
        val removal = RelationToRemove(LINK, link.relationId, 1)
        val removed = commands.update(context, withRelations(source, 2, remove = listOf(removal)))
        val remaining = relationsFrom(context, source).map { it.relationId }
        oracle(removed.version == 2L && link.relationId !in remaining) {
            "update entfernt die Relation nicht oder ändert dabei die version"
        }
    }

    private fun ObjectPortsSubject.withRelations(
        id: UUID,
        expected: Long,
        values: Map<String, TypedValue?> = emptyMap(),
        add: List<RelationAddition> = emptyList(),
        remove: List<RelationToRemove> = emptyList(),
    ) = ObjectUpdate(commandId(), ITEM, id, expected, values, addRelations = add, removeRelations = remove)

    /**
     * `delete`: die Version der Löschung ist die letzte plus 1; danach ist das Objekt nicht mehr lesbar und nicht in
     * `list`; die erwartete Version ist eine Grenze; eine fehlende Kennung und ein Objekt eines anderen Mandanten sind
     * `OBJECT_NOT_FOUND`.
     */
    private fun deletesAtTheNextVersion(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val id = create(context, "a").objectId
        commands.update(context, update(id, 1, mapOf(NOTE to text("x"))))
        commands.update(context, update(id, 2, mapOf(NOTE to text("y"))))
        val other = create(context, "b").objectId
        for (expected in listOf(2L, 4L, 0L)) {
            expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "delete mit erwarteter version $expected bei version 3") {
                commands.delete(context, ObjectDeletion(commandId(), ITEM, id, expected))
            }
        }
        oracle(versionOf(context, id) == 3L) { "ein abgewiesenes delete ändert das Objekt" }
        val deleted = commands.delete(context, ObjectDeletion(commandId(), ITEM, id, 3))
        oracle(deleted.objectId == id && deleted.version == 4L) {
            "delete nennt nicht die Kennung und die Version der Löschung 4: $deleted"
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get nach delete") { queries.get(context, ITEM, id) }
        oracle(listAll(context).map { it.id } == listOf(other)) {
            "list nennt das gelöschte Objekt oder nicht das übrige"
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "delete eines gelöschten Objekts") {
            commands.delete(context, ObjectDeletion(commandId(), ITEM, id, 3))
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "delete einer fehlenden Kennung") {
            commands.delete(context, ObjectDeletion(commandId(), ITEM, lowId(404), 1))
        }
        val inB = create(admin(B), "b").objectId
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "delete eines Objekts des Mandanten B im Mandanten A") {
            commands.delete(context, ObjectDeletion(commandId(), ITEM, inB, 1))
        }
        oracle(versionOf(admin(B), inB) == 1L) { "delete im Mandanten A entfernt das Objekt von B" }
        val needy = commands.create(
            context,
            ObjectCreation(
                commandId(), NEEDY, mapOf(NAME to text("n")), relations = listOf(RelationAddition(NEEDS, other)),
            ),
        )
        oracle(commands.delete(context, ObjectDeletion(commandId(), NEEDY, needy.objectId, 1)).version == 2L) {
            "delete eines Objekts mit ausgehender Relation nennt nicht die Version 2"
        }
    }
}
