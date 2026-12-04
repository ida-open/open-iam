package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.TenantId
import java.util.UUID

/** Beziehung [relationId] von [from] nach [to] (Richtung `FORWARD`). */
internal class Edge(val relationId: String, val from: UUID, val to: UUID)

/** Objekte, Identitäten und Beziehungen der Mandanten hinter dem Double, in der Reihenfolge ihrer Anlage. */
internal class QueryWorld {
    private val objects = HashMap<Pair<TenantId, String>, MutableList<UUID>>()
    private val identities = HashMap<TenantId, LinkedHashMap<String, Boolean>>()
    private val edges = HashMap<TenantId, MutableList<Edge>>()

    @Synchronized
    fun addObject(tenantId: TenantId, typeId: String, objectId: UUID) {
        objects.getOrPut(tenantId to typeId) { ArrayList() } += objectId
    }

    @Synchronized
    fun addIdentity(tenantId: TenantId, identityId: String, active: Boolean) {
        identities.getOrPut(tenantId) { LinkedHashMap() }[identityId] = active
    }

    @Synchronized
    fun relate(tenantId: TenantId, edge: Edge) {
        edges.getOrPut(tenantId) { ArrayList() } += edge
    }

    @Synchronized
    fun objectsOf(tenantId: TenantId, typeId: String): List<UUID> = objects[tenantId to typeId].orEmpty().toList()

    @Synchronized
    fun identitiesOf(tenantId: TenantId): List<String> = identities[tenantId]?.keys.orEmpty().toList()

    @Synchronized
    fun objectsOfAnyTenant(typeId: String): List<UUID> =
        objects.filterKeys { it.second == typeId }.values.flatten()

    @Synchronized
    fun identitiesOfAnyTenant(): List<String> = identities.values.flatMap { it.keys }.distinct()

    /** `null`, wenn es die Identität im Mandanten nicht gibt. */
    @Synchronized
    fun isActive(tenantId: TenantId, identityId: String): Boolean? = identities[tenantId]?.get(identityId)

    @Synchronized
    fun edgesOf(tenantId: TenantId): List<Edge> = edges[tenantId].orEmpty().toList()
}
