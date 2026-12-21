package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.Connection
import java.util.UUID

internal class JdbcStandCauses(private val connection: Connection, private val tenantId: TenantId) {
    private data class Carrier(val causes: CauseSet, val setup: Boolean)

    fun unite(stand: StandKey, causes: CauseSet) {
        lock(key(stand))
        val current = carrier(stand)
        val previous = current?.causes ?: fallback(stand)
        val united = CauseSet.of(previous.origins + causes.origins, previous.actors + causes.actors,
            previous.unknown || causes.unknown)
        write(stand, united, current?.setup == true)
    }

    fun read(stand: StandKey): CauseSet = carrier(stand)?.causes ?: fallback(stand)

    /** Die Sperre gilt auch bei fehlender Trägerzeile und hält bis zum Ende der Transaktion. */
    private fun lock(key: String) {
        connection.prepareStatement("SELECT pg_advisory_xact_lock(?)").use {
            it.setLong(1, AdvisoryLockKeys.standCause(tenantId, key))
            it.execute()
        }
    }

    private fun carrier(stand: StandKey): Carrier? = connection.prepareStatement(
        "SELECT causes, setup FROM blf_stand_cause WHERE tenant_id = ? AND stand_key = ?",
    ).use {
        it.setString(1, tenantId.value)
        it.setString(2, key(stand))
        it.executeQuery().use { rows ->
            if (rows.next()) Carrier(CauseSetCodec.read(rows.getString(1)), rows.getBoolean(2)) else null
        }
    }

    private fun write(stand: StandKey, causes: CauseSet, setup: Boolean) {
        connection.prepareStatement(
            "INSERT INTO blf_stand_cause (tenant_id, stand_key, object_id, causes, setup) VALUES (?, ?, ?, ?, ?) " +
                "ON CONFLICT (tenant_id, stand_key) DO UPDATE SET causes = excluded.causes, setup = excluded.setup",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, key(stand))
            it.setObject(3, objectId(stand))
            it.setString(4, CauseSetCodec.write(causes))
            it.setBoolean(5, setup)
            it.executeUpdate()
        }
    }

    private fun fallback(stand: StandKey): CauseSet = when (stand) {
        is StandKey.Position -> if (stand.attributeId == null) UNKNOWN
            else inherited(StandKey.Position(stand.typeId, stand.objectId), stand.attributeId)
        is StandKey.Edges -> inherited(StandKey.Position(stand.typeId, stand.sourceId), stand.relationTypeId)
        is StandKey.Assignments -> inherited(StandKey.Position("identity", stand.identityId), null)
    }

    private fun inherited(anchor: StandKey.Position, member: String?): CauseSet {
        val carrier = carrier(anchor) ?: return UNKNOWN
        if (member != null && carrier.setup) {
            val setup = setupMembers(anchor.typeId)
            if (setup != null && member !in setup) return OPERATION
        }
        return carrier.causes
    }

    private fun setupMembers(typeId: String): List<String>? = connection.prepareStatement(
        "SELECT members FROM blf_stand_cause_setup WHERE tenant_id = ? AND type_id = ?",
    ).use {
        it.setString(1, tenantId.value)
        it.setString(2, typeId)
        it.executeQuery().use { rows ->
            if (rows.next()) (JsonReader.read(rows.getString(1)) as List<*>).map { it as String } else null
        }
    }

    fun recordSetup(typeId: String, members: Set<String>, page: (UUID?) -> List<UUID>) {
        lock(CanonicalJson.write(listOf("setup", typeId)))
        if (setupMembers(typeId) != null) return
        var after: UUID? = null
        do {
            val objects = page(after)
            objects.forEach { id ->
                val stand = StandKey.Position(typeId, id)
                lock(key(stand))
                if (carrier(stand) == null) write(stand, UNKNOWN, setup = true)
            }
            after = objects.lastOrNull()
        } while (after != null)
        connection.prepareStatement(
            "INSERT INTO blf_stand_cause_setup (tenant_id, type_id, members) VALUES (?, ?, ?)",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, typeId)
            it.setString(3, CanonicalJson.write(members.sorted()))
            it.executeUpdate()
        }
    }

    fun eraseTenant(limit: Int): Int {
        val removed = erase("blf_stand_cause", "stand_key", limit)
        return if (removed == limit) removed else removed + erase("blf_stand_cause_setup", "type_id", limit - removed)
    }

    private fun erase(table: String, column: String, limit: Int): Int = connection.prepareStatement(
        "DELETE FROM $table WHERE tenant_id = ? AND $column IN " +
            "(SELECT $column FROM $table WHERE tenant_id = ? ORDER BY $column LIMIT ?)",
    ).use {
        it.setString(1, tenantId.value)
        it.setString(2, tenantId.value)
        it.setInt(3, limit)
        it.executeUpdate()
    }

    private companion object {
        val OPERATION = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val UNKNOWN = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)

        fun key(stand: StandKey): String = CanonicalJson.write(when (stand) {
            is StandKey.Position -> listOf("position", stand.typeId, stand.objectId.toString(), stand.attributeId)
            is StandKey.Edges -> listOf("edges", stand.typeId, stand.sourceId.toString(), stand.relationTypeId)
            is StandKey.Assignments -> listOf("assignments", stand.identityId.toString(), stand.roleId.toString())
        })

        fun objectId(stand: StandKey): UUID = when (stand) {
            is StandKey.Position -> stand.objectId
            is StandKey.Edges -> stand.sourceId
            is StandKey.Assignments -> stand.identityId
        }
    }
}
