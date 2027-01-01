package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.document
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.OWN
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Ein `TransactionFailed` an jeder Lesestelle des Wächters: Sperre der Zuweisungen, Bilden der Sicht, Rollen, Objekt,
 * Zahl und Seite der Beziehungen und Vorschau. Die Regel liest den berechneten `score` eines Dokuments, das die
 * Identität des Handelnden über `document_owner` hält; geändert wird sein Name.
 */
class GuardReadFailureTest {
    private val scored = rule("allow_score", "object.read") + mapOf(
        "permission" to PERMISSION, "path" to listOf(step("document_owner")),
        "condition" to op("gt", attr("resource", "score"), integer("3")),
    )
    private val renaming = change(
        listOf(updated(document("name" to TypedValue.Text("offen")), document("name" to TypedValue.Text("zu")))),
    )

    private val places = mapOf<String, (GuardWorld, TransactionFailed) -> Unit>(
        "Sperre der Zuweisungen" to { world, failure -> world.lockFailure = { failure } },
        "Bilden der Sicht" to { world, failure -> world.viewFailure = { failure } },
        "Rollen" to { world, failure -> world.roleFailure = { failure } },
        "Objekt" to { world, failure -> world.mixed = { view ->
            object : PolicyReadView by view {
                override fun find(typeId: String, objectId: UUID): ObjectInstance? = throw failure
            }
        } },
        "Zahl der Beziehungen" to { world, failure -> world.mixed = { view ->
            object : PolicyReadView by view {
                override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long = throw failure
            }
        } },
        "Seite der Beziehungen" to { world, failure -> world.mixed = { view ->
            object : PolicyReadView by view {
                override fun relations(
                    relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
                ): List<ViewRelation> = throw failure
            }
        } },
        "Vorschau" to { world, failure -> world.preview = { throw failure } },
    )

    /**
     * Der Fehler verlässt `open` und `check` unverändert, ohne `Reject`, für Konflikt und Verbindungsverlust.
     *
     * @spec SPEC-388 Nr. 1 a) TransactionFailed der Sicht und der übrigen Verträge
     */
    @Test
    fun `TransactionFailed jeder Lesestelle erreicht den Aufrufer`() {
        for ((place, fail) in places) {
            for (kind in listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.UNAVAILABLE)) {
                val failure = TransactionFailed(kind)
                val world = GuardWorld(
                    listOf(scored), DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY),
                )
                world.check(renaming, OWN)
                assertTrue(world.selections.isNotEmpty())
                fail(world, failure)
                assertSame(failure, assertThrows<Exception>("$place $kind") { world.check(renaming, OWN) }, place)
            }
        }
    }
}
