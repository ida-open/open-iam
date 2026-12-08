package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AuditEventDraft

/** Der Entwurf prüft die Aktionsbedingungen beim Aufbau mit den vollständigen Feldern. */
internal fun readStoredDraft(
    header: AuditJson.StoredHeader,
    body: AuditJson.InstallationPayload,
    supplement: Map<String, Any?>,
): AuditEventDraft = readAuditFields(supplement) {
    AuditEventDraft(
        tenantId = header.tenantId,
        installationId = header.installationId,
        auditId = header.auditId,
        actor = body.actor,
        action = header.action,
        objectRef = body.objectRef,
        occurredAt = header.occurredAt,
        correlationId = header.correlationId,
        outcome = header.outcome,
        reasonCode = body.reasonCode,
        rulePackageId = body.rulePackageId,
        rulePackageVersion = body.rulePackageVersion,
        governance = body.governance,
        drift = body.drift,
        policyChange = body.policyChange,
        decisionId = optionalUuid("decisionId"),
        evaluations = optionalList("evaluations", ::readEvaluation),
        lifecycle = optional("lifecycle", ::readLifecycle),
        tenantChange = optional("tenantChange", ::readTenantChange),
        allowlistChange = optional("allowlistChange", ::readAllowlistChange),
        ruleApproval = optional("ruleApproval", ::readRuleApproval),
        archiveChange = optional("archiveChange", ::readJustification),
        messagingChange = optional("messagingChange", ::readJustification),
        chainMaintenance = optional("chainMaintenance", ::readChainMaintenance),
        rejectionSummary = optional("rejectionSummary", ::readRejectionSummary),
        confirmation = optional("confirmation", ::readConfirmation),
        organisation = optional("organisation", ::readOrganisation),
        zoneChange = optional("zoneChange", ::readZoneChange),
        principalLink = optional("principalLink") { readPrincipalLink(it, header.action) },
        principalOpening = optional("principalOpening", ::readPrincipalOpening),
        reidentification = optional("reidentification", ::readReidentification),
        pseudonymizationRun = optional("pseudonymizationRun", ::readPseudonymizationRun),
        rightsChange = optional("rightsChange", ::readRightsChange),
        referenceRemoval = optional("referenceRemoval", ::readReferenceRemoval),
        source = optional("source", ::readSource),
        sourceRun = optional("sourceRun", ::readSourceRun),
        inventory = optional("inventory", ::readInventory),
        targetSetting = optional("targetSetting", ::readTargetSetting),
        targetChange = optional("targetChange", ::readTargetChange),
        bindingChange = optional("bindingChange", ::readBindingChange),
        accountRelease = optional("accountRelease", ::readAccountRelease),
    )
}
