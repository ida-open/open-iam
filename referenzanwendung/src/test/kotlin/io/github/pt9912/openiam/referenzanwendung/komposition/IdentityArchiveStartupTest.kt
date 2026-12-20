package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class IdentityArchiveStartupTest {
    private val listed = compositionTenants()
    private val active = listed[0]
    private val suspended = listed[1]
    private val checkedTenants = listed.take(3).map { it.tenantId }

    /**
     * @spec SPEC-428 Nr. 3 c) Erreichbarkeit der gebundenen Archivrollen
     * @spec SPEC-411 Nr. 8 Freigabegrenze der Sicht auf vorhandene Archiveinträge
     */
    @Test
    fun `Leerer Archivstand passiert die Prüfung für alle geführten Mandanten`() {
        for (separateMarks in listOf(false, true)) {
            val probe = ArchiveProbe(listed)

            probe.startup(separateMarks).check()

            assertEquals(
                if (separateMarks) listOf("Löschprotokoll", "Vermerke") else listOf("Löschprotokoll"),
                probe.connections,
            )
            val tx = probe.registry.transactions.single()
            assertEquals(TransactionScope.Installation, tx.scope)
            assertEquals(listOf(tx to null), probe.registry.lists)
            assertEquals(checkedTenants, probe.deletions)
            assertEquals(checkedTenants.flatMap { id -> MarkCategory.entries.map { id to it } }, probe.marks)
        }
    }

    /** @spec SPEC-428 Nr. 3 c) Eine nicht erreichbare gebundene Archivrolle beendet die Vorprüfung. */
    @Test
    fun `Getrennte Vermerkablage meldet ihren Ausfall vor jedem Lesen des Mandantenstands`() {
        val probe = ArchiveProbe(listed)
        probe.markFailure = BlfException(ErrorCode.ARCHIVE_UNAVAILABLE)

        val failure = assertThrows<InitializationFailed> { probe.startup(separateMarks = true).check() }

        assertEquals(ErrorCode.ARCHIVE_UNAVAILABLE, failure.code)
        assertEquals(listOf("Löschprotokoll", "Vermerke"), probe.connections)
        assertTrue(probe.registry.transactions.isEmpty())
        assertTrue(probe.deletions.isEmpty())
        assertTrue(probe.marks.isEmpty())
    }

    /**
     * @spec SPEC-428 Nr. 3 f) Die Archivprüfung liegt vor der Freigabe des registrierten Profils.
     * Die Vorprüfung der Referenzwurzel meldet einen vorhandenen Löschauftrag mit ArchiveRestore.
     */
    @Test
    fun `Vorhandene Löschung hält den Start bis zur Wiederanwendung geschlossen`() {
        val probe = ArchiveProbe(listed)
        probe.deletedEntry = active.tenantId

        val failure = assertThrows<InitializationFailed> { probe.startup(separateMarks = false).check() }

        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("ArchiveRestore", failure.port)
        assertEquals(listOf(active.tenantId), probe.deletions)
        assertTrue(probe.marks.isEmpty())
    }

    /**
     * @spec SPEC-428 Nr. 3 f) Ein gelesener Vermerk bleibt vor der Freigabe anzuwenden.
     * @spec SPEC-411 Nr. 8 Die Vorprüfung betrachtet die vorhandenen Vermerkkategorien.
     * Die Referenzwurzel meldet den Fund mit ArchiveRestore.
     */
    @Test
    fun `Jede Vermerkkategorie eines gesperrten Mandanten hält die Freigabe geschlossen`() {
        for (category in MarkCategory.entries) {
            val probe = ArchiveProbe(listed)
            val archived = suspended.tenantId to category
            probe.foundMark = archived

            val failure = assertThrows<InitializationFailed> { probe.startup(separateMarks = false).check() }

            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals("ArchiveRestore", failure.port)
            assertEquals(listOf(active.tenantId, suspended.tenantId), probe.deletions)
            assertEquals(archived, probe.marks.last())
        }
    }

    /** @spec SPEC-428 Nr. 4 Die ungültige Archivkonfiguration behält ihren Fehlercode. */
    @Test
    fun `Ungültige Archivkonfiguration behält beim Abbruch ihren Fehlercode`() {
        val probe = ArchiveProbe(listed)
        val specified = BlfException(ErrorCode.ARCHIVE_CONFIGURATION_INVALID)
        probe.deletionFailure = specified

        val failure = assertThrows<InitializationFailed> { probe.startup(separateMarks = true).check() }

        assertEquals(specified.code, failure.code)
        assertEquals(listOf("Löschprotokoll"), probe.connections)
        assertTrue(probe.registry.transactions.isEmpty())
    }

    /** @spec SPEC-125 g) (8) Die Vorprüfung gibt Mandant und fehlenden Vertrag vor jeder Vermerkprüfung weiter. */
    @Test
    fun `Die fehlende Modulbindung beendet den Start vor der Anwendung`() {
        val probe = ArchiveProbe(listed)
        probe.deletedEntry = active.tenantId
        val failure = assertThrows<InitializationFailed> {
            probe.startup(false) { tenant ->
                throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "MutationParticipant", tenantId = tenant)
            }.check()
        }
        assertEquals(active.tenantId, failure.tenantId)
        assertEquals("MutationParticipant", failure.port)
        assertTrue(probe.marks.isEmpty())
    }

    private class ArchiveProbe(tenants: List<Tenant>) {
        val registry = CompositionReadProbe(tenants)
        val connections = mutableListOf<String>()
        val deletions = mutableListOf<TenantId>()
        val marks = mutableListOf<Pair<TenantId, MarkCategory>>()
        var deletionFailure: BlfException? = null
        var markFailure: BlfException? = null
        var deletedEntry: TenantId? = null
        var foundMark: Pair<TenantId, MarkCategory>? = null

        fun startup(separateMarks: Boolean, requireBinding: (TenantId) -> Unit = {}) = IdentityArchiveStartup(
            registry, registry, ::checkDeletion, if (separateMarks) ::checkMarks else null,
            ::hasDeletion, ::hasMark, requireBinding,
        )

        private fun checkDeletion() {
            connections += "Löschprotokoll"
            deletionFailure?.let { throw it }
        }

        private fun checkMarks() {
            connections += "Vermerke"
            markFailure?.let { throw it }
        }

        private fun hasDeletion(tenantId: TenantId): Boolean {
            deletions += tenantId
            return deletedEntry == tenantId
        }

        private fun hasMark(tenantId: TenantId, category: MarkCategory): Boolean {
            val request = tenantId to category
            marks += request
            return foundMark == request
        }
    }
}
