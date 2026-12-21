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
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der normale Kompositionseinstieg ermittelt den Zugang vor dem ersten SecretProvider-Aufruf. */
class BetreibergebundenesKeycloakZielTest {
    private val endpoint = Endpoint("https", "keycloak.invalid", 443)

    /**
     * @spec SPEC-357 Nr. 2 a) und Nr. 5 Derselbe vorbelegte SecretRef führt beim zweiten Mandanten zu OPERATOR_BINDING_INVALID. Getrennte Referenzen lassen sich je Mandant auflösen.
     */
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
            targets = listOf(Basiskomposition.keycloak(firstTenant, endpoint, targetId = "keycloak-first")),
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { first ->
            Basiskomposition(connect, secrets = provider,
                targets = listOf(Basiskomposition.keycloak(secondTenant, endpoint, targetId = "keycloak-second")),
                identityLookupKeys = LegacyIdentityFixture.keys,
                identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
            ).use { second ->
                first.unitOfWork.execute(TransactionScope.Installation) { tx ->
                    for (tenantId in listOf(firstTenant, secondTenant)) {
                        first.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(tenantId), TenantState.ACTIVE, 1, Instant.EPOCH))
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
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
                    first.operatorBindings.apply(firstTenant, listOf(firstBinding), listOf("restore-old"))
                }.code)
                checkCall(first.targetBindings.single())
                assertEquals(2, resolutions.size)
                first.operatorBindings.apply(firstTenant, listOf(firstBinding), emptyList())
                assertThrows<ProbeEnded> { call(first.targetBindings.single()) }
                assertEquals(Basiskomposition.KEYCLOAK_SECRET, resolutions.last())
                assertEquals(3, resolutions.size)
            }
        }
    }

    /**
     * @spec SPEC-357 Nr. 5 und 6 Die Auflösung nutzt den eigenen SecretRef. Der fremde Mandant erhält SCOPE_VIOLATION, die nicht mehr passende Bindungskennung CONNECTOR_CONFIGURATION_INVALID.
     * @spec SPEC-187 Nr. 13 Der Dateiprovider benötigt allein die Datei für die wirksame Referenz.
     */
    @Test
    fun `der Dateiprovider benötigt nur die tatsächlich übernommene Referenz`(@TempDir temp: Path) {
        val tenantId = TenantId("operator-keycloak-file")
        val distinct = SecretRef("operators", "only-file")
        val path = Files.writeString(temp.resolve("probe.json"), """{"password":"probe"}""")
        val provider = DateiSecretProvider(mapOf(distinct to SecretFile(path, SecretKind.PASSWORD)))
        val url = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
        Basiskomposition({ DriverManager.getConnection(url) }, secrets = provider,
            targets = listOf(Basiskomposition.keycloak(tenantId, endpoint)),
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(tenantId), TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            val configured = app.targetBindings.single()
            checkCall(configured)
            app.operatorBindings.apply(tenantId, emptyList(), emptyList())
            checkCall(configured)
            val accepted = Basiskomposition.keycloakOperatorBinding(tenantId, endpoint, secret = distinct)
            app.operatorBindings.apply(tenantId, listOf(accepted), emptyList())
            val wrongTenant = configured.ref().copy(tenantId = TenantId("foreign-tenant"))
            val foreign = configured.target.readState(wrongTenant, probeObject()).failure
            assertEquals(ConnectorFailure.ErrorClass.PERMANENT, foreign?.errorClass)
            assertEquals("SCOPE_VIOLATION", foreign?.reasonCode)
            assertEquals("CREDENTIALS_INVALID", call(configured).failure?.reasonCode)
            app.operatorBindings.apply(tenantId, listOf(accepted.copy(bindingId = "other")), listOf(accepted.bindingId))
            val mismatch = call(configured).failure
            assertEquals(ConnectorFailure.ErrorClass.PERMANENT, mismatch?.errorClass)
            assertEquals(ErrorCode.CONNECTOR_CONFIGURATION_INVALID.name, mismatch?.reasonCode)
        }
    }

    private fun checkCall(binding: ProvisioningTargetBinding) {
        val result = call(binding)
        assertEquals(ConnectorFailure.ErrorClass.RETRYABLE, result.failure?.errorClass)
    }

    private fun call(binding: ProvisioningTargetBinding) = binding.target.readState(binding.ref(), probeObject())

    private fun probeObject() = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("probe"))

    private class ProbeEnded : RuntimeException()
}
