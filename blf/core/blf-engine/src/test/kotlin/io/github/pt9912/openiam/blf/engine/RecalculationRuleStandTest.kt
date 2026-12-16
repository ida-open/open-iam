package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class RecalculationRuleStandTest : RecalculationFixture() {
    /** @spec SPEC-030 Die abgelehnte Anlage hinterlässt bei einem inkompatiblen aktiven Regelstand keine Mutation. */
    @Test
    fun `Anlage nach Typwechsel lehnt den aktiven Regelstand ab`() {
        catalog.activate(a, anzeige)
        val created = create(commandId = "vor-typstandwechsel")
        assertEquals(created.objectId, jobsOf(a).single().objectId)
        val published = catalog.active.getValue(a).single()

        val original = checkNotNull(catalog.snapshot("identity"))
        val changed = original.copy(propertyDefinitions = original.propertyDefinitions.map { property ->
            if (property.attributeId == "display_name") property.copy(dataType = DataType.BOOLEAN) else property
        }.sortedBy { it.attributeId })
        val restartedCatalog = StubCatalog(listOf(changed)).apply {
            active[a] = mutableListOf(published)
        }
        val restartedStands = RuleStands(restartedCatalog, ProcessDeclarations(emptyList()))
        val restartedComponent = ObjectComponent(
            unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state), audit,
            restartedCatalog, emptyList(), clock, recalculation = RecalculationScheduler(restartedStands, jobs, clock),
            ledger = InMemoryLedger(state), counters = SharedCounter,
        )
        val before = state.snapshot()

        val failure = assertThrows<BlfException> {
            restartedComponent.create(
                context(a), ObjectCreation("nach-typstandwechsel", "identity", names("Grace", "Hopper")),
            )
        }
        assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
        assertTrue(failure.message.orEmpty().contains("Typ passt nicht zum Attribut"))
        assertEquals(before.objects, state.objects)
        assertEquals(before.history, state.history)
        assertEquals(before.outbox, state.outbox)
        assertEquals(before.commands, state.commands)
        assertEquals(before.jobs, state.jobs)
    }
}
