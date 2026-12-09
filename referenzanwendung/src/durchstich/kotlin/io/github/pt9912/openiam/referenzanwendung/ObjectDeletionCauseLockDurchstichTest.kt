package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** PostgreSQL beobachtet die Sperrfolge der Urheber bei Löschung und Abschluss für verschiedene Objekte. */
class ObjectDeletionCauseLockDurchstichTest {
    private val now = Instant.now()
    private val tenant = TenantId("cause-deletion-lock")
    private val scope = TransactionScope.Tenant(tenant)
    private val caller = SecurityContext(
        "operator", "USER", Freigabe.ISSUER, tenant.value, null, setOf("write"),
        now, UUID.randomUUID().toString(),
    )
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(caller.issuer, caller.principalId)))
    private val registry = Basiskomposition.registry(listOf(RegistryStoreTestTypes))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val jobs = PostgresRecalculationStore()
    private val value = TypedValue.Text("Unverändert")

    @Test
    fun `Löschen und Auftragsabschluss warten in derselben Urheberreihenfolge`(@TempDir work: Path) {
        val url = installDerivedSchema("deletion_cause_lock", Referenzschema.registry(registry), work)
        val grants = listOf("object.create", "object.delete").map { Grant("write", it, TYPE) } +
            listOf("rulepackage.submit", "rulepackage.activate").map { Grant("write", it, typeId = null) }
        Basiskomposition({ connection(url, DELETE) }, grants = grants, registry = registry).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) {
                app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
            }
            val a = app.commands.create(caller, ObjectCreation("a", TYPE, mapOf("name" to value))).objectId
            val b = app.commands.create(caller, ObjectCreation("b", TYPE, mapOf("name" to value))).objectId
            val job = seed(app, a, b, activate(app))
            val runner = runner(url, app)
            val claimed = checkNotNull(runner.claim(tenant)).single()
            assertEquals(job.jobId, claimed.jobId)
            val command = ObjectDeletion("delete-a", TYPE, a, 1)
            overlap(url, { app.commands.delete(caller, command).version }, { runner.process(claimed) })

            app.unitOfWork.execute(scope) { tx ->
                assertTrue(jobs.openCauses(tx, tenant, listOf(a)).isEmpty())
                assertEquals(RecalculationStatus.COMPLETED, jobs.find(tx, tenant, job.jobId, false)?.status)
                assertNull(objects.find(tx, tenant, TYPE, a, false))
                assertEquals(2L, objects.find(tx, tenant, TYPE, b, false)?.version)
            }
        }
    }

    private fun seed(app: Basiskomposition, a: UUID, b: UUID, version: RuleVersion): RecalculationJob =
        app.unitOfWork.execute(scope) { tx ->
            val stored = checkNotNull(objects.find(tx, tenant, TYPE, b, true))
            assertTrue(objects.update(tx, tenant, stored.copy(
                version = 2, properties = stored.properties + ("summary" to value),
            ), 1))
            val job = RecalculationJob(
                tenant, UUID.randomUUID(), b, TYPE, version, a, 1, causes,
                RecalculationStatus.PENDING, 0, now, 0, null,
            )
            jobs.insert(tx, tenant, job)
            for (change in listOf(LATE, EARLY)) {
                jobs.addOpenCause(tx, tenant, OpenInputCause(
                    tenant, change, a, "name", null, null, a, 1, change, causes, listOf(job.jobId),
                ))
            }
            assertEquals(listOf(EARLY, LATE), jobs.openCauses(tx, tenant, listOf(a)).map { it.changeId })
            job
        }

    private fun activate(app: Basiskomposition): RuleVersion {
        val keys = Freigabe()
        app.allowlistPort.apply(scope, keys.eintraege)
        val file = """
            {"formatVersion":"1","packageId":"cause_probe","version":"1","schemaRefs":["$TYPE"],
             "rules":[{"ruleId":"summary","typeId":"$TYPE","effect":{
                "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
                "value":{"op":"attr","source":"resource","name":"name"}}}]}
        """.trimIndent().encodeToByteArray()
        val submitted = app.rules.submit(caller, file, keys.nachweis(tenant, file)).stand
        val active = app.rules.activate(caller, submitted.packageId, submitted.version, submitted.digest)
        return RuleVersion(active.packageId, active.version)
    }

    private fun runner(url: String, app: Basiskomposition) = RecalculationRunner(
        PostgresUnitOfWork { connection(url, COMPLETE) }, app.tenants, jobs, objects,
        RuleStands(app.rules as CatalogView, ProcessDeclarations(emptyList())), app.commands as ObjectComponent,
        { now }, PostgresCounterStore(), { _, _ -> RecalculationRights(null, emptyMap()) },
        transactionAttempts = 1, provenanceOutbox = PostgresOutboxStore(), relations = app.relations,
    )

    private fun overlap(url: String, delete: () -> Long, complete: () -> JobOutcome) {
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            connection(url, BLOCKER).use { lock ->
                lock.autoCommit = false
                lockLateCause(lock)
                val deletion = threads.submit<Long> { delete() }
                try {
                    awaitBlocker(url, DELETE, BLOCKER)
                    assertEarlyCauseLocked(url)
                    val completion = threads.submit<JobOutcome> { complete() }
                    awaitBlocker(url, COMPLETE, DELETE)
                    lock.commit()
                    assertEquals(2L, deletion.get(TIMEOUT, TimeUnit.SECONDS))
                    assertEquals(JobOutcome.COMPLETED, completion.get(TIMEOUT, TimeUnit.SECONDS))
                } finally {
                    lock.rollback()
                }
            }
        }
    }

    private fun lockLateCause(connection: Connection) {
        connection.prepareStatement(
            "SELECT change_id FROM blf_open_input_cause WHERE tenant_id = ? ORDER BY ctid",
        ).use { query ->
            query.setString(1, tenant.value)
            val physicalOrder = query.executeQuery().use { rows ->
                buildList { while (rows.next()) add(rows.getObject(1, UUID::class.java)) }
            }
            assertEquals(listOf(LATE, EARLY), physicalOrder)
        }
        connection.prepareStatement(
            "SELECT change_id FROM blf_open_input_cause WHERE tenant_id = ? AND change_id = ? FOR UPDATE",
        ).use { query ->
            query.setString(1, tenant.value)
            query.setObject(2, LATE)
            query.executeQuery().use { rows -> assertTrue(rows.next()) }
        }
    }

    private fun assertEarlyCauseLocked(url: String) = connection(url, "cause-lock-proof").use { observer ->
        observer.prepareStatement(
            "SELECT change_id FROM blf_open_input_cause WHERE tenant_id = ? AND change_id = ? FOR UPDATE NOWAIT",
        ).use { query ->
            query.setString(1, tenant.value)
            query.setObject(2, EARLY)
            val failure = assertThrows<SQLException>("Die Löschung hält den früheren Urheber") {
                query.executeQuery().use { rows -> assertTrue(rows.next()) }
            }
            assertEquals("55P03", failure.sqlState)
        }
    }

    private fun awaitBlocker(url: String, waiter: String, blocker: String) {
        connection(url, "cause-observer").use { observer ->
            observer.prepareStatement(
                """
                SELECT EXISTS (
                    SELECT 1 FROM pg_stat_activity w, pg_stat_activity b
                    WHERE w.application_name = ? AND b.application_name = ?
                      AND w.query LIKE '%blf_open_input_cause%' AND b.pid = ANY(pg_blocking_pids(w.pid))
                )
                """.trimIndent(),
            ).use { query ->
                query.setString(1, waiter)
                query.setString(2, blocker)
                val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT)
                while (System.nanoTime() < deadline) {
                    if (query.executeQuery().use { rows -> rows.next() && rows.getBoolean(1) }) return
                    Thread.sleep(10)
                }
            }
        }
        error("PostgreSQL meldet $waiter nicht wartend auf $blocker am offenen Urheber")
    }

    private fun connection(url: String, name: String): Connection =
        DriverManager.getConnection("$url&ApplicationName=$name").also { connection ->
            connection.createStatement().use { statement ->
                statement.execute("SET statement_timeout = '30s'")
                if (name == DELETE) {
                    statement.execute(
                        "SET enable_indexscan = off; SET enable_bitmapscan = off; SET enable_indexonlyscan = off",
                    )
                }
            }
        }

    private companion object {
        const val TYPE = "contract_object"
        const val DELETE = "cause-delete"
        const val COMPLETE = "cause-complete"
        const val BLOCKER = "cause-late-lock"
        const val TIMEOUT = 8L
        val EARLY = UUID(0, 1)
        val LATE = UUID(0, 2)
    }
}
