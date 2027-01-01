package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.PolicyModelCompiler
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.SchemaQueryPort
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.catalog.ActivationJobAccess
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.catalog.snapshot.SchemaQuery
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore

/**
 * Schlüsselliste, Katalog der Regelpakete und Schemaabfrage über der [Datenhaltung] `data`. Die Typen kommen getrennt an:
 * [snapshots] sind die Typstände, auf die ein Regelpaket zielen darf, [registry] führt alle registrierten Typen für
 * Modellpakete und Schemaabfrage. [legacyKeys] liefert die Schlüssel vorhandener unversionierter Belege. Ohne Typ
 * `role` fehlt [modelCompiler], ohne Prozesse [activation]. Kein Start, kein Ende: Beides führt die Datenhaltung.
 */
internal class Regelkatalog(
    data: Datenhaltung,
    records: RecordStore,
    authorization: AuthorizationStep,
    registry: TypeRegistry,
    snapshots: Collection<SchemaSnapshot>,
    jobs: PostgresRecalculationStore,
    legacyKeys: (TenantId) -> List<AllowlistEntry>,
    correlationIds: CorrelationIdForm,
    maxDepth: Int,
    modelCompiler: PolicyModelCompiler?,
    activation: ActivationParticipant?,
) {
    private val allowlist = TenantAllowlist(
        data.writes, records, data.tenants, data.audit, data.clock, data.installationId, data.initialized,
    )
    val allowlistPort: AllowlistPort = allowlist
    val catalog: RulePackageCatalog = RulePackageCatalog(
        data.writes, records, authorization, data.audit, snapshots, activation, data.clock, data.installationId,
        allowlist, data.counters, legacyKeys = legacyKeys, registry = registry,
        activationJobs = ActivationJobAccess(jobs::insertActivation, jobs::openActivations, jobs::updateActivation),
        modelCompiler = modelCompiler, maxDepth = maxDepth,
        correlationIds = correlationIds,
    )
    val schemaQueries: SchemaQueryPort = SchemaQuery(
        data.writes, authorization, { registry.takeIf { data.initialized() } }, data.audit, data.counters,
        correlationIds = correlationIds,
    )
}
