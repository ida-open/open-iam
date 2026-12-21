package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/** PERS-CT-22 prüft zwei tatsächlich eingeschränkte Lesekompositionen auf demselben festgeschriebenen Bestand. */
internal fun replaySubjectContract(subject: ObjectStoreSubject) = with(subject) {
    val outgoing = contractId(231)
    val incoming = contractId(232)
    val isolated = contractId(233)
    val self = contractId(234)
    listOf(A, B).forEach { tenant ->
        for (id in listOf(outgoing, incoming, isolated, self)) insert(tenant, id, id.toString())
    }
    fun edge(tenant: TenantId, id: Long, kind: String, from: UUID, to: UUID) {
        unitOfWork.inTenant(tenant) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, contractId(id), kind, from, to, 1), fixtureOperationCauses)
        }
    }
    edge(A, 141, RELATION_MANY, outgoing, incoming)
    edge(A, 142, RELATION_MANY, outgoing, self)
    edge(A, 143, RELATION_SINGLE, self, self)
    edge(B, 144, RELATION_SINGLE, outgoing, isolated)
    val registrations = listOf(emptySet<String>() to emptySet(), setOf(STORE_OBJECT_TYPE) to setOf(RELATION_SINGLE))
    for ((types, kinds) in registrations) {
        val reader = openReader(types, kinds)
        oracle(reader.registeredTypes == types && reader.registeredRelations == kinds) {
            "Lesekomposition führt andere Typen oder Relationsarten"
        }
        checkReplaySubject(reader, A, outgoing, setOf(RELATION_MANY))
        checkReplaySubject(reader, A, incoming, setOf(RELATION_MANY))
        checkReplaySubject(reader, A, isolated, emptySet())
        checkReplaySubject(reader, A, self, setOf(RELATION_MANY, RELATION_SINGLE))
        checkReplaySubject(reader, B, isolated, setOf(RELATION_SINGLE))
        checkReplaySubject(reader, A, contractId(235), null)
    }
}

private fun checkReplaySubject(reader: ObjectStoreReader, tenant: TenantId, id: UUID, kinds: Set<String>?) {
    val expected = kinds?.let { ReplaySubject(STORE_OBJECT_TYPE, it) }
    reader.unitOfWork.inTenant(tenant) { tx ->
        oracle(reader.store.typeOf(tx, tenant, id) == expected?.typeId) { "Vorablesung verfehlt den gespeicherten Typ" }
        oracle(reader.store.lockReplaySubject(tx, tenant, id) == expected) { "Gesperrter Bestand weicht ab" }
    }
}
