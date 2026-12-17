package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresRecalculationStandsTest {
    private val tenant = TenantId("werkstatt")
    private val other = TenantId("labor")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val installation = ProbeTransaction(TransactionScope.Installation)
    private val key = RecalculationStandKey(tenant, UUID(0, 7), "profil")
    private val probe = StandAccessProbe()
    private val bindings = mutableListOf<Pair<Transaction, TenantId>>()
    private val store = PostgresRecalculationStands { transaction, tenantId ->
        bindings += transaction to tenantId
        transaction.scope.requireTenant(tenantId)
        probe
    }

    /** @spec SPEC-441 Nr. 6 h) · Schlüssel und gelieferte Folgen je Attribut */
    @Test
    fun `Lesen unterscheidet Mandant Objekt Paket und Attribut`() {
        val otherTenant = key.copy(tenantId = other)
        val otherObject = key.copy(objectId = UUID(0, 8))
        val otherPackage = key.copy(packageId = "anderes-profil")
        probe.rows[key] = listOf("vorname" to 4L, "nachname" to 2L)
        probe.rows[otherTenant] = listOf("vorname" to 9L)
        probe.rows[otherPackage] = listOf("vorname" to 7L)

        assertEquals(mapOf("vorname" to 4L, "nachname" to 2L), read(tx, key))
        assertEquals(mapOf("vorname" to 9L), read(installation, otherTenant))
        assertTrue(read(tx, otherObject).isEmpty())
        assertEquals(mapOf("vorname" to 7L), read(installation, otherPackage))
        assertEquals(listOf(key, otherTenant, otherObject, otherPackage), probe.reads)
        assertEquals(listOf(tx to tenant, installation to other, tx to tenant, installation to tenant), bindings)
    }

    /** @spec SPEC-441 Nr. 6 h) · Folge und vollständige Attributmenge für denselben Schlüssel */
    @Test
    fun `Fortschreibung übergibt die vollständige Menge und unveränderte Folge`() {
        val attributes = setOf("vorname", "nachname")
        probe.updated = attributes.size

        store.recordCompletedSequence(tx, tenant, key.objectId, key.packageId, attributes, 4L)

        assertEquals(listOf(tx to tenant), bindings)
        assertEquals(listOf(StandWrite(key, attributes, 4L)), probe.writes)
    }

    /** @spec SPEC-441 Nr. 6 h) · leere Attributmenge ohne Änderung des Berechnungsstands */
    @Test
    fun `Leere Fortschreibung bindet die Transaktion und lässt den Schreibauftrag aus`() {
        store.recordCompletedSequence(installation, tenant, key.objectId, key.packageId, emptySet(), 4L)

        assertEquals(listOf(installation to tenant), bindings)
        assertTrue(probe.writes.isEmpty())
    }

    /** @spec SPEC-441 Nr. 2 g) · abgewiesener Bindungsauftrag lässt den Speichermitschnitt leer */
    @Test
    fun `Abgewiesene Bindung hinterlässt keinen Lese- oder Schreibauftrag`() {
        assertThrows<ScopeViolation> { read(tx, key.copy(tenantId = other)) }
        assertThrows<ScopeViolation> {
            store.recordCompletedSequence(tx, other, key.objectId, key.packageId, emptySet(), 4L)
        }

        assertEquals(listOf(tx to other, tx to other), bindings)
        assertTrue(probe.reads.isEmpty())
        assertTrue(probe.writes.isEmpty())
    }

    /** @spec SPEC-441 Nr. 6 h) · unvollständiges Schreibergebnis meldet den Konflikt */
    @Test
    fun `Unvollständige Fortschreibung meldet Konflikt`() {
        val attributes = setOf("vorname", "nachname")
        probe.updated = 1

        val failure = assertThrows<TransactionFailed> {
            store.recordCompletedSequence(tx, tenant, key.objectId, key.packageId, attributes, 3L)
        }

        assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
        assertEquals(listOf(StandWrite(key, attributes, 3L)), probe.writes)
    }

    private fun read(transaction: Transaction, key: RecalculationStandKey) =
        store.completedSequences(transaction, key.tenantId, key.objectId, key.packageId)

    private data class StandWrite(val key: RecalculationStandKey, val attributes: Set<String>, val sequence: Long)

    private class StandAccessProbe : RecalculationStandAccess {
        val rows = mutableMapOf<RecalculationStandKey, List<Pair<String, Long>>>()
        val reads = mutableListOf<RecalculationStandKey>()
        val writes = mutableListOf<StandWrite>()
        var updated = 0

        override fun read(key: RecalculationStandKey, accept: (String, Long) -> Unit) {
            reads += key
            rows[key].orEmpty().forEach { (attribute, sequence) -> accept(attribute, sequence) }
        }

        override fun record(key: RecalculationStandKey, attributes: Set<String>, sequence: Long): Int {
            writes += StandWrite(key, attributes, sequence)
            return updated
        }
    }
}
