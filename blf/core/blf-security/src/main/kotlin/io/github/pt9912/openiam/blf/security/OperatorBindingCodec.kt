package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SingleHolder
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256

/** Der gespeicherte Vollstand hält die Angaben einschließlich optionaler leerer Gruppen. */
internal object OperatorBindingCodec {
    fun write(binding: OperatorBinding): String = CanonicalJson.write(mapOf(
        "kind" to binding.kind.name,
        "adapterType" to binding.adapterType,
        "targetId" to binding.targetId,
        "location" to binding.location,
        "endpoints" to binding.endpoints.map { listOf(it.scheme, it.host, it.port) },
        "secretRefs" to binding.secretRefs.map(::secret),
        "workloadIdentity" to binding.workloadIdentity,
        "technicalAccounts" to binding.technicalAccounts,
        "referenceSecretRefs" to binding.referenceSecretRefs?.map(::secret),
        "singleHolder" to binding.singleHolder?.let { listOf(it.objectClass, it.justification) },
        "settings" to binding.settings,
    ))

    fun read(tenantId: TenantId, id: String, payload: String): OperatorBinding {
        val data = JsonReader.read(payload) as Map<*, *>
        return OperatorBinding(
            tenantId, id, BindingKind.valueOf(data.getValueFor("kind")), data.getValueFor("adapterType"),
            targetId = data["targetId"] as String?,
            location = data["location"] as String?,
            endpoints = (data["endpoints"] as List<*>).map {
                val endpoint = it as List<*>
                Endpoint(endpoint[0] as String, endpoint[1] as String, (endpoint[2] as Long).toInt())
            },
            secretRefs = (data["secretRefs"] as List<*>).map(::readSecret),
            workloadIdentity = data["workloadIdentity"] as String?,
            technicalAccounts = (data["technicalAccounts"] as List<*>).map { it as String },
            referenceSecretRefs = (data["referenceSecretRefs"] as List<*>?)?.map(::readSecret),
            singleHolder = (data["singleHolder"] as List<*>?)?.let { SingleHolder(it[0] as String, it[1] as String) },
            settings = (data["settings"] as Map<*, *>?)?.entries?.associate { (key, values) ->
                (key as String) to (values as List<*>).map { it as String }
            },
        )
    }

    private fun Map<*, *>.getValueFor(key: String) = this[key] as String

    private fun secret(ref: SecretRef) = listOf(ref.scope, ref.name)

    private fun readSecret(data: Any?): SecretRef {
        val pair = data as List<*>
        return SecretRef(pair[0] as String, pair[1] as String)
    }
}

/** Beide Rollen von Secret-Referenzen belegen denselben Schlüsselraum (SPEC-357 Nr. 2 a)). */
internal fun claimKeys(bindings: Collection<OperatorBinding>): Set<String> = buildSet {
    for (binding in bindings) {
        for (ref in binding.secretRefs + binding.referenceSecretRefs.orEmpty()) {
            add(claimKey("secretRef", ref.scope, ref.name))
        }
        binding.workloadIdentity?.let { add(claimKey("workloadIdentity", it)) }
        binding.location?.let { add(claimKey("location", it)) }
    }
}

private fun claimKey(vararg parts: String) = Sha256.hex(CanonicalJson.bytes(parts.toList()))
