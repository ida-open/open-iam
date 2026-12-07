package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Herkunft einer Änderung aus einem Lauf einer führenden Quelle (SPEC-366 Nr. 3 a)). */
data class AuditSourceChange(val sourceId: UUID, val runId: UUID, val releasedBy: Actor? = null)

enum class AuditSourceRunState { RUNNING, HELD, APPLYING, APPLIED, PROBED, FAILED, EXPIRED, SUPERSEDED }

enum class AuditSourceHoldReasonCode { FIRST_RUN, EMPTY_SOURCE, LOSS_THRESHOLD, CHANGE_THRESHOLD }

/** Anhaltegrund mit den Zahlen aus dem Laufbericht (SPEC-359 Nr. 10 a), SPEC-360 Nr. 4). */
data class AuditSourceHoldReason(
    val reason: AuditSourceHoldReasonCode,
    val affected: Long,
    val base: Long,
    val percent: Int,
    val minimum: Int,
) {
    init {
        require(affected >= 0 && base >= 0 && percent >= 0 && minimum >= 0) {
            "Anhaltegründe tragen nichtnegative Anzahlen und Grenzen"
        }
    }
}

/** Zustand und bekannte Berichtsdaten eines Quellenlaufs (SPEC-366 Nr. 3 b)). */
data class AuditSourceRun(
    val transition: String,
    val state: AuditSourceRunState,
    val holdReasons: List<AuditSourceHoldReason>? = null,
    val counts: Map<String, Long>? = null,
) {
    init {
        require(transition.isNotBlank()) { "sourceRun trägt einen Übergangscode" }
        require(counts.orEmpty().all { (code, count) -> code.isNotBlank() && count >= 0 }) {
            "Die Zählung ordnet Codes nichtnegative Anzahlen zu"
        }
    }
}

/** Binärer Suchwert eines Kontos. Ein- und Ausgabe verwenden getrennte Puffer (SPEC-364 Nr. 5). */
class AuditAccountSearchValue(bytes: ByteArray) {
    private val value: ByteArray

    init {
        require(bytes.size == ACCOUNT_SEARCH_VALUE_BYTES) { "Der Suchwert eines Kontos trägt 32 Bytes" }
        value = bytes.copyOf()
    }

    fun toByteArray(): ByteArray = value.copyOf()

    override fun equals(other: Any?): Boolean = other is AuditAccountSearchValue && value.contentEquals(other.value)

    override fun hashCode(): Int = value.contentHashCode()
}

/** Bestandsaufnahme oder Kontomaßnahme; [accountRef] führt den Suchwert (SPEC-366 Nr. 3 b)). */
data class AuditInventory(
    val transition: String,
    val targetId: String,
    val identityId: UUID? = null,
    val exemptionId: UUID? = null,
    val accountRef: AuditAccountSearchValue? = null,
) {
    init {
        require(transition.isNotBlank()) { "inventory trägt einen Übergangscode" }
    }
}

/** Zieleinstellung der Erstübernahme (SPEC-366 Nr. 3 b)). */
data class AuditTargetSetting(val enabled: Boolean)

/** Freigeschaltetes Feld der Abbildung (SPEC-408 Nr. 9). */
data class AuditReleasedField(val sourceTypeId: String, val field: String)

/** Übergang einer Änderung an Abbildung oder Erstübernahme (SPEC-408 Nr. 9). */
data class AuditTargetChange(
    val transition: String,
    val changeId: UUID? = null,
    val derivationId: UUID? = null,
    val subjectId: UUID? = null,
    val state: String? = null,
    val releasedFields: List<AuditReleasedField>? = null,
) {
    init {
        require(transition.isNotBlank()) { "targetChange trägt einen Übergangscode" }
    }
}

enum class AuditSingleHolderTransition { DECLARED, CHANGED, WITHDRAWN }

/** Erfasste Eindeutigkeitserklärung der Bindung (SPEC-357 Nr. 7, SPEC-366 Nr. 3 b)). */
data class AuditSingleHolderChange(
    val bindingId: String,
    val targetId: String,
    val objectClass: String,
    val change: AuditSingleHolderTransition,
    val justification: String? = null,
) {
    init {
        require(BINDING_ID.matches(bindingId)) { "Die Bindungskennung folgt SPEC-357 Nr. 2" }
        require(objectClass in SINGLE_HOLDER_CLASSES) { "Die Erklärung betrifft User oder entity" }
        require(if (change == AuditSingleHolderTransition.WITHDRAWN) justification == null
            else justification != null && JUSTIFICATION.matches(justification)) {
            "Die abgegebene oder geänderte Erklärung trägt den Verweis, die Rücknahme trägt ihn nicht"
        }
    }
}

/** Übernommene Bindungskennungen und Änderungen der Eindeutigkeitserklärungen (SPEC-357 Nr. 3 und Nr. 7). */
data class AuditBindingChange(
    val added: List<String>,
    val removed: List<String>,
    val changed: List<String>,
    val singleHolder: List<AuditSingleHolderChange> = emptyList(),
) {
    init {
        require(listOf(added, removed, changed).all { group -> group.all(BINDING_ID::matches) }) {
            "Die Bindungskennungen im Audit folgen SPEC-357 Nr. 2"
        }
    }
}

/** Zielkennungen der Kontofreigabe an der Identität (SPEC-483 Nr. 9). */
data class AuditAccountRelease(val targetIds: List<String>)

internal fun AuditEventDraft.checkSourceAndTargetChanges() {
    require(tenantId != null || listOf(
        source, sourceRun, inventory, targetSetting, targetChange, bindingChange, accountRelease,
    ).all { it == null }) { "Quellen- und Zielfelder gehören in die Mandantenkette" }
    source?.let { checkSource(it) }
    sourceRun?.let { checkSourceRun() }
    inventory?.let { checkInventory(it) }
    targetSetting?.let { checkTargetSetting() }
    targetChange?.let { checkTargetChange(it) }
    bindingChange?.let { checkBindingChange() }
    accountRelease?.let { checkAccountRelease(it) }
}

private fun AuditEventDraft.checkSource(change: AuditSourceChange) {
    require(action !in NON_SOURCE_MUTATIONS) { "source bezeichnet eine Änderung aus einem Quellenlauf" }
    require(actor.issuer != "system" || actor.principalId == "source-scheduler") {
        "Eine Änderung aus einem Lauf nennt den anfordernden Principal oder den Zeitgeber"
    }
    require(lifecycle?.sourceId?.let { it == change.sourceId.toString() } != false) {
        "Die Quellenkennungen in source und lifecycle stimmen überein"
    }
    require(organisation?.sourceId?.let { it == change.sourceId } != false) {
        "Die Quellenkennungen in source und organisation stimmen überein"
    }
}

private fun AuditEventDraft.checkSourceRun() {
    require(action == "SOURCE_RUN_CHANGE" && objectRef.kind == "SOURCE_RUN" && objectRef.id.isUuidText()) {
        "sourceRun bezeichnet die Änderung des Quellenlaufs"
    }
    checkOrdinaryOutcome()
}

private fun AuditEventDraft.checkInventory(change: AuditInventory) {
    val kinds = when (action) {
        "INVENTORY_RUN" -> setOf("INVENTORY_RUN")
        "INVENTORY_ACTION" -> setOf("OBJECT", "ACCOUNT_EXEMPTION")
        else -> emptySet()
    }
    require(objectRef.kind in kinds && objectRef.id.isUuidText()) {
        "inventory bezeichnet einen Lauf, eine Identität oder eine Kontoausnahme"
    }
    checkInventoryReference("OBJECT", change.identityId)
    checkInventoryReference("ACCOUNT_EXEMPTION", change.exemptionId)
    checkOrdinaryOutcome()
    if (change.transition == "REPLACED" && outcome == "EXECUTED") checkReplacedAccount(change)
}

private fun AuditEventDraft.checkReplacedAccount(change: AuditInventory) {
    require(action == "INVENTORY_ACTION" && objectRef.kind == "OBJECT") {
        "Das Ablösen eines Kontos bezeichnet dessen Identität"
    }
    require(change.accountRef != null) { "Die Ablösung nennt den Suchwert des bisherigen Kontos" }
    require(actor.issuer != "system") { "Die Ablösung nennt den bestätigenden Principal" }
}

private fun AuditEventDraft.checkInventoryReference(kind: String, id: UUID?) {
    require(objectRef.kind != kind || id == null || objectRef.id == id.toString()) {
        "Die Bestandskennung stimmt mit dem Bezugsobjekt überein"
    }
}

private fun AuditEventDraft.checkTargetSetting() {
    require(action == "TARGET_SETTING_CHANGE" && objectRef.kind == "TARGET_SETTING") {
        "targetSetting gehört zur Einstellung der Erstübernahme am Ziel"
    }
    if (targetChange == null) checkOrdinaryOutcome()
}

private fun AuditEventDraft.checkTargetChange(change: AuditTargetChange) {
    require(TARGET_CHANGE_REFERENCES[action] == objectRef.kind) {
        "targetChange bezeichnet Abbildung oder Zieleinstellung"
    }
    require(action == "MAPPING_CHANGE" || change.releasedFields == null) {
        "Freigeschaltete Felder gehören zur Abbildung"
    }
    require(action != "MAPPING_CHANGE" || outcome == "REJECTED" || objectRef.version != null) {
        "Das ausgeführte Ereignis der Abbildung nennt ihre wirksame Version"
    }
    if (change.transition == "APPROVE" && outcome == "EXECUTED") {
        require(change.derivationId != null) { "Die ausgeführte Freigabe nennt die Kennung der Neuableitung" }
    }
    when (change.transition) {
        "DERIVATION_FAILED" -> {
            require(change.derivationId != null && change.subjectId != null) {
                "Ein Fehleintrag nennt die Neuableitung und das Subjekt des Paars"
            }
            require(outcome == "QUARANTINED") { "Der Fehleintrag wird bei Quarantäne erfasst" }
        }
        "RESUMED" -> require(change.derivationId != null && outcome == "RESUMED") {
            "Die Wiederaufnahme nennt die Kennung der Neuableitung"
        }
        else -> checkOrdinaryOutcome()
    }
}

private fun AuditEventDraft.checkBindingChange() {
    require(action == "OPERATOR_BINDING_CHANGE" && objectRef.kind == "OPERATOR_BINDING" &&
        objectRef.id == tenantId?.value) { "bindingChange bezeichnet die Bindungen des Mandanten" }
    checkOrdinaryOutcome()
}

private fun AuditEventDraft.checkAccountRelease(change: AuditAccountRelease) {
    require(action == "ACCOUNT_RELEASE" && objectRef.kind == "OBJECT" && objectRef.id.isUuidText()) {
        "accountRelease bezeichnet die Identität"
    }
    checkOrdinaryOutcome()
    if (outcome == "EXECUTED") {
        require(change.targetIds.isNotEmpty()) { "Eine ausgeführte Kontofreigabe nennt die freigegebenen Ziele" }
        require(actor.issuer != "system") { "Die ausgeführte Kontofreigabe nennt den bestätigenden Principal" }
    }
}

private fun AuditEventDraft.checkOrdinaryOutcome() {
    require(outcome == "EXECUTED" || outcome == "REJECTED") {
        "Das Ereignis erfasst die ausgeführte oder abgewiesene Aktion"
    }
    requireRejectedReason()
}

private fun AuditEventDraft.requireRejectedReason() {
    require(outcome != "REJECTED" || !reasonCode.isNullOrBlank()) { "Eine Abweisung trägt ihren Fehlercode" }
}

private fun String.isUuidText() = UUID_TEXT.matches(this)

private const val ACCOUNT_SEARCH_VALUE_BYTES = 32

private val BINDING_ID = Regex("[A-Za-z0-9_-]{1,64}")
private val JUSTIFICATION = Regex("[A-Za-z0-9._:/-]{1,128}")
private val SINGLE_HOLDER_CLASSES = setOf("User", "entity")
private val UUID_TEXT = Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}")
private val TARGET_CHANGE_REFERENCES = mapOf("MAPPING_CHANGE" to "MAPPING", "TARGET_SETTING_CHANGE" to "TARGET_SETTING")
private val NON_SOURCE_MUTATIONS = setOf(
    "SOURCE_VALUES_READ", "PSEUDONYM_QUERY", "AUDIT_CHECKPOINT", "AUDIT_RETENTION", "AUDIT_CHAIN_REMOVED",
    "AUDIT_RESTORE",
)
