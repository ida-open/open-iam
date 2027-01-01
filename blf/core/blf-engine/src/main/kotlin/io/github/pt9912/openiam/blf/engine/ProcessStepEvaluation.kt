package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateNodeReads
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateStepInputsWithCauses
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExpressionReadCauses
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObservedCandidateStepInputs
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.OpenConditionReads
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandReadContribution
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepInputsWithCauses
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedAttributeRead
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.AttributeNode
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Rule
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.attributeNodes
import io.github.pt9912.openiam.blf.model.checked
import io.github.pt9912.openiam.blf.model.resultStepIds
import java.util.UUID

/**
 * Umsetzung von `StepEvaluation` (SPEC-457 Nr. 1) über die geladenen Stände: Sie liest den gebundenen Stand (fehlt er,
 * `RULE_SNAPSHOT_UNAVAILABLE`; ein anderer Digest `RULE_PACKAGE_INTEGRITY_FAILED`) und das auslösende Objekt im Stand
 * beim Schritt, ohne Sperre (SPEC-462 Nr. 2 c)); fehlt es und liest der Schritt es, ist das `EVALUATION_ERROR`. Sein
 * Typ ist der des Auslösers, bei `relationTypeId` der Quelltyp der Relationsart (SPEC-462 Nr. 2 b)). `EVALUATE_RULE`
 * trifft zu, wenn die Bedingung wahr oder nicht angegeben ist, und vergibt eine neue `decisionId` (SPEC-461
 * Nr. 1 und 4). Bei `REQUEST_ACTION` und unmittelbar erreichten ruhenden Beziehungen muss die Bedingung mit
 * und ohne diese Beziehungen zutreffen (SPEC-340 Nr. 3 d) (3)). Ein
 * unbestimmtes Ergebnis ist `EVALUATION_BASIS_DORMANT` (SPEC-340 Nr. 7 a)). Bei `APPLY_COMMAND` hat jedes Feld einen
 * Wert, sonst `EVALUATION_ERROR` (SPEC-462 Nr. 4). Ein Feld `properties.<attributeId>` trägt den Wert des Attributs in
 * der Form nach SPEC-001, auch unbestimmt oder pseudonymisiert; jedes andere Feld trägt ein `TypedValue`, ein
 * unbestimmter oder pseudonymisierter Wert ist dort `EVALUATION_ERROR` (SPEC-401 Nr. 1 e) (4), (5)). Scheitert der
 * Schritt und ist ein gelesener Wert unbestimmt, trägt der Fehler die Form [UndeterminedAttributeRead]. Sie schreibt
 * nichts und wertet `correlationId` nicht aus.
 *
 * Als `ProcessCandidateEvaluation` (SPEC-457 Nr. 5) wertet sie dieselben Schritte über das Objekt des Kandidaten aus,
 * ohne das gespeicherte Objekt zu lesen; ein Kandidat eines anderen Mandanten ist `EVALUATION_ERROR` vor dem ersten
 * Zugriff. Die Abhängigkeiten je Regel bzw. Feld stammen aus dem ausgewerteten fachlichen Wert und tragen die
 * tatsächlich gelesenen direkten Positionen mit ihren Versionen, bei einem Ausdruck ohne Lesepositionen leer.
 * Der fakultative [ObservedProcessCandidateEvaluation]-Aufruf liefert daneben die tatsächlichen Positionslesungen
 * derselben Auswertung als aufruflokale technische Beobachtung nach SPEC-457 Nr. 5 d).
 *
 * Relationspfade liest jede Form im Stand beim Schritt. Alle Kandidatenauswertungen einer Transaktion teilen dafür
 * einen Lesestand ([CandidateReads], SPEC-457 Nr. 5 a)): Zielobjekt, Kantenmenge und Urhebermenge liest die erste,
 * jede weitere verwendet sie unverändert. Die Auswertung über das gespeicherte Objekt liest jedes Mal neu.
 *
 * `evaluateWithCauses` (SPEC-457 Nr. 6) liefert zu derselben Auswertung die Urheber je Regel bzw. Feld: Nach allen
 * Werten liest sie in derselben Transaktion aus dem [StandCauseStore] die Menge jeder gelesenen Position und
 * Kantenmenge (SPEC-402 Nr. 7 d) und e)). Der Beitrag des auslösenden Objekts ist die Menge seiner Position `$id`, bei
 * `EVALUATE_RULE` immer, bei `APPLY_COMMAND`, wenn ein Feld es liest.
 *
 * Daneben nennt sie je Befehlsfeld die Lesungen jedes `attr`-Knotens, über einen Pfad aus dem Bild, das auch den Wert
 * ergab. `evaluateRecorded` wertet ein Feld auf solchen gespeicherten Eingaben aus (SPEC-401 Nr. 4 a) (2)); ein
 * Objekt eines anderen Mandanten darin ist `EVALUATION_ERROR` vor dem ersten Zugriff.
 *
 * Liest der Schritt eine offene Position des Kandidaten, rechnet er nichts: Er endet mit ihr, gleich in welcher
 * Reihenfolge die Ausdrücke stehen, und nennt die Urheber aller Eingänge (SPEC-401 Nr. 4 a) (5)). Ein Fehler der
 * Datenhaltung bei dieser Lesung behält seine Folge.
 *
 * `calculationInputs` nennt die Eingänge berechneter Attribute nach den aktiven Ständen ([ActiveCalculationInputs]).
 *
 * Grenze: Mittelbar über berechnete Attribute erreichte ruhende Beziehungen führen hier zu keiner Neuberechnung
 * der Eingaben (slice-643). Die Auswertung nennt in `resultSteps` je Feld jeden gelesenen Regelschritt
 * einmal, auch wenn sein Ergebnis fehlt. Die erneute Auswertung eines pseudonymisierten
 * Felds liefert den Klartext allein im Speicher des Schritts.
 * Nur direkte, als erneut ausgewertet gekennzeichnete Positionen
 * liefern im Vergleich Formen aus diesem Klartext (SPEC-457 Nr. 5 a) und Nr. 6 h)).
 */
class ProcessStepEvaluation(
    private val stands: RuleStands,
    objects: ObjectStore,
    relations: RelationStore,
    standCauses: StandCauseStore,
    evaluation: PolicyDataSource? = null,
    clearForms: QueryForms? = null,
    private val restricted: RestrictedRelationSource? = null,
    private val ids: () -> UUID = UUID::randomUUID,
) : StepCauseEvaluation, ProcessCandidateCauseEvaluation, ObservedProcessCandidateEvaluation {
    private val objects: ObjectStoreReads = objects.checked()
    private val sources = EvaluationSources(this.objects, relations.checked(), standCauses)
    private val candidateReads = CandidateReads(sources)
    private val views = ProcessEqualityViews(stands, evaluation, clearForms)
    private val activeInputs = ActiveCalculationInputs(stands)

    /**
     * Vergleich des Vorschlags mit einer Position für die Eintragsbildung (SPEC-401 Nr. 4 a) (8)).
     * Bei gewöhnlichen Attributen entscheidet der Prozesskern. Ein unentscheidbarer Vergleich gilt als verschieden.
     */
    fun samePseudonym(
        tx: Transaction, resource: ObjectInstance, attribute: String, previous: ObjectValue, evaluated: Boolean,
        proposed: ObjectValue,
    ): Boolean? {
        val mode = stands.snapshot(resource.typeId)?.propertyDefinitions
            ?.firstOrNull { it.attributeId == attribute }?.pseudonymization
        if (mode == null || mode == Pseudonymization.NONE) return null
        val equality = views.equality(tx, resource.tenantId)
        return try {
            val left = equality.operand(resource, attribute, previous, evaluated) ?: return false
            val right = equality.operand(resource, attribute, proposed, evaluated = true) ?: return false
            equality.equal(left, right, stands.limits.budget(), proposed = true)
        } catch (failure: BlfException) {
            if (failure.code != ErrorCode.EVALUATION_ERROR) throw failure
            false
        }
    }

    /** Felder und Validierungen der Prozessbefehle lesen in derselben Sicht (SPEC-238 Nr. 1 a)). */
    fun validations(restricted: RestrictedRelationSource? = this.restricted) =
        ObjectValidations(stands, restricted, views)

    /** Bindet die Sicht aller Kandidaten und Felder an genau einen Aufruf von work (SPEC-238 Nr. 1 a)). */
    fun withViews(source: UnitOfWork): UnitOfWork = views.bind(source)

    override fun evaluate(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subjectId: UUID?,
        results: Map<String, Boolean>,
        correlationId: String,
    ): StepInputs = stored(tx, tenantId, step, subjectId, results, null)

    override fun evaluateWithCauses(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subjectId: UUID?,
        results: Map<String, Boolean>,
        correlationId: String,
    ): StepInputsWithCauses {
        val reads = StandReads()
        val result = stored(tx, tenantId, step, subjectId, results, reads)
        return StepInputsWithCauses(result, reads.causes(tx, tenantId, sources.standCauses))
    }

    override fun evaluate(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subject: CandidateSubject,
        results: Map<String, Boolean>,
        correlationId: String,
    ): CandidateStepInputs = candidateInputs(tx, tenantId, step, subject, results)

    override fun evaluateObserved(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subject: CandidateSubject,
        results: Map<String, Boolean>,
        correlationId: String,
    ): ObservedCandidateStepInputs = observed(tx, tenantId, step, subject, results, null)

    override fun evaluateWithCauses(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subject: CandidateSubject,
        results: Map<String, Boolean>,
        correlationId: String,
    ): CandidateStepInputsWithCauses {
        val reads = StandReads()
        val observed = try {
            observed(tx, tenantId, step, subject, results, reads)
        } catch (failure: RuntimeException) {
            if (failure is OpenConditionReads) {
                failure.record(reads.causes(tx, tenantId, candidateReads.of(tx).standCauses))
            }
            throw failure
        }
        return CandidateStepInputsWithCauses(
            null, observed, reads.causes(tx, tenantId, candidateReads.of(tx).standCauses), reads.nodes,
        )
    }

    override fun evaluateRecorded(
        tx: Transaction, tenantId: TenantId, step: StepRef, field: String, inputs: RecordedFieldInputs,
    ): ObjectValue {
        if ((inputs.paths.values.flatten() + inputs.subject).any { it.tenantId != tenantId }) {
            throw BlfException(
                ErrorCode.EVALUATION_ERROR, "${step.definitionId}/${step.stepId}: Mandant der Eingaben",
            )
        }
        val bound = bound(tx, tenantId, step)
        val expr = (bound.step as? Step.ApplyCommand)?.fields?.get(field)
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.definitionId}/${step.stepId}: Feld $field fehlt")
        if (!expr.resultStepIds().containsAll(inputs.results.keys)) {
            throw BlfException(
                ErrorCode.EVALUATION_ERROR, "${step.definitionId}/${step.stepId}: fremdes Ergebnis für Feld $field",
            )
        }
        val subject = inputs.subject
        val value = Evaluator.evaluateStep(
            expr, subject, recordedPaths(stands, expr, subject.typeId, inputs.paths), stands.uuidAttributes(subject.typeId),
            bound.decimalChoices, mutableSetOf(), Evaluator.ResultReads(inputs.results), stands.limits.budget(),
            views.equality(tx, tenantId), inputs.evaluatedAttributes,
        )
        return value?.takeIf { isFieldValue(field, it) }?.let { stands.stored(subject.typeId, field, it) }
            ?: throw BlfException(
                ErrorCode.EVALUATION_ERROR, "${step.definitionId}/${step.stepId}: Feld $field ohne Wert",
            )
    }

    override fun calculationInputs(
        tx: Transaction, tenantId: TenantId, typeId: String, attributeIds: Set<String>,
    ): Set<String> = activeInputs.forReads(tx, tenantId, typeId, attributeIds)

    private fun stored(
        tx: Transaction, tenantId: TenantId, step: StepRef, subjectId: UUID?,
        results: Map<String, Boolean>, reads: StandReads?,
    ): StepInputs {
        val bound = bound(tx, tenantId, step)
        val subject = if (bound.readsSubject) subject(tx, tenantId, step, bound, subjectId) else null
        return inputs(tx, bound, step, subject, results, reads = reads).result
    }

    private fun subject(
        tx: Transaction, tenantId: TenantId, step: StepRef, bound: Bound, subjectId: UUID?,
    ): ObjectInstance {
        val trigger = bound.definition.trigger
        val typeId = trigger.typeId ?: trigger.relationTypeId?.let { stands.relation(it)?.sourceTypeId }
        return subjectId?.let { id -> typeId?.let { objects.find(tx, tenantId, it, id, forUpdate = false) } }
            ?: throw BlfException(
                ErrorCode.EVALUATION_ERROR, "${step.definitionId}/${step.stepId}: auslösendes Objekt fehlt",
            )
    }

    private fun observed(
        tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
        results: Map<String, Boolean>, reads: StandReads?,
    ): ObservedCandidateStepInputs {
        val observations = PositionObservations()
        val inputs = candidateInputs(tx, tenantId, step, subject, results, observations, reads)
        return observations.snapshot(inputs, subject)
    }

    private fun candidateInputs(
        tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
        results: Map<String, Boolean>, observations: PositionObservations? = null, reads: StandReads? = null,
    ): CandidateStepInputs {
        if (subject.instance.tenantId != tenantId) {
            throw BlfException(
                ErrorCode.EVALUATION_ERROR, "${step.definitionId}/${step.stepId}: Mandant des Kandidaten",
            )
        }
        return inputs(tx, bound(tx, tenantId, step), step, subject.instance, results, subject, observations, reads)
    }

    private class Bound(
        val rules: List<Rule>, val definition: ProcessDefinition, val step: Step, val decimalChoices: Set<Expr>,
    ) {
        /** Der Schritt liest das auslösende Objekt: jede Regel, ein Befehl mit einem lesenden Feld. */
        val readsSubject = step !is Step.ApplyCommand || step.fields.values.any { it.attributes().any() }
    }

    private fun bound(tx: Transaction, tenantId: TenantId, step: StepRef): Bound {
        val stand = stands.of(tx, tenantId, RuleVersion(step.packageId, step.version))
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "${step.packageId}: Stand fehlt")
        if (stand.stand.digest != step.digest) {
            throw RejectedRulePackageLoad(
                RejectedStand(step.packageId, step.version, step.digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
            )
        }
        val definition = stand.processes.firstOrNull { it.id == step.definitionId }
            ?: throw BlfException(
                ErrorCode.EVALUATION_ERROR,
                "${step.packageId}/${step.definitionId}: Definition fehlt",
            )
        return Bound(stand.rules, definition, definition.step(step.stepId), stand.decimalChoices)
    }

    /** Beide Sichten der Regel verwenden denselben Lesestand, die Kandidaten teilen ihn in der Transaktion. */
    private fun paths(tx: Transaction, candidate: CandidateSubject?, step: Step): RelationExpressionReads {
        val read = when {
            candidate != null -> candidateReads.of(tx)
            step is Step.EvaluateRule && restricted != null -> sources.remembering()
            else -> sources
        }
        return RelationExpressionReads(tx, stands, read.objects, read.relations)
    }

    private fun inputs(
        tx: Transaction,
        bound: Bound,
        step: StepRef,
        subject: ObjectInstance?,
        results: Map<String, Boolean>,
        candidate: CandidateSubject? = null,
        observations: PositionObservations? = null,
        reads: StandReads? = null,
    ): CandidateStepInputs {
        val equality = subject?.let { views.equality(tx, it.tenantId) }
        val uuidAttributes = subject?.let { stands.uuidAttributes(it.typeId) }.orEmpty()
        val paths = paths(tx, candidate, bound.step)
        if (bound.readsSubject && subject != null) {
            reads?.subject = UsedStand(StandKey.Position(subject.typeId, subject.id), candidate?.inputObjectVersion)
        }
        if (candidate != null) endAtOpen(tx, bound, candidate, results, reads)
        fun evaluate(
            expr: Expr, field: String?, view: RelationExpressionReads, budget: ExpressionBudget,
        ): InputValue {
            val related = subject?.let { view.resolve(it, expr.paths()) }.orEmpty()
            val read = linkedSetOf<StandKey>()
            val references = Evaluator.ResultReads(results)
            if (candidate == null) {
                val value = Evaluator.evaluateStep(
                    expr, subject, related, uuidAttributes, bound.decimalChoices, read,
                    references, budget, equality,
                )
                reads?.record(field, read.map { UsedStand(it, null) }, references)
                return InputValue(value, null)
            }
            val result = try {
                Evaluator.evaluateCandidate(
                    expr, candidate, uuidAttributes, budget, bound.decimalChoices, observe = observations != null,
                    related = related, stands = read, equality = equality, results = references,
                )
            } finally {
                if (reads != null) {
                    val nodes = expr.attributeNodes().map { it.reads(candidate, related) }
                    reads.record(field, versions(read, nodes), references)
                    if (field != null) reads.nodes[field] = nodes
                }
            }
            observations?.record(field, result.observedPositions)
            return InputValue(result.value, CandidateDependencies(result.reads, references.steps()))
        }
        return when (val current = bound.step) {
            is Step.EvaluateRule -> {
                val rule = bound.rules.single { it.ruleId == current.ruleId }
                val tenant = checkNotNull(subject).tenantId
                val decisions = conditions(rule, tenant, paths, observations, reads) { expr, view ->
                    evaluate(expr, null, view, stands.limits.budget())
                }
                decided(decisions, candidate != null)
            }
            is Step.ApplyCommand -> {
                val budget = stands.limits.budget()
                commanded(step, current, candidate != null) { expr, field ->
                    evaluate(expr, field, paths, budget)
                }
            }
            is Step.Branch, is Step.WaitForEvent, is Step.WaitForTimer, is Step.EmitEvent ->
                error("Der Schritt benötigt keine Auswertung (SPEC-457 Nr. 1)")
        }
    }

    /**
     * Endet mit der ersten offenen Position, die ein Ausdruck des Schritts am Kandidaten liest. [reads] nennt dann die
     * Stände aller seiner Eingänge: direkte Positionen, Kanten und Ziele der Pfade und gelesene Regelresultate. Ein Ziel
     * stammt aus dem Speicher, auch wenn der Pfad zum auslösenden Objekt zurückführt, und ist nie offen.
     */
    private fun endAtOpen(
        tx: Transaction, bound: Bound, candidate: CandidateSubject, results: Map<String, Boolean>, reads: StandReads?,
    ) {
        val expressions = when (val step = bound.step) {
            is Step.EvaluateRule -> listOfNotNull(bound.rules.single { it.ruleId == step.ruleId }.condition?.let { null to it })
            is Step.ApplyCommand -> step.fields.toList()
            else -> emptyList()
        }
        val open = candidate.openPosition(expressions.map { it.second }) ?: return
        if (reads != null) {
            val sources = candidateReads.of(tx)
            val paths = RelationExpressionReads(tx, stands, sources.objects, sources.relations, complete = true)
            for ((field, expr) in expressions) recordInputs(field, expr, candidate, paths, results, reads)
        }
        throw open
    }

    private fun recordInputs(
        field: String?, expr: Expr, candidate: CandidateSubject, paths: RelationExpressionReads,
        results: Map<String, Boolean>, reads: StandReads,
    ) {
        val related = paths.resolve(candidate.instance, expr.paths())
        related.values.firstNotNullOfOrNull { it.failure }?.let { throw it }
        val edges = related.values.flatMap { it.edgeStands }.map { UsedStand(it, null) }
        val positions = expr.attributeNodes().flatMap { it.reads(candidate, related).reads }
            .map { UsedStand(it.position(), it.version) }
        val references = Evaluator.ResultReads(results)
        expr.resultStepIds().forEach(references::read)
        reads.record(field, (edges + positions).toSet(), references)
    }

    /** Eine Anforderung muss auch ohne die aus dem Pfad gelesenen ruhenden Beziehungen zutreffen. */
    private fun conditions(
        rule: Rule,
        tenantId: TenantId,
        paths: RelationExpressionReads,
        observations: PositionObservations?,
        reads: StandReads?,
        evaluate: (Expr, RelationExpressionReads) -> InputValue,
    ): List<InputValue> {
        check(rule.effect is Effect.Decision) { "EVALUATE_RULE ohne Entscheidungsregel" }
        val condition = rule.condition
        if (condition == null) {
            observations?.record(null, emptyList())
            reads?.record(null, emptySet())
            return emptyList()
        }
        val all = evaluate(condition, paths)
        if (rule.effect !is Effect.RequestAction) return listOf(all)
        val without = paths.withoutDormant(tenantId, restricted) ?: return listOf(all)
        return listOf(all, evaluate(condition, without))
    }

    /** Ohne Bedingung ist die Liste leer und die Regel trifft zu (SPEC-461 Nr. 1). */
    private fun decided(results: List<InputValue>, chosen: Boolean): CandidateStepInputs {
        val dependencies = results.flatMap { it.dependencies?.reads.orEmpty() }.distinct()
        if (results.any { it.value == UndeterminedValue }) {
            throw UndeterminedAttributeRead(ErrorCode.EVALUATION_BASIS_DORMANT, reads = dependencies)
        }
        return CandidateStepInputs(
            StepInputs(results.all { it.value == TypedValue.Bool(true) }, ids(), emptyMap()),
            ruleDependencies = if (chosen) CandidateDependencies(dependencies) else null,
        )
    }

    /**
     * Feldwerte eines Befehls; mit [chosen] trägt jedes Feld die Abhängigkeiten der Standwahl. Er scheitert erst nach
     * der Auswertung aller Felder; ein unbestimmter Wert, auch in einem Feld `properties`, geht einem fehlenden vor.
     */
    private fun commanded(
        step: StepRef, command: Step.ApplyCommand, chosen: Boolean, evaluate: (Expr, String) -> InputValue,
    ): CandidateStepInputs {
        val fields = command.fields.mapValues { (name, expr) -> evaluate(expr, name) }
        fields.entries.firstOrNull { (name, field) -> field.value == null || !isFieldValue(name, field.value) }
            ?.let { (name, _) ->
                val message = "${step.definitionId}/${step.stepId}: Feld $name ohne Wert"
                if (fields.values.none { it.value == UndeterminedValue }) {
                    throw BlfException(ErrorCode.EVALUATION_ERROR, message)
                }
                throw UndeterminedAttributeRead(
                    ErrorCode.EVALUATION_ERROR, message, fields.values.flatMap { it.dependencies?.reads.orEmpty() },
                )
            }
        return CandidateStepInputs(
            StepInputs(null, null, fields.mapValues { (_, field) -> checkNotNull(field.value) }),
            fieldDependencies = if (!chosen) emptyMap()
            else fields.mapValues { (_, field) -> checkNotNull(field.dependencies) },
        )
    }

    private class InputValue(val value: ObjectValue?, val dependencies: CandidateDependencies?)

    private data class UsedStand(val key: StandKey, val version: Long?)

    /** Ein zurückführender Pfad kann dieselbe Position in einer anderen Version als der Kandidat lesen. */
    private fun versions(stands: Set<StandKey>, nodes: List<CandidateNodeReads>): List<UsedStand> {
        val versions = nodes.flatMap { it.reads }.groupBy { it.position() }
        return stands.flatMap { stand ->
            if (stand is StandKey.Position) versions.getValue(stand).map { UsedStand(stand, it.version) }
            else listOf(UsedStand(stand, null))
        }
    }

    /** Die Lesung der Urheber folgt allen Werten, einmal je Stand und verwendeter Version. */

    private class StandReads {
        var subject: UsedStand? = null
        private var rule: Set<UsedStand>? = null

        private class Field(val stands: Collection<UsedStand>, val results: Evaluator.ResultReads)
        private val fields = linkedMapOf<String, Field>()
        val nodes = linkedMapOf<String, List<CandidateNodeReads>>()

        fun record(field: String?, stands: Collection<UsedStand>, results: Evaluator.ResultReads? = null) {
            if (field == null) rule = rule.orEmpty() + stands else fields[field] = Field(stands, checkNotNull(results))
        }

        fun causes(tx: Transaction, tenantId: TenantId, standCauses: StandCauseStore): StepReadCauses {
            val sets = mutableMapOf<UsedStand, CauseSet>()
            fun contribution(read: Collection<UsedStand>): StandReadContribution = read
                .map { used -> sets.getOrPut(used) { standCauses.read(tx, tenantId, used.key, used.version) } }
                .reduceOrNull { first, second ->
                    CauseSet.of(
                        first.origins + second.origins, first.actors + second.actors, first.unknown || second.unknown,
                    )
                }?.let(StandReadContribution::Causes) ?: StandReadContribution.KnownEmpty
            return StepReadCauses(
                contribution(listOfNotNull(subject)),
                rule?.let { ExpressionReadCauses(contribution(it)) },
                fields.mapValues { (_, read) -> ExpressionReadCauses(contribution(read.stands), read.results.steps()) },
            )
        }
    }
}

/** Stand der gelesenen Position, bei `$id` die ohne Attribut. */
private fun CandidateRead.position() = StandKey.Position(typeId, objectId, attributeId.takeUnless { it == Expr.Attr.ID })

/**
 * Der Abbruch der ersten offenen Position, die [expressions] direkt lesen; `null` ohne eine solche. Neben einer offenen
 * geht ein anderer Abbruch beim Lesen vor, etwa ein fehlender Herkunftsbeleg.
 */
private fun CandidateSubject.openPosition(expressions: List<Expr>): RuntimeException? {
    val failures = expressions.asSequence().flatMap { it.attributes() }.filter { it.path.isEmpty() }.map { it.name }
        .distinct().mapNotNull(::readFailure).toList()
    val open = failures.firstOrNull { it is OpenConditionReads } ?: return null
    failures.firstOrNull { it !is OpenConditionReads }?.let { throw it }
    return open
}

private fun CandidateSubject.readFailure(attributeId: String): RuntimeException? = try {
    instance.properties[attributeId]
    null
} catch (failure: RuntimeException) {
    failure
}

private fun Expr.attributes(): Sequence<Expr.Attr> = attributeNodes().asSequence().map { it.attr }

/** Lesungen des Knotens: direkt eine Position des Kandidaten, sonst je Weg das Attribut des Endobjekts. */
private fun AttributeNode.reads(
    candidate: CandidateSubject, related: Map<List<String>, ResolvedRelationPath>,
) = CandidateNodeReads(
    expressionPath,
    if (attr.path.isEmpty()) listOf(candidate.positionRead(attr.name))
    else related.getValue(attr.path).targets.map { CandidateRead(it.typeId, it.id, it.version, attr.name) },
)

internal fun Expr.paths(): List<List<String>> =
    attributes().map { it.path }.filter { it.isNotEmpty() }.distinct().toList()

/** Aufruflokaler Sammler, dessen Snapshot nur die technischen Positionsbezüge des Kandidaten trägt. */
private class PositionObservations {
    private var rule: List<String>? = null
    private val fields = linkedMapOf<String, List<String>>()

    fun record(field: String?, positions: List<String>) {
        if (field == null) rule = (rule.orEmpty() + positions).distinct() else fields[field] = positions
    }

    fun snapshot(inputs: CandidateStepInputs, subject: CandidateSubject): ObservedCandidateStepInputs =
        ObservedCandidateStepInputs(
            inputs,
            rule?.map(subject::positionRead),
            fields.mapValues { (_, positions) -> positions.map(subject::positionRead) },
        )
}

/**
 * Ein Feld `properties.<attributeId>` trägt jeden Wert; jedes andere ein `TypedValue`, weder unbestimmt noch
 * pseudonymisiert (SPEC-401 Nr. 1 e) (5)).
 */
private fun isFieldValue(name: String, value: ObjectValue): Boolean =
    name.startsWith(ObjectProcessObjectCommands.PROPERTY_PREFIX) ||
        value is TypedValue && value != UndeterminedValue && value !is PseudonymizedValue
