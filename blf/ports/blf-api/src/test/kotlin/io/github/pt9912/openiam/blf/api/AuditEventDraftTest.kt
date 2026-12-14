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

    /**
     * @spec SPEC-123 a)
     * @spec SPEC-354
     */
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

    /** @spec SPEC-301 Nr. 4 */
    @Test
    fun `Installationsabweisung nennt nie einen Mandantenzustand`() {
        val rejected = tenantDraft.copy(tenantId = null, installationId = "contract-installation", action = "TENANT_CHANGE",
            outcome = "REJECTED", reasonCode = "TENANT_UNKNOWN", objectRef = ObjectRef("TENANT", null, "absent", null))
        assertNull(rejected.tenantChange)
        assertThrows<IllegalArgumentException> { rejected.copy(tenantChange = suspension) }
    }

    /**
     * Kein Satz der Spezifikation nennt die JVM-Konstruktoren dieses Typs. `make port-signaturen-check` hält allein
     * den Quelltext und ist nach SPEC-532 Anm. 7 Nr. 1 keine Kompatibilitätsaussage.
     */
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

    /** @spec SPEC-227 Nr. 1 */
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

    /**
     * Der Fall prüft den Aussteller-Parameter `TOKEN_RSA_MIN_BITS` und die beiden Transport-Parameter.
     *
     * @spec SPEC-480 Nr. 6 b)
     * @spec SPEC-497
     * @spec SPEC-267 Nr. 11 a) und b)
     */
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

    /**
     * @spec SPEC-123 a)
     * @spec SPEC-227 Nr. 1
     * @spec SPEC-301 Nr. 4
     * @spec SPEC-352 Nr. 6
     */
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

    /** @spec SPEC-301 Nr. 4 */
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

    /**
     * Kein Satz der Spezifikation nennt die JVM-Konstruktoren dieses Typs. `make port-signaturen-check` hält allein
     * den Quelltext und ist nach SPEC-532 Anm. 7 Nr. 1 keine Kompatibilitätsaussage.
     */
    @Test
    fun `die bisherige Installationsform bleibt über ihre JVM-Konstruktoren verwendbar`() {
        val installed = tenantDraft.copy(tenantId = null, installationId = "contract-installation")
        val previousSignature = arrayOf(
            TenantId::class.java, UUID::class.java, Actor::class.java, String::class.java, ObjectRef::class.java,
            Instant::class.java, String::class.java, String::class.java, String::class.java, String::class.java,
            String::class.java, Governance::class.java, Drift::class.java, String::class.java,
            LifecycleChange::class.java, PolicyChange::class.java, TenantChange::class.java,
        )
        val arguments = arrayOf(
            null, installed.auditId, installed.actor, installed.action, installed.objectRef, installed.occurredAt,
            installed.correlationId, installed.outcome, installed.reasonCode, installed.rulePackageId,
            installed.rulePackageVersion, installed.governance, installed.drift, installed.installationId,
            installed.lifecycle, installed.policyChange, installed.tenantChange,
        )
        val type = AuditEventDraft::class.java
        assertEquals(installed, type.getConstructor(*previousSignature).newInstance(*arguments))
        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
        val withDefaults = type.getConstructor(*previousSignature, Integer.TYPE, marker)
        val defaultPackage = (1 shl 9) or (1 shl 10)
        assertEquals(
            installed.copy(rulePackageId = null, rulePackageVersion = null),
            withDefaults.newInstance(*arguments, defaultPackage, null),
        )
    }

    /** @spec SPEC-123 Ausgewertete Regeln */
    @Test
    fun `Auswertungen und Entscheidungskennung stehen getrennt und bewahren die Standreihenfolge`() {
        val decision = UUID(0, 3)
        val validation = AuditEvaluation("catalog", "1.0", decision, listOf("validated"))
        val policyEvaluation = AuditEvaluation("policy", "1.0", matchedRuleIds = emptyList())
        val stands = listOf(validation, validation.copy(rulePackageVersion = "2.0"), policyEvaluation)
        val event = tenantDraft.copy(evaluations = stands, decisionId = UUID(0, 4))
        assertEquals(stands, event.evaluations)
        assertEquals(decision, event.evaluations?.first()?.decisionId)
        assertEquals(UUID(0, 4), event.decisionId)
        assertNull(tenantDraft.evaluations)
        assertNull(tenantDraft.decisionId)
        assertThrows<IllegalArgumentException> { event.copy(evaluations = emptyList()) }
        assertThrows<IllegalArgumentException> { event.copy(evaluations = stands.reversed()) }
    }

    /**
     * @spec SPEC-336 Nr. 1 und Nr. 3
     * @spec SPEC-041 h) und i)
     */
    @Test
    fun `Allowlist und Regelpaket tragen nur ihre zugeordneten Angaben`() {
        val changes = AllowlistChange(listOf("added"), listOf("removed"), listOf("changed"))
        val allowlist = tenantDraft.copy(action = "ALLOWLIST_CHANGE", allowlistChange = changes)
        assertEquals(changes, allowlist.allowlistChange)
        assertThrows<IllegalArgumentException> { tenantDraft.copy(allowlistChange = changes) }
        assertThrows<IllegalArgumentException> { allowlist.copy(outcome = "REJECTED") }
        assertNull(allowlist.copy(outcome = "REJECTED", allowlistChange = null).allowlistChange)

        val author = AuditApprovalSigner("issuer", "writer", "key-a")
        val approver = AuditApprovalSigner("issuer", "reviewer", "key-b")
        val approval = RuleApprovalChange(RuleApprovalTransition.RECEIVED, "1.2", "digest", author, approver)
        val received = tenantDraft.copy(action = "RULE_PACKAGE_CHANGE", ruleApproval = approval)
        val activated = received.copy(ruleApproval = approval.copy(transition = RuleApprovalTransition.ACTIVATED))
        val loaded = approval.copy(transition = RuleApprovalTransition.LOADED, author = null, approver = null)
        val rejected = received.copy(outcome = "REJECTED", reasonCode = "RULE_PACKAGE_INTEGRITY_FAILED",
            ruleApproval = loaded)
        assertEquals(author, received.ruleApproval?.author)
        assertEquals(approver, activated.ruleApproval?.approver)
        assertEquals(RuleApprovalTransition.ACTIVATED, activated.ruleApproval?.transition)
        assertEquals(loaded, rejected.ruleApproval)
        assertThrows<IllegalArgumentException> { tenantDraft.copy(ruleApproval = approval) }
        assertThrows<IllegalArgumentException> { received.copy(ruleApproval = loaded) }
        assertThrows<IllegalArgumentException> { received.copy(outcome = "REJECTED") }
        assertThrows<IllegalArgumentException> { rejected.copy(reasonCode = null) }
        assertThrows<IllegalArgumentException> { loaded.copy(author = author) }
        assertThrows<IllegalArgumentException> { loaded.copy(approver = approver) }
    }

    /**
     * @spec SPEC-411 Nr. 10
     * @spec SPEC-429 Nr. 13
     * @spec SPEC-492 Nr. 7 e)
     */
    @Test
    fun `Ablage und Zustellung erfassen einen Entscheidungsverweis in der Installation`() {
        val reference = AuditDecisionJustification("decisions:ops/13")
        val installed = tenantDraft.copy(tenantId = null, installationId = "contract-installation")
        val archive = installed.copy(action = "ARCHIVE_DISABLED", archiveChange = reference)
        assertEquals(reference, archive.archiveChange)
        assertThrows<IllegalArgumentException> { installed.copy(archiveChange = reference) }
        assertThrows<IllegalArgumentException> { archive.copy(tenantId = tenant, installationId = null) }
        for (action in listOf("MESSAGING_DURABILITY_DEVIATION", "MESSAGING_DELIVERY_RETURN")) {
            val event = installed.copy(action = action, messagingChange = reference)
            assertEquals(reference, event.messagingChange)
            assertThrows<IllegalArgumentException> { event.copy(tenantId = tenant, installationId = null) }
            assertThrows<IllegalArgumentException> { event.copy(outcome = "REJECTED") }
        }
        assertThrows<IllegalArgumentException> { installed.copy(messagingChange = reference) }
        for (invalid in listOf("", "freier Text", "x".repeat(129))) {
            assertThrows<IllegalArgumentException> { AuditDecisionJustification(invalid) }
        }
    }

    /**
     * @spec SPEC-123 Aufbewahrung c) und e), Manipulationserkennung a) (3)
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `Aufbewahrung Entfernung und Restore besitzen ihre eigenen Felder`() {
        val transferred = AuditRetentionRange(2, Instant.EPOCH, Instant.EPOCH.plusSeconds(5))
        val removed = AuditRetentionRange(1, Instant.EPOCH, Instant.EPOCH)
        val hash = "0".repeat(64)
        val retention = AuditChainMaintenance(transferred = transferred, removed = removed, lastRemovedHash = hash)
        val retained = tenantDraft.copy(action = "AUDIT_RETENTION", chainMaintenance = retention)
        assertEquals(transferred, retained.chainMaintenance?.transferred)
        assertEquals(removed, retained.chainMaintenance?.removed)
        assertThrows<IllegalArgumentException> {
            retained.copy(chainMaintenance = retention.copy(lastRemovedHash = null))
        }
        assertThrows<IllegalArgumentException> {
            retained.copy(chainMaintenance = retention.copy(restoreId = "restore"))
        }

        val removal = retention.copy(transferred = null)
        val removalEvent = tenantDraft.copy(tenantId = null, installationId = "contract-installation",
            action = "AUDIT_CHAIN_REMOVED", chainMaintenance = removal)
        assertEquals(hash, removalEvent.chainMaintenance?.lastRemovedHash)
        assertThrows<IllegalArgumentException> { removalEvent.copy(tenantId = tenant, installationId = null) }
        assertThrows<IllegalArgumentException> { removalEvent.copy(chainMaintenance = retention) }
        assertThrows<IllegalArgumentException> { retention.copy(lastRemovedHash = "A".repeat(64)) }

        val gap = AuditGap(2, 4, Instant.EPOCH, Instant.EPOCH.plusSeconds(1))
        val restore = AuditChainMaintenance(restoreId = "restore-1", gap = gap, headAuditId = UUID(0, 4))
        val restoreEvent = tenantDraft.copy(action = "AUDIT_RESTORE", chainMaintenance = restore)
        assertEquals(gap, restoreEvent.chainMaintenance?.gap)
        assertEquals(UUID(0, 4), restoreEvent.chainMaintenance?.headAuditId)
        assertNull(restoreEvent.copy(chainMaintenance = restore.copy(headAuditId = null)).chainMaintenance?.headAuditId)
        assertThrows<IllegalArgumentException> { restoreEvent.copy(chainMaintenance = restore.copy(removed = removed)) }
        assertThrows<IllegalArgumentException> { restoreEvent.copy(chainMaintenance = restore.copy(gap = null)) }
        assertThrows<IllegalArgumentException> { tenantDraft.copy(chainMaintenance = restore) }
    }

    /**
     * @spec SPEC-352 Nr. 7 f)
     * @spec SPEC-403 Nr. 4
     */
    @Test
    fun `Zusammenfassung und Bestätigung tragen nur Angaben ihres Vorgangs`() {
        val summary = IssuerRejectionSummary(3, Instant.EPOCH, Instant.EPOCH.plusSeconds(1))
        val installed = tenantDraft.copy(
            tenantId = null, installationId = "contract-installation", outcome = "REJECTED",
        )
        val event = installed.copy(action = "ISSUER_REJECTION_SUMMARY", rejectionSummary = summary)
        assertEquals(summary, event.rejectionSummary)
        assertThrows<IllegalArgumentException> { installed.copy(rejectionSummary = summary) }
        assertThrows<IllegalArgumentException> { event.copy(tenantId = tenant, installationId = null) }
        assertThrows<IllegalArgumentException> { event.copy(reasonCode = "ACCESS_DENIED") }
        assertThrows<IllegalArgumentException> { event.copy(outcome = "EXECUTED") }

        val confirmation = CalculationConfirmation("risk")
        val confirmed = tenantDraft.copy(action = "CALCULATION_CONFIRMATION", confirmation = confirmation)
        assertEquals("risk", confirmed.confirmation?.attributeId)
        assertThrows<IllegalArgumentException> { tenantDraft.copy(confirmation = confirmation) }
        assertThrows<IllegalArgumentException> { confirmed.copy(tenantId = null, installationId = "installation") }
        assertNull(confirmed.copy(tenantId = null, installationId = "installation", confirmation = null).confirmation)
    }
}
