package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.rules.AttributeRef

/** Gelesene Attribute und ihre Eingänge am Auslösertyp nach SPEC-401 Nr. 4 a) (4). */
internal class ActiveCalculationInputs(private val stands: RuleStands) {
    fun forReads(tx: Transaction, tenantId: TenantId, typeId: String, attributeIds: Set<String>): Set<String> {
        val start = attributeIds.mapTo(mutableSetOf()) { AttributeRef(typeId, it) }
        val graph = stands.active(tx, tenantId).flatMap { it.graph }
        // Der Weg zwischen zwei Attributen am Auslösertyp kann über andere Typen führen.
        return readDependencies(start, graph).filter { it.typeId == typeId }.mapTo(mutableSetOf()) { it.attributeId }
    }
}
