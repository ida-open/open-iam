package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/** Urheberträger in derselben Überlagerung und mit denselben Sperren wie der Objektbestand. */
class MemoryStandCauseStore : StandCauseStore {
    private data class Carrier(val causes: CauseSet, val setup: Boolean = false)

    private data class Setup(val members: Set<String>)

    override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        val key = carrierKey(tenantId, stand)
        memory.lock(key, LockMode.EXCLUSIVE)
        val current = memory.get(key) as Carrier?
        val previous = current?.causes ?: fallback(memory, tenantId, stand)
        val united = CauseSet.of(java.util.Set.copyOf(previous.origins + causes.origins),
            java.util.Set.copyOf(previous.actors + causes.actors),
            previous.unknown || causes.unknown)
        memory.put(key, Carrier(united, current?.setup == true))
    }

    /** Die neuen Positionsträger gehören zur angelegten Objektversion derselben Überlagerung. */
    internal fun initialize(tx: Transaction, tenantId: TenantId, instance: ObjectInstance, causes: StandCauses) {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        val positions = listOf(StandKey.Position(instance.typeId, instance.id) to causes.getValue("\$id")) +
            instance.properties.keys.sorted().map { attribute ->
                StandKey.Position(instance.typeId, instance.id, attribute) to causes.getValue(attribute)
            }
        for ((stand, origin) in positions) {
            val key = carrierKey(tenantId, stand)
            memory.lock(key, LockMode.EXCLUSIVE)
            check(memory.get(key) == null) { "Urheberträger einer neuen Objektposition besteht bereits" }
            memory.put(key, Carrier(origin, setup = false))
        }
    }

    override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey): CauseSet {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        return (memory.get(carrierKey(tenantId, stand)) as Carrier?)?.causes ?: fallback(memory, tenantId, stand)
    }

    override fun recordSetup(tx: Transaction, tenantId: TenantId, typeId: String, members: Set<String>) {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        val setup = setupKey(tenantId, typeId)
        memory.lock(setup, LockMode.EXCLUSIVE)
        if (memory.get(setup) != null) return
        val objects = memory.entries("object").values.map { it as ObjectInstance }
            .filter { it.tenantId == tenantId && it.typeId == typeId }
        for (instance in objects) {
            val key = carrierKey(tenantId, StandKey.Position(typeId, instance.id))
            memory.lock(key, LockMode.EXCLUSIVE)
            if (memory.get(key) == null) memory.put(key, Carrier(UNKNOWN, setup = true))
        }
        memory.put(setup, Setup(members.toSet()))
    }

    /** Entfernt die mit dem Objekt verbundenen Träger in seiner Löschtransaktion. */
    internal fun removeObject(tx: Transaction, tenantId: TenantId, typeId: String, id: UUID) {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        val doomed = memory.entries(CARRIER).keys.filter { key ->
            key.tenant == tenantId.value && when (val stand = key.id as StandKey) {
                is StandKey.Position -> stand.typeId == typeId && stand.objectId == id
                is StandKey.Edges -> stand.typeId == typeId && stand.sourceId == id
                is StandKey.Assignments -> (typeId == "identity" && stand.identityId == id) ||
                    (typeId == "role" && stand.roleId == id)
                is StandKey.Offers, is StandKey.Protection -> false
                is StandKey.Link -> typeId == "identity" && stand.identityId == id
            }
        }
        doomed.forEach { key ->
            memory.lock(key, LockMode.EXCLUSIVE)
            if (memory.get(key) != null) memory.remove(key)
        }
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        require(limit > 0) { "limit muss positiv sein" }
        tx.requireScope(tenantId)
        val memory = tx.memory()
        val keys = sequenceOf(CARRIER, SETUP).flatMap { memory.entries(it).keys }
            .filter { it.tenant == tenantId.value }.take(limit).toList()
        keys.forEach { memory.remove(it) }
        return keys.size
    }

    private fun fallback(tx: MemoryTransaction, tenantId: TenantId, stand: StandKey): CauseSet = when (stand) {
        is StandKey.Position -> if (stand.attributeId == null) UNKNOWN
            else inherited(tx, tenantId, StandKey.Position(stand.typeId, stand.objectId), stand.attributeId)
        is StandKey.Edges -> inherited(tx, tenantId, StandKey.Position(stand.typeId, stand.sourceId), stand.relationTypeId)
        is StandKey.Assignments -> inherited(tx, tenantId, StandKey.Position("identity", stand.identityId), null)
        is StandKey.Offers, is StandKey.Protection -> OPERATION
        is StandKey.Link -> inherited(tx, tenantId, StandKey.Position("identity", stand.identityId), null)
    }

    private fun inherited(
        tx: MemoryTransaction, tenantId: TenantId, anchor: StandKey.Position, member: String?,
    ): CauseSet {
        val carrier = tx.get(carrierKey(tenantId, anchor)) as Carrier? ?: return UNKNOWN
        if (member != null && carrier.setup) {
            val setup = tx.get(setupKey(tenantId, anchor.typeId)) as Setup?
            if (setup != null && member !in setup.members) return OPERATION
        }
        return carrier.causes
    }

    private companion object {
        const val CARRIER = "stand-cause"
        const val SETUP = "stand-cause-setup"
        val OPERATION = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val UNKNOWN = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)

        fun carrierKey(tenantId: TenantId, stand: StandKey) = Key(CARRIER, tenantId.value, stand)

        fun setupKey(tenantId: TenantId, typeId: String) = Key(SETUP, tenantId.value, typeId)
    }
}
