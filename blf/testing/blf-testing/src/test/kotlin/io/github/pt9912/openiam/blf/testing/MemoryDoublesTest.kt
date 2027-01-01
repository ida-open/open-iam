package io.github.pt9912.openiam.blf.testing

import java.math.BigDecimal
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.inPeer
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.assertThrows

/** Die Testdoubles halten, was die Spezifikation für jeden Speicher festlegt und kein Fall prüft. */
class MemoryDoublesTest {
    private val persistence = MemoryPersistence()
    private val objects = persistence.objectStore()
    private val relations = persistence.relationStore()
    private val outbox = persistence.outboxStore()
    private val jobs = persistence.recalculationStore()
    private val records = persistence.recordStore()
    private val registry = persistence.tenantRegistry()
    private val counters = persistence.counterStore()
    private val commands = persistence.commandStore()

    /** @spec SPEC-441 Nr. 2 g) */
    @Test
    fun `ein mandantengebundener Speicher weist im Geltungsraum des Mandanten einen anderen Mandanten ab`() {
        assertThrows<ScopeViolation> {
            objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                objects.store.insertFixture(tx, B, contractObject(contractId(1), 1, "x"))
            }
        }
        assertThrows<ScopeViolation> {
            objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                objects.store.find(tx, B, OBJECT_TYPE, contractId(1), false)
            }
        }
    }

    /** @spec SPEC-441 Nr. 4 g) (2) Numerisch gleiche Dezimallisten in der benannten und vollständigen Schreibmenge. */
    @Test
    fun writesAndRetainsValueEquivalentDecimalLists() {
        val id = contractId(61)
        val old = ObjectInstance(A, id, OBJECT_TYPE, "", 1, mapOf("name" to TypedValue.Text("eins")))
        val values = ObjectValue.DecimalList(listOf(BigDecimal("1000.00"), BigDecimal("-2.500")))
        val equivalent = ObjectValue.DecimalList(listOf(BigDecimal("1E+3"), BigDecimal("-2.5")))
        val updated = old.copy(version = 2, properties = old.properties + ("amounts" to values))
        val neighbor = updated.copy(version = 3, properties = updated.properties +
            mapOf("name" to TypedValue.Text("zwei"), "amounts" to equivalent))
        objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            objects.store.insertFixture(tx, A, old)
            assertTrue(objects.store.update(tx, A, updated, 1, emptyMap(), mapOf("amounts" to equivalent),
                mapOf("amounts" to causes)))
            assertTrue(objects.store.update(tx, A, neighbor, 2, emptyMap(), mapOf("name" to neighbor.properties["name"]),
                mapOf("name" to fixtureOperationCauses)))
        }
        objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            assertEquals(neighbor, objects.store.find(tx, A, OBJECT_TYPE, id, false))
            assertEquals(listOf(old, updated, neighbor), objects.store.versions(tx, A, OBJECT_TYPE, id))
            val expected = CauseSet.of(causes.origins + fixtureOperationCauses.origins, causes.actors)
            assertEquals(expected, MemoryStandCauseStore().read(tx, A, StandKey.Position(OBJECT_TYPE, id, "amounts"), null))
        }
    }

    private val causes =
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "contract-principal")))

    private fun job(id: Long) = RecalculationJob(
        tenantId = B, jobId = contractId(id), objectId = contractId(id), typeId = "contract-object",
        ruleVersion = RuleVersion("contract-package", "1"), causeId = contractId(id), causeVersion = 1, causes = causes,
        status = RecalculationStatus.PENDING, attempts = 0, nextRunAt = Instant.EPOCH, leaseVersion = 1,
        leaseUntil = null,
    )

    private fun commandKey(tenantId: TenantId) = CommandKey(tenantId, CommandCaller.Process(contractId(1)), "op", "id")

    /**
     * Die Operationen der Speicher im Geltungsraum von A mit dem Mandanten B aufgerufen, je Operation ein Test: jede
     * Operation von `ObjectStore` und `RelationStore` (`insert` und `find` des `ObjectStore` stehen in den Tests
     * darüber und in `PERS-CT-18`), `OutboxStore.append`, `RecalculationStore`, `RecordStore`, `TenantRegistry.update`,
     * `CounterStore` und `CommandStore`. `TenantRegistry.find`, `insert` und `list` stehen in `PERS-CT-18`.
     */
    private val foreignCalls: Map<String, (Transaction) -> Unit> = linkedMapOf(
        "ObjectStore.update" to { tx -> objects.store.updateFixture(tx, B, contractObject(contractId(1), 2, "x"), 1) },
        "ObjectStore.typeOf" to { tx -> objects.store.typeOf(tx, B, contractId(1)) },
        "ObjectStore.delete" to { tx -> objects.store.delete(tx, B, OBJECT_TYPE, contractId(1), 1) },
        "ObjectStore.versions" to { tx -> objects.store.versions(tx, B, OBJECT_TYPE, contractId(1)) },
        "ObjectStore.page" to { tx -> objects.store.page(tx, B, OBJECT_TYPE, null, 10) },
        "ObjectStore.pageByValue" to { tx ->
            objects.store.pageByValue(
                tx, B, OBJECT_TYPE, "name", ValueMatch.COLUMN, listOf(TypedValue.Text("x")), null, 10,
            )
        },
        "ObjectStore.removeForms" to { tx ->
            objects.store.removeForms(tx, B, OBJECT_TYPE, FORM_ATTRIBUTE, KEY_ONE, 1)
        },
        "ObjectStore.recordDeletion" to { tx ->
            objects.store.recordDeletion(tx, B, DeletionEntry(B, contractId(1), Instant.EPOCH))
        },
        "ObjectStore.pendingDeletions" to { tx -> objects.store.pendingDeletions(tx, B, 10) },
        "ObjectStore.countPendingDeletions" to { tx -> objects.store.countPendingDeletions(tx, B) },
        "ObjectStore.confirmArchived" to { tx ->
            objects.store.confirmArchived(tx, B, DeletionEntry(B, contractId(1), Instant.EPOCH))
        },
        "ObjectStore.eraseTenant" to { tx -> objects.store.eraseTenant(tx, B, 1) },
        "RelationStore.find" to { tx -> relations.store.find(tx, B, "rel", contractId(1)) },
        "RelationStore.between" to { tx -> relations.store.between(tx, B, "rel", contractId(2), contractId(3)) },
        "RelationStore.eraseTenant" to { tx -> relations.store.eraseTenant(tx, B, 1) },
        "RelationStore.insert" to { tx ->
            relations.store.insert(tx, B, RelationInstance(B, contractId(1), "rel", contractId(2), contractId(3), 1),
                fixtureOperationCauses)
        },
        "RelationStore.delete" to { tx -> relations.store.delete(tx, B, "rel", contractId(1), 1, fixtureOperationCauses) },
        "RelationStore.bySource" to { tx -> relations.store.bySource(tx, B, "rel", contractId(2), null, 10) },
        "RelationStore.byTarget" to { tx -> relations.store.byTarget(tx, B, "rel", contractId(3), null, 10) },
        "OutboxStore.append" to { tx ->
            outbox.store.append(
                tx, B,
                OutboxEntry(
                    contractId(1), contractId(2), Instant.EPOCH, "t", "k", emptyMap(), null, ByteArray(1), "d", causes,
                ),
            )
        },
        "RecalculationStore.find" to { tx -> jobs.store.find(tx, B, contractId(1), false) },
        "RecalculationStore.findByCause" to { tx ->
            jobs.store.findByCause(tx, B, contractId(1), RuleVersion("contract-package", "1"), contractId(1), 1, false)
        },
        "RecalculationStore.insert" to { tx -> jobs.store.insert(tx, B, job(1)) },
        "RecalculationStore.update" to { tx -> jobs.store.update(tx, B, job(1), 1) },
        "RecalculationStore.due" to { tx -> jobs.store.due(tx, B, Instant.EPOCH, 10) },
        "RecordStore.get" to { tx ->
            records.store.get(tx, B, records.table.name, listOf(TypedValue.Text("id")), LockMode.NONE)
        },
        "RecordStore.insert" to { tx ->
            records.store.insert(tx, B, records.table.name, Record(mapOf("id" to TypedValue.Text("id"))))
        },
        "RecordStore.insertIfAbsent" to { tx ->
            records.store.insertIfAbsent(tx, B, records.table.name, Record(mapOf("id" to TypedValue.Text("id"))))
        },
        "RecordStore.delete" to { tx ->
            records.store.delete(tx, B, records.table.name, listOf(TypedValue.Text("id")), Record(emptyMap()))
        },
        "RecordStore.count" to { tx -> records.store.count(tx, B, records.table.name, RecordQuery(limit = 10)) },
        "RecordStore.eraseTenant" to { tx -> records.store.eraseTenant(tx, B, 1) },
        "RecordStore.update" to { tx ->
            records.store.update(
                tx, B, records.table.name, listOf(TypedValue.Text("id")),
                Record(mapOf("id" to TypedValue.Text("id"))), Record(mapOf("note" to TypedValue.Text("x"))),
            )
        },
        "RecordStore.find" to { tx ->
            records.store.find(tx, B, records.table.name, RecordQuery(limit = 10))
        },
        "TenantRegistry.update" to { tx -> registry.store.update(tx, Tenant(B, TenantState.ACTIVE, 2,
            Instant.EPOCH), 1) },
        "CounterStore.lock" to { tx -> counters.store.lock(tx, B, CounterKey.Rights, CounterMode.READ) },
        "CounterStore.eraseTenant" to { tx -> counters.store.eraseTenant(tx, B, 1) },
        "CommandStore.lock" to { tx -> commands.store.lock(tx, B, commandKey(B)) },
        "CommandStore.put" to { tx ->
            val record = CommandRecord(commandKey(B), Instant.EPOCH, null, null, emptyList(), "{}", emptyList())
            commands.store.put(tx, B, record)
        },
        "CommandStore.dropDigests" to { tx -> commands.store.dropDigests(tx, B, contractId(1)) },
        "CommandStore.removeByCaller" to { tx ->
            commands.store.removeByCaller(tx, B, CommandCaller.Process(contractId(1)))
        },
        "CommandStore.purge" to { tx -> commands.store.purge(tx, B, Instant.EPOCH, 1) },
        "CommandStore.eraseTenant" to { tx -> commands.store.eraseTenant(tx, B, 1) },
    )

    /**
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-446 Nr. 3 a)
     */
    @TestFactory
    fun `jede Operation eines mandantengebundenen Speichers weist im Geltungsraum von A den Mandanten B ab`() =
        foreignCalls.map { (name, call) ->
            DynamicTest.dynamicTest(name) {
                val failure = assertThrows<ScopeViolation> {
                    objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> call(tx) }
                }
                assertEquals(false, failure.message.orEmpty().contains(B.value))
            }
        }

    /** @spec SPEC-441 Nr. 2 g) */
    @Test
    fun `in der Installation prueft ein mandantengebundener Speicher den Mandanten nicht`() {
        objects.unitOfWork.execute(TransactionScope.Installation) { tx ->
            objects.store.insertFixture(tx, B, contractObject(contractId(1), 1, "x", B))
        }
        val found = objects.unitOfWork.execute(TransactionScope.Installation) { tx ->
            objects.store.find(tx, B, OBJECT_TYPE, contractId(1), false)
        }
        assertEquals(contractObject(contractId(1), 1, "x", B), found)
    }

    /** @spec SPEC-441 Nr. 4 c) */
    @Test
    fun `ein belegter Schluessel des ObjectStore ist eine verletzte Eindeutigkeit und wird nicht ueberschrieben`() {
        objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            objects.store.insertFixture(tx, A, contractObject(contractId(1), 1, "eins"))
        }
        val violation = assertThrows<StoreViolation> {
            objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                objects.store.insertFixture(tx, A, contractObject(contractId(1), 1, "zwei"))
            }
        }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, violation.code)
        val kept = objects.unitOfWork.read(A) { tx -> objects.store.find(tx, A, OBJECT_TYPE, contractId(1), false) }
        assertEquals(contractObject(contractId(1), 1, "eins"), kept)
    }

    private fun relation(tenantId: TenantId, relationId: UUID) = RelationInstance(
        tenantId, relationId, "contract_relation", contractId(1), contractId(2), 1,
    )

    /**
     * Ein passender Wert vor einem unpassenden ändert nichts an der Abweisung.
     *
     * @spec SPEC-441 Nr. 4 a) (3)
     */
    @Test
    fun `pageByValue prueft jeden Suchwert, auch nach einem passenden`() {
        val form = PseudonymizedValue("T1." + "A".repeat(43))
        val text = TypedValue.Text("x")
        for ((attribute, values) in listOf(TOKEN_ATTRIBUTE to listOf(form, text), "name" to listOf(text, form))) {
            val failure = assertThrows<RuntimeException>(attribute) {
                objects.unitOfWork.read(A) { tx ->
                    objects.store.pageByValue(tx, A, STORE_OBJECT_TYPE, attribute, ValueMatch.COLUMN, values, null, 10)
                }
            }
            assertEquals(IllegalArgumentException::class.java, failure.javaClass)
        }
    }

    /**
     * Dieselbe `relationId` ein zweites Mal in A ist eine verletzte Eindeutigkeit mit der Art der Relation, in B
     * gelingt sie.
     *
     * @spec SPEC-441 Nr. 4 c)
     */
    @Test
    fun `eine belegte relationId ist im selben Mandanten verletzte Eindeutigkeit und in einem anderen frei`() {
        for (tenantId in listOf(A, B)) {
            objects.unitOfWork.inTenant(tenantId) { tx ->
                listOf(contractId(1), contractId(2)).forEach {
                    objects.store.insertFixture(tx, tenantId, contractObjectWith(it, 1, "x", tenantId = tenantId))
                }
                relations.store.insert(tx, tenantId, relation(tenantId, contractId(9)), fixtureOperationCauses)
            }
        }
        val violation = assertThrows<StoreViolation> {
            objects.unitOfWork.inTenant(A) { tx ->
                relations.store.insert(tx, A, relation(A, contractId(9)), fixtureOperationCauses)
            }
        }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, violation.code)
        assertEquals("contract_relation", violation.relationTypeId)
        val stored = objects.unitOfWork.read(B) { tx -> relations.store.find(tx, B, "contract_relation", contractId(9)) }
        assertEquals(relation(B, contractId(9)), stored)
    }

    /** @spec SPEC-441 Nr. 2 g) */
    @Test
    fun `die Meldung eines Fehlers des Geltungsraums nennt keinen Mandanten`() {
        val failure = assertThrows<ScopeViolation> {
            objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                objects.store.find(tx, TenantId("contract-secret"), OBJECT_TYPE, contractId(1), false)
            }
        }
        assertEquals(false, failure.message.orEmpty().contains("contract-secret"))
    }

    /**
     * Z10 am Double: Der Vermerk der offenen Transaktion gilt je Faden für jede Instanz desselben Speichers. Danach und
     * aus einem anderen Faden läuft derselbe Aufruf.
     *
     * @spec SPEC-441 Nr. 2 b)
     */
    @Test
    fun `eine offene Transaktion weist im selben Faden jede Instanz desselben Speichers ab`() {
        val database = MemoryDatabase()
        val open = MemoryUnitOfWork(database)
        val further = MemoryUnitOfWork(database)
        val scope = TransactionScope.Tenant(A)
        for (nested in listOf(open, further)) {
            var entered = false
            open.execute(scope) {
                assertThrows<IllegalStateException> { nested.execute(scope) { entered = true } }
                assertEquals("frei", inPeer { nested.execute(TransactionScope.Tenant(B)) { "frei" } })
            }
            assertEquals(false, entered)
            assertEquals("frei", nested.execute(scope) { "frei" })
        }
    }
}
