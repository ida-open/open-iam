package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.ObjectInstance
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

    /** Die Anlage schreibt die benannten Objektpositionen mit ihrem ersten tatsächlichen Urheber. */
    fun initialize(instance: ObjectInstance, causes: StandCauses) {
        val positions = listOf(StandKey.Position(instance.typeId, instance.id) to causes.getValue("\$id")) +
            instance.properties.keys.sorted().map { attribute ->
                StandKey.Position(instance.typeId, instance.id, attribute) to causes.getValue(attribute)
            }
        for ((stand, origin) in positions) {
            lock(key(stand))
            check(carrier(stand) == null) { "Urheberträger einer neuen Objektposition besteht bereits" }
            write(stand, origin, setup = false)
        }
    }

    /** Die Aktualisierung vereinigt genau die benannten Positionen mit dem bisherigen Stand. */
    fun unitePositions(instance: ObjectInstance, causes: StandCauses) {
        causes.toSortedMap().forEach { (attribute, origin) ->
            unite(StandKey.Position(instance.typeId, instance.id, attribute), origin)
        }
    }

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
            "INSERT INTO blf_stand_cause (tenant_id, stand_key, object_type_id, object_id, " +
                "related_object_id, causes, setup) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (tenant_id, stand_key) " +
                "DO UPDATE SET causes = excluded.causes, setup = excluded.setup",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, key(stand))
            it.setString(3, objectType(stand))
            it.setObject(4, objectId(stand))
            it.setObject(5, (stand as? StandKey.Assignments)?.roleId)
            it.setString(6, CauseSetCodec.write(causes))
            it.setBoolean(7, setup)
            it.executeUpdate()
        }
    }

    private fun fallback(stand: StandKey): CauseSet = when (stand) {
        is StandKey.Position -> if (stand.attributeId == null) UNKNOWN
            else inherited(StandKey.Position(stand.typeId, stand.objectId), stand.attributeId)
        is StandKey.Edges -> inherited(StandKey.Position(stand.typeId, stand.sourceId), stand.relationTypeId)
        is StandKey.Assignments -> inherited(StandKey.Position("identity", stand.identityId), null)
        is StandKey.Offers, is StandKey.Protection -> OPERATION
        is StandKey.Link -> inherited(StandKey.Position("identity", stand.identityId), null)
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

    fun recordSetup(typeId: String, members: Set<String>, page: (UUID?) -> List<UUID>): Boolean {
        lock(CanonicalJson.write(listOf("setup", typeId)))
        if (setupMembers(typeId) != null) return false
        var marked = false
        var after: UUID? = null
        do {
            val objects = page(after)
            objects.forEach { id ->
                val stand = StandKey.Position(typeId, id)
                lock(key(stand))
                if (carrier(stand) == null) {
                    write(stand, UNKNOWN, setup = true)
                    marked = true
                }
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
        return marked
    }

    /** Die gesperrte Objektlöschung nimmt die Träger seiner Positionen, Kanten und Zuweisungsschlüssel mit. */
    fun removeObject(typeId: String, id: UUID) {
        val predicate = "tenant_id = ? AND ((object_type_id = ? AND object_id = ?) OR " +
            "(? = 'role' AND related_object_id = ?))"
        val keys = connection.prepareStatement(
            "SELECT stand_key FROM blf_stand_cause WHERE $predicate ORDER BY stand_key COLLATE \"C\"",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, typeId)
            it.setObject(3, id)
            it.setString(4, typeId)
            it.setObject(5, id)
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
        keys.forEach(::lock)
        connection.prepareStatement("DELETE FROM blf_stand_cause WHERE $predicate").use {
            it.setString(1, tenantId.value)
            it.setString(2, typeId)
            it.setObject(3, id)
            it.setString(4, typeId)
            it.setObject(5, id)
            it.executeUpdate()
        }
    }

    fun eraseTenant(limit: Int): Int =
        RecordErasure.standCauses().erase(JdbcTableErasure(connection), tenantId, limit)

    private companion object {
        val OPERATION = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val UNKNOWN = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)

        fun key(stand: StandKey): String = CanonicalJson.write(when (stand) {
            is StandKey.Position -> listOf("position", stand.typeId, stand.objectId.toString(), stand.attributeId)
            is StandKey.Edges -> listOf("edges", stand.typeId, stand.sourceId.toString(), stand.relationTypeId)
            is StandKey.Assignments -> listOf("assignments", stand.identityId.toString(), stand.roleId.toString())
            is StandKey.Protection -> listOf("protection", stand.typeId, stand.memberId)
            is StandKey.Offers -> listOf("offers", stand.relationTypeId)
            is StandKey.Link -> listOf("link", stand.identityId.toString())
        })

        fun objectType(stand: StandKey): String? = when (stand) {
            is StandKey.Offers, is StandKey.Protection -> null
            is StandKey.Position -> stand.typeId
            is StandKey.Edges -> stand.typeId
            is StandKey.Assignments, is StandKey.Link -> "identity"
        }

        fun objectId(stand: StandKey): UUID? = when (stand) {
            is StandKey.Offers, is StandKey.Protection -> null
            is StandKey.Position -> stand.objectId
            is StandKey.Edges -> stand.sourceId
            is StandKey.Assignments -> stand.identityId
            is StandKey.Link -> stand.identityId
        }
    }
}
