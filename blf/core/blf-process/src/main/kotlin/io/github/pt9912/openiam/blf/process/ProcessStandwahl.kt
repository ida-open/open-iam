package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID

/**
 * Standwahl eines fälligen `APPLY_COMMAND` (SPEC-401 Nr. 4) für eine Instanz mit Ereignisversion. Sie sperrt
 * das auslösende Objekt `EXCLUSIVE` vor der Versionslesung (SPEC-386 Nr. 6), liest die Versionen von der
 * Ereignisversion bis zur gesperrten und überlagert die Ereignisversion für O je Eintrag in `originalState`; die
 * Urheber der Einträge zählen für O, sobald es ihre Position liest (Nr. 4 a) (3)). Führt die Instanz keine Liste,
 * überlagert O je belegter Eigenwirkung (Nr. 4 a) (6)). Für einen `UPDATE_OBJECT` trägt die Wahl die Bildung der neuen
 * Einträge ([Wahl.recording]).
 * N liest den gesperrten Stand (Nr. 4 a), b)).
 * Jeder Kandidat geht den Regel- und Verzweigungsweg vom ersten Schritt neu; erreicht er den fälligen Schritt, wertet
 * er dessen Felder aus.
 *
 * Die Wahl folgt c): Bei gleichem Weg und gleichen Feldern O; sonst O, wenn ein Befehl von O oder N mit
 * `identityId`, `objectId`, `sourceId`, `targetId` oder `previousTargetId` eine hinzugekommene Identität nennt
 * ([Grund.ADDED_IDENTITY]), sonst O, wenn der N-Zweig nach e) gesperrt ist ([Grund.RETURN_LIMIT]), sonst N.
 * Hinzugekommen ist eine `identityId` oder `personId` eines Urhebers einer relevanten Fremdänderung, die kein
 * Urheber des Auslöseereignisses trägt. Zu den relevanten Ursprüngen zählen die gelesenen Versionen einer
 * Eigenkopie. Die Urheber von O sind die der Instanz, die von N zusätzlich die der relevanten Fremdänderungen; zu
 * beiden kommen die Mengen der Stände, die der Kandidat für seine Felder und die `BRANCH` seines Wegs gelesen hat
 * (SPEC-402 Nr. 7 e)). Sie gehen nicht in die hinzugekommenen Identitäten ein.
 *
 * Gesperrt ist der N-Zweig, wenn N an einem `BRANCH` das Ziel nimmt, das `branchReturns` der Instanz für diesen
 * Branch als verlassen nennt, und keine Version nach der dort genannten gesperrten Version ein Attribut ändert, das
 * die Regel dieses Branch für N liest (e)).
 *
 * Fehlt die Ereignisversion in der Historie, ist das `EVALUATION_ERROR` (g), bisheriger Pfad).
 * [ProvenanceMissing] folgt, wenn die Herkunft der Ereignisversion oder einer relevanten Version fehlt, wenn eine
 * Version zwischen beiden in der Historie fehlt oder ein erforderlicher Feld- oder Wegbeleg fehlt (g)).
 *
 * Grenze: Die Zuordnung weiterer Identitäten einer Person nach SPEC-348 liegt in IAM und fehlt hier (slice-061).
 */
internal class ProcessStandwahl(
    private val objects: LockedObjects,
    private val versions: ObjectVersionProvenanceStore,
    private val evaluation: ProcessCandidateCauseEvaluation,
    private val ledger: CommandLedger,
    private val historicalDefinition: (Transaction, TenantId, UUID) -> ProcessDefinition?,
) {
    enum class Grund { FOREIGN_CHANGE, ADDED_IDENTITY, RETURN_LIMIT }

    /**
     * Ein Kandidat: Weg bis zum fälligen Schritt oder bis `END`, die dabei genommenen Branches, Regelergebnisse,
     * Felder, Urheber der Instanz und in [stands] die Mengen, von denen Wirkung und Erreichen abhängen.
     */
    data class Kandidat(
        val kind: ProcessDecisionBasis.Candidate,
        val weg: Weg,
        val values: Map<String, ObjectValue>?,
        val causes: CauseSet,
        val inputObjectVersion: Long,
        val fieldProvenance: List<ProcessFieldProvenance>,
        val reads: Set<String>,
        val positionVersions: Map<String, Long>,
        val observation: CandidatePositionObservation,
        val stands: List<CauseSet> = emptyList(),
        val fieldInputs: Map<String, FieldInputs> = emptyMap(),
    ) {
        val path: List<String> get() = weg.path
        val results: List<ProcessInstance.StepResult> get() = weg.results

        fun basis(stepId: String, lockedVersion: Long): ProcessDecisionBasis {
            val overlays = weg.ruleReads[stepId].orEmpty().filter { it in positionVersions }
                .groupBy { positionVersions.getValue(it) }.toSortedMap().map { (version, attributes) ->
                    ProcessDecisionBasis.OwnOverlay(version, attributes.sorted())
                }
            return ProcessDecisionBasis(kind, inputObjectVersion, overlays, lockedVersion)
        }
    }

    /**
     * Ausgang der Wahl; [grund] fehlt, wenn O wegen gleichem Weg und gleichen Feldern wirkt. [recording] steht bei
     * einem `UPDATE_OBJECT` einer Instanz mit `originalState`.
     */
    class Wahl(
        val gewaehlt: CheckedProcessCandidate,
        val o: CheckedProcessCandidate,
        val grund: Grund?,
        val gelaufen: Weg,
        val eventVersion: Long,
        val lockedVersion: Long,
        val folge: Folgegrundlage?,
        val recording: OriginalStateRecording? = null,
    )

    /**
     * Ein am Branch [branchId] genommenes Ziel [target]; [position] ist die Zahl der Schritte des Wegs davor.
     */
    class Abzweig(val branchId: String, val target: String, val position: Int)

    /**
     * Weg vom ersten Schritt bis zum fälligen Schritt oder bis `END`: Schritte ohne `BRANCH`, Regelergebnisse, die
     * genommenen Branches und je Regelschritt die Attribute, die seine Auswertung liest.
     */
    class Weg(
        val path: List<String>,
        val results: List<ProcessInstance.StepResult>,
        val reached: Boolean,
        val abzweige: List<Abzweig>,
        val ruleReads: Map<String, Set<String>> = emptyMap(),
    ) {
        /** Die Mengen der Regelresultate, über die die genommenen `BRANCH` entscheiden (SPEC-402 Nr. 7 e)). */
        fun branchCauses(definition: ProcessDefinition): List<CauseSet> = abzweige
            .map { (definition.step(it.branchId) as Step.Branch).on }.distinct()
            .mapNotNull { rule -> results.firstOrNull { it.stepId == rule }?.causeSet() }
    }

    /** Auslöser einer Folgeinstanz nach f): Ereignis der gesperrten Version und Urheber der Versionen danach. */
    class Folgegrundlage(val locked: ObjectVersionWithProvenance, val causes: CauseSet)

    /** Fehlende Herkunft nach g); [lockedVersion] ist die gesperrte Version des auslösenden Objekts. */
    class ProvenanceMissing(message: String, val lockedVersion: Long) : RuntimeException(message)

    /** [conditions] nennt je `ruleId` die Bedingung der Regeln, die [definition] auswertet. */
    fun choose(
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        step: Step.ApplyCommand,
        conditions: Map<String, Expr> = emptyMap(),
    ): Wahl {
        val eventVersion = checkNotNull(current.triggerObjectVersion)
        val subjectId = checkNotNull(current.subjectId)
        val locked = objects.lock(tx, current.tenantId, checkNotNull(definition.trigger.typeId), subjectId)
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.stepId}: auslösendes Objekt fehlt")
        val history = versions.read(tx, current.tenantId, locked.typeId, locked.id, eventVersion, locked.version)
            .associateBy { it.instance.version }
        val event = history[eventVersion]
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.stepId}: Ereignisversion gelöscht")
        if (event.provenance == null) {
            throw ProvenanceMissing("${step.stepId}: Herkunft der Ereignisversion", locked.version)
        }
        val gelaufen = taken(definition, current)
        val definitions = mutableMapOf(current.instanceId to definition)
        val versions = ProcessVersionHistory(history, event.instance, locked, current.instanceId,
            legacyFields(tx, current, definition, history.values)) { write ->
            val source = definitions[write.instanceId] ?: lookupWriter(tx, current.tenantId, write.instanceId)
                ?.also { definitions[write.instanceId] = it }
            source?.writtenFields(write, locked.typeId)
        }
        val original = original(tx, current, Gebunden(definition, conditions), history, versions)
        val o = CheckedProcessCandidate.original(
            tx, current, step.stepId,
            candidate(tx, current, definition, ProcessDecisionBasis.Candidate.O, original, locked.version,
                RecordedCauses(current.originalState.orEmpty())), versions,
        )
        val n = CheckedProcessCandidate.locked(
            tx, current, step.stepId,
            candidate(tx, current, definition, ProcessDecisionBasis.Candidate.N,
                CandidateSubject(locked, locked.version), locked.version), versions,
        )
        val added = added(n.foreignContributions, current.triggerCauses ?: current.causes)
        val sameWay = o.path == n.path && o.values == n.values
        val grund = when {
            sameWay -> null
            affects(o.values, added) || affects(n.values, added) -> Grund.ADDED_IDENTITY
            returnLimited(current, definition, gelaufen, n, versions) -> Grund.RETURN_LIMIT
            else -> Grund.FOREIGN_CHANGE
        }
        val folge = if (grund == Grund.ADDED_IDENTITY) followUp(history, eventVersion, locked.version) else null
        val gewaehlt = if (grund == Grund.FOREIGN_CHANGE) n else o
        return Wahl(
            gewaehlt, o, grund, gelaufen, eventVersion, locked.version, folge, recording(current, step, o, n, versions),
        )
    }

    private fun recording(
        current: ProcessInstance, step: Step.ApplyCommand, o: CheckedProcessCandidate, n: CheckedProcessCandidate,
        versions: ProcessVersionHistory,
    ): OriginalStateRecording? =
        if (current.originalState == null || step.commandType != UPDATE_OBJECT) null
        else OriginalStateRecording(current, step, versions.event, versions.locked, o, n, versions)

    /** Grundlage O: aus `originalState`, ohne Liste aus den belegten Eigenwirkungen (Nr. 4 a) (6)). */
    private fun original(
        tx: Transaction, current: ProcessInstance, bound: Gebunden,
        history: Map<Long, ObjectVersionWithProvenance>, versions: ProcessVersionHistory,
    ): CandidateSubject {
        val entries = current.originalState
            ?: return versions.original { own, previousO, previousN, after, unproven ->
                checkedPositions(tx, current, bound, own, previousO,
                    CandidateSubject(previousN, previousN.version), after, unproven, versions.locked.version)
            }
        val values = OriginalStateValues(tx, current, bound.definition, versions.event,
            history.mapValues { it.value.instance }, this.versions, evaluation)
        return versions.recorded(entries, values::of)
    }

    /**
     * Der N-Zweig ist nach e) gesperrt: N nimmt an einem Branch das in `branchReturns` verlassene Ziel, der
     * [gelaufen]e Weg dort ein anderes. Seit der Grenze fehlt eine relevante Fremdänderung an den für N
     * gelesenen Attributen.
     */
    private fun returnLimited(
        current: ProcessInstance,
        definition: ProcessDefinition,
        gelaufen: Weg,
        n: CheckedProcessCandidate,
        versions: ProcessVersionHistory,
    ): Boolean = n.weg.abzweige.any { abzweig ->
        val limit = current.branchReturns.firstOrNull { it.branchId == abzweig.branchId }
            ?: return@any false
        if (limit.fromTarget != abzweig.target) return@any false
        if (gelaufen.abzweige.none { it.branchId == abzweig.branchId && it.target != abzweig.target }) return@any false
        val rule = (definition.step(abzweig.branchId) as Step.Branch).on
        val branchReads = n.weg.ruleReads[rule].orEmpty()
        !versions.foreignSince(limit.throughObjectVersion, branchReads)
    }

    internal fun candidate(
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        kind: ProcessDecisionBasis.Candidate,
        subject: CandidateSubject,
        lockedVersion: Long,
        recorded: RecordedCauses = RecordedCauses.NONE,
    ): Kandidat {
        val reads = mutableSetOf<String>()
        val observations = CandidateObservationAccumulator()
        val rules = linkedMapOf<String, CandidateDependencies>()
        val rulePositions = mutableMapOf<String, Set<String>>()
        var fields = emptyMap<String, CandidateDependencies>()
        var fieldInputs = emptyMap<String, FieldInputs>()
        val matched = mutableMapOf<String, Boolean>()
        val decided = mutableListOf<ProcessInstance.StepResult>()
        val stands = mutableListOf<CauseSet>()
        val weg = walk(definition, current) { rule ->
            val bound = evaluateCandidateWithCauses(evaluation, tx, definition, current, rule, subject, matched.toMap())
            val evaluated = bound.evaluated
            observations.include(evaluated)
            val inputs = evaluated.inputs
            inputs.ruleDependencies?.let { rules[rule.stepId] = it }
            val dependencies = inputs.ruleDependencies
            val ruleReads = buildSet {
                dependencies?.reads.orEmpty().mapTo(this) { it.attributeId }
                dependencies?.resultSteps.orEmpty().forEach { addAll(rulePositions[it].orEmpty()) }
            }
            rulePositions[rule.stepId] = ruleReads
            reads += ruleReads
            val matchedNow = inputs.result.matched == true
            matched[rule.stepId] = matchedNow
            val result = ProcessInstance.StepResult(
                rule.stepId, matchedNow, inputs.result.decisionId
                    ?: throw ProvenanceMissing("fehlende Entscheidung für ${rule.stepId}", lockedVersion),
                causes = bound.reads.resultCauses(decided, recorded.of(listOfNotNull(dependencies))),
            )
            decided += result
            result to ruleReads
        }
        val values = if (!weg.reached) null else {
            val bound = evaluateCandidateWithCauses(
                evaluation, tx, definition, current, definition.step(current.currentStep), subject, matched.toMap(),
            )
            stands += bound.reads.contributions(decided)
            val evaluated = bound.evaluated
            observations.include(evaluated)
            val inputs = evaluated.inputs
            fields = inputs.fieldDependencies
            stands += recorded.of(fields.values)
            fieldInputs = bound.fieldInputs()
            fields.values.flatMap { it.reads }.forEach { reads += it.attributeId }
            inputs.result.values
        }
        val step = definition.step(current.currentStep) as Step.ApplyCommand
        val proofs = if (values == null) emptyList() else
            ProcessFieldEvidence(current, definition, weg, rules, fields, lockedVersion).properties(step)
        return Kandidat(
            kind, weg, values, current.causes, subject.inputObjectVersion, proofs, reads, subject.positionVersions,
            observations.complete(reads), weg.branchCauses(definition) + stands, fieldInputs,
        )
    }

    private class Gebunden(val definition: ProcessDefinition, val conditions: Map<String, Expr>)

    /**
     * Prüft den gebundenen Schreibschritt an seinen beiden damaligen Eingängen, ohne den Befehl anzuwenden. Liest die
     * Definition einen Relationspfad, gilt allein der gespeicherte Beleg ([ProcessPathWrite]); nennt er die Wirkung auf
     * O nicht, bleibt die Position ungeklärt. Ohne Pfad bestätigt die Auswertung beider Eingänge.
     */
    private fun checkedPositions(
        tx: Transaction, current: ProcessInstance, bound: Gebunden, write: ProcessWriteProvenance,
        original: CandidateSubject, previous: CandidateSubject, after: ObjectInstance,
        unproven: Set<String>, lockedVersion: Long,
    ): Map<String, Boolean> {
        val definition = bound.definition
        val step = definition.steps.filterIsInstance<Step.ApplyCommand>().firstOrNull { it.stepId == write.stepId }
            ?: return emptyMap()
        val pathChanges = write.commandId.substringAfterLast(':').toLongOrNull() ?: return emptyMap()
        if (pathChanges !in 0..current.pathChanges || step.commandType != UPDATE_OBJECT ||
            write.commandId != "${current.instanceId}:${step.stepId}:$pathChanges") return emptyMap()
        val historical = current.copy(currentStep = step.stepId, pathChanges = pathChanges)
        if (!ProcessPathWrite.concerns(definition, bound.conditions)) {
            val o = candidate(tx, historical, definition, ProcessDecisionBasis.Candidate.O, original, lockedVersion)
            val n = candidate(tx, historical, definition, ProcessDecisionBasis.Candidate.N, previous, lockedVersion)
            return ProcessHistoricalWrite(after, o, n, unproven).overlays(write.fields)
        }
        val recorded = ProcessPathWrite(definition, historical, bound.conditions, original, previous, after,
            lockedVersion) { evaluatedStep, subject, results ->
            withoutValue {
                evaluateCandidateWithCauses(evaluation, tx, definition, historical, evaluatedStep, subject, results)
                    .evaluated.inputs.result
            }
        }
        return write.fields.mapNotNull { proof ->
            recorded.overlay(proof, unproven)?.let { proof.attributeId to it }
        }.toMap()
    }

    /** `null`, wenn die Auswertung am heutigen Relationsstand keinen Wert ergibt. */
    private fun <T> withoutValue(evaluate: () -> T): T? = try {
        evaluate()
    } catch (failure: BlfException) {
        if (failure.code !in WITHOUT_VALUE) throw failure
        null
    }

    /**
     * Eine bestehende aktive Instanz kann einen Objektbefehl vor Einführung der Positionsbelege ausgeführt haben.
     * Der Ergebniseintrag hält APPLIED und das Ziel fest. Der unveränderliche Beleg einer neuen Eigenversion trägt
     * dieselbe Befehlskennung. Die Differenz nennt Felder mit zweifelhaftem Bezug zu einer älteren Version. Eine
     * Instanz mit `originalState` hat keine solchen Befehle.
     */
    private fun legacyFields(
        tx: Transaction, current: ProcessInstance, definition: ProcessDefinition,
        history: Collection<ObjectVersionWithProvenance>,
    ): Set<String> {
        val start = checkNotNull(current.triggerObjectVersion)
        val complete = history.none { it.instance.version > start && it.provenance?.processWrite == null }
        if (current.originalState != null || complete) {
            return emptySet()
        }
        val recorded = history.mapNotNull { it.provenance?.processWrite?.commandId }.toSet()
        val updates = definition.steps.filterIsInstance<Step.ApplyCommand>().filter {
            it.commandType == UPDATE_OBJECT &&
                (it.fields["typeId"] as? Expr.Literal)?.value == definition.trigger.typeId?.let(TypedValue::Text)
        }
        return buildSet {
            for (step in updates) {
                for (visit in 0..current.pathChanges) {
                    val id = "${current.instanceId}:${step.stepId}:$visit"
                    if (id in recorded) continue
                    val key = CommandKey(
                        current.tenantId, CommandCaller.Process(current.instanceId), "ProcessCommands.execute", id,
                    )
                    val replay = ledger.lookup(tx, key) ?: continue
                    val result = JsonReader.read(replay.result) as Map<*, *>
                    if (result["outcome"] == "APPLIED" && result["resourceId"] == current.subjectId.toString()) {
                        addAll(step.writtenFields())
                        break
                    }
                }
            }
        }
    }

    /** Fehlt das gebundene Regelpaket, ist die Herkunft ungeklärt. Fehler der Datenhaltung bleiben wiederholbar. */
    private fun lookupWriter(tx: Transaction, tenant: TenantId, id: UUID): ProcessDefinition? = try {
        historicalDefinition(tx, tenant, id)
    } catch (failure: BlfException) {
        if (failure.code != ErrorCode.RULE_SNAPSHOT_UNAVAILABLE) throw failure
        null
    }

    private fun ProcessDefinition.writtenFields(write: ProcessWriteProvenance, type: String): Set<String>? {
        val step = steps.firstOrNull { it.stepId == write.stepId } as? Step.ApplyCommand ?: return null
        val visit = write.commandId.substringAfterLast(':').toLongOrNull() ?: return null
        if (visit < 0 || write.commandId != "${write.instanceId}:${write.stepId}:$visit" ||
            step.commandType != UPDATE_OBJECT ||
            (step.fields["typeId"] as? Expr.Literal)?.value != TypedValue.Text(type)) {
            return null
        }
        return step.writtenFields()
    }

    private fun Step.ApplyCommand.writtenFields(): Set<String> = fields.keys
        .filter { it.startsWith("properties.") }.mapTo(mutableSetOf()) { it.removePrefix("properties.") }

    private fun followUp(
        history: Map<Long, ObjectVersionWithProvenance>,
        eventVersion: Long,
        lockedVersion: Long,
    ): Folgegrundlage {
        val locked = checkNotNull(history[lockedVersion])
        if (locked.provenance?.objectEvent == null) throw ProvenanceMissing("Auslöser der Folgeinstanz", lockedVersion)
        val causes = (eventVersion + 1..lockedVersion).map {
            history[it]?.provenance?.causes ?: throw ProvenanceMissing("Herkunft der Version $it", lockedVersion)
        }
        return Folgegrundlage(locked, causes.reduce(::union))
    }

    private fun added(foreign: List<CauseSet>, trigger: CauseSet): Set<UUID> {
        val known = trigger.actors.flatMap { listOfNotNull(it.identityId, it.personId) }.toSet()
        return foreign.flatMap { set -> set.actors.flatMap { listOfNotNull(it.identityId, it.personId) } }
            .filter { it !in known }.toSet()
    }

    private fun affects(values: Map<String, ObjectValue>?, added: Set<UUID>): Boolean =
        values != null && SUBJECT_FIELDS.any { name ->
            val text = (values[name] as? TypedValue.Text)?.value ?: return@any false
            runCatching { UUID.fromString(text) }.getOrNull() in added
        }

    companion object {
        private const val UPDATE_OBJECT = "UPDATE_OBJECT"
        private val WITHOUT_VALUE = setOf(ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BASIS_DORMANT)
        private val SUBJECT_FIELDS = listOf("identityId", "objectId", "sourceId", "targetId", "previousTargetId")

        /**
         * Weg vom ersten Schritt bis zum fälligen Schritt oder bis `END`; [decide] liefert je Regelschritt das
         * Ergebnis und die gelesenen Attribute.
         */
        fun walk(
            definition: ProcessDefinition,
            current: ProcessInstance,
            decide: (Step.EvaluateRule) -> Pair<ProcessInstance.StepResult?, Set<String>>,
        ): Weg {
            val path = mutableListOf<String>()
            val results = mutableListOf<ProcessInstance.StepResult>()
            val matched = mutableMapOf<String, Boolean>()
            val abzweige = mutableListOf<Abzweig>()
            val ruleReads = mutableMapOf<String, Set<String>>()
            fun settle(from: String): String {
                var id = from
                while (id != ProcessDefinition.END) {
                    val branch = definition.step(id) as? Step.Branch ?: return id
                    id = if (matched[branch.on] == true) branch.then else branch.otherwise
                    abzweige += Abzweig(branch.stepId, id, path.size)
                }
                return id
            }
            var id = settle(definition.steps.first().stepId)
            while (id != ProcessDefinition.END && id != current.currentStep && id !in path) {
                path += id
                val step = definition.step(id)
                if (step is Step.EvaluateRule) {
                    val (result, read) = decide(step)
                    matched[step.stepId] = result?.matched == true
                    result?.let { results += it }
                    ruleReads[step.stepId] = read
                }
                id = settle(next(step) ?: definition.following(step))
            }
            val reached = id == current.currentStep
            return Weg(if (reached) path + id else path, results, reached, abzweige, ruleReads)
        }

        /** Der gelaufene Weg der Instanz aus ihren gespeicherten Resultaten. */
        fun taken(definition: ProcessDefinition, current: ProcessInstance): Weg = walk(definition, current) { rule ->
            current.results.firstOrNull { it.stepId == rule.stepId } to emptySet()
        }

        fun union(first: CauseSet, others: List<CauseSet>): CauseSet = others.fold(first, ::union)

        fun union(first: CauseSet, second: CauseSet): CauseSet = CauseSet.of(
            first.origins + second.origins, first.actors + second.actors, first.unknown || second.unknown,
        )
    }
}

/** Der ausdrücklich genannte Nachfolger eines Schritts; `BRANCH` nennt keinen. */
private fun next(step: Step): String? = when (step) {
    is Step.EvaluateRule -> step.next
    is Step.WaitForEvent -> step.next
    is Step.WaitForTimer -> step.next
    is Step.ApplyCommand -> step.next
    is Step.Branch -> null
}
