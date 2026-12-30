package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedAttributeRead
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.EvaluationBudgetExceeded
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.memory
import java.math.BigDecimal
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

/** Ausgewertete Regel- und Befehlsfelder am gebundenen Stand und im Transaktionskontext des Aufrufers. */
internal class ProcessStepEvaluationTest {
    private val world = EngineWorld(TENANT)
    private val catalog = PackageCatalog(listOf(SNAPSHOT), DECLARATIONS)
    private val bound = catalog.activate(TENANT, rulePackage("1", false))
    private val active = catalog.activate(TENANT, rulePackage("2", true))
    private val alternate = catalog.activate(TENANT, rulePackage("1", true, packageId = "other-evaluation"))
    private val reads = mutableListOf<Read>()
    private val objects = object : ObjectStore by world.objects {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean):
            ObjectInstance? {
            reads += Read(tx, tenantId, typeId, objectId, forUpdate)
            return world.objects.find(tx, tenantId, typeId, objectId, forUpdate)
        }
    }
    private val activeCatalog = object : CatalogView by catalog {
        override fun activeStands(tx: Transaction, tenantId: TenantId) = listOf(active, alternate)
    }
    private val engine = ProcessStepEvaluation(
        RuleStands(activeCatalog, DECLARATIONS), objects, world.relations, world.standCauses,
    )
    private val evaluate: StepEvaluation = engine
    private val candidates: ProcessCandidateEvaluation = engine

    /**
     * Die Kandidatenauswertung liest das Objekt allein aus dem Kandidaten, nicht aus dem Speicher, und nennt je Regel
     * und Feld die direkten Positionen mit ihrer Version; eine Position mit eigener Version trägt diese, `$id` keine.
     *
     * @spec SPEC-457 Nr. 5
     */
    @Test
    fun `Kandidat liest allein seine Grundlage und nennt die Positionen mit Version`() {
        val stored = subject(TypedValue.Bool(true))
        val candidate = ObjectInstance(TENANT, stored, TYPE, "", 4, mapOf("eligible" to TypedValue.Bool(false)))
        val subject = CandidateSubject(candidate, 4, mapOf("eligible" to 3), evaluatedAttributes = emptySet())
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            val rule = candidates.evaluate(tx, TENANT, ref(bound, "auswahl", "check"), subject, emptyMap(), "c")
            assertEquals(true, rule.result.matched)
            assertEquals(
                CandidateDependencies(listOf(CandidateRead(TYPE, stored, 3, "eligible"))), rule.ruleDependencies,
            )
            val withRole = candidate.copy(
                properties = candidate.properties + ("role" to TypedValue.Text(EXPECTED_ROLE.toString())),
            )
            val command = candidates.evaluate(
                tx, TENANT, ref(bound, "ohne_eingabe", "assign"), subject.copy(instance = withRole), emptyMap(), "c",
            )
            assertEquals(fields(stored, EXPECTED_ROLE), command.result.values)
            assertEquals(
                mapOf(
                    "identityId" to CandidateDependencies(emptyList()),
                    "roleId" to CandidateDependencies(listOf(CandidateRead(TYPE, stored, 4, "role"))),
                ),
                command.fieldDependencies,
            )
        }
        assertEquals(emptyList<Read>(), reads)
    }

    /**
     * Ein Kandidat eines anderen Mandanten ist `EVALUATION_ERROR`, bevor die Auswertung den Stand liest.
     *
     * @spec SPEC-457 Nr. 5 a)
     */
    @Test
    fun `Kandidat eines anderen Mandanten ist ein Auswertungsfehler`() {
        val foreign = ObjectInstance(TenantId("anderer"), UUID(0, 9), TYPE, "", 1, emptyMap())
        val step = ref(bound, "auswahl", "check").copy(digest = "kein-stand")
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> {
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                candidates.evaluate(tx, TENANT, step, CandidateSubject(foreign, 1, evaluatedAttributes = emptySet()), emptyMap(), "c")
            }
        }.code)
    }

    /** @spec SPEC-457 Nr. 1 */
    @Test
    fun `Regel verwendet den gebundenen Stand und den Objektzustand des Aufrufers`() {
        val first = subject(TypedValue.Bool(false))
        val second = subject(TypedValue.Bool(true))
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            val old = ref(bound, "auswahl", "check")
            assertEquals(true, run(tx, old, first).matched)
            assertEquals(false, run(tx, old, second).matched)
            assertEquals(false, run(tx, ref(active, "auswahl", "check"), first).matched)
            val other = ref(alternate, "auswahl", "check")
            assertEquals(false, assertDoesNotThrow { run(tx, other, first) }.matched)
            assertEquals(true, run(tx, other, second).matched)
            assertEquals(
                listOf(first, second, first, first, second).map { Read(tx, TENANT, TYPE, it, false) },
                reads,
            )
        }
    }

    /** @spec SPEC-457 Nr. 1 */
    @Test
    fun `Befehlsfelder folgen der genannten Definition und dem tatsächlich gelesenen Objekt`() {
        val first = subject(TypedValue.Bool(false))
        val second = subject(TypedValue.Bool(true))
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            val step = ref(bound, "auswahl", "assign")
            assertEquals(fields(first, EXPECTED_ROLE), run(tx, step, first).values)
            assertEquals(fields(second, EXPECTED_ROLE), run(tx, step, second).values)
            assertEquals(fields(first, OTHER_ROLE), run(tx, step.copy(definitionId = "andere_auswahl"), first).values)
        }
    }

    /**
     * @spec SPEC-030 Fehlt der gebundene Stand, meldet die Auswertung den Fehler ohne Schreiboperation.
     * @spec SPEC-457 Nr. 2
     */
    @Test
    fun `fehlende gebundene Version und abweichender Digest melden verschiedene Fehler`() {
        val selected = subject(TypedValue.Bool(false))
        val step = ref(bound, "auswahl", "check")
        assertFailure(step.copy(digest = active.digest), selected, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        assertTrue(catalog.active.getValue(TENANT).removeAll { it.stand == bound })
        assertFailure(step, selected, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
    }

    /** @spec SPEC-457 Nr. 2 */
    @Test
    fun `fehlende Definition, Objekt und Befehlsfeld melden Auswertungsfehler`() {
        val selected = subject(TypedValue.Bool(false))
        val step = ref(bound, "auswahl", "assign")
        assertFailure(step.copy(definitionId = "entfernt"), selected, ErrorCode.EVALUATION_ERROR)
        assertFailure(step, UUID(0, 7), ErrorCode.EVALUATION_ERROR)
        assertFailure(step, null, ErrorCode.EVALUATION_ERROR)

        val missingRole = ref(bound, "ohne_eingabe", "assign")
        assertFailure(missingRole, selected, ErrorCode.EVALUATION_ERROR)
    }

    /** @spec SPEC-457 Nr. 2 */
    @Test
    fun `ruhender Objektwert ist ein unbestimmtes Regelergebnis`() {
        val selected = subject(UndeterminedValue)
        assertFailure(ref(bound, "auswahl", "check"), selected, ErrorCode.EVALUATION_BASIS_DORMANT)
        val failure = undetermined(ref(bound, "auswahl", "check"), mapOf("eligible" to UndeterminedValue))
        assertEquals(ErrorCode.EVALUATION_BASIS_DORMANT to listOf("eligible"), failure)
    }

    /**
     * Ein Feld ohne Wert steht vor dem Feld, das den unbestimmten Wert liest: Der Befehl meldet den unbestimmten Wert
     * mit den gelesenen Positionen aller Felder, auch wenn er in einem Feld `properties` steht. Ohne unbestimmten Wert
     * nennt der Fehler keinen.
     *
     * @spec SPEC-401 Nr. 4 a) (7)
     * @spec SPEC-462 Nr. 4
     */
    @Test
    fun `ein unbestimmtes Feld geht einem fehlenden Feld vor`() {
        val objekt = catalog.activate(TENANT, OBJECT_PACKAGE)
        val expected = ErrorCode.EVALUATION_ERROR to listOf("amount", "rank")
        assertEquals(expected, undetermined(ref(objekt, "pflege", "update"), mapOf("rank" to UndeterminedValue)))
        assertEquals(ErrorCode.EVALUATION_ERROR to listOf("role"),
            undetermined(ref(bound, "ohne_eingabe", "assign"), mapOf("role" to UndeterminedValue)))
        for (missing in listOf(emptyMap(), mapOf("role" to PseudonymizedValue("D1.fixture.${"A".repeat(43)}")))) {
            assertEquals(null, undetermined(ref(bound, "ohne_eingabe", "assign"), missing))
        }
    }

    /** Code und gelesene Attribute, wenn der Schritt an einem unbestimmten Wert scheitert, sonst `null`. */
    private fun undetermined(step: StepRef, values: Map<String, ObjectValue>): Pair<ErrorCode, List<String>>? {
        val candidate = CandidateSubject(ObjectInstance(TENANT, UUID(0, 9), TYPE, "", 2, values), 2, evaluatedAttributes = emptySet())
        val failure = assertThrows<BlfException> {
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                candidates.evaluate(tx, TENANT, step, candidate, emptyMap(), "c")
            }
        }
        return (failure as? UndeterminedAttributeRead)?.let { it.code to it.reads.map { read -> read.attributeId } }
    }

    /**
     * Z3 im Prozessschritt: Die Regel rechnet `add` über `coalesce(amount, rank)` mit fehlendem `amount` und dem
     * größten `INTEGER`; der gewählte Wert ist ein `DECIMAL`, die Summe liegt über 64 Bit, und die Regel trifft zu.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei coalesce
     * @spec SPEC-457 Nr. 1
     */
    @Test
    fun `Regel des Schritts rechnet mit dem gewaehlten INTEGER-Wert als DECIMAL`() {
        val numbers = catalog.activate(TENANT, NUMBER_PACKAGE)
        val largest = UUID.randomUUID().also { id ->
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                world.objects.insertFixture(
                    tx, TENANT,
                    ObjectInstance(TENANT, id, TYPE, "", 1, mapOf("rank" to TypedValue.Integer(Long.MAX_VALUE))),
                )
            }
        }
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            assertEquals(true, run(tx, ref(numbers, "zahl", "check"), largest).matched)
        }
    }

    /**
     * `UPDATE_OBJECT` nennt je Attribut ein Feld `properties.<attributeId>`: In `values` steht der Wert in seiner Form
     * nach SPEC-001, `DECIMAL` als `ObjectValue.Decimal`; die Kandidatenauswertung nennt je Feld die gelesene Position.
     * Fehlt ein Wert, ist das `EVALUATION_ERROR`.
     *
     * @spec SPEC-401 Nr. 1 e) (1)
     * @spec SPEC-401 Nr. 1 e) (4)
     * @spec SPEC-401 Nr. 1 e) (5)
     * @spec SPEC-457 Nr. 1
     * @spec SPEC-457 Nr. 5
     */
    @Test
    fun `Objektbefehl nennt je Attribut ein Feld in der Form des Attributs`() {
        val objekt = catalog.activate(TENANT, OBJECT_PACKAGE)
        val amount = ObjectValue.Decimal(BigDecimal("2.50"))
        val values = mapOf("amount" to amount, "rank" to TypedValue.Integer(7))
        val full = UUID.randomUUID()
        val partial = UUID.randomUUID()
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, full, TYPE, "", 1, values))
            world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, partial, TYPE, "", 1, values - "amount"))
        }
        val step = ref(objekt, "pflege", "update")
        val expected = mapOf(
            "typeId" to TypedValue.Text(TYPE), "objectId" to TypedValue.Text(full.toString()),
            "properties.amount" to amount, "properties.rank" to TypedValue.Integer(7),
        )
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            assertEquals(expected, run(tx, step, full).values)
            val candidate = ObjectInstance(TENANT, full, TYPE, "", 4, values)
            val command = candidates.evaluate(tx, TENANT, step, CandidateSubject(candidate, 4, evaluatedAttributes = emptySet()), emptyMap(), "c")
            assertEquals(expected, command.result.values)
            assertEquals(
                mapOf(
                    "typeId" to CandidateDependencies(emptyList()),
                    "objectId" to CandidateDependencies(emptyList()),
                    "properties.amount" to CandidateDependencies(listOf(CandidateRead(TYPE, full, 4, "amount"))),
                    "properties.rank" to CandidateDependencies(listOf(CandidateRead(TYPE, full, 4, "rank"))),
                ),
                command.fieldDependencies,
            )
        }
        assertFailure(step, partial, ErrorCode.EVALUATION_ERROR)
    }

    /**
     * Ein unbestimmter oder pseudonymisierter Wert in einem Feld außerhalb von `properties` (hier `roleId` von
     * `ASSIGN_ROLE`) ist `EVALUATION_ERROR`, am gespeicherten Objekt wie am Kandidaten; ebenso ein Wert in Listenform,
     * den das Objekt entgegen seinem Schema trägt. In einem Feld `properties.<attributeId>` bleibt derselbe Wert
     * unverändert stehen; über ihn entscheidet der Handler.
     *
     * @spec SPEC-401 Nr. 1 e) (5)
     * @spec SPEC-462 Nr. 4
     * @spec SPEC-457 Nr. 5
     */
    @Test
    fun `unbestimmter, pseudonymisierter oder Listenwert ausserhalb von properties ist ein Auswertungsfehler`() {
        val objekt = catalog.activate(TENANT, OBJECT_PACKAGE)
        val forms = listOf(
            UndeterminedValue, PseudonymizedValue("D1.fixture.${"A".repeat(43)}"),
            ObjectValue.TextList(listOf(UUID(0, 1).toString())),
        )
        for (value in forms) {
            val id = UUID.randomUUID()
            val properties = mapOf("role" to value, "amount" to value, "rank" to value)
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, id, TYPE, "", 1, properties))
            }
            val assign = ref(bound, "ohne_eingabe", "assign")
            assertFailure(assign, id, ErrorCode.EVALUATION_ERROR)
            val candidate = CandidateSubject(ObjectInstance(TENANT, id, TYPE, "", 2, properties), 2, evaluatedAttributes = emptySet())
            assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> {
                world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                    candidates.evaluate(tx, TENANT, assign, candidate, emptyMap(), "c")
                }
            }.code)
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                val values = run(tx, ref(objekt, "pflege", "update"), id).values
                assertEquals(
                    mapOf("properties.amount" to value, "properties.rank" to value),
                    values.filterKeys { it.startsWith("properties.") },
                )
            }
        }
    }

    /**
     * @spec SPEC-460 Nr. 11 Felder eines Schritts teilen ein Budget und zählen das Objekt einmal
     * @spec SPEC-043 f) Abbruch beim ersten Feld jenseits der Grenze
     * @spec SPEC-457 Nr. 2 gebundener Stand nach dem Senken der Tiefe
     */
    @Test
    fun `ein Prozessschritt hat genau eine Eingabe und ein gemeinsames Schrittkonto`() {
        val item = catalog.activate(TENANT, OBJECT_PACKAGE)
        val event = ObjectInstance(TENANT, UUID(0, 9), TYPE, "", 1, mapOf(
            "amount" to ObjectValue.Decimal(BigDecimal("7.50")), "rank" to TypedValue.Integer(3),
        ))
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx -> world.objects.insertFixture(tx, TENANT, event) }
        val step = ref(item, "pflege", "update")
        val subject = CandidateSubject(event, 1, evaluatedAttributes = emptySet())
        fun run(limits: EngineLimits) = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            val candidates: ProcessCandidateEvaluation = ProcessStepEvaluation(
                RuleStands(activeCatalog, DECLARATIONS, limits), objects, world.relations, world.standCauses,
            )
            candidates.evaluate(tx, TENANT, step, subject, emptyMap(), "c")
        }
        assertEquals(4, run(EngineLimits(maxInputBytes = 16, maxSteps = 7)).result.values.size)
        val short = ProcessStepEvaluation(
            RuleStands(activeCatalog, DECLARATIONS, EngineLimits(maxDepth = 1)),
            objects, world.relations, world.standCauses,
        )
        val deep = assertThrows<EvaluationBudgetExceeded> {
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                short.evaluate(tx, TENANT, ref(bound, "auswahl", "check"), event.id, emptyMap(), "c")
            }
        }
        assertEquals("maxDepth", deep.limit)
        var ticks = 0L
        val timeout = EngineLimits(maxDuration = 1) { ticks.also { ticks += 1_000_001 } }
        assertEquals(ErrorCode.EVALUATION_TIMEOUT, assertThrows<BlfException> { run(timeout) }.code)
        for ((limit, settings) in listOf(
            "maxSteps" to EngineLimits(maxSteps = 6), "maxInputBytes" to EngineLimits(maxInputBytes = 15),
        )) {
            val failure = assertThrows<BlfException> { run(settings) }
            assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure.code)
            assertEquals("limit=$limit", failure.message)
        }
    }

    /** @spec SPEC-128 Eine Warnung je betroffener Regel und Schritt beim Laden auf jedem Replikat. */
    @Test
    fun `der Schritt meldet die groesste Tiefe aller Felder beim ersten Laden`() {
        val rules = listOf("first", "second").joinToString(",") { id ->
            """{"ruleId":"$id","typeId":"$TYPE","when":{"op":"eq","args":[
                {"op":"attr","source":"resource","name":"eligible"},{"op":"literal","type":"BOOLEAN","value":true}]},
                "effect":{"kind":"DECIDE","decision":"READY","explanation":"Passender Zustand"}}"""
        }
        fun field(name: String): String {
            val attr = """{"op":"attr","source":"resource","name":"$name"}"""
            val two = """{"op":"coalesce","args":[$attr,$attr]}"""
            return if (name == "amount") two else """{"op":"coalesce","args":[$two,$attr]}"""
        }
        val content = OBJECT_PACKAGE.replace("\"rules\":[]", "\"rules\":[$rules]")
            .replace(Regex(""""amount":[{][^}]+}"""), """"amount":${field("amount")}""")
            .replace(Regex(""""rank":[{][^}]+}"""), """"rank":${field("rank")}""")
        val packages = PackageCatalog(listOf(SNAPSHOT), DECLARATIONS)
        val stand = packages.activate(TENANT, content)
        val logs = mutableListOf<LogEntry>()
        val observer = object : ObservabilityPort by MemoryObservability(null) {
            override fun log(entry: LogEntry) { logs += entry }
        }
        fun load(depth: Int) {
            val stands = RuleStands(packages, DECLARATIONS, EngineLimits(maxDepth = depth), observer)
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                repeat(2) { assertEquals(stand, stands.active(tx, TENANT).single().stand) }
            }
        }
        load(3)
        assertTrue(logs.isEmpty())
        repeat(2) {
            logs.clear()
            load(1)
            assertEquals(3, logs.size)
            assertEquals(setOf("first", "second"), logs.mapNotNull { it.fields["rule_id"] }.toSet())
            val step = logs.single { it.fields["step_id"] == "update" }
            assertEquals("pflege", step.fields["definition_id"])
            assertEquals("3", step.fields["depth"])
            logs.forEach { log ->
                assertEquals(LogLevel.WARN, log.level)
                assertEquals("Ausdruck tiefer als maxDepth", log.message)
                assertEquals("1", log.fields["max_depth"])
                assertEquals(TENANT.value, log.fields["tenant_id"])
                assertEquals(stand.packageId, log.fields["package_id"])
                assertEquals(stand.version, log.fields["rule_package_version"])
                val source = if (log == step) setOf("definition_id", "step_id") else setOf("rule_id")
                assertEquals(source + setOf(
                    "tenant_id", "package_id", "rule_package_version", "depth", "max_depth",
                    "operation", "result", "duration_ms", "correlation_id",
                ), log.fields.keys)
            }
        }
    }

    private fun subject(eligible: ObjectValue): UUID = UUID.randomUUID().also { id ->
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, id, TYPE, "", 1, mapOf("eligible" to eligible)))
        }
    }

    private fun assertFailure(ref: StepRef, id: UUID?, error: ErrorCode) {
        assertEquals(error, assertThrows<BlfException> {
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx -> run(tx, ref, id) }
        }.code)
    }

    private fun run(tx: Transaction, ref: StepRef, id: UUID?): StepInputs {
        val pendingWrites = tx.memory().writes
        val before = pendingWrites.toMap()
        return try {
            evaluate.evaluate(tx, TENANT, ref, id, emptyMap(), UUID(0, 8).toString())
        } finally {
            assertEquals(before, pendingWrites, "Schreibmenge der Aufrufertransaktion nach der Auswertung")
        }
    }

    private data class Read(
        val transaction: Transaction, val tenant: TenantId, val type: String, val id: UUID, val locked: Boolean,
    )

    private companion object {
        const val TYPE = "candidate"
        val TENANT = TenantId("auswerten")
        val EXPECTED_ROLE: UUID = UUID(0, 20)
        val OTHER_ROLE: UUID = UUID(0, 21)
        val SNAPSHOT = SchemaSnapshot(TYPE, "", listOf(
            PropertyDefinition("eligible", DataType.BOOLEAN),
            PropertyDefinition("role", DataType.UUID),
            PropertyDefinition("rank", DataType.INTEGER),
            PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(20, 2)),
        ), emptyList())
        val DECLARATIONS = ProcessDeclarations(listOf(CommandDeclaration("ASSIGN_ROLE", listOf(
            FieldDeclaration("identityId", AttributeType.UUID, required = true),
            FieldDeclaration("roleId", AttributeType.UUID, required = true),
        ), candidate = true), CommandDeclaration("UPDATE_OBJECT", listOf(
            FieldDeclaration("typeId", AttributeType.TEXT, required = true),
            FieldDeclaration("objectId", AttributeType.UUID, required = true),
        ), candidate = true)))

        fun ref(stand: RuleStand, definition: String, step: String) =
            StepRef(stand.packageId, stand.version, stand.digest, definition, step)

        fun fields(identity: UUID, role: UUID) =
            mapOf("identityId" to TypedValue.Text(identity.toString()), "roleId" to TypedValue.Text(role.toString()))

        fun rulePackage(version: String, eligible: Boolean, packageId: String = "process-evaluation") = """
            {"formatVersion":"1","packageId":"$packageId","version":"$version","schemaRefs":["$TYPE"],
             "rules":[{"ruleId":"bound_rule","typeId":"$TYPE",
               "when":{"op":"eq","args":[{"op":"attr","source":"resource","name":"eligible"},
                                        {"op":"literal","type":"BOOLEAN","value":$eligible}]},
               "effect":{"kind":"DECIDE","decision":"READY","explanation":"Passender Zustand"}}],
             "processes":[
                ${definition("andere_auswahl", literalRole(OTHER_ROLE))},
                ${definition("auswahl", literalRole(EXPECTED_ROLE))},
                ${definition("ohne_eingabe", """{"op":"attr","source":"resource","name":"role"}""")}
             ]}
        """.trimIndent()

        fun definition(name: String, role: String) = """
            {"id":"$name","trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE","change":"CREATED"},
             "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"bound_rule"},
               {"stepId":"assign","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                 "identityId":{"op":"attr","source":"resource","name":"${'$'}id"},"roleId":$role}}]}
        """.trimIndent()

        /** Regel `bound_rule`: `add(coalesce(amount, rank), 1) > 0`, Prozess `zahl` wie [definition]. */
        val NUMBER_PACKAGE = """
            {"formatVersion":"1","packageId":"zahl-evaluation","version":"1","schemaRefs":["$TYPE"],
             "rules":[{"ruleId":"bound_rule","typeId":"$TYPE",
               "when":{"op":"gt","args":[{"op":"add","args":[{"op":"coalesce","args":[
                 {"op":"attr","source":"resource","name":"amount"},{"op":"attr","source":"resource","name":"rank"}]},
                 {"op":"literal","type":"INTEGER","value":"1"}]},{"op":"literal","type":"INTEGER","value":"0"}]},
               "effect":{"kind":"DECIDE","decision":"READY","explanation":"Summe positiv"}}],
             "processes":[${definition("zahl", literalRole(EXPECTED_ROLE))}]}
        """.trimIndent()

        /** Prozess `pflege`: `UPDATE_OBJECT` am auslösenden Objekt mit `amount` und `rank` aus dem Objekt. */
        val OBJECT_PACKAGE = """
            {"formatVersion":"1","packageId":"objekt-evaluation","version":"1","schemaRefs":["$TYPE"],"rules":[],
             "processes":[{"id":"pflege","trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE"},
               "steps":[{"stepId":"update","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                 "typeId":{"op":"literal","type":"TEXT","value":"$TYPE"},
                 "objectId":{"op":"attr","source":"resource","name":"${'$'}id"},
                 "properties":{"amount":{"op":"attr","source":"resource","name":"amount"},
                   "rank":{"op":"attr","source":"resource","name":"rank"}}}}]}]}
        """.trimIndent()

        private fun literalRole(id: UUID) = """{"op":"literal","type":"UUID","value":"$id"}"""
    }
}
