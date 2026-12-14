package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Ausgewertete Regel- und Befehlsfelder am gebundenen Stand und im Transaktionskontext des Aufrufers. */
internal class ProcessStepEvaluationTest {
    private val world = EngineWorld(TENANT)
    private val catalog = PackageCatalog(listOf(SNAPSHOT), DECLARATIONS)
    private val bound = catalog.activate(TENANT, rulePackage("1", false))
    private val active = catalog.activate(TENANT, rulePackage("2", true))
    private val reads = mutableListOf<Read>()
    private val objects = object : ObjectStore by world.objects {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean):
            ObjectInstance? {
            reads += Read(tx, tenantId, typeId, objectId, forUpdate)
            return world.objects.find(tx, tenantId, typeId, objectId, forUpdate)
        }
    }
    private val activeCatalog = object : CatalogView by catalog {
        override fun activeStands(tx: Transaction, tenantId: TenantId) = listOf(active)
    }
    private val evaluate: StepEvaluation = ProcessStepEvaluation(RuleStands(activeCatalog, DECLARATIONS), objects)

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
            assertEquals(
                listOf(first, second, first).map { Read(tx, TENANT, TYPE, it, false) },
                reads,
            )
        }
        noWrites(first, second)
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
        noWrites(first, second)
    }

    /** @spec SPEC-457 Nr. 2 */
    @Test
    fun `fehlende gebundene Version und abweichender Digest melden verschiedene Fehler`() {
        val selected = subject(TypedValue.Bool(false))
        val step = ref(bound, "auswahl", "check")
        assertFailure(step.copy(version = "archiviert"), selected, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
        assertFailure(step.copy(digest = active.digest), selected, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        noWrites(selected)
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
        noWrites(selected)
    }

    /** @spec SPEC-457 Nr. 2 */
    @Test
    fun `ruhender Objektwert ist ein unbestimmtes Regelergebnis`() {
        val selected = subject(UndeterminedValue)
        assertFailure(ref(bound, "auswahl", "check"), selected, ErrorCode.EVALUATION_BASIS_DORMANT)
        noWrites(selected)
    }

    private fun subject(eligible: ObjectValue): UUID = UUID.randomUUID().also { id ->
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.objects.insert(tx, TENANT, ObjectInstance(TENANT, id, TYPE, "", 1, mapOf("eligible" to eligible)))
        }
    }

    private fun assertFailure(ref: StepRef, id: UUID?, error: ErrorCode) {
        assertEquals(error, assertThrows<BlfException> {
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx -> run(tx, ref, id) }
        }.code)
    }

    private fun run(tx: Transaction, ref: StepRef, id: UUID?): StepInputs =
        evaluate.evaluate(tx, TENANT, ref, id, emptyMap(), UUID(0, 8).toString())

    private fun noWrites(vararg ids: UUID) {
        for (id in ids) assertEquals(listOf(1L), world.versions(TENANT, id).map { it.version })
        assertTrue(world.events().isEmpty())
        assertTrue(world.state.audit.isEmpty())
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
        ), emptyList())
        val DECLARATIONS = ProcessDeclarations(listOf(CommandDeclaration("ASSIGN_ROLE", listOf(
            FieldDeclaration("identityId", AttributeType.UUID, required = true),
            FieldDeclaration("roleId", AttributeType.UUID, required = true),
        ))))

        fun ref(stand: RuleStand, definition: String, step: String) =
            StepRef(stand.packageId, stand.version, stand.digest, definition, step)

        fun fields(identity: UUID, role: UUID) =
            mapOf("identityId" to TypedValue.Text(identity.toString()), "roleId" to TypedValue.Text(role.toString()))

        fun rulePackage(version: String, eligible: Boolean) = """
            {"formatVersion":"1","packageId":"process-evaluation","version":"$version","schemaRefs":["$TYPE"],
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

        private fun literalRole(id: UUID) = """{"op":"literal","type":"UUID","value":"$id"}"""
    }
}
