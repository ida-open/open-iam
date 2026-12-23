package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessBranchProvenance
import io.github.pt9912.openiam.blf.api.ProcessDecisionProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessPositionRead
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Versionsursachen der registrierten Historie auf einer Kopie des DDL-Fixtures `referenzschema` ohne Mandantenzeilen:
 * Der Beleg einer Version gilt allein in der Transaktion, die sie schreibt, und der Lesebereich trennt Lücke,
 * Altversion ohne Beleg und fremden Mandanten.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class ObjectVersionProvenanceIntegrationTest {
    private val store = PostgresRegisteredObjectStore(DdlFixtureQuellen.registryStoreTypes)
    private lateinit var url: String

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        url = umgebung.datenbank(REFERENZSCHEMA, mandanten = false)
    }

    /** @spec SPEC-441 Nr. 4 f) (1), (2) und (4) · Versionsbereich, Transaktionsbindung, Mandant und Löschung */
    @Test
    fun `Beleg bleibt transaktionsgebunden und der Bereich unterscheidet Lücke Altversion und fremde Kennung`() {
        val tenant = TenantId("version-tenant")
        val other = TenantId("version-other")
        val unit = unit()
        val id = UUID.randomUUID()
        val form = PseudonymizedValue("D1.current.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")
        val old = ObjectInstance(tenant, id, TYPE, "", 1, properties("old"))
        val next = old.copy(version = 3, properties = old.properties + ("phone" to form))
        val proof = processProvenance(old)
        unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.insertFixture(tx, tenant, old) }

        assertThrows<IllegalArgumentException> {
            unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.record(tx, tenant, TYPE, id, 1, proof) }
        }
        assertThrows<IllegalArgumentException> {
            unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.record(tx, tenant, TYPE, id, 2, proof) }
        }
        assertThrows<IllegalArgumentException> {
            unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                assertTrue(store.updateFixture(tx, tenant, next, 1))
                store.record(tx, tenant, TYPE, id, 3, proof)
                store.record(tx, tenant, TYPE, id, 3, proof)
            }
        }
        assertEquals(listOf(ObjectVersionWithProvenance(old, null)), versions(tenant, id))

        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertThrows<ScopeViolation> { store.read(tx, other, TYPE, id, 0, 9) }
            assertThrows<ScopeViolation> { store.record(tx, other, TYPE, id, 1, proof) }
            assertTrue(store.updateFixture(tx, tenant, next, 1))
            store.record(tx, tenant, TYPE, id, 3, proof)
            assertEquals(listOf(old, next), store.versions(tx, tenant, TYPE, id))
            assertTrue(store.read(tx, tenant, TYPE, id, 2, 2).isEmpty())
            assertEquals(listOf(ObjectVersionWithProvenance(next, proof)), store.read(tx, tenant, TYPE, id, 2, 3))
        }
        unit.execute(TransactionScope.Tenant(other)) { tx ->
            store.insertFixture(tx, other, old.copy(tenantId = other))
        }
        assertEquals(listOf(ObjectVersionWithProvenance(old.copy(tenantId = other), null)), versions(other, id))
        assertEquals(listOf(ObjectVersionWithProvenance(old, null), ObjectVersionWithProvenance(next, proof)),
            versions(tenant, id))
        assertProtectedHistory(tenant, id, form, proof)
        unit.execute(TransactionScope.Installation) { tx -> assertEquals(1, store.eraseTenant(tx, tenant, 10)) }
        assertTrue(versions(tenant, id).isEmpty())
        assertEquals(1, versions(other, id).size)
    }

    /**
     * Nach dem Versand und Bereinigen der Outbox bleibt der festgeschriebene Prozessbeleg der zweiten Version über den
     * Herkunftsport lesbar. Positionsversion, entschiedene Regel und Branch-Besuch stammen aus demselben Commit.
     *
     * @spec SPEC-441 Nr. 4 f) (3)
     * @spec SPEC-441 Nr. 4 f) (5)
     */
    @Test
    fun `Positions- und Wegbelege bleiben nach Bereinigung der Outbox lesbar`() {
        val tenant = TenantId("version-prozess")
        val id = UUID.randomUUID()
        val instance = UUID.randomUUID()
        val decision = UUID.randomUUID()
        val event = ObjectVersionEvent(UUID.randomUUID(), Instant.parse("2030-01-02T03:04:05Z"), "prozess-schreiben")
        val source = ObjectInstance(tenant, id, TYPE, "", 1, properties("vorher"))
        val next = source.copy(version = 2, properties = properties("nachher"))
        val reads = listOf(ProcessPositionRead(TYPE, id, 1, "name"))
        val field = ProcessFieldProvenance("name", reads,
            listOf(ProcessDecisionProvenance("pruefen", ProvenanceRuleState.MATCHED, decision)),
            listOf(ProcessBranchProvenance("wahl", 3, "schreiben", ProvenanceRuleState.MATCHED, decision)))
        val write = ProcessWriteProvenance(instance, "schreiben", "$instance:schreiben:3", listOf(field))
        val proof = ObjectVersionProvenance(processProvenance(source).causes, event, write, setOf("name"))
        val outbox = PostgresOutboxStore()
        val scope = TransactionScope.Tenant(tenant)
        val unit = unit()
        unit.execute(scope) { tx -> store.insertFixture(tx, tenant, source) }
        unit.execute(scope) { tx ->
            assertTrue(store.updateFixture(tx, tenant, next, 1))
            store.record(tx, tenant, TYPE, id, 2, proof)
            outbox.append(tx, tenant, OutboxEntry(event.eventId, id, event.occurredAt, "ObjectChanged.v2", id.toString(),
                emptyMap(), null, byteArrayOf(1), "digest", proof.causes, event.occurredAt))
        }
        unit.execute(scope) { tx ->
            assertTrue(outbox.markSent(tx, tenant, event.eventId, event.occurredAt))
            assertEquals(1, outbox.purgeSent(tx, tenant, event.occurredAt.plusSeconds(1), 10))
        }
        unit.execute(scope) { tx ->
            assertNull(outbox.trace(tx, tenant, event.eventId))
            assertEquals(ObjectVersionWithProvenance(next, proof), store.read(tx, tenant, TYPE, id, 2, 2).single())
        }
    }

    /** @spec SPEC-441 Nr. 4 f) (5) Positionsmenge einer Fremdschreibung nach dem Bereinigen der Outbox */
    @Test
    fun `gleiche Speicherform unterscheidet die gesetzte Position von ihrem Nachbarn`() {
        val tenant = TenantId("version-position")
        val id = UUID.randomUUID()
        val scope = TransactionScope.Tenant(tenant)
        val unit = unit()
        val form = PseudonymizedValue("D1.test.BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBE")
        val first = ObjectInstance(tenant, id, TYPE, "", 1, properties("Q1") + ("phone" to form))
        val outbox = PostgresOutboxStore()
        val moment = Instant.parse("2030-01-02T03:04:05Z")
        val causes = processProvenance(first).causes
        val events = mutableListOf<UUID>()
        unit.execute(scope) { store.insertFixture(it, tenant, first) }
        fun write(version: Long, name: String, positions: Set<String>) = unit.execute(scope) { tx ->
            val event = ObjectVersionEvent(UUID.randomUUID(), moment, "positionsprobe")
            events += event.eventId
            val row = first.copy(version = version, properties = properties(name) + ("phone" to form))
            assertTrue(store.updateFixture(tx, tenant, row, version - 1))
            store.record(tx, tenant, TYPE, id, version, ObjectVersionProvenance(causes, event, null, positions))
            outbox.append(tx, tenant, OutboxEntry(event.eventId, id, moment, "ObjectChanged.v2", id.toString(),
                emptyMap(), null, byteArrayOf(1), "digest", causes, moment))
        }
        write(2, "Q1", setOf("phone"))
        write(3, "Q2", setOf("name"))
        unit.execute(scope) { tx ->
            for (event in events) assertTrue(outbox.markSent(tx, tenant, event, moment))
            assertEquals(2, outbox.purgeSent(tx, tenant, moment.plusSeconds(1), 10))
        }
        unit.execute(scope) { tx ->
            val rows = store.read(tx, tenant, TYPE, id, 2, 3)
            assertEquals(listOf(setOf("phone"), setOf("name")), rows.map { it.provenance?.changedAttributeIds })
            assertEquals(listOf(form, form), rows.map { it.instance.properties["phone"] })
            for (event in events) assertNull(outbox.trace(tx, tenant, event))
        }
    }

    private fun assertProtectedHistory(
        tenant: TenantId, id: UUID, form: PseudonymizedValue, proof: ObjectVersionProvenance,
    ) {
        DriverManager.getConnection(url).use { db ->
            db.prepareStatement("SELECT state, provenance FROM obj_contract_object_history " +
                "WHERE tenant_id = ? AND id = ? AND version = 3").use { query ->
                query.setString(1, tenant.value)
                query.setObject(2, id)
                query.executeQuery().use { rows ->
                    assertTrue(rows.next())
                    val state = rows.getString("state")
                    assertTrue(form.form in state)
                    val value = JsonReader.read(rows.getString("provenance")) as Map<*, *>
                    val causeText = value["causes"] as String
                    assertEquals(proof.causes, CauseSetCodec.read(causeText))
                    assertFalse(form.form in rows.getString("provenance"))
                }
            }
        }
    }

    private fun versions(tenant: TenantId, id: UUID) = unit().execute(TransactionScope.Tenant(tenant)) { tx ->
        store.read(tx, tenant, TYPE, id, 0, Long.MAX_VALUE)
    }

    private fun properties(name: String) = mapOf("name" to TypedValue.Text(name))

    private fun unit() = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private fun processProvenance(source: ObjectInstance): ObjectVersionProvenance {
        val causes =
            CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "line\n\u0000")))
        val field = ProcessFieldProvenance(
            "phone",
            listOf(ProcessPositionRead(source.typeId, source.id, source.version, "name")),
            listOf(ProcessDecisionProvenance("rule", ProvenanceRuleState.NOT_EVALUATED, null)),
            listOf(ProcessBranchProvenance("branch", 2, "otherwise", ProvenanceRuleState.NOT_EVALUATED, null)),
        )
        return ObjectVersionProvenance(
            causes, processWrite = ProcessWriteProvenance(source.id, "write", "command", listOf(field)),
        )
    }

    private companion object {
        const val TYPE = "contract_object"
    }
}
