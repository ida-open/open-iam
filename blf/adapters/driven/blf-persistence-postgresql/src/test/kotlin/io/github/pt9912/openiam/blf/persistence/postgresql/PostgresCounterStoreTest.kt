package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresCounterStoreTest {
    private val tenant = TenantId("werkstatt")
    private val other = TenantId("labor")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val installation = ProbeTransaction(TransactionScope.Installation)
    private val rights = CounterKey.Rights
    private val packageCounter = CounterKey.Package("profil")
    private val probe = CounterAccessProbe()
    private val bindings = mutableListOf<Pair<Transaction, TenantId>>()
    private val store = PostgresCounterStore { transaction, tenantId ->
        bindings += transaction to tenantId
        transaction.scope.requireTenant(tenantId)
        probe
    }

    /** @spec SPEC-441 Nr. 3 a) und b) · Zählerschlüssel und Reihenfolge der regulären Sperraufträge */
    @Test
    fun `Lese- und Sperrmodi erhalten Schlüssel und Reihenfolge`() {
        probe.current = 8L
        for (counter in listOf(rights, packageCounter, CounterKey.Package("anderes-profil"))) {
            assertEquals(8L, store.lock(tx, tenant, counter, CounterMode.READ, expected = null))
            expectCalls(Slot(counter), Read)
            assertEquals(8L, store.lock(tx, tenant, counter, CounterMode.SHARED, expected = 8L))
            expectCalls(Slot(counter), Acquire(CounterMode.SHARED), Read)
            assertEquals(8L, store.lock(tx, tenant, counter, CounterMode.EXCLUSIVE, expected = 8L))
            expectCalls(Slot(counter), Acquire(CounterMode.EXCLUSIVE), Read)
        }
        assertEquals(List(9) { tx to tenant }, bindings)
    }

    /** @spec SPEC-441 Nr. 3 a) · bereits gebundener geteilter Rechtezugriff und getrennte Paketsperre */
    @Test
    fun `Vorgehaltener Rechtezugriff erspart allein den geteilten Rechte-Sperrauftrag`() {
        probe.prelockedRights = true
        probe.current = 2L

        assertEquals(2L, store.lock(tx, tenant, rights, CounterMode.SHARED, expected = null))
        expectCalls(Slot(rights), Read)
        assertEquals(2L, store.lock(tx, tenant, packageCounter, CounterMode.SHARED, expected = null))
        expectCalls(Slot(packageCounter), Acquire(CounterMode.SHARED), Read)
        assertEquals(2L, store.lock(tx, tenant, rights, CounterMode.EXCLUSIVE, expected = null))
        expectCalls(Slot(rights), Acquire(CounterMode.EXCLUSIVE), Read)
    }

    /** @spec SPEC-441 Nr. 3 a) (1) · Anfangsstand und Erhöhung mit Rückgabe des neuen Stands */
    @Test
    fun `Erhöhung vergleicht den alten Stand und gibt den geschriebenen Nachfolger zurück`() {
        for (counter in listOf(rights, packageCounter)) {
            probe.current = null
            assertEquals(0L, store.lock(tx, tenant, counter, CounterMode.READ, expected = 0L))
            expectCalls(Slot(counter), Read)
            assertEquals(1L, store.lock(tx, tenant, counter, CounterMode.ADVANCE, expected = 0L))
            expectCalls(Slot(counter), Acquire(CounterMode.ADVANCE), Read, Write(1L))
            probe.current = 4L
            assertEquals(5L, store.lock(tx, tenant, counter, CounterMode.ADVANCE, expected = 4L))
            expectCalls(Slot(counter), Acquire(CounterMode.ADVANCE), Read, Write(5L))
            assertEquals(5L, store.lock(tx, tenant, counter, CounterMode.ADVANCE, expected = null))
            expectCalls(Slot(counter), Acquire(CounterMode.ADVANCE), Read, Write(5L))
        }
    }

    /** @spec SPEC-441 Nr. 3 a) · Erwartungsabweichung meldet Konflikt ohne Schreibauftrag */
    @Test
    fun `Abweichender Erwartungswert meldet Konflikt für beide Zählerschlüssel`() {
        probe.current = 4L
        for (counter in listOf(rights, packageCounter)) {
            for (expected in listOf(3L, 5L)) {
                val failure = assertThrows<TransactionFailed> {
                    store.lock(tx, tenant, counter, CounterMode.ADVANCE, expected)
                }
                assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
                expectCalls(Slot(counter), Acquire(CounterMode.ADVANCE), Read)
            }
        }
        val readFailure = assertThrows<TransactionFailed> {
            store.lock(tx, tenant, packageCounter, CounterMode.READ, expected = 5L)
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, readFailure.kind)
        expectCalls(Slot(packageCounter), Read)
    }

    /** @spec SPEC-441 Nr. 3 a) · Überlauf ersetzt den Stand durch keinen kleineren Wert */
    @Test
    fun `Obergrenze bricht die Erhöhung vor dem Schreibauftrag ab`() {
        probe.current = Long.MAX_VALUE

        assertThrows<RuntimeException> {
            store.lock(tx, tenant, packageCounter, CounterMode.ADVANCE, expected = Long.MAX_VALUE)
        }

        expectCalls(Slot(packageCounter), Acquire(CounterMode.ADVANCE), Read)
    }

    /** @spec SPEC-441 Nr. 4 d) · nur das verbleibende Löschbudget geht an die Paketzähler */
    @Test
    fun `Tilgung verwendet das verbleibende Limit und summiert beide Zählerarten`() {
        probe.removedRights = 1
        assertEquals(1, store.eraseTenant(tx, tenant, 1))
        expectCalls(EraseRights)

        probe.removedPackages = 0
        assertEquals(1, store.eraseTenant(tx, tenant, 3))
        expectCalls(EraseRights, ErasePackages(2))

        probe.removedPackages = 2
        assertEquals(3, store.eraseTenant(tx, tenant, 3))
        expectCalls(EraseRights, ErasePackages(2))

        probe.removedRights = 0
        assertEquals(2, store.eraseTenant(installation, other, 2))
        expectCalls(EraseRights, ErasePackages(2))
        assertEquals(listOf(tx to tenant, tx to tenant, tx to tenant, installation to other), bindings)
    }

    /** Technische Bestandsprobe für die positive Grenze des Adapteraufrufs. */
    @Test
    fun `Null als Löschlimit hinterlässt keinen Löschauftrag`() {
        assertThrows<IllegalArgumentException> { store.eraseTenant(tx, tenant, 0) }

        assertEquals(listOf(tx to tenant), bindings)
        assertTrue(probe.calls.isEmpty())
    }

    /** @spec SPEC-441 Nr. 2 g) · abgewiesener Bindungsauftrag lässt den Speichermitschnitt leer */
    @Test
    fun `Abgewiesene Bindung hinterlässt keinen Zählerauftrag`() {
        assertThrows<ScopeViolation> { store.lock(tx, other, rights, CounterMode.READ, expected = null) }
        assertThrows<ScopeViolation> { store.eraseTenant(tx, other, 1) }

        assertEquals(listOf(tx to other, tx to other), bindings)
        assertTrue(probe.calls.isEmpty())
    }

    private fun expectCalls(vararg expected: Call) {
        assertEquals(expected.toList(), probe.calls)
        probe.calls.clear()
    }

    private sealed interface Call
    private data class Slot(val counter: CounterKey) : Call
    private data class Acquire(val mode: CounterMode) : Call
    private data object Read : Call
    private data class Write(val value: Long) : Call
    private data object EraseRights : Call
    private data class ErasePackages(val limit: Int) : Call

    private class CounterAccessProbe : CounterAccess, CounterSlotAccess {
        val calls = mutableListOf<Call>()
        override var prelockedRights = false
        var current: Long? = null
        var removedRights = 0
        var removedPackages = 0

        override fun slot(counter: CounterKey): CounterSlotAccess {
            calls += Slot(counter)
            return this
        }

        override fun acquire(mode: CounterMode) {
            calls += Acquire(mode)
        }

        override fun read(): Long? {
            calls += Read
            return current
        }

        override fun write(value: Long) {
            calls += Write(value)
        }

        override fun eraseRights(): Int {
            calls += EraseRights
            return removedRights
        }

        override fun erasePackages(limit: Int): Int {
            calls += ErasePackages(limit)
            return removedPackages
        }
    }
}
