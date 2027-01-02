package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.engine.AttributeSelection
import io.github.pt9912.openiam.blf.engine.DependencyAnalysis
import io.github.pt9912.openiam.blf.engine.EngineInitializationPorts
import io.github.pt9912.openiam.blf.engine.ObjectMutationModelSource
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.referenzanwendung.komposition.Mutationsbeitraege
import io.github.pt9912.openiam.referenzanwendung.komposition.Objektbeitraege
import io.github.pt9912.openiam.referenzanwendung.komposition.Objekte
import io.github.pt9912.openiam.referenzanwendung.komposition.Objekteinstellungen
import io.github.pt9912.openiam.referenzanwendung.komposition.Referenzwerte
import java.time.Duration

val OBJEKTE = Teil("Objekte", Objektports::class.java)

/** Ports des Teils Objekte. [worker] legt einen Worker der Neuberechnung an; gestartet wird er vom Aufrufer. */
class Objektports(
    val commands: ObjectCommandPort,
    val queries: ObjectQueryPort,
    val relations: RelationStore,
    val pseudonymVault: PseudonymVault,
    val ruleActivation: RuleActivationWork,
    val recalculationCatchup: BackgroundWorkPort,
    val recalculation: RecalculationRunner,
    val dependencies: DependencyAnalysis,
    val selection: AttributeSelection,
    val runtime: RuntimeBinding,
    val worker: (Int, Duration) -> RecalculationWorker,
)

val Aufbau.commands get() = this[OBJEKTE].commands
val Aufbau.queries get() = this[OBJEKTE].queries
val Aufbau.relations get() = this[OBJEKTE].relations
val Aufbau.pseudonymVault get() = this[OBJEKTE].pseudonymVault
val Aufbau.ruleActivation get() = this[OBJEKTE].ruleActivation
val Aufbau.recalculationCatchup get() = this[OBJEKTE].recalculationCatchup
val Aufbau.recalculation get() = this[OBJEKTE].recalculation
val Aufbau.dependencies get() = this[OBJEKTE].dependencies
val Aufbau.selection get() = this[OBJEKTE].selection
val Aufbau.runtime get() = this[OBJEKTE].runtime

fun Aufbau.worker(
    threads: Int = RecalculationWorker.RECALCULATION_WORKER_THREADS,
    idleWait: Duration = RecalculationWorker.RECALCULATION_IDLE_WAIT,
): RecalculationWorker = this[OBJEKTE].worker(threads, idleWait)

/** Startet Datenhaltung, Regelkatalog und Objekte nach [basis]. */
fun objektausschnitt(basis: Grundlage, teil: Objektteil = Objektteil()): Ausschnitt = Ausschnitt(basis, teil).start()

/**
 * Objekte und Regeln im [Ausschnitt]. [participants] sind die Teilnehmer der Änderung, [contribute] gibt allen Beiträgen
 * Werte. Der Bau reserviert [runtime], der Start veröffentlicht die Laufzeit daran. Formen pseudonymisierter Werte
 * bildet der Ausschnitt nicht.
 */
class Objektteil internal constructor(
    private val claimSize: Int,
    private val groupSize: Int,
    private val runtime: RuntimeBinding,
    private val contribute: (Ausschnittkern) -> Objektbeitraege,
) : Ausschnittteil() {
    private val publish = runtime.reserve()
    internal lateinit var objekte: Objekte
        private set

    constructor(
        participants: List<MutationParticipant> = emptyList(),
        claimSize: Int = RecalculationRunner.RECALCULATION_CLAIM_SIZE,
        groupSize: Int = RuleActivationWork.DEFAULT_GROUP_SIZE,
        runtime: RuntimeBinding = RuntimeBinding(),
    ) : this(claimSize, groupSize, runtime, {
        Objektbeitraege(mutation = { Mutationsbeitraege(participants) })
    })

    override fun build(kern: Ausschnittkern, teile: Teile) {
        val basis = kern.basis
        val registry = basis.registry ?: LEGACY
        val settings = Objekteinstellungen(
            basis.clock, limits = basis.limits, observability = basis.observability, claimSize = claimSize,
            groupSize = groupSize, pseudonymKeys = basis.pseudonymKeys,
        )
        val sources = PolicyQuellen(
            PostgresPolicyDataSource(registry.snapshots).takeIf {
                EngineInitializationPorts(registry.snapshots, basis.tenantModel).policyDataRequired
            }, basis.pseudonymKeys, modelPolicyBound = false,
        ) { error("Der Ausschnitt führt keine ruhenden Beziehungen") }
        objekte = Objekte(
            kern.data, kern.speicher, kern.jobs, kern.katalog, kern.authorization, registry, settings, kern.workers,
            sources.evaluation, kern.model?.let { ObjectMutationModelSource(it::mutationModel) }, contribute(kern),
        )
        teile.add(OBJEKTE) {
            Objektports(
                objekte.commands, objekte.queries, kern.speicher.relations, kern.speicher.vault, objekte.ruleActivation,
                objekte.catchup, objekte.recalculation, objekte.dependencies, objekte.selection, runtime, objekte::worker,
            )
        }
    }

    override fun started() = publish(objekte.runtime)

    private companion object {
        val LEGACY = Referenzwerte.registry()
    }
}
