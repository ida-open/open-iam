package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import java.util.UUID

/** Ergänzt die Rollen der bereits aufgelösten Identität aus der gebundenen Lesetransaktion. */
internal fun PolicyRequest.withEffectiveRoles(
    view: PolicyReadView,
    clock: Clock,
    roleSource: () -> EffectiveRoleSource,
): PolicyRequest {
    val roles = subject.identity?.let { identity ->
        roleSource().effective(
            view.transaction, tenantId, UUID.fromString(identity.identityId), call?.time ?: clock.now(),
        )
    }.orEmpty()
    return copy(subject = subject.copy(roles = roles))
}
