package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortBinding
import io.github.pt9912.openiam.blf.api.InitializationPortPlan
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import java.util.Collections

/** Die geprüfte Pflichtstruktur und die tatsächlichen Instanzen derselben Bindung. */
class BoundInitializationParticipant private constructor(
    val participant: TypedInitializationParticipant,
    private val plan: InitializationPortPlan,
    bindings: List<InitializationPortBinding<*>>,
) {
    val bindings: List<InitializationPortBinding<*>> = Collections.unmodifiableList(bindings.toList())
    internal fun requireCurrent() {
        check(plan === participant.portPlan)
        val expected = ManifestPortKernel.active(plan.always, plan.conditional)
        check(expected == participant.obligations && bindings.map { it.obligation } == expected)
    }

    companion object {
        internal fun bind(
            participant: TypedInitializationParticipant,
            bindings: Collection<InitializationPortBinding<*>>,
        ): BoundInitializationParticipant {
            val byObligation = bindings.associateBy { it.obligation }
            require(byObligation.size == bindings.size)
            val plan = participant.portPlan
            val expected = ManifestPortKernel.active(plan.always, plan.conditional)
            check(expected == participant.obligations)
            val resolved = expected.map { obligation ->
                val port = obligation as? InitializationPort<*>
                    ?: throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = obligation.name)
                val binding = byObligation[port]
                if (binding?.instance == null ||
                    !port.type.isInstance(binding.instance)
                ) {
                    throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = obligation.name)
                }
                binding
            }
            return BoundInitializationParticipant(participant, plan, resolved)
        }
    }
}

/** Der gebundene Wert entsteht aus sämtlichen aktiven Sollverpflichtungen und ihren typisierten Instanzen. */
fun requireParticipantPorts(
    participant: TypedInitializationParticipant,
    bindings: Collection<InitializationPortBinding<*>>,
): BoundInitializationParticipant = BoundInitializationParticipant.bind(participant, bindings)
