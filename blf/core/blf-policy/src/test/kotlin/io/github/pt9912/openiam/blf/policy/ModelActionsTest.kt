package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.policy.ModelFixture.REQUEST
import io.github.pt9912.openiam.blf.policy.ModelFixture.RULE
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.objectResource
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.request
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Die Menge der Aktionen nach SPEC-383 und ihre Passung zur Ressource einer Regel (SPEC-384 Nr. 1 und Nr. 3) und zur
 * Anfrage eines Prüffalls (SPEC-384 Nr. 4 e) (3)), geprüft über `PolicyModelCompiler.checkCandidate`. Die Klasse führt
 * die Spalte „Ressource“ der Tabelle von SPEC-383 als eigene Liste; ein Fall je Aktion und Ressourcenart.
 */
class ModelActionsTest {
    /** Spalte „Ressource“ von SPEC-383 je Aktion. */
    private val expected: Map<String, String> = buildMap {
        listOf(
            "object.read", "object.create", "object.update", "object.delete", "policy.query", "recalculation.resume",
            "causes.unknown.read", "causes.confirm.propose", "causes.confirm.approve", "provisioning.order.read",
            "provisioning.order.decide", "provisioning.account.release", "identity.lifecycle.activate",
            "identity.lifecycle.deactivate", "identity.lifecycle.reactivate", "identity.lifecycle.release-hold",
            "identity.lifecycle.amend-due-exit", "identity.responsible.assign", "identity.dormancy.read",
            "identity.dormancy.confirm", "organisation.read", "organisation.manage", "role.read",
            "role.change.propose", "role.change.approve", "access.offer.read", "access.offer.change.propose",
            "access.offer.change.approve", "sod.exception.approve", "deputy.appoint", "deputy.end", "deputy.read",
            "access.report.read", "source.unlink", "inventory.assign", "pseudonym.reidentify.request",
            "pseudonym.reidentify.approve", "pseudonym.reidentify.target", "decision.delegate",
        ).forEach { put(it, O) }
        put("organisation.read", O_AND_T)
        listOf("attribute.read", "attribute.write", "calculated.value.read", "calculated.value.confirm")
            .forEach { put(it, O_ATTRIBUTE) }
        put("pseudonym.query", O_ALL_OF_TYPE)
        listOf("relation.create", "relation.delete").forEach { put(it, RELATION) }
        listOf(
            "schema.read", "rulepackage.submit", "rulepackage.activate", "policy.model.simulate", "process.read",
            "provisioning.order.read-held", "provisioning.order.release-held", "identity.exit-due.read",
            "identity.responsibility.read", "principal.link.manage", "principal.link.approve", "principal.link.read",
            "sod.conflict.read", "recertification.manage", "source.configure", "source.approve", "source.run",
            "source.probe", "source.release", "source.report.read", "source.remove", "source.block.read",
            "source.block.lift", "inventory.run", "inventory.read", "inventory.exempt", "inventory.exemption.lift",
            "provisioning.mapping.change", "provisioning.mapping.approve", "provisioning.adoption.configure",
            "provisioning.adoption.approve", "provisioning.reference.read", "provisioning.reference.remove",
            "pseudonymization.run.read", "pseudonymization.run.resume", "tenant.suspend-own", "audit.read",
            "decision.simulate", "decision.explain", "decision.pep.manage", "decision.pep.approve",
            "security.source.propose", "security.source.approve", "security.source.block", "security.source.read",
            "decision.measure.decide", "decision.restore.release", "decision.protect", "trust.anchor.manage",
            "trust.issuer.manage", "trust.domain.manage",
        ).forEach { put(it, T) }
        listOf("role.assign", "role.revoke").forEach { put(it, "R(ASSIGNMENT)") }
        listOf(
            "access.request.self", "access.request.other", "access.request.approve",
            "access.request.approve.delegated", "access.request.read",
        ).forEach { put(it, "R(ACCESS_REQUEST)") }
        listOf(
            "recertification.read", "recertification.decide", "recertification.decide.delegated",
            "recertification.escalation.decide", "recertification.approve",
        ).forEach { put(it, "R(CAMPAIGN)") }
        put("tenant.manage", INSTALLATION)
    }

    /** Die Ressourcen einer Regel und die Spalten, zu denen sie passen (SPEC-383, SPEC-384 Nr. 1). */
    private val ruleResources: List<Pair<Any, Set<String>>> = listOf(
        typed("document") to setOf(O, O_AND_T, O_ATTRIBUTE, O_ALL_OF_TYPE, RELATION),
        "TENANT" to setOf(T, O_AND_T),
    ) + KINDS.map { kind -> mapOf("recordKind" to kind) to setOf("R($kind)") }

    private fun withRule(rule: Map<String, Any>): ModelCheckReport = check(model(rules = listOf(readRule(), rule)))

    private fun fails(label: String, check: () -> Unit) =
        runCatching(check).onFailure { throw AssertionError(label, it) }

    /**
     * Je Aktion nach SPEC-383 und je Ressource einer Regel: Passt sie, ist die Regel ohne Verstoß, sonst ist die
     * Aktion ein Verstoß an ihrem Eintrag mit der Regel (SPEC-384 Nr. 3). `O` passt an jedem Typ, `R(art)` allein an
     * `{ recordKind }` derselben Art, `T` allein an `TENANT`, `organisation.read` an einem Typ und an `TENANT`, die
     * Installation (`tenant.manage`) an keiner Ressource eines Mandanten (SPEC-383 Nr. 1). Eine Aktion außerhalb der
     * Menge passt nirgends.
     *
     * @spec SPEC-383 Aktionen und ihre Ressourcen
     * @spec SPEC-383 Nr. 1
     * @spec SPEC-384 Nr. 1 und 3
     * @spec LH-FA-50 b)
     */
    @Test
    fun `jede Aktion passt allein zur Ressource ihrer Spalte`() {
        assertEquals(110, expected.size)
        for ((action, column) in expected + ("record.read" to "keine")) {
            for ((resource, fits) in ruleResources) {
                val target = if (column == RELATION) mapOf("target" to "ANY") else emptyMap()
                val report = withRule(rule("act", action, resource = resource) + target)
                fails("$action an $resource") {
                    if (column in fits) assertEquals(emptyList<Any>(), report.contentErrors)
                    else report.rejected("$RULE.actions[0]", "act")
                }
            }
        }
    }

    /**
     * Die Ressource `{ recordKind }` nennt eine Art nach SPEC-383 Nr. 2; eine andere ist ein Verstoß an `recordKind`.
     * Neben `typeId` ist die Ressource `{ typeId }` und `recordKind` ein unbekanntes Feld (SPEC-384 Nr. 1, Nr. 3,
     * SPEC-387 Nr. 9 b) (1)). Die Ressource `{ recordKind }` führt allein `recordKind`; jedes weitere Feld, auch eines
     * des Datensatzes wie `state`, ist ein Verstoß an ihm.
     *
     * @spec SPEC-384 Nr. 1 und 3
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Ressource einer Regel ueber Datensaetze nennt eine Art nach SPEC-383`() {
        withRule(rule("rec", "role.assign", resource = mapOf("recordKind" to "GRANT")))
            .rejected("$RULE.resource.recordKind", "rec")
        withRule(rule("rec", "object.read", resource = mapOf("recordKind" to "CAMPAIGN", "typeId" to "document")))
            .rejected("$RULE.resource.recordKind", "rec")
        withRule(rule("rec", "recertification.read", resource = mapOf("recordKind" to "CAMPAIGN", "foo" to "x")))
            .rejected("$RULE.resource.foo", "rec")
        val narrowed = mapOf("recordKind" to "ACCESS_REQUEST", "state" to "REQUESTED")
        withRule(rule("rec", "access.request.read", resource = narrowed)).rejected("$RULE.resource.state", "rec")
    }

    /**
     * `attributes` steht allein bei Regeln für `attribute.*`, `calculated.value.*` und `pseudonym.query` an einem Typ
     * (SPEC-384 Nr. 2 e)); bei einer anderen Aktion und an einem Datensatz ist es ein Verstoß an `attributes`.
     *
     * @spec SPEC-384 Nr. 2 e) Attributfragen
     * @spec SPEC-384 Nr. 3
     */
    @Test
    fun `attributes steht bei Attributfragen und calculated und pseudonym`() {
        val names = "attributes" to listOf("name")
        for (action in listOf("calculated.value.read", "calculated.value.confirm", "pseudonym.query")) {
            fails(action) { assertEquals(emptyList<Any>(), withRule(rule("attr", action) + names).contentErrors) }
        }
        fails("gemischt") {
            assertEquals(emptyList<Any>(),
                withRule(rule("attr", "attribute.read", "calculated.value.read") + names).contentErrors)
        }
        withRule(rule("attr", "role.read") + names).rejected("$RULE.attributes", "attr")
        withRule(rule("attr", "role.assign", resource = mapOf("recordKind" to "ASSIGNMENT")) + names)
            .rejected("$RULE.attributes", "attr")
    }

    /**
     * Ein Weg beginnt am Objekt der Ressource (SPEC-384 Nr. 2 b) und c)); an einem Datensatz setzt keine Relation des
     * Schemas an, und der erste Schritt ist ein Verstoß an `relation` (SPEC-384 Nr. 3, SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-384 Nr. 3 Weg passt nicht zu den Typen
     */
    @Test
    fun `Relation des Schemas setzt nicht an einem Datensatz an`() {
        withRule(
            rule("rec", "role.assign", resource = mapOf("recordKind" to "ASSIGNMENT")) +
                ("path" to listOf(step("identity_unit", "REVERSE"))),
        ).rejected("$RULE.path[0].relation", "rec")
    }

    /**
     * Eine Regel über Datensätze mit `permission` und einer Bedingung über `subject.*` ist ohne Verstoß
     * (SPEC-384 Nr. 1, Nr. 2 a) und d)).
     *
     * @spec SPEC-384 Nr. 1 Ressource recordKind
     * @spec SPEC-384 Nr. 2 a) und d)
     */
    @Test
    fun `Regel ueber Datensaetze mit Berechtigung und Bedingung ist ohne Verstoss`() {
        val condition = op("eq", attr("subject", "department"), text("it"))
        for (kind in KINDS) {
            val action = expected.entries.first { it.value == "R($kind)" }.key
            val report = withRule(
                rule("rec", action, resource = mapOf("recordKind" to kind)) +
                    mapOf("permission" to "x.y", "condition" to condition),
            )
            fails(kind) { assertEquals(emptyList<Any>(), report.contentErrors) }
        }
    }

    /** Anfragen eines Prüffalls je Ressourcenart, mit der Spalte, zu der sie passen. */
    private val requests: List<Triple<String, Map<String, Any>, Set<String>>> = listOf(
        Triple("OBJECT", request(resource = objectResource()), setOf(O, O_AND_T)),
        Triple(
            "ALL_OF_TYPE", request(resource = mapOf("kind" to "ALL_OF_TYPE", "typeId" to "document")),
            setOf(O, O_AND_T),
        ),
        Triple("OBJECT eines anderen Typs", request(resource = objectResource("org_unit", UNIT)), setOf(O, O_AND_T)),
        Triple(
            "OBJECT mit attributeId", request(resource = objectResource()) + ("attributeId" to "name"),
            setOf(O_ATTRIBUTE),
        ),
        Triple(
            "ALL_OF_TYPE mit attributeId",
            request(resource = mapOf("kind" to "ALL_OF_TYPE", "typeId" to "document")) + ("attributeId" to "name"),
            setOf(O_ATTRIBUTE, O_ALL_OF_TYPE),
        ),
        Triple(
            "OBJECT mit relationTypeId",
            request(resource = objectResource()) +
                mapOf("relationTypeId" to "document_unit", "targetRef" to UNIT.toString()),
            setOf(RELATION),
        ),
        Triple("TENANT", request(resource = mapOf("kind" to "TENANT")), setOf(T, O_AND_T)),
    ) + KINDS.map { kind ->
        Triple("RECORD $kind", request(resource = recordResource(kind)), setOf("R($kind)"))
    }

    /**
     * Je Aktion nach SPEC-383 und je Art der Anfrage eines Prüffalls: Passt die Ressource der Aktion, liegt kein
     * Verstoß an `action`, sonst ist es einer (SPEC-384 Nr. 4 e) (3)). `O` passt an einem Objekt jedes Typs und an
     * `ALL_OF_TYPE` ohne Frage (so `causes.*`), `organisation.read` auch an `TENANT`, `O` mit `attributeId` mit
     * `attributeId`, `pseudonym.query` allein bei `ALL_OF_TYPE`, das Quellobjekt mit
     * `relationTypeId`, `T` an `TENANT`, `R(art)` an `RECORD` derselben Art; `tenant.manage` und eine Aktion außerhalb
     * der Menge passen nirgends.
     *
     * @spec SPEC-384 Nr. 4 e) (3)
     * @spec SPEC-383 Aktionen und ihre Ressourcen
     * @spec LH-FA-50 e)
     */
    @Test
    fun `jede Aktion passt allein zur Anfrage ihrer Spalte`() {
        for ((action, column) in expected + ("record.read" to "keine")) {
            for ((label, asked, fits) in requests) {
                val report = check(
                    model(cases = listOf(case("c1", "DENY", recordState(), asked + ("action" to action)))),
                )
                fails("$action an $label") {
                    val fitting = column in fits
                    if (fitting) assertEquals(emptyList<Any>(), report.contentErrors)
                    else report.rejected("$REQUEST.action")
                }
            }
        }
    }

    private companion object {
        const val O = "O"
        const val O_AND_T = "O und T"
        const val O_ATTRIBUTE = "O mit attributeId"
        const val O_ALL_OF_TYPE = "O als ALL_OF_TYPE mit attributeId"
        const val RELATION = "Quellobjekt mit relationTypeId"
        const val T = "T"
        const val INSTALLATION = "Installation"
        val KINDS = listOf("ASSIGNMENT", "ACCESS_REQUEST", "CAMPAIGN")
        val RECORD: UUID = UUID.fromString("00000000-0000-4000-8000-000000000061")

        fun recordResource(kind: String) =
            mapOf("kind" to "RECORD", "recordKind" to kind, "recordId" to RECORD.toString())

        /** Ausgangslage mit je einem Datensatz jeder Art unter derselben Kennung. */
        fun recordState() =
            state() + ("records" to KINDS.map { mapOf("recordKind" to it, "recordId" to RECORD.toString()) })

    }
}
