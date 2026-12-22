package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ModelRecalculationRights
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleGraphCalculationPreview
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import java.time.Instant
import java.util.UUID

/**
 * Objekt `vermerk` mit dem Attribut `src` und dem berechneten `calc` desselben Datentyps; die Regel setzt `calc` auf
 * `src`, und `calc` ist rechterelevant. Läufer der Neuberechnung, Objektport und Vorschau über die Doubles des
 * Testkits; den Rechtevergleich beim Rückschreiben entscheidet [verdict], sonst der Guard des Testkits.
 */
internal class BlockBaselineWorld(private val type: DataType, private val element: DataType?) {
    val world = EngineWorld(TENANT)
    private val now = Instant.parse("2099-01-01T00:00:00Z")
    private val decimal = DecimalDefinition(10, 2).takeIf { DataType.DECIMAL in setOf(type, element) }
    private val snapshots = listOf(
        SchemaSnapshot(TYPE, "", listOf(
            PropertyDefinition("src", type, elementType = element, decimal = decimal),
            PropertyDefinition("calc", type, elementType = element, calculated = true, decimal = decimal),
        ), emptyList()),
    )
    private val packages = PackageCatalog(snapshots).apply { activate(TENANT, CALCULATION) }
    private val catalog: CatalogView = packages
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val rights = RecalculationRightsSource { _, _ ->
        RecalculationRights(ModelRecalculationRights(MODEL, mapOf(TYPE to setOf("calc"))), emptyMap())
    }
    private val memoryGuard = MemoryPolicySystem(null).rightsGuard().guard

    /** Antwort des Guards beim Rückschreiben; ohne sie antwortet der Guard des Testkits. */
    var verdict: RightsCheck? = null

    private val guard = object : RightsChangeGuard by memoryGuard {
        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck = verdict ?: memoryGuard.check(tx, handle, change, actors)
    }
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization, world.audit,
        catalog, emptyList(), { now },
        recalculation = RecalculationScheduler(stands, world.jobs, { now }, trackOpenInputs = true),
        ledger = world.ledger { now }, counters = world.counters,
        standCauses = MemoryStandCauseStore(),
    )
    private val runner = RecalculationRunner(
        world.memoryUnitOfWork, world.tenants, world.jobs, world.objects, stands, component, { now }, world.counters,
        rights, guard = guard,
    )
    val preview = RuleGraphCalculationPreview(
        stands, catalog, world.objects, world.relations, world.jobs,
        MemoryPolicyData(null, MemoryDeterminations()), { _, _, relations -> relations.map { false } },
    )
    val objectId: UUID = UUID(0, 7)
    private val context = SecurityContext(
        principalId = "operator", principalType = "USER", issuer = ISSUER, tenantId = TENANT.value, identityId = null,
        permissions = setOf("object.create", "object.read", "object.update", "attribute.write"),
        authenticatedAt = now, correlationId = UUID(0, 9).toString(),
    )
    private var commands = 0

    /** Legt das Objekt mit `calc` gleich [before] an, bei `null` ohne den Wert. */
    fun seed(before: ObjectValue?, src: ObjectValue) {
        val properties = mapOf("src" to src) + listOfNotNull(before?.let { "calc" to it })
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, objectId, TYPE, "", 1, properties))
        }
    }

    /** Legt den Vermerk von `calc` an; seine Eingabe ist nicht neu geschrieben. */
    fun seedBlock(baseline: ObjectValue?): PortableRecalculationBlock {
        val author = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(ISSUER, "autor")))
        val inputs = listOf(RecalculationBlockInput(objectId, "src", null, null, rewritten = false))
        val block = PortableRecalculationBlock(
            RecalculationBlockKey(TENANT, objectId, "calc"), baseline, inputs, author, now.minusSeconds(60), 1,
        )
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            check(world.jobs.putPortableBlock(tx, TENANT, block, null))
        }
        return block
    }

    /** Setzt `src` auf [value] und berechnet den entstandenen Auftrag. */
    fun recalculate(value: ObjectValue): JobOutcome {
        commands += 1
        val stored = checkNotNull(read { world.objects.find(it, TENANT, TYPE, objectId, false) })
        component.update(context, ObjectUpdate("update-$commands", TYPE, objectId, stored.version, mapOf("src" to value)))
        return runner.process(runner.claim(TENANT).orEmpty().single())
    }

    fun value(): ObjectValue? = read { world.objects.find(it, TENANT, TYPE, objectId, false) }?.properties?.get("calc")

    fun block(): PortableRecalculationBlock? = read { world.jobs.findPortableBlock(it, TENANT, objectId, "calc") }

    private fun <T> read(work: (Transaction) -> T): T = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT), work)

    companion object {
        const val TYPE = "vermerk"
        private const val ISSUER = "https://idp.example"
        val TENANT = TenantId("vermerk")
        val CALC = CalculatedAttributeRef(TYPE, "calc")
        private val MODEL = ModelStand("vermerk-policy", "1", 1)
        private val CALCULATION = """
            {"formatVersion":"1","packageId":"vermerk","version":"1","schemaRefs":["$TYPE"],
             "rules":[{"ruleId":"calc","typeId":"$TYPE","effect":{
               "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"calc",
               "value":{"op":"attr","source":"resource","name":"src"}
             }}]}
        """.trimIndent()
    }
}
