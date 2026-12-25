package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/** Die Szenarien von `AllowlistPort` gegen `TenantAllowlist` über den gebundenen Fakes ([SatzWelt]). */
class AllowlistKernelContractTest {
    /**
     * @spec SPEC-299 Nr. 2 b)
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-336 Nr. 2
     * @spec SPEC-336 Nr. 3
     */
    @TestFactory
    fun `Freigabeschluessel gegen den Kern`(): List<DynamicTest> =
        AllowlistScenarios.run("blf-catalog") { AllowlistKernelFixture().let { AllowlistSubject(it, it) } }
            .cases.map { result ->
                DynamicTest.dynamicTest(result.fixtureId) { assertEquals(Verdict.PASS, result.verdict, result.detail) }
            }
}

/** `TenantAllowlist` mit Ständen im Satzspeicher und Ereignissen in der Kette; beides liest die Fixture dort. */
private class AllowlistKernelFixture : AllowlistPort, AllowlistInstallationFixture {
    private val welt = SatzWelt()
    private var ready = true
    private var failNext = false
    private val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            if (failNext && events.any { it.outcome == "EXECUTED" }) {
                failNext = false
                throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            }
            welt.writer.append(tx, scope, events)
        }
    }
    private var port = port(welt.installation)

    init {
        listOf(ContractTenants.A, ContractTenants.B).forEach(welt::tenant)
    }

    private fun port(installationId: String?) =
        TenantAllowlist(welt.unit, welt.records, welt.tenants, audit, welt.clock, installationId) { ready }

    override fun apply(scope: TransactionScope, entries: List<AllowlistEntry>, changedBy: Actor?): AllowlistState =
        port.apply(scope, entries, changedBy)

    override fun setInstallationId(installationId: String?) {
        port = port(installationId)
    }

    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    override fun setTenantState(tenantId: TenantId, state: TenantState) = welt.unit.execute(TransactionScope.Installation) { tx ->
        val stored = checkNotNull(welt.tenants.find(tx, tenantId, LockMode.EXCLUSIVE))
        check(welt.tenants.update(tx, stored.copy(state = state, version = stored.version + 1), stored.version))
    }

    override fun failNextAdoption() {
        failNext = true
    }

    override fun adopted(scope: TransactionScope): List<AllowlistEntry> = welt.unit.execute(scope) { tx ->
        val tenantId = (scope as? TransactionScope.Tenant)?.tenantId
        val table = if (tenantId == null) "blf_installation_allowlist" else "blf_allowlist"
        val newest = welt.records.find(tx, tenantId, table, RecordQuery(descending = true, limit = 1)).records.singleOrNull()
        val entries = (newest?.fields?.getValue("entries") as TypedValue.Text?)?.value ?: "[]"
        (JsonReader.read(entries) as List<*>).map { entry(it as Map<*, *>) }
    }

    private fun entry(fields: Map<*, *>) = AllowlistEntry(
        fields["keyId"] as String,
        KeyAlgorithm.valueOf(fields["algorithm"] as String),
        fields["publicKey"] as String,
        (fields["principal"] as Map<*, *>?)?.let { Actor(it["issuer"] as String, it["principalId"] as String) },
        Instant.parse(fields["validFrom"] as String),
        Instant.parse(fields["validUntil"] as String),
        (fields["revokedAt"] as String?)?.let(Instant::parse),
    )

    override fun changes(scope: TransactionScope): List<AllowlistChange> =
        welt.records(scope).map { it.event.draft }.filter { it.action == "ALLOWLIST_CHANGE" }.map { draft ->
            val change = draft.allowlistChange
            AllowlistChange(
                draft.outcome, draft.actor, checkNotNull(draft.objectRef.id), checkNotNull(draft.objectRef.version),
                change?.addedKeyIds.orEmpty().toSet(), change?.removedKeyIds.orEmpty().toSet(),
                change?.changedKeyIds.orEmpty().toSet(),
            )
        }
}
