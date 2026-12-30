package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.model.Expr
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

/**
 * Ein ohne Vorherbild geplantes Objekt bleibt als `i` geprüft, auch wenn es als `x` nicht zählt, und ein in der
 * Änderung gelöschtes Objekt zählt nicht als `x` (SPEC-386 Nr. 4 e)).
 *
 * @spec SPEC-386 Nr. 4 e) Vergleich mit neuem i oder entferntem x
 */
class MutationModelComparisonTest {
    private val tenant = TenantId("a")
    private val id = UUID(0, 9)
    private val identity = ObjectInstance(tenant, id, "identity", "", 1, mapOf("level" to UndeterminedValue))
    private val raised = identity.copy(properties = mapOf("level" to TypedValue.Text("hoch")))
    private val rule = ModelRule(
        null, setOf("object.read"), null, false,
        Expr.Call("eq", listOf(Expr.Attr("subject.level"), Expr.Literal(AttributeType.TEXT, TypedValue.Text("hoch")))),
        null, emptyList(), null, null, null,
    )

    private fun compare(before: ObjectInstance?, stored: ObjectInstance?, after: ObjectInstance) {
        val change = PlannedChange(listOf(PlannedObjectChange(before, after, emptyMap())), emptyList())
        MutationModelComparison(change, View(stored), View(after), PreviewResult.Values(emptyList(), 0, emptyList()),
            MutationEffort(1000)).check(id, true, true, listOf(rule), emptyList())
    }

    /** Rot, wenn die Subjektregel für eine bleibend zugeordnete, ohne Vorherbild geplante Identität entfällt. */
    @Test
    fun `angelegte Identität des Handelnden bleibt als i geprüft`() {
        val failure = assertThrows<BlfException> { compare(null, null, raised) }
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, failure.code)
        assertThrows<BlfException> { compare(identity, identity, raised) }
        assertDoesNotThrow { compare(raised, raised, raised) }
    }

    private val document = ObjectInstance(tenant, UUID(0, 21), "doc", "", 1, mapOf("secret" to TypedValue.Text("ja")))

    /**
     * Verbot gegen den Handelnden am Objekt über eine Bedingung auf `resource.*`, ohne Weg. Die Bedingung bleibt nach
     * dem Löschen bestimmt (`exists`). Eine Bedingung, die dort unbestimmt wird, zählt als Verbot
     * (`MutationCondition.certain`) und unterscheidet die beiden Lesarten nicht.
     */
    private val prohibition = ModelRule(
        "doc", setOf("object.read"), null, true, Expr.Call("exists", listOf(Expr.Attr("resource.secret"))),
        null, emptyList(), null, null, null,
    )

    /** Verbot gegen den Handelnden mit dem Objekt als Ziel, über eine Bedingung auf `target.*`, ohne Weg. */
    private val targetProhibition = ModelRule(
        "other", setOf("relation.create"), null, true, null, null, emptyList(), null,
        ModelTarget("doc", emptyList(), Expr.Call("exists", listOf(Expr.Attr("target.secret")))), null,
    )

    private fun compareDocument(after: ObjectInstance?, rule: ModelRule = prohibition) {
        val change = PlannedChange(listOf(PlannedObjectChange(document, after, emptyMap())), emptyList())
        MutationModelComparison(change, Objects(document), Objects(after),
            PreviewResult.Values(emptyList(), 0, emptyList()), MutationEffort(1000))
            .check(id, true, true, listOf(rule), emptyList())
    }

    /**
     * Das Verbot trifft vorher sicher am Objekt zu. Gelöscht zählt das Objekt nicht als `x`; geändert verliert es das
     * Verbot und weist ab. Rot, wenn gelöschte Objekte als `x` zählen.
     */
    @Test
    fun `gelöschtes Objekt mit Verbot gegen den Handelnden zählt nicht als x`() {
        assertDoesNotThrow { compareDocument(null) }
        val lifted = document.copy(version = 2, properties = emptyMap())
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, assertThrows<BlfException> { compareDocument(lifted) }.code)
    }

    /**
     * Dasselbe für das Objekt als Ziel einer Regel: Gelöscht zählt es nicht, geändert weist der Wegfall des Verbots ab.
     * Rot, wenn die Ziel-Prüfung gelöschte Objekte vergleicht.
     */
    @Test
    fun `gelöschtes Objekt zählt auch als Ziel nicht als x`() {
        assertDoesNotThrow { compareDocument(null, targetProhibition) }
        val lifted = document.copy(version = 2, properties = emptyMap())
        val failure = assertThrows<BlfException> { compareDocument(lifted, targetProhibition) }
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, failure.code)
    }

    private class Objects(private val stored: ObjectInstance?) : PolicyReadView {
        override val scope = TransactionScope.Tenant(TenantId("a"))
        override val transaction: Transaction get() = error("keine Transaktionsoperation")
        override fun find(typeId: String, objectId: UUID): ObjectInstance? =
            stored?.takeIf { it.typeId == typeId && it.id == objectId }
        override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> = emptyList()
        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = 0L
        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
            emptyList<EqualityForm>()

        override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
            List<EqualityForm>? = find(typeId, objectId)?.let { emptyList() }
        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int):
            List<ViewRelation> = emptyList()
    }

    private class View(private val identity: ObjectInstance?) : PolicyReadView {
        override val scope = TransactionScope.Tenant(TenantId("a"))
        override val transaction: Transaction get() = error("keine Transaktionsoperation")
        override fun find(typeId: String, objectId: UUID): ObjectInstance? = identity?.takeIf { it.id == objectId }
        override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> = emptyList()
        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = 0L
        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
            emptyList<EqualityForm>()

        override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
            List<EqualityForm>? = find(typeId, objectId)?.let { emptyList() }
        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int):
            List<ViewRelation> = emptyList()
    }
}
