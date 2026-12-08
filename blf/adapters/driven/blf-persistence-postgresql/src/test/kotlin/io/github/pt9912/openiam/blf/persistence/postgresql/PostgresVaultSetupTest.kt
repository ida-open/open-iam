package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/** Die Einrichtung braucht gültige PostgreSQL-Bezeichner, bevor sie Betreiber-SQL liefert. */
class PostgresVaultSetupTest {
    @Test
    fun `Eigentümerrolle muss ein zulässiger Bezeichner sein`() {
        assertThrows(IllegalArgumentException::class.java) {
            PostgresVaultSetup.sql("vault_owner'--", "vault_app", "public")
        }
    }

    @Test
    fun `Laufzeitrolle muss ein zulässiger Bezeichner sein`() {
        assertThrows(IllegalArgumentException::class.java) {
            PostgresVaultSetup.sql("vault_owner", "vault_app'--", "public")
        }
    }

    @Test
    fun `Quellschema muss ein zulässiger Bezeichner sein`() {
        assertThrows(IllegalArgumentException::class.java) {
            PostgresVaultSetup.sql("vault_owner", "vault_app", "public\"--")
        }
    }
}
