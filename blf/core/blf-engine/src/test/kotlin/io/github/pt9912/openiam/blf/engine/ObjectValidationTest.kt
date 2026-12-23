package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.UUID

/** Auswertung, Reihenfolge, Befunde und Audit der Validierungen am Objektport. */
internal class ObjectValidationTest : ObjectValidationFixture() {
    private fun update(id: String, target: UUID, vararg values: Pair<String, TypedValue?>) =
        ObjectUpdate(id, "article", target, 1, mapOf(*values))

    /**
     * Zwei Pakete weisen ab, ein drittes trifft nicht zu; geordnet nach Paket und Regel.
     *
     * @spec SPEC-461 Nr. 3 a) und b)
     * @spec SPEC-123 Ausgewertete Regeln a) bis c)
     * @spec SPEC-442 Nr. 1 b) und c)
     */
    @Test
    fun `Anlegen und Aendern nennen alle abweisenden Regeln und hinterlassen allein ihr Audit`() {
        val stored = seed("article", 1, "blank" to no())
        activate("z", "1", attr("blank"))
        activate("a", "2", attr("blank"), call("isNull", attr("blank")), attr("blank"))
        activate("m", "1", call("isNull", attr("blank")))
        val expected = listOf(denied("a", "r0", "2"), denied("a", "r2", "2"), denied("z", "r0"))
        val evaluated = listOf(
            entry("a", "r0", version = "2"), entry("a", version = "2"), entry("a", "r2", version = "2"),
            entry("m"), entry("z", "r0"),
        )
        assertEquals(expected, rejected("OBJECT_CREATE", evaluated) {
            port.create(context, ObjectCreation("create", "article", mapOf("blank" to yes())))
        })
        assertEquals(expected, rejected("OBJECT_UPDATE", evaluated) {
            port.update(context, update("update", stored.id, "blank" to yes()))
        })
    }

    /**
     * @spec SPEC-461 Nr. 3 a)
     * @spec SPEC-440 Nr. 2 h) jedes Ereignis der Änderung führt die ausgewerteten Stände
     */
    @Test
    fun `eine zugelassene Aenderung fuehrt die Staende an Objekt- und Beziehungsereignis`() {
        val unit = seed("unit", 2)
        activate("check", "1", attr("blank"))
        val created = port.create(context, ObjectCreation("create", "article", mapOf("blank" to no()),
            relations = listOf(RelationAddition("department", unit.id))))
        port.update(context, update("update", created.objectId, "score" to TypedValue.Integer(1)))
        assertEquals(
            listOf("OBJECT_CREATE", "RELATION_CREATE", "OBJECT_UPDATE").map { it to listOf(entry("check")) },
            state.audit.map { it.action to it.evaluations },
        )
    }

    /** @spec SPEC-440 Nr. 2 d) und e) ohne Wirkung entsteht nichts, auch keine Auswertung */
    @Test
    fun `eine Aenderung ohne Wirkung wertet am verletzten Objekt nichts aus`() {
        val stored = seed("article", 1, "blank" to yes())
        val unit = seed("unit", 2)
        val edge = link("department", stored, unit, 1)
        activate("check", "1", attr("blank"))
        assertEquals(1L, port.update(context, update("same", stored.id, "blank" to yes())).version)
        val again = RelationCreation("again", "department", stored.id, unit.id)
        assertEquals(edge.relationId, port.createRelation(context, again).relationId)
        assertEquals(emptyList<Any>(), state.audit)
        assertEquals(listOf(denied("check", "r0")), rejected("OBJECT_UPDATE", listOf(entry("check", "r0"))) {
            port.update(context, update("score", stored.id, "score" to TypedValue.Integer(2)))
        })
    }

    /**
     * Die Regel verlangt eine Abteilung und ist nach dem Löschen des Ziels am Artikel verletzt.
     *
     * @spec SPEC-461 Nr. 3 a) und c) Löschen und weiter entfernte Objekte
     */
    @Test
    fun `Loeschen und die Aenderung eines Pfadziels werten keine Validierung aus`() {
        val stored = seed("article", 1, "blank" to yes())
        val unit = seed("unit", 2)
        link("department", stored, unit, 1)
        activate("check", "1", call("not", call("exists", attr("blank", "department"))), attr("blank"))
        port.update(context, ObjectUpdate("unit", "unit", unit.id, 1, mapOf("blank" to yes())))
        port.delete(context, ObjectDeletion("target", "unit", unit.id, 2))
        port.delete(context, ObjectDeletion("source", "article", stored.id, 1))
        assertEquals(listOf("OBJECT_UPDATE", "RELATION_DELETE", "OBJECT_DELETE", "OBJECT_DELETE"),
            state.audit.map { it.action })
        assertEquals(emptyList<AuditEvaluation>(), state.audit.mapNotNull { it.evaluations }.flatten())
    }

    /** @spec SPEC-461 Nr. 3 b) Validierungen folgen auf die Eindeutigkeit */
    @Test
    fun `eine verletzte Eindeutigkeit endet vor der Validierung`() {
        seed("article", 1, "code" to TypedValue.Text("A"))
        activate("check", "1", call("exists", attr("code")))
        failed(ErrorCode.UNIQUENESS_VIOLATED) {
            port.create(context, ObjectCreation("create", "article", mapOf("code" to TypedValue.Text("A"))))
        }
    }

    /**
     * @spec SPEC-461 Nr. 3 b) und Nr. 6 ein Auswertungsfehler speichert nichts
     * @spec SPEC-123 c) kein Ereignis der Abweisung bei einem Auswertungsfehler
     */
    @Test
    fun `ein Auswertungsfehler nach einer Abweisung behaelt seinen Code`() {
        activate("check", "1", attr("blank"), call("eq", call("div", integer(1), attr("score")), integer(1)))
        failed(ErrorCode.EVALUATION_ERROR) {
            port.create(context, ObjectCreation("create", "article",
                mapOf("blank" to yes(), "score" to TypedValue.Integer(0))))
        }
    }

    /** @spec SPEC-041 i) Ladeereignis des Stands am Schreibpfad */
    @Test
    fun `ein Stand mit falschem Digest weist mit seinem Ladeereignis ab`() {
        val stand = activate("check", "1", call("isNull", attr("blank")))
        val active = stub.active.getValue(tenant)
        active[0] = active[0].copy(canonical = active[0].canonical.replace("Denied", "Passed"))
        failed(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, events = 1) {
            port.create(context, ObjectCreation("create", "article", mapOf("blank" to yes())))
        }
        val event = state.audit.single()
        assertEquals(RuleApprovalTransition.LOADED, event.ruleApproval?.transition)
        assertEquals(ObjectRef("RULE_PACKAGE", null, stand.packageId, null), event.objectRef)
        assertEquals(stand.version, event.ruleApproval?.version)
        assertEquals(context.correlationId, event.correlationId)
    }

    /**
     * Ohne aktiven Stand schreibt der Port auch ohne Bindung; mit einem weist jede wirksame Änderung ab.
     *
     * @spec SPEC-461 Nr. 3 a) kein Schreiben an einer aktiven Validierung vorbei
     */
    @Test
    fun `aktive Staende ohne gebundene Validierung weisen Schreiben ab`() {
        val unbound = component(validations = null)
        val created = unbound.create(context, ObjectCreation("create", "article", emptyMap()))
        val unit = seed("unit", 2)
        val stored = state.objects.getValue(Triple(tenant, "article", created.objectId))
        activate("check", "1", attr("blank"))
        failed(ErrorCode.PORT_NOT_CONFIGURED) {
            unbound.update(context, update("update", created.objectId, "blank" to no()))
        }
        failed(ErrorCode.PORT_NOT_CONFIGURED) {
            unbound.createRelation(context, RelationCreation("link", "department", created.objectId, unit.id))
        }
        val edge = link("department", stored, unit, 1)
        failed(ErrorCode.PORT_NOT_CONFIGURED) {
            unbound.deleteRelation(context, RelationDeletion("unlink", "department", edge.relationId, 1))
        }
    }

    /**
     * Mehrere Fragen nach demselben Modell ergeben einen Eintrag ohne Regeln.
     *
     * @spec SPEC-123 Ausgewertete Regeln a) und b) Berechtigungsmodell
     */
    @Test
    fun `jede Operation nennt das Modell ihrer Entscheidungen einmal`() {
        decision = PolicyDecision(PolicyDecision.Outcome.ALLOW, model = ModelStand("policy", "3", 7))
        val unit = seed("unit", 2)
        activate("check", "1", attr("blank"))
        val policy = entry("policy", version = "3")
        val created = port.create(context, ObjectCreation("create", "article", mapOf("blank" to no()),
            relations = listOf(RelationAddition("reviewers", unit.id))))
        val edge = port.createRelation(context, RelationCreation("link", "department", created.objectId, unit.id))
        port.deleteRelation(context, RelationDeletion("unlink", "department", edge.relationId, 1))
        assertEquals(listOf(entry("check"), policy), state.audit.map { it.evaluations }.distinct().single())
        rejected("OBJECT_UPDATE", listOf(entry("check", "r0"), policy)) {
            port.update(context, update("update", created.objectId, "blank" to yes()))
        }
        val audited = state.audit.size
        port.delete(context, ObjectDeletion("delete", "article", created.objectId, 1))
        assertEquals(listOf(listOf(policy)), state.audit.drop(audited).map { it.evaluations }.distinct())
    }

    /** @spec SPEC-123 Ausgewertete Regeln ohne Auswertung fehlt das Feld */
    @Test
    fun `ohne Regel und Modell fehlt das Feld`() {
        port.create(context, ObjectCreation("create", "article", emptyMap()))
        assertNull(state.audit.single().evaluations)
    }

    /**
     * Die verneinte Frage eines führenden Moduls ist erfasst und nennt das Modell; der Aufrufer erhält allein den Code.
     *
     * @spec SPEC-123 Ausgewertete Regeln c) Ereignis jeder anderen abgewiesenen Änderung
     */
    @Test
    fun `die erfasste Verneinung nennt das entscheidende Modell`() {
        component(managed = "unit")
        deniedBy = ModelStand("policy", "3", 7)
        val failure = failed(ErrorCode.ACCESS_DENIED, events = 1) { creator.create(context, "create", emptyMap()) }
        assertEquals(listOf(entry("policy", version = "3")), state.audit.single().evaluations)
        assertEquals(BlfException::class, failure::class)
        val plain = failed(ErrorCode.ACCESS_DENIED) {
            port.create(context, ObjectCreation("plain", "article", emptyMap()))
        }
        assertEquals(BlfException::class, plain::class)
    }

    /**
     * Ohne eigene Bindung gelten die Stände der Neuberechnung.
     *
     * @spec SPEC-461 Nr. 3 a) Auswertung auch ohne eigene Bindung
     */
    @Test
    fun `die Vorgabe der Bindung liest die Staende der Neuberechnung`() {
        val scheduled = scheduledComponent(RuleStands(catalog, ProcessDeclarations(emptyList())))
        activate("check", "1", attr("blank"))
        val failure = failed(ErrorCode.VALIDATION_RULE_REJECTED, events = 1) {
            scheduled.create(context, ObjectCreation("create", "article", mapOf("blank" to yes())))
        }
        assertEquals(listOf(denied("check", "r0")), (failure as ValidationRulesRejected).rejections)
    }
}
