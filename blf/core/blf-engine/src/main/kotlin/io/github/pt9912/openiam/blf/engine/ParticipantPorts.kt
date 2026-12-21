package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortBinding
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import java.util.Collections

/** Die geprüfte Pflichtstruktur und die tatsächlichen Instanzen derselben Bindung. */
class BoundInitializationParticipant private constructor(
    val participant: TypedInitializationParticipant,
    bindings: List<InitializationPortBinding<*>>,
) {
    val bindings: List<InitializationPortBinding<*>> = Collections.unmodifiableList(bindings.toList())
    internal fun requireCurrent() {
        check(bindings.map { it.obligation } == participant.obligations)
    }

    companion object {
        internal fun bind(
            participant: TypedInitializationParticipant,
            bindings: Collection<InitializationPortBinding<*>>,
        ): BoundInitializationParticipant {
            val byObligation = bindings.associateBy { it.obligation }
            require(byObligation.size == bindings.size)
            val resolved = participant.obligations.map { obligation ->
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
            return BoundInitializationParticipant(participant, resolved)
        }
    }
}

/** Der gebundene Wert entsteht aus sämtlichen aktiven Sollverpflichtungen und ihren typisierten Instanzen. */
fun requireParticipantPorts(
    participant: TypedInitializationParticipant,
    bindings: Collection<InitializationPortBinding<*>>,
): BoundInitializationParticipant = BoundInitializationParticipant.bind(participant, bindings)
