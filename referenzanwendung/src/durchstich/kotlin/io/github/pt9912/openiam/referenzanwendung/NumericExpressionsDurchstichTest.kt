package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.iam.access.AssignmentGate
import java.math.BigDecimal
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class NumericExpressionsDurchstichTest {
    private val registry = TypeRegistry.register(listOf(Types))
    private lateinit var url: String

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("numeric_expressions", Referenzschema.registry(registry), work)
    }

    @Test
    fun `signierter Ausdruck speichert typisierte Ergebnisse und Wiederholung erzeugt keine Version`() {
        checkpoint("arithmetic").use { fixture ->
            val id = fixture.create()
            fixture.activate(validRules())
            val job = fixture.claim()
            assertEquals(JobOutcome.COMPLETED, fixture.app.recalculation.process(job))
            val versions = fixture.versions(id)
            assertEquals(listOf(1L, 2L), versions.map { it.version })
            assertEquals(mapOf(
                "quantity" to TypedValue.Integer(3),
                "unit_price" to money("1.20"),
                "items" to ObjectValue.IntegerList(listOf(4L, -3L, 8L)),
                "empty_items" to ObjectValue.IntegerList(emptyList()),
                "total" to money("4"),
                "round_positive" to TypedValue.Integer(3),
                "round_negative" to TypedValue.Integer(-3),
                "rounded" to money("-1.24"),
                "minimum" to TypedValue.Integer(-3),
                "maximum" to money("20.25"),
                "limits" to TypedValue.Integer(1),
                "empty_minimum" to TypedValue.Integer(7),
            ), versions.last().properties)
            val events = fixture.events()
            assertEquals(JobOutcome.DISCARDED, fixture.app.recalculation.process(job))
            assertEquals(versions, fixture.versions(id))
            assertEquals(events, fixture.events())
        }
    }

    @Test
    fun `Rechenfehler schreibt weder erste Wirkung noch Objektversion oder Ereignis`() {
        for ((name, value) in failures()) {
            checkpoint(name).use { fixture ->
                val id = fixture.create()
                fixture.activate(mapOf("round_positive" to apply("add", integer("40"), integer("2")), "total" to value))
                val job = fixture.claim()
                val versions = fixture.versions(id)
                val events = fixture.events()
                assertEquals(JobOutcome.RETRY, fixture.app.recalculation.process(job), name)
                assertEquals(versions, fixture.versions(id), name)
                assertEquals(events, fixture.events(), name)
                assertEquals(RecalculationStatus.PENDING, fixture.jobStatus(job.jobId), name)
            }
        }
    }

    @Test
    fun `numerischer Schrittfehler meldet EVALUATION_ERROR am gespeicherten Stand`() {
        checkpoint("step-error").use { fixture ->
            val id = fixture.create()
            val versions = fixture.versions(id)
            val events = fixture.events()
            assertEquals(ErrorCode.EVALUATION_ERROR, fixture.evaluateFailingStep(id))
            assertEquals(versions, fixture.versions(id))
            assertEquals(events, fixture.events())
        }
    }

    @Test
    fun `numerisch unzulässige Paketargumente nennen ihren Ausdruckspfad`() {
        checkpoint("publication").use { fixture ->
            val bad = listOf(
                apply("add", decimal("01.0"), integer("1")) to ".args[0].value",
                apply("round", decimal("2.50"), integer("19")) to ".args[1]",
                apply("round", decimal("2.50"), attribute("quantity")) to ".args[1]",
                apply("sub", literal("TEXT", "2"), integer("1")) to ".args[0]",
                apply("min", integer("1")) to ".args[0]",
            )
            for ((value, path) in bad) {
                val failure = assertThrows<BlfException> { fixture.submitRejected(mapOf("total" to value)) }
                assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
                assertTrue(failure.message.orEmpty().contains(".effect.value$path"), failure.message)
            }
        }
    }

    private fun validRules(): Map<String, Map<String, Any>> = mapOf(
        "total" to apply("add",
            apply("sub", apply("mul", attribute("unit_price"), attribute("quantity")), decimal("0.10")),
            apply("div", integer("1"), integer("2")),
        ),
        "round_positive" to apply("round", decimal("2.50")),
        "round_negative" to apply("round", decimal("-2.5")),
        "rounded" to apply("round", apply("toNumber", literal("TEXT", "-01.235")), integer("2")),
        "minimum" to apply("min", attribute("items")),
        "maximum" to apply("max", apply("abs", integer("-20")), decimal("20.25")),
        "empty_minimum" to apply("coalesce", apply("min", attribute("empty_items")), integer("7")),
        "limits" to apply("if", comparisons(), integer("1"), integer("0")),
    )

    private fun comparisons() = apply("and",
        apply("eq", integer("1"), decimal("1.00")),
        apply("eq", decimal("1.0"), decimal("1.00")),
        apply("ne", integer("1"), decimal("1.01")),
        apply("lt", integer("1"), decimal("1.01")),
        apply("le", decimal("1.0"), decimal("1.00")),
        apply("gt", decimal("1.01"), integer("1")),
        apply("ge", apply("ceil", decimal("-1.2")), apply("floor", decimal("-1.2"))),
        apply("isNull", apply("max", attribute("empty_items"))),
    )

    private fun failures() = mapOf(
        "integer-overflow" to apply("add", integer(Long.MAX_VALUE.toString()), integer("1")),
        "decimal-overflow" to apply("mul", decimal("9".repeat(38)), decimal("9")),
        "zero-divisor" to apply("div", integer("1"), decimal("0.00")),
        "conversion" to apply("toNumber", literal("TEXT", "1,23")),
        "precision" to decimal("10000"),
        "scale" to decimal("0.001"),
        "eager-branch" to apply("if", literal("BOOLEAN", true), decimal("1.00"),
            apply("div", integer("1"), integer("0"))),
    )

    private fun checkpoint(name: String) = Fixture(url, registry, TenantId(name))

    private class Fixture(url: String, registry: TypeRegistry, private val tenant: TenantId) : AutoCloseable {
        private val keys = Freigabe()
        private val scope = TransactionScope.Tenant(tenant)
        private val objects = PostgresRegisteredObjectStore(registry.snapshots)
        private val outbox = PostgresOutboxStore()
        private val jobs = PostgresRecalculationStore()
        private val caller = SecurityContext(
            "operator", "USER", Freigabe.ISSUER, tenant.value, null, setOf("iam-admin"), Instant.now(),
            UUID.randomUUID().toString(),
        )
        private val grants = Basiskomposition.GRANTS + Grant("iam-admin", "object.create", TYPE)
        val app = Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry)

        init {
            app.unitOfWork.execute(TransactionScope.Installation) {
                app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            app.allowlistPort.apply(scope, keys.eintraege)
        }

        fun create() = app.commands.create(caller, ObjectCreation("create", TYPE, mapOf(
            "quantity" to TypedValue.Integer(3),
            "unit_price" to money("1.20"),
            "items" to ObjectValue.IntegerList(listOf(4L, -3L, 8L)),
            "empty_items" to ObjectValue.IntegerList(emptyList()),
        ))).objectId

        fun submit(values: Map<String, Map<String, Any>>) =
            packageBytes(values).let { bytes -> app.rules.submit(caller, bytes, keys.nachweis(tenant, bytes)).stand }

        fun submitRejected(values: Map<String, Map<String, Any>>) {
            val bytes = packageBytes(values)
            val envelope = PackageEnvelope.read(bytes)
            val approval = PackageApproval(
                Basiskomposition.INSTALLATION_ID, scope, envelope.packageId, envelope.version, envelope.digest,
                Freigabe.POLICY, author = null, approver = null,
            )
            app.rules.submit(caller, bytes, approval)
        }

        fun activate(values: Map<String, Map<String, Any>>) {
            val stand = submit(values)
            app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
            assertEquals(1, app.ruleActivation.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant)).processed)
        }

        fun evaluateFailingStep(id: UUID): ErrorCode {
            val bytes = processPackage()
            val stand = app.rules.submit(caller, bytes, keys.nachweis(tenant, bytes)).stand
            app.rules.activate(caller, stand.packageId, stand.version, stand.digest)
            val rules = RuleStands(app.rules as CatalogView, AssignmentGate.DECLARATIONS)
            val evaluation = ProcessStepEvaluation(rules, objects)
            val ref = StepRef(stand.packageId, stand.version, stand.digest, "numeric_process", "check")
            return assertThrows<BlfException> {
                app.unitOfWork.execute(scope) {
                    evaluation.evaluate(it, tenant, ref, id, emptyMap(), caller.correlationId)
                }
            }.code
        }

        fun claim() = checkNotNull(app.recalculation.claim(tenant)).single()

        fun versions(id: UUID) = app.unitOfWork.execute(scope) { objects.versions(it, tenant, TYPE, id) }

        fun events() = app.unitOfWork.execute(scope) { outbox.unsent(it, tenant, null, 100).map { row -> row.eventId } }

        fun jobStatus(id: UUID) = app.unitOfWork.execute(scope) { jobs.find(it, tenant, id, false)?.status }

        override fun close() = app.close()
    }

    private object Types : TypeModuleProvider {
        override val types: List<Class<*>> = listOf(Calculation::class.java)
    }

    @ObjectType(TYPE)
    private data class Calculation(
        val quantity: Long,
        @Decimal(precision = 6, scale = 2) val unit_price: BigDecimal,
        val items: List<Long>,
        val empty_items: List<Long>,
        @Calculated @Decimal(precision = 6, scale = 2) val total: BigDecimal?,
        @Calculated val round_positive: Long?,
        @Calculated val round_negative: Long?,
        @Calculated @Decimal(precision = 6, scale = 2) val rounded: BigDecimal?,
        @Calculated val minimum: Long?,
        @Calculated @Decimal(precision = 6, scale = 2) val maximum: BigDecimal?,
        @Calculated val empty_minimum: Long?,
        @Calculated val limits: Long?,
    )

    private companion object {
        const val TYPE = "numeric_calculation"

        fun packageBytes(values: Map<String, Map<String, Any>>): ByteArray = CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to "numeric", "version" to "1", "schemaRefs" to listOf(TYPE),
            "rules" to values.map { (id, value) ->
                mapOf("ruleId" to id, "typeId" to TYPE,
                    "effect" to mapOf("kind" to "SET_CALCULATED_ATTRIBUTE", "attributeId" to id, "value" to value))
            },
        )).encodeToByteArray()

        fun processPackage(): ByteArray {
            val condition = apply("eq", apply("div", attribute("quantity"), integer("0")), decimal("0"))
            val rule = mapOf("ruleId" to "calculation", "typeId" to TYPE, "when" to condition, "effect" to
                mapOf("kind" to "DECIDE", "decision" to "OPEN", "explanation" to "Berechnung liefert null"))
            val process = mapOf(
                "id" to "numeric_process",
                "trigger" to mapOf("eventType" to "ObjectChanged.v2", "typeId" to TYPE),
                "steps" to listOf(mapOf("stepId" to "check", "type" to "EVALUATE_RULE", "ruleId" to "calculation")),
            )
            return CanonicalJson.write(mapOf(
                "formatVersion" to "1", "packageId" to "numeric-process", "version" to "1",
                "schemaRefs" to listOf(TYPE), "rules" to listOf(rule), "processes" to listOf(process),
            )).encodeToByteArray()
        }

        fun apply(op: String, vararg args: Map<String, Any>) = mapOf("op" to op, "args" to args.toList())

        fun attribute(name: String) = mapOf("op" to "attr", "source" to "resource", "name" to name)

        fun literal(type: String, value: Any) = mapOf("op" to "literal", "type" to type, "value" to value)

        fun integer(text: String) = literal("INTEGER", text)

        fun decimal(text: String) = literal("DECIMAL", text)

        fun money(text: String) = ObjectValue.Decimal(BigDecimal(text))
    }
}
