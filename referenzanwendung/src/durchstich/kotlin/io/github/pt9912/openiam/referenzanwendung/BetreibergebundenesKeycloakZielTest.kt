package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.provisioning.ProvisioningTargetBinding
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der normale Kompositionseinstieg ermittelt den Zugang vor dem ersten SecretProvider-Aufruf. */
class BetreibergebundenesKeycloakZielTest {
    private val endpoint = Endpoint("https", "keycloak.invalid", 443)

    @Test
    fun `Voreinstellung und explizite Referenzen gehen durch den installationsweiten Claim`() {
        val firstTenant = TenantId("operator-keycloak-first")
        val secondTenant = TenantId("operator-keycloak-second")
        val distinct = SecretRef("operators", "second")
        val resolutions = ArrayList<SecretRef>()
        val provider = SecretProvider { reference ->
            resolutions.add(reference)
            throw ProbeEnded()
        }
        val url = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
        val connect = { DriverManager.getConnection(url) }
        Basiskomposition(connect, secrets = provider,
            targets = listOf(Basiskomposition.keycloak(firstTenant, endpoint, targetId = "keycloak-first"))).use { first ->
            Basiskomposition(connect, secrets = provider,
                targets = listOf(Basiskomposition.keycloak(secondTenant, endpoint, targetId = "keycloak-second"))).use { second ->
                first.unitOfWork.execute(TransactionScope.Installation) { tx ->
                    for (tenantId in listOf(firstTenant, secondTenant)) {
                        first.tenants.insert(tx, Tenant(tenantId, TenantState.ACTIVE, 1, Instant.EPOCH))
                    }
                }
                checkCall(first.targetBindings.single())
                checkCall(second.targetBindings.single())
                assertTrue(resolutions.isEmpty())
                val firstBinding = Basiskomposition.keycloakOperatorBinding(firstTenant, endpoint, targetId = "keycloak-first")
                val secondBinding = Basiskomposition.keycloakOperatorBinding(secondTenant, endpoint, targetId = "keycloak-second")
                first.operatorBindings.apply(firstTenant, listOf(firstBinding), emptyList())
                assertEquals(ErrorCode.OPERATOR_BINDING_INVALID, assertThrows<BlfException> {
                    second.operatorBindings.apply(secondTenant, listOf(secondBinding), emptyList())
                }.code)
                checkCall(second.targetBindings.single())
                assertTrue(resolutions.isEmpty())
                second.operatorBindings.apply(secondTenant, listOf(secondBinding.copy(secretRefs = listOf(distinct))), emptyList())
                assertThrows<ProbeEnded> { call(first.targetBindings.single()) }
                assertThrows<ProbeEnded> { call(second.targetBindings.single()) }
                assertEquals(listOf(Basiskomposition.KEYCLOAK_SECRET, distinct), resolutions)
            }
        }
    }

    @Test
    fun `doppelte Ziel-IDs werden unabhängig von getrennten Referenzen abgewiesen`() {
        val first = Basiskomposition.keycloak(TenantId("first"), endpoint, secret = SecretRef("a", "one"))
        val second = Basiskomposition.keycloak(TenantId("second"), endpoint, secret = SecretRef("b", "two"))
        assertEquals(ErrorCode.CONNECTOR_CONFIGURATION_INVALID, assertThrows<BlfException> {
            Basiskomposition({ error("keine Datenbank erforderlich") },
                secrets = SecretProvider { error("kein Secret erforderlich") }, targets = listOf(first, second)).close()
        }.code)
    }

    private fun checkCall(binding: ProvisioningTargetBinding) {
        val result = call(binding)
        assertEquals(ConnectorFailure.ErrorClass.RETRYABLE, result.failure?.errorClass)
    }

    private fun call(binding: ProvisioningTargetBinding) = binding.target.readState(
        binding.ref(), TargetObject(UUID.randomUUID(), "user", TypedValue.Text("probe")),
    )

    private class ProbeEnded : RuntimeException()
}
