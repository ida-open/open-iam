package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Test
import java.util.UUID

/**
 * Das Konto als Objekt `account` mit `everManaged` am Paar und die Zuordnungen des Sollzustands aus `permissions` der
 * Rolle.
 */
class KontoTest : ProvisioningFixture() {
    private fun accounts() = uow.execute(TransactionScope.Tenant(tenant)) { tx -> relations.byTarget(tx, tenant, "account_of", identity, null, 10) }

    /**
     * @spec SPEC-253 Nr. 10 c)
     * @spec SPEC-451 Nr. 4
     * @spec SPEC-441 Nr. 4 g) Anlage der Urheberträger im gemeinsamen Commit
     */
    @Test
    fun `mit VERIFIED entsteht das Konto mit der Relation account_of, vorher nicht`() {
        assign()
        assertNull(account(), "vor dem Worker kein Konto")
        assertFalse(pair().everManaged)

        worker.runOnce()

        val account = checkNotNull(account())
        assertEquals(1, account.version)
        assertEquals(TypedValue.Text("kc"), account.properties["target_id"])
        assertEquals(listOf(account.id), accounts().map { it.sourceId })
        assertTrue(pair().everManaged)
        assertEquals(account.properties["external_id"], pair().externalId?.let(TypedValue::Text), "das Paar führt die Kennung")
        val verified = orders().single()
        assertEquals(OrderState.VERIFIED, verified.state)
        assertEquals(causes, verified.causes)
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(verified.causes, objects.standCauses.read(tx, tenant, StandKey.Position("account", account.id), null))
            for (attribute in account.properties.keys) {
                assertEquals(verified.causes,
                    objects.standCauses.read(tx, tenant, StandKey.Position("account", account.id, attribute), null))
            }
        }
    }

    /**
     * @spec SPEC-253 Nr. 10 c) Konto und Übergang rollen gemeinsam zurück, nach Zielschreiben folgt RECONCILING
     * @spec SPEC-451 Nr. 4
     */
    @Test
    fun `scheitert das Schreiben des Kontos, bleibt der Übergang nach VERIFIED nicht bestehen`() {
        assign()
        objects.failNextInsert = IllegalStateException("Konto nicht schreibbar")

        worker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state, "Übergang und Konto stehen in einer Transaktion")
        assertNull(account())
        assertFalse(pair().everManaged)
    }

    /**
     * @spec SPEC-253 Nr. 10 b)
     */
    @Test
    fun `je Ziel ein Konto, die Kennung des einen Ziels gilt nicht für das andere`() {
        val otherTarget = FakeTarget { clock.now }
        val second = binding.copy(
            targetId = "kc2",
            target = otherTarget,
            access = binding.access.copy(bindingId = "b-2"),
        )
        val both = listOf(binding, second)
        val recorder = DesiredStateRecorder(objects, relations, records, directory, both, clock, audit)
        val worker = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, both, clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses))
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1), fixtureOperationCauses)
            recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
        }

        worker.runOnce()

        val first = checkNotNull(objects.get("account", Accounts.accountId("kc", identity)))
        val other = checkNotNull(objects.get("account", Accounts.accountId("kc2", identity)))
        assertEquals(TypedValue.Text("kc"), first.properties["target_id"])
        assertEquals(TypedValue.Text("kc2"), other.properties["target_id"])
        assertEquals(TypedValue.Text(target.users.values.single().id), first.properties["external_id"])
        assertEquals(TypedValue.Text(otherTarget.users.values.single().id), other.properties["external_id"])
        assertEquals(2, accounts().size, "zwei Konten der Identität")
    }

    /**
     * @spec SPEC-253 Nr. 10 c)
     * @spec SPEC-451 Nr. 4
     */
    @Test
    fun `ein Auftrag ohne VERIFIED legt kein Konto an`() {
        target.acceptWithoutEffect = true
        assign()

        worker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertNull(account())
        assertFalse(pair().everManaged)
    }

    /**
     * @spec SPEC-451 Nr. 4
     */
    @Test
    fun `ein späterer Auftrag liest die Kennung aus dem Konto, auch wenn das Paar keine führt`() {
        managed()
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state, "das Konto u-1 ist verwaltet, kein SCOPE_VIOLATION")
        assertEquals("u-1", order.verification!!.externalId)
        assertEquals(1, target.users.size)
    }

    /**
     * @spec SPEC-253 Nr. 10 b)
     * @spec SPEC-253 Nr. 10 c) Urheber der regulären späteren Verifikation
     */
    @Test
    fun `höchstens ein Konto je Identität und Ziel`() {
        assign()
        worker.runOnce()
        val first = checkNotNull(account())
        val further = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "followup")))
        end(further)
        worker.runOnce()

        val after = checkNotNull(account())
        assertEquals(first.id, after.id)
        assertEquals(1, accounts().size)
        val expected = CauseSet.of(causes.origins + further.origins, causes.actors + further.actors)
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(expected, objects.standCauses.read(tx, tenant, StandKey.Position("account", after.id, "state"), null))
            assertEquals(causes, objects.standCauses.read(tx, tenant, StandKey.Position("account", after.id), null))
        }
    }

    /**
     * @spec SPEC-308 Nr. 1 a)
     */
    @Test
    fun `die Zuordnungen kommen aus permissions der Rolle`() {
        objects.put(
            ObjectInstance(
                tenant, role, "role", "", 1,
                mapOf("permissions" to ObjectValue.TextList(listOf("anderes.recht", "reports.read"))),
            ),
        )
        assign()
        worker.runOnce()
        assertEquals(setOf("viewer"), roles())

        objects.put(
            ObjectInstance(
                tenant, role, "role", "", 2,
                mapOf("permissions" to ObjectValue.TextList(listOf("anderes.recht"))),
            ),
        )
        reportChange("corr-2")
        worker.runOnce()
        assertEquals(emptySet<String>(), roles(), "ohne die Berechtigung kein Recht im Ziel")
    }

    /**
     * @spec SPEC-308 Nr. 1 a)
     */
    @Test
    fun `eine Rolle ohne permissions oder eine unbekannte Rolle liefert keine Zuordnung`() {
        objects.put(ObjectInstance(tenant, role, "role", "", 1, emptyMap()))
        assign()

        assertTrue(orders().isEmpty(), "ENTITLED verlangt ohne Zuordnung kein Konto")
        assertTrue(target.users.isEmpty())
    }
}
