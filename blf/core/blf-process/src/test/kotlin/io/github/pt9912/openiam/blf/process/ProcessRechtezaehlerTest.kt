package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Sperre des Rechtezählers für `END_ASSIGNMENT` unter der Standwahl (SPEC-386 Nr. 6): Erhöht wird allein, wenn der
 * Schritt eine Zuweisung beendet; die Fixture steuert das Ergebnis der Vorbereitung über [outcome].
 *
 * @spec SPEC-386 Nr. 6
 * @spec SPEC-441 Nr. 3 b) Geteilte Katalogeintragssperre des gebundenen Pakets
 */
class ProcessRechtezaehlerTest : ProcessKernelFixture() {
    /**
     * Bereitet `END_ASSIGNMENT` `NO_EFFECT` vor, verwirft der Schritt den erhöhenden Versuch und schreibt unter
     * geteilter Sperre: Der Rechtezähler bleibt, die Instanz steht am Folgeschritt.
     *
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `NO_EFFECT unter der Standwahl erhoeht den Rechtezaehler nicht`() {
        outcome = { CommandResult.Outcome.NO_EFFECT }
        val first = started()

        assertEquals(StepOutcome.STEPPED, kernel.step(first))

        assertEquals(listOf("ADVANCE", "tenant", "ledger", "package:p", "SHARED", "tenant", "ledger", "package:p"), lockOrder)
        assertEquals(0L, revision)
        assertEquals(TypedValue.Text("after"), rows.getValue(first.instanceId.toString()).fields["current_step"])
    }

    /**
     * Beendet die Vorbereitung erst im geteilten Neubeginn eine Zuweisung, verlangt der Schritt wieder die erhöhende
     * Sperre und schreibt mit ihr: Der Rechtezähler steigt um eins.
     *
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Beenden nach geteiltem Neubeginn erhoeht den Rechtezaehler`() {
        var calls = 0
        outcome = { if (calls++ < 1) CommandResult.Outcome.NO_EFFECT else CommandResult.Outcome.APPLIED }
        val first = started()

        assertEquals(StepOutcome.STEPPED, kernel.step(first))

        assertEquals(
            listOf("ADVANCE", "tenant", "ledger", "package:p",
                "SHARED", "tenant", "ledger", "package:p", "ADVANCE", "tenant", "ledger", "package:p"),
            lockOrder,
        )
        assertEquals(1L, revision)
        assertEquals(TypedValue.Text("after"), rows.getValue(first.instanceId.toString()).fields["current_step"])
    }

    /**
     * Wechselt das Ergebnis mit dem Modus (unter `ADVANCE` `NO_EFFECT`, unter `SHARED` beendend), endet der Schritt
     * nach `transactionAttempts` Wechseln mit `CONFLICT` als gezähltem Versuch: Der Rechtezähler bleibt, die Instanz
     * steht am Schritt, `step_attempts` ist 1.
     *
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `Wechsel der Sperrmodi endet an der Grenze der Versuche`() {
        val limited = kernel(attempts = 2)
        outcome = {
            if (lockOrder.last { it == "ADVANCE" || it == "SHARED" } == "ADVANCE") CommandResult.Outcome.NO_EFFECT
            else CommandResult.Outcome.APPLIED
        }
        val first = started(limited)

        assertEquals(StepOutcome.RETRY, limited.step(first))

        assertEquals(
            listOf("ADVANCE", "tenant", "ledger", "package:p",
                "SHARED", "tenant", "ledger", "package:p", "ADVANCE", "tenant", "ledger", "package:p",
                "SHARED", "tenant", "package:p"),
            lockOrder,
        )
        assertEquals(0L, revision)
        assertEquals(TypedValue.Text("apply"), rows.getValue(first.instanceId.toString()).fields["current_step"])
        assertEquals(TypedValue.Integer(1), rows.getValue(first.instanceId.toString()).fields["step_attempts"])
    }

    /** Startet `act` (`END_ASSIGNMENT` an `apply`) und übernimmt die Instanz; [lockOrder] ist danach leer. */
    private fun started(on: ProcessKernel = kernel): ProcessInstance {
        thrown = null
        val event = Events.objectChanged(UUID.randomUUID(), "group", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> on.start(tx, tenant, event) }
        val first = on.claim(tenant).single()
        lockOrder.clear()
        return first
    }
}
