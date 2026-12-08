package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction

/** Transaktionale Sicht auf aktives Modell und wirksame Zielabbildungen (SPEC-386 Nr. 6). */
fun interface RecalculationRightsSource {
    /** Ein nicht lesbarer Stand bricht den Aufruf ab. */
    fun current(tx: Transaction, tenantId: TenantId): RecalculationRights
}

/** [model] ist bei fachlich bestätigter Modellabwesenheit `null`. [targets] ist nach Zielkennung indiziert. */
data class RecalculationRights(
    val model: ModelRecalculationRights?,
    val targets: Map<String, TargetRecalculationRights>,
) {
    /** Hält Versionen und Attributmengen unabhängig von späteren Änderungen in der Quelle. */
    internal fun snapshot(): RecalculationRights = RecalculationRights(
        model?.copy(attributesByType = model.attributesByType.mapValues { (_, attributes) -> attributes.toSet() }),
        targets.mapValues { (_, target) ->
            target.copy(attributesByType = target.attributesByType.mapValues { (_, attributes) -> attributes.toSet() })
        },
    )
}

data class ModelRecalculationRights(val stand: ModelStand, val attributesByType: Map<String, Set<String>>)

data class TargetRecalculationRights(val mappingVersion: Long, val attributesByType: Map<String, Set<String>>)
