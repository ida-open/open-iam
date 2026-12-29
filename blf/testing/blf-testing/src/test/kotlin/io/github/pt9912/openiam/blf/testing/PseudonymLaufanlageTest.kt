package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.KeyPurpose.MAC
import io.github.pt9912.openiam.blf.api.KeyPurpose.VAULT
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealState
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Anlage der Läufe durch den Abgleich im Speicher ([AbgleichWelt]): je Anlass die Läufe aus
 * `blf_pseudonymization_run`, feldgleich zur Erwartung. Die Typen sind [AbgleichWelt.TYPES].
 */
class PseudonymLaufanlageTest {
    private val welt = AbgleichWelt()
    private val sicht = GestellteSicht()
    private val tenant = TenantId("lauf").also(welt::tenant)
    private val from = Instant.parse("2029-03-14T10:12:34Z")
    private val later = from.plusSeconds(60)
    private val at = from.plusSeconds(3600)

    /**
     * Die erste Erfassung legt keinen Lauf `REKEY_VAULT` an, auch nicht mit abgelösten, widerrufenen und vernichteten
     * Schlüsseln und der fehlenden Zeile, die sie anlegt; für einen vernichteten `MAC`-Schlüssel entsteht
     * `PURGE_KEY_FORMS`.
     *
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `erste Erfassung legt allein PURGE_KEY_FORMS für vernichtete MAC-Schlüssel an`() {
        active(key("mac-1", MAC), key("vault-1", VAULT))
        sicht.keys = sicht.keys!! + key("mac-0", MAC, from.minusSeconds(1), retiredAt = at) +
            key("vault-0", VAULT, from.minusSeconds(1), revokedAt = at)
        reconcile()
        assertEquals(emptyList<Any>(), welt.runs(tenant))

        val destroyed = TenantId("lauf-vernichtet").also(welt::tenant)
        sicht.keys = sicht.keys!! + key("mac-d", MAC, from.minusSeconds(2), destroyedAt = at)
        welt.reconcile(destroyed, sicht)
        assertEquals(purge("mac-d"), welt.runs(destroyed))
    }

    /**
     * Wechselt bei der ersten Erfassung die Zeile, die eine Mutation schon anlegte, entstehen die Läufe mit dem neuen
     * Schlüssel als `sealKeyId`.
     *
     * @spec SPEC-241 Nr. 2
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `wechselt die Zeile bei der ersten Erfassung, entsteht REKEY_VAULT mit dem neuen Schlüssel`() {
        val former = PseudonymSealState("vault-1", from)
        assertTrue(welt.welt.unit.execute(TransactionScope.Tenant(tenant)) {
            welt.store.compareAndSetSeal(it, tenant, null, former)
        })
        active(key("vault-1", VAULT), key("vault-2", VAULT, later))
        reconcile()
        assertEquals(PseudonymSealState("vault-2", later), welt.seal(tenant))
        assertEquals(rekey("vault-2"), welt.runs(tenant))
    }

    /**
     * Jeder Anlass nach der ersten Erfassung ergibt je `TOKENIZED`-Attribut einen Lauf `REKEY_VAULT` mit dem Schlüssel
     * der Zeile, beim Wechsel dem neuen, und ein vernichteter `MAC`-Schlüssel dazu je `DETERMINISTIC`-Attribut
     * `PURGE_KEY_FORMS`. Der Lauf ist `PENDING`, sofort fällig, mit `processed` 0 und ohne `total`, `unreadable` und
     * `cursor`. Ein weiterer Abgleich mit derselben Sicht legt keinen an.
     *
     * @spec SPEC-241 Nr. 2
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `je Anlass entstehen die Läufe einmal`() {
        val mac = key("mac-1", MAC)
        val vault = key("vault-1", VAULT)
        val cases = listOf(
            Triple("Zeile wechselt", listOf(mac, vault, key("vault-2", VAULT, later)), rekey("vault-2")),
            Triple("aktiver MAC wechselt", listOf(mac, vault, key("mac-2", MAC, later)), rekey("vault-1")),
            Triple("VAULT widerrufen", listOf(mac, vault.copy(revokedAt = at)), rekey("vault-1")),
            Triple("VAULT kompromittiert", listOf(mac, vault.copy(compromisedFrom = at)), rekey("vault-1")),
            Triple("MAC vernichtet", listOf(mac.copy(destroyedAt = at), vault), purge("mac-1") + rekey("vault-1")),
            Triple(
                "mehrere zugleich",
                listOf(mac.copy(destroyedAt = at), vault.copy(revokedAt = at), key("mac-2", MAC, later),
                    key("vault-2", VAULT, later)),
                purge("mac-1") + rekey("vault-2"),
            ),
        )
        for ((index, case) in cases.withIndex()) {
            val (name, next, expected) = case
            val own = TenantId("lauf-anlass-$index").also(welt::tenant)
            active(mac, vault)
            welt.reconcile(own, sicht)
            assertEquals(emptyList<Any>(), welt.runs(own), name)
            active(*next.toTypedArray())
            repeat(2) {
                welt.reconcile(own, sicht)
                assertEquals(expected, welt.runs(own), "$name, Abgleich $it")
            }
        }
    }

    /**
     * Kein Anlass sind das Ablösen eines Schlüssels, Widerruf und Kompromittierung eines `MAC`-Schlüssels, ein
     * weiterer, nicht aktiver, ein Vernichten im Tresor und ein früheres `compromisedFrom` als das erfasste.
     *
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `andere Änderungen legen keinen Lauf an`() {
        val vault = key("vault-1", VAULT)
        val old = key("vault-0", VAULT, from.minusSeconds(1), retiredAt = at, compromisedFrom = at)
        active(key("mac-1", MAC), vault, old)
        reconcile()
        sicht.keys = listOf(
            key("mac-1", MAC, retiredAt = at, revokedAt = at, compromisedFrom = at), key("mac-2", MAC, later),
            vault, key("vault-2", VAULT, later),
            old.copy(compromisedFrom = from, destroyedAt = at),
        )
        reconcile()
        assertEquals(5, welt.recorded(tenant).size)
        assertEquals(emptyList<Any>(), welt.runs(tenant))
    }

    /**
     * War beim ersten Abgleich kein aktiver `MAC`-Schlüssel bestimmbar, ist der erste erfasste aktive ein Wechsel „von
     * keinem auf einen“: Der zweite Abgleich legt `REKEY_VAULT` an.
     *
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `der erste aktive MAC-Schlüssel nach der ersten Erfassung legt REKEY_VAULT an`() {
        sicht.keys = listOf(key("mac-1", MAC), key("mac-2", MAC, later), key("vault-1", VAULT))
        sicht.names(VAULT, "vault-1")
        reconcile()
        assertEquals(emptyList<Any>(), welt.runs(tenant))
        sicht.names(MAC, "mac-2")
        reconcile()
        assertEquals(rekey("vault-1"), welt.runs(tenant))
    }

    /**
     * Eine Instanz, die nach dem neuen aktiven Schlüssel erstmals noch den früheren nennt, erfasst dessen Aktivierung;
     * der erfasste aktive wechselt nicht, und es entsteht kein Lauf. Eine Sicht mit älterem Bestand legt ebenso keinen
     * an.
     *
     * @spec SPEC-236 Nr. 4 b)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `eine ältere Sicht legt keinen Lauf an`() {
        val keys = arrayOf(key("mac-1", MAC), key("mac-2", MAC, later), key("vault-1", VAULT))
        active(*keys)
        reconcile()
        sicht.names(MAC, "mac-1")
        welt.now = welt.now.plusSeconds(60)
        reconcile()
        assertEquals(from, welt.recorded(tenant).single { it.keyId == "mac-1" }.activatedAt)
        assertEquals(emptyList<Any>(), welt.runs(tenant))
        sicht.keys = listOf(keys[0], keys[2])
        reconcile()
        assertEquals(emptyList<Any>(), welt.runs(tenant))
    }

    /**
     * Den Wechsel des aktiven `MAC`-Schlüssels verdeckt ein `VAULT`-Schlüssel mit jüngerem `validFrom` nicht: Der
     * Lauf entsteht mit ihm als `sealKeyId`.
     *
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `der aktive MAC-Schlüssel wechselt auch neben einem jüngeren VAULT-Schlüssel`() {
        val vault = key("vault-1", VAULT, later.plusSeconds(60))
        active(key("mac-1", MAC), vault)
        reconcile()
        assertEquals(emptyList<Any>(), welt.runs(tenant))
        active(key("mac-1", MAC), key("mac-2", MAC, later), vault)
        reconcile()
        assertEquals(rekey("vault-1"), welt.runs(tenant))
    }

    /**
     * Entsteht die fehlende Siegelzeile im Abgleich eines anderen Anlasses, nennt der Lauf ihren Schlüssel. Besteht
     * auch danach keine Zeile, fehlt `sealKeyId`.
     *
     * @spec SPEC-241 Nr. 2
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `sealKeyId nennt den Schlüssel der eben angelegten Zeile und fehlt ohne Zeile`() {
        val without = TenantId("lauf-ohne-zeile").also(welt::tenant)
        for ((own, vaults) in listOf(tenant to listOf(key("vault-1", VAULT)), without to emptyList())) {
            active(key("mac-1", MAC))
            welt.reconcile(own, sicht)
            assertNull(welt.seal(own))
            active(key("mac-1", MAC), key("mac-2", MAC, later), *vaults.toTypedArray())
            welt.reconcile(own, sicht)
            val sealKeyId = vaults.singleOrNull()?.keyId
            assertEquals(sealKeyId, welt.seal(own)?.keyId)
            assertEquals(rekey(sealKeyId), welt.runs(own))
        }
    }

    /**
     * Nennt `keys` eine Kennung doppelt, in jeder Reihenfolge einmal mit `destroyedAt`, oder eine außerhalb der Form,
     * entsteht für sie nichts, und die Vernichtung eines anderen Schlüssels ist mit Ereignis und Läufen erfasst. Ist
     * die Liste richtig, holt der nächste Abgleich die Vernichtung nach.
     *
     * @spec SPEC-236 Nr. 4 b) (3)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `eine doppelte und eine ungültige Kennung übergeht der Abgleich, jede andere Änderung erfasst er`() {
        val twice = key("mac-2", MAC)
        val pair = listOf(twice, twice.copy(destroyedAt = at))
        for ((index, order) in listOf(pair, pair.reversed()).withIndex()) {
            val own = TenantId("lauf-doppelt-$index").also(welt::tenant)
            sicht.keys = listOf(key("mac-1", MAC))
            welt.reconcile(own, sicht)
            val invalid = key("mac 3", MAC, destroyedAt = at)
            sicht.keys = order + invalid + key("mac-1", MAC, destroyedAt = at)
            welt.reconcile(own, sicht)
            assertEquals(
                listOf(PseudonymKeyRecord("mac-1", MAC, destroyedAt = at, version = 2)), welt.recorded(own),
            )
            val events = listOf("mac-1" to "INTRODUCED", "mac-1" to "DESTROYED")
            assertEquals(events, welt.events(own))
            assertEquals(purge("mac-1") + rekey(null), welt.runs(own))

            sicht.keys = listOf(key("mac-1", MAC, destroyedAt = at), pair.last())
            welt.reconcile(own, sicht)
            assertEquals(events + listOf("mac-2" to "INTRODUCED", "mac-2" to "DESTROYED"), welt.events(own))
            val runs = purge("mac-1") + purge("mac-2") + rekey(null) + rekey(null)
            assertEquals(runs.groupingBy { it }.eachCount(), welt.runs(own).groupingBy { it }.eachCount())
        }
    }

    /**
     * Wirft `activeKeyId` nach der Vernichtung des einzigen `MAC`-Schlüssels, entstehen die Läufe mit `destroyedKeyId`
     * trotzdem. Ohne Siegelzeile fehlt `sealKeyId` am Lauf `REKEY_VAULT`.
     *
     * @spec SPEC-236 Nr. 4 b) (3)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `die Vernichtung des einzigen MAC-Schlüssels legt die Läufe ohne aktiven Schlüssel an`() {
        active(key("mac-1", MAC))
        reconcile()
        sicht.keys = listOf(key("mac-1", MAC, destroyedAt = at))
        sicht.names(MAC)
        reconcile()
        assertEquals(purge("mac-1") + rekey(null), welt.runs(tenant))
    }

    /**
     * Im gesperrten und im vorgemerkten Mandanten entstehen die Läufe wie im aktiven und ruhen in `PENDING`.
     *
     * @spec SPEC-236 Nr. 4 a)
     */
    @Test
    fun `gesperrte und vorgemerkte Mandanten erhalten die Läufe`() {
        for (state in listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            val own = TenantId("lauf-${state.name.lowercase()}").also { welt.tenant(it, state) }
            active(key("mac-1", MAC), key("vault-1", VAULT))
            welt.reconcile(own, sicht)
            active(key("mac-1", MAC), key("vault-1", VAULT), key("vault-2", VAULT, later))
            welt.reconcile(own, sicht)
            assertEquals(rekey("vault-2"), welt.runs(own), state.name)
        }
    }

    /**
     * Neben fälligen Läufen, auch denen eines anderen Mandanten, zählt `runDue` allein den Abgleich; `more` bleibt
     * falsch, ob er fällig ist oder nicht, und die Läufe bleiben unverändert.
     *
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `fällige Läufe ändern weder processed noch more`() {
        val other = TenantId("lauf-anderer").also(welt::tenant)
        active(key("mac-1", MAC, destroyedAt = at))
        for (own in listOf(tenant, other)) welt.reconcile(own, sicht)
        val runs = listOf(tenant, other).map(welt::runs)
        assertEquals(purge("mac-1"), runs.first())
        val work = welt.work(sicht)
        for ((scope, processed) in listOf(WorkScope.Tenant(tenant) to 1, WorkScope.AllTenants to 1)) {
            assertEquals(WorkResult(processed, false), work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope))
            assertEquals(WorkResult(0, false), work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, scope))
        }
        assertEquals(runs, listOf(tenant, other).map(welt::runs))
    }

    /**
     * Scheitert die Anlage eines Laufs, bleibt die ganze Transaktion ohne Wirkung: Stand, Zeile und Ereignisse stehen
     * wie zuvor, und der nächste Abgleich erfasst alles.
     *
     * @spec SPEC-236 Nr. 4 c)
     */
    @Test
    fun `scheitert ein Lauf, bleiben Stand, Zeile und Ereignisse unverändert`() {
        active(key("vault-1", VAULT))
        reconcile()
        active(key("vault-1", VAULT), key("vault-2", VAULT, later))
        var inserted = 0
        val failing = object : RecordStore by welt.welt.records {
            override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
                check(++inserted < 2) { "Ausfall beim zweiten Lauf" }
                welt.welt.records.insert(tx, tenantId, table, record)
            }
        }
        val work = welt.work(sicht, records = failing)
        val failure = assertThrows<BlfException> {
            work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(tenant))
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals("Ausfall beim zweiten Lauf", failure.cause?.message)
        assertEquals(listOf(PseudonymKeyRecord("vault-1", VAULT, from, version = 1)), welt.recorded(tenant))
        assertEquals(PseudonymSealState("vault-1", from), welt.seal(tenant))
        assertEquals(listOf("vault-1" to "INTRODUCED"), welt.events(tenant))
        assertEquals(emptyList<Any>(), welt.runs(tenant))
        reconcile()
        assertEquals(rekey("vault-2"), welt.runs(tenant))
        assertEquals(listOf("vault-1", "vault-2").map { it to "INTRODUCED" }, welt.events(tenant))
    }

    /**
     * @spec PSEUDO-E2E-012
     * @spec SPEC-240 Nr. 2
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `nach dem Restore entstehen Läufe auch ohne Formen und ihre Wiederholung wahrt die Quarantäne`() {
        active(key("mac-2", MAC), key("vault", VAULT))
        sicht.keys = sicht.keys!! + key("mac-0", MAC, from.minusSeconds(1), destroyedAt = at)
        reconcile()
        assertEquals(purge("mac-0"), welt.runs(tenant))
        val before = welt.events(tenant)
        reconcile()
        assertEquals(before, welt.events(tenant))
        suspendFirst()
        repeat(3) { restored() }
        val completed = TypedValue.Text("COMPLETED")
        val held = TypedValue.Text("QUARANTINED")
        assertEquals(setOf(held, completed), welt.runs(tenant).map { it["status"] }.toSet())
        assertTrue(welt.runs(tenant).all { it["processed"] == TypedValue.Integer(0) })
        val finished = welt.events(tenant)
        restored()
        assertEquals(finished, welt.events(tenant))
        assertEquals(2, welt.runs(tenant).size)
    }

    private fun suspendFirst() {
        val records = welt.welt.records
        val table = "blf_pseudonymization_run"
        welt.welt.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val first = records.find(tx, tenant, table, RecordQuery(limit = 1)).records.single()
            val status = Record(mapOf("status" to TypedValue.Text("QUARANTINED")))
            check(records.update(tx, tenant, table, listOf(first.fields.getValue("run_id")!!), first, status))
        }
    }

    private fun restored() {
        val env = welt.welt
        val instance = PseudonymKeyWork(
            env.unit, env.tenants, env.counters, env.records, AbgleichWelt.TYPES, sicht, env.writer,
            { welt.now }, { true }, objects = MemoryObjectStore(null),
        )
        instance.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(tenant))
    }

    private fun reconcile() = welt.reconcile(tenant, sicht)

    /** Die Sicht führt [keys] und nennt je Zweck den jüngsten ohne Marke als aktiven. */
    private fun active(vararg keys: PseudonymKeyState) {
        sicht.keys = keys.toList()
        for (purpose in KeyPurpose.entries) {
            val named = keys.filter {
                it.purpose == purpose && listOf(it.retiredAt, it.revokedAt, it.compromisedFrom, it.destroyedAt)
                    .all { mark -> mark == null }
            }.maxByOrNull { it.validFrom }
            sicht.names(purpose, *listOfNotNull(named?.keyId).toTypedArray())
        }
    }

    private fun rekey(sealKeyId: String?): List<Map<String, RecordValue>> =
        listOf("person" to "phone", "vehicle" to "plate").map { (type, attribute) ->
            run("REKEY_VAULT", type, attribute) + listOfNotNull(sealKeyId?.let { "seal_key_id" to TypedValue.Text(it) })
        }

    private fun purge(destroyedKeyId: String): List<Map<String, RecordValue>> =
        listOf("person" to "mail", "vehicle" to "vin").map { (type, attribute) ->
            run("PURGE_KEY_FORMS", type, attribute) + ("destroyed_key_id" to TypedValue.Text(destroyedKeyId))
        }

    private fun run(kind: String, type: String, attribute: String): Map<String, RecordValue> = mapOf(
        "kind" to TypedValue.Text(kind), "type_id" to TypedValue.Text(type),
        "attribute_id" to TypedValue.Text(attribute), "status" to TypedValue.Text("PENDING"),
        "processed" to TypedValue.Integer(0), "started_at" to RecordValue.DateTime(welt.now),
        "causes" to TypedValue.Text(CauseSetCodec.write(CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()))),
        "attempts" to TypedValue.Integer(0), "next_run_at" to RecordValue.DateTime(welt.now),
        "lease_version" to TypedValue.Integer(0),
    )

    private fun key(
        keyId: String, purpose: KeyPurpose, validFrom: Instant = from, retiredAt: Instant? = null,
        revokedAt: Instant? = null, compromisedFrom: Instant? = null, destroyedAt: Instant? = null,
    ) = PseudonymKeyState(keyId, purpose, 256, validFrom, retiredAt, revokedAt, compromisedFrom, destroyedAt)
}
