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
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.Condition
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Ersatz von `ProcessStepPort` mit vorgegebenen Antworten und Aufrufjournal (SPEC-454 Nr. 12). Er antwortet, wie das
 * Framework es nach Nr. 3 tut: Ein Aufruf, dessen Schritt nicht fällig ist (die Wartezeit eines `WAIT` läuft und kein
 * `wake` kam), ist `WAIT` ohne Wirkung, und eine beendete Ausführung ist `DONE` (Nr. 3 a) und b)); ein Aufruf, der
 * einen laufenden Schritt trifft, wartet auf dessen Ende und wird dann so beurteilt. Jeder andere Aufruf ist ein
 * Schritt: Je Instanz bestimmt eine Antwortfolge, was der Schritt mit der laufenden Nummer (ab 1) liefert; sie darf
 * werfen. Ohne Folge lautet die Antwort `DONE`. Doppelte und gleichzeitige Aufrufe verschieben die Folge also nicht.
 * `WAIT` ohne `delay` ist sofort fällig: Es gilt die Wartezeit der Engine (Nr. 1). Der Fall meldet jedes `wake` mit
 * [woken], damit der nächste Aufruf fällig ist.
 */
class ScriptedStepPort : ProcessStepPort {
    /** Ein Aufruf: die Ausführung, sein Eintreffen (monotone Uhr, nur für Abstände) und ob er ein Schritt war. */
    data class Call(val execution: ProcessExecutionRef, val atNanos: Long, val step: Boolean)

    /** Die Antwort eines Schritts [advance], die der Ersatz zum Zeitpunkt [atNanos] lieferte. */
    data class Answer(val atNanos: Long, val advance: ProcessAdvance)

    private class State {
        val calls = CopyOnWriteArrayList<Call>()
        val answers = CopyOnWriteArrayList<Answer>()
        val arrivals = AtomicInteger()
        var steps = 0
        var dueAtNanos = 0L
        var woken = true
        var ended = false
        var running = false
        val lock = ReentrantLock()
        val idle: Condition = lock.newCondition()
    }

    private val scripts = ConcurrentHashMap<UUID, (Int) -> ProcessAdvance>()
    private val states = ConcurrentHashMap<UUID, State>()

    /**
     * Wird innerhalb eines Schritts gerufen, bevor die Folge antwortet, mit der Zahl der Aufrufe, die die Instanz bis
     * dahin erreichten: Ein Aufbau, der gleichzeitige Aufrufe erzeugt, hält den Schritt, bis der andere eintraf.
     */
    @Volatile
    var duringStep: (instanceId: UUID, arrivals: Int) -> Unit = { _, _ -> }

    private fun state(instanceId: UUID) = states.computeIfAbsent(instanceId) { State() }

    fun script(instanceId: UUID, answer: (stepNumber: Int) -> ProcessAdvance) {
        scripts[instanceId] = answer
    }

    /** Meldet ein `wake` der Instanz: Der nächste Aufruf ist fällig, auch vor dem Ende einer Wartezeit. */
    fun woken(instanceId: UUID) = state(instanceId).let { it.lock.withLock { it.woken = true } }

    fun calls(instanceId: UUID): List<Call> = state(instanceId).calls.toList()

    /** Zahl der Aufrufe, die eintrafen, auch derer, die noch auf das Ende eines Schritts warten. */
    fun arrivals(instanceId: UUID): Int = state(instanceId).arrivals.get()

    /** Die Antworten der Schritte in ihrer Reihenfolge. */
    fun answers(instanceId: UUID): List<Answer> = state(instanceId).answers.toList()

    /** Zahl der Aufrufe, die ein Schritt waren. */
    fun steps(instanceId: UUID): Int = calls(instanceId).count { it.step }

    /** Wahr, wenn ein Schritt `DONE` lieferte. */
    fun ended(instanceId: UUID): Boolean = state(instanceId).let { it.lock.withLock { it.ended } }

    /** Der Ausgang eines Aufrufs vor der Folge: [early] ohne Wirkung, sonst die Nummer des Schritts. */
    private class Claim(val stepNumber: Int, val early: ProcessAdvance?)

    private fun claim(state: State, execution: ProcessExecutionRef): Claim = state.lock.withLock {
        val arrival = System.nanoTime()
        state.arrivals.incrementAndGet()
        while (state.running) state.idle.await()
        val now = System.nanoTime()
        if (state.ended || !(state.woken || now >= state.dueAtNanos)) {
            state.calls.add(Call(execution, arrival, step = false))
            val answer = if (state.ended) ProcessAdvance(ProcessNext.DONE) else notDue(state.dueAtNanos - now)
            return Claim(0, answer)
        }
        state.calls.add(Call(execution, arrival, step = true))
        state.woken = false
        state.running = true
        state.steps++
        Claim(state.steps, null)
    }

    override fun advance(execution: ProcessExecutionRef): ProcessAdvance {
        val state = state(execution.instanceId)
        val claim = claim(state, execution)
        claim.early?.let { return it }
        val answer = try {
            duringStep(execution.instanceId, state.arrivals.get())
            scripts[execution.instanceId]?.invoke(claim.stepNumber) ?: ProcessAdvance(ProcessNext.DONE)
        } catch (failure: Exception) {
            release(state) { it.dueAtNanos = System.nanoTime() }
            throw failure
        }
        release(state) { settle(it, answer) }
        return answer
    }

    private fun release(state: State, update: (State) -> Unit) = state.lock.withLock {
        update(state)
        state.running = false
        state.idle.signalAll()
    }

    private fun settle(state: State, answer: ProcessAdvance) {
        val now = System.nanoTime()
        state.answers.add(Answer(now, answer))
        when (answer.next) {
            ProcessNext.DONE -> state.ended = true
            ProcessNext.CONTINUE -> state.dueAtNanos = now
            ProcessNext.WAIT -> state.dueAtNanos = now + (answer.delay?.toNanos() ?: 0L)
        }
    }

    /** `WAIT` mit der Restzeit, auf ganze Millisekunden aufgerundet (Nr. 1: Auflösung einer Millisekunde). */
    private fun notDue(remainingNanos: Long) =
        ProcessAdvance(ProcessNext.WAIT, Duration.ofMillis(maxOf(1L, Math.ceilDiv(remainingNanos, NANOS_PER_MILLI))))

    private companion object {
        const val NANOS_PER_MILLI = 1_000_000L
    }
}

/** Mittel des Aufrufers hinter dem Prozess-Adapter (SPEC-454 Nr. 12). */
interface ProcessEngineFixture {
    /** Startet Engine und Worker neu; was die Engine dauerhaft angenommen hat, bleibt (PRC-CT-04). */
    fun restart()

    /** Macht die Engine erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/**
 * Aufbau der Fälle von `ProcessExecution`: der Adapter, dessen Worker den Ersatz ruft, und die Engine dahinter.
 * [onClose] beendet Worker und Engine nach dem Fall.
 */
class ProcessExecutionSubject(
    val execution: ProcessExecution,
    val engine: ProcessEngineFixture,
    val timing: ContractTiming = ContractTiming(),
    private val onClose: () -> Unit = {},
) : AutoCloseable {
    override fun close() = onClose()
}

/** Fälle des Ports `ProcessExecution` (`portId` [PORT_ID]) nach SPEC-454 Nr. 12 (`PRC-CT`). */
object ProcessExecutionContract {
    const val PORT_ID = "process-execution"

    /** Zahl gescheiterter Aufrufe von PRC-CT-03: mindestens 25 in Folge (SPEC-454 Nr. 12 a)). */
    const val MANY_FAILURES = 25

    private class Rig(val steps: ScriptedStepPort, val subject: ProcessExecutionSubject) : AutoCloseable {
        val timing get() = subject.timing
        val execution get() = subject.execution

        fun newRef() = ProcessExecutionRef(ContractTenants.A, UUID.randomUUID(), "contract-correlation")

        fun calls(ref: ProcessExecutionRef) = steps.calls(ref.instanceId)

        fun answers(ref: ProcessExecutionRef, answer: (Int) -> ProcessAdvance) = steps.script(ref.instanceId, answer)

        /** `wake` des Aufrufers; der Ersatz erfährt es, damit der nächste Aufruf fällig ist. */
        fun wake(ref: ProcessExecutionRef) {
            steps.woken(ref.instanceId)
            execution.wake(ref)
        }

        fun awaitSteps(ref: ProcessExecutionRef, count: Int, what: String) = oracle(
            awaitCount(timing, count) { steps.steps(ref.instanceId) },
        ) { "$what: nach ${steps.steps(ref.instanceId)} von $count erwarteten Schritten bleibt der nächste Aufruf aus" }

        fun awaitEnded(ref: ProcessExecutionRef, what: String) = oracle(
            awaitTrue(timing) { steps.ended(ref.instanceId) },
        ) { "$what: advance wird nicht innerhalb der Frist ${timing.deadline} bis zu DONE aufgerufen" }

        /** Beobachtet zweimal [ContractTiming.waitWindow] lang; liefert die Zahl der Aufrufe nach jedem Fenster. */
        fun quiescentCalls(vararg refs: ProcessExecutionRef): Pair<List<Int>, List<Int>> {
            settle(timing)
            val first = refs.map { calls(it).size }
            settle(timing)
            return first to refs.map { calls(it).size }
        }

        /** Die Aufrufe ab der Antwort [answer], in der Reihenfolge ihres Eintreffens. */
        fun callsSince(ref: ProcessExecutionRef, answer: ScriptedStepPort.Answer) =
            calls(ref).filter { it.atNanos >= answer.atNanos }

        override fun close() = subject.close()
    }

    /**
     * Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau, dessen Worker
     * `advance` des übergebenen Ersatzes ruft. Der Aufrufer stellt die Wartezeit der Engine auf höchstens 100 ms
     * (SPEC-454 Nr. 12 a)).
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
        rig.wake(once)
        rig.wake(twice)
        rig.wake(twice)
        rig.awaitEnded(once, "wake einmal")
        rig.awaitEnded(twice, "wake doppelt")
        val (settled, later) = rig.quiescentCalls(once, twice)
        oracle(settled == later) { "nach DONE ruft die Engine advance weiter auf: $settled, dann $later" }
    }

    /**
     * Drei Teile (SPEC-454 Nr. 12 b) und c)): `WAIT` mit `delay`: der nächste Aufruf kommt frühestens `delay` nach der
     * Antwort; `wake` während des Wartens: sofort; `WAIT` ohne `delay` und ohne `wake`: Aufruf nach der Wartezeit der
     * Engine.
     */
    private fun waitDelaysAndWakeSkipsTheDelay(rig: Rig) {
        val delay = rig.timing.waitWindow.multipliedBy(2)
        val waits = rig.newRef()
        rig.answers(waits, waitOnceFor(delay))
        rig.wake(waits)
        rig.awaitEnded(waits, "WAIT mit delay")
        val answered = rig.steps.answers(waits.instanceId).first()
        val next = rig.callsSince(waits, answered).minOfOrNull { it.atNanos }
        oracle(next != null) { "WAIT mit delay: kein Aufruf nach der Antwort" }
        val gap = Duration.ofNanos(next!! - answered.atNanos)
        oracle(gap >= delay) { "der nächste Aufruf kommt $gap nach der Antwort WAIT, vor delay $delay" }

        val woken = rig.newRef()
        val long = rig.timing.deadline.multipliedBy(LONG_DELAY_FACTOR)
        rig.answers(woken, waitOnceFor(long))
        rig.wake(woken)
        oracle(awaitTrue(rig.timing) { rig.steps.answers(woken.instanceId).isNotEmpty() }) {
            "WAIT mit langem delay: advance liefert innerhalb der Frist keine Antwort"
        }
        val longAnswer = rig.steps.answers(woken.instanceId).first()
        settle(rig.timing)
        oracle(rig.callsSince(woken, longAnswer).isEmpty()) {
            "während des Wartens ruft die Engine vor Ablauf von delay auf"
        }
        rig.wake(woken)
        rig.awaitEnded(woken, "wake während des Wartens")

        val open = rig.newRef()
        rig.answers(open) { n ->
            if (n == 1) ProcessAdvance(ProcessNext.WAIT) else ProcessAdvance(ProcessNext.DONE)
        }
        rig.wake(open)
        rig.awaitEnded(open, "WAIT ohne delay und ohne wake")
    }

    /** `advance` wirft viele Male, danach Erfolg: weiter aufgerufen, keine Höchstzahl. */
    private fun failuresAreRetriedWithoutLimit(rig: Rig) {
        val ref = rig.newRef()
        rig.answers(ref) { n ->
            if (n <= MANY_FAILURES) error("Schritt $n nicht ausgeführt") else ProcessAdvance(ProcessNext.DONE)
        }
        rig.wake(ref)
        rig.awaitSteps(ref, MANY_FAILURES + 1, "advance wirft $MANY_FAILURES Mal")
        rig.awaitEnded(ref, "nach $MANY_FAILURES Ausnahmen")
        val (settled, later) = rig.quiescentCalls(ref)
        oracle(settled == later) { "nach dem Erfolg ruft die Engine advance weiter auf: $settled, dann $later" }
    }

    /** Neustart von Engine und Worker während des Wartens: die Ausführung läuft weiter. */
    private fun restartKeepsTheExecution(rig: Rig) {
        val ref = rig.newRef()
        val delay = rig.timing.waitWindow.multipliedBy(2)
        rig.answers(ref, waitOnceFor(delay))
        rig.wake(ref)
        rig.awaitSteps(ref, 1, "erster Aufruf")
        rig.subject.engine.restart()
        rig.awaitEnded(ref, "Aufruf nach dem Neustart")
    }

    /**
     * `cancel` während des Wartens, für eine unbekannte Ausführung, doppelt: kein weiterer Aufruf, Erfolg; eine weitere
     * wartende Ausführung wird danach weiter aufgerufen (SPEC-454 Nr. 12 d)).
     */
    private fun cancelEndsTheExecution(rig: Rig) {
        val delay = rig.timing.waitWindow.multipliedBy(2)
        val ref = rig.newRef()
        val other = rig.newRef()
        listOf(ref, other).forEach { waiting ->
            rig.answers(waiting) { ProcessAdvance(ProcessNext.WAIT, delay) }
            rig.wake(waiting)
            rig.awaitSteps(waiting, 1, "erster Aufruf")
        }
        rig.execution.cancel(ref)
        rig.execution.cancel(ref)
        rig.execution.cancel(rig.newRef())
        settle(rig.timing)
        val canceled = rig.calls(ref).size
        val steps = rig.steps.steps(other.instanceId)
        rig.awaitSteps(other, steps + 1, "weitere Ausführung nach dem cancel einer anderen")
        settle(delay.toMillis() + rig.timing.waitWindow.toMillis())
        oracle(rig.calls(ref).size == canceled) { "nach cancel ruft die Engine advance weiter auf" }
    }

    /** Engine nicht erreichbar bei `wake` und `cancel`: Ausnahme, nie ein stiller Erfolg. */
    private fun unreachableEngineIsAnException(rig: Rig) {
        rig.subject.engine.setReachable(false)
        val ref = rig.newRef()
        expectOutageFailure("wake bei nicht erreichbarer Engine") { rig.execution.wake(ref) }
        expectOutageFailure("cancel bei nicht erreichbarer Engine") { rig.execution.cancel(ref) }
    }

    /** Der erste Schritt wartet [delay], jeder weitere endet mit `DONE`. */
    private fun waitOnceFor(delay: Duration): (Int) -> ProcessAdvance = { n ->
        if (n == 1) ProcessAdvance(ProcessNext.WAIT, delay) else ProcessAdvance(ProcessNext.DONE)
    }

    private const val LONG_DELAY_FACTOR = 20L
}
