package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.TenantId

/**
 * Eine Berechtigung erlaubt eine Aktion an jedem Objekt eines Typs im Mandanten, ohne Typ eine mandantenweite
 * (`TENANT`).
 */
data class Grant(val permission: String, val action: String, val typeId: String?)

/**
 * `PolicyPort` aus einer festen Zuteilung von Berechtigungen (`permissions` des Aufrufs) zu Aktion und Typ; ohne
 * passende Zuteilung `DENY` (Deny-by-default, SPEC-126).
 *
 * Grenze: Die ausgelieferte Policy wertet Modelle aus (SPEC-384); diese Zuteilung hat kein Modell, keine Bedingungen
 * und keine Rollen, liest die Lesesicht nicht und hält keine Festlegungen je Mandant. Eine Frage mit nicht aktiver
 * Identität verweigert sie (SPEC-382 Nr. 8); für die Installation verweigert sie jede Aktion.
 */
class GrantPolicy(grants: Collection<Grant>) : PolicyPort {
    private val byPermission = grants.groupBy { it.permission }

    override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
        if (request.subject.identity?.active == false) return PolicyDecision(PolicyDecision.Outcome.DENY)
        val permissions = request.call?.permissions.orEmpty()
        val allowed = permissions.any { permission ->
            byPermission[permission]
                .orEmpty()
                .any { it.action == request.action && it.typeId == request.resource.typeId }
        }
        return PolicyDecision(if (allowed) PolicyDecision.Outcome.ALLOW else PolicyDecision.Outcome.DENY)
    }

    override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>) = requests.map { decide(view, it) }

    override fun decideInstallation(view: PolicyReadView, request: InstallationPolicyRequest) =
        PolicyDecision(PolicyDecision.Outcome.DENY)

    override fun deleteTenant(tenantId: TenantId) = Unit
}
