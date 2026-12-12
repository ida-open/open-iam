package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealBinding
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealState
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.PseudonymDefect
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Siegelschlüssel nach `SPEC-236` Nr. 5 und Nr. 7: `PseudonymSealBinding` und die Siegelzeile von
 * `RecordPseudonymKeyStore` über den Tabellen im Satzspeicher im Speicher ([SatzWelt]). Die Schlüssel liefert
 * `MemoryPseudonymKeys`; ein Provider, der einen Schlüssel mit Marke oder zu kurzer Länge als aktiv nennt, ist dasselbe
 * Double mit dem `PseudonymDefect`, der genau diese Zusage bricht. [Sicht] liegt über dem Satzspeicher, hält die
 * Sperrart jedes Lesens der Siegelzeile fest und spielt allein eine fehlend gelesene Siegelzeile ein.
 */
class PseudonymSiegelTest {
    private val welt = SatzWelt()
    private val sicht = Sicht(MemoryRecordStore(null, SatzWelt.deklarationen))
    private val store = RecordPseudonymKeyStore(sicht)
    private val firstAt = Instant.parse("2029-03-14T10:12:34.123456789Z")
    private val laterAt = firstAt.plusNanos(1)

    /**
     * `SPEC-236` Nr. 7 a): Liegt die Zeile vor und nennt `activeKeyId(VAULT)` ihren Schlüssel, fährt die Bindung fort
     * und liefert die Zeile, gelesen unter geteilter Sperre; das gilt ohne erfassten Stand des Schlüssels und mit einem
     * ohne `retiredAt`, `revokedAt`, `compromisedFrom` und `destroyedAt`.
     */
    @Test
    fun `vorhandene Zeile mit dem aktiven Schlüssel ohne erfasste Marke bindet unter geteilter Sperre`() {
        val tenant = TenantId("seal-continue")
        val seal = PseudonymSealState("vault-first", firstAt)
        val binding = PseudonymSealBinding(store, provider(tenant, seal))
        assertEquals(seal, bind(tenant, binding))
        sicht.sealLocks.clear()
        assertEquals(seal, bind(tenant, binding))
        assertTrue(LockMode.SHARED in sicht.sealLocks)
        record(tenant, PseudonymKeyRecord(seal.keyId, KeyPurpose.VAULT, activatedAt = firstAt, version = 1))
        sicht.sealLocks.clear()
        assertEquals(seal, bind(tenant, binding))
        assertTrue(LockMode.SHARED in sicht.sealLocks)
    }

    /**
     * `SPEC-236` Nr. 5: Ist `activeKeyId` nicht bestimmbar (kein aktiver `VAULT`-Schlüssel, Verwahrung nicht
     * erreichbar), endet die Bindung mit `PSEUDONYMIZATION_UNAVAILABLE` und legt keine Zeile an; eine vorhandene Zeile
     * bleibt.
     */
    @Test
    fun `ohne bestimmbaren aktiven Schlüssel ist die Bindung PSEUDONYMIZATION_UNAVAILABLE`() {
        val withoutVault = TenantId("seal-no-vault")
        val onlyMac = MemoryPseudonymKeys(null).apply {
            introduce(withoutVault, "mac-only", KeyPurpose.MAC, 256, firstAt)
        }
        assertUnavailable(withoutVault, PseudonymSealBinding(store, onlyMac))
        assertNull(seal(withoutVault))

        val unreachable = TenantId("seal-unreachable")
        val seal = PseudonymSealState("vault-first", firstAt)
        val keys = provider(unreachable, seal)
        val binding = PseudonymSealBinding(store, keys)
        keys.setReachable(false)
        assertUnavailable(unreachable, binding)
        assertNull(seal(unreachable))
        keys.setReachable(true)
        assertEquals(seal, bind(unreachable, binding))
        keys.setReachable(false)
        assertUnavailable(unreachable, binding)
        assertEquals(seal, seal(unreachable))
    }

    /**
     * `SPEC-236` Nr. 5: Nennt der Provider einen Schlüssel mit `retiredAt`, `revokedAt`, `compromisedFrom` oder
     * `destroyedAt` als aktiv, ist `activeKeyId` nicht bestimmbar: `PSEUDONYMIZATION_UNAVAILABLE`, ohne Zeile.
     */
    @Test
    fun `ein vom Provider als aktiv genannter Schlüssel mit Marke ist PSEUDONYMIZATION_UNAVAILABLE`() {
        val marks = listOf<Triple<String, PseudonymDefect, (MemoryPseudonymKeys, TenantId) -> Unit>>(
            Triple("retired", PseudonymDefect.ACTIVE_KEY_IGNORES_RETIREMENT) { k, t -> k.retire(t, KEY, laterAt) },
            Triple("revoked", PseudonymDefect.ACTIVE_KEY_IGNORES_REVOCATION) { k, t -> k.revoke(t, KEY, laterAt) },
            Triple("compromised", PseudonymDefect.ACTIVE_KEY_IGNORES_REVOCATION) { k, t ->
                k.compromise(t, KEY, laterAt)
            },
            Triple("destroyed", PseudonymDefect.ACTIVE_KEY_IGNORES_DESTRUCTION) { k, t ->
                k.confirmDestruction(t)
                k.destroyKeys(t)
            },
        )
        for ((name, defect, mark) in marks) {
            val tenant = TenantId("seal-provider-$name")
            val keys = MemoryPseudonymKeys(defect).apply { introduce(tenant, KEY, KeyPurpose.VAULT, 256, firstAt) }
            mark(keys, tenant)
            assertEquals(KEY, keys.activeKeyId(tenant, KeyPurpose.VAULT), name)
            assertUnavailable(tenant, PseudonymSealBinding(store, keys))
            assertNull(seal(tenant), name)
        }
    }

    /**
     * `SPEC-236` Nr. 7 a): Trägt der erfasste Stand des Schlüssels der Zeile `revokedAt`, `compromisedFrom` oder
     * `destroyedAt`, endet die Bindung mit `PSEUDONYMIZATION_UNAVAILABLE`, auch wenn `activeKeyId` ihn nennt.
     */
    @Test
    fun `erfasster Stand des Siegelschlüssels mit Marke ist PSEUDONYMIZATION_UNAVAILABLE`() {
        val marks = listOf(
            "revoked" to PseudonymKeyRecord(KEY, KeyPurpose.VAULT, revokedAt = laterAt, version = 1),
            "compromised" to PseudonymKeyRecord(KEY, KeyPurpose.VAULT, compromisedFrom = laterAt, version = 1),
            "destroyed" to PseudonymKeyRecord(KEY, KeyPurpose.VAULT, destroyedAt = laterAt, version = 1),
        )
        for ((name, recorded) in marks) {
            val tenant = TenantId("seal-recorded-$name")
            val seal = PseudonymSealState(KEY, firstAt)
            val binding = PseudonymSealBinding(store, provider(tenant, seal))
            assertEquals(seal, bind(tenant, binding), name)
            record(tenant, recorded)
            assertUnavailable(tenant, binding)
        }
    }

    /**
     * `SPEC-244` mit `SPEC-236` Nr. 3 und Nr. 5: Ein Schlüssel unter 128 Bit ist nie aktiv; nennt ihn der Provider mit
     * 127 Bit doch, ist die Bindung `PSEUDONYMIZATION_UNAVAILABLE`. Mit genau 128 Bit bindet sie.
     */
    @Test
    fun `ein Schlüssel mit 127 Bit bindet nicht, einer mit 128 Bit bindet`() {
        val short = TenantId("seal-127")
        val shortKeys = MemoryPseudonymKeys(PseudonymDefect.ACTIVE_KEY_IGNORES_SIZE).apply {
            introduce(short, KEY, KeyPurpose.VAULT, 127, firstAt)
        }
        assertEquals(KEY, shortKeys.activeKeyId(short, KeyPurpose.VAULT))
        assertUnavailable(short, PseudonymSealBinding(store, shortKeys))
        assertNull(seal(short))

        val minimal = TenantId("seal-128")
        val minimalKeys = MemoryPseudonymKeys(null).apply {
            introduce(minimal, KEY, KeyPurpose.VAULT, 128, firstAt)
        }
        assertEquals(PseudonymSealState(KEY, firstAt), bind(minimal, PseudonymSealBinding(store, minimalKeys)))
    }

    /**
     * `SPEC-236` Nr. 7 b): Von zwei gleichzeitigen Erstbindungen gelingt eine, die andere wird einmal wiederholt wie
     * bei einem doppelten Suchschlüssel (`SPEC-237` Nr. 4): ohne Teilzustand zurückgerollt, und die Wiederholung
     * findet die Zeile. Lesart: Die Bindung beendet den Versuch der anderen mit `TransactionFailed` der Art
     * `CONFLICT`, auf den der Anwendungsfall `work` neu ausführt (`SPEC-441` Nr. 2 d) und e)); die Grenze auf eine
     * Wiederholung und `PSEUDONYMIZATION_UNAVAILABLE` danach trägt der Anwendungsfall, nicht die Bindung. Das gilt, ob
     * die andere die Zeile ohne Sperre fehlend las oder auch unter ausschließlicher Sperre bis zum Anlegen. Die
     * Wiederholung prüft die gefundene Zeile nach Nr. 7 a): Nennt der Provider der anderen ihren Schlüssel, bindet sie
     * die Zeile; nennt er einen anderen, endet sie mit `PSEUDONYMIZATION_UNAVAILABLE`. Die Zeile bleibt die der
     * ersten.
     */
    @Test
    fun `die Verliererin einer Erstbindung endet mit CONFLICT, und ihre Wiederholung findet die Zeile`() {
        for (hiddenReads in listOf(1, 3)) {
            val tenant = TenantId("seal-race-$hiddenReads")
            val winner = PseudonymSealState("vault-winner", firstAt)
            assertEquals(winner, bind(tenant, PseudonymSealBinding(store, provider(tenant, winner))))
            val sameView = PseudonymSealBinding(store, provider(tenant, winner))
            val otherView = PseudonymSealBinding(store, provider(tenant, PseudonymSealState("vault-loser", laterAt)))
            for ((loser, repeated) in listOf(sameView to winner, otherView to null)) {
                sicht.hiddenSealReads = hiddenReads
                val first = assertThrows<TransactionFailed> { bind(tenant, loser) }
                assertEquals(TransactionFailed.Kind.CONFLICT, first.kind, "$hiddenReads")
                assertEquals(0, sicht.hiddenSealReads, "$hiddenReads")
                assertEquals(winner, seal(tenant))
                if (repeated == null) assertUnavailable(tenant, loser) else assertEquals(repeated, bind(tenant, loser))
                assertEquals(winner, seal(tenant))
            }
        }
    }

    /**
     * `SPEC-236` Nr. 7 d): Eine vorhandene Zeile ändert der Abgleich unter ausschließlicher Sperre allein auf einen
     * Schlüssel mit späterem `validFrom` und ohne erfasstes `retiredAt`, `revokedAt`, `compromisedFrom` oder
     * `destroyedAt`; gegen eine Zeile, die nicht der erwarteten entspricht, wirkt er nicht. Nr. 7 a): Danach bindet die
     * Instanz, deren Provider den neuen nennt, und keine siegelt mehr unter dem bisherigen.
     */
    @Test
    fun `der Abgleich ersetzt die Zeile allein durch einen späteren Schlüssel ohne erfasste Marke`() {
        val tenant = TenantId("seal-switch")
        val first = PseudonymSealState("vault-first", firstAt)
        assertEquals(first, bind(tenant, PseudonymSealBinding(store, provider(tenant, first))))
        val refusals = listOf(
            PseudonymKeyRecord("vault-same", KeyPurpose.VAULT, version = 1) to firstAt,
            PseudonymKeyRecord("vault-early", KeyPurpose.VAULT, version = 1) to firstAt.minusNanos(1),
            PseudonymKeyRecord("vault-retired", KeyPurpose.VAULT, retiredAt = laterAt, version = 1) to laterAt,
            PseudonymKeyRecord("vault-revoked", KeyPurpose.VAULT, revokedAt = laterAt, version = 1) to laterAt,
            Pair(
                PseudonymKeyRecord("vault-compromised", KeyPurpose.VAULT, compromisedFrom = laterAt, version = 1),
                laterAt,
            ),
            PseudonymKeyRecord("vault-destroyed", KeyPurpose.VAULT, destroyedAt = laterAt, version = 1) to laterAt,
        )
        for ((recorded, validFrom) in refusals) {
            record(tenant, recorded)
            val target = PseudonymSealState(recorded.keyId, validFrom)
            refused(tenant, recorded.keyId) { tx -> store.compareAndSetSeal(tx, tenant, first, target) }
            assertEquals(first, seal(tenant), recorded.keyId)
        }
        val next = PseudonymSealState("vault-next", laterAt)
        record(tenant, PseudonymKeyRecord(next.keyId, KeyPurpose.VAULT, version = 1))
        val stale = PseudonymSealState("vault-other", firstAt)
        refused(tenant, "veraltete Zeile") { tx -> store.compareAndSetSeal(tx, tenant, stale, next) }
        assertEquals(first, seal(tenant))
        sicht.sealLocks.clear()
        assertTrue(welt.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            store.compareAndSetSeal(tx, tenant, first, next)
        })
        assertEquals(LockMode.EXCLUSIVE, sicht.sealLocks.first())
        assertEquals(next, seal(tenant))
        assertEquals(next, bind(tenant, PseudonymSealBinding(store, provider(tenant, next))))
        assertUnavailable(tenant, PseudonymSealBinding(store, provider(tenant, first)))
    }

    /**
     * `SPEC-441` Nr. 2 g) mit LH-FA-36: Die Siegelzeile eines Mandanten ist aus dem Geltungsraum eines anderen weder zu
     * lesen noch zu setzen noch zu binden (`ScopeViolation`); jeder Mandant hält seine eigene Zeile.
     */
    @Test
    fun `die Siegelzeile eines Mandanten bleibt aus dem Geltungsraum eines anderen unerreichbar`() {
        val owner = TenantId("seal-owner")
        val other = TenantId("seal-neighbour")
        val ownerSeal = PseudonymSealState("vault-owner", firstAt)
        val otherSeal = PseudonymSealState("vault-neighbour", laterAt)
        val ownerBinding = PseudonymSealBinding(store, provider(owner, ownerSeal))
        assertEquals(ownerSeal, bind(owner, ownerBinding))
        assertEquals(otherSeal, bind(other, PseudonymSealBinding(store, provider(other, otherSeal))))
        welt.unit.execute(TransactionScope.Tenant(other)) { tx ->
            assertThrows<ScopeViolation> { store.readSeal(tx, owner) }
            assertThrows<ScopeViolation> { store.compareAndSetSeal(tx, owner, ownerSeal, otherSeal) }
            assertThrows<ScopeViolation> { ownerBinding.acquire(tx, owner) }
        }
        assertEquals(ownerSeal, seal(owner))
        assertEquals(otherSeal, seal(other))
    }

    private fun bind(tenant: TenantId, binding: PseudonymSealBinding): PseudonymSealState =
        welt.unit.execute(TransactionScope.Tenant(tenant)) { tx -> binding.acquire(tx, tenant) }

    private fun seal(tenant: TenantId): PseudonymSealState? =
        welt.unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.readSeal(tx, tenant) }

    private fun record(tenant: TenantId, recorded: PseudonymKeyRecord) = assertTrue(
        welt.unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.compareAndSetKey(tx, tenant, null, recorded) },
    )

    private fun assertUnavailable(tenant: TenantId, binding: PseudonymSealBinding) {
        val failure = assertThrows<BlfException> { bind(tenant, binding) }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.code)
    }

    /** Ohne Erfolg: `false` oder eine Ausnahme der Vorbedingung; die Form der Abweisung legt `SPEC-236` nicht fest. */
    private fun refused(tenant: TenantId, name: String, attempt: (Transaction) -> Boolean) {
        val result = try {
            welt.unit.execute(TransactionScope.Tenant(tenant)) { tx -> attempt(tx) }
        } catch (_: IllegalArgumentException) {
            false
        }
        assertFalse(result, name)
    }

    /** Verwahrung mit genau dem Siegelschlüssel [seal] als einzigem Schlüssel des Zwecks `VAULT` von [tenant]. */
    private fun provider(tenant: TenantId, seal: PseudonymSealState) = MemoryPseudonymKeys(null).apply {
        introduce(tenant, seal.keyId, KeyPurpose.VAULT, 256, seal.validFrom)
    }

    /**
     * Reicht jeden Aufruf an [inner] weiter und hält die Sperrart jedes Lesens der Siegelzeile fest. Solange
     * [hiddenSealReads] größer als null ist, liefert ein Lesen der Siegelzeile `null`, ohne [inner] zu fragen, wie vor
     * dem Commit einer anderen Transaktion, und zählt [hiddenSealReads] herunter.
     */
    private class Sicht(private val inner: RecordStore) : RecordStore by inner {
        val sealLocks = mutableListOf<LockMode>()
        var hiddenSealReads = 0

        override fun get(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
        ): Record? {
            if (table != SEAL_TABLE) return inner.get(tx, tenantId, table, key, lock)
            sealLocks += lock
            if (hiddenSealReads > 0) {
                hiddenSealReads--
                return null
            }
            return inner.get(tx, tenantId, table, key, lock)
        }
    }

    private companion object {
        const val KEY = "vault-key"
        const val SEAL_TABLE = "blf_pseudonym_seal_state"
    }
}
