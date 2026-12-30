package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ArchivePolicy
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ArchivstartTest {
    private val reason = "Entscheidung:1"
    private val off = ArchivePolicy(true, reason)
    private val key = "archive.disabledJustification"
    private val flag = "archive.disabled"

    /**
     * @spec SPEC-428 Nr. 3 a) · Port vor Konfiguration und Verbindung
     * @spec SPEC-341 Nr. 1 i) · Suchschlüssel bleiben auch ohne Ablage Pflicht
     * @spec SPEC-411 Nr. 10 a) · fehlender Port und widersprüchliche Bindung
     */
    @Test
    fun `die Abschaltung löst allein die Pflicht der Ablage und verbietet jede Archivbindung`() {
        val bound = ModulstartDatenbank.archive()
        val missing = ErrorCode.PORT_NOT_CONFIGURED
        assertEquals(missing to "DeletionLogArchive", reject(null, config = mapOf(key to reason)))
        assertEquals(missing to "DeletionLogArchive", reject(null, marks = bound))
        assertEquals(missing to "DurableMarkArchive", reject(null, deletions = bound))
        assertEquals(missing to "LookupKeyProvider", reject(off, lookup = false))
        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID to flag, reject(off, deletions = bound))
        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID to flag, reject(off, marks = bound))
        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID to key, reject(ArchivePolicy(false, reason),
            marks = bound, deletions = bound))
    }

    /**
     * @spec SPEC-411 Nr. 10 a) · Begründung und abweichende Angaben
     * @spec SPEC-354 · fehlende und ungültige Kennung
     * @spec SPEC-428 Nr. 3 a) · vor dem Verbindungsaufbau
     */
    @Test
    fun `Fehler der Abschaltung nennen den Schlüssel vor der ersten Verbindung`() {
        val invalid = ErrorCode.ARCHIVE_CONFIGURATION_INVALID
        assertEquals(invalid to key, reject(ArchivePolicy(true)))
        assertEquals(invalid to key, reject(null, config = mapOf(flag to "true", key to "ä")))
        assertEquals(invalid to flag, reject(off, config = mapOf(flag to "false", key to reason)))
        assertEquals(invalid to key, reject(off, config = mapOf(flag to "true", key to "anders")))
        val bound = ModulstartDatenbank.archive()
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID to "INSTALLATION_ID",
            reject(null, "x!", deletions = bound, marks = bound))
        for (id in listOf(null, "", "x!")) {
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID to "INSTALLATION_ID", reject(off, id))
        }
    }

    private fun reject(
        policy: ArchivePolicy?,
        id: String? = "Werk",
        config: Map<String, String> = emptyMap(),
        lookup: Boolean = true,
        deletions: PostgresArchive? = null,
        marks: PostgresArchive? = null,
    ): Pair<ErrorCode, String?> {
        val failure = assertThrows<InitializationFailed> {
            Basiskomposition({ error("kein Zugriff") }, installationId = id,
                identityLookupKeys = ModulstartDatenbank.lookupKeys.takeIf { lookup },
                identityDeletionArchive = deletions, identityMarkArchive = marks,
                archiveConfiguration = config, archivePolicy = policy).close()
        }
        return failure.code to (failure.port ?: failure.parameter)
    }
}
