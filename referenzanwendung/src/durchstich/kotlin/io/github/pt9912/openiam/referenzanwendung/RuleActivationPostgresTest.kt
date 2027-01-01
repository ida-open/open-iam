package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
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
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.ActivationJobAccess
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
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
import org.junit.jupiter.api.extension.ExtendWith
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
@ExtendWith(ReferenzStartarchiv::class)
class RuleActivationPostgresTest {
    private val declarations = ProcessDeclarations(emptyList())
    private val registry = TypeRegistry.register("referenzanwendung", listOf(Types()))
    private lateinit var url: String
    private val groupSize = 2

    @BeforeAll
    fun schema(@TempDir work: Path) {
        val schema = Referenzschema.registry(registry)
        url = installDerivedSchema("rule_activation_probe", schema, work)
    }

    /**
     * @spec SPEC-441 Nr. 6 Aktivierungsaufträge je Typ und Stand
     * @spec LH-FA-03.a Nr. 4 Auftragsanlage nach Aktivierung
     */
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

    /** @spec SPEC-441 Nr. 7 Rollback der Aktivierung bei abgewiesenem Audit */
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

    /** @spec SPEC-441 Nr. 6 Gleichzeitige Fortschreibung des Cursors */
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

    /** @spec SPEC-428 Nr. 2 Initialisierungsgrenze der Aktivierungsarbeit */
    @Test
    fun `die Referenzkompositionen binden den Aktivierungsport an ihre Initialisierung`(@TempDir work: Path) {
        val scope = WorkScope.Tenant(TenantId("activation-initialized"))
        val modelUrl = installDerivedSchema("rule_activation_model", BlfModelComposition.schema(), work)
        val model = BlfModelComposition({ DriverManager.getConnection(modelUrl) }, INSTALLATION)
        model.use { app ->
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> {
                app.ruleActivation.runDue(BackgroundWork.CLEANUP, scope)
            }.code)
            app.initialize(Tenant(scope.tenantId, TenantState.ACTIVE, 1, Instant.now()))
            assertEquals(WorkResult(0, false), app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, scope))
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> {
            model.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, scope)
        }.code)
        val basis = Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        )
        basis.use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(scope.tenantId, TenantState.ACTIVE, 1, Instant.now()))
            }
            assertEquals(WorkResult(0, false), app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, scope))
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> {
            basis.ruleActivation.runDue(BackgroundWork.CLEANUP, WorkScope.Installation)
        }.code)
    }

    /** @spec SPEC-386 Nr. 6 Sperrfolge für Aktivierungsarbeit */
    @Test
    fun `teilt den Rechtezaehler vor Mandant und Aktivierungsauftrag`() = with(Scene("activation-lock-order")) {
        activate(submit("1"))
        assertEquals(listOf("rights:SHARED", "tenant:SHARED", "jobs", "stand"), observeGroupLockOrder())
    }

    /** @spec SPEC-041 e) und i) Integritätsabweisung beim Laden einer historischen Quittung */
    @Test
    fun `veraenderte historische Quittung stoppt die Gruppe ohne Cursorfortschritt`() = with(Scene("activation-bad-receipt")) {
        val first = activate(submit("1"))
        assertEquals(WorkResult(groupSize, true), group(worker()))
        val second = activate(submit("2", firstValue = "new"))
        assertEquals(second, read { catalog.activeStands(it, tenant).single() })
        val openBefore = open()
        val jobsBefore = listed()
        corruptReceipt(first)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
            group(worker(catalog = newCatalog()))
        }.code)
        assertEquals(openBefore, open())
        assertEquals(jobsBefore, listed())
        assertLoadedRejection(first, rejectedLoads().single())
    }

    /** @spec SPEC-041 i) Korrelation des Ladeaudits */
    @Test
    fun `Ladeaudit der Aktivierungsgruppe rollt bei Speicherausfall zurueck und behaelt seine Korrelation`() =
        with(Scene("activation-load-audit-retry")) {
            val stand = activate(submit("1"))
            assertEquals(WorkResult(groupSize, true), group(worker()))
            val pending = open()
            val jobs = listed()
            failAudit = true
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { group(rejecting(stand)) }.code)
            failAudit = false
            assertTrue(rejectedLoads().isEmpty())
            assertEquals(pending, open())
            assertEquals(jobs, listed())

            loadAuditConflicts = 1
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { group(rejecting(stand)) }.code)
            val first = rejectedLoads().single()
            assertLoadedRejection(stand, first)
            assertEquals(first.correlationId, UUID.fromString(first.correlationId).toString())
            assertEquals(pending, open())
            assertEquals(jobs, listed())

            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { group(rejecting(stand)) }.code)
            val again = rejectedLoads().last()
            assertLoadedRejection(stand, again)
            assertEquals(2, rejectedLoads().size)
            assertEquals(first.correlationId, again.correlationId)
            assertTrue(first.auditId != again.auditId)
        }

    private fun assertLoadedRejection(stand: RuleStand, event: AuditEventDraft) {
        assertEquals(Actor("system", "catalog"), event.actor)
        assertEquals("RULE_PACKAGE_CHANGE", event.action)
        assertEquals(stand.packageId, event.objectRef.id)
        assertEquals("REJECTED", event.outcome)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, event.reasonCode)
        assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, stand.version, stand.digest), event.ruleApproval)
    }

    private inner class Scene(name: String, private val processDeclarations: ProcessDeclarations = declarations) {
        val tenant = TenantId(name)
        val firstObjects = List(2 * groupSize + 1) { UUID(0, it + 1L) }
        val secondObject = UUID(0, 100)
        private val keys = Freigabe(INSTALLATION, processDeclarations)
        private val clock = Clock(Instant::now)
        private val db = PostgresUnitOfWork { DriverManager.getConnection(url) }
        private val tenants = PostgresTenantRegistry()
        private val counters = PostgresCounterStore()
        private val objects = PostgresRegisteredObjectStore(registry.snapshots)
        private val records = PostgresRecordStore(javaClass.classLoader, listOf("blf-catalog"))
        val store = PostgresRecalculationStore()
        var failBeforeCommit = false
        var failAudit = false
        var loadAuditConflicts = 0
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
                if (loadAuditConflicts > 0) {
                    loadAuditConflicts--
                    throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                }
            }
        }
        val catalog = newCatalog()

        init {
            db.execute(TransactionScope.Installation) { tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, clock.now())) }
            read { tx ->
                firstObjects.forEach { objects.insertFixture(tx, tenant, ObjectInstance(tenant, it, FIRST, registry.snapshot(FIRST)!!.version, 1, emptyMap())) }
                objects.insertFixture(tx, tenant, ObjectInstance(tenant, secondObject, SECOND, registry.snapshot(SECOND)!!.version, 1, emptyMap()))
                objects.insertFixture(tx, tenant, ObjectInstance(tenant, UUID(0, 200), OTHER, registry.snapshot(OTHER)!!.version, 1, emptyMap()))
            }
        }

        private fun participant() = object : ActivationParticipant {
            override fun declarations() = processDeclarations

            override fun activated(publication: RegularPublication) = Unit
        }

        fun newCatalog() = RulePackageCatalog(
            unit, records, AllowActivation, audit, registry.snapshots, participant(), clock, INSTALLATION,
            keys.allowlist, counters,
            activationJobs = ActivationJobAccess(
                store::insertActivation, store::openActivations, store::updateActivation,
            ),
        )

        fun worker(jobs: RecalculationStore = store, catalog: RulePackageCatalog = this.catalog) =
            RuleActivationWork(
                db, tenants, jobs, objects, catalog::activationStand, clock, counters, { true }, audit, groupSize,
            )

        fun rejecting(stand: RuleStand) = RuleActivationWork(
            db, tenants, store, objects,
            { _, tenantId, packageId, sequence ->
                assertEquals(tenant, tenantId)
                assertEquals(stand.packageId, packageId)
                assertEquals(stand.sequence, sequence)
                throw RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            },
            clock, counters, { true }, audit, groupSize,
        )

        fun rejectedLoads(): List<AuditEventDraft> = read { tx ->
            PostgresAuditChainStore(INSTALLATION).records(tx, TransactionScope.Tenant(tenant), null, 100)
                .map { it.event.draft }
                .filter { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        }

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
            return RuleActivationWork(
                db, tenants, store, racing, catalog::activationStand, clock, counters, { true }, audit, groupSize,
            )
        }

        fun observeGroupLockOrder(): List<String> {
            val calls = mutableListOf<String>()
            val observedCounters = object : CounterStore by counters {
                override fun lock(
                    tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
                ): Long {
                    assertEquals(CounterKey.Rights, counter)
                    calls += "rights:$mode"
                    return counters.lock(tx, tenantId, counter, mode, expected)
                }
            }
            val observedTenants = object : TenantRegistry by tenants {
                override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
                    calls += "tenant:$lock"
                    return tenants.find(tx, tenantId, lock)
                }
            }
            val observedJobs = object : RecalculationStore by store {
                override fun openActivations(tx: Transaction, tenantId: TenantId) =
                    store.openActivations(tx, tenantId).also { calls += "jobs" }
            }
            val worker = RuleActivationWork(
                db, observedTenants, observedJobs, objects,
                { tx, tenantId, packageId, sequence ->
                    calls += "stand"
                    catalog.activationStand(tx, tenantId, packageId, sequence)
                },
                clock, observedCounters, { true }, audit, groupSize,
            )
            assertEquals(WorkResult(groupSize, true), group(worker))
            return calls
        }

        private fun context() = SecurityContext(
            "operator", "USER", Freigabe.ISSUER, tenant.value, null, emptySet(), clock.now(), UUID.randomUUID().toString(),
        )

        fun submit(version: String, firstValue: String = "old", withProcess: Boolean = false, withCalculations: Boolean = true): RuleStand {
            val file = packageFile(version, firstValue, withProcess, withCalculations)
            return submitFile(file)
        }

        fun submitFile(file: ByteArray) = catalog.submit(context(), file, keys.nachweis(tenant, file)).stand

        fun activate(stand: RuleStand) = catalog.activate(context(), stand.packageId, stand.version, stand.digest)

        fun <T> read(work: (Transaction) -> T): T = db.execute(TransactionScope.Tenant(tenant), work)

        fun group(worker: RuleActivationWork) = worker.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant))

        fun drain(worker: RuleActivationWork) {
            repeat(2 * firstObjects.size) { if (!group(worker).more) return }
            error("Die Aktivierungsaufträge sind nach dem Abarbeiten der Gruppen noch offen")
        }

        fun open() = read { store.openActivations(it, tenant) }

        fun listed() = read { store.list(it, tenant, null, null, null, 100) }

        fun corruptReceipt(stand: RuleStand) {
            DriverManager.getConnection(url).use { connection ->
                connection.prepareStatement(
                    "UPDATE blf_rule_package_receipt SET content = content || ' ' " +
                        "WHERE tenant_id = ? AND package_id = ? AND version = ? AND digest = ? AND sequence = ?",
                ).use { statement ->
                    statement.setString(1, tenant.value)
                    statement.setString(2, stand.packageId)
                    statement.setString(3, stand.version)
                    statement.setString(4, stand.digest)
                    statement.setLong(5, stand.sequence)
                    assertEquals(1, statement.executeUpdate())
                }
            }
        }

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
        internal const val PACKAGE = "rules.activation"
        internal const val FIRST = "activation_first"
        internal const val SECOND = "activation_second"
        internal const val OTHER = "activation_other"

        internal fun packageFile(
            version: String, firstValue: String, withProcess: Boolean, withCalculations: Boolean,
            firstRuleId: String = FIRST,
        ): ByteArray {
            fun calculation(ruleId: String, type: String, value: String) = """
                {"ruleId":"$ruleId", "typeId":"$type", "effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                 "attributeId":"label", "value":{"op":"literal", "type":"TEXT", "value":"$value"}}}
            """.trimIndent()
            val decision = """
                {"ruleId":"observe", "typeId":"$FIRST", "when":{"op":"literal", "type":"BOOLEAN", "value":true},
                 "effect":{"kind":"DECIDE", "decision":"SEEN", "explanation":"observed"}}
            """.trimIndent()
            val rules = if (withCalculations) {
                listOf(calculation(firstRuleId, FIRST, firstValue), calculation(SECOND, SECOND, "fixed"), decision)
            } else listOf(decision)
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
