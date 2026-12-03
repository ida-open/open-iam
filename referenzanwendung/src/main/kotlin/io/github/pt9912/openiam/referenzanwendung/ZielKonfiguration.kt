package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.iam.provisioning.ProvisioningTargetBinding

/**
 * Konfiguration eines Ziels der Basiskomposition: nennt die Referenzen seiner Zugangsdaten ([secretRefs]) und baut die
 * Bindung samt Connector aus dem `SecretProvider` der Komposition ([bind]). Die Komposition ruft [bind] erst, wenn jede
 * Referenz einen angebundenen Provider hat (SPEC-095 f) (2)).
 */
class ZielKonfiguration(
    val secretRefs: List<SecretRef>,
    private val binder: (SecretProvider) -> ProvisioningTargetBinding,
) {
    /** Bindung mit einem Connector, der [secrets] trägt. */
    fun bind(secrets: SecretProvider): ProvisioningTargetBinding = binder(secrets)

    /** Dieselbe Konfiguration, deren Bindung [change] abwandelt. */
    fun mit(change: (ProvisioningTargetBinding) -> ProvisioningTargetBinding): ZielKonfiguration =
        ZielKonfiguration(secretRefs) { change(binder(it)) }
}
