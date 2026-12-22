package io.github.pt9912.openiam.iam.access.grant

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.access.accessRows
import io.github.pt9912.openiam.iam.access.accessText
import io.github.pt9912.openiam.iam.access.requireAccessScope
import io.github.pt9912.openiam.iam.api.AssignmentState
import java.time.Instant
import java.util.UUID

internal enum class GrantEndReason { LIFECYCLE, TARGET_DELETED }

internal data class EndedGrant(
    val grantId: String,
    val identityId: UUID,
    val targetId: UUID,
    val relation: RelationRef,
    val before: AssignmentState,
    val reason: GrantEndReason,
    val version: Long,
    val offerId: String,
    val validFrom: Instant,
    val validTo: Instant?,
)

/**
 * Einzelschreiber der Zugriffsdatensätze; der Stand ist die Kantenmenge der tatsächlichen Quelle (SPEC-424 Nr. 1 g)).
 */
internal class RecordAccessGrants(
    private val records: RecordStore,
    private val catalog: CatalogView,
    private val stands: StandCauseStore,
) {
    /** Sperrplanung aus den tatsächlichen nicht beendeten Zugriffen vor jeder betroffenen Objektzeile. */
    fun lockTargets(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>,
        lockIdentities: (List<UUID>) -> Unit,
    ) {
        requireAccessScope(tx, tenantId)
        val candidates = objects.flatMap { item ->
            val index = if (item.typeId == IDENTITY) IDENTITY_INDEX else TARGET_INDEX
            records.accessRows(tx, tenantId, TABLE, index, item.objectId)
                .filter { it.accessText("state") != AssignmentState.ENDED.name }.toList()
        }
        lockIdentities(candidates.map { UUID.fromString(it.accessText("identity_id")) })
        candidates.map { it.accessText("target_id") }.distinct().sorted().forEach { target ->
            records.get(tx, tenantId, REVISION_TABLE, listOf(TypedValue.Text(target)), LockMode.EXCLUSIVE)
        }
    }

    /** Beendet die fachlich zugehörigen Datensätze eines gelöschten Objekts. Der Aufrufer verarbeitet ihre Wirkung. */
    fun endOfObject(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
        causes: CauseSet,
    ): List<EndedGrant> {
        requireAccessScope(tx, tenantId)
        val identityDeleted = typeId == IDENTITY
        val index = if (identityDeleted) IDENTITY_INDEX else TARGET_INDEX
        val reason = if (identityDeleted) GrantEndReason.LIFECYCLE else GrantEndReason.TARGET_DELETED
        val rows = records.accessRows(tx, tenantId, TABLE, index, objectId).toList()
        return rows.mapNotNull { row ->
            end(tx, tenantId, typeId, objectId, row.accessText("grant_id"), reason, causes)
        }
    }

    private fun end(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
        grantId: String, reason: GrantEndReason, causes: CauseSet,
    ): EndedGrant? {
        val key = listOf(TypedValue.Text(grantId))
        val row = records.get(tx, tenantId, TABLE, key, LockMode.EXCLUSIVE) ?: return null
        val before = AssignmentState.valueOf(row.accessText("state"))
        if (before == AssignmentState.ENDED) return null
        val identity = UUID.fromString(row.accessText("identity_id"))
        val target = UUID.fromString(row.accessText("target_id"))
        val kind = row.accessText("relation_type_id")
        val declaration = catalog.relation(kind) ?: throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED,
            parameter = kind, tenantId = tenantId)
        val sourceIsIdentity = declaration.sourceTypeId == IDENTITY
        val targetType = if (sourceIsIdentity) declaration.definition.targetTypeId else declaration.sourceTypeId
        check((declaration.definition.targetTypeId == IDENTITY) != sourceIsIdentity)
        if (reason == GrantEndReason.LIFECYCLE && identity != objectId) return null
        if (reason == GrantEndReason.TARGET_DELETED && (targetType != typeId || target != objectId)) return null
        val relation = if (sourceIsIdentity) RelationRef(kind, identity, target)
            else RelationRef(kind, target, identity)
        val version = (row.fields.getValue("version") as TypedValue.Integer).value
        val changes = Record(mapOf("state" to TypedValue.Text(AssignmentState.ENDED.name),
            "end_reason" to TypedValue.Text(reason.name), "live_key" to null,
            "version" to TypedValue.Integer(version + 1)))
        if (!records.update(tx, tenantId, TABLE, key, Record(mapOf("version" to TypedValue.Integer(version))),
            changes)) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        advanceTarget(tx, tenantId, target)
        stands.unite(tx, tenantId, StandKey.Edges(declaration.sourceTypeId, relation.sourceId, kind), causes)
        return EndedGrant(grantId, identity, target, relation, before, reason, version + 1, row.accessText("offer_id"),
            (row.fields.getValue("valid_from") as RecordValue.DateTime).value,
            (row.fields["valid_to"] as RecordValue.DateTime?)?.value)
    }

    private fun advanceTarget(tx: Transaction, tenantId: TenantId, target: UUID) {
        val key = listOf(TypedValue.Text(target.toString()))
        val current = records.get(tx, tenantId, REVISION_TABLE, key, LockMode.EXCLUSIVE)
        val version = current?.fields?.get("revision") as TypedValue.Integer?
        val next = TypedValue.Integer(Math.addExact(version?.value ?: 0L, 1L))
        val stored = if (current == null) records.insertIfAbsent(tx, tenantId, REVISION_TABLE,
            Record(mapOf("target_id" to key.single(), "revision" to next)))
        else records.update(tx, tenantId, REVISION_TABLE, key, Record(mapOf("revision" to checkNotNull(version))),
            Record(mapOf("revision" to next)))
        if (!stored) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

    private companion object {
        const val IDENTITY = "identity"
        const val TABLE = "iam_access_grant"
        const val REVISION_TABLE = "iam_access_target"
        const val IDENTITY_INDEX = "iam_access_grant_identity_id"
        const val TARGET_INDEX = "iam_access_grant_target_id"
    }
}
