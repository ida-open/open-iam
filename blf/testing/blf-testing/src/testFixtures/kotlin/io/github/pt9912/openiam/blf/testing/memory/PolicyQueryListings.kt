package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityResult
import io.github.pt9912.openiam.blf.api.ObjectResult
import io.github.pt9912.openiam.blf.api.QueryObject
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ModelSeed
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures
import java.util.UUID

/** Wer in einer Liste fragt und worüber: die Frage an jeden Kandidaten und seine Lesbarkeit. */
private class ListQuestion(
    val decide: (String) -> Asked,
    val read: (String) -> Asked,
    val unconsidered: Asked,
)

/** Eine Seite: gelistete Kandidaten und `nextCursor`. */
private class Slice(val items: List<String>, val nextCursor: String?)

/** Das Ergebnis einer Liste: die Seite sowie `unconsidered` und `complete` der Frage ohne Kandidaten. */
private class Listed(val slice: Slice, val unconsidered: List<String>, val complete: Boolean)

/** `objects` und `identities` im Speicher (SPEC-387 Nr. 1, Nr. 4, Nr. 7, Nr. 9 f)). */
internal class PolicyQueryListings(private val support: AnswerSupport) {
    private fun d(wanted: PolicyQueryAnswerDefect) = support.d(wanted)

    private fun checkForm(action: String, attributeId: String?, relationTypeId: String?, targetId: UUID?) {
        val attribute = action.startsWith("attribute.") && !d(PolicyQueryAnswerDefect.FORM_ATTRIBUTE_UNCHECKED)
        val calculated = action.startsWith("calculated.value.") && !d(PolicyQueryAnswerDefect.FORM_CALCULATED_UNCHECKED)
        val relation = action.startsWith("relation.")
        val missing = ((attribute || calculated) && attributeId == null) ||
            (relation && relationTypeId == null && !d(PolicyQueryAnswerDefect.FORM_RELATION_TYPE_UNCHECKED)) ||
            (relation && targetId == null && !d(PolicyQueryAnswerDefect.FORM_TARGET_UNCHECKED))
        if (missing) throw support.invalid()
    }

    /** Form und `limit` der Abfrage (SPEC-387 Nr. 11 e), f)); liefert die Größe einer Seite. */
    private fun validated(request: ListRequest): Int {
        checkForm(request.action, request.attributeId, request.relationTypeId, request.targetId)
        return pageSize(request.limit)
    }

    private fun pageSize(limit: Int?): Int {
        if (limit == null) {
            return when {
                d(PolicyQueryAnswerDefect.LIMIT_DEFAULT_UNBOUNDED) -> Int.MAX_VALUE
                d(PolicyQueryAnswerDefect.LIMIT_DEFAULT_PLUS_ONE) -> DEFAULT_LIMIT + 1
                else -> DEFAULT_LIMIT
            }
        }
        val max = support.config.maxLimit
        val tooSmall = limit < 1 && !(limit == 0 && d(PolicyQueryAnswerDefect.LIMIT_ZERO_ACCEPTED)) &&
            !(limit < 0 && d(PolicyQueryAnswerDefect.LIMIT_NEGATIVE_ACCEPTED))
        val tooBig = if (d(PolicyQueryAnswerDefect.LIMIT_MAX_REJECTED)) {
            limit >= max
        } else {
            limit > max && !d(PolicyQueryAnswerDefect.LIMIT_ABOVE_MAX_ACCEPTED)
        }
        if (tooSmall || tooBig) throw support.invalid()
        return maxOf(limit, 0)
    }

    private fun scanLimit(): Int = when {
        d(PolicyQueryAnswerDefect.SCAN_UNBOUNDED) -> Int.MAX_VALUE
        d(PolicyQueryAnswerDefect.SCAN_PLUS_ONE) -> support.config.scanSize + 1
        d(PolicyQueryAnswerDefect.SCAN_MINUS_ONE) -> support.config.scanSize - 1
        else -> support.config.scanSize
    }

    private fun arranged(keys: List<String>) = when {
        d(PolicyQueryAnswerDefect.LIST_UNSORTED) -> keys
        d(PolicyQueryAnswerDefect.LIST_DESCENDING) -> keys.sortedDescending()
        else -> keys.sorted()
    }

    fun objects(
        context: SecurityContext,
        active: ActiveModel?,
        subject: QuerySubject,
        request: ListRequest,
        typeId: String,
    ): ObjectResult {
        val formFirst = if (d(PolicyQueryAnswerDefect.CALLER_INACTIVE_AFTER_FORM)) validated(request) else null
        support.refuseCaller(context, listOf(subject))
        val about = support.askedAbout(context, subject)
        val early = if (d(PolicyQueryAnswerDefect.LIST_FORM_BEFORE_QUERY)) validated(request) else null
        if (support.needsQuery(context, subject) && !mayQueryAbout(context, active, about)) {
            if (active == null && d(PolicyQueryAnswerDefect.NO_MODEL_OTHER_EMPTY)) {
                return ObjectResult(emptyList(), null, restricted(), true, emptyList(), null)
            }
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        val size = formFirst ?: early ?: validated(request)
        val absent = absentSubject(context, subject)
        val question = ListQuestion(
            { Asked(request.action, typeId, UUID.fromString(it), about, absent) },
            { Asked(READ, typeId, UUID.fromString(it), context.identityId, absent = false) },
            Asked(request.action, typeId, null, about, absent),
        )
        val keys = candidateObjects(context, typeId).map { it.toString() }
        val listed = list(context, active, question, keys, request.cursor, size)
        return ObjectResult(
            listed.slice.items.map(UUID::fromString), listed.slice.nextCursor, restricted(), listed.complete,
            listed.unconsidered, modelRef(active),
        )
    }

    private fun absentSubject(context: SecurityContext, subject: QuerySubject): Boolean {
        val other = subject is QuerySubject.Identity &&
            (support.isOther(context, subject.identityId) || d(PolicyQueryAnswerDefect.LIST_OWN_IDENTITY_AS_ABSENT))
        return other || (subject is QuerySubject.Self && d(PolicyQueryAnswerDefect.LIST_SELF_AS_ABSENT))
    }

    private fun candidateObjects(context: SecurityContext, typeId: String): List<UUID> =
        if (d(PolicyQueryAnswerDefect.LIST_IGNORES_TENANT)) {
            support.world.objectsOfAnyTenant(typeId)
        } else {
            support.world.objectsOf(support.tenantOf(context), typeId)
        }

    fun identities(
        context: SecurityContext,
        active: ActiveModel?,
        target: QueryObject,
        request: ListRequest,
    ): IdentityResult {
        val formFirst = if (d(PolicyQueryAnswerDefect.CALLER_INACTIVE_AFTER_FORM)) validated(request) else null
        support.refuseCaller(context, emptyList())
        val early = if (d(PolicyQueryAnswerDefect.LIST_FORM_BEFORE_QUERY)) validated(request) else null
        val gated = !d(PolicyQueryAnswerDefect.QUERY_UNCHECKED)
        if (gated && !support.mayQuery(context, active, target.typeId, target.objectId)) {
            if (active == null && d(PolicyQueryAnswerDefect.NO_MODEL_IDENTITIES_EMPTY)) {
                return IdentityResult(emptyList(), null, restricted(), true, emptyList(), null)
            }
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        val size = formFirst ?: early ?: validated(request)
        val identity = PolicyQueryFixtures.IDENTITY_TYPE
        val question = ListQuestion(
            { Asked(request.action, target.typeId, target.objectId, it, absent = absentIdentity(context, it)) },
            { Asked(READ, identity, UUID.fromString(it), context.identityId, absent = false) },
            Asked(request.action, target.typeId, target.objectId, null, absent = true),
        )
        val tenant = support.tenantOf(context)
        val keys = if (d(PolicyQueryAnswerDefect.LIST_IGNORES_TENANT)) {
            support.world.identitiesOfAnyTenant()
        } else {
            support.world.identitiesOf(tenant)
        }
        val listed = list(context, active, question, keys, request.cursor, size)
        val onlyCaller = listed.slice.items == listOfNotNull(context.identityId)
        return IdentityResult(
            listed.slice.items, listed.slice.nextCursor, restricted(),
            listed.complete || (onlyCaller && d(PolicyQueryAnswerDefect.LIST_CALLER_ONLY_COMPLETE)),
            listed.unconsidered, modelRef(active),
        )
    }

    /** Eine Identität der Liste ist abwesend, wenn sie nicht die des Aufrufers ist (SPEC-387 Nr. 2). */
    private fun absentIdentity(context: SecurityContext, identityId: String) =
        identityId != context.identityId || d(PolicyQueryAnswerDefect.LIST_CALLER_IDENTITY_AS_ABSENT)

    private fun mayQueryAbout(context: SecurityContext, active: ActiveModel?, identityId: String?) =
        support.mayQuery(context, active, PolicyQueryFixtures.IDENTITY_TYPE, identityId?.let(UUID::fromString))

    private fun modelRef(active: ActiveModel?) = support.modelOf(active, PolicyQueryAnswerDefect.LIST_WITHOUT_MODEL)

    private fun restricted() = !d(PolicyQueryAnswerDefect.LIST_NOT_RESTRICTED)

    private fun list(
        context: SecurityContext,
        active: ActiveModel?,
        question: ListQuestion,
        keys: List<String>,
        cursor: String?,
        size: Int,
    ): Listed {
        if (active == null) return Listed(Slice(noModelItems(keys), null), emptyList(), complete = true)
        val tenant = support.tenantOf(context)
        val held = support.decisions.decide(tenant, active.model, question.unconsidered)
        val decisionModel = if (d(PolicyQueryAnswerDefect.LIST_PROHIBITION_IGNORED)) {
            ModelSeed(active.model.rules.filter { it.effect == RuleEffect.ALLOWANCE })
        } else {
            active.model
        }
        val slice = scan(arranged(keys), size, cursor) { key ->
            listed(tenant, active.model, decisionModel, question, key)
        }
        return Listed(slice, held.unconsidered, held.complete)
    }

    private fun noModelItems(keys: List<String>) =
        if (d(PolicyQueryAnswerDefect.NO_MODEL_LISTS)) arranged(keys) else emptyList()

    /** Ob [key] in die Liste kommt: erst die Lesbarkeit, dann die Entscheidung; ein Scheitern bricht den Abruf ab. */
    private fun listed(
        tenant: TenantId,
        model: ModelSeed,
        decisionModel: ModelSeed,
        question: ListQuestion,
        key: String,
    ): Boolean {
        val readable = support.decisions.decide(tenant, model, question.read(key))
        val readFailed = readable.code != null
        if (readFailed && !d(PolicyQueryAnswerDefect.FAIL_READABILITY_SKIPPED)) throw failure(readable.code)
        val canRead = (readable.outcome == QueryOutcome.ALLOW && !readFailed) ||
            d(PolicyQueryAnswerDefect.LIST_UNREADABLE_LISTED)
        if (!canRead && !d(PolicyQueryAnswerDefect.FAIL_UNREADABLE_DECIDED)) return false
        val decided = support.decisions.decide(tenant, decisionModel, question.decide(key))
        if (decided.code != null) {
            if (d(PolicyQueryAnswerDefect.FAIL_PARTIAL)) return false
            throw failure(decided.code)
        }
        val listable = decided.outcome == QueryOutcome.ALLOW ||
            (decided.outcome == QueryOutcome.POSSIBLE && !d(PolicyQueryAnswerDefect.LIST_POSSIBLE_DROPPED))
        return canRead && listable
    }

    private fun failure(code: ErrorCode?) =
        BlfException(ErrorCode.POLICY_UNAVAILABLE.takeIf { d(PolicyQueryAnswerDefect.FAIL_CODE_GENERIC) } ?: code
            ?: ErrorCode.POLICY_UNAVAILABLE)

    private fun scan(order: List<String>, size: Int, cursor: String?, listed: (String) -> Boolean): Slice {
        var index = start(cursor)
        var scanned = 0
        val items = ArrayList<String>()
        val most = scanLimit()
        while (index < order.size && scanned < most && items.size < size) {
            val key = order[index]
            index++
            scanned++
            if (listed(key)) items += key
        }
        return Slice(items, nextCursor(index, order.size, items, size))
    }

    private fun start(cursor: String?): Int {
        if (cursor == null) return 0
        val index = cursor.removePrefix("next:").toIntOrNull() ?: throw support.invalid()
        return if (d(PolicyQueryAnswerDefect.PAGE_REPEATS_LAST)) maxOf(index - 1, 0) else index
    }

    private fun nextCursor(index: Int, total: Int, items: List<String>, size: Int): String? {
        val more = index < total
        val has = when {
            d(PolicyQueryAnswerDefect.PAGE_CURSOR_NEVER) -> false
            d(PolicyQueryAnswerDefect.PAGE_CURSOR_ALWAYS) -> true
            d(PolicyQueryAnswerDefect.PAGE_CURSOR_ON_FULL_PAGE) -> items.size == size
            d(PolicyQueryAnswerDefect.PAGE_EMPTY_HAS_CURSOR) -> more || items.isEmpty()
            d(PolicyQueryAnswerDefect.SCAN_EMPTY_PAGE_ENDS) -> more && items.isNotEmpty()
            else -> more
        }
        return "next:$index".takeIf { has }
    }

    private companion object {
        const val DEFAULT_LIMIT = 100
        const val READ = "object.read"
    }
}

/** Parameter eines Aufrufs der Listen. */
internal class ListRequest(
    val action: String,
    val attributeId: String?,
    val relationTypeId: String?,
    val targetId: UUID?,
    val cursor: String?,
    val limit: Int?,
)
