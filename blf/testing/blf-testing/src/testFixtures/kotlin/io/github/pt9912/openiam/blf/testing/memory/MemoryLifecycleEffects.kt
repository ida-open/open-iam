package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.IssuerKeyPolicy
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationEffects
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationObservation
import io.github.pt9912.openiam.blf.testing.LifecycleParticipationObservation.Phase

/** Anschlüsse des Doubles mit einem lesbaren Stand der festgeschriebenen Effekte. */
internal class MemoryLifecycleEffects {
    var observe: (LifecycleParticipationObservation) -> Unit = {}
    var nextIssuerAuditFails = false

    private val restoreIds = linkedSetOf<String>()
    private val replayedDeletionLogs = linkedSetOf<TenantId>()
    private val issuerDeviations = linkedMapOf<String, IssuerKeyPolicy>()
    private val issuerAudit = mutableListOf<LifecycleParticipationObservation.IssuerDeviationAudited>()

    fun snapshot() = LifecycleParticipationEffects(
        restoreIds.toSet(), replayedDeletionLogs.toSet(), issuerDeviations.values.toList(),
        issuerAudit.sortedBy { it.tenantId?.value },
    )

    fun registerTypes() = observe(Phase.TYPES_REGISTERED)

    fun checkPersistence() = observe(Phase.PERSISTENCE_CHECKED)

    fun checkArchive() = observe(Phase.ARCHIVE_CHECKED)

    fun restoreAudit(notice: RestoreNotice) {
        restoreIds += notice.restoreId
        observe(Phase.AUDIT_RESTORE_COMMITTED)
    }

    fun replayDeletionLog(tenantId: TenantId) {
        replayedDeletionLogs += tenantId
        observe(LifecycleParticipationObservation.DeletionApplied(tenantId))
    }

    fun commitIssuerPolicies(policies: List<IssuerKeyPolicy>) {
        policies.forEach {
            if (it.minBits == DEFAULT_RSA_BITS) issuerDeviations.remove(it.issuer) else issuerDeviations[it.issuer] = it
        }
        observe(LifecycleParticipationObservation.IssuerSettingsCommitted(policies))
    }

    fun appendIssuerAudit(tenantId: TenantId?, policy: IssuerKeyPolicy) {
        if (nextIssuerAuditFails) {
            nextIssuerAuditFails = false
            throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
        val audited = LifecycleParticipationObservation.IssuerDeviationAudited(
            tenantId, policy.issuer, policy.minBits, requireNotNull(policy.justification),
        )
        issuerAudit += audited
        observe(audited)
    }

    fun verifyAudit(verification: () -> List<ChainVerification>?): List<ChainVerification>? =
        verification().also { if (it != null) observe(Phase.AUDIT_VERIFIED) }
}

internal const val DEFAULT_RSA_BITS = 3000
