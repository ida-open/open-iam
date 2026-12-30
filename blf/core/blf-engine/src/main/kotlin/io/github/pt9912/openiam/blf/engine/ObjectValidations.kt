package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import io.github.pt9912.openiam.blf.model.Rule
import java.util.UUID

/**
 * Validierungen des Schreibpfads am vorgesehenen Stand (SPEC-461 Nr. 3, SPEC-440 Nr. 5 j)). [restricted] nennt die
 * ruhenden Beziehungen, auch unter denen, die die Änderung anlegt; ohne ihn ruht keine.
 */
class ObjectValidations internal constructor(
    private val stands: RuleStands,
    private val restricted: RestrictedRelationSource?,
    private val views: ProcessEqualityViews,
) {
    /** Ohne Prozessbindung. Bei Prozessbefehlen teilt [ProcessStepEvaluation.validations] die Sicht aller Felder. */
    constructor(
        stands: RuleStands, restricted: RestrictedRelationSource? = null, evaluation: PolicyDataSource? = null,
    ) : this(stands, restricted, ProcessEqualityViews(stands, evaluation))

    /**
     * Wertet alle aktiven Validierungen des Typs von [resource] aus, mit den Beziehungen nach [plan]. [evaluated]
     * erhält jede Auswertung, auch vor einem Fehler. Weist mindestens eine ab, endet der Aufruf mit
     * [ValidationRulesRejected].
     */
    internal fun check(
        tx: Transaction, resource: ObjectInstance, plan: RelationPlan, objects: ObjectStoreReads,
        relations: RelationStore?, evaluated: EvaluatedStands, forms: Map<String, List<EqualityForm>>,
    ) {
        val reads = reads(tx, resource, plan, objects, relations, forms)
        evaluate(stands.active(tx, resource.tenantId), resource, evaluated::validation) { stand, rule ->
            reads.views(stand, rule, resource)
        }
    }

    /**
     * Wie [check], meldet aber nichts: Liest zuerst die Sichten aller Validierungen, rechnet dann allein auf ihnen und
     * hält das Ergebnis samt der gelesenen Stände fest. Die Wächter prüfen vor der Meldung eines Auswertungsfehlers.
     * Ein Fehler beim Laden der Regelstände endet sofort.
     */
    internal fun read(
        tx: Transaction, resource: ObjectInstance, plan: RelationPlan, objects: ObjectStoreReads,
        relations: RelationStore?, forms: Map<String, List<EqualityForm>>,
    ): ReadValidations {
        val reads = reads(tx, resource, plan, objects, relations, forms)
        val active = stands.active(tx, resource.tenantId)
        val read = linkedSetOf<StandKey>()
        val evaluations = mutableListOf<AuditEvaluation>()
        val failure = try {
            val views = ValidationRules.applicable(active, resource.typeId).associate { (stand, rule) ->
                val views = reads.views(stand, rule, resource)
                read += reads.stands(stand, rule, resource, views)
                (stand.stand to rule.ruleId) to views
            }
            evaluate(active, resource, evaluations::add) { stand, rule -> views.getValue(stand.stand to rule.ruleId) }
            null
        } catch (failed: BlfException) {
            if (failed.code == ErrorCode.PERSISTENCE_UNAVAILABLE) throw failed
            failed
        }
        return ReadValidations(resource, read, evaluations, failure)
    }

    private fun evaluate(
        active: List<LoadedStand>, resource: ObjectInstance, onEvaluation: (AuditEvaluation) -> Unit,
        views: (LoadedStand, Rule) -> ValidationViews,
    ) {
        val uuidAttributes = stands.uuidAttributes(resource.typeId)
        val findings = ValidationRules.evaluate(active, resource, uuidAttributes, views, onEvaluation, stands.limits)
        if (findings.rejections.isNotEmpty()) throw ValidationRulesRejected(findings.rejections)
    }

    private fun reads(
        tx: Transaction, resource: ObjectInstance, plan: RelationPlan, objects: ObjectStoreReads,
        relations: RelationStore?, forms: Map<String, List<EqualityForm>>,
    ) = ValidationReads(tx, stands, PlannedObject(objects, resource),
        relations?.let { PlannedRelations(it, resource, plan) }, restricted,
        views.equality(tx, resource.tenantId).planned(resource, forms))
}

/** Gerechnete, noch nicht gemeldete Validierungen am vorgesehenen [resource]; [failure] ist auch ihre Abweisung. */
internal class ReadValidations(
    private val resource: ObjectInstance, private val read: Set<StandKey>,
    private val evaluations: List<AuditEvaluation>, private val failure: BlfException?,
) {
    /**
     * Die gelesenen Stände ohne die Positionen [written], die der Befehl an [resource] selbst schreibt, und bei
     * [created] ohne jeden Stand von [resource] (SPEC-402 Nr. 7 f)).
     */
    fun stands(written: Set<String>, created: Boolean): List<StandKey> {
        val own = written.mapTo(mutableSetOf()) { resource.position(it) }
        return read.filterNot { it in own || created && it.ofObject(resource.typeId, resource.id) }
    }

    /** Ein nicht verfügbarer Leser zählt nach den Wächtern vor der Rechteprüfung. */
    fun requireBoundReaders() {
        when (failure?.code) {
            ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, ErrorCode.PORT_NOT_CONFIGURED -> throw failure
            else -> Unit
        }
    }

    /** Trägt die Auswertungen in [evaluated] ein und endet mit dem festgehaltenen Fehler. */
    fun report(evaluated: EvaluatedStands) {
        evaluations.forEach(evaluated::validation)
        failure?.let { throw it }
    }

    private fun StandKey.ofObject(typeId: String, id: UUID) = when (this) {
        is StandKey.Position -> this.typeId == typeId && objectId == id
        is StandKey.Edges -> this.typeId == typeId && sourceId == id
        is StandKey.Assignments, is StandKey.Link, is StandKey.Offers, is StandKey.Protection -> false
    }
}

/** Validierungen eines Befehls am Objektport und im Prozess; ohne [validations] sind keine gebunden. */
internal class CommandValidation(
    private val validations: ObjectValidations?, private val catalog: CatalogView,
    private val objects: ObjectStoreReads, private val relations: RelationStore?,
) {
    /**
     * Weist mit [ValidationRulesRejected] und dem Ereignis des Befehls ab (SPEC-123, „Ausgewertete Regeln“ c)); ohne
     * Bindung bei aktiven Regelständen mit `PORT_NOT_CONFIGURED`.
     */
    fun check(
        tx: Transaction, resource: ObjectInstance, plan: RelationPlan, rejection: ObjectRejectionTarget,
        forms: Map<String, List<EqualityForm>> = emptyMap(),
    ) {
        if (validations == null) return requireNoStands(tx, resource.tenantId)
        rejecting(rejection) { validations.check(tx, resource, plan, objects, relations, rejection.evaluated, forms) }
    }

    /**
     * Liest und rechnet die Validierungen eines Prozessbefehls vor der Prüfung auf eigene Vorteile; [report] meldet ihr
     * Ergebnis danach (SPEC-401 Nr. 4 d)). Ohne Bindung meldet der Befehl
     * den aktiven Regelstand nach den Wächtern, ohne Regelstand gibt es dann kein Ergebnis.
     */
    fun read(
        tx: Transaction, resource: ObjectInstance, plan: RelationPlan,
        forms: Map<String, List<EqualityForm>> = emptyMap(),
    ): ReadValidations? {
        if (validations != null) return validations.read(tx, resource, plan, objects, relations, forms)
        if (catalog.activeStands(tx, resource.tenantId).isEmpty()) return null
        return ReadValidations(resource, emptySet(), emptyList(), missingPort())
    }

    /** Meldet das Ergebnis von [read] wie [check]; [rejection] nennt danach jede Auswertung. */
    fun report(read: ReadValidations?, rejection: ObjectRejectionTarget) {
        rejecting(rejection) { read?.report(rejection.evaluated) }
    }

    private fun requireNoStands(tx: Transaction, tenantId: TenantId) {
        if (catalog.activeStands(tx, tenantId).isEmpty()) return
        throw missingPort()
    }

    private fun missingPort() = BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Validierungen sind nicht gebunden")

    private fun rejecting(rejection: ObjectRejectionTarget, work: () -> Unit) {
        try {
            work()
        } catch (rejected: ValidationRulesRejected) {
            throw rejection.of(rejected.code, failure = rejected)
        }
    }
}

/** Liest [planned] mit den vorgesehenen Werten, jedes andere Objekt aus dem Speicher. */
internal class PlannedObject(
    private val objects: ObjectStoreReads, private val planned: ObjectInstance,
) : ObjectStoreReads by objects {
    override fun find(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
    ): ObjectInstance? =
        if (tenantId == planned.tenantId && typeId == planned.typeId && objectId == planned.id) planned
        else objects.find(tx, tenantId, typeId, objectId, forUpdate)
}

/**
 * Kanten der Quelle [source] nach [plan]: die gespeicherten ohne die entfernten, dahinter die neuen in der Folge des
 * Plans. Eine neue Kante trägt bis zum Schreiben eine Platzhalterkennung, die allein dem Blättern dient.
 */
internal class PlannedRelations(
    private val relations: RelationStore, private val source: ObjectInstance, private val plan: RelationPlan,
) : RelationStore by relations {
    private val removed = plan.removed.mapTo(mutableSetOf()) { it.relationId }
    internal val added = plan.requested.filter { (_, existing) -> existing == null }
        .mapIndexed { index, (request, _) ->
            RelationInstance(source.tenantId, UUID(-1L, index.toLong()), request.relationTypeId, source.id,
                request.targetId, 1)
        }
    private val changed = (plan.removed + added).mapTo(mutableSetOf()) { it.relationTypeId }
    private val planned = mutableMapOf<Pair<String, UUID?>, List<RelationInstance>>()

    override fun bySource(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
    ): List<RelationInstance> {
        if (tenantId != source.tenantId || sourceId != source.id || relationTypeId !in changed) {
            return relations.bySource(tx, tenantId, relationTypeId, sourceId, after, limit)
        }
        return page(tx, relationTypeId, null, after, limit)
    }

    override fun byTarget(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
    ): List<RelationInstance> {
        if (tenantId != source.tenantId || relationTypeId !in changed) {
            return relations.byTarget(tx, tenantId, relationTypeId, targetId, after, limit)
        }
        return page(tx, relationTypeId, targetId, after, limit)
    }

    private fun page(
        tx: Transaction, type: String, target: UUID?, after: UUID?, limit: Int,
    ): List<RelationInstance> {
        val edges = planned.getOrPut(type to target) { edges(tx, type, target) }
        val start = if (after == null) 0 else edges.indexOfFirst { it.relationId == after } + 1
        return edges.drop(start).take(limit)
    }

    private fun edges(tx: Transaction, type: String, target: UUID?): List<RelationInstance> = buildList {
        var after: UUID? = null
        do {
            val page = if (target == null) {
                relations.bySource(tx, source.tenantId, type, source.id, after, PAGE_SIZE)
            } else relations.byTarget(tx, source.tenantId, type, target, after, PAGE_SIZE)
            addAll(page.filterNot { it.relationId in removed })
            after = page.lastOrNull()?.relationId
        } while (page.size == PAGE_SIZE)
        addAll(added.filter { it.relationTypeId == type && (target == null || target == it.targetId) })
    }

    private companion object {
        const val PAGE_SIZE = 128
    }
}
