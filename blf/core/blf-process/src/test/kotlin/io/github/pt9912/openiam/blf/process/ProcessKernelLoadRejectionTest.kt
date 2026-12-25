package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Ladeabweisungen im Prozesspfad: Vorgang in Schritt und Übernahme, eigene und fremde Ausnahmen (SPEC-041 i)). */
class ProcessKernelLoadRejectionTest : ProcessKernelFixture() {
    private val rejectedStand = RejectedStand("policy", "2", "abgewiesen")

    /** Die vier fremden Typen: zwei Ladeabweisungen, ihr Code als `BlfException` und eine Ausnahme ohne Code. */
    private val foreign = listOf(
        RejectedRulePackageLoad(rejectedStand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
        RejectedModelLoad(rejectedStand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
        BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
        IllegalArgumentException("fremd"),
    )

    private fun instance() = rows.values.single().fields

    /** `ruleApproval`, `reasonCode` und Korrelation des Ereignisses [event] eines abgewiesenen Ladevorgangs. */
    private fun loadEvent(event: AuditEventDraft) = listOf(
        event.action, event.outcome, event.reasonCode, event.ruleApproval, event.objectRef.id, event.correlationId,
    )

    private fun loaded(stand: RejectedStand, correlation: String = "c") = listOf(
        "RULE_PACKAGE_CHANGE", "REJECTED", ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name,
        RuleApprovalChange(RuleApprovalTransition.LOADED, stand.version, stand.digest), stand.packageId, correlation,
    )

    /** Startet die Definition `assign` (Befehl `ASSIGN_ROLE`) und führt ihren ersten Versuch mit [modes] aus. */
    private fun assignAttempt(modes: ProcessCommandModes): StepOutcome {
        val assigning = kernel(modes = modes)
        val event = Events.objectChanged(UUID.randomUUID(), "role", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> assigning.start(tx, tenant, event) }
        return assigning.step(assigning.claim(tenant).single())
    }

    /**
     * S4: Eine `RejectedModelLoad`, die ein Ladevertrag im Befehl (etwa `guard.open`) vermerkt hat, erfasst `LOADED`
     * mit ihrem Stand und ihrem Code als `reasonCode`. Sie ist `POLICY_UNAVAILABLE`: Der Schritt wird ohne Versuch
     * wiederholt (`step_attempts` bleibt 0), und der zweite Durchlauf erfasst sein eigenes Ereignis.
     *
     * @spec SPEC-041 i) Ladeabweisung im Prozessschritt mit LOADED, Stand und reasonCode
     * @spec SPEC-386 Nr. 5 nicht auswertbares Modell ist POLICY_UNAVAILABLE
     * @spec SPEC-401 Nr. 3 e) (3) POLICY_UNAVAILABLE ohne Versuch, jeder Durchlauf erfasst sein Ereignis
     * @spec LH-FA-14 Negative · abgewiesenes Laden wird auditiert
     */
    @Test
    fun `eine vermerkte Ladeabweisung des Modells im Befehl erfasst LOADED und verbraucht keinen Versuch`() {
        loadNoted = true
        thrown = RejectedModelLoad(rejectedStand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)

        assertEquals(StepOutcome.RETRY, rejectedAttempt())
        assertEquals(listOf(loaded(rejectedStand)), appended.map(::loadEvent))
        assertEquals(TypedValue.Integer(0), instance()["step_attempts"])
        assertEquals(TypedValue.Text("RUNNING"), instance()["status"])

        now = now.plusSeconds(400)
        assertEquals(StepOutcome.RETRY, kernel.step(kernel.claim(tenant).single()))
        assertEquals(List(2) { loaded(rejectedStand) }, appended.map(::loadEvent))
        assertEquals(TypedValue.Integer(0), instance()["step_attempts"])
    }

    /**
     * S5: Dieselbe vermerkte Abweisung aus der Sperrwahl des Befehls (in der Komposition die Quellen in
     * `prepareRelation`) erfasst `LOADED` und verbraucht keinen Versuch; der Handler läuft nicht.
     *
     * @spec SPEC-041 i) Ladeabweisung im Prozessschritt mit LOADED, Stand und reasonCode
     * @spec SPEC-386 Nr. 5 nicht auswertbares Modell ist POLICY_UNAVAILABLE
     * @spec SPEC-401 Nr. 3 e) (3) POLICY_UNAVAILABLE ohne Versuch
     */
    @Test
    fun `eine vermerkte Ladeabweisung des Modells aus der Sperrwahl erfasst LOADED ohne Versuch`() {
        loadNoted = true
        thrown = null
        val failure = RejectedModelLoad(rejectedStand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)

        assertEquals(StepOutcome.RETRY, assignAttempt { _, _, _, _ -> raise(failure) })

        assertEquals(listOf(loaded(rejectedStand)), appended.map(::loadEvent))
        assertEquals(TypedValue.Integer(0), instance()["step_attempts"])
        assertEquals(0, handlerCalls)
    }

    /**
     * S2 und S6: Eine vermerkte `RejectedRulePackageLoad` aus der Auswertung bzw. dem Befehl erfasst `LOADED` mit Stand
     * und Code; sie zählt als Versuch.
     *
     * @spec SPEC-041 i) Ladeabweisung im Prozessschritt mit LOADED, Stand und reasonCode
     * @spec LH-FA-14 Negative · abgewiesenes Laden wird auditiert
     */
    @Test
    fun `eine vermerkte Ladeabweisung eines Regelstands aus Auswertung oder Befehl erfasst LOADED`() {
        loadNoted = true
        val failure = RejectedRulePackageLoad(rejectedStand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        for (source in listOf("Auswertung", "Befehl")) {
            rows.clear()
            appended.clear()
            evaluationFailure = failure.takeIf { source == "Auswertung" }
            thrown = failure.takeIf { source == "Befehl" }

            assertEquals(StepOutcome.RETRY, rejectedAttempt(), source)

            assertEquals(listOf(loaded(rejectedStand)), appended.map(::loadEvent), source)
            assertEquals(TypedValue.Integer(1), instance()["step_attempts"], source)
        }
    }

    /**
     * S1: Weist `definitions` den Stand der Instanz im Schritt ab (der Kern des Schritts liest einen anderen Inhalt
     * unter demselben Stand), erfasst der Schritt `LOADED` mit dem Stand der Instanz; der Versuch zählt.
     *
     * @spec SPEC-041 i) Ladeabweisung im Prozessschritt mit LOADED, Stand und reasonCode
     * @spec SPEC-041 d) Digest des Inhalts gegen den Stand beim Laden
     */
    @Test
    fun `eine Abweisung der Definition im Schritt erfasst LOADED mit dem Stand der Instanz`() {
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        val claimed = kernel.claim(tenant).single()
        val (_, other) = digested(read.canonical.replaceFirst("\"D\"", "\"E\""))

        assertEquals(StepOutcome.RETRY, kernel(stored = other).step(claimed))

        assertEquals(listOf(loaded(RejectedStand("p", "1", stand.digest))), appended.map(::loadEvent))
        assertEquals(TypedValue.Integer(1), instance()["step_attempts"])
    }

    /**
     * C1: Weist `definitions` den Stand bei der Übernahme ab, erfasst sie `LOADED` und wiederholt die Instanz ohne
     * Versuch: Allein `step_deferrals` und `next_run_at` ändern sich. Jeder Durchlauf erfasst sein eigenes Ereignis.
     *
     * @spec SPEC-041 i) Ladeabweisung vor der Übernahme mit LOADED
     * @spec SPEC-124 Übernahme nicht möglich
     */
    @Test
    fun `eine Abweisung der Definition bei der Uebernahme erfasst LOADED und laesst die Instanz`() {
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        val before = instance()
        val (_, other) = digested(read.canonical.replaceFirst("\"D\"", "\"E\""))

        val rejecting = kernel(stored = other)
        val booked = setOf("step_deferrals", "next_run_at")

        for (run in 1L..2L) {
            assertEquals(emptyList<ProcessInstance>(), rejecting.claim(tenant))
            assertEquals(List(run.toInt()) { loaded(RejectedStand("p", "1", stand.digest)) }, appended.map(::loadEvent))
            assertEquals(before - booked, instance() - booked)
            assertEquals(TypedValue.Integer(run), instance()["step_deferrals"])
            assertEquals(true, (instance().getValue("next_run_at") as RecordValue.DateTime).value > now)
            now = now.plusSeconds(400)
        }
    }

    /**
     * M1: Im Vorgang einer Fangstelle (etwa der Transaktion einer Mutation) ist die Abweisung des Prozessstands beim
     * Start vermerkt; ohne Vorgang ist sie es nicht.
     *
     * @spec SPEC-041 i) Ladeabweisung beim Start in einer Mutation
     */
    @Test
    fun `eine Abweisung der Definition beim Start ist im Vorgang vermerkt und ohne Vorgang nicht`() {
        val spaced = read.canonical.replaceFirst(":", ": ")
        LoadRejections.within {
            val failure = assertThrows<RejectedRulePackageLoad> { startWith(stand, spaced) }
            assertEquals(true, LoadRejections.noted(failure))
        }
        val outside = assertThrows<RejectedRulePackageLoad> { startWith(stand, spaced) }
        assertEquals(false, LoadRejections.noted(outside))
    }

    /**
     * S3 und S7: Eine Ausnahme eines anderen Vertrags in Auswertung, Befehl oder Sperrwahl, auch vom Typ einer
     * Ladeabweisung, erfasst kein Ereignis und ist ein gescheiterter Versuch nach `retryPolicy`.
     *
     * @spec SPEC-041 i) Ladeabweisung allein aus dem Laden
     * @spec SPEC-462 Nr. 7 gescheiterter Versuch nach retryPolicy
     * @spec SPEC-005 Nr. 3
     */
    @Test
    fun `eine Ausnahme eines anderen Vertrags im Schritt erfasst kein Ereignis und zaehlt den Versuch`() {
        for (failure in foreign) {
            for (source in listOf("Auswertung", "Befehl", "Sperrwahl")) {
                rows.clear()
                appended.clear()
                evaluationFailure = failure.takeIf { source == "Auswertung" }
                thrown = failure.takeIf { source == "Befehl" }
                val cell = "$source ${failure::class.simpleName}"

                val outcome = if (source == "Sperrwahl") assignAttempt { _, _, _, _ -> throw failure }
                else rejectedAttempt()

                assertEquals(StepOutcome.RETRY, outcome, cell)
                assertEquals(emptyList<AuditEventDraft>(), appended, cell)
                assertEquals(TypedValue.Integer(1), instance()["step_attempts"], cell)
            }
        }
    }
}
