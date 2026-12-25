package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.Approver
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID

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
    fun installationPayload(draft: AuditEventDraft): Map<String, Any> = payload(draft, forStorage = false)

    /** Die gespeicherte Payload erhält auch leere Werte und exakte Zeitpunkte des Entwurfs. */
    fun storedInstallationPayload(draft: AuditEventDraft): Map<String, Any> = payload(draft, forStorage = true)

    private fun payload(draft: AuditEventDraft, forStorage: Boolean): Map<String, Any> = buildMap {
        put("actor", mapOf("issuer" to draft.actor.issuer, "principalId" to draft.actor.principalId))
        put("objectRef", objectRef(draft.objectRef))
        draft.reasonCode?.let { put("reasonCode", it) }
        draft.rulePackageId?.let {
            put("rulePackageId", it)
            put("rulePackageVersion", requireNotNull(draft.rulePackageVersion))
        }
        draft.governance?.let { put("governance", governanceFields(it, forStorage)) }
        draft.drift?.let { put("drift", drift(it)) }
        draft.policyChange?.let { put("policyChange", policyChange(it)) }
        putAll(supplement(draft, forStorage))
    }

    /** TEXT-Payload der Mandantenzeile. Stammdaten bleiben in ihren eigenen Spalten. */
    fun storedTenantSupplement(draft: AuditEventDraft): String = CanonicalJson.write(supplement(draft, true))

    private fun supplement(draft: AuditEventDraft, stored: Boolean): Map<String, Any> =
        coreAuditSupplement(draft, stored) + identityAuditSupplement(draft, stored) +
            sourceTargetAuditSupplement(draft, stored) + processAuditSupplement(draft)

    data class StoredHeader(
        val tenantId: TenantId?,
        val installationId: String?,
        val auditId: UUID,
        val action: String,
        val occurredAt: Instant,
        val correlationId: String,
        val outcome: String,
    )

    /** Rekonstruiert eine Mandantenzeile mit Stammdaten aus den einzelnen Ereignisspalten. */
    fun readTenantDraft(header: StoredHeader, body: InstallationPayload, text: String): AuditEventDraft =
        readStoredDraft(header, body, readStoredObject(text))

    /** Rekonstruiert eine Installationszeile mit Stammdaten und Ergänzungen aus ihrer Payload. */
    fun readInstallationDraft(header: StoredHeader, text: String): AuditEventDraft {
        val fields = readStoredObject(text)
        require(fields.values.none { it == null }) { "JSON-null ist kein Audit-Feldwert" }
        return readStoredDraft(header, readInstallationPayload(fields), fields - INSTALLATION_STAMMFELDER)
    }

    /** Stammdaten aus der gespeicherten JSON-Payload eines Installationsereignisses. */
    fun readInstallationPayload(text: String): InstallationPayload = readInstallationPayload(readStoredObject(text))

    private fun readInstallationPayload(fields: Map<String, Any?>): InstallationPayload {
        val actor = asObject(fields["actor"])
        val ref = asObject(fields["objectRef"])
        return InstallationPayload(
            actor = Actor(requiredString(actor, "issuer"), requiredString(actor, "principalId")),
            objectRef = ObjectRef(
                requiredString(ref, "kind"), string(ref, "typeId"), requiredString(ref, "id"), ref["version"] as Long?,
            ),
            reasonCode = string(fields, "reasonCode"),
            rulePackageId = string(fields, "rulePackageId"),
            rulePackageVersion = string(fields, "rulePackageVersion"),
            governance = fields["governance"]?.let(::asObject)?.let(::governanceFrom),
            drift = fields["drift"]?.let(::asObject)?.let(::driftFrom),
            policyChange = fields["policyChange"]?.let(::asObject)?.let(::policyChangeFrom),
        )
    }

    data class InstallationPayload(
        val actor: Actor,
        val objectRef: ObjectRef,
        val reasonCode: String?,
        val rulePackageId: String?,
        val rulePackageVersion: String?,
        val governance: Governance?,
        val drift: Drift?,
        val policyChange: PolicyChange?,
    )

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
            is String -> require(isIJsonText(value)) { "Audit-Text ist kein I-JSON" }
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

    /** Ob [text] weder ein einzelnes Surrogat noch ein Nichtzeichen enthält (SPEC-440 Nr. 6 d)). */
    internal fun isIJsonText(text: String): Boolean = text.codePoints().allMatch(::isIJsonCharacter)

    private fun isIJsonCharacter(codePoint: Int): Boolean =
        codePoint !in 0xD800..0xDFFF && codePoint !in 0xFDD0..0xFDEF && (codePoint and 0xFFFF) < 0xFFFE

    /** Höchste ganze Zahl in einem Audit-Ereignis, 2^53 − 1 (SPEC-440 Nr. 6 d)). */
    const val MAX_EXACT_INTEGER = 9_007_199_254_740_991L

    private val INSTALLATION_STAMMFELDER = setOf(
        "actor", "objectRef", "reasonCode", "rulePackageId", "rulePackageVersion", "governance", "drift",
        "policyChange",
    )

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

    /** Kanonischer Inhalt der Governance-Gruppe für die Audit-Versiegelung. */
    fun governance(value: Governance): Map<String, Any> = governanceFields(value, forStorage = false)

    private fun governanceFields(value: Governance, forStorage: Boolean): Map<String, Any> = buildMap {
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
                "validFrom" to value.validFrom?.let { governanceTime(it, forStorage) },
                "validTo" to value.validTo?.let { governanceTime(it, forStorage) },
                "endReason" to value.endReason, "failureReason" to value.failureReason,
                "blockCause" to value.blockCause,
                "approver" to value.approver?.let {
                    mapOf("issuer" to it.issuer, "principalId" to it.principalId, "identityId" to it.identityId)
                },
                "before" to governanceState(value.before, forStorage),
                "after" to governanceState(value.after, forStorage),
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

    private fun governanceState(fields: Map<String, Any>?, forStorage: Boolean): Map<String, Any>? =
        if (forStorage) fields else fields?.let(::withoutEmpty)?.takeIf { it.isNotEmpty() }

    private fun governanceTime(value: Instant, forStorage: Boolean): String =
        if (forStorage && value != value.truncatedTo(ChronoUnit.MILLIS)) value.toString() else timestamp(value)

    /** Kanonischer Inhalt der Governance-Gruppe als JSON-Text. */
    fun governanceText(value: Governance?): String? = value?.let { CanonicalJson.write(governance(it)) }

    /** Gespeicherte Governance-Gruppe erhält leere Werte und exakte Zeitpunkte des Entwurfs. */
    fun storedGovernanceText(value: Governance?): String? =
        value?.let { CanonicalJson.write(governanceFields(it, forStorage = true)) }

    /** Text der Spalte `drift`; leer ohne Angabe. */
    fun driftText(value: Drift?): String? = value?.let { CanonicalJson.write(drift(it)) }

    /** Liest den Text der Spalte `governance`; ohne Text keine Angabe. */
    fun readGovernance(text: String?): Governance? = text?.let(::readStoredObject)?.let(::governanceFrom)

    private fun governanceFrom(fields: Map<String, Any?>): Governance = Governance(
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

    /** Liest den Text der Spalte `drift`; ohne Text keine Angabe. */
    fun readDrift(text: String?): Drift? = text?.let(::readObject)?.let(::driftFrom)

    private fun driftFrom(fields: Map<String, Any?>): Drift = Drift(
        targetId = requireNotNull(string(fields, "targetId")) { "targetId fehlt" },
        finding = requireNotNull(string(fields, "finding")) { "finding fehlt" },
        count = fields["count"] as Long?, identityId = string(fields, "identityId"),
        accountRef = string(fields, "accountRef"), found = fields["found"] as Boolean?,
        foundAccountRef = string(fields, "foundAccountRef"),
    )

    /** Liest die gespeicherte Sicherheitsabweichung mit der zum Parameter gehörenden Werteform. */
    fun readPolicyChange(text: String?): PolicyChange? = text?.let(::readObject)?.let(::policyChangeFrom)

    private fun policyChangeFrom(fields: Map<String, Any?>): PolicyChange {
        val parameter = PolicyChangeParameter.valueOf(requiredString(fields, "parameter"))
        return PolicyChange(
            parameter,
            requiredString(fields, "scope"),
            readPolicyValue(parameter, fields.getValue("previousValue")),
            readPolicyValue(parameter, fields.getValue("newValue")),
            requiredString(fields, "justification"),
        )
    }

    private fun readPolicyValue(parameter: PolicyChangeParameter, value: Any?): PolicyChangeValue = when (parameter) {
        PolicyChangeParameter.TOKEN_RSA_MIN_BITS, PolicyChangeParameter.TRANSPORT_TLS_RSA_MIN_BITS ->
            PolicyChangeValue.RsaMinBits(Math.toIntExact(value as Long))
        PolicyChangeParameter.TRANSPORT_TLS_CERT_PKCS1 -> PolicyChangeValue.CertificatePkcs1.valueOf(value as String)
        PolicyChangeParameter.TRANSPORT_TLS_REVOCATION_CHECK ->
            PolicyChangeValue.RevocationCheck.valueOf(value as String)
    }

    private fun readObject(text: String): Map<String, Any?> = asObject(JsonReader.read(text))

    private fun readStoredObject(text: String): Map<String, Any?> = asObject(JsonReader.readStoredAudit(text))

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

    private fun requiredString(fields: Map<String, Any?>, key: String): String =
        requireNotNull(string(fields, key)) { "Pflichtfeld im Audit-JSON fehlt" }

    private fun string(fields: Map<String, Any?>, key: String): String? = fields[key] as String?
}
