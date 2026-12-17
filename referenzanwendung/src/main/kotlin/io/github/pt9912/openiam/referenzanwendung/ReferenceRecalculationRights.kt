package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.engine.ModelRecalculationRights
import io.github.pt9912.openiam.blf.engine.ObjectMutationModelSource
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.engine.TargetRecalculationRights
import io.github.pt9912.openiam.iam.provisioning.ProvisioningTargetBinding

/** GrantPolicy hat keinen aktiven Modellstand. Die Zielversionen stammen aus den festen Bindungen der Komposition. */
internal class ReferenceRecalculationRights(bindings: List<ProvisioningTargetBinding>) : RecalculationRightsSource {
    private val targets = bindings.groupBy { it.tenantId }.mapValues { (_, bindings) ->
        bindings.associate { binding ->
            // ALL und ENTITLED lesen kein Objektattribut. Rollenberechtigungen zählen im Worker für alle Abbildungen.
            binding.targetId to TargetRecalculationRights(binding.mappingVersion, emptyMap())
        }
    }

    override fun current(tx: Transaction, tenantId: TenantId): RecalculationRights =
        RecalculationRights(model = null, targets = targets[tenantId].orEmpty())
}

/** Modellstand und Zielversionen für die Neuberechnung im Lesestand des Aufrufers. */
internal fun modelAndTargetRecalculationRights(
    models: ObjectMutationModelSource,
    targets: RecalculationRightsSource,
): RecalculationRightsSource = RecalculationRightsSource { tx, tenant ->
    val model = models.active(tx, tenant)?.let { active ->
        ModelRecalculationRights(active.stand, active.attributes.groupBy { it.typeId }
            .mapValues { (_, attributes) -> attributes.mapTo(mutableSetOf()) { it.attributeId } })
    }
    targets.current(tx, tenant).copy(model = model)
}
