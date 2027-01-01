package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.ObjectModel.ITEM
import io.github.pt9912.openiam.blf.testing.ObjectModel.LINK
import io.github.pt9912.openiam.blf.testing.ObjectModel.NAME
import io.github.pt9912.openiam.blf.testing.ObjectModel.NEEDS
import io.github.pt9912.openiam.blf.testing.ObjectModel.NEEDY
import io.github.pt9912.openiam.blf.testing.ObjectModel.OTHER
import io.github.pt9912.openiam.blf.testing.ObjectModel.SINGLE
import java.util.UUID

/**
 * Szenarien der Änderungen an Relationen und des Löschens mit Relationen (SPEC-440 Nr. 1 bis Nr. 3, SPEC-125 a) und
 * b), SPEC-383 Nr. 3), `OCP-SC-07` bis `OCP-SC-10`.
 */
internal object ObjectRelationWriteScenarios {
    val cases: List<ContractCase<ObjectPortsSubject>> = listOf(
        ContractCase("OCP-SC-07", ::deletesWithRelations),
        ContractCase("OCP-SC-08", ::createsARelation),
        ContractCase("OCP-SC-09", ::deletesARelation),
        ContractCase("OCP-SC-10", ::holdsTheCardinalityAfterTheChange),
    )

    private fun ObjectPortsSubject.deleteOf(context: SecurityContext, id: UUID, expected: Long = 1) =
        commands.delete(context, ObjectDeletion(commandId(), ITEM, id, expected))

    /**
     * `delete` entfernt die ausgehenden Relationen, auch eine auf das Objekt selbst, ohne `relation.delete` zu fragen;
     * eine eingehende Referenz weist mit `OBJECT_REFERENCED` ab und ändert nichts; die erwartete Version wird vor den
     * Referenzen geprüft. Die Abweisung nennt weder die Kennung der lesbaren noch die der verborgenen Quelle
     * (SPEC-440 Nr. 2 f), SPEC-125 b) und c), SPEC-126).
     */
    private fun deletesWithRelations(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val target = create(context, "b").objectId
        val self = create(context, "a").objectId
        val referencer = create(context, "c").objectId
        val outgoing = link(context, self, target).relationId
        link(context, self, self)
        val incoming = link(context, referencer, self).relationId
        expectCode(ErrorCode.OBJECT_REFERENCED, "delete mit eingehender Referenz") { deleteOf(context, self) }
        expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "delete mit veralteter Version und eingehender Referenz") {
            deleteOf(context, self, expected = 5)
        }
        oracle(versionOf(context, self) == 1L && relationsFrom(context, self).size == 2) {
            "ein abgewiesenes delete ändert das Objekt oder seine ausgehenden Relationen"
        }
        commands.deleteRelation(context, RelationDeletion(commandId(), LINK, incoming, 1))
        val deleted = deleteOf(context, self)
        oracle(deleted.version == 2L && deleted.relations.isEmpty()) {
            "delete nennt nicht die Version 2 mit leerer Relationsliste: $deleted"
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "getRelation einer mit dem Objekt entfernten Relation") {
            queries.getRelation(context, LINK, outgoing)
        }
        oracle(relationsTo(context, target).isEmpty() && versionOf(context, target) == 1L) {
            "delete entfernt die ausgehende Relation nicht oder ändert die version des Ziels"
        }
        val loop = create(context, "loop").objectId
        link(context, loop, loop)
        oracle(deleteOf(context, loop).version == 2L) { "delete eines Objekts mit Relation auf sich wird abgewiesen" }
        deletesWithoutTheRelationRight(context)
        omitsReferencerIds(context)
    }

    private fun ObjectPortsSubject.deletesWithoutTheRelationRight(context: SecurityContext) {
        val source = create(context, "s").objectId
        val target = create(context, "t").objectId
        link(context, source, target)
        val deleter = fixture.principal(
            A, "deleter", ObjectRights(readObjects = setOf(source), delete = setOf(ITEM)),
        )
        oracle(deleteOf(deleter, source).version == 2L && relationsTo(context, target).isEmpty()) {
            "delete entfernt die ausgehende Relation mit dem Löschrecht am Objekt und ohne Leserecht am Ziel"
        }
    }

    private fun ObjectPortsSubject.omitsReferencerIds(context: SecurityContext) {
        val target = create(context, "t").objectId
        val readable = create(context, "r1").objectId
        val hidden = create(context, "r2").objectId
        link(context, readable, target)
        link(context, hidden, target)
        val deleter = fixture.principal(
            A, "narrow", ObjectRights(readObjects = setOf(target, readable), delete = setOf(ITEM)),
        )
        val failure = runCatching { deleteOf(deleter, target) }.exceptionOrNull()
        oracle(failure is BlfException && failure.code == ErrorCode.OBJECT_REFERENCED) {
            "delete mit eingehenden Referenzen endet mit $failure, erwartet OBJECT_REFERENCED"
        }
        val message = failure?.message.orEmpty()
        oracle(!message.contains(readable.toString(), ignoreCase = true)) {
            "OBJECT_REFERENCED nennt die Kennung der lesbaren Quelle"
        }
        oracle(!message.contains(hidden.toString(), ignoreCase = true)) {
            "OBJECT_REFERENCED nennt die Kennung der verborgenen Quelle"
        }
    }

    /**
     * `createRelation`: `version` 1, die Objekte behalten ihre Version; eine bestehende Relation wird nicht ein zweites
     * Mal angelegt, auch an der Grenze `max`; eine fehlende Quelle ist `OBJECT_NOT_FOUND`; ein fehlendes, fremdes oder
     * nicht lesbares Ziel ist `RELATION_INVALID` ohne Unterschied in Code und Meldung (SPEC-440 Nr. 2 b) und e),
     * SPEC-125 a), SPEC-126).
     */
    private fun createsARelation(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val source = create(context, "s").objectId
        val target = create(context, "t").objectId
        val written = link(context, source, target)
        oracle(written.version == 1L) { "createRelation nennt nicht die version 1: ${written.version}" }
        val stored = queries.getRelation(context, LINK, written.relationId)
        oracle(stored.sourceId == source && stored.targetId == target && stored.version == 1L) {
            "getRelation nennt nicht die angelegte Relation: $stored"
        }
        oracle(versionOf(context, source) == 1L && versionOf(context, target) == 1L) {
            "createRelation ändert die version der Quelle oder des Ziels"
        }
        val again = link(context, source, target)
        oracle(again == written && relationsFrom(context, source).size == 1) {
            "createRelation einer bestehenden Relation nennt nicht die bestehende oder legt eine zweite an: $again"
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "createRelation mit fehlender Quelle") {
            link(context, lowId(404), target)
        }
        refusesTargetsAlike(context, source)
        refusesWrongTypes(context, source, target)
        holdsMax(context)
    }

    /** Die Lesbarkeit eines vorhandenen Objekts ersetzt seinen deklarierten Quell- oder Zieltyp nicht. */
    private fun ObjectPortsSubject.refusesWrongTypes(context: SecurityContext, source: UUID, target: UUID) {
        val other = create(context, "anderer-typ", typeId = OTHER).objectId
        expectCode(ErrorCode.RELATION_INVALID, "createRelation mit vorhandenem falschem Quelltyp") {
            link(context, other, target)
        }
        expectCode(ErrorCode.RELATION_INVALID, "createRelation mit vorhandenem falschem Zieltyp") {
            link(context, source, other)
        }
        val wronglyLinked = relationsTo(context, target).any { it.sourceId == other } ||
            relationsFrom(context, source).any { it.targetId == other }
        oracle(!wronglyLinked) {
            "createRelation hat eine Relation mit abweichendem Quell- oder Zieltyp angelegt"
        }
    }

    private fun ObjectPortsSubject.refusesTargetsAlike(context: SecurityContext, source: UUID) {
        val inB = create(admin(B), "b").objectId
        val visible = create(context, "v").objectId
        val unreadable = create(context, "u").objectId
        val narrow = fixture.principal(
            A, "narrow", ObjectRights(readObjects = setOf(source, visible), createRelation = setOf(LINK)),
        )
        val failures = listOf(lowId(404), inB, unreadable).map { target ->
            val failure = runCatching { link(narrow, source, target) }.exceptionOrNull()
            oracle(failure is BlfException && failure.code == ErrorCode.RELATION_INVALID) {
                "createRelation zu einem fehlenden, fremden oder nicht lesbaren Ziel endet mit $failure"
            }
            failure
        }
        oracle(failures.map { it?.message }.toSet().size == 1) {
            "die Meldungen für fehlendes, fremdes und nicht lesbares Ziel unterscheiden sich"
        }
        oracle(failures.none { f -> listOf(inB, unreadable).any { f?.message.orEmpty().contains(it.toString()) } }) {
            "die Abweisung nennt die Kennung eines Ziels, das der Principal nicht lesen darf"
        }
        oracle(link(narrow, source, visible).version == 1L) { "createRelation zu einem lesbaren Ziel wird abgewiesen" }
        oracle(relationsFrom(context, source).none { it.targetId == unreadable || it.targetId == inB }) {
            "eine abgewiesene Relation ist angelegt"
        }
    }

    /** An der Grenze `max` 1 gilt die erste Relation, eine zweite zu anderem Ziel nicht, die bestehende erneut. */
    private fun ObjectPortsSubject.holdsMax(context: SecurityContext) {
        val source = create(context, "s").objectId
        val first = create(context, "t1").objectId
        val second = create(context, "t2").objectId
        val written = link(context, source, first, SINGLE)
        expectCode(ErrorCode.RELATION_INVALID, "createRelation über max 1") { link(context, source, second, SINGLE) }
        oracle(link(context, source, first, SINGLE) == written) {
            "createRelation der bestehenden Relation an der Grenze max 1 nennt nicht die bestehende"
        }
        oracle(relationsFrom(context, source, SINGLE).size == 1) {
            "an der Grenze max 1 besteht nicht genau eine Relation"
        }
    }

    /**
     * `deleteRelation`: die Version der Löschung ist die letzte plus 1; die erwartete Version ist eine Grenze; eine
     * fehlende Relation entscheidet allein das Lesen des Quell- und des Zieltyps: mit beiden `OBJECT_NOT_FOUND`, auch
     * ohne Recht zum Entfernen, sonst `ACCESS_DENIED`, auch mit diesem Recht; ebenso endet eine vorhandene Relation mit
     * nicht lesbarer Quelle oder nicht lesbarem Ziel; die Objekte behalten ihre Version (SPEC-440 Nr. 2 a) und b),
     * Nr. 4 e), SPEC-126, SPEC-383 Nr. 3 und Nr. 4).
     */
    private fun deletesARelation(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val source = create(context, "s").objectId
        val target = create(context, "t").objectId
        val relation = link(context, source, target)
        for (expected in listOf(0L, 2L)) {
            expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "deleteRelation mit erwarteter version $expected bei 1") {
                commands.deleteRelation(context, RelationDeletion(commandId(), LINK, relation.relationId, expected))
            }
        }
        refusesToDeleteANonReadableTarget(source, target, relation.relationId)
        oracle(relationsFrom(context, source).size == 1) { "ein abgewiesenes deleteRelation entfernt die Relation" }
        val deleted = commands.deleteRelation(context, RelationDeletion(commandId(), LINK, relation.relationId, 1))
        oracle(deleted.relationId == relation.relationId && deleted.version == 2L) {
            "deleteRelation nennt nicht die Kennung und die Version der Löschung 2: $deleted"
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "getRelation nach deleteRelation") {
            queries.getRelation(context, LINK, relation.relationId)
        }
        oracle(versionOf(context, source) == 1L && versionOf(context, target) == 1L) {
            "deleteRelation ändert die version der Quelle oder des Ziels"
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "deleteRelation einer gelöschten Relation") {
            commands.deleteRelation(context, RelationDeletion(commandId(), LINK, relation.relationId, 1))
        }
        val inB = admin(B).let { link(it, create(it, "s").objectId, create(it, "t").objectId) }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "deleteRelation einer Relation des Mandanten B im Mandanten A") {
            commands.deleteRelation(context, RelationDeletion(commandId(), LINK, inB.relationId, 1))
        }
        val reader = fixture.principal(A, "reader", ObjectRights(readTypes = setOf(ITEM)))
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "deleteRelation einer fehlenden Relation mit Lesen ohne Entfernen") {
            commands.deleteRelation(reader, RelationDeletion(commandId(), LINK, lowId(404), 1))
        }
        answersByTheTypesOfBothEnds()
        val remover = fixture.principal(A, "remover", ObjectRights(deleteRelation = setOf(LINK)))
        expectCode(ErrorCode.ACCESS_DENIED, "deleteRelation einer fehlenden Relation mit Entfernen ohne Lesen") {
            commands.deleteRelation(remover, RelationDeletion(commandId(), LINK, lowId(404), 1))
        }
    }

    private fun ObjectPortsSubject.refusesToDeleteANonReadableTarget(source: UUID, target: UUID, relationId: UUID) {
        val hidden = ObjectRights(readObjects = setOf(source))
        val deletes = hidden.copy(deleteRelation = setOf(LINK))
        val probes = listOf(
            Triple("deletes-link", deletes, ErrorCode.ACCESS_DENIED),
            Triple("deletes-without-both-rights", hidden, ErrorCode.ACCESS_DENIED),
            Triple("deletes-without-source", deletes.copy(readObjects = setOf(target)), ErrorCode.ACCESS_DENIED),
            Triple("deletes-without-link", hidden.copy(readObjects = setOf(source, target)), ErrorCode.ACCESS_DENIED),
        )
        for ((principal, rights, code) in probes) {
            val context = fixture.principal(A, principal, rights)
            expectCode(code, "deleteRelation: $principal") {
                commands.deleteRelation(context, RelationDeletion(commandId(), LINK, relationId, 1))
            }
        }
        val partial = fixture.principal(A, "checks-missing-link", deletes)
        expectCode(ErrorCode.ACCESS_DENIED, "deleteRelation mit fehlender Relation und eingeschränktem Leserecht") {
            commands.deleteRelation(partial, RelationDeletion(commandId(), LINK, lowId(404), 1))
        }
    }

    /**
     * `OBJECT_NOT_FOUND` für eine fehlende Relation erhält allein, wer beide Typen uneingeschränkt lesen darf. Eine
     * Relationsart ohne Deklaration beantwortet das Lesen der genannten Kennung: ohne es wie eine fehlende Relation,
     * mit ihm `SCHEMA_VALIDATION_FAILED`, auch ohne Recht zum Entfernen (SPEC-383 Nr. 4 b)).
     */
    private fun ObjectPortsSubject.answersByTheTypesOfBothEnds() {
        for (readable in listOf(setOf(NEEDY), setOf(ITEM), setOf(NEEDY, ITEM))) {
            val rights = ObjectRights(readTypes = readable, deleteRelation = setOf(NEEDS))
            val context = fixture.principal(A, "reads-${readable.joinToString("-")}", rights)
            val code = if (readable.size == 2) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED
            expectCode(code, "deleteRelation einer fehlenden Relation mit Lesen von $readable") {
                commands.deleteRelation(context, RelationDeletion(commandId(), NEEDS, lowId(404), 1))
            }
        }
        val undeclared = ObjectModel.UNDECLARED_LINK
        val blind = fixture.principal(A, "undeclared-blind", everything.copy(deleteRelation = setOf(undeclared)))
        val named = fixture.principal(A, "undeclared-named", ObjectRights(readTypes = setOf(undeclared)))
        val answers = listOf(blind to ErrorCode.ACCESS_DENIED, named to ErrorCode.SCHEMA_VALIDATION_FAILED)
        for ((context, code) in answers) {
            expectCode(code, "deleteRelation einer Relationsart ohne Deklaration, ${context.principalId}") {
                commands.deleteRelation(context, RelationDeletion(commandId(), undeclared, lowId(404), 1))
            }
        }
    }

    /**
     * Die Kardinalität gilt für den Stand nach der Änderung, auch `min`: Das Entfernen der einzigen Relation allein
     * ist `RELATION_INVALID`, Entfernen und Anlegen in einem `update` gilt; `max` ist eine Grenze (SPEC-440 Nr. 2 c),
     * SPEC-125 a)).
     */
    private fun holdsTheCardinalityAfterTheChange(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val context = admin()
        val targets = (1..4).map { create(context, "t$it").objectId }
        expectCode(ErrorCode.RELATION_INVALID, "create mit min 1 ohne Relation") {
            commands.create(context, ObjectCreation(commandId(), NEEDY, mapOf(NAME to text("n"))))
        }
        val first = RelationAddition(NEEDS, targets[0])
        val needy = commands.create(
            context,
            ObjectCreation(commandId(), NEEDY, mapOf(NAME to text("n")), relations = listOf(first)),
        )
        val only = needy.relations.single()
        val removal = listOf(RelationToRemove(NEEDS, only.relationId, 1))
        expectCode(ErrorCode.RELATION_INVALID, "update, das die einzige Relation bei min 1 entfernt") {
            commands.update(context, needyUpdate(needy.objectId, remove = removal))
        }
        expectCode(ErrorCode.RELATION_INVALID, "deleteRelation der einzigen Relation bei min 1") {
            commands.deleteRelation(context, RelationDeletion(commandId(), NEEDS, only.relationId, 1))
        }
        oracle(relationsFrom(context, needy.objectId, NEEDS).size == 1) {
            "eine abgewiesene Änderung entfernt die Relation"
        }
        val replaced = commands.update(
            context,
            needyUpdate(needy.objectId, add = listOf(RelationAddition(NEEDS, targets[1])), remove = removal),
        )
        val current = relationsFrom(context, needy.objectId, NEEDS)
        oracle(replaced.relations.single().targetId == targets[1] && current.size == 1) {
            "update, das die Relation ersetzt, hält nicht den Stand von genau einer Relation"
        }
        val second = listOf(RelationAddition(NEEDS, targets[2]))
        val third = commands.update(context, needyUpdate(needy.objectId, add = second))
        oracle(third.relations.size == 1 && relationsFrom(context, needy.objectId, NEEDS).size == 2) {
            "update bis max 2 legt nicht die zweite Relation an"
        }
        expectCode(ErrorCode.RELATION_INVALID, "update über max 2") {
            commands.update(context, needyUpdate(needy.objectId, add = listOf(RelationAddition(NEEDS, targets[3]))))
        }
        oracle(relationsFrom(context, needy.objectId, NEEDS).size == 2) { "update über max 2 legt eine Relation an" }
    }

    private fun ObjectPortsSubject.needyUpdate(
        id: UUID,
        add: List<RelationAddition> = emptyList(),
        remove: List<RelationToRemove> = emptyList(),
    ) = ObjectUpdate(commandId(), NEEDY, id, 1, emptyMap(), addRelations = add, removeRelations = remove)
}
