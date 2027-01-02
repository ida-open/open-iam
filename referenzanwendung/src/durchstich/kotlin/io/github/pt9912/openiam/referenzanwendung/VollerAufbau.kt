package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.iam.types.access.Role

/**
 * Startet die volle Anwendung mit dem Archiv und den Nachweisschlüsseln aus [ReferenzStartarchiv]; die Testklasse trägt
 * dessen Erweiterung. [types] führt `role`, weil die [Basiskomposition] das Mandantenmodell nur mit diesem Typ bindet.
 */
internal class VollerAufbau(private val messaging: CalculationMessaging? = null) : Bauart {
    override val types = listOf(Role::class.java)

    override fun start(basis: Grundlage): Aufbau = VolleAnwendung(Basiskomposition(
        basis.connections, basis.grants, basis.clock, allowlist = basis.legacyKeys, persistence = basis.persistence,
        lease = basis.lease, registry = basis.registry, identityLookupKeys = ReferenzStartarchiv.keys,
        identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        pseudonymKeys = basis.pseudonymKeys, calculationMessaging = messaging, engineLimits = basis.limits,
        engineObservability = basis.observability, customPolicy = basis.policy,
    ))
}
