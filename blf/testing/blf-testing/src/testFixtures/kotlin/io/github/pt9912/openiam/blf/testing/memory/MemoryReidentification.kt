package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.ReidentifiedValues
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.testing.AssignedIdentity
import io.github.pt9912.openiam.blf.testing.IdentityAssignment
import io.github.pt9912.openiam.blf.testing.ReidentificationObjectRights
import io.github.pt9912.openiam.blf.testing.ReidentificationUnboundAssignments
import io.github.pt9912.openiam.blf.testing.ReidentificationIdentityObservations
import io.github.pt9912.openiam.blf.testing.ReidentificationResolutionObservations
import io.github.pt9912.openiam.blf.testing.ResolutionOutage
import java.time.Duration
import java.time.Instant
import java.util.UUID

private const val REQUEST = "pseudonym.reidentify.request"
private const val APPROVE = "pseudonym.reidentify.approve"
private const val READ = "contract.attribute.read"

private fun denied(code: ErrorCode): Nothing = throw BlfException(code)

/**
 * `ReidentificationPort` im Speicher mit der Fixture dahinter: Freigaben nach SPEC-239 Nr. 3 und SPEC-484 Nr. 1, mit
 * gesteuerter Uhr. Die Berechtigung zum Lesen eines Attributs ist [READ] im Sicherheitskontext.
 */
class MemoryReidentification(
    private val defect: PseudonymDefect?,
    override val grantTtl: Duration = Duration.ofHours(1),
    override val commandIdRetention: Duration = Duration.ofDays(7),
    private val personDefect: ReidentificationPersonDefect? = null,
    private val repetitionDefect: RepetitionDefect? = null,
) : ReidentificationPort, ReidentificationUnboundAssignments, ReidentificationObjectRights, ReidentificationIdentityObservations,
    ReidentificationResolutionObservations {
    private var now = Instant.parse("2030-06-01T00:00:00Z")
    private var ready = true
    private var outage: ResolutionOutage? = null
    private val resolutionCalls = mutableMapOf<ResolutionOutage, Long>()
    private val people = ReidentificationPeople(personDefect)
    private val tenants = TenantStates(repetitionDefect)
    private var counter = 0L
    private val objects = ReidentificationObjects()
    private val grants = LinkedHashMap<UUID, ReidentificationGrant>()

    @Synchronized
    override fun tokenizedObject(tenantId: TenantId, plain: Map<String, String>) = objects.tokenized(tenantId, plain)

    @Synchronized
    override fun stableObject(tenantId: TenantId, attributeId: String, plain: String) =
        objects.stable(tenantId, attributeId, plain)

    @Synchronized
    override fun mixedObject(tenantId: TenantId, tokenized: Map<String, String>, stable: Map<String, String>) =
        objects.mixed(tenantId, tokenized, stable)

    @Synchronized
    override fun makeNotReidentifiable(objectRef: GrantObject, attributeId: String) {
        objects.of(objectRef).lost += attributeId
    }

    override fun principal(
        tenantId: TenantId,
        principalId: String,
        permissions: Set<String>,
        canRead: Boolean,
        issuer: String,
    ) = SecurityContext(
        principalId, "USER", issuer, tenantId.value, null, if (canRead) permissions + READ else permissions, now,
        "corr-$principalId",
    )

    @Synchronized
    override fun setTenantState(tenantId: TenantId, state: TenantState) {
        if (tenants.set(tenantId, state)) commands.clear()
    }

    @Synchronized
    override fun deleteObject(objectRef: GrantObject) {
        if (repetitionDefect == RepetitionDefect.DELETE_KEEPS_OBJECT) return
        objects.delete(objectRef)
        val named = objectRef.id.toString()
        when (repetitionDefect) {
            RepetitionDefect.DELETE_DROPS_RECORD -> commands.values.removeAll { it.content.contains(named) }
            RepetitionDefect.DELETE_DROPS_DIGEST -> commands.replaceAll { _, recorded ->
                if (recorded.content.contains(named)) Recorded("", recorded.result, recorded.createdAt) else recorded
            }
            else -> Unit
        }
    }

    @Synchronized
    override fun advance(by: Duration) {
        now = now.plus(by)
    }

    @Synchronized
    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    @Synchronized
    override fun bindIdentityManagement() {
        people.bound = true
    }

    @Synchronized
    override fun assign(principal: SecurityContext, assignment: IdentityAssignment, identity: AssignedIdentity) {
        people.assign(principal, assignment, identity)
    }

    @Synchronized
    override fun failResolution(outage: ResolutionOutage?) {
        this.outage = outage
    }

    @Synchronized
    override fun identityLookupCount() = people.lookupCount

    @Synchronized
    override fun resolutionCallCount(backend: ResolutionOutage) = resolutionCalls[backend] ?: 0L

    private val readyUnchecked = mapOf(
        "request" to PseudonymDefect.REID_REQUEST_READY_UNCHECKED,
        "read" to PseudonymDefect.REID_READ_READY_UNCHECKED,
        "decide" to PseudonymDefect.REID_DECIDE_READY_UNCHECKED,
        "execute" to PseudonymDefect.REID_EXECUTE_READY_UNCHECKED,
    )

    private val identityBeforeReady = mapOf(
        "read" to ReidentificationPersonDefect.MISMATCH_READ_BEFORE_READY,
        "execute" to ReidentificationPersonDefect.MISMATCH_EXECUTE_BEFORE_READY,
    )

    private val permissionBeforeIdentity = mapOf(
        "read" to ReidentificationPersonDefect.MISMATCH_READ_AFTER_PERMISSION,
        "execute" to ReidentificationPersonDefect.MISMATCH_EXECUTE_AFTER_PERMISSION,
    )

    /**
     * Die Prüfung vor jeder anderen (SPEC-428 Nr. 2 a)); die Verletzungen lassen eine andere Prüfung vorangehen oder
     * die Operation [operation] ohne die Prüfung laufen.
     */
    private fun admit(context: SecurityContext, operation: String, commandId: String? = null, grantId: UUID? = null) {
        val identityFirst = personDefect == ReidentificationPersonDefect.MISMATCH_BEFORE_READY ||
            (personDefect != null && personDefect == identityBeforeReady[operation])
        if (identityFirst) resolveIdentity(context, operation, commandId, grantId)
        if (!ready) {
            checkBeforeReady(context, commandId, grantId)
            if (defect != readyUnchecked[operation]) denied(ErrorCode.NOT_INITIALIZED)
        }
        refuseActivity()
        if (context.tenantId == null && personDefect != ReidentificationPersonDefect.MISSING_TENANT_LATE) {
            if (personDefect == ReidentificationPersonDefect.LOOKUP_BEFORE_MISSING_TENANT) {
                people.lookupBeforeTenant(context)
            }
            denied(ErrorCode.TENANT_CONTEXT_MISSING)
        }
        val permissionFirst = personDefect == ReidentificationPersonDefect.MISMATCH_AFTER_PERMISSION ||
            (personDefect != null && personDefect == permissionBeforeIdentity[operation])
        tenants.admit(context, operation, { commandId != null && isRepetition(context, operation, commandId) }) {
            refusal(context, operation, commandId, grantId)
        }
        if (permissionFirst && context.identityId != null) requireAnyPermission(context)
        if (!identityFirst) resolveIdentity(context, operation, commandId, grantId)
    }

    /** Identitätsangabe und zugeordneter Datensatz vor der Berechtigung (SPEC-346 Nr. 3 b) bis d)). */
    private fun resolveIdentity(context: SecurityContext, operation: String, commandId: String?, grantId: UUID?) =
        people.resolve(context, operation, defect) { mismatchEffect(context, operation, commandId, grantId) }

    /** Die Wirkung, die eine Verletzung der Abweisung wegen der genannten Identität der Operation gibt. */
    private fun mismatchEffect(context: SecurityContext, operation: String, commandId: String?, grantId: UUID?) {
        when (personDefect) {
            ReidentificationPersonDefect.MISMATCH_REQUEST_RECORDED -> if (operation == "request" && commandId != null) {
                commands[recordKey(context, operation, commandId)] = Recorded("mismatch", null, now)
            }
            ReidentificationPersonDefect.MISMATCH_DECIDE_APPLIES -> if (operation == "decide") approveInRefusal(context, grantId)
            ReidentificationPersonDefect.MISMATCH_EXECUTE_USES -> if (operation == "execute") useInRefusal(context, grantId)
            else -> Unit
        }
    }

    /** Wahr, wenn eine gültige Aufzeichnung die Kennung trägt: der Aufruf ist eine Wiederholung (SPEC-443 Nr. 7). */
    private fun isRepetition(context: SecurityContext, operation: String, commandId: String) =
        commands[recordKey(context, operation, commandId)]?.let { !expired(it) } == true

    /** Die Wirkung, die eine Verletzung der Abweisung wegen des Mandantenzustands gibt. */
    private fun refusal(context: SecurityContext, operation: String, commandId: String?, grantId: UUID?) {
        when (repetitionDefect) {
            RepetitionDefect.REFUSAL_RECORDED -> if (commandId != null) {
                commands[recordKey(context, operation, commandId)] = Recorded("refused", null, now)
            }
            RepetitionDefect.REFUSED_DECIDE_APPLIES -> if (operation == "decide") approveInRefusal(context, grantId)
            RepetitionDefect.REFUSED_EXECUTE_USES -> if (operation == "execute") useInRefusal(context, grantId)
            else -> Unit
        }
    }

    private fun grantInTenant(context: SecurityContext, grantId: UUID?) =
        grantId?.let { grants[it] }?.takeIf { it.tenantId.value == context.tenantId }

    private fun approveInRefusal(context: SecurityContext, grantId: UUID?) = grantInTenant(context, grantId)?.let {
        grants[it.grantId] = it.copy(status = GrantStatus.APPROVED, approvedBy = actor(context))
    }

    private fun useInRefusal(context: SecurityContext, grantId: UUID?) = grantInTenant(context, grantId)?.let {
        grants[it.grantId] = it.copy(status = GrantStatus.USED, usedAt = now)
    }

    /** Die Prüfung, die eine Verletzung vor `NOT_INITIALIZED` stellt. */
    private fun checkBeforeReady(context: SecurityContext, commandId: String?, grantId: UUID?) {
        when (defect) {
            PseudonymDefect.REID_READY_AFTER_PERMISSION -> requireAnyPermission(context)
            PseudonymDefect.REID_READY_AFTER_TENANT -> tenantOf(context)
            PseudonymDefect.REID_READY_AFTER_FORM -> commandId?.let { requireForm(it) }
            PseudonymDefect.REID_READY_AFTER_LOOKUP -> grantId?.let { grantOf(context, it) }
            else -> Unit
        }
    }

    private fun requireAnyPermission(context: SecurityContext) {
        if (REQUEST !in context.permissions && APPROVE !in context.permissions) denied(ErrorCode.ACCESS_DENIED)
    }

    private fun requireForm(commandId: String) {
        if (!CommandIdCheck.valid(commandId, null)) denied(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    private fun requireIdentity(context: SecurityContext) = people.requireCondition(context, defect)

    private fun tenantOf(context: SecurityContext) =
        TenantId(context.tenantId ?: denied(ErrorCode.TENANT_CONTEXT_MISSING))

    private fun require(context: SecurityContext, permission: String) {
        if (permission !in context.permissions) denied(ErrorCode.ACCESS_DENIED)
    }

    private fun actor(context: SecurityContext) = people.actor(context)

    private fun requestedActor(context: SecurityContext) = actor(context).let {
        if (!people.bound && defect == PseudonymDefect.REID_PLAIN_REQUESTED_IDENTITY) {
            it.copy(identityId = UUID(70L, 1L))
        } else it
    }

    private fun approvedActor(context: SecurityContext) = actor(context).let {
        if (!people.bound && defect == PseudonymDefect.REID_PLAIN_APPROVED_PERSON) {
            it.copy(personId = UUID(70L, 2L))
        } else it
    }

    override fun readOnlyAt(principal: SecurityContext, target: GrantObject) =
        principal.copy(permissions = principal.permissions.filterNotTo(mutableSetOf()) {
            it == READ || it.startsWith("$READ:")
        } + "$READ:${target.typeId}:${target.id}")

    private fun requireRead(context: SecurityContext, target: GrantObject) {
        val limited = "$READ:${target.typeId}:${target.id}" in context.permissions
        if (limited && !objects.isGone(tenantOf(context), target)) return
        if (defect != PseudonymDefect.REID_READ_NOT_REQUIRED) require(context, READ)
    }

    /** Wahr, wenn [context] der Principal `(issuer, principalId)` des Anfordernden ist. */
    private fun isRequester(grant: ReidentificationGrant, context: SecurityContext): Boolean {
        val sameId = grant.requestedBy.principalId == context.principalId
        return sameId && (grant.requestedBy.issuer == context.issuer || defect == PseudonymDefect.REID_COMPARES_ID_ONLY)
    }

    private class Recorded(val content: String, val result: Any?, val createdAt: Instant)

    private val commands = HashMap<List<String>, Recorded>()

    /**
     * Idempotenz über `commandId` je Mandant, Aussteller, Principal und Operation (SPEC-443 Nr. 1 bis 5): Form, dann
     * Wiederholung (Inhalt, dann Berechtigung der Wiederholung durch [recheck]) oder `COMMAND_ID_CONFLICT`; ein Fehler
     * zeichnet nichts auf.
     */
    private fun <T> idempotent(
        context: SecurityContext,
        operation: String,
        commandId: String,
        content: String,
        recheck: () -> Unit,
        run: () -> T,
    ): T {
        if (!formUnchecked(operation) && !CommandIdCheck.valid(commandId, defect)) {
            when {
                defect == PseudonymDefect.REID_REQUEST_PERMISSION_BEFORE_FORM && operation == "request" ->
                    require(context, REQUEST)
                defect == PseudonymDefect.REID_DECIDE_PERMISSION_BEFORE_FORM && operation == "decide" ->
                    require(context, APPROVE)
            }
            denied(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val key = recordKey(context, operation, commandId)
        val recorded = commands[key]?.takeIf { !expired(it) }
        if (recorded != null && defect != PseudonymDefect.REID_COMMAND_ID_IGNORED) {
            return repeated(recorded, content, recheck) { tenants.late(context, operation, it) }
        }
        val outcome = runCatching(run)
        if (outcome.isSuccess || defect == PseudonymDefect.REID_ERROR_RECORDED) {
            commands[key] = Recorded(content, outcome.getOrNull(), now)
        }
        return outcome.getOrThrow()
    }

    /** Wahr, wenn die Aufzeichnung abgelaufen ist; danach gilt die Kennung als neu (SPEC-443 Nr. 7). */
    private fun expired(recorded: Recorded): Boolean {
        val retention = when (defect) {
            PseudonymDefect.REID_RETENTION_IGNORED -> return false
            PseudonymDefect.REID_RETENTION_TOO_SHORT -> Duration.ofDays(1)
            else -> commandIdRetention
        }
        val retainedUntil = recorded.createdAt.plus(retention)
        return if (repetitionDefect == RepetitionDefect.RETENTION_EXCLUDES_EQUALITY) {
            !retainedUntil.isAfter(now)
        } else {
            retainedUntil.isBefore(now)
        }
    }

    private fun formUnchecked(operation: String) =
        (defect == PseudonymDefect.REID_REQUEST_FORM_UNCHECKED && operation == "request") ||
            (defect == PseudonymDefect.REID_DECIDE_FORM_UNCHECKED && operation == "decide")

    private fun recordKey(context: SecurityContext, operation: String, commandId: String): List<String> {
        fun part(value: String, dropped: PseudonymDefect) = if (defect == dropped) "" else value
        return listOf(
            part(context.tenantId.orEmpty(), PseudonymDefect.REID_COMMAND_KEY_WITHOUT_TENANT),
            part(context.issuer, PseudonymDefect.REID_COMMAND_KEY_WITHOUT_ISSUER),
            part(context.principalId, PseudonymDefect.REID_COMMAND_KEY_WITHOUT_PRINCIPAL),
            part(operation, PseudonymDefect.REID_COMMAND_KEY_WITHOUT_OPERATION),
            commandId,
        )
    }

    /** Die Wiederholung: Vergleich des Inhalts, dann die Berechtigung der Wiederholung (SPEC-443 Nr. 4). */
    private fun <T> repeated(
        recorded: Recorded,
        content: String,
        recheck: () -> Unit,
        late: (TenantStates.Point) -> Unit,
    ): T {
        val permissionFirst = defect == PseudonymDefect.REID_REPEAT_PERMISSION_BEFORE_CONTENT
        if (permissionFirst) recheckRepetition(recheck)
        if (recorded.content != content && defect != PseudonymDefect.REID_COMMAND_CONFLICT_IGNORED) {
            denied(ErrorCode.COMMAND_ID_CONFLICT)
        }
        late(TenantStates.Point.AFTER_CONTENT)
        if (!permissionFirst) recheckRepetition(recheck)
        late(TenantStates.Point.AFTER_PERMISSION)
        return recorded.result as T
    }

    private fun recheckRepetition(recheck: () -> Unit) {
        if (defect != PseudonymDefect.REID_REPEAT_SKIPS_PERMISSION) recheck()
    }

    private fun grantOf(
        context: SecurityContext,
        grantId: UUID,
        anyTenant: Boolean = defect == PseudonymDefect.REID_IGNORES_TENANT,
    ): ReidentificationGrant {
        val found = grants[grantId]
        if (found == null || (found.tenantId != tenantOf(context) && !anyTenant)) denied(ErrorCode.ACCESS_DENIED)
        return found
    }

    /**
     * Verstrichen ist die Frist, sobald die Uhr `expiresAt` erreicht (SPEC-239 Nr. 3 g)); [atLimitValid] lässt die
     * Freigabe bei Gleichheit noch gelten.
     */
    private fun lapsed(grant: ReidentificationGrant, atLimitValid: Boolean): Boolean {
        val limit = grant.expiresAt ?: return false
        val inclusive = atLimitValid || defect == PseudonymDefect.REID_EXPIRY_INCLUSIVE
        val clock = if (defect == PseudonymDefect.REID_EXPIRES_EARLY) now.plusMillis(1) else now
        val past = if (inclusive) clock.isAfter(limit) else !clock.isBefore(limit)
        return grant.status in setOf(GrantStatus.REQUESTED, GrantStatus.APPROVED) && past
    }

    /** Führt den Übergang nach `EXPIRED` aus, wenn die Frist verstrichen ist (SPEC-239 Nr. 3 a)). */
    private fun current(
        grant: ReidentificationGrant,
        atLimitValid: Boolean = false,
        persist: Boolean = true,
    ): ReidentificationGrant {
        if (!lapsed(grant, atLimitValid)) return grant
        if (defect == PseudonymDefect.REID_EXPIRED_NOT_MARKED) return grant
        return grant.copy(status = GrantStatus.EXPIRED).also {
            if (persist && defect != PseudonymDefect.REID_EXPIRED_VIEW_ONLY) grants[it.grantId] = it
        }
    }

    private fun afterDelete(wanted: RepetitionDefect, gone: () -> Boolean) = repetitionDefect == wanted && gone()

    private fun requireReidentifiable(target: StoredGrantObject, attributeIds: List<String>) {
        if (attributeIds.any { it in target.lost }) denied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE)
    }

    @Synchronized
    override fun request(
        context: SecurityContext,
        typeId: String,
        objectId: UUID,
        attributeIds: List<String>,
        purpose: ReidentificationPurpose,
        commandId: String,
    ): UUID {
        admit(context, "request", commandId)
        val recheck = {
            val gone = { objects.isGone(tenantOf(context), GrantObject(typeId, objectId)) }
            if (!afterDelete(RepetitionDefect.REPEAT_AFTER_DELETE_SKIPS_PERMISSION, gone)) require(context, REQUEST)
            val skipsRead = defect == PseudonymDefect.REID_REPEAT_SKIPS_READ_RIGHT ||
                afterDelete(RepetitionDefect.REPEAT_AFTER_DELETE_SKIPS_READ, gone)
            val anyObject = afterDelete(RepetitionDefect.REPEAT_AFTER_DELETE_OBJECT_LEVEL, gone) &&
                context.permissions.any { it.startsWith("$READ:") }
            if (!skipsRead && !anyObject) requireRead(context, GrantObject(typeId, objectId))
            if (afterDelete(RepetitionDefect.REQUEST_REPEAT_NEEDS_OBJECT, gone)) denied(ErrorCode.ACCESS_DENIED)
        }
        return idempotent(context, "request", commandId, "$typeId|$objectId|$attributeIds|$purpose", recheck) {
            create(context, typeId, objectId, attributeIds, purpose)
        }
    }

    private fun create(
        context: SecurityContext,
        typeId: String,
        objectId: UUID,
        attributeIds: List<String>,
        purpose: ReidentificationPurpose,
    ): UUID {
        if (defect != PseudonymDefect.REID_REQUEST_WITHOUT_PERMISSION) require(context, REQUEST)
        requireRead(context, GrantObject(typeId, objectId))
        if (defect == PseudonymDefect.REID_IDENTITY_ON_REQUEST) requireIdentity(context)
        val tenantId = tenantOf(context)
        val ignoreTenant = defect == PseudonymDefect.REID_OBJECT_TENANT_IGNORED
        val target = objects.find(tenantId, GrantObject(typeId, objectId), ignoreTenant)
            ?: denied(ErrorCode.OBJECT_NOT_FOUND)
        if (!attributeIds.all { it in target.clear }) denied(ErrorCode.SCHEMA_VALIDATION_FAILED)
        if (objects.rejectsAsStable(target, attributeIds, defect)) {
            denied(
                if (defect == PseudonymDefect.REID_STABLE_WRONG_CODE) {
                    ErrorCode.REIDENTIFICATION_DENIED
                } else {
                    ErrorCode.REIDENTIFICATION_NOT_POSSIBLE
                },
            )
        }
        if (defect == PseudonymDefect.REID_REQUEST_REJECTS_LOST) requireReidentifiable(target, attributeIds)
        val grantId = UUID(7L, ++counter)
        grants[grantId] = ReidentificationGrant(
            tenantId, grantId, target.ref, attributeIds, purpose, requestedActor(context), null, GrantStatus.REQUESTED, now,
            null, now.plus(grantTtl), null,
        )
        return grantId
    }

    @Synchronized
    override fun read(context: SecurityContext, grantId: UUID): ReidentificationGrant {
        admit(context, "read", grantId = grantId)
        val grant = grantOf(context, grantId)
        if (defect == PseudonymDefect.REID_READ_OBSERVES_EXPIRY_BEFORE_PERMISSION) current(grant)
        val ownRequest = REQUEST in context.permissions && isRequester(grant, context)
        if (!ownRequest && APPROVE !in context.permissions && defect != PseudonymDefect.REID_READ_WITHOUT_PERMISSION) {
            denied(ErrorCode.ACCESS_DENIED)
        }
        return current(grant)
    }

    @Synchronized
    override fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision, commandId: String) {
        admit(context, "decide", commandId, grantId)
        val recheck = {
            val gone = { grantInTenant(context, grantId)?.let { objects.isGone(it.tenantId, it.objectRef) } == true }
            if (!afterDelete(RepetitionDefect.REPEAT_AFTER_DELETE_SKIPS_PERMISSION, gone)) require(context, APPROVE)
            if (afterDelete(RepetitionDefect.DECIDE_REPEAT_NEEDS_OBJECT, gone)) denied(ErrorCode.ACCESS_DENIED)
            if (decision == GrantDecision.APPROVE && defect != PseudonymDefect.REID_REPEAT_SKIPS_IDENTITY) {
                requireIdentity(context)
            }
            if (defect == PseudonymDefect.REID_REPEAT_REVALIDATES_STATE &&
                current(grantOf(context, grantId)).status != GrantStatus.REQUESTED
            ) {
                denied(ErrorCode.REIDENTIFICATION_GRANT_INVALID)
            }
        }
        idempotent(context, "decide", commandId, "$grantId|$decision", recheck) {
            applyDecision(context, grantId, decision)
        }
    }

    /** Die Stelle in `decide`, an der die Bedingung der Identität steht; die Verletzungen verschieben sie. */
    private enum class IdentityStep { BEFORE_PERMISSION, BEFORE_STATE, AFTER_STATE, AFTER_FOUR_EYES }

    private fun identityStep() = when (defect) {
        PseudonymDefect.REID_IDENTITY_BEFORE_PERMISSION -> IdentityStep.BEFORE_PERMISSION
        PseudonymDefect.REID_IDENTITY_BEFORE_STATE -> IdentityStep.BEFORE_STATE
        PseudonymDefect.REID_IDENTITY_AFTER_FOUR_EYES -> IdentityStep.AFTER_FOUR_EYES
        else -> IdentityStep.AFTER_STATE
    }

    private fun atLimitValid(approving: Boolean) = if (approving) {
        defect == PseudonymDefect.REID_APPROVE_EXPIRY_INCLUSIVE
    } else {
        defect == PseudonymDefect.REID_REJECT_EXPIRY_INCLUSIVE
    }

    private fun open(state: ReidentificationGrant, approving: Boolean) =
        state.status == GrantStatus.REQUESTED ||
            (defect == PseudonymDefect.REID_APPROVE_AFTER_REJECT && state.status == GrantStatus.REJECTED) ||
            (defect == PseudonymDefect.REID_REJECT_AFTER_APPROVE && !approving &&
                state.status == GrantStatus.APPROVED)

    /** Die Vier-Augen-Regel auf der Ebene der Person, bei eingebundener Identitätsverwaltung (SPEC-348 Nr. 5). */
    private fun requireOtherPerson(state: ReidentificationGrant, context: SecurityContext) {
        if (defect == PseudonymDefect.REID_SELF_APPROVAL && isRequester(state, context)) return
        people.sameActor(state.tenantId.value, state.requestedBy, context)?.let { denied(it) }
    }

    private fun applyDecision(context: SecurityContext, grantId: UUID, decision: GrantDecision) {
        val approving = decision == GrantDecision.APPROVE
        val demandsIdentity = approving || defect == PseudonymDefect.REID_IDENTITY_ON_REJECT
        val at = identityStep()
        fun identity(step: IdentityStep) {
            if (step == at && demandsIdentity) requireIdentity(context)
        }
        identity(IdentityStep.BEFORE_PERMISSION)
        if (defect == PseudonymDefect.REID_DECIDE_OBSERVES_EXPIRY_BEFORE_PERMISSION) current(grantOf(context, grantId))
        if (defect != PseudonymDefect.REID_DECIDE_WITHOUT_PERMISSION) require(context, APPROVE)
        val state = current(
            grantOf(context, grantId), atLimitValid(approving), persist = defect != PseudonymDefect.REID_DECIDE_EXPIRY_VIEW_ONLY,
        )
        identity(IdentityStep.BEFORE_STATE)
        if (!open(state, approving)) denied(ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        checkDecisionActor(state, context, approving) { identity(IdentityStep.AFTER_STATE) }
        identity(IdentityStep.AFTER_FOUR_EYES)
        if (defect == PseudonymDefect.REID_DECIDE_REJECTS_LOST) {
            requireReidentifiable(objects.of(state.objectRef), state.attributeIds)
        }
        grants[grantId] = if (!approving) {
            state.copy(status = GrantStatus.REJECTED)
        } else {
            val expiry = if (defect == PseudonymDefect.REID_EXPIRY_FROM_REQUEST) state.expiresAt else now.plus(grantTtl)
            state.copy(
                attributeIds = if (defect == PseudonymDefect.REID_APPROVE_ALL_ATTRIBUTES) {
                    objects.of(state.objectRef).let { (it.clear.keys - it.stable).toList() }
                } else state.attributeIds,
                status = GrantStatus.APPROVED, approvedBy = approvedActor(context), approvedAt = now, expiresAt = expiry,
            )
        }
    }

    /** Identitätsbedingung und Vier-Augen-Vergleich für APPROVE (SPEC-239 Nr. 3 c)). */
    private fun checkDecisionActor(
        state: ReidentificationGrant,
        context: SecurityContext,
        approving: Boolean,
        checkIdentity: () -> Unit,
    ) {
        val comparePerson = approving || defect == PseudonymDefect.REID_SAME_PERSON_REJECTED
        val personEarly = comparePerson && personDefect == ReidentificationPersonDefect.PERSON_BEFORE_CONDITION
        if (personEarly) requireOtherPerson(state, context)
        checkIdentity()
        val comparePrincipal = approving || defect == PseudonymDefect.REID_SELF_REJECTED
        if (comparePrincipal && isRequester(state, context) && defect != PseudonymDefect.REID_SELF_APPROVAL) {
            denied(ErrorCode.REIDENTIFICATION_DENIED)
        }
        if (comparePerson && !personEarly) requireOtherPerson(state, context)
    }

    /** Die Prüfungen von `execute` (SPEC-239 Nr. 4 b)); die Verletzungen ändern ihre Reihenfolge und ihre Codes. */
    private inner class Execution(val context: SecurityContext, val found: ReidentificationGrant) {
        var state = found
        val target = objects.of(found.objectRef)

        fun permission() {
            require(context, REQUEST)
            requireRead(context, found.objectRef)
            if (defect == PseudonymDefect.REID_IDENTITY_ON_EXECUTE) requireIdentity(context)
        }

        fun owner() {
            if (defect == PseudonymDefect.REID_EXECUTE_OBSERVES_EXPIRY_BEFORE_OWNER) current(found)
            val anyone = defect == PseudonymDefect.REID_EXECUTE_BY_ANY_PRINCIPAL
            if (isRequester(found, context) || anyone) return
            denied(
                if (defect == PseudonymDefect.REID_EXECUTE_OTHER_PRINCIPAL_DENIED_CODE) {
                    ErrorCode.REIDENTIFICATION_DENIED
                } else {
                    ErrorCode.ACCESS_DENIED
                },
            )
        }

        fun approved() {
            state = if (defect == PseudonymDefect.REID_EXECUTE_IGNORES_EXPIRY) found
            else current(found, persist = defect != PseudonymDefect.REID_EXECUTE_EXPIRY_VIEW_ONLY)
            if (state.status == GrantStatus.APPROVED) return
            val unapproved = state.status == GrantStatus.REQUESTED || state.status == GrantStatus.REJECTED
            denied(
                if (unapproved && defect == PseudonymDefect.REID_EXECUTE_UNAPPROVED_ACCESS_DENIED) {
                    ErrorCode.ACCESS_DENIED
                } else {
                    ErrorCode.REIDENTIFICATION_GRANT_INVALID
                },
            )
        }

        /** Die Auflösung zeichnet jeden Aufruf auf. Ein injizierter Ausfall endet nach SPEC-236 Nr. 5. */
        fun resolve() {
            resolveAt(ResolutionOutage.KEY_PROVIDER)
            resolveAt(ResolutionOutage.VAULT)
        }

        private fun resolveAt(backend: ResolutionOutage) {
            resolutionCalls[backend] = resolutionCallCount(backend) + 1
            if (outage != backend) return
            val ignored = when (backend) {
                ResolutionOutage.VAULT -> defect == PseudonymDefect.REID_UNAVAILABLE_IGNORED
                ResolutionOutage.KEY_PROVIDER -> defect == PseudonymDefect.REID_PROVIDER_DOWN_IGNORED
            }
            if (ignored) return
            if (defect == PseudonymDefect.REID_UNAVAILABLE_MARKS_USED) markUsed()
            denied(
                if (defect == PseudonymDefect.REID_UNAVAILABLE_WRONG_CODE) {
                    ErrorCode.REIDENTIFICATION_NOT_POSSIBLE
                } else {
                    ErrorCode.PSEUDONYMIZATION_UNAVAILABLE
                },
            )
        }

        fun reidentifiable() {
            if (defect == PseudonymDefect.REID_STABLE_AT_EXECUTE && found.attributeIds.any { it in target.stable }) {
                denied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE)
            }
            val lost = found.attributeIds.any { it in target.lost }
            if (!lost || defect == PseudonymDefect.REID_EXECUTE_LOST_PARTIAL) return
            if (defect == PseudonymDefect.REID_EXECUTE_LOST_MARKS_USED) markUsed()
            denied(
                if (defect == PseudonymDefect.REID_EXECUTE_LOST_WRONG_CODE) {
                    ErrorCode.REIDENTIFICATION_GRANT_INVALID
                } else {
                    ErrorCode.REIDENTIFICATION_NOT_POSSIBLE
                },
            )
        }

        fun markUsed() {
            grants[found.grantId] = state.copy(status = GrantStatus.USED, usedAt = now)
        }

        private fun probeBeforeState() {
            if (found.status != GrantStatus.APPROVED && outage != null) {
                try {
                    resolve()
                } catch (_: BlfException) {
                    // Die Gegenprobe behält den regulären Fehlercode der anschließenden Zustandsprüfung.
                }
            }
        }

        fun steps(): List<() -> Unit> = when (defect) {
            PseudonymDefect.REID_RESOLUTION_BEFORE_STATE_WITH_SAME_CODE ->
                listOf(::permission, ::owner, ::probeBeforeState, ::approved, ::resolve, ::reidentifiable)
            PseudonymDefect.REID_EXECUTE_STATE_BEFORE_PERMISSION ->
                listOf(::approved, ::permission, ::owner, ::resolve, ::reidentifiable)
            PseudonymDefect.REID_EXECUTE_STATE_BEFORE_OWNER ->
                listOf(::permission, ::approved, ::owner, ::resolve, ::reidentifiable)
            PseudonymDefect.REID_EXECUTE_LOST_BEFORE_OWNER ->
                listOf(::permission, ::resolve, ::reidentifiable, ::owner, ::approved)
            PseudonymDefect.REID_EXECUTE_LOST_BEFORE_STATE ->
                listOf(::permission, ::owner, ::resolve, ::reidentifiable, ::approved)
            PseudonymDefect.REID_UNAVAILABLE_BEFORE_PERMISSION ->
                listOf(::resolve, ::permission, ::owner, ::approved, ::reidentifiable)
            else -> listOf(::permission, ::owner, ::approved, ::resolve, ::reidentifiable)
        }
    }

    @Synchronized
    override fun execute(context: SecurityContext, grantId: UUID): ReidentifiedValues {
        admit(context, "execute", grantId = grantId)
        val anyTenant = defect == PseudonymDefect.REID_IGNORES_TENANT ||
            defect == PseudonymDefect.REID_EXECUTE_IGNORES_TENANT
        val grant = grantOf(context, grantId, anyTenant)
        if (defect == PseudonymDefect.REID_EXECUTE_OBSERVES_EXPIRY_BEFORE_PERMISSION) current(grant)
        val selected = if (defect == PseudonymDefect.REID_EXECUTE_BY_REQUESTER) {
            grants.values.lastOrNull {
                it.tenantId == grant.tenantId && it.objectRef != grant.objectRef &&
                    it.status == GrantStatus.APPROVED && isRequester(it, context)
            } ?: grant
        } else grant
        val execution = Execution(context, selected)
        execution.steps().forEach { it() }
        if (defect != PseudonymDefect.REID_EXECUTE_REPEATABLE) execution.markUsed()
        val attributes = if (defect == PseudonymDefect.REID_EXECUTE_ALL_ATTRIBUTES) {
            execution.target.clear.keys - execution.target.stable
        } else execution.state.attributeIds
        val values = attributes.filter { it !in execution.target.lost }
        return ReidentifiedValues(values.associateWith { ClearValue(execution.target.clear.getValue(it)) })
    }
}
