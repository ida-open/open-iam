package io.github.pt9912.openiam.blf.api

import java.time.Instant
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

    private fun isJsonValue(value: Any?): Boolean = when (value) {
        is String, is Long, is Boolean -> true
        is List<*> -> value.all(::isJsonValue)
        is Map<*, *> -> value.all { (key, item) -> key is String && isJsonValue(item) }
        else -> false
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
 * (SPEC-314 Nr. 4 b)), `drift` ein `DRIFT_REPORTED` (SPEC-123 g)); sonst fehlen sie. [tenantId] und [installationId]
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

    private fun checkTenantChange() {
        require(tenantChange == null || action == "TENANT_CHANGE") { "tenantChange gehört zu TENANT_CHANGE" }
        if (action == "TENANT_CHANGE") {
            if (tenantId == null) require(outcome == "REJECTED") {
                "TENANT_CHANGE in der Installation erfasst eine Abweisung"
            } else require(tenantChange != null) {
                "TENANT_CHANGE im Mandanten trägt tenantChange"
            }
        }
    }

    private companion object {
        val INSTALLATION_ID = Regex("[A-Za-z0-9_-]{1,64}")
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

/**
 * Lesen, Prüfpunkte und Aufbewahrung einer Kette (SPEC-441 Nr. 7); die Ketten des Mandanten und der Installation sind
 * getrennt, jeder [scope] hat Kopf, Prüfpunkte und Archiv für sich. In `TENANT(t)` passt allein `scope` gleich
 * `TENANT(t)`, sonst [ScopeViolation]. Schreibende Anwendungsfälle nutzen allein [AuditLog].
 */
interface AuditChainStore {
    /** Sperrt den Kettenkopf bis zum Ende der Transaktion und liefert ihn; bei leerer Kette sind die Felder leer. */
    fun lockHead(tx: Transaction, scope: TransactionScope): AuditHead

    /**
     * Die Ereignisse des Archivs und des Online-Speichers in der Reihenfolge der Kette, höchstens [limit]; mit [after]
     * (die `auditId` des letzten gelesenen Ereignisses) allein die dahinter, sonst vom Anfang (SPEC-441 Nr. 7 a)).
     */
    fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord>

    /** Die Prüfpunkte der Kette aufsteigend nach `sequence` als Zahl, gleich in welcher Reihenfolge gespeichert. */
    fun checkpoints(tx: Transaction, scope: TransactionScope): List<AuditCheckpoint>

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

/** Schreiber des Audits für alle Anwendungsfälle (SPEC-440 Nr. 6, Umsetzung `blf-security`). */
interface AuditWriter {
    fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>)
}
