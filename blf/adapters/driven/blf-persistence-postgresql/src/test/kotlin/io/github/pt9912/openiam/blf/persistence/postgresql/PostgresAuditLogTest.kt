package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.Approver
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresAuditLogTest {
    private val tenant = TenantId("werkstatt")
    private val other = TenantId("labor")
    private val scope = TransactionScope.Tenant(tenant)
    private val tx = ProbeTransaction(scope)
    private val head = AuditHead(UUID(0, 170), "kopf-hash")
    private val probe = AppendProbe(tenant, null, head)

    private fun draft(governance: Governance? = null, drift: Drift? = null) = AuditEventDraft(
        tenant, UUID(0, 1), Actor("system", "worker"),
        "DRIFT_REPORTED", ObjectRef("MAPPING", null, "kc", 1), Instant.EPOCH, "corr", "EXECUTED",
        governance = governance, drift = drift,
    )

    private fun record(draft: AuditEventDraft) = AuditRecord(AuditEvent(draft, "p", "e"), Instant.EPOCH)

    private fun write(draft: AuditEventDraft): AuditAppendValues {
        val chain = AppendProbe(tenant, null, head)
        chain.log().append(tx, scope) { record(draft) }
        return chain.events.single()
    }

    /**
     * @spec SPEC-123 g) · Drift-Angaben im Ereignis
     * @spec SPEC-441 Nr. 7 · unveränderte Ergänzungen beim Schreiben
     */
    @Test
    fun `Drift und Governance gehen als kanonische Werte an den Ereignisauftrag`() {
        val event = draft(drift = Drift("kc", "ACCOUNT_REPLACED", count = 2, identityId = "i", found = true))
        val with = requireNotNull(write(event).tenantValues)

        assertEquals(
            """{"count":2,"finding":"ACCOUNT_REPLACED","found":true,"identityId":"i","targetId":"kc"}""",
            with.drift,
        )
        assertNull(with.governance)
        val without = requireNotNull(write(draft(governance = Governance("CREATE", identityId = "i"))).tenantValues)
        assertNull(without.drift)
        assertEquals("""{"identityId":"i","transition":"CREATE"}""", without.governance)
    }

    /** @spec SPEC-441 Nr. 7 · verschachtelte Governance bleibt im Ereignisauftrag unverändert */
    @Test
    fun `der gebundene Wert fuer governance liest sich unveraendert zurueck, geschachtelt, mit Zeilenumbruch und Gleichheit`() {
        val governance = Governance(
            transition = "END",
            endReason = "a=b\nc=d",
            validFrom = Instant.parse("2026-12-03T10:00:00.123Z"),
            approver = Approver("https://idp", "p=1\n2", "i"),
            before = mapOf("owners" to listOf("x=y\nz", "\"q\""), "approvalRequired" to true, "maxAssignmentDays" to 30L),
            after = mapOf("approvalStages" to listOf(mapOf("principals" to listOf("a\nb=c"), "stage" to 1L))),
        )
        val stored = requireNotNull(write(draft(governance = governance)).tenantValues?.governance)

        assertEquals(governance, AuditJson.readGovernance(stored))
        assertFalse(stored.contains('\n'))
    }

    /** @spec SPEC-123 Manipulationserkennung a) (3) · kanonische Millisekunden des Ereignisses */
    @Test
    fun `Ereignisauftrag hält den kanonischen Millisekundenanteil`() {
        val at = Instant.parse("2026-12-03T10:00:00.123456789Z")
        val stored = write(draft().copy(occurredAt = at))

        assertEquals("2026-12-03T10:00:00.123Z", stored.occurredAtColumn)
        assertEquals(at, stored.record.event.draft.occurredAt)
    }

    /** @spec SPEC-441 Nr. 7 · Kopfauftrag, Seal und Schreibreihenfolge */
    @Test
    fun `Anhängen fordert den Kopf vor seal und das Ereignis vor der Kopffortschreibung an`() {
        val expected = record(draft())

        val actual = probe.log().append(tx, scope) {
            probe.operations += "seal"
            expected
        }

        assertSame(expected, actual)
        assertSame(expected, probe.events.single().record)
        assertEquals(listOf(Binding(tx, scope, null)), probe.bindings)
        assertEquals(listOf("lockHead", "seal", "insert", "advanceHead"), probe.operations)
    }

    /**
     * @spec SPEC-441 Nr. 7 · seal empfängt den vom Zugriff gelieferten Kopf
     * Die technische Folgenummer steigt in beiden Aufträgen um eins.
     */
    @Test
    fun `die Folgenummer des Eintrags und des Kopfs ist die des Kopfs plus eins, seal sieht den Kopf`() {
        probe.sequence = 41L

        probe.log().append(tx, scope) { locked ->
            assertEquals(head, locked)
            record(draft())
        }

        assertEquals(42L, probe.events.single().sequence)
        assertEquals(42L, probe.updatedHeads.single().first)
    }

    /** @spec SPEC-441 Nr. 7 · der Schreibauftrag für den Kopf erhält Kennung und Hash */
    @Test
    fun `der Kopf nimmt Audit-Id und Hash des Eintrags auf`() {
        val expected = record(draft())

        probe.log().append(tx, scope) { expected }

        assertEquals(1L to AuditHead(expected.event.draft.auditId, expected.event.eventHash), probe.updatedHeads.single())
    }

    /**
     * `seal` liefert das Ereignis einer fremden Kette: in `TENANT` das eines anderen Mandanten oder der Installation,
     * in `INSTALLATION` das eines Mandanten oder einer anderen Installation. Nach dem Aufruf von `seal` entsteht kein Ereignis, und der Kopf bleibt;
     * die Meldung nennt weder Mandant noch Installation.
     *
     * @spec SPEC-441 Nr. 7 und Nr. 2 g) (2)
     */
    @Test
    fun `das Ereignis einer fremden Kette ist ein Fehler des Geltungsraums ohne Schreibauftrag`() {
        val installation = "werkstatt-installation"
        val installationTx = ProbeTransaction(TransactionScope.Installation)
        val installationDraft = draft().copy(tenantId = null, installationId = installation, action = "ROLE_CHANGE")
        val foreignInstallation = "other-installation"
        val rejected = listOf(
            Triple(probe, tx to scope, draft().copy(tenantId = other)),
            Triple(probe, tx to scope, installationDraft),
            Triple(AppendProbe(null, installation, AuditHead(null, null)),
                installationTx to TransactionScope.Installation, draft()),
            Triple(AppendProbe(null, installation, AuditHead(null, null)),
                installationTx to TransactionScope.Installation,
                installationDraft.copy(installationId = foreignInstallation)),
        )
        for ((chain, target, foreign) in rejected) {
            chain.operations.clear()
            var sealed = 0
            val failure = assertThrows<ScopeViolation> {
                chain.log(installation).append(target.first, target.second) {
                    sealed++
                    record(foreign)
                }
            }
            assertEquals(1, sealed)
            for (name in listOf(tenant.value, other.value, installation, foreignInstallation)) {
                assertFalse(failure.message.orEmpty().contains(name), name)
            }
            assertEquals(listOf("lockHead"), chain.operations)
            assertTrue(chain.events.isEmpty())
            assertTrue(chain.updatedHeads.isEmpty())
        }
    }

    /** @spec SPEC-352 Nr. 1 · die gewählte Installationsbindung führt den Ereignisauftrag */
    @Test
    fun `Installationsauftrag übernimmt Bindung und Ereigniswert`() {
        val installation = "werkstatt-installation"
        val installationTx = ProbeTransaction(TransactionScope.Installation)
        val chain = AppendProbe(null, installation, AuditHead(null, null))
        val expected = record(draft().copy(tenantId = null, installationId = installation, action = "ROLE_CHANGE"))

        val actual = chain.log(installation).append(installationTx, TransactionScope.Installation) { locked ->
            assertEquals(AuditHead(null, null), locked)
            expected
        }

        assertSame(expected, actual)
        assertEquals(listOf(Binding(installationTx, TransactionScope.Installation, installation)), chain.bindings)
        val event = chain.events.single()
        assertSame(expected, event.record)
        assertNull(event.tenantValues)
        val payload = AuditJson.readInstallationPayload(requireNotNull(event.payload))
        assertEquals(expected.event.draft.actor, payload.actor)
        assertEquals(expected.event.draft.objectRef, payload.objectRef)
    }

    /** @spec SPEC-441 Nr. 2 g) · abgewiesener Bindungsauftrag lässt den Audit-Mitschnitt leer */
    @Test
    fun `Abgewiesene Bindung hinterlässt die Audit-Operationen leer`() {
        val otherScope = TransactionScope.Tenant(other)
        val rejection = ScopeViolation()
        probe.rejection = rejection

        val failure = assertThrows<ScopeViolation> {
            probe.log().append(tx, otherScope) { error("seal wurde aufgerufen") }
        }

        assertSame(rejection, failure)
        assertEquals(listOf(Binding(tx, otherScope, null)), probe.bindings)
        assertTrue(probe.operations.isEmpty())
    }


    private data class Binding(val tx: Transaction, val scope: TransactionScope, val installationId: String?)

    private class AppendProbe(
        override val tenantId: TenantId?,
        override val installationId: String?,
        private val head: AuditHead,
    ) : AuditAppendAccess {
        val operations = mutableListOf<String>()
        val bindings = mutableListOf<Binding>()
        val events = mutableListOf<AuditAppendValues>()
        val updatedHeads = mutableListOf<Pair<Long, AuditHead>>()
        var sequence = 0L
        var rejection: ScopeViolation? = null

        fun log(configuredId: String? = null) = PostgresAuditLog(configuredId) { tx, scope, id ->
            bindings += Binding(tx, scope, id)
            rejection?.let { throw it }
            this
        }

        override fun lockHead(): Pair<Long, AuditHead> {
            operations += "lockHead"
            return sequence to head
        }

        override fun insert(values: AuditAppendValues) {
            operations += "insert"
            events += values
        }

        override fun advanceHead(sequence: Long, head: AuditHead) {
            operations += "advanceHead"
            updatedHeads += sequence to head
        }
    }
}
