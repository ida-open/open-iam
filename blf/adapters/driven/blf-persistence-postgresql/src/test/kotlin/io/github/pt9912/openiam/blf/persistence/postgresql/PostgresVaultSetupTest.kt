package io.github.pt9912.openiam.blf.persistence.postgresql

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

    private fun rejected(owner: String, runtime: String, source: String) {
        assertThrows(IllegalArgumentException::class.java, { PostgresVaultSetup.sql(owner, runtime, source) },
            "$owner $runtime $source")
    }
}
