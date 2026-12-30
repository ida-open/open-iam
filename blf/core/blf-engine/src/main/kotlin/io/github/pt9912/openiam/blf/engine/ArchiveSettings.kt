package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ArchivePolicy
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed

/** Bindet Schlüssel und Richtlinienobjekt beim Start. Die Portpflicht steht vor der Wertprüfung (SPEC-428 Nr. 3 a)). */
class ArchiveSettings(configuration: Map<String, String>, private val policy: ArchivePolicy?) {
    private val flag = configuration[DISABLED]
    private val reference = configuration[JUSTIFICATION]
    val disabled = flag == "true" || policy?.disabled == true

    /** Nach der Prüfung bezeichnet ein vorhandener Verweis die Abschaltung der ganzen Installation. */
    fun validate(
        installationId: String?,
        deletionBound: Boolean,
        marksBound: Boolean,
        databaseConfigured: Boolean,
    ): AuditDecisionJustification? {
        val configured = configuredPolicy()
        if (configured != null && policy != null) {
            if (configured.disabled != policy.disabled) invalid(DISABLED)
            if (configured.justification != policy.justification) invalid(JUSTIFICATION)
        }
        val reason = (configured ?: policy)?.justification
        if (!disabled) {
            if (reason != null) invalid(JUSTIFICATION)
            if (installationId != null) requireInstallation(installationId)
            return null
        }
        if (deletionBound || marksBound || databaseConfigured) invalid(DISABLED)
        val decision = try {
            AuditDecisionJustification(reason ?: invalid(JUSTIFICATION))
        } catch (_: IllegalArgumentException) {
            invalid(JUSTIFICATION)
        }
        requireInstallation(installationId)
        return decision
    }

    private fun requireInstallation(installationId: String?) {
        if (installationId == null || !INSTALLATION_ID.matches(installationId)) {
            throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "INSTALLATION_ID")
        }
    }

    private fun configuredPolicy(): ArchivePolicy? {
        if (flag == null && reference == null) return null
        return ArchivePolicy(flag?.let { it.toBooleanStrictOrNull() ?: invalid(DISABLED) } ?: false, reference)
    }

    private fun invalid(key: String): Nothing =
        throw InitializationFailed(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, parameter = key)

    private companion object {
        const val DISABLED = "archive.disabled"
        const val JUSTIFICATION = "archive.disabledJustification"
        val INSTALLATION_ID = Regex("[A-Za-z0-9_-]{1,64}")
    }
}
