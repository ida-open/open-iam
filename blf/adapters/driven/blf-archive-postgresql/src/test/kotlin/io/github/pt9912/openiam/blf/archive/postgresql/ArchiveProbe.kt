package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.SQLException
import java.time.Instant

internal class ArchiveProbe : ArchiveSessions {
    enum class Phase { OPEN, CATALOG, DELETION_TABLE, MARK_TABLE, WRITE, COMMIT }

    var failure: Pair<Phase, SQLException>? = null
    var archiveDatabase = true
    var unreadable = false
    var onDelivery: (DeletionEntry) -> Unit = {}
    var deletionRows = emptyList<ArchiveDeletionRow>()
    var markRows = emptyList<ArchiveMarkRow>()
    val storedDeletions = mutableListOf<DeletionEntry>()
    val storedMarks = mutableListOf<MarkEntry>()
    val existingDeletions = mutableSetOf<TenantId>()
    val deletionChecks = mutableListOf<TenantId>()
    val deletionQueries = mutableListOf<ArchiveDeletionQuery>()
    val markQueries = mutableListOf<ArchiveMarkQuery>()
    val committedDeletions = mutableListOf<ArchiveDeletionWrite>()
    val committedMarks = mutableListOf<ArchiveMarkWrite>()
    val purgedTenants = mutableListOf<TenantId>()
    val logins = mutableListOf<ArchiveLogin>()
    var deletionTableReads = 0
        private set
    var markTableReads = 0
        private set
    var rolledBackTransactions = 0
        private set

    override fun open(login: ArchiveLogin): ArchiveSession {
        failAt(Phase.OPEN)
        logins += login
        return Session()
    }

    private fun failAt(phase: Phase) {
        failure?.takeIf { it.first == phase }?.let { throw it.second }
    }

    private inner class Session : ArchiveSession {
        private val deletions = mutableListOf<ArchiveDeletionWrite>()
        private val marks = mutableListOf<ArchiveMarkWrite>()
        private val purges = mutableListOf<TenantId>()

        override fun begin() = Unit

        override fun commit() {
            failAt(Phase.COMMIT)
            committedDeletions.addAll(deletions)
            deletions.forEach { onDelivery(it.entry) }
            committedMarks.addAll(marks)
            existingDeletions.addAll(deletions.map { it.entry.tenantId })
            purgedTenants.addAll(purges)
        }

        override fun rollback() {
            rolledBackTransactions++
            deletions.clear()
            marks.clear()
            purges.clear()
        }

        override fun close() = Unit

        override fun isArchiveDatabase(): Boolean {
            failAt(Phase.CATALOG)
            return archiveDatabase
        }

        override fun checkDeletionTable() {
            failAt(Phase.DELETION_TABLE)
            deletionTableReads++
        }

        override fun checkMarkTable() {
            failAt(Phase.MARK_TABLE)
            markTableReads++
        }

        override fun appendDeletion(write: ArchiveDeletionWrite) {
            failAt(Phase.WRITE)
            deletions += write
        }

        override fun appendMark(write: ArchiveMarkWrite) {
            failAt(Phase.WRITE)
            marks += write
        }

        override fun readDeletions(query: ArchiveDeletionQuery): List<ArchiveDeletionRow> {
            if (unreadable) throw SQLException("Lesefehler", "08006")
            deletionQueries += query
            return deletionRows + storedDeletions.filter { it.tenantId == query.tenantId }
                .map { ArchiveDeletionRow(it.objectId, ArchiveTimestamp.from(it.deletedAt)) }
        }

        override fun readMarks(query: ArchiveMarkQuery): List<ArchiveMarkRow> {
            markQueries += query
            return markRows + storedMarks.filter { it.tenantId == query.tenantId && it.category == query.category }
                .map { ArchiveMarkRow(it.markId, it.op, it.payload, ArchiveTimestamp.from(it.recordedAt)) }
        }

        override fun hasDeletions(tenantId: TenantId): Boolean {
            deletionChecks += tenantId
            return tenantId in existingDeletions
        }

        override fun purgeMarks(tenantId: TenantId) {
            purges += tenantId
        }
    }
}

internal val archiveWriter = SecretRef("archive", "writer")
internal val archivePurger = SecretRef("archive", "purger")
internal val archiveConfig =
    ArchiveDatabaseConfiguration("archive.local", 5432, "archive", "abl", archiveWriter, archivePurger)
internal val archiveSecrets = SecretProvider { reference -> SecretValue.ClientCredentials(reference.name, "gegeben") }
internal val archiveClock = Clock { Instant.parse("2026-03-11T09:10:11.123456789Z") }

internal fun ArchiveProbe.archive(
    configuration: ArchiveDatabaseConfiguration = archiveConfig,
    secrets: SecretProvider = archiveSecrets,
): PostgresArchive = PostgresArchive(ArchiveConnection(configuration, secrets) { this }, archiveClock)

/** Neue PostgreSQL-Prüfsitzung mit eigenem Vermerk- und Löschbestand für die Unit-Startfälle. */
fun startProbeArchive(): PostgresArchive = ArchiveProbe().archive()

/** Die Verbindungsprüfung gelingt, das Lesen der Löschungen meldet einen Verbindungsabbruch. */
fun unreadableProbeArchive(): PostgresArchive = ArchiveProbe().apply { unreadable = true }.archive()

/** Meldet jede bestätigte Übertragung im Test der Wiederanbindung. */
fun deliveryProbeArchive(stored: List<DeletionEntry>, delivered: (DeletionEntry) -> Unit): PostgresArchive =
    ArchiveProbe().apply {
        storedDeletions += stored
        onDelivery = delivered
    }.archive()

/** Prüfsitzung, deren Ablage die genannten Löscheinträge schon führt. */
fun startProbeArchive(stored: List<DeletionEntry>): PostgresArchive =
    ArchiveProbe().apply { storedDeletions += stored }.archive()

/** Prüfsitzung, deren Ablage die genannten Vermerke schon führt. */
fun startProbeMarkArchive(stored: List<MarkEntry>): PostgresArchive =
    ArchiveProbe().apply { storedMarks += stored }.archive()
