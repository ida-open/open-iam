package io.github.pt9912.openiam.blf.testing.engine

import io.github.pt9912.openiam.blf.api.ModuleUse
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.ModuleWriteUnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryModuleUseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.PeerUnitOfWork
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.assertThrows

class ModuleWriteUnitOfWorkTest {
    private val scopes = listOf(TransactionScope.Installation, TransactionScope.Tenant(ContractTenants.A))

    /**
     * @spec SPEC-428 Nr. 8 a) Jede Facharbeit beginnt mit dem Schutz derselben Bindung.
     * @spec SPEC-441 Nr. 2 i) Die bereits geschützte Transaktion erreicht die Arbeit im verlangten Raum.
     */
    @TestFactory
    fun `jeder Aufruf schützt die Arbeitstransaktion vor dem Eintritt in die Facharbeit`() =
        scopes.map { scope ->
            dynamicTest("Schutz vor der Arbeit in $scope") {
                val world = World()
                world.store.bind(world.names).use { binding ->
                    val protections = mutableListOf<Transaction>()
                    val observer = object : ModuleUse by binding {
                        override fun protect(tx: Transaction) {
                            binding.protect(tx)
                            protections += tx
                        }
                    }
                    val writer = ModuleWriteUnitOfWork(world.writer, observer)
                    repeat(2) {
                        val result = Any()
                        val actual = writer.execute(scope) { tx ->
                            assertSame(tx, protections.singleOrNull())
                            assertEquals(scope, tx.scope)
                            result
                        }
                        assertSame(result, actual)
                        protections.clear()
                        world.assertExclusion(false)
                    }
                }
            }
        }

    /**
     * @spec SPEC-428 Nr. 8 a) Eine geschlossene Bindung bleibt auch nach Neubindung unbrauchbar.
     * @spec SPEC-441 Nr. 2 i) Beide Versuche scheitern mit UNAVAILABLE vor der Facharbeit.
     */
    @TestFactory
    fun `nach dem Schließen erlaubt allein die neue Bindung die Arbeit`() =
        scopes.map { scope ->
            dynamicTest("Geschlossene Bindung vor und nach Neubindung in $scope") {
                val world = World()
                val binding = world.store.bind(world.names)
                val old = ModuleWriteUnitOfWork(world.writer, binding)
                binding.close()
                fun refused() {
                    val failure = assertThrows<TransactionFailed> {
                        old.execute<Unit>(scope) { error("Facharbeit trotz geschlossener Bindung") }
                    }
                    assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
                }
                refused()
                world.store.bind(world.names).use { fresh ->
                    refused()
                    val writer = ModuleWriteUnitOfWork(world.writer, fresh)
                    assertEquals(scope, writer.execute(scope) { it.scope })
                }
            }
        }

    /**
     * @spec SPEC-428 Nr. 8 a) Bereits geschützte Arbeit kann nach dem Schließen enden.
     * @spec SPEC-441 Nr. 2 a), e) und i) Beide Namen bleiben bis Commit bzw. Rollback geschützt.
     * Ergebnis oder Ausnahme erreichen den Aufrufer nach einmaliger Ausführung.
     */
    @TestFactory
    fun `nach dem Schließen blockieren beide Namen den Ausschluss bis zum Transaktionsende`() =
        scopes.flatMap { scope ->
            listOf(false, true).map { rollback ->
                val end = if (rollback) "Rollback" else "Commit"
                dynamicTest("Schutz bis $end in $scope") {
                    val world = World()
                    val binding = world.store.bind(world.names)
                    val writer = ModuleWriteUnitOfWork(world.writer, binding)
                    val failure = IllegalArgumentException()
                    val result = Any()
                    var calls = 0
                    val outcome = runCatching {
                        writer.execute(scope) {
                            calls++
                            binding.close()
                            world.assertExclusion(false)
                            if (rollback) throw failure
                            result
                        }
                    }
                    assertEquals(1, calls)
                    if (rollback) {
                        assertSame(failure, outcome.exceptionOrNull())
                    } else {
                        assertSame(result, outcome.getOrThrow())
                    }
                    world.assertExclusion(true)
                }
            }
        }

    private class World {
        private val database = MemoryDatabase()
        val writer = MemoryUnitOfWork(database)
        private val tool = PeerUnitOfWork(MemoryUnitOfWork(database))
        val store = MemoryModuleUseStore(database) { _, _ -> error("Keine Leerheitsprüfung") }
        val names = setOf("modul-a", "modul-b")

        fun assertExclusion(expected: Boolean) {
            for (name in names) {
                val excluded = tool.execute(TransactionScope.Installation) { tx -> store.tryExclude(tx, name) }
                assertEquals(expected, excluded, name)
            }
        }
    }
}
