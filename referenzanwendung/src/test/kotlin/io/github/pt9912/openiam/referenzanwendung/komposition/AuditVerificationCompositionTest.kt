package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantChange
import io.github.pt9912.openiam.blf.api.TenantChangeTransition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class AuditVerificationCompositionTest {
    private val tenants = compositionTenants()
    private val active = tenants.first().tenantId
    private val snapshot = CompositionReadProbe(tenants)
    private val installationId = "werkstatt-installation"
    private val created = AuditEventDraft(
        tenantId = active,
        auditId = UUID(0, 1),
        actor = Actor("https://idp.example", "betrieb"),
        action = "TENANT_CHANGE",
        objectRef = ObjectRef("TENANT", null, active.value, 1L),
        occurredAt = tenants.first().since,
        correlationId = UUID(0, 7).toString(),
        outcome = "EXECUTED",
        tenantChange = TenantChange(TenantChangeTransition.CREATE, TenantState.ACTIVE),
    )
    private val unknownRequest = created.copy(
        tenantId = null, installationId = installationId, auditId = UUID(0, 2),
        occurredAt = created.occurredAt.plusSeconds(1), correlationId = UUID(0, 8).toString(),
        outcome = "REJECTED", reasonCode = ErrorCode.TENANT_UNKNOWN.name, tenantChange = null,
        objectRef = ObjectRef("TENANT", null, "unbekannt", null),
    )
    private val chain = ChainReadProbe(mapOf(
        TransactionScope.Tenant(active) to record(created, Sha256.hex(active.value)),
        TransactionScope.Installation to record(unknownRequest, AuditJson.installationRoot(installationId)),
    ))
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
     * @spec SPEC-482 Nr. 2 Der Betreiber prüft die gewählte Kette.
     */
    @Test
    fun `Mandantenkette und Installationskette lesen Kopf Prüfpunkte und Ereignisse je im selben Lesestand`() {
        val verifier = composition().verifier

        val result = verifier.verifyChain(active, lastKnownSequence = null)
        val installation = verifier.verifyInstallationChain(lastKnownSequence = null)

        assertEquals(active, result.tenantId)
        assertNull(installation.tenantId)
        for ((verification, event) in listOf(result to created, installation to unknownRequest)) {
            assertEquals(VerificationResult.OK, verification.result)
            assertEquals(event.auditId, verification.checkedFromAuditId)
            assertEquals(event.auditId, verification.checkedToAuditId)
            assertTrue(verification.findings.isEmpty())
        }
        val expectedScopes = listOf(TransactionScope.Tenant(active), TransactionScope.Installation)
        assertEquals(expectedScopes, snapshot.transactions.map { it.scope })
        assertEquals(expectedScopes, keys.scopes)
        for (tx in snapshot.transactions) {
            val reads = chain.reads.filter { it.tx == tx }
            assertEquals(3, reads.size)
            assertEquals(
                setOf("Prüfpunkte", "Ereignisse", "Kopf").map { part -> ChainRead(tx, tx.scope, part) }.toSet(),
                reads.toSet(),
            )
        }
        assertEquals(
            listOf(CompositionReadProbe.Find(snapshot.transactions.first(), active, LockMode.NONE)),
            snapshot.finds,
        )
        assertEquals(listOf(snapshot.transactions.last() to null), snapshot.lists)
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

    /** @spec SPEC-482 Nr. 7 Die öffentliche Installationsprüfung meldet NOT_INITIALIZED vor der Verbindung. */
    @Test
    fun `Die öffentlich aufgebaute Installationsprüfung wartet auf die Initialisierung`() {
        val app = AuditVerificationComposition(
            connections = { throw AssertionError("Die Vorprüfung fordert keine Verbindung an") },
            installationId = installationId,
            keys = keys,
            initialized = { false },
        )

        val failure = assertThrows<BlfException> { app.verifier.verifyInstallationChain(lastKnownSequence = null) }

        assertEquals(ErrorCode.NOT_INITIALIZED, failure.code)
        assertTrue(keys.scopes.isEmpty())
    }

    private fun composition(ready: Boolean = true) =
        AuditVerificationComposition(snapshot, snapshot, chain, installationId, keys, initialized = { ready })

    private fun record(draft: AuditEventDraft, root: String): AuditRecord =
        AuditRecord(AuditEvent(draft, root, ChainedAuditWriter.eventHash(draft, root)), draft.occurredAt)

    private data class ChainRead(val tx: Transaction, val scope: TransactionScope, val part: String)

    private class ChainReadProbe(private val records: Map<TransactionScope, AuditRecord>) : AuditChainStore {
        override fun chainTenantIds(tx: Transaction) = records.keys.filterIsInstance<TransactionScope.Tenant>()
            .map { it.tenantId.value }

        val reads = mutableListOf<ChainRead>()

        override fun readHead(tx: Transaction, scope: TransactionScope): AuditHead {
            reads += ChainRead(tx, scope, "Kopf")
            val event = records.getValue(scope).event
            return AuditHead(event.draft.auditId, event.eventHash)
        }

        override fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord> {
            assertEquals(null, after)
            assertTrue(limit > 0)
            reads += ChainRead(tx, scope, "Ereignisse")
            return listOf(records.getValue(scope))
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
