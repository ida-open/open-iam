package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.policy.ModelFixture.CASE
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PARENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.REQUEST
import io.github.pt9912.openiam.blf.policy.ModelFixture.STATE
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.edge
import io.github.pt9912.openiam.blf.policy.ModelFixture.identity
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.objectResource
import io.github.pt9912.openiam.blf.policy.ModelFixture.principal
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.request
import io.github.pt9912.openiam.blf.policy.ModelFixture.role
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation
import java.util.UUID
import org.junit.jupiter.api.Test

/**
 * Lese-Regeln eines Prüffalls aus SPEC-387 Nr. 9 b) (4) in beiden Richtungen (Doppel, Verweise, Werte eines Objekts,
 * Felder der Ressource und Aktion der Anfrage): Ohne Wert des gelesenen Felds entfällt die Prüfung, die es liest, und
 * jede Prüfung am selben Ort, die es nicht liest, läuft weiter. Jede Regel hat die Stände aus [assertReadings],
 * darunter je Nachbarfeld des Eintrags und je zwei Nachbarfelder zugleich einen mit Verstoß.
 *
 * @spec SPEC-387 Nr. 9 b) (4)
 */
class ModelCaseReadingTest {
    private val other = UUID.fromString("00000000-0000-4000-8000-000000000099")
    private val resource = "$REQUEST.resource"

    private fun v(path: String) = violation(path)

    private fun reading(
        name: String, cause: List<ModelContentError>, reads: List<ModelContentError>, free: List<ModelContentError>,
        near: List<Neighbor>, make: (Cell) -> Map<String, Any>,
    ) = Reading(name, cause, reads, free, near + Near.otherCase) { cell, neighbor ->
        check(
            model(
                rules = listOf(readRule(), rule("create", "object.create")),
                cases = listOf(make(cell).with(neighbor)) + neighbor?.cases.orEmpty(),
            ),
        )
    }

    /** Ein Eintrag von [list] der Ausgangslage hinter den geführten, dem ein Verstoß den Wert nimmt. */
    private fun inState(list: String, index: Int) = Near.listed("$STATE.$list", listOf("state", list), index, "x")

    /** Ein zweiter Eintrag in `proposedRelations`, der kein Objekt ist. */
    private fun inProposed() = Near.listed(
        "$REQUEST.resource.proposedRelations", listOf("request", "resource", "proposedRelations"), 1, "x",
    )

    /** Ein zweiter Eintrag in `undetermined` des ersten Objekts, der keine Zeichenkette ist. */
    private val undetermined = Near.listed(
        "$STATE.objects[0].undetermined", listOf("state", "objects", 0, "undetermined"), 1,
    )

    private fun withState(
        name: String, cause: List<ModelContentError>, reads: List<ModelContentError>, free: List<ModelContentError>,
        near: List<Neighbor>, make: (Cell) -> Map<String, Any>,
    ) = reading(name, cause, reads, free, near) { case(state = make(it)) }

    private fun asking(
        name: String, cause: List<ModelContentError>, reads: List<ModelContentError>, free: List<ModelContentError>,
        near: List<Neighbor>, make: (Cell) -> Map<String, Any>,
    ) = reading(name, cause, reads, free, near) { case(request = make(it)) }

    /** Die Nachbarfelder der Einträge, die ein Verweis auf ein geführtes Objekt liest: `objects` und `identities`. */
    private val refs = Near.obj(0, "typeId", "objectId") + Near.obj(1, "typeId", "objectId") +
        Near.identity(0, "identityId")

    private fun type(cell: Cell, known: String = "document") = if (cell.cause) "nope" else known

    private fun extra(cell: Cell): Map<String, Any> = if (cell.free) mapOf("x" to "1") else emptyMap()

    private fun documents(cell: Cell, vararg more: Map<String, Any>) =
        listOf(obj(type(cell), DOCUMENT, mapOf("name" to "offen")), obj("org_unit", UNIT)) + more

    /** Verweise auf geführte Objekte lesen `typeId` und `objectId` jedes Eintrags von `objects`. */
    @Test
    fun `Verweise auf Objekte lesen die Objekte der Ausgangslage`() = assertReadings(listOf(
        withState("Ende einer Beziehung liest objects", listOf(v("$STATE.objects[0].typeId")),
            listOf(v("$STATE.relations[0].sourceId")), listOf(v("$STATE.relations[0].dormant")),
            Near.relation(0, "sourceId", "relationTypeId") + refs +
            inState("relations", 1)) { c ->
            state(objects = documents(c), relations = listOf(
                edge("document_unit", if (c.reads) PARENT else DOCUMENT, UNIT) +
                    if (c.free) mapOf("dormant" to "x") else emptyMap(),
            ))
        },
        reading("objectId der Ressource liest objects", listOf(v("$STATE.objects[0].typeId")),
            listOf(v("$resource.objectId")), listOf(v("$resource.x")),
            Near.resource("objectId", "kind", "typeId") + refs) { c ->
            case(
                state = state(objects = documents(c)),
                request = request(resource = objectResource("document", if (c.reads) other else DOCUMENT) + extra(c)),
            )
        },
        reading("targetRef liest objects", listOf(v("$STATE.objects[0].typeId")), listOf(v("$REQUEST.targetRef")),
            listOf(v("$REQUEST.x")),
            Near.request("targetRef", "relationTypeId", "resource") + refs) { c ->
            case(
                state = state(objects = documents(c)),
                request = request("relation.create") + mapOf(
                    "relationTypeId" to "document_unit", "targetRef" to (if (c.reads) PARENT else UNIT).toString(),
                ) + extra(c),
            )
        },
        reading("Ziel einer vorgeschlagenen Beziehung liest objects", listOf(v("$STATE.objects[0].typeId")),
            listOf(v("$resource.proposedRelations[0].targetId")), listOf(v("$resource.x")),
            Near.proposed(0, "targetId", "relationTypeId") + refs +
            inProposed()) { c ->
            case(
                state = state(objects = documents(c)),
                request = request("object.create", mapOf(
                    "kind" to "NEW", "typeId" to "document", "proposedRelations" to listOf(
                        mapOf("relationTypeId" to "document_unit",
                            "targetId" to (if (c.reads) PARENT else UNIT).toString()),
                    ),
                ) + extra(c)),
            )
        },
    ))

    /** Verweise auf Identitäten lesen `identityId` jedes Eintrags von `identities`. */
    @Test
    fun `Verweise auf Identitaeten lesen die Identitaeten der Ausgangslage`() = assertReadings(listOf(
        withState("identityId eines Principals liest identities", listOf(v("$STATE.identities[0].identityId")),
            listOf(v("$STATE.principals[0].identityId")), listOf(v("$STATE.principals[0].systemRoles[0]")),
            Near.principal(0, "identityId") + Near.identity(0, "identityId") +
            inState("principals", 1)) { c ->
            state(
                identities = listOf(identity() + if (c.cause) mapOf("identityId" to "x") else emptyMap()),
                principals = listOf(principal(
                    if (c.reads) OTHER_IDENTITY else IDENTITY, if (c.free) listOf("admin") else emptyList(),
                )),
            )
        },
        withState("assignedTo einer Rolle liest identities", listOf(v("$STATE.identities[0].identityId")),
            listOf(v("$STATE.roles[0].assignedTo[0]")), listOf(v("$STATE.roles[0].permissions[0]")),
            Near.role(0, "assignedTo") + Near.identity(0, "identityId") +
            inState("roles", 1) +
            Near.listed("$STATE.roles[0].assignedTo", listOf("state", "roles", 0, "assignedTo"), 1)) { c ->
            state(
                identities = listOf(identity() + if (c.cause) mapOf("identityId" to "x") else emptyMap()),
                roles = listOf(role(
                    if (c.free) listOf("a b") else listOf(PERMISSION),
                    listOf(if (c.reads) OTHER_IDENTITY else IDENTITY),
                )),
            )
        },
    ))

    /** Ein Doppel liest die Werte, die es vergleicht, und der Verweis auf ein Ende ihre Relationsart. */
    @Test
    fun `Doppel und Enden lesen ihre Werte`() = assertReadings(listOf(
        withState("Doppel von Objekten liest typeId und objectId",
            listOf(v("$STATE.objects[0].typeId")), listOf(v("$STATE.objects[1]")),
            listOf(v("$STATE.objects[0].objectId")),
            Near.obj(0, "typeId", "objectId") + Near.obj(1, "typeId", "objectId") +
            inState("objects", 3)) { c ->
            val first = obj(type(c), DOCUMENT) + if (c.free) mapOf("objectId" to "x") else emptyMap()
            val second = obj("document", if (c.cause || c.reads) DOCUMENT else PARENT)
            state(objects = listOf(first, second, obj("org_unit", UNIT)))
        },
        withState("Doppel von Beziehungen liest die Enden",
            listOf(v("$STATE.relations[0].sourceId"), v("$STATE.relations[1].sourceId")),
            listOf(v("$STATE.relations[1]")), listOf(v("$STATE.relations[1].dormant")),
            Near.relation(0, "relationTypeId", "sourceId", "targetId") +
            Near.relation(1, "relationTypeId", "sourceId", "targetId") +
            inState("relations", 2)) { c ->
            val source = if (c.cause) PARENT else DOCUMENT
            val second = if (c.cause || c.reads) edge("document_unit", source, UNIT)
                else edge("org_unit_parent", UNIT, UNIT)
            state(relations = listOf(
                edge("document_unit", source, UNIT), second + if (c.free) mapOf("dormant" to "x") else emptyMap(),
            ))
        },
        withState("Ende einer Beziehung auf eine Identitaet liest identities",
            listOf(v("$STATE.identities[0].identityId")), listOf(v("$STATE.relations[0].targetId")),
            listOf(v("$STATE.relations[0].dormant")),
            Near.relation(0, "relationTypeId", "targetId") + refs +
            inState("relations", 1)) { c ->
            state(
                identities = listOf(identity() + if (c.cause) mapOf("identityId" to "x") else emptyMap()),
                relations = listOf(
                    edge("document_owner", DOCUMENT, if (c.reads) OTHER_IDENTITY else IDENTITY) +
                        if (c.free) mapOf("dormant" to "x") else emptyMap(),
                ),
            )
        },
        withState("Ende einer Beziehung liest relationTypeId", listOf(v("$STATE.relations[0].relationTypeId")),
            listOf(v("$STATE.relations[0].sourceId")), listOf(v("$STATE.relations[0].dormant")),
            Near.relation(0, "relationTypeId", "sourceId") + refs +
            inState("relations", 1)) { c ->
            state(relations = listOf(
                edge(if (c.cause) "nope" else "document_unit", if (c.reads) PARENT else DOCUMENT, UNIT) +
                    if (c.free) mapOf("dormant" to "x") else emptyMap(),
            ))
        },
    ))

    /** Ein Ende einer Beziehung liest das andere nicht: Hat eines keinen Wert, wird das andere weiter geprüft. */
    @Test
    fun `die Enden einer Beziehung lesen einander nicht`() {
        val ends = listOf(v("$STATE.relations[0].sourceId"), v("$STATE.relations[0].targetId"))
        for (broken in listOf("sourceId", "targetId")) {
            val relation = edge("document_unit", other, other) + (broken to "x")
            val report = check(model(
                rules = listOf(readRule(), rule("create", "object.create")),
                cases = listOf(case(state = state(
                    objects = listOf(obj("document", DOCUMENT)), relations = listOf(relation),
                ))),
            ))
            org.junit.jupiter.api.Assertions.assertEquals(ends, report.contentErrors, broken)
        }
    }

    /** `attributes` und `undetermined` eines Objekts lesen `typeId`, `undetermined` auch `attributes`. */
    @Test
    fun `Werte eines Objekts lesen typeId und attributes`() = assertReadings(listOf(
        withState("attributes liest typeId", listOf(v("$STATE.objects[0].typeId")),
            listOf(v("$STATE.objects[0].attributes.rank")), listOf(v("$STATE.objects[0].objectId")),
            Near.obj(0, "typeId", "attributes") +
            inState("objects", 1)) { c ->
            state(objects = listOf(
                obj(type(c), DOCUMENT, mapOf("rank" to if (c.reads) "x" else "1")) +
                    if (c.free) mapOf("objectId" to "x") else emptyMap(),
            ))
        },
        withState("undetermined liest typeId", listOf(v("$STATE.objects[0].typeId")),
            listOf(v("$STATE.objects[0].undetermined[0]")), listOf(v("$STATE.objects[0].objectId")),
            Near.obj(0, "typeId", "undetermined", "attributes") +
            inState("objects", 1) + undetermined) { c ->
            state(objects = listOf(
                obj(type(c), DOCUMENT, emptyMap(), listOf(if (c.reads) "nope" else "rank")) +
                    if (c.free) mapOf("objectId" to "x") else emptyMap(),
            ))
        },
        withState("undetermined liest attributes", listOf(v("$STATE.objects[0].attributes.rank")),
            listOf(v("$STATE.objects[0].undetermined[0]")), listOf(v("$STATE.objects[0].undetermined[1]")),
            Near.obj(0, "typeId", "undetermined", "attributes") +
            inState("objects", 1) + undetermined) { c ->
            val values = if (c.cause) mapOf("rank" to "x") else if (c.reads) mapOf("rank" to "1") else emptyMap()
            val names = listOf<Any>("rank") + if (c.free) listOf(emptyMap<String, Any>()) else emptyList<Any>()
            state(objects = listOf(obj("document", DOCUMENT, values) + ("undetermined" to names)))
        },
    ))

    /** `typeId`, `objectId`, `proposed` und `proposedRelations` der Ressource und `action` lesen `kind`. */
    @Test
    fun `Felder der Ressource und Aktion lesen kind`() = assertReadings(listOf(
        asking("typeId der Ressource liest kind", listOf(v("$resource.kind")), listOf(v("$resource.typeId")),
            listOf(v("$resource.x")),
            Near.resource("typeId", "kind")) { c ->
            val tenant = c.reads && !c.cause
            val kind = if (c.cause) "THING" else if (tenant) "TENANT" else "OBJECT"
            val typeId = if (c.cause) emptyMap() else mapOf("typeId" to "document")
            request(if (tenant) "schema.read" else "object.read", mapOf("kind" to kind) + typeId +
                (if (kind == "OBJECT") mapOf("objectId" to DOCUMENT.toString()) else emptyMap()) + extra(c))
        },
        asking("objectId der Ressource liest kind", listOf(v("$resource.kind")), listOf(v("$resource.objectId")),
            listOf(v("$resource.x")),
            Near.resource("objectId", "kind")) { c ->
            val kind = if (c.cause) "THING" else if (c.reads) "NEW" else "OBJECT"
            request(resource = mapOf("kind" to kind, "typeId" to "document", "objectId" to DOCUMENT.toString()) +
                extra(c))
        },
    ))

    /** `proposed`, `proposedRelations` und `action` lesen `kind`. */
    @Test
    fun `proposed und action lesen kind`() = assertReadings(listOf(
        asking("proposed der Ressource liest kind", listOf(v("$resource.kind")), listOf(v("$resource.proposed")),
            listOf(v("$resource.x")),
            Near.resource("proposed", "kind")) { c ->
            val kind = if (c.cause) "THING" else if (c.reads) "OBJECT" else "NEW"
            request(resource = mapOf("kind" to kind, "typeId" to "document", "proposed" to mapOf("rank" to "1")) +
                (if (kind == "OBJECT") mapOf("objectId" to DOCUMENT.toString()) else emptyMap()) + extra(c))
        },
        asking("proposedRelations der Ressource liest kind", listOf(v("$resource.kind")),
            listOf(v("$resource.proposedRelations")), listOf(v("$resource.x")),
            Near.resource("proposedRelations", "kind")) { c ->
            val kind = if (c.cause) "THING" else if (c.reads) "OBJECT" else "NEW"
            request(resource = mapOf("kind" to kind, "typeId" to "document", "proposedRelations" to emptyList<Any>()) +
                (if (kind == "OBJECT") mapOf("objectId" to DOCUMENT.toString()) else emptyMap()) + extra(c))
        },
        asking("action liest kind", listOf(v("$resource.kind")), listOf(v("$REQUEST.action")),
            listOf(v("$REQUEST.x")),
            Near.request("action", "resource", "attributeId", "relationTypeId") + Near.resource("kind")) { c ->
            request(if (c.reads) "schema.read" else "object.read",
                objectResource() + ("kind" to if (c.cause) "THING" else "OBJECT")) + extra(c)
        },
    ))

    /** `proposed`, `attributeId`, `relationTypeId` und `action` lesen den Typ der Ressource und die Fragen. */
    @Test
    fun `Felder der Anfrage lesen den Typ der Ressource`() = assertReadings(listOf(
        asking("proposed liest typeId der Ressource", listOf(v("$resource.typeId")),
            listOf(v("$resource.proposed.rank")), listOf(v("$resource.x")),
            Near.resource("proposed", "typeId", "kind")) { c ->
            request("object.create", mapOf(
                "kind" to "NEW", "typeId" to type(c), "proposed" to mapOf("rank" to if (c.reads) "x" else "1"),
            ) + extra(c))
        },
        asking("attributeId liest typeId der Ressource", listOf(v("$resource.typeId")),
            listOf(v("$REQUEST.attributeId")), listOf(v("$REQUEST.x")),
            Near.request("attributeId", "resource") + Near.resource("typeId")) { c ->
            request("attribute.read", objectResource(type(c))) +
                ("attributeId" to if (c.reads) "nope" else "rank") + extra(c)
        },
    ))

    /** `relationTypeId` der Anfrage und einer vorgeschlagenen Beziehung lesen den Typ der Ressource. */
    @Test
    fun `relationTypeId liest typeId der Ressource`() = assertReadings(listOf(
        asking("relationTypeId der Anfrage liest typeId der Ressource", listOf(v("$resource.typeId")),
            listOf(v("$REQUEST.relationTypeId")), listOf(v("$REQUEST.x")),
            Near.request("relationTypeId", "resource") + Near.resource("typeId")) { c ->
            request("relation.create", objectResource(type(c))) + mapOf(
                "relationTypeId" to if (c.reads) "nope" else "document_unit", "targetRef" to UNIT.toString(),
            ) + extra(c)
        },
        asking("relationTypeId einer vorgeschlagenen Beziehung liest typeId der Ressource",
            listOf(v("$resource.typeId")), listOf(v("$resource.proposedRelations[0].relationTypeId")),
            listOf(v("$resource.x")),
            Near.proposed(0, "relationTypeId") + Near.resource("typeId", "proposedRelations", "kind") +
            inProposed()) { c ->
            request("object.create", mapOf(
                "kind" to "NEW", "typeId" to type(c), "proposedRelations" to listOf(mapOf(
                    "relationTypeId" to if (c.reads) "nope" else "document_unit", "targetId" to UNIT.toString(),
                )),
            ) + extra(c))
        },
        asking("targetRef liest relationTypeId", listOf(v("$REQUEST.relationTypeId")),
            listOf(v("$REQUEST.targetRef")), listOf(v("$REQUEST.targetRef")),
            Near.request("targetRef", "relationTypeId", "resource") + refs) { c ->
            request("relation.create") + mapOf(
                "relationTypeId" to if (c.cause) "nope" else "document_unit",
                "targetRef" to if (c.free) "x" else (if (c.reads) PARENT else UNIT).toString(),
            )
        },
        asking("Ziel einer vorgeschlagenen Beziehung liest relationTypeId",
            listOf(v("$resource.proposedRelations[0].relationTypeId")),
            listOf(v("$resource.proposedRelations[0].targetId")),
            listOf(v("$resource.proposedRelations[0].x")),
            Near.proposed(0, "targetId", "relationTypeId") + refs +
            inProposed()) { c ->
            request("object.create", mapOf(
                "kind" to "NEW", "typeId" to "document", "proposedRelations" to listOf(mapOf(
                    "relationTypeId" to if (c.cause) "nope" else "document_unit",
                    "targetId" to (if (c.reads) PARENT else UNIT).toString(),
                ) + extra(c)),
            ))
        },
    ))

    /** `objectId` und `action` lesen den Typ der Ressource und die Fragen der Anfrage. */
    @Test
    fun `objectId und action lesen Typ und Fragen`() = assertReadings(listOf(
        asking("objectId der Ressource liest typeId", listOf(v("$resource.typeId")), listOf(v("$resource.objectId")),
            listOf(v("$resource.x")),
            Near.resource("objectId", "typeId", "kind") + refs) { c ->
            request(resource = objectResource(type(c), if (c.reads) other else DOCUMENT) + extra(c))
        },
        asking("action liest attributeId", listOf(v("$REQUEST.attributeId")), listOf(v("$REQUEST.action")),
            listOf(v("$REQUEST.x")),
            Near.request("action", "attributeId", "relationTypeId", "resource") +
            Near.resource("kind", "typeId")) { c ->
            request(if (c.reads) "object.read" else "attribute.read") +
                ("attributeId" to if (c.cause) "nope" else "rank") + extra(c)
        },
        asking("action liest relationTypeId", listOf(v("$REQUEST.relationTypeId")), listOf(v("$REQUEST.action")),
            listOf(v("$REQUEST.x")),
            Near.request("action", "attributeId", "relationTypeId", "resource") +
            Near.resource("kind", "typeId")) { c ->
            request(if (c.reads) "object.read" else "relation.create") + mapOf(
                "relationTypeId" to if (c.cause) "nope" else "document_unit", "targetRef" to UNIT.toString(),
            ) + extra(c)
        },
    ))

    /**
     * `time` und `permissions` von `call` lesen allein ihr Feld: Neben einem Verstoß an `caseId`, `state`, `request`,
     * `expected`, dem anderen Feld von `call` oder einem unbekannten Feld nennt der Bericht beide;
     * ohne Nachbar steht der Verstoß von `call` für sich allein im Bericht.
     */
    @Test
    fun `call liest kein anderes Feld des Pruefalls`() {
        val call = mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to emptyList<Any>())
        val failed = mutableListOf<String>()
        for ((field, bad) in listOf("time" to "gestern", "permissions" to "x")) {
            val own = v("$CASE.call.$field")
            val broken = case() + ("call" to (call + (field to bad)))
            fun report(case: Map<String, Any>) = check(
                model(rules = listOf(readRule(), rule("create", "object.create")), cases = listOf(case)),
            ).contentErrors
            if (report(broken) != listOf(own)) failed += "$field allein: ${report(broken)}"
            for (neighbor in Near.case("call") + Near.call(field)) {
                val expected = (listOf(own) + neighbor.errors).sortedBy { it.fieldPath }
                if (report(broken.with(neighbor)) != expected) {
                    failed += "$field neben ${neighbor.label}: erwartet $expected, war ${report(broken.with(neighbor))}"
                }
            }
        }
        org.junit.jupiter.api.Assertions.assertTrue(failed.isEmpty(), failed.joinToString("\n"))
    }
}
