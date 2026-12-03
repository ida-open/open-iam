package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import io.github.pt9912.openiam.blf.testing.memory.MemoryUniquenessViolation
import io.github.pt9912.openiam.blf.testing.memory.ScopeMismatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die Testdoubles halten, was die Spezifikation für jeden Speicher festlegt und kein Fall prüft. */
class MemoryDoublesTest {
    private val persistence = MemoryPersistence()
    private val objects = persistence.objectStore()

    @Test
    fun `ein mandantengebundener Speicher weist im Geltungsraum des Mandanten einen anderen Mandanten ab`() {
        assertThrows<ScopeMismatch> {
            objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                objects.store.insert(tx, B, contractObject(contractId(1), 1, "x"))
            }
        }
        assertThrows<ScopeMismatch> {
            objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                objects.store.find(tx, B, OBJECT_TYPE, contractId(1), false)
            }
        }
    }

    @Test
    fun `in der Installation prueft ein mandantengebundener Speicher den Mandanten nicht`() {
        objects.unitOfWork.execute(TransactionScope.Installation) { tx ->
            objects.store.insert(tx, B, contractObject(contractId(1), 1, "x"))
        }
        val found = objects.unitOfWork.execute(TransactionScope.Installation) { tx ->
            objects.store.find(tx, B, OBJECT_TYPE, contractId(1), false)
        }
        assertEquals(contractObject(contractId(1), 1, "x"), found)
    }

    @Test
    fun `ein belegter Schluessel des ObjectStore ist eine verletzte Eindeutigkeit und wird nicht ueberschrieben`() {
        objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            objects.store.insert(tx, A, contractObject(contractId(1), 1, "eins"))
        }
        assertThrows<MemoryUniquenessViolation> {
            objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                objects.store.insert(tx, A, contractObject(contractId(1), 1, "zwei"))
            }
        }
        val kept = objects.unitOfWork.read(A) { tx -> objects.store.find(tx, A, OBJECT_TYPE, contractId(1), false) }
        assertEquals(contractObject(contractId(1), 1, "eins"), kept)
    }

    @Test
    fun `die Meldung eines Fehlers des Geltungsraums nennt keinen Mandanten`() {
        val failure = assertThrows<ScopeMismatch> {
            objects.unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                objects.store.find(tx, TenantId("contract-secret"), OBJECT_TYPE, contractId(1), false)
            }
        }
        assertEquals(false, failure.message.orEmpty().contains("contract-secret"))
    }
}
