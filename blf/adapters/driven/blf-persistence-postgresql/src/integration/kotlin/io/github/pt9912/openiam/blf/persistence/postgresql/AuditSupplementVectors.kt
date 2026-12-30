package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AuditAccountRelease
import io.github.pt9912.openiam.blf.api.AuditAccountSearchValue
import io.github.pt9912.openiam.blf.api.AuditApprovalSigner
import io.github.pt9912.openiam.blf.api.AuditBindingChange
import io.github.pt9912.openiam.blf.api.AuditChainMaintenance
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditDormantLinkKind
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditInventory
import io.github.pt9912.openiam.blf.api.AuditLifecycleState
import io.github.pt9912.openiam.blf.api.AuditLifecycleTransition
import io.github.pt9912.openiam.blf.api.AuditLifecycleTrigger
import io.github.pt9912.openiam.blf.api.AuditOrganisationChange
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditPrincipalLinkTransition
import io.github.pt9912.openiam.blf.api.AuditPrincipalOpening
import io.github.pt9912.openiam.blf.api.AuditPrincipalOpeningTransition
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.AuditPseudonymizationRun
import io.github.pt9912.openiam.blf.api.AuditReferenceRemoval
import io.github.pt9912.openiam.blf.api.AuditReferenceRemovalEntry
import io.github.pt9912.openiam.blf.api.AuditReferenceRemovalOutcome
import io.github.pt9912.openiam.blf.api.AuditReferenceRemovalPhase
import io.github.pt9912.openiam.blf.api.AuditReidentification
import io.github.pt9912.openiam.blf.api.AuditReidentificationPhase
import io.github.pt9912.openiam.blf.api.AuditReidentificationPurpose
import io.github.pt9912.openiam.blf.api.AuditReleasedField
import io.github.pt9912.openiam.blf.api.AuditRetentionRange
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuditSingleHolderChange
import io.github.pt9912.openiam.blf.api.AuditSingleHolderTransition
import io.github.pt9912.openiam.blf.api.AuditSourceChange
import io.github.pt9912.openiam.blf.api.AuditSourceHoldReason
import io.github.pt9912.openiam.blf.api.AuditSourceHoldReasonCode
import io.github.pt9912.openiam.blf.api.AuditSourceRun
import io.github.pt9912.openiam.blf.api.AuditSourceRunState
import io.github.pt9912.openiam.blf.api.AuditTargetChange
import io.github.pt9912.openiam.blf.api.AuditTargetSetting
import io.github.pt9912.openiam.blf.api.AuditZoneChange
import io.github.pt9912.openiam.blf.api.CalculationConfirmation
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.LifecycleChange
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.TenantChange
import io.github.pt9912.openiam.blf.api.TenantChangeTransition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

internal data class AuditSupplementVector(val name: String, val draft: AuditEventDraft)

internal val SUPPLEMENT_OCCURRED = Instant.parse("2026-07-08T09:10:11.123456789Z")
internal const val SUPPLEMENT_INSTALLATION = "supplement-installation"
internal val SUPPLEMENT_TENANT = TenantId("supplement-tenant")

internal object AuditSupplementVectors {
    private val firstId = UUID(0, 1)
    private val secondId = UUID(0, 2)
    private val end = SUPPLEMENT_OCCURRED.plusSeconds(1)
    private val principal = Actor("issuer", "principal")
    private val identity = ObjectRef("OBJECT", "identity", firstId.toString(), 1)
    private val range = AuditRetentionRange(2, SUPPLEMENT_OCCURRED, end)
    private val removedHash = "a".repeat(64)

    fun tenant(): List<AuditSupplementVector> = index(coreTenant() + identityTenant() + sourceAndTargetTenant())

    fun installation(): List<AuditSupplementVector> = index(listOf(
        vector("archive", "ARCHIVE_DISABLED", ObjectRef("ARCHIVE", null, SUPPLEMENT_INSTALLATION, null)) {
            it.copy(actor = Actor("system", "bootstrap"), archiveChange = AuditDecisionJustification("decision-01"))
        },
        vector("messaging", "MESSAGING_DURABILITY_DEVIATION", ObjectRef("MESSAGING", null, SUPPLEMENT_INSTALLATION, null)) {
            it.copy(actor = Actor("system", "bootstrap"), messagingChange = AuditDecisionJustification("decision-02"))
        },
        vector("messagingReturn", "MESSAGING_DELIVERY_RETURN", ObjectRef("MESSAGING", null, SUPPLEMENT_INSTALLATION, null)) {
            it.copy(actor = Actor("system", "bootstrap"), messagingChange = AuditDecisionJustification("decision-03"))
        },
        vector("removed", "AUDIT_CHAIN_REMOVED", ObjectRef("AUDIT_CHAIN", null, SUPPLEMENT_TENANT.value, 3)) {
            it.copy(actor = Actor("system", "audit-retention"),
                chainMaintenance = AuditChainMaintenance(removed = range, lastRemovedHash = removedHash))
        },
        vector("rejections", "ISSUER_REJECTION_SUMMARY", ObjectRef("ISSUER", null, "issuer", null)) {
            it.copy(actor = Actor("system", "issuer-rejection-summary"), outcome = "REJECTED",
                rejectionSummary = IssuerRejectionSummary(3, SUPPLEMENT_OCCURRED, end))
        },
        vector("allowlist", "ALLOWLIST_CHANGE", ObjectRef("ALLOWLIST", null, SUPPLEMENT_INSTALLATION, 3)) {
            it.copy(allowlistChange = AllowlistChange(listOf("add"), emptyList(), listOf("change")))
        },
        vector("plain", "ISSUER_TENANT_REJECTED", ObjectRef("TENANT", null, "unknown", null)) {
            it.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED")
        },
    ))

    private fun coreTenant() = listOf(
        vector("evaluations", "OBJECT_UPDATE", identity) {
            it.copy(decisionId = firstId, evaluations = listOf(
                AuditEvaluation("alpha", "01.10", secondId, emptyList()),
                AuditEvaluation("beta", "2.10", matchedRuleIds = listOf("z", "a")),
            ))
        },
        tenantVector("lifecycle", ObjectRef("IDENTITY_LIFECYCLE", null, firstId.toString(), 1)) {
            it.copy(action = "LIFECYCLE_CHANGE", lifecycle = LifecycleChange(
                AuditLifecycleTransition.CREATE, AuditLifecycleState.PLANNED, AuditLifecycleTrigger.PRINCIPAL,
                entryDate = LocalDate.parse("2026-07-09"),
            ))
        },
        tenantVector("lifecycleOptionalEmpty", ObjectRef("IDENTITY_LIFECYCLE", null, secondId.toString(), 2)) {
            it.copy(action = "LIFECYCLE_CHANGE", actor = Actor("system", "lifecycle-scheduler"), lifecycle = LifecycleChange(
                AuditLifecycleTransition.DELETE_DUE, AuditLifecycleState.DELETED, AuditLifecycleTrigger.SYSTEM_DELETE_DUE,
                fromState = AuditLifecycleState.DISABLED, deleteSkippedTargets = emptyList(),
            ))
        },
        tenantVector("tenantChange", ObjectRef("TENANT", null, SUPPLEMENT_TENANT.value, 2)) {
            it.copy(action = "TENANT_CHANGE", tenantChange = TenantChange(
                TenantChangeTransition.SUSPEND, TenantState.SUSPENDED, TenantState.ACTIVE,
            ))
        },
        vector("approval", "RULE_PACKAGE_CHANGE", ObjectRef("RULE_PACKAGE", null, "policy", 4)) {
            it.copy(ruleApproval = RuleApprovalChange(RuleApprovalTransition.ACTIVATED, "3.01", "sha256:$removedHash",
                AuditApprovalSigner("issuer", "author", "a-key"), AuditApprovalSigner("issuer", "approver", "b-key")))
        },
        vector("retention", "AUDIT_RETENTION", ObjectRef("RETENTION_RUN", null, firstId.toString(), null)) {
            it.copy(actor = Actor("system", "audit-retention"), chainMaintenance = AuditChainMaintenance(
                transferred = range, removed = range.copy(count = 1), lastRemovedHash = removedHash,
            ))
        },
        vector("restore", "AUDIT_RESTORE", ObjectRef("AUDIT_CHAIN", null, SUPPLEMENT_TENANT.value, 2)) {
            it.copy(actor = Actor("system", "restore"), chainMaintenance = AuditChainMaintenance(
                restoreId = "restore-1", gap = AuditGap(1, 2, SUPPLEMENT_OCCURRED, end), headAuditId = secondId,
            ))
        },
        vector("confirmation", "CALCULATION_CONFIRMATION", identity) {
            it.copy(confirmation = CalculationConfirmation("x_risk"))
        },
    )

    private fun identityTenant() = listOf(
        vector("organisation", "ORGANISATION_CHANGE", identity) {
            it.copy(organisation = AuditOrganisationChange("SET_MANAGER", identityId = firstId, managerId = secondId))
        },
        vector("dormant", "DORMANT_LINK_CHANGE", identity) {
            it.copy(organisation = AuditOrganisationChange("CONFIRM", identityId = firstId, linkKind = AuditDormantLinkKind.RELATION,
                relationTypeId = "identity_manager", linkSourceId = firstId, linkTargetId = secondId))
        },
        vector("zone", "LIFECYCLE_TIME_ZONE_CHANGE", ObjectRef("LIFECYCLE_SETTING", null, "time-zone", null)) {
            it.copy(zoneChange = AuditZoneChange(ZoneId.of("Europe/Berlin"), ZoneId.of("UTC")))
        },
        vector("principal", "PRINCIPAL_LINK_CHANGE", ObjectRef("PRINCIPAL_LINK", null, firstId.toString(), null)) {
            it.copy(principalLink = AuditPrincipalLink.Change(AuditPrincipalLinkTransition.LINKED,
                linkId = firstId, issuer = "issuer", principalId = "peer\u0000id", identityId = secondId))
        },
        vector("principalEmpty", "IDENTITY_CONTEXT_REJECTED", ObjectRef("TENANT", null, SUPPLEMENT_TENANT.value, null)) {
            it.copy(outcome = "REJECTED", reasonCode = "ACCESS_DENIED", principalLink = AuditPrincipalLink.ContextRejected())
        },
        vector("opening", "PRINCIPAL_BOOTSTRAP_OPENING", ObjectRef("PRINCIPAL_BOOTSTRAP", null, SUPPLEMENT_TENANT.value, null)) {
            it.copy(actor = Actor("system", "operator"), principalOpening =
                AuditPrincipalOpening(AuditPrincipalOpeningTransition.OPENED, "opening", end))
        },
        vector("reidentification", "REIDENTIFICATION", identity) {
            it.copy(reidentification = AuditReidentification(AuditReidentificationPhase.EXECUTED,
                AuditReidentificationPurpose.DATA_SUBJECT_REQUEST, listOf("protected"), grantId = secondId))
        },
        vector("pseudonymization", "PSEUDONYMIZATION_RUN", ObjectRef("PSEUDONYMIZATION_RUN", null, firstId.toString(), null)) {
            it.copy(pseudonymizationRun = AuditPseudonymizationRun(firstId, 0, 4))
        },
        vector("rekey", "PSEUDONYMIZATION_RUN", ObjectRef("PSEUDONYMIZATION_RUN", null, firstId.toString(), null)) {
            it.copy(pseudonymizationRun = AuditPseudonymizationRun(firstId, 3, 4, 2))
        },
        vector("rights", "OBJECT_UPDATE", identity) {
            it.copy(rightsChange = AuditRightsChange(listOf("x_risk"), emptyList()))
        },
        vector("references", "REFERENCE_REMOVAL", ObjectRef("TARGET_REFERENCE", null, "target", null)) {
            it.copy(referenceRemoval = AuditReferenceRemoval("target", 1, false,
                AuditReferenceRemovalPhase.COMPLETED, keyId = "search-key", accountRef = "account-search-value",
                references = listOf(AuditReferenceRemovalEntry("entry-search-value", "value-search-value",
                    "manager", AuditReferenceRemovalOutcome.REMOVED))))
        },
    )

    private fun sourceAndTargetTenant() = listOf(
        vector("source", "OBJECT_UPDATE", identity) {
            it.copy(source = AuditSourceChange(firstId, secondId, Actor("issuer", "release")))
        },
        vector("sourceRun", "SOURCE_RUN_CHANGE", ObjectRef("SOURCE_RUN", null, firstId.toString(), null)) {
            it.copy(sourceRun = AuditSourceRun("HOLD", AuditSourceRunState.HELD, listOf(
                AuditSourceHoldReason(AuditSourceHoldReasonCode.LOSS_THRESHOLD, 25, 100, 25, 10),
            ), sourceCounts))
        },
        vector("inventory", "INVENTORY_ACTION", identity) {
            val bytes = ByteArray(32) { index -> index.toByte() }
            bytes[0] = 0xfb.toByte()
            bytes[1] = 0xff.toByte()
            it.copy(inventory = AuditInventory("REPLACED", "target", identityId = firstId,
                accountRef = AuditAccountSearchValue(bytes)))
        },
        vector("targetSetting", "TARGET_SETTING_CHANGE", ObjectRef("TARGET_SETTING", null, "target", null)) {
            it.copy(targetSetting = AuditTargetSetting(false), targetChange = AuditTargetChange("DISABLE"))
        },
        vector("targetChange", "MAPPING_CHANGE", ObjectRef("MAPPING", null, "target", 1)) {
            it.copy(targetChange = AuditTargetChange("PROPOSE", changeId = firstId, state = "PENDING",
                releasedFields = emptyList()))
        },
        vector("targetFields", "MAPPING_CHANGE", ObjectRef("MAPPING", null, "target", 2)) {
            it.copy(targetChange = AuditTargetChange("APPROVE", changeId = firstId, derivationId = secondId,
                state = "APPLIED", releasedFields = listOf(AuditReleasedField("identity", "x_risk"))))
        },
        vector("binding", "OPERATOR_BINDING_CHANGE", ObjectRef("OPERATOR_BINDING", null, SUPPLEMENT_TENANT.value, null)) {
            it.copy(bindingChange = AuditBindingChange(listOf("binding-1"), emptyList(), listOf("binding-2"), listOf(
                AuditSingleHolderChange("binding-1", "target", "User", AuditSingleHolderTransition.DECLARED, "decision-4"),
                AuditSingleHolderChange("binding-2", "target", "entity", AuditSingleHolderTransition.WITHDRAWN),
            )))
        },
        vector("accountRelease", "ACCOUNT_RELEASE", identity) {
            it.copy(accountRelease = AuditAccountRelease(listOf("target")))
        },
        vector("processSelection", "PROCESS_STEP_SELECTION", ObjectRef("PROCESS_INSTANCE", null, firstId.toString(), null)) {
            it.copy(processSelection = AuditProcessSelection(
                "apply", AuditProcessSelection.Reason.ADDED_IDENTITY, 3, 5, ProcessDecisionBasis.Candidate.O,
                "route", secondId,
            ))
        },
        vector("omitted", "PROCESS_STEP_SELECTION", ObjectRef("PROCESS_INSTANCE", null, firstId.toString(), null)) {
            it.copy(processSelection = AuditProcessSelection(
                "apply", AuditProcessSelection.Reason.REJECTED_FALLBACK, 3, 5, ProcessDecisionBasis.Candidate.O,
                rejectedCode = "UNIQUENESS_VIOLATED", omitted = true,
            ))
        },
    )

    private fun vector(
        name: String,
        action: String,
        ref: ObjectRef,
        amend: (AuditEventDraft) -> AuditEventDraft = { it },
    ): AuditSupplementVector {
        val isInstallation = name in installationNames
        val draft = AuditEventDraft(
            tenantId = if (isInstallation) null else SUPPLEMENT_TENANT,
            installationId = if (isInstallation) SUPPLEMENT_INSTALLATION else null,
            auditId = UUID(0, 0), actor = principal, action = action, objectRef = ref,
            occurredAt = SUPPLEMENT_OCCURRED, correlationId = "supplement", outcome = "EXECUTED",
        )
        return AuditSupplementVector(name, amend(draft))
    }

    private fun tenantVector(name: String, ref: ObjectRef, amend: (AuditEventDraft) -> AuditEventDraft) =
        vector(name, "OBJECT_UPDATE", ref, amend)

    private fun index(vectors: List<AuditSupplementVector>) = vectors.mapIndexed { index, vector ->
        vector.copy(draft = vector.draft.copy(auditId = UUID(0, index + 10L)))
    }

    private val installationNames = setOf("archive", "messaging", "messagingReturn", "removed", "rejections", "allowlist", "plain")
    private val sourceCounts = listOf(
        "CREATED", "CHANGED", "UNCHANGED", "REJECTED", "MISSING", "EXITED", "EXIT_PENDING", "INVALID",
        "CORRELATION_MISSING", "DUPLICATE", "AMBIGUOUS", "BLOCKED", "IDENTITY_KIND", "OTHER_SOURCE", "UNIT_REFERENCE",
        "MANAGER_REFERENCE", "CONFLICT", "LINKED", "HELD_BACK", "DATE_NOT_APPLIED", "STILL_DELIVERED", "EXIT_APPLIED",
    ).associateWith { if (it == "MISSING") 25L else 0L }
}
