package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.StandCarrier
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.memory.Key
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class StandCauseTimeTest {
    /** @spec SPEC-994 Nr. 7 Der gespeicherte Zeitpunkt gehört zum bestätigten Träger. */
    @Test
    fun `jede bestätigte Lage behält ihren Zeitpunkt über den Commit hinweg`() {
        val owner = UUID(0, 81)
        val stands = listOf(StandKey.Offers("missing"), StandKey.Edges("identity", owner, "leader"),
            StandKey.Assignments(owner, UUID(0, 82)), StandKey.Link(owner), StandKey.Protection("identity", "name"))
        val confirmed = Instant.parse("2026-03-19T13:14:15.123456789Z")
        val times = stands.mapIndexed { index, stand -> stand to confirmed.plusSeconds(index.toLong()) }.toMap()
        val database = MemoryDatabase()
        val tenant = ContractTenants.A
        val causes = MemoryStandCauseStore()
        val unknown = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        val actors = CauseSet.of(setOf(CauseOrigin.CAUSES_CONFIRMATION),
            setOf(ActorRecord("test", "V"), ActorRecord("test", "F")))
        MemoryUnitOfWork(database).execute(TransactionScope.Tenant(tenant)) { tx ->
            stands.forEach { causes.unite(tx, tenant, it, unknown) }
            val locked = causes.lockForConfirm(tx, tenant, stands)
            for ((stand, time) in times) {
                causes.confirm(tx, tenant, stand, actors, ConfirmedFrom.Time(time), locked.getValue(stand))
            }
        }
        for ((stand, time) in times) {
            val carrier = database.committedValue(Key("stand-cause", tenant.value, stand)) as StandCarrier
            assertEquals(ConfirmedFrom.Time(time), carrier.confirmedFrom, stand.toString())
        }
    }
}
