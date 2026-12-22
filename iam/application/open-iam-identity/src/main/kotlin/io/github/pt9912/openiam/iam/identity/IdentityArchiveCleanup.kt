package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditPrincipalLinkTransition
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

/** Fachfolgen des Identity-Moduls unter seinen Revisionssperren gemäß SPEC-125 g). */
internal class IdentityArchiveCleanup(
    private val records: RecordStore,
    private val directory: RecordIdentityDirectory,
    private val marks: RecordSourceMarks,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
) {
    fun remove(tx: Transaction, tenantId: TenantId, identityId: UUID, causes: CauseSet,
        correlationId: String,
    ): List<AuditEventDraft> {
        requireIdentityScope(tx, tenantId)
        val person = directory.presentPerson(tx, tenantId, identityId) ?: identityId
        val now = clock.now()
        val detached = detachPrincipals(tx, tenantId, identityId, person, correlationId)
        val changedMarks = marks.deleteIdentity(tx, tenantId, identityId, causes, now)
        val directoryKey = listOf(TypedValue.Text(identityId.toString()))
        val current = records.get(tx, tenantId, IdentityLifecycleRecorder.TABLE, directoryKey, LockMode.EXCLUSIVE)
        if (current != null) {
            if (!records.delete(tx, tenantId, IdentityLifecycleRecorder.TABLE, directoryKey,
                    Record(mapOf("version" to current.fields.getValue("version"))))) conflict()
        }
        clearFirstPerson(tx, tenantId, identityId)
        return detached + List(changedMarks) {
            AuditEventDraft(tenantId, ids(), BOOTSTRAP, "SOURCE_LINK_CHANGE",
                ObjectRef("OBJECT", "identity", identityId.toString(), null), now, correlationId, "EXECUTED")
        }
    }

    /** Suchwerte bleiben bei der Ablösung erhalten; der vor dem Löschen gespeicherte Principal ist abgelöst. */
    private fun detachPrincipals(tx: Transaction, tenantId: TenantId, identityId: UUID, person: UUID,
        correlationId: String,
    ): List<AuditEventDraft> {
        val rows = records.pages(tx, tenantId, PrincipalRecords.TABLE, "iam_principal_link_identity",
            listOf(RecordValue.Uuid(identityId))).toList()
        return rows.mapNotNull { candidate ->
            val linkId = candidate.uuid("link_id")
            val key = listOf(RecordValue.Uuid(linkId))
            val row = records.get(tx, tenantId, PrincipalRecords.TABLE, key, LockMode.EXCLUSIVE)
                ?: return@mapNotNull null
            check(row.uuid("identity_id") == identityId)
            if (row.fields["principal_pair"] == null) return@mapNotNull null
            val version = (row.fields.getValue("version") as TypedValue.Integer).value
            val next = Math.addExact(version, 1L)
            val changed = Record(mapOf("principal_pair" to null, "principal_pair_lookup" to null,
                "person_id" to RecordValue.Uuid(person), "version" to TypedValue.Integer(next)))
            if (!records.update(tx, tenantId, PrincipalRecords.TABLE, key,
                    Record(mapOf("version" to TypedValue.Integer(version))), changed)) conflict()
            AuditEventDraft(tenantId, ids(), BOOTSTRAP, "PRINCIPAL_LINK_CHANGE",
                ObjectRef("PRINCIPAL_LINK", null, linkId.toString(), next), clock.now(), correlationId, "EXECUTED",
                principalLink = AuditPrincipalLink.Change(AuditPrincipalLinkTransition.DETACHED, linkId = linkId,
                    identityId = identityId))
        }
    }

    private fun clearFirstPerson(tx: Transaction, tenantId: TenantId, identityId: UUID) {
        val current = records.get(tx, tenantId, PrincipalRecords.REVISION_TABLE, emptyList(), LockMode.EXCLUSIVE)
            ?: return
        if (current.optionalUuid("first_person_id") != identityId) return
        val expected = Record(mapOf("revision" to current.fields.getValue("revision")))
        if (!records.update(tx, tenantId, PrincipalRecords.REVISION_TABLE, emptyList(), expected,
                Record(mapOf("first_person_id" to null)))) conflict()
    }

    private fun conflict(): Nothing = throw TransactionFailed(TransactionFailed.Kind.CONFLICT)

    private companion object {
        val BOOTSTRAP = Actor("system", "bootstrap")
    }
}
