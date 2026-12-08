package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TenantId
import java.net.URI
import java.nio.file.InvalidPathException
import java.nio.file.Path

/** Kompositionsangaben zum Ortsvertrag und zur Netznutzung einer eigenen Quelle. */
data class OperatorSourceProfile(val usesNetwork: Boolean, val validLocation: (String) -> Boolean)

internal class InvalidOperatorBinding : RuntimeException()

internal class OperatorBindingValidation(profiles: Map<String, OperatorSourceProfile>) {
    private val sources = BUILT_IN_SOURCES + profiles

    init {
        require(profiles.keys.none { it.isBlank() || it in BUILT_IN_SOURCES }) { "Quellprofilkennung ist reserviert" }
    }

    fun check(tenantId: TenantId, bindings: List<OperatorBinding>, removed: Set<String>) {
        val ids = bindings.map(OperatorBinding::bindingId)
        val targetIds = bindings.filter { it.kind == BindingKind.TARGET }.map(OperatorBinding::targetId)
        val invalidIds = (ids + removed).any { !BINDING_ID.matches(it) } ||
            ids.size != ids.toSet().size || ids.any { it in removed }
        if (invalidIds || targetIds.size != targetIds.toSet().size || bindings.any { !valid(it, tenantId) }
        ) throw InvalidOperatorBinding()
        val secrets = bindings.flatMap(OperatorBinding::secretRefs).toSet()
        if (bindings.any { binding -> binding.referenceSecretRefs.orEmpty().any { it in secrets } }) {
            throw InvalidOperatorBinding()
        }
    }

    private fun valid(binding: OperatorBinding, tenantId: TenantId): Boolean =
        binding.tenantId == tenantId && Charsets.UTF_8.newEncoder().canEncode(OperatorBindingCodec.write(binding)) &&
            (binding.secretRefs + binding.referenceSecretRefs.orEmpty()).all {
                it.scope.isNotBlank() && it.name.isNotBlank()
            } &&
            binding.endpoints.all { it.scheme.isNotBlank() && it.host.isNotBlank() && it.port in 1..MAX_PORT } &&
            when (binding.kind) {
                BindingKind.SOURCE -> validSource(binding)
                BindingKind.TARGET -> validTarget(binding)
            }

    private fun validSource(binding: OperatorBinding): Boolean {
        val profile = sources[binding.adapterType] ?: return false
        val location = binding.location ?: return false
        return binding.referenceSecretRefs == null && binding.singleHolder == null && profile.validLocation(location) &&
            (!profile.usesNetwork || binding.endpoints.isNotEmpty() && binding.secretRefs.isNotEmpty())
    }

    private fun validTarget(binding: OperatorBinding): Boolean {
        if (binding.targetId.isNullOrBlank() || binding.adapterType.isBlank() || binding.endpoints.isEmpty()) {
            return false
        }
        val declaration = binding.singleHolder ?: return true
        return SINGLE_HOLDER_CLASSES[binding.adapterType] == declaration.objectClass &&
            JUSTIFICATION.matches(declaration.justification)
    }

    private companion object {
        const val MAX_PORT = 65_535
        val BINDING_ID = Regex("[A-Za-z0-9_-]{1,64}")
        val JUSTIFICATION = Regex("[A-Za-z0-9._:/-]{1,128}")
        val SINGLE_HOLDER_CLASSES = mapOf("kubernetes" to "User", "vault" to "entity")
        val BUILT_IN_SOURCES = mapOf(
            "csv" to OperatorSourceProfile(false) { path ->
                try {
                    Path.of(path).isAbsolute
                } catch (_: InvalidPathException) {
                    false
                }
            },
            "successfactors" to OperatorSourceProfile(true, ::validSuccessFactors),
        )

        fun validSuccessFactors(location: String): Boolean {
            val uri = runCatching { URI(location) }.getOrNull() ?: return false
            val host = uri.host ?: return false
            return uri.scheme == "https" && host == host.lowercase() && uri.rawAuthority == host &&
                uri.rawQuery == null && uri.rawFragment == null && uri.rawPath.matches(Regex("/[^/]+"))
        }
    }
}
