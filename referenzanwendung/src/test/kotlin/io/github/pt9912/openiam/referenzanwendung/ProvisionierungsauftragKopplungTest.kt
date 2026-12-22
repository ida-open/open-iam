package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.Provisionierungsauftrag
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.OrderState
import io.github.pt9912.openiam.iam.provisioning.ProvisioningOrder
import io.github.pt9912.openiam.iam.provisioning.ProvisioningRecords
import io.github.pt9912.openiam.iam.provisioning.Verification
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Testtyp `Provisionierungsauftrag` der Persistenz gegen das Modul `open-iam-provisioning`: Für einen offenen Auftrag
 * ohne Zuordnungen und für einen geprüften mit Zuordnung und Nachweis, deren Texte U+0000 tragen, gleichen `satz()`
 * dem Satz von `ProvisioningRecords.record` und `veraenderlich()` den Spalten von `ProvisioningRecords.mutable`, und
 * `orderId`, `commandId` und der Schlüssel denen des Moduls.
 */
class ProvisionierungsauftragKopplungTest {
    private val subject = UUID.fromString("00000000-0000-0000-0000-00000000002a")
    private val now = Instant.parse("2030-06-01T12:00:00.123456Z")
    private val causes =
        CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL), setOf(ActorRecord("test", "x\"y")))
    private val grant = TargetGrant("realm-role", "reports\u0000reader", "group\u0000id")
    private val zuordnung = Provisionierungsauftrag.Zuordnung("realm-role", "reports\u0000reader", "group\u0000id")

    @Test
    fun `ein offener Auftrag gleicht dem Satz des Moduls`() {
        val auftrag = Provisionierungsauftrag(subject, 3, "c-3", now, causes)
        val order = order(3, "c-3")

        assertEquals(ProvisioningRecords.record(order), auftrag.satz())
        assertEquals(ProvisioningRecords.mutable(order), auftrag.veraenderlich())
        assertEquals(order.orderId, auftrag.orderId)
        assertEquals(order.commandId, auftrag.commandId)
        assertEquals(ProvisioningRecords.orderKey(order.orderId), auftrag.schluessel)
    }

    @Test
    fun `ein geprüfter Auftrag mit Zuordnung und Nachweis gleicht dem Satz des Moduls`() {
        val nachweis = Provisionierungsauftrag.Nachweis(now, "connector\u0000object", listOf(zuordnung), "ACTIVE")
        val auftrag =
            Provisionierungsauftrag(subject, 1, "frei", now, causes, listOf(zuordnung), "VERIFIED", nachweis, 2)
        val initial = order(1, "frei")
        val order = initial.copy(
            desired = initial.desired!!.copy(assignments = listOf(grant)),
            state = OrderState.VERIFIED,
            verification = Verification(now, "connector\u0000object", listOf(grant), TargetObjectState.ACTIVE),
            version = 2,
        )

        assertEquals(ProvisioningRecords.record(order), auftrag.satz())
        assertEquals(ProvisioningRecords.mutable(order), auftrag.veraenderlich())
    }

    private fun order(desiredVersion: Long, correlationId: String): ProvisioningOrder {
        val commandId = ProvisioningOrder.commandId("ziel", subject, desiredVersion)
        return ProvisioningOrder(
            tenantId = TenantId("t"),
            orderId = ProvisioningOrder.orderId(commandId),
            commandId = commandId,
            targetId = "ziel",
            bindingId = "ziel",
            subjectTypeId = "identity",
            subjectId = subject,
            subjectPersonIds = emptyList(),
            desiredVersion = desiredVersion,
            mappingVersion = 1,
            desired = TargetObject(subject, "user", TypedValue.Text("ada"), state = TargetObjectState.ACTIVE,
                assignments = emptyList()),
            causes = causes,
            state = OrderState.PENDING,
            attempts = 0,
            readRetries = 0,
            nextRunAt = now,
            leaseVersion = 0,
            leaseUntil = null,
            outcomeUnknown = false,
            visibleUntil = null,
            externalId = null,
            lastErrorCode = null,
            lastReasonCode = null,
            verification = null,
            correlationId = correlationId,
            createdAt = now,
            version = 1,
        )
    }
}
