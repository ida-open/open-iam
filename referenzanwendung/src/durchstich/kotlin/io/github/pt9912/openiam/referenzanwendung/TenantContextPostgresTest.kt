package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.A
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.B
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.ITEM
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.command
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.rejection
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.text
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Rejection
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.util.UUID

/**
 * Aufrufe ohne eindeutigen oder aktiven Mandanten an den Objektports und am Nachrichteneingang der Basiskomposition.
 * Jede Abweisung trägt allein ihren Code und lässt alle Tabellen außerhalb des Audits unverändert. Der Mitschnitt an
 * der Verbindungsquelle zeigt, was der aufrufende Faden davor gelesen hat; Anweisungen aus anderen Fäden enthält er
 * nicht.
 */
@ExtendWith(ReferenzStartarchiv::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantContextPostgresTest {
    private val signals = BrokerSignalsProbe()
    private lateinit var test: TenantIsolationFixture

    @BeforeAll
    fun prepare(@TempDir work: Path) {
        test = TenantIsolationFixture(
            "tenant_context", work, VollerAufbau(CalculationMessaging(ProbeBrokerPublisher(), signals)),
        )
    }

    @AfterAll
    fun close() {
        if (::test.isInitialized) test.close()
    }

    /**
     * Der Verwaltungskontext ist ein Kontext ohne `tenantId` mit der Berechtigung `tenant.manage`.
     * @spec E2E-020 Aufruf ohne tenantId und Verwaltungskontext am Datenport
     * @spec SPEC-300 Nr. 3 a) und d) Objektports ohne Mandanten
     * @spec SPEC-301 Nr. 3 a) Verwaltungskontext am Datenport
     */
    @Test
    fun `ohne Mandanten endet jeder Aufruf vor der ersten Anweisung`() {
        val item = test.create(A, ITEM, mapOf("title" to "Bestand")).objectId
        for (caller in listOf(test.caller(null), test.caller(null, "tenant.manage"))) {
            for ((name, call) in reads(caller, item) + writes(caller, item)) {
                val statements = test.statements.during {
                    unchanged { assertEquals(Rejection(ErrorCode.TENANT_CONTEXT_MISSING), rejection(call), name) }
                }
                assertEquals(emptyList<RecordedStatement>(), statements, name)
            }
        }
    }

    /**
     * @spec E2E-020 unbekannter Mandant
     * @spec SPEC-300 Nr. 3 c) und d) unbekannter Mandant
     */
    @Test
    fun `ein unbekannter Mandant endet nach dem Mandantensatz`() {
        val item = test.create(A, ITEM, mapOf("title" to "Bestand")).objectId
        val unknown = TenantId("grenze-unbekannt")
        assertRejected(ErrorCode.TENANT_UNKNOWN, unknown, item)
    }

    /**
     * Die Änderung an `area` erhöht den Rechtezähler, weil das Modell das Attribut in einer Leseregel nennt.
     * @spec E2E-020 gesperrter Mandant, Aufhebung und unbeteiligter Mandant
     * @spec SPEC-300 Nr. 3 c) und d) gesperrter Mandant
     */
    @Test
    fun `die Sperre von A weist allein A bis zur Aufhebung ab`() {
        val item = test.create(A, ITEM, mapOf("area" to "vorher")).objectId
        val other = test.create(B, ITEM, mapOf("area" to "B")).objectId
        fun inB(step: String) {
            val read = test.app.queries.get(test.caller(B), ITEM, other)
            val written = test.app.commands.update(test.caller(B), change(other, read.version, step))
            assertEquals(read.version + 1, written.version, step)
        }
        inB("vor der Sperre")
        test.state(A, TenantState.SUSPENDED)
        try {
            assertRejected(ErrorCode.TENANT_SUSPENDED, A, item)
            inB("während der Sperre")
        } finally {
            test.state(A, TenantState.ACTIVE)
        }
        inB("nach der Sperre")

        val rights = test.rights(A)
        val read = test.statements.during { assertEquals(item, test.app.queries.get(test.caller(A), ITEM, item).id) }
        val write = test.statements.during {
            assertEquals(2L, test.app.commands.update(test.caller(A), change(item, 1, "nachher")).version)
        }
        for (statements in listOf(read, write)) {
            val tables = statements.flatMap { it.tables }.toSet()
            assertTrue("blf_rule_package_state" in tables && "obj_$ITEM" in tables, tables.toString())
        }
        assertEquals(rights + 1, test.rights(A))
    }

    /**
     * Der Handler liest als Erstes den Rechtezähler. Ohne Anweisung ist er nicht gelaufen. Dieselbe Nachricht mit
     * `tenantId` erreicht ihn.
     * @spec E2E-020 Ereignis ohne tenantId am Nachrichteneingang
     * @spec SPEC-302 Abweisung am Nachrichteneingang und Zähler
     */
    @Test
    fun `der Nachrichteneingang verwirft ein Ereignis ohne Mandanten`() {
        val item = test.create(A, ITEM, mapOf("title" to "Ereignis")).objectId
        val event = test.outbox(A).single { it.aggregateId == item }
        val complete = InboundMessage(event.type, event.headers, event.body)
        val intake = checkNotNull(test.app.calculationIntake)
        for (subscription in SUBSCRIPTIONS) {
            signals.counts.clear()
            val statements = test.statements.during {
                unchanged {
                    val message = InboundMessage(event.type, event.headers - "tenantId", event.body)
                    assertEquals(IntakeResult.ACKNOWLEDGE, intake.receive(subscription, message))
                }
            }
            assertEquals(emptyList<RecordedStatement>(), statements)
            val rejected = signals.counts.single { it.name == "blf.events.rejected" }
            assertEquals("TENANT_CONTEXT_MISSING", rejected.attributes["code"])
            signals.counts.clear()
            val handled = test.statements.during {
                assertEquals(IntakeResult.ACKNOWLEDGE, intake.receive(subscription, complete))
            }
            assertTrue(handled.isNotEmpty())
            assertTrue(signals.counts.none { it.name == "blf.events.rejected" })
        }
    }

    /** Lesende Aufrufe lesen den Mandantensatz und den Rechtezähler, ändernde allein den Mandantensatz. */
    private fun assertRejected(code: ErrorCode, tenant: TenantId, item: UUID) {
        val caller = test.caller(tenant)
        for ((name, call) in reads(caller, item)) {
            assertTenantTables(name, tenant, setOf("blf_tenant", RIGHTS_COUNTER)) {
                assertEquals(Rejection(code), rejection(call), name)
            }
        }
        for ((name, call) in writes(caller, item)) {
            assertTenantTables(name, tenant, setOf("blf_tenant")) {
                assertEquals(Rejection(code), rejection(call), name)
            }
        }
    }

    /** Eine Anweisung ohne Tabelle ist eine Sperre im Speicher der Datenbank oder die Stufe der Transaktion. */
    private fun assertTenantTables(name: String, tenant: TenantId, permitted: Set<String>, call: () -> Unit) {
        val statements = test.statements.during { unchanged(call) }
        val (tabled, others) = statements.partition { it.tables.isNotEmpty() }
        val tables = tabled.flatMap { it.tables }.toSet()
        assertTrue("blf_tenant" in tables && permitted.containsAll(tables), "$name: $tables")
        for (statement in tabled) {
            assertTrue(statement.sql.startsWith("SELECT "), "$name: ${statement.sql}")
            assertTrue(tenant.value in statement.values, "$name: $statement")
        }
        assertTrue(others.all { LOCK.containsMatchIn(it.sql) || it.sql == SNAPSHOT }, "$name: $others")
    }

    private fun unchanged(call: () -> Unit) {
        val before = test.rows()
        call()
        assertEquals(before, test.rows())
    }

    private fun reads(caller: SecurityContext, item: UUID): List<Pair<String, () -> Unit>> = listOf(
        "get" to { test.app.queries.get(caller, ITEM, item) },
        "list" to { test.app.queries.list(caller, ITEM, null, null) },
        "getRelation" to { test.app.queries.getRelation(caller, LINK, item) },
    )

    private fun writes(caller: SecurityContext, item: UUID): List<Pair<String, () -> Unit>> = listOf(
        "create" to { test.app.commands.create(caller, ObjectCreation(command(), ITEM, mapOf("area" to text("neu")))) },
        "update" to { test.app.commands.update(caller, change(item, 1, "neu")) },
        "delete" to { test.app.commands.delete(caller, ObjectDeletion(command(), ITEM, item, 1)) },
        "createRelation" to { test.app.commands.createRelation(caller, RelationCreation(command(), LINK, item, item)) },
    )

    private fun change(item: UUID, version: Long, area: String) =
        ObjectUpdate(command(), ITEM, item, version, mapOf("area" to text(area)))

    private companion object {
        const val RIGHTS_COUNTER = "blf_policy_revision"
        val LOCK = Regex("^SELECT pg_(try_)?advisory_")
        const val SNAPSHOT = "SET TRANSACTION ISOLATION LEVEL REPEATABLE READ"
        val SUBSCRIPTIONS =
            listOf(CalculationGraphFixture.SUBSCRIPTION, CalculationGraphFixture.PROCESS_SUBSCRIPTION)
    }
}
