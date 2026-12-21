package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import java.sql.Connection
import java.util.UUID

internal class StandCauseUpgradeProfile(val snapshots: Collection<SchemaSnapshot>, val objects: ObjectStoreReads)

/** Einrichtung im angehaltenen Entwicklungsbestand (SPEC-402 Nr. 7 j)). */
internal object StandCauseUpgrade {
    /** DDL, Einrichtungsstände und Mandanten-Audits bilden einen Commit; gezählt wird nach dem Commit. */
    fun install(
        plan: StandCauseUpgradePlan, connections: () -> Connection, clock: Clock, observability: ObservabilityPort?,
    ): Int {
        val binding = plan.binding()
        val profile = plan.profile
        val unit = PostgresUnitOfWork(connections)
        val store = PostgresStandCauseStore(profile.objects)
        val tenants = PostgresTenantRegistry()
        val audit = ChainedAuditWriter(PostgresAuditLog(), clock)
        val marked = unit.execute(TransactionScope.Installation) { tx ->
            val types = profile.snapshots.map { it.typeId }.toSet()
            PostgresStandCauseUpgrade.install(tx, binding, plan.ddl, types) {
                tenants.list(tx, null).filter { it.state != TenantState.DELETED }.count { tenant ->
                    var changed = false
                    for (snapshot in profile.snapshots.sortedBy { it.typeId }) {
                        val members = (snapshot.propertyDefinitions.map { it.attributeId } +
                            snapshot.relationDefinitions.map { it.relationId }).toSet()
                        if (store.recordSetupMarked(tx, tenant.tenantId, snapshot.typeId, members)) changed = true
                    }
                    if (changed) {
                        val auditId = UUID.randomUUID()
                        val event = AuditEventDraft(
                            tenant.tenantId, auditId, Actor("system", "stand-cause-setup"), "CAUSES_UNKNOWN",
                            ObjectRef("TENANT", null, tenant.tenantId.value, tenant.version),
                            clock.now(), auditId.toString(),
                            "EXECUTED",
                        )
                        audit.append(tx, TransactionScope.Tenant(tenant.tenantId), listOf(event))
                    }
                    changed
                }
            }
        }
        repeat(marked) { runCatching { observability?.count("blf.causes.unknown", 1, mapOf("origin" to "OPERATION")) } }
        return marked
    }
}
