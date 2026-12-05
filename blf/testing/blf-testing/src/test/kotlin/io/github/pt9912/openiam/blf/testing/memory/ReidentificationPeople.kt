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
 * (SPEC-346 Nr. 3 b), f)). Ohne [defect] gilt die Spezifikation.
 */
internal class ReidentificationPeople(private val defect: ReidentificationPersonDefect?) {
    private class Row(val assignment: IdentityAssignment, val identity: AssignedIdentity)

    /** Wahr, sobald die Identitätsverwaltung eingebunden ist (SPEC-348 Nr. 3). */
    var bound = false

    private val rows = HashMap<List<String>, Row>()
    private val personOf = HashMap<UUID, UUID>()
    private val personKinds = setOf(
        IdentityAssignment.ACTIVE_PERSON, IdentityAssignment.INACTIVE_PERSON, IdentityAssignment.LEAVING_PERSON,
    )

    private fun key(tenantId: String?, issuer: String, principalId: String) =
        listOf(tenantId.orEmpty(), issuer, principalId)

    private fun key(context: SecurityContext) = key(context.tenantId, context.issuer, context.principalId)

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

    fun assignment(context: SecurityContext) = rows[key(context)]?.assignment ?: IdentityAssignment.NONE

    /** Der Stand des Handelnden in der Transaktion der Handlung (SPEC-348 Nr. 4). */
    fun actor(context: SecurityContext): ActorRecord {
        val row = rows[key(context)]
        if (!bound || row == null || defect == ReidentificationPersonDefect.ACTOR_RECORD_PLAIN) {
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
        if (!bound || defect == ReidentificationPersonDefect.PERSON_UNCHECKED) return null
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
        val ofAssignment = rows[key(tenantId, record.issuer, record.principalId)]?.identity?.let { personOf[it.id] }
            .takeIf { defect != ReidentificationPersonDefect.PERSON_NO_PRINCIPAL_TODAY }
        return setOfNotNull(recorded, ofIdentity, ofAssignment)
    }

    private fun identities(tenantId: String, record: ActorRecord): Set<UUID> =
        setOfNotNull(record.identityId, rows[key(tenantId, record.issuer, record.principalId)]?.identity?.id)

    private val uncheckedOperation = mapOf(
        ReidentificationPersonDefect.MISMATCH_REQUEST_UNCHECKED to "request",
        ReidentificationPersonDefect.MISMATCH_READ_UNCHECKED to "read",
        ReidentificationPersonDefect.MISMATCH_DECIDE_UNCHECKED to "decide",
        ReidentificationPersonDefect.MISMATCH_EXECUTE_UNCHECKED to "execute",
    )

    /**
     * Löst die Identität auf, die [context] nennt (SPEC-346 Nr. 3 b), f)): Nennt er eine, die nicht die der Zuordnung
     * ist, ruft [effect] die Wirkung der Verletzung und die Operation endet mit `IDENTITY_CONTEXT_MISMATCH`.
     */
    fun resolve(context: SecurityContext, operation: String, effect: () -> Unit) {
        val named = context.identityId ?: return
        if (context.tenantId == null || accepts(context, named, operation)) return
        effect()
        throw BlfException(
            if (defect == ReidentificationPersonDefect.MISMATCH_WRONG_CODE) {
                ErrorCode.ACCESS_DENIED
            } else {
                ErrorCode.IDENTITY_CONTEXT_MISMATCH
            },
        )
    }

    private fun accepts(context: SecurityContext, named: String, operation: String): Boolean {
        val row = rows[key(context)]
        val assigned = bound && row != null && row.identity.id.toString() == named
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
