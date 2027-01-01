package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.memory.DrivingDefect.*
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluatedStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedEntry
import io.github.pt9912.openiam.blf.api.UndeterminedPage
import io.github.pt9912.openiam.blf.api.UndeterminedPreview
import io.github.pt9912.openiam.blf.api.UndeterminedValuePort
import io.github.pt9912.openiam.blf.testing.ConfirmationRecord
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.DigestInput
import io.github.pt9912.openiam.blf.testing.UndeterminedSeed
import io.github.pt9912.openiam.blf.testing.UndeterminedSlot
import io.github.pt9912.openiam.blf.testing.UndeterminedValueFixture
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

private const val READ = "calculated.value.read"
private const val CONFIRM = "calculated.value.confirm"
private const val POLICY = "policy.read"
private const val MAX_LIMIT = 1000
private const val DEFAULT_LIMIT = 100
private const val MAX_COMMAND_ID = 128
private val COMMAND_ID = Regex("[A-Za-z0-9_.:-]+")
private val ATTRIBUTE_ID = Regex("[a-z][A-Za-z0-9_]{0,39}")

/**
 * `UndeterminedValuePort` im Speicher mit der Fixture dahinter (SPEC-403). Die Rechte eines Principals trägt sein
 * Sicherheitskontext als `calculated.value.read:<objectId>/<attributeId>`, `calculated.value.confirm:…` und
 * `policy.read:…` (Leseerlaubnis der Policy).
 */
class MemoryUndeterminedValues(private val defect: DrivingDefect?) : UndeterminedValuePort, UndeterminedValueFixture {
    private class Mark(val seed: UndeterminedSeed, var value: TypedValue?, var stand: EvaluatedStand) {
        var blockVersion = seed.blockVersion
        var readVersion = 0
    }

    private class Done(val objectId: UUID, val attributeId: String, val digest: String)

    private val marks = HashMap<Pair<TenantId, UndeterminedSlot>, Mark>()
    private val written = HashMap<Pair<TenantId, UndeterminedSlot>, TypedValue>()
    private val records = HashMap<TenantId, MutableList<ConfirmationRecord>>()
    private val commands = HashMap<List<String>, Done>()
    private var previews = 0

    @Synchronized
    override fun seed(tenantId: TenantId, seed: UndeterminedSeed) {
        marks[tenantId to seed.slot] = Mark(seed, seed.value, seed.ruleStand)
    }

    override fun principal(
        tenantId: TenantId,
        principalId: String,
        readOn: Set<UndeterminedSlot>,
        confirmOn: Set<UndeterminedSlot>,
        policyReads: Set<UndeterminedSlot>,
        issuer: String,
    ) = SecurityContext(
        principalId, "USER", issuer, tenantId.value, "identity-$issuer-$principalId",
        readOn.map { "$READ:${name(it)}" }.toSet() + confirmOn.map { "$CONFIRM:${name(it)}" }.toSet() +
            policyReads.map { "$POLICY:${name(it)}" }.toSet(),
        Instant.EPOCH, "corr",
    )

    private fun name(slot: UndeterminedSlot) = "${slot.objectId}/${slot.attributeId}"

    @Synchronized
    override fun alter(tenantId: TenantId, slot: UndeterminedSlot, input: DigestInput) {
        val mark = marks.getValue(tenantId to slot)
        when (input) {
            DigestInput.VALUE -> mark.value = TypedValue.Text("${(mark.value as? TypedValue.Text)?.value}-altered")
            DigestInput.RULE_STAND -> mark.stand = mark.stand.copy(digest = mark.stand.digest + "-altered")
            DigestInput.READ_VERSION -> mark.readVersion++
            DigestInput.BLOCK_VERSION -> mark.blockVersion++
        }
    }

    @Synchronized
    override fun valueOf(tenantId: TenantId, slot: UndeterminedSlot): TypedValue? = written[tenantId to slot]

    @Synchronized
    override fun hasMark(tenantId: TenantId, slot: UndeterminedSlot): Boolean = (tenantId to slot) in marks

    @Synchronized
    override fun confirmations(tenantId: TenantId): List<ConfirmationRecord> = records[tenantId].orEmpty().toList()

    private fun tenantOf(context: SecurityContext) = context.tenantId?.let(::TenantId)
        ?: if (defect == UV_CONTEXT_TENANT_DEFAULTS) ContractTenants.A
        else throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)

    private fun granted(context: SecurityContext, kind: String, slot: UndeterminedSlot, atObject: Boolean): Boolean =
        if (atObject) context.permissions.any { it.startsWith("$kind:${slot.objectId}/") }
        else "$kind:${name(slot)}" in context.permissions

    private fun readable(context: SecurityContext, slot: UndeterminedSlot, forList: Boolean): Boolean {
        val atObject = if (forList) defect == UV_LIST_PERMISSION_AT_OBJECT
        else defect == UV_PREVIEW_PERMISSION_AT_OBJECT
        val permission = granted(context, READ, slot, atObject) ||
            (!forList && defect == UV_PREVIEW_ACCEPTS_CONFIRM_PERMISSION &&
                granted(context, CONFIRM, slot, false))
        val policy = granted(context, POLICY, slot, false)
        return when {
            forList && defect == UV_LIST_SHOWS_UNREADABLE -> true
            forList && defect == UV_LIST_PERMISSION_ONLY -> permission
            forList && defect == UV_LIST_POLICY_ONLY -> policy
            !forList && defect == UV_PREVIEW_POLICY_IGNORED -> permission
            else -> permission && policy
        }
    }

    private fun confirmable(context: SecurityContext, slot: UndeterminedSlot): Boolean {
        val atObject = defect == UV_CONFIRM_PERMISSION_AT_OBJECT
        val permission = granted(context, CONFIRM, slot, atObject) ||
            (defect == UV_CONFIRM_READ_PERMISSION_ONLY && granted(context, READ, slot, false))
        val policy = defect == UV_CONFIRM_POLICY_IGNORED || granted(context, POLICY, slot, false)
        val requiredRead = defect != UV_CONFIRM_REQUIRES_READ ||
            granted(context, READ, slot, false)
        return permission && policy && requiredRead
    }

    private fun markOf(tenantId: TenantId, slot: UndeterminedSlot, ignoresTenant: Boolean): Mark? =
        marks[tenantId to slot]
            ?: if (ignoresTenant) marks.entries.firstOrNull { it.key.second == slot }?.value else null

    // list

    private fun cursorOf(cursor: String): Pair<UUID, String>? {
        val object_ = cursor.substringBefore('/', "")
        val attribute = cursor.substringAfter('/', "")
        val id = runCatching { UUID.fromString(object_) }.getOrNull() ?: return null
        if (id.toString() != object_ && defect != UV_LIST_CURSOR_UUID_LOOSE) return null
        if (!ATTRIBUTE_ID.matches(attribute) && defect != UV_LIST_CURSOR_ATTRIBUTE_UNCHECKED) return null
        return id to attribute
    }

    private fun slotOrder(): Comparator<UndeterminedSlot> {
        val objects = when (defect) {
            UV_LIST_SIGNED_ORDER -> Comparator.naturalOrder()
            UV_LIST_SIGNED_LOW_BITS -> Comparator(::compareWithSignedLowBits)
            else -> unsignedUuidOrder
        }
        val attributes = Comparator<String> { l, r ->
            when (defect) {
                UV_LIST_ATTRIBUTE_ORDER_DESCENDING -> r.compareTo(l)
                UV_LIST_ATTRIBUTE_ORDER_IGNORES_CASE -> l.compareTo(r, ignoreCase = true)
                else -> l.compareTo(r)
            }
        }
        return Comparator { l, r ->
            val byObject = objects.compare(l.objectId, r.objectId)
            if (byObject != 0) byObject else attributes.compare(l.attributeId, r.attributeId)
        }
    }

    private fun compareWithSignedLowBits(left: UUID, right: UUID): Int {
        val high = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
        return if (high == 0) left.leastSignificantBits.compareTo(right.leastSignificantBits) else high
    }

    private fun limitRange(): IntRange {
        val low = when (defect) {
            UV_LIST_LIMIT_ONE_REFUSED -> 2
            UV_LIST_LIMIT_ZERO_ACCEPTED -> 0
            else -> 1
        }
        val high = when (defect) {
            UV_LIST_LIMIT_MAX_EXCLUSIVE -> MAX_LIMIT - 1
            UV_LIST_LIMIT_ABOVE_MAX_ACCEPTED -> MAX_LIMIT + 1
            else -> MAX_LIMIT
        }
        return low..high
    }

    @Synchronized
    override fun list(context: SecurityContext, cursor: String?, limit: Int?): UndeterminedPage {
        val tenantId = tenantOf(context)
        val defaultLimit = if (defect == UV_LIST_DEFAULT_LIMIT_WRONG) DEFAULT_LIMIT / 2 else DEFAULT_LIMIT
        val size = limit ?: defaultLimit
        if (size !in limitRange() && defect != UV_LIST_LIMIT_UNCHECKED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val after = cursor?.let {
            cursorOf(it)?.let { pair -> UndeterminedSlot(pair.first, pair.second) }
                ?: if (defect == UV_LIST_CURSOR_FORM_UNCHECKED) null
                else throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val order = slotOrder()
        val visible = marks.filterKeys { defect == UV_LIST_IGNORES_TENANT || it.first == tenantId }
        val sorted = if (defect == UV_LIST_UNSORTED) visible.entries.toList()
        else visible.entries.sortedWith { l, r -> order.compare(l.key.second, r.key.second) }
        val inclusive = defect == UV_LIST_CURSOR_INCLUSIVE
        val rest = if (after == null) sorted else sorted.filter {
            order.compare(it.key.second, after).let { c -> if (inclusive) c >= 0 else c > 0 }
        }
        val pageSize = if (defect == UV_LIST_IGNORES_LIMIT) rest.size else size
        return page(context, rest.map { it.key.second to it.value }, pageSize)
    }

    private fun page(context: SecurityContext, rest: List<Pair<UndeterminedSlot, Mark>>, size: Int): UndeterminedPage {
        val items = ArrayList<Pair<UndeterminedSlot, Mark>>()
        var traversed = 0
        var skipped = false
        var counted = 0
        for (entry in rest) {
            if (counted == size) break
            traversed++
            val readable = readable(context, entry.first, forList = true)
            if (readable) items += entry else skipped = true
            if (readable || defect == UV_LIST_HIDDEN_COUNTS_AGAINST_LIMIT) counted++
        }
        val tail = rest.drop(traversed)
        val follows = when (defect) {
            UV_LIST_CURSOR_ALWAYS -> true
            UV_LIST_CURSOR_FOR_HIDDEN -> tail.isNotEmpty()
            else -> tail.any { readable(context, it.first, forList = true) }
        }
        val entries = items.map { (slot, mark) ->
            UndeterminedEntry(mark.seed.typeId, slot.objectId, slot.attributeId, mark.seed.since)
        }
        return UndeterminedPage(entries, nextCursor(items.lastOrNull()?.first, follows), restricted(skipped))
    }

    private fun nextCursor(last: UndeterminedSlot?, follows: Boolean): String? = when {
        last == null || !follows -> null
        defect == UV_LIST_CURSOR_WITHOUT_ATTRIBUTE -> last.objectId.toString()
        else -> name(last)
    }

    private fun restricted(skipped: Boolean) = when (defect) {
        UV_LIST_RESTRICTED_NEVER -> false
        UV_LIST_RESTRICTED_ALWAYS -> true
        else -> skipped
    }

    // preview

    @Synchronized
    override fun preview(context: SecurityContext, objectId: UUID, attributeId: String): UndeterminedPreview {
        val tenantId = tenantOf(context)
        val slot = UndeterminedSlot(objectId, attributeId)
        val mark = if (defect == UV_PREVIEW_MARK_BEFORE_PERMISSION) {
            markOf(tenantId, slot, false) ?: throw BlfException(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID)
        } else {
            null
        }
        if (!readable(context, slot, forList = false)) throw BlfException(ErrorCode.ACCESS_DENIED)
        val found = mark ?: markOf(tenantId, slot, defect == UV_PREVIEW_IGNORES_TENANT)
            ?: throw BlfException(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID)
        if (defect == UV_PREVIEW_WRITES) found.value?.let { written[tenantId to slot] = it }
        if (defect == UV_PREVIEW_REMOVES_MARK) marks.remove(tenantId to slot)
        val value = found.value.takeUnless { defect == UV_PREVIEW_DROPS_VALUE }
        return UndeterminedPreview(objectId, attributeId, value, found.stand, found.blockVersion, digestOf(found))
    }

    private fun digestOf(mark: Mark): String {
        val value = mark.value.takeUnless { defect == UV_DIGEST_IGNORES_VALUE }
        val stand = mark.stand.takeUnless { defect == UV_DIGEST_IGNORES_RULE_STAND }
        val read = mark.readVersion.takeUnless { defect == UV_DIGEST_IGNORES_READ_VERSION }
        val block = mark.blockVersion.takeUnless { defect == UV_DIGEST_IGNORES_BLOCK_VERSION }
        val varies = if (defect == UV_DIGEST_VARIES) previews++ else 0
        val text = "$value|$stand|$read|$block|$varies"
        val bytes = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
        val digest = bytes.joinToString("") { "%02x".format(it) }
        return when (defect) {
            UV_DIGEST_UPPERCASE -> digest.uppercase()
            UV_DIGEST_TRUNCATED -> digest.dropLast(1)
            else -> digest
        }
    }

    // confirm

    private fun requireInputs(previewDigest: String, commandId: String) {
        val digestMissing = previewDigest.isEmpty() && defect != UV_CONFIRM_DIGEST_OPTIONAL
        val commandMissing = commandId.isEmpty() && defect != UV_CONFIRM_COMMAND_OPTIONAL
        val maxLength = when (defect) {
            UV_CONFIRM_COMMAND_LENGTH_127 -> MAX_COMMAND_ID - 1
            UV_CONFIRM_COMMAND_LENGTH_129 -> MAX_COMMAND_ID + 1
            else -> MAX_COMMAND_ID
        }
        val badForm = commandId.isNotEmpty() && defect != UV_CONFIRM_COMMAND_FORM_UNCHECKED &&
            (commandId.length > maxLength || !COMMAND_ID.matches(commandId))
        val badLength = commandId.length > maxLength && defect == UV_CONFIRM_COMMAND_FORM_UNCHECKED
        if (digestMissing || commandMissing || badForm || badLength) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    @Synchronized
    override fun confirm(
        context: SecurityContext,
        objectId: UUID,
        attributeId: String,
        previewDigest: String,
        commandId: String,
    ) {
        refuseActivity()
        val tenantId = tenantOf(context)
        val slot = UndeterminedSlot(objectId, attributeId)
        val afterPermission = defect == UV_CONFIRM_INPUTS_AFTER_PERMISSION
        if (defect == UV_CONFIRM_INPUTS_AFTER_MARK && markOf(tenantId, slot, false) == null) {
            throw BlfException(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID)
        }
        if (!afterPermission) requireInputs(previewDigest, commandId)
        val principal = context.principalId.takeUnless { shared() }.orEmpty()
        val tenantPart = tenantId.value.takeUnless { defect == UV_CONFIRM_COMMAND_IGNORES_TENANT }.orEmpty()
        val issuerPart = context.issuer.takeUnless { defect == UV_CONFIRM_COMMAND_IGNORES_ISSUER }.orEmpty()
        val key = listOf(tenantPart, issuerPart, principal, commandId)
        val done = commands[key]
        if (done != null && repeats(done, objectId, attributeId, previewDigest)) {
            requireReplayRight(context, slot)
            if (defect == UV_CONFIRM_REPEAT_REFUSED) {
                throw BlfException(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID)
            }
            if (defect == UV_CONFIRM_REPEAT_RECORDS_AGAIN) record(tenantId, slot, context, null)
            return
        }
        val mark = checked(context, tenantId, slot, previewDigest, afterPermission, commandId)
        if (defect != UV_CONFIRM_NOT_WRITING_VALUE) {
            (if (defect == UV_CONFIRM_WRITES_STALE_VALUE) mark.seed.value else mark.value)
                ?.let { written[tenantId to slot] = it }
        }
        if (defect != UV_CONFIRM_KEEPS_MARK) marks.remove(tenantId to slot)
        record(tenantId, slot, context, mark)
        commands[key] = Done(objectId, attributeId, previewDigest)
    }

    private fun requireReplayRight(context: SecurityContext, slot: UndeterminedSlot) {
        val missingRead = defect == UV_CONFIRM_REPLAY_REQUIRES_READ && !granted(context, READ, slot, false)
        if (!confirmable(context, slot) || missingRead) throw BlfException(ErrorCode.ACCESS_DENIED)
    }

    private fun shared() = defect == UV_CONFIRM_COMMAND_SHARED_ACROSS_PRINCIPALS

    private fun repeats(done: Done, objectId: UUID, attributeId: String, digest: String): Boolean {
        val same = (done.objectId == objectId || defect == UV_CONFIRM_CONFLICT_IGNORES_OBJECT) &&
            (done.attributeId == attributeId || defect == UV_CONFIRM_CONFLICT_IGNORES_ATTRIBUTE) &&
            (done.digest == digest || defect == UV_CONFIRM_CONFLICT_IGNORES_DIGEST)
        if (!same && defect != UV_CONFIRM_COMMAND_CONFLICT_IGNORED) {
            throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
        }
        return same
    }

    /** Die Prüfungen nach Nr. 4 in ihrer Reihenfolge; liefert den Vermerk, den die Bestätigung bestätigt. */
    private fun checked(
        context: SecurityContext,
        tenantId: TenantId,
        slot: UndeterminedSlot,
        previewDigest: String,
        afterPermission: Boolean,
        commandId: String,
    ): Mark {
        val ignoresTenant = defect == UV_CONFIRM_IGNORES_TENANT
        if (defect == UV_CONFIRM_MARK_BEFORE_PERMISSION) {
            markOf(tenantId, slot, ignoresTenant) ?: throw BlfException(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID)
        }
        if (!confirmable(context, slot)) throw BlfException(ErrorCode.ACCESS_DENIED)
        if (afterPermission) requireInputs(previewDigest, commandId)
        val mark = markOf(tenantId, slot, ignoresTenant)
        if (defect == UV_CONFIRM_DIGEST_BEFORE_MARK) compare(tenantId, slot, mark, previewDigest, missingDiffers = true)
        if (mark == null) throw BlfException(ErrorCode.UNDETERMINED_CONFIRMATION_INVALID)
        if (defect == UV_CONFIRM_DIGEST_BEFORE_CAUSES) compare(tenantId, slot, mark, previewDigest)
        requireOtherPerson(context, mark)
        compare(tenantId, slot, mark, previewDigest)
        return mark
    }

    private fun requireOtherPerson(context: SecurityContext, mark: Mark) {
        val self = if (defect == UV_CAUSE_COMPARES_PRINCIPAL_ID_ONLY) {
            mark.seed.causedBy.any { it.principalId == context.principalId }
        } else {
            Actor(context.issuer, context.principalId) in mark.seed.causedBy
        }
        val refused = (self && defect != UV_CAUSE_SELF_ALLOWED) ||
            (mark.seed.causeUnknown && defect != UV_CAUSE_UNKNOWN_ALLOWED) ||
            (defect == UV_CAUSE_ANY_REFUSED && mark.seed.causedBy.isNotEmpty())
        if (refused) throw BlfException(ErrorCode.FOUR_EYES_VIOLATION)
    }

    private fun compare(
        tenantId: TenantId,
        slot: UndeterminedSlot,
        mark: Mark?,
        previewDigest: String,
        missingDiffers: Boolean = false,
    ) {
        if (defect == UV_CONFIRM_DIGEST_UNCHECKED || (mark == null && !missingDiffers)) return
        if (mark == null || previewDigest != digestOf(mark)) {
            if (defect == UV_CONFIRM_REFUSAL_REMOVES_MARK) marks.remove(tenantId to slot)
            throw BlfException(ErrorCode.UNDETERMINED_VALUE_CHANGED)
        }
    }

    private fun record(tenantId: TenantId, slot: UndeterminedSlot, context: SecurityContext, mark: Mark?) {
        if (defect == UV_CONFIRM_NOT_RECORDED) return
        val stand = mark?.stand ?: records[tenantId].orEmpty().last().ruleStand
        records.getOrPut(tenantId) { ArrayList() } += ConfirmationRecord(slot, stand)
    }
}
