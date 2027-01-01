package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import java.sql.Connection

/** Aufeinanderfolgende Stände eines Typs: [ReleaseOptional] ist zu [ReleaseOne] kompatibel, [ReleaseRequired] nicht. */
internal const val RELEASE_TYPE = "schema_restart"

@ObjectType(RELEASE_TYPE)
data class ReleaseOne(val label: String)

@ObjectType(RELEASE_TYPE)
data class ReleaseOptional(val label: String, val hint: String?)

@ObjectType(RELEASE_TYPE)
data class ReleaseRequired(val label: String, val hint: String)

internal fun releaseRegistry(type: Class<*>): TypeRegistry =
    TypeRegistry.register("referenzanwendung", listOf(object : TypeModuleProvider {
        override val types: List<Class<*>> = listOf(type)
    }))

/** Spalten, Bedingungen und Indizes des Schemas `public`. */
internal fun Connection.physicalCatalog(): List<String> = lines(
    """
    SELECT concat_ws('|', table_name, ordinal_position, column_name, udt_name, is_nullable, coalesce(column_default, ''))
    FROM information_schema.columns WHERE table_schema = 'public' ORDER BY table_name, ordinal_position
    """.trimIndent(),
) + lines(
    """
    SELECT concat_ws('|', t.relname, c.conname, pg_get_constraintdef(c.oid))
    FROM pg_constraint c JOIN pg_class t ON t.oid = c.conrelid JOIN pg_namespace n ON n.oid = t.relnamespace
    WHERE n.nspname = 'public' ORDER BY t.relname, c.conname
    """.trimIndent(),
) + lines("SELECT indexdef FROM pg_indexes WHERE schemaname = 'public' ORDER BY tablename, indexname")

internal fun Connection.lines(sql: String): List<String> = createStatement().use { statement ->
    statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
}
