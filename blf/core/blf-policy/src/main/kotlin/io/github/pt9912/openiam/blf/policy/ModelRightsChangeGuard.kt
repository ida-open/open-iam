package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedValuePreview
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PreviewUnavailable
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.MutationReadView
import java.util.UUID

/**
 * Prüft Auswirkungen eines Objektbefehls auf die Rechte seiner Handelnden (SPEC-386, SPEC-388). Im Kontext
 * `PROCESSING` prüft sie das Beenden von Zuweisungen nach SPEC-386 Nr. 7 b) an den Identitäten der Personen der
 * Urheber und ein Objekt- und Beziehungsdelta wie einen Befehl mit den übergebenen Urhebereinträgen als Handelnden;
 * Rollen, Zuweisungen außer dem Beenden und Datensätze sind in diesem Kontext `POLICY_UNAVAILABLE`. Mit `unknown`
 * vergleicht sie im Kontext `RECALCULATION_WRITE` neben den Identitäten der bekannten Handelnden jede, die
 * [UnknownCauseSearch] nennt; eine so gefundene trägt keine Position in `Allow` bei (SPEC-386 Nr. 3).
 */
class ModelRightsChangeGuard(
    private val policy: TenantModelPolicy,
    private val data: PolicyDataSource,
    private val principals: PrincipalIdentity,
    private val preview: CalculatedValuePreview,
    private val roles: EffectiveRoleSource,
    private val plannedAccess: PlannedRelationSource,
    private val restricted: RestrictedRelationSource,
    private val effortLimit: Long = DEFAULT_EFFORT,
    private val lockAssignments: (Transaction, TenantId) -> Unit,
) : RightsChangeGuard {
    /**
     * Bindet Modell und Mandantensicht. Eine Abweisung beim Laden des Modells erreicht den Aufrufer als
     * `RejectedModelLoad` (SPEC-041 i)). Eine Ausnahme der Sperre der Zuweisungen oder beim Bilden der Sicht trägt
     * weder Stand noch Code: sie ist `POLICY_UNAVAILABLE` (SPEC-388 Nr. 1 a)); `TransactionFailed` und
     * `ScopeViolation` erreichen den Aufrufer unverändert.
     */
    override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
        val scope = TransactionScope.Tenant(tenantId)
        if (tx.scope != scope) throw ScopeViolation()
        unavailable { lockAssignments(tx, tenantId) }
        val active = policy.checkedActive(tx, scope)
        val view = unavailable { data.view(tx, scope, restricted).checked(tenantId) }
        return Handle(this, tx, tenantId, active, view)
    }

    private fun <T> unavailable(read: () -> T): T = try {
        read()
    } catch (failure: TransactionFailed) {
        throw failure
    } catch (failure: ScopeViolation) {
        throw failure
    } catch (_: RuntimeException) {
        throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
    }

    override fun check(
        tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
    ): RightsCheck {
        require(handle is Handle) { "Ungültiges Prüfhandle" }
        if (tx.scope != TransactionScope.Tenant(handle.tenantId)) throw ScopeViolation()
        require(handle.owner === this && handle.tx === tx && !handle.checked) { "Ungültiges Prüfhandle" }
        validateScope(change, handle.tenantId)
        handle.checked = true
        val (stand, rules) = handle.model ?: return RightsCheck.Allow(emptySet(), emptyList())
        val ending = change.context == RightsCheckContext.PROCESSING && endsAssignmentsOnly(change)
        if (!ending && (change.context !in COMPARED ||
            change.roles.isNotEmpty() || change.assignments.isNotEmpty() || change.records.isNotEmpty())
        ) return RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList())
        val evaluations = Evaluations(stand)
        return outcome(evaluations) {
            if (ending) compareEnd(tx, handle, rules, change, actors, evaluations)
            else compare(tx, handle, rules, change, actors, evaluations)
        }
    }

    /**
     * SPEC-388 Nr. 1 a) und d): Die eigene Grenze (Auswertung, Aufwand, Vorschau mit `LimitExceeded`) und der Vorteil
     * behalten ihren Code; jede andere Ausnahme beim Lesen oder Auswerten ist `POLICY_UNAVAILABLE`, auch eine
     * `BlfException` der Sicht oder eines Vertrags mit einem dieser Codes. `TransactionFailed`, `ScopeViolation` und
     * `Error` erreichen den Aufrufer.
     */
    private fun outcome(evaluations: Evaluations, work: () -> Set<Int>): RightsCheck = try {
        RightsCheck.Allow(work(), evaluations.entries)
    } catch (_: PolicyLimitExceeded) {
        RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, evaluations.entries)
    } catch (_: OwnAdvantageRejected) {
        RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, evaluations.entries)
    } catch (failure: TransactionFailed) {
        throw failure
    } catch (failure: ScopeViolation) {
        throw failure
    } catch (_: RuntimeException) {
        RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, evaluations.entries)
    }

    private fun compare(
        tx: Transaction, handle: Handle, model: ModelRules, change: RightsChange, actors: List<ActorRecord>,
        evaluations: Evaluations,
    ): Set<Int> {
        val tenantId = handle.tenantId
        requirePresent(handle.view, change)
        val memberships = principals.identitiesOfActors(tx, tenantId, actors, change.identityMembership)
        check(memberships.size == actors.size)
        val before = MutationReadView(handle.view, tenantId, change.planned, false)
        val after = MutationReadView(handle.view, tenantId, change.planned, true)
        val budget = MutationEffort(effortLimit, policy.maxValueBytes)
        val calculated = policy.calculatedSubjectAttributes()
        val known = memberships.flatMapIndexed { index, membership ->
            subjects(tx, handle, change, membership, index)
        }
        val every = change.unknown && change.context == RightsCheckContext.RECALCULATION_WRITE
        if (every || known.isNotEmpty()) evaluations.applyModel()
        val subjects = if (!every) known else known +
            UnknownCauseSearch(change.planned, before, after, budget).subjects(
                model.rules,
                { identity -> subject(tx, handle, change, identity, null, was = true, will = true) },
                { rule, subject -> relevant(rule, subject, before, after, calculated, budget) },
            )
        val selection = subjects.associateWith { subject ->
            model.rules.filter { rule -> relevant(rule, subject, before, after, calculated, budget) }
        }
        val attributes = selection.values.flatten().distinct().flatMap(policy::mutationAttributes).toSet()
        val comparison = MutationModelComparison(change.planned, before, after, budget)
        val reached = if (attributes.isEmpty()) emptySet() else subjects.flatMap { subject ->
            val read = attributes.mapTo(mutableSetOf()) { it.typeId }
            val permitted = model.rules.filter { eligible(it, subject) }
            comparison.reached(subject.id, subject.before, subject.after, permitted, subject.access, read)
        }.toSet()
        comparison.use(values(tx, handle, change, attributes, subjects.map { it.id }.toSet(), reached, budget,
            evaluations))
        for (subject in subjects) {
            val permitted = model.rules.filter { eligible(it, subject) }
            comparison.check(subject.id, subject.before, subject.after, permitted, subject.access)
        }
        return subjects.mapNotNullTo(linkedSetOf()) { it.actorIndex }
    }

    /** Allein beendete Zuweisungen: jedes andere Delta, auch eine Zuordnung, Anfrage oder Ausnahme, fehlt. */
    private fun endsAssignmentsOnly(change: RightsChange): Boolean =
        change.planned.objects.isEmpty() && change.planned.relations.isEmpty() && change.roles.isEmpty() &&
            change.records.isEmpty() && change.identityMembership.identities.isEmpty() &&
            change.identityMembership.principalLinks.isEmpty() && change.excludedRequestId == null &&
            change.accessException == null && change.assignments.isNotEmpty() &&
            change.assignments.all { it.before?.ended == false && it.after?.ended == true }

    /** SPEC-386 Nr. 7 b): Die beendeten Zuweisungen je Identität aus `P` gegen ihre nicht beendeten Zuweisungen. */
    private fun compareEnd(
        tx: Transaction, handle: Handle, model: ModelRules, change: RightsChange, actors: List<ActorRecord>,
        evaluations: Evaluations,
    ): Set<Int> {
        val memberships = principals.identitiesOfActors(tx, handle.tenantId, actors, change.identityMembership)
        check(memberships.size == actors.size)
        val subjects = memberships.flatMap { it.before.values.flatten() + it.after.values.flatten() }.toSet()
        if (subjects.isEmpty()) return emptySet()
        evaluations.applyModel()
        val prohibited = model.rules.filter { it.prohibited }.mapNotNull { it.permission }.toSet()
        val ending = change.assignments.groupBy { checkNotNull(it.before).identityId }
        for ((identity, changes) in ending) {
            if (identity !in subjects) continue
            val before = roles.unended(tx, handle.tenantId, identity)
                .filterIsInstance<RoleAssignmentCandidate.Assignment>()
            val after = changes.associate { it.assignmentId to checkNotNull(it.after) }
            if (AssignmentEndComparison.favours(change.at, prohibited, before, after)) {
                throw OwnAdvantageRejected()
            }
        }
        return memberships.indices.filterTo(linkedSetOf()) { memberships[it].before.isNotEmpty() }
    }

    private fun subjects(
        tx: Transaction, handle: Handle, change: RightsChange, membership: ActorIdentities, index: Int,
    ): List<MutationSubject> {
        val before = membership.before.values.flatten().toSet()
        val after = membership.after.values.flatten().toSet()
        return (before + after).map { identity ->
            subject(tx, handle, change, identity, index, was = identity in before, will = identity in after)
        }
    }

    private fun subject(
        tx: Transaction, handle: Handle, change: RightsChange, identity: UUID, index: Int?, was: Boolean, will: Boolean,
    ): MutationSubject {
        val permissions = roles.unended(tx, handle.tenantId, identity).flatMap {
            when (it) {
                is RoleAssignmentCandidate.Assignment -> it.permissions
                is RoleAssignmentCandidate.OpenAssignRequest -> it.permissions
            }
        }.toSet()
        val access = plannedAccess.planned(tx, handle.tenantId, identity, change.excludedRequestId, change.at)
        return MutationSubject(identity, index, was, will, permissions, access)
    }

    private fun relevant(
        rule: ModelRule, subject: MutationSubject, before: PolicyReadView, after: PolicyReadView,
        calculated: Set<String>, budget: MutationEffort,
    ): Boolean = eligible(rule, subject) &&
        (subject.before && subjectMatches(rule, subject.id, before, calculated, budget) ||
            subject.after && subjectMatches(rule, subject.id, after, calculated, budget)) &&
        reachesIdentity(rule.path, subject, before, after, budget) &&
        reachesIdentity(rule.target?.path.orEmpty(), subject, before, after, budget)

    private fun eligible(rule: ModelRule, subject: MutationSubject): Boolean =
        rule.process == null && (rule.permission == null || rule.permission in subject.permissions)

    /**
     * Vorauswahl: Eine Regel fällt allein weg, wenn ihre Bedingung über die Werte von `subject.*` sicher falsch ist.
     * Pseudonymisierte Werte liest sie ohne Herkunft; `eq` und `ne` zweier solcher Werte sind hier unbekannt.
     */
    private fun subjectMatches(
        rule: ModelRule, id: UUID, view: PolicyReadView, calculated: Set<String>, budget: MutationEffort,
    ): Boolean {
        val subject by lazy { view.find("identity", id)?.properties.orEmpty() }
        val reader = MutationConditionReader(
            { name -> subject[name.substringAfter('.')] },
            { name -> !name.startsWith("subject.") || name.substringAfter('.') in calculated },
            { null },
            rule.decimalChoices, budget.maxValueBytes,
        ) { budget.step() }
        val falseValue = MutationCondition.Fixed(TypedValue.Bool(false))
        return reader.read(rule.condition) != falseValue && reader.read(rule.target?.condition) != falseValue
    }

    private fun reachesIdentity(
        path: List<ModelPathStep>, subject: MutationSubject, before: PolicyReadView, after: PolicyReadView,
        budget: MutationEffort,
    ): Boolean {
        val step = path.lastOrNull() ?: return true
        if (step.repeat == PathRepeat.ZERO_OR_MORE) return true
        val end = step.end(forward = false)
        val proposed = subject.access.any { edge ->
            budget.step()
            edge.relationTypeId == step.relationId &&
                subject.id == if (end == RelationEnd.SOURCE) edge.sourceId else edge.targetId
        }
        return proposed || (subject.before && before.count(step.relationId, subject.id, end) > 0) ||
            (subject.after && after.count(step.relationId, subject.id, end) > 0)
    }

    private fun values(
        tx: Transaction, handle: Handle, change: RightsChange, attributes: Set<CalculatedAttributeRef>,
        identities: Set<UUID>, reached: Set<PathNode>, budget: MutationEffort, evaluations: Evaluations,
    ): PreviewResult.Values {
        if (change.context == RightsCheckContext.RECALCULATION_WRITE || attributes.isEmpty()) {
            return PreviewResult.Values(emptyList(), 0, emptyList())
        }
        val candidates = change.planned.objects.mapNotNull { it.before }.flatMap { item ->
            attributes.filter { it.typeId == item.typeId }.map {
                CalculatedObjectAttributeRef(item.typeId, item.id, it.attributeId)
            }
        }.toSet() + identities.flatMap { id ->
            attributes.filter { it.typeId == "identity" }.map {
                CalculatedObjectAttributeRef(it.typeId, id, it.attributeId)
            }
        } + reached.flatMap { node ->
            attributes.filter { it.typeId == node.typeId }.map {
                CalculatedObjectAttributeRef(it.typeId, node.id, it.attributeId)
            }
        }
        val selection = PreviewSelection(attributes, candidates, budget.remaining)
        val result = try {
            preview.preview(tx, handle.tenantId, change.planned, selection)
        } catch (failure: PreviewUnavailable) {
            evaluations.entries += failure.evaluations
            throw failure
        }
        evaluations.entries += result.evaluations
        return when (result) {
            is PreviewResult.Values -> result.also { budget.step(it.effort) }
            is PreviewResult.MissingInput, is PreviewResult.TimedOut -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            is PreviewResult.LimitExceeded -> throw PolicyLimitExceeded()
        }
    }

    /**
     * Form der Änderung vor dem Datenzugriff, auch ohne aktives Modell (SPEC-388 Nr. 1 a) und b)): Objekte im eigenen
     * Mandanten, jeder Eintrag mit einer Seite, jede Kennung höchstens einmal; sonst `ScopeViolation` bzw.
     * `IllegalArgumentException` ohne Kennungen. `unknown` gilt allein in den Kontexten [UNKNOWN_CAUSES].
     */
    private fun validateScope(change: RightsChange, tenantId: TenantId) {
        require(!change.unknown || change.context in UNKNOWN_CAUSES) { "Unbekannte Urheber in diesem Kontext" }
        if (change.planned.objects.any { entry ->
                listOfNotNull(entry.before, entry.after).any { it.tenantId != tenantId }
            }) throw ScopeViolation()
        for (entry in change.planned.objects) {
            val first = entry.before ?: entry.after ?: throw IllegalArgumentException("Leeres Objektdelta")
            require(entry.after?.let { it.id == first.id && it.typeId == first.typeId } != false)
        }
        val sides = change.planned.relations.map { it.before to it.after } +
            change.roles.map { it.before to it.after } + change.assignments.map { it.before to it.after } +
            change.records.map { it.before to it.after }
        require(sides.none { (before, after) -> before == null && after == null }) { "Eintrag ohne Seite" }
        val keys = listOf(
            change.planned.objects.map { (it.before ?: it.after)?.id },
            change.planned.relations.map { it.relation },
            change.roles.map { it.roleId },
            change.assignments.map { it.assignmentId },
            change.records.map { it.kind to it.recordId },
        )
        require(keys.all { it.size == it.toSet().size }) { "Kennung mehrfach in der Änderung" }
    }

    /**
     * SPEC-388 Nr. 1 a): Jedes Objekt mit Vorherbild im Delta und jedes Ende einer Beziehung im Delta, das nicht im
     * Delta angelegt wird, liegt in der Mandantensicht; sonst ist das Ergebnis `POLICY_UNAVAILABLE`, für eine
     * unbekannte und eine fremde Kennung gleich.
     */
    private fun requirePresent(view: PolicyReadView, change: RightsChange) {
        val created = change.planned.objects.filter { it.before == null }.mapNotNull { it.after?.id }.toSet()
        val existing = change.planned.objects.mapNotNull { entry -> entry.before?.let { it.typeId to it.id } } +
            change.planned.relations.flatMap { entry ->
                val relation = entry.relation
                val (source, target) = policy.relationEnds(relation.relationTypeId)
                    ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
                listOf(source to relation.sourceId, target to relation.targetId).filter { it.second !in created }
            }
        for ((typeId, id) in existing.distinct()) {
            if (view.find(typeId, id) == null) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        }
    }

    /** Je Prüfung eine Sammlung, auch wenn der Vergleich über eine Ausnahme abbricht. */
    private class Evaluations(private val model: ModelStand) {
        val entries = mutableListOf<AuditEvaluation>()

        fun applyModel() {
            entries += AuditEvaluation(model.packageId, model.version, matchedRuleIds = emptyList())
        }
    }

    private class Handle(
        val owner: ModelRightsChangeGuard, val tx: Transaction, val tenantId: TenantId,
        val model: Pair<ModelStand, ModelRules>?, val view: PolicyReadView,
    ) : RightsChangeHandle {
        var checked = false
    }

    private companion object {
        const val DEFAULT_EFFORT = 100_000L

        /** Kontexte, die unbekannte Urheber annehmen (SPEC-388 Nr. 1 b)). */
        val UNKNOWN_CAUSES = setOf(RightsCheckContext.RECALCULATION_WRITE, RightsCheckContext.PROCESSING)

        /** Kontexte, in denen der Guard ein Objekt- und Beziehungsdelta vergleicht. */
        val COMPARED = setOf(
            RightsCheckContext.COMMAND, RightsCheckContext.PROCESSING, RightsCheckContext.RECALCULATION_WRITE,
        )
    }
}

internal class MutationEffort(limit: Long, val maxValueBytes: Long = 1_048_576L) {
    var remaining = limit
        private set

    fun step(count: Long = 1L) {
        check(count >= 0)
        if (remaining < count) throw PolicyLimitExceeded()
        remaining -= count
    }
}
