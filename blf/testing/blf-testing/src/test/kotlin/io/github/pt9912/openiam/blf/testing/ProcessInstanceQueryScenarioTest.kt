package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessInstanceFilter
import io.github.pt9912.openiam.blf.api.ProcessInstanceQueryPort
import io.github.pt9912.openiam.blf.api.ProcessInstanceView
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.process.ProcessInstanceQueries
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import java.lang.reflect.Modifier
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Szenarien von `ProcessInstanceQueryPort` gegen [ProcessInstanceQueries] über den Speichern des Testkits: je eine
 * Instanz in `RUNNING`, `COMPLETED`, `FAILED` und `ABORTED`, gelesen mit und ohne `process.read` und Leserecht am
 * Objekt. Den Status `ABORTED` setzt der Fall im Satzspeicher.
 */
internal class ProcessInstanceQueryScenarioTest {
    private val test = ProcessWorld()
    private val objects = MemoryObjectStore(null)
    private val tenant = test.tenant("abfrage", SINGLE_ATTEMPT)
    private val foreign = test.tenant("fremd", SINGLE_ATTEMPT)
    private val kernel = test.kernel()
    private val port: ProcessInstanceQueryPort = ProcessInstanceQueries(
        test.satz.unit, test.satz.records, objects, PermissionAuthorization(setOf(tenant, foreign)), test.satz.counters,
    ) { true }
    private val reader = context(tenant, "process.read", "object.read")
    private val processOnly = context(tenant, "process.read")

    /**
     * `get` und `list` liefern Status, Schritt und Korrelationskennung wie gespeichert; jeder Statusfilter und der
     * Filter der Korrelationskennung trifft genau seine Instanz; ohne Leserecht am Objekt fehlt `subjectId`.
     *
     * @spec E2E-040
     * @spec SPEC-491 Nr. 1
     */
    @Test
    fun `get und list zeigen jeden Status wie gespeichert und subjectId nur mit Leserecht`() {
        val instances = fourStates()
        val stored = test.instances(tenant)
        for ((status, instance) in instances) {
            val row = stored.single { it.fields["instance_id"] == RecordValue.Uuid(instance.id) }
            val view = port.get(reader, instance.id)
            assertEquals(status, view.status)
            assertEquals(ProcessStatus.valueOf(test.field(row, "status")), view.status)
            assertEquals(test.field(row, "current_step"), view.currentStep, "$status")
            assertEquals(instance.correlation, view.correlationId)
            assertEquals(instance.subject, view.subjectId)
            assertNull(port.get(processOnly, instance.id).subjectId)

            assertEquals(listOf(view), port.list(reader, ProcessInstanceFilter(status = status)).items)
            val byCorrelation = ProcessInstanceFilter(correlationId = instance.correlation)
            assertEquals(listOf(view), port.list(reader, byCorrelation).items)
            assertEquals(listOf(view.copy(subjectId = null)), port.list(processOnly, byCorrelation).items)
        }
        assertEquals(stored, test.instances(tenant))
    }

    /**
     * Die Abfrage liest eine Instanz, deren gespeicherte Urhebermenge ungültig ist.
     *
     * @spec SPEC-457 Nr. 6 e)
     */
    @Test
    fun `get liest eine Instanz mit ungültiger Urhebermenge`() {
        val started = start(tenant, "urheber")
        val broken = RecordValue.Json("""[{"causes":{},"decisionId":"${UUID(0, 4)}","matched":true,"stepId":"x"}]""")
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            check(test.satz.records.update(
                tx, tenant, "blf_process_instance", listOf(RecordValue.Uuid(started.id)), Record(emptyMap()),
                Record(mapOf("results" to broken)),
            ))
        }

        assertEquals(ProcessStatus.RUNNING, port.get(reader, started.id).status)
    }

    /**
     * An einer Instanz, die `original_state`, `own_writes`, `start_revision` und `block_waits` trägt, laufen beide
     * Schritte; `get` und `list` davor und danach und jedes Audit-Ereignis nennen keines der Felder, und die Instanz
     * behält sie.
     *
     * @spec SPEC-124
     * @spec SPEC-491 Nr. 2
     */
    @Test
    fun `Abfragen und Audit nennen keines der Belegfelder einer Instanz`() {
        val started = start(tenant, "beleg")
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            check(test.satz.records.update(
                tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(started.id)), Record(emptyMap()),
                Record(BELEG),
            ))
        }
        fun ansichten() = listOf(
            port.get(reader, started.id).toString(), port.list(reader, ProcessInstanceFilter()).toString(),
        )
        val outputs = ansichten().toMutableList()

        assertEquals(ProcessNext.CONTINUE, kernel.advance(ref(started)).next)
        outputs += ansichten()
        assertEquals(ProcessNext.DONE, kernel.advance(ref(started)).next)
        outputs += ansichten() + test.audited.map { it.toString() }

        for (output in outputs) assertEquals(emptyList<String>(), KENNZEICHEN.filter { it in output }, output)
        val row = test.instances(tenant).single { it.fields["instance_id"] == RecordValue.Uuid(started.id) }
        assertEquals(BELEG, row.fields.filterKeys { it in BELEG })
    }

    /**
     * Neben den vier Instanzen eine zweite in `RUNNING`: Status und Korrelationskennung gelten zugleich, der Filter der
     * Definition trifft alle fünf, jede Liste steht aufsteigend nach `instanceId`, und `limit` 1 liefert die erste mit
     * Cursor auf die zweite.
     *
     * @spec E2E-040
     * @spec SPEC-491 Nr. 3
     */
    @Test
    fun `list verbindet die Filter und ordnet nach instanceId bis limit`() {
        val instances = fourStates()
        val second = start(tenant, "laufend-2")
        val running = listOf(instances.getValue(ProcessStatus.RUNNING).id, second.id).sortedBy { it.toString() }
        val all = (instances.values.map { it.id } + second.id).sortedBy { it.toString() }
        val definition = port.get(reader, second.id).definitionId

        fun ids(filter: ProcessInstanceFilter, limit: Int? = null) =
            port.list(reader, filter, limit = limit).items.map { it.instanceId }

        assertEquals(running, ids(ProcessInstanceFilter(status = ProcessStatus.RUNNING)))
        assertEquals(listOf(second.id),
            ids(ProcessInstanceFilter(status = ProcessStatus.RUNNING, correlationId = second.correlation)))
        assertEquals(emptyList<UUID>(),
            ids(ProcessInstanceFilter(status = ProcessStatus.COMPLETED, correlationId = second.correlation)))
        assertEquals(all, ids(ProcessInstanceFilter(definitionId = definition)))
        assertEquals(running, ids(ProcessInstanceFilter(status = ProcessStatus.RUNNING, definitionId = definition)))
        assertEquals(emptyList<UUID>(), ids(ProcessInstanceFilter(definitionId = "andere")))

        val first = port.list(reader, ProcessInstanceFilter(status = ProcessStatus.RUNNING), limit = 1)
        assertEquals(listOf(running.first()), first.items.map { it.instanceId })
        val next = port.list(reader, ProcessInstanceFilter(status = ProcessStatus.RUNNING),
            cursor = requireNotNull(first.nextCursor), limit = 1)
        assertEquals(listOf(running.last()), next.items.map { it.instanceId })
        assertNull(next.nextCursor)
    }

    /**
     * Ohne `process.read`, für die Instanz eines anderen Mandanten und für eine unbekannte Kennung `ACCESS_DENIED`;
     * kein Aufruf ändert einen Satz.
     *
     * @spec E2E-040
     * @spec SEC-93
     * @spec SPEC-491 Nr. 1 und 2
     */
    @Test
    fun `ohne process read fremd und unbekannt ist ACCESS_DENIED ohne Wirkung`() {
        val instances = fourStates()
        val other = start(foreign, "fremd-1")
        val stored = test.instances(tenant) to test.instances(foreign)
        val objectOnly = context(tenant, "object.read")
        for (instance in instances.values) {
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { port.get(objectOnly, instance.id) }.code)
        }
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
            port.list(objectOnly, ProcessInstanceFilter())
        }.code)
        for (id in listOf(other.id, UUID.randomUUID())) {
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { port.get(reader, id) }.code)
        }
        val listed = port.list(reader, ProcessInstanceFilter()).items.map { it.instanceId }.toSet()
        assertEquals(instances.values.map { it.id }.toSet(), listed)
        assertEquals(stored, test.instances(tenant) to test.instances(foreign))
    }

    /**
     * Die Sicht führt genau die Felder von `ProcessInstanceView` nach SPEC-491; kein Feld für Urheber, Ergebnisse,
     * vorgemerkte Ereignisse oder Werte.
     *
     * @spec SEC-93
     * @spec SPEC-491 Nr. 2
     */
    @Test
    fun `die Sicht fuehrt allein die Felder der Festlegung`() {
        val fields = ProcessInstanceView::class.java.declaredFields
            .filter { !Modifier.isStatic(it.modifiers) }.map { it.name }.toSet()
        assertEquals(VIEW_FIELDS, fields)
    }

    private class Started(val id: UUID, val correlation: String, val subject: UUID)

    /** Je eine Instanz in den vier Status; `FAILED` nach einem gescheiterten einzigen Versuch. */
    private fun fourStates(): Map<ProcessStatus, Started> {
        val running = start(tenant, "laufend")
        val completed = start(tenant, "abgeschlossen")
        val failed = start(tenant, "gescheitert")
        val aborted = start(tenant, "abgebrochen")
        assertEquals(ProcessNext.CONTINUE, kernel.advance(ref(completed)).next)
        assertEquals(ProcessNext.DONE, kernel.advance(ref(completed)).next)
        test.evaluationFails = true
        assertEquals(ProcessNext.DONE, kernel.advance(ref(failed)).next)
        test.evaluationFails = false
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val changed = test.satz.records.update(
                tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(aborted.id)),
                Record(mapOf("status" to TypedValue.Text("RUNNING"))),
                Record(mapOf("status" to TypedValue.Text("ABORTED"))),
            )
            check(changed)
        }
        return linkedMapOf(
            ProcessStatus.RUNNING to running,
            ProcessStatus.COMPLETED to completed,
            ProcessStatus.FAILED to failed,
            ProcessStatus.ABORTED to aborted,
        )
    }

    private fun start(owner: TenantId, correlation: String): Started {
        val subject = UUID.randomUUID()
        test.satz.unit.execute(TransactionScope.Tenant(owner)) { tx ->
            objects.insertFixture(tx, owner, ObjectInstance(owner, subject, "identity", "", 1, emptyMap()))
        }
        test.start(kernel, owner, subject, correlation, "CREATED")
        val row = test.instances(owner).single { test.field(it, "correlation_id") == correlation }
        return Started((row.fields.getValue("instance_id") as RecordValue.Uuid).value, correlation, subject)
    }

    private fun ref(started: Started) =
        ProcessExecutionRef(tenant, started.id, started.correlation)

    private fun context(owner: TenantId, vararg permissions: String) = SecurityContext(
        principalId = "leser-1", principalType = "USER", issuer = "https://idp.example", tenantId = owner.value,
        identityId = null, permissions = permissions.toSet(), authenticatedAt = Instant.EPOCH,
        correlationId = UUID(0, 4).toString(),
    )

    private companion object {
        val VIEW_FIELDS = setOf(
            "instanceId", "packageId", "definitionId", "definitionVersion", "status", "currentStep", "correlationId",
            "subjectId", "stepAttempts", "nextRunAt", "waitUntil",
        )

        /** Die vier Belegfelder nach SPEC-454 Nr. 11 in kanonischer Textform. */
        val BELEG = mapOf(
            "original_state" to RecordValue.Json(
                """[{"attributeId":"belegposition","causes":{"actors":[{"issuer":"test",""" +
                    """"principalId":"beleghand"}],"origins":["COMMAND"]},"commandId":"belegbefehl","version":4}]""",
            ),
            "own_writes" to RecordValue.Json(
                """[{"revision":770055,"site":{"attributeId":"belegstelle","objectId":"${UUID(0, 9)}"}}]""",
            ),
            "start_revision" to TypedValue.Integer(990077),
            "block_waits" to TypedValue.Integer(880066),
        )

        /** Namen und Inhalte, an denen eine Ausgabe der vier Felder erkennbar ist. */
        val KENNZEICHEN = listOf(
            "originalState", "ownWrites", "startRevision", "blockWaits", "belegposition", "beleghand", "belegbefehl",
            "belegstelle", "770055", "990077", "880066",
        ) + BELEG.keys

        /** [ProcessWorld.ASSIGNING] mit einem einzigen Versuch je Schritt. */
        val SINGLE_ATTEMPT = ProcessWorld.ASSIGNING.replace(
            """"steps":[""",
            """"retryPolicy":{"maxAttempts":"1"},"steps":[""",
        )
    }
}
