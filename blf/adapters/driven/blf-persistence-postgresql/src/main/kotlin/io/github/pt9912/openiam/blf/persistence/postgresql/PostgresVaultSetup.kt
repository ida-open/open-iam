package io.github.pt9912.openiam.blf.persistence.postgresql

/**
 * Einmaliges Betreiber-DDL für das Tresorschema nach SPEC-236 Nr. 1 und SPEC-256 Nr. 7.
 * Die Schemadatei liefert vorher beide Tresortabellen im angegebenen Quellschema.
 */
object PostgresVaultSetup {
    /** Erzeugt die SQL-Transaktion zur Einrichtung. Der Betreiber führt sie mit seiner DDL-Rolle aus. */
    fun sql(ownerRole: String, runtimeRole: String, tableSchema: String = "public"): String {
        require(ownerRole != runtimeRole && tableSchema != VAULT_SCHEMA) { "Tresor braucht eigene Rolle und Schema" }
        return checkNotNull(javaClass.getResourceAsStream("/META-INF/open-iam/postgresql-vault.sql")).use {
            it.reader(Charsets.UTF_8).readText()
        }.replace("{{owner_role}}", identifier(ownerRole))
            .replace("{{runtime_role}}", identifier(runtimeRole))
            .replace("{{table_schema}}", identifier(tableSchema))
    }
}

internal const val VAULT_SCHEMA = "blf_vault"
