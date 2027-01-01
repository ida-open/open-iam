package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.PseudonymConflict
import io.github.pt9912.openiam.blf.security.pseudonym.ProposedPseudonyms
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteForms
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteValue
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.PeerUnitOfWork
import java.util.Base64
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** `propose` und `record` der Formbildung mit Tresor und Siegelzeile im Speicher, ohne Objektport. */
class PseudonymProposalTest {
    private val tenant = TenantId("vorgesehen")
    private val database = MemoryDatabase()
    private val work = PeerUnitOfWork(MemoryUnitOfWork(database))
    private val world = ObjectPortKernelPseudonyms(database, work)
    private val forms = world.writes

    /**
     * `propose` allein, festgeschrieben: weder Eintrag, Verweis, Neusiegelung noch Siegelzeile, bei fehlender
     * Zeile, bei einem Klartext ohne und mit Eintrag und nach einem Wechsel des Siegelschlüssels. Bei einem stabilen
     * Wert bleibt der Tresor ohne Aufruf.
     *
     * @spec SPEC-236 Nr. 1 · `propose` schreibt nichts
     */
    @Test
    fun `propose schreibt weder Eintrag noch Siegelzeile`() {
        inTenant { propose(it, "pin" to token("1234")) }
        assertEquals(emptyList<Any>(), world.entries(tenant))
        assertNull(world.seal(tenant))

        inTenant { tx -> forms.record(tx, propose(tx, "pin" to token("1234"))) }
        rotate(KeyPurpose.VAULT, "vault-2")
        val before = stored()
        world.calls.clear()
        inTenant { propose(it, "pin" to token("1234")) }
        inTenant { propose(it, "pin" to token("5678")) }
        assertEquals(before, stored())
        assertEquals(setOf("find pin", "getForUpdate pin", "get pin"), world.calls.filter { ' ' in it }.toSet())

        world.calls.clear()
        inTenant { tx -> forms.record(tx, propose(tx, "mail" to stable("ada@example.org"))) }
        assertEquals(emptyList<String>(), world.calls.filter { ' ' in it || "VAULT" in it })
        assertEquals(before, stored())
    }

    /**
     * `record` legt den Eintrag mit genau dem vorgesehenen Token an. Zu einem vorhandenen Eintrag ist dessen Form die
     * vorgesehene; `record` zählt sie und siegelt nach einem Schlüsselwechsel neu. Fortgeführte Token zählen dieselbe
     * Version, aufsteigend nach `attributeId`.
     *
     * @spec SPEC-236 Nr. 1 · `record` schreibt die vorgesehene Form
     * @spec SPEC-236 Nr. 2 · Verweise aufsteigend nach `attributeId`
     * @spec SPEC-236 Nr. 7 c)
     */
    @Test
    fun `record schreibt genau die vorgesehene Form`() {
        val first = inTenant { tx -> propose(tx, "pin" to token("1234")).also { forms.record(tx, it) } }
        val created = world.entries(tenant).single()
        assertEquals("T1.${created.token}", first.form("pin"))
        assertEquals(1L to "vault-1", created.refCount to created.sealKeyId)

        rotate(KeyPurpose.VAULT, "vault-2")
        val carried = mapOf("alt" to entry("alt", "0000"), "zusatz" to entry("zusatz", "9999"))
        world.calls.clear()
        val second = inTenant { tx ->
            propose(tx, "pin" to token("1234"), carried = carried).also { forms.record(tx, it) }
        }
        val reused = world.entries(tenant).single { it.context.attributeId == "pin" }
        assertEquals(first.form("pin"), second.form("pin"))
        assertEquals(2L to "vault-2", reused.refCount to reused.sealKeyId)
        assertEquals(listOf("addRef alt", "reseal pin", "addRef pin", "addRef zusatz"),
            world.calls.filter { it.startsWith("addRef") || it.startsWith("reseal") })
    }

    /**
     * Bei einem stabilen Wert nennt `propose` die Form unter dem aktiven Schlüssel und je lesbarem Schlüssel eine
     * Gleichheitsform, bei einem rückführbaren keine.
     *
     * @spec SPEC-236 Nr. 1 · Gleichheitsformen von `propose`
     * @spec SPEC-235 Nr. 7
     */
    @Test
    fun `propose nennt bei einem stabilen Wert jede Gleichheitsform`() {
        val before = inTenant { propose(it, "mail" to stable("ada@example.org")) }.form("mail")
        rotate(KeyPurpose.MAC, "mac-2")
        val proposed = inTenant { propose(it, "mail" to stable("ada@example.org"), "pin" to token("1234")) }
        val stable = proposed.values.getValue("mail")
        assertTrue(stable.value.form.startsWith("D1.mac-2."))
        assertEquals(mapOf("mac-1" to before, "mac-2" to stable.value.form),
            stable.equalityForms.associate { it.keyId to it.form })
        assertEquals(emptyList<Any>(), proposed.values.getValue("pin").equalityForms)
    }

    /**
     * Ein vergebenes Token beim Ziehen in `propose` ergibt im selben Durchlauf ein anderes, ohne Konflikt.
     *
     * @spec SPEC-237 Nr. 4 · Kollision von `(context, token)`
     * @spec SPEC-236 Nr. 1 · ein Token, zu dem `get` keinen Eintrag liefert
     */
    @Test
    fun `ein vergebenes Token ersetzt propose im selben Durchlauf`() {
        world.keys.random += listOf(bytes(1), bytes(1), bytes(2))
        inTenant { tx -> forms.record(tx, propose(tx, "pin" to token("1234"))) }
        val next = inTenant { tx -> propose(tx, "pin" to token("5678")).also { forms.record(tx, it) } }
        assertEquals("T1.${encoded(2)}", next.form("pin"))
        assertEquals(setOf(encoded(1), encoded(2)), world.entries(tenant).map { it.token }.toSet())
    }

    /**
     * Schreibt eine andere Transaktion nach `propose` die Siegelzeile, denselben Klartext oder dasselbe Token fest,
     * endet `record` mit dem gekennzeichneten `CONFLICT` und ohne eigenen Zustand. Die Wiederholung verwendet den
     * fremden Eintrag oder zieht ein neues Token.
     *
     * @spec SPEC-236 Nr. 1 · Treffer auf Vorhandenes in `record`
     * @spec SPEC-236 Nr. 7 b)
     * @spec SPEC-237 Nr. 4 · Suchschlüssel, Siegelzeile und Token
     */
    @Test
    fun `trifft record auf Vorhandenes ist es ein gekennzeichneter Konflikt ohne Wirkung`() {
        for (peer in listOf("Siegelzeile", "Suchschlüssel", "Token")) {
            val attribute = "pin_${peer.length}"
            if (peer != "Siegelzeile") world.reconcile(tenant)
            if (peer == "Token") world.keys.random += listOf(bytes(7), bytes(7), bytes(8))
            val failure = assertThrows<TransactionFailed>(peer) {
                inTenant { tx ->
                    val proposed = propose(tx, attribute to token("1234"))
                    inTenant { other ->
                        when (peer) {
                            "Siegelzeile" -> forms.formForVersion(other, context("fremd"), TOKENIZED, text("fremd"))
                            "Suchschlüssel" -> forms.formForVersion(other, context(attribute), TOKENIZED, text("1234"))
                            else -> forms.formForVersion(other, context(attribute), TOKENIZED, text("fremd"))
                        }
                    }
                    forms.record(tx, proposed)
                }
            }
            assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind, peer)
            assertTrue(failure.cause is PseudonymConflict, peer)
            val foreign = world.entries(tenant).filter { it.context.attributeId in setOf(attribute, "fremd") }
            assertTrue(foreign.all { it.refCount == 1L }, peer)
            val taken = foreign.filter { it.context.attributeId == attribute }.map { "T1.${it.token}" }
            assertEquals(if (peer == "Siegelzeile") 0 else 1, taken.size, peer)

            val again = inTenant { tx -> propose(tx, attribute to token("1234")).also { forms.record(tx, it) } }
            if (peer == "Suchschlüssel") assertEquals(taken.single(), again.form(attribute))
            if (peer == "Token") assertEquals("T1.${encoded(8)}", again.form(attribute))
        }
    }

    /**
     * Vorgesehene Formen gelten einmal, in ihrer Transaktion und an ihrer Formbildung; sonst weist `record` ohne
     * Wirkung ab. Ihre Textausgabe trägt keinen Klartext. Ein fremder Geltungsraum ist `ScopeViolation`.
     *
     * @spec SPEC-236 Nr. 1 · gilt allein in seiner Transaktion und gibt den Klartext nicht preis
     */
    @Test
    fun `vorgesehene Formen sind nicht übertragbar und nennen keinen Klartext`() {
        val left = inTenant { propose(it, "pin" to token("geheim"), "mail" to stable("geheim")) }
        assertThrows<IllegalArgumentException> { inTenant { forms.record(it, left) } }
        assertEquals(emptyList<Any>(), world.entries(tenant))
        assertNull(world.seal(tenant))

        inTenant { tx ->
            val proposed = propose(tx, "pin" to token("geheim"))
            val stranger = PseudonymWriteForms(world.keys, world.vault, world.recorded)
            assertThrows<IllegalArgumentException> { stranger.record(tx, proposed) }
            assertFalse("geheim" in "$proposed ${proposed.values} ${token("geheim")}", "$proposed")
            forms.record(tx, proposed)
            assertThrows<IllegalArgumentException> { forms.record(tx, proposed) }
        }
        assertEquals(1L, world.entries(tenant).single().refCount)
    }

    /**
     * Ohne nutzbaren Siegelschlüssel endet schon `propose`, mit und ohne Siegelzeile, und legt nichts an.
     *
     * @spec SPEC-236 Nr. 1 · fehlende Zeile prüft den aktiven Schlüssel
     * @spec SPEC-236 Nr. 7 a)
     */
    @Test
    fun `propose verlangt den nutzbaren Siegelschlüssel`() {
        for (existing in listOf(false, true)) {
            if (existing) world.reconcile(tenant)
            world.keys.faults.fail(tenant, "activeKeyId-VAULT") { IllegalStateException("aus") }
            val failure = assertThrows<BlfException> { inTenant { propose(it, "pin" to token("1234")) } }
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.code)
        }
        world.keys.set(tenant, world.keys.stock(tenant).let { stock ->
            KernelKeyStock(stock.keys + PseudonymKeyState("vault-9", KeyPurpose.VAULT, 256,
                stock.keys.first().validFrom.plusSeconds(9)), stock.active + (KeyPurpose.VAULT to "vault-9"))
        })
        world.calls.clear()
        val failure = assertThrows<BlfException> { inTenant { propose(it, "pin" to token("1234")) } }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.code)
        assertEquals(emptyList<String>(), world.calls.filter { ' ' in it })
        assertNotEquals("vault-9", world.seal(tenant)?.keyId)
    }

    private fun <T> inTenant(call: (Transaction) -> T): T = work.execute(TransactionScope.Tenant(tenant), call)

    private fun propose(
        tx: Transaction, vararg set: Pair<String, PseudonymWriteValue>,
        carried: Map<String, PseudonymizedValue> = emptyMap(),
    ) = forms.propose(tx, tenant, TYPE, mapOf(*set), carried)

    private fun ProposedPseudonyms.form(attribute: String) = values.getValue(attribute).value.form

    private fun entry(attribute: String, clear: String): PseudonymizedValue =
        inTenant { forms.formForVersion(it, context(attribute), TOKENIZED, text(clear)).value }

    private fun context(attribute: String) = AttributeContext(tenant, TYPE, attribute)

    private fun stored() = world.entries(tenant).map { entry ->
        listOf(entry.token, entry.refCount, entry.sealKeyId, entry.sealed.toList(), entry.lookups.map { it.keyId })
    } to world.seal(tenant)

    private fun rotate(purpose: KeyPurpose, next: String) {
        val stock = world.keys.stock(tenant)
        val at = stock.keys.maxOf { it.validFrom }.plusSeconds(1)
        val keys = stock.keys.map { if (it.keyId == stock.active[purpose]) it.copy(retiredAt = at) else it }
        world.keys.set(tenant, KernelKeyStock(
            keys + PseudonymKeyState(next, purpose, 256, at), stock.active + (purpose to next),
        ))
        world.reconcile(tenant)
    }

    private companion object {
        const val TYPE = "account"
        val TOKENIZED = Pseudonymization.TOKENIZED

        fun text(value: String) = TypedValue.Text(value)
        fun token(value: String) = PseudonymWriteValue(Pseudonymization.TOKENIZED, text(value))
        fun stable(value: String) = PseudonymWriteValue(Pseudonymization.DETERMINISTIC, text(value))
        fun bytes(seed: Int) = ByteArray(32) { seed.toByte() }
        fun encoded(seed: Int): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes(seed))
    }
}
