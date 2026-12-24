package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Duration
import java.util.UUID
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals

/**
 * Eine Instanz über [ProcessWorld], deren erster Schritt `entzug` mit [command] beendet oder löscht und deren zweiter
 * `danach` eine Rolle zuweist. [failPrepare] und [failApply] nennen je Aufruf, womit der Entzug scheitert; die Uhr
 * springt mit [run] auf die Fälligkeit. Der Jitter ist [jitter].
 */
internal class ProcessDeferralWorld(
    command: String = "END_ASSIGNMENT",
    maxAttempts: Int = 2,
    transactionAttempts: Int = ProcessKernel.TRANSACTION_MAX_ATTEMPTS,
    private val jitter: Double = 0.0,
    observability: ((MemoryObservability) -> ObservabilityPort?) = { it },
) {
    var failPrepare: () -> RuntimeException? = { null }
    var failApply: () -> RuntimeException? = { null }

    /** `commandId` jeder Vorbereitung des Entzugs. */
    val prepared = mutableListOf<String>()

    /** `commandId` jeder Wirkung des Entzugs. */
    val applied = mutableListOf<String>()

    /** Läuft einmal nach der nächsten zurückgerollten Transaktion. */
    var afterRollback: (() -> Unit)? = null

    /** Damit endet die nächste Transaktion, ohne zu laufen. */
    var unavailable: TransactionFailed? = null

    private val field = if (command == "END_ASSIGNMENT") "assignmentId" else "relationId"
    private val revoke = object : ProcessCandidateCommandHandler {
        override val commandType = command
        override val fields = listOf(FieldDeclaration(field, AttributeType.UUID, required = true))

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            prepared += context.commandId
            failPrepare()?.let { throw it }
            return Prepared(context.commandId)
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            failApply()?.let { throw it }
            applied += (prepared as Prepared).commandId
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>) =
            error("der Entzug folgt der Standwahl")
    }

    private class Prepared(val commandId: String) : PreparedProcessCommand {
        override val outcome = CommandResult.Outcome.APPLIED
    }

    val world = ProcessWorld(listOf(revoke), mapOf("entzug" to field))
    private val signals = MemoryObservability(null)
    private val work = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            unavailable.also { unavailable = null }?.let { throw it }
            return try {
                world.satz.unit.execute(scope, work)
            } catch (failed: RuntimeException) {
                afterRollback.also { afterRollback = null }?.invoke()
                throw failed
            }
        }
    }
    val tenant = world.tenant("ohne-versuch", paket(command, maxAttempts))
    val kernel = world.kernel(
        work, random = object : Random() {
            override fun nextBits(bitCount: Int) = 0

            override fun nextDouble(from: Double, until: Double) = jitter
        }, transactionAttempts = transactionAttempts, observability = observability(signals),
    )
    val instance: ProcessExecutionRef = world.startWaiting(kernel, tenant)

    /** Führt den fälligen Schritt aus, nennt den Zustand danach und stellt die Uhr auf die Fälligkeit. */
    fun run(): State {
        val advanced = kernel.advance(instance)
        val state = state()
        state.wait?.let {
            assertEquals(ProcessNext.WAIT to it, advanced.next to advanced.delay)
            world.offset += it
        }
        return state
    }

    /** Zustand der Instanz; `wait` ist die Zeit bis zur Fälligkeit und fehlt nach dem Ende und bei sofortiger. */
    fun state(): State = world.instances(tenant).single().let { row ->
        fun number(name: String) = (row.fields.getValue(name) as TypedValue.Integer).value
        val due = (row.fields.getValue("next_run_at") as RecordValue.DateTime).value
        val status = world.field(row, "status")
        State(
            world.field(row, "current_step"), status, number("step_attempts"), number("step_deferrals"),
            Duration.between(world.clock.now(), due).takeIf { status == "RUNNING" && it > Duration.ZERO },
        )
    }

    /** Aktiviert einen Stand, der die Definition abbricht. */
    fun abortDefinition() =
        world.activate(tenant, paket("END_ASSIGNMENT", 2, "2", aborted = true), Actor("test", "abbruch"))

    /** Sperrt den Mandanten. */
    fun suspendTenant() = world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
        val current = checkNotNull(world.satz.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
        val suspended = current.copy(state = TenantState.SUSPENDED, version = current.version + 1)
        check(world.satz.tenants.update(tx, suspended, current.version))
    }

    /** Die gemeldeten Signale in ihrer Reihenfolge. */
    fun signals(): List<ReceivedSignal> {
        signals.export()
        return signals.received()
    }

    data class State(val step: String, val status: String, val attempts: Long, val deferrals: Long, val wait: Duration?)

    companion object {
        fun paket(command: String, maxAttempts: Int, version: String = "1", aborted: Boolean = false): String {
            val field = if (command == "END_ASSIGNMENT") "assignmentId" else "relationId"
            val id = """{"op":"attr","source":"resource","name":"${'$'}id"}"""
            val process = """{"id":"entziehen","retryPolicy":{"maxAttempts":"$maxAttempts"},
                "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
                "steps":[{"stepId":"entzug","type":"APPLY_COMMAND","commandType":"$command","fields":{"$field":$id}},
                  {"stepId":"danach","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE",
                   "fields":{"identityId":$id}}]}"""
            return """{"formatVersion":"1","packageId":"entzug","version":"$version","schemaRefs":["identity"],
                "rules":[{"ruleId":"observe","typeId":"identity",
                  "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
                "processes":[${if (aborted) "" else process}],
                "processAborts":[${if (aborted) """{"definitionId":"entziehen"}""" else ""}]}"""
        }
    }
}
