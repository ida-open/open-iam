package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Eine Sperre des Mandanten während einer Übernahme zählt nicht als Versuch (F2). Jeder Fall übernimmt den Schritt zu
 * [ProcessWorld.START] mit einer Lease von 30 Sekunden und führt ihn nicht aus; der Übernehmende ist abgestürzt.
 */
internal class ProcessTenantLockTest {
    private val ended = mutableListOf<TenantId>()
    private val world = ProcessWorld(listOf(End()))

    /** Gespeicherte Versuche der Instanz bei jeder Auswertung ihres Schritts. */
    private val attempts = mutableListOf<Long>()

    private enum class Step(val json: String) {
        EVALUATE_RULE("""{"stepId":"check","type":"EVALUATE_RULE","ruleId":"gesehen"}"""),
        END_ASSIGNMENT(
            """{"stepId":"revoke","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT","fields":{
               "identityId":{"op":"attr","source":"resource","name":"${'$'}id"}}}""",
        ),
    }

    /** Wege der nächsten Übernahme. */
    private enum class Path { RUN_DUE, ADVANCE }

    private fun tenant(name: String, step: Step, maxAttempts: Int = 1) = world.tenant(name, """
        {"formatVersion":"1","packageId":"sperre","version":"1","schemaRefs":["identity"],
         "rules":[{"ruleId":"gesehen","typeId":"identity",
           "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
         "processes":[{"id":"sperre",
           "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
           "retryPolicy":{"maxAttempts":"$maxAttempts"},"timeoutPolicy":{"stepTimeoutSeconds":"30"},
           "steps":[${step.json}]}]}
    """.trimIndent())

    /** Ändert den Mandantensatz wie das Sperren und Aufheben nach SPEC-301 Nr. 1 f). */
    private fun change(tenant: TenantId, state: TenantState, locks: (List<TenantLock>) -> List<TenantLock>) =
        world.satz.unit.execute(TransactionScope.Installation) { tx ->
            val stored = checkNotNull(world.satz.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
            val changed = stored.copy(
                state = state, since = world.clock.now(), version = stored.version + 1, locks = locks(stored.locks),
            )
            check(world.satz.tenants.update(tx, changed, stored.version))
        }

    private fun suspend(tenant: TenantId, at: Duration) {
        world.offset = at
        change(tenant, TenantState.SUSPENDED) { it + TenantLock(world.clock.now()) }
    }

    private fun resume(tenant: TenantId, at: Duration) {
        world.offset = at
        change(tenant, TenantState.ACTIVE) { it.dropLast(1) + it.last().copy(until = world.clock.now()) }
    }

    private fun suspended(tenant: TenantId, from: Duration, until: Duration) {
        suspend(tenant, from)
        resume(tenant, until)
    }

    /** Übernimmt den Schritt zu [ProcessWorld.START]. */
    private fun claimed(tenant: TenantId): ProcessExecutionRef {
        val kernel = world.kernel()
        val ref = world.startWaiting(kernel, tenant)
        assertEquals(1L, kernel.claim(tenant).single().stepAttempts)
        return ref
    }

    /** Die nächste Übernahme samt Schritt zum Zeitpunkt [at] über [path]. */
    private fun next(ref: ProcessExecutionRef, path: Path, at: Duration) {
        world.offset = at
        world.beforeEvaluation = { _ -> attempts += number(ref.tenantId, "step_attempts") }
        when (path) {
            Path.RUN_DUE -> world.kernel().runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(ref.tenantId))
            Path.ADVANCE -> assertEquals(ProcessNext.DONE, world.kernel().advance(ref).next)
        }
    }

    private fun number(tenant: TenantId, column: String) =
        (world.instances(tenant).single().fields.getValue(column) as TypedValue.Integer).value

    private fun status(tenant: TenantId) = world.field(world.instances(tenant).single(), "status")

    private fun eachCase(check: (Step, Path) -> Unit) {
        for (step in Step.entries) for (path in Path.entries) {
            attempts.clear()
            ended.clear()
            world.offset = Duration.ZERO
            world.beforeEvaluation = {}
            check(step, path)
        }
    }

    /**
     * Sperre nach der Übernahme, aufgehoben vor oder nach Ablauf der Lease; `maxAttempts` ist 1. Der Schritt läuft nach
     * Ablauf der Lease einmal mit einem Versuch und wirkt. Die Fälle umfassen die Sperre im Zeitpunkt der Übernahme und
     * eine Millisekunde vor `leaseUntil`.
     *
     * @spec SPEC-454 Nr. 3 c) Übernahme nach einer Sperre des Mandanten
     * @spec SPEC-301 Nr. 1 f) locks bei der Übernahme eines Prozessschritts
     */
    @Test
    fun `eine Sperre während der Lease kostet den letzten Versuch nicht`() {
        val locks = listOf(
            Duration.ofSeconds(5) to Duration.ofSeconds(10), Duration.ofSeconds(5) to Duration.ofSeconds(90),
            Duration.ZERO to Duration.ofSeconds(1), LEASE.minusMillis(1) to Duration.ofSeconds(40),
        )
        for ((index, lock) in locks.withIndex()) eachCase { step, path ->
            val tenant = tenant("w$index-${step.ordinal}-${path.ordinal}", step)
            val ref = claimed(tenant)
            suspended(tenant, lock.first, lock.second)
            next(ref, path, maxOf(LEASE, lock.second))
            assertEquals("COMPLETED", status(tenant), "$step $path $lock")
            assertEquals(setOf(1L), attempts.toSet(), "$step $path $lock")
            assertEquals(if (step == Step.END_ASSIGNMENT) listOf(tenant) else emptyList(), ended)
            assertEquals(2L, number(tenant, "lease_version"))
        }
    }

    /**
     * Gegenlauf: Ohne Sperre, nach einer, die vor der Übernahme begann und endete, und nach einer, die mit oder nach
     * `leaseUntil` begann, zählt die abgelaufene Übernahme. `maxAttempts` ist 1, die Instanz endet ohne Entzug.
     *
     * @spec SPEC-454 Nr. 3 c) Absturz zählt als gescheiterter Versuch
     */
    @Test
    fun `eine Sperre außerhalb der Lease lässt den Absturz zählen`() {
        eachCase { step, path ->
            val tenant = tenant("ohne-${step.ordinal}-${path.ordinal}", step)
            val before = tenant("vorher-${step.ordinal}-${path.ordinal}", step)
            suspended(before, Duration.ofSeconds(-20), Duration.ofSeconds(-10))
            world.offset = Duration.ZERO
            val after = tenant("nachher-${step.ordinal}-${path.ordinal}", step)
            val refs = listOf(tenant, before, after).map { claimed(it) }
            suspended(after, LEASE, LEASE.plusSeconds(5))
            for (ref in refs) {
                next(ref, path, LEASE.plusSeconds(5))
                assertEquals("FAILED", status(ref.tenantId), "$step $path ${ref.tenantId}")
            }
            assertEquals(emptyList<TenantId>(), ended)
        }
    }

    /**
     * Der erste Durchlauf endet ohne Versuch und lässt `step_deferrals` 1. Eine Übernahme, die während einer Sperre
     * abläuft, zählt nicht und lässt den Wert; eine ohne Sperre abgelaufene zählt und setzt ihn auf 0.
     *
     * @spec SPEC-124 stepDeferrals nach einem gezählten Versuch
     */
    @Test
    fun `eine nicht gezählte Übernahme erhält die Zahl der Wiederholungen ohne Versuch`() {
        for (locked in listOf(true, false)) {
            world.offset = Duration.ZERO
            val tenant = tenant("wiederholung-$locked", Step.EVALUATE_RULE, maxAttempts = 3)
            val kernel = world.kernel()
            world.startWaiting(kernel, tenant)
            world.evaluationFailure = BlfException(ErrorCode.POLICY_UNAVAILABLE)
            kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant))
            world.evaluationFailure = null
            assertEquals(0L to 1L, number(tenant, "step_attempts") to number(tenant, "step_deferrals"))

            val second = Duration.ofMinutes(10)
            world.offset = second
            kernel.claim(tenant).single()
            if (locked) suspended(tenant, second.plusSeconds(1), second.plusSeconds(2))
            world.offset = second.plus(LEASE)
            val taken = kernel.claim(tenant).single()
            assertEquals(if (locked) 1L to 1L else 2L to 0L, taken.stepAttempts to taken.stepDeferrals)
            assertEquals(taken.stepAttempts to taken.stepDeferrals,
                number(tenant, "step_attempts") to number(tenant, "step_deferrals"))
        }
    }

    /** Entzug als Double: Er vermerkt den Mandanten, wenn der Schritt ihn anwendet. */
    private inner class End : ProcessCandidateCommandHandler {
        override val commandType = "END_ASSIGNMENT"
        override val fields = listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true))

        override fun execute(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
        ): CommandResult = error("unter der Standwahl nicht erwartet")

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand = Prepared(context.tenantId)

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            ended += (prepared as Prepared).tenantId
            return CommandResult(CommandResult.Outcome.APPLIED)
        }
    }

    private class Prepared(val tenantId: TenantId) : PreparedProcessCommand {
        override val outcome = CommandResult.Outcome.APPLIED
    }

    private companion object {
        val LEASE: Duration = Duration.ofSeconds(30)
    }
}
