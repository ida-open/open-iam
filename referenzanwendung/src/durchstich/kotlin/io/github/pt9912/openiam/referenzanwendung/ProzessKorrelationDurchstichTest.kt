package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Korrelationsformen am Objektport und Verarbeitung unveränderter Kennungen nach dem Neustart. */
@ExtendWith(ReferenzStartarchiv::class)
class ProzessKorrelationDurchstichTest {

    /**
     * @spec SPEC-042 h) Die geprüften UUID- und Tokenwerte stehen unverändert in Ereignis, Audit und Instanz. Abgewiesene Werte ergeben SCHEMA_VALIDATION_FAILED ohne weitere Verbindungsausleihe.
     */
    @Test
    fun `neue Aufrufe halten die konfigurierte Form und bewahren die Schreibweise`(@TempDir work: Path) {
        val database = KorrelationsDatenbank("correlation_forms", work)
        for (broker in listOf(false, true)) {
            for (maximum in listOf(null, "40")) assertCommandForms(database.tenant(broker), maximum)
        }
    }

    private fun assertCommandForms(fixture: KorrelationsMandant, maximum: String?) {
        val uuidForms = listOf(LOWERCASE, UPPERCASE, "aBcDeF01-2345-6789-aBCd-Ef0123456789")
        val invalidForms = listOf("A".repeat(41), "mit Leerraum", "mit@zeichen", "")
        fixture.open(maximum).use { app ->
            fixture.prepare(app)
            val tokens = listOf(TOKEN, "A")
            val accepted = uuidForms + if (maximum == null) emptyList() else tokens
            val rejected = invalidForms + if (maximum == null) tokens else emptyList()
            for (value in accepted) fixture.start(app, value)
            for (value in rejected) fixture.assertRejected(app, value)
        }
    }

    /**
     * @spec SPEC-042 h) Gespeicherte Tokenkennung und Broker-Nachricht gelten nach Abschaltung weiter, neue Aufrufe nicht
     */
    @Test
    fun `abgeschaltete Tokenform laesst gespeicherte Instanz und Nachrichtenkennung weiterlaufen`(@TempDir work: Path) {
        val fixture = KorrelationsDatenbank("correlation_restart", work).tenant(broker = true)
        val before = CapturedExecution()
        val (ref, update) = fixture.open("40", before).use { app ->
            fixture.prepare(app)
            val created = fixture.start(app, TOKEN)
            val ref = fixture.wake(app, before)
            assertEquals(TOKEN, ref.correlationId)
            assertEquals(ProcessNext.WAIT, app.processSteps.advance(ref).next)
            fixture.update(app, created, TOKEN, "Wartet")
            assertEquals("RUNNING", fixture.instance(created.objectId).status)
            ref to fixture.event(app, created.objectId, "UPDATED")
        }

        val after = CapturedExecution()
        fixture.open(execution = after).use { restarted ->
            assertEquals(ref, fixture.wake(restarted, after))
            assertEquals(ProcessNext.WAIT, restarted.processSteps.advance(ref).next)
            fixture.assertRejected(restarted, TOKEN)

            fixture.deliver(restarted, update)
            assertEquals(ref, fixture.wake(restarted, after))
            assertEquals(ProcessNext.DONE, restarted.processSteps.advance(ref).next)
            val instance = fixture.instanceByRef(ref)
            assertEquals(ref.instanceId, instance.instanceId)
            assertEquals("COMPLETED", instance.status)
            assertEquals(TOKEN, instance.correlationId)
            assertEquals(update.eventId.toString() to "anfang", instance.awaitedEvent())
        }
    }

    /**
     * @spec SPEC-042 h) Gespeicherter Token bleibt beim lokalen Wiederanlauf gültig, ein neuer Aufruf damit wird abgewiesen
     * @spec SPEC-462 Nr. 6 a) Wiederanlauf verbraucht bereits vorgemerkten Treffer
     */
    @Test
    fun `lokaler Wiederanlauf verbraucht einen gespeicherten Treffer mit alter Tokenform`(@TempDir work: Path) {
        val fixture = KorrelationsDatenbank("correlation_local_restart", work).tenant(broker = false)
        val before = CapturedExecution()
        val (ref, eventId, pending) = fixture.open("40", before).use { app ->
            fixture.prepare(app)
            val created = fixture.start(app, TOKEN)
            val ref = fixture.wake(app, before)
            assertEquals(TOKEN, ref.correlationId)
            assertEquals(ProcessNext.WAIT, app.processSteps.advance(ref).next)

            fixture.update(app, created, TOKEN, "Treffer vor Neustart")
            val eventId = fixture.event(app, created.objectId, "UPDATED", TOKEN).eventId.toString()
            fixture.processEvents(app)
            val pending = fixture.instanceByRef(ref)
            assertEquals("RUNNING", pending.status)
            assertEquals(TOKEN, pending.correlationId)
            assertEquals(eventId to null, pending.awaitedEvent())
            Triple(ref, eventId, pending)
        }

        val after = CapturedExecution()
        fixture.open(execution = after).use { restarted ->
            assertEquals(pending, fixture.instanceByRef(ref))
            fixture.assertRejected(restarted, TOKEN)

            val resumed = fixture.wake(restarted, after)
            assertEquals(ref, resumed)
            assertEquals(ProcessNext.DONE, restarted.processSteps.advance(resumed).next)
            val finished = fixture.instanceByRef(resumed)
            assertEquals("COMPLETED", finished.status)
            assertEquals(TOKEN, finished.correlationId)
            assertEquals(eventId to "anfang", finished.awaitedEvent())
        }
    }

    /**
     * @spec SPEC-042 h) Warteschritt vergleicht die UUID-Schreibweise exakt
     * @spec SPEC-462 Nr. 6 a) Passende Kennung erfüllt die wartende Instanz
     */
    @Test
    fun `wartende Instanz nimmt die UUID erst in derselben Schreibung an`(@TempDir work: Path) {
        val database = KorrelationsDatenbank("correlation_case", work)
        for (broker in listOf(false, true)) assertCaseSensitiveWait(database.tenant(broker))
    }

    private fun assertCaseSensitiveWait(fixture: KorrelationsMandant) {
        val execution = CapturedExecution()
        fixture.open(execution = execution).use { app ->
            fixture.prepare(app)
            val created = fixture.start(app, UPPERCASE)
            val ref = fixture.wake(app, execution)
            assertEquals(UPPERCASE, ref.correlationId)
            assertEquals(ProcessNext.WAIT, app.processSteps.advance(ref).next)
            val waiting = fixture.instance(created.objectId)
            assertEquals("RUNNING", waiting.status)
            assertEquals(UPPERCASE, waiting.correlationId)

            val changed = fixture.update(app, created, LOWERCASE, "Kleinschreibung")
            fixture.deliverOrProcess(app, fixture.event(app, changed.objectId, "UPDATED"))
            assertEquals(0, app.processes.runDue(BackgroundWork.PROCESS_WAKE, fixture.work).processed)
            assertEquals(waiting, fixture.instance(created.objectId))
            assertEquals(ProcessNext.WAIT, app.processSteps.advance(ref).next)

            fixture.update(app, changed, UPPERCASE, "Grossschreibung")
            val matching = fixture.event(app, changed.objectId, "UPDATED", UPPERCASE)
            fixture.deliverOrProcess(app, matching)
            assertEquals(ref, fixture.wake(app, execution))
            assertEquals(ProcessNext.DONE, app.processSteps.advance(ref).next)
            val finished = fixture.instance(created.objectId)
            assertEquals("COMPLETED", finished.status)
            assertEquals(UPPERCASE, finished.correlationId)
            assertEquals(matching.eventId.toString() to "anfang", finished.awaitedEvent())
        }
    }

    /**
     * I15 b: Mit Messaging-Adapter ändert der Commit keine Instanz. Der Empfang der Rolle `process` legt die vom
     * Ereignis ausgelöste an und setzt die wartende fort; die zweite Zustellung derselben Nachricht ändert nichts.
     *
     * @spec SPEC-440 Nr. 6 h) Mit Messaging-Adapter wirkt allein die Rolle `process`
     * @spec SPEC-429 Nr. 5 d) Die Rolle folgt aus dem gebundenen Adapter
     */
    @Test
    fun `mit Messaging-Adapter legt allein die Prozessrolle an und setzt Wartende fort`(@TempDir work: Path) {
        val fixture = KorrelationsDatenbank("correlation_process_role", work).tenant(broker = true)
        fixture.open().use { app ->
            fixture.prepare(app, startOnUpdate = true)
            val created = fixture.start(app, UPPERCASE)
            val waiting = fixture.instances(created.objectId).getValue("warten")
            val ref = fixture.ref(waiting)
            assertEquals(ProcessNext.WAIT, app.processSteps.advance(ref).next)
            val before = fixture.instances(created.objectId)
            assertEquals(setOf("warten"), before.keys)
            assertEquals("[]", before.getValue("warten").awaited)

            fixture.update(app, created, UPPERCASE, "Auslöser und Treffer")
            val local = app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, fixture.work)
            assertEquals(WorkResult(0, false), local)
            assertEquals(before, fixture.instances(created.objectId))

            val event = fixture.event(app, created.objectId, "UPDATED")
            fixture.deliver(app, event)
            val received = fixture.instances(created.objectId)
            assertEquals(setOf("warten", "folge"), received.keys)
            assertEquals(event.eventId.toString() to null, received.getValue("warten").awaitedEvent())
            assertEquals("RUNNING", received.getValue("folge").status)
            assertEquals("[]", received.getValue("folge").awaited)
            fixture.deliver(app, event, sent = false)
            assertEquals(received, fixture.instances(created.objectId))

            assertEquals(ProcessNext.DONE, app.processSteps.advance(ref).next)
            val finished = fixture.instances(created.objectId).getValue("warten")
            assertEquals("COMPLETED", finished.status)
            assertEquals(event.eventId.toString() to "anfang", finished.awaitedEvent())
        }
    }

    private companion object {
        const val LOWERCASE = "abcdef01-2345-6789-abcd-ef0123456789"
        const val UPPERCASE = "ABCDEF01-2345-6789-ABCD-EF0123456789"
        const val TOKEN = "0123456789AaBbCcDdEeFfGgHhIiJjKkLlMm._:-"
    }
}

private class CapturedExecution : ProcessExecution {
    private val pending = ArrayDeque<ProcessExecutionRef>()
    override fun wake(execution: ProcessExecutionRef) { pending.addLast(execution) }
    override fun cancel(execution: ProcessExecutionRef) = error("Kein Abbruch erwartet")
    fun take(): ProcessExecutionRef = pending.single().also { pending.clear() }
}

private class KorrelationsDatenbank(name: String, work: Path) {
    private val registry = TypeRegistry.register("referenzanwendung", listOf(RegistryStoreTestTypes))
    private val url = installDerivedSchema(name, Referenzschema.registry(registry), work)
    private val mandanten = Mandanten(4)
    fun tenant(broker: Boolean) = KorrelationsMandant(url, registry, mandanten.next(), broker)
}

private class KorrelationsMandant(
    private val url: String,
    private val registry: TypeRegistry,
    private val tenant: TenantId,
    val broker: Boolean,
) {
    private val observed = BrokerSignalsProbe()
    private var now = Instant.now()
    private val attempts = AtomicInteger()
    private val outbox = PostgresOutboxStore()
    val work = WorkScope.Tenant(tenant)

    fun open(maximum: String? = null, execution: CapturedExecution? = null) = Basiskomposition(
        connections = { DriverManager.getConnection(url) },
        registry = registry,
        identityLookupKeys = ReferenzStartarchiv.keys,
        identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        pseudonymKeys = MemoryPseudonymKeys(null),
        grants = listOf(
            Grant("iam-admin", "object.create", CONTRACT_TYPE),
            Grant("iam-admin", "object.read", CONTRACT_TYPE),
            Grant("iam-admin", "object.update", CONTRACT_TYPE),
            Grant("iam-admin", "rulepackage.submit", typeId = null),
            Grant("iam-admin", "rulepackage.activate", typeId = null),
        ),
        processExecution = execution,
        calculationMessaging = if (broker) CalculationMessaging(ProbeBrokerPublisher(), observed) else null,
        clock = { now },
        correlationIdTokenMaxLength = maximum,
        lease = { take ->
            {
                // Zählt jede Leihe außer denen des Archivtransports, der unabhängig vom Aufruf läuft. Kopplung: Der Name
                // ist der des Fadens in ArchiveTransport.start.
                if (Thread.currentThread().name != "archive-delivery") attempts.incrementAndGet()
                take()
            }
        },
    )

    /** Mit [startOnUpdate] löst die Änderung, auf die `warten` wartet, zusätzlich die Definition `folge` aus. */
    fun prepare(app: Basiskomposition, startOnUpdate: Boolean = false) {
        val approval = Freigabe()
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), approval.eintraege)
        val further = if (startOnUpdate) """,
             {"id":"folge","trigger":{"eventType":"ObjectChanged.v2","typeId":"$CONTRACT_TYPE","change":"UPDATED"},
              "steps":[{"stepId":"anfang","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
                        "change":"UPDATED","timeoutSeconds":"60"}]}""" else ""
        val file = """
            {"formatVersion":"1","packageId":"warten","version":"1","schemaRefs":["$CONTRACT_TYPE"],"rules":[],
             "processes":[{"id":"warten","trigger":{"eventType":"ObjectChanged.v2","typeId":"$CONTRACT_TYPE","change":"CREATED"},
              "steps":[{"stepId":"anfang","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
                        "change":"UPDATED","timeoutSeconds":"60"}]}$further]}
        """.trimIndent().encodeToByteArray()
        val caller = context(UUID.randomUUID().toString())
        val stand = app.rules.submit(caller, file, approval.nachweis(tenant, file)).stand
        app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
    }

    private fun create(app: Basiskomposition, correlationId: String): ObjectWriteResult {
        now = now.plusMillis(1)
        return app.commands.create(
            context(correlationId),
            ObjectCreation(UUID.randomUUID().toString(), CONTRACT_TYPE, mapOf("name" to TypedValue.Text("Anlage"))),
        )
    }

    fun update(app: Basiskomposition, previous: ObjectWriteResult, correlationId: String, name: String): ObjectWriteResult {
        now = now.plusMillis(1)
        return app.commands.update(
            context(correlationId),
            ObjectUpdate(UUID.randomUUID().toString(), CONTRACT_TYPE, previous.objectId, previous.version,
                mapOf("name" to TypedValue.Text(name))),
        )
    }

    fun event(app: Basiskomposition, objectId: UUID, change: String, correlationId: String? = null): OutboxEntry =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            outbox.unsent(tx, tenant, null, 100).single {
                it.aggregateId == objectId && it.type == "ObjectChanged.v2" && it.matches(change, correlationId)
            }
        }

    /** Stellt das Ereignis über den Broker zu; ohne Broker verarbeitet `EVENT_PROCESSING` die offenen Zeilen. */
    fun deliverOrProcess(app: Basiskomposition, entry: OutboxEntry) {
        if (broker) deliver(app, entry) else processEvents(app)
    }

    fun processEvents(app: Basiskomposition) {
        assertTrue(app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, work).processed > 0)
    }

    fun deliver(app: Basiskomposition, entry: OutboxEntry, sent: Boolean = true) {
        if (sent) app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertTrue(outbox.markSent(tx, tenant, entry.eventId, now))
        }
        assertEquals(IntakeResult.ACKNOWLEDGE, checkNotNull(app.calculationIntake).receive(
            CalculationGraphFixture.PROCESS_SUBSCRIPTION, InboundMessage(entry.type, entry.headers, entry.body),
        ))
        assertTrue(observed.logs.isEmpty())
    }

    fun wake(app: Basiskomposition, execution: CapturedExecution): ProcessExecutionRef {
        assertEquals(1, app.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
        return execution.take()
    }

    fun start(app: Basiskomposition, correlationId: String): ObjectWriteResult {
        val created = create(app, correlationId)
        val entry = event(app, created.objectId, "CREATED")
        val event = JsonReader.read(entry.body.decodeToString()) as Map<*, *>
        assertEquals(correlationId, event["correlationId"])
        if (broker) deliver(app, entry)
        assertCreation(created.objectId, correlationId)
        return created
    }

    private fun assertCreation(objectId: UUID, correlationId: String) {
        val audited = querySingle(
            "SELECT correlation_id FROM blf_audit WHERE tenant_id = ? AND object_id = ? AND action = 'OBJECT_CREATE'",
            objectId.toString(), read = { it.getString(1) },
        )
        val stored = instance(objectId)
        assertEquals(correlationId, audited)
        assertEquals(correlationId, stored.correlationId)
        assertEquals("RUNNING", stored.status)
        assertEquals("anfang", stored.step)
    }

    fun assertRejected(app: Basiskomposition, correlationId: String) {
        val before = counts()
        val leases = attempts.get()
        val logs = observed.logs.toList()
        val failure = assertThrows<BlfException> { create(app, correlationId) }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, failure.code)
        assertEquals(leases, attempts.get())
        assertEquals(before, counts())
        assertEquals(logs, observed.logs)
        assertEquals("correlationId hat nicht die Form nach SPEC-042 h)", failure.message)
        if (correlationId.length > 1) assertFalse(failure.toString().contains(correlationId))
    }

    /** Die Instanzen des Objekts je Definition. */
    fun instances(objectId: UUID): Map<String, StoredInstance> = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(
            "SELECT instance_id, correlation_id, status, current_step, awaited, definition_id " +
                "FROM blf_process_instance WHERE tenant_id = ? AND subject_id = ?",
        ).use { statement ->
            statement.setString(1, tenant.value)
            statement.setObject(2, objectId)
            statement.executeQuery().use { rows ->
                buildMap { while (rows.next()) check(put(rows.getString(6), storedInstance(rows)) == null) }
            }
        }
    }

    fun ref(instance: StoredInstance) = ProcessExecutionRef(tenant, instance.instanceId, instance.correlationId)

    fun instance(objectId: UUID) = querySingle(
        "SELECT instance_id, correlation_id, status, current_step, awaited FROM blf_process_instance " +
            "WHERE tenant_id = ? AND subject_id = ?", objectId, read = ::storedInstance,
    )

    fun instanceByRef(ref: ProcessExecutionRef) = querySingle(
        "SELECT instance_id, correlation_id, status, current_step, awaited FROM blf_process_instance " +
            "WHERE tenant_id = ? AND instance_id = ?", ref.instanceId, read = ::storedInstance,
    )

    private fun storedInstance(row: ResultSet) = StoredInstance(
        row.getObject(1, UUID::class.java), row.getString(2), row.getString(3), row.getString(4), row.getString(5),
    )

    private fun counts() = listOf("obj_$CONTRACT_TYPE", "blf_audit", "blf_outbox", "blf_process_instance").map { table ->
        querySingle("SELECT count(*) FROM $table WHERE tenant_id = ?") { it.getLong(1) }
    }

    private fun context(correlationId: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("iam-admin"), authenticatedAt = now,
        correlationId = correlationId,
    )

    private fun <T> querySingle(sql: String, vararg args: Any, read: (ResultSet) -> T): T =
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, tenant.value)
                args.forEachIndexed { index, arg -> statement.setObject(index + 2, arg) }
                statement.executeQuery().use { rows ->
                    assertTrue(rows.next(), sql)
                    val result = read(rows)
                    assertFalse(rows.next(), sql)
                    result
                }
            }
        }

    private fun OutboxEntry.matches(change: String, correlationId: String?): Boolean {
        val event = JsonReader.read(body.decodeToString()) as Map<*, *>
        val payload = event["payload"] as Map<*, *>
        return payload["change"] == change && (correlationId == null || event["correlationId"] == correlationId)
    }
}

private data class StoredInstance(
    val instanceId: UUID,
    val correlationId: String,
    val status: String,
    val step: String?,
    val awaited: String,
) {
    fun awaitedEvent(): Pair<Any?, Any?> {
        val event = (JsonReader.read(awaited) as List<*>).single() as Map<*, *>
        return event["eventId"] to event["consumedBy"]
    }
}

private const val CONTRACT_TYPE = "contract_object"
