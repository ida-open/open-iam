package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ArchivePage
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryMarkArchive
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der Start wendet archivierte Quellenvermerke auf den Fachbestand an, je Eintrag mit eigenem Nachweis. */
class SourceMarkArchiveReplayTest {
    private val now = Instant.parse("2099-12-13T08:00:00Z")
    private val tenant = TenantId("werk-a")
    private val other = TenantId("werk-b")
    private val identity = UUID(0, 1)
    private val block = UUID(0, 2)
    private val holdback = UUID(0, 3)
    private val source = UUID(0, 4)
    private val memory = MemoryUnitOfWork(MemoryDatabase())
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val tenants = MemoryTenantRegistry(null)
    private val events = mutableListOf<AuditEventDraft>()
    private val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            this@SourceMarkArchiveReplayTest.events += events
        }
    }
    private val archive = MemoryMarkArchive(null)

    private fun replay(work: UnitOfWork = memory, archive: DurableMarkArchive = this.archive) =
        SourceMarkArchiveReplay(work, archive, records, MemoryStandCauseStore(), tenants, MemoryCounterStore(null), audit,
            Clock { now }, null)

    private fun open(vararg states: Pair<TenantId, TenantState>) = memory.execute(TransactionScope.Installation) { tx ->
        for ((id, state) in states) tenants.insert(tx, Tenant(id, state, 1, now))
    }

    private fun blockSet(tenantId: TenantId = tenant) = MarkEntry(tenantId, MarkCategory.SOURCE_BLOCK, block.toString(),
        MarkOp.SET, CanonicalJson.write(mapOf("kind" to "UNLINKED", "sourceId" to source.toString(),
            "identityId" to identity.toString(), "keyId" to "probe-key", "mac" to "a".repeat(64))), now)

    private fun holdbackSet() = MarkEntry(tenant, MarkCategory.SOURCE_HOLDBACK, holdback.toString(), MarkOp.SET,
        CanonicalJson.write(mapOf("objectId" to identity.toString(), "name" to "department",
            "runId" to UUID(0, 7).toString(), "beneficiaryPersonIds" to listOf(UUID(0, 5).toString()))), now)

    private fun link(tenantId: TenantId) = memory.execute(TransactionScope.Tenant(tenantId)) { tx ->
        records.insert(tx, tenantId, "iam_source_link", Record(mapOf("source_id" to RecordValue.Uuid(source),
            "identity_id" to RecordValue.Uuid(identity), "link_id" to RecordValue.Uuid(block),
            "key_id" to TypedValue.Text("probe-key"), "correlation_mac" to TypedValue.Text("a".repeat(64)),
            "version" to TypedValue.Integer(1))))
    }

    private fun stored(tenantId: TenantId, table: String, vararg key: UUID) =
        memory.execute(TransactionScope.Tenant(tenantId)) { tx ->
            records.get(tx, tenantId, table, key.map { RecordValue.Uuid(it) }, LockMode.NONE)
        }

    private fun rejected(code: ErrorCode, run: () -> Unit) =
        assertEquals(code, assertThrows<InitializationFailed> { run() }.code)

    /**
     * Sperrvermerk und Zurückhaltung wirken allein im Mandanten des Eintrags. Je Eintrag tragen die Ereignisse eine
     * gemeinsame Korrelation; eine Wiederholung ändert nichts und schreibt kein Ereignis.
     *
     * @spec SPEC-362 Nr. 5 und 6 · Wirkung, Nachweis und Mandant der Wiederanwendung
     */
    @Test
    fun `Archivierte Quellenvermerke wirken einmal und allein im eigenen Mandanten`() {
        open(tenant to TenantState.ACTIVE, other to TenantState.ACTIVE)
        link(tenant)
        link(other)
        archive.append(blockSet())
        archive.append(holdbackSet())

        replay().apply(tenant)

        assertEquals(TypedValue.Text("UNLINKED"), stored(tenant, "iam_source_block", block)?.fields?.get("kind"))
        assertNotNull(stored(tenant, "iam_source_holdback", holdback))
        assertNull(stored(other, "iam_source_block", block))
        assertEquals(listOf(0L, 1L), listOf(tenant, other).map { id ->
            memory.execute(TransactionScope.Tenant(id)) { tx ->
                records.pages(tx, id, "iam_source_link", null, emptyList()).count().toLong()
            }
        })
        assertEquals(listOf("SOURCE_LINK_CHANGE", "CAUSES_UNKNOWN", "SOURCE_LINK_CHANGE", "CAUSES_UNKNOWN"),
            events.map { it.action })
        assertTrue(events.all { it.actor == Actor("system", "bootstrap") && it.tenantId == tenant })
        assertTrue(events.all { it.objectRef == ObjectRef("OBJECT", "identity", identity.toString(), null) })
        assertEquals(listOf(1, 1), events.chunked(2).map { pair -> pair.map { it.correlationId }.toSet().size })
        assertEquals(2, events.map { it.correlationId }.toSet().size)

        replay().apply(tenant)
        assertEquals(4, events.size)
    }

    /**
     * Ein `CLEAR` nimmt den Vermerk dauerhaft zurück. Ohne Fachdatensatz nennt sein Ereignis den Mandanten.
     *
     * @spec SPEC-362 Nr. 5 und 6 · CLEAR mit und ohne vorhandenen Fachdatensatz
     */
    @Test
    fun `Ein archiviertes Ende hält den Vermerk auch ohne Fachdatensatz dauerhaft beendet`() {
        open(tenant to TenantState.ACTIVE)
        archive.append(blockSet().copy(op = MarkOp.CLEAR, payload = null))
        archive.append(holdbackSet())
        replay().apply(tenant)
        archive.append(holdbackSet().copy(op = MarkOp.CLEAR, payload = null))
        archive.append(blockSet())
        events.clear()

        replay().apply(tenant)

        assertNull(stored(tenant, "iam_source_block", block))
        assertNull(stored(tenant, "iam_source_holdback", holdback))
        assertEquals(listOf(ObjectRef("OBJECT", "identity", identity.toString(), null)),
            events.map { it.objectRef }.distinct())
        events.clear()
        archive.append(blockSet().copy(markId = UUID(0, 9).toString(), op = MarkOp.CLEAR, payload = null))
        replay().apply(tenant)
        assertEquals(listOf("CAUSES_UNKNOWN" to ObjectRef("TENANT", null, tenant.value, null)),
            events.map { it.action to it.objectRef })
    }

    /** @spec SPEC-362 Nr. 6 · Ein gelöschter und ein unbekannter Mandant erhalten keine Wirkung. */
    @Test
    fun `Für einen gelöschten oder unbekannten Mandanten wirkt kein Vermerk`() {
        open(tenant to TenantState.DELETED)
        archive.append(blockSet())
        archive.append(blockSet(other))

        replay().apply(tenant)
        replay().apply(other)

        assertNull(stored(tenant, "iam_source_block", block))
        assertNull(stored(other, "iam_source_block", block))
        assertEquals(emptyList<AuditEventDraft>(), events)
    }

    /** @spec SPEC-362 Nr. 6 · Eine unlesbare, fremde oder kreisende Ablage beendet den Start ohne Wirkung. */
    @Test
    fun `Eine unzuverlässige Ablage beendet die Wiederanwendung mit ARCHIVE_UNAVAILABLE`() {
        open(tenant to TenantState.ACTIVE, other to TenantState.ACTIVE)
        fun only(category: MarkCategory, entry: MarkEntry) =
            ArchivePage(if (category == MarkCategory.SOURCE_BLOCK) listOf(entry) else emptyList(), null)
        fun listing(page: (MarkCategory) -> ArchivePage<MarkEntry>) = object : DurableMarkArchive by archive {
            override fun list(tenantId: TenantId, category: MarkCategory, cursor: String?, limit: Int) = page(category)
        }
        listOf(
            listing { error("nicht lesbar") },
            listing { only(it, blockSet(other)) },
            listing { only(it, holdbackSet()) },
            listing { ArchivePage(emptyList(), "immer-dieselbe") },
        ).forEach { unreliable ->
            rejected(ErrorCode.ARCHIVE_UNAVAILABLE) { replay(archive = unreliable).apply(tenant) }
        }
        listOf(tenant, other).forEach { assertNull(stored(it, "iam_source_block", block)) }
        assertNull(stored(tenant, "iam_source_holdback", holdback))
        assertEquals(emptyList<AuditEventDraft>(), events)
    }

    /**
     * Ein Schreibkonflikt wird wiederholt, höchstens fünf Versuche je Eintrag; jeder andere Fehler der Speicherung endet
     * sofort. Der Start scheitert dann mit `PERSISTENCE_UNAVAILABLE`.
     *
     * @spec SPEC-362 Nr. 6 · Ausgang der Speicherung bei der Wiederanwendung
     */
    @Test
    fun `Ein Schreibkonflikt wird begrenzt wiederholt und jeder andere Fehler beendet den Start`() {
        open(tenant to TenantState.ACTIVE)
        archive.append(blockSet())
        class Failing(var failures: Int, val failure: RuntimeException) : UnitOfWork {
            var attempts = 0
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                attempts++
                if (failures-- > 0) throw failure
                return memory.execute(scope, work)
            }
        }
        val conflict = TransactionFailed(TransactionFailed.Kind.CONFLICT)
        listOf(Failing(5, conflict) to 5, Failing(1, TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)) to 1,
            Failing(1, IllegalStateException("defekt")) to 1).forEach { (work, attempts) ->
            rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { replay(work).apply(tenant) }
            assertEquals(attempts, work.attempts)
            assertNull(stored(tenant, "iam_source_block", block))
        }

        val recovering = Failing(4, conflict)
        replay(recovering).apply(tenant)
        assertEquals(5, recovering.attempts)
        assertNotNull(stored(tenant, "iam_source_block", block))
    }
}
