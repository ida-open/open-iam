package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Die Einrichtung braucht gültige PostgreSQL-Bezeichner, bevor sie Betreiber-SQL liefert. */
class PostgresVaultSetupTest {
    private val invalid = listOf("A", "vault\"; drop", "vault'--", "a".repeat(64))

    /** @spec SPEC-256 Nr. 7 · Form des Bezeichners der Eigentümerrolle */
    @Test
    fun `Eigentümerrolle muss ein zulässiger Bezeichner sein`() {
        for (name in invalid) rejected(name, "vault_app", "public")
    }

    /** @spec SPEC-256 Nr. 7 · Form des Bezeichners der Laufzeitrolle */
    @Test
    fun `Laufzeitrolle muss ein zulässiger Bezeichner sein`() {
        for (name in invalid) rejected("vault_owner", name, "public")
    }

    /** @spec SPEC-256 Nr. 7 · Form des Bezeichners des Quellschemas */
    @Test
    fun `Quellschema muss ein zulässiger Bezeichner sein`() {
        for (name in invalid) rejected("vault_owner", "vault_app", name)
    }

    /** @spec SPEC-256 Nr. 7 · verschiedene Rollen und ein Quellschema außerhalb des Schemas des Tresors */
    @Test
    fun `gleiche Rollen und das Schema des Tresors als Quelle sind abgewiesen`() {
        rejected("vault_owner", "vault_owner", "public")
        rejected("vault_owner", "vault_app", "blf_vault")
    }

    /** @spec SPEC-256 Nr. 7 · kürzester und längster zulässiger Bezeichner */
    @Test
    fun `Bezeichner mit einem und mit 63 Zeichen ergeben den Text der Anlage`() {
        val longest = "a" + "0_z".repeat(20) + "_9"
        for ((owner, runtime, source) in listOf(
            Triple("o", "r", "s"), Triple(longest, "r", "s"), Triple("o", longest, "s"), Triple("o", "r", longest),
        )) {
            val sql = PostgresVaultSetup.sql(owner, runtime, source)
            for (name in listOf(owner, runtime, source)) assertTrue(sql.contains(name), name)
        }
    }

    /** @spec SPEC-256 Nr. 7 · letzter Satz, Bezeichner und Rollen des Nachtrags */
    @Test
    fun `der Nachtrag verlangt zulässige Bezeichner und verschiedene Rollen`() {
        val calls = invalid.flatMap { listOf(it to "vault_app", "vault_owner" to it) } + ("vault_owner" to "vault_owner")
        for ((owner, runtime) in calls) {
            assertThrows(IllegalArgumentException::class.java, { PostgresVaultSetup.boundReadSql(owner, runtime) },
                "$owner $runtime")
        }
    }

    /**
     * Einrichtung und Nachtrag tragen denselben Text der Rollenprüfung und der Funktion samt Ausführungsrecht. Der
     * Nachtrag ist eine Transaktion, legt die Funktion als Eigentümerrolle an und führt keine weitere Funktion, Tabelle
     * und kein weiteres Recht.
     *
     * @spec SPEC-256 Nr. 7 · letzter Satz, Text des Nachtrags
     */
    @Test
    fun `Einrichtung und Nachtrag setzen denselben Text der Funktion ein`() {
        val setup = PostgresVaultSetup.sql("vault_owner", "vault_app")
        val upgrade = PostgresVaultSetup.boundReadSql("vault_owner", "vault_app")
        for (text in listOf(setup, upgrade)) {
            assertFalse(text.contains("{{"), text)
            assertTrue(text.startsWith("BEGIN;\n") && text.endsWith("\nCOMMIT;\n"), text)
        }
        val role = "SET LOCAL ROLE \"vault_owner\";"
        val (check, function) = upgrade.removeSuffix("COMMIT;\n").split(role).map { it.trim() }
        assertTrue(setup.startsWith(check), check)
        assertTrue(setup.contains(function), function)
        assertTrue(setup.indexOf(role) in 0..<setup.indexOf(function), function)
        assertEquals(listOf("get_entry_for_update"),
            Regex("CREATE OR REPLACE FUNCTION blf_vault\\.(\\w+)").findAll(upgrade).map { it.groupValues[1] }.toList())
        val statements = Regex("(?m)^(REVOKE|GRANT|ALTER|CREATE)\\b.*").findAll(upgrade).map { it.value }.toList()
        val signature = "FUNCTION blf_vault.get_entry_for_update(text, text, text, text)"
        assertEquals(listOf("REVOKE ALL ON $signature FROM PUBLIC;", "GRANT EXECUTE ON $signature TO \"vault_app\";"),
            statements.drop(1))
    }

    private fun rejected(owner: String, runtime: String, source: String) {
        assertThrows(IllegalArgumentException::class.java, { PostgresVaultSetup.sql(owner, runtime, source) },
            "$owner $runtime $source")
    }
}
