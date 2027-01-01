package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.checked

/**
 * Die Prüfung am gelöschten Objekt fragt allein die uneingeschränkte Berechtigung am Typ ab. Ein geliefertes Objekt
 * eines anderen Mandanten gilt als nicht vorhanden (SPEC-300 Nr. 5).
 */
internal class GrantRights(
    private val tx: Transaction,
    subjects: ObjectStore,
    private val step: AuthorizationStep,
    private val people: PrincipalIdentity?,
    val caller: Caller,
    val actor: ActorRecord,
) {
    private val subjects = subjects.checked()

    var allowed: List<Question> = emptyList()
        private set

    val tenant = caller.tenantId
    val principal = Actor(caller.principal.issuer, caller.principal.principalId)

    fun sameRequester(grant: ReidentificationGrant) = grant.requestedBy.let {
        it.issuer == principal.issuer && it.principalId == principal.principalId
    }

    fun replay(questions: List<Question>) {
        ask(questions.map { question ->
            val resource = question.resource
            val type = resource.typeId
            val id = resource.objectId
            if (type == null || id == null) question
            else {
                val current = subjects.find(tx, tenant, type, id, false)
                val updated = target(GrantObject(type, id), current)
                question.copy(resource = updated.copy(attributeId = resource.attributeId))
            }
        })
    }

    fun request(ref: GrantObject, attributes: List<String>): ObjectInstance? {
        val current = subjects.find(tx, tenant, ref.typeId, ref.id, true)
        val target = target(ref, current)
        ask(listOf(Question(REQUEST, target)) + attributes.map {
            Question("attribute.read", target.copy(attributeId = it))
        })
        return current
    }

    fun approve(ref: GrantObject) {
        ask(listOf(Question(APPROVE, target(ref, subjects.find(tx, tenant, ref.typeId, ref.id, false)))))
    }

    fun read(grant: ReidentificationGrant) {
        val ref = grant.objectRef
        val resource = target(ref, subjects.find(tx, tenant, ref.typeId, ref.id, false))
        if (sameRequester(grant)) {
            try {
                ask(listOf(Question(REQUEST, resource)))
                return
            } catch (failure: BlfException) {
                if (failure.code != ErrorCode.ACCESS_DENIED) throw failure
            }
        }
        ask(listOf(Question(APPROVE, resource)))
    }

    fun decisive() = people?.requireDecisive(tx, tenant, principal, caller.call.time)

    fun separate(grant: ReidentificationGrant) {
        if (sameRequester(grant) || people?.samePerson(tx, tenant, grant.requestedBy, actor) == true) {
            throw BlfException(ErrorCode.REIDENTIFICATION_DENIED)
        }
    }

    private fun target(ref: GrantObject, current: ObjectInstance?) =
        if (current == null) Resource(ResourceKind.ALL_OF_TYPE, ref.typeId)
        else Resource(ResourceKind.OBJECT, ref.typeId, ref.id)

    private fun ask(questions: List<Question>) {
        val decisions = step.authorize(tx, caller, questions)
        if (decisions.size != questions.size || decisions.any { it.outcome != PolicyDecision.Outcome.ALLOW }) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        allowed = questions.toList()
    }

    private companion object {
        const val REQUEST = "pseudonym.reidentify.request"
        const val APPROVE = "pseudonym.reidentify.approve"
    }
}
