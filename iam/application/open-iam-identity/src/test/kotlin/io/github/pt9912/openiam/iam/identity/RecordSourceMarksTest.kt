package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.api.SourceBlockKind
import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceLinks
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class RecordSourceMarksTest {
    private val work = MemoryUnitOfWork(MemoryDatabase())
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val stands = MemoryStandCauseStore()
    private val objects = MemoryObjectStore(null, standCauses = stands)
    private val createdBy = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://example.invalid", "fixture")))
    private val ledger = RecordDurableMarkLedger(records)
    private val tenant = TenantId("werkstatt-a")
    private val scope = TransactionScope.Tenant(tenant)
    private val identity = UUID(0, 1)
    private val linkId = UUID(0, 2)
    private val source = UUID(0, 3)
    private val holdId = UUID(0, 4)
    private val firstPerson = UUID(0, 5)
    private val secondPerson = UUID(0, 6)
    private val clock = Instant.EPOCH
    private val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
    private val links = RecordSourceLinks(records, stands)
    private val marks = RecordSourceMarks(records, links, ledger)

    /** @spec SPEC-362 Nr. 5 und 6 · DELETED gewinnt und CLEAR hält den Vermerk dauerhaft beendet. */
    @Test
    fun `Wiederanwendung erhält Sperrvermerkpräzedenz und beendet die gebundene Verknüpfung`() {
        val first = block(SourceBlockKind.UNLINKED).entry(tenant, clock)
        val deleted = block(SourceBlockKind.DELETED).entry(tenant, clock.plusSeconds(1))
        work.execute(scope) { tx ->
            addLink(tx)
            assertEquals(createdBy, stands.read(tx, tenant, StandKey.Link(identity)))
            assertTrue(marks.apply(tx, tenant, first, causes))
            assertNull(links.lock(tx, tenant, identity))
            assertTrue(marks.apply(tx, tenant, deleted, causes))
            assertFalse(marks.apply(tx, tenant, first, causes))
            assertEquals(SourceBlockKind.DELETED, storedBlock(tx)?.kind)
            assertTrue(marks.apply(tx, tenant, first.copy(op = MarkOp.CLEAR, payload = null), causes))
            assertFalse(marks.apply(tx, tenant, deleted, causes))
            assertNull(storedBlock(tx))
            assertTrue(ledger.closed(tx, tenant, MarkCategory.SOURCE_BLOCK, linkId.toString()))
            assertEquals(0L, ledger.pendingCount(tx, tenant))
        }
        work.execute(scope) { tx ->
            assertFalse(marks.apply(tx, tenant, deleted, causes))
            assertNull(storedBlock(tx))
            assertEquals(CauseSet.of(createdBy.origins + causes.origins, createdBy.actors, unknown = true),
                stands.read(tx, tenant, StandKey.Link(identity)))
        }
    }

    /** @spec SPEC-362 Nr. 5 und 6 · Wiederholte SET vereinen zurückgehaltene Personen; CLEAR gewinnt. */
    @Test
    fun `Zurückhaltung vereint begünstigte Personen und endet dauerhaft`() {
        val first = holdback(setOf(firstPerson))
        val second = holdback(setOf(secondPerson))
        work.execute(scope) { tx ->
            assertTrue(marks.apply(tx, tenant, first, causes))
            assertTrue(marks.apply(tx, tenant, second, causes))
            assertFalse(marks.apply(tx, tenant, first, causes))
            assertEquals(setOf(firstPerson, secondPerson), storedHoldback(tx)?.beneficiaries)
            assertEquals(2L, storedHoldback(tx)?.version)
            assertTrue(marks.apply(tx, tenant, first.copy(op = MarkOp.CLEAR, payload = null), causes))
            assertFalse(marks.apply(tx, tenant, second, causes))
            assertNull(storedHoldback(tx))
            assertEquals(0L, ledger.pendingCount(tx, tenant))
        }
    }

    /** @spec SPEC-362 Nr. 4 b) und 5 · Löschung hält Sperrvermerk und CLEAR in der Anlass-Transaktion. */
    @Test
    fun `Gelöschte Identität verliert Verknüpfung und Zurückhaltung mit ausstehendem Archivbestand`() {
        work.execute(scope) { tx ->
            addLink(tx)
            assertEquals(createdBy, stands.read(tx, tenant, StandKey.Link(identity)))
            assertTrue(marks.apply(tx, tenant, holdback(setOf(firstPerson)), causes))
            assertEquals(2, marks.deleteIdentity(tx, tenant, identity, causes, clock))
            assertNull(links.lock(tx, tenant, identity))
            assertEquals(SourceBlockKind.DELETED, storedBlock(tx)?.kind)
            assertNull(storedHoldback(tx))
            assertTrue(ledger.closed(tx, tenant, MarkCategory.SOURCE_HOLDBACK, holdId.toString()))
            assertEquals(2L, ledger.pendingCount(tx, tenant))
            val pending = ledger.pending(tx, tenant, 2)
            assertEquals(setOf(MarkCategory.SOURCE_BLOCK, MarkCategory.SOURCE_HOLDBACK), pending.map { it.category }.toSet())
            assertEquals(setOf(MarkOp.SET, MarkOp.CLEAR), pending.map { it.op }.toSet())
        }
    }

    private fun block(kind: SourceBlockKind) = SourceBlockRecord(linkId, kind, source, identity,
        "fixture-key", "fixture-search-value", clock)

    private fun holdback(people: Set<UUID>) = MarkEntry(tenant, MarkCategory.SOURCE_HOLDBACK, holdId.toString(), MarkOp.SET,
        CanonicalJson.write(mapOf("objectId" to identity.toString(), "name" to "department", "runId" to UUID(0, 7).toString(),
            "beneficiaryPersonIds" to people.map(UUID::toString).sorted())), clock)

    private fun addLink(tx: Transaction) {
        objects.insert(tx, tenant, ObjectInstance(tenant, identity, "identity", "", 1, emptyMap()),
            causes = mapOf("\$id" to createdBy))
        records.insert(tx, tenant, "iam_source_link", Record(mapOf("source_id" to RecordValue.Uuid(source),
            "identity_id" to RecordValue.Uuid(identity), "link_id" to RecordValue.Uuid(linkId),
            "key_id" to TypedValue.Text("fixture-key"), "correlation_mac" to TypedValue.Text("fixture-search-value"),
            "version" to TypedValue.Integer(1))))
    }

    private fun storedBlock(tx: Transaction) = records.get(tx, tenant, "iam_source_block", listOf(RecordValue.Uuid(linkId)),
        LockMode.NONE)?.let(SourceBlockRecord::read)

    private fun storedHoldback(tx: Transaction) = records.get(tx, tenant, "iam_source_holdback", listOf(RecordValue.Uuid(holdId)),
        LockMode.NONE)?.let(SourceHoldbackRecord::read)
}
