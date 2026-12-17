package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.security.AdoptOperatorBindings
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState

/** Der Zielaufruf erhält die Secret-Referenzen des wirksamen Betreiberstands. */
internal class BetreibergebundenesZiel(
    private val connector: ProvisioningTarget,
    private val configured: TargetRef,
    private val activeTarget: (TenantId, String, String, String) -> OperatorBinding?,
) : ProvisioningTarget by connector {
    constructor(
        connector: ProvisioningTarget,
        configured: TargetRef,
        operatorBindings: AdoptOperatorBindings,
    ) : this(connector, configured, operatorBindings::activeTarget)

    override fun readState(target: TargetRef, obj: TargetObject): TargetState {
        return try {
            connector.readState(access(target), obj)
        } catch (denied: AccessDenied) {
            TargetState(emptyList(), denied.failure)
        }
    }

    override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
        return try {
            connector.apply(command.copy(target = access(command.target)), session)
        } catch (denied: AccessDenied) {
            ProvisioningResult(ProvisioningResult.Outcome.FAILED, failure = denied.failure)
        }
    }

    private fun access(request: TargetRef): TargetRef {
        if (request.tenantId != configured.tenantId) throw AccessDenied(FOREIGN_TENANT)
        if (request.targetId != configured.targetId || request.access != configured.access) {
            throw AccessDenied(INVALID_CONFIGURATION)
        }
        val binding = try {
            activeTarget(configured.tenantId, configured.targetId, configured.access.bindingId,
                connector.targetType)
        } catch (failure: BlfException) {
            if (failure.code != ErrorCode.CONNECTOR_CONFIGURATION_INVALID) throw failure
            throw AccessDenied(INVALID_CONFIGURATION)
        } ?: throw AccessDenied(RETRYABLE)
        if (configured.access.endpoints.any { address ->
                binding.endpoints.none {
                    it.scheme == address.scheme && it.host == address.host && it.port == address.port
                }
            }
        ) throw AccessDenied(INVALID_CONFIGURATION)
        return request.copy(access = configured.access.copy(secretRefs = binding.secretRefs))
    }

    private class AccessDenied(val failure: ConnectorFailure) : RuntimeException()

    private companion object {
        val RETRYABLE = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)
        val FOREIGN_TENANT = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "SCOPE_VIOLATION")
        val INVALID_CONFIGURATION = ConnectorFailure(
            ConnectorFailure.ErrorClass.PERMANENT, ErrorCode.CONNECTOR_CONFIGURATION_INVALID.name,
        )
    }
}
