package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.AuditReidentificationPurpose
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultReidentification
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteForms
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymVault
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.blf.api.AttributeContext
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der echte Port mit seinen Modulzeilen, MACs, Siegelungen und dem produktiven Ledger auf Speicheradaptern. */
internal class GrantWorkflowTest {
    private val tenant = TenantId("grant-test")
    private val scope = TransactionScope.Tenant(tenant)
    private var now = Instant.parse("2026-03-05T05:30:00Z")
    private val clock = Clock { now }
    private val storage = MemoryUnitOfWork(MemoryDatabase())
    private var unknown = false
    private var completed = 0
    private var auditUnavailable = false
    private val work = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            val result = storage.execute(scope, work)
            ++completed
            if (unknown) throw TransactionFailed(TransactionFailed.Kind.OUTCOME_UNKNOWN)
            return result
        }
    }
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val registry = TypeRegistry.register("referenzanwendung", listOf(RueckfuehrbarTestTypes))
    private var schema = checkNotNull(registry.snapshot(TYPE))
    private val types = CatalogView { schema.takeIf { it.typeId == TYPE } }
    private val objects = MemoryObjectStore(null, setOf(TYPE), tokenizedAttributes = setOf("token"))
    private val keys = MemoryPseudonymKeys(null, confirmationRequired = false)
    private val vault = MemoryPseudonymVault(null)
    private val target = UUID.randomUUID()
    private val tenants = MemoryTenantRegistry(null)
    private val entries = mutableListOf<CommandRecord>()
    private val backing = MemoryCommandStore(null)
    private val commands = object : CommandStore by backing {

        override fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord) {
            entries.add(record)
            backing.put(tx, tenantId, record)
        }
    }
    private val ledger = DefaultCommandLedger(commands, clock)
    private val events = arrayListOf<AuditEventDraft>()
    private val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            if (auditUnavailable) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            this@GrantWorkflowTest.events.addAll(events)
        }
    }
    private val applicant = context("one", "request")
    private val peer = context("two", "approve")
    private val permissions = setOf(
        Grant("request", "pseudonym.reidentify.request", TYPE),
        Grant("request", "attribute.read", TYPE),
        Grant("approve", "pseudonym.reidentify.approve", TYPE),
    )
    private val baseRights: AuthorizationStep = DefaultAuthorizationStep(
        tenants, GrantPolicy(permissions), MemoryPolicyData(null, MemoryDeterminations()), clock,
    )
    private var restricted = false
    private var restrictedAttribute: String? = null
    private val rights = object : AuthorizationStep by baseRights {
        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
            if (restricted && questions.any {
                    it.resource.kind == ResourceKind.ALL_OF_TYPE &&
                        (restrictedAttribute == null || it.resource.attributeId == restrictedAttribute)
                }) {
                throw BlfException(ErrorCode.ACCESS_DENIED)
            }
            return baseRights.authorize(tx, caller, questions)
        }
    }
    private val signals = MemoryObservability(null)
    private val port = DefaultReidentification(
        work, rights, objects, null, MemoryCounterStore(null), audit, clock, ledger, records, types, vault,
        keys, { true }, CorrelationIdForm(), signals,
    )

    init {
        work.execute(TransactionScope.Installation) { tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now)) }
        keys.introduce(tenant, "mac", KeyPurpose.MAC, 256, now.minusSeconds(30))
        keys.introduce(tenant, "vault", KeyPurpose.VAULT, 256, now.minusSeconds(30))
        work.execute(scope) { tx ->
            val writing = PseudonymWriteForms(keys, vault, RecordPseudonymKeyStore(records))
            val formed = writing.formForVersion(tx, AttributeContext(tenant, TYPE, "token"),
                Pseudonymization.TOKENIZED, TypedValue.Text("probe-279"))
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, target, TYPE,
                checkNotNull(registry.snapshot(TYPE)).version, 1, mapOf("token" to formed.value)))
        }
    }

    private fun context(name: String, role: String) = SecurityContext(
        name, "USER", "https://idp.example", tenant.value, null, setOf(role), now, UUID.randomUUID().toString(),
    )

    private fun request(command: String = "create") =
        port.request(applicant, TYPE, target, listOf("token"), ReidentificationPurpose.SECURITY_INCIDENT, command)

    private fun rejected(code: ErrorCode, call: () -> Any) {
        assertEquals(code, assertThrows<BlfException> { call() }.code)
    }

    /**
     * @spec SPEC-239 Nr. 3 und Nr. 5 · nur die fachlichen Phasen und keine Antwortwerte werden aufgezeichnet
     * @spec SPEC-239 Nr. 6 · Ereigniszählung allein nach Zweck
     */
    @Test
    fun `Ausgabe erst nach Entscheidung und genau einmal`() {
        val id = request()
        rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.execute(applicant, id) }
        port.decide(peer, id, GrantDecision.APPROVE, "ok")
        rejected(ErrorCode.ACCESS_DENIED) { port.execute(peer.copy(permissions = applicant.permissions), id) }
        assertEquals("probe-279", port.execute(applicant, id).values.getValue("token").value)
        rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.execute(applicant, id) }
        assertEquals(GrantStatus.USED, port.read(applicant, id).status)
        assertEquals(listOf("EXECUTED", "REJECTED", "EXECUTED", "REJECTED", "EXECUTED", "REJECTED"),
            events.map { it.outcome })
        assertTrue(events.all { it.reidentification?.grantId == id })
        val phases = events.map { checkNotNull(it.reidentification) }
        assertEquals(
            listOf("REQUESTED", "EXECUTED", "APPROVED", "EXECUTED", "EXECUTED", "EXECUTED"),
            phases.map { it.phase.name },
        )
        assertTrue(phases.all { it.purpose == AuditReidentificationPurpose.SECURITY_INCIDENT })
        assertTrue(phases.all { it.attributeIds == listOf("token") })
        assertTrue(events.all { it.objectRef.id == target.toString() })
        assertEquals(2, entries.size)
        assertTrue(entries.all { it.result == "\"$id\"" })
        assertTrue(entries.all { it.questions.isNotEmpty() })
        assertFalse(entries.toString().contains("probe-279"))
        assertFalse(events.toString().contains("probe-279"))
        signals.export()
        val observations = signals.received()
        assertEquals(4, observations.size)
        assertTrue(observations.all { "blf.reidentification.count" in it.toString() })
        assertTrue(observations.all { "purpose=SECURITY_INCIDENT" in it.toString() })
        for (marker in listOf("probe-279", target.toString(), id.toString(), applicant.correlationId)) {
            assertFalse(marker in observations.toString())
        }
    }

    /** @spec SPEC-239 Nr. 3 c) · derselbe Principal darf nur ablehnen */
    @Test
    fun `Vier Augen betreffen allein die Freigabe`() {
        val id = request()
        val first = applicant.copy(permissions = peer.permissions)
        rejected(ErrorCode.REIDENTIFICATION_DENIED) { port.decide(first, id, GrantDecision.APPROVE, "self") }
        assertEquals(GrantStatus.REQUESTED, port.read(applicant, id).status)
        port.decide(first, id, GrantDecision.REJECT, "no")
        assertEquals(GrantStatus.REJECTED, port.read(applicant, id).status)
    }

    /** @spec SPEC-443 Nr. 3 und 4 · Inhalt und Identität der Wiederholung */
    @Test
    fun `die Wiederholung öffnet keine zweite Freigabe`() {
        val id = request()
        val committed = completed
        assertEquals(id, request())
        assertEquals(committed, completed)
        rejected(ErrorCode.COMMAND_ID_CONFLICT) {
            port.request(applicant, TYPE, target, listOf("token"), ReidentificationPurpose.LEGAL_OBLIGATION, "create")
        }
        port.decide(peer, id, GrantDecision.APPROVE, "decision")
        port.decide(peer, id, GrantDecision.APPROVE, "decision")
        rejected(ErrorCode.COMMAND_ID_CONFLICT) { port.decide(peer, id, GrantDecision.REJECT, "decision") }
        assertEquals(2, events.size)
        assertEquals(committed + 1, completed)
    }

    /** @spec SPEC-239 Nr. 3 g) · der beobachtete Ablauf übersteht eine Korrektur der Uhr */
    @Test
    fun `die Fristen starten je Phase neu und enden offen`() {
        val id = request()
        now = now.plusSeconds(3599)
        port.decide(peer, id, GrantDecision.APPROVE, "yes")
        val end = checkNotNull(port.read(applicant, id).expiresAt)
        assertEquals(now.plus(Duration.ofHours(1)), end)
        now = end
        rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.execute(applicant, id) }
        now = end.minusSeconds(1)
        assertEquals(GrantStatus.EXPIRED, port.read(applicant, id).status)
    }

    /** @spec SPEC-239 Nr. 4 b) · Rechte, Anfordernder und Zustand vor jedem Aufruf der Verwahrung */
    @Test
    fun `Abweisung mit fehlendem Recht ändert eine offene Anforderung nicht`() {
        val id = request()
        keys.setReachable(false)
        val stranger = context("none", "blocked")
        now = now.plusSeconds(3600)
        rejected(ErrorCode.ACCESS_DENIED) { port.read(stranger, id) }
        rejected(ErrorCode.ACCESS_DENIED) { port.execute(stranger, id) }
        rejected(ErrorCode.ACCESS_DENIED) { port.decide(stranger, id, GrantDecision.APPROVE, "deny") }
        now = now.minusSeconds(1)
        assertEquals(GrantStatus.REQUESTED, port.read(applicant, id).status)
    }

    /** @spec SPEC-239 Nr. 3 e) · geht die Commit-Antwort verloren, liefert auch der nächste Versuch keinen Wert */
    @Test
    fun `verlorene Bestätigung verbraucht eine bereits geschriebene Freigabe`() {
        val id = request()
        port.decide(peer, id, GrantDecision.APPROVE, "approve")
        unknown = true
        rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { port.execute(applicant, id) }
        unknown = false
        rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.execute(applicant, id) }
    }

    /** @spec SPEC-239 Nr. 5 · der Nachweis ist Teil der Ausgabe */
    @Test
    fun `ein Ausfall des Audits verhindert die Antwort vor der Transaktionsgrenze`() {
        val id = request()
        port.decide(peer, id, GrantDecision.APPROVE, "approve")
        auditUnavailable = true
        rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { port.execute(applicant, id) }
        auditUnavailable = false
        assertEquals(GrantStatus.APPROVED, port.read(applicant, id).status)
        assertEquals("probe-279", port.execute(applicant, id).values.getValue("token").value)
    }

    /** @spec SPEC-239 Nr. 4 b) · ein nicht berechtigter Aufrufer sieht denselben Fehler wie bei einer fremden Kennung */
    @Test
    fun `die Ausführung unterscheidet unbekannte und fremde Kennungen nicht`() {
        val id = request()
        val second = applicant.copy(principalId = "second")
        rejected(ErrorCode.ACCESS_DENIED) { port.execute(second, UUID.randomUUID()) }
        rejected(ErrorCode.ACCESS_DENIED) { port.execute(second, id) }
        rejected(ErrorCode.ACCESS_DENIED) { port.execute(applicant.copy(issuer = "https://other.invalid"), id) }
    }

    /** @spec SPEC-484 Nr. 8 · nach dem Kontext folgt die Form vor der Fachberechtigung */
    @Test
    fun `die Kennung wird auch beim Aufrufer ohne Rechte geprüft`() {
        val stranger = context("guest", "without")
        rejected(ErrorCode.SCHEMA_VALIDATION_FAILED) {
            port.request(stranger, TYPE, target, listOf("token"), ReidentificationPurpose.SECURITY_INCIDENT, "bad id")
        }
        rejected(ErrorCode.SCHEMA_VALIDATION_FAILED) {
            port.decide(stranger, UUID.randomUUID(), GrantDecision.REJECT, "")
        }
        assertTrue(events.isEmpty())
    }

    /** @spec SPEC-239 Nr. 3 h) · Löschen beendet den offenen Antrag nicht, Freigabe und Ablauf verwenden Typrechte */
    @Test
    fun `nach dem Löschen läuft die neue Frist ab der Freigabe`() {
        val id = request()
        work.execute(scope) { tx -> assertTrue(objects.delete(tx, tenant, TYPE, target, 1)) }
        now = now.plusSeconds(3599)
        port.decide(peer, id, GrantDecision.APPROVE, "after-delete")
        val current = port.read(applicant, id)
        assertEquals(GrantStatus.APPROVED, current.status)
        assertEquals(now.plusSeconds(3600), current.expiresAt)
        rejected(ErrorCode.OBJECT_NOT_FOUND) { port.execute(applicant, id) }
        assertEquals(GrantStatus.APPROVED, port.read(applicant, id).status)
        now = now.plusSeconds(3600)
        assertEquals(GrantStatus.EXPIRED, port.read(applicant, id).status)
    }

    /** @spec SPEC-239 Nr. 4 c) · die Antwort folgt dem heutigen Stand statt einem alten Token */
    @Test
    fun `eine neue Form nach der Freigabe verdrängt die vorherige`() {
        val id = request()
        port.decide(peer, id, GrantDecision.APPROVE, "approve")
        work.execute(scope) { tx ->
            val writing = PseudonymWriteForms(keys, vault, RecordPseudonymKeyStore(records))
            val formed = writing.formForVersion(tx, AttributeContext(tenant, TYPE, "token"),
                Pseudonymization.TOKENIZED, TypedValue.Text("jetzt"))
            assertTrue(objects.delete(tx, tenant, TYPE, target, 1))
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, target, TYPE,
                checkNotNull(registry.snapshot(TYPE)).version, 2, mapOf("token" to formed.value)))
        }
        assertEquals("jetzt", port.execute(applicant, id).values.getValue("token").value)
    }

    /** @spec SPEC-239 Nr. 4 a) · ein fehlender Tresorwert lässt sich erst nach der Freigabe erkennen */
    @Test
    fun `ein gelöschter Wert gibt den Klartext der alten Form nicht mehr preis`() {
        val id = request()
        port.decide(peer, id, GrantDecision.APPROVE, "approve")
        work.execute(scope) { tx ->
            assertTrue(objects.delete(tx, tenant, TYPE, target, 1))
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, target, TYPE,
                checkNotNull(registry.snapshot(TYPE)).version, 2, emptyMap()))
        }
        rejected(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE) { port.execute(applicant, id) }
        assertEquals(GrantStatus.APPROVED, port.read(applicant, id).status)
    }

    /** @spec SPEC-484 Nr. 1 · beim erneuten Aufruf sind die heutigen Rechte maßgeblich */
    @Test
    fun `eine ausgeführte Entscheidung und eine Anforderung brauchen beim Replay weiter Rechte`() {
        val id = request()
        val former = applicant.copy(permissions = emptySet())
        rejected(ErrorCode.ACCESS_DENIED) {
            port.request(former, TYPE, target, listOf("token"), ReidentificationPurpose.SECURITY_INCIDENT, "create")
        }
        port.decide(peer, id, GrantDecision.APPROVE, "review")
        rejected(ErrorCode.ACCESS_DENIED) {
            port.decide(peer.copy(permissions = emptySet()), id, GrantDecision.APPROVE, "review")
        }
        rejected(ErrorCode.ACCESS_DENIED) { port.execute(former, id) }
        assertEquals(GrantStatus.APPROVED, port.read(applicant, id).status)
    }

    /** @spec SPEC-239 Nr. 4 b) · auch eine echte Freigabe des Nachbarn erscheint unbekannt */
    @Test
    fun `ein zweiter Mandant sieht keine Freigabe auch bei gleichem Aufrufer`() {
        val id = request()
        val foreign = TenantId("foreign-grant")
        work.execute(TransactionScope.Installation) { tenants.insert(it, Tenant(foreign, TenantState.ACTIVE, 1, now)) }
        val outsider = applicant.copy(tenantId = foreign.value)
        rejected(ErrorCode.ACCESS_DENIED) { port.read(outsider, id) }
        rejected(ErrorCode.ACCESS_DENIED) { port.execute(outsider, id) }
        rejected(ErrorCode.ACCESS_DENIED) {
            port.decide(peer.copy(tenantId = foreign.value), id, GrantDecision.APPROVE, "x")
        }
        assertEquals(GrantStatus.REQUESTED, port.read(applicant, id).status)
    }

    /** @spec SPEC-236 Nr. 5 · der Ausfall des Providers lässt die noch freigegebene Anforderung verwendbar */
    @Test
    fun `erst eine erfolgreiche Öffnung verbraucht eine Zusage`() {
        val id = request()
        keys.setReachable(false)
        port.decide(peer, id, GrantDecision.APPROVE, "approve")
        rejected(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) { port.execute(applicant, id) }
        assertEquals(GrantStatus.APPROVED, port.read(applicant, id).status)
        keys.setReachable(true)
        assertEquals("probe-279", port.execute(applicant, id).values.getValue("token").value)
    }

    /** @spec SPEC-239 Nr. 3 g) · die Grenze der Anforderung vor der Entscheidung */
    @Test
    fun `Ablauf genau in decide bleibt bei rückwärts laufender Uhr gespeichert`() {
        val id = request()
        now = now.plusSeconds(3600)
        rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.decide(peer, id, GrantDecision.APPROVE, "late") }
        now = now.minusSeconds(1)
        assertEquals(GrantStatus.EXPIRED, port.read(applicant, id).status)
    }

    /** @spec SPEC-239 Nr. 3 g) · die Grenze des Lesens nach der Freigabe */
    @Test
    fun `eine gelesene Freigabe endet am zweiten Stichtag`() {
        val id = request()
        port.decide(peer, id, GrantDecision.APPROVE, "approve")
        now = now.plusSeconds(3600)
        assertEquals(GrantStatus.EXPIRED, port.read(applicant, id).status)
        now = now.minusSeconds(1)
        rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.execute(applicant, id) }
    }

    /** @spec SPEC-239 Nr. 4 c) · die Bindung an ein einzelnes Objekt reicht nach dem Löschen nicht */
    @Test
    fun `ein gelöschtes Objekt verlangt Rechte auf Typebene in beiden Phasen`() {
        val id = request()
        work.execute(scope) { tx -> assertTrue(objects.delete(tx, tenant, TYPE, target, 1)) }
        restricted = true
        rejected(ErrorCode.ACCESS_DENIED) { port.decide(peer, id, GrantDecision.APPROVE, "only-object") }
        restricted = false
        assertEquals(GrantStatus.REQUESTED, port.read(applicant, id).status)
        port.decide(peer, id, GrantDecision.APPROVE, "allowed")
        restricted = true
        restrictedAttribute = "token"
        rejected(ErrorCode.ACCESS_DENIED) { port.execute(applicant, id) }
        restricted = false
        assertEquals(GrantStatus.APPROVED, port.read(applicant, id).status)
    }

    /** @spec SPEC-239 Nr. 3 e) · Erfolg und Abweisung protokollieren weder Token noch zurückgegebenen Wert */
    @Test
    fun `die Standardkanäle enthalten weder Klartext noch Token`() {
        val id = request()
        port.decide(peer, id, GrantDecision.APPROVE, "approved")
        val out = System.out
        val err = System.err
        val capture = ByteArrayOutputStream()
        PrintStream(capture).use { stream ->
            try {
                System.setOut(stream)
                System.setErr(stream)
                assertEquals("probe-279", port.execute(applicant, id).values.getValue("token").value)
                rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.execute(applicant, id) }
            } finally {
                System.setOut(out)
                System.setErr(err)
            }
        }
        assertFalse("probe-279" in capture.toString(Charsets.UTF_8))
        assertFalse("T1." in capture.toString(Charsets.UTF_8))
        assertFalse("T1." in entries.toString())
    }

    private companion object {
        const val TYPE = "contract_token"
    }

    /** @spec SPEC-239 Nr. 4 · ein stabiles Attribut sperrt auch eine gemischte Anforderung */
    @Test
    fun `ein deterministischer Anteil verhindert jede Freigabe`() {
        val token = schema.propertyDefinitions.single { it.attributeId == "token" }
        val stable = token.copy(attributeId = "stable", pseudonymization = Pseudonymization.DETERMINISTIC)
        schema = schema.copy(propertyDefinitions = schema.propertyDefinitions + stable)
        for (attributes in listOf(listOf("stable"), listOf("token", "stable"))) {
            rejected(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE) {
                port.request(applicant, TYPE, target, attributes, ReidentificationPurpose.SECURITY_INCIDENT, "stable")
            }
        }
        assertTrue(entries.isEmpty())
    }

    /** @spec SPEC-239 Nr. 3 · die Entscheidung erkennt das Fristende auch bei der zweiten Phase */
    @Test
    fun `eine zweite Entscheidung schreibt am Ende der Freigabe den Ablauf`() {
        val id = request()
        port.decide(peer, id, GrantDecision.APPROVE, "yes")
        now = now.plus(Duration.ofHours(1))
        rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.decide(peer, id, GrantDecision.REJECT, "again") }
        now = now.minusSeconds(1)
        assertEquals(GrantStatus.EXPIRED, port.read(applicant, id).status)
    }

    /** @spec SPEC-239 Nr. 3 · auch die Ausführung speichert den Ablauf einer offenen Anforderung */
    @Test
    fun `eine Ausführung erkennt den Ablauf vor der Entscheidung`() {
        val id = request()
        now = now.plus(Duration.ofHours(1))
        rejected(ErrorCode.REIDENTIFICATION_GRANT_INVALID) { port.execute(applicant, id) }
        now = now.minusSeconds(1)
        assertEquals(GrantStatus.EXPIRED, port.read(applicant, id).status)
    }
}
