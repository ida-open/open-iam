package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.Base64
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

/**
 * Eigentum am Objekt `account`: Der Auftrag führt die Kennung des Paars, das `account` zählt nur als geltendes, und
 * ein anderes schreibt der nächste `VERIFIED` neu und meldet `ACCOUNT_REPLACED`. Je Bedingung von „geltend“
 * ein Fall: `everManaged`, `account_of`, `externalId`, `stableId`; dazu die Gegenproben. Leser ohne Code im Modul
 * (Bestandsaufnahme, Löschen der Identität) haben hier keinen Fall.
 */
class KontoEigentumTest : ProvisioningFixture() {
    private val foreign = FakeTarget.User("fremd", "fremd@example.org", true, mutableSetOf("admin"))

    private fun replaced(): List<AuditEventDraft> =
        audit.of("DRIFT_REPORTED").filter { it.drift?.finding == "ACCOUNT_REPLACED" }

    private fun externalIdOf() = (account()!!.properties["external_id"] as TypedValue.Text).value

    /** Das eigene Konto `K1` mit `stableId` `S1`: Paar, `account` und `account_of` stimmen überein. */
    private fun own(): FakeTarget.User {
        val user = FakeTarget.User("K1", "ada@example.org", true, mutableSetOf(), stableId = "S1")
        target.users["K1"] = user
        target.users["fremd"] = foreign
        ownAccount("K1", "S1")
        return user
    }

    private fun assertLeadsOwnAccount(user: FakeTarget.User) {
        assertEquals(OrderState.VERIFIED, orders().single().state, orders().single().lastReasonCode)
        assertEquals("K1", orders().single().verification!!.externalId, "der Auftrag führt K1")
        assertEquals(setOf("viewer"), user.roles)
        assertEquals(setOf("admin"), foreign.roles, "das fremde Konto bleibt unberührt")
        assertEquals(1, target.writes, "ein Schreibaufruf, an K1")
        assertEquals("K1", externalIdOf())
        assertEquals(1, accountRelations().size)
        assertEquals(identity, accountRelations().single().targetId)
    }

    /**
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `ein account ohne verwaltetes Paar führt den Auftrag nicht auf ein fremdes Objekt, der Auftrag legt sein eigenes an`() {
        target.users["fremd"] = foreign
        account("fremd")
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state, order.lastReasonCode)
        assertNotEquals("fremd", order.verification!!.externalId)
        assertEquals(setOf("admin"), foreign.roles, "das fremde Objekt bleibt unberührt")
        assertEquals(2, target.users.size)
        assertEquals(setOf("viewer"), roles())
        assertEquals(1, replaced().size, "das fremde account ist ersetzt")
    }

    /**
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-365 Nr. 2 e)
     */
    @Test
    fun `ein account ohne verwaltetes Paar vor einem fremden Objekt mit gleichem Abgleichsmerkmal endet mit SCOPE_VIOLATION ohne Schreiben`() {
        target.users["fremd"] = foreign.copy(username = "ada@example.org")
        account("fremd")
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, order.lastReasonCode)
        assertEquals(0, target.writes)
        assertEquals(setOf("admin"), target.users.getValue("fremd").roles)
        assertEquals(0, replaced().size, "ohne VERIFIED wird nichts geschrieben")
    }

    /**
     * @spec SPEC-365 Nr. 3 d)
     */
    @Test
    fun `ein account eines verwalteten Paars liefert die Kennung weiter`() {
        managed()
        assign()

        worker.runOnce()

        assertEquals("u-1", orders().single().verification!!.externalId)
        assertEquals(setOf("viewer"), target.users.getValue("u-1").roles)
        assertEquals(1, target.users.size)
    }

    /**
     * @spec SEC-103 (b)
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `SEC-103 (b) ein account mit fremder Kennung führt den Auftrag nicht, VERIFIED schreibt es auf die Kennung des Paars zurück`() {
        val user = own()
        account("fremd", stableId = "S1")
        assign()

        worker.runOnce()

        assertLeadsOwnAccount(user)
        assertEquals(1, replaced().size)
        assertEquals(
            Drift("kc", "ACCOUNT_REPLACED", identityId = identity.toString()),
            replaced().single().drift,
        )
    }

    /**
     * Mit verfügbarem Suchschlüssel nennt die Meldung den Suchwert der Kennung des Paars, nicht den der fremden.
     *
     * @spec SPEC-123 g)
     */
    @Test
    fun `ACCOUNT_REPLACED nennt den Suchwert der Kennung des Paars`() {
        own()
        account("fremd", stableId = "S1")
        assign()

        OrderProcessor(uow, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters,
            random = NO_JITTER, standCauses = objects.standCauses, lookupKeys = FakeLookupKeys("k-1"))
            .runProvisioning(tenant)

        val mac = FakeLookupKeys.hmac("k-1", """["account-exemption","t-1","kc","ID","K1"]""".toByteArray())
        assertEquals(
            Drift("kc", "ACCOUNT_REPLACED", identityId = identity.toString(),
                accountRef = Base64.getUrlEncoder().withoutPadding().encodeToString(mac)),
            replaced().single().drift,
        )
    }

    /**
     * @spec SEC-103 (c)
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `SEC-103 (c) ein account mit nicht bestehender Kennung hindert die Sicherheitssperre nicht`() {
        val user = own()
        account("Z", stableId = "S1")
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
        reportChange()

        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state, orders().single().lastReasonCode)
        assertFalse(user.enabled, "K1 ist deaktiviert, durch einen Schreibaufruf")
        assertEquals(1, target.writes)
        assertEquals("K1", externalIdOf())
        assertEquals(TypedValue.Text("DISABLED"), account()!!.properties["state"])
        assertEquals(1, replaced().size)
    }

    /**
     * @spec SEC-103 (d)
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `SEC-103 (d) ein account_of auf eine andere Identität hindert den Auftrag nicht, VERIFIED richtet es auf die Identität des Paars`() {
        val user = own()
        removeAccountOf()
        accountOf(UUID.fromString("00000000-0000-0000-0000-000000000002"))
        assign()

        worker.runOnce()

        assertLeadsOwnAccount(user)
        assertEquals(1, replaced().size)
    }

    /**
     * @spec SEC-103 (d)
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `SEC-103 (d) ohne account_of ist das account nicht geltend, VERIFIED legt die Relation an`() {
        val user = own()
        removeAccountOf()
        assign()

        worker.runOnce()

        assertLeadsOwnAccount(user)
        assertEquals(1, replaced().size)
    }

    /**
     * @spec SEC-103 (e)
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `SEC-103 (e) eine andere stableId macht das account nicht geltend, VERIFIED schreibt die des Paars`() {
        val user = own()
        account("K1", stableId = "S2")
        assign()

        worker.runOnce()

        assertLeadsOwnAccount(user)
        assertEquals(TypedValue.Text("S1"), account()!!.properties["stable_id"])
        assertEquals(1, replaced().size)
    }

    /**
     * @spec SEC-103 (f)
     * @spec SPEC-365 Nr. 3 d)
     */
    @Test
    fun `SEC-103 (f) ein account ohne verwaltetes Paar macht der Auftrag nicht zum verwalteten, die Umbenennung adressiert dasselbe Objekt`() {
        target.users["fremd"] = foreign
        account("fremd")
        accountOf()
        assign()

        worker.runOnce()

        val first = target.user("ada@example.org")!!.id
        assertNotEquals("fremd", first, "das Ziel legt ein eigenes Zielobjekt an")
        assertEquals(setOf("admin"), foreign.roles, "das fremde Konto bleibt unberührt")
        assertTrue(pair().everManaged, "das Paar ist danach everManaged")
        assertEquals(first, pair().externalId)
        assertEquals(TypedValue.Text(first), account()!!.properties["external_id"])
        assertEquals(identity, accountRelations().single().targetId)
        assertEquals(1, replaced().size)

        objects.put(
            ObjectInstance(
                tenant, identity, "identity", "", 2,
                mapOf("email" to TypedValue.Text("ada2@example.org")),
            ),
        )
        reportChange("corr-2")
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().last().state)
        assertEquals(first, orders().last().verification!!.externalId, "derselbe Auftrag auf dasselbe Objekt")
        assertEquals(2, target.users.size, "es entsteht kein zweites Zielobjekt")
        assertEquals(1, replaced().size, "die Nachführung ersetzt nichts")
    }

    /**
     * @spec SEC-103 (g)
     * @spec SPEC-365 Nr. 3 d)
     */
    @Test
    fun `SEC-103 (g) ohne everManaged ist das account nicht geltend, auch bei gleicher Kennung, account_of und stableId`() {
        val user = FakeTarget.User("X3", "ada@example.org", true, mutableSetOf(), stableId = "S3")
        target.users["X3"] = user
        pairOf("X3", "S3", everManaged = false)
        account("X3", stableId = "S3")
        accountOf()
        assign()

        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state, orders().single().lastReasonCode)
        assertEquals("X3", orders().single().verification!!.externalId, "verwaltet durch das Paar, nicht SCOPE_VIOLATION")
        assertEquals(setOf("viewer"), user.roles)
        assertTrue(pair().everManaged)
        assertEquals(1, replaced().size)
    }

    /**
     * @spec SEC-103 (h)
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-253 Nr. 10 c)
     * @spec SPEC-441 Nr. 4 g) (2) Standursachen bei gleicher Objektversion
     */
    @Test
    fun `SEC-103 (h) ein geltendes account bleibt unverändert, ohne Ereignis und ohne neue Version`() {
        val user = own()
        val before = checkNotNull(account())
        val attribute = StandKey.Position("account", before.id, "external_id")
        val initial = uow.execute(TransactionScope.Tenant(tenant)) { tx -> objects.standCauses.read(tx, tenant, attribute, null) }
        assign()

        worker.runOnce()

        val verified = orders().single()
        assertEquals(OrderState.VERIFIED, verified.state)
        assertEquals(setOf("viewer"), user.roles)
        assertEquals(0, replaced().size)
        assertEquals(1, account()!!.version, "nicht neu geschrieben")
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(CauseSet.of(initial.origins + verified.causes.origins, initial.actors + verified.causes.actors,
                initial.unknown || verified.causes.unknown), objects.standCauses.read(tx, tenant, attribute, null))
        }
        assertEquals(listOf("K1", "S1", true), pair().let { listOf(it.externalId, it.stableId, it.everManaged) })
    }

    /**
     * @spec SEC-103 (i)
     * @spec SPEC-365 Nr. 3 d)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `SEC-103 (i) ein verschwundenes Konto führt Paar und account auf das neue Zielobjekt, ohne ACCOUNT_REPLACED`() {
        own()
        target.users.remove("K1")
        target.stableIdOnCreate = "S9"
        assign()

        worker.runOnce()

        val created = target.user("ada@example.org")!!.id
        assertNotEquals("K1", created)
        assertEquals(OrderState.VERIFIED, orders().single().state, orders().single().lastReasonCode)
        assertEquals(created, pair().externalId)
        assertEquals("S9", pair().stableId)
        assertEquals(TypedValue.Text(created), account()!!.properties["external_id"])
        assertEquals(TypedValue.Text("S9"), account()!!.properties["stable_id"])
        assertEquals(0, replaced().size)
        assertEquals(setOf("admin"), foreign.roles)
    }

    /**
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `ein Erweiterungsattribut des account bleibt bei der Neuschreibung, ein Attribut des Paars entfällt ohne Wert`() {
        own()
        account("fremd", stableId = "S1")
        objects.put(account()!!.let { it.copy(properties = it.properties + ("x_note" to TypedValue.Text("n"))) })
        assign()

        worker.runOnce()

        assertEquals(TypedValue.Text("n"), account()!!.properties["x_note"])
        assertEquals("K1", externalIdOf())
        assertNull(account()!!.properties["activation_pending"])
    }

    /**
     * @spec SPEC-253 Nr. 10 c) Urheber der bei einer Verifikation entfernten optionalen Eigenschaft
     * @spec SPEC-441 Nr. 4 g) (2) Benannte Entfernung und erhaltene Nachbarposition
     */
    @Test
    fun `neues Zielobjekt ohne stableId entfernt nur die benannte optionale Eigenschaft`() {
        own()
        val initial = checkNotNull(account())
        val extension = TypedValue.Text("erhalten")
        objects.put(initial.copy(properties = initial.properties + ("x_note" to extension)))
        val removed = StandKey.Position("account", initial.id, "stable_id")
        val neighbor = StandKey.Position("account", initial.id, "x_note")
        val before = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.standCauses.read(tx, tenant, removed, null) to objects.standCauses.read(tx, tenant, neighbor, null)
        }
        target.users.remove("K1")
        assign()
        worker.runOnce()

        val verified = orders().single()
        val current = checkNotNull(account())
        assertEquals(OrderState.VERIFIED, verified.state)
        assertEquals(2L, current.version)
        assertNull(pair().stableId)
        assertNull(current.properties["stable_id"])
        assertEquals(extension, current.properties["x_note"])
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            val expected = CauseSet.of(before.first.origins + verified.causes.origins,
                before.first.actors + verified.causes.actors, before.first.unknown || verified.causes.unknown)
            assertEquals(expected, objects.standCauses.read(tx, tenant, removed, null))
            assertEquals(before.second, objects.standCauses.read(tx, tenant, neighbor, null))
        }
    }

    private fun verify(externalId: String?, state: TargetObjectState?): Boolean {
        val desired = TargetObject(identity, "user", TypedValue.Text("ada@example.org"), state = TargetObjectState.ACTIVE)
        val order = pendingOrder(identity, desired)
            .copy(state = OrderState.VERIFIED, verification = Verification(clock.now, externalId, emptyList(), state))
        val accounts = Accounts(objects, relations, records, clock, standCauses = objects.standCauses)
        return uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            val change = accounts.change(tx, order, forUpdate = true)
            if (change != null) accounts.write(tx, change)
            change?.replaced == true
        }
    }

    /**
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `ohne externalId der Verifikation gilt die des Paars, ein Sollzustand DISABLED setzt state DISABLED`() {
        own()
        account("fremd", stableId = "S1")
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
        target.users.remove("K1")
        reportChange()

        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state, orders().single().lastReasonCode)
        assertNull(orders().single().verification!!.externalId, "das Zielobjekt fehlt, die Verifikation trägt keine Kennung")
        assertEquals("K1", externalIdOf())
        assertEquals(TypedValue.Text("DISABLED"), account()!!.properties["state"])
        assertEquals(1, replaced().size)
        assertEquals(0, target.writes)
    }

    @Test
    fun `ohne externalId der Verifikation und des Paars schreibt VERIFIED das account nicht`() {
        pairOf(null)
        account("fremd")
        val initial = checkNotNull(account())
        val positions = (initial.properties.keys + "stable_id").map { attribute ->
            StandKey.Position("account", initial.id, attribute)
        } + StandKey.Position("account", initial.id)
        val before = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            positions.associateWith { position ->
                objects.standCauses.unite(tx, tenant, position, fixtureOperationCauses)
                objects.standCauses.read(tx, tenant, position, null)
            }
        }

        assertFalse(verify(null, null))

        assertEquals("fremd", externalIdOf())
        assertEquals(1, account()!!.version)
        assertEquals(initial, account())
        val after = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            positions.associateWith { objects.standCauses.read(tx, tenant, it, null) }
        }
        assertEquals(before, after)
    }

    /**
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `ein geltendes account behält seinen state, wenn die Verifikation keinen trägt, ein ersetztes führt keinen`() {
        own()
        assertFalse(verify("K1", null))
        assertEquals(TypedValue.Text("ACTIVE"), account()!!.properties["state"], "geltend: unverändert")
        assertEquals(1, account()!!.version)

        account("fremd")
        assertTrue(verify("K1", null))
        assertNull(account()!!.properties["state"], "ersetzt: ohne verifizierten Wert entfällt der state")
    }

    @Test
    fun `fehlt das Paar bei VERIFIED, schreibt das Modul kein account`() {
        assertFalse(verify("K1", TargetObjectState.ACTIVE))

        assertNull(account())
        assertEquals(0, accountRelations().size)
    }

    /**
     * @spec SPEC-253 Nr. 10 c) ACCOUNT_REPLACED in der Transaktion des VERIFIED
     */
    @Test
    fun `scheitert ACCOUNT_REPLACED bleiben Konto und Paar unverändert und der Auftrag geht nach RECONCILING`() {
        target.users["fremd"] = foreign
        account("fremd")
        accountOf()
        assign()
        audit.failOn = { if (it.action == "DRIFT_REPORTED") IllegalStateException("Anfügen") else null }

        worker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state, "VERIFIED ist nicht geschrieben")
        assertEquals("fremd", externalIdOf())
        assertEquals(1, account()!!.version)
        assertEquals(listOf(null, false), pair().let { listOf(it.externalId, it.everManaged) })
        assertEquals(0, audit.events.size, "kein Ereignis ohne die Wirkung")
    }
}
