package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RangeDefinition
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SchemaViolation
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Sha256
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import java.lang.reflect.Proxy
import java.math.BigDecimal
import java.math.BigInteger
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class ObjectComponentTest {
    private val state = InMemoryState().apply { tenants += TenantId("a"); tenants += TenantId("b") }
    private val unitOfWork = InMemoryUnitOfWork(state)
    private val outbox = InMemoryOutbox(state)
    private val audit = InMemoryAudit(state)
    private val authorization = PermissionAuthorization(state)
    private val portableSnapshot = SchemaSnapshot(
        "identity", "", listOf(
            PropertyDefinition("given_name", DataType.TEXT, required = true),
            PropertyDefinition("email", DataType.TEXT),
            PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(6, 2),
                range = RangeDefinition("-25", "25")),
            PropertyDefinition("dueDate", DataType.DATE),
            PropertyDefinition("scheduledAt", DataType.DATETIME),
            PropertyDefinition("phase", DataType.ENUM, enumValues = listOf("OPEN", "CLOSED")),
            PropertyDefinition("labels", DataType.LIST, elementType = DataType.TEXT, size = SizeDefinition(null, 3)),
            PropertyDefinition("numbers", DataType.LIST, elementType = DataType.INTEGER),
            PropertyDefinition("key", DataType.UUID),
            PropertyDefinition("label", DataType.TEXT, calculated = true),
        ), emptyList(),
    )
    private val catalog = CatalogView { typeId -> portableSnapshot.takeIf { it.typeId == typeId } }
    private val component = component()

    private fun component(correlationIds: CorrelationIdForm = CorrelationIdForm()) = ObjectComponent(
        unitOfWork, InMemoryObjects(state), OutboxEventWriter(outbox), authorization, audit, catalog,
        listOf(RecordingParticipant(state)), { Instant.parse("2026-12-01T10:00:00Z") },
        ledger = InMemoryLedger(state), counters = SharedCounter, correlationIds = correlationIds,
        standCauses = InMemoryStandCauses(state),
    )

    private fun context(tenant: String?, vararg permissions: String) = SecurityContext(
        principalId = "p1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant, identityId = null,
        permissions = permissions.toSet(), authenticatedAt = Instant.EPOCH, correlationId = UUID.randomUUID().toString(),
    )

    private val writer = context("a", "object.create", "object.update", "object.read")

    private fun create(name: String = "Ada") =
        component.create(writer, ObjectCreation("c-1", "identity", mapOf("given_name" to TypedValue.Text(name))))

    private val firstMicro = Instant.parse("2026-01-03T08:30:45.123456135Z")
    private val sameMicro = Instant.parse("2026-01-03T08:30:45.123456987Z")
    private val nextMicro = Instant.parse("2026-01-03T08:30:45.123457000Z")
    private val storedMicro = Instant.parse("2026-01-03T08:30:45.123456Z")

    private fun portableCreation() = ObjectCreation("portable", "identity", mapOf(
        "given_name" to TypedValue.Text("Ada"),
        "amount" to ObjectValue.Decimal(BigDecimal("12.50")),
        "dueDate" to ObjectValue.Date(LocalDate.parse("2026-01-03")),
        "scheduledAt" to ObjectValue.DateTime(firstMicro),
        "phase" to TypedValue.Text("OPEN"),
        "labels" to ObjectValue.TextList(listOf("alpha-neu", "beta-neu")),
        "numbers" to ObjectValue.IntegerList(listOf(6L, 7L)),
        "key" to TypedValue.Text("00000000-0000-0000-0000-000000000001"),
    ))

    @Test
    fun `der Objektport haelt alle Wertarten und gibt sie nicht im ObjectChanged Ereignis aus`() {
        val command = portableCreation()
        val created = component.create(writer, command)
        val expected = command.properties + ("scheduledAt" to ObjectValue.DateTime(storedMicro))
        assertEquals(expected, authorization.questions.last().resource.proposed)
        assertEquals(expected, component.get(writer, "identity", created.objectId).properties)
        val body = state.outbox.single().second.body.decodeToString()
        assertTrue("\"payload\":{\"change\":\"CREATED\",\"typeId\":\"identity\"}" in body)
        for (marker in listOf("alpha-neu", "12.5", "2026-01-03", "OPEN", "scheduledAt")) {
            assertTrue(marker !in body)
        }
    }

    @Test
    fun `native Digestwerte verwenden ihre Wertart und die genaue kanonische Darstellung`() {
        component.create(writer, portableCreation())
        val expected = """{"properties":{"amount":{"decimal":12.5},"dueDate":{"date":"2026-01-03"},"given_name":"Ada",""" +
            """"key":"00000000-0000-0000-0000-000000000001","labels":{"textList":["alpha-neu","beta-neu"]},""" +
            """"numbers":{"integerList":[6,7]},"phase":"OPEN","scheduledAt":{"dateTime":"2026-01-03T08:30:45.123456Z"}},""" +
            """"relations":[],"schemaVersion":null,"typeId":"identity"}"""
        assertEquals(Sha256.hex(expected), state.commands.values.single().first.digest)
    }

    @Test
    fun `Replay haelt Listenfolge und UTC Mikrosekunde und fragt die portablen Werte erneut`() {
        val command = portableCreation()
        val created = component.create(writer, command)
        val same = command.copy(properties = command.properties + ("scheduledAt" to ObjectValue.DateTime(sameMicro)))
        assertEquals(created, component.create(writer, same))
        assertEquals(command.properties + ("scheduledAt" to ObjectValue.DateTime(storedMicro)),
            authorization.questions.last().resource.proposed)
        val changes = mapOf(
            "scheduledAt" to ObjectValue.DateTime(nextMicro),
            "labels" to ObjectValue.TextList(listOf("beta-neu", "alpha-neu")),
        )
        for (change in changes) {
            val error = assertThrows<BlfException> {
                component.create(writer, command.copy(properties = command.properties + change.toPair()))
            }
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, error.code)
        }
        assertEquals(1, state.outbox.size)
        assertEquals(ObjectValue.DateTime(storedMicro), component.get(writer, "identity", created.objectId)
            .properties["scheduledAt"])
    }

    @Test
    fun `Replay vergleicht neue Wertfamilien selbst bei gleicher innerer JSON Form`() {
        val command = portableCreation().let {
            it.copy(properties = it.properties + ("labels" to ObjectValue.TextList(emptyList())))
        }
        component.create(writer, command)
        val authorized = authorization.questions.size
        val differentFamilies = listOf(
            "labels" to ObjectValue.IntegerList(emptyList()),
            "dueDate" to TypedValue.Text("2026-01-03"),
        )
        for (replacement in differentFamilies) {
            val failure = assertThrows<BlfException> {
                component.create(writer, command.copy(properties = command.properties + replacement))
            }
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, failure.code)
        }
        assertEquals(authorized, authorization.questions.size)
        assertEquals(1, state.outbox.size)
    }

    @Test
    fun `Dezimalexpansion weist frische und wiederholte Befehle mit dem jeweiligen Code ab`() {
        val command = portableCreation()
        component.create(writer, command)
        for (scale in listOf(Int.MIN_VALUE, Int.MAX_VALUE)) {
            val tooLong = ObjectValue.Decimal(BigDecimal(BigInteger.TEN, scale))
            val amended = command.copy(properties = command.properties + ("amount" to tooLong))
            val fresh = ObjectCommandContent(TenantId("a"), "identity", emptyMap(), amended.properties)
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
                fresh.fresh(emptySet(), null)
            }.code)
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
                component.create(writer, amended)
            }.code)
        }
        assertEquals(1, state.outbox.size)
        assertEquals(1, state.commands.size)
    }

    @Test
    fun `ein Befehl verbraucht sein Dezimalbudget ueber alle Dezimalattribute hinweg`() {
        val decimal = ObjectValue.Decimal(BigDecimal(BigInteger.ONE, -550_000))
        fun content(properties: Map<String, ObjectValue>) =
            ObjectCommandContent(TenantId("a"), "identity", emptyMap(), properties)
        content(mapOf("amount" to decimal)).fresh(emptySet(), null)
        content(mapOf("otherAmount" to decimal)).fresh(emptySet(), null)
        val both = mapOf("amount" to decimal, "otherAmount" to decimal)
        val fresh = assertThrows<BlfException> { content(both).fresh(emptySet(), null) }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, fresh.code)
        val command = portableCreation()
        component.create(writer, command)
        val replay = assertThrows<BlfException> {
            component.create(writer, command.copy(properties = command.properties + both))
        }
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, replay.code)
        assertEquals(1, state.outbox.size)
    }

    @Test
    fun `die portablen Datumstypen halten die darstellbaren Jahresgrenzen auch bei Replay`() {
        val limits = mapOf("dueDate" to ObjectValue.Date(LocalDate.of(1, 1, 1)),
            "scheduledAt" to ObjectValue.DateTime(Instant.parse("9999-12-31T23:59:59.999999Z")))
        val command = portableCreation().let { it.copy(properties = it.properties + limits) }
        val created = component.create(writer, command)
        assertEquals(command.properties, component.get(writer, "identity", created.objectId).properties)
        val invalid = listOf(
            "dueDate" to ObjectValue.Date(LocalDate.of(0, 12, 31)),
            "scheduledAt" to ObjectValue.DateTime(Instant.parse("+10000-01-01T00:00:00Z")),
        )
        for (change in invalid) {
            val altered = command.copy(properties = command.properties + change)
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
                component.create(writer, altered.copy(commandId = "new"))
            }.code)
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
                component.create(writer, altered)
            }.code)
        }
        assertEquals(1, state.outbox.size)
    }

    @Test
    fun `Replay setzt die ungeschuetzten Werte und nur die Kennung der geschuetzten Eingabe ein`() {
        val tenant = TenantId("a")
        val snapshot = portableSnapshot.copy(propertyDefinitions = portableSnapshot.propertyDefinitions +
            PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC))
        val ledger = InMemoryLedger(state)
        val keys = digestKeys()
        val guarded = ObjectComponent(
            unitOfWork, InMemoryObjects(state), OutboxEventWriter(outbox), authorization, audit, { snapshot },
            emptyList(), { Instant.EPOCH }, ledger = ledger, counters = SharedCounter, pseudonymKeys = keys,
            standCauses = InMemoryStandCauses(state),
        )
        val clear = TypedValue.Text("geschuetzte-eingabe")
        val command = ObjectCreation("previous", "identity", mapOf(
            "given_name" to TypedValue.Text("Ada"), "dueDate" to ObjectValue.Date(LocalDate.of(2026, 1, 3)),
            "secret" to clear,
        ))
        val content = ObjectCommandContent(tenant, "identity", mapOf(
            "typeId" to "identity", "schemaVersion" to null, "relations" to emptyList<Any>(),
        ), command.properties)
        val key = CommandKey(tenant, CommandCaller.Principal(writer.issuer, writer.principalId),
            "ObjectCommandPort.create", command.commandId)
        val previous = ObjectWriteResult(UUID.randomUUID(), 1, snapshot.version, emptyList(), emptyList())
        val recorded = Question("object.create", Resource(ResourceKind.NEW, "identity"))
        state.commands[key] = content.fresh(setOf("secret"), keys) to
            CommandReplay(listOf(recorded), ObjectCommandResultJson.write(previous))

        assertEquals(previous, guarded.create(writer, command))
        val question = authorization.questions.last().resource
        assertEquals(command.properties - "secret", question.proposed)
        assertEquals(setOf("secret"), question.proposedProtected)
        assertTrue(state.objects.isEmpty() && state.outbox.isEmpty() && state.audit.isEmpty())
    }

    private fun digestKeys(): PseudonymKeyProvider = Proxy.newProxyInstance(
        PseudonymKeyProvider::class.java.classLoader, arrayOf(PseudonymKeyProvider::class.java),
    ) { _, method, _ ->
        when (method.name) {
            "activeKeyId" -> "current"
            "keyState" -> PseudonymKeyState("current", KeyPurpose.MAC, 256, Instant.EPOCH)
            "mac" -> ByteArray(32)
            else -> error("nicht gebraucht")
        }
    } as PseudonymKeyProvider

    @Test
    fun `leere Liste bleibt ein Wert und null entfernt das Attribut`() {
        val created = component.create(writer, portableCreation())
        val empty = component.update(writer, ObjectUpdate("empty", "identity", created.objectId, 1,
            mapOf("labels" to ObjectValue.TextList(emptyList()))))
        assertEquals(ObjectValue.TextList(emptyList()), component.get(writer, "identity", created.objectId)
            .properties["labels"])
        component.update(writer, ObjectUpdate("remove", "identity", created.objectId, empty.version,
            mapOf("labels" to null)))
        assertTrue("labels" !in component.get(writer, "identity", created.objectId).properties)
        assertEquals(3, state.outbox.size)
    }

    @Test
    fun `neue Befehle weisen fremde Wertarten und verletzte Snapshotgrenzen ohne Wirkung ab`() {
        val badValues = listOf(
            "labels" to ObjectValue.IntegerList(emptyList()),
            "phase" to TypedValue.Text("UNKNOWN"),
            "dueDate" to TypedValue.Text("2026-01-03"),
            "amount" to ObjectValue.Decimal(BigDecimal("25.01")),
            "amount" to ObjectValue.Decimal(BigDecimal("1.234")),
            "labels" to ObjectValue.TextList(listOf("a", "b", "c", "d")),
        )
        for (bad in badValues) {
            val command = portableCreation()
            val failure = assertThrows<BlfException> {
                component.create(writer, command.copy(properties = command.properties + bad))
            }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, failure.code)
        }
        assertTrue(state.objects.isEmpty() && state.commands.isEmpty() && state.outbox.isEmpty())
    }

    @Test
    fun `ValidationRequest und Objektport halten dieselben portablen Attribute am Snapshot`() {
        val request = ValidationRequest(TenantId("a"), writer.correlationId, "identity", null, null,
            portableCreation().properties, emptyList(), emptyList())
        fun findings(input: ValidationRequest) = objectValueFindings(portableSnapshot,
            input.properties.mapNotNull { (name, value) -> value?.let { name to it } }.toMap())
        assertTrue(findings(request).isEmpty())
        val wrong = request.copy(properties = request.properties + ("dueDate" to TypedValue.Text("2026-01-03")))
        assertEquals(listOf(SchemaViolation("properties.dueDate", "TYPE_MISMATCH")), findings(wrong))
    }

    @Test
    fun `der Digest fuer einen alten skalaren Befehl behaelt seine Byteform`() {
        create()
        val oldJson = """{"properties":{"given_name":"Ada"},"relations":[],"schemaVersion":null,"typeId":"identity"}"""
        assertEquals(Sha256.hex(oldJson), state.commands.values.single().first.digest)
    }

    @Test
    fun `Regeln lassen ungelesene native Attribute stehen und weisen ihren direkten Zugriff ab`() {
        val created = component.create(writer, portableCreation())
        val stored = component.get(writer, "identity", created.objectId)
        assertEquals(TypedValue.Text("Ada"), Evaluator.evaluate(Expr.Attr("given_name"), stored))
        val prepared = component.calculatedChange(stored, mapOf("label" to TypedValue.Text("Ada")))!!
        assertEquals(stored.properties["dueDate"], prepared.properties["dueDate"])
        val failure = assertThrows<BlfException> { Evaluator.evaluate(Expr.Attr("dueDate"), stored) }
        assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
        assertEquals(stored, component.get(writer, "identity", created.objectId))
    }

    @Test
    fun `Anlage schreibt Objekt, Outbox, Mitschreibende und zuletzt das Audit`() {
        val result = create()
        assertEquals(1, result.version)
        assertEquals(listOf("object", "outbox", "participant", "ledger", "audit"), state.writes)
        val (tenant, entry) = state.outbox.single()
        assertEquals(TenantId("a"), tenant)
        assertEquals("ObjectChanged.v2", entry.type)
        assertEquals(
            OutboxMessageDigest.hex(entry.type, tenant.value, entry.eventId.toString(), entry.body),
            entry.messageDigest,
        )
        assertEquals("OBJECT_CREATE", state.audit.single().action)
        assertEquals(listOf("object.create", "attribute.write").map { it to ResourceKind.NEW },
            authorization.questions.map { it.action to it.resource.kind })
    }

    @Test
    fun `die Nachricht von ObjectChanged v2 ist der DomainEvent in Huellform, Anlage und Aenderung`() {
        val created = create()
        component.update(writer, ObjectUpdate("c-2", "identity", created.objectId, 1, mapOf("email" to TypedValue.Text("a@b.c"))))

        val bodies = state.outbox.map { (_, entry) -> String(entry.body, Charsets.UTF_8) }
        fun expected(entry: OutboxEntry, version: Int, change: String) =
            """{"aggregateId":"${created.objectId}","aggregateVersion":$version,"correlationId":"${writer.correlationId}",""" +
                """"eventId":"${entry.eventId}","occurredAt":"2026-12-01T10:00:00.000Z",""" +
                """"payload":{"change":"$change","typeId":"identity"},"tenantId":"a","type":"ObjectChanged.v2"}"""
        val entries = state.outbox.map { it.second }
        assertEquals(listOf(expected(entries[0], 1, "CREATED"), expected(entries[1], 2, "UPDATED")), bodies)
        assertEquals(listOf(created.objectId.toString()), entries.map { it.key }.distinct())
    }

    @Test
    fun `ohne Erlaubnis entsteht nichts`() {
        val error = assertThrows<BlfException> {
            component.create(context("a"), ObjectCreation("c-1", "identity", mapOf("given_name" to TypedValue.Text("x"))))
        }
        assertEquals(ErrorCode.ACCESS_DENIED, error.code)
        assertTrue(state.writes.isEmpty())
    }

    @Test
    fun `geschützter Command greift erst nach Erlaubnis Version und Schema auf den MAC zu`() {
        var keyUses = 0
        val keys = Proxy.newProxyInstance(PseudonymKeyProvider::class.java.classLoader,
            arrayOf(PseudonymKeyProvider::class.java)) { _, method, _ ->
            when (method.name) {
                "activeKeyId" -> "current".also { keyUses++ }
                "keyState" -> PseudonymKeyState("current", KeyPurpose.MAC, 256, Instant.EPOCH)
                "mac" -> ByteArray(32)
                else -> error("nicht gebraucht")
            }
        } as PseudonymKeyProvider
        val snapshot = SchemaSnapshot("identity", "known", listOf(
            PropertyDefinition("given_name", DataType.TEXT, required = true),
            PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
        ), emptyList())
        val guarded = ObjectComponent(
            unitOfWork, InMemoryObjects(state), OutboxEventWriter(outbox), authorization, audit, { snapshot },
            emptyList(), { Instant.EPOCH }, ledger = InMemoryLedger(state), counters = SharedCounter, pseudonymKeys = keys,
            standCauses = InMemoryStandCauses(state), pseudonymForms = UnrecordedForms,
        )
        val values = mapOf("given_name" to TypedValue.Text("Ada"), "secret" to TypedValue.Text("geheim"))
        val create = ObjectCreation("protected", "identity", values)
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { guarded.create(context("a"), create) }.code)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
            guarded.create(writer, create.copy(properties = values + ("unknown" to TypedValue.Text("x"))))
        }.code)
        val plain = guarded.create(writer, ObjectCreation("plain", "identity", values - "secret"))
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, assertThrows<BlfException> {
            guarded.update(writer, ObjectUpdate("version", "identity", plain.objectId, 9, values))
        }.code)
        assertEquals(0, keyUses)
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, assertThrows<BlfException> {
            guarded.create(writer, create)
        }.code)
        assertEquals(1, keyUses)
        assertEquals(1, state.objects.size)
        assertEquals(setOf("plain"), state.commands.keys.map { it.commandId }.toSet())
        assertEquals(setOf("secret"), authorization.questions.last().resource.proposedProtected)
        assertEquals(values - "secret", authorization.questions.last().resource.proposed)
    }

    @Test
    fun `ein Fehler nach dem Schreiben des Objekts hinterlaesst nichts`() {
        outbox.failWith = IllegalStateException("Ausfall")
        assertThrows<IllegalStateException> { create() }
        assertTrue(state.objects.isEmpty())
        assertTrue(state.history.isEmpty())
        assertTrue(state.audit.isEmpty())
    }

    @Test
    fun `ein Fehler beim abschliessenden Audit rollt den gesamten Schreibvorgang zurueck`() {
        val auditError = IllegalStateException("Audit nicht verfügbar")
        audit.failWith = auditError

        assertEquals(auditError, assertThrows<IllegalStateException> { create() })
        assertTrue(state.objects.isEmpty() && state.history.isEmpty())
        assertTrue(state.outbox.isEmpty() && state.participated.isEmpty())
        assertTrue(state.commands.isEmpty() && state.audit.isEmpty())

        audit.failWith = null
        create()
        assertEquals(listOf("object", "outbox", "participant", "ledger", "audit"), state.writes)
    }

    @Test
    fun `unbekanntes Attribut und fehlendes Pflichtattribut sind SCHEMA_VALIDATION_FAILED`() {
        val unknown = assertThrows<BlfException> {
            component.create(writer, ObjectCreation("c-1", "identity", mapOf("given_name" to TypedValue.Text("x"), "kind" to TypedValue.Text("SERVICE"))))
        }
        val missing = assertThrows<BlfException> { component.create(writer, ObjectCreation("c-1", "identity", emptyMap())) }
        val type = assertThrows<BlfException> { component.create(writer, ObjectCreation("c-1", "role", emptyMap())) }
        assertEquals(listOf(ErrorCode.SCHEMA_VALIDATION_FAILED, ErrorCode.SCHEMA_VALIDATION_FAILED, ErrorCode.SCHEMA_VALIDATION_FAILED), listOf(unknown.code, missing.code, type.code))
        assertEquals(listOf("audit", "audit"), state.writes)
        assertTrue(state.objects.isEmpty() && state.outbox.isEmpty() && state.participated.isEmpty())
        val rejected = state.audit.map { Triple(it.action, it.outcome, it.reasonCode) }
        assertEquals(List(2) { Triple("OBJECT_CREATE", "REJECTED", "SCHEMA_VALIDATION_FAILED") }, rejected)
        assertEquals(listOf("identity", "role"), state.audit.map { it.objectRef.typeId })
    }

    @Test
    fun `Aenderung erhoeht die Version, null entfernt den Wert, ohne Aenderung entsteht nichts`() {
        val created = create()
        val changed = component.update(writer, ObjectUpdate("c-2", "identity", created.objectId, 1, mapOf("email" to TypedValue.Text("ada@example.org"))))
        assertEquals(2, changed.version)
        val removed = component.update(writer, ObjectUpdate("c-3", "identity", created.objectId, 2, mapOf("email" to null)))
        assertEquals(3, removed.version)
        val writes = state.writes.size
        val same = component.update(writer, ObjectUpdate("c-4", "identity", created.objectId, 3, mapOf("given_name" to TypedValue.Text("Ada"))))
        assertEquals(3, same.version)
        assertEquals(listOf("ledger"), state.writes.drop(writes))
        assertEquals(listOf("OBJECT_CREATE", "OBJECT_UPDATE", "OBJECT_UPDATE"), state.audit.map { it.action })
        assertEquals(mapOf("given_name" to TypedValue.Text("Ada")), component.get(writer, "identity", created.objectId).properties)
    }

    @Test
    fun `unbekannter Typ bei Aenderung und Lesen ist SCHEMA_VALIDATION_FAILED nach der Berechtigung, ohne Lesen`() {
        val objects = object : ObjectStore by InMemoryObjects(state) {
            override fun find(
                tx: Transaction,
                tenantId: TenantId,
                typeId: String,
                objectId: UUID,
                forUpdate: Boolean,
            ) = error("ein unbekannter Typ wird nicht gelesen")
        }
        val strict = ObjectComponent(
            unitOfWork, objects, OutboxEventWriter(outbox), authorization, InMemoryAudit(state), catalog, emptyList(), { Instant.EPOCH },
            ledger = InMemoryLedger(state), counters = SharedCounter,
            standCauses = InMemoryStandCauses(state),
        )
        val change = assertThrows<BlfException> {
            strict.update(writer, ObjectUpdate("c-1", "role", UUID.randomUUID(), 1, emptyMap()))
        }
        val read = assertThrows<BlfException> { strict.get(writer, "role", UUID.randomUUID()) }
        val denied = assertThrows<BlfException> { strict.get(context("a"), "role", UUID.randomUUID()) }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, change.code)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, read.code)
        assertEquals(ErrorCode.ACCESS_DENIED, denied.code)
        assertEquals(listOf("OBJECT_UPDATE" to "REJECTED"), state.audit.map { it.action to it.outcome })
    }

    @Test
    fun `ohne Erlaubnis, bei fehlendem Pflichtattribut und veralteter Version entsteht kein Audit der Abweisung`() {
        val created = create()
        val before = state.audit.size
        assertThrows<BlfException> {
            component.update(context("a", "object.read"), ObjectUpdate("c-2", "identity", created.objectId, 1, emptyMap()))
        }
        assertThrows<BlfException> {
            component.update(writer, ObjectUpdate("c-3", "identity", created.objectId, 1, mapOf("given_name" to null)))
        }
        assertThrows<BlfException> {
            component.update(writer, ObjectUpdate("c-4", "identity", created.objectId, 9, emptyMap()))
        }
        assertEquals(before, state.audit.size)
    }

    @Test
    fun `scheitert das Schreiben des Ereignisses der Abweisung, ist die Antwort PERSISTENCE_UNAVAILABLE`() {
        audit.failWith = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        val error = assertThrows<BlfException> {
            component.update(writer, ObjectUpdate("c-1", "identity", UUID.randomUUID(), 1, emptyMap()))
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
        assertTrue(state.audit.isEmpty())
    }

    @Test
    fun `typeId und attributeId ausserhalb der Form weisen vor jedem Zugriff ab, ohne Ereignis`() {
        val name = "Ada Lovelace <ada@example.org>"
        val long = "a".repeat(41)
        val codes = listOf(
            { component.create(writer, ObjectCreation("c-1", name, emptyMap())) },
            { component.create(writer, ObjectCreation("c-1", long, emptyMap())) },
            { component.create(writer, ObjectCreation("c-1", "identity", mapOf(name to TypedValue.Text("x")))) },
            { component.update(writer, ObjectUpdate("c-1", name, UUID.randomUUID(), 1, emptyMap())) },
            { component.get(writer, name, UUID.randomUUID()) },
        ).map { call -> assertThrows<BlfException> { call() }.code }
        assertEquals(List(5) { ErrorCode.SCHEMA_VALIDATION_FAILED }, codes)
        assertEquals(0, unitOfWork.attempts)
        assertTrue(state.audit.isEmpty())
    }

    @Test
    fun `correlationId ausserhalb der UUID-Form weist vor jedem Zugriff ab, ohne Ereignis und ohne den Wert`() {
        val name = "Ada Lovelace <ada@example.org>"
        val forms = listOf(name, "x".repeat(100_000), "")
        forms.forEach { correlationId ->
            val error = assertThrows<BlfException> {
                component.create(writer.copy(correlationId = correlationId), ObjectCreation("c-1", "identity", emptyMap()))
            }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, error.code)
            assertTrue(error.message.orEmpty().length < 100)
        }
        assertEquals(0, unitOfWork.attempts)
        assertTrue(state.audit.isEmpty() && state.outbox.isEmpty())
    }

    @Test
    fun `UUIDs behalten ihre Schreibweise im Audit`() {
        val identifiers = listOf(
            "abcdef01-abcd-abcd-abcd-abcdef012345",
            "ABCDEF01-ABCD-ABCD-ABCD-ABCDEF012345",
            "aBcDeF01-aBCd-abCd-abcd-ABcdEf012345",
        )
        identifiers.forEachIndexed { index, correlationId ->
            component.create(writer.copy(correlationId = correlationId),
                ObjectCreation("c-$index", "identity", mapOf("given_name" to TypedValue.Text("Ada"))))
        }
        assertEquals(identifiers, state.audit.map { it.correlationId })
    }

    @Test
    fun `installierte Tokenlaenge gilt an der Grenze und laesst bestehende UUIDs zu`() {
        val configured = component(CorrelationIdForm("40"))
        val boundary = "A0._:-" + "t".repeat(34)
        for (invalid in listOf("", "$boundary.", "ticket/7", "ä")) {
            val error = assertThrows<BlfException> {
                configured.create(writer.copy(correlationId = invalid), ObjectCreation("c-1", "identity", emptyMap()))
            }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, error.code)
        }
        assertEquals(0, unitOfWork.attempts)
        assertTrue(state.audit.isEmpty() && state.outbox.isEmpty())

        val identifiers = listOf(boundary, "x", writer.correlationId)
        identifiers.forEachIndexed { index, correlationId ->
            configured.create(writer.copy(correlationId = correlationId),
                ObjectCreation("c-$index", "identity", mapOf("given_name" to TypedValue.Text("Ada"))))
        }
        assertEquals(identifiers, state.audit.map { it.correlationId })
    }

    private fun outboxMessages() = state.outbox.map { (tenantId, entry) ->
        mapOf<String, Any?>(
            "tenantId" to tenantId,
            "eventId" to entry.eventId,
            "aggregateId" to entry.aggregateId,
            "occurredAt" to entry.occurredAt,
            "type" to entry.type,
            "key" to entry.key,
            "headers" to entry.headers.toMap(),
            "traceContext" to entry.traceContext,
            "body" to entry.body.toList(),
            "messageDigest" to entry.messageDigest,
            "origins" to entry.causes.origins.toSet(),
            "actors" to entry.causes.actors.toSet(),
            "unknownCauses" to entry.causes.unknown,
            "handledAt" to entry.handledAt,
        )
    }

    /** @spec SPEC-009 Die erlaubten Fragen gehen dem Versionskonflikt voraus. Der Geschäftsstand bleibt erhalten. */
    @Test
    fun `veraltete erwartete Version ist OBJECT_VERSION_CONFLICT`() {
        val created = create()
        assertEquals(1L, created.version)
        val savedEmail = TypedValue.Text("ada@example.org")
        val saved = component.update(
            writer, ObjectUpdate("c-2", "identity", created.objectId, 1, mapOf("email" to savedEmail)),
        )
        assertEquals(created.copy(version = 2L), saved)

        val before = state.snapshot()
        val expected = ObjectInstance(
            TenantId("a"), created.objectId, "identity", saved.schemaVersion, 2,
            mapOf("given_name" to TypedValue.Text("Ada"), "email" to savedEmail),
        )
        assertEquals(expected, before.objects.values.single())
        val published = outboxMessages()
        val previousQuestions = authorization.questions.size

        val error = assertThrows<BlfException> {
            component.update(writer, ObjectUpdate(
                "c-3", "identity", created.objectId, 1, mapOf("email" to TypedValue.Text("ada-neu@example.org")),
            ))
        }

        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, error.code)
        val identity = Resource(ResourceKind.OBJECT, "identity", created.objectId)
        assertEquals(
            listOf("object.read" to null, "attribute.read" to "email", "object.update" to null, "attribute.write" to "email")
                .map { (action, name) -> Question(action, identity.copy(attributeId = name)) },
            authorization.questions.drop(previousQuestions),
        )
        assertEquals(before.objects, state.objects)
        assertEquals(before.history, state.history)
        assertEquals(before.commands, state.commands)
        assertEquals(before.participated, state.participated)
        assertEquals(published, outboxMessages())
    }

    @Test
    fun `ein anderer Mandant sieht und aendert das Objekt nicht`() {
        val created = create()
        val other = context("b", "object.create", "object.update", "object.read")
        val read = assertThrows<BlfException> { component.get(other, "identity", created.objectId) }
        val change = assertThrows<BlfException> {
            component.update(other, ObjectUpdate("c-2", "identity", created.objectId, 1, mapOf("email" to TypedValue.Text("x"))))
        }
        assertEquals(ErrorCode.OBJECT_NOT_FOUND, read.code)
        assertEquals(ErrorCode.OBJECT_NOT_FOUND, change.code)
        assertEquals(1, state.objects.values.single().version)
        val rejected = state.audit.last()
        assertEquals(TenantId("b"), rejected.tenantId)
        assertEquals(listOf("OBJECT_UPDATE", "REJECTED", "OBJECT_NOT_FOUND"), listOf(rejected.action, rejected.outcome, rejected.reasonCode))
        assertEquals(created.objectId.toString(), rejected.objectRef.id)
        assertEquals(null, rejected.objectRef.version)
        assertEquals(2, state.audit.size)
    }

    @Test
    fun `ohne Mandant TENANT_CONTEXT_MISSING, unbekannter Mandant TENANT_UNKNOWN`() {
        val missing = assertThrows<BlfException> { component.get(context(null, "object.read"), "identity", UUID.randomUUID()) }
        val unknown = assertThrows<BlfException> { component.get(context("z", "object.read"), "identity", UUID.randomUUID()) }
        assertEquals(ErrorCode.TENANT_CONTEXT_MISSING, missing.code)
        assertEquals(ErrorCode.TENANT_UNKNOWN, unknown.code)
    }

    @Test
    fun `commandId ausserhalb der Form ist SCHEMA_VALIDATION_FAILED vor jedem Zugriff`() {
        val error = assertThrows<BlfException> {
            component.create(writer, ObjectCreation("c 1", "identity", mapOf("given_name" to TypedValue.Text("x"))))
        }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, error.code)
        assertEquals(0, unitOfWork.attempts)
    }

    @Test
    fun `CONFLICT wird bis TRANSACTION_MAX_ATTEMPTS wiederholt, danach PERSISTENCE_UNAVAILABLE`() {
        unitOfWork.conflictsBeforeSuccess = 4
        assertEquals(1, create().version)
        assertEquals(5, unitOfWork.attempts)
        unitOfWork.attempts = 0
        unitOfWork.conflictsBeforeSuccess = 5
        val error = assertThrows<BlfException> { create() }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
        assertEquals(5, unitOfWork.attempts)
    }
}

/** Nennt je gesetztem Wert eine Form, sodass der Befehl seinen Prüfwert erreicht, und scheitert beim Schreiben. */
private object UnrecordedForms : PseudonymVersionForms {
    override fun propose(tx: Transaction, version: PseudonymVersion) = object : ProposedVersionForms {
        override val formed = version.set.mapValues {
            FormedPseudonym(PseudonymizedValue("D1.current.${"A".repeat(43)}"), emptyList())
        }

        override fun record(tx: Transaction) = throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
    }
}
