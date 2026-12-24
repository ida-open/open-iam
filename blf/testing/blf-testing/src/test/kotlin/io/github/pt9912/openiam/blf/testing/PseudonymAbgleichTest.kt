package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.KeyPurpose.MAC
import io.github.pt9912.openiam.blf.api.KeyPurpose.VAULT
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealState
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Abgleich des Schlüsselbestands über den Tabellen im Speicher ([AbgleichWelt]). Die Sicht stellt der Fall
 * ([GestellteSicht]); erfasster Stand, Siegelzeile und Audit-Kette liest er aus der Datenhaltung.
 */
class PseudonymAbgleichTest {
    private val welt = AbgleichWelt()
    private val sicht = GestellteSicht()
    private val tenant = TenantId("abgleich").also(welt::tenant)
    private val from = Instant.parse("2029-03-14T10:12:34.123456789Z")
    private val later = from.plusSeconds(60)
    private val at = from.plusSeconds(3600)

    /**
     * Die erste Erfassung führt je Schlüssel einen Datensatz mit `version` 1. Der aktive trägt `activatedAt` gleich
     * seinem `validFrom`, einer mit Marke die Marke ohne `activatedAt`, ein weiterer ohne Marke keines von beiden.
     *
     * @spec SPEC-236 Nr. 4 b) (1)
     * @spec SPEC-236 Nr. 4 b) (2)
     * @spec SPEC-236 Nr. 4 c)
     */
    @Test
    fun `erste Erfassung führt je Schlüssel einen Datensatz mit Marke oder Aktivierung`() {
        sicht.keys = listOf(
            key("mac-active", MAC, later), key("mac-idle", MAC, from), key("mac-retired", MAC, from, retiredAt = at),
            key("mac-revoked", MAC, from, revokedAt = at), key("mac-destroyed", MAC, from, destroyedAt = at),
            key("vault-active", VAULT, from),
        )
        sicht.names(MAC, "mac-active")
        sicht.names(VAULT, "vault-active")
        assertEquals(WorkResult(1, false), reconcile())
        assertEquals(
            setOf(
                PseudonymKeyRecord("mac-active", MAC, activatedAt = later, version = 1),
                PseudonymKeyRecord("mac-idle", MAC, version = 1),
                PseudonymKeyRecord("mac-retired", MAC, retiredAt = at, version = 1),
                PseudonymKeyRecord("mac-revoked", MAC, revokedAt = at, version = 1),
                PseudonymKeyRecord("mac-destroyed", MAC, destroyedAt = at, version = 1),
                PseudonymKeyRecord("vault-active", VAULT, activatedAt = from, version = 1),
            ),
            welt.recorded(tenant).toSet(),
        )
        assertEquals(PseudonymSealState("vault-active", from), welt.seal(tenant))
    }

    /**
     * Trägt ein unbekannter Schlüssel Marken, hält sein erster Datensatz sie ohne `activatedAt` fest, auch wenn
     * `activeKeyId` ihn nennt; dazu gehören `INTRODUCED` und je Marke ein Ereignis in der Reihenfolge der Aufzählung.
     *
     * @spec SPEC-236 Nr. 4 b) (2)
     * @spec SPEC-236 Nr. 4 c)
     */
    @Test
    fun `erster Datensatz mit einer und mit mehreren Marken trägt keine Aktivierung und je Marke ein Ereignis`() {
        val cases = listOf(
            key("k", MAC, from, retiredAt = at) to listOf("RETIRED"),
            key("k", MAC, from, revokedAt = at) to listOf("REVOKED"),
            key("k", MAC, from, compromisedFrom = at) to listOf("COMPROMISED"),
            key("k", MAC, from, destroyedAt = at) to listOf("DESTROYED"),
            key("k", MAC, from, retiredAt = at, destroyedAt = later) to listOf("RETIRED", "DESTROYED"),
            key("k", MAC, from, at, at, at, at) to listOf("RETIRED", "REVOKED", "COMPROMISED", "DESTROYED"),
        )
        for ((index, case) in cases.withIndex()) {
            val (state, marks) = case
            val own = TenantId("abgleich-marke-$index").also(welt::tenant)
            sicht.keys = listOf(state)
            sicht.names(MAC, "k")
            welt.reconcile(own, sicht)
            assertEquals(listOf(record(state, version = 1)), welt.recorded(own), "$marks")
            assertEquals((listOf("INTRODUCED") + marks).map { "k" to it }, welt.events(own))
        }
    }

    /**
     * Jede einzelne Änderung hebt `version` um eins und ergibt genau ein Ereignis mit ihrem Grund, die erste
     * Aktivierung keines. Ein zweiter Abgleich mit derselben Sicht schreibt nichts.
     *
     * @spec SPEC-236 Nr. 4
     * @spec SPEC-236 Nr. 4 c)
     */
    @Test
    fun `je Änderung entsteht eine Fortschreibung mit ihrem Ereignis und bei der Aktivierung keines`() {
        val plain = key("k", MAC, from)
        val steps = listOf(
            Triple(plain, PseudonymKeyRecord("k", MAC, version = 1), "INTRODUCED"),
            Triple(plain, PseudonymKeyRecord("k", MAC, activatedAt = from, version = 2), null),
            Triple(plain.copy(retiredAt = at), PseudonymKeyRecord("k", MAC, from, at, version = 3), "RETIRED"),
            Triple(
                plain.copy(retiredAt = at, revokedAt = later),
                PseudonymKeyRecord("k", MAC, from, at, later, version = 4), "REVOKED",
            ),
            Triple(
                plain.copy(retiredAt = at, revokedAt = later, compromisedFrom = at),
                PseudonymKeyRecord("k", MAC, from, at, later, at, version = 5), "COMPROMISED",
            ),
            Triple(
                plain.copy(retiredAt = at, revokedAt = later, compromisedFrom = at, destroyedAt = at),
                PseudonymKeyRecord("k", MAC, from, at, later, at, at, version = 6), "DESTROYED",
            ),
        )
        val reasons = mutableListOf<Pair<String, String?>>()
        for ((index, step) in steps.withIndex()) {
            val (state, expected, reason) = step
            sicht.keys = listOf(state)
            if (index == 1) sicht.names(MAC, "k")
            reason?.let { reasons += "k" to it }
            repeat(2) { round ->
                reconcile()
                assertEquals(listOf(expected), welt.recorded(tenant), "Schritt $index, Abgleich $round")
                assertEquals(reasons, welt.events(tenant), "Schritt $index, Abgleich $round")
            }
        }
    }

    /**
     * Eine Fortschreibung mit mehreren Marken hebt `version` einmal und ergibt je Marke ein Ereignis in der
     * Reihenfolge der Aufzählung; nennt die Sicht den Schlüssel zugleich als aktiven, bleibt `activatedAt` leer.
     *
     * @spec SPEC-236 Nr. 4 b)
     * @spec SPEC-236 Nr. 4 c)
     */
    @Test
    fun `eine Fortschreibung mit zwei Marken ergibt zwei Ereignisse und keine Aktivierung`() {
        sicht.keys = listOf(key("k", MAC, from))
        reconcile()
        sicht.keys = listOf(key("k", MAC, from, retiredAt = at, destroyedAt = later))
        sicht.names(MAC, "k")
        reconcile()
        assertEquals(
            listOf(PseudonymKeyRecord("k", MAC, retiredAt = at, destroyedAt = later, version = 2)),
            welt.recorded(tenant),
        )
        assertEquals(listOf("INTRODUCED", "RETIRED", "DESTROYED").map { "k" to it }, welt.events(tenant))
    }

    /**
     * Ein früheres `compromisedFrom` als das erfasste gilt und ist ein Ereignis `COMPROMISED`; ein späteres und ein
     * fehlendes ändern nichts, auch nicht an einem Schlüssel daneben, den derselbe Abgleich erstmals erfasst.
     *
     * @spec SPEC-236 Nr. 4 b)
     */
    @Test
    fun `ein früheres compromisedFrom wird erfasst, ein späteres und ein fehlendes nicht`() {
        sicht.keys = listOf(key("k", MAC, from, compromisedFrom = at))
        reconcile()
        sicht.keys = listOf(key("k", MAC, from, compromisedFrom = later))
        reconcile()
        val earlier = PseudonymKeyRecord("k", MAC, compromisedFrom = later, version = 2)
        assertEquals(listOf(earlier), welt.recorded(tenant))
        val events = listOf("INTRODUCED", "COMPROMISED", "COMPROMISED").map { "k" to it }
        assertEquals(events, welt.events(tenant))

        sicht.keys = listOf(key("k", MAC, from, compromisedFrom = at), key("neu-1", MAC, later))
        reconcile()
        sicht.keys = listOf(key("k", MAC, from), key("neu-2", MAC, at))
        reconcile()
        val added = listOf("neu-1", "neu-2")
        assertEquals(
            (added.map { PseudonymKeyRecord(it, MAC, version = 1) } + earlier).toSet(), welt.recorded(tenant).toSet(),
        )
        assertEquals(events + added.map { it to "INTRODUCED" }, welt.events(tenant))
    }

    /**
     * Das Ereignis trägt Handelnden, Gegenstand, Ergebnis und Grund und sonst kein Feld; Kennung und Korrelation
     * vergibt der Abgleich. So bleibt Schlüsselmaterial draußen: Außer `keyId` steht keine Angabe des Schlüssels darin.
     *
     * @spec SPEC-236 Nr. 4 c)
     * @spec SPEC-300 Nr. 2 d)
     */
    @Test
    fun `das Ereignis nennt Schlüsselkennung und Grund und sonst nichts vom Schlüssel`() {
        sicht.keys = listOf(key("k", MAC, from))
        reconcile()
        val draft = welt.welt.records(TransactionScope.Tenant(tenant)).single().event.draft
        assertEquals(
            AuditEventDraft(
                tenant, draft.auditId, Actor("system", "pseudonymization-run"), "PSEUDONYM_KEY_CHANGE",
                ObjectRef("PSEUDONYM_KEY", null, "k", null), welt.now, draft.correlationId, "EXECUTED", "INTRODUCED",
            ),
            draft,
        )
    }

    /**
     * Eine Sicht mit älterem Bestand ändert nichts: Sie nennt die abgelösten Schlüssel als aktiv und kennt die neuen
     * nicht. Stand, Siegelzeile und Ereignisse bleiben.
     *
     * @spec SPEC-236 Nr. 4 b)
     * @spec SPEC-236 Nr. 7 d)
     */
    @Test
    fun `eine veraltete Sicht ändert weder Stand noch Siegelzeile`() {
        val old = GestellteSicht().apply {
            keys = listOf(key("mac-1", MAC, from), key("vault-1", VAULT, from))
            names(MAC, "mac-1")
            names(VAULT, "vault-1")
        }
        welt.reconcile(tenant, old)
        sicht.keys = listOf(
            key("mac-1", MAC, from, retiredAt = at), key("vault-1", VAULT, from, retiredAt = at),
            key("mac-2", MAC, later), key("vault-2", VAULT, later),
        )
        sicht.names(MAC, "mac-2")
        sicht.names(VAULT, "vault-2")
        reconcile()
        val keys = welt.recorded(tenant)
        val events = welt.events(tenant)
        assertEquals(4, keys.size)
        assertEquals(PseudonymSealState("vault-2", later), welt.seal(tenant))

        assertEquals(WorkResult(1, false), welt.reconcile(tenant, old))
        assertEquals(keys, welt.recorded(tenant))
        assertEquals(events, welt.events(tenant))
        assertEquals(PseudonymSealState("vault-2", later), welt.seal(tenant))
    }

    /**
     * Ein mit Marke erfasster Schlüssel wird auch dann nicht aktiviert, wenn eine ältere Sicht ihn ohne Marke als
     * aktiven nennt; die fehlende Siegelzeile entsteht nicht mit ihm.
     *
     * @spec SPEC-236 Nr. 4 b)
     * @spec SPEC-236 Nr. 7 d)
     */
    @Test
    fun `ein mit Marke erfasster Schlüssel, den eine ältere Sicht als aktiv nennt, bleibt ohne Aktivierung`() {
        sicht.keys = listOf(key("mac-1", MAC, from, retiredAt = at), key("vault-1", VAULT, from, retiredAt = at))
        reconcile()
        val keys = welt.recorded(tenant)
        assertEquals(listOf(null, null), keys.map { it.activatedAt })
        sicht.keys = listOf(key("mac-1", MAC, from), key("vault-1", VAULT, from))
        sicht.names(MAC, "mac-1")
        sicht.names(VAULT, "vault-1")
        reconcile()
        assertEquals(keys, welt.recorded(tenant))
        assertNull(welt.seal(tenant))
    }

    /**
     * Die Zeile wechselt nur auf einen Schlüssel mit späterem `validFrom`: Der frühere, ohne Marke in Sicht und Stand,
     * löst sie nicht ab, auch wenn die Sicht ihn erstmals als aktiven nennt.
     *
     * @spec SPEC-236 Nr. 7 d)
     */
    @Test
    fun `ein früherer VAULT-Schlüssel ohne Marke löst die Zeile nicht ab`() {
        sicht.keys = listOf(key("vault-1", VAULT, from), key("vault-2", VAULT, later))
        sicht.names(VAULT, "vault-2")
        reconcile()
        sicht.names(VAULT, "vault-1")
        reconcile()
        assertEquals(PseudonymSealState("vault-2", later), welt.seal(tenant))
    }

    /**
     * Nennt die Sicht einen erfassten Schlüssel mit anderem Zweck, bleibt sein Datensatz; die Änderung daneben wird
     * erfasst.
     *
     * @spec SPEC-236 Nr. 4 b)
     */
    @Test
    fun `ein erfasster Schlüssel mit anderem Zweck in der Sicht bleibt, der neue daneben wird erfasst`() {
        sicht.keys = listOf(key("k", MAC, from))
        reconcile()
        sicht.keys = listOf(key("k", VAULT, from, retiredAt = at), key("neu", MAC, later))
        reconcile()
        assertEquals(
            listOf(PseudonymKeyRecord("k", MAC, version = 1), PseudonymKeyRecord("neu", MAC, version = 1)),
            welt.recorded(tenant).sortedBy { it.keyId },
        )
        assertEquals(listOf("k" to "INTRODUCED", "neu" to "INTRODUCED"), welt.events(tenant))
    }

    /**
     * Der Abgleich erfasst in `ACTIVE`, `SUSPENDED` und `DELETION_PENDING` vor `erasureStartedAt`, danach nicht.
     *
     * @spec SPEC-236 Nr. 4 a)
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `erfasst wird in jedem Zustand vor dem Löschlauf und danach nicht`() {
        sicht.keys = listOf(key("k", MAC, from))
        for (state in listOf(TenantState.ACTIVE, TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            val own = TenantId("abgleich-${state.name.lowercase()}").also { welt.tenant(it, state) }
            assertEquals(WorkResult(1, false), welt.reconcile(own, sicht), state.name)
            assertEquals(listOf(PseudonymKeyRecord("k", MAC, version = 1)), welt.recorded(own), state.name)
            assertEquals(listOf("k" to "INTRODUCED"), welt.events(own), state.name)
        }
        val erasing = TenantId("abgleich-erasing").also { welt.tenant(it, TenantState.DELETION_PENDING, at) }
        assertEquals(WorkResult(0, false), welt.reconcile(erasing, sicht))
        assertEquals(emptyList<PseudonymKeyRecord>(), welt.recorded(erasing))
        assertEquals(emptyList<Pair<String, String?>>(), welt.events(erasing))
    }

    /**
     * Scheitert `keys`, erfasst der Abgleich nichts, auch keinen Schlüssel als fehlend; der nächste erfasst.
     *
     * @spec SPEC-236 Nr. 4 b) (3)
     */
    @Test
    fun `scheitert keys, bleibt der Stand, und der nächste Abgleich erfasst`() {
        sicht.keys = listOf(key("vault-1", VAULT, from))
        sicht.names(VAULT, "vault-1")
        reconcile()
        val stand = welt.recorded(tenant)
        sicht.keys = null
        assertEquals(WorkResult(1, false), reconcile())
        assertEquals(stand, welt.recorded(tenant))
        assertEquals(listOf("vault-1" to "INTRODUCED"), welt.events(tenant))
        assertEquals(PseudonymSealState("vault-1", from), welt.seal(tenant))

        sicht.keys = listOf(key("vault-1", VAULT, from), key("vault-2", VAULT, later))
        sicht.names(VAULT, "vault-2")
        reconcile()
        assertEquals(PseudonymSealState("vault-2", later), welt.seal(tenant))
        assertEquals(listOf("vault-1", "vault-2").map { it to "INTRODUCED" }, welt.events(tenant))
    }

    /**
     * `activatedAt` ist das `validFrom` des Schlüssels, nicht die Uhrzeit: Nennt eine Instanz nach dem neuen Schlüssel
     * erstmals noch den früheren als aktiven, trägt der neue weiter das jüngste `activatedAt`.
     *
     * @spec SPEC-236 Nr. 4 b) (1)
     */
    @Test
    fun `der später genannte frühere MAC-Schlüssel löst den erfassten aktiven nicht ab`() {
        sicht.keys = listOf(key("mac-1", MAC, from), key("mac-2", MAC, later))
        sicht.names(MAC, "mac-2")
        reconcile()
        welt.now = welt.now.plusSeconds(60)
        sicht.names(MAC, "mac-1")
        reconcile()
        val keys = welt.recorded(tenant).associateBy { it.keyId }
        assertEquals(from, keys.getValue("mac-1").activatedAt)
        assertEquals(later, keys.getValue("mac-2").activatedAt)
        assertEquals("mac-2", keys.values.maxBy { checkNotNull(it.activatedAt) }.keyId)
    }

    /**
     * Wirft `activeKeyId`, erfasst der Abgleich jede andere Änderung, hier die Vernichtung des einzigen Schlüssels.
     *
     * @spec SPEC-236 Nr. 4 b) (3)
     */
    @Test
    fun `ohne aktiven Schlüssel wird die Vernichtung des einzigen erfasst`() {
        sicht.keys = listOf(key("k", MAC, from))
        sicht.names(MAC, "k")
        reconcile()
        sicht.keys = listOf(key("k", MAC, from, destroyedAt = at))
        sicht.names(MAC)
        reconcile()
        assertEquals(
            listOf(PseudonymKeyRecord("k", MAC, activatedAt = from, destroyedAt = at, version = 2)),
            welt.recorded(tenant),
        )
        assertEquals(listOf("INTRODUCED", "DESTROYED").map { "k" to it }, welt.events(tenant))
    }

    /**
     * Je Grund, aus dem `activeKeyId` nicht bestimmbar ist, erfasst der Abgleich keine Aktivierung und legt keine
     * Zeile an; den Schlüssel selbst erfasst er. Mit 128 Bit und ohne diese Gründe ist er aktiv.
     *
     * @spec SPEC-236 Nr. 4 b) (3)
     * @spec SPEC-236 Nr. 5
     * @spec SPEC-244
     */
    @Test
    fun `ein nicht bestimmbarer aktiver Schlüssel ergibt weder Aktivierung noch Zeile`() {
        val vault = key("k", VAULT, from)
        val cases = listOf<Triple<String, PseudonymKeyState, Array<String>>>(
            Triple("127 Bit", vault.copy(bits = 127), arrayOf("k")),
            Triple("wirft", vault, arrayOf()),
            Triple("nicht in keys", vault, arrayOf("fremd")),
            Triple("anderer Zweck", vault.copy(purpose = MAC), arrayOf("k")),
            Triple("wechselt beim Lesen", vault, arrayOf("k", "fremd")),
        )
        for ((index, case) in cases.withIndex()) {
            val (name, state, answers) = case
            val own = TenantId("abgleich-unbestimmt-$index").also(welt::tenant)
            sicht.keys = listOf(state)
            sicht.names(VAULT, *answers)
            welt.reconcile(own, sicht)
            assertEquals(listOf(PseudonymKeyRecord("k", state.purpose, version = 1)), welt.recorded(own), name)
            assertNull(welt.seal(own), name)
        }
        sicht.keys = listOf(vault.copy(bits = 128))
        sicht.names(VAULT, "k")
        reconcile()
        assertEquals(listOf(PseudonymKeyRecord("k", VAULT, activatedAt = from, version = 1)), welt.recorded(tenant))
        assertEquals(PseudonymSealState("k", from), welt.seal(tenant))
    }

    /**
     * Die Zeile folgt dem aktiven Schlüssel der Sicht, nicht dem jüngsten: Ein lesbarer, nicht aktiver V2 lässt sie;
     * nennt die Sicht ihn als aktiven, wechselt sie.
     *
     * @spec SPEC-236 Nr. 7 d)
     */
    @Test
    fun `ein jüngerer Schlüssel, den die Sicht nicht als aktiv nennt, lässt die Zeile`() {
        sicht.keys = listOf(key("vault-1", VAULT, from))
        sicht.names(VAULT, "vault-1")
        reconcile()
        sicht.keys = listOf(key("vault-1", VAULT, from), key("vault-2", VAULT, later))
        reconcile()
        assertEquals(PseudonymSealState("vault-1", from), welt.seal(tenant))
        assertEquals(PseudonymKeyRecord("vault-2", VAULT, version = 1), welt.recorded(tenant).last())
        sicht.names(VAULT, "vault-2")
        reconcile()
        assertEquals(PseudonymSealState("vault-2", later), welt.seal(tenant))
    }

    /**
     * Nennt `keys` zur `keyId` der Zeile einen anderen Zweck, bleibt die Zeile, und eine andere Änderung derselben
     * Sicht wird erfasst. Eine Zeile, die eine Mutation vor dem ersten Abgleich anlegte, hat noch keinen Datensatz.
     *
     * @spec SPEC-236 Nr. 4 b)
     * @spec SPEC-236 Nr. 7 d)
     */
    @Test
    fun `nennt keys den Schlüssel der Zeile mit anderem Zweck, entsteht für ihn kein Datensatz`() {
        val seal = PseudonymSealState("vault-1", from)
        assertTrue(
            welt.welt.unit.execute(TransactionScope.Tenant(tenant)) {
                welt.store.compareAndSetSeal(it, tenant, null, seal)
            },
        )
        sicht.keys = listOf(key("vault-1", MAC, from), key("mac-1", MAC, from))
        sicht.names(MAC, "mac-1")
        sicht.names(VAULT, "vault-1")
        reconcile()
        assertEquals(seal, welt.seal(tenant))
        assertEquals(listOf(PseudonymKeyRecord("mac-1", MAC, from, version = 1)), welt.recorded(tenant))
        assertEquals(listOf("mac-1" to "INTRODUCED"), welt.events(tenant))
    }

    private fun reconcile(): WorkResult = welt.reconcile(tenant, sicht)

    private fun record(state: PseudonymKeyState, version: Long) = PseudonymKeyRecord(
        state.keyId, state.purpose, null, state.retiredAt, state.revokedAt, state.compromisedFrom, state.destroyedAt,
        version,
    )

    private fun key(
        keyId: String, purpose: KeyPurpose, validFrom: Instant,
        retiredAt: Instant? = null, revokedAt: Instant? = null, compromisedFrom: Instant? = null,
        destroyedAt: Instant? = null,
    ) = PseudonymKeyState(keyId, purpose, 256, validFrom, retiredAt, revokedAt, compromisedFrom, destroyedAt)
}
