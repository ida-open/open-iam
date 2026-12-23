package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.assertThrows

/** Das `limit` jeder löschenden Operation der Testdoubles. Den Tresor hält `PseudonymVaultContract`. */
class MemoryErasureLimitTest {
    /**
     * Eine löschende Operation über zwei Datensätzen von A: `limit` 0 und −1 ergeben einen Programmfehler, `limit` 1
     * entfernt danach genau einen, und der Rest nennt den anderen; vor `limit` 1 fehlt also keiner.
     *
     * @spec SPEC-441 Nr. 4 d)
     * @spec SPEC-446 Nr. 3 i)
     */
    @TestFactory
    fun `jede löschende Operation weist ein limit unter 1 ohne Wirkung ab und entfernt mit 1 einen Datensatz`() =
        World().erasures.keys.map { name ->
            DynamicTest.dynamicTest(name) {
                val world = World()
                val erasure = world.erasures.getValue(name)
                fun erase(limit: Int) = world.objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    erasure.erase(tx, limit)
                }
                world.objects.unitOfWork.inTenant(A, erasure.seed)
                for (limit in listOf(0, -1)) {
                    val failure = assertThrows<RuntimeException>("$name mit $limit") { erase(limit) }
                    assertEquals(IllegalArgumentException::class.java, failure.javaClass)
                }
                assertEquals(1, erase(1))
                assertEquals(1, erase(100))
                assertEquals(0, erase(1))
            }
        }

    private class Erasure(val seed: (Transaction) -> Unit, val erase: (Transaction, Int) -> Int)

    private class World {
        private val persistence = MemoryPersistence()
        val objects = persistence.objectStore()
        private val relations = persistence.relationStore()
        private val outbox = persistence.outboxStore()
        private val jobs = persistence.recalculationStore()
        private val records = persistence.recordStore()
        private val counters = persistence.counterStore()
        private val commands = persistence.commandStore()
        private val pair = listOf(contractId(1), contractId(2))
        val erasures: Map<String, Erasure> = linkedMapOf(
            "ObjectStore.eraseTenant" to Erasure({ tx ->
                pair.forEach { objects.store.insertFixture(tx, A, contractObject(it, 1, "x")) }
            }) { tx, limit -> objects.store.eraseTenant(tx, A, limit) },
            "ObjectStore.removeForms" to Erasure({ tx ->
                // Eine Form des geltenden Stands und dieselbe unter ihrem Wert.
                val forms = formsOf(contractForm(KEY_ONE, "a"))
                objects.store.insertFixture(tx, A, contractObjectWith(pair[0], 1, "x").carrying(forms), forms)
            }) { tx, limit -> objects.store.removeForms(tx, A, STORE_OBJECT_TYPE, FORM_ATTRIBUTE, KEY_ONE, limit) },
            "RelationStore.eraseTenant" to Erasure({ tx ->
                pair.forEach { objects.store.insertFixture(tx, A, contractObjectWith(it, 1, "x")) }
                pair.forEach {
                    val relation = RelationInstance(A, it, "contract_relation", pair[0], pair[1], 1)
                    relations.store.insert(tx, A, relation, fixtureOperationCauses)
                }
            }) { tx, limit -> relations.store.eraseTenant(tx, A, limit) },
            "StandCauseStore.eraseTenant" to Erasure({ tx ->
                objects.store.insertFixture(tx, A, contractObject(contractId(1), 1, "x"))
            }) { tx, limit -> MemoryStandCauseStore().eraseTenant(tx, A, limit) },
            "CounterStore.eraseTenant" to Erasure({ tx ->
                listOf(CounterKey.Rights, CounterKey.Package("p")).forEach {
                    counters.store.lock(tx, A, it, CounterMode.ADVANCE)
                }
            }) { tx, limit -> counters.store.eraseTenant(tx, A, limit) },
            "OutboxStore.eraseTenant" to Erasure({ tx ->
                pair.forEach { outbox.store.append(tx, A, outboxEntry(it, "x")) }
            }) { tx, limit -> outbox.store.eraseTenant(tx, A, limit) },
            "OutboxStore.purgeSent" to Erasure({ tx ->
                pair.forEach {
                    outbox.store.append(tx, A, outboxEntry(it, "x"))
                    outbox.store.markSent(tx, A, it, OUTBOX_AT)
                }
            }) { tx, limit -> outbox.store.purgeSent(tx, A, OUTBOX_FUTURE, limit) },
            "RecalculationStore.eraseTenant" to Erasure({ tx ->
                listOf(1L, 2L).forEach { jobs.store.insert(tx, A, job(it)) }
            }) { tx, limit -> jobs.store.eraseTenant(tx, A, limit) },
            "CommandStore.eraseTenant" to Erasure(::putCommands) { tx, limit ->
                commands.store.eraseTenant(tx, A, limit)
            },
            "CommandStore.purge" to Erasure(::putCommands) { tx, limit ->
                commands.store.purge(tx, A, OUTBOX_FUTURE, limit)
            },
            "RecordStore.eraseTenant" to Erasure({ tx ->
                listOf("a", "b").forEach {
                    records.store.insert(tx, A, records.table.name, Record(mapOf("id" to TypedValue.Text(it))))
                }
            }) { tx, limit -> records.store.eraseTenant(tx, A, limit) },
        )

        private fun putCommands(tx: Transaction) = listOf("a", "b").forEach {
            val key = CommandKey(A, CommandCaller.Principal("https://idp", "p"), "op", it)
            commands.store.put(tx, A, CommandRecord(key, Instant.EPOCH, null, null, emptyList(), "{}", emptyList()))
        }

        private fun job(id: Long) = RecalculationJob(
            tenantId = A, jobId = contractId(id), objectId = contractId(id), typeId = OBJECT_TYPE,
            ruleVersion = RuleVersion("contract-package", "1"), causeId = contractId(id), causeVersion = 1,
            causes = OUTBOX_CAUSES, status = RecalculationStatus.PENDING, attempts = 0, nextRunAt = Instant.EPOCH,
            leaseVersion = 1, leaseUntil = null,
        )
    }
}
