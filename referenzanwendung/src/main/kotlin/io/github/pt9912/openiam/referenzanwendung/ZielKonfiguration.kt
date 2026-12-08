package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.iam.provisioning.ProvisioningTargetBinding

/** Baut den Connector für das Ziel aus dem Provider der Komposition. */
class ZielKonfiguration(
    val requiresSecrets: Boolean,
    private val binder: (SecretProvider) -> ProvisioningTargetBinding,
) {
    /** Bindung mit einem Connector, der [secrets] trägt. */
    fun bind(secrets: SecretProvider): ProvisioningTargetBinding = binder(secrets)

    /** Dieselbe Konfiguration, deren Bindung [change] abwandelt. */
    fun mit(change: (ProvisioningTargetBinding) -> ProvisioningTargetBinding): ZielKonfiguration =
        ZielKonfiguration(requiresSecrets) { change(binder(it)) }
}
