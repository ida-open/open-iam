package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Approver
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Kanonischer Inhalt der Audit-Ereignisse und ihrer kodierten Gruppen (SPEC-123 Manipulationserkennung a) (2), (3)):
 * ein Feld ohne Wert fehlt samt Schlüssel, ein leeres Objekt und eine leere Liste in `before` und `after` ebenso (auf
 * jeder Tiefe; ein Element einer Liste bleibt, auch als leeres Objekt), `null` kommt nicht vor; Zeitpunkte
 * stehen in der Form nach SPEC-268, Zahlen als JSON-Zahl, Kennzeichen als JSON-Wahrheitswert. Diese Form geht in den
 * kanonischen Inhalt ein. Der Speicher legt jedes Feld in einer Ereignisspalte oder im ergänzenden JSON ab.
 */
object AuditJson {
    private val TIMESTAMP = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC)

    private val INSTALLATION_ID = Regex("[A-Za-z0-9_-]{1,64}")

    /** Wurzel der Installationskette nach SPEC-352 und SPEC-354. */
    fun installationRoot(installationId: String): String {
        if (!INSTALLATION_ID.matches(installationId)) throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
        return Sha256.hex("installation:$installationId")
    }

    /** Zeitpunkt nach SPEC-268 (`LOG_TIMESTAMP_FORMAT`): UTC mit genau drei Stellen Millisekunden, abgeschnitten. */
    fun timestamp(at: Instant): String = TIMESTAMP.format(at.truncatedTo(ChronoUnit.MILLIS))

    /** Inhalt eines Ereignisses einschließlich `previousHash`, den die Kette mit SHA-256 versiegelt. */
    fun eventContent(draft: AuditEventDraft, previousHash: String): Map<String, Any> = buildMap {
        requireSupported(draft)
        draft.tenantId?.let { put("tenantId", it.value) }
        draft.installationId?.let { put("installationId", it) }
        put("auditId", draft.auditId.toString())
        put("action", draft.action)
        put("occurredAt", timestamp(draft.occurredAt))
        put("correlationId", draft.correlationId)
        put("outcome", draft.outcome)
        put("previousHash", previousHash)
        putAll(installationPayload(draft))
    }

    /** Die Felder in der Installations-Payload ergänzen die einzeln gespeicherten Felder des Ereignisses. */
    fun installationPayload(draft: AuditEventDraft): Map<String, Any> = buildMap {
        put("actor", mapOf("issuer" to draft.actor.issuer, "principalId" to draft.actor.principalId))
        put("objectRef", objectRef(draft.objectRef))
        draft.reasonCode?.let { put("reasonCode", it) }
        draft.rulePackageId?.let {
            put("rulePackageId", it)
            put("rulePackageVersion", requireNotNull(draft.rulePackageVersion))
        }
        draft.governance?.let { put("governance", governance(it)) }
        draft.drift?.let { put("drift", drift(it)) }
        draft.policyChange?.let { put("policyChange", policyChange(it)) }
    }

    /** Prüft vor einem neuen Append die Anzahlengenauigkeit und die Unicode-Texte nach RFC 8785 und RFC 7493. */
    fun requireAppendable(draft: AuditEventDraft) {
        requireIJson(eventContent(draft, ""))
        draft.governance?.let {
            it.before?.let(::requireIJson)
            it.after?.let(::requireIJson)
        }
    }

    private fun requireIJson(value: Any?) {
        when (value) {
            is String -> require(value.codePoints().allMatch(::isIJsonCharacter)) { "Audit-Text ist kein I-JSON" }
            is Long -> require(value in -MAX_EXACT_INTEGER..MAX_EXACT_INTEGER) { "Audit-Ganzzahl ist kein I-JSON" }
            is Map<*, *> -> value.forEach { (key, item) ->
                requireIJson(key)
                requireIJson(item)
            }
            is List<*> -> value.forEach(::requireIJson)
            is Int, is Boolean -> Unit
            else -> throw IllegalArgumentException("Audit-Wert ist kein I-JSON")
        }
    }

    private fun isIJsonCharacter(codePoint: Int): Boolean =
        codePoint !in 0xD800..0xDFFF && codePoint !in 0xFDD0..0xFDEF && (codePoint and 0xFFFF) < 0xFFFE

    private const val MAX_EXACT_INTEGER = 9_007_199_254_740_991L

    /** Entwürfe mit diesen Feldgruppen brauchen eine eigene kanonische Kodierung. */
    private fun requireSupported(draft: AuditEventDraft) {
        require(listOf(
            draft.lifecycle, draft.tenantChange, draft.evaluations, draft.decisionId, draft.allowlistChange,
            draft.ruleApproval, draft.archiveChange, draft.messagingChange, draft.chainMaintenance,
            draft.rejectionSummary, draft.confirmation, draft.organisation, draft.zoneChange, draft.principalLink,
            draft.principalOpening, draft.reidentification, draft.pseudonymizationRun, draft.rightsChange,
            draft.referenceRemoval, draft.source, draft.sourceRun, draft.inventory, draft.targetSetting,
            draft.targetChange, draft.bindingChange, draft.accountRelease,
        ).all { it == null }) { "Die Feldgruppe hat in diesem Schreiber keine kanonische Kodierung" }
    }

    private fun objectRef(ref: ObjectRef): Map<String, Any> = buildMap {
        put("kind", ref.kind)
        put("id", ref.id)
        ref.typeId?.let { put("typeId", it) }
        ref.version?.let { put("version", it) }
    }

    private fun policyChange(value: PolicyChange): Map<String, Any> = mapOf(
        "parameter" to value.parameter.name,
        "scope" to value.scope,
        "previousValue" to policyValue(value.previousValue),
        "newValue" to policyValue(value.newValue),
        "justification" to value.justification,
    )

    private fun policyValue(value: PolicyChangeValue): Any = when (value) {
        is PolicyChangeValue.RsaMinBits -> value.value
        is PolicyChangeValue.CertificatePkcs1 -> value.name
        is PolicyChangeValue.RevocationCheck -> value.name
    }

    /** JSON der Spalte `policy_change`; ohne Feldgruppe enthält die Spalte SQL-NULL. */
    fun policyChangeText(value: PolicyChange?): String? = value?.let { CanonicalJson.write(policyChange(it)) }

    fun governance(value: Governance): Map<String, Any> = buildMap {
        put("transition", value.transition)
        putAll(
            present(
                "fromState" to value.fromState, "toState" to value.toState, "identityId" to value.identityId,
                "roleId" to value.roleId, "requestId" to value.requestId, "bundleId" to value.bundleId,
                "assignmentId" to value.assignmentId, "packageId" to value.packageId, "sodRuleId" to value.sodRuleId,
                "campaignId" to value.campaignId, "offerId" to value.offerId, "targetId" to value.targetId,
                "grantId" to value.grantId, "stage" to value.stage,
                "representedIdentityId" to value.representedIdentityId,
                "deputyIdentityId" to value.deputyIdentityId, "deputyshipId" to value.deputyshipId,
                "validFrom" to value.validFrom?.let(::timestamp), "validTo" to value.validTo?.let(::timestamp),
                "endReason" to value.endReason, "failureReason" to value.failureReason,
                "blockCause" to value.blockCause,
                "approver" to value.approver?.let {
                    mapOf("issuer" to it.issuer, "principalId" to it.principalId, "identityId" to it.identityId)
                },
                "before" to value.before?.let(::withoutEmpty)?.takeIf { it.isNotEmpty() },
                "after" to value.after?.let(::withoutEmpty)?.takeIf { it.isNotEmpty() },
            ),
        )
    }

    fun drift(value: Drift): Map<String, Any> = buildMap {
        put("targetId", value.targetId)
        put("finding", value.finding)
        putAll(
            present(
                "count" to value.count, "identityId" to value.identityId, "accountRef" to value.accountRef,
                "found" to value.found, "foundAccountRef" to value.foundAccountRef,
            ),
        )
    }

    /** Text der Spalte `governance`; leer ohne Angabe. */
    fun governanceText(value: Governance?): String? = value?.let { CanonicalJson.write(governance(it)) }

    /** Text der Spalte `drift`; leer ohne Angabe. */
    fun driftText(value: Drift?): String? = value?.let { CanonicalJson.write(drift(it)) }

    /** Liest den Text der Spalte `governance`; ohne Text keine Angabe. */
    fun readGovernance(text: String?): Governance? = text?.let { json ->
        val fields = asObject(JsonReader.read(json))
        Governance(
            transition = requireNotNull(string(fields, "transition")) { "transition fehlt" },
            fromState = string(fields, "fromState"), toState = string(fields, "toState"),
            identityId = string(fields, "identityId"), roleId = string(fields, "roleId"),
            requestId = string(fields, "requestId"), bundleId = string(fields, "bundleId"),
            assignmentId = string(fields, "assignmentId"), packageId = string(fields, "packageId"),
            sodRuleId = string(fields, "sodRuleId"), campaignId = string(fields, "campaignId"),
            offerId = string(fields, "offerId"), targetId = string(fields, "targetId"),
            grantId = string(fields, "grantId"), stage = fields["stage"] as Long?,
            representedIdentityId = string(fields, "representedIdentityId"),
            deputyIdentityId = string(fields, "deputyIdentityId"), deputyshipId = string(fields, "deputyshipId"),
            validFrom = string(fields, "validFrom")?.let(Instant::parse),
            validTo = string(fields, "validTo")?.let(Instant::parse),
            endReason = string(fields, "endReason"), failureReason = string(fields, "failureReason"),
            blockCause = string(fields, "blockCause"),
            approver = fields["approver"]?.let(::asObject)?.let {
                Approver(
                    requireNotNull(string(it, "issuer")), requireNotNull(string(it, "principalId")),
                    requireNotNull(string(it, "identityId")),
                )
            },
            before = fields["before"]?.let(::asObject)?.mapValues { requireNotNull(it.value) },
            after = fields["after"]?.let(::asObject)?.mapValues { requireNotNull(it.value) },
        )
    }

    /** Liest den Text der Spalte `drift`; ohne Text keine Angabe. */
    fun readDrift(text: String?): Drift? = text?.let { json ->
        val fields = asObject(JsonReader.read(json))
        Drift(
            targetId = requireNotNull(string(fields, "targetId")) { "targetId fehlt" },
            finding = requireNotNull(string(fields, "finding")) { "finding fehlt" },
            count = fields["count"] as Long?, identityId = string(fields, "identityId"),
            accountRef = string(fields, "accountRef"), found = fields["found"] as Boolean?,
            foundAccountRef = string(fields, "foundAccountRef"),
        )
    }

    /** Entfernt ein leeres Objekt und eine leere Liste als Wert eines Schlüssels, auf jeder Tiefe (SPEC-123 a) (2)). */
    private fun withoutEmpty(fields: Map<String, Any>): Map<String, Any> =
        fields.mapNotNull { (key, item) -> withoutEmpty(item)?.let { key to it } }.toMap()

    private fun withoutEmpty(value: Any): Any? = when (value) {
        is Map<*, *> -> {
            val fields = value.entries.associate { (key, item) -> key as String to checkNotNull(item) }
            withoutEmpty(fields).takeIf { it.isNotEmpty() }
        }
        is List<*> -> value.map(::element).takeIf { it.isNotEmpty() }
        else -> value
    }

    private fun element(item: Any?): Any = withoutEmpty(checkNotNull(item)) ?: emptyMap<String, Any>()

    private fun present(vararg fields: Pair<String, Any?>): Map<String, Any> =
        fields.mapNotNull { (key, value) -> value?.let { key to it } }.toMap()

    private fun asObject(value: Any?): Map<String, Any?> {
        require(value is Map<*, *>) { "JSON-Objekt erwartet" }
        return value.entries.associate { (key, item) -> (key as String) to item }
    }

    private fun string(fields: Map<String, Any?>, key: String): String? = fields[key] as String?
}
