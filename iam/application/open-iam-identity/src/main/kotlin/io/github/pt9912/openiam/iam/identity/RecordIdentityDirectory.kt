package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityKind as CallerKind
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DirectoryAssignee
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.api.IdentityKind as AssigneeKind
import io.github.pt9912.openiam.iam.domain.IdentityKind
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/**
 * Umsetzung von [IdentityDirectory] über den Datensatz des Lebenszyklus (SPEC-224 Nr. 1).
 * Die Person einer Identität der Art `PERSON` ist sie selbst, die einer Dienstidentität das Ziel von
 * `identity_responsible`, ohne diese Relation sie selbst (SPEC-348 Nr. 5); sie hängt nicht vom Prinzipal-Link ab.
 * Wirksam ist eine Verantwortliche, wenn die Zielidentität vorhanden, `ACTIVE` und ohne fälligen Austritt ist
 * (SPEC-338 Nr. 3). Grenze: Der Datensatz führt `responsibility.lost` nicht; [assignee] liest es nicht.
 */
class RecordIdentityDirectory(
    private val records: RecordStore,
    private val relations: RelationStore,
) : IdentityDirectory {
    override fun lifecycle(tx: Transaction, tenantId: TenantId, identityId: UUID): DirectoryLifecycle? {
        val record = stored(tx, tenantId, identityId) ?: return null
        val state = DirectoryState.valueOf((record.fields.getValue("state") as TypedValue.Text).value)
        val reason = (record.fields["reason"] as TypedValue.Text?)?.value?.let(DirectoryReason::valueOf)
        return DirectoryLifecycle(state, reason)
    }

    override fun personIds(tx: Transaction, tenantId: TenantId, identityId: UUID): List<String> {
        val kind = stored(tx, tenantId, identityId)?.text("kind")
        val responsible = if (kind == IdentityKind.SERVICE.name) {
            relations.bySource(tx, tenantId, IDENTITY_RESPONSIBLE, identityId, after = null, limit = 1)
                .firstOrNull()
                ?.targetId
        } else {
            null
        }
        return listOf((responsible ?: identityId).toString())
    }

    override fun assignee(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): DirectoryAssignee? {
        val record = stored(tx, tenantId, identityId) ?: return null
        val lifecycle = checkNotNull(lifecycle(tx, tenantId, identityId))
        val kind = AssigneeKind.valueOf(record.text("kind"))
        val effective = kind == AssigneeKind.SERVICE &&
            relations.bySource(tx, tenantId, IDENTITY_RESPONSIBLE, identityId, after = null, limit = 1)
                .firstOrNull()
                ?.let { callerIdentity(tx, tenantId, it.targetId, at)?.active } == true
        return DirectoryAssignee(kind, lifecycle, record.fields["ever_active"] == TypedValue.Bool(true), effective)
    }

    internal fun callerIdentity(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): CallerIdentity? {
        val record = present(tx, tenantId, identityId) ?: return null
        val active = record.text("state") == DirectoryState.ACTIVE.name &&
            activeAt(record, at, zone(tx, tenantId))
        return CallerIdentity(identityId.toString(), CallerKind.valueOf(record.text("kind")), active)
    }

    internal fun includes(tx: Transaction, tenantId: TenantId, identityId: UUID): Boolean =
        present(tx, tenantId, identityId) != null

    internal fun presentPerson(tx: Transaction, tenantId: TenantId, identityId: UUID): UUID? {
        if (!includes(tx, tenantId, identityId)) return null
        return UUID.fromString(personIds(tx, tenantId, identityId).single())
    }

    internal fun members(tx: Transaction, tenantId: TenantId, personId: UUID): Set<UUID> = buildSet {
        if (presentPerson(tx, tenantId, personId) == personId) add(personId)
        var after: UUID? = null
        do {
            val page = relations.byTarget(tx, tenantId, IDENTITY_RESPONSIBLE, personId, after, IDENTITY_PAGE_SIZE)
            for (relation in page) {
                if (presentPerson(tx, tenantId, relation.sourceId) == personId) add(relation.sourceId)
            }
            after = page.lastOrNull()?.relationId
        } while (page.size == IDENTITY_PAGE_SIZE)
    }

    private fun present(tx: Transaction, tenantId: TenantId, identityId: UUID): Record? =
        stored(tx, tenantId, identityId)?.takeUnless { it.text("state") == DirectoryState.DELETED.name }

    private fun stored(tx: Transaction, tenantId: TenantId, identityId: UUID): Record? =
        records.get(
            tx, tenantId, IdentityLifecycleRecorder.TABLE, listOf(TypedValue.Text(identityId.toString())), LockMode.NONE,
        )

    private fun activeAt(record: Record, at: Instant, zone: ZoneId): Boolean {
        val exitDate = (record.fields["exit_date"] as RecordValue.Date?)?.value ?: return true
        return !exitIsDue(exitDate, zone, at)
    }

    private fun zone(tx: Transaction, tenantId: TenantId): ZoneId {
        val stored = records.get(tx, tenantId, "iam_tenant_time_zone", emptyList(), LockMode.NONE)
            ?: throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        return try {
            ZoneId.of(stored.text("zone"))
        } catch (_: DateTimeException) {
            throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
    }

    private companion object {
        const val IDENTITY_RESPONSIBLE = "identity_responsible"
    }
}

/** Die Austrittsfrist beginnt am ersten Zeitpunkt des Folgetags (SPEC-339 Nr. 2 und Nr. 3 a)). */
internal fun exitIsDue(exitDate: LocalDate, zone: ZoneId, at: Instant): Boolean =
    exitDate != LocalDate.MAX && !at.isBefore(exitDate.plusDays(1).atStartOfDay(zone).toInstant())
