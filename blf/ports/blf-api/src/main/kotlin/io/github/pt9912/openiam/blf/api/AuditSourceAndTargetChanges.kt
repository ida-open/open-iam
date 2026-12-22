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
        require(counts == null || (counts.keys == SOURCE_REPORT_COUNT_KEYS && counts.values.all { it >= 0 })) {
            "Die Zählung trägt alle Codes des Vollberichts mit nichtnegativen Anzahlen"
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
    sourceRun?.let { checkSourceRun(it) }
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
    require(organisation?.let { it.sourceId == change.sourceId } != false) {
        "Die Quellenkennungen in source und organisation stimmen überein"
    }
}

private fun AuditEventDraft.checkSourceRun(change: AuditSourceRun) {
    require(action == "SOURCE_RUN_CHANGE" && objectRef.kind == "SOURCE_RUN" && objectRef.id.isUuidText()) {
        "sourceRun bezeichnet die Änderung des Quellenlaufs"
    }
    checkOrdinaryOutcome()
    val states = SOURCE_RUN_STATES[change.transition].orEmpty()
    require(states.isNotEmpty()) { "sourceRun bezeichnet einen Übergang nach SPEC-366 Nr. 3 d)" }
    if (outcome == "REJECTED") {
        require(change.holdReasons == null && change.counts == null) {
            "Die Abweisung eines Quellenlaufbefehls nennt keine Berichtszahlen"
        }
        return
    }
    require(change.state in states) { "Der Zustand des Quellenlaufs folgt aus dem ausgeführten Übergang" }
    val held = change.transition == "HOLD"
    require(if (held) !change.holdReasons.isNullOrEmpty() else change.holdReasons == null) {
        "Allein HOLD trägt Anhaltegründe"
    }
    val reportCompleted = held || change.transition == "APPLY" || change.state == AuditSourceRunState.PROBED
    require((change.counts != null) == reportCompleted) {
        "Berichtszähler gehören zu HOLD, APPLY und abgeschlossenem PROBE"
    }
}

private fun AuditEventDraft.checkInventory(change: AuditInventory) {
    val kind = INVENTORY_TRANSITION_REFS[change.transition]
    val expectedAction = if (kind == "INVENTORY_RUN") "INVENTORY_RUN" else "INVENTORY_ACTION"
    require(kind != null && action == expectedAction && objectRef.kind == kind && objectRef.id.isUuidText()) {
        "inventory bezeichnet entsprechend dem Übergang einen Lauf, eine Identität oder eine Kontoausnahme"
    }
    checkOrdinaryOutcome()
    checkInventoryReference("OBJECT", change.identityId)
    checkInventoryReference("ACCOUNT_EXEMPTION", change.exemptionId)
    require(kind != "INVENTORY_RUN" || change.accountRef == null) { "Der Lauf nennt keinen Kontosuchwert" }
    if (change.transition == "REPLACED" && outcome == "EXECUTED") checkReplacedAccount(change)
    checkExemptionActor(change.transition)
}

/** Das Anwenden der Ablage nennt das System, Ausnehmen und Aufheben einen Principal (SPEC-366 Nr. 3 e)). */
private fun AuditEventDraft.checkExemptionActor(transition: String) {
    require(transition !in ARCHIVE_TRANSITIONS || (actor.issuer == "system" && outcome == "EXECUTED")) {
        "Ein Übergang aus der Ablage ist ausgeführt und nennt das System"
    }
    require(transition !in PRINCIPAL_TRANSITIONS || actor.issuer != "system") {
        "Ausnehmen und Aufheben nennen den handelnden Principal"
    }
}

private fun AuditEventDraft.checkReplacedAccount(change: AuditInventory) {
    require(action == "INVENTORY_ACTION" && objectRef.kind == "OBJECT") {
        "Das Ablösen eines Kontos bezeichnet dessen Identität"
    }
    require(change.accountRef != null) { "Die Ablösung nennt den Suchwert des bisherigen Kontos" }
    require(actor.issuer != "system") { "Die Ablösung nennt den bestätigenden Principal" }
}

private fun AuditEventDraft.checkInventoryReference(kind: String, id: UUID?) {
    val mayBeAbsent = objectRef.kind != kind || outcome == "REJECTED"
    require((id == null && mayBeAbsent) || (id != null && objectRef.kind == kind && objectRef.id == id.toString())) {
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
    require(change.transition in TARGET_CHANGE_STATES || change.transition in TARGET_OTHER_TRANSITIONS) {
        "targetChange bezeichnet einen Übergang nach SPEC-408 Nr. 9"
    }
    when (change.transition) {
        "DERIVATION_FAILED", "RESUMED", "RESUME_DERIVATION" -> checkDerivation(change)
        else -> checkTargetSettingTransition(change)
    }
}

private fun AuditEventDraft.checkTargetSettingTransition(change: AuditTargetChange) {
    checkOrdinaryOutcome()
    require(change.subjectId == null) { "Das Subjekt des Paars gehört zur Neuableitung" }
    require(change.transition != "DISABLE" || action == "TARGET_SETTING_CHANGE") {
        "DISABLE betrifft die Erstübernahme"
    }
    if (outcome == "REJECTED") {
        require(change.releasedFields == null && change.derivationId == null) {
            "Die Abweisung einer Zieländerung übernimmt weder freigeschaltete Felder noch eine Neuableitung"
        }
        checkKnownTargetState(change.state, change.changeId, TARGET_CHANGE_RECORD_STATES)
        return
    }
    val newState = TARGET_CHANGE_STATES[change.transition]
    if (newState != null) {
        require(change.changeId != null && change.state == newState) {
            "Die ausgeführte Änderung nennt ihre Kennung und ihren neuen Zustand"
        }
    } else {
        require(change.state == if (change.changeId == null) null else "EXPIRED") {
            "Der entfallene Änderungsdatensatz wird nur bei einem offenen Vorgänger genannt"
        }
    }
    require((change.derivationId != null) == (change.transition == "APPROVE")) {
        "Allein die Freigabe nennt die dabei entstandene Neuableitung"
    }
    val mappingFields = action == "MAPPING_CHANGE" && change.transition in setOf("PROPOSE", "APPROVE")
    require((change.releasedFields != null) == mappingFields) {
        "Vorgelegte oder freigegebene Abbildungen nennen die freigeschalteten Felder"
    }
}

private fun AuditEventDraft.checkDerivation(change: AuditTargetChange) {
    require(change.releasedFields == null && change.changeId == null) {
        "Die Neuableitung trägt ihre eigene Kennung und keine vorgelegte Abbildung"
    }
    val valid = when (change.transition) {
        "DERIVATION_FAILED" -> outcome == "QUARANTINED" && reasonCode == "TARGET_DERIVATION_FAILED" &&
            change.derivationId != null && change.subjectId != null && change.state == "QUARANTINED"
        "RESUMED" -> outcome == "RESUMED" && change.derivationId != null && change.subjectId == null &&
            change.state == "RUNNING"
        else -> outcome == "REJECTED" && !reasonCode.isNullOrBlank() && matchesRejectedPair(change)
    }
    require(valid) { "Die Neuableitung nennt das fachliche Ergebnis und den Zustand des betroffenen Datensatzes" }
}

private fun AuditEventDraft.matchesRejectedPair(change: AuditTargetChange): Boolean {
    if (change.subjectId == null) {
        checkKnownTargetState(change.state, change.derivationId, TARGET_DERIVATION_STATES)
        return true
    }
    return change.derivationId != null && change.state == "QUARANTINED" && reasonCode == "FOUR_EYES_VIOLATION"
}

private fun checkKnownTargetState(state: String?, id: UUID?, validStates: Set<String>) {
    require(state == null || (id != null && state in validStates)) {
        "Ein bekannter Zielzustand ist ein Zustand des bezeichneten Datensatzes"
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

internal fun String.isUuidText() = UUID_TEXT.matches(this)

private const val ACCOUNT_SEARCH_VALUE_BYTES = 32

private val BINDING_ID = Regex("[A-Za-z0-9_-]{1,64}")
private val JUSTIFICATION = Regex("[A-Za-z0-9._:/-]{1,128}")
private val SINGLE_HOLDER_CLASSES = setOf("User", "entity")
private val UUID_TEXT = Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}")
// Die Zähler aus SPEC-359 Nr. 10 b) liegen an der BLF-Grenze ohne Abhängigkeit von open-iam-api vor.
private val SOURCE_REPORT_COUNT_KEYS = setOf(
    "CREATED", "CHANGED", "UNCHANGED", "REJECTED", "MISSING", "EXITED", "EXIT_PENDING",
    "INVALID", "CORRELATION_MISSING", "DUPLICATE", "AMBIGUOUS", "BLOCKED", "IDENTITY_KIND", "OTHER_SOURCE",
    "UNIT_REFERENCE", "MANAGER_REFERENCE", "CONFLICT",
    "LINKED", "HELD_BACK", "DATE_NOT_APPLIED", "STILL_DELIVERED", "EXIT_APPLIED",
)
private val SOURCE_RUN_STATES = mapOf(
    "START" to setOf(AuditSourceRunState.RUNNING),
    "PROBE" to setOf(AuditSourceRunState.RUNNING, AuditSourceRunState.PROBED),
    "HOLD" to setOf(AuditSourceRunState.HELD),
    "RELEASE" to setOf(AuditSourceRunState.APPLYING),
    "APPLY" to setOf(AuditSourceRunState.APPLIED),
    "FAIL" to setOf(AuditSourceRunState.FAILED),
    "EXPIRE" to setOf(AuditSourceRunState.EXPIRED),
    "SUPERSEDE" to setOf(AuditSourceRunState.SUPERSEDED),
)
private val INVENTORY_TRANSITION_REFS = mapOf(
    "REQUEST" to "INVENTORY_RUN", "COMPLETE" to "INVENTORY_RUN",
    "FAIL" to "INVENTORY_RUN", "READ_REPORT" to "INVENTORY_RUN",
    "ASSIGNED" to "OBJECT", "REPLACED" to "OBJECT",
    "EXEMPTED" to "ACCOUNT_EXEMPTION", "LIFTED" to "ACCOUNT_EXEMPTION", "EXPIRED" to "ACCOUNT_EXEMPTION",
    "RESTORED" to "ACCOUNT_EXEMPTION", "SUPPLEMENTED" to "ACCOUNT_EXEMPTION", "END_RESTORED" to "ACCOUNT_EXEMPTION",
)
private val ARCHIVE_TRANSITIONS = setOf("RESTORED", "SUPPLEMENTED", "END_RESTORED")
private val PRINCIPAL_TRANSITIONS = setOf("EXEMPTED", "LIFTED")
private val TARGET_CHANGE_STATES = mapOf("PROPOSE" to "PENDING", "APPROVE" to "APPLIED", "REJECT" to "REJECTED",
    "WITHDRAW" to "WITHDRAWN")
private val TARGET_CHANGE_RECORD_STATES = TARGET_CHANGE_STATES.values.toSet() + "EXPIRED"
private val TARGET_DERIVATION_STATES = setOf("RUNNING", "COMPLETED", "INCOMPLETE", "SUPERSEDED")
private val TARGET_OTHER_TRANSITIONS = setOf("DISABLE", "TARGET_REMOVED", "RESTORE", "DERIVATION_FAILED", "RESUMED",
    "RESUME_DERIVATION")
private val TARGET_CHANGE_REFERENCES = mapOf("MAPPING_CHANGE" to "MAPPING", "TARGET_SETTING_CHANGE" to "TARGET_SETTING")
private val NON_SOURCE_MUTATIONS = setOf(
    "SOURCE_VALUES_READ", "PSEUDONYM_QUERY", "AUDIT_CHECKPOINT", "AUDIT_RETENTION", "AUDIT_CHAIN_REMOVED",
    "AUDIT_RESTORE",
)
