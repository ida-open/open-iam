package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.UnreadableEvent
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.model.StoreAnswers
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.StepOutcome
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * `EMIT_EVENT` im Prozesskern über den Speichern des Testkits: Die Zeile schreibt `OutboxEventWriter` in dieselbe
 * Datenhaltung wie die Instanz, [ContractFaults] lässt den gemeinsamen Commit scheitern.
 */
internal class ProcessEmitEventTest {

    /** @spec SPEC-402 Nr. 3 */
    @Test
    fun `die neue Instanz erbt auch die Urheber des verbrauchten Ereignisses`() {
        val wait = """{"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2","change":"UPDATED",
            "timeoutSeconds":"60"}"""
        val tenant = started("ursprung", chain().replace(emit("melden"), "$wait,${emit("melden")}"))
        val extra = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "zweite")))
        val event = world.event(subject, "auftrag-1", "UPDATED")
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.process(tx, tenant, OutboxEntry(event.eventId, subject, event.occurredAt, event.type, event.key,
                event.headers, null, event.body, event.messageDigest, extra))
        }
        repeat(5) { kernel.claim(tenant).forEach(kernel::step) }
        val row = rows(tenant).single { it.type == MELDUNG }
        assertEquals(setOf("zustellung", "zweite"), row.causes.actors.map { it.principalId }.toSet())
        val started = world.instances(tenant).filter { world.field(it, "definition_id") in setOf("fest", "ziel") }
        assertEquals(2, started.size)
        for (created in started) {
            assertEquals(CauseSetCodec.write(row.causes), world.field(created, "causes"))
        }
    }


    /** @spec SPEC-465 Nr. 4 */
    @Test
    fun `ohne Typ beginnt allein der offene Auslöser, auch wenn der Instanz das Objekt fehlt`() {
        val tenant = started("typfrei", chain())
        val source = id(instance(tenant))
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertTrue(world.satz.records.update(tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(source)),
                Record(mapOf("subject_id" to RecordValue.Uuid(subject))), Record(mapOf("subject_id" to null))))
        }
        assertEquals(StepOutcome.STEPPED, step(tenant))
        val result = world.instances(tenant)
        assertEquals(listOf("ablauf", "ziel"), result.map { world.field(it, "definition_id") }.sorted())
        val created = result.single { world.field(it, "definition_id") == "ziel" }
        assertEquals("ziel", world.field(created, "definition_id"))
        assertEquals(null, created.fields["subject_id"])
        assertEquals(StepOutcome.STEPPED, step(tenant))
        assertEquals(setOf("ablauf", "ziel", "ende"), world.instances(tenant).map {
            world.field(it, "definition_id")
        }.toSet())
    }

    /** @spec SPEC-005 Nr. 6 */
    @Test
    fun `das Ereignis zählt ab dem Wirkbeginn einschließlich, unabhängig vom Zeitpunkt der Zustellung`() {
        val tenant = world.tenant("zeitgrenze", chain())
        val at = Instant.EPOCH
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            for (time in listOf(at.minusNanos(1), at, at.plusNanos(1))) {
                kernel.start(tx, tenant, world.event(subject, "ursprung", "CREATED", time))
            }
        }
        assertEquals(2, world.instances(tenant).size)
    }

    /** @spec SPEC-005 Nr. 6 */
    @Test
    fun `der Broker beginnt je Nachricht und passender Definition genau einmal ab der Zeitgrenze`() {
        val tenant = world.tenant("brokerzeit", chain())
        val at = Instant.EPOCH
        for ((time, count) in listOf(at.minusNanos(1) to 0, at to 2, at.plusNanos(1) to 4)) {
            val id = UUID.randomUUID()
            val body = CanonicalJson.bytes(mapOf(
                "aggregateId" to subject.toString(), "correlationId" to "broker",
                "payload" to mapOf("instanceId" to UUID(3, 5).toString(), "typeId" to "identity"),
            ))
            repeat(2) {
                world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                    kernel.receive(tx, tenant, id, MELDUNG, body, time, ProcessWorld.CAUSES)
                }
                assertEquals(count, world.instances(tenant).size)
            }
        }
    }


    private fun chain(): String {
        val next = """{"id":"ziel","trigger":{"eventType":"$MELDUNG"},"steps":[${emit("weiter", FREIGABE)}]}"""
        val typed = """{"id":"fest","trigger":{"eventType":"$MELDUNG","typeId":"identity"},
            "steps":[${emit("weiter", FREIGABE)}]}"""
        val end = """{"id":"ende","trigger":{"eventType":"$FREIGABE"},
            "steps":[{"stepId":"zeit","type":"WAIT_FOR_TIMER","durationSeconds":"60"}]}"""
        val other = typed.replace("fest", "fremd").replace("identity", "role")
        return file(emit("melden")).dropLast(2) + ",$next,$typed,$other,$end]}"
    }

    /**
     * @spec SPEC-005 Nr. 6
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-440 Nr. 6 h)
     */
    @Test
    fun `im Commit des Schritts beginnen passende Definitionen, eine zweite Zustellung beginnt sie nicht erneut`() {
        val tenant = started("kette", chain())
        val other = world.tenant("getrennt", chain())
        store(tenant, 4)
        assertEquals(StepOutcome.STEPPED, step(tenant))
        val entry = rows(tenant).single()
        val first = world.instances(tenant)
        assertEquals(setOf("ablauf", "fest", "ziel"), first.map { world.field(it, "definition_id") }.toSet())
        assertEquals(3, first.size)
        assertTrue(first.all { it.fields["subject_id"] == RecordValue.Uuid(subject) })
        assertTrue(world.instances(other).isEmpty())
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, entry)
            kernel.start(tx, tenant, entry)
        }
        assertEquals(first.toSet(), world.instances(tenant).toSet())
        kernel.claim(tenant).forEach { assertEquals(StepOutcome.STEPPED, kernel.step(it)) }
        assertEquals(2, world.instances(tenant).count { world.field(it, "definition_id") == "ende" })
    }

    /** @spec SPEC-462 Nr. 2 c) */
    @Test
    fun `nach der Löschung beginnt die typgebundene Instanz und scheitert erst beim Lesen`() {
        val read = """{"id":"lesen","trigger":{"eventType":"$MELDUNG","typeId":"identity"},
            "steps":[$CHECK],"retryPolicy":{"maxAttempts":"1"}}"""
        val tenant = started("geloescht-fest", file(emit("melden")).dropLast(2) + ",$read]}")
        deleteSubject(tenant)
        assertEquals(StepOutcome.STEPPED, step(tenant))
        val created = world.instances(tenant).single { world.field(it, "definition_id") == "lesen" }
        assertEquals(RecordValue.Uuid(subject), created.fields["subject_id"])
        var readFailure: ErrorCode? = null
        world.beforeEvaluation = { objectId ->
            assertEquals(subject, objectId)
            world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                if (world.objects.find(tx, tenant, "identity", subject, false) == null) {
                    readFailure = ErrorCode.EVALUATION_ERROR
                    throw BlfException(ErrorCode.EVALUATION_ERROR)
                }
            }
        }
        assertEquals(StepOutcome.FAILED, step(tenant))
        assertEquals(ErrorCode.EVALUATION_ERROR, readFailure)
    }

    /** @spec SPEC-462 Nr. 2 c) */
    @Test
    fun `ohne festen Typ bleibt die Kennung des gelöschten Objekts am offenen Beginn`() {
        val open = """{"eventType":"RelationChanged.v2"}"""
        val tenant = world.tenant("geloescht-offen", chain().replace(CREATED, open))
        val relation = UUID(8, 1)
        val body = CanonicalJson.bytes(mapOf(
            "aggregateVersion" to 3L, "correlationId" to "c",
            "payload" to mapOf("sourceId" to subject.toString(), "relationTypeId" to "kante", "change" to "CREATED"),
        ))
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, OutboxEntry(UUID.randomUUID(), relation, world.clock.now(), "RelationChanged.v2",
                "$subject", emptyMap(), null, body, Sha256.hex(body), ProcessWorld.CAUSES))
        }
        deleteSubject(tenant)
        assertEquals(StepOutcome.STEPPED, step(tenant))
        val created = world.instances(tenant).filterNot { world.field(it, "definition_id") == "ablauf" }
        assertEquals("ziel", world.field(created.single(), "definition_id"))
        assertEquals(RecordValue.Uuid(subject), created.single().fields["subject_id"])
    }

    /** @spec SPEC-440 Nr. 6 h) */
    @Test
    fun `ein unlesbares Nutzfeld bricht den Schreiber samt Zeile und Instanz ab`() {
        val tenant = world.tenant("unlesbar", chain())
        val valid = mapOf("instanceId" to UUID.randomUUID().toString())
        for (payload in listOf(emptyMap(), mapOf("instanceId" to "falsch"), valid + ("typeId" to 42))) {
            val event = EventDraft(UUID.randomUUID(), MELDUNG, subject, 1, world.clock.now(), "c",
                subject.toString(), payload, ProcessWorld.CAUSES)
            assertThrows<UnreadableEvent> {
                world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx -> writer.append(tx, tenant, event) }
            }
            assertTrue(rows(tenant).isEmpty())
            assertTrue(world.instances(tenant).isEmpty())
        }
    }

    private fun deleteSubject(tenant: TenantId) {
        store(tenant, 1)
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertTrue(world.objects.delete(tx, tenant, "identity", subject, 1))
        }
    }

    private val world = ProcessWorld(eventTypes = TYPES)
    private val subject = UUID(7, 1)

    /** Wirkt in der Transaktion des Schritts, nachdem die Zeile angehängt ist. */
    private var afterAppend: () -> Unit = {}
    private val writer = EventWriter { tx, tenantId, event ->
        world.eventWriter().append(tx, tenantId, event)
        afterAppend()
    }
    private var kernel = world.kernel(eventWriter = writer)

    /** Läuft einmal nach dem Anhängen, wenn der Schritt seinen Ausgang schreibt. */
    private fun atExit(action: () -> Unit) {
        afterAppend = {
            world.beforeTime = {
                world.beforeTime = {}
                action()
            }
        }
    }

    /** Ein Objekt des Typs `identity` in [version]; jeder Fall wertet allein Typ und Version aus. */
    private fun store(tenant: TenantId, version: Long) =
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            world.objects.insert(tx, tenant, ObjectInstance(tenant, subject, "identity", "1", version, emptyMap()),
                causes = mapOf("${'$'}id" to ProcessWorld.CAUSES))
        }

    private fun start(tenant: TenantId, correlation: String = "auftrag-1", id: UUID = subject) =
        world.start(kernel, tenant, id, correlation, "CREATED")

    private fun started(name: String, file: String): TenantId = world.tenant(name, file).also { start(it) }

    private fun step(tenant: TenantId) = kernel.step(kernel.claim(tenant).single())

    private fun instance(tenant: TenantId) = world.instances(tenant).single()

    private fun state(row: Record) = world.field(row, "status") to world.field(row, "current_step")

    private fun attempts(row: Record) = (row.fields.getValue("step_attempts") as TypedValue.Integer).value

    private fun id(row: Record) = (row.fields.getValue("instance_id") as RecordValue.Uuid).value

    private fun dueAt(row: Record) = (row.fields.getValue("next_run_at") as RecordValue.DateTime).value

    private fun rows(tenant: TenantId) = world.outboxRows(tenant)

    private fun body(entry: OutboxEntry) = JsonReader.read(entry.body.decodeToString()) as Map<*, *>

    private fun setState(tenantId: TenantId, state: TenantState) =
        world.satz.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            val previous = checkNotNull(world.satz.tenants.find(tx, tenantId, LockMode.EXCLUSIVE))
            val next = previous.copy(state = state, version = previous.version + 1)
            world.satz.tenants.update(tx, next, previous.version)
        }

    /**
     * Umschlag, Inhalt und Schlüssel der Zeile; das Objekt steht seit dem Auslöser (Version 1) in Version 4.
     *
     * @spec SPEC-465 Nr. 1 und 4
     */
    @Test
    fun `das Ereignis trägt das Objekt der Instanz in der Version beim Schritt`() {
        val tenant = started("umschlag", file(emit("melden")))
        store(tenant, 4)

        assertEquals(StepOutcome.STEPPED, step(tenant))

        val entry = rows(tenant).single()
        assertEquals(listOf(MELDUNG, subject, "$subject"), listOf(entry.type, entry.aggregateId, entry.key))
        assertEquals(mapOf("tenantId" to tenant.value, "messageId" to "${entry.eventId}"), entry.headers)
        assertEquals(mapOf(
            "tenantId" to tenant.value, "eventId" to "${entry.eventId}", "type" to MELDUNG,
            "aggregateId" to "$subject", "aggregateVersion" to 4L, "occurredAt" to "2026-03-01T08:00:00.000Z",
            "correlationId" to "auftrag-1", "payload" to mapOf(
                "definitionId" to "ablauf", "instanceId" to "${id(instance(tenant))}", "typeId" to "identity",
            ),
        ), body(entry))
        assertEquals("COMPLETED", world.field(instance(tenant), "status"))
    }

    /**
     * `occurredAt` ist der Zeitpunkt des Schritts, 90 Sekunden nach dem Auslöser, im Rumpf und in der Zeile.
     *
     * @spec SPEC-465 Nr. 1 occurredAt
     */
    @Test
    fun `das Ereignis trägt den Zeitpunkt des Schritts`() {
        val tenant = started("zeitpunkt", file(emit("melden")))
        world.offset += Duration.ofSeconds(90)

        assertEquals(StepOutcome.STEPPED, step(tenant))

        val entry = rows(tenant).single()
        assertEquals("2026-03-01T08:01:30.000Z", body(entry)["occurredAt"])
        assertEquals(Instant.parse("2026-03-01T08:01:30Z"), entry.occurredAt)
    }

    /** @spec SPEC-465 Nr. 4 Instanz ohne Objekt */
    @Test
    fun `eine Instanz ohne Objekt nennt sich selbst und keinen Typ`() {
        val tenant = started("ohne-objekt", file(emit("melden")))
        val id = id(instance(tenant))
        world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertTrue(world.satz.records.update(tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(id)),
                Record(mapOf("subject_id" to RecordValue.Uuid(subject))), Record(mapOf("subject_id" to null))))
        }

        assertEquals(StepOutcome.STEPPED, step(tenant))

        val entry = rows(tenant).single()
        assertEquals(id to "$id", entry.aggregateId to entry.key)
        assertEquals(1L, body(entry)["aggregateVersion"])
        assertEquals(mapOf("definitionId" to "ablauf", "instanceId" to "$id"), body(entry)["payload"])
    }

    /**
     * `typeId` ist der Typ des bestehenden Objekts, nach dem Löschen der, den der Auslöser festlegt; ohne feststehenden
     * Typ fehlt das Feld. Objekt bleibt die Identität der Zuweisung bzw. die Quelle der Relation.
     *
     * @spec SPEC-465 Nr. 4 typeId und Objekt der Instanz
     */
    @Test
    fun `Objekt, Version und Typ folgen dem Auslöser und dem Bestand`() {
        val changed = "ObjectChanged.v2" to mapOf("typeId" to "identity", "change" to "UPDATED")
        val role = ROLE to mapOf("identityId" to "$subject")
        val relation = "RelationChanged.v2" to
            mapOf("sourceId" to "$subject", "relationTypeId" to "kante", "change" to "CREATED")
        val cases = listOf(
            Triple("objekt", changed, ""","typeId":"identity"""") to "identity",
            Triple("rolle", role, "") to "identity",
            Triple("relation", relation, ""","relationTypeId":"kante"""") to "identity",
            Triple("relation-offen", relation, "") to null,
        )
        for ((case, afterDeletion) in cases) for (exists in listOf(true, false)) {
            val (name, event, filter) = case
            val label = "$name $exists"
            val tenant = world.tenant("$name-$exists",
                file(emit("melden"), trigger = """{"eventType":"${event.first}"$filter}"""))
            if (exists) store(tenant, 3)
            val aggregate = if (event == changed) subject else UUID(8, 1)
            val body = CanonicalJson.bytes(mapOf(
                "aggregateVersion" to 9L, "correlationId" to "c", "payload" to event.second,
            ))
            world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                kernel.start(tx, tenant, OutboxEntry(UUID.randomUUID(), aggregate, world.clock.now(), event.first,
                    "$subject", emptyMap(), null, body, Sha256.hex(body), ProcessWorld.CAUSES))
            }

            assertEquals(StepOutcome.STEPPED, step(tenant), label)

            val entry = rows(tenant).single()
            assertEquals(subject to "$subject", entry.aggregateId to entry.key, label)
            assertEquals(if (exists) 3L else 1L, body(entry)["aggregateVersion"], label)
            val payload = body(entry)["payload"] as Map<*, *>
            val type = if (exists) "identity" else afterDeletion
            val keys = setOf("definitionId", "instanceId") + listOfNotNull(type?.let { "typeId" })
            assertEquals(keys, payload.keys, label)
            assertEquals(type, payload["typeId"], label)
        }
    }

    /**
     * V4: Die Lesung des Subjekts liefert ein Objekt eines anderen Mandanten mit eigenem Typ und eigener Version. Das
     * Ereignis gleicht dem ohne bestehendes Objekt, auch wenn erst die Lesung den Typ bestimmt.
     *
     * @spec SPEC-300 Nr. 5 und 6 Objekt nach Kennung
     * @spec SPEC-465 Nr. 4 aggregateVersion und typeId ohne bestehendes Objekt
     */
    @Test
    fun `ein fremdes Objekt gilt dem Ereignis als nicht bestehend`() {
        for (typed in listOf(true, false)) {
            val events = listOf<(ObjectInstance?) -> ObjectInstance?>(
                { null }, { it?.copy(tenantId = TenantId("anderer"), typeId = "fremd", version = 77) },
            ).mapIndexed { index, row ->
                val tenant = reading("fremd-$typed-$index", typed, row)
                assertEquals(List(index) { StoreAnswers.FOREIGN_ROW }, storeMessages {
                    assertEquals(StepOutcome.STEPPED, step(tenant), "$typed $index")
                })
                val entry = rows(tenant).single()
                assertEquals(subject to "$subject", entry.aggregateId to entry.key)
                body(entry)["aggregateVersion"] to (body(entry)["payload"] as Map<*, *>).minus("instanceId")
            }
            val payload = mapOf("definitionId" to "ablauf") + if (typed) mapOf("typeId" to "identity") else emptyMap()
            assertEquals(listOf(1L to payload, 1L to payload), events, "$typed")
        }
    }

    /**
     * V4a: Ein eigenes Objekt anderer Kennung oder anderen Typs beendet den Versuch ohne Ereignis.
     *
     * @spec SPEC-441 Nr. 1 a)
     */
    @Test
    fun `ein eigenes Objekt anderer Kennung oder anderen Typs erzeugt kein Ereignis`() {
        val wrong = listOf<(ObjectInstance?) -> ObjectInstance?>(
            { it?.copy(id = UUID(7, 9)) }, { it?.copy(typeId = "role") },
        )
        wrong.forEachIndexed { index, row ->
            val tenant = reading("vertragswidrig-$index", true, row)
            assertEquals(listOf(StoreAnswers.BROKEN), storeMessages {
                assertEquals(StepOutcome.RETRY, step(tenant), "$index")
            })
            assertEquals(emptyList<OutboxEntry>(), rows(tenant), "$index")
            assertEquals("RUNNING" to "melden", state(instance(tenant)), "$index")
        }
    }

    /**
     * Ein Mandant mit fälligem Ereignisschritt am gespeicherten Subjekt der Version 3, dessen Lesung [row] verändert.
     * Mit [typed] legt der Auslöser den Typ fest.
     */
    private fun reading(name: String, typed: Boolean, row: (ObjectInstance?) -> ObjectInstance?): TenantId {
        val trigger = if (typed) CREATED else """{"eventType":"RelationChanged.v2"}"""
        val tenant = world.tenant(name, file(emit("melden"), trigger = trigger))
        store(tenant, 3)
        kernel = world.kernel(eventWriter = writer, objects = object : ObjectStoreReads by world.objects {
            override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
                row(world.objects.find(tx, tenantId, typeId, objectId, forUpdate))
        })
        if (typed) start(tenant, "auftrag-1", subject)
        else world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val body = CanonicalJson.bytes(mapOf(
                "aggregateVersion" to 9L, "correlationId" to "c",
                "payload" to mapOf("sourceId" to "$subject", "relationTypeId" to "kante", "change" to "CREATED"),
            ))
            kernel.start(tx, tenant, OutboxEntry(UUID.randomUUID(), UUID(8, 1), world.clock.now(),
                "RelationChanged.v2", "$subject", emptyMap(), null, body, Sha256.hex(body), ProcessWorld.CAUSES))
        }
        return tenant
    }

    /**
     * Die Urheber eines gelesenen Stands zählen allein, wenn ein `BRANCH` auf dem Weg über das Resultat entscheidet;
     * die eines verbrauchten Ereignisses trägt die Instanz.
     *
     * @spec SPEC-402 Nr. 7 e)
     */
    @Test
    fun `die Urheber sind die der Instanz und der Regeln am BRANCH des Wegs`() {
        val w = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "w")))
        val unknown = CauseSet.of(setOf(CauseOrigin.OPERATION), setOf(ActorRecord("test", "w")), unknown = true)
        fun emitted(name: String, steps: String, reads: CauseSet, before: (TenantId) -> Unit = {}): CauseSet {
            world.ruleReads = reads
            val tenant = started(name, file(steps))
            before(tenant)
            repeat(5) { kernel.claim(tenant).forEach(kernel::step) }
            return rows(tenant).single().causes
        }
        fun actors(set: CauseSet) = set.actors.map { it.principalId }.toSet() to set.unknown

        assertEquals(setOf("zustellung") to false, actors(emitted("ohne-branch", "$CHECK,${emit("melden")}", w)))
        val branch = """$CHECK,{"stepId":"weg","type":"BRANCH","on":"check","then":"melden","otherwise":"END"},
            ${emit("melden")}"""
        assertEquals(setOf("zustellung", "w") to false, actors(emitted("mit-branch", branch, w)))
        assertEquals(setOf("zustellung", "w") to true, actors(emitted("mit-unknown", branch, unknown)))

        val v = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "v")))
        val waiting = """{"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2","change":"UPDATED",
            "timeoutSeconds":"60"},$branch"""
        assertEquals(setOf("zustellung", "v", "w") to false, actors(emitted("nach-ereignis", waiting, w) { tenant ->
            val event = world.event(subject, "auftrag-1", "UPDATED")
            world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                kernel.process(tx, tenant, OutboxEntry(event.eventId, subject, event.occurredAt, event.type, event.key,
                    event.headers, null, event.body, event.messageDigest, v))
            }
        }))
    }

    /**
     * Zwei `BRANCH` über die Resultate zweier Regeln führen zum Ereignis; es trägt die Urheber beider Regeln.
     *
     * @spec SPEC-402 Nr. 7 e) jedes BRANCH auf dem Weg
     */
    @Test
    fun `die Urheber der Regeln an jedem BRANCH des Wegs zählen`() {
        world.ruleReads = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "erste")))
        world.furtherRules["nochmal"] = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "zweite")))
        val tenant = started("zwei-branch", file("""$CHECK,
            {"stepId":"weg","type":"BRANCH","on":"check","then":"nochmal","otherwise":"END"},
            {"stepId":"nochmal","type":"EVALUATE_RULE","ruleId":"observe"},
            {"stepId":"gabel","type":"BRANCH","on":"nochmal","then":"melden","otherwise":"END"},${emit("melden")}"""))
        repeat(5) { kernel.claim(tenant).forEach(kernel::step) }

        val causes = rows(tenant).single().causes
        assertEquals(setOf("zustellung", "erste", "zweite"), causes.actors.map { it.principalId }.toSet())
    }

    /** @spec SPEC-462 Schritttabelle EMIT_EVENT */
    @Test
    fun `zwei Schritte erzeugen je Commit ein Ereignis mit eigener Kennung`() {
        for ((name, second) in listOf("gleicher-typ" to MELDUNG, "anderer-typ" to FREIGABE)) {
            val tenant = started(name, file("${emit("erster")},${emit("zweiter", second)}"))

            assertEquals(StepOutcome.STEPPED, step(tenant), name)
            assertEquals(listOf(MELDUNG), rows(tenant).map { it.type }, name)
            assertEquals("RUNNING" to "zweiter", state(instance(tenant)), name)

            assertEquals(StepOutcome.STEPPED, step(tenant), name)
            assertEquals(listOf(MELDUNG, second).sorted(), rows(tenant).map { it.type }.sorted(), name)
            assertEquals(2, rows(tenant).map { it.eventId }.toSet().size, name)
            assertEquals("COMPLETED", world.field(instance(tenant), "status"), name)
        }
    }

    /** @spec SPEC-462 Nr. 1 Weg über das gewählte Ziel */
    @Test
    fun `allein das gewählte Ziel eines BRANCH erzeugt sein Ereignis`() {
        for ((matches, type) in listOf(true to MELDUNG, false to FREIGABE)) {
            world.ruleMatches = matches
            val tenant = started("ziel-$matches", file(
                """$CHECK,{"stepId":"weg","type":"BRANCH","on":"check","then":"ja","otherwise":"nein"},
                ${emit("ja", next = "END")},${emit("nein", FREIGABE)}""",
            ))
            repeat(4) { kernel.claim(tenant).forEach(kernel::step) }
            assertEquals(listOf(type), rows(tenant).map { it.type }, "$matches")
            assertEquals("COMPLETED", world.field(instance(tenant), "status"), "$matches")
        }
    }

    /**
     * Der Schritt verlangt keine Auswertung und liest von seinem Objekt allein Typ und Version, keinen Attributwert.
     *
     * @spec SPEC-457 Nr. 1
     */
    @Test
    fun `der Schritt ruft keine Auswertung und liest keinen Attributwert`() {
        val sealed = object : AbstractMap<String, ObjectValue>() {
            override val entries: Set<Map.Entry<String, ObjectValue>> get() = error("Attributwert gelesen")
        }
        val objects = object : ObjectStoreReads by world.objects {
            override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
                world.objects.find(tx, tenantId, typeId, objectId, forUpdate)?.copy(properties = sealed)
        }
        world.evaluationFails = true
        val tenant = started("ohne-auswertung", file(emit("melden")))
        store(tenant, 2)
        val reading = world.kernel(objects = objects)

        assertEquals(StepOutcome.STEPPED, reading.step(reading.claim(tenant).single()))

        assertEquals(2L, body(rows(tenant).single())["aggregateVersion"])
        assertEquals(emptyList<String>(), world.evaluated)
    }

    /** @spec SPEC-462 Schritttabelle EMIT_EVENT, Ports beim Bau */
    @Test
    fun `ein deklarierter Typ verlangt beim Bau Ereignisschreiber und Objektlesung`() {
        for (build in listOf({ world.kernel(eventWriter = null) }, { world.kernel(objects = null) })) {
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, assertThrows<BlfException> { build() }.code)
        }
        world.kernel(eventTypes = TYPES.filterNot { it.declared }, eventWriter = null, objects = null)
    }

    /** @spec SPEC-465 Nr. 1 Mandant der Zeile */
    @Test
    fun `ein Mandant mit gleicher Korrelation und Definition bekommt keine Zeile`() {
        val first = started("a", file(emit("melden")))
        val second = started("b", file(emit("melden")))

        assertEquals(StepOutcome.STEPPED, step(second))

        assertEquals(emptyList<OutboxEntry>(), rows(first))
        assertEquals("b", body(rows(second).single())["tenantId"])
        assertEquals("RUNNING" to "melden", state(instance(first)))
    }

    /** @spec SPEC-462 Nr. 7 */
    @Test
    fun `ein Fehler nach dem Anhängen hinterlässt keine Zeile und zählt den Versuch`() {
        val tenant = started("fehler", chain())
        store(tenant, 4)
        atExit { error("eingespielt") }

        assertEquals(StepOutcome.RETRY, step(tenant))

        assertEquals(emptyList<OutboxEntry>(), rows(tenant))
        assertEquals("RUNNING" to "melden", state(instance(tenant)))
        assertEquals(1L, attempts(instance(tenant)))
        afterAppend = {}
        due(tenant)
        assertEquals(StepOutcome.STEPPED, step(tenant))
        assertEquals(MELDUNG, rows(tenant).single().type)
        val definitions = world.instances(tenant).map { world.field(it, "definition_id") }
        assertEquals(listOf("ablauf", "fest", "ziel"), definitions.sorted())
    }

    /** @spec SPEC-441 Nr. 2 e) */
    @Test
    fun `ein gescheiterter Commit schreibt weder Zeile noch Schrittausgang`() {
        for ((kind, outcome) in listOf(
            TransactionFailed.Kind.CONFLICT to StepOutcome.STEPPED,
            TransactionFailed.Kind.UNAVAILABLE to StepOutcome.RETRY,
        )) {
            val tenant = started("commit-$kind", file(emit("melden")))
            var appended = 0
            atExit {
                assertEquals(emptyList<Any>(), committed(tenant), "$kind")
                if (appended++ == 0) world.satz.database.faults.failNextCommit(kind)
            }
            assertEquals(outcome, step(tenant), "$kind")
            if (outcome == StepOutcome.RETRY) {
                assertEquals(emptyList<OutboxEntry>(), rows(tenant), "$kind")
                assertEquals("RUNNING" to "melden", state(instance(tenant)), "$kind")
                due(tenant)
                assertEquals(StepOutcome.STEPPED, step(tenant), "$kind")
            }
            assertEquals(2, appended, "$kind")
            assertEquals(1, rows(tenant).size, "$kind")
            assertEquals("COMPLETED", world.field(instance(tenant), "status"), "$kind")
        }
    }

    private fun committed(tenant: TenantId) =
        world.satz.database.committedEntries("outbox").filterKeys { it.tenant == tenant.value }.values.toList()

    /** @spec SPEC-441 Nr. 2 e) OUTCOME_UNKNOWN */
    @Test
    fun `nach verlorener Bestätigung entsteht kein zweites Ereignis`() {
        val tenant = started("bestaetigung", file("${emit("erster")},${emit("zweiter")}"))
        val claimed = kernel.claim(tenant).single()
        afterAppend = { world.satz.database.faults.failNextCommit(TransactionFailed.Kind.OUTCOME_UNKNOWN) }

        assertEquals(StepOutcome.DISCARDED, kernel.step(claimed))
        afterAppend = {}
        assertEquals(StepOutcome.DISCARDED, kernel.step(claimed))

        assertEquals(1, rows(tenant).size)
        assertEquals("RUNNING" to "zweiter", state(instance(tenant)))
        assertEquals(0L, attempts(instance(tenant)))
        assertEquals(StepOutcome.STEPPED, step(tenant))
        assertEquals(2, rows(tenant).size)
    }

    /** @spec SPEC-454 Nr. 3 c) */
    @Test
    fun `mit im Schritt abgelaufener Lease entsteht kein Ereignis`() {
        val tenant = started("lease-ablauf", file(emit("melden")))
        val claimed = kernel.claim(tenant).single()
        afterAppend = { world.offset += LEASE }

        assertEquals(StepOutcome.DISCARDED, kernel.step(claimed))

        assertEquals(emptyList<OutboxEntry>(), rows(tenant))
        assertEquals("RUNNING" to "melden", state(instance(tenant)))
    }

    /** @spec SPEC-454 Nr. 3 b) und c) */
    @Test
    fun `nach neuer Übernahme wirkt allein der neue Halter, advance danach nicht mehr`() {
        val tenant = started("lease-neu", file(emit("melden")))
        val first = kernel.claim(tenant).single()
        world.offset += LEASE
        val other = world.kernel()
        val second = other.claim(tenant).single()

        assertEquals(StepOutcome.DISCARDED, kernel.step(first))
        assertEquals(emptyList<OutboxEntry>(), rows(tenant))
        assertEquals(StepOutcome.STEPPED, other.step(second))
        assertEquals(1, rows(tenant).size)

        val ref = ProcessExecutionRef(tenant, second.instanceId, second.correlationId)
        assertEquals(listOf(ProcessNext.DONE, ProcessNext.DONE), listOf(kernel, other).map { it.advance(ref).next })
        assertEquals(1, rows(tenant).size)
    }

    /** @spec SPEC-462 Nr. 7 */
    @Test
    fun `ein dauerhafter Fehler endet nach der Zahl der Versuche ohne Ereignis`() {
        for ((name, policy, attempts) in listOf(
            Triple("vorgabe", "", 8), Triple("ein-versuch", ""","retryPolicy":{"maxAttempts":"1"}""", 1),
        )) {
            val tenant = started("dauer-$name", file(emit("melden"), policy = policy))
            var tried = 0
            afterAppend = { tried++; error("eingespielt") }
            repeat(attempts) { index ->
                val outcome = step(tenant)
                val expected = if (index == attempts - 1) StepOutcome.FAILED else StepOutcome.RETRY
                assertEquals(expected, outcome, "$name $index")
                if (outcome == StepOutcome.RETRY) {
                    assertTrue(dueAt(instance(tenant)) > world.clock.now(), "$name $index")
                    assertEquals(0, kernel.claim(tenant).size, "$name $index")
                    due(tenant)
                }
            }
            assertEquals(attempts, tried, name)
            assertEquals("FAILED", world.field(instance(tenant), "status"), name)
            assertEquals(emptyList<OutboxEntry>(), rows(tenant), name)
        }
    }

    /** @spec SPEC-462 Nr. 7 stepTimeoutSeconds */
    @Test
    fun `ein Schritt über seiner Frist erzeugt nichts und verbraucht Versuche`() {
        val tenant = started("frist", file(emit("melden"),
            policy = ""","retryPolicy":{"maxAttempts":"2"},"timeoutPolicy":{"stepTimeoutSeconds":"5"}"""))
        afterAppend = { world.offset += Duration.ofSeconds(5) }
        repeat(2) { assertEquals(StepOutcome.DISCARDED, step(tenant), "$it") }

        assertEquals(0, kernel.claim(tenant).size)

        assertEquals("FAILED", world.field(instance(tenant), "status"))
        assertEquals(emptyList<OutboxEntry>(), rows(tenant))
    }

    /** @spec SPEC-454 Nr. 3 a) */
    @Test
    fun `im gesperrten Mandanten ruht der Schritt`() {
        val tenant = world.tenant("gesperrt", file(emit("melden")))
        start(tenant)
        setState(tenant, TenantState.SUSPENDED)
        assertEquals(0, kernel.claim(tenant).size)
        assertEquals(0L, attempts(instance(tenant)))
        setState(tenant, TenantState.ACTIVE)
        val claimed = kernel.claim(tenant).single()
        setState(tenant, TenantState.SUSPENDED)

        assertEquals(StepOutcome.RESTING, kernel.step(claimed))
        assertEquals(emptyList<OutboxEntry>(), rows(tenant))

        setState(tenant, TenantState.ACTIVE)
        assertEquals(StepOutcome.STEPPED, kernel.step(claimed))
        assertEquals(1, rows(tenant).size)
    }

    /** @spec SPEC-005 Nr. 4 */
    @Test
    fun `ein vor der Wirkung festgelegter Abbruch verhindert das Ereignis`() {
        val tenant = started("abbruch", file(emit("melden")))
        val claimed = kernel.claim(tenant).single()
        world.activate(tenant, """{"formatVersion":"1","packageId":"meldung","version":"2","schemaRefs":["identity"],
            "rules":[],"processes":[],"processAborts":[{"definitionId":"ablauf"}]}""", Actor("test", "abbruch"))

        assertEquals(StepOutcome.ABORTED, kernel.step(claimed))

        assertEquals("ABORTED", world.field(instance(tenant), "status"))
        assertEquals(1, world.audited.count { it.action == "PROCESS_INSTANCE_ABORT" })
        assertEquals(emptyList<OutboxEntry>(), rows(tenant))
    }

    /**
     * Nach dem Absturz im letzten Versuch endet die Instanz ohne Auswertung und ohne Ereignis; die Übernahme der
     * zweiten fälligen Instanz des Mandanten gelingt in demselben Lauf.
     *
     * @spec SPEC-457 Nr. 1
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `die abgelaufene Lease des letzten Versuchs hält keine andere Instanz auf`() {
        for ((name, policy, attempts) in listOf(
            Triple("vorgabe", "", 8), Triple("ein-versuch", ""","retryPolicy":{"maxAttempts":"1"}""", 1),
        )) {
            world.evaluationFails = true
            val tenant = started("absturz-$name", file(emit("melden"), policy = policy))
            val crashed = id(instance(tenant))
            repeat(attempts) {
                assertEquals(crashed, kernel.claim(tenant).single().instanceId, "$name $it")
                world.offset += LEASE
            }
            world.offset += java.time.Duration.ofSeconds(1)
            start(tenant, "auftrag-2", UUID(7, 2))

            assertEquals(WorkResult(1, false), kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)))

            val states = world.instances(tenant).associate { (id(it) == crashed) to world.field(it, "status") }
            assertEquals(mapOf(true to "FAILED", false to "COMPLETED"), states, name)
            assertEquals(listOf("auftrag-2"), rows(tenant).map { body(it)["correlationId"] }, name)
            assertEquals(emptyList<String>(), world.evaluated, name)
        }
    }

    /**
     * Ein Kern ohne die Deklaration des gebundenen Stands übernimmt die Instanz nicht und wiederholt sie ohne Versuch.
     *
     * @spec SPEC-005 Nr. 5 b)
     * @spec SPEC-124 Übernahme nicht möglich
     */
    @Test
    fun `ohne die Deklaration des aktiven Stands bleibt die Instanz stehen`() {
        val tenant = started("deklaration", file(emit("melden")))
        val before = instance(tenant)
        val without = world.kernel(eventTypes = TYPES.filterNot { it.type == MELDUNG })

        assertEquals(0, without.claim(tenant).size)

        assertEquals(world.deferred(tenant, before), instance(tenant))
        assertEquals(emptyList<OutboxEntry>(), rows(tenant))
        due(tenant)
        val restarted = world.kernel()
        assertEquals(StepOutcome.STEPPED, restarted.step(restarted.claim(tenant).single()))
        assertEquals(1, rows(tenant).size)
    }

    /** Stellt die Uhr auf die nächste Fälligkeit der Instanz. */
    private fun due(tenant: TenantId) {
        world.offset = Duration.between(ProcessWorld.START, dueAt(instance(tenant)))
    }

    private fun emit(stepId: String, type: String = MELDUNG, next: String? = null) =
        """{"stepId":"$stepId","type":"EMIT_EVENT","eventType":"$type"${next?.let { ""","next":"$it"""" }.orEmpty()}}"""

    private fun file(steps: String, trigger: String = CREATED, policy: String = "") =
        """{"formatVersion":"1","packageId":"meldung","version":"1","schemaRefs":["identity","role"],
        "rules":[{"ruleId":"observe","typeId":"identity",
          "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
        "processes":[{"id":"ablauf","trigger":$trigger,"steps":[$steps]$policy}]}"""

    private companion object {
        const val MELDUNG = "Gemeldet.v1"
        const val FREIGABE = "Freigegeben.v1"
        const val ROLE = "RoleAssignmentChanged.v1"
        const val CREATED = """{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"}"""
        const val CHECK = """{"stepId":"check","type":"EVALUATE_RULE","ruleId":"observe"}"""
        val TYPES = listOf(EventTypeDeclaration(ROLE, declared = false),
            EventTypeDeclaration(MELDUNG, declared = true), EventTypeDeclaration(FREIGABE, declared = true))

        /** Vorgabe der Lease eines Schritts ohne `timeoutPolicy`. */
        val LEASE: Duration = Duration.ofSeconds(300)
    }
}
