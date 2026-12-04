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
import io.github.pt9912.openiam.blf.testing.AssignedIdentity
import io.github.pt9912.openiam.blf.testing.IdentityAssignment
import io.github.pt9912.openiam.blf.testing.ReidentificationFixture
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
) : ReidentificationPort, ReidentificationFixture {
    private class Stored(
        val tenantId: TenantId,
        val ref: GrantObject,
        val clear: Map<String, String>,
        val stable: Set<String>,
        val lost: MutableSet<String> = HashSet(),
    )

    private var now = Instant.parse("2030-06-01T00:00:00Z")
    private var ready = true
    private var outage: ResolutionOutage? = null
    private val people = ReidentificationPeople(personDefect)
    private var counter = 0L
    private val objects = ArrayList<Stored>()
    private val grants = LinkedHashMap<UUID, ReidentificationGrant>()

    @Synchronized
    override fun tokenizedObject(tenantId: TenantId, plain: Map<String, String>): GrantObject =
        GrantObject("contract-type", UUID(5L, ++counter)).also { objects += Stored(tenantId, it, plain, emptySet()) }

    @Synchronized
    override fun stableObject(tenantId: TenantId, attributeId: String, plain: String): GrantObject =
        GrantObject("contract-type", UUID(5L, ++counter)).also {
            objects += Stored(tenantId, it, mapOf(attributeId to plain), setOf(attributeId))
        }

    @Synchronized
    override fun mixedObject(
        tenantId: TenantId,
        tokenized: Map<String, String>,
        stable: Map<String, String>,
    ): GrantObject = GrantObject("contract-type", UUID(5L, ++counter)).also {
        objects += Stored(tenantId, it, tokenized + stable, stable.keys.toSet())
    }

    @Synchronized
    override fun makeNotReidentifiable(objectRef: GrantObject, attributeId: String) {
        objects.first { it.ref == objectRef }.lost += attributeId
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
        val permissionFirst = personDefect == ReidentificationPersonDefect.MISMATCH_AFTER_PERMISSION ||
            (personDefect != null && personDefect == permissionBeforeIdentity[operation])
        if (permissionFirst && context.identityId != null) requireAnyPermission(context)
        if (!identityFirst) resolveIdentity(context, operation, commandId, grantId)
    }

    /** Die genannte Identität des Kontexts, vor der Berechtigung jeder Operation (SPEC-346 Nr. 3 b)). */
    private fun resolveIdentity(context: SecurityContext, operation: String, commandId: String?, grantId: UUID?) =
        people.resolve(context, operation) { mismatchEffect(context, operation, commandId, grantId) }

    /** Die Wirkung, die eine Verletzung der Abweisung wegen der genannten Identität der Operation gibt. */
    private fun mismatchEffect(context: SecurityContext, operation: String, commandId: String?, grantId: UUID?) {
        val grant = grantId?.let { grants[it] }
        when {
            operation == "request" && personDefect == ReidentificationPersonDefect.MISMATCH_REQUEST_RECORDED ->
                commands[recordKey(context, operation, commandId.orEmpty())] = Recorded("mismatch", null, now)
            grant != null && operation == "decide" &&
                personDefect == ReidentificationPersonDefect.MISMATCH_DECIDE_APPLIES ->
                grants[grant.grantId] = grant.copy(status = GrantStatus.APPROVED, approvedBy = actor(context))
            grant != null && operation == "execute" &&
                personDefect == ReidentificationPersonDefect.MISMATCH_EXECUTE_USES ->
                grants[grant.grantId] = grant.copy(status = GrantStatus.USED, usedAt = now)
        }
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

    /**
     * Die Bedingung entscheidender Handlungen (SPEC-348 Nr. 2), allein bei eingebundener Identitätsverwaltung: ohne
     * Zuordnung `IDENTITY_CONTEXT_MISSING`, mit einer, die sie nicht erfüllt, `ACCESS_DENIED`.
     */
    private fun requireIdentity(context: SecurityContext) {
        if (defect == PseudonymDefect.REID_IDENTITY_UNCHECKED) return
        if (!people.bound && defect != PseudonymDefect.REID_IDENTITY_CHECKED_UNBOUND) return
        val assignment = people.assignment(context)
        val accepted = when (assignment) {
            IdentityAssignment.ACTIVE_PERSON -> true
            IdentityAssignment.NONE -> false
            IdentityAssignment.INACTIVE_PERSON -> defect == PseudonymDefect.REID_IDENTITY_INACTIVE_ACCEPTED
            IdentityAssignment.LEAVING_PERSON -> defect == PseudonymDefect.REID_IDENTITY_LEAVING_ACCEPTED
            IdentityAssignment.ACTIVE_SERVICE -> defect == PseudonymDefect.REID_IDENTITY_ANY_KIND
            IdentityAssignment.ABSENT_IN_TENANT -> defect == PseudonymDefect.REID_IDENTITY_ABSENT_ACCEPTED
        }
        if (accepted) return
        val missing = assignment == IdentityAssignment.NONE ||
            defect == PseudonymDefect.REID_IDENTITY_INACTIVE_MISSING_CODE
        denied(if (missing) ErrorCode.IDENTITY_CONTEXT_MISSING else ErrorCode.ACCESS_DENIED)
    }

    private fun tenantOf(context: SecurityContext) =
        TenantId(context.tenantId ?: denied(ErrorCode.TENANT_CONTEXT_MISSING))

    private fun require(context: SecurityContext, permission: String) {
        if (permission !in context.permissions) denied(ErrorCode.ACCESS_DENIED)
    }

    private fun actor(context: SecurityContext) = people.actor(context)

    private fun requireRead(context: SecurityContext) {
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
            denied(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val key = recordKey(context, operation, commandId)
        val recorded = commands[key]?.takeIf { !expired(it) }
        if (recorded != null && defect != PseudonymDefect.REID_COMMAND_ID_IGNORED) {
            return repeated(recorded, content, recheck)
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
        return !recorded.createdAt.plus(retention).isAfter(now)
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
    private fun <T> repeated(recorded: Recorded, content: String, recheck: () -> Unit): T {
        val permissionFirst = defect == PseudonymDefect.REID_REPEAT_PERMISSION_BEFORE_CONTENT
        if (permissionFirst) recheckRepetition(recheck)
        if (recorded.content != content && defect != PseudonymDefect.REID_COMMAND_CONFLICT_IGNORED) {
            denied(ErrorCode.COMMAND_ID_CONFLICT)
        }
        if (!permissionFirst) recheckRepetition(recheck)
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
    private fun current(grant: ReidentificationGrant, atLimitValid: Boolean = false): ReidentificationGrant {
        if (!lapsed(grant, atLimitValid)) return grant
        if (defect == PseudonymDefect.REID_EXPIRED_NOT_MARKED) return grant
        return grant.copy(status = GrantStatus.EXPIRED).also { grants[it.grantId] = it }
    }

    private fun requireReidentifiable(target: Stored, attributeIds: List<String>) {
        if (attributeIds.any { it in target.lost }) denied(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE)
    }

    /** Wahr, wenn `request` die angeforderten Attribute als stabil abweist, nach der Lesart der Verletzung. */
    private fun rejectsAsStable(target: Stored, attributeIds: List<String>) = when (defect) {
        PseudonymDefect.REID_STABLE_REIDENTIFIED, PseudonymDefect.REID_STABLE_AT_EXECUTE -> false
        PseudonymDefect.REID_STABLE_ALL_ONLY -> attributeIds.all { it in target.stable }
        PseudonymDefect.REID_STABLE_BY_OBJECT -> target.stable.isNotEmpty()
        else -> attributeIds.any { it in target.stable }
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
            require(context, REQUEST)
            if (defect != PseudonymDefect.REID_REPEAT_SKIPS_READ_RIGHT) requireRead(context)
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
        requireRead(context)
        if (defect == PseudonymDefect.REID_IDENTITY_ON_REQUEST) requireIdentity(context)
        val tenantId = tenantOf(context)
        val ignoreTenant = defect == PseudonymDefect.REID_OBJECT_TENANT_IGNORED
        val target = objects.firstOrNull {
            (ignoreTenant || it.tenantId == tenantId) && it.ref == GrantObject(typeId, objectId)
        } ?: denied(ErrorCode.ACCESS_DENIED)
        if (!attributeIds.all { it in target.clear }) denied(ErrorCode.SCHEMA_VALIDATION_FAILED)
        if (rejectsAsStable(target, attributeIds)) {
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
            tenantId, grantId, target.ref, attributeIds, purpose, actor(context), null, GrantStatus.REQUESTED, now,
            null, now.plus(grantTtl), null,
        )
        return grantId
    }

    @Synchronized
    override fun read(context: SecurityContext, grantId: UUID): ReidentificationGrant {
        admit(context, "read", grantId = grantId)
        val grant = current(grantOf(context, grantId))
        val ownRequest = REQUEST in context.permissions && isRequester(grant, context)
        if (!ownRequest && APPROVE !in context.permissions && defect != PseudonymDefect.REID_READ_WITHOUT_PERMISSION) {
            denied(ErrorCode.ACCESS_DENIED)
        }
        return grant
    }

    @Synchronized
    override fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision, commandId: String) {
        admit(context, "decide", commandId, grantId)
        val recheck = {
            require(context, APPROVE)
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
        val grant = grantOf(context, grantId)
        val approving = decision == GrantDecision.APPROVE
        val demandsIdentity = approving || defect == PseudonymDefect.REID_IDENTITY_ON_REJECT
        val at = identityStep()
        fun identity(step: IdentityStep) {
            if (step == at && demandsIdentity) requireIdentity(context)
        }
        identity(IdentityStep.BEFORE_PERMISSION)
        if (defect != PseudonymDefect.REID_DECIDE_WITHOUT_PERMISSION) require(context, APPROVE)
        val state = current(grant, atLimitValid(approving))
        identity(IdentityStep.BEFORE_STATE)
        if (!open(state, approving)) denied(ErrorCode.REIDENTIFICATION_GRANT_INVALID)
        val personEarly = personDefect == ReidentificationPersonDefect.PERSON_BEFORE_CONDITION
        if (personEarly) requireOtherPerson(state, context)
        identity(IdentityStep.AFTER_STATE)
        if (isRequester(state, context) && defect != PseudonymDefect.REID_SELF_APPROVAL) {
            denied(ErrorCode.REIDENTIFICATION_DENIED)
        }
        if (!personEarly) requireOtherPerson(state, context)
        identity(IdentityStep.AFTER_FOUR_EYES)
        if (defect == PseudonymDefect.REID_DECIDE_REJECTS_LOST) {
            requireReidentifiable(objects.first { it.ref == state.objectRef }, state.attributeIds)
        }
        grants[grantId] = if (!approving) {
            state.copy(status = GrantStatus.REJECTED)
        } else {
            val expiry = if (defect == PseudonymDefect.REID_EXPIRY_FROM_REQUEST) state.expiresAt else now.plus(grantTtl)
            state.copy(status = GrantStatus.APPROVED, approvedBy = actor(context), approvedAt = now, expiresAt = expiry)
        }
    }

    /** Die Prüfungen von `execute` (SPEC-239 Nr. 4 b)); die Verletzungen ändern ihre Reihenfolge und ihre Codes. */
    private inner class Execution(val context: SecurityContext, val found: ReidentificationGrant) {
        var state = found
        val target = objects.first { it.ref == found.objectRef }

        fun permission() {
            require(context, REQUEST)
            requireRead(context)
            if (defect == PseudonymDefect.REID_IDENTITY_ON_EXECUTE) requireIdentity(context)
        }

        fun owner() {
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
            state = if (defect == PseudonymDefect.REID_EXECUTE_IGNORES_EXPIRY) found else current(found)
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

        /** Die Auflösung des Klartexts: ein Aufruf von Tresor und Provider, der ausfällt (SPEC-236 Nr. 5). */
        fun resolve() {
            val down = outage ?: return
            val ignored = when (down) {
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

        fun steps(): List<() -> Unit> = when (defect) {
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
        val execution = Execution(context, grantOf(context, grantId, anyTenant))
        execution.steps().forEach { it() }
        if (defect != PseudonymDefect.REID_EXECUTE_REPEATABLE) execution.markUsed()
        val values = execution.state.attributeIds.filter { it !in execution.target.lost }
        return ReidentifiedValues(values.associateWith { ClearValue(execution.target.clear.getValue(it)) })
    }
}
