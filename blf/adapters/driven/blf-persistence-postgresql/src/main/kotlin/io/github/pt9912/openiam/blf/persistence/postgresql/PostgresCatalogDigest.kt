package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.model.Sha256
import java.sql.Connection

/** Prüfsumme über Tabellen, Spalten, Constraints und Indizes des explizit gebundenen physischen Katalogs. */
object PostgresCatalogDigest {
    /** Die physischen Tabellen des Bereitstellungsschemas. */
    fun tables(connection: Connection): Set<String> = connection.prepareStatement(
        "SELECT table_class.relname FROM pg_catalog.pg_class table_class " +
            "JOIN pg_catalog.pg_namespace scope ON scope.oid = table_class.relnamespace " +
            "WHERE scope.nspname = 'public' AND table_class.relkind IN ('r', 'p')",
    ).use { statement ->
        statement.executeQuery().use { rows -> buildSet { while (rows.next()) add(rows.getString(1)) } }
    }

    fun read(connection: Connection, tables: Collection<String>): String {
        val names = connection.createArrayOf("text", tables.toTypedArray())
        try {
            return connection.prepareStatement(catalogQuery).use { statement ->
                statement.setArray(1, names)
                statement.executeQuery().use { rows ->
                    Sha256.hex(buildString {
                        while (rows.next()) appendLine(rows.getString(1))
                    })
                }
            }
        } finally {
            names.free()
        }
    }

    private val catalogQuery = """
            WITH managed AS (
                SELECT c.oid, c.relname, c.relkind, c.relispartition
                FROM pg_catalog.pg_class c JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
                WHERE n.nspname = 'public' AND c.relname = ANY (?)
            )
            SELECT definition FROM (
                SELECT jsonb_build_array('table', m.relname, m.relkind, m.relispartition)::text definition
                FROM managed m
                UNION ALL
                SELECT jsonb_build_array('column', m.relname, a.attname, format_type(a.atttypid, a.atttypmod),
                    a.attnotnull, a.attidentity, a.attgenerated, nc.nspname, col.collname,
                    pg_get_expr(d.adbin, d.adrelid))::text
                FROM managed m JOIN pg_catalog.pg_attribute a ON a.attrelid = m.oid
                LEFT JOIN pg_catalog.pg_collation col ON col.oid = a.attcollation
                LEFT JOIN pg_catalog.pg_namespace nc ON nc.oid = col.collnamespace
                LEFT JOIN pg_catalog.pg_attrdef d ON d.adrelid = m.oid AND d.adnum = a.attnum
                WHERE a.attnum > 0 AND NOT a.attisdropped
                UNION ALL
                SELECT jsonb_build_array('constraint', m.relname, c.conname, c.convalidated,
                    pg_get_constraintdef(c.oid))::text
                FROM managed m JOIN pg_catalog.pg_constraint c ON c.conrelid = m.oid
                UNION ALL
                SELECT jsonb_build_array('index', m.relname, i.indisvalid, i.indisready,
                    pg_get_indexdef(i.indexrelid))::text
                FROM managed m JOIN pg_catalog.pg_index i ON i.indrelid = m.oid
            ) physical_catalog ORDER BY definition COLLATE "C"
        """.trimIndent()
}
