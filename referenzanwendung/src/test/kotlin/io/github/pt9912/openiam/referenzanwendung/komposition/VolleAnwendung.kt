package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessInstanceQueryPort
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.security.adapter.driving.PseudonymizationRunWorker
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultPseudonymizationRuns
import java.time.Duration

/**
 * Die [Basiskomposition] als [Aufbau]: dieselben Teile unter denselben Schlüsseln wie im [Ausschnitt] und dazu die Teile,
 * die noch keinen eigenen Baustein haben. Entfällt mit der letzten Fixture, die die volle Anwendung startet.
 */
class VolleAnwendung(private val app: Basiskomposition) : Aufbau {
    private val teile = Teile().apply {
        add(DATENHALTUNG) { Datenports(app.unitOfWork, app.tenants, app.auditChain) }
        add(REGELKATALOG) { Katalogports(app.allowlistPort, app.rules, app.schemaQueries) }
        add(OBJEKTE) {
            Objektports(
                app.commands, app.queries, app.relations, app.pseudonymVault, app.ruleActivation, app.recalculationCatchup,
                app.recalculation, app.dependencies, app.selection, app.runtime, app::worker,
            )
        }
        add(PROZESSE) {
            Prozessports(app.processes, app.processSteps, app.processQueries, app.eventProcessing, app.objectCommands())
        }
        add(PSEUDONYME) {
            Pseudonymports(
                app.reidentification, app.pseudonymizationRuns, app.pseudonymizationWork, app::pseudonymizationWorker,
            )
        }
        add(MESSAGING) { Messagingports(app.calculationIntake) }
    }

    override fun <T : Any> get(teil: Teil<T>): T = teile.get(teil)

    override fun close() = app.close()
}

/** Startet nach dieser Bauart, ohne sie die volle Anwendung aus [voll]. */
fun Bauart?.start(basis: Grundlage, voll: () -> Basiskomposition): Aufbau = this?.start(basis) ?: VolleAnwendung(voll())

val PROZESSE = Teil("Prozesse", Prozessports::class.java)
val PSEUDONYME = Teil("Pseudonyme", Pseudonymports::class.java)
val MESSAGING = Teil("Messaging", Messagingports::class.java)

class Prozessports(
    val processes: ProcessKernel,
    val steps: ProcessStepPort,
    val queries: ProcessInstanceQueryPort,
    val eventProcessing: BackgroundWorkPort,
    val objectCommands: List<ProcessCommandHandler>,
)

/** Ohne Schlüsselverwaltung fehlen [work] und der Worker. */
class Pseudonymports(
    val reidentification: ReidentificationPort,
    val runs: DefaultPseudonymizationRuns,
    val work: BackgroundWorkPort?,
    val worker: (Duration) -> PseudonymizationRunWorker?,
)

/** Ohne Broker fehlt [calculationIntake]. */
class Messagingports(val calculationIntake: MessageIntakePort?)

val Aufbau.processes get() = this[PROZESSE].processes
val Aufbau.processSteps get() = this[PROZESSE].steps
val Aufbau.processQueries get() = this[PROZESSE].queries
val Aufbau.eventProcessing get() = this[PROZESSE].eventProcessing
val Aufbau.reidentification get() = this[PSEUDONYME].reidentification
val Aufbau.pseudonymizationRuns get() = this[PSEUDONYME].runs
val Aufbau.pseudonymizationWork get() = this[PSEUDONYME].work
val Aufbau.calculationIntake get() = this[MESSAGING].calculationIntake

fun Aufbau.pseudonymizationWorker(idleWait: Duration = Duration.ofSeconds(1)) = this[PSEUDONYME].worker(idleWait)

fun Aufbau.boundProcessCommand(type: String) = this[PROZESSE].objectCommands.single { it.commandType == type }

fun Aufbau.boundUpdateCommand() = boundProcessCommand("UPDATE_OBJECT")
