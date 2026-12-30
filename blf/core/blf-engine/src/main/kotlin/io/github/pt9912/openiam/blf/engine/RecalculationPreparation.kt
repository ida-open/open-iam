package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.rules.AttributeRef
import io.github.pt9912.openiam.blf.rules.RuleDependency
import java.util.UUID

internal class RecalculationPreparation(
    private val stands: RuleStands,
    private val rights: RecalculationRightsSource,
    private val writer: ObjectComponent,
    private val objects: ObjectStoreReads,
    private val relations: RelationStore?,
    private val priority: RecalculationPriority,
    private val productiveRights: Boolean = false,
    private val evaluation: PolicyDataSource? = null,
) {
    internal data class Inputs(val active: List<RuleStand>, val rights: RecalculationRights?)

    internal data class Prepared(
        val inputs: Inputs?,
        val objectVersion: Long?,
        val changed: ObjectInstance?,
        val mode: CounterMode,
        val relevant: Set<String> = emptySet(),
        val inputsRead: Set<AttributeRef> = emptySet(),
        val pathObjects: Set<ReadObject> = emptySet(),
        val pathRelations: Set<RelationRef> = emptySet(),
        val readAttributes: Set<Pair<UUID, String>> = emptySet(),
        val standSequence: Long? = null,
        val attributes: Set<String> = emptySet(),
        val evaluations: List<AuditEvaluation> = emptyList(),
        val standInputs: Map<String, Set<StandKey>> = emptyMap(),
        val pathFailures: Map<String, PathFailure> = emptyMap(),
    )

    fun prepare(tx: Transaction, job: RecalculationJob, stored: ObjectInstance?): Prepared {
        val stand = stands.of(tx, job.tenantId, job.ruleVersion)
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "Stand des Auftrags fehlt")
        if (stored == null) return Prepared(null, null, null, CounterMode.SHARED)
        val active = activeStands(tx, job.tenantId)
        val versions = active.map { it.stand }
        val attributes = priority.eligible(tx, job, active, stand)
        if (attributes.isEmpty()) return Prepared(Inputs(versions, null), stored.version, null, CounterMode.SHARED)
        val rights = LoadRejections.model { rights.current(tx, job.tenantId) }.snapshot()
        val inputs = Inputs(versions, rights)
        val related = RelationExpressionReads(tx, stands, objects, relations)
        val readAttributes = mutableSetOf<Pair<UUID, String>>()
        val standInputs = mutableMapOf<String, Set<StandKey>>()
        val pathFailures = mutableMapOf<String, PathFailure>()
        val view by lazy(LazyThreadSafetyMode.NONE) {
            val source = evaluation ?: throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
            source.view(tx, TransactionScope.Tenant(job.tenantId), null)
        }
        val equality = ProtectedEquality(stands) { operand ->
            view.valueEqualityForms(operand.resource.typeId, operand.resource.id, operand.name, operand.value.form)
        }
        val started = System.nanoTime()
        val values = try {
            calculate(stand, stored, related, attributes, readAttributes, standInputs, pathFailures, equality)
        } catch (failure: BlfException) {
            if (failure is EvaluationBudgetExceeded || failure.code == ErrorCode.EVALUATION_TIMEOUT) {
                stands.evaluationFailure(job, failure, System.nanoTime() - started)
            }
            throw failure
        }
        val written = values.keys.map { AttributeRef(stored.typeId, it) }.toSet()
        val evaluations = listOf(AuditEvaluation(stand.stand.packageId, stand.stand.version,
            matchedRuleIds = stand.graph.filter { it.writes in written }.map { it.ruleId }))
        val changed = writer.calculatedChange(stored, values)
        if (changed == null) {
            return Prepared(
                inputs, stored.version, null, CounterMode.SHARED, pathObjects = related.pathObjects,
                standSequence = stand.stand.sequence, attributes = values.keys, standInputs = standInputs,
                pathRelations = related.pathRelations, readAttributes = readAttributes,
                pathFailures = pathFailures, evaluations = evaluations,
            )
        }
        val guardedGraph = active.flatMap { it.graph } + stand.graph
        val relevant = relevantAttributes(rights, guardedGraph)
        val outputs = values.keys
            .filter { stored.properties[it] != changed.properties[it] && AttributeRef(stored.typeId, it) in relevant }
            .toSet()
        val mode = if (outputs.isEmpty()) CounterMode.SHARED else CounterMode.ADVANCE
        if (!productiveRights) requireCoveredRights(stored.typeId, outputs, guardedGraph)
        val direct = stand.graph.filter { it.writes in written }.flatMap { it.reads }.toSet()
        val inputsRead = readDependencies(direct, stand.graph)
        return Prepared(
            inputs, stored.version, changed, mode, outputs, inputsRead, related.pathObjects,
            pathRelations = related.pathRelations, readAttributes = readAttributes,
            standSequence = stand.stand.sequence, attributes = values.keys,
            standInputs = standInputs, pathFailures = pathFailures,
            evaluations = evaluations,
        )
    }

    /** Prüft die für den Auftrag jetzt benötigten Regel- und Modellstände ohne fachliche Auswertung. */
    fun checkReloads(tx: Transaction, job: RecalculationJob) {
        val stand = stands.of(tx, job.tenantId, job.ruleVersion) ?: return
        if (objects.find(tx, job.tenantId, job.typeId, job.objectId, forUpdate = false) == null) return
        val active = activeStands(tx, job.tenantId)
        if (priority.eligible(tx, job, active, stand).isNotEmpty()) {
            LoadRejections.model { rights.current(tx, job.tenantId) }
        }
    }

    private fun activeStands(tx: Transaction, tenantId: TenantId): List<LoadedStand> =
        stands.active(tx, tenantId).sortedBy { it.stand.packageId }

    private fun requireCoveredRights(typeId: String, changed: Set<String>, graph: List<RuleDependency>) {
        if (changed.isEmpty()) return
        val writes = changed.mapTo(mutableSetOf()) { AttributeRef(typeId, it) }
        val inputs = readDependencies(writes, graph)
        if (graph.any { it.writes in inputs && it.readPaths.any { read -> read.path.isNotEmpty() } }) {
            throw BlfException(ErrorCode.POLICY_UNAVAILABLE, "Urheber des Relationspfads sind nicht gebunden")
        }
    }

    private fun calculate(
        stand: LoadedStand,
        stored: ObjectInstance,
        related: RelationExpressionReads,
        attributes: Set<String>,
        readAttributes: MutableSet<Pair<UUID, String>>,
        standInputs: MutableMap<String, Set<StandKey>>,
        pathFailures: MutableMap<String, PathFailure>,
        equality: ProtectedEquality,
    ): Map<String, ObjectValue?> {
        val dependencies = stand.graph.associateBy { it.ruleId }
        val uuidAttributes = stands.uuidAttributes(stored.typeId)
        return stand.rules.filter { it.typeId == stored.typeId }.mapNotNull { rule ->
            val effect = rule.effect as? Effect.SetCalculated ?: return@mapNotNull null
            if (effect.attributeId !in attributes) return@mapNotNull null
            val reads = dependencies.getValue(rule.ruleId).readPaths
            val inputs = related.resolve(stored, reads.map { it.path }.filter { it.isNotEmpty() }.distinct())
            val value = messmarke(EngineMarke.RULE_EVALUATE) {
                Evaluator.evaluate(effect.value, stored, inputs, uuidAttributes, stands.limits.budget(),
                    stand.decimalChoices, equality)
            }
            val positions = buildSet<StandKey> {
                for (read in reads) {
                    val targets = if (read.path.isEmpty()) listOf(stored) else {
                        val resolved = inputs.getValue(read.path)
                        if (resolved.failure != null) {
                            pathFailures.putIfAbsent(effect.attributeId, PathFailure(resolved.failure))
                            emptyList()
                        } else {
                            addAll(resolved.edgeStands)
                            resolved.targets
                        }
                    }
                    targets.mapTo(readAttributes) { it.id to read.attributeId }
                    targets.mapTo(this) { target ->
                        StandKey.Position(target.typeId, target.id, read.attributeId.takeUnless { it == "\$id" })
                    }
                }
            }
            standInputs[effect.attributeId] = positions
            effect.attributeId to value
        }.toMap()
    }

    fun current(tx: Transaction, tenantId: TenantId, verifyRights: Boolean): Inputs =
        Inputs(
            stands.activeVersions(tx, tenantId),
            if (verifyRights) LoadRejections.model { rights.current(tx, tenantId) }.snapshot() else null,
        )

    /** Rückwärts über die Schreibkante schließt jeder Pfad auch die Eingaben seiner Berechnung ein. */
    private fun relevantAttributes(rights: RecalculationRights, graph: List<RuleDependency>): Set<AttributeRef> {
        val relevant = mutableSetOf(AttributeRef("role", "permissions"))
        rights.model?.attributesByType?.let { relevant.addAll(attributes(it)) }
        rights.targets.values.forEach { relevant.addAll(attributes(it.attributesByType)) }
        return readDependencies(relevant, graph)
    }

    private fun attributes(byType: Map<String, Set<String>>): List<AttributeRef> =
        byType.flatMap { (type, attributes) -> attributes.map { AttributeRef(type, it) } }
}

/**
 * Fehler eines nicht gelesenen Pfads bis zum Lesen der Urheber. Zwei gleichen sich bei gleicher Art und gleichem Code:
 * Der Abgleich zweier Vorbereitungen unterscheidet Ergebnisse, nicht Ausnahmeobjekte.
 */
internal class PathFailure(val cause: RuntimeException) {
    private val identity = when (cause) {
        is BlfException -> cause.code
        is TransactionFailed -> cause.kind
        else -> cause
    }

    override fun equals(other: Any?): Boolean = other is PathFailure && other.identity == identity

    override fun hashCode(): Int = identity.hashCode()
}

internal fun readDependencies(start: Set<AttributeRef>, graph: List<RuleDependency>): Set<AttributeRef> {
    val references = start.toMutableSet()
    val byOutput = graph.groupBy { it.writes }
    val toVisit = ArrayDeque(start)
    while (toVisit.isNotEmpty()) {
        for (rule in byOutput[toVisit.removeFirst()].orEmpty()) {
            rule.reads.filterTo(toVisit) { references.add(it) }
        }
    }
    return references
}
