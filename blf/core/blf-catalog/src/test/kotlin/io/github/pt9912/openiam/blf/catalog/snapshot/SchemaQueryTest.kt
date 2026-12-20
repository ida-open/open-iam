package io.github.pt9912.openiam.blf.catalog.snapshot

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.types.ScalarsModule
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** `SchemaQueryPort` über der Typregistratur: ein Fall je Operation und je Fehler. */
class SchemaQueryTest {
    private val registry = TypeRegistry.register(listOf(ScalarsModule()))
    private var current: TypeRegistry? = registry
    private var executions = 0
    private var failures = mutableListOf<TransactionFailed.Kind>()
    private var policyFailure: ErrorCode? = null
    private val questions = mutableListOf<Question>()
    private val locks = mutableListOf<LockMode>()

    private val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            executions++
            if (failures.isNotEmpty()) throw TransactionFailed(failures.removeAt(0))
            return work(object : Transaction {
                override val scope = scope
            })
        }
    }

    private val authorization = object : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
            locks += lock
            return Caller(
                TenantId(context.tenantId!!),
                Principal(context.issuer, context.principalId, context.principalType),
                Call(Instant.EPOCH, context.permissions, context.correlationId),
            )
        }

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
            this@SchemaQueryTest.questions += questions
            policyFailure?.let { throw BlfException(it) }
            if (questions.any { it.action !in caller.call.permissions }) throw BlfException(ErrorCode.ACCESS_DENIED)
            return questions.map { PolicyDecision(PolicyDecision.Outcome.ALLOW) }
        }
    }

    private val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
            error("kein Ereignis erwartet")
    }
    private val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?) =
            error("kein Zähler erwartet")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("keine Löschung erwartet")
    }
    private val query = SchemaQuery(unitOfWork, authorization, { current }, audit, counters)

    private fun context(
        permissions: Set<String> = setOf("schema.read"),
        tenantId: String? = "a",
        correlationId: String = UUID.randomUUID().toString(),
    ) = SecurityContext("p1", "USER", "https://idp.example", tenantId, null, permissions, Instant.EPOCH, correlationId)

    private fun code(block: () -> Unit) = assertThrows<BlfException> { block() }.code

    /** @spec SPEC-255 Nr. 5 */
    @Test
    fun `listTypes liefert alle Typen aufsteigend nach typeId`() {
        assertEquals(registry.snapshots, query.listTypes(context()))
        assertEquals(listOf("cardinalities", "destination"), query.listTypes(context()).map { it.typeId }.take(2))
    }

    /** @spec SPEC-255 Nr. 5 */
    @Test
    fun `getType liefert den Typ mit Version und Attributen, ein unbekannter Typ ergibt nichts`() {
        assertEquals(registry.snapshot("scalars"), query.getType(context(), "scalars"))
        assertEquals(registry.snapshot("scalars")!!.version, query.getType(context(), "scalars")!!.version)
        assertNull(query.getType(context(), "unknown"))
        assertNull(query.getType(context(), "Not A Type Id"))
    }

    /**
     * Beide Operationen verlangen `schema.read` mit der Ressource `T` (mandantenweit) und sperren den Mandantensatz
     * geteilt.
     *
     * @spec SPEC-255 Nr. 5
     * @spec SPEC-383
     * @spec SPEC-300 Nr. 3 e)
     */
    @Test
    fun `beide Operationen fragen schema read mandantenweit unter geteilter Sperre des Mandantensatzes`() {
        query.listTypes(context())
        query.getType(context(), "scalars")
        assertEquals(List(2) { Question("schema.read", Resource(ResourceKind.TENANT, null)) }, questions)
        assertEquals(List(2) { LockMode.SHARED }, locks)
    }

    /** @spec SPEC-255 Nr. 5 */
    @Test
    fun `ohne schema read ist die Antwort ACCESS_DENIED, für einen bekannten wie für einen unbekannten Typ`() {
        val without = context(permissions = setOf("object.read"))
        assertEquals(ErrorCode.ACCESS_DENIED, code { query.listTypes(without) })
        assertEquals(ErrorCode.ACCESS_DENIED, code { query.getType(without, "scalars") })
        assertEquals(ErrorCode.ACCESS_DENIED, code { query.getType(without, "unknown") })
        assertEquals(ErrorCode.ACCESS_DENIED, code { query.listTypes(context(permissions = emptySet())) })
    }

    /** @spec SPEC-255 Nr. 5 */
    @Test
    fun `die Fehler der Policy erreichen den Aufrufer`() {
        for (failure in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            policyFailure = failure
            assertEquals(failure, code { query.listTypes(context()) })
            assertEquals(failure, code { query.getType(context(), "scalars") })
        }
    }

    /**
     * Vor der Initialisierung weist jeder Aufruf mit `NOT_INITIALIZED` ab, vor jeder anderen Prüfung und ohne
     * Transaktion.
     *
     * @spec SPEC-255 Nr. 5
     * @spec SPEC-120
     */
    @Test
    fun `vor der Initialisierung ist NOT_INITIALIZED die erste Prüfung, vor Mandantenkontext und Datenhaltung`() {
        current = null
        assertEquals(ErrorCode.NOT_INITIALIZED, code { query.listTypes(context()) })
        assertEquals(ErrorCode.NOT_INITIALIZED, code { query.getType(context(tenantId = null), "scalars") })
        assertEquals(ErrorCode.NOT_INITIALIZED, code { query.listTypes(context(permissions = emptySet())) })
        assertEquals(0, executions)
        current = registry
        assertEquals(registry.snapshots, query.listTypes(context()))
    }

    /**
     * Ein fehlender Mandant ergibt `TENANT_CONTEXT_MISSING`, eine Korrelationskennung falscher Form
     * `SCHEMA_VALIDATION_FAILED`, jeweils ohne Transaktion. Eine `tenantId` ohne die Form des Mandantensatzes (`a b`,
     * leer) ergibt `TENANT_UNKNOWN`, ohne dass eine Transaktion beginnt.
     *
     * @spec SPEC-255 Nr. 5
     * @spec SPEC-300 Nr. 3 a) und b)
     * @spec SPEC-042 h)
     */
    @Test
    fun `ohne Mandant oder mit ungültiger Kennung entsteht keine Transaktion`() {
        assertEquals(ErrorCode.TENANT_CONTEXT_MISSING, code { query.listTypes(context(tenantId = null)) })
        assertEquals(ErrorCode.TENANT_UNKNOWN, code { query.listTypes(context(tenantId = "a b")) })
        assertEquals(ErrorCode.TENANT_UNKNOWN, code { query.getType(context(tenantId = ""), "scalars") })
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, code { query.listTypes(context(correlationId = "x")) })
        assertEquals(0, executions)
    }

    /** @spec SPEC-042 h) */
    @Test
    fun `der Schemaport nutzt die installierte Kennungsform vor dem Lesezugriff`() {
        val tokenQuery = SchemaQuery(unitOfWork, authorization, { current }, audit, counters, correlationIds = CorrelationIdForm("36"))
        val boundary = "A".repeat(36)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, code { tokenQuery.listTypes(context(correlationId = "$boundary:")) })
        assertEquals(0, executions)
        assertEquals(registry.snapshots, tokenQuery.listTypes(context(correlationId = boundary)))
    }

    /**
     * Ein Konflikt führt `work` höchstens `TRANSACTION_MAX_ATTEMPTS` (5) mal aus, danach ist das Ergebnis
     * `PERSISTENCE_UNAVAILABLE`; bei `UNAVAILABLE` und `OUTCOME_UNKNOWN` ist es das nach einer Ausführung.
     *
     * @spec SPEC-255 Nr. 5
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-445
     */
    @Test
    fun `ein Konflikt der Transaktion führt zu höchstens fünf Ausführungen, UNAVAILABLE zu einer`() {
        failures = MutableList(4) { TransactionFailed.Kind.CONFLICT }
        assertEquals(registry.snapshots, query.listTypes(context()))
        assertEquals(5, executions)

        executions = 0
        failures = MutableList(5) { TransactionFailed.Kind.CONFLICT }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { query.listTypes(context()) })
        assertEquals(5, executions)

        executions = 0
        failures = mutableListOf(TransactionFailed.Kind.UNAVAILABLE)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { query.getType(context(), "scalars") })
        assertEquals(1, executions)

        executions = 0
        failures = mutableListOf(TransactionFailed.Kind.OUTCOME_UNKNOWN)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { query.getType(context(), "scalars") })
        assertEquals(1, executions)
    }

    /** @spec SPEC-255 Nr. 5 */
    @Test
    fun `listTypes und getType liefern denselben Satz, auch nach einer abgewiesenen Anfrage`() {
        val before = registry.snapshots.toList()
        val answer = query.listTypes(context())
        code { query.listTypes(context(permissions = emptySet())) }
        assertEquals(before, answer)
        assertEquals(before, registry.snapshots)
        assertEquals(before, query.listTypes(context()))
        assertEquals(before.first(), query.getType(context(), before.first().typeId))
    }

    /** @spec SPEC-255 Nr. 5 */
    @Test
    fun `der Port kennt keine Operation, die Typen oder Felder anlegt, ändert oder entfernt`() {
        assertEquals(
            setOf("getType", "listTypes"),
            io.github.pt9912.openiam.blf.api.SchemaQueryPort::class.java.methods.map { it.name }.toSet(),
        )
    }

    /** @spec SPEC-445 */
    @Test
    fun `Transaktionsbudget unter eins ist ein Installationsfehler`() {
        for (budget in listOf(0, -1)) {
            val failure = assertThrows<InitializationFailed> {
                SchemaQuery(unitOfWork, authorization, { current }, audit, counters, maxAttempts = budget)
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("TRANSACTION_MAX_ATTEMPTS", failure.parameter)
            assertEquals(0, executions)
        }
        SchemaQuery(unitOfWork, authorization, { current }, audit, counters, maxAttempts = 1)
    }
}
