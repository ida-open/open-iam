package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WaitingProcesses
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.EventProcessing
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.testing.memory.MemoryOutboxStore
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * `EVENT_PROCESSING` ohne Messaging-Adapter mit dem Prozesskern dahinter: Der Schreiber hängt die Zeile an und legt
 * Instanzen an ([commit]); wartende Instanzen setzt allein die Verarbeitung fort.
 */
internal class EventProcessingTest {
    private val emitting = Emitting()
    private val world = ProcessWorld(
        listOf(emitting), mapOf("melden" to "identityId"),
        listOf(EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false)),
    )
    private val outbox = MemoryOutboxStore(world.satz.database)

    /** Die Transaktionen, die `handledAt` gesetzt bzw. ein Ereignis festgehalten haben. */
    private val handledIn = mutableListOf<Transaction>()
    private val expectedIn = mutableListOf<Transaction>()
    private val observedOutbox = object : OutboxStore by outbox {
        override fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean =
            outbox.markHandled(tx, tenantId, eventId, handledAt).also { if (it) handledIn += tx }
    }
    private val observedRecords = object : RecordStore by world.satz.records {
        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
            world.satz.records.insertIfAbsent(tx, tenantId, table, record).also { if (it) expectedIn += tx }
    }
    private val kernel = world.kernel(records = observedRecords)
    private var ready = true

    init {
        emitting.publish = { tx, tenant, entry -> append(tx, tenant, entry) }
    }

    /** @spec SPEC-486 Nr. 1 b) und c) */
    @Test
    fun `EVENT_PROCESSING meldet den ausgefallenen Mandanten und erreicht die übrigen`() {
        val (first, second) = listOf("phase-a", "phase-b").map { world.tenant(it, ProcessWorld.WAITING) }
        val checks = TenantFailureChecks(first, second)
        checks.exercise(BackgroundWork.EVENT_PROCESSING, work(checks = checks))
    }

    /**
     * I1: Neben der wartenden Instanz steht eine vor ihrem Warteschritt; beide laufen durch dasselbe Ereignis weiter.
     *
     * @spec SPEC-492 Nr. 3 a) Verarbeitung nach dem Commit und `handledAt` in derselben Transaktion
     * @spec SPEC-492 Nr. 4 Urheber aus der Zeile
     * @spec SPEC-462 Nr. 6 a)
     */
    @Test
    fun `wartende und spaeter wartende Instanz laufen nach dem Commit je einmal weiter`() {
        val tenant = world.tenant("weiter", file("1", process("wartet", wait("warten")),
            process("spaeter", """{"stepId":"frist","type":"WAIT_FOR_TIMER","durationSeconds":"5"}""", wait("warten"))))
        val correlation = correlation()
        commit(tenant, world.event(UUID.randomUUID(), correlation, "CREATED"))
        val before = world.instances(tenant)
        assertEquals(2, before.size)
        commit(tenant, authored(world.event(UUID.randomUUID(), correlation, "UPDATED")))
        assertEquals(before, world.instances(tenant))
        assertEquals(emptyList<Record>(), world.expected(tenant))

        assertEquals(WorkResult(2, false), work().run(tenant))
        assertEquals(2, world.expected(tenant).size)
        assertEquals(emptyList<UUID>(), open(tenant))
        assertEquals(2, handledIn.size)
        handledIn.zip(expectedIn).forEach { (handled, expected) -> assertSame(handled, expected) }
        assertEquals(WorkResult(0, false), work().run(tenant))

        drain(tenant)
        assertEquals("COMPLETED", status(tenant, "wartet"))
        assertEquals("RUNNING", status(tenant, "spaeter"))
        world.offset = Duration.ofSeconds(5)
        drain(tenant)
        assertEquals("COMPLETED", status(tenant, "spaeter"))
        for (row in world.instances(tenant)) {
            val causes = CauseSetCodec.read((row.fields.getValue("causes") as TypedValue.Text).value)
            assertTrue(AUTHOR in causes.actors)
        }
    }

    /**
     * I3: Das Ereignis ohne wartende Instanz bleibt für eine spätere der Korrelation festgehalten; ohne Prozesskern
     * setzt die Arbeit allein `handledAt`.
     *
     * @spec SPEC-462 Nr. 6 c)
     * @spec SPEC-440 Nr. 6 h) Arbeit ohne Prozesskern
     */
    @Test
    fun `Ereignis ohne wartende Instanz bleibt fuer eine spaetere festgehalten`() {
        val tenant = world.tenant("vorher", ProcessWorld.WAITING)
        val correlation = correlation()
        commit(tenant, world.event(UUID.randomUUID(), correlation, "UPDATED"))
        assertEquals(WorkResult(1, false), work().run(tenant))
        assertEquals(1, world.expected(tenant).size)
        assertEquals(emptyList<Record>(), world.instances(tenant))

        commit(tenant, world.event(UUID.randomUUID(), correlation, "CREATED"))
        assertEquals(1, awaited(world.instances(tenant).single()).size)
        drain(tenant)
        assertEquals("COMPLETED", world.field(world.instances(tenant).single(), "status"))

        val bare = world.tenant("ohne-kern", ProcessWorld.WAITING)
        commit(bare, world.event(UUID.randomUUID(), correlation(), "UPDATED"))
        assertEquals(WorkResult(1, false), work(waiting = null).run(bare))
        assertEquals(emptyList<UUID>(), open(bare))
        assertEquals(emptyList<Record>(), world.expected(bare))
    }

    /**
     * I5: Im gesperrten und im zur Löschung vorgemerkten Mandanten bleibt die Zeile offen und wirkt nach der Rückkehr
     * genau einmal; ist sie mit `eraseTenant` der Outbox entfernt, bleibt sie ohne Wirkung.
     *
     * @spec SPEC-492 Nr. 5
     * @spec SPEC-486 Nr. 1
     * @spec SPEC-301 Nr. 5 b)
     */
    @Test
    fun `im ruhenden Mandanten bleibt die Zeile offen und wirkt nach der Rueckkehr einmal`() {
        val active = world.tenant("ruht-aktiv", ProcessWorld.WAITING)
        val resting = listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING).associateWith {
            world.tenant("ruht-${it.name.lowercase()}", ProcessWorld.WAITING)
        }
        for (tenant in resting.values + active) waitingWithEvent(tenant)
        resting.forEach { (state, tenant) -> setState(tenant, state) }
        val before = resting.values.associateWith { world.instances(it) }

        assertEquals(WorkResult(2, false), work().runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.AllTenants))
        for (tenant in resting.values) {
            assertEquals(WorkResult(0, false), work().run(tenant))
            assertEquals(2, open(tenant).size)
            assertEquals(before.getValue(tenant), world.instances(tenant))
            assertEquals(emptyList<Record>(), world.expected(tenant))
        }
        for (tenant in resting.values) {
            setState(tenant, TenantState.ACTIVE)
            assertEquals(WorkResult(2, false), work().run(tenant))
            assertEquals(1, awaited(world.instances(tenant).single()).size)
            assertEquals(WorkResult(0, false), work().run(tenant))
        }

        waitingWithEvent(active)
        setState(active, TenantState.DELETION_PENDING)
        world.satz.unit.execute(TransactionScope.Tenant(active)) { tx -> outbox.eraseTenant(tx, active, 100) }
        val expected = world.expected(active)
        assertEquals(WorkResult(0, false), work().run(active))
        assertEquals(emptyList<UUID>(), open(active))
        assertEquals(expected, world.expected(active))
        setState(active, TenantState.DELETED)
        assertEquals(ErrorCode.TENANT_UNKNOWN, assertThrows<BlfException> { work().run(active) }.code)
    }

    /**
     * I5: Wird der Mandant nach der Auswahl der Gruppe gesperrt, wirkt die Transaktion der Zeile nicht.
     *
     * @spec SPEC-492 Nr. 5
     */
    @Test
    fun `Sperre nach der Auswahl der Gruppe haelt die Zeile offen`() {
        val tenant = world.tenant("ruht-danach", ProcessWorld.WAITING)
        waitingWithEvent(tenant)
        var reads = 0
        val suspending = object : OutboxStore by observedOutbox {
            override fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry> =
                observedOutbox.unhandled(tx, tenantId, limit).also { reads++ }
        }
        val unit = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (reads == 1) {
                    reads++
                    setState(tenant, TenantState.SUSPENDED)
                }
                return world.satz.unit.execute(scope, work)
            }
        }
        assertEquals(WorkResult(0, false), work(unit = unit, store = suspending).run(tenant))
        assertEquals(2, open(tenant).size)
        assertEquals(emptyList<Record>(), world.expected(tenant))
    }

    /**
     * I6 mit Standwahl: Der Befehl meldet das Ereignis, auf das die eigene Instanz danach wartet.
     *
     * @spec SPEC-492 Nr. 3
     * @spec SPEC-454 Nr. 7
     */
    @Test
    fun `Befehl unter der Standwahl meldet das Ereignis seines eigenen Warteschritts`() =
        ownEvent("eigen-mit", OBJECT_CREATED) { world.event(UUID.randomUUID(), it, "CREATED") }

    /**
     * I6 ohne Standwahl: Der Auslöser hat keine Ereignisversion.
     *
     * @spec SPEC-492 Nr. 3
     * @spec SPEC-454 Nr. 7
     */
    @Test
    fun `Befehl ohne Standwahl meldet das Ereignis seines eigenen Warteschritts`() = ownEvent(
        "eigen-ohne", """{"eventType":"RoleAssignmentChanged.v1","typeId":"identity"}""",
    ) { correlation ->
        entry("RoleAssignmentChanged.v1", correlation, mapOf("identityId" to UUID.randomUUID().toString()))
    }

    private fun ownEvent(name: String, trigger: String, start: (String) -> OutboxEntry) {
        val tenant = world.tenant(name, file("1", process("eigen",
            """{"stepId":"melden","type":"APPLY_COMMAND","commandType":"EMIT_CHANGE","fields":{
                "identityId":{"op":"attr","source":"resource","name":"${'$'}id"}}}""",
            wait("warten"), trigger = trigger)))
        commit(tenant, start(correlation()))

        assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)))
        assertEquals(1, emitting.applied)
        val waiting = world.instances(tenant).single()
        assertEquals("warten", world.field(waiting, "current_step"))
        assertEquals(TypedValue.Integer(0), waiting.fields["step_attempts"])
        assertEquals(0, awaited(waiting).size)

        assertEquals(WorkResult(2, false), work().run(tenant))
        drain(tenant)
        assertEquals("COMPLETED", world.field(world.instances(tenant).single(), "status"))
        assertEquals(1, emitting.applied)
    }

    /**
     * I7: Die Instanz entsteht im Commit ihres Ereignisses und wartet auf denselben Typ; ihr Auslöser zählt nicht.
     *
     * @spec SPEC-440 Nr. 6 h) Verarbeitung ohne Anlage
     * @spec SPEC-462 Nr. 6 a)
     */
    @Test
    fun `ausloesendes Ereignis setzt die von ihm angelegte Instanz nicht fort`() {
        val tenant = world.tenant("ausloeser", file("1", process("gleich", wait("warten", "CREATED"))))
        val event = world.event(UUID.randomUUID(), correlation(), "CREATED")
        commit(tenant, event)
        val created = world.instances(tenant)
        assertEquals(1, created.size)
        assertEquals(WorkResult(1, false), work().run(tenant))
        assertEquals(created, world.instances(tenant))
        assertEquals(emptyList<UUID>(), open(tenant))

        val alone = world.tenant("nur-verarbeitung", file("1", process("gleich", wait("warten", "CREATED"))))
        world.satz.unit.execute(TransactionScope.Tenant(alone)) { tx -> outbox.append(tx, alone, event) }
        assertEquals(WorkResult(1, false), work().run(alone))
        assertEquals(emptyList<Record>(), world.instances(alone))
    }

    /**
     * I17: Ein offenes Ereignis von vor dem Auslöser wird erst nach der Anlage verarbeitet und zählt nicht; eines mit
     * dem Zeitpunkt des Auslösers zählt.
     *
     * @spec SPEC-462 Nr. 6 Zeitpunkt des Ereignisses gegen den Auslöser
     */
    @Test
    fun `Ereignis von vor dem Ausloeser setzt die wartende Instanz nicht fort`() {
        val tenant = world.tenant("davor", ProcessWorld.WAITING)
        val correlation = correlation()
        val trigger = world.clock.now()
        commit(tenant, world.event(UUID.randomUUID(), correlation, "UPDATED", trigger.minusMillis(1)))
        commit(tenant, world.event(UUID.randomUUID(), correlation, "CREATED", trigger))
        val created = world.instances(tenant).single()
        assertEquals(WorkResult(2, false), work().run(tenant))
        assertEquals(emptyList<UUID>(), open(tenant))
        assertEquals(listOf(created), world.instances(tenant))
        assertEquals(0, awaited(created).size)

        val same = world.event(UUID.randomUUID(), correlation, "UPDATED", trigger)
        commit(tenant, same)
        assertEquals(WorkResult(1, false), work().run(tenant))
        val marked = awaited(world.instances(tenant).single()).single() as Map<*, *>
        assertEquals(same.eventId.toString(), marked["eventId"])
    }

    /**
     * I9: Vor `READY`, nach `shutdown`, während einer Gruppe und mit gebundenem Messaging-Adapter bleibt die Zeile
     * offen.
     *
     * @spec SPEC-492 Nr. 6
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `ohne Bereitschaft und mit Messaging-Adapter wirkt die Arbeit nicht`() {
        val tenant = world.tenant("bereit", ProcessWorld.WAITING)
        waitingWithEvent(tenant)
        ready = false
        for (scope in listOf(WorkScope.Tenant(tenant), WorkScope.AllTenants)) {
            val refused = assertThrows<BlfException> { work().runDue(BackgroundWork.EVENT_PROCESSING, scope) }
            assertEquals(ErrorCode.NOT_INITIALIZED, refused.code)
            ready = true
            assertEquals(WorkResult(0, false), work(broker = true).runDue(BackgroundWork.EVENT_PROCESSING, scope))
            ready = false
        }
        assertEquals(2, open(tenant).size)

        ready = true
        val stopping = WaitingProcesses { tx, id, entry ->
            kernel.process(tx, id, entry)
            ready = false
        }
        assertEquals(WorkResult(1, false), work(waiting = stopping).run(tenant))
        assertEquals(1, open(tenant).size)
    }

    /** @spec SPEC-486 Nr. 3 */
    @Test
    fun `fremde Arbeit und Installationsgeltung werden abgewiesen`() {
        for ((kind, scope) in listOf(
            BackgroundWork.EVENT_DELIVERY to WorkScope.AllTenants,
            BackgroundWork.EVENT_PROCESSING to WorkScope.Installation,
        )) {
            val refused = assertThrows<BlfException> { work().runDue(kind, scope) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, refused.code)
        }
        assertEquals(ErrorCode.TENANT_UNKNOWN, assertThrows<BlfException> { work().run(TenantId("fehlt")) }.code)
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, assertThrows<BlfException> { work(groupSize = 0) }.code)
    }

    /**
     * I11: Den festgelegten Abbruch führt die Verarbeitung aus; der Schreiber lässt die Instanz unverändert.
     *
     * @spec SPEC-005 Nr. 4 c)
     * @spec SPEC-440 Nr. 6 h) Abbruch in der Verarbeitung
     */
    @Test
    fun `festgelegter Abbruch wirkt mit seinem Audit in der Transaktion der Verarbeitung`() {
        val tenant = world.tenant("abbruch-danach", file("1", process("a", wait("warten"))))
        val correlation = correlation()
        commit(tenant, world.event(UUID.randomUUID(), correlation, "CREATED"))
        assertEquals(WorkResult(1, false), work().run(tenant))
        world.activate(tenant, file("2", aborts = listOf("a")), Actor("test", "abbruch"))
        val before = world.instances(tenant)
        commit(tenant, world.event(UUID.randomUUID(), correlation, "UPDATED"))
        assertEquals(before, world.instances(tenant))
        assertEquals(0, world.audited.size)

        assertEquals(WorkResult(1, false), work().run(tenant))
        assertEquals("ABORTED", world.field(world.instances(tenant).single(), "status"))
        assertEquals("PROCESS_INSTANCE_ABORT", world.audited.single().action)
        assertSame(handledIn.last(), world.auditTransactions.single())
        assertEquals(WorkResult(0, false), work().run(tenant))
        assertEquals(1, world.audited.size)
    }

    /**
     * I12: Zeilen, deren Ereignis der Schreiber schon verarbeitet hatte. Ihr Eintrag besteht oder ist entfernt.
     *
     * @spec SPEC-492 Nr. 3 a)
     * @spec SPEC-486 Nr. 1
     * @spec SPEC-420
     */
    @Test
    fun `Altbestand erhaelt gruppenweise handledAt ohne zweite Vormerkung`() {
        for (expired in listOf(false, true)) {
            world.offset = Duration.ZERO
            val tenant = world.tenant("altbestand-$expired", file("1",
                process("a", wait("erster"), wait("zweiter"), wait("dritter", "DELETED"))))
            val correlation = correlation()
            val entries = listOf("CREATED", "UPDATED", "DELETED").mapIndexed { index, change ->
                world.event(UUID.randomUUID(), correlation, change, ProcessWorld.START.plusSeconds(index.toLong()))
            }
            for (entry in entries) {
                commit(tenant, entry)
                world.process(kernel, tenant, entry)
            }
            drain(tenant)
            if (expired) {
                world.offset = Duration.ofDays(31)
                assertEquals(3, kernel.runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.Tenant(tenant)).processed)
            }
            val before = world.instances(tenant).single()
            assertEquals("zweiter", world.field(before, "current_step"))
            assertEquals(2, awaited(before).size)

            val grouped = work(groupSize = 2)
            assertEquals(WorkResult(2, true), grouped.run(tenant))
            assertEquals(WorkResult(1, false), grouped.run(tenant))
            assertEquals(WorkResult(0, false), grouped.run(tenant))
            assertEquals(emptyList<UUID>(), open(tenant))
            assertEquals(before, world.instances(tenant).single())
            assertEquals(3, world.expected(tenant).size)
            assertEquals(0, kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed)
        }
    }

    /**
     * I13 und I14: Der Stand der ältesten Zeile ist nicht ladbar. Sie wartet den Backoff ab; spätere Zeilen und der
     * zweite Mandant laufen im selben Aufruf weiter. Jeder Versuch schreibt das Audit der Ladeabweisung.
     *
     * @spec SPEC-492 Nr. 6
     * @spec SPEC-166 Wartezeit nach dem ersten und zweiten Versuch
     * @spec SPEC-486 Nr. 1 b)
     * @spec SPEC-041 i)
     */
    @Test
    fun `dauerhaft scheiternde Zeile haelt weder spaetere Zeilen noch andere Mandanten auf`() {
        val (blocked, other) = listOf("scheitert-a", "scheitert-b").map { world.tenant(it, ProcessWorld.WAITING) }
        val correlation = correlation()
        commit(blocked, world.event(UUID.randomUUID(), correlation, "CREATED"))
        assertEquals(WorkResult(1, false), work().run(blocked))
        val stuck = world.event(UUID.randomUUID(), correlation, "UPDATED")
        val later = (1L..2L).map {
            world.event(UUID.randomUUID(), correlation(), "UPDATED", world.clock.now().plusSeconds(it))
        }
        (listOf(stuck) + later).forEach { commit(blocked, it) }
        commit(other, world.event(UUID.randomUUID(), correlation(), "UPDATED"))
        val waiting = world.instances(blocked)
        world.unavailableContent += "1"
        val work = work(groupSize = 1, waiting = world.kernel())
        fun all() = work.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.AllTenants)

        assertEquals(WorkResult(1, true), all())
        assertEquals(emptyList<UUID>(), open(other))
        assertEquals(WorkResult(1, true), all())
        assertEquals(WorkResult(1, false), all())
        assertEquals(listOf(stuck.eventId), open(blocked))
        assertEquals(WorkResult(0, false), all())
        assertEquals(1, world.audited.size)

        world.offset = Duration.ofMillis(1_599)
        all()
        assertEquals(1, world.audited.size)
        world.offset = Duration.ofMillis(2_401)
        assertEquals(WorkResult(0, false), all())
        assertEquals(2, world.audited.size)
        world.offset = world.offset.plusMillis(3_199)
        all()
        assertEquals(2, world.audited.size)
        assertEquals(waiting, world.instances(blocked))
        for (event in world.audited) {
            assertEquals("RULE_PACKAGE_CHANGE", event.action)
            assertEquals("REJECTED", event.outcome)
            assertEquals(correlation, event.correlationId)
            assertEquals(RuleApprovalTransition.LOADED, event.ruleApproval?.transition)
            assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, event.reasonCode)
        }

        world.unavailableContent.clear()
        world.offset = world.offset.plusMillis(1_602)
        assertEquals(WorkResult(1, false), all())
        assertEquals(emptyList<UUID>(), open(blocked))
        assertEquals(1, awaited(world.instances(blocked).single()).size)
        assertEquals(2, world.audited.size)
    }

    /**
     * Ein Konflikt je Versuch gilt der Zeile, ein Ausfall der Datenhaltung dem Mandanten; ein einzelner Konflikt
     * wiederholt die Transaktion ohne Vermerk.
     *
     * @spec SPEC-486 Nr. 1 b)
     * @spec SPEC-445
     */
    @Test
    fun `Konflikt gilt der Zeile und Ausfall dem Mandanten`() {
        val (first, second) = listOf("ausfall-a", "ausfall-b").map { world.tenant(it, ProcessWorld.WAITING) }
        for (tenant in listOf(first, second)) {
            repeat(2) { commit(tenant, world.event(UUID.randomUUID(), correlation(), "UPDATED")) }
        }
        val failing = open(first).first()
        var kind = TransactionFailed.Kind.CONFLICT
        var failures = 1
        var calls = 0
        val waiting = WaitingProcesses { tx, tenant, entry ->
            if (entry.eventId == failing) {
                calls++
                if (failures-- > 0) throw TransactionFailed(kind)
            }
            kernel.process(tx, tenant, entry)
        }
        failures = 5
        val rejected = work(waiting = waiting)
        assertEquals(WorkResult(1, false), rejected.run(first))
        assertEquals(5, calls)
        assertEquals(listOf(failing), open(first))

        calls = 0
        failures = Int.MAX_VALUE
        kind = TransactionFailed.Kind.UNAVAILABLE
        val unavailable = assertThrows<BlfException> {
            work(waiting = waiting).runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.AllTenants)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, unavailable.code)
        assertEquals(1, calls)
        assertEquals(emptyList<UUID>(), open(second))
        assertEquals(listOf(failing), open(first))

        kind = TransactionFailed.Kind.CONFLICT
        failures = 1
        assertEquals(WorkResult(1, false), work(waiting = waiting).run(first))
        assertEquals(3, calls)
    }

    /**
     * Ein Lauf, dessen Zeile ein anderer inzwischen verarbeitet hat, wirkt nicht und zählt sie nicht.
     *
     * @spec SPEC-441 Nr. 5
     */
    @Test
    fun `verlorenes Compare-and-Set bleibt ohne Wirkung`() {
        val tenant = world.tenant("verloren", ProcessWorld.WAITING)
        waitingWithEvent(tenant)
        var concurrent = true
        val racing = object : OutboxStore by observedOutbox {
            override fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry> =
                observedOutbox.unhandled(tx, tenantId, limit)

            override fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean {
                if (concurrent) observedOutbox.markHandled(tx, tenantId, eventId, handledAt)
                return observedOutbox.markHandled(tx, tenantId, eventId, handledAt)
            }
        }
        val before = world.instances(tenant)
        assertEquals(WorkResult(0, false), work(store = racing).run(tenant))
        concurrent = false
        assertEquals(before, world.instances(tenant))
        assertEquals(emptyList<Record>(), world.expected(tenant))
    }

    private fun work(
        unit: UnitOfWork = world.satz.unit, store: OutboxStore = observedOutbox, broker: Boolean = false,
        waiting: WaitingProcesses? = kernel, groupSize: Int = 500,
        checks: TenantFailureChecks? = null,
    ) = EventProcessing(
        unit, checks?.failing(world.satz.tenants) ?: world.satz.tenants,
        world.satz.counters, store, world.audit, world.clock, { ready }, broker, waiting,
        groupSize,
        observability = checks,
    )

    private fun EventProcessing.run(tenant: TenantId) =
        runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(tenant))

    private fun append(tx: Transaction, tenant: TenantId, entry: OutboxEntry) {
        outbox.append(tx, tenant, entry)
        kernel.start(tx, tenant, entry)
    }

    /** Der Commit eines Schreibers mit dem Ereignis [entry], wie `OutboxEventWriter` ihn führt. */
    private fun commit(tenant: TenantId, entry: OutboxEntry) =
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx -> append(tx, tenant, entry) }

    /** Legt eine Instanz an, die wartet, und schreibt danach ihr Ereignis. */
    private fun waitingWithEvent(tenant: TenantId) {
        val correlation = correlation()
        commit(tenant, world.event(UUID.randomUUID(), correlation, "CREATED"))
        commit(tenant, world.event(UUID.randomUUID(), correlation, "UPDATED"))
    }

    private fun open(tenant: TenantId): List<UUID> =
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx -> outbox.unhandled(tx, tenant, 100) }
            .map { it.eventId }

    private fun drain(tenant: TenantId) {
        var rounds = 0
        while (kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed > 0) check(++rounds < 20)
    }

    private fun setState(tenantId: TenantId, state: TenantState) =
        world.satz.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            val previous = checkNotNull(world.satz.tenants.find(tx, tenantId, LockMode.EXCLUSIVE))
            val next = previous.copy(state = state, version = previous.version + 1)
            check(world.satz.tenants.update(tx, next, previous.version))
        }

    private fun status(tenant: TenantId, definition: String) =
        world.field(world.instances(tenant).single { world.field(it, "definition_id") == definition }, "status")

    private fun awaited(row: Record): List<*> =
        JsonReader.read((row.fields.getValue("awaited") as RecordValue.Json).value) as List<*>

    private fun correlation() = UUID.randomUUID().toString()

    private fun authored(entry: OutboxEntry) = OutboxEntry(entry.eventId, entry.aggregateId, entry.occurredAt,
        entry.type, entry.key, entry.headers, entry.traceContext, entry.body, entry.messageDigest,
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(AUTHOR)))

    private fun entry(type: String, correlation: String, payload: Map<String, Any?>): OutboxEntry {
        val body = CanonicalJson.bytes(
            mapOf("aggregateVersion" to 1L, "correlationId" to correlation, "payload" to payload),
        )
        val id = UUID.randomUUID()
        return OutboxEntry(UUID.randomUUID(), id, world.clock.now(), type, id.toString(), emptyMap(), null, body,
            Sha256.hex(body), ProcessWorld.CAUSES)
    }

    /** Befehl, dessen Wirkung ein Ereignis `UPDATED` an dem Objekt meldet. */
    private inner class Emitting : ProcessCandidateCommandHandler {
        var publish: (Transaction, TenantId, OutboxEntry) -> Unit = { _, _, _ -> error("nicht gebunden") }
        var applied = 0
            private set
        override val commandType = "EMIT_CHANGE"
        override val fields = listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true))

        override fun execute(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
        ): CommandResult {
            applied++
            val subject = UUID.fromString((fields.getValue("identityId") as TypedValue.Text).value)
            publish(tx, context.tenantId, world.event(subject, context.correlationId, "UPDATED"))
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand = Ready(context, fields)

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult =
            (prepared as Ready).let { execute(tx, it.context, it.fields) }
    }

    private class Ready(
        val context: ProcessCommandContext, val fields: Map<String, ObjectValue>,
    ) : PreparedProcessCommand {
        override val outcome = CommandResult.Outcome.APPLIED
    }

    private companion object {
        val AUTHOR = ActorRecord("test", "ereignis")
        const val OBJECT_CREATED = """{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"}"""

        fun wait(id: String, change: String = "UPDATED") = """{"stepId":"$id","type":"WAIT_FOR_EVENT",
            "eventType":"ObjectChanged.v2","change":"$change","timeoutSeconds":"315360000"}"""

        fun process(id: String, vararg steps: String, trigger: String = OBJECT_CREATED) =
            """{"id":"$id","trigger":$trigger,"steps":[${steps.joinToString()}]}"""

        fun file(version: String, vararg processes: String, aborts: List<String> = emptyList()) =
            """{"formatVersion":"1","packageId":"warten","version":"$version","schemaRefs":["identity"],"rules":[],
                "processes":[${processes.joinToString()}],
                "processAborts":[${aborts.joinToString { """{"definitionId":"$it"}""" }}]}"""
    }
}
