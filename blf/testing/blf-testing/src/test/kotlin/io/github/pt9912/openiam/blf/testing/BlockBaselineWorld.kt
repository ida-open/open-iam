package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.UndeterminedValue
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
 * [calcSource], und `calc` ist rechterelevant. Mit [noteSource] führt das Objekt zusätzlich das berechnete `note`,
 * gleich dem dort genannten Attribut; rechterelevant ist es allein, wenn `calc` es liest. Läufer der
 * Neuberechnung, Objektport und Vorschau über die Doubles des Testkits; den Rechtevergleich beim Rückschreiben
 * entscheidet [verdict], sonst der Guard des Testkits.
 */
internal class BlockBaselineWorld(
    private val type: DataType, private val element: DataType?,
    private val noteSource: String? = null, private val calcSource: String = "src",
) {
    val world = EngineWorld(TENANT)
    private val now = Instant.parse("2099-01-01T00:00:00Z")
    private val decimal = DecimalDefinition(10, 2).takeIf { DataType.DECIMAL in setOf(type, element) }
    private val snapshots = listOf(
        SchemaSnapshot(TYPE, "", listOfNotNull(
            PropertyDefinition("src", type, elementType = element, decimal = decimal),
            calculated("calc"),
            noteSource?.let { calculated("note") },
        ), emptyList()),
    )
    private val packages = PackageCatalog(snapshots).apply { activate(TENANT, calculation()) }
    private val catalog: CatalogView = object : CatalogView by packages {
        override fun deletionDeclarations(typeId: String) = DeletionDeclarations(false, emptyList())
    }
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val rights = RecalculationRightsSource { _, _ ->
        RecalculationRights(ModelRecalculationRights(MODEL, mapOf(TYPE to setOf("calc"))), emptyMap())
    }

    /** Zahl der folgenden Schreibungen eines Vermerks, die ihr Compare-and-Set verlieren und nichts schreiben. */
    var lostBlockWrites = 0

    /** Zahl der verlorenen Schreibungen. */
    var lostSoFar = 0
        private set
    private val jobs = object : RecalculationStore by world.jobs, PortableRecalculationBlocks by world.jobs {
        override fun putPortableBlock(
            tx: Transaction, tenantId: TenantId, block: PortableRecalculationBlock, expectedVersion: Long?,
        ) = !lost() && world.jobs.putPortableBlock(tx, tenantId, block, expectedVersion)

        override fun removeBlock(
            tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String, expectedVersion: Long,
        ) = !lost() && world.jobs.removeBlock(tx, tenantId, objectId, attributeId, expectedVersion)

        private fun lost(): Boolean {
            if (lostBlockWrites == 0) return false
            lostBlockWrites--
            lostSoFar++
            return true
        }
    }
    private val memoryGuard = MemoryPolicySystem(null).rightsGuard().guard

    /** Antwort des Guards beim Rückschreiben; ohne sie antwortet der Guard des Testkits. */
    var verdict: RightsCheck? = null

    /** Jede Änderung, die der Guard beim Rückschreiben prüft, in der Reihenfolge der Prüfung. */
    val checked = mutableListOf<RightsChange>()

    private val guard = object : RightsChangeGuard by memoryGuard {
        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            checked += change
            return verdict ?: memoryGuard.check(tx, handle, change, actors)
        }
    }
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization, world.audit,
        catalog, emptyList(), { now },
        recalculation = RecalculationScheduler(stands, jobs, { now }, trackOpenInputs = true),
        ledger = world.ledger { now }, counters = world.counters,
        standCauses = MemoryStandCauseStore(),
    )
    private val runner = RecalculationRunner(
        world.memoryUnitOfWork, world.tenants, jobs, world.objects, stands, component, { now }, world.counters,
        rights, guard = guard,
    )
    val preview = RuleGraphCalculationPreview(
        stands, catalog, world.objects, world.relations, world.jobs,
        MemoryPolicyData(null, MemoryDeterminations()), { _, _, relations -> relations.map { false } },
    )
    val objectId: UUID = UUID(0, 7)
    private val context = SecurityContext(
        principalId = "operator", principalType = "USER", issuer = ISSUER, tenantId = TENANT.value, identityId = null,
        permissions = setOf("object.create", "object.read", "object.update", "object.delete", "attribute.write"),
        authenticatedAt = now, correlationId = UUID(0, 9).toString(),
    )
    private var commands = 0

    /**
     * Legt das Objekt mit `calc` gleich [before] und `note` gleich [note] an, bei `null` ohne den Wert; jede Position
     * trägt [causes].
     */
    fun seed(
        before: ObjectValue?, src: ObjectValue, causes: CauseSet = fixtureOperationCauses, note: ObjectValue? = null,
    ) {
        val properties = mapOf("src" to src) +
            listOfNotNull(before?.let { "calc" to it }, note?.let { "note" to it })
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.objects.insertFixture(tx, TENANT, ObjectInstance(TENANT, objectId, TYPE, "", 1, properties),
                causeSet = causes)
        }
    }

    /** Legt den Vermerk von `calc` an; ohne weitere Angabe ist seine Eingabe nicht neu geschrieben. */
    fun seedBlock(
        baseline: ObjectValue?, causes: CauseSet = causes("autor"), jobs: List<RecalculationBlockJob> = emptyList(),
        rewritten: Boolean = false, input: String = "src",
    ): PortableRecalculationBlock {
        val inputs = listOf(RecalculationBlockInput(objectId, input, null, null, rewritten))
        val block = PortableRecalculationBlock(
            RecalculationBlockKey(TENANT, objectId, "calc"), baseline, inputs, causes, jobs,
            now.minusSeconds(60), 1,
        )
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            check(world.jobs.putPortableBlock(tx, TENANT, block, null))
        }
        return block
    }

    /** Setzt `src` auf [value] und berechnet den entstandenen Auftrag. */
    fun recalculate(value: ObjectValue): JobOutcome {
        update(value)
        return runner.process(runner.claim(TENANT).orEmpty().single())
    }

    /** Vereinigt [causes] allein in die Urhebermenge des berechneten Attributs; `src` behält seine. */
    fun unite(causes: CauseSet) = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
        MemoryStandCauseStore().unite(tx, TENANT, StandKey.Position(TYPE, objectId, "calc"), causes)
    }

    /** Urhebermenge der Position von [attributeId]. */
    fun position(attributeId: String = "calc"): CauseSet =
        read { MemoryStandCauseStore().read(it, TENANT, StandKey.Position(TYPE, objectId, attributeId)) }

    /**
     * Berechnet den Auftrag [jobId] mit [causes]; ein bestehender Auftrag mit dieser Kennung wird erneut fällig, wie
     * nach einer Wiederaufnahme.
     */
    fun calculate(jobId: UUID, causes: CauseSet, version: String = "1"): JobOutcome {
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            val known = world.jobs.find(tx, TENANT, jobId, forUpdate = false)
            if (known == null) {
                world.jobs.insert(tx, TENANT, RecalculationJob(
                    TENANT, jobId, objectId, TYPE, RuleVersion(PACKAGE, version), RecalculationCause.Change(jobId), 1,
                    causes, RecalculationStatus.PENDING, 0, now, 1, null,
                ))
            } else {
                check(world.jobs.update(tx, TENANT, known.copy(status = RecalculationStatus.PENDING, nextRunAt = now,
                    causes = causes, leaseVersion = known.leaseVersion + 1, leaseUntil = null), known.leaseVersion))
            }
        }
        return runner.process(runner.claim(TENANT).orEmpty().single { it.jobId == jobId })
    }

    /**
     * Aktiviert den Stand `2` des Pakets; er setzt `note` auf den Text [note] und `calc` auf den Text [calc], ohne
     * Angabe auf den Wert des ersten Stands.
     */
    fun activateSecond(note: String, calc: String? = null) {
        packages.activate(TENANT, calculation("2", literal(note), calc?.let(::literal) ?: read(calcSource)))
    }

    /** Setzt `src` auf [value]; der entstandene Auftrag bleibt fällig. */
    fun update(value: ObjectValue) {
        commands += 1
        val stored = checkNotNull(read { world.objects.find(it, TENANT, TYPE, objectId, false) })
        component.update(context, ObjectUpdate("update-$commands", TYPE, objectId, stored.version, mapOf("src" to value)))
    }

    /** Löscht das Objekt über den Objektport. */
    fun delete() {
        commands += 1
        component.delete(context, ObjectDeletion("delete-$commands", TYPE, objectId, version()))
    }

    /** Berechnet fällige Aufträge samt ihren Folgeaufträgen, bis keiner mehr fällig ist, und nennt ihre Zahl. */
    fun calculateDue(): Int {
        var count = 0
        while (true) {
            val claimed = runner.claim(TENANT).orEmpty()
            if (claimed.isEmpty()) return count
            claimed.forEach(runner::process)
            count += claimed.size
            check(count < MAX_DUE) { "Die Folgeaufträge enden nicht" }
        }
    }

    /** Festgehaltene Aktivierungsfolge je Attribut des Objekts. */
    fun completed(): Map<String, Long> =
        read { world.jobs.completedSequences(it, TENANT, objectId, PACKAGE) }

    fun version(): Long = checkNotNull(read { world.objects.find(it, TENANT, TYPE, objectId, false) }).version

    /** Offener Eintrag von [jobId] am Attribut [attributeId] des Objekts. */
    fun openCause(jobId: UUID, attributeId: String, causes: CauseSet) =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            world.jobs.addOpenCause(tx, TENANT, OpenInputCause(TENANT, jobId, objectId, attributeId, null, null,
                objectId, 1, null, causes, listOf(jobId)))
        }

    fun value(attributeId: String = "calc"): ObjectValue? =
        read { world.objects.find(it, TENANT, TYPE, objectId, false) }?.properties?.get(attributeId)

    fun block(attributeId: String = "calc"): PortableRecalculationBlock? =
        read { world.jobs.findPortableBlock(it, TENANT, objectId, attributeId) }

    private fun calculated(attributeId: String) =
        PropertyDefinition(attributeId, type, elementType = element, calculated = true, decimal = decimal)

    private fun read(attributeId: String) = """{"op":"attr","source":"resource","name":"$attributeId"}"""

    private fun literal(text: String) = """{"op":"literal","type":"TEXT","value":"$text"}"""

    private fun calculation(
        version: String = "1", note: String? = noteSource?.let(::read), calc: String = read(calcSource),
    ): String {
        val values = listOfNotNull("calc" to calc, note?.let { "note" to it })
        val rules = values.joinToString(",") { (name, value) ->
            """
            {"ruleId":"$name","typeId":"$TYPE","effect":{
               "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"$name",
               "value":$value
             }}
            """.trimIndent()
        }
        return """{"formatVersion":"1","packageId":"$PACKAGE","version":"$version","schemaRefs":["$TYPE"],"rules":[$rules]}"""
    }

    private fun <T> read(work: (Transaction) -> T): T = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT), work)

    companion object {
        /** Urheber aus Befehlen der Principals [names], wahlweise neben unbekannten. */
        fun causes(vararg names: String, unknown: Boolean = false): CauseSet = CauseSet.of(
            setOf(CauseOrigin.COMMAND), names.map { ActorRecord(ISSUER, it) }.toSet(), unknown,
        )

        const val TYPE = "vermerk"
        private const val PACKAGE = "vermerk"
        private const val MAX_DUE = 20
        private const val ISSUER = "https://idp.example"
        val TENANT = TenantId("vermerk")
        val CALC = CalculatedAttributeRef(TYPE, "calc")
        private val MODEL = ModelStand("vermerk-policy", "1", 1)
    }
}
