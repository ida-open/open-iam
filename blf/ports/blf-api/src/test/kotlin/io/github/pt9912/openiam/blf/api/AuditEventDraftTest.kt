package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class AuditEventDraftTest {
    private val tenant = TenantId("contract-a")

    private val tenantDraft = AuditEventDraft(
        tenant, UUID(0, 1), Actor("contract-issuer", "operator"), "OBJECT_UPDATE",
        ObjectRef("OBJECT", "identity", UUID(0, 2).toString(), 1), Instant.EPOCH, "correlation", "EXECUTED",
        null, "contract-package", "1.0", null, null,
    )

    private val lifecycle = LifecycleChange(
        transition = AuditLifecycleTransition.SET_RETURN_DATE,
        fromState = AuditLifecycleState.DISABLED,
        toState = AuditLifecycleState.DISABLED,
        trigger = AuditLifecycleTrigger.PRINCIPAL,
        fromReason = AuditLifecycleReason.TEMPORARY_ABSENCE,
        toReason = AuditLifecycleReason.TEMPORARY_ABSENCE,
        returnDate = LocalDate.of(2030, 1, 21),
        entryDate = LocalDate.of(2028, 1, 1),
        exitDate = LocalDate.of(2031, 1, 1),
        rejoinDate = LocalDate.of(2031, 4, 1),
    )

    private val policy = PolicyChange(
        PolicyChangeParameter.TOKEN_RSA_MIN_BITS, "issuer:contract-issuer",
        PolicyChangeValue.RsaMinBits(3000), PolicyChangeValue.RsaMinBits(4096), "decision-12",
    )

    private val suspension = TenantChange(TenantChangeTransition.SUSPEND, TenantState.SUSPENDED, TenantState.ACTIVE)

    @Test
    fun `ein bisheriger Mandantenaufruf und ein Installationsereignis tragen genau ihre Kettenkennung`() {
        assertEquals(tenant, tenantDraft.tenantId)
        assertNull(tenantDraft.installationId)
        assertEquals("contract-package", tenantDraft.rulePackageId)
        assertEquals("1.0", tenantDraft.rulePackageVersion)

        val installed = tenantDraft.copy(tenantId = null, installationId = "contract-installation")
        val entry = AuditEntry(AuditEvent(installed, "previous", "event"), restricted = false)
        assertEquals("contract-installation", entry.event.draft.installationId)
        assertNull(entry.event.draft.tenantId)
        assertThrows<IllegalArgumentException> { tenantDraft.copy(tenantId = null) }
        assertThrows<IllegalArgumentException> { tenantDraft.copy(installationId = "contract-installation") }
        for (invalid in listOf("", "installation with space", "a".repeat(65))) {
            assertThrows<IllegalArgumentException> { installed.copy(installationId = invalid) }
        }
    }

    @Test
    fun `der vollständige bisherige JVM-Konstruktor bleibt für Java sichtbar`() {
        val constructor = AuditEventDraft::class.java.getConstructor(
            TenantId::class.java, UUID::class.java, Actor::class.java, String::class.java, ObjectRef::class.java,
            Instant::class.java, String::class.java, String::class.java, String::class.java, String::class.java,
            String::class.java, Governance::class.java, Drift::class.java,
        )
        val event = constructor.newInstance(
            tenant, tenantDraft.auditId, tenantDraft.actor, tenantDraft.action, tenantDraft.objectRef,
            tenantDraft.occurredAt, tenantDraft.correlationId, tenantDraft.outcome,
            tenantDraft.reasonCode, tenantDraft.rulePackageId, tenantDraft.rulePackageVersion,
            tenantDraft.governance, tenantDraft.drift,
        )
        assertEquals(tenantDraft, event)
    }

    @Test
    fun `Lebenszyklusgründe und jeder Kalendertag können unabhängig fehlen`() {
        val event = tenantDraft.copy(action = "LIFECYCLE_CHANGE", lifecycle = lifecycle)
        val copies = listOf(
            lifecycle.copy(fromReason = null) to listOf(lifecycle.toReason, lifecycle.returnDate, lifecycle.entryDate,
                lifecycle.exitDate, lifecycle.rejoinDate),
            lifecycle.copy(toReason = null) to listOf(lifecycle.fromReason, lifecycle.returnDate, lifecycle.entryDate,
                lifecycle.exitDate, lifecycle.rejoinDate),
            lifecycle.copy(returnDate = null) to listOf(lifecycle.fromReason, lifecycle.toReason, lifecycle.entryDate,
                lifecycle.exitDate, lifecycle.rejoinDate),
            lifecycle.copy(entryDate = null) to listOf(lifecycle.fromReason, lifecycle.toReason, lifecycle.returnDate,
                lifecycle.exitDate, lifecycle.rejoinDate),
            lifecycle.copy(exitDate = null) to listOf(lifecycle.fromReason, lifecycle.toReason, lifecycle.returnDate,
                lifecycle.entryDate, lifecycle.rejoinDate),
            lifecycle.copy(rejoinDate = null) to listOf(lifecycle.fromReason, lifecycle.toReason, lifecycle.returnDate,
                lifecycle.entryDate, lifecycle.exitDate),
        )
        copies.forEach { (change, visible) ->
            val restricted = event.copy(lifecycle = change)
            val actual = requireNotNull(restricted.lifecycle)
            val protected = listOf(actual.fromReason, actual.toReason, actual.returnDate, actual.entryDate,
                actual.exitDate, actual.rejoinDate)
            assertEquals(visible, protected.filterNotNull())
            assertEquals(lifecycle, event.lifecycle)
        }

        val created = LifecycleChange(
            AuditLifecycleTransition.CREATE, AuditLifecycleState.PLANNED, AuditLifecycleTrigger.PRINCIPAL,
        )
        assertNull(created.fromState)
        assertThrows<IllegalArgumentException> { lifecycle.copy(fromState = null) }
        assertThrows<IllegalArgumentException> { created.copy(fromState = AuditLifecycleState.PLANNED) }
        assertThrows<IllegalArgumentException> { lifecycle.copy(deleteSkippedTargets = listOf("target")) }
    }

    @Test
    fun `Policy-Werte bewahren Zahl und codierte Werte ihres Parameters`() {
        assertEquals(3000, (policy.previousValue as PolicyChangeValue.RsaMinBits).value)
        val install = tenantDraft.copy(
            tenantId = null, installationId = "contract-installation", action = "SECURITY_POLICY_RELAXED",
            objectRef = ObjectRef("SECURITY_POLICY", null, policy.parameter.name, null), policyChange = policy,
        )
        assertEquals(policy, install.policyChange)
        val certificate = policy.copy(
            parameter = PolicyChangeParameter.TRANSPORT_TLS_CERT_PKCS1, scope = "global",
            previousValue = PolicyChangeValue.CertificatePkcs1.ALLOW,
            newValue = PolicyChangeValue.CertificatePkcs1.DENY,
        )
        assertEquals(PolicyChangeValue.CertificatePkcs1.DENY, certificate.newValue)
        val revocation = certificate.copy(
            parameter = PolicyChangeParameter.TRANSPORT_TLS_REVOCATION_CHECK, scope = "connection:persistence",
            previousValue = PolicyChangeValue.RevocationCheck.REQUIRE,
            newValue = PolicyChangeValue.RevocationCheck.OFF,
        )
        assertEquals(PolicyChangeValue.RevocationCheck.OFF, revocation.newValue)
        assertThrows<IllegalArgumentException> { policy.copy(newValue = certificate.newValue) }
        assertThrows<IllegalArgumentException> { PolicyChangeValue.RsaMinBits(2047) }
        assertThrows<IllegalArgumentException> { policy.copy(justification = "freier Text") }
    }

    @Test
    fun `Audit-Gruppen sind ihrer Aktion zugeordnet und im bestimmbaren Fall Pflicht`() {
        assertThrows<IllegalArgumentException> { tenantDraft.copy(lifecycle = lifecycle) }
        assertThrows<IllegalArgumentException> { tenantDraft.copy(action = "LIFECYCLE_CHANGE") }
        assertThrows<IllegalArgumentException> {
            tenantDraft.copy(tenantId = null, installationId = "contract-installation",
                action = "LIFECYCLE_CHANGE", lifecycle = lifecycle)
        }
        assertThrows<IllegalArgumentException> { tenantDraft.copy(policyChange = policy) }
        assertThrows<IllegalArgumentException> { tenantDraft.copy(action = "SECURITY_POLICY_RELAXED") }
        assertThrows<IllegalArgumentException> { tenantDraft.copy(tenantChange = suspension) }
        assertThrows<IllegalArgumentException> { tenantDraft.copy(action = "TENANT_CHANGE") }
    }

    @Test
    fun `Mandantenübergang und Abweisung unterscheiden vorhandenen und unbekannten Zustand`() {
        val changed = tenantDraft.copy(action = "TENANT_CHANGE", tenantChange = suspension,
            objectRef = ObjectRef("TENANT", null, tenant.value, 2))
        assertEquals(TenantState.ACTIVE, changed.tenantChange?.fromState)
        assertEquals(TenantState.SUSPENDED, changed.tenantChange?.toState)

        val denied = changed.copy(outcome = "REJECTED", tenantChange = suspension.copy(toState = TenantState.ACTIVE))
        assertEquals(denied.tenantChange?.fromState, denied.tenantChange?.toState)
        val unknown = denied.copy(tenantId = null, installationId = "contract-installation",
            objectRef = ObjectRef("TENANT", null, "invalid", null), tenantChange = null)
        assertNull(unknown.tenantChange)
        assertThrows<IllegalArgumentException> {
            unknown.copy(outcome = "EXECUTED", tenantChange = suspension)
        }
    }
}
