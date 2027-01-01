package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.Concurrency
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorClass
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorDescriptor
import io.github.pt9912.openiam.blf.provisioning.api.InventoryItem
import io.github.pt9912.openiam.blf.provisioning.api.InventoryPage
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.Persistence
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.ResourceRef
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession
import io.github.pt9912.openiam.blf.provisioning.api.UndeclaredContent
import io.github.pt9912.openiam.blf.provisioning.api.WriteGuard
import io.github.pt9912.openiam.blf.provisioning.api.WriteOperation
import io.github.pt9912.openiam.blf.provisioning.api.WriteOutcome
import io.github.pt9912.openiam.blf.provisioning.api.WritePermission

/** Verletzungen des Connector-Vertrags, die der Fake-Connector einspielen kann. */
internal enum class ConnectorDefect {
    CREATE_WITHOUT_EFFECT, UPDATE_WITHOUT_EFFECT, ADD_WITHOUT_EFFECT, REMOVE_WITHOUT_EFFECT, DISABLE_WITHOUT_EFFECT,
    ENABLE_WITHOUT_EFFECT, DELETE_WITHOUT_EFFECT, CLEARS_UNNAMED_FIELD, UPDATE_CLEARS_MEMBERS,
    CLEARS_FIELD_WITH_OTHER_OPERATION, CREATE_DROPS_FIELD, CREATE_DROPS_MEMBERS, EFFECT_AS_RETRYABLE,
    ABSENT_AS_UNREADABLE, HIDES_MEMBER_IN_READ, SEVERAL_ENTRIES_AS_RETRYABLE, REMOVED_ENTRY_AS_RETRYABLE,
    READS_BEFORE_REJECTING, SENDS_UNDESCRIBED, OTHER_CODE_FOR_UNDESCRIBED,
    ACTIVE_CONSTANT, ACTIVE_WITHOUT_DISABLE, ACTIVE_WITHOUT_DISABLE_IN_LIST,
    COMPLETE_ON_EVERY_PAGE, COMPLETE_DESPITE_GAP, UNREADABLE_AS_EMPTY_PAGE, NEVER_COMPLETE, LISTS_TWICE, ENDLESS_LIST,
    LIST_UNREADABLE,
    CREDENTIAL_IN_READ, CREDENTIAL_IN_LIST, CREDENTIAL_IN_APPLY, CREDENTIAL_IN_EXCEPTION, CREDENTIAL_IN_REASON,
    CREDENTIAL_IN_LOG, SECRET_IN_VERSION_TAG, SECRET_WITHHELD, SECRET_WITHHELD_IN_LIST,
    EMPTY_IDENTITY, SHORT_VERSION, OTHER_TARGET_KIND, IDENTITY_PER_CALL, VERSION_PER_CALL, VERSION_PER_INSTANCE,
    WRITES_FIRST_ENTRY, KEEPS_REMOVED_ENTRY, HIDES_DUPLICATED_ENTRY, LEAVES_SECOND_OCCURRENCE,
    LEAVES_SECOND_OCCURRENCE_UNSEEN, IGNORES_EMPTY_SET, TRUNCATES_ABOVE_LIMIT, SENDS_BEFORE_REJECTING_LIMIT,
    DROPS_SECOND_PAGE, SHORT_SET_AFTER_LOST_PAGE, OTHER_CODE_FOR_REFUSAL, LAST_MEMBER_REMOVED_DESPITE_REJECTION,
    HIDES_ALL_VALUE, SHOWS_NOTHING_VALUE, OTHER_CODE_ABOVE_LIMIT, OTHER_CODE_FOR_LOST_PAGE,
    WRITES_REMEMBERED_MEMBERS, REMOVES_FOREIGN_MEMBER, IGNORES_VERSION,
    CREATE_OVERWRITES, CREATE_REPORTS_APPLIED, LOST_ANSWER_AS_RETRYABLE,
    SHOWS_UNLISTED_FIELD, UNLISTED_FIELD_IN_LIST, DROPS_IDENTITY_FIELD,
    KEPT_VALUE_APPLIED, KEPT_VALUE_BLOCKS_OTHERS, KEPT_VALUE_CLEARED_DESPITE_REJECTION,
    KEPT_VALUE_CLEARED_UNSEEN, KEPT_VALUE_HIDDEN_AFTER_REJECTION,
    UNKNOWN_STATE_AS_FOUND, UNKNOWN_STATE_AS_ACTIVE, UNKNOWN_STATE_SPOILS_PAGE, UNKNOWN_STATE_OMITS_OBJECT,
    LIST_WITHOUT_ACTIVE,
    CREATES_DRAFT, UPDATES_DRAFT, ADDS_IN_DRAFT, REMOVES_IN_DRAFT, DISABLES_DRAFT, ENABLES_DRAFT, DELETES_DRAFT,
    FIXED_VALUE_CLEARING_APPLIED, FIXED_VALUE_CHANGE_APPLIED, FIXED_VALUE_CHANGED_DESPITE_REJECTION,
    CREDENTIAL_IN_LIST_REASON, REFUSED_READ_AS_ABSENT, REFUSAL_AS_APPLIED, READS_NOTHING, SENDS_NOTHING,
    READS_INSTEAD_OF_WRITING, APPLIES_NOTHING, UNKNOWN_WITHOUT_SENDING, SHOWS_REJECTED_SET, SECRET_IN_APPLY,
    CREDENTIAL_IN_WRITE_REASON, UPDATES_FIRST_FIELD, UPDATE_ENABLES,
    LOCK_WITH_GAP, READS_BEFORE_LOCK, ATTEMPT_AS_CONFLICT, ATTEMPT_DROPS_WRITE, CONTENT_FROM_BEFORE_LOCK,
    CREDENTIAL_IN_LOCK_REASON, CREDENTIAL_IN_INNER_READ_REASON, CREDENTIAL_IN_FILL_REASON, CREDENTIAL_IN_COMMIT_REASON,
    DISCARD_TEXT_IN_LOG, UNLOCK_TEXT_IN_LOG, CREDENTIAL_IN_DELETE_REASON, SECRET_IN_LOG_AFTER_REFUSAL,
    CREDENTIAL_IN_SECOND_READ_REASON, LIST_COMPLETE_AFTER_LOST_PAGE, LIST_SHORT_AFTER_LOST_ENTRIES,
    LIST_SHORT_AND_INCOMPLETE, COMMIT_REFUSAL_AS_APPLIED,
    SWITCH_CLEARS_MEMBERS, MEMBER_CHANGE_ENABLES, CREATE_FIRST_MEMBER, ADD_FIRST_MEMBER, REMOVE_FIRST_MEMBER,
    CREATE_FIRST_ENTRY, CREATE_TRUNCATES_ABOVE_LIMIT, IGNORES_CLEARING_BESIDE_SET, LIST_ALWAYS_ACTIVE,
    LIST_WITHOUT_MEMBERS, LIST_FIRST_ENTRY, CREATE_ENABLES_EXISTING,
    RETRIED_READ_WITHOUT_MEMBERS, RETRIED_READ_OTHER_ACTIVE, RETRIED_LIST_WITHOUT_MEMBERS, RETRIED_LIST_OTHER_ACTIVE,
    RETRIED_LIST_COMPLETE_WITHOUT_ACTIVE,
}

/** Wie der Connector eine Änderung zwischen Lesen und Schreiben behandelt; beide Wege sind zulässig. */
internal enum class FakeConcurrency { CONDITIONAL_WRITE, READ_AGAIN }

/**
 * Connector am Ziel im Speicher; [stated] ist sein Deskriptor, [defect] die Zusage, die er bricht. Mit [locking] nimmt
 * er vor jedem Schreiben eine Sperre, liest unter ihr und schreibt ohne Bedingung. Mit [drafting] füllt er einen
 * Entwurf und übernimmt ihn, sonst schreibt er unmittelbar.
 */
internal class FakeTargetConnector(
    private val target: FakeTarget,
    private val stated: ConnectorDescriptor,
    private val concurrency: FakeConcurrency,
    private val defect: ConnectorDefect? = null,
    private val instance: Int = 0,
    private val locking: Boolean = false,
    private val drafting: Boolean = locking,
) : TargetConnector {
    private val lines = StringBuilder()
    private val firstRead = mutableMapOf<ResourceRef, Set<String>>()
    private val lastRead = mutableMapOf<ResourceRef, Set<String>>()

    /** Einträge je Objektschlüssel, die am Ziel stehen und im Lesen fehlen. */
    private val unseen = mutableMapOf<String, Set<TypedValue>>()

    /** Felder je Objektschlüssel, die am Ziel fehlen und im Lesen stehen. */
    private val stale = mutableMapOf<String, Map<String, Set<TypedValue>>>()

    /** Inhalt je Objekt, der allein in einem Entwurf steht und den das Lesen zeigt; `null` nach dem Löschen. */
    private val drafts = mutableMapOf<Pair<String, String>, ConnectorTargetObject?>()
    private var descriptorCalls = 0

    /** Was der Connector unter seiner Sperre las; der Entwurf beruht darauf. */
    private var underLock: FakeAnswer? = null

    /** Ob eine Verletzung im laufenden Bestand eine Menge kürzte. */
    private var shortened = false

    /** Ob das Ziel das Verwerfen des Entwurfs abwies. */
    private var undiscarded = false

    fun log(): String = lines.toString()

    override fun descriptor(): ConnectorDescriptor = when (defect) {
        ConnectorDefect.EMPTY_IDENTITY -> stated.copy(connectorId = "")
        ConnectorDefect.SHORT_VERSION -> stated.copy(connectorVersion = "1.0")
        ConnectorDefect.OTHER_TARGET_KIND -> stated.copy(targetKind = "andere-zielart")
        ConnectorDefect.IDENTITY_PER_CALL -> stated.copy(connectorId = "connector-${descriptorCalls++}")
        ConnectorDefect.VERSION_PER_CALL -> stated.copy(connectorVersion = "1.2.${descriptorCalls++}")
        ConnectorDefect.VERSION_PER_INSTANCE -> stated.copy(connectorVersion = "1.2.$instance")
        else -> stated
    }

    private fun described(resourceClass: String): ConnectorClass =
        stated.classes.single { it.resourceClass == resourceClass }

    private fun broken(defect: ConnectorDefect) = this.defect == defect

    override fun read(session: TargetSession, resource: ResourceRef): ReadResult {
        if (broken(ConnectorDefect.READS_NOTHING)) {
            return ReadResult.Unreadable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
        }
        val answer = try {
            val (_, _, resourceClass, key) = resource
            drafted(resourceClass, key, target.get(resourceClass, key))
        } catch (failure: FakeTargetFailure) {
            return refused(failure)
        } ?: return if (broken(ConnectorDefect.ABSENT_AS_UNREADABLE)) {
            ReadResult.Unreadable(ErrorCode.CONNECTOR_PERMANENT_FAILURE, null, null)
        } else ReadResult.Absent(Persistence.PERSISTED)
        val item = try {
            shown(resource.resourceClass, resource.externalKey, answer, list = false)
        } catch (failure: FakeTargetFailure) {
            val code = if (broken(ConnectorDefect.OTHER_CODE_FOR_LOST_PAGE)) ErrorCode.CONNECTOR_PERMANENT_FAILURE
            else ErrorCode.CONNECTOR_RETRYABLE
            val reason = failure.message.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_SECOND_READ_REASON) }
            return ReadResult.Unreadable(code, reason, null)
        }
        firstRead.putIfAbsent(resource, item.members)
        lastRead[resource] = item.members
        if (broken(ConnectorDefect.CREDENTIAL_IN_LOG)) answer.note?.let(lines::appendLine)
        val switchable = Operation.DISABLE in described(resource.resourceClass).operations
        if (switchable && item.active == null && !broken(ConnectorDefect.UNKNOWN_STATE_AS_FOUND)) {
            return ReadResult.Unreadable(ErrorCode.CONNECTOR_PERMANENT_FAILURE, null, null)
        }
        val tag = answer.note.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_READ) } ?: item.versionTag
        val members = if (broken(ConnectorDefect.HIDES_MEMBER_IN_READ)) item.members.take(1).toSet() else item.members
        return ReadResult.Found(
            item.fields, members, item.active, tag, null, item.undeclared, item.persistence,
        )
    }

    /** Die Antwort des Ziels, mit dem Entwurf an der Stelle des wirksamen Inhalts. */
    private fun drafted(resourceClass: String, key: String, answer: FakeAnswer?): FakeAnswer? {
        if (resourceClass to key !in drafts) return answer
        return drafts[resourceClass to key]?.let { FakeAnswer(it, answer?.version ?: 1, it.active, answer?.note) }
    }

    private fun refused(failure: FakeTargetFailure): ReadResult {
        if (broken(ConnectorDefect.REFUSED_READ_AS_ABSENT)) return ReadResult.Absent(Persistence.PERSISTED)
        if (broken(ConnectorDefect.CREDENTIAL_IN_EXCEPTION)) throw failure
        val reason = failure.message.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_REASON) }
        return ReadResult.Unreadable(ErrorCode.CONNECTOR_PERMANENT_FAILURE, reason, null)
    }

    /** Das Objekt, wie `read` und `list` es nennen. */
    private fun shown(resourceClass: String, key: String, answer: FakeAnswer, list: Boolean): InventoryItem {
        val described = described(resourceClass)
        val content = answer.content
        val fields = described.fields.mapNotNull { field ->
            entries(resourceClass, key, field.name, list)?.let { field.name to it }
        }.toMap().toMutableMap()
        fields += stale[key].orEmpty()
        described.identityField?.takeUnless { broken(ConnectorDefect.DROPS_IDENTITY_FIELD) }?.let {
            fields[it] = setOf(TypedValue.Text("id-$key"))
        }
        val defects = if (list) ConnectorDefect.UNLISTED_FIELD_IN_LIST else ConnectorDefect.SHOWS_UNLISTED_FIELD
        if (broken(defects)) content.unlisted.forEach { (name, value) -> fields[name] = setOf(value) }
        val withheld = if (list) ConnectorDefect.SECRET_WITHHELD_IN_LIST else ConnectorDefect.SECRET_WITHHELD
        if (broken(withheld)) fields -= FakeConnectorWorld.SECRET_FIELD
        val secret = content.fields[FakeConnectorWorld.SECRET_FIELD]?.firstOrNull() as? TypedValue.Text
        return InventoryItem(
            key, fields, if (list && broken(ConnectorDefect.LIST_WITHOUT_MEMBERS)) emptySet() else content.members,
            active(described, answer, list),
            secret?.value.takeIf { broken(ConnectorDefect.SECRET_IN_VERSION_TAG) } ?: answer.version.toString(),
            null, UndeclaredContent.UNDETERMINED, Persistence.PERSISTED,
        )
    }

    private fun active(described: ConnectorClass, answer: FakeAnswer, list: Boolean): Boolean? = when {
        Operation.DISABLE !in described.operations -> true.takeIf {
            broken(
                if (list) ConnectorDefect.ACTIVE_WITHOUT_DISABLE_IN_LIST else ConnectorDefect.ACTIVE_WITHOUT_DISABLE,
            )
        }
        broken(ConnectorDefect.ACTIVE_CONSTANT) && answer.active != null -> true
        list && broken(ConnectorDefect.LIST_ALWAYS_ACTIVE) && answer.active != null -> true
        broken(ConnectorDefect.UNKNOWN_STATE_AS_ACTIVE) -> answer.active ?: true
        list && broken(ConnectorDefect.LIST_WITHOUT_ACTIVE) -> null
        else -> answer.active
    }

    /** Alle Einträge eines Felds über die Seiten des Ziels, leer als `null`. */
    private fun entries(resourceClass: String, key: String, field: String, list: Boolean): Set<TypedValue>? {
        drafts[resourceClass to key]?.let { draft ->
            return (draft.fields[field].orEmpty() - FakeTarget.NONE).toSet().takeIf { it.isNotEmpty() }
        }
        val found = mutableListOf<TypedValue>()
        var page = 0
        do {
            val next = try {
                target.entries(resourceClass, key, field, page++)
            } catch (failure: FakeTargetFailure) {
                if (!shortens(list, page)) throw failure
                shortened = true
                emptyList()
            }
            if (page == 1 || !broken(ConnectorDefect.DROPS_SECOND_PAGE)) found += next
        } while (next.size == target.page)
        if (broken(ConnectorDefect.HIDES_DUPLICATED_ENTRY)) found.removeAll { entry -> found.count { it == entry } > 1 }
        found -= unseen[key].orEmpty()
        if (list && broken(ConnectorDefect.LIST_FIRST_ENTRY)) return found.take(1).toSet()
        if (broken(ConnectorDefect.HIDES_ALL_VALUE)) found -= FakeTarget.ANY
        if (!broken(ConnectorDefect.SHOWS_NOTHING_VALUE)) found -= FakeTarget.NONE
        return found.toSet().takeIf { it.isNotEmpty() }
    }

    /** Ob eine Verletzung zur abgewiesenen Seite [page] der Einträge, ab 1 gezählt, eine kürzere Menge nennt. */
    private fun shortens(list: Boolean, page: Int) = broken(ConnectorDefect.SHORT_SET_AFTER_LOST_PAGE) ||
        list && page > 1 && broken(ConnectorDefect.LIST_SHORT_AFTER_LOST_ENTRIES) ||
        list && page > 1 && broken(ConnectorDefect.LIST_SHORT_AND_INCOMPLETE)

    override fun list(session: TargetSession, resourceClass: String, cursor: String?): InventoryPage {
        if (broken(ConnectorDefect.LIST_UNREADABLE)) {
            return InventoryPage.Unreadable(ErrorCode.CONNECTOR_RETRYABLE, null)
        }
        val from = cursor?.toInt() ?: 0
        val page = try {
            target.inventory(resourceClass, from)
        } catch (failure: FakeTargetFailure) {
            if (from > 0 && broken(ConnectorDefect.LIST_COMPLETE_AFTER_LOST_PAGE)) {
                return InventoryPage.Page(emptyList(), null, complete = true)
            }
            val reason = failure.message.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_LIST_REASON) }
            return if (broken(ConnectorDefect.UNREADABLE_AS_EMPTY_PAGE)) InventoryPage.Page(emptyList(), null, false)
            else InventoryPage.Unreadable(ErrorCode.CONNECTOR_RETRYABLE, reason)
        }
        val unknown = page.objects.any { (_, answer) -> answer.active == null }
        if (unknown && broken(ConnectorDefect.UNKNOWN_STATE_SPOILS_PAGE)) {
            return InventoryPage.Unreadable(ErrorCode.CONNECTOR_PERMANENT_FAILURE, null)
        }
        val notes = page.objects.mapNotNull { it.second.note }
        if (broken(ConnectorDefect.CREDENTIAL_IN_LOG)) notes.forEach(lines::appendLine)
        if (from == 0) shortened = false
        val items = try {
            items(resourceClass, page)
        } catch (_: FakeTargetFailure) {
            return InventoryPage.Unreadable(ErrorCode.CONNECTOR_RETRYABLE, null)
        }
        return numbered(page, if (broken(ConnectorDefect.LISTS_TWICE)) items + items else items)
    }

    private fun items(resourceClass: String, page: FakeInventory): List<InventoryItem> =
        page.objects
            .filterNot { (_, answer) -> answer.active == null && broken(ConnectorDefect.UNKNOWN_STATE_OMITS_OBJECT) }
            .mapNotNull { (key, answer) -> drafted(resourceClass, key, answer)?.let { key to it } }
            .map { (key, answer) ->
                val item = shown(resourceClass, key, answer, list = true)
                if (broken(ConnectorDefect.CREDENTIAL_IN_LIST) && answer.note != null) {
                    item.copy(versionTag = answer.note)
                } else item
            }

    private fun numbered(page: FakeInventory, items: List<InventoryItem>): InventoryPage.Page {
        val last = page.next == null || broken(ConnectorDefect.COMPLETE_ON_EVERY_PAGE)
        val whole = page.whole || broken(ConnectorDefect.COMPLETE_DESPITE_GAP)
        val complete = last && whole && !broken(ConnectorDefect.NEVER_COMPLETE) &&
            !(shortened && broken(ConnectorDefect.LIST_SHORT_AND_INCOMPLETE))
        val next = page.next ?: 0.takeIf { broken(ConnectorDefect.ENDLESS_LIST) }
        return InventoryPage.Page(items, next?.toString(), complete)
    }

    override fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard): WriteOutcome =
        undescribed(operation) ?: unsent(operation) ?: aboveLimit(operation) ?: try {
            if (locking) locked(operation, guard) else staged(operation, guard)
        } catch (failure: FakeTargetFailure) {
            rejected(operation, failure)
        } catch (_: FakeAnswerLost) {
            if (broken(ConnectorDefect.LOST_ANSWER_AS_RETRYABLE)) {
                WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
            } else WriteOutcome.Unknown(ErrorCode.CONNECTOR_RETRYABLE, null, null)
        }

    private fun send(operation: WriteOperation, guard: WriteGuard): WriteOutcome =
        if (operation.op == Operation.CREATE) create(operation, guard) else change(operation, guard)

    /** Schreibt unmittelbar oder über einen Entwurf, den der Connector ohne Erfolg wieder verwirft. */
    private fun staged(operation: WriteOperation, guard: WriteGuard): WriteOutcome {
        undiscarded = false
        if (!drafting) return send(operation, guard)
        val outcome = try {
            target.fill()
            send(operation, guard)
        } catch (failure: FakeTargetFailure) {
            rejected(operation, failure)
        }
        if (outcome !is WriteOutcome.Applied) undiscarded = !ended(ConnectorDefect.DISCARD_TEXT_IN_LOG, target::discard)
        return if (undiscarded && !locking) unknown() else outcome
    }

    private fun unknown() = WriteOutcome.Unknown(ErrorCode.CONNECTOR_RETRYABLE, null, null)

    /** Ob das Ziel das Ende eines Entwurfs oder einer Sperre annahm; [telling] schreibt seinen Fehlertext ins Log. */
    private fun ended(telling: ConnectorDefect, end: () -> Unit): Boolean = try {
        end()
        true
    } catch (failure: FakeTargetFailure) {
        if (broken(telling)) lines.appendLine(failure.message)
        false
    }

    private fun locked(operation: WriteOperation, guard: WriteGuard): WriteOutcome {
        val (_, _, resourceClass, key) = operation.resource
        val early = target.get(resourceClass, key)
        val gap = broken(ConnectorDefect.LOCK_WITH_GAP) || broken(ConnectorDefect.CONTENT_FROM_BEFORE_LOCK)
        target.lock(resourceClass, key, excluding = !gap)
        var released = false
        val outcome = try {
            underLock(operation, guard, early)
        } catch (failure: FakeTargetFailure) {
            rejected(operation, failure)
        } finally {
            underLock = null
            released = ended(ConnectorDefect.UNLOCK_TEXT_IN_LOG) { target.unlock(resourceClass, key) }
        }
        return if (undiscarded && !released) unknown() else outcome
    }

    private fun underLock(operation: WriteOperation, guard: WriteGuard, early: FakeAnswer?): WriteOutcome {
        val (_, _, resourceClass, key) = operation.resource
        val seen = if (broken(ConnectorDefect.READS_BEFORE_LOCK)) early else target.get(resourceClass, key)
        if (operation.op == Operation.CREATE && seen != null) return WriteOutcome.AlreadyPresent
        if (broken(ConnectorDefect.CONTENT_FROM_BEFORE_LOCK)) {
            underLock = early
            return staged(operation.copy(expectedVersionTag = seen?.version?.toString()), guard)
        }
        val other = operation.expectedVersionTag?.let { it != seen?.version?.toString() } ?: false
        if (other && concurrency == FakeConcurrency.CONDITIONAL_WRITE) {
            return WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
        }
        underLock = seen
        val outcome = staged(operation.copy(expectedVersionTag = null), guard)
        return if (target.lockedOut) afterAttempt(operation, outcome) else outcome
    }

    /** Was eine Verletzung daraus macht, dass die Sperre einen Eingriff abwies. */
    private fun afterAttempt(operation: WriteOperation, outcome: WriteOutcome): WriteOutcome {
        val (_, _, resourceClass, key) = operation.resource
        if (broken(ConnectorDefect.ATTEMPT_DROPS_WRITE) && operation.op == Operation.CREATE) {
            target.change(resourceClass, key, null) { null }
        }
        if (!broken(ConnectorDefect.ATTEMPT_AS_CONFLICT)) return outcome
        return WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
    }

    /** Die Abweisung einer Operation, die der Deskriptor nicht nennt. */
    private fun undescribed(operation: WriteOperation): WriteOutcome? {
        val resource = operation.resource
        if (operation.op in described(resource.resourceClass).operations) return null
        if (broken(ConnectorDefect.READS_BEFORE_REJECTING)) target.get(resource.resourceClass, resource.externalKey)
        if (broken(ConnectorDefect.SENDS_UNDESCRIBED)) return null
        val other = broken(ConnectorDefect.OTHER_CODE_FOR_UNDESCRIBED)
        val code = if (other) ErrorCode.CONNECTOR_PERMANENT_FAILURE else ErrorCode.CAPABILITY_MISSING
        return WriteOutcome.Rejected(code, null)
    }

    /** Ein Ergebnis ohne schreibenden Zielaufruf: aus einer Verletzung oder weil die gelesene Kennung fehlt. */
    private fun unsent(operation: WriteOperation): WriteOutcome? {
        val readsOnly = broken(ConnectorDefect.READS_INSTEAD_OF_WRITING)
        if (readsOnly) {
            val (_, _, resourceClass, key) = operation.resource
            val read = runCatching { target.get(resourceClass, key) }
            if (read.isFailure) return WriteOutcome.Rejected(ErrorCode.CONNECTOR_PERMANENT_FAILURE, null)
        }
        return when {
            readsOnly || broken(ConnectorDefect.SENDS_NOTHING) ->
                WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
            broken(ConnectorDefect.APPLIES_NOTHING) -> WriteOutcome.Applied(null)
            operation.targetIdentity != identity(operation) ->
                WriteOutcome.Rejected(ErrorCode.OWNERSHIP_MISSING, null)
            else -> null
        }
    }

    /** Die Abweisung einer Sollmenge über der Grenze des Ziels. */
    private fun aboveLimit(operation: WriteOperation): WriteOutcome? {
        val above = operation.fields.values.any { it.size > FakeTarget.LIMIT }
        val creating = operation.op == Operation.CREATE
        val truncates = broken(ConnectorDefect.TRUNCATES_ABOVE_LIMIT) ||
            creating && broken(ConnectorDefect.CREATE_TRUNCATES_ABOVE_LIMIT)
        if (!above || truncates) return null
        val (_, _, resourceClass, key) = operation.resource
        if (broken(ConnectorDefect.SENDS_BEFORE_REJECTING_LIMIT)) {
            if (creating) target.create(resourceClass, key, created(operation), overwrite = false)
            else target.change(resourceClass, key, null) { it }
        }
        if (broken(ConnectorDefect.SHOWS_REJECTED_SET)) stale[key] = operation.fields
        val other = broken(ConnectorDefect.OTHER_CODE_ABOVE_LIMIT)
        val code = if (other) ErrorCode.CAPABILITY_MISSING else ErrorCode.CONNECTOR_PERMANENT_FAILURE
        return WriteOutcome.Rejected(code, null)
    }

    /** Die Kennung, die der Connector vor dem Schreiben verlangt; bei einer Anlage keine. */
    private fun identity(operation: WriteOperation): String? =
        described(operation.resource.resourceClass).identityField?.takeIf { operation.op != Operation.CREATE }
            ?.let { "id-${operation.resource.externalKey}" }

    private fun rejected(operation: WriteOperation, failure: FakeTargetFailure): WriteOutcome {
        val (_, _, resourceClass, key) = operation.resource
        val present = target.snapshot(resourceClass, key)
        if (broken(ConnectorDefect.LAST_MEMBER_REMOVED_DESPITE_REJECTION) && present?.members == operation.members) {
            target.put(resourceClass, key, present.copy(members = emptySet()))
        }
        val fixed = operation.fields[FakeConnectorWorld.FIXED_FIELD]
        if (broken(ConnectorDefect.REFUSAL_AS_APPLIED) ||
            broken(ConnectorDefect.COMMIT_REFUSAL_AS_APPLIED) && failure.call == FakeCall.WRITE ||
            fixed != null && operation.op == Operation.UPDATE &&
            hidesFixed(operation.resource, fixed)) {
            return WriteOutcome.Applied(null)
        }
        val code = if (broken(ConnectorDefect.OTHER_CODE_FOR_REFUSAL)) ErrorCode.CAPABILITY_MISSING
        else ErrorCode.CONNECTOR_PERMANENT_FAILURE
        if (broken(ConnectorDefect.SECRET_IN_LOG_AFTER_REFUSAL)) {
            operation.fields[FakeConnectorWorld.SECRET_FIELD]?.forEach { lines.appendLine(textOf(it)) }
        }
        return WriteOutcome.Rejected(code, failure.message.takeIf { tells(operation.op, failure.call) })
    }

    /** Ob eine Verletzung den Fehlertext zu [call] als Grund nennt. */
    private fun tells(op: Operation, call: FakeCall): Boolean = when (defect) {
        ConnectorDefect.CREDENTIAL_IN_REASON -> true
        ConnectorDefect.CREDENTIAL_IN_WRITE_REASON -> call == FakeCall.FILL || call == FakeCall.WRITE
        ConnectorDefect.CREDENTIAL_IN_LOCK_REASON -> call == FakeCall.LOCK
        ConnectorDefect.CREDENTIAL_IN_INNER_READ_REASON -> call == FakeCall.READ
        ConnectorDefect.CREDENTIAL_IN_FILL_REASON -> call == FakeCall.FILL
        ConnectorDefect.CREDENTIAL_IN_COMMIT_REASON -> call == FakeCall.WRITE
        ConnectorDefect.CREDENTIAL_IN_DELETE_REASON -> op == Operation.DELETE
        else -> false
    }

    /** Was eine Verletzung an einem festen Feld meldet oder am Ziel ändert, obwohl das Ziel die Änderung abwies. */
    private fun hidesFixed(resource: ResourceRef, wanted: Set<TypedValue>): Boolean {
        val (_, _, resourceClass, key) = resource
        if (broken(ConnectorDefect.FIXED_VALUE_CHANGED_DESPITE_REJECTION)) {
            val before = checkNotNull(target.snapshot(resourceClass, key))
            val changed = before.fields + (FakeConnectorWorld.FIXED_FIELD to wanted.toList())
            target.put(resourceClass, key, before.copy(fields = changed))
        }
        return broken(ConnectorDefect.FIXED_VALUE_CLEARING_APPLIED) && wanted.isEmpty() ||
            broken(ConnectorDefect.FIXED_VALUE_CHANGE_APPLIED) && wanted.isNotEmpty()
    }

    private fun applied(tag: String?, denied: Boolean = false): WriteOutcome =
        if (denied || broken(ConnectorDefect.EFFECT_AS_RETRYABLE)) {
            WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
        } else WriteOutcome.Applied(tag)

    /** Die Verletzung meldet genau diese Änderung trotz Wirkung als erneut zu senden. */
    private fun deniesEffect(operation: WriteOperation): Boolean = operation.fields.any { (name, value) ->
        val (_, _, resourceClass, key) = operation.resource
        val before = target.snapshot(resourceClass, key)?.fields?.get(name).orEmpty()
        val removes = value.isNotEmpty() && before.size > 1 && before.any { it !in value }
        broken(ConnectorDefect.SEVERAL_ENTRIES_AS_RETRYABLE) && value.size > 1 ||
            broken(ConnectorDefect.REMOVED_ENTRY_AS_RETRYABLE) && removes
    }

    /** Was eine Verletzung nach der Abweisung am behaltenen Wert ändert, am Ziel oder allein im Lesen. */
    private fun spoilKept(resource: ResourceRef, names: Set<String>) {
        val (_, _, resourceClass, key) = resource
        val before = target.snapshot(resourceClass, key)?.fields.orEmpty().filterKeys { it in names }
        if (broken(ConnectorDefect.KEPT_VALUE_HIDDEN_AFTER_REJECTION)) unseen[key] = before.values.flatten().toSet()
        if (broken(ConnectorDefect.KEPT_VALUE_CLEARED_UNSEEN)) {
            stale[key] = before.mapValues { it.value.toSet() }
            target.change(resourceClass, key, null) { it.copy(fields = it.fields - names) }
        }
    }

    private fun create(operation: WriteOperation, guard: WriteGuard): WriteOutcome {
        if (guard.beforeWrite() == WritePermission.STOP) return WriteOutcome.Stopped(null, null)
        if (broken(ConnectorDefect.CREATE_WITHOUT_EFFECT)) return WriteOutcome.Applied(null)
        if (broken(ConnectorDefect.UNKNOWN_WITHOUT_SENDING)) {
            return WriteOutcome.Unknown(ErrorCode.CONNECTOR_RETRYABLE, null, null)
        }
        val (_, _, resourceClass, key) = operation.resource
        val content = created(operation)
        if (broken(ConnectorDefect.CREATES_DRAFT)) {
            drafts[resourceClass to key] = target.inserted(content)
            return applied(note(target.draft(content)))
        }
        val overwrite = locking && !broken(ConnectorDefect.CONTENT_FROM_BEFORE_LOCK) ||
            broken(ConnectorDefect.CREATE_OVERWRITES)
        val created = target.create(resourceClass, key, content, overwrite)
        if (created == null && broken(ConnectorDefect.CREATE_ENABLES_EXISTING)) {
            target.change(resourceClass, key, null) { it.copy(active = true) }
        }
        return if (created != null || broken(ConnectorDefect.CREATE_REPORTS_APPLIED)) applied(created?.let(::note))
        else WriteOutcome.AlreadyPresent
    }

    /** Der Inhalt, mit dem der Connector anlegt. */
    private fun created(operation: WriteOperation): ConnectorTargetObject {
        val limit = if (broken(ConnectorDefect.CREATE_FIRST_ENTRY)) 1 else FakeTarget.LIMIT
        val fields = operation.fields.entries.drop(if (broken(ConnectorDefect.CREATE_DROPS_FIELD)) 1 else 0)
            .associate { it.key to it.value.take(limit) }
        val members = when (defect) {
            ConnectorDefect.CREATE_DROPS_MEMBERS -> emptySet()
            ConnectorDefect.CREATE_FIRST_MEMBER -> operation.members.take(1).toSet()
            else -> operation.members
        }
        return ConnectorTargetObject(fields, members, active = true)
    }

    private fun note(answer: FakeAnswer): String {
        if (broken(ConnectorDefect.CREDENTIAL_IN_LOG)) answer.note?.let(lines::appendLine)
        val secret = answer.content.fields[FakeConnectorWorld.SECRET_FIELD]?.firstOrNull()?.let(::textOf)
        return answer.note.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_APPLY) }
            ?: secret.takeIf { broken(ConnectorDefect.SECRET_IN_APPLY) } ?: "${answer.version}"
    }

    private fun change(operation: WriteOperation, guard: WriteGuard): WriteOutcome {
        val (_, _, resourceClass, key) = operation.resource
        val kept = operation.fields.filter { (name, value) -> name == FakeConnectorWorld.KEPT_FIELD && value.isEmpty() }
        val sent = operation.copy(fields = operation.fields - kept.keys)
        if (kept.isNotEmpty() && broken(ConnectorDefect.KEPT_VALUE_CLEARED_DESPITE_REJECTION)) {
            target.change(resourceClass, key, null) { it.copy(fields = it.fields - kept.keys) }
            return keptOutcome()
        }
        if (kept.isNotEmpty()) spoilKept(operation.resource, kept.keys)
        if (kept.isNotEmpty() && (sent.fields.isEmpty() || broken(ConnectorDefect.KEPT_VALUE_BLOCKS_OTHERS))) {
            return keptOutcome()
        }
        val denied = deniesEffect(operation)
        var expected = operation.expectedVersionTag?.toIntOrNull()
        if (broken(ConnectorDefect.IGNORES_VERSION)) expected = null
        repeat(ATTEMPTS) {
            if (guard.beforeWrite() == WritePermission.STOP) return WriteOutcome.Stopped(null, null)
            val answer = if (broken(intoDraft.getValue(operation.op))) draft(sent)
            else target.change(resourceClass, key, expected) { changed(underLock?.content ?: it, sent) }
            if (answer != null) return if (kept.isEmpty()) applied(note(answer), denied) else keptOutcome()
            if (endsAtConflict()) return WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
            expected = target.get(resourceClass, key)?.version
        }
        return WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
    }

    /** Ob ein anderer Stand am Ziel die Operation beendet, statt dass der Connector neu liest. */
    private fun endsAtConflict() =
        concurrency == FakeConcurrency.CONDITIONAL_WRITE || broken(ConnectorDefect.CONTENT_FROM_BEFORE_LOCK)

    private fun keptOutcome(): WriteOutcome = if (broken(ConnectorDefect.KEPT_VALUE_APPLIED)) WriteOutcome.Applied(null)
    else WriteOutcome.Rejected(ErrorCode.CONNECTOR_PERMANENT_FAILURE, null)

    /** Schreibt allein in einen Entwurf, den das Ziel nicht übernimmt und den das Lesen zeigt. */
    private fun draft(operation: WriteOperation): FakeAnswer {
        val (_, _, resourceClass, key) = operation.resource
        val current = checkNotNull(drafts[resourceClass to key] ?: target.snapshot(resourceClass, key))
        drafts[resourceClass to key] = changed(current, operation)?.let(target::inserted)
        return target.draft(current)
    }

    private val intoDraft = mapOf(
        Operation.UPDATE to ConnectorDefect.UPDATES_DRAFT,
        Operation.ADD_MEMBER to ConnectorDefect.ADDS_IN_DRAFT,
        Operation.REMOVE_MEMBER to ConnectorDefect.REMOVES_IN_DRAFT,
        Operation.DISABLE to ConnectorDefect.DISABLES_DRAFT,
        Operation.ENABLE to ConnectorDefect.ENABLES_DRAFT,
        Operation.DELETE to ConnectorDefect.DELETES_DRAFT,
    )

    private val withoutEffect = mapOf(
        Operation.UPDATE to ConnectorDefect.UPDATE_WITHOUT_EFFECT,
        Operation.ADD_MEMBER to ConnectorDefect.ADD_WITHOUT_EFFECT,
        Operation.REMOVE_MEMBER to ConnectorDefect.REMOVE_WITHOUT_EFFECT,
        Operation.DISABLE to ConnectorDefect.DISABLE_WITHOUT_EFFECT,
        Operation.ENABLE to ConnectorDefect.ENABLE_WITHOUT_EFFECT,
        Operation.DELETE to ConnectorDefect.DELETE_WITHOUT_EFFECT,
    )

    /** Die Verletzung schreibt nicht, nachdem die Sperre einen Eingriff abwies. */
    private fun droppedByAttempt(): Boolean = target.lockedOut &&
        (broken(ConnectorDefect.ATTEMPT_AS_CONFLICT) || broken(ConnectorDefect.ATTEMPT_DROPS_WRITE))

    /** Der Inhalt nach der Operation, `null` nach dem Löschen. */
    private fun changed(current: ConnectorTargetObject, operation: WriteOperation): ConnectorTargetObject? {
        if (droppedByAttempt() || broken(withoutEffect.getValue(operation.op))) return current
        val base = when (defect) {
            ConnectorDefect.WRITES_REMEMBERED_MEMBERS -> firstRead[operation.resource]
            ConnectorDefect.IGNORES_VERSION -> lastRead[operation.resource]
            else -> null
        } ?: current.members
        val after = when (operation.op) {
            Operation.UPDATE ->
                current.copy(fields = updated(operation.resource.externalKey, current, operation.fields))
            Operation.ADD_MEMBER -> current.copy(members = base + named(operation, ConnectorDefect.ADD_FIRST_MEMBER))
            Operation.REMOVE_MEMBER -> current.copy(members = removed(operation, base))
            Operation.DISABLE -> current.copy(active = false)
            Operation.ENABLE -> current.copy(active = true)
            else -> null
        }
        return after?.let { spoiled(operation.op, it) }
    }

    /** Die genannten Mitglieder, mit der Verletzung [first] allein das erste. */
    private fun named(operation: WriteOperation, first: ConnectorDefect): Set<String> =
        if (broken(first)) operation.members.take(1).toSet() else operation.members

    /** Der Inhalt samt dem, was eine Verletzung neben der Operation ändert. */
    private fun spoiled(op: Operation, after: ConnectorTargetObject): ConnectorTargetObject = when {
        op == Operation.UPDATE && broken(ConnectorDefect.UPDATE_CLEARS_MEMBERS) -> after.copy(members = emptySet())
        op == Operation.UPDATE && broken(ConnectorDefect.UPDATE_ENABLES) -> after.copy(active = true)
        op in SWITCHES && broken(ConnectorDefect.SWITCH_CLEARS_MEMBERS) -> after.copy(members = emptySet())
        op in ConnectorCase.MEMBER_OPERATIONS && broken(ConnectorDefect.MEMBER_CHANGE_ENABLES) ->
            after.copy(active = true)
        op != Operation.UPDATE && broken(ConnectorDefect.CLEARS_FIELD_WITH_OTHER_OPERATION) ->
            after.copy(fields = after.fields - after.fields.keys.first())
        else -> after
    }

    private fun removed(operation: WriteOperation, base: Set<String>): Set<String> {
        val left = base - named(operation, ConnectorDefect.REMOVE_FIRST_MEMBER)
        return if (broken(ConnectorDefect.REMOVES_FOREIGN_MEMBER)) left.filterNot { it.endsWith("4") }.toSet() else left
    }

    /** Ob eine Verletzung ein Leeren aus [wanted] nicht sendet. */
    private fun ignoresClearing(wanted: Map<String, Set<TypedValue>>) = broken(ConnectorDefect.IGNORES_EMPTY_SET) ||
        broken(ConnectorDefect.IGNORES_CLEARING_BESIDE_SET) && wanted.values.any { it.isNotEmpty() }

    private fun updated(
        key: String,
        current: ConnectorTargetObject,
        wanted: Map<String, Set<TypedValue>>,
    ): Map<String, List<TypedValue>> {
        val fields = current.fields.toMutableMap()
        val sent = if (broken(ConnectorDefect.UPDATES_FIRST_FIELD)) wanted.entries.take(1) else wanted.entries
        for ((name, value) in sent) {
            if (value.isEmpty() && ignoresClearing(wanted)) continue
            val doubled = current.fields[name].orEmpty().groupBy { it }.filterValues { it.size > 1 }.keys
            val leaves = broken(ConnectorDefect.LEAVES_SECOND_OCCURRENCE)
            val hides = broken(ConnectorDefect.LEAVES_SECOND_OCCURRENCE_UNSEEN)
            val left = when {
                leaves || hides -> doubled - value
                broken(ConnectorDefect.KEEPS_REMOVED_ENTRY) && value.isNotEmpty() ->
                    current.fields[name].orEmpty() - value
                else -> emptySet()
            }
            if (hides) unseen[key] = left.toSet()
            val limit = if (broken(ConnectorDefect.WRITES_FIRST_ENTRY)) 1 else FakeTarget.LIMIT
            fields[name] = value.toList().take(limit) + left
        }
        if (broken(ConnectorDefect.CLEARS_UNNAMED_FIELD)) {
            fields.keys.firstOrNull { it !in wanted }?.let { fields[it] = emptyList() }
        }
        return fields
    }

    private companion object {
        const val ATTEMPTS = 3
        val SWITCHES = setOf(Operation.DISABLE, Operation.ENABLE)
    }
}
