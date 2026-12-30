package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/** Unbekannte Urheber einer Neuberechnung (`RCG-CT-01`, SPEC-386 Nr. 3, SPEC-388 Nr. 1 b)). */
internal object RightsChangeGuardUnknownCases {
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val toJ = contractId(11)
    private val toH = contractId(12)
    private val toNobody = contractId(13)
    private val identityJ = contractId(21)
    private val identityH = contractId(22)
    private val identityQ = contractId(23)
    private const val STATE = "contract_state"
    private const val HOLDER = "contract_holder"
    private const val PERMISSION = "contract-open"
    private const val OPEN = "offen"
    private val h = ActorRecord("contract-issuer", "contract-h", identityH, identityH)
    private val restricted = h.copy(onlyBy = OnlyBy.Activation("contract-package"))
    private val advantage = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
    private val nobody = RightsCheck.Allow(emptySet(), emptyList())
    private val onlyH = RightsCheck.Allow(setOf(0), emptyList())

    /** Eine Zeile des Falls: Eingang und das erwartete Ergebnis; ohne [expected] genügt jedes `Allow`. */
    private class Row(
        val letter: String, val objectId: UUID, val actors: List<ActorRecord>, val unknown: Boolean,
        val expected: RightsCheck?, val value: String = OPEN, val tenantId: TenantId = A,
    )

    private val rows = listOf(
        Row("a", toJ, emptyList(), true, advantage),
        Row("b", toJ, listOf(h), true, advantage),
        Row("c", toJ, emptyList(), false, nobody),
        Row("d", toJ, listOf(h), false, onlyH),
        Row("e", toH, listOf(restricted), true, advantage),
        Row("f", toH, listOf(restricted), false, null),
        Row("g", toJ, listOf(h), true, onlyH, value = "anders"),
        Row("h", toJ, emptyList(), true, nobody, tenantId = B),
    )
    private val pathless = Row("i", toNobody, emptyList(), true, advantage)

    /**
     * `RCG-CT-01` (a) bis (j). Unter A führt der Weg von [toJ] zu J und von [toH] zu H, unter B von keinem Objekt zu
     * einer Identität; Q hält allein die Berechtigung der Erlaubnis ohne Weg, die (i) hinzunimmt. Der Fall nennt jede
     * abweichende Zeile.
     */
    fun unknownCauses(subject: RightsChangeGuardSubject) = with(subject) {
        val tenants = listOf(A, B)
        for (tenant in tenants) {
            for (id in listOf(toJ, toH, toNobody)) models.addInstance(instance(tenant, id, "zu"))
            for (id in listOf(identityJ, identityQ)) {
                models.addActor(tenant, ActorRecord("contract-issuer", "contract-$id", id, id))
            }
            models.addActor(tenant, h)
        }
        models.addRelation(A, RelationRef(HOLDER, toJ, identityJ))
        models.addRelation(A, RelationRef(HOLDER, toH, identityH))
        models.grantPermission(A, identityQ, PERMISSION)
        rejectContexts("ohne aktives Modell")
        for (tenant in tenants) models.allowReadWhen(tenant, RightsReadCondition(STATE, OPEN, relationTypeId = HOLDER))
        val deviations = rows.mapNotNull { deviation(it) }.toMutableList()
        models.allowReadWhen(A, RightsReadCondition(STATE, OPEN, permission = PERMISSION))
        deviation(pathless)?.let { deviations += it }
        oracle(deviations.isEmpty()) { "RCG-CT-01 weicht ab: ${deviations.joinToString("; ")}" }
        rejectContexts("mit aktivem Modell")
    }

    private fun RightsChangeGuardSubject.deviation(row: Row): String? {
        val actual = unitOfWork.execute(tenantScope(row.tenantId)) { tx ->
            locks.acquire(tx, row.tenantId)
            guard.check(tx, guard.open(tx, row.tenantId), change(row), row.actors)
        }
        val applied = row.unknown || row.actors.any { it.onlyBy == null }
        val met = matches(actual, row.expected, row.tenantId, applied)
        return if (met) null else "(${row.letter}) liefert $actual, erwartet ${row.expected ?: "Allow"}"
    }

    /** (j): `unknown` außerhalb von `RECALCULATION_WRITE` und `PROCESSING` ist ein Programmfehler. */
    private fun RightsChangeGuardSubject.rejectContexts(phase: String) {
        val contexts = listOf(
            RightsCheckContext.COMMAND, RightsCheckContext.PROCESS_REQUEST_DECISION,
            RightsCheckContext.CONFIRM_UNDETERMINED,
        )
        val change = change(rows.first())
        for (context in contexts) unitOfWork.inTenant(A) { tx ->
            locks.acquire(tx, A)
            val handle = guard.open(tx, A)
            accesses.expectHandleRejection(
                "(j) check mit unknown in $context $phase", A, toJ, identityH, h.issuer, h.principalId,
            ) { guard.check(tx, handle, change.copy(context = context), listOf(h)) }
        }
    }

    private fun change(row: Row) = RightsChange(
        at = Instant.parse("2030-01-02T00:00:00Z"),
        context = RightsCheckContext.RECALCULATION_WRITE,
        unknown = row.unknown,
        planned = PlannedChange(
            listOf(PlannedObjectChange(
                instance(row.tenantId, row.objectId, "zu"), instance(row.tenantId, row.objectId, row.value), emptyMap(),
            )),
            emptyList(),
        ),
        roles = emptyList(),
        assignments = emptyList(),
        records = emptyList(),
        identityMembership = IdentityMembershipChange(emptyList(), emptyList()),
        excludedRequestId = null,
        accessException = null,
    )

    private fun instance(tenantId: TenantId, id: UUID, state: String) =
        ObjectInstance(tenantId, id, OBJECT_TYPE, OBJECT_SCHEMA, 1, mapOf(STATE to TypedValue.Text(state)))
}
