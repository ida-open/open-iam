package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationToRemove
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Eine Validierung liest Objekt und Beziehungen, wie sie nach der Änderung stehen. */
internal class ObjectValidationPlannedStateTest : ObjectValidationFixture() {
    private val present = call("exists", attr("blank", "department"))
    private val absent = call("not", present)

    private fun count(value: Int) = call("eq", call("size", attr("blank", "reviewers")), integer(value))

    private fun remove(edge: RelationInstance) = RelationToRemove(edge.relationTypeId, edge.relationId, 1)

    private fun update(
        id: String, target: ObjectInstance, add: List<RelationAddition> = emptyList(),
        remove: List<RelationToRemove> = emptyList(),
    ) = ObjectUpdate(id, "article", target.id, target.version, emptyMap(), addRelations = add, removeRelations = remove)

    /**
     * Verboten ist eine Abteilung; gespeichert ist keine.
     *
     * @spec SPEC-461 Nr. 3 a) Anlegen einer Relation am neuen Stand
     */
    @Test
    fun `eine neue Beziehung ist beim Anlegen, Aendern und als eigener Befehl gelesen`() {
        val stored = seed("article", 1)
        val unit = seed("unit", 2, "blank" to yes())
        val added = RelationAddition("department", unit.id)
        activate("check", "1", present)
        val evaluated = listOf(entry("check", "r0"))
        rejected("OBJECT_CREATE", evaluated) {
            port.create(context, ObjectCreation("create", "article", emptyMap(), relations = listOf(added)))
        }
        rejected("OBJECT_UPDATE", evaluated) { port.update(context, update("update", stored, listOf(added))) }
        rejected("RELATION_CREATE", evaluated) {
            port.createRelation(context, RelationCreation("link", "department", stored.id, unit.id))
        }
    }

    /**
     * Verlangt ist eine Abteilung; gespeichert ist eine.
     *
     * @spec SPEC-461 Nr. 3 a) und d) Entfernen einer Relation bleibt geprüft
     */
    @Test
    fun `eine entfernte Beziehung fehlt beim Aendern und als eigener Befehl`() {
        val stored = seed("article", 1)
        val edge = link("department", stored, seed("unit", 2, "blank" to yes()), 1)
        activate("check", "1", absent)
        val evaluated = listOf(entry("check", "r0"))
        rejected("OBJECT_UPDATE", evaluated) {
            port.update(context, update("update", stored, remove = listOf(remove(edge))))
        }
        rejected("RELATION_DELETE", evaluated) {
            port.deleteRelation(context, RelationDeletion("unlink", "department", edge.relationId, 1))
        }
    }

    /** @spec SPEC-461 Nr. 3 a) zulässige Relationsbefehle samt Audit der ausgewerteten Stände */
    @Test
    fun `zulaessige Beziehungsbefehle schreiben und nennen den Stand ohne Treffer`() {
        val stored = seed("article", 1)
        val unit = seed("unit", 2, "blank" to no())
        activate("check", "1", count(2))
        val edge = port.createRelation(context, RelationCreation("link", "reviewers", stored.id, unit.id))
        assertEquals(unit.id, rows.values.single().targetId)
        port.deleteRelation(context, RelationDeletion("unlink", "reviewers", edge.relationId, 1))
        assertEquals(emptyMap<Any, Any>(), rows)
        assertEquals(listOf("RELATION_CREATE", "RELATION_DELETE").map { it to listOf(entry("check")) },
            state.audit.map { it.action to it.evaluations })
    }

    /**
     * Beim Ersetzen steht genau das neue Ziel am Pfad mit höchstens einem Ziel.
     *
     * @spec SPEC-461 Nr. 3 a)
     */
    @Test
    fun `beim Ersetzen liest der Pfad allein das neue Ziel`() {
        val stored = seed("article", 1)
        val open = seed("unit", 2, "blank" to no())
        val closed = seed("unit", 3, "blank" to yes())
        val edge = link("department", stored, open, 1)
        activate("check", "1", attr("blank", "department"))
        fun replace(id: String, from: RelationInstance, to: ObjectInstance) =
            update(id, stored, listOf(RelationAddition("department", to.id)), listOf(remove(from)))
        rejected("OBJECT_UPDATE", listOf(entry("check", "r0"))) { port.update(context, replace("bad", edge, closed)) }
        val other = seed("unit", 4, "blank" to no())
        port.update(context, replace("good", edge, other))
        assertEquals(other.id, rows.values.single().targetId)
    }

    /**
     * Der Pfad `department.head` führt zum geänderten Artikel zurück.
     *
     * @spec SPEC-461 Nr. 3 a) am neuen Stand, auch über einen Pfad
     */
    @Test
    fun `ein Pfad zurueck zum eigenen Objekt liest dessen neue Werte`() {
        val stored = seed("article", 1, "blank" to no())
        val unit = seed("unit", 2)
        link("department", stored, unit, 1)
        link("head", unit, stored, 2)
        activate("check", "1", attr("blank", "department", "head"))
        rejected("OBJECT_UPDATE", listOf(entry("check", "r0"))) {
            port.update(context, ObjectUpdate("update", "article", stored.id, 1, mapOf("blank" to yes())))
        }
    }

    /**
     * 300 gespeicherte Kanten über mehr als zwei Lesemengen, eine davon entfernt, eine neu; die Regel trifft allein bei
     * genau 300 Treffern zu. Die Kanten der anderen Art und des anderen Artikels zählen nicht.
     *
     * @spec SPEC-461 Nr. 3 a)
     */
    @Test
    fun `jede Kante einer grossen Menge steht genau einmal am Pfad`() {
        val stored = seed("article", 1)
        val other = seed("article", 5000)
        val units = (0L..300L).map { seed("unit", 1000 + it, "blank" to yes()) }
        val edges = units.take(300).mapIndexed { index, unit -> link("reviewers", stored, unit, 10L + index) }
        link("department", stored, units.first(), 1)
        link("reviewers", other, units.first(), 2)
        activate("check", "1", count(300), count(299), count(301))
        rejected("OBJECT_UPDATE", listOf(entry("check", "r0"), entry("check"), entry("check"))) {
            port.update(context, update("swap", stored, listOf(RelationAddition("reviewers", units.last().id)),
                listOf(remove(edges[140]))))
        }
        rejected("RELATION_CREATE", listOf(entry("check"), entry("check"), entry("check", "r2"))) {
            port.createRelation(context, RelationCreation("add", "reviewers", stored.id, units.last().id))
        }
        rejected("RELATION_DELETE", listOf(entry("check"), entry("check", "r1"), entry("check"))) {
            port.deleteRelation(context, RelationDeletion("drop", "reviewers", edges[299].relationId, 1))
        }
    }

    /**
     * Die Änderung betrifft `reviewers` bzw. den Kopf der Abteilung; `department` und die Kanten der Abteilung kommen
     * aus dem Speicher.
     *
     * @spec SPEC-461 Nr. 3 a)
     */
    @Test
    fun `unveraenderte Kanten und Kanten anderer Quellen kommen aus dem Speicher`() {
        val stored = seed("article", 1)
        val head = seed("article", 3, "blank" to yes())
        val unit = seed("unit", 2, "blank" to yes())
        link("department", stored, unit, 1)
        link("head", unit, head, 2)
        activate("check", "1", call("and", present, call("exists", attr("blank", "department", "head"))))
        rejected("RELATION_CREATE", listOf(entry("check", "r0"))) {
            port.createRelation(context, RelationCreation("link", "reviewers", stored.id, unit.id))
        }
    }

    /** @spec SPEC-461 Nr. 3 a) je Relationsart allein ihre neuen Kanten */
    @Test
    fun `neue Kanten zweier Relationsarten stehen je an ihrem Pfad`() {
        val first = seed("unit", 2, "blank" to yes())
        val second = seed("unit", 3, "blank" to yes())
        activate("check", "1", count(1), count(2))
        rejected("OBJECT_CREATE", listOf(entry("check", "r0"), entry("check"))) {
            port.create(context, ObjectCreation("create", "article", emptyMap(), relations = listOf(
                RelationAddition("department", first.id), RelationAddition("reviewers", second.id),
            )))
        }
    }

    /**
     * Die Abteilung ruht; ohne sie ist die verlangte Abteilung nicht belegt.
     *
     * @spec SPEC-340 Nr. 3 d) (2)
     */
    @Test
    fun `eine ruhende Beziehung am gebundenen Ruhestand weist aus der zweiten Sicht ab`() {
        val stored = seed("article", 1, "blank" to no())
        val unit = seed("unit", 2, "blank" to yes())
        link("department", stored, unit, 1)
        activate("check", "1", absent)
        val change = ObjectUpdate("update", "article", stored.id, 1, mapOf("blank" to yes()))
        dormant += RelationRef("department", stored.id, unit.id)
        rejected("OBJECT_UPDATE", listOf(entry("check"), entry("check", "r0"))) { port.update(context, change) }
        dormant.clear()
        assertEquals(2L, port.update(context, change).version)
    }
}
