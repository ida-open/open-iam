package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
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
 * Siegelschlüssel: `PseudonymSealBinding` und die Siegelzeile von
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
     * Liegt die Zeile vor und nennt `activeKeyId(VAULT)` ihren Schlüssel, fährt die Bindung fort
     * und liefert die Zeile, gelesen unter geteilter Sperre; das gilt ohne erfassten Stand des Schlüssels und mit einem
     * ohne `retiredAt`, `revokedAt`, `compromisedFrom` und `destroyedAt`.
     *
     * @spec SPEC-236 Nr. 7 a)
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
     * Ist `activeKeyId` nicht bestimmbar (kein aktiver `VAULT`-Schlüssel, Verwahrung nicht
     * erreichbar), endet die Bindung mit `PSEUDONYMIZATION_UNAVAILABLE` und legt keine Zeile an; eine vorhandene Zeile
     * bleibt.
     *
     * @spec SPEC-236 Nr. 5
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
     * Nennt der Provider einen Schlüssel mit `retiredAt`, `revokedAt`, `compromisedFrom` oder
     * `destroyedAt` als aktiv, ist `activeKeyId` nicht bestimmbar: `PSEUDONYMIZATION_UNAVAILABLE`, ohne Zeile.
     *
     * @spec SPEC-236 Nr. 5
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
     * Trägt der erfasste Stand des Schlüssels der Zeile `revokedAt`, `compromisedFrom` oder
     * `destroyedAt`, endet die Bindung mit `PSEUDONYMIZATION_UNAVAILABLE`, auch wenn `activeKeyId` ihn nennt.
     *
     * @spec SPEC-236 Nr. 7 a)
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
     * Ein Schlüssel unter 128 Bit ist nie aktiv; nennt ihn der Provider mit
     * 127 Bit doch, ist die Bindung `PSEUDONYMIZATION_UNAVAILABLE`. Mit genau 128 Bit bindet sie.
     *
     * @spec SPEC-244
     * @spec SPEC-236 Nr. 3
     * @spec SPEC-236 Nr. 5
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
     * Von zwei gleichzeitigen Erstbindungen gelingt eine; die andere endet ohne Teilzustand mit
     * `TransactionFailed` der Art `CONFLICT`, auch wenn sie die Zeile bis zum Anlegen fehlend las, hier ohne Sperre
     * oder auch unter ausschließlicher Sperre. Ihre Wiederholung, die der Anwendungsfall der Mutation ausführt, prüft
     * die gefundene Zeile nach a): Nennt der Provider der anderen ihren Schlüssel, bindet sie die Zeile; nennt er einen
     * anderen, endet sie mit `PSEUDONYMIZATION_UNAVAILABLE`. Die Zeile bleibt die der ersten.
     *
     * @spec SPEC-236 Nr. 7 b)
     * @spec SPEC-236 Nr. 7 a)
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
     * Eine vorhandene Zeile ändert der Abgleich unter ausschließlicher Sperre allein auf einen
     * Schlüssel mit späterem `validFrom` und ohne erfasstes `retiredAt`, `revokedAt`, `compromisedFrom` oder
     * `destroyedAt`; gegen eine Zeile, die nicht der erwarteten entspricht, wirkt er nicht. Nr. 7 a): Danach bindet die
     * Instanz, deren Provider den neuen nennt, und keine siegelt mehr unter dem bisherigen.
     *
     * @spec SPEC-236 Nr. 7 d)
     * @spec SPEC-236 Nr. 7 a)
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
     * Die Siegelzeile eines Mandanten ist aus dem Geltungsraum eines anderen weder zu
     * lesen noch zu setzen noch zu binden (`ScopeViolation`); jeder Mandant hält seine eigene Zeile.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec LH-FA-36 b)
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

    /**
     * Nennt `activeKeyId(VAULT)` einen Schlüssel, den `keys` mit Zweck `MAC` führt, ist sie nicht
     * bestimmbar: `PSEUDONYMIZATION_UNAVAILABLE`, ohne Zeile. Nr. 7 a): Trägt der erfasste Stand des Schlüssels
     * der Zeile den Zweck `MAC`, endet die Bindung ebenso. Nr. 7 d): Der erfasste Bestand weist das Anlegen der Zeile
     * und ihren Wechsel auf einen als `MAC` erfassten Schlüssel ab; die Zeile bleibt.
     *
     * @spec SPEC-236 Nr. 5
     * @spec SPEC-236 Nr. 7 a)
     * @spec SPEC-236 Nr. 7 d)
     */
    @Test
    fun `ein Schlüssel anderen Zwecks wird weder gebunden noch Schlüssel der Zeile`() {
        val viewed = TenantId("seal-purpose-view")
        val keys = provider(viewed, PseudonymSealState(KEY, firstAt))
        assertUnavailable(viewed, PseudonymSealBinding(store, ZweckSicht(keys, KEY)))
        assertNull(seal(viewed))

        val recorded = TenantId("seal-purpose-recorded")
        val seal = PseudonymSealState(KEY, firstAt)
        val binding = PseudonymSealBinding(store, provider(recorded, seal))
        assertEquals(seal, bind(recorded, binding))
        record(recorded, PseudonymKeyRecord(KEY, KeyPurpose.MAC, version = 1))
        assertUnavailable(recorded, binding)

        val switched = TenantId("seal-purpose-switch")
        val first = PseudonymSealState("vault-first", firstAt)
        assertEquals(first, bind(switched, PseudonymSealBinding(store, provider(switched, first))))
        record(switched, PseudonymKeyRecord("mac-later", KeyPurpose.MAC, version = 1))
        refused(switched, "Wechsel") { tx ->
            store.compareAndSetSeal(tx, switched, first, PseudonymSealState("mac-later", laterAt))
        }
        assertEquals(first, seal(switched))

        val created = TenantId("seal-purpose-create")
        record(created, PseudonymKeyRecord("mac-first", KeyPurpose.MAC, version = 1))
        refused(created, "Anlegen") { tx ->
            store.compareAndSetSeal(tx, created, null, PseudonymSealState("mac-first", firstAt))
        }
        assertNull(seal(created))
    }

    /**
     * Für den `VAULT`-Schlüssel heißt dieselbe Provider-Sicht, dass `activeKeyId` vor und nach dem
     * Lesen von `keys` denselben Schlüssel nennt. Aktiviert der Betreiber zwischen beiden einen späteren, ist sie nicht
     * bestimmbar: `PSEUDONYMIZATION_UNAVAILABLE`, ohne Zeile. Danach bindet die Instanz den späteren.
     *
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `nennt activeKeyId nach dem Lesen von keys einen anderen Schlüssel, ist die Bindung nicht möglich`() {
        val tenant = TenantId("seal-same-view")
        val keys = provider(tenant, PseudonymSealState("vault-first", firstAt))
        val later = PseudonymSealState("vault-later", laterAt)
        val sicht = AktivierungsSicht(keys) { keys.introduce(tenant, later.keyId, KeyPurpose.VAULT, 256, laterAt) }
        val binding = PseudonymSealBinding(store, sicht)
        assertUnavailable(tenant, binding)
        assertNull(seal(tenant))
        assertEquals(later, bind(tenant, binding))
    }

    /**
     * Eine aktive `keyId` außerhalb der Form `[A-Za-z0-9_-]` mit 1 bis 64 Zeichen ist nicht
     * bestimmbar: Mit 65 Zeichen oder einem Leerzeichen endet die Bindung mit `PSEUDONYMIZATION_UNAVAILABLE` ohne
     * Zeile; mit 64 Zeichen bindet sie.
     *
     * @spec SPEC-236 Nr. 3
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `eine aktive keyId außerhalb der Form ist nicht bestimmbar, eine mit 64 Zeichen bindet`() {
        for ((keyId, binds) in listOf("a".repeat(64) to true, "a".repeat(65) to false, "vault key" to false)) {
            val tenant = TenantId("seal-form-${keyId.length}-${keyId.contains(' ')}")
            val seal = PseudonymSealState(keyId, firstAt)
            val binding = PseudonymSealBinding(store, provider(tenant, seal))
            if (binds) {
                assertEquals(seal, bind(tenant, binding))
            } else {
                assertUnavailable(tenant, binding)
                assertNull(seal(tenant), keyId)
            }
        }
    }

    /**
     * Die Bindung fährt allein fort, wenn `activeKeyId(VAULT)` den Schlüssel der Zeile mit deren
     * `keyId` und `validFrom` nennt. Nennt der Provider dieselbe `keyId` mit späterem `validFrom`, endet sie mit
     * `PSEUDONYMIZATION_UNAVAILABLE`, und die Zeile bleibt.
     *
     * @spec SPEC-236 Nr. 7 a)
     */
    @Test
    fun `nennt der Provider die keyId der Zeile mit anderem validFrom, ist die Bindung nicht möglich`() {
        val tenant = TenantId("seal-valid-from")
        val seal = PseudonymSealState(KEY, firstAt)
        assertEquals(seal, bind(tenant, PseudonymSealBinding(store, provider(tenant, seal))))
        assertUnavailable(tenant, PseudonymSealBinding(store, provider(tenant, seal.copy(validFrom = laterAt))))
        assertEquals(seal, seal(tenant))
    }

    /**
     * Der erfasste Bestand weist einen Wechsel der Zeile auf ein Ziel ohne erfassten Stand und
     * auf die `keyId` der Zeile mit späterem `validFrom` ab; die Zeile bleibt, wie sie ist.
     *
     * @spec SPEC-236 Nr. 7 d)
     */
    @Test
    fun `der Abgleich ersetzt die Zeile weder durch einen Schlüssel ohne erfassten Stand noch durch dieselbe keyId`() {
        val tenant = TenantId("seal-switch-target")
        val first = PseudonymSealState("vault-first", firstAt)
        assertEquals(first, bind(tenant, PseudonymSealBinding(store, provider(tenant, first))))
        refused(tenant, "ohne erfassten Stand") { tx ->
            store.compareAndSetSeal(tx, tenant, first, PseudonymSealState("vault-unrecorded", laterAt))
        }
        assertEquals(first, seal(tenant))
        record(tenant, PseudonymKeyRecord(first.keyId, KeyPurpose.VAULT, activatedAt = firstAt, version = 1))
        refused(tenant, "dieselbe keyId") { tx ->
            store.compareAndSetSeal(tx, tenant, first, first.copy(validFrom = laterAt))
        }
        assertEquals(first, seal(tenant))
    }

    /**
     * Den erfassten Stand eines `VAULT`-Schlüssels schreibt der Abgleich unter ausschließlicher
     * Sperre der Zeile fort, beim ersten Datensatz wie bei der Fortschreibung; der eines `MAC`-Schlüssels liest die
     * Zeile nicht.
     *
     * @spec SPEC-236 Nr. 7 d)
     */
    @Test
    fun `das Fortschreiben eines VAULT-Schlüssels sperrt die Siegelzeile ausschließlich, eines MAC-Schlüssels nicht`() {
        val tenant = TenantId("seal-key-lock")
        val first = PseudonymSealState("vault-first", firstAt)
        assertEquals(first, bind(tenant, PseudonymSealBinding(store, provider(tenant, first))))
        val vault = PseudonymKeyRecord(first.keyId, KeyPurpose.VAULT, activatedAt = firstAt, version = 1)
        val mac = PseudonymKeyRecord("mac-first", KeyPurpose.MAC, activatedAt = firstAt, version = 1)
        for ((name, expected, next) in listOf(
            Triple("VAULT anlegen", null, vault),
            Triple("VAULT fortschreiben", vault, vault.copy(retiredAt = laterAt, version = 2)),
        )) {
            sicht.sealLocks.clear()
            assertTrue(keyWrite(tenant, expected, next), name)
            assertEquals(listOf(LockMode.EXCLUSIVE), sicht.sealLocks, name)
        }
        for ((name, expected, next) in listOf(
            Triple("MAC anlegen", null, mac),
            Triple("MAC fortschreiben", mac, mac.copy(retiredAt = laterAt, version = 2)),
        )) {
            sicht.sealLocks.clear()
            assertTrue(keyWrite(tenant, expected, next), name)
            assertEquals(emptyList<LockMode>(), sicht.sealLocks, name)
        }
    }

    /**
     * Erfasster Stand und Siegelzeile werden allein im Geltungsraum `TENANT` ihres
     * Mandanten gelesen und geschrieben; im Geltungsraum `INSTALLATION` ist jede Operation und die Bindung
     * `ScopeViolation`, und nichts ändert sich.
     *
     * @spec SPEC-236 Nr. 4 d)
     * @spec LH-FA-36 b)
     */
    @Test
    fun `im Geltungsraum INSTALLATION sind erfasster Stand und Siegelzeile unerreichbar`() {
        val tenant = TenantId("seal-installation")
        val seal = PseudonymSealState(KEY, firstAt)
        val binding = PseudonymSealBinding(store, provider(tenant, seal))
        assertEquals(seal, bind(tenant, binding))
        val recorded = PseudonymKeyRecord(KEY, KeyPurpose.VAULT, activatedAt = firstAt, version = 1)
        record(tenant, recorded)
        val next = PseudonymSealState("vault-next", laterAt)
        welt.unit.execute(TransactionScope.Installation) { tx ->
            assertThrows<ScopeViolation> { store.readSeal(tx, tenant) }
            assertThrows<ScopeViolation> { store.compareAndSetSeal(tx, tenant, seal, next) }
            assertThrows<ScopeViolation> { store.readKey(tx, tenant, KEY) }
            assertThrows<ScopeViolation> { store.readKeys(tx, tenant) }
            assertThrows<ScopeViolation> { store.read(tx, tenant) }
            assertThrows<ScopeViolation> {
                store.compareAndSetKey(tx, tenant, recorded, recorded.copy(retiredAt = laterAt, version = 2))
            }
            assertThrows<ScopeViolation> { binding.acquire(tx, tenant) }
        }
        assertEquals(seal, seal(tenant))
        assertEquals(recorded, welt.unit.execute(TransactionScope.Tenant(tenant)) { store.readKey(it, tenant, KEY) })
    }

    private fun bind(tenant: TenantId, binding: PseudonymSealBinding): PseudonymSealState =
        welt.unit.execute(TransactionScope.Tenant(tenant)) { tx -> binding.acquire(tx, tenant) }

    private fun seal(tenant: TenantId): PseudonymSealState? =
        welt.unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.readSeal(tx, tenant) }

    private fun keyWrite(tenant: TenantId, expected: PseudonymKeyRecord?, next: PseudonymKeyRecord): Boolean =
        welt.unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.compareAndSetKey(tx, tenant, expected, next) }

    /**
     * Reicht jeden Aufruf an [inner] weiter und spielt allein einen Fehler des Providers ein: `keys` führt den
     * Schlüssel [keyId] mit Zweck `MAC`.
     */
    private class ZweckSicht(private val inner: PseudonymKeyProvider, private val keyId: String) :
        PseudonymKeyProvider by inner {
        override fun keys(tenantId: TenantId): List<PseudonymKeyState> =
            inner.keys(tenantId).map { if (it.keyId == keyId) it.copy(purpose = KeyPurpose.MAC) else it }
    }

    /**
     * Reicht jeden Aufruf an [inner] weiter; nach dem ersten Lesen von `keys` führt sie einmal [operator] aus, wie ein
     * Betreiber, der zwischen zwei Aufrufen einen Schlüssel einführt.
     */
    private class AktivierungsSicht(private val inner: PseudonymKeyProvider, private var operator: (() -> Unit)?) :
        PseudonymKeyProvider by inner {
        override fun keys(tenantId: TenantId): List<PseudonymKeyState> = inner.keys(tenantId).also {
            operator?.invoke()
            operator = null
        }
    }

    private fun record(tenant: TenantId, recorded: PseudonymKeyRecord) = assertTrue(
        welt.unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.compareAndSetKey(tx, tenant, null, recorded) },
    )

    private fun assertUnavailable(tenant: TenantId, binding: PseudonymSealBinding) {
        val failure = assertThrows<BlfException> { bind(tenant, binding) }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.code)
    }

    /**
     * Ohne Erfolg: `false` oder eine Ausnahme der Vorbedingung; `SPEC-236` Nr. 4 c) legt die Form der Abweisung nicht
     * fest.
     */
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
