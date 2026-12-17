package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.ModelRecalculationRights
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationModelSource
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.engine.TargetRecalculationRights
import io.github.pt9912.openiam.iam.api.Endpoint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ReferenceRecalculationRightsTest {
    private val workshop = TenantId("werkstatt")
    private val archive = TenantId("archiv")
    private val model = ObjectMutationModel(
        ModelStand("berechtigungen", "2.0.0", 12),
        setOf(
            CalculatedAttributeRef("mitarbeiter", "kurzname"),
            CalculatedAttributeRef("mitarbeiter", "bereich"),
            CalculatedAttributeRef("abteilung", "kurzname"),
            CalculatedAttributeRef("abteilung", "kostenstelle"),
        ),
        setOf("gehoert_zu"),
    )
    private val targets = ReferenceRecalculationRights(listOf(
        keycloak(workshop, "werkstatt-portal", 2),
        keycloak(workshop, "werkstatt-berichte", 5),
        keycloak(archive, "archiv-portal", 7),
    ))

    /** @spec SPEC-386 Nr. 6 Die Daten für den Versionsvergleich erhalten Modellstand und Abbildungsversionen. */
    @Test
    fun `Neuberechnung übernimmt Modell und Zielversionen aus demselben Mandantenlesestand`() {
        val tx = TenantTransaction(workshop)
        val reads = mutableListOf<Read>()
        val source = modelAndTargetRecalculationRights(
            ObjectMutationModelSource { transaction, tenant ->
                reads += Read("Modell", transaction, tenant)
                model
            },
            RecalculationRightsSource { transaction, tenant ->
                reads += Read("Ziele", transaction, tenant)
                targets.current(transaction, tenant)
            },
        )

        val rights = source.current(tx, workshop)

        assertEquals(2, reads.size)
        assertEquals(setOf(Read("Modell", tx, workshop), Read("Ziele", tx, workshop)), reads.toSet())
        reads.forEach { assertSame(tx, it.tx) }
        assertEquals(RecalculationRights(
            ModelRecalculationRights(model.stand, mapOf(
                "mitarbeiter" to setOf("kurzname", "bereich"),
                "abteilung" to setOf("kurzname", "kostenstelle"),
            )),
            mapOf(
                "werkstatt-portal" to TargetRecalculationRights(2, emptyMap()),
                "werkstatt-berichte" to TargetRecalculationRights(5, emptyMap()),
            ),
        ), rights)
    }

    /** @spec SPEC-386 Nr. 6 Die Daten für den Versionsvergleich erhalten Zielversionen auch ohne aktives Modell. */
    @Test
    fun `Ohne aktives Modell bleiben die Zielversionen des Mandanten erhalten`() {
        val tx = TenantTransaction(archive)
        val source = modelAndTargetRecalculationRights(ObjectMutationModelSource { actualTx, actualTenant ->
            assertSame(tx, actualTx)
            assertEquals(archive, actualTenant)
            null
        }, targets)

        val rights = source.current(tx, archive)

        assertNull(rights.model)
        assertEquals(mapOf("archiv-portal" to TargetRecalculationRights(7, emptyMap())), rights.targets)
    }

    /** @spec SPEC-453 Nr. 1 Ein Mandant ohne Zielbindung erhält eine leere Zielmenge. */
    @Test
    fun `Im Mandanten ohne Modell und Zielbindung enthält die Projektion keine Stände`() {
        val tenant = TenantId("labor")
        val tx = TenantTransaction(tenant)
        val source = modelAndTargetRecalculationRights(ObjectMutationModelSource { actualTx, actualTenant ->
            assertSame(tx, actualTx)
            assertEquals(tenant, actualTenant)
            null
        }, targets)

        val rights = source.current(tx, tenant)

        assertNull(rights.model)
        assertEquals(emptyMap<String, TargetRecalculationRights>(), rights.targets)
    }

    private fun keycloak(tenant: TenantId, id: String, version: Long) =
        Basiskomposition.keycloak(tenant, Endpoint("https", "$id.invalid", 443), targetId = id)
            .bind(SecretProvider { throw AssertionError("Die Projektion liest statische Zielbindungen") })
            .copy(mappingVersion = version)

    private class TenantTransaction(tenant: TenantId) : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }

    private data class Read(val source: String, val tx: Transaction, val tenant: TenantId)
}
