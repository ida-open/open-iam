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
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.api.SourceBlockKind
import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceLinks
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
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
    private val other = TenantId("werkstatt-b")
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
            assertEquals(createdBy, stands.read(tx, tenant, StandKey.Link(identity), null))
            assertEquals(MarkEffect.Kind.UNLINKED, marks.apply(tx, tenant, first, causes).kind)
            assertNull(links.lock(tx, tenant, identity))
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, deleted, causes).kind)
            assertEquals(MarkEffect.Kind.NONE, marks.apply(tx, tenant, first, causes).kind)
            assertEquals(SourceBlockKind.DELETED, storedBlock(tx)?.kind)
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, first.copy(op = MarkOp.CLEAR, payload = null), causes).kind)
            assertEquals(MarkEffect.Kind.NONE, marks.apply(tx, tenant, deleted, causes).kind)
            assertNull(storedBlock(tx))
            assertTrue(ledger.closed(tx, tenant, MarkCategory.SOURCE_BLOCK, linkId.toString()))
            assertEquals(0L, ledger.pendingCount(tx, tenant))
        }
        work.execute(scope) { tx ->
            assertEquals(MarkEffect.Kind.NONE, marks.apply(tx, tenant, deleted, causes).kind)
            assertNull(storedBlock(tx))
            assertEquals(CauseSet.of(createdBy.origins + causes.origins, createdBy.actors, unknown = true),
                stands.read(tx, tenant, StandKey.Link(identity), null))
        }
    }

    /** @spec SPEC-362 Nr. 5 und 6 · Wiederholte SET vereinen zurückgehaltene Personen; CLEAR gewinnt. */
    @Test
    fun `Zurückhaltung vereint begünstigte Personen und endet dauerhaft`() {
        val first = holdback(setOf(firstPerson))
        val second = holdback(setOf(secondPerson))
        work.execute(scope) { tx ->
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, first, causes).kind)
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, second, causes).kind)
            assertEquals(MarkEffect.Kind.NONE, marks.apply(tx, tenant, first, causes).kind)
            assertEquals(setOf(firstPerson, secondPerson), storedHoldback(tx)?.beneficiaries)
            assertEquals(2L, storedHoldback(tx)?.version)
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, first.copy(op = MarkOp.CLEAR, payload = null), causes).kind)
            assertEquals(MarkEffect.Kind.NONE, marks.apply(tx, tenant, second, causes).kind)
            assertNull(storedHoldback(tx))
            assertEquals(0L, ledger.pendingCount(tx, tenant))
        }
    }

    /** @spec SPEC-362 Nr. 4 b) und 5 · Löschung hält Sperrvermerk und CLEAR in der Anlass-Transaktion. */
    @Test
    fun `Gelöschte Identität verliert Verknüpfung und Zurückhaltung mit ausstehendem Archivbestand`() {
        work.execute(scope) { tx ->
            addLink(tx)
            assertEquals(createdBy, stands.read(tx, tenant, StandKey.Link(identity), null))
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, holdback(setOf(firstPerson)), causes).kind)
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

    /**
     * Ein Vermerk mit fortgeschriebenem Suchwert ändert den vorhandenen allein verschärfend; dessen Suchform bleibt.
     *
     * @spec SPEC-362 Nr. 2, 4 b) und 6
     */
    @Test
    fun `Ein Suchwert unter anderem Schlüssel widerspricht dem vorhandenen Vermerk nicht`() {
        val rotated = block(SourceBlockKind.UNLINKED, "next-key", OTHER_MAC)
        work.execute(scope) { tx ->
            addLink(tx)
            assertEquals(1, marks.deleteIdentity(tx, tenant, identity, causes, clock))
            assertEquals(MarkEffect.Kind.NONE, marks.apply(tx, tenant, rotated.entry(tenant, clock), causes).kind)
            assertEquals(block(SourceBlockKind.DELETED), storedBlock(tx))
        }
        work.execute(TransactionScope.Tenant(other)) { tx ->
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, other, rotated.entry(other, clock), causes).kind)
            assertEquals(MarkEffect.Kind.CHANGED,
                marks.apply(tx, other, block(SourceBlockKind.DELETED).entry(other, clock), causes).kind)
            assertEquals(rotated.copy(kind = SourceBlockKind.DELETED), storedBlock(tx, other))
        }
        work.execute(scope) { tx ->
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, create("fixture-key", MAC, firstPerson), causes).kind)
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, create("next-key", OTHER_MAC, secondPerson), causes).kind)
            val stored = storedHoldback(tx)
            assertEquals(setOf(firstPerson, secondPerson), stored?.beneficiaries)
            assertEquals("fixture-key" to MAC, stored?.keyId to stored?.correlationMac)
        }
    }

    /** @spec SPEC-362 Nr. 6 · Ein Widerspruch in Bezug oder Suchwert desselben Schlüssels ändert nichts. */
    @Test
    fun `Ein widersprechender Vermerk wird abgewiesen`() {
        val stored = block(SourceBlockKind.UNLINKED)
        val contradicting = listOf(stored.copy(mac = OTHER_MAC), stored.copy(source = UUID(1, 1)),
            stored.copy(identity = UUID(1, 2)), stored.copy(keyId = "next-key", identity = UUID(1, 2)))
        work.execute(scope) { tx ->
            marks.apply(tx, tenant, stored.entry(tenant, clock), causes)
            marks.apply(tx, tenant, create("fixture-key", MAC, firstPerson), causes)
            for (block in contradicting) {
                val entry = block.copy(kind = SourceBlockKind.DELETED).entry(tenant, clock)
                assertThrows<IllegalStateException> { marks.apply(tx, tenant, entry, causes) }
            }
            assertThrows<IllegalStateException> {
                marks.apply(tx, tenant, create("fixture-key", OTHER_MAC, secondPerson), causes)
            }
            assertThrows<IllegalStateException> { marks.apply(tx, tenant, holdback(setOf(secondPerson)), causes) }
            assertEquals(stored, storedBlock(tx))
            assertEquals(setOf(firstPerson), storedHoldback(tx)?.beneficiaries)
        }
    }

    /** @spec SPEC-362 Nr. 6 e) andere Quelle, anderes Objekt und anderer Name einer Zurückhaltung widersprechen je für sich */
    @Test
    fun `Eine Zurückhaltung mit anderem Bezug widerspricht der vorhandenen, anderer Lauf und Zeitpunkt nicht`() {
        fun changed(entry: MarkEntry, key: String, value: String) = entry.copy(payload = CanonicalJson.write(
            (JsonReader.read(checkNotNull(entry.payload)) as Map<*, *>).entries.associate { it.key as String to it.value } + (key to value)))
        for ((entry, changes) in listOf(
            holdback(setOf(firstPerson)) to listOf("objectId" to UUID(1, 1).toString(), "name" to "location"),
            create("fixture-key", MAC, firstPerson) to listOf("sourceId" to UUID(1, 1).toString()),
        )) work.execute(scope) { tx ->
            records.delete(tx, tenant, "iam_source_holdback", listOf(RecordValue.Uuid(holdId)), Record(emptyMap()))
            assertEquals(MarkEffect.Kind.CHANGED, marks.apply(tx, tenant, entry, causes).kind)
            val stored = storedHoldback(tx)
            for ((key, value) in changes) {
                assertThrows<InvalidArchivedMark>(key) { marks.apply(tx, tenant, changed(entry, key, value), causes) }
            }
            val later = changed(entry, "runId", UUID(0, 8).toString()).copy(recordedAt = clock.plusSeconds(1))
            assertEquals(MarkEffect.Kind.NONE, marks.apply(tx, tenant, later, causes).kind)
            assertEquals(stored, storedHoldback(tx))
        }
    }

    /** @spec SPEC-362 Nr. 6 e) (2) und (3) der Vermerk entfernt die Verknüpfung nach Quelle und Identität, der spätere Zeitpunkt widerspricht nicht */
    @Test
    fun `Eine Verknüpfung mit anderer Kennung, anderem Schlüssel und Suchwert entfällt ohne Widerspruch`() {
        val blocked = SourceBlockRecord(UUID(0, 9), SourceBlockKind.UNLINKED, source, identity, "next-key", OTHER_MAC, clock)
        work.execute(scope) { tx ->
            addLink(tx)
            assertEquals(MarkEffect.Kind.UNLINKED, marks.apply(tx, tenant, blocked.entry(tenant, clock), causes).kind)
            assertNull(links.lock(tx, tenant, identity))
            assertEquals(MarkEffect.Kind.NONE, marks.apply(tx, tenant, blocked.entry(tenant, clock.plusSeconds(1)), causes).kind)
        }
    }

    private fun block(kind: SourceBlockKind, keyId: String = "fixture-key", mac: String = MAC) =
        SourceBlockRecord(linkId, kind, source, identity, keyId, mac, clock)

    /** Die Zurückhaltung einer Anlage; sie nennt statt eines Objekts Quelle und Suchwert. */
    private fun create(keyId: String, mac: String, person: UUID) = MarkEntry(tenant, MarkCategory.SOURCE_HOLDBACK,
        holdId.toString(), MarkOp.SET, CanonicalJson.write(mapOf("sourceId" to source.toString(), "keyId" to keyId,
            "correlationMac" to mac, "name" to "create", "runId" to UUID(0, 7).toString(),
            "beneficiaryPersonIds" to listOf(person.toString()))), clock)

    private fun holdback(people: Set<UUID>) = MarkEntry(tenant, MarkCategory.SOURCE_HOLDBACK, holdId.toString(), MarkOp.SET,
        CanonicalJson.write(mapOf("objectId" to identity.toString(), "name" to "department", "runId" to UUID(0, 7).toString(),
            "beneficiaryPersonIds" to people.map(UUID::toString).sorted())), clock)

    private fun addLink(tx: Transaction) {
        objects.insert(tx, tenant, ObjectInstance(tenant, identity, "identity", "", 1, emptyMap()),
            causes = mapOf("\$id" to createdBy))
        records.insert(tx, tenant, "iam_source_link", Record(mapOf("source_id" to RecordValue.Uuid(source),
            "identity_id" to RecordValue.Uuid(identity), "link_id" to RecordValue.Uuid(linkId),
            "key_id" to TypedValue.Text("fixture-key"), "correlation_mac" to TypedValue.Text(MAC),
            "version" to TypedValue.Integer(1))))
    }

    private fun storedBlock(tx: Transaction, owner: TenantId = tenant) = records.get(tx, owner, "iam_source_block", listOf(RecordValue.Uuid(linkId)),
        LockMode.NONE)?.let(SourceBlockRecord::read)

    private fun storedHoldback(tx: Transaction) = records.get(tx, tenant, "iam_source_holdback", listOf(RecordValue.Uuid(holdId)),
        LockMode.NONE)?.let(SourceHoldbackRecord::read)

    private companion object {
        val MAC = "A".repeat(43)
        val OTHER_MAC = "E".repeat(43)
    }
}
