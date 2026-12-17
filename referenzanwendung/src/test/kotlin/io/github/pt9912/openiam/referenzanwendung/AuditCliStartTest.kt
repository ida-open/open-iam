package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.JsonReader
import java.nio.file.Files
import java.nio.file.Path
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class AuditCliStartTest {
    @TempDir
    lateinit var directory: Path

    @Test
    fun `Fehlende oder leere Audit-Konfiguration fordert keine Verbindung an`() {
        val configured = configuration()

        for (key in configured.keys) {
            assertUnavailableBeforeConnection(configured - key)
            assertUnavailableBeforeConnection(configured + (key to " "))
        }
    }

    @Test
    fun `Ein unzulässiges Signierintervall fordert keine Verbindung an`() {
        val configured = configuration()

        for (interval in listOf("kein-intervall", "PT25H")) {
            assertUnavailableBeforeConnection(configured + (INTERVAL to interval))
        }
    }

    @Test
    fun `Ein Ausfall beim ersten Verbindungsbezug meldet genau einen ungelaufenen Prüflauf`() {
        val configured = configuration()

        for (environment in listOf(configured, configured + (INTERVAL to "PT12H"))) {
            val output = mutableListOf<String>()
            val requests = mutableListOf<String>()
            val status = AuditChainVerification.runFromEnvironment(environment::get, { url ->
                requests += url
                throw SQLException("Test-Datenhaltung ist nicht erreichbar")
            }, { output += it })

            assertEquals(listOf(JDBC_URL), requests)
            assertUnavailable(status, output)
        }
    }

    private fun assertUnavailableBeforeConnection(environment: Map<String, String>) {
        val output = mutableListOf<String>()
        val status = AuditChainVerification.runFromEnvironment(environment::get, {
            throw AssertionError("Die Audit-Konfiguration fordert keine Verbindung an")
        }, { output += it })

        assertUnavailable(status, output)
    }

    private fun assertUnavailable(status: Int, output: List<String>) {
        assertEquals(2, status)
        assertEquals(mapOf("result" to "NOT_EXECUTED", "scope" to "run"), JsonReader.read(output.single()))
    }

    private fun configuration(): Map<String, String> {
        val keys = Files.writeString(directory.resolve("keys.tsv"), "scope\tINSTALLATION\t-\t-\n")
        return mapOf(
            "OPENIAM_AUDIT_VERIFY_JDBC_URL" to JDBC_URL,
            "OPENIAM_AUDIT_VERIFY_INSTALLATION_ID" to "audit-start",
            "OPENIAM_AUDIT_VERIFY_KEYS" to keys.toString(),
        )
    }

    companion object {
        private const val JDBC_URL = "jdbc:postgresql://audit-start.invalid/audit"
        private const val INTERVAL = "OPENIAM_AUDIT_VERIFY_SIGNING_INTERVAL"
    }
}
