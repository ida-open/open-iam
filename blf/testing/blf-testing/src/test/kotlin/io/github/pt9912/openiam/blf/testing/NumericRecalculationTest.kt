package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Numerische Ausdrücke eines Regelpakets über Neuberechnung und Schrittauswertung, gegen die gebundenen Doubles. */
internal class NumericRecalculationTest {
    /**
     * @spec SPEC-460 Nr. 6
     * @spec SPEC-460 Nr. 7
     * @spec SPEC-460 Nr. 10
     * @spec LH-FA-03.a Wiederholung
     */
    @Test
    fun `Ausdruck speichert typisierte Ergebnisse und Wiederholung erzeugt keine Version`() {
        val world = World(validRules())
        val id = world.create()
        val job = world.claim()
        assertEquals(JobOutcome.COMPLETED, world.runner.process(job))
        val versions = world.versions(id)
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
        val events = world.events()
        assertEquals(JobOutcome.DISCARDED, world.runner.process(job))
        assertEquals(versions, world.versions(id))
        assertEquals(events, world.events())
    }

    /**
     * @spec SPEC-460 Nr. 7
     * @spec SPEC-460 Nr. 10
     * @spec SPEC-004 j)
     */
    @Test
    fun `Rechenfehler schreibt weder erste Wirkung noch Objektversion oder Ereignis`() {
        for ((name, value) in failures()) {
            val world = World(mapOf("round_positive" to apply("add", integer("40"), integer("2")), "total" to value))
            val id = world.create()
            val job = world.claim()
            val versions = world.versions(id)
            val events = world.events()
            assertEquals(JobOutcome.RETRY, world.runner.process(job), name)
            assertEquals(versions, world.versions(id), name)
            assertEquals(events, world.events(), name)
            assertEquals(RecalculationStatus.PENDING, world.jobStatus(job.jobId), name)
        }
    }

    /** @spec SPEC-460 Nr. 7 */
    @Test
    fun `numerischer Schrittfehler meldet EVALUATION_ERROR am gespeicherten Stand`() {
        val world = World(emptyMap(), processPackage())
        val id = world.create()
        val versions = world.versions(id)
        val events = world.events()
        val stand = world.catalog.active.getValue(TENANT).single().stand
        val ref = StepRef(stand.packageId, stand.version, stand.digest, "numeric_process", "check")
        val evaluation = ProcessStepEvaluation(
            RuleStands(world.catalog, ProcessDeclarations(emptyList())), world.objects, MemoryRelationStore(null),
            MemoryStandCauseStore(),
        )
        val failure = assertThrows<BlfException> {
            world.unitOfWork.execute(TransactionScope.Tenant(TENANT)) {
                evaluation.evaluate(it, TENANT, ref, id, emptyMap(), UUID(0, 9).toString())
            }
        }
        assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
        assertEquals(versions, world.versions(id))
        assertEquals(events, world.events())
    }

    /** Ein Mandant mit dem Typ der Rechnung und einem aktiven Paket aus [rules] oder dem Paket [file]. */
    private class World(rules: Map<String, Map<String, Any>>, file: ByteArray = packageBytes(rules)) {
        private val world = EngineWorld(TENANT)
        val unitOfWork = world.memoryUnitOfWork
        val objects = world.objects
        val catalog = PackageCatalog(listOf(SNAPSHOT)).apply { activate(TENANT, file.decodeToString()) }
        private val now = Instant.parse("2026-12-01T10:00:00Z")
        private val jobs = world.jobs
        private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
        private val component = ObjectComponent(
            unitOfWork, objects, OutboxEventWriter(world.outbox), world.authorization, world.audit, catalog,
            emptyList(), { now }, recalculation = RecalculationScheduler(stands, jobs, { now }),
            ledger = world.ledger { now }, counters = world.counters,
            standCauses = MemoryStandCauseStore(),
        )
        val runner = RecalculationRunner(
            unitOfWork, world.tenants, jobs, objects, stands, component, { now }, world.counters,
            { _, _ -> RecalculationRights(null, emptyMap()) },
            leaseDuration = Duration.ofSeconds(30), random = Random(7),
        )

        fun create(): UUID = component.create(CALLER, ObjectCreation("create", TYPE, mapOf(
            "quantity" to TypedValue.Integer(3),
            "unit_price" to money("1.20"),
            "items" to ObjectValue.IntegerList(listOf(4L, -3L, 8L)),
            "empty_items" to ObjectValue.IntegerList(emptyList()),
        ))).objectId

        fun claim() = checkNotNull(runner.claim(TENANT)).single()

        fun versions(id: UUID) = world.versions(TENANT, id)

        fun events() = world.events()

        fun jobStatus(id: UUID) = world.state.jobs[TENANT to id]?.status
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

    private companion object {
        const val TYPE = "numeric_calculation"
        val TENANT = TenantId("numerisch")
        val CALLER = SecurityContext(
            "operator", "USER", "https://idp.example", TENANT.value, null, setOf("object.create"), Instant.EPOCH,
            UUID(0, 8).toString(),
        )

        private fun moneyAttribute(name: String) =
            PropertyDefinition(name, DataType.DECIMAL, decimal = DecimalDefinition(6, 2), calculated = true)

        private fun calculatedInteger(name: String) = PropertyDefinition(name, DataType.INTEGER, calculated = true)

        val SNAPSHOT = SchemaSnapshot(TYPE, "", listOf(
            PropertyDefinition("quantity", DataType.INTEGER, required = true),
            PropertyDefinition("unit_price", DataType.DECIMAL, required = true, decimal = DecimalDefinition(6, 2)),
            PropertyDefinition("items", DataType.LIST, elementType = DataType.INTEGER, required = true),
            PropertyDefinition("empty_items", DataType.LIST, elementType = DataType.INTEGER, required = true),
            moneyAttribute("total"),
            calculatedInteger("round_positive"),
            calculatedInteger("round_negative"),
            moneyAttribute("rounded"),
            calculatedInteger("minimum"),
            moneyAttribute("maximum"),
            calculatedInteger("empty_minimum"),
            calculatedInteger("limits"),
        ), emptyList())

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
