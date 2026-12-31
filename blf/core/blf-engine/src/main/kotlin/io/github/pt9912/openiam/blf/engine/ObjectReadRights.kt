package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.Transaction

internal const val ATTRIBUTE_READ = "attribute.read"
internal const val ATTRIBUTE_WRITE = "attribute.write"

/**
 * Stellt [question] einzeln und kehrt allein bei `ALLOW` zurück. `HIDE` und `DENY` enden gleich mit `ACCESS_DENIED`,
 * `FAILED` mit seinem Code (SPEC-126, SPEC-383 Nr. 4 a) und d)).
 */
internal fun AuthorizationStep.requireAllowed(tx: Transaction, caller: Caller, question: Question) {
    val decision = authorize(tx, caller, listOf(question)).single()
    when (decision.outcome) {
        PolicyDecision.Outcome.ALLOW -> Unit
        PolicyDecision.Outcome.FAILED -> throw BlfException(decision.code ?: ErrorCode.POLICY_UNAVAILABLE)
        else -> throw BlfException(ErrorCode.ACCESS_DENIED)
    }
}

/** Leserechte vor dem Ändern in ihrer Folge; an der ersten Antwort ohne `ALLOW` folgt keine weitere Frage. */
internal fun AuthorizationStep.requireReads(tx: Transaction, caller: Caller, questions: List<Question>) =
    questions.forEach { requireAllowed(tx, caller, it) }

/** `object.read` an [resource], dann `attribute.read` je [attributes] aufsteigend (SPEC-383 Nr. 4 a)). */
internal fun readQuestions(resource: Resource, attributes: Set<String> = emptySet()): List<Question> =
    listOf(Question(ObjectComponent.OBJECT_READ, resource)) + attributeQuestions(ATTRIBUTE_READ, resource, attributes)

/** Eine Frage je Attribut an [resource], aufsteigend nach `attributeId` (SPEC-385 Nr. 7 d)). */
internal fun attributeQuestions(action: String, resource: Resource, attributes: Set<String>): List<Question> =
    attributes.sorted().map { Question(action, resource.copy(attributeId = it)) }
