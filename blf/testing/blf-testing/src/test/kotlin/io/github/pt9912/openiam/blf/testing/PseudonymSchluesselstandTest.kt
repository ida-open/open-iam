package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Erfasster Schlüsselstand nach `SPEC-236` Nr. 4 und 5: die Schlüsselzeilen von `RecordPseudonymKeyStore` über den
 * Tabellen im Satzspeicher im Speicher ([SatzWelt]). „Abgewiesen“ heißt: kein Erfolg, `false` oder eine Ausnahme der
 * Vorbedingung, deren Form `SPEC-236` nicht festlegt, und der gespeicherte Stand bleibt.
 */
class PseudonymSchluesselstandTest {
    private val welt = SatzWelt()
    private val store = RecordPseudonymKeyStore(MemoryRecordStore(null, SatzWelt.deklarationen))
    private val tenant = TenantId("key-state")
    private val first = Instant.parse("2029-03-14T10:12:34.123456789Z")
    private val second = first.plusNanos(1)

    /**
     * `SPEC-236` Nr. 4 b): Der Stand wächst allein. Je Feld `activatedAt`, `retiredAt`, `revokedAt` und `destroyedAt`
     * wird ein bisher fehlender Wert erfasst und ein erfasster beibehalten; ihn zu überschreiben oder zu entfernen ist
     * abgewiesen.
     */
    @Test
    fun `je Zeitfeld wird ein fehlender Wert erfasst und ein erfasster weder überschrieben noch entfernt`() {
        val fields = listOf<Pair<String, (PseudonymKeyRecord, Instant?) -> PseudonymKeyRecord>>(
            "activated" to { r, t -> r.copy(activatedAt = t) },
            "retired" to { r, t -> r.copy(retiredAt = t) },
            "revoked" to { r, t -> r.copy(revokedAt = t) },
            "destroyed" to { r, t -> r.copy(destroyedAt = t) },
        )
        for ((name, set) in fields) {
            val base = PseudonymKeyRecord("mac-$name", KeyPurpose.MAC, version = 1)
            assertTrue(write(null, base), name)
            val recorded = set(base, first).copy(version = 2)
            assertTrue(write(base, recorded), "$name erfassen")
            val kept = recorded.copy(version = 3)
            assertTrue(write(recorded, kept), "$name beibehalten")
            refused("$name überschreiben") { write(kept, set(kept, second).copy(version = 4)) }
            refused("$name entfernen") { write(kept, set(kept, null).copy(version = 4)) }
            assertEquals(kept, stored(kept.keyId), name)
        }
    }

    /**
     * `SPEC-236` Nr. 4 b): Erfasst werden ein bisher fehlendes und ein früheres `compromisedFrom`; derselbe Wert bleibt;
     * ein späteres oder das Entfernen ist abgewiesen.
     */
    @Test
    fun `compromisedFrom wird erfasst und vorverlegt, nicht später gesetzt und nicht entfernt`() {
        val base = PseudonymKeyRecord("mac-compromised", KeyPurpose.MAC, version = 1)
        assertTrue(write(null, base))
        val recorded = base.copy(compromisedFrom = second, version = 2)
        assertTrue(write(base, recorded))
        val earlier = recorded.copy(compromisedFrom = first, version = 3)
        assertTrue(write(recorded, earlier))
        val same = earlier.copy(version = 4)
        assertTrue(write(earlier, same))
        refused("später") { write(same, same.copy(compromisedFrom = second, version = 5)) }
        refused("entfernen") { write(same, same.copy(compromisedFrom = null, version = 5)) }
        assertEquals(same, stored(same.keyId))
    }

    /**
     * `SPEC-236` Nr. 4 c): Compare-and-Set auf `version`; eine Fortschreibung um eins wirkt. Lesart: Compare-and-Set auf
     * `version` verlangt, dass jede Fortschreibung `version` ändert; eine ohne Änderung ist abgewiesen.
     */
    @Test
    fun `eine Fortschreibung ohne neue version ist abgewiesen, eine um eins wirkt`() {
        val base = PseudonymKeyRecord("mac-version", KeyPurpose.MAC, version = 1)
        assertTrue(write(null, base))
        refused("version gleich") { write(base, base.copy(retiredAt = first)) }
        assertEquals(base, stored(base.keyId))
        val next = base.copy(retiredAt = first, version = 2)
        assertTrue(write(base, next))
        assertEquals(next, stored(base.keyId))
    }

    /**
     * `SPEC-236` Nr. 4 b): Ein Schlüssel mit erfasstem `retiredAt`, `revokedAt`, `compromisedFrom` oder `destroyedAt`
     * wird nicht mehr als aktiviert erfasst. Eine Marke wird dagegen erfasst, ob der Schlüssel aktiviert war oder nie.
     */
    @Test
    fun `nach einer erfassten Marke wird keine Aktivierung erfasst, eine Marke nach der Aktivierung schon`() {
        val marked = listOf(
            PseudonymKeyRecord("vault-retired", KeyPurpose.VAULT, retiredAt = first, version = 1),
            PseudonymKeyRecord("vault-revoked", KeyPurpose.VAULT, revokedAt = first, version = 1),
            PseudonymKeyRecord("vault-compromised", KeyPurpose.VAULT, compromisedFrom = first, version = 1),
            PseudonymKeyRecord("vault-destroyed", KeyPurpose.VAULT, destroyedAt = first, version = 1),
        )
        for (record in marked) {
            assertTrue(write(null, record), record.keyId)
            refused(record.keyId) { write(record, record.copy(activatedAt = second, version = 2)) }
            assertEquals(record, stored(record.keyId))
        }
        val active = PseudonymKeyRecord("vault-active", KeyPurpose.VAULT, activatedAt = first, version = 1)
        assertTrue(write(null, active))
        assertTrue(write(active, active.copy(retiredAt = second, version = 2)))
        val introduced = PseudonymKeyRecord("vault-introduced", KeyPurpose.VAULT, version = 1)
        assertTrue(write(null, introduced))
        assertTrue(write(introduced, introduced.copy(revokedAt = second, version = 2)))
    }

    /**
     * `SPEC-236` Nr. 4 und Nr. 5: Der Bestand führt einen Datensatz je `keyId`, und die gebrauchten `MAC`-Schlüssel
     * (ohne `destroyedAt`, mit `activatedAt`) liest der Leser vollständig, auch über mehr Schlüssel als eine Seite.
     */
    @Test
    fun `Bestand und gebrauchte Kennungen werden über mehr als eine Seite vollständig gelesen`() {
        val records = (0 until 150).map { index ->
            val activated = if (index % 2 == 0) first else null
            PseudonymKeyRecord("mac-%03d".format(index), KeyPurpose.MAC, activatedAt = activated, version = 1)
        }
        inTenant { tx -> records.forEach { assertTrue(store.compareAndSetKey(tx, tenant, null, it)) } }
        inTenant { tx ->
            assertEquals(records.toSet(), store.readKeys(tx, tenant).toSet())
            assertEquals(150, store.readKeys(tx, tenant).size)
            assertEquals(records.filter { it.activatedAt != null }.map { it.keyId }.toSet(), store.read(tx, tenant))
        }
    }

    /**
     * `SPEC-441` Nr. 2 g) mit LH-FA-36: Der erfasste Stand eines Mandanten ist aus dem Geltungsraum eines anderen weder
     * zu lesen noch zu schreiben (`ScopeViolation`); keiner der beiden Bestände ändert sich.
     */
    @Test
    fun `der erfasste Stand eines Mandanten bleibt aus dem Geltungsraum eines anderen unerreichbar`() {
        val other = TenantId("key-state-neighbour")
        val record = PseudonymKeyRecord("mac-owned", KeyPurpose.MAC, activatedAt = first, version = 1)
        assertTrue(write(null, record))
        welt.unit.execute(TransactionScope.Tenant(other)) { tx ->
            assertThrows<ScopeViolation> { store.readKey(tx, tenant, record.keyId) }
            assertThrows<ScopeViolation> { store.readKeys(tx, tenant) }
            assertThrows<ScopeViolation> {
                store.compareAndSetKey(tx, tenant, record, record.copy(retiredAt = second, version = 2))
            }
            assertNull(store.readKey(tx, other, record.keyId))
        }
        assertEquals(record, stored(record.keyId))
    }

    private fun <T> inTenant(work: (Transaction) -> T): T = welt.unit.execute(TransactionScope.Tenant(tenant), work)

    private fun write(expected: PseudonymKeyRecord?, next: PseudonymKeyRecord): Boolean =
        inTenant { tx -> store.compareAndSetKey(tx, tenant, expected, next) }

    private fun stored(keyId: String): PseudonymKeyRecord? = inTenant { tx -> store.readKey(tx, tenant, keyId) }

    private fun refused(name: String, attempt: () -> Boolean) {
        val result = try {
            attempt()
        } catch (_: IllegalArgumentException) {
            false
        }
        assertFalse(result, name)
    }
}
