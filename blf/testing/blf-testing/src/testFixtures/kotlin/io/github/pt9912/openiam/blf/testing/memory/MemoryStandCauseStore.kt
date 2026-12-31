package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.StandCarrier
import io.github.pt9912.openiam.blf.api.StandMember
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.stands
import io.github.pt9912.openiam.blf.api.subject
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.util.UUID

/** Urheberträger in derselben Überlagerung und mit denselben Sperren wie der Objektbestand. */
class MemoryStandCauseStore : StandCauseStore {
    private data class Setup(val members: Set<String>)

    override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        val key = carrierKey(tenantId, stand)
        memory.lock(key, LockMode.EXCLUSIVE)
        val current = memory.get(key) as StandCarrier?
        val previous = current ?: fallback(memory, tenantId, stand)
        memory.put(key, previous.united(causes))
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
            if (memory.get(key) != null) conflict(memory)
            memory.put(key, StandCarrier(origin, setup = false))
        }
    }

    override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        val current = memory.get(carrierKey(tenantId, stand)) as StandCarrier? ?: fallback(memory, tenantId, stand)
        return current.read(stand, usedVersion)
    }

    override fun lockForConfirm(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): Map<StandKey, CauseSet> {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        return keys.distinct().sortedBy(::confirmationOrder).associateWith { stand ->
            val key = carrierKey(tenantId, stand)
            val missing = memory.get(key) == null
            memory.lock(key, LockMode.EXCLUSIVE)
            val own = memory.get(key) as StandCarrier?
            if (missing && own != null) conflict(memory)
            memory.confirmationLocks.add(tenantId to stand)
            val locked = own ?: fallback(memory, tenantId, stand).also { memory.put(key, it) }
            locked.causes
        }
    }

    override fun confirm(
        tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
        confirmedFrom: ConfirmedFrom, expected: CauseSet,
    ) {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        check(tenantId to stand in memory.confirmationLocks)
        val key = carrierKey(tenantId, stand)
        val current = memory.get(key) as StandCarrier?
        if (current == null || current.causes != expected || !expected.unknown) conflict(memory)
        memory.put(key, current.confirmed(stand, actors, confirmedFrom))
    }

    private fun conflict(memory: MemoryTransaction): Nothing =
        throw memory.abort(TransactionFailed(TransactionFailed.Kind.CONFLICT))

    override fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): List<ActorRecord> {
        tx.requireScope(tenantId)
        val memory = tx.memory()
        return keys.flatMap { (memory.get(carrierKey(tenantId, it)) as StandCarrier?)?.confirmedBy.orEmpty() }
            .distinct()
    }

    override fun unknownSubjects(
        tx: Transaction, tenantId: TenantId, after: CauseSubject?, limit: Int,
    ): List<CauseSubject> {
        tx.requireScope(tenantId)
        require(limit > 0)
        return tx.memory().entries(CARRIER).asSequence()
            .filter { (key, value) -> key.tenant == tenantId.value && (value as StandCarrier).causes.unknown }
            .map { (it.key.id as StandKey).subject() }.distinct()
            .filter { after == null || order.compare(it, after) > 0 }.sortedWith(order).take(limit).toList()
    }

    override fun unknownStands(
        tx: Transaction, tenantId: TenantId, subject: CauseSubject, members: Set<StandMember>,
    ): List<StandKey> {
        tx.requireScope(tenantId)
        val own = tx.memory().entries(CARRIER).keys.filter { it.tenant == tenantId.value }
            .map { it.id as StandKey }.filter { it.subject() == subject }.toSet()
        return subject.stands(own, members).filter { read(tx, tenantId, it, null).unknown }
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
            if (memory.get(key) == null) memory.put(key, StandCarrier(UNKNOWN, setup = true))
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

    private fun fallback(tx: MemoryTransaction, tenantId: TenantId, stand: StandKey): StandCarrier {
        fun inherited(anchor: StandKey.Position, member: String?): StandCarrier {
            val carrier = tx.get(carrierKey(tenantId, anchor)) as StandCarrier? ?: return StandCarrier(UNKNOWN)
            if (member != null && carrier.setup) {
                val setup = tx.get(setupKey(tenantId, anchor.typeId)) as Setup?
                if (setup != null && member !in setup.members) return StandCarrier(OPERATION)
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

    private companion object {
        val order = compareBy<CauseSubject>(
            { if (it is CauseSubject.Object) 0 else if (it is CauseSubject.Relation) 1 else 2 },
            { (it as? CauseSubject.Object)?.objectId?.toString() },
            { (it as? CauseSubject.Relation)?.relationTypeId },
            { (it as? CauseSubject.Member)?.typeId },
            { (it as? CauseSubject.Member)?.memberId },
        )

        const val CARRIER = "stand-cause"
        const val SETUP = "stand-cause-setup"
        val OPERATION = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val UNKNOWN = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)

        /** Die Schlüsselordnung unterscheidet die Kennungsposition auch vom Attribut mit dem Namen null. */
        fun confirmationOrder(stand: StandKey): String = CanonicalJson.write(when (stand) {
            is StandKey.Position -> listOf("position", stand.typeId, stand.objectId.toString(), stand.attributeId)
            is StandKey.Edges -> listOf("edges", stand.typeId, stand.sourceId.toString(), stand.relationTypeId)
            is StandKey.Assignments -> listOf("assignments", stand.identityId.toString(), stand.roleId.toString())
            is StandKey.Protection -> listOf("protection", stand.typeId, stand.memberId)
            is StandKey.Offers -> listOf("offers", stand.relationTypeId)
            is StandKey.Link -> listOf("link", stand.identityId.toString())
        })

        fun carrierKey(tenantId: TenantId, stand: StandKey) = Key(CARRIER, tenantId.value, stand)

        fun setupKey(tenantId: TenantId, typeId: String) = Key(SETUP, tenantId.value, typeId)
    }
}
