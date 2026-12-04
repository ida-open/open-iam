package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QueryRequest
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.testing.PolicyQueryCheckCases.ask
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE
import java.util.UUID

/**
 * `PQP-SC-44` und `PQP-SC-45`: Form von `check` und `explain` und ihre Reihenfolge zu `policy.query`
 * (SPEC-387 Nr. 11 e), f)).
 */
internal object PolicyQueryFormCases {
    private const val READ = "object.read"
    private const val OWN = 1L
    private const val PERMITTED = 2L
    private const val REFUSED = 3L
    private val self = QuerySubject.Self

    private fun who(number: Long) = QuerySubject.Identity(identityOf(number))

    private fun request(
        action: String,
        attributeId: String? = null,
        relationTypeId: String? = null,
        targetId: UUID? = null,
        asked: QuerySubject = self,
    ) = QueryRequest(
        asked, action,
        Resource(
            ResourceKind.OBJECT, TYPE, contractId(1), attributeId = attributeId, relationTypeId = relationTypeId,
            targetId = targetId,
        ),
    )

    /**
     * Eine Anfrage ohne `attributeId` bei `attribute.*` und `calculated.value.*` sowie ohne `relationTypeId` oder
     * `targetId` bei `relation.*` ist ein Fehler des Aufrufs: `check` und `explain` enden mit
     * `SCHEMA_VALIDATION_FAILED`, auch wenn die übrigen Einträge von `check` gültig sind; mit allen Angaben wird der
     * Eintrag entschieden.
     */
    fun rejectsARequestWithoutItsFields(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        activate(allowance("a-read", READ), granted = false)
        val valid = ask(self, READ)
        val target = contractId(TARGET)
        val bare = listOf(
            "attribute.read", "attribute.write", "calculated.value.read",
        ).map { it to request(it) } + listOf(
            "relation.create ohne relationTypeId" to request("relation.create", targetId = target),
            "relation.delete ohne targetId" to request("relation.delete", relationTypeId = "member"),
            "relation.create ohne beides" to request("relation.create"),
        )
        for ((what, entry) in bare) {
            expectInvalid("check mit $what unter gültigen Einträgen") {
                port.check(caller, listOf(valid, entry, valid))
            }
            expectInvalid("explain mit $what") { port.explain(caller, entry) }
        }
        val complete = listOf(
            request("attribute.read", attributeId = "a"), request("calculated.value.read", attributeId = "a"),
            request("relation.create", relationTypeId = "member", targetId = target),
        )
        val found = port.check(caller, complete)
        oracle(found.size == complete.size && found.all { it.code == null }) {
            "check mit allen Angaben liefert $found"
        }
        complete.forEach { port.explain(caller, it) }
    }

    /**
     * Die Berechtigung des Aufrufs geht der Form voraus: `explain` über eine andere Identität ohne `policy.query` ist
     * `ACCESS_DENIED`, mit ihr und über `SELF` `SCHEMA_VALIDATION_FAILED`. Bei `check` gilt `policy.query` je Eintrag
     * (ein Eintrag ohne sie ist `DENY` mit `ACCESS_DENIED`); die Form gilt dem ganzen Aufruf und geht allen Einträgen
     * voraus, gleich ob ein Eintrag ohne `policy.query` davor oder danach steht.
     */
    fun checksPolicyQueryBeforeTheForm(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        listOf(OWN, PERMITTED, REFUSED).forEach { fixture.addIdentity(tenantId, identityOf(it)) }
        activate(allowance("a-read", READ), queryGrant(PERMITTED), granted = false)
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val bare = { asked: QuerySubject -> request("attribute.read", asked = asked) }
        expectDenied("explain über eine Identität ohne policy.query mit fehlender attributeId") {
            port.explain(me, bare(who(REFUSED)))
        }
        expectInvalid("explain über eine Identität mit policy.query mit fehlender attributeId") {
            port.explain(me, bare(who(PERMITTED)))
        }
        expectInvalid("explain über SELF mit fehlender attributeId") { port.explain(me, bare(self)) }
        val refused = ask(who(REFUSED), READ)
        expectInvalid("check mit einem Eintrag ohne policy.query vor der fehlenden attributeId") {
            port.check(me, listOf(refused, bare(who(PERMITTED))))
        }
        expectInvalid("check mit einem Eintrag ohne policy.query nach der fehlenden attributeId") {
            port.check(me, listOf(bare(who(PERMITTED)), refused))
        }
        val single = port.check(me, listOf(refused)).single()
        oracle(single.outcome == QueryOutcome.DENY && single.code == ErrorCode.ACCESS_DENIED) {
            "check eines Eintrags ohne policy.query: $single"
        }
    }

    private const val TARGET = 7L
}
