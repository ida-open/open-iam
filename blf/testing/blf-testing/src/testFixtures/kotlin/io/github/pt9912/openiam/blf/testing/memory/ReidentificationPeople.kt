package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.AssignedIdentity
import io.github.pt9912.openiam.blf.testing.IdentityAssignment
import java.util.UUID

/**
 * Zuordnungen von Principals zu Identitäten und ihre Personen hinter `MemoryReidentification`: der Stand des
 * Handelnden (SPEC-348 Nr. 4), der Vergleich der Personen (Nr. 5) und die Auflösung der genannten Identität
 * (SPEC-346 Nr. 3 a) bis d), f)). Ohne [defect] gilt die Spezifikation.
 */
class ReidentificationPeople(private val defect: ReidentificationPersonDefect?) {
    private class Row(val assignment: IdentityAssignment, val identity: AssignedIdentity)

    /** Wahr, sobald die Identitätsverwaltung eingebunden ist (SPEC-348 Nr. 3). */
    var bound = false

    private val rows = HashMap<List<String>, Row>()

    var lookupCount = 0L
        private set
    private val personOf = HashMap<UUID, UUID>()
    private val personKinds = setOf(
        IdentityAssignment.ACTIVE_PERSON, IdentityAssignment.INACTIVE_PERSON, IdentityAssignment.LEAVING_PERSON,
    )

    private fun key(tenantId: String?, issuer: String, principalId: String) =
        listOf(tenantId.orEmpty(), issuer, principalId)

    private fun key(context: SecurityContext) = key(context.tenantId, context.issuer, context.principalId)

    private fun lookup(tenantId: String?, issuer: String, principalId: String): Row? {
        lookupCount++
        return rows[key(tenantId, issuer, principalId)]
    }

    private fun lookup(context: SecurityContext) = lookup(context.tenantId, context.issuer, context.principalId)

    /** Zugriff der Gegenprobe bei fehlendem Mandanten. Der Rückführungsbefehl weist auch danach ab. */
    fun lookupBeforeTenant(context: SecurityContext) {
        lookup(context)
    }

    /** Ordnet [context] die Identität [identity] zu; eine Identität hat eine Person, die letzte Angabe gilt. */
    fun assign(context: SecurityContext, assignment: IdentityAssignment, identity: AssignedIdentity) {
        if (assignment == IdentityAssignment.NONE) {
            rows.remove(key(context))
            return
        }
        require(assignment !in personKinds || identity.personId == identity.id) {
            "eine Identität der Art PERSON ist ihre eigene Person (SPEC-348 Nr. 5)"
        }
        rows[key(context)] = Row(assignment, identity)
        personOf[identity.id] = identity.personId
    }

    fun assignment(context: SecurityContext) = lookup(context)?.assignment ?: IdentityAssignment.NONE

    /**
     * Die Bedingung entscheidender Handlungen (SPEC-348 Nr. 2), allein bei eingebundener Identitätsverwaltung: ohne
     * Zuordnung `IDENTITY_CONTEXT_MISSING`, mit einer, die sie nicht erfüllt, `ACCESS_DENIED`; [pseudonym] ist die
     * eingespielte Verletzung der Bedingung.
     */
    fun requireCondition(context: SecurityContext, pseudonym: PseudonymDefect?) {
        if (pseudonym == PseudonymDefect.REID_IDENTITY_UNCHECKED) return
        if (!bound && pseudonym != PseudonymDefect.REID_IDENTITY_CHECKED_UNBOUND) return
        val assignment = assignment(context)
        if (assignment == IdentityAssignment.ACTIVE_PERSON || acceptsByDefect(assignment, pseudonym)) return
        val code = if (assignment == IdentityAssignment.NONE) ErrorCode.IDENTITY_CONTEXT_MISSING
        else ErrorCode.ACCESS_DENIED
        throw BlfException(code)
    }

    private fun acceptsByDefect(assignment: IdentityAssignment, pseudonym: PseudonymDefect?): Boolean =
        when (assignment) {
            IdentityAssignment.INACTIVE_PERSON -> pseudonym == PseudonymDefect.REID_IDENTITY_INACTIVE_ACCEPTED
            IdentityAssignment.LEAVING_PERSON -> pseudonym == PseudonymDefect.REID_IDENTITY_LEAVING_ACCEPTED
            IdentityAssignment.ACTIVE_SERVICE -> pseudonym == PseudonymDefect.REID_IDENTITY_ANY_KIND
            IdentityAssignment.ABSENT_IN_TENANT -> pseudonym == PseudonymDefect.REID_IDENTITY_ABSENT_ACCEPTED
            else -> false
        }

    /** Der Stand des Handelnden in der Transaktion der Handlung (SPEC-348 Nr. 4). */
    fun actor(context: SecurityContext): ActorRecord {
        val row = if (bound) lookup(context) else null
        if (row == null || defect == ReidentificationPersonDefect.ACTOR_RECORD_PLAIN) {
            return ActorRecord(context.issuer, context.principalId)
        }
        val person = when (defect) {
            ReidentificationPersonDefect.ACTOR_PERSON_IS_IDENTITY -> row.identity.id
            else -> personOf.getValue(row.identity.id)
        }
        return ActorRecord(context.issuer, context.principalId, row.identity.id, person)
    }

    /**
     * Der Code, mit dem die Freigabe abgewiesen wird, weil [approver] dieselbe Person ist wie der Anfordernde [asked]
     * des Mandanten [tenantId] (SPEC-348 Nr. 5), oder `null`.
     */
    fun sameActor(tenantId: String, asked: ActorRecord, approver: SecurityContext): ErrorCode? {
        if (!bound && defect != ReidentificationPersonDefect.PERSON_CHECKED_UNBOUND) return null
        if (defect == ReidentificationPersonDefect.PERSON_UNCHECKED) return null
        val now = actor(approver)
        val same = when (defect) {
            ReidentificationPersonDefect.PERSON_BY_IDENTITY ->
                identities(tenantId, asked).intersect(identities(tenantId, now)).isNotEmpty()
            ReidentificationPersonDefect.PERSON_ANY_ASSIGNED_DENIED ->
                asked.identityId != null && now.identityId != null
            else -> persons(tenantId, asked).intersect(persons(tenantId, now)).isNotEmpty()
        }
        return when {
            !same -> null
            defect == ReidentificationPersonDefect.PERSON_WRONG_CODE -> ErrorCode.ACCESS_DENIED
            else -> ErrorCode.REIDENTIFICATION_DENIED
        }
    }

    /** Die Personen von [record] nach SPEC-348 Nr. 5: festgehalten, heutige der Identität, heutige der Zuordnung. */
    private fun persons(tenantId: String, record: ActorRecord): Set<UUID> {
        val recorded = record.personId.takeIf { defect != ReidentificationPersonDefect.PERSON_NOT_RECORDED }
        val ofIdentity = record.identityId?.let { personOf[it] }
            .takeIf { defect != ReidentificationPersonDefect.PERSON_NO_IDENTITY_TODAY }
        val ofAssignment = lookup(tenantId, record.issuer, record.principalId)?.identity?.let { personOf[it.id] }
            .takeIf { defect != ReidentificationPersonDefect.PERSON_NO_PRINCIPAL_TODAY }
        return setOfNotNull(recorded, ofIdentity, ofAssignment)
    }

    private fun identities(tenantId: String, record: ActorRecord): Set<UUID> =
        setOfNotNull(record.identityId, lookup(tenantId, record.issuer, record.principalId)?.identity?.id)

    private val uncheckedOperation = mapOf(
        ReidentificationPersonDefect.MISMATCH_REQUEST_UNCHECKED to "request",
        ReidentificationPersonDefect.MISMATCH_READ_UNCHECKED to "read",
        ReidentificationPersonDefect.MISMATCH_DECIDE_UNCHECKED to "decide",
        ReidentificationPersonDefect.MISMATCH_EXECUTE_UNCHECKED to "execute",
    )

    /** Vergleicht die genannte Identität vor der Prüfung des zugeordneten Datensatzes (SPEC-346 Nr. 3 b) bis d)). */
    fun resolve(context: SecurityContext, operation: String, pseudonym: PseudonymDefect?, effect: () -> Unit) {
        if (context.tenantId == null) return
        val row = if (bound) lookup(context) else null
        val assignment = row?.assignment ?: IdentityAssignment.NONE
        if (defect != null && defect == statusBeforeNamed[assignment]) requireUsableAssignment(assignment, pseudonym)
        val named = context.identityId
        if (named != null && !accepts(row, named, operation)) {
            effect()
            throw BlfException(
                if (defect == ReidentificationPersonDefect.MISMATCH_WRONG_CODE) ErrorCode.ACCESS_DENIED
                else ErrorCode.IDENTITY_CONTEXT_MISMATCH,
            )
        }
        requireUsableAssignment(assignment, pseudonym)
    }

    private val statusBeforeNamed = mapOf(
        IdentityAssignment.ABSENT_IN_TENANT to ReidentificationPersonDefect.ABSENT_BEFORE_NAMED,
        IdentityAssignment.INACTIVE_PERSON to ReidentificationPersonDefect.INACTIVE_BEFORE_NAMED,
    )

    private val statusUnchecked = mapOf(
        IdentityAssignment.ABSENT_IN_TENANT to ReidentificationPersonDefect.ABSENT_STATUS_UNCHECKED,
        IdentityAssignment.INACTIVE_PERSON to ReidentificationPersonDefect.INACTIVE_STATUS_UNCHECKED,
    )

    private val unusable = setOf(
        IdentityAssignment.ABSENT_IN_TENANT, IdentityAssignment.INACTIVE_PERSON, IdentityAssignment.LEAVING_PERSON,
    )

    private fun requireUsableAssignment(assignment: IdentityAssignment, pseudonym: PseudonymDefect?) {
        if (assignment !in unusable || acceptsByDefect(assignment, pseudonym)) return
        if (defect != null && defect == statusUnchecked[assignment]) return
        val code = if (assignment == IdentityAssignment.INACTIVE_PERSON &&
            pseudonym == PseudonymDefect.REID_IDENTITY_INACTIVE_MISSING_CODE) ErrorCode.IDENTITY_CONTEXT_MISSING
        else ErrorCode.ACCESS_DENIED
        throw BlfException(code)
    }

    private fun accepts(row: Row?, named: String, operation: String): Boolean {
        val assigned = row?.identity?.id?.toString() == named
        return when (defect) {
            ReidentificationPersonDefect.MISMATCH_UNCHECKED -> true
            ReidentificationPersonDefect.MISMATCH_UNBOUND_ACCEPTED -> !bound || assigned
            ReidentificationPersonDefect.MISMATCH_NO_ROW_ACCEPTED -> row == null || assigned
            ReidentificationPersonDefect.MISMATCH_BY_PERSON -> assigned || samePersonAs(row, named)
            ReidentificationPersonDefect.MISMATCH_REJECTS_ASSIGNED -> false
            else -> assigned || uncheckedOperation[defect] == operation
        }
    }

    private fun samePersonAs(row: Row?, named: String): Boolean {
        val namedId = runCatching { UUID.fromString(named) }.getOrNull() ?: return false
        return bound && row != null && personOf[namedId] != null && personOf[namedId] == personOf[row.identity.id]
    }
}
