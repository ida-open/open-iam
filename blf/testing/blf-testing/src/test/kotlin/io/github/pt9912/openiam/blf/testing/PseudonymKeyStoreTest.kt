package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealBinding
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealState
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Logik von `RecordPseudonymKeyStore` und `PseudonymSealBinding` über den Tabellen von
 * `blf-security` im Satzspeicher im Speicher ([SatzWelt]); die Schlüssel der Verwahrung liefert `MemoryPseudonymKeys`,
 * gebunden an die Fälle von `PseudonymKeyProvider` (`PseudonymContracts`).
 */
class PseudonymKeyStoreTest {
    private val welt = SatzWelt()
    private val tenant = TenantId("seal-main")
    private val other = TenantId("seal-other")
    private val scope = TransactionScope.Tenant(tenant)
    private val firstAt = Instant.parse("2029-03-14T10:12:34.123456789Z")
    private val laterAt = firstAt.plusNanos(1)
    private val firstSeal = PseudonymSealState("vault-first", firstAt)
    private val nextSeal = PseudonymSealState("vault-next", laterAt)

    /**
     * Ein Leser über einem neu aufgebauten Satzspeicher sieht die gebrauchten MAC-Kennungen (abgelöst, kompromittiert),
     * nicht die nie aktivierte und nicht die vernichtete; `compareAndSetKey` setzt nur gegen den erwarteten Stand, und
     * ein fremder Mandant ist außerhalb seines Geltungsraums `ScopeViolation` und in seinem leer.
     *
     * @spec SPEC-236 Nr. 4 c)
     * @spec SPEC-236 Nr. 4 d)
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `MAC Leser behält gebrauchte Kennungen über erneute Komposition und Mandantengrenze`() {
        val store = store()
        val former = PseudonymKeyRecord("prior", KeyPurpose.MAC, activatedAt = firstAt, version = 1)
        val retired = former.copy(retiredAt = laterAt, version = 2)
        val unused = PseudonymKeyRecord("introduced", KeyPurpose.MAC, version = 1)
        val destroyed = PseudonymKeyRecord("destroyed", KeyPurpose.MAC, revokedAt = firstAt,
            destroyedAt = laterAt, version = 1)
        val compromised = PseudonymKeyRecord("compromised", KeyPurpose.MAC, compromisedFrom = laterAt, version = 1)
        welt.unit.execute(scope) { tx ->
            assertEquals(emptySet<String>(), store.read(tx, tenant))
            assertNull(store.readSeal(tx, tenant))
            for (record in listOf(former, unused, destroyed, compromised)) {
                assertTrue(store.compareAndSetKey(tx, tenant, null, record))
            }
            assertTrue(store.compareAndSetKey(tx, tenant, former, retired))
            assertFalse(store.compareAndSetKey(tx, tenant, former, retired))
            assertFalse(store.compareAndSetKey(tx, tenant, null, former))
            val earlier = compromised.copy(compromisedFrom = firstAt, version = 2)
            assertTrue(store.compareAndSetKey(tx, tenant, compromised, earlier))
        }
        val reopened = store()
        welt.unit.execute(scope) { tx ->
            assertEquals(setOf("prior", "compromised"), reopened.read(tx, tenant))
            assertEquals(retired, reopened.readKey(tx, tenant, former.keyId))
            assertEquals(firstAt, reopened.readKey(tx, tenant, compromised.keyId)?.compromisedFrom)
            assertThrows<ScopeViolation> { reopened.read(tx, other) }
        }
        welt.unit.execute(TransactionScope.Tenant(other)) { tx ->
            assertEquals(emptySet<String>(), reopened.read(tx, other))
        }
    }

    /**
     * Die Erstbindung des Siegels rollt mit ihrer Transaktion zurück; eine Verwahrung mit anderem aktiven Schlüssel
     * ersetzt den gebundenen Stand nicht und ist `PSEUDONYMIZATION_UNAVAILABLE`, ohne einen Schlüssel zu vermerken; ist
     * der gebundene Schlüssel als abgelöst vermerkt, ist auch die passende Verwahrung `PSEUDONYMIZATION_UNAVAILABLE`.
     *
     * @spec SPEC-236 Nr. 7 a)
     * @spec SPEC-236 Nr. 7 b)
     */
    @Test
    fun `Erstbindung rollt zurück und ein abweichender Provider ersetzt keinen Siegelstand`() {
        val store = store()
        val binding = PseudonymSealBinding(store, provider(firstSeal))
        assertThrows<RollbackProbe> {
            welt.unit.execute(scope) { tx ->
                assertEquals(firstSeal, binding.acquire(tx, tenant))
                throw RollbackProbe()
            }
        }
        welt.unit.execute(scope) { tx -> assertNull(store.readSeal(tx, tenant)) }
        welt.unit.execute(scope) { tx -> assertEquals(firstSeal, binding.acquire(tx, tenant)) }
        val stale = PseudonymSealBinding(store(), provider(nextSeal))
        val mismatch = assertThrows<BlfException> { welt.unit.execute(scope) { tx -> stale.acquire(tx, tenant) } }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, mismatch.code)
        welt.unit.execute(scope) { tx ->
            assertEquals(firstSeal, store.readSeal(tx, tenant))
            assertEquals(emptyList<PseudonymKeyRecord>(), store.readKeys(tx, tenant))
        }
        val retired = PseudonymKeyRecord(firstSeal.keyId, KeyPurpose.VAULT, retiredAt = laterAt, version = 1)
        welt.unit.execute(scope) { tx -> assertTrue(store.compareAndSetKey(tx, tenant, null, retired)) }
        val obsolete = assertThrows<BlfException> { welt.unit.execute(scope) { tx -> binding.acquire(tx, tenant) } }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, obsolete.code)
    }

    private fun store() = RecordPseudonymKeyStore(MemoryRecordStore(null, SatzWelt.deklarationen))

    /** Verwahrung mit genau dem Siegelschlüssel [seal] als einzigem Schlüssel des Zwecks `VAULT`. */
    private fun provider(seal: PseudonymSealState) = MemoryPseudonymKeys(null).apply {
        introduce(tenant, seal.keyId, KeyPurpose.VAULT, 256, seal.validFrom)
    }

    private class RollbackProbe : RuntimeException()
}
