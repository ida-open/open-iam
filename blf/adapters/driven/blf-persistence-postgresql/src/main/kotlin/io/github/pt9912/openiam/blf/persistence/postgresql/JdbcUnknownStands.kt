package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.Connection
import java.util.UUID

/** Die Ersatzmenge kann unknown allein von der Kennungsposition desselben Gegenstands übernehmen. */
internal class JdbcUnknownStands(private val connection: Connection, private val tenantId: TenantId) {
    fun page(after: CauseSubject?, limit: Int): List<CauseSubject> {
        require(limit > 0)
        val cursor = when (after) {
            null -> Triple(-1, "", "")
            is CauseSubject.Object -> Triple(0, after.objectId.toString(), "")
            is CauseSubject.Relation -> Triple(1, after.relationTypeId, "")
            is CauseSubject.Member -> Triple(2, after.typeId, after.memberId)
        }
        return connection.prepareStatement(PAGE).use {
            it.setString(1, tenantId.value)
            it.setInt(2, cursor.first)
            it.setString(3, cursor.second)
            it.setString(4, cursor.third)
            it.setInt(5, limit)
            it.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) {
                        val id = rows.getString(2)
                        add(when (rows.getInt(1)) {
                            0 -> CauseSubject.Object(UUID.fromString(id))
                            1 -> CauseSubject.Relation(id)
                            else -> CauseSubject.Member(id, rows.getString(3))
                        })
                    }
                }
            }
        }
    }

    fun carrierKeys(subject: CauseSubject): Set<StandKey> = when (subject) {
        is CauseSubject.Member -> setOf(StandKey.Protection(subject.typeId, subject.memberId))
        is CauseSubject.Relation -> setOf(StandKey.Offers(subject.relationTypeId))
        is CauseSubject.Object -> connection.prepareStatement(
            "SELECT stand_key FROM blf_stand_cause WHERE tenant_id = ? AND object_id = ?",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, subject.objectId)
            it.executeQuery().use { rows ->
                buildSet { while (rows.next()) add(objectKey(subject.objectId, rows.getString(1))) }
            }
        }
    }

    private fun objectKey(id: UUID, text: String): StandKey {
        val fields = JsonReader.read(text) as List<*>
        return when (fields.first()) {
            "position" -> StandKey.Position(fields[1] as String, id, fields[3] as String?)
            "edges" -> StandKey.Edges(fields[1] as String, id, fields[3] as String)
            "assignments" -> StandKey.Assignments(id, UUID.fromString(fields[2] as String))
            "link" -> StandKey.Link(id)
            else -> error("Unbekannter Objektschlüssel")
        }
    }

    companion object {
        const val PAGE = """
            SELECT DISTINCT kind, id, member FROM (
                SELECT CASE WHEN object_id IS NOT NULL THEN 0
                            WHEN stand_key::json ->> 0 = 'offers' THEN 1 ELSE 2 END AS kind,
                       coalesce(object_id::text, stand_key::json ->> 1) COLLATE "C" AS id,
                       CASE WHEN object_id IS NULL THEN coalesce(stand_key::json ->> 2, '')
                            ELSE '' END COLLATE "C" AS member
                FROM blf_stand_cause WHERE tenant_id = ? AND causes::json ->> 'unknown' = 'true'
            ) subjects WHERE (kind, id, member) > (?, ?, ?) ORDER BY kind, id, member LIMIT ?
        """
    }
}
