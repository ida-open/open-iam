package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.PolicyQueryListCases.OK
import io.github.pt9912.openiam.blf.testing.PolicyQueryListCases.OWN_IDENTITY
import io.github.pt9912.openiam.blf.testing.PolicyQueryListCases.allowance
import io.github.pt9912.openiam.blf.testing.PolicyQueryListCases.expectPage
import io.github.pt9912.openiam.blf.testing.PolicyQueryListCases.ids

/**
 * `PQP-SC-39`, `-40` und `-46` bis `-49`: `complete`, Reihenfolge von `policy.query`, Form und `limit` und `identities`
 * ohne aktives Modell, je für beide Listen mit demselben Aufbau (SPEC-387 Nr. 11 a), f), g)).
 */
internal object PolicyQueryListOrderCases {
    /**
     * `complete` ist wahr genau dann, wenn die Frage über den Handelnden geht, auch wenn keine Regel `call.*` oder
     * `principal.*` liest und `unconsidered` leer ist: Über eine abwesende Identität ist es falsch, bei `objects` über
     * `SELF` und über die eigene Identität des Aufrufers wahr; `identities` fragt nach Identitäten, `complete` ist
     * falsch, auch wenn der Aufrufer der einzige Kandidat ist.
     */
    fun completeFollowsTheActor(kind: PolicyQueryKind) {
        val first = if (kind is IdentitiesKind) 1L else 3L
        kind.candidates(1L..first)
        val active = kind.activate(kind.readable(), kind.decide(OK, allowance))
        val none = emptyList<String>()
        expectPage("abwesende Identität", kind.list(), kind.ids(1L..first), false, none, active)
        if (kind is IdentitiesKind) {
            kind.candidates(2L..3L)
            expectPage("Identitäten neben dem ersten", kind.list(), kind.ids(1, 2, 3), false, none, active)
            kind.callerIs(1L)
            val own = kind.activate(kind.readable(setOf(1L)), kind.decide(OK, allowance), packageId = "own-only")
            expectPage("Aufrufer als einziger Kandidat", kind.list(), kind.ids(1L), false, none, own)
        }
        if (kind is ObjectsKind) {
            expectPage("Handelnder", kind.list(ListCall(self = true)), kind.ids(1, 2, 3), true, none, active)
            kind.callerIs(OWN_IDENTITY)
            expectPage("eigene Identität", kind.list(ListCall(own = true)), kind.ids(1, 2, 3), true, none, active)
        }
    }

    /**
     * Die Berechtigung des Aufrufs geht der Form voraus: ohne `policy.query` am Identitätsobjekt bzw. Zielobjekt ist
     * die Abfrage über andere auch mit `limit` 0, über der Grenze oder fehlender `attributeId` `ACCESS_DENIED`; mit
     * ihr ist es `SCHEMA_VALIDATION_FAILED`. `objects` über `SELF` braucht sie nicht und ist mit `limit` 0
     * `SCHEMA_VALIDATION_FAILED`; `limit` 1 und die Grenze sind zulässig.
     */
    fun checksPolicyQueryBeforeTheForm(kind: PolicyQueryKind) {
        kind.candidates(1L..2L)
        val max = kind.setup.fixture.maxLimit
        kind.setup.activate(kind.readable(), kind.decide(OK, allowance), granted = false, packageId = "no-query")
        for (limit in listOf(0, max + 1)) {
            expectDenied("Liste ohne policy.query mit limit $limit") { kind.list(ListCall(limit = limit)) }
        }
        expectDenied("Liste ohne policy.query ohne attributeId") { kind.list(ListCall(action = ATTRIBUTE_READ)) }
        if (kind is ObjectsKind) {
            expectInvalid("Liste über SELF mit limit 0") { kind.list(ListCall(self = true, limit = 0)) }
        }
        kind.activate(kind.readable(), kind.decide(OK, allowance), packageId = "with-query")
        for (limit in listOf(0, max + 1)) {
            expectInvalid("Liste mit policy.query mit limit $limit") { kind.list(ListCall(limit = limit)) }
        }
        expectInvalid("Liste mit policy.query ohne attributeId") { kind.list(ListCall(action = ATTRIBUTE_READ)) }
        for (limit in listOf(1, max)) {
            oracle(kind.list(ListCall(limit = limit)).items.isNotEmpty()) { "Liste mit limit $limit ist leer" }
        }
    }

    /**
     * Ohne aktives Modell ist jede Entscheidung `DENY`, auch `policy.query` am Zielobjekt: `identities` und `objects`
     * über eine andere Identität sind `ACCESS_DENIED`, keine leere Liste; eine leere Liste ohne `model` gibt es allein
     * für `objects` über den Aufrufer.
     */
    fun refusesAListWithoutAnActiveModel(kind: PolicyQueryKind) {
        kind.candidates(1L..2L)
        expectDenied("Liste ohne aktives Modell") { kind.list() }
        if (kind is ObjectsKind) {
            val own = kind.list(ListCall(self = true))
            oracle(own.items.isEmpty() && own.model == null) {
                "Liste über SELF ohne Modell: ${own.items}, ${own.model}"
            }
        }
    }

    private const val ATTRIBUTE_READ = "attribute.read"
}
