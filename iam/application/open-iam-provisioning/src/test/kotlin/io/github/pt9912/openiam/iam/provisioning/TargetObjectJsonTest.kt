package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.iam.api.TargetObject
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Welche Vergleichswerte ein Auftrag trägt: Text, Zahl, Wahrheitswert; nicht `UndeterminedValue`, nicht die Form. */
class TargetObjectJsonTest {
    private fun target(value: TypedValue?) = TargetObject(UUID(0, 1), "user", value)

    @Test
    fun `ein Vergleichswert aus Text, Zahl oder Wahrheitswert laeuft hin und zurueck`() {
        for (value in listOf(TypedValue.Text("a"), TypedValue.Integer(3), TypedValue.Bool(true))) {
            assertEquals(value, TargetObjectJson.read(TargetObjectJson.write(target(value))).matchValue)
        }
    }

    @Test
    fun `ein unbestimmter und ein pseudonymisierter Vergleichswert werden abgewiesen`() {
        assertThrows<IllegalArgumentException> { TargetObjectJson.write(target(UndeterminedValue)) }
        assertThrows<IllegalArgumentException> { TargetObjectJson.write(target(PseudonymizedValue("D1.k.x"))) }
    }
}
