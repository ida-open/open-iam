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
    ENABLE_WITHOUT_EFFECT, DELETE_WITHOUT_EFFECT, CLEARS_UNNAMED_FIELD,
    READS_BEFORE_REJECTING, SENDS_UNDESCRIBED, OTHER_CODE_FOR_UNDESCRIBED,
    ACTIVE_CONSTANT, ACTIVE_WITHOUT_DISABLE,
    COMPLETE_ON_EVERY_PAGE, COMPLETE_DESPITE_GAP, UNREADABLE_AS_EMPTY_PAGE,
    CREDENTIAL_IN_READ, CREDENTIAL_IN_LIST, CREDENTIAL_IN_APPLY, CREDENTIAL_IN_EXCEPTION, CREDENTIAL_IN_REASON,
    CREDENTIAL_IN_LOG, SECRET_IN_VERSION_TAG, SECRET_WITHHELD,
    EMPTY_IDENTITY, SHORT_VERSION, OTHER_TARGET_KIND, IDENTITY_PER_CALL, VERSION_PER_INSTANCE,
    LEAVES_SECOND_OCCURRENCE, IGNORES_EMPTY_SET, TRUNCATES_ABOVE_LIMIT, SHORT_SET_AFTER_LOST_PAGE,
    HIDES_ALL_VALUE, SHOWS_NOTHING_VALUE, OTHER_CODE_ABOVE_LIMIT, OTHER_CODE_FOR_LOST_PAGE,
    WRITES_REMEMBERED_MEMBERS, REMOVES_FOREIGN_MEMBER, IGNORES_VERSION,
    CREATE_OVERWRITES, CREATE_REPORTS_APPLIED, LOST_ANSWER_AS_RETRYABLE,
    SHOWS_UNLISTED_FIELD, UNLISTED_FIELD_IN_LIST, DROPS_IDENTITY_FIELD,
    KEPT_VALUE_APPLIED, KEPT_VALUE_BLOCKS_OTHERS,
    UNKNOWN_STATE_AS_FOUND, UNKNOWN_STATE_AS_ACTIVE, UNKNOWN_STATE_SPOILS_PAGE, UNKNOWN_STATE_OMITS_OBJECT,
}

/** Wie der Connector eine Änderung zwischen Lesen und Schreiben behandelt; beide Wege sind zulässig. */
internal enum class FakeConcurrency { CONDITIONAL_WRITE, READ_AGAIN }

/** Connector am Ziel im Speicher; [stated] ist sein Deskriptor, [defect] die Zusage, die er bricht. */
internal class FakeTargetConnector(
    private val target: FakeTarget,
    private val stated: ConnectorDescriptor,
    private val concurrency: FakeConcurrency,
    private val defect: ConnectorDefect? = null,
    private val instance: Int = 0,
) : TargetConnector {
    private val lines = StringBuilder()
    private val firstRead = mutableMapOf<ResourceRef, Set<String>>()
    private val lastRead = mutableMapOf<ResourceRef, Set<String>>()
    private var descriptorCalls = 0

    fun log(): String = lines.toString()

    override fun descriptor(): ConnectorDescriptor = when (defect) {
        ConnectorDefect.EMPTY_IDENTITY -> stated.copy(connectorId = "")
        ConnectorDefect.SHORT_VERSION -> stated.copy(connectorVersion = "1.0")
        ConnectorDefect.OTHER_TARGET_KIND -> stated.copy(targetKind = "andere-zielart")
        ConnectorDefect.IDENTITY_PER_CALL -> stated.copy(connectorId = "connector-${descriptorCalls++}")
        ConnectorDefect.VERSION_PER_INSTANCE -> stated.copy(connectorVersion = "1.2.$instance")
        else -> stated
    }

    private fun described(resourceClass: String): ConnectorClass =
        stated.classes.single { it.resourceClass == resourceClass }

    private fun broken(defect: ConnectorDefect) = this.defect == defect

    override fun read(session: TargetSession, resource: ResourceRef): ReadResult {
        val answer = try {
            target.get(resource.resourceClass, resource.externalKey)
        } catch (failure: FakeTargetFailure) {
            return refused(failure)
        } ?: return ReadResult.Absent(Persistence.PERSISTED)
        val item = try {
            shown(resource.resourceClass, resource.externalKey, answer, list = false)
        } catch (_: FakeTargetFailure) {
            val code = if (broken(ConnectorDefect.OTHER_CODE_FOR_LOST_PAGE)) ErrorCode.CONNECTOR_PERMANENT_FAILURE
            else ErrorCode.CONNECTOR_RETRYABLE
            return ReadResult.Unreadable(code, null, null)
        }
        firstRead.putIfAbsent(resource, item.members)
        lastRead[resource] = item.members
        if (broken(ConnectorDefect.CREDENTIAL_IN_LOG)) answer.note?.let(lines::appendLine)
        val switchable = Operation.DISABLE in described(resource.resourceClass).operations
        if (switchable && item.active == null && !broken(ConnectorDefect.UNKNOWN_STATE_AS_FOUND)) {
            return ReadResult.Unreadable(ErrorCode.CONNECTOR_PERMANENT_FAILURE, null, null)
        }
        val tag = answer.note.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_READ) } ?: item.versionTag
        return ReadResult.Found(
            item.fields, item.members, item.active, tag, null, item.undeclared, item.persistence,
        )
    }

    private fun refused(failure: FakeTargetFailure): ReadResult {
        if (broken(ConnectorDefect.CREDENTIAL_IN_EXCEPTION)) throw failure
        val reason = failure.message.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_REASON) }
        return ReadResult.Unreadable(ErrorCode.CONNECTOR_PERMANENT_FAILURE, reason, null)
    }

    /** Das Objekt, wie `read` und `list` es nennen. */
    private fun shown(resourceClass: String, key: String, answer: FakeAnswer, list: Boolean): InventoryItem {
        val described = described(resourceClass)
        val content = answer.content
        val fields = described.fields.mapNotNull { field ->
            entries(resourceClass, key, field.name)?.let { field.name to it }
        }.toMap().toMutableMap()
        described.identityField?.takeUnless { broken(ConnectorDefect.DROPS_IDENTITY_FIELD) }?.let {
            fields[it] = setOf(TypedValue.Text("id-$key"))
        }
        val defects = if (list) ConnectorDefect.UNLISTED_FIELD_IN_LIST else ConnectorDefect.SHOWS_UNLISTED_FIELD
        if (broken(defects)) content.unlisted.forEach { (name, value) -> fields[name] = setOf(value) }
        if (broken(ConnectorDefect.SECRET_WITHHELD)) fields -= FakeConnectorWorld.SECRET_FIELD
        val secret = content.fields[FakeConnectorWorld.SECRET_FIELD]?.firstOrNull() as? TypedValue.Text
        return InventoryItem(
            key, fields, content.members, active(described, answer),
            secret?.value.takeIf { broken(ConnectorDefect.SECRET_IN_VERSION_TAG) } ?: answer.version.toString(),
            null, UndeclaredContent.UNDETERMINED, Persistence.PERSISTED,
        )
    }

    private fun active(described: ConnectorClass, answer: FakeAnswer): Boolean? = when {
        Operation.DISABLE !in described.operations -> true.takeIf { broken(ConnectorDefect.ACTIVE_WITHOUT_DISABLE) }
        broken(ConnectorDefect.ACTIVE_CONSTANT) && answer.active != null -> true
        broken(ConnectorDefect.UNKNOWN_STATE_AS_ACTIVE) -> answer.active ?: true
        else -> answer.active
    }

    /** Alle Einträge eines Felds über die Seiten des Ziels, leer als `null`. */
    private fun entries(resourceClass: String, key: String, field: String): Set<TypedValue>? {
        val found = mutableListOf<TypedValue>()
        var page = 0
        do {
            val next = try {
                target.entries(resourceClass, key, field, page++)
            } catch (failure: FakeTargetFailure) {
                if (broken(ConnectorDefect.SHORT_SET_AFTER_LOST_PAGE)) emptyList() else throw failure
            }
            found += next
        } while (next.size == FakeTarget.PAGE)
        if (broken(ConnectorDefect.HIDES_ALL_VALUE)) found -= FakeTarget.ANY
        if (!broken(ConnectorDefect.SHOWS_NOTHING_VALUE)) found -= FakeTarget.NONE
        return found.toSet().takeIf { it.isNotEmpty() }
    }

    override fun list(session: TargetSession, resourceClass: String, cursor: String?): InventoryPage {
        val from = cursor?.toInt() ?: 0
        val page = try {
            target.inventory(resourceClass, from)
        } catch (_: FakeTargetFailure) {
            return if (broken(ConnectorDefect.UNREADABLE_AS_EMPTY_PAGE)) InventoryPage.Page(emptyList(), null, false)
            else InventoryPage.Unreadable(ErrorCode.CONNECTOR_RETRYABLE, null)
        }
        val unknown = page.objects.any { (_, answer) -> answer.active == null }
        if (unknown && broken(ConnectorDefect.UNKNOWN_STATE_SPOILS_PAGE)) {
            return InventoryPage.Unreadable(ErrorCode.CONNECTOR_PERMANENT_FAILURE, null)
        }
        val items = page.objects
            .filterNot { (_, answer) -> answer.active == null && broken(ConnectorDefect.UNKNOWN_STATE_OMITS_OBJECT) }
            .map { (key, answer) ->
                val item = shown(resourceClass, key, answer, list = true)
                if (broken(ConnectorDefect.CREDENTIAL_IN_LIST) && answer.note != null) {
                    item.copy(versionTag = answer.note)
                } else item
            }
        val last = page.next == null || broken(ConnectorDefect.COMPLETE_ON_EVERY_PAGE)
        val whole = page.whole || broken(ConnectorDefect.COMPLETE_DESPITE_GAP)
        return InventoryPage.Page(items, page.next?.toString(), last && whole)
    }

    override fun apply(session: TargetSession, operation: WriteOperation, guard: WriteGuard): WriteOutcome {
        val resource = operation.resource
        if (operation.op !in described(resource.resourceClass).operations) {
            if (broken(ConnectorDefect.READS_BEFORE_REJECTING)) target.get(resource.resourceClass, resource.externalKey)
            if (!broken(ConnectorDefect.SENDS_UNDESCRIBED)) {
                val other = broken(ConnectorDefect.OTHER_CODE_FOR_UNDESCRIBED)
                val code = if (other) ErrorCode.CONNECTOR_PERMANENT_FAILURE else ErrorCode.CAPABILITY_MISSING
                return WriteOutcome.Rejected(code, null)
            }
        }
        val above = operation.fields.values.any { it.size > FakeTarget.LIMIT }
        if (above && !broken(ConnectorDefect.TRUNCATES_ABOVE_LIMIT)) {
            val other = broken(ConnectorDefect.OTHER_CODE_ABOVE_LIMIT)
            val code = if (other) ErrorCode.CAPABILITY_MISSING else ErrorCode.CONNECTOR_PERMANENT_FAILURE
            return WriteOutcome.Rejected(code, null)
        }
        return try {
            if (operation.op == Operation.CREATE) create(operation, guard) else change(operation, guard)
        } catch (failure: FakeTargetFailure) {
            val reason = failure.message.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_REASON) }
            WriteOutcome.Rejected(ErrorCode.CONNECTOR_PERMANENT_FAILURE, reason)
        } catch (_: FakeAnswerLost) {
            if (broken(ConnectorDefect.LOST_ANSWER_AS_RETRYABLE)) {
                WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
            } else WriteOutcome.Unknown(ErrorCode.CONNECTOR_RETRYABLE, null, null)
        }
    }

    private fun create(operation: WriteOperation, guard: WriteGuard): WriteOutcome {
        if (guard.beforeWrite() == WritePermission.STOP) return WriteOutcome.Stopped(null, null)
        if (broken(ConnectorDefect.CREATE_WITHOUT_EFFECT)) return WriteOutcome.Applied(null)
        val (_, _, resourceClass, key) = operation.resource
        val content = ConnectorTargetObject(
            operation.fields.mapValues { it.value.toList() }, operation.members, active = true,
        )
        val created = target.create(resourceClass, key, content, broken(ConnectorDefect.CREATE_OVERWRITES))
        return if (created || broken(ConnectorDefect.CREATE_REPORTS_APPLIED)) WriteOutcome.Applied(null)
        else WriteOutcome.AlreadyPresent
    }

    private fun change(operation: WriteOperation, guard: WriteGuard): WriteOutcome {
        val (_, _, resourceClass, key) = operation.resource
        val kept = operation.fields.filter { (name, value) -> name == FakeConnectorWorld.KEPT_FIELD && value.isEmpty() }
        val sent = operation.copy(fields = operation.fields - kept.keys)
        if (kept.isNotEmpty() && (sent.fields.isEmpty() || broken(ConnectorDefect.KEPT_VALUE_BLOCKS_OTHERS))) {
            return keptOutcome()
        }
        var expected = operation.expectedVersionTag?.toIntOrNull()
        if (broken(ConnectorDefect.IGNORES_VERSION)) expected = null
        repeat(ATTEMPTS) {
            if (guard.beforeWrite() == WritePermission.STOP) return WriteOutcome.Stopped(null, null)
            val answer = target.change(resourceClass, key, expected) { changed(it, sent) }
            if (answer != null) {
                val tag = answer.note.takeIf { broken(ConnectorDefect.CREDENTIAL_IN_APPLY) } ?: "${answer.version}"
                return if (kept.isEmpty()) WriteOutcome.Applied(tag) else keptOutcome()
            }
            if (concurrency == FakeConcurrency.CONDITIONAL_WRITE) {
                return WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
            }
            expected = target.get(resourceClass, key)?.version
        }
        return WriteOutcome.Retryable(ErrorCode.CONNECTOR_RETRYABLE, null, null)
    }

    private fun keptOutcome(): WriteOutcome = if (broken(ConnectorDefect.KEPT_VALUE_APPLIED)) WriteOutcome.Applied(null)
    else WriteOutcome.Rejected(ErrorCode.CONNECTOR_PERMANENT_FAILURE, null)

    private val withoutEffect = mapOf(
        Operation.UPDATE to ConnectorDefect.UPDATE_WITHOUT_EFFECT,
        Operation.ADD_MEMBER to ConnectorDefect.ADD_WITHOUT_EFFECT,
        Operation.REMOVE_MEMBER to ConnectorDefect.REMOVE_WITHOUT_EFFECT,
        Operation.DISABLE to ConnectorDefect.DISABLE_WITHOUT_EFFECT,
        Operation.ENABLE to ConnectorDefect.ENABLE_WITHOUT_EFFECT,
        Operation.DELETE to ConnectorDefect.DELETE_WITHOUT_EFFECT,
    )

    /** Der Inhalt nach der Operation, `null` nach dem Löschen. */
    private fun changed(current: ConnectorTargetObject, operation: WriteOperation): ConnectorTargetObject? {
        if (broken(withoutEffect.getValue(operation.op))) return current
        val base = when (defect) {
            ConnectorDefect.WRITES_REMEMBERED_MEMBERS -> firstRead[operation.resource]
            ConnectorDefect.IGNORES_VERSION -> lastRead[operation.resource]
            else -> null
        } ?: current.members
        return when (operation.op) {
            Operation.UPDATE -> current.copy(fields = updated(current, operation.fields))
            Operation.ADD_MEMBER -> current.copy(members = base + operation.members)
            Operation.REMOVE_MEMBER -> current.copy(members = removed(operation, base))
            Operation.DISABLE -> current.copy(active = false)
            Operation.ENABLE -> current.copy(active = true)
            else -> null
        }
    }

    private fun removed(operation: WriteOperation, base: Set<String>): Set<String> {
        val left = base - operation.members
        return if (broken(ConnectorDefect.REMOVES_FOREIGN_MEMBER)) left.filterNot { it.endsWith("4") }.toSet() else left
    }

    private fun updated(
        current: ConnectorTargetObject,
        wanted: Map<String, Set<TypedValue>>,
    ): Map<String, List<TypedValue>> {
        val fields = current.fields.toMutableMap()
        for ((name, value) in wanted) {
            if (value.isEmpty() && broken(ConnectorDefect.IGNORES_EMPTY_SET)) continue
            val doubled = current.fields[name].orEmpty().groupBy { it }.filterValues { it.size > 1 }.keys
            val left = if (broken(ConnectorDefect.LEAVES_SECOND_OCCURRENCE)) doubled - value else emptySet()
            fields[name] = value.toList().take(FakeTarget.LIMIT) + left
        }
        if (broken(ConnectorDefect.CLEARS_UNNAMED_FIELD)) {
            fields.keys.firstOrNull { it !in wanted }?.let { fields[it] = emptyList() }
        }
        return fields
    }

    private companion object {
        const val ATTEMPTS = 3
    }
}
