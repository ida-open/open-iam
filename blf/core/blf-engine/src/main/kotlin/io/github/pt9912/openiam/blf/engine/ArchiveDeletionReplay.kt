package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.DeletionLogArchive
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Instant

/** Gebundener Archivstart: Eingänge stammen ausschließlich aus der bereitgestellten Ablage. */
class ArchiveDeletionReplay(
    private val archive: DeletionLogArchive,
    private val objects: ObjectComponent,
    registry: ModuleRegistry,
    tenants: TenantRegistry,
    snapshots: Collection<SchemaSnapshot>,
    private val observer: ObservabilityPort?,
) {
    private val binding = ArchiveReplayBinding(registry, tenants, snapshots)

    fun apply(tenantId: TenantId) {
        var cursor: String? = null
        val seen = hashSetOf<String>()
        do {
            val page = try {
                archive.list(tenantId, Instant.MIN, cursor, PAGE_SIZE)
            } catch (failure: RuntimeException) {
                throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE).also { it.initCause(failure) }
            }
            for (entry in page.entries) {
                if (entry.tenantId != tenantId) throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE)
                if (objects.applyArchivedDeletion(entry, binding)) {
                    observer?.count("blf.causes.unknown", 1, mapOf("origin" to "DELETION"))
                }
            }
            val next = page.nextCursor
            if (next != null && !seen.add(next)) throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE)
            cursor = next
        } while (cursor != null)
    }

    private companion object {
        const val PAGE_SIZE = 1000
    }
}

/** Der Bestand wird in der tatsächlich ausführenden Transaktion gegen die registrierte Komposition gehalten. */
internal class ArchiveReplayBinding(
    private val registry: ModuleRegistry,
    val tenants: TenantRegistry,
    snapshots: Collection<SchemaSnapshot>,
) {
    private val types = snapshots.map { it.typeId }.toSet()
    private val relations = snapshots.flatMap { it.relationDefinitions }.map { it.relationId }.toSet()

    fun requireCurrent(tx: Transaction, tenantId: TenantId, subject: ReplaySubject) {
        registry.requireReplayBinding(tx, tenantId)
        val missing = subject.typeId.takeUnless { it in types }
            ?: subject.relationTypeIds.sorted().firstOrNull { it !in relations }
        if (missing != null) throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, parameter = missing,
            tenantId = tenantId)
    }
}
