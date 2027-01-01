package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Operationen von `ObjectStore` und `RelationStore`, die der Adapter auf den Objekt- und Relationstabellen der Altform
 * `durchstich-objekte.sql` über dem DDL-Fixture `grundschema` umsetzt, gegen PostgreSQL (LH-FA-02, LH-FA-36,
 * SPEC-441 Nr. 4): `find`, `between`, `bySource` und `byTarget` mit `after`, `RELATION_INVALID` (Fremdschlüssel,
 * `max` 1), `eraseTenant` der Relationen, `delete` mit `OBJECT_REFERENCED`, `versions`, `page` und `update` auf die
 * Zeile eines anderen Mandanten. Beide Mandanten führen dieselben Kennungen, sodass allein `tenant_id` sie trennt.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class ObjektUndRelationsspeicherIntegrationTest {
    private lateinit var jdbcUrl: String
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val unitOfWork = PostgresUnitOfWork(connections)
    private val tenants = PostgresTenantRegistry()
    private val relations = PostgresRelationStore()
    private val objects = PostgresObjectStore()

    @BeforeAll
    fun schema(umgebung: PersistenzTestumgebung) {
        jdbcUrl = umgebung.datenbank(GRUNDSCHEMA, mandanten = false)
        umgebung.ergaenzeLegacyObjekte(jdbcUrl, emptyList())
    }

    private fun newTenant(): TenantId = TenantId("t-" + UUID.randomUUID().toString().take(8)).also {
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
    }

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    private fun obj(tenant: TenantId, type: String, id: UUID, version: Long = 1) =
        ObjectInstance(tenant, id, type, "", version, emptyMap())

    private fun insert(tenant: TenantId, type: String, vararg ids: UUID) =
        tx(tenant) { tx -> ids.forEach { objects.insertFixture(tx, tenant, obj(tenant, type, it)) } }

    /** Kennung mit gesetztem höchsten Bit: vorzeichenlos die größte, nach `UUID.compareTo` die kleinste. */
    private fun high(low: Long) = UUID(Long.MIN_VALUE, low)

    private fun unsigned(ids: List<UUID>) = ids.sortedWith { left, right ->
        val first = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
        if (first != 0) first else java.lang.Long.compareUnsigned(left.leastSignificantBits, right.leastSignificantBits)
    }

    private fun assignment(tenant: TenantId, id: UUID, role: UUID, identity: UUID, version: Long = 1) =
        RelationInstance(tenant, id, "role_assignment", role, identity, version)

    /** @spec SPEC-300 Nr. 5 · Mandantentrennung beim Lesen von Relationen */
    @Test
    fun `find und between nennen allein die Relation des eigenen Mandanten`() {
        val a = newTenant()
        val b = newTenant()
        val role = UUID.randomUUID()
        val identity = UUID.randomUUID()
        val shared = UUID(0, 5)
        val earlierInB = UUID(0, 1)
        listOf(a, b).forEach { insert(it, "role", role); insert(it, "identity", identity) }
        val inA = assignment(a, shared, role, identity)
        val inB = assignment(b, shared, role, identity, version = 5)
        val sameEndsInB = assignment(b, earlierInB, role, identity)
        tx(a) { relations.insert(it, a, inA, fixtureOperationCauses) }
        tx(b) { tx -> listOf(inB, sameEndsInB).forEach { relations.insert(tx, b, it, fixtureOperationCauses) } }

        assertEquals(inA, tx(a) { relations.find(it, a, "role_assignment", shared) })
        assertNull(tx(a) { relations.find(it, a, "role_assignment", earlierInB) })
        assertEquals(inA, tx(a) { relations.between(it, a, "role_assignment", role, identity) })
        assertNull(tx(a) { relations.between(it, a, "role_assignment", identity, role) })
        assertNull(tx(a) { relations.find(it, a, "role_assignment", UUID.randomUUID()) })
        assertEquals(inB, tx(b) { relations.find(it, b, "role_assignment", shared) })
        assertEquals(sameEndsInB, tx(b) { relations.between(it, b, "role_assignment", role, identity) })
    }

    /** @spec SPEC-441 Nr. 4 e) · Relationsseiten nach vorzeichenloser Kennung */
    @Test
    fun `bySource und byTarget blättern mit after nach der vorzeichenlosen Kennung`() {
        val a = newTenant()
        val b = newTenant()
        val role = UUID.randomUUID()
        val identity = UUID.randomUUID()
        val roles = List(5) { UUID.randomUUID() }
        val identities = List(5) { UUID.randomUUID() }
        listOf(a, b).forEach {
            insert(it, "role", role, *roles.toTypedArray())
            insert(it, "identity", identity, *identities.toTypedArray())
        }
        val sourceIds = unsigned(List(4) { UUID.randomUUID() } + high(1))
        val targetIds = unsigned(List(4) { UUID.randomUUID() } + high(3))
        val fromRole = sourceIds.mapIndexed { index, id -> assignment(a, id, role, identities[index]) }
        val toIdentity = targetIds.mapIndexed { index, id -> assignment(a, id, roles[index], identity) }
        tx(a) { tx -> (fromRole + toIdentity).forEach { relations.insert(tx, a, it, fixtureOperationCauses) } }
        tx(b) { relations.insert(it, b, assignment(b, UUID.randomUUID(), role, identity), fixtureOperationCauses) }

        fun bySource(after: UUID?, limit: Int) =
            tx(a) { relations.bySource(it, a, "role_assignment", role, after, limit) }.map { it.relationId }
        fun byTarget(after: UUID?, limit: Int) =
            tx(a) { relations.byTarget(it, a, "role_assignment", identity, after, limit) }.map { it.relationId }
        assertEquals(sourceIds, bySource(null, 10))
        assertEquals(sourceIds.take(2), bySource(null, 2))
        assertEquals(sourceIds.subList(2, 4), bySource(sourceIds[1], 2))
        assertEquals(sourceIds.drop(4), bySource(sourceIds[3], 10))
        assertTrue(bySource(sourceIds.last(), 10).isEmpty())
        assertEquals(targetIds, byTarget(null, 10))
        assertEquals(targetIds.take(2), byTarget(null, 2))
        assertEquals(targetIds.subList(2, 4), byTarget(targetIds[1], 2))
        assertEquals(targetIds.drop(4), byTarget(targetIds[3], 10))
        assertTrue(byTarget(targetIds.last(), 10).isEmpty())
    }

    /** @spec SPEC-441 Nr. 4 c) · fehlendes Ziel und überschrittene Kardinalität */
    @Test
    fun `fehlendes Ziel, Ziel nur im anderen Mandanten und zweite Relation bei max 1 sind RELATION_INVALID`() {
        val a = newTenant()
        val b = newTenant()
        val account = UUID.randomUUID()
        val second = UUID.randomUUID()
        val identity = UUID.randomUUID()
        val onlyInB = UUID.randomUUID()
        insert(a, "account", account, second)
        insert(a, "identity", identity)
        insert(b, "identity", onlyInB)
        fun accountOf(tenant: TenantId, source: UUID, target: UUID) =
            RelationInstance(tenant, UUID.randomUUID(), "account_of", source, target, 1)
        fun invalid(call: () -> Unit) {
            val failure = assertThrows(StoreViolation::class.java) { call() }
            assertEquals(StoreViolationCode.RELATION_INVALID, failure.code)
            assertEquals("account_of", failure.relationTypeId)
        }

        invalid { tx(a) { relations.insert(it, a, accountOf(a, account, UUID.randomUUID()), fixtureOperationCauses) } }
        invalid { tx(a) { relations.insert(it, a, accountOf(a, account, onlyInB), fixtureOperationCauses) } }
        val kept = accountOf(a, account, identity)
        tx(a) { relations.insert(it, a, kept, fixtureOperationCauses) }
        invalid { tx(a) { relations.insert(it, a, accountOf(a, account, identity), fixtureOperationCauses) } }
        tx(a) { relations.insert(it, a, accountOf(a, second, identity), fixtureOperationCauses) }
        assertEquals(listOf(kept), tx(a) { relations.bySource(it, a, "account_of", account, null, 10) })
    }

    /**
     * Auf der Altform `durchstich-objekte.sql` endet die erneute Einfügung derselben Relationskennung mit
     * einer Ausnahme außerhalb von `StoreViolation`. Die Altform ist keine Bindung nach SPEC-441 Nr. 4 c); den
     * registrierten Pfad prüft `PersistenzVertragsfaelleTest`.
     */
    @Test
    fun `ein doppelter Schluessel der Relation ist keine RELATION_INVALID`() {
        val a = newTenant()
        val account = UUID.randomUUID()
        val identity = UUID.randomUUID()
        insert(a, "account", account)
        insert(a, "identity", identity)
        val relation = RelationInstance(a, UUID.randomUUID(), "account_of", account, identity, 1)
        tx(a) { relations.insert(it, a, relation, fixtureOperationCauses) }

        val failure = assertThrows(Exception::class.java) { tx(a) { relations.insert(it, a, relation, fixtureOperationCauses) } }

        assertFalse(failure is StoreViolation, failure.toString())
    }

    @Test
    fun `Gleichheitsformen ohne Eintrag gelingen, ein Eintrag ist nicht umgesetzt`() {
        val a = newTenant()
        val id = UUID.randomUUID()
        tx(a) { objects.insertFixture(it, a, obj(a, "role", id), mapOf("name" to emptyList())) }
        assertTrue(tx(a) { objects.updateFixture(it, a, obj(a, "role", id, 2), 1, mapOf("name" to emptyList())) })

        val form = mapOf("name" to listOf(EqualityForm("k", "k.x")))
        assertThrows(UnsupportedOperationException::class.java) {
            tx(a) { objects.insertFixture(it, a, obj(a, "role", id), form) }
        }
        assertThrows(UnsupportedOperationException::class.java) {
            tx(a) { objects.updateFixture(it, a, obj(a, "role", id, 3), 2, form) }
        }
    }

    /** @spec SPEC-441 Nr. 4 g) (1) Die Kantenursache folgt der deklarierten Quellart im Legacy-Layout. */
    @Test
    fun `Kantenursache folgt der typisierten Quelle aus dem installierten Layout`() {
        val a = newTenant()
        val sameId = UUID.randomUUID()
        val otherId = UUID.randomUUID()
        insert(a, "role", sameId)
        insert(a, "identity", sameId, otherId)
        val relation = assignment(a, UUID.randomUUID(), sameId, otherId)
        val store = PostgresStandCauseStore(objects)
        val roleStand = StandKey.Edges("role", sameId, "role_assignment")
        val identityStand = StandKey.Edges("identity", sameId, "identity_responsible")
        val other = RelationInstance(a, UUID.randomUUID(), identityStand.relationTypeId, sameId, otherId, 1)
        val origin = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://example.invalid", "writer")))
        val neighbour = CauseSet.of(setOf(CauseOrigin.APPROVAL), setOf(ActorRecord("https://example.invalid", "neighbour")))
        val removal = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN), setOf(ActorRecord("https://example.invalid", "removal")))
        val operation = fixtureOperationCauses
        val written = CauseSet.of(origin.origins + operation.origins, origin.actors)
        val otherWritten = CauseSet.of(neighbour.origins + operation.origins, neighbour.actors)
        val after = CauseSet.of(written.origins + removal.origins, written.actors + removal.actors)
        tx(a) { tx ->
            relations.insert(tx, a, other, neighbour)
            relations.insert(tx, a, relation, origin)
            assertEquals(written, store.read(tx, a, roleStand, null))
            assertEquals(otherWritten, store.read(tx, a, identityStand, null))
        }
        tx(a) { tx ->
            assertTrue(relations.delete(tx, a, relation.relationTypeId, relation.relationId, 1, removal))
            assertEquals(after, store.read(tx, a, roleStand, null))
            assertEquals(otherWritten, store.read(tx, a, identityStand, null))
            assertEquals(other, relations.find(tx, a, other.relationTypeId, other.relationId))
        }
    }

    /** @spec SPEC-441 Nr. 4 d) · begrenzte Relationslöschung je Mandant */
    @Test
    fun `eraseTenant entfernt höchstens limit Relationen des Mandanten aus allen Tabellen und lässt B`() {
        val a = newTenant()
        val b = newTenant()
        val role = UUID.randomUUID()
        val account = UUID.randomUUID()
        val identity = UUID.randomUUID()
        listOf(a, b).forEach {
            insert(it, "role", role)
            insert(it, "identity", identity)
            insert(it, "account", account)
        }
        val own = listOf(
            assignment(a, UUID.randomUUID(), role, identity),
            assignment(a, UUID.randomUUID(), role, identity),
            RelationInstance(a, UUID.randomUUID(), "account_of", account, identity, 1),
        )
        val foreign = assignment(b, UUID.randomUUID(), role, identity)
        tx(a) { tx -> own.forEach { relations.insert(tx, a, it, fixtureOperationCauses) } }
        tx(b) { relations.insert(it, b, foreign, fixtureOperationCauses) }

        val counts = (0..3).map { tx(a) { tx -> relations.eraseTenant(tx, a, 2) } }

        assertEquals(listOf(2, 1, 0, 0), counts)
        assertTrue(own.all { tx(a) { tx -> relations.find(tx, a, it.relationTypeId, it.relationId) } == null })
        assertEquals(foreign, tx(b) { relations.find(it, b, "role_assignment", foreign.relationId) })
    }

    /** @spec SPEC-441 Nr. 4 a), b) und c) · Löschung mit Version, Referenzprüfung und Historie */
    @Test
    fun `delete prüft die Version, meldet ein referenziertes Objekt und entfernt Objekt und Historie`() {
        val a = newTenant()
        val b = newTenant()
        val role = UUID.randomUUID()
        val identity = UUID.randomUUID()
        listOf(a, b).forEach { insert(it, "role", role); insert(it, "identity", identity) }
        val link = assignment(a, UUID.randomUUID(), role, identity)
        tx(a) { tx ->
            relations.insert(tx, a, link, fixtureOperationCauses)
            assertTrue(objects.updateFixture(tx, a, obj(a, "identity", identity, 2), 1))
        }

        assertFalse(tx(a) { objects.delete(it, a, "identity", identity, 1) })
        val referenced = assertThrows(StoreViolation::class.java) {
            tx(a) { objects.delete(it, a, "identity", identity, 2) }
        }
        assertEquals(StoreViolationCode.OBJECT_REFERENCED, referenced.code)
        assertEquals("identity", referenced.typeId)
        assertEquals(listOf(1L, 2L), tx(a) { objects.versions(it, a, "identity", identity) }.map { it.version })
        assertFalse(tx(b) { objects.delete(it, b, "identity", identity, 2) })

        assertTrue(tx(a) { relations.delete(it, a, "role_assignment", link.relationId, 1, fixtureOperationCauses) })
        assertTrue(tx(a) { objects.delete(it, a, "identity", identity, 2) })
        assertNull(tx(a) { objects.find(it, a, "identity", identity, false) })
        assertTrue(tx(a) { objects.versions(it, a, "identity", identity) }.isEmpty())
        assertEquals(listOf(1L), tx(b) { objects.versions(it, b, "identity", identity) }.map { it.version })
    }

    /** @spec SPEC-441 Nr. 4 e) (1) · Objektseite und vorzeichenlose Kennung */
    @Test
    fun `page nennt die Objekte des Typs im Mandanten aufsteigend nach der vorzeichenlosen Kennung`() {
        val a = newTenant()
        val b = newTenant()
        val ids = unsigned(List(4) { UUID.randomUUID() } + high(2))
        insert(a, "identity", *ids.toTypedArray())
        insert(b, "identity", *ids.take(2).toTypedArray(), UUID.randomUUID())
        insert(a, "role", UUID.randomUUID())
        fun page(after: UUID?, limit: Int) = tx(a) { objects.page(it, a, "identity", after, limit) }

        assertEquals(ids.map { ObjectEntry(it, 1) }, page(null, 10))
        assertEquals(ids.take(2).map { ObjectEntry(it, 1) }, page(null, 2))
        assertEquals(ids.subList(2, 4).map { ObjectEntry(it, 1) }, page(ids[1], 2))
        assertTrue(page(ids.last(), 10).isEmpty())
    }

    /**
     * @spec SPEC-441 Nr. 4 a) und e) (2) · aktuelle und frühere Objektversion
     * @spec SPEC-256 Nr. 2 · Mandant und Schemaversion von Objekt und Historie
     */
    @Test
    fun `die Zeile eines Objekts trägt Mandant und schemaVersion, auch in der Historie`() {
        val a = newTenant()
        val b = newTenant()
        val id = UUID.randomUUID()
        val first = ObjectInstance(a, id, "identity", "sha256:eins", 1, emptyMap())
        val second = first.copy(schemaVersion = "sha256:zwei", version = 2)
        tx(a) { objects.insertFixture(it, a, first) }
        assertEquals(first, tx(a) { objects.find(it, a, "identity", id, false) })
        assertTrue(tx(a) { objects.updateFixture(it, a, second, 1) })
        assertEquals(second, tx(a) { objects.find(it, a, "identity", id, false) })
        assertEquals(listOf(first, second), tx(a) { objects.versions(it, a, "identity", id) })
        assertNull(tx(b) { objects.find(it, b, "identity", id, false) })
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · fremder Mandant im Datensatz */
    @Test
    fun `ein Datensatz mit dem Mandanten B ist im Mandanten A eine ScopeViolation, ohne etwas zu schreiben`() {
        val a = newTenant()
        val b = newTenant()
        val id = UUID.randomUUID()
        tx(a) { objects.insertFixture(it, a, obj(a, "identity", id)) }
        val foreign = obj(b, "identity", UUID.randomUUID())
        assertThrows(ScopeViolation::class.java) { tx(a) { objects.insertFixture(it, a, foreign) } }
        assertThrows(ScopeViolation::class.java) { tx(a) { objects.updateFixture(it, a, obj(b, "identity", id, 2), 1) } }
        assertEquals(listOf(1L), tx(a) { objects.versions(it, a, "identity", id) }.map { it.version })
        assertTrue(tx(b) { objects.page(it, b, "identity", null, 10) }.isEmpty())
    }

    /** @spec SPEC-441 Nr. 2 g) · fremder Mandant im Geltungsraum */
    @Test
    fun `eine Operation mit dem Mandanten B in TENANT von A ist eine ScopeViolation ohne Kennung`() {
        val a = newTenant()
        val b = newTenant()
        val id = UUID.randomUUID()
        val calls = mapOf<String, (Transaction) -> Unit>(
            "ObjectStore.delete" to { tx -> objects.delete(tx, b, "identity", id, 1) },
            "ObjectStore.versions" to { tx -> objects.versions(tx, b, "identity", id) },
            "ObjectStore.page" to { tx -> objects.page(tx, b, "identity", null, 1) },
            "RelationStore.find" to { tx -> relations.find(tx, b, "role_assignment", id) },
            "RelationStore.between" to { tx -> relations.between(tx, b, "role_assignment", id, id) },
            "RelationStore.byTarget" to { tx -> relations.byTarget(tx, b, "role_assignment", id, null, 1) },
            "RelationStore.bySource" to { tx -> relations.bySource(tx, b, "role_assignment", id, null, 1) },
            "RelationStore.eraseTenant" to { tx -> relations.eraseTenant(tx, b, 1) },
        )
        for ((name, call) in calls) {
            val failure = assertThrows(ScopeViolation::class.java, { tx(a) { call(it) } }, name)
            assertFalse(failure.message.orEmpty().contains(b.value), name)
        }
    }

    /** @spec SPEC-300 Nr. 5 · fremde Objektzeile bleibt bei Update unverändert */
    @Test
    fun `der Persistenzadapter aendert die Zeile eines anderen Mandanten nicht, auch ohne vorheriges Lesen`() {
        val owner = newTenant()
        val other = newTenant()
        val id = UUID.randomUUID()
        tx(owner) { objects.insertFixture(it, owner, ObjectInstance(owner, id, "identity", "", 1, names("Ada", "Lovelace"))) }
        val foreign = ObjectInstance(other, id, "identity", "", 2, names("Eve", "Mallory"))

        assertFalse(tx(other) { objects.updateFixture(it, other, foreign, expectedVersion = 1) })
        assertEquals(listOf("Ada" to 1L), identityRows(id))
        assertEquals(0, historyRows(other))
    }

    /** @spec SPEC-441 Nr. 4 b) · Objektzeilensperre bis zum Transaktionsende */
    @Test
    fun `forUpdate hält die Objektzeile bis zum Commit der lesenden Transaktion`() {
        val tenant = newTenant()
        val id = UUID.randomUUID()
        val before = obj(tenant, "identity", id)
        val after = before.copy(version = 2L)
        tx(tenant) { objects.insertFixture(it, tenant, before) }
        val scope = TransactionScope.Tenant(tenant)
        val holderName = "object-holder-$id"
        val writerName = "object-writer-$id"
        val holderUnit = boundedObjectUnit(holderName)
        val writerUnit = boundedObjectUnit(writerName)

        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val update = holderUnit.execute(scope) { holder ->
                assertEquals(before, objects.find(holder, tenant, "identity", id, forUpdate = true))
                val plainRead = CompletableFuture<ObjectInstance?>()
                val writing = threads.submit<Boolean> {
                    writerUnit.execute(scope) { writer ->
                        plainRead.complete(objects.find(writer, tenant, "identity", id, forUpdate = false))
                        objects.updateFixture(writer, tenant, after, before.version)
                    }
                }
                assertEquals(before, plainRead.get(5, TimeUnit.SECONDS))
                awaitBlockedObjectWriter(writerName, holderName)
                writing
            }
            assertTrue(update.get(10, TimeUnit.SECONDS))
        }
        assertEquals(after, tx(tenant) { objects.find(it, tenant, "identity", id, forUpdate = false) })
    }

    /**
     * @spec SPEC-441 Nr. 4 b) · veraltete Objektversion lässt den gespeicherten Zustand stehen
     * @spec SPEC-441 Nr. 6 h) · die Objektlöschung entfernt den Berechnungsstand im gleichen Commit
     */
    @Test
    fun `Objektlöschung entfernt den Berechnungsstand erst bei passender Version`() {
        val tenant = newTenant()
        val id = UUID.randomUUID()
        val initial = obj(tenant, "identity", id)
        val current = initial.copy(version = 2L)
        val stands = PostgresRecalculationStore()
        val packageId = "profile"
        val mark = mapOf("name" to 3L)
        tx(tenant) {
            objects.insertFixture(it, tenant, initial)
            assertTrue(objects.updateFixture(it, tenant, current, initial.version))
            assertEquals(current, objects.find(it, tenant, "identity", id, forUpdate = true))
            stands.recordCompletedSequence(it, tenant, id, packageId, mark.keys, 3L)
        }

        assertFalse(tx(tenant) { objects.delete(it, tenant, "identity", id, initial.version) })
        tx(tenant) {
            assertEquals(current, objects.find(it, tenant, "identity", id, forUpdate = false))
            assertEquals(mark, stands.completedSequences(it, tenant, id, packageId))
        }
        val observer = boundedObjectUnit("object-observer-$id")
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            tx(tenant) { deleting ->
                assertTrue(objects.delete(deleting, tenant, "identity", id, current.version))
                assertNull(objects.find(deleting, tenant, "identity", id, forUpdate = false))
                assertTrue(stands.completedSequences(deleting, tenant, id, packageId).isEmpty())
                val beforeCommit = threads.submit {
                    observer.execute(TransactionScope.Tenant(tenant)) { reading ->
                        assertEquals(current, objects.find(reading, tenant, "identity", id, forUpdate = false))
                        assertEquals(mark, stands.completedSequences(reading, tenant, id, packageId))
                    }
                }
                beforeCommit.get(5, TimeUnit.SECONDS)
            }
        }
        tx(tenant) {
            assertNull(objects.find(it, tenant, "identity", id, forUpdate = false))
            assertTrue(stands.completedSequences(it, tenant, id, packageId).isEmpty())
        }
    }

    /**
     * Eine zweite Lesung derselben Transaktion sieht, was eine andere Verbindung dazwischen festgeschrieben hat: das
     * Objekt, die Kanten einer Quelle und die Urhebermenge einer Position.
     *
     * @spec SPEC-457 Nr. 5 a) auch wenn jemand anderes inzwischen ändert
     */
    @Test
    fun `eine zweite Lesung in derselben Transaktion sieht die fremde Festschreibung`() {
        val tenant = newTenant()
        val role = UUID.randomUUID()
        val identity = UUID.randomUUID()
        val standCauses = PostgresStandCauseStore(objects)
        val position = StandKey.Position("identity", identity)
        val foreignCauses = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("iss", "fremd")))
        val edge = assignment(tenant, UUID.randomUUID(), role, identity)
        insert(tenant, "role", role)
        insert(tenant, "identity", identity)
        val foreign = boundedObjectUnit("foreign-$identity")
        tx(tenant) { reading ->
            fun version() = objects.find(reading, tenant, "identity", identity, forUpdate = false)?.version
            fun edges() = relations.bySource(reading, tenant, "role_assignment", role, null, 10)
            fun actors() = standCauses.read(reading, tenant, position, null).actors
            assertEquals(Triple(1L, emptyList<RelationInstance>(), emptySet<ActorRecord>()),
                Triple(version(), edges(), actors()))
            foreign.execute(TransactionScope.Tenant(tenant)) { writing ->
                assertTrue(objects.updateFixture(writing, tenant, obj(tenant, "identity", identity, 2), 1))
                relations.insert(writing, tenant, edge, fixtureOperationCauses)
                standCauses.unite(writing, tenant, position, foreignCauses)
            }
            assertEquals(Triple(2L, listOf(edge), foreignCauses.actors), Triple(version(), edges(), actors()))
        }
    }

    private fun boundedObjectUnit(applicationName: String) = PostgresUnitOfWork {
        DriverManager.getConnection("$jdbcUrl&ApplicationName=$applicationName&options=-c%20statement_timeout%3D8000")
    }

    private fun awaitBlockedObjectWriter(writerName: String, holderName: String) {
        val deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos()
        connections().use { connection ->
            connection.prepareStatement(
                "SELECT EXISTS (SELECT 1 FROM pg_stat_activity AS writer " +
                    "JOIN pg_stat_activity AS holder ON holder.pid = ANY(pg_blocking_pids(writer.pid)) " +
                    "WHERE writer.application_name = ? AND holder.application_name = ?)",
            ).use { statement ->
                statement.queryTimeout = 1
                statement.setString(1, writerName)
                statement.setString(2, holderName)
                while (System.nanoTime() < deadline) {
                    val waiting = statement.executeQuery().use { rows -> rows.next() && rows.getBoolean(1) }
                    if (waiting) return
                    Thread.sleep(10)
                }
            }
        }
        fail<Unit>("PostgreSQL meldet keinen durch die Objektzeile blockierten Schreibzugriff")
    }

    private fun names(given: String, family: String) =
        mapOf("x_given_name" to TypedValue.Text(given), "x_family_name" to TypedValue.Text(family))

    private fun identityRows(id: UUID): List<Pair<String, Long>> = connections().use { connection ->
        connection.prepareStatement("SELECT x_given_name, version FROM obj_identity WHERE id = ?").use {
            it.setObject(1, id)
            it.executeQuery().use { rows ->
                buildList { while (rows.next()) add(rows.getString(1) to rows.getLong(2)) }
            }
        }
    }

    private fun historyRows(tenant: TenantId): Int = connections().use { connection ->
        connection.prepareStatement("SELECT count(*) FROM obj_identity_history WHERE tenant_id = ?").use {
            it.setString(1, tenant.value)
            it.executeQuery().use { rows -> rows.next(); rows.getInt(1) }
        }
    }
}
