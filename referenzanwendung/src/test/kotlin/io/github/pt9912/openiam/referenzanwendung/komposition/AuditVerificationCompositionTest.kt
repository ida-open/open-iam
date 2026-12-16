package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class AuditVerificationCompositionTest {
    private val tenants = compositionTenants()
    private val active = tenants.first().tenantId
    private val snapshot = CompositionReadProbe(tenants)
    private val chain = ChainReadProbe()
    private val keys = KeyReadProbe()

    /** @spec SPEC-441 Nr. 3 f) Das Register liefert die Mandanten in einem Installationslesestand. */
    @Test
    fun `Betreiberliste reicht den vollständigen Registerstand aus der Installationssicht durch`() {
        assertEquals(tenants.map { it.tenantId }, composition().tenantIds())

        val transaction = snapshot.transactions.single()
        assertEquals(TransactionScope.Installation, transaction.scope)
        assertEquals(listOf(transaction to null), snapshot.lists)
        assertTrue(chain.reads.isEmpty())
        assertTrue(keys.scopes.isEmpty())
    }

    /**
     * @spec SPEC-441 Nr. 7 Kopf, Prüfpunkte und Ereignisse verwenden je Kette dasselbe Lesebild.
     * @spec SPEC-482 Nr. 1 und 2 Auch für gesperrte und gelöschte Mandanten läuft die Betreiberprüfung.
     */
    @Test
    fun `Mandantenketten und Installationskette lesen Kopf Prüfpunkte und Ereignisse je im selben Lesestand`() {
        val verifier = composition().verifier

        for (tenant in tenants) {
            val result = verifier.verifyChain(tenant.tenantId, lastKnownSequence = null)
            assertEquals(tenant.tenantId, result.tenantId)
            assertEquals(VerificationResult.OK, result.result)
            assertTrue(result.findings.isEmpty())
        }
        val installation = verifier.verifyInstallationChain(lastKnownSequence = null)
        assertEquals(null, installation.tenantId)
        assertEquals(VerificationResult.OK, installation.result)
        assertTrue(installation.findings.isEmpty())

        val expectedScopes = tenants.map { TransactionScope.Tenant(it.tenantId) } + TransactionScope.Installation
        assertEquals(expectedScopes, snapshot.transactions.map { it.scope })
        assertEquals(expectedScopes, keys.scopes)
        assertEquals(
            snapshot.transactions.flatMap { tx ->
                listOf("Prüfpunkte", "Ereignisse", "Kopf").map { part -> ChainRead(tx, tx.scope, part) }
            },
            chain.reads,
        )
        assertEquals(
            snapshot.transactions.zip(tenants).map { (tx, tenant) ->
                CompositionReadProbe.Find(tx, tenant.tenantId, LockMode.NONE)
            },
            snapshot.finds,
        )
    }

    /** @spec SPEC-482 Nr. 1 und 7 Ein nie angelegter Mandant ergibt TENANT_UNKNOWN. */
    @Test
    fun `Unbekannter Mandant beendet den Versuch ohne Kettenzugriff`() {
        val unknown = TenantId("unbekannt")
        val failure = assertThrows<BlfException> { composition().verifier.verifyChain(unknown, null) }

        assertEquals(ErrorCode.TENANT_UNKNOWN, failure.code)
        val tx = snapshot.transactions.single()
        assertEquals(TransactionScope.Tenant(unknown), tx.scope)
        assertEquals(listOf(CompositionReadProbe.Find(tx, unknown, LockMode.NONE)), snapshot.finds)
        assertTrue(chain.reads.isEmpty())
        assertTrue(keys.scopes.isEmpty())
    }

    /** @spec SPEC-482 Nr. 7 Vor der Initialisierung beginnt keine Prüfung. */
    @Test
    fun `Prüfung vor Initialisierung öffnet keinen Lesestand`() {
        val failure = assertThrows<BlfException> { composition(ready = false).verifier.verifyChain(active, null) }

        assertEquals(ErrorCode.NOT_INITIALIZED, failure.code)
        assertTrue(snapshot.transactions.isEmpty())
        assertTrue(chain.reads.isEmpty())
        assertTrue(keys.scopes.isEmpty())
    }

    /** @spec SPEC-482 Nr. 9 Nicht geladene Prüfschlüssel ergeben NOT_EXECUTED. */
    @Test
    fun `Nicht verfügbare Prüfschlüssel ergeben keinen ausgeführten Kettenlauf`() {
        keys.unavailable = true

        val result = composition().verifier.verifyChain(active, null)

        assertEquals(active, result.tenantId)
        assertEquals(VerificationResult.NOT_EXECUTED, result.result)
        assertTrue(result.findings.isEmpty())
        assertEquals(listOf(TransactionScope.Tenant(active)), keys.scopes)
        assertTrue(chain.reads.isEmpty())
    }

    private fun composition(ready: Boolean = true) =
        AuditVerificationComposition(snapshot, snapshot, chain, "werkstatt-installation", keys, initialized = { ready })

    private data class ChainRead(val tx: Transaction, val scope: TransactionScope, val part: String)

    private class ChainReadProbe : AuditChainStore {
        val reads = mutableListOf<ChainRead>()

        override fun readHead(tx: Transaction, scope: TransactionScope): AuditHead {
            reads += ChainRead(tx, scope, "Kopf")
            return AuditHead(null, null)
        }

        override fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord> {
            assertEquals(null, after)
            assertTrue(limit > 0)
            reads += ChainRead(tx, scope, "Ereignisse")
            return emptyList()
        }

        override fun checkpoints(tx: Transaction, scope: TransactionScope): List<AuditCheckpoint> {
            reads += ChainRead(tx, scope, "Prüfpunkte")
            return emptyList()
        }

        override fun lockHead(tx: Transaction, scope: TransactionScope) = writeAttempt()
        override fun saveCheckpoint(tx: Transaction, scope: TransactionScope, checkpoint: AuditCheckpoint) = writeAttempt()
        override fun removeCheckpoints(tx: Transaction, scope: TransactionScope) = writeAttempt()
        override fun archive(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) = writeAttempt()
        override fun remove(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) = writeAttempt()

        private fun writeAttempt(): Nothing = throw AssertionError("Die Verifikation verwendet einen Lesestand")
    }

    private class KeyReadProbe : AuditKeyProvider {
        val scopes = mutableListOf<TransactionScope>()
        var unavailable = false

        override fun keys(scope: TransactionScope): List<AuditSigningKey> {
            scopes += scope
            if (unavailable) throw IllegalStateException("Prüfschlüssel nicht erreichbar")
            return emptyList()
        }

        override fun sign(scope: TransactionScope, keyId: String, data: ByteArray) =
            throw AssertionError("Der Prüflauf signiert nicht")
    }
}
