package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CommandLedgerTest {
    private val tenant = TenantId("t-ledger")
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(tenant) }
    private val reply = CommandReplay(emptyList(), "{}")
    private val principal = CommandKey(tenant, CommandCaller.Principal("issuer", "principal"), "ObjectCommandPort.update", "one")
    private val process = CommandKey(tenant, CommandCaller.Process(UUID(0, 1)), "ProcessCommands.execute", "one")
    private var now = Instant.EPOCH
    private val records = mutableMapOf<CommandKey, CommandRecord>()
    private val ledger = DefaultCommandLedger(object : CommandStore {
        override fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey) = records[key]

        override fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord) {
            records[record.key] = record
        }

        override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
            records.keys.removeAll { it.tenantId == tenantId && it.caller == caller }
        }

        override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = error("nicht gebraucht")
        override fun purge(tx: Transaction, tenantId: TenantId, createdUntil: Instant, limit: Int): Int = error("nicht gebraucht")
        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }, { now })

    /**
     * @spec SPEC-443 Nr. 3 und Nr. 7
     * @spec SPEC-444
     */
    @Test
    fun `Principal gilt an der Grenze und verwendet die aufgezeichnete MAC-Schluesselkennung`() {
        ledger.record(tx, principal, CommandDigest("first", "retired"), reply, emptyList())
        now = Instant.EPOCH.plus(Duration.ofDays(7))
        val observedKeys = mutableListOf<String?>()
        assertEquals(reply, ledger.lookup(tx, principal) { key ->
            observedKeys += key
            "first"
        })
        assertEquals(listOf("retired"), observedKeys)
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
            ledger.lookup(tx, principal) { "different" }
        }.code)
        records[principal] = records.getValue(principal).copy(digest = null, macKeyId = null)
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> {
            ledger.lookup(tx, principal) { error("entfernter Digest kann nicht verglichen werden") }
        }.code)
        now = now.plusNanos(1)
        assertNull(ledger.lookup(tx, principal) { error("abgelaufene Aufzeichnung ist neu") })
    }

    /** @spec SPEC-443 Nr. 6 */
    @Test
    fun `Prozess gilt bis zum Abschluss ohne Inhaltsvergleich und laesst Principal unberuehrt`() {
        ledger.record(tx, process, null, reply, emptyList())
        ledger.record(tx, principal, CommandDigest("first"), reply, emptyList())
        now = Instant.EPOCH.plus(Duration.ofDays(30))
        assertEquals(reply, ledger.lookup(tx, process) { error("Prozess hat keinen Digest") })
        ledger.removeByCaller(tx, tenant, process.caller)
        assertNull(ledger.lookup(tx, process))
        assertEquals(setOf(principal), records.keys)
    }
}
