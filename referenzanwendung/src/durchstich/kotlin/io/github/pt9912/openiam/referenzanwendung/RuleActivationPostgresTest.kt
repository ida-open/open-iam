package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der materielle Teil von E2E-053 auf dem aus Modul- und Typdaten abgeleiteten PostgreSQL-Schema. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RuleActivationPostgresTest {
    private val declarations = ProcessDeclarations(emptyList())
    private val registry = TypeRegistry.register(listOf(Types()))
    private lateinit var url: String
    private val groupSize = 2

    @BeforeAll
    fun schema(@TempDir work: Path) {
        val schema = PostgresSchema.derive(registry.snapshots, javaClass.classLoader, listOf("blf-catalog"))
        url = installDerivedSchema("rule_activation_probe", schema, work)
    }

    @Test
    fun `abgeloester Stand und sein Nachfolger materialisieren getrennt nach Neustart`() = with(Scene("activation-overlap")) {
        val first = activate(submit("1"))
        assertEquals(setOf(FIRST, SECOND), open().map { it.typeId }.toSet())
        assertEquals(emptyList<RecalculationJob>(), listed())
        val actorSet = open().first().causes
        assertEquals(setOf(CauseOrigin.ACTIVATION), actorSet.origins)
        assertEquals(setOf("operator", Freigabe.ERSTELLER, Freigabe.FREIGEBER), actorSet.actors.map { it.principalId }.toSet())
        assertTrue(actorSet.actors.all { it.identityId == null && it.personId == null && it.onlyBy == null })
        assertEquals(WorkResult(groupSize, true), group(worker()))
        assertEquals(firstObjects[groupSize - 1], open().single { it.typeId == FIRST }.cursor)
        assertEquals(firstObjects.take(groupSize).toSet(), listed().map { it.objectId }.toSet())

        val second = activate(submit("2", firstValue = "new"))
        val third = activate(submit("3", firstValue = "new", withProcess = true))
        assertEquals(third, read { catalog.activeStands(it, tenant).single() })
        assertEquals(setOf(first.sequence to FIRST, first.sequence to SECOND, second.sequence to FIRST),
            open().map { it.sequence to it.typeId }.toSet())
        assertEquals(first, read { catalog.activationStand(it, tenant, PACKAGE, first.sequence) })
        assertNull(read { catalog.activationStand(it, tenant, "wrong.package", first.sequence) })

        val fresh = worker(catalog = newCatalog())
        assertEquals(WorkResult(1, true), group(fresh))
        assertFalse(open().any { it.typeId == SECOND })
        assertTrue(open().any { it.typeId == FIRST && it.sequence == first.sequence })
        drain(fresh)
        verifyJobs(first, second)
        assertEquals(WorkResult(0, false), group(fresh))
    }

    @Test
    fun `Audit und Abbruch vor dem Commit lassen Aktivierung und Gruppe vollstaendig zurueckrollen`() =
        with(Scene("activation-rollback")) {
            val previous = activate(submit("0", withCalculations = false))
            val candidate = submit("1")
            val audits = audits()
            failBeforeCommit = true
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { activate(candidate) }.code)
            failBeforeCommit = false
            assertNoActivation(previous, audits)
            failAudit = true
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { activate(candidate) }.code)
            failAudit = false
            assertNoActivation(previous, audits)
            val first = activate(candidate)
            activate(candidate)
            assertEquals(audits + 1, audits())
            assertEquals(2, open().size)
            val before = open()
            val failing = object : RecalculationStore by store {
                override fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
                    store.insert(tx, tenantId, job)
                    throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
            }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { group(worker(failing)) }.code)
            assertEquals(before, open())
            assertEquals(emptyList<RecalculationJob>(), listed())
            assertEquals(WorkResult(groupSize, true), group(worker()))
            drain(worker(catalog = newCatalog()))
            assertEquals((firstObjects + secondObject).toSet(), listed().map { it.objectId }.toSet())
            assertEquals(firstObjects.size + 1, listed().size)
            assertTrue(listed().all { it.ruleVersion.version == first.version && it.causeVersion == first.sequence })
        }

    @Test
    fun `zwei Worker lesen denselben Cursor und schreiben jede Seitengruppe einmal`() = with(Scene("activation-race")) {
        val first = activate(submit("1"))
        val raced = racingWorker()
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val a = threads.submit<WorkResult> { group(raced) }
            val b = threads.submit<WorkResult> { group(raced) }
            assertEquals(setOf(WorkResult(groupSize, true), WorkResult(1, true)),
                setOf(a.get(15, TimeUnit.SECONDS), b.get(15, TimeUnit.SECONDS)))
        }
        assertEquals(firstObjects.take(groupSize).toSet() + secondObject, listed().map { it.objectId }.toSet())
        val remaining = open().single()
        assertEquals(firstObjects[groupSize - 1], remaining.cursor)
        assertEquals(2L, remaining.version)
        drain(worker())
        assertEquals(firstObjects.size + 1, listed().size)
        assertTrue(listed().all { it.causeVersion == first.sequence })
    }

    private inner class Scene(name: String) {
        val tenant = TenantId(name)
        val firstObjects = List(2 * groupSize + 1) { UUID(0, it + 1L) }
        val secondObject = UUID(0, 100)
        private val keys = Freigabe(INSTALLATION, declarations)
        private val clock = Clock(Instant::now)
        private val db = PostgresUnitOfWork { DriverManager.getConnection(url) }
        private val tenants = PostgresTenantRegistry()
        private val objects = PostgresRegisteredObjectStore(registry.snapshots)
        private val records = PostgresRecordStore(javaClass.classLoader, listOf("blf-catalog"))
        val store = PostgresRecalculationStore()
        var failBeforeCommit = false
        var failAudit = false
        private val unit = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = db.execute(scope) { tx ->
                val result = work(tx)
                if (failBeforeCommit) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                result
            }
        }
        private val audit = object : AuditWriter {
            private val log = ChainedAuditWriter(PostgresAuditLog(INSTALLATION), INSTALLATION, clock)
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                log.append(tx, scope, events)
                if (failAudit) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            }
        }
        val catalog = newCatalog()

        init {
            db.execute(TransactionScope.Installation) { tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, clock.now())) }
            read { tx ->
                firstObjects.forEach { objects.insert(tx, tenant, ObjectInstance(tenant, it, FIRST, registry.snapshot(FIRST)!!.version, 1, emptyMap())) }
                objects.insert(tx, tenant, ObjectInstance(tenant, secondObject, SECOND, registry.snapshot(SECOND)!!.version, 1, emptyMap()))
                objects.insert(tx, tenant, ObjectInstance(tenant, UUID(0, 200), OTHER, registry.snapshot(OTHER)!!.version, 1, emptyMap()))
            }
        }

        fun newCatalog() = RulePackageCatalog(
            unit, records, AllowActivation, audit, registry.snapshots, declarations, clock, INSTALLATION,
            keys.allowlist, PostgresCounterStore(), activationJobs = store::insertActivation,
        )

        fun worker(jobs: RecalculationStore = store, catalog: RulePackageCatalog = this.catalog) =
            RuleActivationWork(db, tenants, jobs, objects, catalog::activationStand, clock, groupSize)

        fun racingWorker(): RuleActivationWork {
            val ready = CountDownLatch(2)
            val reads = AtomicInteger()
            val racing = object : ObjectStoreReads by objects {
                override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int): List<ObjectEntry> {
                    val page = objects.page(tx, tenantId, typeId, after, limit)
                    if (reads.incrementAndGet() <= 2) {
                        require(typeId == FIRST && after == null)
                        ready.countDown()
                        check(ready.await(5, TimeUnit.SECONDS)) { "Die zweite Transaktion erreichte den Startcursor nicht" }
                    }
                    return page
                }
            }
            return RuleActivationWork(db, tenants, store, racing, catalog::activationStand, clock, groupSize)
        }

        private fun context() = SecurityContext(
            "operator", "USER", Freigabe.ISSUER, tenant.value, null, emptySet(), clock.now(), UUID.randomUUID().toString(),
        )

        fun submit(version: String, firstValue: String = "old", withProcess: Boolean = false, withCalculations: Boolean = true): RuleStand {
            val file = packageFile(version, firstValue, withProcess, withCalculations)
            return catalog.submit(context(), file, keys.nachweis(tenant, file)).stand
        }

        fun activate(stand: RuleStand) = catalog.activate(context(), stand.packageId, stand.version, stand.digest)

        fun <T> read(work: (Transaction) -> T): T = db.execute(TransactionScope.Tenant(tenant), work)

        fun group(worker: RuleActivationWork) = worker.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant))

        fun drain(worker: RuleActivationWork) {
            repeat(2 * firstObjects.size) { if (!group(worker).more) return }
            error("Die Aktivierungsaufträge sind nach dem Abarbeiten der Gruppen noch offen")
        }

        fun open() = read { store.openActivations(it, tenant) }

        fun listed() = read { store.list(it, tenant, null, null, null, 100) }

        fun audits(): Int = DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("SELECT count(*) FROM blf_audit WHERE tenant_id = ? AND action = 'RULE_PACKAGE_CHANGE'").use {
                it.setString(1, tenant.value)
                it.executeQuery().use { rows -> check(rows.next()); rows.getInt(1) }
            }
        }

        fun assertNoActivation(previous: RuleStand, audits: Int) {
            assertEquals(previous, read { catalog.activeStands(it, tenant).single() })
            assertEquals(audits, audits())
            assertEquals(emptyList<RecalculationJob>(), listed())
            assertTrue(open().isEmpty())
        }

        fun verifyJobs(first: RuleStand, second: RuleStand) {
            val rows = listed()
            assertEquals(firstObjects.size * 2 + 1, rows.size)
            val counts = rows.groupBy { it.causeVersion to it.typeId }.mapValues { (_, jobs) -> jobs.map { it.objectId }.toSet() }
            assertEquals(mapOf(first.sequence to FIRST to firstObjects.toSet(), first.sequence to SECOND to setOf(secondObject),
                second.sequence to FIRST to firstObjects.toSet()), counts)
            assertTrue(rows.all { it.cause == RecalculationCause.Activation(PACKAGE) })
            assertTrue(rows.all { it.ruleVersion.version == if (it.causeVersion == first.sequence) first.version else second.version })
            assertTrue(rows.all { it.causes.origins == setOf(CauseOrigin.ACTIVATION) && it.causes.actors.all { actor -> actor.onlyBy == null } })
        }
    }

    private object AllowActivation : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) = Caller(
            TenantId(checkNotNull(context.tenantId)), Principal(context.issuer, context.principalId, context.principalType),
            Call(context.authenticatedAt, context.permissions, context.correlationId),
        )

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>) =
            questions.map { PolicyDecision(PolicyDecision.Outcome.ALLOW) }
    }

    class Types : TypeModuleProvider {
        override val types = listOf(First::class.java, Second::class.java, Other::class.java)
    }

    @ObjectType(FIRST)
    data class First(@Calculated val label: String?)

    @ObjectType(SECOND)
    data class Second(@Calculated val label: String?)

    @ObjectType(OTHER)
    data class Other(val label: String?)

    companion object {
        private const val INSTALLATION = "activation-test"
        private const val PACKAGE = "rules.activation"
        private const val FIRST = "activation_first"
        private const val SECOND = "activation_second"
        private const val OTHER = "activation_other"

        private fun packageFile(version: String, firstValue: String, withProcess: Boolean, withCalculations: Boolean): ByteArray {
            fun calculation(type: String, value: String) = """
                {"ruleId":"$type", "typeId":"$type", "effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                 "attributeId":"label", "value":{"op":"literal", "type":"TEXT", "value":"$value"}}}
            """.trimIndent()
            val decision = """
                {"ruleId":"observe", "typeId":"$FIRST", "when":{"op":"literal", "type":"BOOLEAN", "value":true},
                 "effect":{"kind":"DECIDE", "decision":"SEEN", "explanation":"observed"}}
            """.trimIndent()
            val rules = if (withCalculations) listOf(calculation(FIRST, firstValue), calculation(SECOND, "fixed"), decision)
                else listOf(decision)
            val process = if (withProcess) """
                {"id":"observe_change", "trigger":{"eventType":"ObjectChanged.v2", "typeId":"$FIRST"},
                 "steps":[{"stepId":"observe", "type":"EVALUATE_RULE", "ruleId":"observe"}]}
            """.trimIndent() else ""
            return """
                {"formatVersion":"1", "packageId":"$PACKAGE", "version":"$version", "schemaRefs":["$FIRST","$SECOND"],
                 "rules":[${rules.joinToString()}], "processes":[$process]}
            """.trimIndent().encodeToByteArray()
        }
    }
}
