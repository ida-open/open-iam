package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ProcessAdvance
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Ersatz von `ProcessStepPort` mit vorgegebenen Antworten und Aufrufjournal (SPEC-454 Nr. 12): Je Instanz bestimmt
 * eine Antwortfolge, was der Aufruf mit der laufenden Nummer (ab 1) liefert; sie darf werfen. Ohne Folge lautet die
 * Antwort `DONE`.
 */
class ScriptedStepPort : ProcessStepPort {
    /** Ein Aufruf: die Ausführung und der Zeitpunkt in Millisekunden (monotone Uhr, nur für Abstände). */
    data class Call(val execution: ProcessExecutionRef, val atMillis: Long)

    private val answers = ConcurrentHashMap<UUID, (Int) -> ProcessAdvance>()
    private val journal = ConcurrentHashMap<UUID, CopyOnWriteArrayList<Call>>()

    fun script(instanceId: UUID, answer: (callNumber: Int) -> ProcessAdvance) {
        answers[instanceId] = answer
    }

    fun calls(instanceId: UUID): List<Call> = journal[instanceId]?.toList().orEmpty()

    override fun advance(execution: ProcessExecutionRef): ProcessAdvance {
        val calls = journal.computeIfAbsent(execution.instanceId) { CopyOnWriteArrayList() }
        val number = synchronized(calls) { calls.add(Call(execution, nowMillis())); calls.size }
        return answers[execution.instanceId]?.invoke(number) ?: ProcessAdvance(ProcessNext.DONE)
    }
}

/** Mittel des Aufrufers hinter dem Prozess-Adapter (SPEC-454 Nr. 12). */
interface ProcessEngineFixture {
    /** Startet Engine und Worker neu; was die Engine dauerhaft angenommen hat, bleibt (PRC-CT-04). */
    fun restart()

    /** Macht die Engine erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/** Aufbau der Fälle von `ProcessExecution`: der Adapter, dessen Worker den Ersatz ruft, und die Engine dahinter. */
class ProcessExecutionSubject(
    val execution: ProcessExecution,
    val engine: ProcessEngineFixture,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `ProcessExecution` (`portId` [PORT_ID]) nach SPEC-454 Nr. 12 (`PRC-CT`). */
object ProcessExecutionContract {
    const val PORT_ID = "process-execution"

    /** Zahl gescheiterter Aufrufe von PRC-CT-03: `viele Male` nennt die Spezifikation ohne Zahl. */
    const val MANY_FAILURES = 25

    private class Rig(val steps: ScriptedStepPort, val subject: ProcessExecutionSubject) {
        val timing get() = subject.timing
        val execution get() = subject.execution

        fun newRef() = ProcessExecutionRef(ContractTenants.A, UUID.randomUUID(), "contract-correlation")

        fun calls(ref: ProcessExecutionRef) = steps.calls(ref.instanceId)

        fun answers(ref: ProcessExecutionRef, answer: (Int) -> ProcessAdvance) = steps.script(ref.instanceId, answer)

        fun awaitCalls(ref: ProcessExecutionRef, count: Int, what: String) = oracle(
            awaitCount(timing, count) { calls(ref).size },
        ) { "$what: nach ${calls(ref).size} von $count erwarteten Aufrufen von advance bleibt der nächste aus" }
    }

    /**
     * Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau, dessen Worker
     * `advance` des übergebenen Ersatzes ruft.
     */
    fun run(adapterId: String, factory: (ProcessStepPort) -> ProcessExecutionSubject): ContractReport =
        runCases(PORT_ID, adapterId, { ScriptedStepPort().let { Rig(it, factory(it)) } }, cases)

    private val cases = listOf(
        ContractCase("PRC-CT-01", ::wakeCallsAdvanceUntilDone),
        ContractCase("PRC-CT-02", ::waitDelaysAndWakeSkipsTheDelay),
        ContractCase("PRC-CT-03", ::failuresAreRetriedWithoutLimit),
        ContractCase("PRC-CT-04", ::restartKeepsTheExecution),
        ContractCase("PRC-CT-05", ::cancelEndsTheExecution),
        ContractCase("PRC-CT-06", ::unreachableEngineIsAnException),
    )

    /** `wake` einmal und doppelt: `advance` wird aufgerufen; nach `DONE` kein weiterer Aufruf. */
    private fun wakeCallsAdvanceUntilDone(rig: Rig) {
        val once = rig.newRef()
        val twice = rig.newRef()
        rig.execution.wake(once)
        rig.execution.wake(twice)
        rig.execution.wake(twice)
        rig.awaitCalls(once, 1, "wake einmal")
        rig.awaitCalls(twice, 1, "wake doppelt")
        settle(rig.timing)
        val counts = listOf(once, twice).map { rig.calls(it).size }
        settle(rig.timing)
        val later = listOf(once, twice).map { rig.calls(it).size }
        oracle(counts == later) { "nach DONE ruft die Engine advance weiter auf: $counts, dann $later" }
    }

    /** `WAIT` mit `delay`: der nächste Aufruf nach Ablauf; ein zweiter Fall mit `wake` während des Wartens: sofort. */
    private fun waitDelaysAndWakeSkipsTheDelay(rig: Rig) {
        val delay = rig.timing.waitWindow.multipliedBy(2)
        val waits = rig.newRef()
        rig.answers(waits, waitOnceFor(delay))
        rig.execution.wake(waits)
        rig.awaitCalls(waits, 2, "WAIT mit delay")
        val (first, second) = rig.calls(waits)
        val gap = second.atMillis - first.atMillis
        oracle(gap >= delay.toMillis()) { "der zweite Aufruf kommt $gap ms nach dem ersten, vor delay $delay" }

        val woken = rig.newRef()
        val long = rig.timing.deadline.multipliedBy(LONG_DELAY_FACTOR)
        rig.answers(woken, waitOnceFor(long))
        rig.execution.wake(woken)
        rig.awaitCalls(woken, 1, "WAIT mit langem delay")
        settle(rig.timing)
        oracle(rig.calls(woken).size == 1) { "während des Wartens ruft die Engine advance vor Ablauf von delay auf" }
        rig.execution.wake(woken)
        rig.awaitCalls(woken, 2, "wake während des Wartens")
    }

    /** `advance` wirft viele Male, danach Erfolg: weiter aufgerufen, keine Höchstzahl. */
    private fun failuresAreRetriedWithoutLimit(rig: Rig) {
        val ref = rig.newRef()
        rig.answers(ref) { n ->
            if (n <= MANY_FAILURES) error("Schritt $n nicht ausgeführt") else ProcessAdvance(ProcessNext.DONE)
        }
        rig.execution.wake(ref)
        rig.awaitCalls(ref, MANY_FAILURES + 1, "advance wirft $MANY_FAILURES Mal")
        settle(rig.timing)
        oracle(rig.calls(ref).size == MANY_FAILURES + 1) { "nach dem Erfolg ruft die Engine advance weiter auf" }
    }

    /** Neustart von Engine und Worker während des Wartens: die Ausführung läuft weiter. */
    private fun restartKeepsTheExecution(rig: Rig) {
        val ref = rig.newRef()
        val delay = rig.timing.waitWindow.multipliedBy(2)
        rig.answers(ref, waitOnceFor(delay))
        rig.execution.wake(ref)
        rig.awaitCalls(ref, 1, "erster Aufruf")
        rig.subject.engine.restart()
        rig.awaitCalls(ref, 2, "Aufruf nach dem Neustart")
    }

    /** `cancel` während des Wartens, für eine unbekannte Ausführung, doppelt: kein weiterer Aufruf, Erfolg. */
    private fun cancelEndsTheExecution(rig: Rig) {
        val ref = rig.newRef()
        val delay = rig.timing.waitWindow.multipliedBy(2)
        rig.answers(ref) { ProcessAdvance(ProcessNext.WAIT, delay) }
        rig.execution.wake(ref)
        rig.awaitCalls(ref, 1, "erster Aufruf")
        rig.execution.cancel(ref)
        rig.execution.cancel(ref)
        settle(delay.toMillis() + rig.timing.waitWindow.toMillis())
        oracle(rig.calls(ref).size == 1) { "nach cancel ruft die Engine advance weiter auf" }
        rig.execution.cancel(rig.newRef())
    }

    /** Engine nicht erreichbar bei `wake` und `cancel`: Ausnahme, nie ein stiller Erfolg. */
    private fun unreachableEngineIsAnException(rig: Rig) {
        rig.subject.engine.setReachable(false)
        val ref = rig.newRef()
        refuses("wake") { rig.execution.wake(ref) }
        refuses("cancel") { rig.execution.cancel(ref) }
    }

    private fun refuses(operation: String, call: () -> Unit) {
        oracle(runCatching(call).isFailure) { "$operation bei nicht erreichbarer Engine gelingt ohne Ausnahme" }
    }

    /** Der erste Aufruf wartet [delay], jeder weitere endet mit `DONE`. */
    private fun waitOnceFor(delay: Duration): (Int) -> ProcessAdvance = { n ->
        if (n == 1) ProcessAdvance(ProcessNext.WAIT, delay) else ProcessAdvance(ProcessNext.DONE)
    }

    private const val LONG_DELAY_FACTOR = 20L
}
