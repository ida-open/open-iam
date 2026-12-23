package io.github.pt9912.openiam.blf.persistence.postgresql

/**
 * Betreiber-DDL für das Tresorschema nach SPEC-236 Nr. 1 und SPEC-256 Nr. 7: die einmalige Einrichtung und der Nachtrag
 * an einem Tresor, der ohne die gebundene Lesung eingerichtet ist. Beide setzen denselben Text der Rollenprüfung und
 * der Funktion `get_entry_for_update` samt Ausführungsrecht ein.
 */
object PostgresVaultSetup {
    /**
     * Erzeugt die SQL-Transaktion zur Einrichtung. Der Betreiber führt sie mit seiner DDL-Rolle aus. Die Schemadatei
     * liefert vorher beide Tresortabellen im Schema [tableSchema].
     */
    fun sql(ownerRole: String, runtimeRole: String, tableSchema: String = "public"): String {
        require(tableSchema != VAULT_SCHEMA) { "Tresor braucht eigenes Schema" }
        return withRoles(resource("postgresql-vault"), ownerRole, runtimeRole)
            .replace("{{table_schema}}", identifier(tableSchema))
    }

    /**
     * Erzeugt die SQL-Transaktion, die einem eingerichteten Tresor `get_entry_for_update` gibt oder sie ersetzt. Sie
     * ist wiederholbar und lässt Einträge, Tabellen und die übrigen Funktionen unberührt. Der Betreiber führt sie mit
     * seiner DDL-Rolle aus; ohne Tresorschema scheitert sie ohne Wirkung.
     */
    fun boundReadSql(ownerRole: String, runtimeRole: String): String =
        withRoles(
            "{{check_roles}}\n\nSET LOCAL ROLE \"{{owner_role}}\";\n\n{{bound_read}}\n\nCOMMIT;\n",
            ownerRole, runtimeRole,
        )

    private fun withRoles(text: String, ownerRole: String, runtimeRole: String): String {
        require(ownerRole != runtimeRole) { "Tresor braucht eine eigene Rolle" }
        return text.replace("{{check_roles}}", resource("postgresql-vault-roles").trimEnd())
            .replace("{{bound_read}}", resource("postgresql-vault-bound-read").trimEnd())
            .replace("{{owner_role}}", identifier(ownerRole))
            .replace("{{runtime_role}}", identifier(runtimeRole))
    }

    private fun resource(name: String): String =
        checkNotNull(javaClass.getResourceAsStream("/META-INF/open-iam/$name.sql")).use {
            it.reader(Charsets.UTF_8).readText()
        }
}

internal const val VAULT_SCHEMA = "blf_vault"
