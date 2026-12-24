package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortGroup
import io.github.pt9912.openiam.blf.api.InitializationPortPlan
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant

/**
 * Bedingte Pflichtverträge der Engine beim Start (SPEC-388 Nr. 1). `PolicyDataSource` ist verlangt, wenn die
 * ausgelieferte Policy gebunden ist ([modelPolicyBound]) oder ein Typ aus [snapshots], gleich welcher, ein Attribut mit
 * `DETERMINISTIC` führt. `TOKENIZED` allein verlangt sie nicht. Grenze: Die Ports nach SPEC-236 stehen nicht in diesem
 * Plan; ihre Bindung prüft die Komposition.
 */
class EngineInitializationPorts(
    snapshots: Collection<SchemaSnapshot>,
    modelPolicyBound: Boolean,
) : TypedInitializationParticipant {
    /** Wahr, wenn `PolicyDataSource` zu den verlangten Verträgen gehört. */
    val policyDataRequired: Boolean = modelPolicyBound || snapshots.any { type ->
        type.propertyDefinitions.any { it.pseudonymization == Pseudonymization.DETERMINISTIC }
    }

    override val portPlan = InitializationPortPlan(
        emptyList(), InitializationPortGroup(policyDataRequired, POLICY_DATA_SOURCE),
    )

    companion object {
        val POLICY_DATA_SOURCE = InitializationPort("PolicyDataSource", PolicyDataSource::class.java)
    }
}
