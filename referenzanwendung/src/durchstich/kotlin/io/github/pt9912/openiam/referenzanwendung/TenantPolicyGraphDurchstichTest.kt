package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT_ID
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT_LINK
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.PARENT
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.PERMISSION
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** Lesender PostgreSQL-Teilbeleg zu POL-E2E-001, -004, -006 und -011. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantPolicyGraphDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("tenant_policy_graph", TenantPolicyGraphFixture.schema(), work)
    }

    @Test
    fun `signiertes Modell wertet Rolle und beide Richtungen des gespeicherten Graphen aus`() {
        val app = prepare("graph")
        assertEquals(Outcome.DENY, app.decide().outcome)
        app.install()
        assertEquals(Outcome.ALLOW, app.decide().outcome)
        val target = Resource(ResourceKind.OBJECT, DOCUMENT, DOCUMENT_ID, relationTypeId = DOCUMENT_LINK, targetId = PARENT)
        assertEquals(Outcome.ALLOW, app.decide("relation.create", target).outcome)
        app.setPermissions(emptyList())
        assertEquals(Outcome.DENY, app.decide().outcome)
        app.setPermissions(listOf(PERMISSION))
        assertEquals(Outcome.ALLOW, app.decide().outcome)
        app.removeAssignment()
        assertEquals(Outcome.DENY, app.decide().outcome)
    }

    @Test
    fun `ruhende oder fremde Kante ersetzt keinen wirksamen Weg`() {
        val app = active("own")
        val foreign = active("foreign")
        app.markDormant()
        assertEquals(Outcome.DENY, app.decide().outcome)
        app.clearDormant()
        assertEquals(Outcome.ALLOW, app.decide().outcome)
        app.breakPath()
        assertEquals(Outcome.DENY, app.decide().outcome)
        assertEquals(Outcome.ALLOW, foreign.decide().outcome)
    }

    @Test
    fun `ein Fremdcommit nach Modelllesung wird erst in der nächsten Entscheidung sichtbar`() {
        val app = active("snapshot")
        var committed = false
        val result = app.decide { view ->
            object : PolicyReadView by view {
                override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long {
                    if (!committed) {
                        app.breakPath()
                        committed = true
                    }
                    return view.count(relationTypeId, nodeId, end)
                }
            }
        }
        assertTrue(committed)
        assertEquals(Outcome.ALLOW, result.outcome)
        assertNotNull(result.model)
        assertEquals(Outcome.DENY, app.decide().outcome)
    }

    @Test
    fun `nicht lesbare Relation liefert einen Fehler statt fachlicher Abwesenheit`() {
        val app = active("unreadable")
        assertEquals(Outcome.ALLOW, app.decide().outcome)
        app.withUnreadablePath {
            val result = runCatching { app.decide() }
            if (result.isSuccess) {
                assertEquals(Outcome.FAILED, result.getOrThrow().outcome)
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, result.getOrThrow().code)
            } else assertTrue(result.exceptionOrNull() is TransactionFailed)
        }
        assertEquals(Outcome.ALLOW, app.decide().outcome)
    }

    private fun active(name: String) = prepare(name).also { it.install() }

    private fun prepare(name: String) = TenantPolicyGraphFixture(url, TenantId(name)).also { it.prepare() }
}
