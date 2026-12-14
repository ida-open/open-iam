package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BrokerConsumers
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LocalEventConsumer
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

internal class BrokerIntakeBindingTest {
    /**
     * @spec SPEC-429 Nr. 5 d)
     * @spec SPEC-429 Nr. 5 e)
     * @spec SPEC-492 Nr. 8 b)
     */
    @Test
    fun `nur gebundene Rollen führen den unveränderten Namen und ihre Typen`() {
        val recalc = mapOf(BrokerKernelRole.RECALCULATION to handler)
        val process = mapOf(BrokerKernelRole.PROCESS to handler)
        val consumer = listOf(
            consumer("alpha", setOf(OBJECT, CUSTOM)),
            consumer("beta", setOf(RELATION, CUSTOM)),
        )
        val recalcTypes = mapOf("blf_Probe-7_X_recalculation" to setOf(OBJECT, RELATION))
        val processTypes = mapOf("blf_Probe-7_X_process" to setOf(OBJECT, RELATION, CUSTOM, ADDITIONAL))
        val consumerTypes = mapOf("blf_Probe-7_X_consumer" to setOf(OBJECT, RELATION, CUSTOM))
        assertEquals(emptyMap<String, Set<String>>(), subscriptions(binding()))
        assertEquals(recalcTypes, subscriptions(binding(roles = recalc)))
        assertEquals(processTypes, subscriptions(binding(roles = process)))
        assertEquals(consumerTypes, subscriptions(binding(consumers = consumer, ids = listOf("alpha", "beta"))))
        assertEquals(recalcTypes + processTypes + consumerTypes, subscriptions(
            binding(roles = recalc + process, consumers = consumer, ids = listOf("beta", "alpha")),
        ))
    }

    /**
     * @spec SPEC-354 Form der Installationskennung beim Broker
     * @spec SPEC-429 Nr. 5 e) Schreibweise der Installation im Namen
     * @spec SPEC-429 Nr. 5 f) ungültige Installationskennung
     */
    @Test
    fun `Installationskennung reicht von einem bis zu 64 zulässigen Zeichen`() {
        val roles = mapOf(BrokerKernelRole.PROCESS to handler)
        for (valid in listOf("X", "aB-9_".repeat(12) + "xZ-_")) {
            assertEquals(setOf("blf_${valid}_process"), subscriptions(binding(installation = valid, roles = roles)).keys)
        }
        for (invalid in listOf("", "A".repeat(65), "a.b")) {
            val failure = assertThrows(InitializationFailed::class.java, { binding(installation = invalid) }, invalid)
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("INSTALLATION_ID", failure.parameter)
        }
    }

    /** @spec SPEC-418 Mindestwert für EVENT_CAUSES_RETENTION */
    @Test
    fun `Aufbewahrungsfrist muss mindestens einen ganzen Tag betragen`() {
        binding(retentionDays = 1)
        for (invalid in listOf(0, -1)) {
            assertConfigurationError("EVENT_CAUSES_RETENTION", invalid.toString()) { binding(retentionDays = invalid) }
        }
    }

    /**
     * @spec SPEC-492 Nr. 1
     * @spec SPEC-492 Nr. 8 a)
     */
    @Test
    fun `Erklärung und Anmeldung enthalten dieselben eindeutigen Verbraucher`() {
        val a = consumer("a", setOf(OBJECT))
        val b = consumer("b", setOf(RELATION))
        val cases = listOf(
            Triple("fehlende Erklärung", null, listOf(a)),
            Triple("leere Erklärung", emptyList(), emptyList()),
            Triple("fehlende Anmeldung", listOf("a"), emptyList()),
            Triple("fremde Kennung", listOf("b"), listOf(a)),
            Triple("unterschlagener Verbraucher", listOf("a"), listOf(a, b)),
            Triple("doppelt erklärt", listOf("a", "a"), listOf(a)),
            Triple("doppelt angemeldet", listOf("a", "a"), listOf(a, a)),
        )
        for ((label, ids, consumers) in cases) {
            assertConfigurationError("brokerConsumers", label) { binding(consumers = consumers, ids = ids) }
        }
    }

    /** @spec SPEC-492 Nr. 1 */
    @Test
    fun `Verbraucherkennung und Typmenge werden je Teilnehmer geprüft`() {
        val longId = "a0-".repeat(21) + "z"
        val valid = listOf(consumer("0", setOf(OBJECT)), consumer(longId, setOf(CUSTOM)))
        assertEquals(setOf(OBJECT, CUSTOM),
            subscriptions(binding(consumers = valid, ids = valid.map { it.consumerId })).values.single())
        val invalid = listOf(
            consumer("", setOf(OBJECT)),
            consumer("a".repeat(65), setOf(OBJECT)),
            consumer("A", setOf(OBJECT)),
            consumer("leer", emptySet()),
            consumer("fremd", setOf("Unregistered.v1")),
            consumer("gemischt", setOf(OBJECT, "Unregistered.v1")),
        )
        for (bad in invalid) {
            val ports = valid + bad
            assertConfigurationError("brokerConsumers", bad.consumerId) {
                binding(consumers = ports, ids = ports.map { it.consumerId })
            }
        }
    }

    private fun assertConfigurationError(parameterName: String, label: String, configure: () -> BrokerIntakeBinding) {
        val failure = assertThrows(InitializationFailed::class.java, { configure() }, label)
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, failure.code, label)
        assertEquals(parameterName, failure.parameter, label)
    }

    private fun subscriptions(binding: BrokerIntakeBinding) = binding.verification(Durability.REQUIRED)
        .subscriptions.associate { it.name to it.types.toSet() }

    private fun binding(
        installation: String = "Probe-7_X",
        roles: Map<BrokerKernelRole, BrokerRoleHandler> = emptyMap(),
        consumers: List<LocalEventConsumer> = emptyList(),
        ids: List<String>? = null,
        retentionDays: Int = BrokerIntakeBinding.DEFAULT_RETENTION_DAYS,
    ) = BrokerIntakeBinding(
        installation, declarations, InitializationRequest(brokerConsumers = ids?.let(::BrokerConsumers)), roles,
        consumers, retentionDays,
    )

    private fun consumer(id: String, types: Set<String>) = object : LocalEventConsumer {
        override val consumerId = id
        override val types = types
        override fun receive(message: InboundMessage) = IntakeResult.ACKNOWLEDGE
    }

    private companion object {
        const val OBJECT = "ObjectChanged.v2"
        const val RELATION = "RelationChanged.v2"
        const val ADDITIONAL = "RoleAssignmentChanged.v1"
        const val CUSTOM = "ReferenceNotice.v1"
        val declarations = ProcessDeclarations(
            emptyList(), listOf(EventTypeDeclaration(ADDITIONAL, declared = false), EventTypeDeclaration(CUSTOM, declared = true)),
        )
        val handler = BrokerRoleHandler { _, _ -> IntakeResult.ACKNOWLEDGE }
    }
}
