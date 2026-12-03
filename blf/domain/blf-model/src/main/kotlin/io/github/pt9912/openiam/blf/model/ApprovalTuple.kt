package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.TransactionScope

/** Rolle einer Unterschrift im Freigabenachweis (SPEC-041 a)). */
enum class ApprovalRole { AUTHOR, APPROVER }

/**
 * Unterschriebene Bytes einer Rolle (SPEC-463 Nr. 6): die kanonische Form des Arrays
 * `["rule-package", role, installationId, scope.kind, scope.tenantId, packageId, version, digest,
 * approvalPolicyVersion, signedAt]`; bei `scope` der Installation fehlt `scope.tenantId` (Nr. 6 a)). Unterzeichner und
 * Prüfer bilden sie gleich.
 */
data class ApprovalTuple(
    val installationId: String,
    val scope: TransactionScope,
    val packageId: String,
    val version: String,
    val digest: String,
    val approvalPolicyVersion: String,
) {
    fun bytes(role: ApprovalRole, signedAt: String): ByteArray {
        val binding = when (scope) {
            is TransactionScope.Tenant -> listOf("TENANT", scope.tenantId.value)
            TransactionScope.Installation -> listOf("INSTALLATION")
        }
        val items = listOf("rule-package", role.name, installationId) + binding +
            listOf(packageId, version, digest, approvalPolicyVersion, signedAt)
        return Jcs.bytes(JsonValue.Arr(items.map(JsonValue::Str)))
    }
}
