package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.StandCarrier
import io.github.pt9912.openiam.blf.api.TransactionFailed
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
import java.time.Instant
import java.util.UUID

internal class JdbcStandCauses(private val connection: Connection, private val tenantId: TenantId) {
    /** Die Anlage schreibt die benannten Objektpositionen mit ihrem ersten tatsächlichen Urheber. */
    fun initialize(instance: ObjectInstance, causes: StandCauses) {
        val positions = listOf(StandKey.Position(instance.typeId, instance.id) to causes.getValue("\$id")) +
            instance.properties.keys.sorted().map { attribute ->
                StandKey.Position(instance.typeId, instance.id, attribute) to causes.getValue(attribute)
            }
        for ((stand, origin) in positions) {
            lock(key(stand))
            if (carrier(stand) != null) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            write(stand, StandCarrier(origin))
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
        val current = carrier(stand) ?: fallback(stand)
        write(stand, current.united(causes))
    }

    fun read(stand: StandKey, usedVersion: Long?): CauseSet =
        (carrier(stand) ?: fallback(stand)).read(stand, usedVersion)

    fun lockForConfirm(tx: JdbcTransaction, keys: List<StandKey>): Map<StandKey, CauseSet> =
        keys.distinct().sortedBy(::key).associateWith { stand ->
            val missing = carrier(stand) == null
            lock(key(stand))
            val own = carrier(stand)
            if (missing && own != null) conflict(tx)
            tx.confirmationLocks.add(tenantId to stand)
            val locked = own ?: fallback(stand).also { write(stand, it) }
            locked.causes
        }

    fun confirm(
        tx: JdbcTransaction, stand: StandKey, actors: CauseSet, confirmedFrom: ConfirmedFrom, expected: CauseSet,
    ) {
        check(tenantId to stand in tx.confirmationLocks)
        val current = carrier(stand)
        if (current == null || current.causes != expected || !expected.unknown) conflict(tx)
        val next = current.confirmed(stand, actors, confirmedFrom)
        connection.prepareStatement(
            "UPDATE blf_stand_cause SET causes = ?, confirmed_from = ?, confirmed_by = ? " +
                "WHERE tenant_id = ? AND stand_key = ?",
        ).use {
            it.setString(1, CauseSetCodec.write(next.causes))
            it.setString(2, when (confirmedFrom) {
                is ConfirmedFrom.Time -> confirmedFrom.time.toString()
                is ConfirmedFrom.Version -> confirmedFrom.version.toString()
            })
            it.setString(3, CauseSetCodec.write(CauseSet.of(actors.origins, next.confirmedBy)))
            it.setString(4, tenantId.value)
            it.setString(5, key(stand))
            if (it.executeUpdate() != 1) conflict(tx)
        }
    }

    private fun conflict(tx: JdbcTransaction): Nothing =
        throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))

    fun confirmers(keys: List<StandKey>) = keys.flatMap { carrier(it)?.confirmedBy.orEmpty() }.distinct()

    /** Die Sperre gilt auch bei fehlender Trägerzeile und hält bis zum Ende der Transaktion. */
    private fun lock(key: String) {
        connection.prepareStatement("SELECT pg_advisory_xact_lock(?)").use {
            it.setLong(1, AdvisoryLockKeys.standCause(tenantId, key))
            it.execute()
        }
    }

    private fun carrier(stand: StandKey): StandCarrier? = connection.prepareStatement(
        "SELECT causes, setup, confirmed_from, confirmed_by FROM blf_stand_cause " +
            "WHERE tenant_id = ? AND stand_key = ?",
    ).use {
        it.setString(1, tenantId.value)
        it.setString(2, key(stand))
        it.executeQuery().use { rows ->
            if (!rows.next()) null else StandCarrier(
                CauseSetCodec.read(rows.getString(1)), rows.getBoolean(2),
                rows.getString(3)?.let { text ->
                    if (stand is StandKey.Position) ConfirmedFrom.Version(text.toLong())
                    else ConfirmedFrom.Time(Instant.parse(text))
                },
                rows.getString(4)?.let { text -> CauseSetCodec.read(text).actors }.orEmpty(),
            )
        }
    }

    private fun write(stand: StandKey, carrier: StandCarrier) {
        connection.prepareStatement(
            "INSERT INTO blf_stand_cause (tenant_id, stand_key, object_type_id, object_id, " +
                "related_object_id, causes, setup, confirmed_from) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (tenant_id, stand_key) " +
                "DO UPDATE SET causes = excluded.causes, setup = excluded.setup",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, key(stand))
            it.setString(3, objectType(stand))
            it.setObject(4, objectId(stand))
            it.setObject(5, (stand as? StandKey.Assignments)?.roleId)
            it.setString(6, CauseSetCodec.write(carrier.causes))
            it.setBoolean(7, carrier.setup)
            it.setString(8, (carrier.confirmedFrom as? ConfirmedFrom.Version)?.version?.toString())
            it.executeUpdate()
        }
    }

    private fun fallback(stand: StandKey): StandCarrier {
        fun inherited(anchor: StandKey.Position, member: String?): StandCarrier {
            val carrier = carrier(anchor) ?: return StandCarrier(UNKNOWN)
            if (member != null && carrier.setup) {
                val setup = setupMembers(anchor.typeId)
                if (setup != null && member !in setup) return StandCarrier(OPERATION)
            }
            return carrier.inherited(stand)
        }
        return when (stand) {
            is StandKey.Position -> if (stand.attributeId == null) StandCarrier(UNKNOWN)
                else inherited(StandKey.Position(stand.typeId, stand.objectId), stand.attributeId)
            is StandKey.Edges -> inherited(StandKey.Position(stand.typeId, stand.sourceId), stand.relationTypeId)
            is StandKey.Assignments -> inherited(StandKey.Position("identity", stand.identityId), null)
            is StandKey.Link -> inherited(StandKey.Position("identity", stand.identityId), null)
            is StandKey.Offers, is StandKey.Protection -> StandCarrier(OPERATION)
        }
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
                    write(stand, StandCarrier(UNKNOWN, setup = true))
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
