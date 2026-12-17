package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Endpoint as BindingEndpoint
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class BetreibergebundenesZielTest {
    private val tenant = TenantId("werkstatt")
    private val endpoints = listOf(Endpoint("https", "directory.invalid", 443), Endpoint("https", "replica.invalid", 443))
    private val secret = SecretRef("betreiber", "directory")
    private val referenceSecret = SecretRef("betreiber", "directory-references")
    private val connector = TargetProbe()
    private val configured = TargetRef(
        tenant, "directory", 1,
        TargetMapping(
            scope = emptyMap(),
            objects = listOf(ObjectMapping("identity", "member", AccountRule(AccountRule.Mode.ALL), Correlation("name", "x_email"))),
            entitlements = emptyList(),
            positiveList = emptyList(),
        ),
        TargetAccess("directory-binding", endpoints, emptyList()),
    )
    private val request = configured.copy(mappingVersion = 2)
    private val obj = TargetObject(
        UUID(0, 21), "member", TypedValue.Text("person@example.invalid"),
        externalId = "member-21", state = TargetObjectState.ACTIVE, assignments = emptyList(),
    )
    private val command = ProvisioningCommand("work-21", UUID(0, 22).toString(), request, obj)
    private val lookups = mutableListOf<Lookup>()
    private val lookup = Lookup(tenant, configured.targetId, configured.access.bindingId, connector.targetType)
    private val adopted = OperatorBinding(
        tenant, configured.access.bindingId, BindingKind.TARGET, connector.targetType,
        targetId = configured.targetId,
        endpoints = endpoints.map { BindingEndpoint(it.scheme, it.host, it.port) },
        secretRefs = listOf(secret),
        referenceSecretRefs = listOf(referenceSecret),
    )
    private var activeBinding: OperatorBinding? = adopted
    private var lookupFailure: RuntimeException? = null
    private val target = BetreibergebundenesZiel(connector, configured) { id, targetId, bindingId, adapter ->
        lookups += Lookup(id, targetId, bindingId, adapter)
        lookupFailure?.let { throw it }
        activeBinding
    }

    /** @spec SPEC-357 Nr. 5 Die Connector-Aufträge erhalten ihre Referenzen aus der wirksamen Zielbindung. */
    @Test
    fun `Lesen und Schreiben übernehmen die Betreiberreferenzen und behalten ihre fachlichen Eingänge`() {
        val expected = request.copy(access = request.access.copy(secretRefs = listOf(secret)))

        val read = target.readState(request, obj)
        val written = target.apply(command, QuietSession)

        assertEquals(connector.readResult, read)
        assertEquals(connector.writeResult, written)
        assertEquals(listOf(lookup, lookup), lookups)
        assertEquals(listOf(expected to obj), connector.reads)
        assertEquals(command.copy(target = expected), connector.writes.single().first)
        assertSame(QuietSession, connector.writes.single().second)
    }

    /**
     * @spec SPEC-300 Nr. 9 b) Der Auftrag bleibt an den Mandanten des Ziels gebunden.
     * @spec SPEC-137 Nr. 8 Abweisung eines unpassenden Geltungsraums.
     * @spec SPEC-139 Der Zielport meldet SCOPE_VIOLATION vor dem Connector-Aufruf.
     */
    @Test
    fun `Fremder Mandant wird auch bei abweichender Zielkennung vor dem Lookup abgewiesen`() {
        val other = request.copy(tenantId = TenantId("labor"))

        assertRejected(other, ConnectorFailure.ErrorClass.PERMANENT, "SCOPE_VIOLATION")
        assertRejected(other.copy(targetId = "another-directory"), ConnectorFailure.ErrorClass.PERMANENT, "SCOPE_VIOLATION")
        assertTrue(lookups.isEmpty())
    }

    /** @spec SPEC-357 Nr. 6 Abweichende Zielkonfiguration ergibt CONNECTOR_CONFIGURATION_INVALID. */
    @Test
    fun `Andere Zielkonfiguration im gleichen Mandanten erreicht die Bindungsabfrage nicht`() {
        val differentConfigurations = listOf(
            request.copy(targetId = "another-directory"),
            request.copy(access = request.access.copy(bindingId = "another-binding")),
            request.copy(access = request.access.copy(endpoints = endpoints + Endpoint("https", "unbound.invalid", 443))),
            request.copy(access = request.access.copy(secretRefs = listOf(SecretRef("probe", "unbound")))),
        )

        for (different in differentConfigurations) {
            assertRejected(different, ConnectorFailure.ErrorClass.PERMANENT, ErrorCode.CONNECTOR_CONFIGURATION_INVALID.name)
        }

        assertTrue(lookups.isEmpty())
    }

    /** @spec SPEC-357 Nr. 5 Fehlender wirksamer Stand bleibt ein temporärer Fehler ohne Zielwirkung. */
    @Test
    fun `Fehlender wirksamer Betreiberstand bleibt bei Lesen und Schreiben temporär`() {
        activeBinding = null

        assertRejected(request, ConnectorFailure.ErrorClass.RETRYABLE)
        assertEquals(listOf(lookup, lookup), lookups)
    }

    /** @spec SPEC-357 Nr. 6 Falsche Zielbindung ergibt einen Konfigurationsfehler. */
    @Test
    fun `Konfigurationsfehler der Bindungsabfrage ergibt eine dauerhafte Abweisung am Zielport`() {
        lookupFailure = BlfException(ErrorCode.CONNECTOR_CONFIGURATION_INVALID)

        assertRejected(request, ConnectorFailure.ErrorClass.PERMANENT, ErrorCode.CONNECTOR_CONFIGURATION_INVALID.name)
        assertEquals(listOf(lookup, lookup), lookups)
    }

    /** @spec SPEC-357 Nr. 6 Jeder konfigurierte Endpunkt hat im wirksamen Stand denselben Host, Port und dasselbe Schema. */
    @Test
    fun `Eine passende Adresse genügt nicht bei einer einzelnen Abweichung der zweiten Adresse`() {
        val second = adopted.endpoints.last()
        val differences = listOf(second.copy(scheme = "http"), second.copy(host = "other.invalid"), second.copy(port = 8443))

        for (different in differences) {
            activeBinding = adopted.copy(endpoints = listOf(adopted.endpoints.first(), different))
            assertRejected(request, ConnectorFailure.ErrorClass.PERMANENT, ErrorCode.CONNECTOR_CONFIGURATION_INVALID.name)
        }

        assertEquals(List(6) { lookup }, lookups)
    }

    /** Technische Probe für den Ausgang der Bindungsabfrage bei ausgefallener Datenhaltung. */
    @Test
    fun `Datenhaltungsfehler der Bindungsabfrage erreicht den Aufrufer vor jedem Connector-Auftrag`() {
        lookupFailure = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)

        val read = assertThrows<TransactionFailed> { target.readState(request, obj) }
        val written = assertThrows<TransactionFailed> { target.apply(command, QuietSession) }

        assertEquals(TransactionFailed.Kind.UNAVAILABLE, read.kind)
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, written.kind)
        assertEquals(listOf(lookup, lookup), lookups)
        assertTrue(connector.reads.isEmpty())
        assertTrue(connector.writes.isEmpty())
    }

    private fun assertRejected(ref: TargetRef, errorClass: ConnectorFailure.ErrorClass, reasonCode: String? = null) {
        val state = target.readState(ref, obj)
        val result = target.apply(command.copy(target = ref), QuietSession)

        assertTrue(state.matches.isEmpty())
        assertEquals(ProvisioningResult.Outcome.FAILED, result.outcome)
        assertEquals(errorClass, state.failure?.errorClass)
        assertEquals(errorClass, result.failure?.errorClass)
        if (reasonCode != null) {
            assertEquals(reasonCode, state.failure?.reasonCode)
            assertEquals(reasonCode, result.failure?.reasonCode)
        }
        assertTrue(connector.reads.isEmpty())
        assertTrue(connector.writes.isEmpty())
    }

    private data class Lookup(val tenant: TenantId, val targetId: String, val bindingId: String, val adapter: String)

    private class TargetProbe : ProvisioningTarget {
        override val targetType = "test-directory"
        val reads = mutableListOf<Pair<TargetRef, TargetObject>>()
        val writes = mutableListOf<Pair<ProvisioningCommand, ApplySession>>()
        val readResult = TargetState(listOf(ObservedObject(
            "member-21", TypedValue.Text("person@example.invalid"), FoundBy.EXTERNAL_ID,
            TargetObjectState.ACTIVE, emptyList(), emptyList(),
        )))
        val writeResult = ProvisioningResult(ProvisioningResult.Outcome.ACCEPTED, externalId = "member-21")

        override fun readState(target: TargetRef, obj: TargetObject): TargetState {
            reads += target to obj
            return readResult
        }

        override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
            writes += command to session
            return writeResult
        }
    }

    private object QuietSession : ApplySession {
        override fun beforeWrite() = unexpectedWrite()
        override fun recordDelivered(externalId: String) = unexpectedWrite()
        override fun recordCreation(proof: CreationProof) = unexpectedWrite()

        private fun unexpectedWrite(): Nothing = throw AssertionError("Die Connector-Probe führt keine Zieländerung aus")
    }
}
