package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryClock
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryMarkArchive
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.identity.RecordDurableMarkLedger
import io.github.pt9912.openiam.iam.provisioning.AccountExemptionArchiveReplay
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

/** Der gebundene Provisionierungsarchivstart hält tatsächlichen Vermerkbestand und ursprüngliche Handelndenangabe. */
class AccountExemptionArchiveStartTest {
    private val now = Instant.parse("2026-02-01T10:00:00Z")
    private val tenant = TenantId("werk-exemption-a")
    private val other = TenantId("werk-exemption-b")
    private val scope = TransactionScope.Tenant(tenant)
    private val workDatabase = MemoryDatabase()
    private val work = MemoryUnitOfWork(workDatabase)
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val tenants = MemoryTenantRegistry(null)
    private val ledger = RecordDurableMarkLedger(records)
    private val archive = MemoryMarkArchive(null)
    private val logs = MemoryAuditLog(workDatabase)
    private val clock = MemoryClock(null).apply { setSource(now) }.clock
    private val replay = AccountExemptionArchiveReplay(work, archive, records, ledger, tenants, MemoryCounterStore(null),
        ChainedAuditWriter(logs, "werk-exemptions", clock), clock, null)
    private val past = now.minusSeconds(1)
    private val future = now.plusSeconds(60)
    private val mac = "a".repeat(64)
    private val principal = ActorRecord("https://idp.example", "werk-neutral")
    private val original = CauseSet.of(setOf(CauseOrigin.INVENTORY), setOf(principal))
    private val originalJson = RecordValue.Json(CanonicalJson.write(mapOf("issuer" to principal.issuer, "principalId" to principal.principalId)))

    /** @spec SPEC-364 Nr. 6 und 7 · SPEC-362 Nr. 5 und 6 · ursprüngliche Angabe, Ablauf, CLEAR und Mandant. */
    @Test
    fun `Wiederanwendung behält die belegte Angabe und setzt allein archivierte Ausnehmungen wahrheitsgemäß`() {
        work.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, now))
            tenants.insert(tx, Tenant(other, TenantState.ACTIVE, 1, now))
        }
        val active = UUID(0, 1)
        val expired = UUID(0, 2)
        val preserved = UUID(0, 3)
        val cleared = UUID(0, 4)
        work.execute(scope) { tx ->
            records.insert(tx, tenant, TABLE, Record(mapOf("exemption_id" to RecordValue.Uuid(preserved),
                "target_id" to TypedValue.Text("werk-ziel"), "account_mac" to TypedValue.Text(mac),
                "key_id" to TypedValue.Text("probe-key"), "external_id" to TypedValue.Text("neutral-konto"),
                "justification" to TypedValue.Text("Werkstatt"), "until" to RecordValue.DateTime(past),
                "state" to TypedValue.Text("ACTIVE"), "exempted_by" to originalJson,
                "causes" to TypedValue.Text(CauseSetCodec.write(original)), "version" to TypedValue.Integer(1))))
        }
        archive.append(set(tenant, active, future))
        archive.append(set(tenant, expired, past))
        archive.append(set(tenant, preserved, past))
        archive.append(set(tenant, cleared, future))
        archive.append(MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, cleared.toString(), MarkOp.CLEAR, null, now))
        archive.append(set(other, active, future))

        replay.apply(tenant)

        val missing = checkNotNull(saved(tenant, active))
        assertEquals(TypedValue.Text("ACTIVE"), missing.fields["state"])
        assertNull(missing.fields["exempted_by"])
        assertNull(missing.fields["external_id"])
        assertNull(missing.fields["justification"])
        assertEquals(CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true),
            CauseSetCodec.read((missing.fields.getValue("causes") as TypedValue.Text).value))
        assertEquals(TypedValue.Text("ENDED"), saved(tenant, expired)?.fields?.get("state"))
        assertNull(saved(tenant, expired)?.fields?.get("exempted_by"))
        assertEquals(TypedValue.Text("ENDED"), saved(tenant, preserved)?.fields?.get("state"))
        assertEquals(originalJson, saved(tenant, preserved)?.fields?.get("exempted_by"))
        assertNull(saved(tenant, preserved)?.fields?.get("justification"))
        assertNull(saved(tenant, cleared))
        assertNull(saved(other, active))
        work.execute(scope) { tx ->
            listOf(expired, preserved, cleared).forEach { id ->
                assertTrue(ledger.closed(tx, tenant, MarkCategory.ACCOUNT_EXEMPTION, id.toString()))
            }
        }
        val events = logs.reader.chain(scope).map { it.event.draft }
        assertEquals(4, events.count { it.action == "CAUSES_UNKNOWN" })
        assertEquals(3, events.count { it.action == "INVENTORY_ACTION" })
        assertTrue(events.all { it.actor == Actor("system", "bootstrap") })
        assertTrue(events.groupBy { it.objectRef.id }.values.all { entries -> entries.map { it.correlationId }.toSet().size == 1 })
        replay.apply(tenant)
        assertEquals(events, logs.reader.chain(scope).map { it.event.draft })
    }

    private fun saved(tenantId: TenantId, id: UUID): Record? = work.execute(TransactionScope.Tenant(tenantId)) { tx ->
        records.get(tx, tenantId, TABLE, listOf(RecordValue.Uuid(id)), LockMode.NONE)
    }

    private fun set(tenantId: TenantId, id: UUID, until: Instant) = MarkEntry(tenantId, MarkCategory.ACCOUNT_EXEMPTION,
        id.toString(), MarkOp.SET, CanonicalJson.write(mapOf("targetId" to "werk-ziel", "keyId" to "probe-key",
            "accountMac" to mac, "until" to until.toString())), now)

    private companion object {
        const val TABLE = "iam_account_exemption"
    }
}
