package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.time.Duration
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Schritte, deren Frage nach den Eingängen keine Antwort bekommt, und ihr Fortgang nach der Reparatur. */
internal class CalculationInputsUnavailableTest : CalculationInputsFixture() {
    private val stand2 = RejectedStand("fremd", "7", "sha256:" + "c".repeat(64))
    private val revoke = assign("entzug", identity, roleId, END_ASSIGNMENT, "halt")
    private val fixed = assign("vergeben", identity, uuid(role), next = "halt")
    private val route = arrayOf(rule("frage"), branch("frage", "vergeben", "behalten"))

    private class Scenario(val name: String, val prepare: () -> UUID)

    /** Jeder fällige Schritt, dessen O ein Eintrag mit U über ein berechnetes Attribut betreffen kann. */
    private val scenarios = listOf(
        Scenario("Zuweisung") { own(grant) },
        Scenario("Zuweisung mit anderem Wert auf N") { own(grant).also { recalculated("$otherRole", p3) } },
        Scenario("Zuweisung, N abgewiesen") {
            blocked += "p3"
            own(grant).also { recalculated("$otherRole", p3) }
        },
        Scenario("Entzug") { own(revoke) },
        Scenario("Entzug mit anderem Wert auf N") { own(revoke).also { recalculated("$otherRole", p3) } },
        Scenario("Relation") {
            own("""{"stepId":"loesen","type":"APPLY_COMMAND","commandType":"DELETE_RELATION","next":"halt","fields":{
                "relationTypeId":${lit("gruppe")},"sourceId":$identity,"targetId":$roleId}}""")
        },
        Scenario("Schreiben") { own(update("schreiben", "marke" to roleId)) },
        Scenario("O auf anderem Weg") {
            conditions = mapOf("frage" to equal("berechnet", "$role"))
            own(*route, fixed, keep).also {
                recalculated("$otherRole", p3)
                steps(it)
            }
        },
        Scenario("Regel mit ausgelassener Position") {
            ruleCondition = call("eq", attr("berechnet"), attr("marke"))
            conditions = mapOf("frage" to Expr.Call("eq", listOf(
                Expr.Attr("berechnet"),
                Expr.Attr("marke"))))
            own(*route, fixed, keep).also { id ->
                storeEntries(id, entries(id) + entries(id).single().copy(
                    attributeId = "marke", value = null, causes = causes(p1), omitted = true))
            }
        },
        Scenario("offene Position, Befehl") {
            conditions = mapOf("frage" to equal("label", "3"))
            ownOpen(*route, grant, revoke.replace("entzug", "behalten")).also { steps(it) }
        },
        Scenario("offene Position, Regel") {
            conditions = mapOf("frage" to equal("label", "3"), "zweite" to equal("berechnet", "$role"))
            ownOpen(rule("zweite"), *route, fixed, revoke.replace("entzug", "behalten")).also { steps(it, 2) }
        },
    )

    private val failures = listOf<Pair<ErrorCode, () -> Nothing>>(
        ErrorCode.RULE_SNAPSHOT_UNAVAILABLE to { throw unloaded() },
        ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED to { rejectedLoad(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) },
        ErrorCode.RULE_SNAPSHOT_UNAVAILABLE to { rejectedLoad(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE) },
    )

    private fun rejectedLoad(code: ErrorCode): Nothing =
        LoadRejections.rules { throw RejectedRulePackageLoad(stand2, code) }

    /**
     * @spec SPEC-457 Nr. 6 i) (2) und (3) kein Kandidat, kein Versuch, Ereignis je Durchlauf
     * @spec SPEC-401 Nr. 4 a) (3) ohne Antwort keine Wahl
     * @spec SPEC-124 stepDeferrals und Wartezeit
     * @spec SPEC-454 Nr. 3 c) ohne Versuch
     */
    @Test
    fun `ohne Antwort wartet jeder Schritt, ohne etwas festzuhalten`() {
        for (scenario in scenarios) for ((index, failure) in failures.withIndex()) {
            fresh()
            val id = scenario.prepare()
            clear()
            answer = { failure.second() }
            val before = instance(id)
            val history = versions.toMap()
            val ledger = commands.toMap()
            repeat(ProcessKernel.MAX_ATTEMPTS + 2) { pass ->
                val name = "${scenario.name}, Fehler $index, Durchlauf $pass"
                assertEquals(StepOutcome.RETRY, retry(id), name)
                assertTrue(asked.isNotEmpty(), name)
                val after = instance(id)
                assertEquals(before.copy(leaseVersion = after.leaseVersion, nextRunAt = after.nextRunAt,
                    stepDeferrals = pass + 1L), after, name)
                assertWait(pass, after)
                assertSignal(failure.first, after)
                assertEquals(if (index == 0) 0 else 1, appended.size, name)
                appended.firstOrNull()?.let {
                    assertEquals(RuleApprovalTransition.LOADED, it.ruleApproval?.transition, name)
                    assertEquals(stand2.packageId to failure.first.name, it.objectRef.id to it.reasonCode)
                }
                assertEquals(0, contexts.size + applied.size + rightsAdvances, name)
                clear()
            }
            assertEquals(history to ledger, versions.toMap() to commands.toMap())
            assertEquals(1, rows.size)
        }
    }

    private fun assertWait(pass: Int, after: ProcessInstance) {
        val base = minOf(2_000.0 * Math.pow(2.0, pass.toDouble()), 300_000.0)
        val waited = Duration.between(now, after.nextRunAt).toMillis()
        assertTrue(waited in (base * 0.8).toLong()..minOf(base * 1.2, 300_000.0).toLong(), "$pass: $waited")
    }

    private fun assertSignal(code: ErrorCode, after: ProcessInstance) {
        assertEquals(listOf(Triple("blf.process.step.deferred", 1L, mapOf("code" to code.name))), counted)
        assertEquals(LogLevel.WARN to code.name, logged.single().let { it.level to it.fields["code"] })
        assertEquals(after.currentStep, logged.single().fields["step_id"])
    }

    /** @spec SPEC-457 Nr. 6 i) allein die Frage wartet; ein nicht ladbarer gebundener Stand zählt als Versuch */
    @Test
    fun `der nicht ladbare gebundene Stand behaelt seine Folge`() {
        val id = own(grant)
        chooseFailure = RejectedRulePackageLoad(stand2, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
        repeat(ProcessKernel.MAX_ATTEMPTS - 1) { pass ->
            assertEquals(StepOutcome.RETRY, retry(id))
            assertEquals(pass + 1L to 0L, instance(id).stepAttempts to instance(id).stepDeferrals)
        }
        assertEquals(StepOutcome.FAILED, retry(id))
        assertEquals(emptyList<Any>(), asked + counted)
    }

    private fun waited(id: UUID) {
        answer = { rejectedLoad(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) }
        repeat(3) { assertEquals(StepOutcome.RETRY, retry(id)) }
        assertEquals(3L, instance(id).stepDeferrals)
        due(id)
        clear()
    }

    /**
     * Nach der Reparatur zählt die Antwort der jetzt aktiven Stände. Die erste geht ein, die zweite nicht.
     *
     * @spec SPEC-457 Nr. 6 i) (2) danach die genaue Menge
     */
    @Test
    fun `nach der Reparatur entscheidet die genaue Menge ueber die Zuweisung`() {
        val denied = own(grant, fixed.replace("vergeben", "nochmal"))
        waited(denied)
        answer = entering
        assertEquals(StepOutcome.FAILED, stepAssign(denied))
        assertTrue(p2 in authors() && applied.isEmpty())
        fresh()
        val granted = own(grant.replace("halt", "nochmal"), fixed.replace("vergeben", "nochmal"))
        waited(granted)
        answer = unrelated
        steps(granted)
        assertEquals(0L, instance(granted).stepDeferrals)
        assertEquals(TypedValue.Text("$role"), applied.single()["roleId"])
        assertFalse(p2 in authors())
        steps(granted)
        assertFalse(p2 in authors())
        assertEquals(2, applied.size)
    }

    /**
     * Der Entzug trifft `role`; ob sie gewährt oder verbietet, entscheidet erst die Anwendung mit denselben Feldern.
     *
     * @spec SPEC-457 Nr. 6 i) (2) ein Entzug wirkt nach der Reparatur einmal
     * @spec SPEC-402 Nr. 7 b) Urheber der Zuweisungslage
     */
    @Test
    fun `nach der Reparatur wirkt der Entzug genau einmal ohne unbeteiligte Urheber`() {
        rejected += "p2"
        val id = own(revoke.replace("halt", "nochmal"), fixed.replace("vergeben", "nochmal"))
        waited(id)
        answer = unrelated
        steps(id)
        assertEquals(causes(p1), contexts.single().causes)
        assertEquals(1, applied.size)
        assertEquals(0L, instance(id).stepDeferrals)
        steps(id)
        assertEquals(listOf("entzug", "nochmal"), contexts.map { it.stepId })
        assertFalse(p2 in authors())
        fresh()
        rejected += "p2"
        val entered = own(revoke)
        waited(entered)
        answer = entering
        assertEquals(StepOutcome.FAILED, stepAssign(entered))
        assertTrue(p2 in authors() && applied.isEmpty())
    }
}
