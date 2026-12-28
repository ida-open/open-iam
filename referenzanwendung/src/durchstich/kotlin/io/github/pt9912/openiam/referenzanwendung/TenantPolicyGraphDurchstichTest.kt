package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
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
import java.util.concurrent.TimeUnit
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Rollen, Beziehungswege und Lesestand der ausgelieferten Policy in PostgreSQL. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantPolicyGraphDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("tenant_policy_graph", TenantPolicyGraphFixture.schema(), work)
    }

    /**
     * @spec SPEC-384 Nr. 2 a) Wirkung der Rollenberechtigung beim Objektlesen
     * @spec SPEC-384 Nr. 2 f) gleiches Ziel und gleicher Pfad mit passendem und abweichendem Namen
     */
    @Test
    fun `signiertes Modell wertet Rolle und beide Richtungen des gespeicherten Graphen aus`() {
        val app = prepare("graph")
        assertEquals(Outcome.DENY, app.decide().outcome)
        app.install()
        assertEquals(Outcome.ALLOW, app.decide().outcome)
        val target = Resource(ResourceKind.OBJECT, DOCUMENT, DOCUMENT_ID, relationTypeId = DOCUMENT_LINK, targetId = PARENT)
        assertEquals(Outcome.ALLOW, app.decide("relation.create", target).outcome)
        app.renameTarget("anders")
        assertEquals(Outcome.DENY, app.decide("relation.create", target).outcome)
        app.renameTarget("oben")
        assertEquals(Outcome.ALLOW, app.decide("relation.create", target).outcome)
        app.setPermissions(emptyList())
        assertEquals(Outcome.DENY, app.decide().outcome)
        app.setPermissions(listOf(PERMISSION))
        assertEquals(Outcome.ALLOW, app.decide().outcome)
        app.removeAssignment()
        assertEquals(Outcome.DENY, app.decide().outcome)
    }

    /** @spec SPEC-385 Nr. 10 Lesestand einer Entscheidung */
    @Test
    fun `ein Fremdcommit nach Modelllesung wird erst in der nächsten Entscheidung sichtbar`() {
        val app = active("snapshot")
        var committed = false
        val result = app.decide { view ->
            object : BudgetedPolicyReadView by (view as BudgetedPolicyReadView) {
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

    /** @spec SPEC-385 Nr. 2 und Nr. 6 Nicht lesbare Datenhaltung */
    @Test
    fun `nicht lesbare Relation liefert einen Fehler statt fachlicher Abwesenheit`() {
        val app = active("unreadable")
        assertEquals(Outcome.ALLOW, app.decide().outcome)
        app.withUnreadablePath {
            app.readWithCallerTimeout(0) { view, request, _ ->
                val decision = app.policy.decide(view, request)
                assertEquals(Outcome.FAILED, decision.outcome)
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, decision.code)
                assertNotNull(view.find(DOCUMENT, DOCUMENT_ID))
            }
        }
        assertEquals(Outcome.ALLOW, app.decide().outcome)
    }

    /** @spec SPEC-385 Nr. 2 und Nr. 6 Blockierte Datenhaltung */
    @Test
    fun `blockierte Graphlesung hält Aufruferfrist ein und lässt die Lesetransaktion verwendbar`() {
        val app = active("blocked")
        checkBlockedGraph(app, callerMillis = 0, upperMillis = 2_500)
        checkBlockedGraph(app, callerMillis = 250, upperMillis = 900)
        assertEquals(Outcome.ALLOW, app.decide().outcome)
    }

    /** @spec SPEC-441 Nr. 2 d) Sperrzeitgrenze der Transaktion */
    @Test
    fun `Sperrkonflikt im Graphen behält das Signal des Transaktionsträgers`() {
        val app = active("conflict")
        app.whileGraphLocked {
            val failure = assertThrows<TransactionFailed> {
                app.readWithCallerTimeout(0) { view, request, connection ->
                    connection.createStatement().use { it.execute("SET LOCAL lock_timeout = 100") }
                    app.policy.decide(view, request)
                }
            }
            assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
        }
        assertEquals(Outcome.ALLOW, app.decide().outcome)
    }

    private fun checkBlockedGraph(app: TenantPolicyGraphFixture, callerMillis: Int, upperMillis: Long) {
        app.whileGraphLocked {
            app.readWithCallerTimeout(callerMillis) { view, request, connection ->
                val start = System.nanoTime()
                val decision = app.policy.decide(view, request)
                val elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)
                assertEquals(Outcome.FAILED, decision.outcome)
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, decision.code)
                assertTrue(elapsed < upperMillis, "Aufruferfrist $callerMillis ms, benötigt: $elapsed ms")
                connection.createStatement().use { statement ->
                    statement.executeQuery("SELECT setting FROM pg_settings WHERE name = 'statement_timeout'").use { rows ->
                        assertTrue(rows.next())
                        assertEquals(callerMillis, rows.getInt(1))
                    }
                }
                assertNotNull(view.find(DOCUMENT, DOCUMENT_ID))
            }
        }
    }

    private fun active(name: String) = prepare(name).also { it.install() }

    private fun prepare(name: String) = TenantPolicyGraphFixture(url, TenantId(name)).also { it.prepare() }
}
