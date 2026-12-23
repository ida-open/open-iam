package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresPseudonymVaultTest {
    private val tenant = TenantId("werkstatt")
    private val other = TenantId("labor")
    private val context = AttributeContext(tenant, "person", "kontakt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val probe = VaultAccessProbe()
    private val binds = mutableListOf<Pair<Transaction, TenantId>>()
    private val store = PostgresPseudonymVault { transaction, tenantId ->
        binds += transaction to tenantId
        transaction.scope.requireTenant(tenantId)
        probe
    }
    private val token = "token-a"
    private val mac = byteArrayOf(-1, 0, 1)
    private val sealed = byteArrayOf(1, 2, 3)
    private val lookups = listOf(VaultLookup("suche-1", mac), VaultLookup("suche-2", byteArrayOf(0, 1)))
    private val lookupValues = listOf(VaultLookupValues("suche-1", "_wAB"), VaultLookupValues("suche-2", "AAE"))

    /** @spec SPEC-236 Nr. 8 a) und b) · Fund und Fehlen sowie Kontext und Bytewerte */
    @Test
    fun `Suchschlüssel und Token liefern den Eintrag im Aufrufkontext oder null`() {
        val alternate = context.copy(attributeId = "telefon")
        val installation = ProbeTransaction(TransactionScope.Installation)
        probe.found = values(2L)

        assertEntry(context, requireNotNull(store.find(tx, tenant, context, "suche-1", mac)))
        assertEntry(alternate, requireNotNull(store.get(installation, tenant, alternate, token)))
        probe.found = null
        assertNull(store.find(tx, tenant, alternate, "suche-1", mac))
        assertNull(store.get(tx, tenant, context, "unbekannt"))
        assertEquals(listOf(Find(context, "suche-1", "_wAB"), Find(alternate, "suche-1", "_wAB")), probe.finds)
        assertEquals(listOf(Token(alternate, token), Token(context, "unbekannt")), probe.gets)
        assertEquals(listOf(tx to tenant, installation to tenant, tx to tenant, tx to tenant), binds)
    }

    /** @spec SPEC-236 Nr. 8 j) · eigener gesperrter Leseauftrag mit vollständigem Eintrag oder null */
    @Test
    fun `Gebundene Lesung geht als eigener Auftrag weiter und liefert den Eintrag oder null`() {
        probe.found = values(2L)
        assertEntry(context, requireNotNull(store.getForUpdate(tx, tenant, context, token)))
        probe.found = null
        assertNull(store.getForUpdate(tx, tenant, context, "unbekannt"))

        assertEquals(listOf(Token(context, token), Token(context, "unbekannt")), probe.bindings)
        assertTrue(probe.gets.isEmpty())
    }

    /** @spec SPEC-236 Nr. 8 b) · abweichender Kontext oder abgewiesene Bindung ohne Tresorauftrag */
    @Test
    fun `Unpassender Kontext und abgewiesene Mandantenbindung lassen Aufträge aus`() {
        val foreign = context.copy(tenantId = other)
        val installation = ProbeTransaction(TransactionScope.Installation)
        assertThrows<ScopeViolation> { store.get(installation, tenant, foreign, token) }
        assertThrows<ScopeViolation> { store.find(tx, tenant, foreign, "suche-1", mac) }
        assertThrows<ScopeViolation> { store.get(tx, other, foreign, token) }
        assertThrows<ScopeViolation> { store.getForUpdate(installation, tenant, foreign, token) }
        assertThrows<ScopeViolation> { store.getForUpdate(tx, other, foreign, token) }

        assertEquals(listOf(tx to other, tx to other), binds)
        assertTrue(probe.bindings.isEmpty())
        assertTrue(probe.finds.isEmpty())
        assertTrue(probe.gets.isEmpty())
    }

    /** @spec SPEC-236 Nr. 8 c) · Anfangsstand, Eintragsfelder und Duplikatfehler */
    @Test
    fun `Anlage prüft den Anfangszähler und ordnet die Eindeutigkeitsverletzung zu`() {
        for (invalid in listOf(-1L, 0L)) {
            assertThrows<IllegalArgumentException> { store.insert(tx, tenant, entry(invalid)) }
        }
        assertTrue(probe.insertions.isEmpty())

        store.insert(tx, tenant, entry(1L))
        probe.inserted = false
        assertDuplicate(assertThrows<StoreViolation> { store.insert(tx, tenant, entry(1L)) })

        assertEquals(List(2) { Insert(context, values(1L)) }, probe.insertions)
    }

    /** @spec SPEC-236 Nr. 8 d) und e) · Erhöhen und Freigabe mit getrennter Behandlung fehlender Einträge */
    @Test
    fun `Erhöhung und Freigabe geben den Schlüssel weiter und behandeln Fehlen getrennt`() {
        store.addRef(tx, tenant, context, token)
        store.release(tx, tenant, context, token)
        probe.added = false
        assertMissingEntry { store.addRef(tx, tenant, context, "unbekannt") }
        store.release(tx, tenant, context, "unbekannt")

        assertEquals(listOf(Token(context, token), Token(context, "unbekannt")), probe.increases)
        assertEquals(listOf(Token(context, token), Token(context, "unbekannt")), probe.releases)
    }

    /** @spec SPEC-236 Nr. 8 · `TransactionFailed` aus einem Verweis bleibt unverändert */
    @Test
    fun `Die Freigabe eines Verweises gibt TransactionFailed unverändert weiter`() {
        val expected = PostgresUnitOfWork.classify(SQLException("Tresorspeicher", "08006"))
        probe.releaseError = expected

        assertSame(expected, assertThrows<TransactionFailed> { store.release(tx, tenant, context, token) })

        assertEquals(listOf(Token(context, token)), probe.releases)
    }

    /** @spec SPEC-236 Nr. 8 d) und f) · neue Siegelung und Suchschlüssel sowie fehlender oder kollidierender Eintrag */
    @Test
    fun `Neusiegelung übergibt die neuen Werte und unterscheidet Fehlen von Duplikat`() {
        store.reseal(tx, tenant, context, token, "siegel-2", sealed, lookups)
        probe.resealed = null
        assertMissingEntry { store.reseal(tx, tenant, context, token, "siegel-2", sealed, lookups) }
        probe.resealed = false
        assertDuplicate(assertThrows<StoreViolation> {
            store.reseal(tx, tenant, context, token, "siegel-2", sealed, lookups)
        })

        assertEquals(List(3) { Reseal(context, token, "siegel-2", "AQID", lookupValues) }, probe.reseals)
    }

    /** @spec SPEC-236 Nr. 8 g) · positives Löschlimit und Ergebnis für Teilmenge, letzten Treffer und leeren Tresor */
    @Test
    fun `Begrenzte Tilgung reicht nur zulässige Grenzen weiter und gibt die Anzahl zurück`() {
        for (invalid in listOf(-1, 0)) {
            assertThrows<IllegalArgumentException> { store.eraseTenant(tx, tenant, invalid) }
        }
        assertTrue(probe.limits.isEmpty())

        probe.erased = 2
        assertEquals(2, store.eraseTenant(tx, tenant, 3))
        probe.erased = 1
        assertEquals(1, store.eraseTenant(tx, tenant, 1))
        probe.erased = 0
        assertEquals(0, store.eraseTenant(tx, tenant, 1))
        assertEquals(listOf(3, 1, 1), probe.limits)
    }

    /** Technische Bestandsprobe für die Abweisung einer unlesbaren Byteform im Speicher. */
    @Test
    fun `Ungültige Byteform ergibt einen Lesefehler ohne Speicherwert`() {
        probe.found = values(1L).copy(sealed = "%")

        val failure = assertThrows<IllegalStateException> { store.get(tx, tenant, context, token) }

        assertEquals("Ungültige Kodierung im Tresorspeicher", failure.message)
    }

    private fun entry(refCount: Long) = VaultEntry(context, token, lookups, "siegel-1", sealed, refCount)

    private fun values(refCount: Long) = VaultEntryValues(token, "siegel-1", "AQID", refCount, lookupValues)

    private fun assertEntry(owner: AttributeContext, actual: VaultEntry) {
        assertEquals(owner, actual.context)
        assertEquals(token, actual.token)
        assertEquals("siegel-1", actual.sealKeyId)
        assertEquals(2L, actual.refCount)
        assertArrayEquals(sealed, actual.sealed)
        assertEquals(lookups.map { it.keyId }, actual.lookups.map { it.keyId })
        lookups.zip(actual.lookups).forEach { (expected, observed) -> assertArrayEquals(expected.mac, observed.mac) }
    }

    private fun assertMissingEntry(work: () -> Unit) {
        val failure = assertThrows<Exception> { work() }

        assertFalse(failure is ScopeViolation)
        assertFalse(failure is StoreViolation && failure.code == StoreViolationCode.UNIQUENESS_VIOLATED)
    }

    private fun assertDuplicate(failure: StoreViolation) {
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, failure.code)
        assertEquals(context.typeId, failure.typeId)
        assertEquals(context.attributeId, failure.attributeId)
    }

    private data class Find(val context: AttributeContext, val keyId: String, val mac: String)
    private data class Token(val context: AttributeContext, val token: String)
    private data class Insert(val context: AttributeContext, val values: VaultEntryValues)
    private data class Reseal(
        val context: AttributeContext,
        val token: String,
        val sealKeyId: String,
        val sealed: String,
        val lookups: List<VaultLookupValues>,
    )

    private class VaultAccessProbe : VaultAccess {
        val finds = mutableListOf<Find>()
        val gets = mutableListOf<Token>()
        val bindings = mutableListOf<Token>()
        val insertions = mutableListOf<Insert>()
        val increases = mutableListOf<Token>()
        val releases = mutableListOf<Token>()
        val reseals = mutableListOf<Reseal>()
        val limits = mutableListOf<Int>()
        var found: VaultEntryValues? = null
        var inserted = true
        var added = true
        var releaseError: TransactionFailed? = null
        var resealed: Boolean? = true
        var erased = 0

        override fun find(context: AttributeContext, keyId: String, mac: String): VaultEntryValues? {
            finds += Find(context, keyId, mac)
            return found
        }

        override fun get(context: AttributeContext, token: String): VaultEntryValues? {
            gets += Token(context, token)
            return found
        }

        override fun getForUpdate(context: AttributeContext, token: String): VaultEntryValues? {
            bindings += Token(context, token)
            return found
        }

        override fun insert(context: AttributeContext, values: VaultEntryValues): Boolean {
            insertions += Insert(context, values)
            return inserted
        }

        override fun addRef(context: AttributeContext, token: String): Boolean {
            increases += Token(context, token)
            return added
        }

        override fun release(context: AttributeContext, token: String) {
            releases += Token(context, token)
            releaseError?.let { throw it }
        }

        override fun reseal(
            context: AttributeContext, token: String, sealKeyId: String, sealed: String, lookups: List<VaultLookupValues>,
        ): Boolean? {
            reseals += Reseal(context, token, sealKeyId, sealed, lookups)
            return resealed
        }

        override fun eraseTenant(limit: Int): Int {
            limits += limit
            return erased
        }
    }
}
