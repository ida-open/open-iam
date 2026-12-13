package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditSingleHolderTransition
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SingleHolder
import io.github.pt9912.openiam.blf.api.TargetRemovalParticipant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.security.AdoptOperatorBindings
import io.github.pt9912.openiam.blf.security.OperatorSourceProfile
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Logik von `AdoptOperatorBindings` über der Datenhaltung im Speicher ([SatzWelt]): Stand, Claims und
 * Zustand in den Tabellen von `blf-security`, Rechtezähler im `CounterStore`, Ereignisse durch `ChainedAuditWriter`.
 */
class OperatorBindingAdoptionTest {
    private var welt = SatzWelt(INSTALLATION)

    private fun reset() {
        welt = SatzWelt(INSTALLATION)
        welt.tenant(A)
        welt.tenant(B)
    }

    /**
     * Die Szenarien `OBP-SC-*` gegen die Übernahme mit verketteter Auditschrift, je Szenario ein frischer Aufbau.
     *
     * @spec SPEC-357
     */
    @Test
    fun `die Betreiberbindungs-Vertragsfaelle laufen gegen die Uebernahme ueber den Fakes und die verkettete Auditschrift`() {
        OperatorBindingScenarios.run("memory") {
            reset()
            val fixture = Fixture()
            OperatorBindingSubject(fixture.port, fixture)
        }.assertPassed()
    }

    /**
     * Ein Quelltyp ohne Profil ist `OPERATOR_BINDING_INVALID`; weder Stand noch Claim noch Zustand. `SPEC-357` Nr. 2
     * nennt ein Quellprofil unter `csv`, `successfactors` oder einer anderen Kennung als Programmfehler der Komposition
     * und kennt weder diesen Fall noch den Code; der Fall hält Fehlercode und Folge des Ist-Stands fest.
     */
    @Test
    fun `unbekannte Quellprofile werden abgewiesen bevor sie einen Wert belegen`() {
        reset()
        val port = adoption()
        val source = OperatorBinding(A, "custom", BindingKind.SOURCE, "ghost", location = "/anders")
        assertEquals(ErrorCode.OPERATOR_BINDING_INVALID,
            assertThrows<BlfException> { port.apply(A, listOf(source), emptyList()) }.code)
        assertTrue(port.adopted(A).isEmpty())
        assertTrue(claims().isEmpty())
        assertNull(version(A))
    }

    /**
     * Eine Erklärung mit fremdem Typ wird abgewiesen; Erklären, Ändern und Zurückziehen der Erklärung
     * schalten den Rechtezähler erst mit ihrer Wirkung weiter, jede Annahme mit Erklärung warnt mit Ziel und Typ, und die
     * Kette führt die Übergänge, ein Zurückziehen ohne Begründung.
     *
     * @spec SPEC-357 Nr. 7
     */
    @Test
    fun `Erklaerungen aendern nach Wirkung den Rechtezaehler und jede Annahme mit Erklaerung warnt`() {
        reset()
        val port = adoption()
        val first = target(A).copy(adapterType = "vault", singleHolder = SingleHolder("entity", "DEC-1"))
        val second = first.copy(singleHolder = SingleHolder("entity", "DEC-2"))
        val warnings = ArrayList<LogRecord>()
        val logger = Logger.getLogger(AdoptOperatorBindings::class.java.name)
        val collector = object : Handler() {
            override fun publish(record: LogRecord) { warnings.add(record) }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(collector)
        try {
            assertEquals(ErrorCode.OPERATOR_BINDING_INVALID, assertThrows<BlfException> {
                port.apply(A, listOf(first.copy(singleHolder = SingleHolder("User", "DEC-1"))), emptyList())
            }.code)
            port.apply(A, listOf(first), emptyList())
            assertEquals(1L, revision(A))
            port.apply(A, listOf(second), emptyList())
            assertEquals(1L, revision(A))
            port.apply(A, listOf(second), emptyList())
            assertEquals(2L, version(A))
            assertEquals(3, warnings.size)
            assertTrue(warnings.all { it.parameters.toList() == listOf("target", "entity") })
            val replacement = second.copy(bindingId = "replacement")
            port.apply(A, listOf(replacement), listOf(second.bindingId))
            assertEquals(2L, revision(A))
            port.apply(A, listOf(replacement.copy(singleHolder = null)), emptyList())
            assertEquals(3L, revision(A))
            val changes = events(A).mapNotNull { it.draft.bindingChange }.flatMap { it.singleHolder }
            assertEquals(listOf("DECLARED", "CHANGED", "WITHDRAWN", "DECLARED", "WITHDRAWN"),
                changes.map { it.change.name })
            assertTrue(changes.filter { it.change == AuditSingleHolderTransition.WITHDRAWN }
                .all { it.justification == null })
        } finally {
            logger.removeHandler(collector)
        }
    }

    /**
     * Aufbau der Szenarien: Entfernungen schreibt `removed` in die Installationstabelle der Probe-Deklaration in der
     * Transaktion der Übernahme; [failNextAdoption] lässt das nächste Anhängen an die Kette scheitern.
     */
    private inner class Fixture : OperatorBindingSourceFixture, TargetRemovalParticipant {
        private val named = HashMap<Pair<TenantId, String>, MutableList<String>>()
        private val fail = AtomicBoolean()
        private val audit = auditWriter { tx, scope, events ->
            if (fail.compareAndSet(true, false)) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            welt.writer.append(tx, scope, events)
        }
        val port = adoption(audit = audit, removal = this)

        override fun adopted(tenantId: TenantId) = port.adopted(tenantId)

        override fun changes(tenantId: TenantId): List<BindingChange> = events(tenantId).map { event ->
            val draft = event.draft
            val diff = draft.bindingChange
            BindingChange(draft.outcome, draft.actor, diff?.added.orEmpty().toSet(), diff?.removed.orEmpty().toSet(),
                diff?.changed.orEmpty().toSet(), CanonicalJson.write(AuditJson.eventContent(draft, event.previousHash)))
        }

        override fun nameTarget(tenantId: TenantId, targetId: String, bindingId: String) {
            named.getOrPut(tenantId to bindingId) { ArrayList() }.add(targetId)
        }

        override fun removedTargets(tenantId: TenantId): List<String> =
            welt.unit.execute(TransactionScope.Installation) { tx ->
                welt.records.find(tx, null, SatzWelt.PROBE_INSTALLATION, RecordQuery(limit = 100)).records.mapNotNull {
                    val note = (it.fields["note"] as TypedValue.Text).value
                    if (note.startsWith("${tenantId.value}:")) note.substringAfter(':') else null
                }.sorted()
            }

        override fun failNextAdoption() { fail.set(true) }

        override fun registerSourceType(adapterType: String, usesNetwork: Boolean) {
            check(PROFILES.getValue(adapterType).usesNetwork == usesNetwork)
        }

        override fun targetsNaming(tx: Transaction, tenantId: TenantId, bindingId: String): List<String> =
            named[tenantId to bindingId].orEmpty()

        override fun removed(tx: Transaction, tenantId: TenantId, targetId: String, causes: CauseSet) {
            welt.records.insert(tx, null, SatzWelt.PROBE_INSTALLATION, Record(mapOf(
                "id" to TypedValue.Text(UUID.randomUUID().toString()),
                "note" to TypedValue.Text("${tenantId.value}:$targetId"),
            )))
        }
    }

    private fun auditWriter(action: (Transaction, TransactionScope, List<AuditEventDraft>) -> Unit): AuditWriter =
        object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
                action(tx, scope, events)
        }

    private fun adoption(
        audit: AuditWriter = welt.writer,
        removal: TargetRemovalParticipant? = null,
    ) = AdoptOperatorBindings(welt.unit, welt.records, welt.tenants, welt.counters, audit, welt.clock, PROFILES, removal)

    private fun target(tenantId: TenantId) = OperatorBinding(tenantId, "binding", BindingKind.TARGET, "keycloak",
        targetId = "target", endpoints = listOf(Endpoint("https", "example.test", 443)),
        secretRefs = listOf(SecretRef("scope", "credential")))

    private fun events(tenantId: TenantId) = welt.records(TransactionScope.Tenant(tenantId)).map { it.event }

    private fun revision(tenantId: TenantId) = welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
        welt.counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.READ)
    }

    private fun claims(): Map<String, String> = welt.unit.execute(TransactionScope.Installation) { tx ->
        welt.records.find(tx, null, CLAIMS, RecordQuery(limit = 100)).records.associate {
            (it.fields["claim_key"] as TypedValue.Text).value to (it.fields["holder"] as TypedValue.Text).value
        }
    }

    private fun version(tenantId: TenantId): Long? = welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
        welt.records.get(tx, tenantId, STATE, listOf(TypedValue.Text("active")), LockMode.NONE)
            ?.let { (it.fields["version"] as TypedValue.Integer).value }
    }

    private companion object {
        const val INSTALLATION = "operator-binding-probe"
        const val CLAIMS = "blf_installation_binding_claim"
        const val STATE = "blf_operator_binding_state"
        val PROFILES = mapOf(
            "contract-local" to OperatorSourceProfile(false) { it == "contract-feed:/data" },
            "contract-network" to OperatorSourceProfile(true) { it == "https://feed.example/data" },
        )
    }
}
