package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.ProcessAdvance
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.memory.MemoryProcessEngine
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Der Kern führt offene Adapteraufrufe und ihre Quittungen über den gebundenen Satzspeicher. */
internal class ProcessDispatchTest {
    private val test = ProcessWorld()
    private val tenant = test.tenant("weckdienst", ProcessWorld.WAITING)
    private val scope = WorkScope.Tenant(tenant)

    /**
     * @spec SPEC-454 Nr. 4
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `wake sieht die festgeschriebene Übernahme und wartet nach Fehler bis zum Backoff`() {
        MemoryProcessEngine({ ProcessAdvance(ProcessNext.DONE) }, null).use { engine ->
            val calls = mutableListOf<ProcessExecutionRef>()
            val committed = mutableListOf<Record>()
            val adapter = object : ProcessExecution by engine {
                override fun wake(execution: ProcessExecutionRef) {
                    calls += execution
                    committed += row()
                    engine.wake(execution)
                }
            }
            val kernel = test.kernel(execution = adapter)
            val ref = test.startWaiting(kernel, tenant)
            assertTrue(calls.isEmpty())
            engine.setReachable(false)
            assertEquals(WorkResult(1, false), dispatch(kernel))
            assertEquals(listOf(ref), calls)
            assertEquals(TypedValue.Integer(1), committed.single().fields["execution_attempts"])
            assertTrue(due(committed.single()) > ProcessWorld.START)

            val afterFailure = row()
            val retryAt = due(afterFailure)
            assertTrue(Duration.between(ProcessWorld.START, retryAt) in Duration.ofMillis(1600)..Duration.ofMillis(2400))
            assertEquals(TypedValue.Text("WAKE"), afterFailure.fields["execution_pending"])
            assertEquals(TypedValue.Integer(0), afterFailure.fields["step_attempts"])
            engine.setReachable(true)
            test.offset = Duration.between(ProcessWorld.START, retryAt).minusMillis(1)
            assertEquals(WorkResult(0, false), dispatch(kernel))
            assertEquals(listOf(ref), calls)
            assertEquals(afterFailure, row())

            test.offset = test.offset.plusMillis(1)
            assertEquals(WorkResult(1, false), dispatch(kernel))
            assertEquals(listOf(ref, ref), calls)
            assertNull(row().fields["execution_pending"])
            assertEquals(TypedValue.Integer(0), row().fields["step_attempts"])
            assertEquals(WorkResult(0, false), dispatch(kernel))
            assertEquals(listOf(ref, ref), calls)
        }
    }

    /** @spec SPEC-454 Nr. 4 */
    @Test
    fun `alte Wake Quittung lässt einen späteren Cancel mit gleicher Versuchszahl offen`() {
        MemoryProcessEngine({ ProcessAdvance(ProcessNext.DONE) }, null).use { engine ->
            lateinit var kernel: ProcessKernel
            val wakeCalls = mutableListOf<ProcessExecutionRef>()
            val cancelCalls = mutableListOf<Pair<ProcessExecutionRef, Record>>()
            var firstWake: Record? = null
            val adapter = object : ProcessExecution by engine {
                override fun wake(execution: ProcessExecutionRef) {
                    wakeCalls += execution
                    if (firstWake == null) {
                        firstWake = row()
                        abort(kernel, execution)
                        engine.setReachable(false)
                        assertEquals(WorkResult(1, false), dispatch(kernel))
                        engine.setReachable(true)
                    }
                    engine.wake(execution)
                }

                override fun cancel(execution: ProcessExecutionRef) {
                    cancelCalls += execution to row()
                    engine.cancel(execution)
                }
            }
            kernel = test.kernel(execution = adapter)
            val ref = test.startWaiting(kernel, tenant)

            assertEquals(WorkResult(1, false), dispatch(kernel))
            assertEquals(listOf(ref), wakeCalls)
            assertEquals(listOf(ref), cancelCalls.map { it.first })
            val failedClaim = cancelCalls.single().second
            val old = requireNotNull(firstWake)
            val pending = row()
            assertEquals("ABORTED", test.field(pending, "status"))
            assertEquals(TypedValue.Text("CANCEL"), failedClaim.fields["execution_pending"])
            assertEquals(TypedValue.Text("CANCEL"), pending.fields["execution_pending"])
            assertEquals(old.fields["execution_attempts"], pending.fields["execution_attempts"])
            assertNotEquals(old.fields["execution_generation"], pending.fields["execution_generation"])
            assertEquals(pending.fields["execution_generation"], failedClaim.fields["execution_generation"])
            test.offset = Duration.between(ProcessWorld.START, due(pending))
            assertEquals(WorkResult(1, false), dispatch(kernel))
            assertEquals(listOf(ref, ref), cancelCalls.map { it.first })
            val retryClaim = cancelCalls.last().second
            assertEquals(TypedValue.Text("CANCEL"), retryClaim.fields["execution_pending"])
            assertEquals(pending.fields["execution_generation"], retryClaim.fields["execution_generation"])
            assertEquals(TypedValue.Integer(2), retryClaim.fields["execution_attempts"])
            assertEquals(listOf(ref), wakeCalls)
            assertNull(row().fields["execution_pending"])
            assertEquals("ABORTED", test.field(row(), "status"))
        }
    }

    /** @spec SPEC-454 Nr. 4 */
    @Test
    fun `frühere Wake Quittung lässt erneuten Versuch derselben Vormerkung offen`() {
        MemoryProcessEngine({ ProcessAdvance(ProcessNext.DONE) }, null).use { engine ->
            lateinit var kernel: ProcessKernel
            val wakeCalls = mutableListOf<ProcessExecutionRef>()
            var firstWake: Record? = null
            val adapter = object : ProcessExecution by engine {
                override fun wake(execution: ProcessExecutionRef) {
                    wakeCalls += execution
                    if (firstWake == null) {
                        val first = row()
                        firstWake = first
                        test.offset = Duration.between(ProcessWorld.START, due(first))
                        engine.setReachable(false)
                        assertEquals(WorkResult(1, false), dispatch(kernel))
                        engine.setReachable(true)
                    }
                    engine.wake(execution)
                }
            }
            kernel = test.kernel(execution = adapter)
            val ref = test.startWaiting(kernel, tenant)

            assertEquals(WorkResult(1, false), dispatch(kernel))
            assertEquals(listOf(ref, ref), wakeCalls)
            val pending = row()
            assertEquals(TypedValue.Text("WAKE"), pending.fields["execution_pending"])
            assertEquals(requireNotNull(firstWake).fields["execution_generation"], pending.fields["execution_generation"])
            assertEquals(TypedValue.Integer(2), pending.fields["execution_attempts"])
            test.offset = Duration.between(ProcessWorld.START, due(pending))
            assertEquals(WorkResult(1, false), dispatch(kernel))
            assertEquals(listOf(ref, ref, ref), wakeCalls)
            assertNull(row().fields["execution_pending"])
        }
    }

    private fun abort(kernel: ProcessKernel, ref: ProcessExecutionRef) {
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val changed = test.satz.records.update(
                tx, tenant, ProcessKernel.TABLE, listOf(RecordValue.Uuid(ref.instanceId)),
                Record(mapOf("status" to TypedValue.Text("RUNNING"))),
                Record(mapOf("status" to TypedValue.Text("ABORTED"))),
            )
            assertTrue(changed)
            kernel.enqueueCancellation(tx, ref)
        }
    }

    private fun dispatch(kernel: ProcessKernel) = kernel.runDue(BackgroundWork.PROCESS_WAKE, scope)

    private fun row() = test.instances(tenant).single()

    private fun due(record: Record) = (record.fields.getValue("execution_retry_at") as RecordValue.DateTime).value
}
