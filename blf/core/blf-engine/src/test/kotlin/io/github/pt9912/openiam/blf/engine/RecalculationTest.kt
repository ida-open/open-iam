package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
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
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.model.Expr
import java.time.Duration
import java.util.UUID
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class RecalculationTest : RecalculationFixture() {
    private fun update(id: ObjectWriteResult, version: Long, values: Map<String, TypedValue?>) =
        component.update(context(a), ObjectUpdate("u-$version", "identity", id.objectId, version, values))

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

    /** @spec SPEC-030 Die abgelehnte Anlage hinterlässt bei einem inkompatiblen aktiven Regelstand keine Mutation. */
    @Test
    fun `Anlage nach Typwechsel lehnt den aktiven Regelstand ab`() {
        catalog.activate(a, anzeige)
        val created = create(commandId = "vor-typstandwechsel")
        assertEquals(created.objectId, jobsOf(a).single().objectId)
        val published = catalog.active.getValue(a).single()

        val original = checkNotNull(catalog.snapshot("identity"))
        val changed = original.copy(propertyDefinitions = original.propertyDefinitions.map { property ->
            if (property.attributeId == "display_name") property.copy(dataType = DataType.BOOLEAN) else property
        }.sortedBy { it.attributeId })
        val restartedCatalog = StubCatalog(listOf(changed)).apply {
            active[a] = mutableListOf(published)
        }
        val restartedStands = RuleStands(restartedCatalog, ProcessDeclarations(emptyList()))
        val restartedComponent = ObjectComponent(
            unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state), audit,
            restartedCatalog, emptyList(), clock, recalculation = RecalculationScheduler(restartedStands, jobs, clock),
            ledger = InMemoryLedger(state), counters = SharedCounter,
        )
        val before = state.snapshot()

        val failure = assertThrows<BlfException> {
            restartedComponent.create(
                context(a), ObjectCreation("nach-typstandwechsel", "identity", names("Grace", "Hopper")),
            )
        }
        assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
        assertTrue(failure.message.orEmpty().contains("Typ passt nicht zum Attribut"))
        assertEquals(before.objects, state.objects)
        assertEquals(before.history, state.history)
        assertEquals(before.outbox, state.outbox)
        assertEquals(before.commands, state.commands)
        assertEquals(before.jobs, state.jobs)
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

    /**
     * Beim Nachholen folgt die Anlage dem Relationspfad, der seit dem Festschreiben der Anlage hinzugekommen ist.
     *
     * @spec LH-FA-03.a Nr. 2, Nr. 3 und Nr. 5 b)
     */
    @Test
    fun `Nachgeholte Anlage plant den Auftrag für die erreichte Wurzel`() {
        val root = ObjectInstance(a, UUID(0, 60), "identity", "", 1, names("Grace", "Hopper"))
        val created = ObjectInstance(a, UUID(0, 61), "identity", "", 1, names("Ada", "Lovelace"))
        state.objects[Triple(a, root.typeId, root.id)] = root
        state.objects[Triple(a, created.typeId, created.id)] = created
        val edge = RelationInstance(a, UUID(0, 62), "manager", root.id, created.id, 1)
        val links = object : RelationStore by UnusedRelations {
            override fun byTarget(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
            ): List<RelationInstance> {
                requireOwnTenant(tx, tenantId)
                return listOf(edge).filter {
                    it.tenantId == tenantId && it.relationTypeId == relationTypeId && it.targetId == targetId
                }
            }
        }
        val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val event = UUID(0, 63)
        val input = OpenInputCause(
            a, event, created.id, null, null, null, created.id, created.version, event, causes, null,
        )
        val attached = mutableListOf<UUID>()
        val inputs = object : RecalculationStore by jobs {
            override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> {
                requireOwnTenant(tx, tenantId)
                return listOf(input, input.copy(attributeId = "given_name")).filter {
                    it.tenantId == tenantId && it.objectId in objectIds
                }
            }

            override fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>) {
                requireOwnTenant(tx, tenantId)
                assertEquals(event, changeId)
                attached += jobIds
            }
        }
        val local = RecalculationScheduler(managerStand(), inputs, clock, relations = links, brokerScheduling = true)
        assertTrue(unitOfWork.execute(TransactionScope.Tenant(a)) { tx ->
            local.catchUp(tx, a, input, objects, created.typeId)
        })

        val rootJob = jobsOf(a).single { it.objectId == root.id }
        assertEquals(created.id, rootJob.causeId)
        assertEquals(created.version, rootJob.causeVersion)
        assertTrue(rootJob.jobId in attached)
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

    /** @spec SPEC-213 · produktive Lease von 300 Sekunden, Übernahme am Termin und verworfenes altes Ergebnis */
    @Test
    fun `nach Ablauf der Lease verarbeitet ein zweiter Laeufer, der erste verwirft sein Ergebnis`() {
        catalog.activate(a, anzeige)
        val created = create()
        val first = runnerWithDefaults()
        val second = runnerWithDefaults()
        val deadline = now.plusSeconds(300)
        val taken = first.claim(a)!!.single()
        assertEquals(deadline, taken.leaseUntil)
        assertEquals(taken, jobsOf(a).single())
        assertEquals(emptyList<RecalculationJob>(), second.claim(a))

        now = deadline.minusNanos(1)
        assertEquals(emptyList<RecalculationJob>(), second.claim(a))
        assertEquals(taken, jobsOf(a).single())

        now = deadline
        val current = second.claim(a)!!.single()
        assertEquals(taken.jobId, current.jobId)
        assertEquals(taken.leaseVersion + 1, current.leaseVersion)
        assertEquals(now.plusSeconds(300), current.leaseUntil)
        assertEquals(JobOutcome.COMPLETED, second.process(current))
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

    /** @spec SPEC-213 · sieben fällige Wiederholungen mit Backoff, achter Versuch in Quarantäne */
    @Test
    fun `der Standard stellt siebenmal zurück und beendet den achten Versuch in Quarantäne`() {
        catalog.activate(a, anzeige)
        create()
        catalog.active.clear()
        val worker = runnerWithDefaults(random = fixedJitter(0.75))
        val scope = WorkScope.Tenant(a)
        val waits = listOf(2_200L, 4_400L, 8_800L, 17_600L, 35_200L, 70_400L, 140_800L)

        waits.forEachIndexed { index, waitMillis ->
            assertEquals(WorkResult(1, more = false), worker.runDue(BackgroundWork.RECALCULATION, scope))
            val pending = jobsOf(a).single()
            assertEquals(RecalculationStatus.PENDING, pending.status)
            assertEquals(index + 1, pending.attempts)
            assertNull(pending.leaseUntil)
            assertEquals(now.plusMillis(waitMillis), pending.nextRunAt)

            now = pending.nextRunAt.minusNanos(1)
            assertEquals(WorkResult(0, more = false), worker.runDue(BackgroundWork.RECALCULATION, scope))
            assertEquals(pending, jobsOf(a).single())
            now = pending.nextRunAt
        }

        assertEquals(WorkResult(1, more = false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        val exhausted = jobsOf(a).single()
        assertEquals(RecalculationStatus.QUARANTINED, exhausted.status)
        assertEquals(8, exhausted.attempts)
        assertNull(exhausted.leaseUntil)
        now = now.plusSeconds(301)
        assertEquals(WorkResult(0, more = false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(exhausted, jobsOf(a).single())
    }

    /** @spec SPEC-213 · exponentieller Backoff, Jitter und Höchstwartezeit nach Jitter */
    @Test
    fun `Backoff nach PROVISIONING_BACKOFF mit Jitter und Hoechstwartezeit`() {
        val runner = runner()
        (1..12).forEach { attempt ->
            val base = minOf(2_000.0 * Math.pow(2.0, attempt - 1.0), 300_000.0)
            val millis = runner.backoff(attempt).toMillis()
            assertTrue(millis >= (base * 0.8).toLong() - 1 && millis <= minOf((base * 1.2).toLong(), 300_000), "$attempt: $millis")
        }
        assertEquals(Duration.ofMillis(1_800), runnerWithDefaults(random = fixedJitter(0.25)).backoff(1))
        assertEquals(Duration.ofSeconds(300), runnerWithDefaults(random = fixedJitter(0.75)).backoff(9))
    }

    private fun fixedJitter(fraction: Double): Random = object : Random() {
        override fun nextBits(bitCount: Int): Int = 0

        override fun nextDouble(): Double = fraction
    }

    /** @spec SPEC-213 · abgewiesener Lease-CAS bei Übernahme, Abschluss und Fehler verwirft die jeweilige Wirkung */
    @Test
    fun `abgewiesener Lease-CAS hinterlässt keine Teilwirkung`() {
        catalog.activate(a, anzeige)
        val created = create()
        val pending = jobsOf(a).single()
        val before = state.snapshot()
        val refusals = mutableListOf<Pair<RecalculationStatus, Long>>()
        var refusedStatus = RecalculationStatus.IN_PROGRESS
        val denyingStore = object : RecalculationStore by jobs {
            override fun update(
                tx: Transaction, tenantId: TenantId, job: RecalculationJob, expectedLeaseVersion: Long,
            ): Boolean {
                if (job.status != refusedStatus) return jobs.update(tx, tenantId, job, expectedLeaseVersion)
                assertEquals(TransactionScope.Tenant(a), tx.scope)
                assertEquals(a, tenantId)
                assertEquals(pending.jobId, job.jobId)
                refusals += job.status to expectedLeaseVersion
                if (job.status == RecalculationStatus.COMPLETED) {
                    assertEquals(2L, stored(created).version)
                    assertEquals(before.outbox.size + 1, state.outbox.size)
                }
                return false
            }
        }
        val worker = runnerWithDefaults(jobStore = denyingStore)

        assertEquals(emptyList<RecalculationJob>(), worker.claim(a))
        assertEquals(pending, jobsOf(a).single())

        refusedStatus = RecalculationStatus.COMPLETED
        val taken = worker.claim(a)!!.single()
        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(taken, jobsOf(a).single())

        refusedStatus = RecalculationStatus.PENDING
        catalog.active.clear()
        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(taken, jobsOf(a).single())

        assertEquals(
            listOf(
                RecalculationStatus.IN_PROGRESS to pending.leaseVersion,
                RecalculationStatus.COMPLETED to taken.leaseVersion,
                RecalculationStatus.PENDING to taken.leaseVersion,
            ),
            refusals,
        )
        assertEquals(before.objects, state.objects)
        assertEquals(before.history, state.history)
        assertEquals(before.outbox, state.outbox)
        assertEquals(before.audit, state.audit)
        assertEquals(before.sequences, state.sequences)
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
