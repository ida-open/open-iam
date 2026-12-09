package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.RecalculationStoreContract
import io.github.pt9912.openiam.blf.testing.RecalculationStoreSubject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.SQLException
import java.time.Instant
import java.util.Properties
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit

/** PostgreSQL-Nachweis für die Neuberechnungsspeicher auf abgeleitetem und additiv erweitertem Referenzschema. */
class PostgresRecalculationDurchstichTest {
    @TempDir
    lateinit var work: Path

    private val a = ContractTenants.A
    private val b = ContractTenants.B
    private val now = Instant.parse("2030-06-01T12:00:00.123456Z")
    private val store = PostgresRecalculationStore()
    private val jobTables = setOf("blf_recalculation_job")
    private val escaped = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "a\u0000b\nq")))
    private val ordinary = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

    @Test
    fun `öffentliche RecalculationStore Verträge und exakte Werte auf dem abgeleiteten Schema`() {
        val db = Database(derivedDatabase("recalculation_contract"))
        contract(db, "postgresql-derived")
        exactValues(db)
    }

    @Test
    fun `vorhandene Auftragszeile und öffentliche Verträge auf dem additiven Referenzschema`() {
        val historical = historicalJobSchema()
        val legacy = historical.decodeToString().lineSequence()
            .filterNot { it.trimStart().startsWith("next_run_at_submicro:") || it.trimStart().startsWith("lease_until_submicro:") }
            .joinToString("\n").encodeToByteArray()
        val legacyDdl = schemaResource("/schema/recalculation-job-legacy.sql").decodeToString()
        val db = Database(installProbeDdl("recalculation_reference", legacyDdl))
        assertFalse(db.hasColumn("next_run_at_submicro"))
        insertLegacyJob(db)
        val precision = generatePostgresMigration(Files.createDirectory(work.resolve("precision")), legacy, historical)
        db.migrate(precision.first)
        val (up, _) = jobMigration()
        db.migrate(up)
        db.ddl(Basiskomposition.schema())
        val marker = PostgresSchema.deriveExtension(
            javaClass.classLoader, emptyList(), setOf("blf_recalculation_stand"),
        )
        db.ddl(generatePostgresDdl(Files.createDirectory(work.resolve("reference-marker")), marker.toByteArray()))
        assertTrue(db.hasColumn("next_run_at_submicro"))
        assertEquals(listOf(job(51, ordinary)), db.inTenant(a) { store.due(it, a, now, 10) })
        contract(db, "postgresql-reference")
        exactValues(db)
    }

    @Test
    fun `neutrales Upgrade erhält UUID-Aufträge und rollt vor der ersten Aktivierungsursache zurück`() {
        val source = historicalJobSchema()
        val target = currentJobSchema()
        val db = Database(installProbeDdl("recalculation_cause_upgrade", generatePostgresDdl(work, source)))
        val fresh = Database(installProbeDdl("recalculation_cause_fresh", generatePostgresDdl(work, target)))
        val oldCatalog = db.catalog()
        insertLegacyJob(db)
        val (up, down) = jobMigration()
        db.migrate(up)
        assertEquals(fresh.catalog(), db.catalog())
        val old = job(51, ordinary)
        assertEquals(listOf(old), db.inTenant(a) { store.due(it, a, now, 10) })
        assertEquals(old, db.inTenant(a) { store.findByCause(it, a, old.objectId, old.ruleVersion, old.causeId, 3, false) })
        db.migrate(down)
        assertEquals(oldCatalog, db.catalog())
        db.migrate(up)
        assertEquals(old, db.inTenant(a) { store.find(it, a, old.jobId, false) })

        val activation = activationJob(52, "rules.ACTIVE")
        db.inTenant(a) { store.insert(it, a, activation) }
        val error = assertThrows(SQLException::class.java) { db.migrate(down) }
        assertEquals("23502", error.sqlState)
        assertEquals(fresh.catalog(), db.catalog())
        assertEquals(listOf(old, activation), db.inTenant(a) { store.due(it, a, now, 10) })
        val claimed = activation.copy(status = RecalculationStatus.IN_PROGRESS, leaseUntil = now.plusSeconds(5),
            attempts = 1, leaseVersion = 2)
        assertTrue(db.inTenant(a) { store.update(it, a, claimed, 1) })
        assertEquals(claimed, db.inTenant(a) { store.find(it, a, claimed.jobId, false) })
    }

    @Test
    fun `UUID und gleichlautende Paketkennung trennen Identität und deduplizieren gleichzeitige Einfügungen`() {
        val db = Database(derivedDatabase("recalculation_cause_variants"))
        val uuid = id(151)
        val packageId = uuid.toString()
        val change = job(51, ordinary).copy(ruleVersion = RuleVersion(packageId, "1"))
        val activation = activationJob(52, packageId)
        insertConcurrently(db, change, change.copy(jobId = id(57)))
        insertConcurrently(db, activation, activation.copy(jobId = id(53)))
        db.inTenant(a) { store.insert(it, a, activation.copy(jobId = id(54))) }
        val saved = db.inTenant(a) { store.due(it, a, now, 10) }
        assertEquals(setOf(RecalculationCause.Change(uuid), RecalculationCause.Activation(packageId)),
            saved.map { it.cause }.toSet())
        assertEquals(2, saved.size)
        val conflict = assertThrows(TransactionFailed::class.java) {
            db.inTenant(a) { store.insert(it, a, change.copy(causeVersion = 4)) }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, conflict.kind)
        val occupiedId = assertThrows(TransactionFailed::class.java) {
            db.inTenant(a) { store.insert(it, a, activation.copy(jobId = change.jobId)) }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, occupiedId.kind)
        val changedVersion = activation.copy(jobId = id(55), causeVersion = 4)
        val otherStand = activation.copy(jobId = id(56), ruleVersion = RuleVersion(packageId, "2"))
        db.inTenant(a) {
            store.insert(it, a, changedVersion)
            store.insert(it, a, otherStand)
        }
        assertEquals(4, db.inTenant(a) { store.due(it, a, now, 10) }.size)
        db.inTenant(b) { store.insert(it, b, activation.copy(tenantId = b)) }
        assertEquals(listOf(activation.copy(tenantId = b)), db.inTenant(b) { store.due(it, b, now, 10) })
    }

    @Test
    fun `Store weist gespeicherte Aufträge mit beiden oder ohne Ursache ab`() {
        val db = Database(derivedDatabase("recalculation_cause_invalid"))
        val old = job(51, ordinary)
        db.inTenant(a) { store.insert(it, a, old) }
        val row = "WHERE tenant_id = '${a.value}' AND job_id = '${old.jobId}'"
        db.ddl("UPDATE blf_recalculation_job SET activation_cause_package_id = 'p' $row")
        assertThrows(IllegalStateException::class.java) { db.inTenant(a) { store.find(it, a, old.jobId, false) } }
        db.ddl("UPDATE blf_recalculation_job SET activation_cause_package_id = NULL, cause_id = NULL $row")
        assertThrows(IllegalStateException::class.java) { db.inTenant(a) { store.find(it, a, old.jobId, false) } }
    }

    private fun insertConcurrently(db: Database, first: RecalculationJob, second: RecalculationJob) {
        val entered = CountDownLatch(1)
        val finish = CountDownLatch(1)
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val owner = threads.submit {
                db.connectionAs("recalc-owner").execute(TransactionScope.Tenant(a)) { tx ->
                    store.insert(tx, a, first)
                    entered.countDown()
                    check(finish.await(10, TimeUnit.SECONDS)) { "Der Controller gab die Einfügung nicht frei" }
                }
            }
            val waiting = try {
                assertTrue(entered.await(5, TimeUnit.SECONDS))
                threads.submit {
                    db.connectionAs("recalc-waiter").execute(TransactionScope.Tenant(a)) { tx ->
                        store.insert(tx, a, second)
                    }
                }.also(db::awaitLock)
            } finally {
                finish.countDown()
            }
            owner.get(5, TimeUnit.SECONDS)
            waiting.get(5, TimeUnit.SECONDS)
        }
    }

    private fun activationJob(number: Long, packageId: String) = job(number, ordinary).copy(
        ruleVersion = RuleVersion(packageId, "1"), cause = RecalculationCause.Activation(packageId),
    )

    private fun historicalJobSchema() = schemaTables(schemaResource("/schema/registry-text-v2.yaml"), jobTables)

    private fun currentJobSchema() =
        PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(), jobTables).toByteArray()

    private fun jobMigration() =
        generatePostgresMigration(Files.createDirectory(work.resolve("job-migration")), historicalJobSchema(),
            currentJobSchema())

    private fun insertLegacyJob(db: Database) {
        db.ddl(
            "INSERT INTO blf_recalculation_job (tenant_id, job_id, object_id, type_id, rule_package_id, " +
                "rule_package_version, cause_id, cause_version, causes, status, attempts, next_run_at, lease_version) " +
                "VALUES ('${a.value}', '${id(51)}', '${id(101)}', 'person', 'p', '1', '${id(151)}', 3, " +
                "'{\"actors\":[],\"origins\":[\"OPERATION\"]}', 'PENDING', 0, '$now', 1)",
        )
    }

    @Test
    fun `alte JSONB Ursachen bleiben am nativen Typ und nach Umstellung auf Text lesbar`() {
        val db = Database(derivedDatabase("recalculation_jsonb_legacy"))
        val old = CauseSet.of(
            setOf(CauseOrigin.COMMAND),
            setOf(ActorRecord("https://idp", "old\\n\n\t\"p\"")),
        )
        val oldJob = job(52, old)
        db.ddl("ALTER TABLE blf_recalculation_job ALTER COLUMN causes TYPE jsonb USING causes::jsonb")
        db.inTenant(a) { store.insert(it, a, oldJob) }
        assertEquals(oldJob, db.inTenant(a) { store.find(it, a, oldJob.jobId, false) })
        db.ddl("ALTER TABLE blf_recalculation_job ALTER COLUMN causes TYPE text USING causes::text")
        assertEquals(oldJob, db.inTenant(a) { store.find(it, a, oldJob.jobId, false) })
        db.inTenant(a) { assertTrue(store.update(it, a, oldJob.copy(causes = escaped, leaseVersion = 2), 1)) }
        assertEquals(escaped, db.inTenant(a) { store.find(it, a, oldJob.jobId, false)?.causes })
    }

    @Test
    fun `konkurrierende Abschlüsse auf derselben Urheberzeile lassen keinen Auftrag wieder erscheinen`() {
        val db = Database(derivedDatabase("recalculation_completion_lock"))
        val first = id(1)
        val second = id(2)
        val input = cause(jobs = listOf(first, second))
        db.inTenant(a) { store.addOpenCause(it, a, input) }
        val holding = CountDownLatch(1)
        val finish = CountDownLatch(1)
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val owner = threads.submit {
                db.connectionAs("recalc-owner").execute(TransactionScope.Tenant(a)) { tx ->
                    store.completeJob(tx, a, first)
                    holding.countDown()
                    check(finish.await(10, TimeUnit.SECONDS)) { "Der Controller gab den Abschluss nicht frei" }
                }
            }
            val waiting = try {
                assertTrue(holding.await(5, TimeUnit.SECONDS))
                threads.submit {
                    db.connectionAs("recalc-waiter").execute(TransactionScope.Tenant(a)) { tx ->
                        store.completeJob(tx, a, second)
                    }
                }.also(db::awaitLock)
            } finally {
                finish.countDown()
            }
            owner.get(5, TimeUnit.SECONDS)
            waiting.get(5, TimeUnit.SECONDS)
        }
        assertEquals(emptyList<OpenInputCause>(), db.inTenant(a) { store.openCauses(it, a, listOf(input.objectId)) })
    }

    @Test
    fun `Seitenanker gehören in beiden Transaktionsgeltungsräumen zum angefragten Mandanten`() {
        val db = Database(derivedDatabase("recalculation_cursor_scope"))
        val first = cause(null)
        val second = first.copy(targetId = id(6))
        val firstBlock = RecalculationBlock(a, first.objectId, "name", null, emptyList(), escaped, now, 1)
        val secondBlock = firstBlock.copy(attributeId = "surname")
        db.inTenant(a) { tx ->
            store.addOpenCause(tx, a, second)
            store.addOpenCause(tx, a, first)
            assertTrue(store.putBlock(tx, a, secondBlock, null))
            assertTrue(store.putBlock(tx, a, firstBlock, null))
        }
        for (scope in listOf(TransactionScope.Tenant(a), TransactionScope.Installation)) {
            db.unit.execute(scope) { tx ->
                assertEquals(listOf(second), store.unattachedCauses(tx, a, first.copy(causeVersion = 12), 1))
                assertEquals(listOf(secondBlock), store.blocks(tx, a, firstBlock.copy(version = 12), 1))
                assertThrows(ScopeViolation::class.java) {
                    store.unattachedCauses(tx, a, first.copy(tenantId = b), 1)
                }
                assertThrows(ScopeViolation::class.java) {
                    store.blocks(tx, a, firstBlock.copy(tenantId = b), 1)
                }
            }
        }
    }

    @Test
    fun `ein Vermerk speichert die Pseudonymform unterscheidbar von gleichlautendem Text`() {
        val db = Database(derivedDatabase("recalculation_baseline"))
        val form = "D1.contract-key.c2VhbGVk"
        val block = RecalculationBlock(a, id(71), "name", PseudonymizedValue(form), emptyList(), escaped, now, 1)
        val text = block.copy(baseline = TypedValue.Text(form), version = 2)
        db.inTenant(a) { assertTrue(store.putBlock(it, a, block, null)) }
        assertEquals(block, db.inTenant(a) { store.findBlock(it, a, block.objectId, block.attributeId) })
        db.inTenant(a) { assertTrue(store.putBlock(it, a, text, block.version)) }
        assertEquals(text, db.inTenant(a) { store.findBlock(it, a, block.objectId, block.attributeId) })
        assertThrows(IllegalArgumentException::class.java) {
            db.inTenant(a) { store.putBlock(it, a, text.copy(baseline = UndeterminedValue, version = 3), text.version) }
        }
        assertEquals(text, db.inTenant(a) { store.findBlock(it, a, block.objectId, block.attributeId) })
    }

    private fun contract(db: Database, adapterId: String) {
        db.ddl(
            "INSERT INTO blf_tenant (tenant_id, state, version, locks, since) VALUES " +
                "('${a.value}', 'ACTIVE', 1, '', '$now'), ('${b.value}', 'ACTIVE', 1, '', '$now')",
        )
        RecalculationStoreContract.run(adapterId) {
            db.clear()
            RecalculationStoreSubject(db.unit, store)
        }.assertPassed()
        db.clear()
    }

    private fun exactValues(db: Database) {
        val pending = job(51, escaped).copy(nextRunAt = now.plusNanos(1))
        val leased = job(52, escaped).copy(
            causeId = id(152), status = RecalculationStatus.IN_PROGRESS, nextRunAt = now, leaseUntil = now.plusNanos(2),
        )
        val activation = ActivationJob(a, "p", 1, "person", escaped, id(6), false, 1)
        val input = cause(null)
        val block = RecalculationBlock(
            a, input.objectId, "name", TypedValue.Text("x\u0000y"),
            listOf(RecalculationBlockInput(input.objectId, input.attributeId, input.relationTypeId, input.targetId, true)),
            escaped, now.plusNanos(3), 1,
        )
        db.inTenant(a) { tx ->
            store.insert(tx, a, pending)
            store.insert(tx, a, leased)
            store.insertActivation(tx, a, activation)
            store.addOpenCause(tx, a, input)
            assertTrue(store.putBlock(tx, a, block, null))
        }
        assertEquals(emptyList<RecalculationJob>(), db.inTenant(a) { store.due(it, a, now, 10) })
        assertEquals(listOf(pending), db.inTenant(a) { store.due(it, a, now.plusNanos(1), 10) })
        assertEquals(listOf(leased, pending), db.inTenant(a) { store.due(it, a, now.plusNanos(2), 10) })
        assertEquals(listOf(activation), db.inTenant(a) { store.openActivations(it, a) })
        assertEquals(listOf(input), db.inTenant(a) { store.unattachedCauses(it, a, null, 10) })
        assertEquals(listOf(block), db.inTenant(a) { store.blocks(it, a, null, 10) })
    }

    private fun derivedDatabase(name: String): String =
        installDerivedSchema(name, PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList()), work)

    private fun cause(jobs: List<UUID>?) = OpenInputCause(
        a, id(3), id(4), null, "assignment", id(5), id(6), 7, null, escaped, jobs,
    )

    private fun job(number: Long, causes: CauseSet) = RecalculationJob(
        a, id(number), id(101), "person", RuleVersion("p", "1"), id(151), 3,
        causes, RecalculationStatus.PENDING, 0, now, 1, null,
    )

    private fun id(number: Long) = UUID(0, number)

    private class Database(private val url: String) {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }

        fun <T> inTenant(tenant: TenantId, work: (Transaction) -> T): T =
            unit.execute(TransactionScope.Tenant(tenant), work)

        fun ddl(sql: String) {
            DriverManager.getConnection(url).use { connection -> connection.createStatement().use { it.execute(sql) } }
        }

        fun catalog(): String =
            DriverManager.getConnection(url).use { RegistryTextUpgrade.catalogDigest(it, setOf("blf_recalculation_job")) }

        fun migrate(sql: String) {
            DriverManager.getConnection(url).use { connection ->
                connection.autoCommit = false
                try {
                    connection.createStatement().use { it.execute(sql) }
                    connection.commit()
                } catch (failure: SQLException) {
                    connection.rollback()
                    throw failure
                }
            }
        }

        fun hasColumn(name: String): Boolean = check(
            "SELECT EXISTS (SELECT 1 FROM information_schema.columns " +
                "WHERE table_name = 'blf_recalculation_job' AND column_name = '$name')",
        )

        fun clear() = ddl(
            "TRUNCATE blf_recalculation_job, blf_activation_job, blf_open_input_cause, blf_recalculation_block, " +
                "blf_recalculation_stand",
        )

        fun connectionAs(name: String) = PostgresUnitOfWork {
            val info = Properties().apply { setProperty("ApplicationName", name) }
            DriverManager.getConnection(url, info)
        }

        fun awaitLock(waiting: Future<*>) {
            val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
            val query = "SELECT EXISTS (SELECT 1 FROM pg_stat_activity waiter JOIN pg_stat_activity owner " +
                "ON owner.pid = ANY(pg_blocking_pids(waiter.pid)) WHERE waiter.application_name = 'recalc-waiter' " +
                "AND owner.application_name = 'recalc-owner' AND waiter.wait_event_type = 'Lock')"
            do {
                if (check(query)) return
                check(!waiting.isDone) { "Die zweite Transaktion wartete nicht auf die erste" }
                Thread.sleep(10)
            } while (System.nanoTime() < until)
            error("PostgreSQL meldet keine wartende Transaktion")
        }

        private fun check(sql: String): Boolean = DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery(sql).use { rows -> rows.next() && rows.getBoolean(1) }
            }
        }
    }
}
