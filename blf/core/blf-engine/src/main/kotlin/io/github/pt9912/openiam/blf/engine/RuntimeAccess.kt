package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.model.Expr
import java.util.UUID

/** Rechte an den gelesenen Positionen eines Aufrufs, vor den Ausdrücken und ohne Angaben zur Regel. */
internal class RuntimeAccess(
    private val tx: Transaction, private val caller: Caller, private val authorization: AuthorizationStep,
    private val attributeChecks: Boolean, private val queries: MutableSet<String>,
) {
    fun admit(request: ValidationRequest, stored: ObjectInstance?, snapshot: SchemaSnapshot?) {
        val type = request.typeId
        when {
            request.objectId == null -> {
                val protected = snapshot?.propertyDefinitions.orEmpty()
                    .filter { it.pseudonymization != Pseudonymization.NONE }.map { it.attributeId }.toSet()
                val values = request.properties.mapNotNull { (key, value) ->
                    normalizeObjectValue(value)?.let { key to it }
                }.toMap()
                val additions = request.addRelations.map { ProposedRelation(it.relationTypeId, it.targetId) }
                ask("object.create", Resource(ResourceKind.NEW, type, proposed = values - protected,
                    proposedProtected = protected.intersect(values.keys),
                    proposedRelations = additions.ifEmpty { null }))
            }
            stored == null -> ask("object.read", Resource(ResourceKind.ALL_OF_TYPE, type))
            else -> read(type, stored.id)
        }
        if (snapshot == null) invalidRequest()
        if (request.schemaVersion != null && request.schemaVersion != snapshot.version) {
            throw BlfException(ErrorCode.UNSUPPORTED_CONTRACT_VERSION)
        }
        if (request.objectId != null && stored == null) throw BlfException(ErrorCode.OBJECT_NOT_FOUND)
    }

    fun query(type: String, names: Set<String>) {
        queries += names
        for (name in names) ask("pseudonym.query", Resource(ResourceKind.ALL_OF_TYPE, type, attributeId = name))
    }

    fun read(type: String, id: UUID) = ask("object.read", Resource(ResourceKind.OBJECT, type, id))

    fun attribute(resource: ObjectInstance, name: String) {
        if (attributeChecks && name != Expr.Attr.ID) {
            ask("attribute.read", Resource(ResourceKind.OBJECT, resource.typeId, resource.id, attributeId = name))
        }
    }

    fun readable(type: String, id: UUID): Boolean = try {
        read(type, id)
        true
    } catch (failure: BlfException) {
        if (failure.code != ErrorCode.ACCESS_DENIED) throw failure
        false
    }

    private fun ask(action: String, resource: Resource) {
        val decision = authorization.authorize(tx, caller, listOf(Question(action, resource))).single()
        when (decision.outcome) {
            PolicyDecision.Outcome.ALLOW -> Unit
            PolicyDecision.Outcome.FAILED -> throw BlfException(decision.code ?: ErrorCode.POLICY_UNAVAILABLE)
            else -> throw BlfException(ErrorCode.ACCESS_DENIED)
        }
    }
}
