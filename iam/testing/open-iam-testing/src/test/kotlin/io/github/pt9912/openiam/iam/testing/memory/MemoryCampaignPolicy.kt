package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AssumedRelation
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.RecordLinks
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Reviewer
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.iam.api.CampaignDefinition
import io.github.pt9912.openiam.iam.api.CampaignState
import io.github.pt9912.openiam.iam.testing.CAMPAIGN_APPROVE
import io.github.pt9912.openiam.iam.testing.CAMPAIGN_DECIDE
import io.github.pt9912.openiam.iam.testing.CAMPAIGN_MANAGE
import io.github.pt9912.openiam.iam.testing.CAMPAIGN_READ
import io.github.pt9912.openiam.iam.testing.CampaignReviewerRef
import io.github.pt9912.openiam.iam.testing.ResourceRef
import java.util.UUID

/** Policy-Fragen und Fixture-Erlaubnisse für den beim Anlegen vorgeschlagenen Kampagnendatensatz. */
internal class MemoryCampaignPolicy(private val access: MemoryAccessWorld) {
    private data class Grant(val tenant: TenantId, val actor: Actor, val action: String, val on: ResourceRef)

    private val grants = HashSet<Grant>()

    fun reset() = grants.clear()

    fun allow(actor: Actor, action: String, on: ResourceRef) {
        val target = if (on is ResourceRef.CampaignProposal) on.copy(reviewers = on.reviewers.toList()) else on
        grants += Grant(ContractTenants.A, actor, action, target)
    }

    /** SPEC-312 Nr. 2 c): eine Frage je zugeordnetem Prüfenden für denselben Vorschlag. */
    fun permitsCreate(c: SecurityContext, definition: CampaignDefinition, id: UUID, defect: CampaignDefect?): Boolean {
        if (defect == CampaignDefect.REVIEWER_WITHOUT_POLICY_ACCEPTED) return true
        val tenant = if (defect == CampaignDefect.CREATE_FOREIGN_TENANT) ContractTenants.A
        else c.tenantId?.let(::TenantId) ?: return false
        val reviewers = definition.reviewers.mapNotNull { actor -> callerIdentity(actor)?.let { actor to it } }
        val resource = campaignResource(id, reviewers.map { it.second })
        val checked = if (defect == CampaignDefect.ONLY_FIRST_REVIEWER_CHECKED) reviewers.take(1) else reviewers
        return checked.all { (actor, identity) ->
            val assumed = AssumedRelation(AssumedRelation.Kind.REVIEWER, id.toString(), identity.identityId)
            val subject = Subject(Principal(actor.issuer, actor.principalId, null), emptySet(), identity)
            val question = PolicyRequest(tenant, CAMPAIGN_DECIDE, subject, null, resource, listOf(assumed))
            permits(question, defect)
        }
    }

    private fun callerIdentity(actor: Actor): CallerIdentity? = access.identities[access.links[actor]]?.let {
        val kind = IdentityKind.valueOf(it.kind.name)
        CallerIdentity(it.identityId.toString(), kind, it.everActive && it.assignable)
    }

    private fun campaignResource(id: UUID, reviewers: List<CallerIdentity>) = Resource(
        ResourceKind.RECORD, null, recordKind = RecordKind.CAMPAIGN, recordId = id.toString(),
        fields = mapOf("state" to CampaignState.DRAFT.name),
        links = RecordLinks(reviewers = reviewers.map { Reviewer(it.identityId, dormant = false) }),
    )

    private fun permits(question: PolicyRequest, defect: CampaignDefect?): Boolean {
        val principal = question.subject.principal ?: return false
        if (question.call != null || principal.principalType != null || !assumesReviewer(question)) return false
        val proposed = proposal(question.resource) ?: return false
        val actor = Actor(principal.issuer, principal.principalId)
        return grants.any { grant ->
            grant.tenant == question.tenantId && grant.actor == actor && actionMatches(grant.action, question, defect) &&
                proposalMatches(grant.on, proposed, defect)
        }
    }

    private fun assumesReviewer(question: PolicyRequest): Boolean {
        val id = question.resource.recordId ?: return false
        val identity = question.subject.identity?.identityId ?: return false
        return AssumedRelation(AssumedRelation.Kind.REVIEWER, id, identity) in question.assumed.orEmpty()
    }

    private fun proposal(resource: Resource): ResourceRef.CampaignProposal? {
        if (resource.kind != ResourceKind.RECORD || resource.recordKind != RecordKind.CAMPAIGN ||
            resource.fields?.get("state") != CampaignState.DRAFT.name
        ) return null
        val links = resource.links ?: return null
        return ResourceRef.CampaignProposal(links.reviewers.map { CampaignReviewerRef(UUID.fromString(it.identityId), it.dormant) })
    }

    private fun actionMatches(granted: String, question: PolicyRequest, defect: CampaignDefect?) =
        granted == question.action || (defect == CampaignDefect.REVIEWER_ANY_ACTION_ACCEPTED &&
            granted in setOf(CAMPAIGN_APPROVE, CAMPAIGN_MANAGE, CAMPAIGN_READ))

    private fun proposalMatches(on: ResourceRef, proposed: ResourceRef.CampaignProposal, defect: CampaignDefect?): Boolean {
        if (defect == CampaignDefect.REVIEWER_PROPOSAL_IGNORED) return true
        if (on !is ResourceRef.CampaignProposal) return false
        return when (defect) {
            CampaignDefect.REVIEWER_PROPOSAL_ORDER_SENSITIVE -> on.reviewers == proposed.reviewers
            CampaignDefect.REVIEWER_PROPOSAL_COUNTS_IGNORED -> on.reviewers.toSet() == proposed.reviewers.toSet()
            CampaignDefect.REVIEWER_PROPOSAL_DORMANCY_IGNORED ->
                on.reviewers.groupingBy { it.identityId }.eachCount() == proposed.reviewers.groupingBy { it.identityId }.eachCount()
            else -> on.reviewers.groupingBy { it }.eachCount() == proposed.reviewers.groupingBy { it }.eachCount()
        }
    }
}
