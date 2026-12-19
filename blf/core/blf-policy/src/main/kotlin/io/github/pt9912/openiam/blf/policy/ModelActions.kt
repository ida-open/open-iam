package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.RecordKind

/**
 * Ressource einer Aktion nach der Spalte „Ressource“ von SPEC-383: ein Objekt ohne Frage, ein Objekt mit
 * `attributeId`, das Quellobjekt einer Relation, mandantenweit, ein Datensatz der Art [ActionResource.Record.kind]
 * oder die Installation.
 */
internal sealed interface ActionResource {
    data object Object : ActionResource
    data object Attribute : ActionResource
    data object Relation : ActionResource
    data object Tenant : ActionResource
    data object Installation : ActionResource
    data class Record(val kind: RecordKind) : ActionResource
}

/** Die abschließende Menge der Aktionen nach SPEC-383 mit ihrer Ressource. */
internal object ModelActions {
    private val objects = listOf(
        "object.read", "object.create", "object.update", "object.delete", "policy.query", "recalculation.resume",
        "causes.unknown.read", "causes.confirm.propose", "causes.confirm.approve", "provisioning.order.read",
        "provisioning.order.decide", "provisioning.account.release", "identity.lifecycle.activate",
        "identity.lifecycle.deactivate", "identity.lifecycle.reactivate", "identity.lifecycle.release-hold",
        "identity.lifecycle.amend-due-exit", "identity.responsible.assign", "identity.dormancy.read",
        "identity.dormancy.confirm", "organisation.read", "organisation.manage", "role.read", "role.change.propose",
        "role.change.approve", "access.offer.read", "access.offer.change.propose", "access.offer.change.approve",
        "sod.exception.approve", "deputy.appoint", "deputy.end", "deputy.read", "access.report.read", "source.unlink",
        "inventory.assign", "pseudonym.reidentify.request", "pseudonym.reidentify.approve",
        "pseudonym.reidentify.target", "decision.delegate",
    )

    private val attribute = listOf(
        "attribute.read", "attribute.write", "calculated.value.read", "calculated.value.confirm", PSEUDONYM_QUERY,
    )

    private val relation = listOf("relation.create", "relation.delete")

    private val tenant = listOf(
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
    )

    private val records = mapOf(
        RecordKind.ASSIGNMENT to listOf("role.assign", "role.revoke"),
        RecordKind.ACCESS_REQUEST to listOf(
            "access.request.self", "access.request.other", "access.request.approve",
            "access.request.approve.delegated", "access.request.read",
        ),
        RecordKind.CAMPAIGN to listOf(
            "recertification.read", "recertification.decide", "recertification.decide.delegated",
            "recertification.escalation.decide", "recertification.approve",
        ),
    )

    /**
     * Jede Aktion mit ihren Ressourcen; eine Aktion außerhalb dieser Menge ist keine nach SPEC-383. `organisation.read`
     * passt zu `O` und mandantenweit zur Liste ohne Vorgesetzte.
     */
    val resources: Map<String, Set<ActionResource>> = buildMap<String, ActionResource> {
        objects.forEach { put(it, ActionResource.Object) }
        attribute.forEach { put(it, ActionResource.Attribute) }
        relation.forEach { put(it, ActionResource.Relation) }
        tenant.forEach { put(it, ActionResource.Tenant) }
        put("tenant.manage", ActionResource.Installation)
        records.forEach { (kind, actions) -> actions.forEach { put(it, ActionResource.Record(kind)) } }
    }.mapValues { (action, resource) ->
        if (action == ORGANISATION_READ) setOf(resource, ActionResource.Tenant) else setOf(resource)
    }

    /** Aktionen, bei denen `attributes` einer Regel stehen darf (SPEC-384 Nr. 2 e)). */
    val attributeActions: Set<String> = attribute.toSet()

    /** Aktionen, bei denen `relationTypes` und `target` einer Regel stehen dürfen (SPEC-384 Nr. 2 e)). */
    val relationActions: Set<String> = relation.toSet()

    /** `pseudonym.query` fragt allein `ALL_OF_TYPE` (SPEC-383, SPEC-384 Nr. 4 e) (3)). */
    const val PSEUDONYM_QUERY = "pseudonym.query"

    private const val ORGANISATION_READ = "organisation.read"

    /** Jede Ressource zu einem Objekt (SPEC-383: `O` passt zu einem Objekt jedes Typs). */
    private val objectResources = setOf(ActionResource.Object, ActionResource.Attribute, ActionResource.Relation)

    /**
     * Die Aktion passt zur Ressource einer Regel (SPEC-384 Nr. 1, Nr. 3): `{ typeId }` ein Objekt, `{ recordKind }`
     * ein Datensatz derselben Art, `TENANT` mandantenweit; [rule] `null` heißt ohne Wert, dann passt jede Aktion, die
     * zu einer dieser drei Arten passt (SPEC-387 Nr. 9 b) (4)).
     */
    fun fitsRule(action: String, rule: RuleResourceKind?): Boolean {
        val targets = resources[action] ?: return false
        return when (rule) {
            null -> targets != setOf(ActionResource.Installation)
            RuleResourceKind.Object -> targets.any { it in objectResources }
            RuleResourceKind.Tenant -> ActionResource.Tenant in targets
            is RuleResourceKind.Record -> ActionResource.Record(rule.kind) in targets
        }
    }
}

/** Art der Ressource einer Regel (SPEC-384 Nr. 1): `{ typeId }`, `{ recordKind }` oder `TENANT`. */
internal sealed interface RuleResourceKind {
    data object Object : RuleResourceKind
    data object Tenant : RuleResourceKind
    data class Record(val kind: RecordKind) : RuleResourceKind
}
