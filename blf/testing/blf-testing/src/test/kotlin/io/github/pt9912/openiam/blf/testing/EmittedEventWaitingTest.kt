package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.EventProcessing
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Duration
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Instanzen, die auf ein mit `EMIT_EVENT` erzeugtes Ereignis warten, ohne Broker: `OutboxEventWriter` hängt die Zeile
 * im Commit des Schritts an, `EVENT_PROCESSING` setzt die Wartenden danach fort. Nur erzeugte Ereignisse stehen in der
 * Outbox; die auslösenden übergibt der Fall dem Kern unmittelbar.
 */
internal class EmittedEventWaitingTest {
    private val world = ProcessWorld(eventTypes = listOf(
        EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false),
        EventTypeDeclaration(MELDUNG, declared = true),
    ))

    /** Wirkt in der Transaktion des Schritts, nachdem die Zeile angehängt ist. */
    private var afterAppend: () -> Unit = {}
    private val kernel = world.kernel(eventWriter = EventWriter { tx, tenantId, event ->
        world.eventWriter().append(tx, tenantId, event)
        afterAppend()
    })
    private val processing = EventProcessing(world.satz.unit, world.satz.tenants, world.satz.counters, world.outbox,
        world.audit, world.clock, { true }, brokerBound = false, waiting = kernel)

    /**
     * W1: Der Sender trägt eine andere Person als die Wartenden; nach der Verarbeitung steht sie an beiden.
     *
     * @spec SPEC-462 Nr. 6 a) deklariertes Ereignis an zwei wartenden Instanzen
     * @spec SPEC-465 Nr. 4 Urheber aus der Zeile
     */
    @Test
    fun `ein erzeugtes Ereignis setzt jede wartende Instanz der Korrelation einmal fort`() {
        val tenant = waiting("zwei-wartende")
        send(tenant)
        assertEquals(mapOf("eins" to "warten", "sender" to "melden", "zwei" to "warten"), steps(tenant))
        drain(tenant)
        val before = waiters(tenant)
        assertEquals(listOf(emptyList<UUID>(), emptyList()), before.map(::awaited))
        assertTrue(before.none { SENDER in actors(it) })

        assertEquals(WorkResult(1, false), process(tenant))
        val event = world.outboxRows(tenant).single()
        assertEquals(List(2) { listOf(event.eventId) }, waiters(tenant).map(::awaited))
        drain(tenant)

        val after = waiters(tenant)
        assertEquals(List(2) { "danach" }, after.map { world.field(it, "current_step") })
        assertTrue(after.all { SENDER in actors(it) })
        assertEquals(WorkResult(0, false), process(tenant))
        world.process(kernel, tenant, event)
        drain(tenant)
        assertEquals(after, waiters(tenant))
    }

    /**
     * W3: Der Schritt gelingt beim ersten Versuch; das Ereignis der Instanz erfüllt danach ihren Warteschritt. Ein
     * zweiter Schritt zwischen beiden ändert daran nichts.
     *
     * @spec SPEC-492 Nr. 3 a) eigenes deklariertes Ereignis
     * @spec SPEC-462 Nr. 6 a) eigener späterer Warteschritt
     */
    @Test
    fun `eine Instanz wartet auf das Ereignis das sie selbst erzeugt hat`() {
        val timer = """{"stepId":"pause","type":"WAIT_FOR_TIMER","durationSeconds":"5"}"""
        for ((name, steps) in listOf("folgt" to "$EMIT,$WAIT", "spaeter" to "$EMIT,$timer,$WAIT")) {
            val tenant = world.tenant("eigen-$name", file(process("eigen", "CREATED", steps)))
            start(tenant, "CREATED", ProcessWorld.CAUSES)

            assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)))
            val emitted = world.instances(tenant).single()
            assertEquals(TypedValue.Integer(0), emitted.fields["step_attempts"], name)
            assertEquals(1, world.outboxRows(tenant).size, name)
            assertEquals(emptyList<UUID>(), awaited(emitted), name)

            assertEquals(WorkResult(1, false), process(tenant), name)
            drain(tenant)
            world.offset += Duration.ofSeconds(5)
            drain(tenant)
            assertEquals("COMPLETED", world.field(world.instances(tenant).single(), "status"), name)
            assertEquals(1, world.outboxRows(tenant).size, name)
        }
    }

    /**
     * E13: Beide Mandanten führen dieselbe Definition und dieselbe Korrelation; das Ereignis entsteht in einem.
     *
     * @spec SPEC-465 Nr. 1 Mandant der Zeile
     * @spec SPEC-492 Nr. 3 a) wartende Instanz eines anderen Mandanten
     */
    @Test
    fun `die wartende Instanz eines anderen Mandanten bleibt ohne Vormerkung`() {
        val (first, second) = listOf("mandant-a", "mandant-b").map(::waiting)
        val before = world.instances(second)
        assertEquals(2, before.size)
        send(first)
        drain(first)

        assertEquals(WorkResult(1, false), processing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.AllTenants))

        assertEquals(List(2) { 1 }, waiters(first).map { awaited(it).size })
        assertEquals(before, world.instances(second))
        assertEquals(emptyList<Record>(), world.expected(second))
        assertEquals(emptyList<OutboxEntry>(), world.outboxRows(second))
    }

    /**
     * R1: Der Schritt scheitert nach dem Anhängen; eine wartende Instanz bekommt nichts, bis die Wiederholung gelingt.
     *
     * @spec SPEC-462 Nr. 7
     * @spec SPEC-492 Nr. 3 a) zurückgerolltes Ereignis
     */
    @Test
    fun `ein Fehler nach dem Anhängen hinterlässt keine Vormerkung`() {
        val tenant = waiting("fehler")
        send(tenant)
        val before = waiters(tenant)
        afterAppend = {
            world.beforeTime = {
                world.beforeTime = {}
                error("eingespielt")
            }
        }

        drain(tenant)
        assertEquals(WorkResult(0, false), process(tenant))
        assertEquals(before, waiters(tenant))
        assertEquals(emptyList<Record>(), world.expected(tenant))
        val failed = world.instances(tenant).single { world.field(it, "definition_id") == "sender" }
        assertEquals(TypedValue.Integer(1), failed.fields["step_attempts"])

        afterAppend = {}
        world.offset = Duration.between(ProcessWorld.START,
            (failed.fields.getValue("next_run_at") as RecordValue.DateTime).value)
        drain(tenant)
        assertEquals(WorkResult(1, false), process(tenant))
        assertEquals(List(2) { 1 }, waiters(tenant).map { awaited(it).size })
        assertEquals(1, world.expected(tenant).size)
    }

    /** Ein Mandant, in dem zwei Instanzen auf [MELDUNG] warten; ihren Sender löst erst [send] aus. */
    private fun waiting(name: String): TenantId {
        val pause = """{"stepId":"danach","type":"WAIT_FOR_TIMER","durationSeconds":"3600"}"""
        val tenant = world.tenant(name, file(process("sender", "UPDATED", EMIT),
            process("eins", "CREATED", "$WAIT,$pause"), process("zwei", "CREATED", "$WAIT,$pause")))
        start(tenant, "CREATED", ProcessWorld.CAUSES)
        drain(tenant)
        return tenant
    }

    private fun send(tenant: TenantId) =
        start(tenant, "UPDATED", CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(SENDER)))

    private fun start(tenant: TenantId, change: String, causes: CauseSet) {
        val event = world.event(UUID(7, 1), "auftrag-1", change)
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, OutboxEntry(event.eventId, event.aggregateId, event.occurredAt, event.type,
                event.key, event.headers, null, event.body, event.messageDigest, causes))
        }
    }

    private fun process(tenant: TenantId) =
        processing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(tenant))

    private fun drain(tenant: TenantId) {
        repeat(20) {
            if (kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed == 0) return
        }
        error("Schritte enden nicht")
    }

    private fun waiters(tenant: TenantId): List<Record> = world.instances(tenant)
        .filter { world.field(it, "definition_id") != "sender" }.sortedBy { world.field(it, "definition_id") }

    private fun steps(tenant: TenantId) =
        world.instances(tenant).associate { world.field(it, "definition_id") to world.field(it, "current_step") }

    private fun awaited(row: Record): List<UUID> =
        (JsonReader.read((row.fields.getValue("awaited") as RecordValue.Json).value) as List<*>)
            .map { UUID.fromString((it as Map<*, *>)["eventId"] as String) }

    private fun actors(row: Record) = CauseSetCodec.read(world.field(row, "causes")).actors

    private fun process(id: String, change: String, steps: String) = """{"id":"$id",
        "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"$change"},"steps":[$steps]}"""

    private fun file(vararg processes: String) = """{"formatVersion":"1","packageId":"meldung","version":"1",
        "schemaRefs":["identity"],"rules":[],"processes":[${processes.joinToString()}]}"""

    private companion object {
        const val MELDUNG = "Gemeldet.v1"
        const val EMIT = """{"stepId":"melden","type":"EMIT_EVENT","eventType":"$MELDUNG"}"""
        const val WAIT = """{"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"$MELDUNG","timeoutSeconds":"60"}"""
        val SENDER = ActorRecord("test", "sender")
    }
}
