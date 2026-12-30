package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedValuePreview
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Herstellung des Lesestands für die beiden Vorschaufälle. */
interface PreviewWorld {
    /** Lässt die nächste Berechnung nach dem ersten erfolgreich bestimmten Wert die Zeitgrenze überschreiten. */
    fun exceedDuration()

    /**
     * Aktiviert im Paket `preview`, Version [factor], die nach ihren Attributen benannten Regeln. Für score gilt das
     * Produkt aus input und [factor], zuzüglich der Anzahl der über dependency
     * erreichten Identitäten mit einem Eingabewert. Die Relation ist eine nicht verwaltete Relation mit max > 1.
     * Dazu das berechnete Attribut scores vom Typ `IntegerList` mit dem einen Element score desselben Objekts.
     */
    fun activateStand(tenantId: TenantId, factor: Long)

    /** Legt den Objektstand an und stellt bei [pending] einen offenen Neuberechnungsauftrag dafür her. */
    fun addObject(instance: ObjectInstance, pending: Boolean)

    /** Legt eine Identität mit einem Eingabewert für die Regel an. */
    fun addTarget(tenantId: TenantId, identityId: UUID)

    /** Stellt die bestehende Beziehung zur Identität her, gegebenenfalls mit Ruheeintrag. */
    fun link(tenantId: TenantId, sourceId: UUID, identityId: UUID, dormant: Boolean)

    /** Stellt ein bestehendes Domain Event und einen Audit-Eintrag für [objectId] her. */
    fun addHistory(tenantId: TenantId, objectId: UUID)
}

/** Vergleichssicht auf die dauerhaft vorhandenen Objekte, Aufträge, Ereignisse und die Audit-Kette. */
data class PreviewState(
    val objects: Set<ObjectInstance>,
    val jobs: Set<RecalculationJob>,
    val eventDigests: Map<UUID, String>,
    val audit: List<AuditRecord>,
)

/** Liest einen unabhängigen Snapshot der festgeschriebenen Bestände nach Mandant. */
fun interface PreviewStateReader {
    fun snapshot(tenantId: TenantId): PreviewState
}

class PreviewSubject(
    val preview: CalculatedValuePreview,
    val world: PreviewWorld,
    val unitOfWork: UnitOfWork,
    val accesses: ModuleContractAccess,
    val state: PreviewStateReader,
)

/** Kennungen des Aufbaus der Vorschaufälle. */
object PreviewContract {
    const val TYPE = "contract_scored"
    const val SCORE = "score"
    const val SCORES = "scores"
    const val INPUT = "input"
    const val DEPENDENCY = "contract_dependency"

    fun evaluation(factor: Long, rule: String) = AuditEvaluation("preview", factor.toString(),
        matchedRuleIds = listOf(rule))
}

/** Mandantenisolation und Schreibfreiheit der Vorschau (SPEC-304 Nr. 1). */
object CalculatedValuePreviewContract {
    const val PORT_ID = "calculated-value-preview"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val changed = contractId(1)
    private val pending = contractId(2)
    private val dependency = contractId(3)
    private val onlyB = contractId(4)
    private val unknown = contractId(5)
    private val created = contractId(7)
    private const val INPUT = 3L
    private const val NEW_INPUT = 5L
    private const val FACTOR_A = 2L
    private const val FACTOR_B = 10L
    private const val STALE_B = 777L
    private const val BUDGET = 100L
    private val selection = PreviewSelection(
        setOf(CalculatedAttributeRef(PreviewContract.TYPE, PreviewContract.SCORE)),
        setOf(ref(pending)),
        BUDGET,
    )
    private val withList = selection.copy(
        affectedAttributes = selection.affectedAttributes +
            CalculatedAttributeRef(PreviewContract.TYPE, PreviewContract.SCORES),
    )

    fun run(adapterId: String, factory: () -> PreviewSubject): ContractReport = runCases(
        PORT_ID, adapterId, factory,
        listOf(ContractCase("ISO-01", ::isolation), ContractCase("CVP-CT-01", ::noWrites)),
    )

    private fun ref(id: UUID, attributeId: String = PreviewContract.SCORE) =
        CalculatedObjectAttributeRef(PreviewContract.TYPE, id, attributeId)

    private fun instance(tenantId: TenantId, id: UUID, score: Long) = ObjectInstance(
        tenantId, id, PreviewContract.TYPE, OBJECT_SCHEMA, 1,
        mapOf(
            PreviewContract.INPUT to TypedValue.Integer(INPUT), PreviewContract.SCORE to TypedValue.Integer(score),
            PreviewContract.SCORES to ObjectValue.IntegerList(listOf(score)),
        ),
    )

    private fun update(before: ObjectInstance) = PlannedChange(
        listOf(
            PlannedObjectChange(
                before,
                before.copy(properties = before.properties + (PreviewContract.INPUT to TypedValue.Integer(NEW_INPUT))),
                emptyMap(),
            ),
        ),
        emptyList(),
    )

    private fun PreviewSubject.ask(tenantId: TenantId, delta: PlannedChange, inputs: PreviewSelection = selection) =
        unitOfWork.execute(tenantScope(tenantId)) { tx -> preview.preview(tx, tenantId, delta, inputs) }

    private fun pair(before: Long, after: Long) = PreviewValues(TypedValue.Integer(before), TypedValue.Integer(after))

    private fun listPair(before: Long, after: Long) =
        PreviewValues(ObjectValue.IntegerList(listOf(before)), ObjectValue.IntegerList(listOf(after)))

    private fun values(result: PreviewResult, what: String, expected: Set<PreviewedValue>, factor: Long):
        PreviewResult.Values {
        if (result !is PreviewResult.Values) throw ContractViolation("$what liefert $result, erwartet Werte")
        sameEntries(what, result.entries, expected)
        val stands = expected.map { PreviewContract.evaluation(factor, it.ref.attributeId) }.distinct()
        sameEntries("$what Stände", result.evaluations, stands.toSet())
        return result
    }

    private val inA = instance(A, changed, INPUT * FACTOR_A + 1)
    private val inB = instance(B, changed, INPUT * FACTOR_B + 1)
    private val expectedA = setOf(
        PreviewedValue(ref(changed), pair(INPUT * FACTOR_A + 1, NEW_INPUT * FACTOR_A + 1),
            pair(INPUT * FACTOR_A + 1, NEW_INPUT * FACTOR_A + 1), false),
    )
    private val expectedListA = expectedA + PreviewedValue(
        ref(changed, PreviewContract.SCORES), listPair(INPUT * FACTOR_A + 1, NEW_INPUT * FACTOR_A + 1),
        listPair(INPUT * FACTOR_A + 1, NEW_INPUT * FACTOR_A + 1), false,
    )
    private val expectedB = setOf(
        PreviewedValue(ref(changed), pair(INPUT * FACTOR_B + 1, NEW_INPUT * FACTOR_B + 1),
            pair(INPUT * FACTOR_B, NEW_INPUT * FACTOR_B), false),
        PreviewedValue(ref(pending), pair(INPUT * FACTOR_B, INPUT * FACTOR_B),
            pair(INPUT * FACTOR_B, INPUT * FACTOR_B), true),
    )

    private fun PreviewSubject.populate() {
        world.activateStand(A, FACTOR_A)
        world.activateStand(B, FACTOR_B)
        world.addObject(inA, false)
        world.addObject(inB, false)
        world.addObject(instance(A, pending, INPUT * FACTOR_A), false)
        world.addObject(instance(B, pending, STALE_B), true)
        world.addTarget(A, dependency)
        world.addTarget(B, dependency)
        world.addTarget(B, onlyB)
        world.link(A, changed, dependency, dormant = false)
        world.link(B, changed, dependency, dormant = true)
    }

    private fun isolation(subject: PreviewSubject) = with(subject) {
        populate()
        val delta = update(inA)
        val a = values(ask(A, delta), "preview unter A", expectedA, FACTOR_A)
        val b = values(ask(B, update(inB)), "preview unter B", expectedB, FACTOR_B)
        oracle(a.effort in 1..BUDGET && b.effort in 1..BUDGET) { "Vorschauaufwand A=${a.effort}, B=${b.effort}" }
        references(delta)
        boundaries(delta, a.effort)
        invalidBindings(delta)
    }

    private fun withDependency(delta: PlannedChange, target: UUID): PlannedChange {
        val relation = RelationRef(PreviewContract.DEPENDENCY, changed, target)
        return delta.copy(relations = listOf(PlannedRelationChange(relation, null, RelationState(false))))
    }

    private fun PreviewSubject.references(delta: PlannedChange) {
        val withAnotherDependency = PreviewedValue(
            ref(changed), pair(INPUT * FACTOR_B + 1, NEW_INPUT * FACTOR_B + 2),
            pair(INPUT * FACTOR_B, NEW_INPUT * FACTOR_B + 1), false,
        )
        val pendingInB = expectedB.single { it.ref.objectId == pending }
        values(
            ask(B, withDependency(update(inB), onlyB)), "preview mit bestehender Referenz in B",
            setOf(withAnotherDependency, pendingInB), FACTOR_B,
        )
        for (missing in listOf(onlyB, unknown)) {
            val result = ask(A, withDependency(delta, missing))
            val stand = PreviewContract.evaluation(FACTOR_A, PreviewContract.SCORE)
            oracle(result is PreviewResult.MissingInput &&
                (result.evaluations.isEmpty() || result.evaluations == listOf(stand))) {
                "preview mit fehlender Referenz liefert $result"
            }
        }
    }

    private fun PreviewSubject.boundaries(delta: PlannedChange, effort: Long) {
        val atLimit = values(
            ask(A, delta, selection.copy(remainingEffort = effort)), "preview genau an der Grenze", expectedA, FACTOR_A,
        )
        oracle(atLimit.effort == effort) { "preview an der Grenze meldet Aufwand ${atLimit.effort}, erwartet $effort" }
        val beyondLimit = ask(A, delta, selection.copy(remainingEffort = effort - 1))
        val scored = listOf(PreviewContract.evaluation(FACTOR_A, PreviewContract.SCORE))
        oracle(beyondLimit == PreviewResult.LimitExceeded(scored)) { "preview über der Grenze liefert $beyondLimit" }
        val empty = ask(A, delta, PreviewSelection(emptySet(), emptySet(), 0))
        oracle(empty == PreviewResult.Values(emptyList(), 0, emptyList())) { "preview ohne Auswahl liefert $empty" }
        world.exceedDuration()
        val timed = ask(A, delta)
        oracle(timed == PreviewResult.TimedOut(scored)) { "Vorschau nach Ablauf der Zeitgrenze liefert $timed" }
    }

    private fun PreviewSubject.invalidBindings(delta: PlannedChange) = unitOfWork.inTenant(A) { tx ->
        val identifiers = arrayOf(A, B, changed, pending, created, PreviewContract.TYPE)
        accesses.expectScopeRejection("preview mit abweichendem Mandanten", *identifiers) {
            preview.preview(tx, B, update(inB), selection)
        }
        val foreignBefore = delta.copy(objects = listOf(PlannedObjectChange(inB, null, emptyMap())))
        val foreignAfter =
            delta.copy(objects = delta.objects + PlannedObjectChange(null, instance(B, created, 0), emptyMap()))
        for ((phase, malformed) in listOf("Vorherstand" to foreignBefore, "Nachherstand" to foreignAfter)) {
            accesses.expectScopeRejection("preview mit fremdem Objekt im $phase", *identifiers) {
                preview.preview(tx, A, malformed, selection)
            }
        }
    }

    /**
     * `CVP-CT-01`: Die Vorschau unter A liefert score als Einzelwert und scores als `IntegerList` in ihrer Form
     * (SPEC-388 Nr. 1 d)); Werte, Versionen, Aufträge, Ereignisse und Audit bleiben in A und B gleich.
     */
    private fun noWrites(subject: PreviewSubject) = with(subject) {
        populate()
        val pendingInA = contractId(8)
        world.addObject(instance(A, pendingInA, INPUT * FACTOR_A), true)
        val tenants = listOf(A, B)
        tenants.forEach { world.addHistory(it, changed) }
        val before = tenants.associateWith { tenantId ->
            state.snapshot(tenantId).also { requireInventory(tenantId, it) }
        }
        val result = ask(A, update(inA), withList)
        values(result, "preview vor bestätigtem Commit", expectedListA, FACTOR_A)
        for ((tenant, snapshot) in before) {
            val after = state.snapshot(tenant)
            oracle(after.objects == snapshot.objects) { "nach Vorschau sind Werte oder Versionen in $tenant geändert" }
            oracle(after.jobs == snapshot.jobs) { "nach Vorschau sind Aufträge in $tenant geändert" }
            oracle(after.eventDigests == snapshot.eventDigests) { "nach Vorschau sind Ereignisse in $tenant geändert" }
            oracle(after.audit == snapshot.audit) { "nach Vorschau ist Audit in $tenant geändert" }
        }
    }

    private fun requireInventory(tenantId: TenantId, snapshot: PreviewState) {
        if (snapshot.jobs.isEmpty() || snapshot.eventDigests.isEmpty() || snapshot.audit.isEmpty()) {
            throw ContractError("Aufbau CVP-CT-01: Aufträge, Ereignisse und Audit müssen in $tenantId vorhanden sein")
        }
    }
}
