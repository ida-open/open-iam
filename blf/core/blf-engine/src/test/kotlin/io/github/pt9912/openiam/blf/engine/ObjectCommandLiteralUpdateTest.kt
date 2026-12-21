package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ObjectCommandLiteralUpdateTest {
    /**
     * @spec SPEC-401 Nr. 1 e)
     * @spec SPEC-457 Nr. 1
     */
    @Test
    fun `ausgewertete Paketliterale erreichen Objektbefehl und gespeicherte Werte`() {
        val (result, stored) = ObjectProcessObjectCommandsTest().evaluateLiteralUpdate()
        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, stored.id), result)
        assertEquals(ObjectValue.Date(LocalDate.parse("2026-02-28")), stored.properties["due"])
        assertEquals(ObjectValue.DateTime(Instant.parse("2026-02-28T01:02:03.000001Z")), stored.properties["at"])
        assertEquals(TypedValue.Text("a"), stored.properties["kind"])
    }
}
