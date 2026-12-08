package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.iam.api.AccessReport
import io.github.pt9912.openiam.iam.api.AccessReportEntry
import io.github.pt9912.openiam.iam.api.AccessReportFilter
import io.github.pt9912.openiam.iam.api.AccessReportPort
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.ReportEntryKind
import io.github.pt9912.openiam.iam.api.ReportException
import io.github.pt9912.openiam.iam.api.SodExceptionState
import io.github.pt9912.openiam.iam.api.ReportOrigin
import io.github.pt9912.openiam.iam.api.ReportOriginKind
import io.github.pt9912.openiam.iam.testing.TENANT_A
import io.github.pt9912.openiam.iam.testing.TENANT_B
import io.github.pt9912.openiam.iam.testing.UNSIGNED_ID_ORDER
import java.time.Instant
import java.util.UUID

/** Eingespielte Verletzung von `AccessReportPort` (SPEC-313, SPEC-314 Nr. 2); ohne sie gilt der Vertrag. */
enum class ReportDefect {
    GRANT_VALIDITY_DROPPED,
    EXPIRED_GRANT_SHOWN,
    REPORT_REMOVES_EXPIRED_RELATION,
    PREEXISTING_MISSING,
    PREEXISTING_HAS_VERSION,
    REPORT_EXCEPTIONS_MISSING,
    REPORT_EXCEPTIONS_AT_EXPIRY,
    BY_IDENTITY_UNCHECKED,
    BY_ROLE_UNCHECKED,
    BY_OFFER_UNCHECKED,
    EXPORT_UNCHECKED,
    BY_IDENTITY_EXISTENCE_BEFORE_PERMISSION,
    BY_ROLE_EXISTENCE_BEFORE_PERMISSION,
    BY_OFFER_EXISTENCE_BEFORE_PERMISSION,
    EXPORT_EXISTENCE_BEFORE_PERMISSION,
    BY_IDENTITY_UNKNOWN_EMPTY,
    BY_ROLE_UNKNOWN_EMPTY,
    BY_OFFER_UNKNOWN_EMPTY,
    EXPORT_UNKNOWN_EMPTY,
    FOREIGN_TENANT,
    IDENTITY_ONLY_ROLES,
    IDENTITY_ONLY_ACCESS,
    IDENTITY_ALL,
    ROLE_ALL_ROLES,
    OFFER_ALL_GRANTS,
    ENDED_SHOWN,
    EXPIRED_SHOWN,
    EXPIRED_AT_BOUNDARY_SHOWN,
    SCHEDULED_AS_ACTIVE,
    PLANNED_AS_ACTIVE,
    ROLE_NAME_MISSING,
    OFFER_NAME_MISSING,
    OFFER_ID_MISSING,
    IDENTITY_KIND_PERSON,
    ORIGIN_NOT_DIRECT,
    VALID_TO_DROPPED,
    VERSION_CONSTANT,
    GRANT_VERSION_ZERO,
    READ_BUMPS_VERSION,
    TARGET_ID_MISSING,
    RELATION_TYPE_MISSING,
    VALID_FROM_DROPPED,
    ASSIGNMENT_ID_IS_ROLE_ID,
    ORDER_WITHOUT_ASSIGNMENT_ID,
    ROLE_BEFORE_ACCESS,
    EXPORT_NO_FIELD_ACCEPTED,
    EXPORT_TWO_FIELDS_ACCEPTED,
    EXPORT_TENANT_WRONG,
    EXPORT_GENERATED_AT_WRONG,
    EXPORT_FILTER_DROPPED,
    EXPORT_WITHOUT_ACCESS,
}

/** `AccessReportPort` im Speicher nach SPEC-313 Nr. 1 bis 5. */
class MemoryAccessReports(
    private val world: MemoryGovernanceWorld,
    private val defect: ReportDefect? = null,
    private val paging: PageDefect? = null,
) : AccessReportPort {
    private fun on(x: ReportDefect) = defect == x

    private fun visibleTenant(c: SecurityContext) = world.access.inTenantA(c) || on(ReportDefect.FOREIGN_TENANT)

    /** Berechtigung vor Existenz; `false`: das Objekt fehlt, und die Verletzung antwortet leer. */
    private fun gate(
        c: SecurityContext,
        exists: Boolean,
        existenceFirst: ReportDefect,
        unchecked: ReportDefect,
        emptyWhenUnknown: ReportDefect,
        limit: Int? = null,
    ): Boolean {
        val present = exists && visibleTenant(c)
        if (on(existenceFirst) && !present) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        val permitted = {
            if (!on(unchecked) && "access.report.read" !in c.permissions) throw rejected(ErrorCode.ACCESS_DENIED)
        }
        return limitBetween(paging, limit, permitted) {
            if (!present && !on(emptyWhenUnknown)) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            present
        }
    }

    private fun touch() {
        if (on(ReportDefect.READ_BUMPS_VERSION)) world.access.assignments.values.forEach { it.version++ }
    }

    override fun byIdentity(context: SecurityContext, identityId: UUID, cursor: String?, limit: Int?):
        IamPage<AccessReportEntry> {
        val known = identityId in world.access.identities
        val present = gate(context, known, ReportDefect.BY_IDENTITY_EXISTENCE_BEFORE_PERMISSION,
            ReportDefect.BY_IDENTITY_UNCHECKED, ReportDefect.BY_IDENTITY_UNKNOWN_EMPTY, limit)
        return if (present) page(identityEntries(identityId), cursor, limit) else page(emptyList(), cursor, limit)
    }

    override fun byRole(context: SecurityContext, roleId: UUID, cursor: String?, limit: Int?):
        IamPage<AccessReportEntry> {
        val present = gate(context, roleId in world.access.roles, ReportDefect.BY_ROLE_EXISTENCE_BEFORE_PERMISSION,
            ReportDefect.BY_ROLE_UNCHECKED, ReportDefect.BY_ROLE_UNKNOWN_EMPTY, limit)
        return if (present) page(roleEntries(roleId), cursor, limit) else page(emptyList(), cursor, limit)
    }

    override fun byOffer(context: SecurityContext, offerId: UUID, cursor: String?, limit: Int?):
        IamPage<AccessReportEntry> {
        val present = gate(context, offerId in world.access.offers, ReportDefect.BY_OFFER_EXISTENCE_BEFORE_PERMISSION,
            ReportDefect.BY_OFFER_UNCHECKED, ReportDefect.BY_OFFER_UNKNOWN_EMPTY, limit)
        return if (present) page(offerEntries(offerId), cursor, limit) else page(emptyList(), cursor, limit)
    }

    override fun export(context: SecurityContext, filter: AccessReportFilter): AccessReport {
        val fields = listOfNotNull(filter.identityId, filter.roleId, filter.offerId).size
        val present = gate(context, exists(filter), ReportDefect.EXPORT_EXISTENCE_BEFORE_PERMISSION,
            ReportDefect.EXPORT_UNCHECKED, ReportDefect.EXPORT_UNKNOWN_EMPTY)
        val formOk = fields == 1 || (fields == 0 && on(ReportDefect.EXPORT_NO_FIELD_ACCEPTED)) ||
            (fields >= 2 && on(ReportDefect.EXPORT_TWO_FIELDS_ACCEPTED))
        if (!formOk) throw rejected(ErrorCode.SCHEMA_VALIDATION_FAILED)
        touch()
        val entries = if (!present || fields == 0) emptyList() else entriesOf(filter)
        val ordered = order(entries).filter {
            !on(ReportDefect.EXPORT_WITHOUT_ACCESS) || it.kind == ReportEntryKind.ROLE
        }
        return AccessReport(
            TenantId(if (on(ReportDefect.EXPORT_TENANT_WRONG)) TENANT_B else TENANT_A),
            if (on(ReportDefect.EXPORT_GENERATED_AT_WRONG)) Instant.EPOCH else world.now,
            if (on(ReportDefect.EXPORT_FILTER_DROPPED)) AccessReportFilter(null, null, null) else filter,
            ordered,
        )
    }

    private fun exists(filter: AccessReportFilter): Boolean {
        val (identity, role, offer) = Triple(filter.identityId, filter.roleId, filter.offerId)
        return when {
            identity != null -> identity in world.access.identities
            role != null -> role in world.access.roles
            offer != null -> offer in world.access.offers
            else -> true
        }
    }

    private fun entriesOf(filter: AccessReportFilter): List<AccessReportEntry> {
        val (identity, role, offer) = Triple(filter.identityId, filter.roleId, filter.offerId)
        return when {
            identity != null -> identityEntries(identity)
            role != null -> roleEntries(role)
            else -> offerEntries(offer!!)
        }
    }

    private fun page(entries: List<AccessReportEntry>, cursor: String?, limit: Int?): IamPage<AccessReportEntry> {
        touch()
        return pageOf(order(entries), { it.assignmentId.toString() }, cursor, limit, paging)
    }

    private fun order(entries: List<AccessReportEntry>): List<AccessReportEntry> {
        val id: Comparator<UUID> = if (paging == PageDefect.SIGNED_ORDER) naturalOrder() else UNSIGNED_ID_ORDER
        val accessFirst = !on(ReportDefect.ROLE_BEFORE_ACCESS)
        val comparator = compareBy<AccessReportEntry, UUID>(id) { it.identityId }
            .thenBy { (it.kind == ReportEntryKind.ACCESS) != accessFirst }
            .thenBy(nullsFirst(id)) { it.roleId ?: it.offerId }
            .let { if (on(ReportDefect.ORDER_WITHOUT_ASSIGNMENT_ID)) it else it.thenBy(id) { e -> e.assignmentId } }
        return if (paging == PageDefect.UNSORTED) entries else entries.sortedWith(comparator)
    }

    private fun identityEntries(id: UUID): List<AccessReportEntry> {
        val roles = if (on(ReportDefect.IDENTITY_ONLY_ACCESS)) emptyList() else assignmentEntries()
        val access = if (on(ReportDefect.IDENTITY_ONLY_ROLES)) emptyList() else grantEntries()
        return (roles + access).filter { it.identityId == id || on(ReportDefect.IDENTITY_ALL) }
    }

    private fun roleEntries(id: UUID) =
        assignmentEntries().filter { it.roleId == id || on(ReportDefect.ROLE_ALL_ROLES) }

    private fun offerEntries(id: UUID): List<AccessReportEntry> {
        val relation = world.access.offers[id]?.def?.relationTypeId
        return grantEntries().filter { it.relationTypeId == relation || on(ReportDefect.OFFER_ALL_GRANTS) }
    }

    private fun assignmentEntries(): List<AccessReportEntry> = world.access.assignments.values.filter {
        (it.state != AssignmentState.ENDED || on(ReportDefect.ENDED_SHOWN)) && stillRunning(it.validTo)
    }.map { entry ->
        val seed = world.access.identities[entry.identityId]
        val planned = seed?.everActive == false && !on(ReportDefect.PLANNED_AS_ACTIVE)
        val later = entry.validFrom.isAfter(world.now) && !on(ReportDefect.SCHEDULED_AS_ACTIVE)
        AccessReportEntry(
            entry.identityId, if (on(ReportDefect.IDENTITY_KIND_PERSON)) IdentityKind.PERSON else seed?.kind
                ?: IdentityKind.PERSON, null, emptyMap(), ReportEntryKind.ROLE, entry.roleId,
            world.access.roles[entry.roleId]?.def?.name.takeUnless { on(ReportDefect.ROLE_NAME_MISSING) }, null, null,
            null, null, entry.id.takeUnless { on(ReportDefect.ASSIGNMENT_ID_IS_ROLE_ID) } ?: entry.roleId,
            if (planned || later) AssignmentState.SCHEDULED else AssignmentState.ACTIVE,
            entry.validFrom.takeUnless { on(ReportDefect.VALID_FROM_DROPPED) },
            entry.validTo.takeUnless { on(ReportDefect.VALID_TO_DROPPED) },
            ReportOrigin(
                if (on(ReportDefect.ORIGIN_NOT_DIRECT)) ReportOriginKind.RULE else ReportOriginKind.DIRECT,
                entry.origin.principal, null, null, null, null,
            ),
            coveringExceptions(entry), null, if (on(ReportDefect.VERSION_CONSTANT)) 1L else entry.version,
        )
    }

    private fun stillRunning(validTo: Instant?): Boolean = validTo == null || when {
        on(ReportDefect.EXPIRED_SHOWN) -> true
        on(ReportDefect.EXPIRED_AT_BOUNDARY_SHOWN) -> !validTo.isBefore(world.now)
        else -> validTo.isAfter(world.now)
    }

    private fun grantEntries() = recordedGrants() + preexistingGrants()

    private fun recordedGrants(): List<AccessReportEntry> = world.access.grants.values.filter {
        val expired = it.validTo?.let { to -> to <= world.now } == true
        if (expired && on(ReportDefect.REPORT_REMOVES_EXPIRED_RELATION)) it.relationPresent = false
        (it.state != AssignmentState.ENDED || on(ReportDefect.ENDED_SHOWN)) &&
            (!expired || on(ReportDefect.EXPIRED_GRANT_SHOWN))
    }.map { grant ->
        val offer = world.access.offers.entries.firstOrNull { it.value.def.relationTypeId == grant.relationTypeId }
        val seed = world.access.identities[grant.identityId]
        AccessReportEntry(
            grant.identityId, if (on(ReportDefect.IDENTITY_KIND_PERSON)) IdentityKind.PERSON else seed?.kind
                ?: IdentityKind.PERSON, null, emptyMap(), ReportEntryKind.ACCESS, null, null,
            offer?.key.takeUnless { on(ReportDefect.OFFER_ID_MISSING) },
            offer?.value?.def?.name.takeUnless { on(ReportDefect.OFFER_NAME_MISSING) },
            grant.targetId.takeUnless { on(ReportDefect.TARGET_ID_MISSING) },
            grant.relationTypeId.takeUnless { on(ReportDefect.RELATION_TYPE_MISSING) }, grant.id,
            if (on(ReportDefect.SCHEDULED_AS_ACTIVE)) AssignmentState.ACTIVE else grant.state,
            grant.validFrom.takeUnless { on(ReportDefect.GRANT_VALIDITY_DROPPED) },
            grant.validTo.takeUnless { on(ReportDefect.GRANT_VALIDITY_DROPPED) },
            ReportOrigin(ReportOriginKind.DIRECT, null, null, null, null, null), emptyList(), null,
            if (on(ReportDefect.GRANT_VERSION_ZERO)) 0L else grant.version,
        )
    }
    private fun preexistingGrants(): List<AccessReportEntry> {
        if (on(ReportDefect.PREEXISTING_MISSING)) return emptyList()
        return world.access.existingRelations.mapNotNull { (relation, id) ->
            val offer = world.access.offers.entries.firstOrNull { it.value.def.relationTypeId == relation.relationTypeId }
                ?: return@mapNotNull null
            val seed = world.access.identities.getValue(relation.sourceId)
            AccessReportEntry(seed.identityId, seed.kind, null, emptyMap(), ReportEntryKind.ACCESS, null, null,
                offer.key, offer.value.def.name, relation.targetId, relation.relationTypeId, id, AssignmentState.ACTIVE,
                null, null, ReportOrigin(ReportOriginKind.PREEXISTING, null, null, null, null, null), emptyList(), null,
                1L.takeIf { on(ReportDefect.PREEXISTING_HAS_VERSION) })
        }
    }

    private fun coveringExceptions(entry: AssignmentEntry): List<ReportException> {
        if (on(ReportDefect.REPORT_EXCEPTIONS_MISSING)) return emptyList()
        return world.exceptions.values.mapNotNull { exception ->
            val valid = exception.state == SodExceptionState.ACTIVE &&
                (exception.validUntil > world.now || on(ReportDefect.REPORT_EXCEPTIONS_AT_EXPIRY))
            val rule = world.rules.firstOrNull {
                it.active && it.packageId == exception.packageId && it.sodRuleId == exception.sodRuleId
            }
            if (!valid || rule == null || entry.roleId !in rule.roleIds ||
                entry.identityId !in exception.identityIds ||
                world.access.assignments.values.none {
                    it.identityId in exception.identityIds && it.roleId != entry.roleId && it.roleId in rule.roleIds &&
                        it.state != AssignmentState.ENDED && stillRunning(it.validTo)
                }
            ) return@mapNotNull null
            ReportException(exception.id, exception.packageId, exception.sodRuleId, exception.validUntil)
        }
    }

}
