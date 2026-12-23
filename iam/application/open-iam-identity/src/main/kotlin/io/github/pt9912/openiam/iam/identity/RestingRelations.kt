package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.domain.IdentityLifecycle
import java.util.UUID

/**
 * Bedingung, unter der eine Relation ab ihrer Anlage ruht (SPEC-340 Nr. 1): Ihre Art kann ruhen, und eine der
 * [candidates] ist nach [hasLeft] ausgetreten oder gelöscht. [IdentityMutationParticipant] schreibt danach die
 * Ruheeinträge, [RecordDormancy] antwortet danach vor dem Schreiben.
 */
internal class RestingRelations(
    private val directory: RecordIdentityDirectory,
    private val relation: (String) -> RegisteredRelation?,
    private val relationAccess: (String, String) -> RelationPortAccess?,
) {
    /** Die Enden von [ref], die Identitäten sind; bei unbekannter Art keine. */
    fun identities(ref: RelationRef): List<UUID> {
        val registration = relation(ref.relationTypeId) ?: return emptyList()
        return listOfNotNull(
            ref.sourceId.takeIf { registration.sourceTypeId == IDENTITY },
            ref.targetId.takeIf { registration.definition.targetTypeId == IDENTITY },
        )
    }

    /** Die Identitäten, deren Austritt [ref] ruhen lässt; keine, wenn die Art unbekannt ist oder nicht ruhen kann. */
    fun candidates(ref: RelationRef): List<UUID> {
        val typeId = ref.relationTypeId
        if (typeId in SYSTEM_RELATIONS) return emptyList()
        val registration = relation(typeId) ?: return emptyList()
        val managed = relationAccess(registration.sourceTypeId, typeId)?.managed == true
        if (managed && typeId !in MANAGED_RESTING) return emptyList()
        return if (typeId == RESPONSIBLE) listOf(ref.targetId) else identities(ref)
    }

    /** Wahr für `DELETED` und für `DISABLED` mit `LEFT`. */
    fun hasLeft(tx: Transaction, tenantId: TenantId, identityId: UUID): Boolean {
        val lifecycle = directory.lifecycle(tx, tenantId, identityId) ?: return false
        return lifecycle.state == DirectoryState.DELETED ||
            lifecycle.state == DirectoryState.DISABLED && lifecycle.reason == DirectoryReason.LEFT
    }

    private companion object {
        const val IDENTITY = IdentityLifecycle.IDENTITY_TYPE_ID
        const val RESPONSIBLE = "identity_responsible"
        val SYSTEM_RELATIONS = setOf("role_assignment", "account_of")
        val MANAGED_RESTING = setOf("identity_unit", "identity_manager", RESPONSIBLE)
    }
}
