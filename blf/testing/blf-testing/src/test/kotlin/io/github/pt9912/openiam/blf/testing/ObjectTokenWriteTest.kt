package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.ACCOUNT
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import java.util.Base64
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Rückführbare Werte beim Schreiben über den Objektport des Kerns: Eintrag, Verweise, gebundener Stand. */
class ObjectTokenWriteTest {
    private val world = ObjectPseudonymWorld()
    private val vault = world.pseudonyms.vault
    private val macs = listOf("mac-1", "mac-2")

    /**
     * Ein neuer Klartext legt einen Eintrag mit einem Suchschlüssel je lesbarem Schlüssel und einem Verweis an. Ein
     * anderes Objekt mit demselben Klartext bekommt dasselbe Token, und die Zahl steigt um eins.
     *
     * @spec SPEC-237 Nr. 4
     * @spec SPEC-236 Nr. 2
     */
    @Test
    fun `ein neuer Klartext legt einen Eintrag an und ein vorhandener zählt einen Verweis`() {
        world.rotate(KeyPurpose.MAC, "mac-2")
        val first = world.create("pin" to "1234")
        val entry = world.entry(first, "pin")
        assertEquals(1L, entry.refCount)
        assertEquals(macs, entry.lookups.map { it.keyId }.sorted())
        assertEquals("1234", world.opened(entry))
        assertEquals(emptyList<Any>(), world.forms(first, "pin"))
        val second = world.create("pin" to "1234")
        assertEquals(world.form(first, "pin"), world.form(second, "pin"))
        assertEquals(listOf(2L), world.pseudonyms.entries(TENANT).map { it.refCount })
    }

    /**
     * Steht der Eintrag unter einem früheren Siegelschlüssel, siegelt die Mutation ihn aus dem gesetzten Klartext neu:
     * gleiches Token, alle bisherigen Suchschlüssel und der des neuen Schlüssels, ohne den bisherigen
     * Siegelschlüssel zu benutzen.
     *
     * @spec SPEC-236 Nr. 7 c)
     * @spec SPEC-236 Nr. 5 b)
     * @spec SPEC-236 Nr. 8 j)
     */
    @Test
    fun `ein Eintrag unter früherem Siegelschlüssel wird mit allen Suchschlüsseln neu gesiegelt`() {
        val first = world.create("pin" to "1234")
        val before = world.entry(first, "pin")
        world.rotate(KeyPurpose.VAULT, "vault-2")
        world.rotate(KeyPurpose.MAC, "mac-2")
        world.calls.clear()
        val second = world.create("pin" to "1234")
        assertFalse("open" in world.calls, world.calls.toString())
        val after = world.entry(second, "pin")
        assertEquals(before.token, after.token)
        assertEquals(listOf("vault-2", 2L), listOf(after.sealKeyId, after.refCount))
        assertEquals(macs, after.lookups.map { it.keyId }.sorted())
        assertTrue(after.lookups.single { it.keyId == "mac-1" }.mac.contentEquals(before.lookups.single().mac))
        assertEquals("1234", world.opened(after))
    }

    /**
     * Gibt eine andere Transaktion den Eintrag zwischen Finden und Binden frei oder verliert er den gesuchten
     * Suchschlüssel, ist das ein gewöhnlicher `CONFLICT`: Der Aufruf läuft neu, hier auch zweimal nacheinander, und
     * legt einen neuen Eintrag an.
     *
     * @spec SPEC-236 Nr. 8 j) · Satz 7
     */
    @Test
    fun `ein vor dem Binden verschwundener oder umgeschlüsselter Eintrag wiederholt den ganzen Aufruf`() {
        val changes = listOf<Pair<String, (VaultEntry) -> VaultEntry?>>(
            "freigegeben" to { null },
            "ohne Suchbezug" to { copy(it, lookups = listOf(VaultLookup("mac-1", ByteArray(32)))) },
        )
        for ((what, change) in changes) {
            val world = ObjectPseudonymWorld()
            var remaining = 2
            world.create("pin" to "1234")
            world.pseudonyms.vault.bound = { entry -> if (remaining-- > 0) change(entry) else entry }
            val attempts = world.fixture.unitOfWork.attempts
            val second = world.create("pin" to "1234")
            assertEquals(3, world.fixture.unitOfWork.attempts - attempts, what)
            assertEquals(2L, world.entry(second, "pin").refCount, what)
            assertEquals(1, world.fixture.state.history.count { it.id == second }, what)
        }
    }

    /**
     * Zählt und siegelt eine andere Transaktion zwischen Finden und Binden, wirkt die Mutation auf deren Stand: Beide
     * Verweise zählen, die Siegelung gehört dem Schlüssel der Siegelzeile, und kein Suchschlüssel geht verloren.
     *
     * @spec SPEC-236 Nr. 8 j) · Satz 5 und 6
     * @spec SPEC-241 Nr. 2 b)
     */
    @Test
    fun `die Mutation wirkt auf dem gebundenen und nicht auf dem gefundenen Stand`() {
        val first = world.create("pin" to "1234")
        val found = world.entry(first, "pin")
        val added = VaultLookup("mac-spaeter", ByteArray(32) { 7 })
        vault.beforeBinding = { peer, store, entry ->
            store.addRef(peer, TENANT, entry.context, entry.token)
            store.reseal(peer, TENANT, entry.context, entry.token, "vault-anderer", ByteArray(40), entry.lookups + added)
        }
        val second = world.create("pin" to "1234")
        val after = world.entry(second, "pin")
        assertEquals(listOf(found.token, "vault-1", 3L), listOf(after.token, after.sealKeyId, after.refCount))
        assertEquals(listOf("mac-1", "mac-spaeter"), after.lookups.map { it.keyId }.sorted())
        assertEquals("1234", world.opened(after))
    }

    /**
     * Ein gebundener Eintrag mit fremdem Kontext, ungültigem Token, ohne Verweis oder ohne Suchschlüssel ist ein
     * ungültiger Stand: `PSEUDONYMIZATION_UNAVAILABLE` nach einem Durchlauf, ohne Wirkung.
     *
     * @spec SPEC-236 Nr. 8 j) · Satz 8
     */
    @Test
    fun `ein ungültiger gebundener Stand endet ohne Wirkung und Wiederholung`() {
        world.create("pin" to "1234")
        val foreign = AttributeContext(TENANT, ACCOUNT, "phone")
        val invalid = listOf<Pair<String, (VaultEntry) -> VaultEntry>>(
            "Kontext" to { VaultEntry(foreign, it.token, it.lookups, it.sealKeyId, it.sealed, it.refCount) },
            "Token" to { VaultEntry(it.context, "kurz", it.lookups, it.sealKeyId, it.sealed, it.refCount) },
            "Verweise" to { VaultEntry(it.context, it.token, it.lookups, it.sealKeyId, it.sealed, 0) },
            "Suchschlüssel" to { copy(it, lookups = emptyList()) },
        )
        for ((what, change) in invalid) {
            vault.bound = change
            val before = world.effects()
            val attempts = world.fixture.unitOfWork.attempts
            assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, world.code(what) { world.create("pin" to "1234") })
            assertEquals(1, world.fixture.unitOfWork.attempts - attempts, what)
            assertEquals(before, world.effects(), what)
        }
    }

    /**
     * Der Tresor wird zuerst für die Formen der gesetzten Werte gelesen und danach beschrieben, gesetzte und
     * fortgeführte Werte gemeinsam, beides aufsteigend nach `attributeId`. Die Siegelzeile steht vor dem ersten
     * Tresoraufruf, und zwei Token brauchen so viele Abrufe des Siegelschlüssels wie eines.
     *
     * @spec SPEC-236 Nr. 7 a)
     * @spec SPEC-236 Nr. 2 · Reihenfolge der Attribute
     */
    @Test
    fun `die Siegelzeile steht einmal vor dem Tresor und die Attribute folgen aufsteigend`() {
        val writing = setOf("insert", "addRef", "reseal")
        fun assertAscending(read: List<String>, written: List<String>) {
            val vault = world.calls.filter { ' ' in it }
            val (writes, reads) = vault.partition { it.substringBefore(' ') in writing }
            assertEquals(reads + writes, vault)
            val attributes = listOf(reads, writes).map { calls -> calls.map { it.substringAfter(' ') } }
            assertEquals(attributes.map { it.sorted() }, attributes)
            assertEquals(listOf(read, written), attributes.map { it.distinct() })
        }
        fun sealReads() = world.calls.count { it == "activeKeyId-VAULT" }
        world.create("phone" to "0")
        world.calls.clear()
        world.create("phone" to "1")
        val once = sealReads()
        world.calls.clear()
        val id = world.create("pin" to "1", "nick" to "zwei", "phone" to "2", "mail" to "eins")
        assertEquals(once, sealReads())
        assertAscending(read = listOf("phone", "pin"), written = listOf("phone", "pin"))
        assertTrue(world.calls.indexOfFirst { it == "activeKeyId-VAULT" } < world.calls.indexOfFirst { ' ' in it })

        world.calls.clear()
        world.update(id, "pin" to "3", "mail" to "neu")
        assertAscending(read = listOf("pin"), written = listOf("phone", "pin"))
        assertTrue(world.calls.indexOf("activeKeyId-VAULT") in 0..<world.calls.indexOfFirst { ' ' in it })
    }

    /**
     * Eine Version, die ein Token allein fortführt oder entfernt, gelingt ohne jeden Aufruf der Schlüsselverwaltung.
     *
     * @spec SPEC-236 Nr. 5 c)
     */
    @Test
    fun `ein fortgeführtes oder entferntes Token braucht keine Schlüssel`() {
        val id = world.create("pin" to "1234", "phone" to "1")
        for (operation in listOf("keys", "activeKeyId-MAC", "activeKeyId-VAULT", "mac", "seal")) {
            world.pseudonyms.keys.faults.fail(TENANT, operation, Int.MAX_VALUE) { IllegalStateException("aus") }
        }
        world.calls.clear()
        assertEquals(2, world.update(id, "title" to "neu"))
        assertEquals(listOf("addRef phone", "addRef pin"), world.calls)
        world.calls.clear()
        assertEquals(3, world.update(id, "pin" to null))
        assertEquals(listOf("addRef phone"), world.calls)
        assertFalse("pin" in world.current(id).properties)
    }

    /**
     * Jede gespeicherte Version mit Token hält genau einen Verweis: neu, fortgeführt, erneut gesetzt, ersetzt und
     * entfernt. Ersetzen und Entfernen geben die Verweise der früheren Versionen nicht frei.
     *
     * @spec SPEC-236 Nr. 2 · Zahl der Versionen
     * @spec SPEC-240 Nr. 1
     */
    @Test
    fun `jede Version mit Token hält einen Verweis auf ihren Eintrag`() {
        val id = world.create("pin" to "1234")
        val first = world.entry(id, "pin").token
        fun counts() = world.pseudonyms.entries(TENANT).associate { it.token to it.refCount }
        assertEquals(mapOf(first to 1L), counts())
        world.update(id, "title" to "fortgeführt")
        assertEquals(mapOf(first to 2L), counts())
        world.update(id, "pin" to "1234")
        assertEquals(mapOf(first to 3L), counts())
        world.update(id, "pin" to "5678")
        val second = world.entry(id, "pin").token
        assertEquals(mapOf(first to 3L, second to 1L), counts())
        world.update(id, "pin" to null)
        assertEquals(mapOf(first to 3L, second to 1L), counts())
    }

    /**
     * Das Löschen gibt je Version einen Verweis frei: Der Eintrag eines Tokens, das auch ein anderes Objekt trägt,
     * bleibt mit verringerter Zahl, der allein getragene entfällt, und mit ihm die Gleichheitsformen des Objekts.
     *
     * @spec SPEC-240 Nr. 1
     */
    @Test
    fun `das Löschen verringert geteilte Einträge und entfernt allein getragene`() {
        val id = world.create("pin" to "geteilt", "phone" to "allein", "mail" to "ada@example.org")
        val other = world.create("pin" to "geteilt")
        world.update(id, "title" to "zweite Version")
        assertEquals(3L, world.entry(other, "pin").refCount)
        world.component.delete(world.admin, ObjectDeletion("weg", ACCOUNT, id, 2))
        assertEquals(listOf(world.form(other, "pin").removePrefix("T1.") to 1L),
            world.pseudonyms.entries(TENANT).map { it.token to it.refCount })
        assertEquals(emptyList<Any>(), world.forms(id, "mail"))
        world.create("mail" to "ada@example.org", "phone" to "allein")
    }

    /**
     * Trifft ein neues Token auf ein vorhandenes, bekommt der Wert im selben Durchlauf ein anderes samt eigener
     * Siegelung; der fremde Eintrag bleibt unverändert.
     *
     * @spec SPEC-237 Nr. 4 · Kollision des Tokens
     */
    @Test
    fun `eine Kollision des Tokens löst derselbe Durchlauf mit einem neuen Token`() {
        val bytes = ByteArray(32) { 5 }
        world.pseudonyms.keys.random += bytes
        world.create("pin" to "erste")
        val held = world.entries()
        world.pseudonyms.keys.random += bytes
        val attempts = world.fixture.unitOfWork.attempts
        val second = world.create("pin" to "zweite")
        assertEquals(1, world.fixture.unitOfWork.attempts - attempts)
        val taken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        assertNotEquals("T1.$taken", world.form(second, "pin"))
        assertEquals("zweite", world.opened(world.entry(second, "pin")))
        assertEquals(held.single(), world.entries().single { taken in it })
    }

    private fun copy(entry: VaultEntry, lookups: List<VaultLookup>) =
        VaultEntry(entry.context, entry.token, lookups, entry.sealKeyId, entry.sealed, entry.refCount)
}
