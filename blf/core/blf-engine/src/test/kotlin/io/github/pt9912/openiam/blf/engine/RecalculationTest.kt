package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.model.Expr
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RecalculationTest {
    private val a = TenantId("a")
    private val b = TenantId("b")
    private val state = InMemoryState().apply { tenants += a; tenants += b }
    private val tenantStates = mutableMapOf(a to TenantState.ACTIVE, b to TenantState.ACTIVE)
    private val unitOfWork = InMemoryUnitOfWork(state)
    private val objects = InMemoryObjects(state)
    private val audit = InMemoryAudit(state)
    private val catalog = StubCatalog(
        listOf(
            SchemaSnapshot(
                "identity",
                listOf(
                    AttributeDeclaration("given_name", AttributeType.TEXT, required = true),
                    AttributeDeclaration("family_name", AttributeType.TEXT, required = true),
                    AttributeDeclaration("email", AttributeType.TEXT, required = false),
                    AttributeDeclaration("display_name", AttributeType.TEXT, required = false, calculated = true),
                    AttributeDeclaration("search_name", AttributeType.TEXT, required = false, calculated = true),
                ).associateBy { it.attributeId },
            ),
        ),
    )
    private var now = Instant.parse("2026-12-01T10:00:00Z")
    private val clock = io.github.pt9912.openiam.blf.api.Clock { now }
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val jobs = InMemoryJobs(state)
    private val noRights = RecalculationRightsSource { _, _ -> RecalculationRights(null, emptyMap()) }
    private val scheduler = RecalculationScheduler(stands, jobs, clock)
    private val component = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state), audit, catalog,
        emptyList(), clock, recalculation = scheduler,
        ledger = InMemoryLedger(state), counters = SharedCounter,
    )

    private fun runner(
        maxAttempts: Int = RecalculationRunner.MAX_RECALC_ATTEMPTS,
        rights: RecalculationRightsSource = noRights,
        counter: CounterStore = SharedCounter,
        ruleStands: RuleStands = stands,
        beforeFind: (TenantId) -> Unit = {},
    ) = RecalculationRunner(
        unitOfWork, InMemoryTenants(tenantStates, beforeFind), jobs, objects, ruleStands, component, clock, counter, rights,
        leaseDuration = Duration.ofSeconds(30), maxAttempts = maxAttempts, random = Random(7),
    )

    private val anzeige = """
        {"formatVersion": "1", "packageId": "anzeige", "version": "1.0.0", "schemaRefs": ["identity"],
         "rules": [{"ruleId": "display_name", "typeId": "identity",
           "effect": {"kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "display_name",
             "value": {"op": "concat", "args": [{"op": "attr", "source": "resource", "name": "given_name"},
               {"op": "literal", "type": "TEXT", "value": " "}, {"op": "attr", "source": "resource", "name": "family_name"}]}}}]}
    """.trimIndent()

    private fun context(tenant: TenantId) = SecurityContext(
        principalId = "p1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value, identityId = null,
        permissions = setOf("object.create", "object.update", "object.read"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )

    private fun names(given: String, family: String) =
        mapOf("given_name" to TypedValue.Text(given), "family_name" to TypedValue.Text(family))

    private fun create(tenant: TenantId = a, commandId: String = "c-1"): ObjectWriteResult =
        component.create(context(tenant), ObjectCreation(commandId, "identity", names("Ada", "Lovelace")))

    private fun update(id: ObjectWriteResult, version: Long, values: Map<String, TypedValue?>) =
        component.update(context(a), ObjectUpdate("u-$version", "identity", id.objectId, version, values))

    private fun stored(id: ObjectWriteResult, tenant: TenantId = a) = state.objects.getValue(Triple(tenant, "identity", id.objectId))

    private fun jobsOf(tenant: TenantId) = state.jobs.values.filter { it.tenantId == tenant }

    private fun writeBacks() = state.audit.filter { it.rulePackageId != null }

    @Test
    fun `Anlage legt einen Auftrag an, der Worker schreibt den Wert als neue Version mit Audit zurueck`() {
        catalog.activate(a, anzeige)
        val created = create()
        val job = jobsOf(a).single()
        assertEquals(listOf(created.objectId, created.objectId, 1L), listOf(job.objectId, job.causeId, job.causeVersion))
        assertEquals(RecalculationStatus.PENDING, job.status)

        assertEquals(WorkResult(1, more = false), runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)))

        assertEquals(2L, stored(created).version)
        assertEquals(TypedValue.Text("Ada Lovelace"), stored(created).properties["display_name"])
        val event = writeBacks().single()
        assertEquals(
            listOf("OBJECT_UPDATE", "system", "recalculation", "anzeige", "1.0.0", job.jobId.toString()),
            listOf(event.action, event.actor.issuer, event.actor.principalId, event.rulePackageId, event.rulePackageVersion, event.correlationId),
        )
        assertEquals(2, state.outbox.size)
        assertEquals(job.causes, state.outbox.last().second.causes)
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single().status)
    }

    @Test
    fun `Anlage und Änderung eines Pfadendes erfordern den Relationsleser`() {
        val local = RecalculationScheduler(managerStand(), jobs, clock)
        val source = ObjectInstance(a, UUID(0, 33), "identity", "", 1, names("Ada", "Lovelace"))
        val updated = source.copy(version = 2, properties = names("Augusta", "Lovelace"))
        val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            val creationFailure = assertThrows<BlfException> { local.schedule(tx, a, null, source, causes) }
            val updateFailure = assertThrows<BlfException> { local.schedule(tx, a, source, updated, causes) }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, creationFailure.code)
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, updateFailure.code)
        }
        assertEquals(0, jobsOf(a).size)
    }

    @Test
    fun `Rückwärtssuche liest im Mandanten und bindet offene Urheber am geänderten Endwert`() {
        val roots = listOf(UUID(0, 39), UUID(0, 40))
        val end = UUID(0, 41)
        val event = UUID(0, 42)
        val edges = roots.mapIndexed { index, root ->
            RelationInstance(a, UUID(0, 43L + index), "manager", root, end, 1)
        }
        val relations = object : RelationStore by UnusedRelations {
            override fun byTarget(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
            ): List<RelationInstance> {
                assertEquals(a, tenantId)
                assertEquals("manager", relationTypeId)
                assertEquals(end, targetId)
                assertNull(after)
                return edges
            }
        }
        val open = mutableListOf<OpenInputCause>()
        val attachments = mutableListOf<List<UUID>>()
        val trackedJobs = object : RecalculationStore by jobs {
            override fun addOpenCause(tx: Transaction, tenantId: TenantId, cause: OpenInputCause) {
                assertEquals(a, tenantId)
                open += cause
            }

            override fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>) {
                assertEquals(a, tenantId)
                assertEquals(event, changeId)
                assertEquals(1, open.size)
                attachments += jobIds
            }
        }
        val local = RecalculationScheduler(managerStand(), trackedJobs, clock, trackOpenInputs = true, relations = relations)
        val before = ObjectInstance(a, end, "identity", "", 1, names("Ada", "Lovelace"))
        val after = before.copy(version = 2, properties = names("Augusta", "Byron"))
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "admin")))
        val scheduled = unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            local.schedule(tx, a, before, after, causes, eventId = event)
        }
        assertEquals(roots.size, scheduled.size)
        assertEquals(roots.toSet(), scheduled.map { it.objectId }.toSet())
        assertTrue(scheduled.all { it.causes == causes })
        assertEquals(scheduled.toSet(), jobsOf(a).toSet())
        val jobIds = scheduled.map { it.jobId }
        assertEquals(roots.size, jobIds.toSet().size)
        assertEquals(
            listOf(OpenInputCause(
                tenantId = a, changeId = event, objectId = end, attributeId = "given_name",
                relationTypeId = null, targetId = null, causeId = end, causeVersion = 2,
                eventId = event, causes = causes, jobs = null,
            )),
            open,
        )
        assertEquals(listOf(jobIds.sorted()), attachments.map { it.sorted() })
    }

    private fun managerStand(): RuleStands {
        val snapshot = checkNotNull(catalog.snapshot("identity")).copy(
            relationDefinitions = listOf(RelationDefinition("manager", "identity", 0, 1)),
        )
        val withPaths = StubCatalog(listOf(snapshot)).apply {
            activate(a, """
                {"formatVersion":"1","packageId":"pfad","version":"1","schemaRefs":["identity"],"rules":[
                  {"ruleId":"managername","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                    "attributeId":"display_name","value":{"op":"attr","source":"resource","name":"given_name",
                      "path":["manager"]}}}
                ]}
            """.trimIndent())
        }
        return RuleStands(withPaths, ProcessDeclarations(emptyList()))
    }

    @Test
    fun `rechtewirksamer Schreibwert mit transitivem Pfad bleibt ohne gebundene Urheber unverändert`() {
        val snapshot = checkNotNull(catalog.snapshot("identity")).copy(
            relationDefinitions = listOf(RelationDefinition("manager", "identity", 0, 1)),
        )
        val withPaths = StubCatalog(listOf(snapshot)).apply {
            activate(a, """
                {"formatVersion":"1","packageId":"pfad","version":"1","schemaRefs":["identity"],"rules":[
                  {"ruleId":"managername","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                    "attributeId":"search_name","value":{"op":"attr","source":"resource","name":"given_name",
                      "path":["manager"]}}}
                ]}
            """.trimIndent())
            activate(a, """
                {"formatVersion":"1","packageId":"anzeige","version":"1","schemaRefs":["identity"],"rules":[
                  {"ruleId":"anzeige","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                    "attributeId":"display_name","value":{"op":"attr","source":"resource","name":"search_name"}}}
                ]}
            """.trimIndent())
        }
        val source = create()
        val row = stored(source)
        val storedInput = row.copy(properties = row.properties + ("search_name" to TypedValue.Text("aus einem Pfad")))
        val job = RecalculationJob(
            a, UUID(0, 99), source.objectId, "identity", RuleVersion("anzeige", "1"), source.objectId, 1,
            CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), RecalculationStatus.PENDING, 0, now, 0, null,
        )
        unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            assertTrue(objects.update(tx, a, storedInput, row.version))
            jobs.insert(tx, a, job)
        }
        val rights = RecalculationRightsSource { _, _ ->
            RecalculationRights(ModelRecalculationRights(ModelStand("policy", "1", 1),
                mapOf("identity" to setOf("display_name"))), emptyMap())
        }
        val worker = RecalculationRunner(
            unitOfWork, InMemoryTenants(tenantStates), jobs, objects,
            RuleStands(withPaths, ProcessDeclarations(emptyList())), component, clock, SharedCounter, rights,
        )
        assertEquals(JobOutcome.RETRY, worker.process(checkNotNull(worker.claim(a)).single()))
        assertEquals(storedInput, stored(source))
        assertEquals(RecalculationStatus.PENDING, jobsOf(a).single().status)
    }

    @Test
    fun `allein die Aenderung eines gelesenen Attributs rechnet neu`() {
        catalog.activate(a, anzeige)
        val created = create()
        runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
        update(created, 2, mapOf("email" to TypedValue.Text("ada@example.org")))
        assertEquals(1, jobsOf(a).size)
        update(created, 3, mapOf("family_name" to TypedValue.Text("Byron")))
        assertEquals(4L, jobsOf(a).single { it.status == RecalculationStatus.PENDING }.causeVersion)
        runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
        assertEquals(TypedValue.Text("Ada Byron"), stored(created).properties["display_name"])
        assertEquals(5L, stored(created).version)
        assertEquals(2, jobsOf(a).size)
    }

    @Test
    fun `dieselbe Ursache legt keinen zweiten Auftrag an, eine zweite Verarbeitung aendert nichts`() {
        catalog.activate(a, anzeige)
        val created = create()
        val after = stored(created)
        val again = unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            scheduler.schedule(tx, a, null, after, CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("PRINCIPAL", "x"))))
        }
        assertEquals(emptyList<Any>(), again)
        assertEquals(1, jobsOf(a).size)

        runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
        val redelivered = jobsOf(a).single().copy(jobId = UUID.randomUUID(), causeVersion = 2, status = RecalculationStatus.PENDING)
        state.jobs[a to redelivered.jobId] = redelivered
        assertEquals(1, runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)).processed)
        assertEquals(2L, stored(created).version)
        assertEquals(1, writeBacks().size)
    }

    @Test
    fun `nach Ablauf der Lease verarbeitet ein zweiter Laeufer, der erste verwirft sein Ergebnis`() {
        catalog.activate(a, anzeige)
        val created = create()
        val first = runner()
        val second = runner()
        val taken = first.claim(a)!!.single()
        assertEquals(emptyList<Any>(), second.claim(a))

        now = now.plusSeconds(31)
        assertEquals(1, second.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)).processed)
        assertEquals(JobOutcome.DISCARDED, first.process(taken))

        assertEquals(2L, stored(created).version)
        assertEquals(1, writeBacks().size)
        val job = jobsOf(a).single()
        assertEquals(listOf(RecalculationStatus.COMPLETED, 2, 2L), listOf(job.status, job.attempts, job.leaseVersion))
    }

    @Test
    fun `wer die Lease verloren hat, schreibt nicht zurueck, auch wenn der neue Halter noch nicht verarbeitet hat`() {
        catalog.activate(a, anzeige)
        val created = create()
        val first = runner()
        val second = runner()
        val stale = first.claim(a)!!.single()
        now = now.plusSeconds(31)
        val current = second.claim(a)!!.single()

        assertEquals(JobOutcome.DISCARDED, first.process(stale))
        assertEquals(1L, stored(created).version)
        assertEquals(JobOutcome.COMPLETED, second.process(current))
        assertEquals(2L, stored(created).version)
        assertEquals(1, writeBacks().size)
    }

    @Test
    fun `ein Fehler setzt den Auftrag mit Backoff zurueck, nach den Hoechstversuchen in Quarantaene`() {
        catalog.activate(a, anzeige)
        create()
        catalog.active.clear()
        val runner = runner(maxAttempts = 2)
        runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
        val retried = jobsOf(a).single()
        assertEquals(listOf(RecalculationStatus.PENDING, 1), listOf(retried.status, retried.attempts))
        assertTrue(retried.nextRunAt.isAfter(now))
        assertNull(retried.leaseUntil)
        assertEquals(WorkResult(0, more = false), runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)))

        now = now.plusSeconds(301)
        runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
        assertEquals(listOf(RecalculationStatus.QUARANTINED, 2), jobsOf(a).single().let { listOf(it.status, it.attempts) })
        now = now.plusSeconds(301)
        assertEquals(WorkResult(0, more = false), runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)))
    }

    @Test
    fun `Backoff nach PROVISIONING_BACKOFF mit Jitter und Hoechstwartezeit`() {
        val runner = runner()
        (1..12).forEach { attempt ->
            val base = minOf(2_000.0 * Math.pow(2.0, attempt - 1.0), 300_000.0)
            val millis = runner.backoff(attempt).toMillis()
            assertTrue(millis >= (base * 0.8).toLong() - 1 && millis <= minOf((base * 1.2).toLong(), 300_000), "$attempt: $millis")
        }
    }

    @Test
    fun `Auftraege gehoeren dem Mandanten der Ursache, ein ruhender Mandant verarbeitet nichts`() {
        catalog.activate(a, anzeige)
        create(b)
        assertEquals(0, jobsOf(b).size)
        catalog.activate(b, anzeige)
        val ofB = create(b, commandId = "c-2")
        create(a)
        tenantStates[b] = TenantState.SUSPENDED
        assertEquals(WorkResult(1, more = false), runner().runDue(BackgroundWork.RECALCULATION, WorkScope.AllTenants))
        assertEquals(RecalculationStatus.PENDING, jobsOf(b).single().status)
        assertEquals(WorkResult(0, more = false), runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(b)))
        tenantStates[b] = TenantState.ACTIVE
        assertEquals(1, runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(b)).processed)
        assertEquals(TypedValue.Text("Ada Lovelace"), stored(ofB, b).properties["display_name"])
        assertEquals(setOf(a, b), state.audit.filter { it.rulePackageId != null }.map { it.tenantId }.toSet())
    }

    @Test
    fun `der Lauf ueber alle Mandanten fragt allein die aktiven`() {
        val tenants = InMemoryTenants(tenantStates)
        RecalculationRunner(
            unitOfWork, tenants, jobs, objects, stands, component, clock, SharedCounter, noRights,
            leaseDuration = Duration.ofSeconds(30), random = Random(7),
        ).runDue(BackgroundWork.RECALCULATION, WorkScope.AllTenants)

        assertEquals(listOf<TenantState?>(TenantState.ACTIVE), tenants.listed)
    }

    @Test
    fun `ein Command, das ein berechnetes Attribut nennt, weist mit Audit ab`() {
        val error = assertThrows<BlfException> {
            component.create(
                context(a),
                ObjectCreation("c-1", "identity", names("A", "B") + mapOf("display_name" to TypedValue.Text("X"))),
            )
        }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, error.code)
        assertEquals(listOf("REJECTED"), state.audit.map { it.outcome })
        assertEquals(0, state.objects.size)
    }

    @Test
    fun `jede fremde Arbeit ist fuer die Umsetzung der Neuberechnung SCHEMA_VALIDATION_FAILED`() {
        val worker = runner()
        BackgroundWork.entries.filter { it != BackgroundWork.RECALCULATION }.forEach { work ->
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED,
                assertThrows<BlfException> { worker.runDue(work, WorkScope.Tenant(a)) }.code, work.name)
        }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED,
            assertThrows<BlfException> { worker.runDue(BackgroundWork.RECALCULATION, WorkScope.Installation) }.code)
        assertEquals(0, unitOfWork.attempts)
        assertEquals(ErrorCode.TENANT_UNKNOWN,
            assertThrows<BlfException> { worker.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(TenantId("x"))) }.code)
    }

    @Test
    fun `falscher Digest verwirft die Mutation und erfasst den Stand mit der Korrelationskennung`() {
        val stand = catalog.activate(a, anzeige)
        damageCanonical()
        val caller = context(a)
        val command = ObjectCreation("c-1", "identity", names("Ada", "Lovelace"))
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
            assertThrows<BlfException> { component.create(caller, command) }.code)

        assertTrue(state.objects.isEmpty() && state.outbox.isEmpty() && state.commands.isEmpty())
        assertLoadRejection(stand, caller.correlationId)
    }

    @Test
    fun `Neuberechnung mit falschem Digest belaesst den Wert und erfasst den fehlgeschlagenen Stand`() {
        val stand = catalog.activate(a, anzeige)
        val created = create()
        damageCanonical()
        val worker = runner(ruleStands = RuleStands(catalog, ProcessDeclarations(emptyList())))
        val job = checkNotNull(worker.claim(a)).single()

        assertEquals(JobOutcome.RETRY, worker.process(job))
        assertEquals(1L, stored(created).version)
        assertEquals(RecalculationStatus.PENDING, jobsOf(a).single().status)
        assertLoadRejection(stand, job.jobId.toString())
    }

    @Test
    fun `abgelaufene letzte Lease holt das Ladeaudit mit dem Quarantaenestatus atomar nach`() {
        val stand = catalog.activate(a, anzeige)
        val created = create()
        damageCanonical()
        val noAudit = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        val worker = runner(maxAttempts = 1, ruleStands = RuleStands(catalog, ProcessDeclarations(emptyList())))
        val taken = checkNotNull(worker.claim(a)).single()
        val before = state.outbox.toList()
        audit.failWith = noAudit

        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(taken, jobsOf(a).single())
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })

        now = now.plusSeconds(31)
        val recovery = runner(maxAttempts = 1, ruleStands = RuleStands(catalog, ProcessDeclarations(emptyList())))
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { recovery.claim(a) }.code)
        assertEquals(taken, jobsOf(a).single())
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })

        audit.failWith = null
        assertEquals(emptyList<RecalculationJob>(), recovery.claim(a))
        assertEquals(taken.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null), jobsOf(a).single())
        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(emptyList<RecalculationJob>(), recovery.claim(a))
        assertLoadRejection(stand, taken.jobId.toString())
        assertEquals(1L, stored(created).version)
        assertEquals(before, state.outbox)
    }

    @Test
    fun `abgelaufene letzte Lease wiederholt ein Modell-Ladeaudit ohne Verbrauch des Versuchs`() {
        catalog.activate(a, anzeige)
        val created = create()
        val model = RuleStand("berechtigungen", "2.0.0", "sha256:" + "a".repeat(64), 9)
        val rejected = RejectedModelLoad(
            RejectedStand(model.packageId, model.version, model.digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
        )
        val unavailable = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        var readFailure: RuntimeException? = rejected
        val rights = RecalculationRightsSource { tx, tenant ->
            readFailure?.let { throw it }
            noRights.current(tx, tenant)
        }
        val worker = runner(maxAttempts = 1, rights = rights)
        val taken = requireNotNull(worker.claim(a)).single()
        val before = state.outbox.toList()
        audit.failWith = unavailable
        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(taken, jobsOf(a).single())

        now = now.plusSeconds(31)
        val recovery = runner(maxAttempts = 1, rights = rights)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { recovery.claim(a) }.code)
        assertEquals(taken, jobsOf(a).single())
        audit.failWith = null
        readFailure = unavailable
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { recovery.claim(a) }.code)
        assertEquals(taken, jobsOf(a).single())
        readFailure = BlfException(ErrorCode.POLICY_UNAVAILABLE)
        assertEquals(emptyList<RecalculationJob>(), recovery.claim(a))
        assertEquals(taken, jobsOf(a).single())
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })

        readFailure = rejected
        assertEquals(emptyList<RecalculationJob>(), recovery.claim(a))
        val retry = jobsOf(a).single()
        assertEquals(RecalculationStatus.PENDING, retry.status)
        assertEquals(taken.leaseVersion, retry.leaseVersion)
        assertEquals(0, retry.attempts)
        assertTrue(retry.nextRunAt.isAfter(now))
        assertNull(retry.leaseUntil)
        assertEquals(1L, stored(created).version)
        assertEquals(before, state.outbox)
        assertLoadRejection(model, taken.jobId.toString())

        now = retry.nextRunAt
        readFailure = null
        assertEquals(WorkResult(1, more = false), recovery.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)))
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single().status)
        assertEquals(2L, stored(created).version)
        assertLoadRejection(model, taken.jobId.toString())
    }

    @Test
    fun `abgelaufene letzte Lease belastet das Versuchsbudget auch beim Laeuferabsturz`() {
        catalog.activate(a, anzeige)
        val created = create()
        val worker = runner(maxAttempts = 1)
        val taken = checkNotNull(worker.claim(a)).single()

        now = now.plusSeconds(31)
        assertEquals(emptyList<RecalculationJob>(), runner(maxAttempts = 1).claim(a))
        assertEquals(taken.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null), jobsOf(a).single())
        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(1L, stored(created).version)
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })
    }

    private fun damageCanonical() {
        val active = catalog.active.getValue(a)
        active[0] = active[0].copy(canonical = active[0].canonical.replace("\" \"", "\"-\""))
    }

    private fun assertLoadRejection(stand: RuleStand, correlationId: String) {
        val event = state.audit.filter { it.action == "RULE_PACKAGE_CHANGE" }.single()
        assertEquals("REJECTED", event.outcome)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, event.reasonCode)
        assertEquals("system" to "catalog", event.actor.issuer to event.actor.principalId)
        assertEquals(stand.packageId, event.objectRef.id)
        assertEquals(correlationId, event.correlationId)
        val approval = checkNotNull(event.ruleApproval)
        assertEquals(RuleApprovalTransition.LOADED, approval.transition)
        assertEquals(stand.version to stand.digest, approval.version to approval.digest)
        assertNull(approval.author)
        assertNull(approval.approver)
    }

    @Test
    fun `Auswertung - fehlende Werte, coalesce und trim nach White_Space`() {
        val resource = io.github.pt9912.openiam.blf.api.ObjectInstance(
            a, UUID.randomUUID(), "identity", "", 1, mapOf("given_name" to TypedValue.Text("  Ada ")),
        )
        val missing = Expr.Call("concat", listOf(Expr.Attr("given_name"), Expr.Attr("family_name")))
        assertNull(Evaluator.evaluate(missing, resource))
        val fallback = Expr.Call(
            "coalesce",
            listOf(Expr.Attr("family_name"), Expr.Literal(AttributeType.TEXT, TypedValue.Text("-"))),
        )
        assertEquals(TypedValue.Text("-"), Evaluator.evaluate(fallback, resource))
        assertEquals(TypedValue.Text("Ada"), Evaluator.evaluate(Expr.Call("trim", listOf(Expr.Attr("given_name"))), resource))
        assertEquals(TypedValue.Bool(true), Evaluator.evaluate(Expr.Call("isNull", listOf(Expr.Attr("family_name"))), resource))
    }

    @Test
    fun `nach der Sperre des Mandanten schreibt ein uebernommener Auftrag nicht zurueck und bleibt unveraendert`() {
        catalog.activate(a, anzeige)
        val created = create()
        val runner = runner()
        val taken = runner.claim(a)!!.single()
        tenantStates[a] = TenantState.SUSPENDED
        assertEquals(JobOutcome.RESTING, runner.process(taken))
        assertEquals(1L, stored(created).version)
        assertEquals(taken, jobsOf(a).single())
        tenantStates[a] = TenantState.ACTIVE
        assertEquals(JobOutcome.COMPLETED, runner.process(taken))
        assertEquals(2L, stored(created).version)
    }

    @Test
    fun `wird der Mandant waehrend der Verarbeitung gesperrt, laesst auch der Fehlerpfad den Auftrag unveraendert`() {
        catalog.activate(a, anzeige)
        create()
        catalog.active.clear()
        var finds = 0
        val runner = runner { tenant -> if (tenant == a && ++finds == 2) tenantStates[a] = TenantState.SUSPENDED }
        val taken = runner.claim(a)!!.single()
        assertEquals(JobOutcome.RESTING, runner.process(taken))
        assertEquals(taken, jobsOf(a).single())
    }

    @Test
    fun `der neue Modellstand aendert den Sperrmodus und dieselben Werte erhoehen nicht erneut`() {
        catalog.activate(a, anzeige)
        val created = create()
        val modes = mutableListOf<CounterMode>()
        val counter = observedRights(modes)
        val model = ModelRecalculationRights(ModelStand("policy", "2", 2), mapOf("identity" to setOf("display_name")))
        var reads = 0
        val rights = RecalculationRightsSource { _, _ -> RecalculationRights(model.takeIf { ++reads > 1 }, emptyMap()) }
        val runner = runner(rights = rights, counter = counter)
        val taken = runner.claim(a)!!.single()
        assertEquals(JobOutcome.COMPLETED, runner.process(taken))
        assertEquals(listOf(CounterMode.SHARED, CounterMode.SHARED, CounterMode.ADVANCE), modes)
        assertEquals(4, reads)
        assertEquals(2L, stored(created).version)

        val repeated = jobsOf(a).single().copy(jobId = UUID.randomUUID(), causeVersion = 2, status = RecalculationStatus.PENDING)
        state.jobs[a to repeated.jobId] = repeated
        assertEquals(JobOutcome.COMPLETED, runner.process(runner.claim(a)!!.single()))
        assertEquals(listOf(CounterMode.SHARED, CounterMode.SHARED), modes.takeLast(2))
        assertEquals(2L, stored(created).version)
    }

    @Test
    fun `eine Zielabbildung macht die transitive Eingabe einer Berechnung relevant`() {
        val chained = """
            {"formatVersion": "1", "packageId": "kette", "version": "1.0.0", "schemaRefs": ["identity"],
             "rules": [
               {"ruleId": "anzeige", "typeId": "identity", "effect": {"kind": "SET_CALCULATED_ATTRIBUTE",
                "attributeId": "display_name", "value": {"op": "attr", "source": "resource", "name": "given_name"}}},
               {"ruleId": "suche", "typeId": "identity", "effect": {"kind": "SET_CALCULATED_ATTRIBUTE",
                "attributeId": "search_name", "value": {"op": "attr", "source": "resource", "name": "display_name"}}}
             ]}
        """.trimIndent()
        catalog.activate(a, chained)
        val created = create()
        val modes = mutableListOf<CounterMode>()
        val target = TargetRecalculationRights(3, mapOf("identity" to setOf("search_name")))
        val rights = RecalculationRightsSource { _, _ -> RecalculationRights(null, mapOf("directory" to target)) }
        val runner = runner(rights = rights, counter = observedRights(modes))
        assertEquals(JobOutcome.COMPLETED, runner.process(runner.claim(a)!!.single()))
        assertEquals(listOf(CounterMode.SHARED, CounterMode.ADVANCE), modes)
        assertEquals(TypedValue.Text("Ada"), stored(created).properties["display_name"])
        assertNull(stored(created).properties["search_name"])
    }

    @Test
    fun `eine wiederverwendete Zielmappe erlaubt keinen Abschluss mit dem alten Abbildungsstand`() {
        catalog.activate(a, anzeige)
        val created = create()
        val modes = mutableListOf<CounterMode>()
        val targets = mutableMapOf("directory" to TargetRecalculationRights(1, emptyMap()))
        var reads = 0
        val rights = RecalculationRightsSource { _, _ ->
            if (++reads == 2) {
                targets["directory"] = TargetRecalculationRights(2, mapOf("identity" to setOf("display_name")))
            }
            RecalculationRights(null, targets)
        }
        val runner = runner(rights = rights, counter = observedRights(modes))
        assertEquals(JobOutcome.COMPLETED, runner.process(runner.claim(a)!!.single()))
        assertEquals(listOf(CounterMode.SHARED, CounterMode.SHARED, CounterMode.ADVANCE), modes)
        assertEquals(4, reads)
        assertEquals(2L, stored(created).version)
    }

    @Test
    fun `der Snapshot besitzt die verschachtelten Attributmengen des Modells und des Ziels`() {
        val modelAttributes = mutableSetOf("given_name")
        val targetAttributes = mutableSetOf("family_name")
        val model = ModelRecalculationRights(ModelStand("policy", "1", 1), mapOf("identity" to modelAttributes))
        val target = TargetRecalculationRights(1, mapOf("identity" to targetAttributes))
        val snapshot = RecalculationRights(model, mapOf("directory" to target)).snapshot()

        modelAttributes += "display_name"
        targetAttributes.clear()

        assertEquals(setOf("given_name"), snapshot.model?.attributesByType?.get("identity"))
        assertEquals(setOf("family_name"), snapshot.targets.getValue("directory").attributesByType["identity"])
    }

    @Test
    fun `Policyfehler am letzten zulaessigen Versuch erhalten den Zaehler und erlauben die Wiederholung`() {
        catalog.activate(a, anzeige)
        val created = create()
        val modes = mutableListOf<CounterMode>()
        val pending = jobsOf(a).single().copy(attempts = 2)
        state.jobs[a to pending.jobId] = pending
        var failure: ErrorCode? = null
        val rights = RecalculationRightsSource { tx, tenant ->
            failure?.let { throw BlfException(it) }
            noRights.current(tx, tenant)
        }
        val runner = runner(maxAttempts = 3, rights = rights, counter = observedRights(modes))
        for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            failure = code
            val taken = runner.claim(a)!!.single()
            assertEquals(3, taken.attempts)
            assertEquals(JobOutcome.RETRY, runner.process(taken))
            val retry = jobsOf(a).single()
            assertEquals(RecalculationStatus.PENDING, retry.status)
            assertEquals(2, retry.attempts)
            assertEquals(taken.leaseVersion, retry.leaseVersion)
            assertNull(retry.leaseUntil)
            assertTrue(retry.nextRunAt > now)
            assertEquals(1L, stored(created).version)
            now = retry.nextRunAt
        }
        failure = null
        assertEquals(JobOutcome.COMPLETED, runner.process(runner.claim(a)!!.single()))
        assertEquals(3, jobsOf(a).single().attempts)
        assertEquals(List(6) { CounterMode.SHARED }, modes)
        assertEquals(2L, stored(created).version)
    }

    @Test
    fun `bei entferntem Objekt schliesst der Worker den Auftrag unter geteilter Sperre ab`() {
        catalog.activate(a, anzeige)
        val created = create()
        val modes = mutableListOf<CounterMode>()
        val rights = RecalculationRightsSource { _, _ -> error("kein Attribut wird zurückgeschrieben") }
        val runner = runner(rights = rights, counter = observedRights(modes))
        val taken = runner.claim(a)!!.single()
        state.objects.remove(Triple(a, "identity", created.objectId))
        assertEquals(JobOutcome.COMPLETED, runner.process(taken))
        assertEquals(listOf(CounterMode.SHARED, CounterMode.SHARED), modes)
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single().status)
    }

    private fun observedRights(modes: MutableList<CounterMode>) = object : CounterStore by SharedCounter {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
            check(counter == CounterKey.Rights)
            modes += mode
            return 0
        }
    }

    @Test
    fun `bei CONFLICT laufen Uebernahme und Verarbeitung erneut, ohne einen Versuch zu verbrauchen`() {
        catalog.activate(a, anzeige)
        val created = create()
        val runner = runner()
        unitOfWork.conflictsBeforeSuccess = ObjectComponent.TRANSACTION_MAX_ATTEMPTS - 1
        val taken = runner.claim(a)!!.single()
        unitOfWork.conflictsBeforeSuccess = ObjectComponent.TRANSACTION_MAX_ATTEMPTS - 1
        assertEquals(JobOutcome.COMPLETED, runner.process(taken))
        assertEquals(listOf(RecalculationStatus.COMPLETED, 1), jobsOf(a).single().let { listOf(it.status, it.attempts) })
        assertEquals(2L, stored(created).version)
    }

    @Test
    fun `nach TRANSACTION_MAX_ATTEMPTS Konflikten gilt der Versuch als gescheitert`() {
        catalog.activate(a, anzeige)
        create()
        val runner = runner()
        val taken = runner.claim(a)!!.single()
        unitOfWork.conflictsBeforeSuccess = ObjectComponent.TRANSACTION_MAX_ATTEMPTS
        assertEquals(JobOutcome.RETRY, runner.process(taken))
        assertEquals(RecalculationStatus.PENDING, jobsOf(a).single().status)
    }

    @Test
    fun `wer die Lease verloren hat, setzt auch im Fehlerpfad den Auftrag des neuen Halters nicht zurueck`() {
        catalog.activate(a, anzeige)
        create()
        val first = runner()
        val second = runner()
        val stale = first.claim(a)!!.single()
        now = now.plusSeconds(31)
        val current = second.claim(a)!!.single()
        catalog.active.clear()
        assertEquals(JobOutcome.DISCARDED, first.process(stale))
        assertEquals(current, jobsOf(a).single())
    }

    @Test
    fun `Worker und Laeufer weisen Grundeinstellungen ausserhalb ihres Bereichs beim Bau ab`() {
        val port = io.github.pt9912.openiam.blf.api.BackgroundWorkPort { _, _ -> WorkResult(0, more = false) }
        listOf(Duration.ZERO, Duration.ofMillis(-1)).forEach { wait ->
            assertThrows<IllegalArgumentException> { RecalculationWorker(port, idleWait = wait) }
        }
        assertThrows<IllegalArgumentException> { RecalculationWorker(port, threads = 0) }
        assertThrows<IllegalArgumentException> {
            RecalculationRunner(
                unitOfWork, InMemoryTenants(tenantStates), jobs, objects, stands, component, clock,
                SharedCounter, noRights, claimSize = 0,
            )
        }
        RecalculationWorker(port, threads = 1, idleWait = Duration.ofMillis(1)).close()
    }
}
