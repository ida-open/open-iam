package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class AttributeSelectionTest : RecalculationFixture() {
    private val reader = context(a).copy(permissions = setOf("object.read", "pseudonym.query"))
    private val text = TypedValue.Text("nicht_loggen")
    private val plain = PropertyDefinition("ref", DataType.TEXT, indexed = true)
    private val secret = plain.copy(attributeId = "email", pseudonymization = Pseudonymization.DETERMINISTIC)
    private val noIndex = PropertyDefinition("description", DataType.TEXT)
    private val policy = PermissionAuthorization(state)
    private val query = AttributeQuery(a, "customer", "ref", text, AddressUse.NONE, null, null, "1", reader.correlationId)
    private val protected = query.copy(attributeId = secret.attributeId)

    private val searchable = object : ObjectStore by objects {
        override fun page(
            tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int,
        ) = state.objects.values.filter {
            it.typeId == typeId && it.tenantId == tenantId && (after == null || it.id > after)
        }.sortedBy { it.id }.take(limit).map { ObjectEntry(it.id, it.version) }
    }

    private fun selection(
        fields: List<PropertyDefinition> = listOf(plain, secret, noIndex),
        rights: AuthorizationStep = policy, source: ObjectStore = searchable,
        lookup: QueryForms? = QueryForms { _, _, _, _ -> emptySet() },
    ) = AttributeSelection(
        unitOfWork, source, CatalogView { SchemaSnapshot(query.typeId, "1", fields, emptyList()) },
        rights, audit, SharedCounter, clock, { true }, forms = lookup,
    )

    private fun fails(
        code: ErrorCode, request: AttributeQuery, actor: SecurityContext = reader, rights: AuthorizationStep = policy,
    ) {
        val exception = assertThrows<BlfException> { selection(rights = rights).findByAttribute(actor, request) }
        assertEquals(code, exception.code)
    }

    /** @spec SPEC-042 h) Fehler vor dem Zugriff auf den Mandanten */
    @Test
    fun `beide Korrelationskennungen werden vor der Policy geprueft`() {
        val invalid = ErrorCode.SCHEMA_VALIDATION_FAILED
        for (bad in listOf("!nicht_loggen", "a".repeat(32), "{${reader.correlationId}}", reader.correlationId.drop(1) + "g")) {
            fails(invalid, protected.copy(correlationId = bad))
            fails(invalid, protected, reader.copy(correlationId = bad))
        }
        assertTrue(policy.questions.isEmpty())
        assertTrue(state.audit.isEmpty())
    }

    /** @spec SPEC-238 Nr. 3 e) Fehlende, mehrdeutige, unbekannte und gesperrte Mandanten ohne Audit */
    @Test
    fun `nur ein zugelassener Mandant erreicht das Audit der Auswahl`() {
        fails(ErrorCode.TENANT_CONTEXT_MISSING, protected, reader.copy(tenantId = null))
        fails(ErrorCode.TENANT_CONTEXT_AMBIGUOUS, protected.copy(tenantId = b))
        val unknown = TenantId("missing")
        fails(ErrorCode.TENANT_UNKNOWN, protected.copy(tenantId = unknown), reader.copy(tenantId = unknown.value))
        val suspended = object : AuthorizationStep by policy {
            override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller =
                throw BlfException(ErrorCode.TENANT_SUSPENDED)
        }
        fails(ErrorCode.TENANT_SUSPENDED, protected, rights = suspended)
        assertTrue(state.audit.isEmpty())
        assertTrue(policy.questions.isEmpty())
    }

    /** @spec SPEC-238 Nr. 3 c) Rechte vor Stand, Verwendung, Index und Eingaben */
    @Test
    fun `fehlendes Recht geht einem zweiten Fehler vor`() {
        for (action in reader.permissions) {
            val denied = reader.copy(permissions = reader.permissions - action)
            for (bad in listOf(
                protected.copy(addressUse = AddressUse.OTHER), protected.copy(value = TypedValue.Bool(true)),
                protected.copy(schemaVersion = "2"),
            )) {
                fails(ErrorCode.ACCESS_DENIED, bad, denied)
            }
        }
        fails(ErrorCode.ACCESS_DENIED, query.copy(attributeId = "unknown", value = TypedValue.Bool(true)))
        fails(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, query.copy(schemaVersion = "2", addressUse = AddressUse.OTHER))
        fails(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, protected.copy(schemaVersion = "2", addressUse = AddressUse.OTHER))
        assertEquals("UNSUPPORTED_CONTRACT_VERSION", state.audit.last().reasonCode)
        assertEquals(7, state.audit.size)
    }

    /**
     * P6: Allein `attribute.read` entscheidet über das Suchattribut; `HIDE` und `DENY` enden gleich vor jedem Treffer,
     * auch bei einem Attribut ohne Kennzeichnung. `attribute.write` fragt die Auswahl nicht.
     *
     * @spec SPEC-238 Nr. 3 c)
     * @spec SPEC-382 Nr. 9 a)
     */
    @Test
    fun `ohne Leserecht am Suchattribut endet die Auswahl bei HIDE und DENY gleich`() {
        for (outcome in PolicyDecision.Outcome.entries.filter { it != PolicyDecision.Outcome.FAILED }) {
            val asked = mutableListOf<Question>()
            val rights = object : AuthorizationStep by policy {
                override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
                    asked += questions
                    return questions.map { question ->
                        val answer = if (question.action == "attribute.read") outcome else PolicyDecision.Outcome.ALLOW
                        if (answer == PolicyDecision.Outcome.DENY) throw BlfException(ErrorCode.ACCESS_DENIED)
                        PolicyDecision(answer)
                    }
                }
            }
            if (outcome == PolicyDecision.Outcome.ALLOW) {
                assertTrue(selection(rights = rights).findByAttribute(reader, query).items.isEmpty())
            } else {
                fails(ErrorCode.ACCESS_DENIED, query, rights = rights)
            }
            assertTrue(asked.any { it.action == "attribute.read" && it.resource.attributeId == query.attributeId })
            assertTrue(asked.none { it.action == "attribute.write" || it.resource.explicit })
        }
    }

    /**
     * Z6: Die Auswahl öffnet die Transaktion des Lesewegs, sperrt den Rechtezähler geteilt, dann den Mandantensatz.
     *
     * @spec SPEC-382 Nr. 10 b)
     * @spec SPEC-238 Nr. 3 c)
     */
    @Test
    fun `die Auswahl sperrt Rechtezaehler und Mandant in der Transaktion des Lesewegs`() {
        val calls = mutableListOf<String>()
        val counter = object : CounterStore by SharedCounter {
            override fun lock(
                tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
            ): Long = SharedCounter.lock(tx, tenantId, counter, mode, expected).also { calls += "$counter $mode" }
        }
        val rights = object : AuthorizationStep by policy {
            override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller =
                policy.resolve(tx, context, lock).also { calls += "Mandant $lock" }
        }
        val reading = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                calls += "Lesestand"
                return unitOfWork.execute(scope, work)
            }
        }
        val found = AttributeSelection(
            unitOfWork, searchable, CatalogView { SchemaSnapshot(query.typeId, "1", listOf(plain), emptyList()) },
            rights, audit, counter, clock, { true }, reading,
        ).findByAttribute(reader, query)
        assertTrue(found.items.isEmpty())
        assertEquals(listOf("Lesestand", "Rights SHARED", "Mandant SHARED"), calls)
    }

    /** @spec SPEC-238 Nr. 3 a) und c) Adresse vor Index, Index vor Wert */
    @Test
    fun `die Adresse entscheidet vor dem Index und der Index vor dem Wert`() {
        val without = query.copy(attributeId = noIndex.attributeId)
        fails(ErrorCode.SCHEMA_VALIDATION_FAILED, without.copy(addressUse = AddressUse.OTHER))
        fails(ErrorCode.QUERY_ATTRIBUTE_NOT_INDEXED, without.copy(value = TypedValue.Bool(true)))
        for (use in AddressUse.entries) {
            val open = query.copy(addressUse = use)
            val hidden = protected.copy(addressUse = use)
            if (use == AddressUse.OTHER) fails(ErrorCode.SCHEMA_VALIDATION_FAILED, open)
            else assertTrue(selection().findByAttribute(reader, open).items.isEmpty())
            if (use != AddressUse.NONE) fails(ErrorCode.PSEUDONYM_QUERY_UNSUPPORTED, hidden)
            else assertTrue(selection().findByAttribute(reader, hidden).items.isEmpty())
            val before = state.audit.size
            for (request in listOf(open, hidden)) {
                fails(ErrorCode.ACCESS_DENIED, request, reader.copy(permissions = emptySet()))
            }
            assertEquals(before + 1, state.audit.size)
        }
    }

    /** @spec SPEC-238 Nr. 3 c) Typfehler auch bei internem Speicherwert und Listen ohne Index */
    @Test
    fun `Suchwerte brauchen den deklarierten Datentyp und die externe Form`() {
        val invalid = ErrorCode.SCHEMA_VALIDATION_FAILED
        val wrong = listOf(TypedValue.Bool(true), ObjectValue.TextList(listOf("a")), PseudonymizedValue("D1.k.f"),
            UndeterminedValue)
        for (value in wrong) {
            fails(invalid, query.copy(value = value))
            fails(invalid, protected.copy(value = value))
        }
        val list = plain.copy(indexed = false, dataType = DataType.LIST, elementType = DataType.TEXT)
        val ex = assertThrows<BlfException> {
            selection(listOf(list)).findByAttribute(reader, query.copy(value = wrong[1]))
        }
        assertEquals(ErrorCode.QUERY_ATTRIBUTE_NOT_INDEXED, ex.code)
        assertEquals(wrong.size, state.audit.size)
    }

    /** @spec SPEC-238 Nr. 3 c) Typgleichheit von Klartext, Ganzzahl, Festkomma, Datum und Zeit */
    @Test
    fun `jedes indizierte Skalarformat erreicht die Auswahl und lehnt einen Fremdtyp ab`() {
        val cases = mapOf(
            DataType.TEXT to text, DataType.BOOLEAN to TypedValue.Bool(false), DataType.INTEGER to TypedValue.Integer(3),
            DataType.DECIMAL to ObjectValue.Decimal(BigDecimal("1.00")),
            DataType.DATE to ObjectValue.Date(LocalDate.of(2026, 1, 1)),
            DataType.DATETIME to ObjectValue.DateTime(Instant.parse("2026-01-01T10:00:00.123456Z")),
            DataType.ENUM to TypedValue.Text("A"), DataType.UUID to TypedValue.Text(UUID.randomUUID().toString()),
        )
        for ((type, value) in cases) {
            val subject = selection(listOf(plain.copy(dataType = type)))
            val through = query.copy(value = value)
            val id = UUID.randomUUID()
            state.objects.clear()
            state.objects[Triple(a, through.typeId, id)] =
                ObjectInstance(a, id, through.typeId, "1", 4L, mapOf("ref" to value))
            assertEquals(listOf(ObjectPageItem(id, 4L)), subject.findByAttribute(reader, through).items, type.name)
            val wrong = if (type == DataType.BOOLEAN) text else TypedValue.Bool(true)
            val failure = assertThrows<BlfException> { subject.findByAttribute(reader, query.copy(value = wrong)) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, failure.code)
        }
    }

    /** @spec SPEC-288 Grenzen und Vorgabe bei mehr als hundert Treffern */
    @Test
    fun `die Seitengrenze liegt bei eintausend und die Vorgabe bei hundert`() {
        for (limit in listOf(0, -1, 1001)) fails(ErrorCode.SCHEMA_VALIDATION_FAILED, query.copy(limit = limit))
        val ids = (1L..101L).map { UUID(0L, it) }
        for (id in ids) {
            state.objects[Triple(a, query.typeId, id)] =
                ObjectInstance(a, id, query.typeId, "1", 1L, mapOf("ref" to text))
        }
        for ((limit, size) in listOf(1 to 1, 1000 to 101, null to 100)) {
            val page = selection().findByAttribute(reader, query.copy(limit = limit))
            assertEquals(ids.take(size), page.items.map { it.id })
            assertEquals(ids[size - 1].takeIf { size < ids.size }?.toString(), page.nextCursor)
        }
    }

    /** @spec SPEC-238 Nr. 3 e) Das Audit erhält nur Kennungen und Ausgang. */
    @Test
    fun `ein Ausfall des Audits verhindert die Antwort`() {
        val subject = selection()
        subject.findByAttribute(reader, protected)
        val event = state.audit.single()
        assertEquals("PSEUDONYM_QUERY", event.action)
        assertEquals("EXECUTED", event.outcome)
        assertEquals(ObjectRef("ATTRIBUTE", query.typeId, secret.attributeId, null), event.objectRef)
        assertFalse(event.toString().contains(text.value))
        audit.failWith = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        fails(ErrorCode.PERSISTENCE_UNAVAILABLE, protected)
        assertEquals(1, state.audit.size)
    }
}
