package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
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
