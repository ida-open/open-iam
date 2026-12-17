package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection

/**
 * Schreibteil der Berechnungsstände über die Transaktionsverbindung.
 * Kopplung: Eintrag in `tools/repo/coverage/jdbc-ausnahmen.tsv`; die Klasse bleibt ohne Zweig.
 */
internal class JdbcRecalculationStandWrites(private val connection: Connection) : RecalculationStandWrites {
    override fun record(key: RecalculationStandKey, attributes: Set<String>, sequence: Long): Int =
        connection.prepareStatement(
            """
            WITH proposed AS (
                SELECT ?::text AS tenant_id, ?::uuid AS object_id, ?::text AS package_id,
                    ?::bigint AS sequence, unnest(?::text[]) AS attribute_id
            )
            INSERT INTO blf_recalculation_stand (tenant_id, object_id, package_id, attribute_id, sequence)
            SELECT tenant_id, object_id, package_id, attribute_id, sequence FROM proposed
            WHERE NOT EXISTS (
                SELECT 1 FROM proposed
                JOIN blf_recalculation_stand AS persisted USING (tenant_id, object_id, package_id, attribute_id)
                WHERE persisted.sequence > proposed.sequence
            )
            ON CONFLICT (tenant_id, object_id, package_id, attribute_id) DO UPDATE SET sequence = excluded.sequence
            WHERE blf_recalculation_stand.sequence <= excluded.sequence
            """.trimIndent(),
        ).use {
            it.setString(1, key.tenantId.value)
            it.setObject(2, key.objectId)
            it.setString(3, key.packageId)
            it.setLong(4, sequence)
            val array = connection.createArrayOf("text", attributes.toTypedArray())
            try {
                it.setArray(5, array)
                it.executeUpdate()
            } finally {
                array.free()
            }
        }
}
