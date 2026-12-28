package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.WorkScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows

/** Störung direkt nach der Mandantenwahl, vor den Zugriffen der jeweiligen Arbeit. */
internal class TenantFailureChecks(
    private val first: TenantId,
    private val last: TenantId,
) : ObservabilityPort {
    override fun startSpan(span: SpanStart): Span = error("nicht erwartet")
    override fun record(name: String, value: Double, attributes: Map<String, String>) = error("nicht erwartet")
    override fun gauge(name: String, read: () -> List<Sample>): Registration = error("nicht erwartet")
    override fun currentTraceContext(): TraceContext? = null

    private val reported = mutableListOf<Map<String, String>>()
    private val counted = mutableListOf<Pair<String, Map<String, String>>>()
    private val seen = mutableSetOf<TenantId>()
    private var broken = first
    private var fault: RuntimeException = IllegalStateException("Fehler ohne Code")

    override fun count(name: String, delta: Long, attributes: Map<String, String>) {
        assertEquals(1L, delta)
        counted += name to attributes
    }

    override fun log(entry: LogEntry) {
        reported += entry.fields
    }

    /** Die Liste wird regulär ermittelt; nur die Operation in der Transaktion des Mandanten scheitert. */
    fun failing(inner: TenantRegistry) = object : TenantRegistry by inner {
        override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
            seen += tenantId
            if (tenantId == broken) throw fault
            return inner.find(tx, tenantId, lock)
        }
    }

    /** Auch ein abgewiesener Stand behält im Signal seinen ursprünglichen Code. */
    fun activationFailure(tenant: TenantId, code: ErrorCode) {
        val work = BackgroundWork.RULE_ACTIVATION.name
        assertEquals(listOf("blf.work.tenant.failed" to mapOf("work" to work, "code" to code.name)), counted)
        val fields = mapOf("operation" to work, "tenant_id" to tenant.value, "code" to code.name)
        assertEquals(listOf(fields), reported)
    }

    /** Erster und letzter Mandant fallen einzeln aus, danach der erste im Einzelaufruf. */
    fun exercise(work: BackgroundWork, port: BackgroundWorkPort) {
        exercise(work) { port }
    }

    fun exercise(work: BackgroundWork, create: () -> BackgroundWorkPort) {
        checkCase(work, create(), WorkScope.AllTenants, null, first, setOf(first, last))
        checkCase(work, create(), WorkScope.AllTenants, ErrorCode.SCHEMA_VALIDATION_FAILED, last, setOf(first, last))
        checkCase(work, create(), WorkScope.Tenant(first), ErrorCode.SCHEMA_VALIDATION_FAILED, first, setOf(first))
    }

    private fun checkCase(
        work: BackgroundWork, port: BackgroundWorkPort, scope: WorkScope, code: ErrorCode?,
        tenant: TenantId, expected: Set<TenantId>,
    ) {
        counted.clear()
        reported.clear()
        seen.clear()
        fault = code?.let { BlfException(it) } ?: IllegalStateException("ohne Code")
        broken = tenant
        val error = assertThrows<BlfException> { port.runDue(work, scope) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
        assertEquals(expected, seen)
        val fields = code?.let { mapOf("code" to it.name) }.orEmpty()
        assertEquals(listOf("blf.work.tenant.failed" to (mapOf("work" to work.name) + fields)), counted)
        assertEquals(listOf(mapOf("operation" to work.name, "tenant_id" to tenant.value) + fields), reported)
    }
}
