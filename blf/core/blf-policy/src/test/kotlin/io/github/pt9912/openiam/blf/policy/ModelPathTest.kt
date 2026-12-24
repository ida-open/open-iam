package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ModelPathTest {
    @Test
    fun `Wiederholung ohne Kante verbindet nur gleichartige Knoten`() {
        val id = UUID(0, 7)
        val graph = ModelPath(EmptyView, true) { error("kein Aufwand ohne Beziehung") }
        val fromDocument = ModelPathStep("document_identity", "document", "identity", PathDirection.FORWARD,
            PathRepeat.ZERO_OR_MORE)
        val fromIdentity = ModelPathStep("identity_manager", "identity", "identity", PathDirection.FORWARD,
            PathRepeat.ZERO_OR_MORE)
        assertFalse(graph.matches(PathNode("document", id), id, listOf(fromDocument)))
        assertTrue(graph.matches(PathNode("identity", id), id, listOf(fromIdentity)))
    }

    private object EmptyView : PolicyReadView {
        override val scope = TransactionScope.Installation
        override val transaction: Transaction get() = error("keine Transaktionsoperation im Graph")
        override fun find(typeId: String, objectId: UUID): ObjectInstance? = null
        override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> = emptyList()
        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = 0L
        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
            emptyList<EqualityForm>()

        override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
            List<EqualityForm>? = null

        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int):
            List<ViewRelation> = emptyList()
    }
}
