package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IssuerKeyRecordPort
import io.github.pt9912.openiam.blf.api.IssuerRejectionPort
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AuditDrivingFixture
import io.github.pt9912.openiam.blf.testing.AuditLogContract
import io.github.pt9912.openiam.blf.testing.AuditRecordFixture
import io.github.pt9912.openiam.blf.testing.IssuerKeyRecordFixture
import io.github.pt9912.openiam.blf.testing.IssuerRejectionFixture
import io.github.pt9912.openiam.blf.testing.auditTime
import java.time.Duration
import java.time.Instant
import java.util.UUID

internal class MemoryIssuerRejection(
    private val defect: AuditDrivingDefect?,
    private val world: MemoryDrivingAudit = MemoryDrivingAudit(),
) : IssuerRejectionPort, IssuerRejectionFixture, AuditDrivingFixture by world {
    private data class Counter(val end: Instant, val cap: Int, val total: Int, val excess: IssuerRejectionSummary?)

    private val installation = TransactionScope.Installation
    private var installationId: String? = AuditLogContract.INSTALLATION
    private var now = auditTime
    private var limit = 100
    private var window = Duration.ofHours(1)
    private var writable = true

    override fun configure(installationId: String?, limit: Int, window: Duration) {
        this.installationId = installationId
        this.limit = limit
        this.window = window
    }

    override fun setNow(now: Instant) {
        this.now = now
    }

    override fun setInstallationAuditWritable(writable: Boolean) {
        this.writable = writable
    }

    override fun record(issuer: String, principalId: String, tenantId: TenantId?, correlationId: String) {
        refuseActivity()
        val id = installationId ?: throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
        world.transact(installation) { tx ->
            val counter = count(tx, issuer, id)
            val atLimit = if (defect == AuditDrivingDefect.REJECT_ONE_TOO_MANY) counter.cap + 1 else counter.cap
            if (counter.total <= atLimit) appendRejection(tx, issuer, principalId, tenantId, correlationId, id)
            if (!writable && defect != AuditDrivingDefect.REJECT_IGNORE_WRITE_FAILURE) {
                throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
            }
        }
    }

    private fun count(tx: Transaction, issuer: String, id: String): Counter {
        val key = Key("issuer-rejection", null, if (defect == AuditDrivingDefect.REJECT_SHARED_LIMIT) id else issuer)
        tx.memory().lock(key, LockMode.EXCLUSIVE)
        val stored = tx.memory().get(key) as Counter?
        val current = if (stored != null && ended(stored.end)) {
            stored.excess?.let { appendSummary(tx, issuer, id, it) }
            null
        } else stored
        val total = (current?.total ?: 0) + 1
        val cap = current?.cap ?: limit
        val excess = if (total > cap) IssuerRejectionSummary(
            (total - cap).toLong(), minOf(current?.excess?.from ?: now, now), maxOf(current?.excess?.to ?: now, now),
        ) else null
        val next = Counter(current?.end ?: now.plus(window), cap, total, excess)
        tx.memory().put(key, next)
        return next
    }

    private fun ended(end: Instant): Boolean = if (defect == AuditDrivingDefect.REJECT_WINDOW_INCLUSIVE)
        now > end else now >= end

    private fun appendSummary(tx: Transaction, issuer: String, installationId: String, summary: IssuerRejectionSummary) {
        val draft = world.nextDraft(installation, now).copy(installationId = installationId,
            actor = Actor("system", "issuer-rejection-summary"), action = "ISSUER_REJECTION_SUMMARY",
            objectRef = ObjectRef("ISSUER", null, issuer, null), reasonCode = null,
            correlationId = UUID.randomUUID().toString(), rejectionSummary = summary)
        world.append(tx, installation, draft, now)
    }

    private fun appendRejection(
        tx: Transaction, issuer: String, principalId: String, tenantId: TenantId?, correlationId: String, installationId: String,
    ) {
        val objectId = if (defect == AuditDrivingDefect.REJECT_WRONG_OBJECT) "" else tenantId?.value.orEmpty()
        val draft = world.nextDraft(installation, now).copy(installationId = installationId,
            actor = Actor(issuer, principalId), objectRef = ObjectRef("TENANT", null, objectId, null),
            correlationId = correlationId)
        world.append(tx, installation, draft, now)
    }
}

internal class MemoryIssuerKeyRecord(
    private val defect: AuditDrivingDefect?,
    private val world: MemoryDrivingAudit = MemoryDrivingAudit(),
) : IssuerKeyRecordPort, IssuerKeyRecordFixture, AuditRecordFixture by world {
    private val unreadable = mutableSetOf<TenantId>()

    override fun setChainReadable(tenantId: TenantId, readable: Boolean) {
        if (readable) unreadable -= tenantId else unreadable += tenantId
    }

    override fun isRecorded(tenantId: TenantId, issuer: String, minBits: Int): Boolean {
        if (tenantId in unreadable) {
            if (defect == AuditDrivingDefect.RECORD_FALSE_ON_UNREADABLE) return false
            throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
        val scope = TransactionScope.Tenant(tenantId)
        val records = world.transact(scope) { world.records(it, scope) }
        return candidates(scope, records).any { matches(it, issuer, minBits) }
    }

    private fun candidates(scope: TransactionScope, records: List<AuditRecord>) = when (defect) {
        AuditDrivingDefect.RECORD_IGNORE_ARCHIVE -> records - world.archive(scope).toSet()
        AuditDrivingDefect.RECORD_IGNORE_TENANT -> records + world.chain(TransactionScope.Installation)
        else -> records
    }

    private fun matches(record: AuditRecord, issuer: String, minBits: Int): Boolean {
        val event = record.event.draft
        val policy = event.policyChange ?: return false
        return event.action == "SECURITY_POLICY_RELAXED" &&
            (policy.scope == "issuer:$issuer" || defect == AuditDrivingDefect.RECORD_IGNORE_ISSUER) &&
            ((policy.newValue as? PolicyChangeValue.RsaMinBits)?.value == minBits ||
                defect == AuditDrivingDefect.RECORD_IGNORE_VALUE)
    }
}
