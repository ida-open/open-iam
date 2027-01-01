package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.RecalculationJobFilter
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ActivityExecutionContext
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.memory.MemoryAllowlist
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditRetention
import io.github.pt9912.openiam.blf.testing.memory.MemoryBackgroundWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryIssuerRejection
import io.github.pt9912.openiam.blf.testing.memory.MemoryLifecycle
import io.github.pt9912.openiam.blf.testing.memory.MemoryOperatorBindings
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymizationRuns
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecalculationJobs
import io.github.pt9912.openiam.blf.testing.memory.MemoryReidentification
import io.github.pt9912.openiam.blf.testing.memory.MemoryUndeterminedValues
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Die Testdoubles der übrigen Driving Ports im Ausführungskontext einer Activity; den Objektport prüft [ActivityObjectPortTest]. */
class ActivityDoublesTest {
    /**
     * Ein Aufruf an einem frischen Double. [ohneKontext] ist der Code außerhalb des Kontexts; ohne ihn gelingt der
     * Aufruf. [bereitschaft] stellt das Double vor die Bereitschaft, wo es sie führt.
     */
    private class Fall<D : Any>(
        val name: String, val bau: () -> D, val ohneKontext: ErrorCode?, val bereitschaft: ((D) -> Unit)?,
        val ruf: (D) -> Any?,
    ) {
        fun rufen(bereit: Boolean, umgebung: (() -> Any?) -> Any? = { it() }): Result<Any?> {
            val double = bau().also { if (!bereit) checkNotNull(bereitschaft)(it) }
            return runCatching { umgebung { ruf(double) } }
        }
    }

    private val id = UUID(0, 1)
    private val ohneMandant = SecurityContext(
        "person", "USER", "https://issuer.example", null, null, emptySet(), Instant.EPOCH, UUID(0, 2).toString(),
    )
    private val fehlend = ErrorCode.TENANT_CONTEXT_MISSING
    private val ungueltig = AllowlistEntry(
        "schluessel", KeyAlgorithm.ED25519, OHNE_FORM, null, Instant.EPOCH, Instant.EPOCH.plusSeconds(1), null,
    )

    private val rueckfuehrung = listOf<Pair<String, (MemoryReidentification) -> Any?>>(
        "request" to {
            it.request(ohneMandant, "person", id, listOf("phone"), ReidentificationPurpose.SECURITY_INCIDENT, "c1")
        },
        "request mit Kennungen ohne Form" to {
            it.request(ohneMandant, OHNE_FORM, id, listOf(OHNE_FORM), ReidentificationPurpose.SECURITY_INCIDENT, OHNE_FORM)
        },
        "read" to { it.read(ohneMandant, id) },
        "decide mit commandId ohne Form" to { it.decide(ohneMandant, id, GrantDecision.APPROVE, OHNE_FORM) },
        "decide" to { it.decide(ohneMandant, id, GrantDecision.APPROVE, "c1") },
        "execute" to { it.execute(ohneMandant, id) },
    ).map { (name, ruf) ->
        Fall("ReidentificationPort.$name", { MemoryReidentification(null) }, fehlend, { it.setReady(false) }, ruf)
    }

    private val auftraege = listOf<Pair<String, (MemoryRecalculationJobs) -> Any?>>(
        "resume" to { it.resume(ohneMandant, id, "c1") },
        "discard" to { it.discard(ohneMandant, id, "c1") },
        "resume mit commandId ohne Form" to { it.resume(ohneMandant, id, OHNE_FORM) },
        "discard mit commandId ohne Form" to { it.discard(ohneMandant, id, OHNE_FORM) },
    ).map { (name, ruf) ->
        Fall("RecalculationJobPort.$name", { MemoryRecalculationJobs(null) }, fehlend, { it.setReady(false) }, ruf)
    }

    private val betrieb = listOf(
        Fall("AllowlistPort.apply", { MemoryAllowlist(null) }, null, { it.setReady(false) }) {
            it.apply(TransactionScope.Installation, emptyList(), null)
        },
        Fall("OperatorBindingPort.apply", { MemoryOperatorBindings(null) }, null, null) {
            it.apply(A, emptyList(), emptyList(), null)
        },
        Fall("OperatorBindingPort.apply ohne Form", { MemoryOperatorBindings(null) }, ErrorCode.OPERATOR_BINDING_INVALID, null) {
            it.apply(A, emptyList(), listOf(OHNE_FORM), null)
        },
        Fall("AllowlistPort.apply ohne Form", { MemoryAllowlist(null) }, ErrorCode.ALLOWLIST_INVALID, { it.setReady(false) }) {
            it.apply(TransactionScope.Installation, listOf(ungueltig), null)
        },
        Fall("BackgroundWorkPort.runDue", { MemoryBackgroundWork(null) }, ErrorCode.SCHEMA_VALIDATION_FAILED, {
            it.setReady(false)
        }) { it.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Installation) },
        Fall("IssuerRejectionPort.record", {
            MemoryIssuerRejection(null).apply { configure(null, 1, Duration.ofHours(1)) }
        }, ErrorCode.INSTALLATION_CONFIGURATION_INVALID, null) { it.record("issuer", "person", A, "korrelation") },
        Fall("FrameworkLifecycle.initialize", { MemoryLifecycle(null) }, null, null) {
            it.initialize(InitializationRequest())
        },
        Fall("FrameworkLifecycle.shutdown", { MemoryLifecycle(null) }, null, null) { it.shutdown(null) },
        Fall("AuditRetention.run", { MemoryAuditRetention(null).apply { activeTenants() } }, null, null) { it.run(A) },
        Fall("AuditRetention.runInstallation", { MemoryAuditRetention(null) }, null, null) { it.runInstallation() },
        Fall("UndeterminedValuePort.confirm", { MemoryUndeterminedValues(null) }, fehlend, null) {
            it.confirm(ohneMandant, id, "total", "0".repeat(64), "c1")
        },
        Fall("UndeterminedValuePort.confirm ohne Form", { MemoryUndeterminedValues(null) }, fehlend, null) {
            it.confirm(ohneMandant, id, OHNE_FORM, OHNE_FORM, OHNE_FORM)
        },
        Fall("PseudonymizationRunPort.resume", { MemoryPseudonymizationRuns(null) }, fehlend, { it.setReady(false) }) {
            it.resume(ohneMandant, id, "c1")
        },
        Fall("PseudonymizationRunPort.resume ohne Form", { MemoryPseudonymizationRuns(null) }, fehlend, {
            it.setReady(false)
        }) { it.resume(ohneMandant, id, OHNE_FORM) },
    )

    /**
     * Jede ändernde Operation endet im Kontext mit `ACCESS_DENIED`, vor der Bereitschaft mit `NOT_INITIALIZED` und
     * ohne Kontext mit ihrem eigenen Ergebnis.
     *
     * @spec SPEC-401 Nr. 3 d) Abweisung an den Testdoubles der Driving Ports
     */
    @Test
    fun `jedes Double weist aendernde Aufrufe aus dem Kontext ab wie der Kern`() {
        for (fall in rueckfuehrung + auftraege + betrieb) {
            abgewiesen(fall.rufen(true, ActivityExecutionContext::run), ErrorCode.ACCESS_DENIED, fall.name)
            if (fall.bereitschaft != null) {
                abgewiesen(fall.rufen(false, ActivityExecutionContext::run), ErrorCode.NOT_INITIALIZED, fall.name)
            }
            val frei = fall.rufen(true).exceptionOrNull()
            assertEquals(fall.ohneKontext, (frei as? BlfException)?.code, "${fall.name}: $frei")
            if (fall.ohneKontext == null) assertEquals(null, frei, fall.name)
        }
    }

    /**
     * Lesende Operationen neben einer gesperrten enden im Kontext wie außerhalb.
     *
     * @spec SPEC-401 Nr. 3 d) lesende Operationen an den Testdoubles
     */
    @Test
    fun `lesende Operationen der Doubles bleiben im Kontext zugaenglich`() {
        val lesend = listOf<Pair<String, () -> Any?>>(
            "RecalculationJobPort.list" to { MemoryRecalculationJobs(null).list(ohneMandant, RecalculationJobFilter(), null, null) },
            "UndeterminedValuePort.list" to { MemoryUndeterminedValues(null).list(ohneMandant, null, null) },
            "UndeterminedValuePort.preview" to { MemoryUndeterminedValues(null).preview(ohneMandant, id, "total") },
        )
        for ((name, ruf) in lesend) {
            abgewiesen(runCatching { ActivityExecutionContext.run(ruf) }, fehlend, name)
        }
        val laeufe = MemoryPseudonymizationRuns(null)
        val leser = laeufe.principal(A, "leser", setOf("pseudonymization.run.read"))
        assertEquals(emptyList<Any>(), ActivityExecutionContext.run { laeufe.list(leser, null, null) }.items)
        val unbekannt = runCatching { ActivityExecutionContext.run { laeufe.read(leser, id) } }
        abgewiesen(unbekannt, ErrorCode.OBJECT_NOT_FOUND, "PseudonymizationRunPort.read")
        assertEquals("CREATED", ActivityExecutionContext.run { MemoryLifecycle(null).state() }.name)
    }

    private companion object {
        /** Verletzt die Form von Typ, Merkmal, Befehl, Bindung und Digest. */
        const val OHNE_FORM = "Ohne Form"
    }
}
