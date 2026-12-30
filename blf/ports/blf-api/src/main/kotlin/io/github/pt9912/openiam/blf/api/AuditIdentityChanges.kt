package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.time.ZoneId
import java.util.UUID

/** Art des Ruheeintrags (SPEC-340 Nr. 2). Die Audit-Gruppe trägt dabei allein Kennungen. */
enum class AuditDormantLinkKind { RELATION, ROLE_OWNER, ROLE_APPROVER, OFFER_APPROVER, REVIEWER }

/** Kennungen und codierte Werte eines Organisationsereignisses. [linkRef] nennt die Stellung (SPEC-341 Nr. 3). */
data class AuditOrganisationChange(
    val transition: String,
    val identityId: UUID? = null,
    val unitId: UUID? = null,
    val parentUnitId: UUID? = null,
    val previousParentUnitId: UUID? = null,
    val managerId: UUID? = null,
    val previousManagerId: UUID? = null,
    val responsibleId: UUID? = null,
    val previousResponsibleId: UUID? = null,
    val linkKind: AuditDormantLinkKind? = null,
    val relationTypeId: String? = null,
    val linkSourceId: UUID? = null,
    val linkTargetId: UUID? = null,
    val sourceId: UUID? = null,
    val linkRef: String? = null,
) {
    @Deprecated("Frühere Audit-Feldform", level = DeprecationLevel.HIDDEN)
    constructor(
        transition: String,
        identityId: UUID? = null,
        unitId: UUID? = null,
        parentUnitId: UUID? = null,
        previousParentUnitId: UUID? = null,
        managerId: UUID? = null,
        previousManagerId: UUID? = null,
        responsibleId: UUID? = null,
        previousResponsibleId: UUID? = null,
        linkKind: AuditDormantLinkKind? = null,
        relationTypeId: String? = null,
        linkSourceId: UUID? = null,
        linkTargetId: UUID? = null,
        sourceId: UUID? = null,
    ) : this(transition, identityId, unitId, parentUnitId, previousParentUnitId, managerId, previousManagerId,
        responsibleId, previousResponsibleId, linkKind, relationTypeId, linkSourceId, linkTargetId, sourceId, null)
}

/** Erfasster Wechsel der Zeitzone eines Mandanten (SPEC-339 Nr. 2, SPEC-341 Nr. 3). */
data class AuditZoneChange(val from: ZoneId, val to: ZoneId) {
    init {
        require(from != to) { "zoneChange erfasst einen Wechsel der Zeitzone" }
    }
}

enum class AuditPrincipalLinkTransition {
    REQUESTED, LINKED, RELINKED, UNLINKED, DETACHED, REJECTED, WITHDRAWN, EXPIRED, LAPSED,
}

/** Die zwei Formen von `principalLink` (SPEC-349 Nr. 3 a) und c)). */
sealed interface AuditPrincipalLink {
    data class Change(
        val transition: AuditPrincipalLinkTransition,
        val linkId: UUID? = null,
        val requestId: UUID? = null,
        val issuer: String? = null,
        val principalId: String? = null,
        val identityId: UUID? = null,
        val previousIdentityId: UUID? = null,
        val reopened: Boolean? = null,
        val openingUntil: Instant? = null,
    ) : AuditPrincipalLink {
        init {
            require(transition !in WITHOUT_PRINCIPAL || (issuer == null && principalId == null)) {
                "Dieser Zuordnungsübergang führt keine Principal-Angaben"
            }
        }

        private companion object {
            val WITHOUT_PRINCIPAL = setOf(
                AuditPrincipalLinkTransition.DETACHED, AuditPrincipalLinkTransition.REJECTED,
                AuditPrincipalLinkTransition.WITHDRAWN, AuditPrincipalLinkTransition.EXPIRED,
                AuditPrincipalLinkTransition.LAPSED,
            )
        }
    }

    data class ContextRejected(val identityId: UUID? = null) : AuditPrincipalLink
}

enum class AuditPrincipalOpeningTransition { OPENED, CLOSED }

/** Öffnen und Schließen der Bootstrap-Öffnung (SPEC-349 Nr. 3 b)). */
data class AuditPrincipalOpening(
    val transition: AuditPrincipalOpeningTransition,
    val openingId: String,
    val until: Instant,
)

enum class AuditReidentificationPhase { REQUESTED, APPROVED, REJECTED, EXECUTED, TARGET_APPLY, MIGRATION }

enum class AuditReidentificationPurpose {
    DATA_SUBJECT_REQUEST, SECURITY_INCIDENT, LEGAL_OBLIGATION, OPERATIONAL_SUPPORT, TARGET_APPLY, MIGRATION,
}

/** Rückführungsphase mit Attributkennungen und dem Zweck, den die Phase zulässt (SPEC-239 Nr. 5 und 7). */
data class AuditReidentification(
    val phase: AuditReidentificationPhase,
    val purpose: AuditReidentificationPurpose,
    val attributeIds: List<String>,
    val grantId: UUID? = null,
    val objectCount: Long? = null,
) {
    init {
        val purposeMatches = when (phase) {
            AuditReidentificationPhase.TARGET_APPLY -> purpose == AuditReidentificationPurpose.TARGET_APPLY
            AuditReidentificationPhase.MIGRATION -> purpose == AuditReidentificationPurpose.MIGRATION
            else -> purpose != AuditReidentificationPurpose.TARGET_APPLY && purpose != AuditReidentificationPurpose.MIGRATION
        }
        require(purposeMatches) { "Der Zweck muss zur Phase der Rückführung passen" }
        require(
            grantId == null ||
                (phase != AuditReidentificationPhase.TARGET_APPLY && phase != AuditReidentificationPhase.MIGRATION),
        ) { "Eine Freigabekennung gehört zu einer fachlichen Rückführungsphase" }
        require(objectCount == null || (phase == AuditReidentificationPhase.MIGRATION && objectCount >= 0)) {
            "objectCount ist eine Objektzahl der Migration"
        }
    }
}

/** Audit-Sicht auf einen Pseudonymisierungslauf (SPEC-241 Nr. 2 c), SPEC-484 Nr. 4). */
data class AuditPseudonymizationRun(
    val runId: UUID, val processed: Long, val total: Long?, val unreadable: Long? = null,
) {
    init {
        require(processed >= 0 && (total == null || total >= 0) && (unreadable == null || unreadable in 0..processed)) {
            "Der Lauf führt nichtnegative Fortschrittszahlen, unlesbare Objekte gehören zum Fortschritt"
        }
    }
}

/** Kennungen der für Rechte relevanten Änderung (SPEC-388 Nr. 3, SPEC-404 Nr. 1). */
data class AuditRightsChange(val attributeIds: List<String>, val relationTypeIds: List<String>)

enum class AuditReferenceRemovalPhase { STARTED, COMPLETED }

enum class AuditReferenceRemovalOutcome { REMOVED, NOT_FOUND, KEPT }

/** Suchwerte nach SPEC-364 Nr. 5; die aufrufende Komponente erzeugt sie aus den Anfragewerten. */
data class AuditReferenceRemovalEntry(
    val entryRef: String,
    val valueRef: String,
    val attribute: String? = null,
    val outcome: AuditReferenceRemovalOutcome? = null,
)

/** Audit der Verweisentfernung (SPEC-501 Nr. 7); eine Abweisung kann ohne Suchwerte erfasst werden. */
data class AuditReferenceRemoval(
    val targetId: String,
    val count: Long,
    val includeHeld: Boolean,
    val phase: AuditReferenceRemovalPhase? = null,
    val keyId: String? = null,
    val accountRef: String? = null,
    val references: List<AuditReferenceRemovalEntry>? = null,
) {
    init {
        require(count >= 0) { "referenceRemoval trägt eine nichtnegative Anzahl" }
        require(references.orEmpty().all { (it.outcome != null) == (phase == AuditReferenceRemovalPhase.COMPLETED) }) {
            "Referenzeinträge tragen ihr Ergebnis in COMPLETED"
        }
        when (phase) {
            AuditReferenceRemovalPhase.STARTED -> require(count == references.orEmpty().size.toLong()) {
                "STARTED zählt die genannten Referenzen"
            }
            AuditReferenceRemovalPhase.COMPLETED -> require(
                count == references.orEmpty().count { it.outcome == AuditReferenceRemovalOutcome.REMOVED }.toLong(),
            ) { "COMPLETED zählt die entfernten Referenzen" }
            null -> Unit
        }
        require(keyId != null || (accountRef == null && references.isNullOrEmpty())) {
            "Suchwerte nennen ihre Schlüsselkennung"
        }
    }
}

internal fun AuditEventDraft.checkIdentityChanges() {
    require(tenantId != null || listOf(
        organisation, zoneChange, principalLink, principalOpening, reidentification,
        pseudonymizationRun, rightsChange, referenceRemoval,
    ).all { it == null }) { "Diese Feldgruppen gehören in die Audit-Kette eines Mandanten" }

    checkOrganisationChanges()
    principalLink?.let { checkPrincipalLink(it) }
    principalOpening?.let { checkPrincipalOpening(it) }
    checkDataProtectionChanges()
    require(rightsChange == null || action !in NON_MUTATION_ACTIONS) {
        "rightsChange gehört zu einer rechterelevanten Änderung"
    }
}

private fun AuditEventDraft.checkOrganisationChanges() {
    organisation?.checkEvent(this)
    require(zoneChange == null || (action == "LIFECYCLE_TIME_ZONE_CHANGE" && hasRef("LIFECYCLE_SETTING", "time-zone"))) {
        "zoneChange gehört zu LIFECYCLE_TIME_ZONE_CHANGE mit Bezug time-zone"
    }
}

private fun AuditEventDraft.checkPrincipalLink(change: AuditPrincipalLink) {
    when (change) {
        is AuditPrincipalLink.ContextRejected -> require(
            action == "IDENTITY_CONTEXT_REJECTED" && hasRef("TENANT", tenantId?.value) &&
                outcome == "REJECTED" && reasonCode in CONTEXT_REJECTION_CODES && actor.issuer != "system",
        ) { "Eine Identitätskontextabweisung nennt den Principal, den Mandanten und ihren Grund" }

        is AuditPrincipalLink.Change -> {
            require(action == "PRINCIPAL_LINK_CHANGE" && hasPrincipalLinkRef(change)) {
                "Eine Zuordnungsänderung nennt ihre Zuordnung, Anforderung oder den Mandanten"
            }
            require(outcome == "EXECUTED" || (outcome == "REJECTED" && reasonCode != null)) {
                "Eine Zuordnungsänderung wird ausgeführt oder mit Grund abgewiesen"
            }
            if (change.transition in SCHEDULED_LINK_CHANGES) {
                require(actor == Actor("system", "principal-link-scheduler")) {
                    "Ein Fristübergang nennt den Scheduler als Auslöser"
                }
            }
        }
    }
}

private fun AuditEventDraft.hasPrincipalLinkRef(change: AuditPrincipalLink.Change): Boolean =
    hasRef("PRINCIPAL_LINK", change.linkId?.toString()) ||
        hasRef("PRINCIPAL_CHANGE_REQUEST", change.requestId?.toString()) ||
        (outcome == "REJECTED" && change.linkId == null && change.requestId == null && hasRef("TENANT", tenantId?.value))

private fun AuditEventDraft.checkPrincipalOpening(opening: AuditPrincipalOpening) {
    require(action == "PRINCIPAL_BOOTSTRAP_OPENING" && hasRef("PRINCIPAL_BOOTSTRAP", tenantId?.value)) {
        "principalOpening nennt die Bootstrap-Öffnung des Mandanten"
    }
    require(outcome == "EXECUTED" || outcome == "REJECTED") {
        "Ein Wechsel der Bootstrap-Öffnung wird ausgeführt oder abgewiesen"
    }
    require(actor == Actor("system", "operator") ||
        (opening.transition == AuditPrincipalOpeningTransition.CLOSED && actor == Actor("system", "restore"))) {
        "Die Öffnung nennt den Betreiber oder bei Restore-Schließung den Restore als Auslöser"
    }
}

private fun AuditEventDraft.checkDataProtectionChanges() {
    reidentification?.let { checkReidentification(it) }
    checkPseudonymizationRun()
    referenceRemoval?.let { change ->
        require(action == "REFERENCE_REMOVAL" && hasRef("TARGET_REFERENCE", change.targetId)) {
            "referenceRemoval gehört zur Verweisentfernung am bezeichneten Ziel"
        }
        val valid = when (outcome) {
            "REJECTED" -> change.phase == null && reasonCode != null
            "EXECUTED" -> change.phase != null && actor.issuer != "system"
            else -> false
        }
        require(valid) {
            "referenceRemoval erfasst den Start oder Abschluss eines Principals oder eine Abweisung mit Grund"
        }
    }
}

private fun AuditEventDraft.checkPseudonymizationRun() {
    if (action == "PSEUDONYMIZATION_RUN" && outcome == "QUARANTINED") {
        require(pseudonymizationRun != null && reasonCode in RUN_FAILURE_CODES) {
            "Ein Lauf in Quarantäne nennt seinen Fortschritt und einen fachlichen Fehlercode"
        }
    }
    pseudonymizationRun?.let { run ->
        require(action == "PSEUDONYMIZATION_RUN" && hasRef("PSEUDONYMIZATION_RUN", run.runId.toString())) {
            "pseudonymizationRun gehört zum bezeichneten Pseudonymisierungslauf"
        }
        require(outcome in RUN_OUTCOMES && (outcome != "REJECTED" || reasonCode != null)) {
            "Ein Pseudonymisierungslauf trägt ein Laufergebnis oder eine Abweisung mit Grund"
        }
    }
}

private fun AuditEventDraft.checkReidentification(change: AuditReidentification) {
    val kind = when (change.phase) {
        AuditReidentificationPhase.TARGET_APPLY -> "PROVISIONING_ORDER"
        AuditReidentificationPhase.MIGRATION -> "PSEUDONYMIZATION_RUN"
        else -> "OBJECT"
    }
    require(action == "REIDENTIFICATION" && objectRef.kind == kind) {
        "reidentification nennt das Bezugsobjekt der erfassten Phase"
    }
    require(outcome == "EXECUTED" || (outcome == "REJECTED" && reasonCode != null)) {
        "Eine abgewiesene Rückführung nennt ihren Fehlercode"
    }
    when (change.phase) {
        AuditReidentificationPhase.TARGET_APPLY -> require(actor == Actor("system", "provisioning-worker")) {
            "Die Rückführung für den Zielaufruf nennt den Provisionierungsworker"
        }
        AuditReidentificationPhase.MIGRATION -> require(
            actor == Actor("system", "pseudonymization-run") && outcome == "EXECUTED" && change.objectCount != null,
        ) { "Das Ende eines Migrationslaufs nennt den Systemakteur und die Objektzahl" }
        else -> Unit
    }
}

private fun AuditEventDraft.hasRef(kind: String, id: String?) = objectRef.kind == kind && objectRef.id == id

private val RUN_FAILURE_CODES = ErrorCode.entries.map { it.name }.toSet() + "RECALCULATION_ATTEMPTS_EXHAUSTED"
private val CONTEXT_REJECTION_CODES = setOf("IDENTITY_CONTEXT_MISMATCH", "ACCESS_DENIED")
private val SCHEDULED_LINK_CHANGES = setOf(AuditPrincipalLinkTransition.EXPIRED, AuditPrincipalLinkTransition.LAPSED)
private val RUN_OUTCOMES = setOf("EXECUTED", "RESUMED", "REJECTED", "QUARANTINED")
private val NON_MUTATION_ACTIONS = setOf(
    "AUDIT_CHECKPOINT", "AUDIT_RETENTION", "AUDIT_CHAIN_REMOVED", "AUDIT_RESTORE", "PSEUDONYM_QUERY",
)
