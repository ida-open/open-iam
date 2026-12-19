package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.policy.ModelFixture.CASE
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PARENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.REQUEST
import io.github.pt9912.openiam.blf.policy.ModelFixture.STATE
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.identity
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.principal
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.request
import io.github.pt9912.openiam.blf.policy.ModelFixture.role
import io.github.pt9912.openiam.blf.policy.ModelFixture.state
import org.junit.jupiter.api.Test

/**
 * Die sieben Listen eines Prüffalls, die SPEC-384 Nr. 4 e) (5) als Mengen führt — `assignedTo`, `owners` (nach `issuer`
 * und `principalId`), `systemRoles`, `permissions` einer Rolle und von `call`, `proposedRelations` (nach
 * `relationTypeId` und `targetId`) und `reviewers` (nach `identityId`) —, über `PolicyModelCompiler.checkCandidate`.
 * Je Liste ist ein einfaches Element kein Verstoß und ein zweites gleiches einer am späteren Element; der Wert eines
 * `LIST`-Attributs ist keine Menge.
 */
class ModelCaseSetsTest {
    private val roles = "$STATE.roles[0]"
    private val resource = "$REQUEST.resource"

    private fun withState(state: Map<String, Any>) = check(model(cases = listOf(case(state = state))))

    private fun withCase(case: Map<String, Any>) = check(model(cases = listOf(case)))

    /** Anfrage `object.create` an einem neuen `document` mit [resource] als weiteren Feldern; erwartet `DENY`. */
    private fun creating(resource: Map<String, Any>): ModelCheckReport = withCase(
        case(
            expected = "DENY",
            request = request("object.create", mapOf("kind" to "NEW", "typeId" to "document") + resource),
        ),
    )

    private fun owner(principalId: String = "p", issuer: String = "i") =
        mapOf("issuer" to issuer, "principalId" to principalId)

    private fun relation(relationTypeId: String = "document_unit", target: Any = UNIT) =
        mapOf("relationTypeId" to relationTypeId, "targetId" to "$target")

    private fun campaign(vararg reviewers: Any) = state(identities = listOf(identity(), identity(OTHER_IDENTITY))) +
        ("records" to listOf(mapOf(
            "recordKind" to "CAMPAIGN", "recordId" to "00000000-0000-4000-8000-000000000061",
            "links" to mapOf("reviewers" to reviewers.map { mapOf("identityId" to "$it") }),
        )))

    private fun withCall(vararg permissions: String) =
        withCase(case() + ("call" to mapOf("time" to "2026-06-01T00:00:00Z", "permissions" to permissions.toList())))

    /**
     * Je Liste: verschiedene Elemente sind kein Verstoß, ein zweites gleiches ist einer am späteren Element; die
     * Listen vergleichen nach allen Feldern, die SPEC-384 Nr. 4 e) (5) nennt, und gleiche Werte nur eines davon sind
     * verschieden.
     *
     * @spec SPEC-384 Nr. 4 e) (5) sieben Listen als Mengen
     * @spec LH-FA-50 e)
     */
    @Test
    fun `jede der sieben Listen ist eine Menge`() {
        withState(state(roles = listOf(role(assignedTo = listOf(IDENTITY, OTHER_IDENTITY))),
            identities = listOf(identity(), identity(OTHER_IDENTITY)))).accepted()
        withState(state(roles = listOf(role(assignedTo = listOf(IDENTITY, IDENTITY)))))
            .rejected("$roles.assignedTo[1]")
        withState(state(roles = listOf(role(permissions = listOf(PERMISSION, "x"))))).accepted()
        withState(state(roles = listOf(role(permissions = listOf(PERMISSION, "x", PERMISSION)))))
            .rejected("$roles.permissions[2]")
        withState(state(roles = listOf(role() + ("owners" to listOf(owner(), owner("q"), owner("p", "j"))))))
            .accepted()
        withState(state(roles = listOf(role() + ("owners" to listOf(owner(), owner("q"), owner())))))
            .rejected("$roles.owners[2]")
        withState(state(principals = listOf(principal(systemRoles = listOf(SECURITY_OFFICER))))).accepted()
        withState(state(principals = listOf(principal(systemRoles = listOf(SECURITY_OFFICER, SECURITY_OFFICER)))))
            .rejected("$STATE.principals[0].systemRoles[1]")
        withCall("x", "y").accepted()
        withCall("x", "y", "x").rejected("$CASE.call.permissions[2]")
        creating(mapOf("proposedRelations" to listOf(relation(), relation(target = DOCUMENT)))).rejected(
            "$resource.proposedRelations[1].targetId",
        )
        creating(mapOf("proposedRelations" to listOf(relation(), relation("document_owner", IDENTITY)))).accepted()
        creating(mapOf("proposedRelations" to listOf(relation(), relation())))
            .rejected("$resource.proposedRelations[1]")
        withState(campaign(IDENTITY, OTHER_IDENTITY)).accepted()
        withState(campaign(IDENTITY, OTHER_IDENTITY, IDENTITY)).rejected("$STATE.records[0].links.reviewers[2]")
    }

    /**
     * `proposedRelations` vergleicht nach `relationTypeId` und `targetId` zusammen: gleiche Art mit anderem Ziel und
     * dasselbe Ziel über eine andere Art sind verschieden.
     *
     * @spec SPEC-384 Nr. 4 e) (5) proposedRelations nach relationTypeId und targetId
     */
    @Test
    fun `vorgeschlagene Beziehungen vergleichen Art und Ziel zusammen`() {
        val units = state(objects = listOf(obj("document", DOCUMENT), obj("org_unit", UNIT), obj("org_unit", PARENT)))
        check(model(cases = listOf(case(state = units, expected = "DENY", request = request(
            "object.create",
            mapOf(
                "kind" to "NEW", "typeId" to "document",
                "proposedRelations" to listOf(relation(), relation(target = PARENT)),
            ),
        ))))).accepted()
    }

    /**
     * Ein Element ohne Vergleichswert vergleicht nichts (SPEC-387 Nr. 9 b) (4)): Zwei gleiche ungültige Elemente
     * tragen je ihren eigenen Verstoß und keinen für das Doppel, ebenso eine Beziehung, deren `relationTypeId` ein
     * Verstoß ist, neben einer gleichen; und ein Verstoß an einem Element lässt das Doppel zweier anderer laufen.
     *
     * @spec SPEC-387 Nr. 9 b) (4) Doppel liest die verglichenen Felder
     */
    @Test
    fun `Doppel entfaellt ohne Vergleichswert`() {
        withState(state(roles = listOf(role(assignedTo = listOf(IDENTITY)) + ("assignedTo" to listOf("x", "x")))))
            .rejected(
                ModelFixture.violation("$roles.assignedTo[0]"), ModelFixture.violation("$roles.assignedTo[1]"),
            )
        creating(mapOf("proposedRelations" to listOf(relation("nope"), relation("nope")))).rejected(
            ModelFixture.violation("$resource.proposedRelations[0].relationTypeId"),
            ModelFixture.violation("$resource.proposedRelations[1].relationTypeId"),
        )
        withState(state(roles = listOf(role() + ("owners" to listOf(owner(), mapOf("issuer" to "i"), owner())))))
            .rejected(
                ModelFixture.violation("$roles.owners[1].principalId"), ModelFixture.violation("$roles.owners[2]"),
            )
        withCall("x", "x").rejected("$CASE.call.permissions[1]")
    }

    /**
     * Der Wert eines `LIST`-Attributs ist keine Menge: gleiche Elemente in `attributes` eines Objekts und in `proposed`
     * sind kein Verstoß (SPEC-384 Nr. 4 e) (5)).
     *
     * @spec SPEC-384 Nr. 4 e) (5) LIST-Wert ausgenommen
     */
    @Test
    fun `Wert eines LIST-Attributs darf gleiche Elemente tragen`() {
        val codes = obj("document", DOCUMENT, mapOf("codes" to listOf("1", "1")))
        withState(state(objects = listOf(codes, obj("org_unit", UNIT))))
            .accepted()
        creating(mapOf("proposed" to mapOf("codes" to listOf("2", "2")))).accepted()
    }

    private companion object {
        const val SECURITY_OFFICER = "security-officer"
    }
}
