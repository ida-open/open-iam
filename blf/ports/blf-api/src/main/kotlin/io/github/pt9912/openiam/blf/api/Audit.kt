package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.IdentityHashMap
import java.util.UUID

data class Actor(val issuer: String, val principalId: String)

data class ObjectRef(val kind: String, val typeId: String?, val id: String, val version: Long?)

/** `approver` von `governance`: wessen Zustimmung entfiel (SPEC-314 Nr. 4 b)). */
data class Approver(val issuer: String, val principalId: String, val identityId: String)

/**
 * `governance` eines Ereignisses der Governance (SPEC-314 Nr. 4 b)): `transition` steht immer, jedes andere Feld
 * fehlt, wo es keinen Wert hat. `before` und `after` (SPEC-314 Nr. 4 c)) tragen Zeichenketten, ganze Zahlen (`Long`),
 * Wahrheitswerte, Listen und Objekte daraus, kein `null`.
 */
data class Governance(
    val transition: String,
    val fromState: String? = null,
    val toState: String? = null,
    val identityId: String? = null,
    val roleId: String? = null,
    val requestId: String? = null,
    val bundleId: String? = null,
    val assignmentId: String? = null,
    val packageId: String? = null,
    val sodRuleId: String? = null,
    val campaignId: String? = null,
    val offerId: String? = null,
    val targetId: String? = null,
    val grantId: String? = null,
    val stage: Long? = null,
    val representedIdentityId: String? = null,
    val deputyIdentityId: String? = null,
    val deputyshipId: String? = null,
    val validFrom: Instant? = null,
    val validTo: Instant? = null,
    val endReason: String? = null,
    val failureReason: String? = null,
    val blockCause: String? = null,
    val approver: Approver? = null,
    val before: Map<String, Any>? = null,
    val after: Map<String, Any>? = null,
) {
    init {
        listOfNotNull(before, after).forEach { require(isJsonValue(it)) { "before und after tragen nur JSON-Werte" } }
    }

    private fun isJsonValue(value: Map<String, Any>): Boolean {
        val active = IdentityHashMap<Any, Unit>()
        val pending = ArrayDeque<Pair<Any, Iterator<*>>>()
        fun enter(container: Any, entries: Iterable<*>): Boolean {
            if (active.put(container, Unit) != null) return false
            pending.addLast(container to entries.iterator())
            return true
        }

        enter(value, value.entries)
        while (pending.isNotEmpty()) {
            val (container, entries) = pending.last()
            if (!entries.hasNext()) {
                pending.removeLast()
                active.remove(container)
                continue
            }
            val item = entries.next()
            val nested = if (container is Map<*, *>) {
                val entry = item as Map.Entry<*, *>
                if (entry.key !is String) return false
                entry.value
            } else {
                item
            }
            when (nested) {
                is String, is Long, is Boolean -> Unit
                is List<*> -> if (!enter(nested, nested)) return false
                is Map<*, *> -> if (!enter(nested, nested.entries)) return false
                else -> return false
            }
        }
        return true
    }
}

/**
 * `drift` eines `DRIFT_REPORTED` (SPEC-123 g)): `targetId` und `finding` stehen immer, jedes andere Feld fehlt, wo es
 * keinen Wert hat; `count` ist eine Zahl, `found` ein Wahrheitswert.
 */
data class Drift(
    val targetId: String,
    val finding: String,
    val count: Long? = null,
    val identityId: String? = null,
    val accountRef: String? = null,
    val found: Boolean? = null,
    val foundAccountRef: String? = null,
)

/**
 * Audit-Ereignis ohne Kettenwerte, wie es der Anwendungsfall übergibt (SPEC-123). `rulePackageId` und
 * `rulePackageVersion` nennen den Stand, dessen Regel die erfasste Änderung bewirkt hat (SPEC-123 a)), sonst fehlen
 * beide; einzeln lässt sich keines der beiden bilden. `governance` trägt ein Ereignis der Governance
 * (SPEC-314 Nr. 4 b)), `drift` ein `DRIFT_REPORTED` (SPEC-123 g)); sonst fehlen sie. [evaluations] nennt die für die
 * erfasste Änderung ausgewerteten Stände. Optionale Feldgruppen tragen die Inhalte ihrer jeweiligen Audit-Aktion
 * (SPEC-123 a)). [tenantId] und [installationId]
 * bezeichnen alternativ die Kette (SPEC-123 a), SPEC-352 Nr. 1).
 */
data class AuditEventDraft(
    val tenantId: TenantId?,
    val auditId: UUID,
    val actor: Actor,
    val action: String,
    val objectRef: ObjectRef,
    val occurredAt: Instant,
    val correlationId: String,
    val outcome: String,
    val reasonCode: String? = null,
    val rulePackageId: String? = null,
    val rulePackageVersion: String? = null,
    val governance: Governance? = null,
    val drift: Drift? = null,
    val installationId: String? = null,
    val lifecycle: LifecycleChange? = null,
    val policyChange: PolicyChange? = null,
    val tenantChange: TenantChange? = null,
    val evaluations: List<AuditEvaluation>? = null,
    val decisionId: UUID? = null,
    val allowlistChange: AllowlistChange? = null,
    val ruleApproval: RuleApprovalChange? = null,
    val archiveChange: AuditDecisionJustification? = null,
    val messagingChange: AuditDecisionJustification? = null,
    val chainMaintenance: AuditChainMaintenance? = null,
    val rejectionSummary: IssuerRejectionSummary? = null,
    val confirmation: CalculationConfirmation? = null,
    val organisation: AuditOrganisationChange? = null,
    val zoneChange: AuditZoneChange? = null,
    val principalLink: AuditPrincipalLink? = null,
    val principalOpening: AuditPrincipalOpening? = null,
    val reidentification: AuditReidentification? = null,
    val pseudonymizationRun: AuditPseudonymizationRun? = null,
    val rightsChange: AuditRightsChange? = null,
    val referenceRemoval: AuditReferenceRemoval? = null,
    val source: AuditSourceChange? = null,
    val sourceRun: AuditSourceRun? = null,
    val inventory: AuditInventory? = null,
    val targetSetting: AuditTargetSetting? = null,
    val targetChange: AuditTargetChange? = null,
    val bindingChange: AuditBindingChange? = null,
    val accountRelease: AuditAccountRelease? = null,
    val processSelection: AuditProcessSelection? = null,
) {
    init {
        require((tenantId == null) != (installationId == null)) {
            "Das Audit-Ereignis gehört einem Mandanten oder der Installation"
        }
        require(installationId == null || INSTALLATION_ID.matches(installationId)) {
            "installationId hat nicht die Form nach SPEC-354"
        }
        require((action == "LIFECYCLE_CHANGE") == (lifecycle != null)) {
            "lifecycle gehört zu LIFECYCLE_CHANGE"
        }
        require(lifecycle == null || tenantId != null) {
            "LIFECYCLE_CHANGE gehört in die Kette des Mandanten"
        }
        require((action == "SECURITY_POLICY_RELAXED") == (policyChange != null)) {
            "policyChange gehört zu SECURITY_POLICY_RELAXED"
        }
        checkTenantChange()
        checkProcessSelection()
        checkCoreChanges()
        checkIdentityChanges()
        checkSourceAndTargetChanges()
        require((rulePackageId == null) == (rulePackageVersion == null)) {
            "rulePackageId und rulePackageVersion stehen nur gemeinsam (SPEC-123 a))"
        }
    }

    /** JVM-Konstruktor der bisherigen Mandantenform. */
    constructor(
        tenantId: TenantId,
        auditId: UUID,
        actor: Actor,
        action: String,
        objectRef: ObjectRef,
        occurredAt: Instant,
        correlationId: String,
        outcome: String,
        reasonCode: String?,
        rulePackageId: String?,
        rulePackageVersion: String?,
        governance: Governance?,
        drift: Drift?,
    ) : this(
        tenantId, auditId, actor, action, objectRef, occurredAt, correlationId, outcome,
        reasonCode, rulePackageId, rulePackageVersion, governance, drift, installationId = null,
    )

    /** JVM-Konstruktor der bisherigen Form mit Installationskennung und Feldgruppen. */
    constructor(
        tenantId: TenantId?,
        auditId: UUID,
        actor: Actor,
        action: String,
        objectRef: ObjectRef,
        occurredAt: Instant,
        correlationId: String,
        outcome: String,
        reasonCode: String? = null,
        rulePackageId: String? = null,
        rulePackageVersion: String? = null,
        governance: Governance? = null,
        drift: Drift? = null,
        installationId: String? = null,
        lifecycle: LifecycleChange? = null,
        policyChange: PolicyChange? = null,
        tenantChange: TenantChange? = null,
    ) : this(
        tenantId, auditId, actor, action, objectRef, occurredAt, correlationId, outcome,
        reasonCode, rulePackageId, rulePackageVersion, governance, drift, installationId, lifecycle,
        policyChange, tenantChange, evaluations = null,
    )

    /** JVM-Konstruktor der bisherigen Audit-Feldgruppen samt deren Standardwerten. */
    constructor(
        tenantId: TenantId?,
        auditId: UUID,
        actor: Actor,
        action: String,
        objectRef: ObjectRef,
        occurredAt: Instant,
        correlationId: String,
        outcome: String,
        reasonCode: String? = null,
        rulePackageId: String? = null,
        rulePackageVersion: String? = null,
        governance: Governance? = null,
        drift: Drift? = null,
        installationId: String? = null,
        lifecycle: LifecycleChange? = null,
        policyChange: PolicyChange? = null,
        tenantChange: TenantChange? = null,
        evaluations: List<AuditEvaluation>? = null,
        decisionId: UUID? = null,
        allowlistChange: AllowlistChange? = null,
        ruleApproval: RuleApprovalChange? = null,
        archiveChange: AuditDecisionJustification? = null,
        messagingChange: AuditDecisionJustification? = null,
        chainMaintenance: AuditChainMaintenance? = null,
        rejectionSummary: IssuerRejectionSummary? = null,
        confirmation: CalculationConfirmation? = null,
    ) : this(
        tenantId, auditId, actor, action, objectRef, occurredAt, correlationId, outcome,
        reasonCode, rulePackageId, rulePackageVersion, governance, drift, installationId, lifecycle, policyChange,
        tenantChange, evaluations, decisionId, allowlistChange, ruleApproval, archiveChange, messagingChange,
        chainMaintenance, rejectionSummary, confirmation, organisation = null,
    )

    /** JVM-Konstruktor der bisherigen Identitäts- und Datenschutzfelder samt Standardwerten. */
    constructor(
        tenantId: TenantId?,
        auditId: UUID,
        actor: Actor,
        action: String,
        objectRef: ObjectRef,
        occurredAt: Instant,
        correlationId: String,
        outcome: String,
        reasonCode: String? = null,
        rulePackageId: String? = null,
        rulePackageVersion: String? = null,
        governance: Governance? = null,
        drift: Drift? = null,
        installationId: String? = null,
        lifecycle: LifecycleChange? = null,
        policyChange: PolicyChange? = null,
        tenantChange: TenantChange? = null,
        evaluations: List<AuditEvaluation>? = null,
        decisionId: UUID? = null,
        allowlistChange: AllowlistChange? = null,
        ruleApproval: RuleApprovalChange? = null,
        archiveChange: AuditDecisionJustification? = null,
        messagingChange: AuditDecisionJustification? = null,
        chainMaintenance: AuditChainMaintenance? = null,
        rejectionSummary: IssuerRejectionSummary? = null,
        confirmation: CalculationConfirmation? = null,
        organisation: AuditOrganisationChange? = null,
        zoneChange: AuditZoneChange? = null,
        principalLink: AuditPrincipalLink? = null,
        principalOpening: AuditPrincipalOpening? = null,
        reidentification: AuditReidentification? = null,
        pseudonymizationRun: AuditPseudonymizationRun? = null,
        rightsChange: AuditRightsChange? = null,
        referenceRemoval: AuditReferenceRemoval? = null,
    ) : this(
        tenantId, auditId, actor, action, objectRef, occurredAt, correlationId, outcome,
        reasonCode, rulePackageId, rulePackageVersion, governance, drift, installationId, lifecycle, policyChange,
        tenantChange, evaluations, decisionId, allowlistChange, ruleApproval, archiveChange, messagingChange,
        chainMaintenance, rejectionSummary, confirmation, organisation, zoneChange, principalLink, principalOpening,
        reidentification, pseudonymizationRun, rightsChange, referenceRemoval, source = null,
    )

    /** JVM-Konstruktor der Form bis [accountRelease] samt Standardwerten. */
    @Deprecated("Frühere Audit-Feldform", level = DeprecationLevel.HIDDEN)
    constructor(
        tenantId: TenantId?,
        auditId: UUID,
        actor: Actor,
        action: String,
        objectRef: ObjectRef,
        occurredAt: Instant,
        correlationId: String,
        outcome: String,
        reasonCode: String? = null,
        rulePackageId: String? = null,
        rulePackageVersion: String? = null,
        governance: Governance? = null,
        drift: Drift? = null,
        installationId: String? = null,
        lifecycle: LifecycleChange? = null,
        policyChange: PolicyChange? = null,
        tenantChange: TenantChange? = null,
        evaluations: List<AuditEvaluation>? = null,
        decisionId: UUID? = null,
        allowlistChange: AllowlistChange? = null,
        ruleApproval: RuleApprovalChange? = null,
        archiveChange: AuditDecisionJustification? = null,
        messagingChange: AuditDecisionJustification? = null,
        chainMaintenance: AuditChainMaintenance? = null,
        rejectionSummary: IssuerRejectionSummary? = null,
        confirmation: CalculationConfirmation? = null,
        organisation: AuditOrganisationChange? = null,
        zoneChange: AuditZoneChange? = null,
        principalLink: AuditPrincipalLink? = null,
        principalOpening: AuditPrincipalOpening? = null,
        reidentification: AuditReidentification? = null,
        pseudonymizationRun: AuditPseudonymizationRun? = null,
        rightsChange: AuditRightsChange? = null,
        referenceRemoval: AuditReferenceRemoval? = null,
        source: AuditSourceChange? = null,
        sourceRun: AuditSourceRun? = null,
        inventory: AuditInventory? = null,
        targetSetting: AuditTargetSetting? = null,
        targetChange: AuditTargetChange? = null,
        bindingChange: AuditBindingChange? = null,
        accountRelease: AuditAccountRelease? = null,
    ) : this(
        tenantId, auditId, actor, action, objectRef, occurredAt, correlationId, outcome, reasonCode, rulePackageId,
        rulePackageVersion, governance, drift, installationId, lifecycle, policyChange, tenantChange, evaluations,
        decisionId, allowlistChange, ruleApproval, archiveChange, messagingChange, chainMaintenance,
        rejectionSummary, confirmation, organisation, zoneChange, principalLink, principalOpening,
        reidentification, pseudonymizationRun, rightsChange, referenceRemoval, source, sourceRun, inventory,
        targetSetting, targetChange, bindingChange, accountRelease, processSelection = null,
    )

    /** `copy` und `copy$default` der Form bis [accountRelease]; [processSelection] bleibt. */
    @Deprecated("Frühere Audit-Feldform", level = DeprecationLevel.HIDDEN)
    @JvmName("copy")
    fun copyBisAccountRelease(
        tenantId: TenantId? = this.tenantId,
        auditId: UUID = this.auditId,
        actor: Actor = this.actor,
        action: String = this.action,
        objectRef: ObjectRef = this.objectRef,
        occurredAt: Instant = this.occurredAt,
        correlationId: String = this.correlationId,
        outcome: String = this.outcome,
        reasonCode: String? = this.reasonCode,
        rulePackageId: String? = this.rulePackageId,
        rulePackageVersion: String? = this.rulePackageVersion,
        governance: Governance? = this.governance,
        drift: Drift? = this.drift,
        installationId: String? = this.installationId,
        lifecycle: LifecycleChange? = this.lifecycle,
        policyChange: PolicyChange? = this.policyChange,
        tenantChange: TenantChange? = this.tenantChange,
        evaluations: List<AuditEvaluation>? = this.evaluations,
        decisionId: UUID? = this.decisionId,
        allowlistChange: AllowlistChange? = this.allowlistChange,
        ruleApproval: RuleApprovalChange? = this.ruleApproval,
        archiveChange: AuditDecisionJustification? = this.archiveChange,
        messagingChange: AuditDecisionJustification? = this.messagingChange,
        chainMaintenance: AuditChainMaintenance? = this.chainMaintenance,
        rejectionSummary: IssuerRejectionSummary? = this.rejectionSummary,
        confirmation: CalculationConfirmation? = this.confirmation,
        organisation: AuditOrganisationChange? = this.organisation,
        zoneChange: AuditZoneChange? = this.zoneChange,
        principalLink: AuditPrincipalLink? = this.principalLink,
        principalOpening: AuditPrincipalOpening? = this.principalOpening,
        reidentification: AuditReidentification? = this.reidentification,
        pseudonymizationRun: AuditPseudonymizationRun? = this.pseudonymizationRun,
        rightsChange: AuditRightsChange? = this.rightsChange,
        referenceRemoval: AuditReferenceRemoval? = this.referenceRemoval,
        source: AuditSourceChange? = this.source,
        sourceRun: AuditSourceRun? = this.sourceRun,
        inventory: AuditInventory? = this.inventory,
        targetSetting: AuditTargetSetting? = this.targetSetting,
        targetChange: AuditTargetChange? = this.targetChange,
        bindingChange: AuditBindingChange? = this.bindingChange,
        accountRelease: AuditAccountRelease? = this.accountRelease,
    ): AuditEventDraft = AuditEventDraft(
        tenantId, auditId, actor, action, objectRef, occurredAt, correlationId, outcome, reasonCode, rulePackageId,
        rulePackageVersion, governance, drift, installationId, lifecycle, policyChange, tenantChange, evaluations,
        decisionId, allowlistChange, ruleApproval, archiveChange, messagingChange, chainMaintenance,
        rejectionSummary, confirmation, organisation, zoneChange, principalLink, principalOpening,
        reidentification, pseudonymizationRun, rightsChange, referenceRemoval, source, sourceRun, inventory,
        targetSetting, targetChange, bindingChange, accountRelease, processSelection,
    )

    private fun checkCoreChanges() {
        evaluations?.let { stands ->
            require(stands.isNotEmpty() && stands.zipWithNext().all { (left, right) ->
                EVALUATION_ORDER.compare(left, right) <= 0
            }) { "evaluations ist belegt und nach Paketkennung und Version geordnet" }
        }
        if (allowlistChange != null) {
            require(action == "ALLOWLIST_CHANGE" && outcome == "EXECUTED") {
                "allowlistChange gehört zur Übernahme der Allowlist"
            }
        }
        if (ruleApproval != null) {
            require(action == "RULE_PACKAGE_CHANGE") { "ruleApproval gehört zu RULE_PACKAGE_CHANGE" }
            require(ruleApproval.transition != RuleApprovalTransition.LOADED || outcome == "REJECTED") {
                "LOADED erfasst ein fehlgeschlagenes Laden"
            }
            require(outcome != "REJECTED" || reasonCode != null) {
                "Eine abgewiesene Regelpaketoperation trägt reasonCode"
            }
        }
        require(confirmation == null || (action == "CALCULATION_CONFIRMATION" && tenantId != null)) {
            "confirmation gehört zu CALCULATION_CONFIRMATION im Mandanten"
        }
        chainMaintenance?.let(::checkChainMaintenance)
        checkInstallationChanges()
    }

    private fun checkInstallationChanges() {
        if (archiveChange != null) {
            require(action == "ARCHIVE_DISABLED" && installationId != null && outcome == "EXECUTED") {
                "archiveChange gehört zum Abschalten der Ablage der Installation"
            }
        }
        if (messagingChange != null) {
            require(action in MESSAGING_ACTIONS && installationId != null && outcome == "EXECUTED") {
                "messagingChange gehört zur Zustellungsabweichung oder Rückkehr der Installation"
            }
        }
        if (rejectionSummary != null) {
            require(action == "ISSUER_REJECTION_SUMMARY" && installationId != null && outcome == "REJECTED" &&
                reasonCode == null) { "rejectionSummary fasst Abweisungen der Installation ohne Einzelgrund zusammen" }
        }
    }

    private fun checkChainMaintenance(maintenance: AuditChainMaintenance) {
        val restoreFields = listOf(maintenance.restoreId, maintenance.gap, maintenance.headAuditId)
        val retentionFields = listOf(maintenance.transferred, maintenance.removed, maintenance.lastRemovedHash)
        when (action) {
            "AUDIT_RETENTION" -> require(restoreFields.all { it == null } &&
                (maintenance.lastRemovedHash != null) == (maintenance.removed != null)) {
                "AUDIT_RETENTION trägt Überführung und Entfernung, bei Entfernung mit letztem Hash"
            }
            "AUDIT_CHAIN_REMOVED" -> require(restoreFields.all { it == null } && maintenance.transferred == null &&
                maintenance.removed != null && maintenance.lastRemovedHash != null && installationId != null) {
                "AUDIT_CHAIN_REMOVED trägt in der Installation die Entfernung mit letztem Hash"
            }
            "AUDIT_RESTORE" -> require(retentionFields.all { it == null } &&
                maintenance.restoreId != null && maintenance.gap != null) {
                "AUDIT_RESTORE trägt Restore-Kennung und Lücke sowie gegebenenfalls den Kettenkopf"
            }
            else -> throw IllegalArgumentException("chainMaintenance gehört zu einer Wartungsaktion der Audit-Kette")
        }
    }

    private fun checkTenantChange() {
        require(tenantChange == null || action == "TENANT_CHANGE") { "tenantChange gehört zu TENANT_CHANGE" }
        if (action == "TENANT_CHANGE") {
            if (tenantId == null) require(outcome == "REJECTED" && tenantChange == null) {
                "TENANT_CHANGE in der Installation erfasst eine Abweisung ohne Zustandsgruppe"
            } else require(tenantChange != null) {
                "TENANT_CHANGE im Mandanten trägt tenantChange"
            }
        }
    }

    private companion object {
        val INSTALLATION_ID = Regex("[A-Za-z0-9_-]{1,64}")
        val EVALUATION_ORDER = compareBy(AuditEvaluation::packageId, AuditEvaluation::rulePackageVersion)
        val MESSAGING_ACTIONS = setOf("MESSAGING_DURABILITY_DEVIATION", "MESSAGING_DELIVERY_RETURN")
    }
}

/** Audit-Ereignis mit seinen Kettenwerten (SPEC-123, SPEC-249). */
data class AuditEvent(val draft: AuditEventDraft, val previousHash: String, val eventHash: String)

data class AuditHead(val auditId: UUID?, val eventHash: String?)

data class AuditRecord(val event: AuditEvent, val appendedAt: Instant)

/** Kette des Audits (SPEC-441 Nr. 7): `append` sperrt den Kopf bis zum Ende der Transaktion; den Hash bildet `seal`. */
interface AuditLog {
    fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord
}

/** Lücke, die der erste Prüfpunkt nach einem Restore ausweist (SPEC-222 Nr. 5 d)). */
data class AuditGap(val fromSequence: Long, val toSequence: Long, val from: Instant, val to: Instant)

/**
 * Prüfpunkt einer Kette (SPEC-222 Nr. 2); [tenantId] fehlt beim Prüfpunkt der Kette der Installation. [headAuditId] und
 * [headHash] bezeichnen das jüngste Ereignis der Kette (SPEC-222 Nr. 2 a)); der Typ kennt keinen Prüfpunkt einer Kette
 * ohne Ereignis. [signature] ist die Signatur nach `AUDIT_CHAIN_SIGNATURE` als Text in Base64url.
 */
data class AuditCheckpoint(
    val tenantId: TenantId?,
    val sequence: Long,
    val headAuditId: UUID,
    val headHash: String,
    val anchorHash: String,
    val signedAt: Instant,
    val keyId: String,
    val gap: AuditGap?,
    val signature: String,
)

/** Ein gelesener Eintrag der Prüfung. Bei beschädigter Struktur bleibt seine Kennung als Cursor verfügbar. */
sealed interface AuditVerificationRecord {
    val auditId: UUID

    data class Readable(val record: AuditRecord) : AuditVerificationRecord {
        override val auditId: UUID get() = record.event.draft.auditId
    }

    data class Damaged(override val auditId: UUID) : AuditVerificationRecord
}

/** Ein gelesener Prüfpunkt. Eine beschädigte Struktur trägt allein ihre Sequenz. */
sealed interface AuditVerificationCheckpoint {
    val sequence: Long

    data class Readable(val checkpoint: AuditCheckpoint) : AuditVerificationCheckpoint {
        override val sequence: Long get() = checkpoint.sequence
    }

    data class Damaged(override val sequence: Long) : AuditVerificationCheckpoint
}

/**
 * Lesen, Prüfpunkte und Aufbewahrung einer Kette (SPEC-441 Nr. 7); die Ketten des Mandanten und der Installation sind
 * getrennt, jeder [scope] hat Kopf, Prüfpunkte und Archiv für sich. In `TENANT(t)` passt allein `scope` gleich
 * `TENANT(t)`, sonst [ScopeViolation]. Schreibende Anwendungsfälle nutzen allein [AuditLog].
 */
interface AuditChainStore {
    /** SPEC-222 Nr. 4 i): Kennungen mit Audit-Daten im Installationslesebild, eindeutig in UTF-8-Bytefolge. */
    fun chainTenantIds(tx: Transaction): List<String>

    /** Sperrt den Kettenkopf bis zum Ende der Transaktion und liefert ihn; bei leerer Kette sind die Felder leer. */
    fun lockHead(tx: Transaction, scope: TransactionScope): AuditHead

    /** Liest den Kettenkopf ohne Sperre oder Anlage. Bei leerer Kette sind beide Felder leer. */
    fun readHead(tx: Transaction, scope: TransactionScope): AuditHead

    /**
     * Die Ereignisse des Archivs und des Online-Speichers in der Reihenfolge der Kette, höchstens [limit]; mit [after]
     * (die `auditId` des letzten gelesenen Ereignisses) allein die dahinter, ohne Cursor ab der kleinsten
     * gespeicherten Position, auch bei null oder negativer Position. Für die Installation zählt allein ihre Kennung.
     * Fehlt der Cursor in beiden Beständen dieser Kette, wirft der Adapter [AuditCursorNotFound] (SPEC-441 Nr. 7 a)).
     */
    fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord>

    /** Die Prüfpunkte der Kette aufsteigend nach `sequence` als Zahl, gleich in welcher Reihenfolge gespeichert. */
    fun checkpoints(tx: Transaction, scope: TransactionScope): List<AuditCheckpoint>

    /**
     * Wie [records], in der Installation zusätzlich Ereignisse fremder Installationskennungen an ihrer Position.
     * Bei gleicher Position bleibt die Reihenfolge über die Seiten stabil. Auch fremde Ereignisse dienen hier als
     * Cursor. Dekodierfehler nach Datenzugriff behalten die Stelle ohne Nutzinhalt.
     */
    fun verificationRecords(
        tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
    ): List<AuditVerificationRecord> = records(tx, scope, after, limit).map { AuditVerificationRecord.Readable(it) }

    /** Dieselbe Reihenfolge wie [checkpoints]. Eine beschädigte Struktur bleibt an ihrer Sequenz sichtbar. */
    fun verificationCheckpoints(tx: Transaction, scope: TransactionScope): List<AuditVerificationCheckpoint> =
        checkpoints(tx, scope).map { AuditVerificationCheckpoint.Readable(it) }

    /** `checkpoint.tenantId` passt zum [scope] (in `INSTALLATION` fehlt es), sonst [ScopeViolation]. */
    fun saveCheckpoint(tx: Transaction, scope: TransactionScope, checkpoint: AuditCheckpoint)

    /** Entfernt jeden Prüfpunkt der Kette; allein der Lauf, der die ganze Kette eines Mandanten entfernt, ruft es. */
    fun removeCheckpoints(tx: Transaction, scope: TransactionScope)

    /**
     * Legt den zusammenhängenden Anfang der Kette bis einschließlich [throughAuditId] ins Archiv; `records` führt ihn
     * weiter. Führt die Kette das Ereignis nicht, ist das ein Programmfehler (eine Ausnahme ohne Fehlercode, ohne
     * Wirkung); ein zweites `archive` bis zu einem überführten Ereignis ändert nichts (SPEC-441 Nr. 7 d)).
     */
    fun archive(tx: Transaction, scope: TransactionScope, throughAuditId: UUID)

    /**
     * Entfernt den zusammenhängenden Anfang der Kette bis einschließlich [throughAuditId], den Kettenkopf nie
     * (SPEC-441 Nr. 7 e)). Führt die Kette das Ereignis nicht, auch nach einem früheren `remove`, ist das ein
     * Programmfehler (eine Ausnahme ohne Fehlercode, ohne Wirkung).
     */
    fun remove(tx: Transaction, scope: TransactionScope, throughAuditId: UUID)
}

/** Die aufgerufene Kette führt den Cursor nicht (SPEC-441 Nr. 7 a)). */
class AuditCursorNotFound : IllegalArgumentException("Die Audit-Kette führt den Cursor nicht")

/** Schreiber des Audits für alle Anwendungsfälle (SPEC-440 Nr. 6, Umsetzung `blf-security`). */
interface AuditWriter {
    fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>)
}
