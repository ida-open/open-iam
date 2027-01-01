package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.ObjectModel.GHOST
import io.github.pt9912.openiam.blf.testing.ObjectModel.ITEM
import io.github.pt9912.openiam.blf.testing.ObjectModel.LINK
import io.github.pt9912.openiam.blf.testing.ObjectModel.NOTE
import io.github.pt9912.openiam.blf.testing.ObjectModel.TOTAL
import java.util.UUID

/**
 * Szenarien der Regeln, die für jede ändernde Operation gelten: Berechtigung vor allem anderen, Schema, `commandId`,
 * Zustand der Initialisierung und des Mandanten, Mandantentrennung (SPEC-440 Nr. 2 g), Nr. 3 und Nr. 5, SPEC-126,
 * SPEC-443, SPEC-300), `OCP-SC-11` bis `OCP-SC-16`.
 */
internal object ObjectCommandRuleScenarios {
    private const val MAX_COMMAND_ID = 128

    val cases: List<ContractCase<ObjectPortsSubject>> = listOf(
        ContractCase("OCP-SC-11", ::asksForTheRightOfEachOperation),
        ContractCase("OCP-SC-12", ::checksTheSchema),
        ContractCase("OCP-SC-13", ::checksTheFormOfTheCommandId),
        ContractCase("OCP-SC-14", ::repeatsByCommandId),
        ContractCase("OCP-SC-15", ::refusesBeforeReadyAndInANonActiveTenant),
        ContractCase("OCP-SC-16", ::keepsTenantsApart),
    )

    /**
     * Jede Operation verlangt ihr Recht, die Berechtigung kommt vor Version und Existenz, ein Typ ohne Deklaration ist
     * mit Recht `SCHEMA_VALIDATION_FAILED`, ohne `ACCESS_DENIED`; Relationen in `create` und `update` verlangen
     * `relation.create` bzw. `relation.delete` (SPEC-126, SPEC-383 Nr. 3).
     */
    private fun asksForTheRightOfEachOperation(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val id = create(admin, "a").objectId
        val target = create(admin, "t").objectId
        val relation = link(admin, id, target)
        val noWrite = fixture.principal(A, "reader", ObjectRights(readTypes = ObjectModel.allTypes))
        val calls = mapOf<String, (SecurityContext) -> Any?>(
            "create" to { who -> create(who, "x") },
            "update" to { who -> commands.update(who, ObjectUpdate(commandId(), ITEM, id, 1, named("y"))) },
            "delete" to { who -> commands.delete(who, ObjectDeletion(commandId(), ITEM, id, 1)) },
            "createRelation" to { who -> link(who, target, id) },
            "deleteRelation" to { who ->
                commands.deleteRelation(who, RelationDeletion(commandId(), LINK, relation.relationId, 1))
            },
        )
        val missing = mapOf(
            "create" to everything.copy(create = emptySet()),
            "update" to everything.copy(update = emptySet()),
            "delete" to everything.copy(delete = emptySet()),
            "createRelation" to everything.copy(createRelation = emptySet()),
            "deleteRelation" to everything.copy(deleteRelation = emptySet()),
        )
        for ((name, call) in calls) {
            val without = fixture.principal(A, "p-$name", missing.getValue(name))
            expectCode(ErrorCode.ACCESS_DENIED, "$name ohne dieses Recht") { call(without) }
            expectCode(ErrorCode.ACCESS_DENIED, "$name nur lesend") { call(noWrite) }
        }
        oracle(listAll(admin).size == 2 && versionOf(admin, id) == 1L && relationsFrom(admin, id).size == 1) {
            "ein wegen fehlenden Rechts abgewiesener Aufruf ändert den Zustand"
        }
        asksBeforeVersionAndExistence(admin, id)
        asksForTheRelationRights(admin, id, target)
        needsTheReadRightBeforeChanging(calls)
        needsTheRightsAtTheAttributes(id)
        oracle(versionOf(admin, id) == 1L && relationsFrom(admin, id).size == 1) {
            "ein wegen fehlenden Lese- oder Attributrechts abgewiesener Aufruf ändert den Zustand"
        }
    }

    /** Alle Rechte außer `object.read`: allein das Anlegen gelingt (SPEC-383 Nr. 4 a) und e)). */
    private fun ObjectPortsSubject.needsTheReadRightBeforeChanging(calls: Map<String, (SecurityContext) -> Any?>) {
        val blind = fixture.principal(A, "blind", everything.copy(readTypes = emptySet()))
        for ((name, call) in calls - "create") {
            expectCode(ErrorCode.ACCESS_DENIED, "$name ohne object.read") { call(blind) }
        }
        val created = create(blind, "x")
        oracle(created.version == 1L) { "create ohne object.read gelingt nicht: $created" }
    }

    /**
     * Ein Attribut eines bestehenden Objekts setzt oder entfernt nur, wer es lesen und schreiben darf, `HIDE` und
     * `DENY` weisen gleich ab; das Anlegen verlangt allein `attribute.write` (SPEC-382 Nr. 9 b), SPEC-383 Nr. 4 d)).
     * Ohne das Attribut gelingen beide Aufrufe.
     */
    private fun ObjectPortsSubject.needsTheRightsAtTheAttributes(id: UUID) {
        val values = mapOf("ein Wert" to text("y"), "null" to null)
        val rights = mapOf(
            "attribute.read HIDE" to everything.copy(hiddenAttributes = setOf(NOTE)),
            "attribute.read DENY" to everything.copy(deniedAttributes = setOf(NOTE)),
            "attribute.write" to everything.copy(unwritableAttributes = setOf(NOTE)),
        )
        for ((what, limited) in rights) {
            val who = fixture.principal(A, "without-${what.replace(' ', '-')}", limited)
            for ((value, note) in values) {
                expectCode(ErrorCode.ACCESS_DENIED, "update setzt das Attribut auf $value ohne $what") {
                    commands.update(who, ObjectUpdate(commandId(), ITEM, id, 1, mapOf(NOTE to note)))
                }
            }
            val unchanged = commands.update(who, ObjectUpdate(commandId(), ITEM, id, 1, named("a")))
            oracle(unchanged.version == 1L) { "update ohne das Attribut gelingt ohne $what nicht: $unchanged" }
            val creation = ObjectCreation(commandId(), ITEM, named("x") + (NOTE to text("y")))
            if (what == "attribute.write") {
                val before = listAll(admin()).size
                expectCode(ErrorCode.ACCESS_DENIED, "create mit dem Attribut ohne $what") {
                    commands.create(who, creation)
                }
                oracle(listAll(admin()).size == before) { "ein ohne $what abgewiesenes create legt ein Objekt an" }
            } else {
                oracle(commands.create(who, creation).version == 1L) { "create mit dem Attribut verlangt $what" }
            }
            oracle(create(who, "z").version == 1L) { "create ohne das Attribut gelingt ohne $what nicht" }
        }
    }

    private fun ObjectPortsSubject.asksBeforeVersionAndExistence(admin: SecurityContext, id: UUID) {
        val readOnly = fixture.principal(A, "reader", ObjectRights(readTypes = ObjectModel.allTypes))
        expectCode(ErrorCode.ACCESS_DENIED, "update mit veralteter version ohne Recht") {
            commands.update(readOnly, ObjectUpdate(commandId(), ITEM, id, 9, named("y")))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "update einer fehlenden Kennung ohne Recht") {
            commands.update(readOnly, ObjectUpdate(commandId(), ITEM, lowId(404), 1, named("y")))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "delete mit veralteter version ohne Recht") {
            commands.delete(readOnly, ObjectDeletion(commandId(), ITEM, id, 9))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "delete einer fehlenden Kennung ohne Recht") {
            commands.delete(readOnly, ObjectDeletion(commandId(), ITEM, lowId(404), 1))
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "update einer fehlenden Kennung mit Recht") {
            commands.update(admin, ObjectUpdate(commandId(), ITEM, lowId(404), 1, named("y")))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "create eines Typs ohne Deklaration ohne Recht") {
            commands.create(readOnly, ObjectCreation(commandId(), GHOST, named("x")))
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "create eines Typs ohne Deklaration mit Recht") {
            commands.create(admin, ObjectCreation(commandId(), GHOST, named("x")))
        }
    }

    private fun ObjectPortsSubject.asksForTheRelationRights(admin: SecurityContext, id: UUID, target: UUID) {
        val writer = fixture.principal(
            A, "writer", ObjectRights(readTypes = setOf(ITEM), create = setOf(ITEM), update = setOf(ITEM)),
        )
        val before = listAll(admin).size
        expectCode(ErrorCode.ACCESS_DENIED, "create mit Relation ohne relation.create") {
            commands.create(
                writer,
                ObjectCreation(commandId(), ITEM, named("x"), relations = listOf(RelationAddition(LINK, target))),
            )
        }
        expectCode(ErrorCode.ACCESS_DENIED, "update mit addRelations ohne relation.create") {
            commands.update(writer, withRelation(id, add = listOf(RelationAddition(LINK, id))))
        }
        val existing = relationsFrom(admin, id).single()
        expectCode(ErrorCode.ACCESS_DENIED, "update mit removeRelations ohne relation.delete") {
            commands.update(writer, withRelation(id, remove = listOf(RelationToRemove(LINK, existing.relationId, 1))))
        }
        oracle(listAll(admin).size == before && relationsFrom(admin, id).size == 1) {
            "ein wegen fehlenden Relationsrechts abgewiesener Aufruf ändert den Zustand"
        }
    }

    private fun ObjectPortsSubject.withRelation(
        id: UUID,
        add: List<RelationAddition> = emptyList(),
        remove: List<RelationToRemove> = emptyList(),
    ) = ObjectUpdate(commandId(), ITEM, id, 1, emptyMap(), addRelations = add, removeRelations = remove)

    /**
     * Unbekanntes und berechnetes Attribut und fremde `schemaVersion` weisen ohne Mutation ab (SPEC-440 Nr. 2 g),
     * Nr. 3); eine Relationsart ohne Deklaration anzulegen, verweigert schon die Berechtigung (SPEC-382 Nr. 1 h)).
     */
    private fun checksTheSchema(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val id = create(admin, "a").objectId
        val ghostRelation = ObjectModel.UNDECLARED_LINK
        val rights = everything.copy(
            readTypes = ObjectModel.allTypes + ghostRelation,
            createRelation = ObjectModel.allRelations + ghostRelation,
        )
        val broad = fixture.principal(A, "broad", rights)
        val calls = mapOf<String, () -> Any?>(
            "create mit unbekanntem Attribut" to { commands.create(admin, creation(mapOf("kind" to text("x")))) },
            "create mit berechnetem Attribut" to { commands.create(admin, creation(mapOf(TOTAL to text("1")))) },
            "update mit unbekanntem Attribut" to { commands.update(admin, update(id, mapOf("kind" to text("x")))) },
            "update mit berechnetem Attribut" to { commands.update(admin, update(id, mapOf(TOTAL to text("1")))) },
        )
        for ((label, call) in calls) expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, label) { call() }
        for (who in listOf(admin, broad)) {
            expectCode(ErrorCode.ACCESS_DENIED, "create mit Relationsart ohne Deklaration, ${who.principalId}") {
                commands.create(who, creation(named("x"), listOf(RelationAddition(ghostRelation, id))))
            }
            expectCode(ErrorCode.ACCESS_DENIED, "createRelation ohne Deklaration, ${who.principalId}") {
                commands.createRelation(who, RelationCreation(commandId(), ghostRelation, id, id))
            }
        }
        expectCode(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, "update mit fremder schemaVersion") {
            commands.update(admin, update(id, named("b"), schemaVersion = "sha256:fremd"))
        }
        oracle(listAll(admin).size == 1 && queries.get(admin, ITEM, id).properties == named("a")) {
            "ein wegen des Schemas abgewiesener Aufruf ändert den Zustand"
        }
        val fitting = commands.update(admin, update(id, named("b"), schemaVersion = fixture.schemaVersion))
        oracle(fitting.version == 2L) { "update mit der schemaVersion der Installation wird abgewiesen" }
    }

    private fun ObjectPortsSubject.creation(
        values: Map<String, TypedValue>,
        relations: List<RelationAddition> = emptyList(),
    ) = ObjectCreation(commandId(), ITEM, values, relations = relations)

    private fun ObjectPortsSubject.update(
        id: UUID,
        values: Map<String, TypedValue?>,
        schemaVersion: String? = null,
    ) = ObjectUpdate(commandId(), ITEM, id, versionOfNext(id), values, schemaVersion = schemaVersion)

    private fun ObjectPortsSubject.versionOfNext(id: UUID): Long = versionOf(admin(), id)

    /** `commandId` hat 1 bis 128 Zeichen `[A-Za-z0-9_.:-]`, sonst `SCHEMA_VALIDATION_FAILED` ohne Wirkung. */
    private fun checksTheFormOfTheCommandId(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val id = create(admin, "a").objectId
        val target = create(admin, "t").objectId
        val relation = link(admin, id, target)
        val invalid = listOf("", "a".repeat(MAX_COMMAND_ID + 1), "a b", "a/b", "ä", "a;b")
        for (commandId in invalid) {
            val what = "commandId '${commandId.take(8)}'"
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "create mit $what") {
                commands.create(admin, ObjectCreation(commandId, ITEM, named("x")))
            }
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "update mit $what") {
                commands.update(admin, ObjectUpdate(commandId, ITEM, id, 1, named("x")))
            }
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "delete mit $what") {
                commands.delete(admin, ObjectDeletion(commandId, ITEM, id, 1))
            }
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "createRelation mit $what") {
                commands.createRelation(admin, RelationCreation(commandId, LINK, target, id))
            }
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "deleteRelation mit $what") {
                commands.deleteRelation(admin, RelationDeletion(commandId, LINK, relation.relationId, 1))
            }
        }
        oracle(listAll(admin).size == 2 && versionOf(admin, id) == 1L && relationsFrom(admin, id).size == 1) {
            "eine commandId falscher Form ändert den Zustand"
        }
        for (valid in listOf("x", "a".repeat(MAX_COMMAND_ID), "A0_.:-")) {
            oracle(commands.create(admin, ObjectCreation(valid, ITEM, named("v"))).version == 1L) {
                "create mit der commandId '${valid.take(8)}' (${valid.length} Zeichen) wird abgewiesen"
            }
        }
    }

    /**
     * Dieselbe `commandId` mit gleichem Inhalt liefert das erste Ergebnis ohne neue Wirkung, mit anderem Inhalt, auch
     * mit anderer erwarteter Version, `COMMAND_ID_CONFLICT`; sie gilt je Mandant, Aussteller, Principal und Operation;
     * ein Fehler wird nicht aufgezeichnet (SPEC-443 Nr. 2 bis Nr. 5).
     */
    private fun repeatsByCommandId(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val creation = ObjectCreation("same.id", ITEM, named("a"))
        val first = commands.create(admin, creation)
        oracle(commands.create(admin, creation) == first && listAll(admin).size == 1) {
            "die Wiederholung von create liefert nicht das erste Ergebnis oder legt ein zweites Objekt an"
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "create mit derselben commandId und anderem Inhalt") {
            commands.create(admin, creation.copy(properties = named("b")))
        }
        val change = ObjectUpdate("upd.id", ITEM, first.objectId, 1, mapOf(NOTE to text("x")))
        val changed = commands.update(admin, change)
        val repeated = commands.update(admin, change)
        oracle(repeated == changed && changed.version == 2L && versionOf(admin, first.objectId) == 2L) {
            "die Wiederholung von update liefert nicht das erste Ergebnis oder wirkt noch einmal"
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "update mit derselben commandId und anderer erwarteter Version") {
            commands.update(admin, change.copy(expectedVersion = 2))
        }
        val sameId = change.copy(commandId = "same.id", expectedVersion = 2, properties = mapOf(NOTE to text("y")))
        val other = commands.update(admin, sameId)
        oracle(other.version == 3L) { "dieselbe commandId für eine andere Operation ist nicht unabhängig" }
        repeatsDeletionsAndRelations(admin)
        repeatsOnlyWithTheReadRight()
        repeatsOnlyWithTheRightsToChange()
        repeatsOnlyWithTheReadableTarget()
        isIndependentPerCaller(creation)
        doesNotRecordAFailure(admin, first.objectId)
    }

    private fun ObjectPortsSubject.repeatsDeletionsAndRelations(admin: SecurityContext) {
        val source = create(admin, "s").objectId
        val target = create(admin, "t").objectId
        val relation = RelationCreation("rel.id", LINK, source, target)
        val written = commands.createRelation(admin, relation)
        oracle(commands.createRelation(admin, relation) == written && relationsFrom(admin, source).size == 1) {
            "die Wiederholung von createRelation liefert nicht das erste Ergebnis oder legt eine zweite an"
        }
        val removal = RelationDeletion("reldel.id", LINK, written.relationId, 1)
        val removed = commands.deleteRelation(admin, removal)
        oracle(commands.deleteRelation(admin, removal) == removed) {
            "die Wiederholung von deleteRelation liefert nicht das erste Ergebnis"
        }
        val deletion = ObjectDeletion("del.id", ITEM, target, 1)
        val deleted = commands.delete(admin, deletion)
        oracle(commands.delete(admin, deletion) == deleted && deleted.version == 2L) {
            "die Wiederholung von delete liefert nicht das erste Ergebnis"
        }
    }

    /** Nach Entzug eines Leserechts liefert eine Wiederholung kein Ergebnis (SPEC-443 Nr. 4, SPEC-383 Nr. 4 c)). */
    private fun ObjectPortsSubject.repeatsOnlyWithTheReadRight() {
        val setup = admin()
        val source = create(setup, "s").objectId
        val target = create(setup, "t").objectId
        val removed = link(setup, source, create(setup, "u").objectId).relationId
        val gone = create(setup, "g").objectId
        val calls = mapOf<String, (SecurityContext) -> Any?>(
            "update" to { who ->
                commands.update(who, ObjectUpdate("read.upd", ITEM, source, 1, mapOf(NOTE to text("x"))))
            },
            "createRelation" to { who ->
                commands.createRelation(who, RelationCreation("read.rel", LINK, source, target))
            },
            "deleteRelation" to { who ->
                commands.deleteRelation(who, RelationDeletion("read.reldel", LINK, removed, 1))
            },
            "delete" to { who -> commands.delete(who, ObjectDeletion("read.del", ITEM, gone, 1)) },
        )
        fun repeater(rights: ObjectRights) = fixture.principal(A, "repeater", rights)
        val first = calls.mapValues { (_, call) -> call(repeater(everything)) }
        for ((name, call) in calls) {
            expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von $name ohne object.read") {
                call(repeater(everything.copy(readTypes = emptySet())))
            }
            oracle(call(repeater(everything)) == first[name]) { "Wiederholung von $name mit object.read" }
        }
        val hides = everything.copy(hiddenAttributes = setOf(NOTE))
        for (limited in listOf(hides, everything.copy(deniedAttributes = setOf(NOTE)))) {
            expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von update ohne attribute.read") {
                calls.getValue("update")(repeater(limited))
            }
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "Wiederholung mit anderem Inhalt ohne object.read") {
            val other = ObjectUpdate("read.upd", ITEM, source, 1, mapOf(NOTE to text("y")))
            commands.update(repeater(everything.copy(readTypes = emptySet())), other)
        }
    }

    /**
     * Mit allen Leserechten, aber ohne eines der Rechte zum Ändern liefert keine Wiederholung ihr Ergebnis: je Befehl
     * jedes Recht, das sein erster Aufruf verlangt (SPEC-443 Nr. 4).
     */
    private fun ObjectPortsSubject.repeatsOnlyWithTheRightsToChange() {
        val setup = admin()
        val source = create(setup, "s").objectId
        val target = create(setup, "t").objectId
        val removed = link(setup, source, create(setup, "u").objectId).relationId
        val single = link(setup, target, create(setup, "v").objectId).relationId
        val gone = create(setup, "g").objectId
        val note = mapOf(NOTE to text("x"))
        val calls = mapOf<String, (SecurityContext) -> Any?>(
            "create" to { who ->
                val added = listOf(RelationAddition(LINK, target))
                commands.create(who, ObjectCreation("change.new", ITEM, named("n") + note, relations = added))
            },
            "update" to { who ->
                commands.update(who, ObjectUpdate("change.upd", ITEM, source, 1, note,
                    addRelations = listOf(RelationAddition(LINK, target)),
                    removeRelations = listOf(RelationToRemove(LINK, removed, 1))))
            },
            "delete" to { who -> commands.delete(who, ObjectDeletion("change.del", ITEM, gone, 1)) },
            "createRelation" to { who ->
                commands.createRelation(who, RelationCreation("change.rel", LINK, target, source))
            },
            "deleteRelation" to { who ->
                commands.deleteRelation(who, RelationDeletion("change.reldel", LINK, single, 1))
            },
        )
        val without = mapOf(
            "object.create" to everything.copy(create = emptySet()),
            "object.update" to everything.copy(update = emptySet()),
            "object.delete" to everything.copy(delete = emptySet()),
            "attribute.write" to everything.copy(unwritableAttributes = setOf(NOTE)),
            "relation.create" to everything.copy(createRelation = emptySet()),
            "relation.delete" to everything.copy(deleteRelation = emptySet()),
        )
        val required = mapOf(
            "create" to listOf("object.create", "attribute.write", "relation.create"),
            "update" to listOf("object.update", "attribute.write", "relation.create", "relation.delete"),
            "delete" to listOf("object.delete"),
            "createRelation" to listOf("relation.create"),
            "deleteRelation" to listOf("relation.delete"),
        )
        fun changer(rights: ObjectRights) = fixture.principal(A, "changer", rights)
        for ((name, call) in calls) {
            val first = call(changer(everything))
            for (right in required.getValue(name)) {
                expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von $name ohne $right") {
                    call(changer(without.getValue(right)))
                }
            }
            oracle(call(changer(everything)) == first) { "Wiederholung von $name mit allen Rechten" }
        }
    }

    /**
     * Ist das Ziel einer angelegten Relation nicht mehr lesbar, endet die Wiederholung wie der erste Aufruf mit
     * `RELATION_INVALID`, mit Leserecht allein am Ziel auch nach dessen Löschen (SPEC-443 Nr. 4, SPEC-383 Nr. 3).
     */
    private fun ObjectPortsSubject.repeatsOnlyWithTheReadableTarget() {
        val setup = admin()
        val source = create(setup, "s").objectId
        val target = create(setup, "t").objectId
        val added = listOf(RelationAddition(LINK, target))
        val calls = mapOf<String, (SecurityContext) -> Any?>(
            "create" to { who ->
                commands.create(who, ObjectCreation("target.new", ITEM, named("n"), relations = added))
            },
            "update" to { who ->
                commands.update(who, ObjectUpdate("target.upd", ITEM, source, 1, named("s"), addRelations = added))
            },
            "createRelation" to { who ->
                commands.createRelation(who, RelationCreation("target.rel", LINK, source, target))
            },
        )
        fun linker(rights: ObjectRights) = fixture.principal(A, "linker", rights)
        fun reading(vararg objects: UUID) =
            linker(everything.copy(readTypes = emptySet(), readObjects = objects.toSet()))
        val first = calls.mapValues { (_, call) -> call(linker(everything)) }
        for ((name, call) in calls) {
            expectCode(ErrorCode.RELATION_INVALID, "Wiederholung von $name ohne object.read am Ziel der Anlage") {
                call(reading(source))
            }
            oracle(call(reading(source, target)) == first[name]) { "Wiederholung von $name mit object.read am Ziel" }
        }
        for (end in relationsTo(setup, target)) {
            commands.deleteRelation(setup, RelationDeletion(commandId(), LINK, end.relationId, end.version))
        }
        commands.delete(setup, ObjectDeletion(commandId(), ITEM, target, 1))
        for ((name, call) in calls) {
            expectCode(ErrorCode.RELATION_INVALID, "Wiederholung von $name nach dem Löschen des Ziels") {
                call(reading(source, target))
            }
            oracle(call(linker(everything)) == first[name]) { "Wiederholung von $name mit Leserecht am Zieltyp" }
        }
    }

    private fun ObjectPortsSubject.isIndependentPerCaller(creation: ObjectCreation) {
        val callers = listOf(
            admin(A, "other-principal"),
            fixture.principal(A, "admin", everything, issuer = "other-issuer"),
            admin(B),
        )
        val ids = callers.map { commands.create(it, creation).objectId }
        val firstId = commands.create(admin(), creation).objectId
        oracle(ids.toSet().size == callers.size && firstId !in ids) {
            "dieselbe commandId eines anderen Principals, Ausstellers oder Mandanten ist nicht unabhängig"
        }
    }

    private fun ObjectPortsSubject.doesNotRecordAFailure(admin: SecurityContext, id: UUID) {
        val version = versionOf(admin, id)
        expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "update mit veralteter Version") {
            commands.update(admin, ObjectUpdate("later.id", ITEM, id, version + 5, mapOf(NOTE to text("p"))))
        }
        val retry = commands.update(admin, ObjectUpdate("later.id", ITEM, id, version, mapOf(NOTE to text("q"))))
        oracle(retry.version == version + 1) {
            "die commandId eines abgewiesenen Aufrufs ist für einen Aufruf mit anderem Inhalt nicht verwendbar"
        }
    }

    /**
     * Vor `READY` ist jede Operation `NOT_INITIALIZED`; in `SUSPENDED` und `DELETION_PENDING` `TENANT_SUSPENDED`, in
     * `DELETED` `TENANT_UNKNOWN`; ohne Mandant im Kontext `TENANT_CONTEXT_MISSING`; nichts ändert sich (SPEC-440 Nr. 3,
     * SPEC-428 Nr. 2, SPEC-301 Nr. 6).
     */
    private fun refusesBeforeReadyAndInANonActiveTenant(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val admin = admin()
        val id = create(admin, "a").objectId
        val target = create(admin, "t").objectId
        val relation = link(admin, id, target)
        val calls = mapOf<String, (SecurityContext) -> Any?>(
            "create" to { who -> create(who, "x") },
            "update" to { who -> commands.update(who, ObjectUpdate(commandId(), ITEM, id, 1, named("y"))) },
            "delete" to { who -> commands.delete(who, ObjectDeletion(commandId(), ITEM, id, 1)) },
            "createRelation" to { who -> link(who, target, id) },
            "deleteRelation" to { who ->
                commands.deleteRelation(who, RelationDeletion(commandId(), LINK, relation.relationId, 1))
            },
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
        for ((name, call) in calls) {
            expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "$name ohne Mandanten im Kontext") {
                call(admin.copy(tenantId = null))
            }
        }
        fixture.setTenantState(A, TenantState.ACTIVE)
        oracle(listAll(admin).size == 2 && versionOf(admin, id) == 1L && relationsFrom(admin, id).size == 1) {
            "ein Aufruf vor READY, im gesperrten Mandanten oder ohne Mandanten ändert den Zustand"
        }
        oracle(create(admin, "y").version == 1L) { "create nach dem Entsperren des Mandanten wirkt nicht" }
    }

    /** Dieselbe Kennung in zwei Mandanten sind zwei Objekte: Ändern und Löschen in A berührt B nicht. */
    private fun keepsTenantsApart(subject: ObjectPortsSubject) = with(subject) {
        declareObjectModel()
        val inA = admin()
        val inB = admin(B)
        val same = lowId(1)
        fixture.nextIds(same)
        oracle(create(inA, "a").objectId == same) { "die Anlage in A trägt nicht die vorgegebene Kennung" }
        fixture.nextIds(same)
        oracle(create(inB, "b").objectId == same) { "die Anlage in B mit derselben Kennung wird abgewiesen" }
        commands.update(inA, ObjectUpdate(commandId(), ITEM, same, 1, mapOf(NOTE to text("x"))))
        oracle(versionOf(inB, same) == 1L && queries.get(inB, ITEM, same).properties == named("b")) {
            "update in A ändert das Objekt gleicher Kennung in B"
        }
        commands.delete(inA, ObjectDeletion(commandId(), ITEM, same, 2))
        oracle(versionOf(inB, same) == 1L) { "delete in A entfernt das Objekt gleicher Kennung in B" }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get in A nach dem Löschen") { queries.get(inA, ITEM, same) }
    }
}
