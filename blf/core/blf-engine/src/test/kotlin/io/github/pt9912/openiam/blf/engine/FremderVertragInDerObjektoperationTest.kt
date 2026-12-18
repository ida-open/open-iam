package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Ausnahmen eines anderen Vertrags als der Prüfung beim Laden in einer Objektänderung über den Objektport, mit
 * gebundener Prüfung ([bound]) und ohne sie ([neutral]). `update` des Objektspeichers wirft [updateFailure], die
 * Quelle des aktiven Modells der gebundenen Prüfung [modelFailure].
 */
class FremderVertragInDerObjektoperationTest {
    private val tenant = TenantId("t")
    private val state = InMemoryState().apply { tenants += tenant }
    private val base = PermissionAuthorization(state)
    private val authorization = object : AuthorizationStep by base, MutationAuthorizationStep {
        override fun beginMutation(tx: Transaction, context: SecurityContext): Caller =
            base.resolve(tx, context, LockMode.SHARED)

        override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller) =
            MutationCaller(caller, ActorRecord(caller.principal.issuer, caller.principal.principalId))
    }
    private var updateFailure: RuntimeException? = null
    private val memory = InMemoryObjects(state)
    private val objects = object : ObjectStore by memory {
        override fun update(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
            equalityForms: Map<String, List<EqualityForm>>,
        ): Boolean {
            updateFailure?.let { throw it }
            return memory.update(tx, tenantId, instance, expectedVersion, equalityForms)
        }
    }
    private val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId) = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck = RightsCheck.Allow(setOf(0))
    }
    private val snapshot = SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)), emptyList())
    private val catalog = CatalogView { snapshot.takeIf { schema -> schema.typeId == it } }
    private var modelFailure: RuntimeException? = null
    private val rights = ObjectMutationRights(
        RuleStands(catalog, ProcessDeclarations(emptyList())),
        { _, _ -> modelFailure?.let { throw it } ?: ObjectMutationModel(ModelStand("policy", "1", 1), emptySet(), emptySet()) },
        { _, _ -> RecalculationRights(null, emptyMap()) },
        rightsGuard,
    )

    private fun port(bound: ObjectMutationRights?) = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), catalog, emptyList(), { Instant.EPOCH }, ledger = InMemoryLedger(state),
        counters = SharedCounter, rightsMutation = bound,
    )

    private val bound = port(rights)
    private val neutral = port(null)
    private val caller = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("object.create", "object.update"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )
    private val created = neutral.create(caller, ObjectCreation("create", "note", mapOf("title" to TypedValue.Text("A"))))
    private var commands = 0

    private fun update(port: ObjectComponent) = port.update(caller, ObjectUpdate(
        "update-${commands++}", "note", created.objectId, created.version, mapOf("title" to TypedValue.Text("B")),
    ))

    private fun stored() = state.objects.getValue(Triple(tenant, "note", created.objectId))

    /**
     * Wirft die Quelle des aktiven Modells der gebundenen Prüfung eine `RejectedModelLoad`, ist das die Prüfung beim
     * Laden: Die Änderung weist mit `POLICY_UNAVAILABLE` ab, ohne zu schreiben, und das Audit trägt `REJECTED` mit dem
     * Code der Prüfung und dem Stand im Übergang `LOADED`, mit der Korrelationskennung des Aufrufs.
     *
     * @spec SPEC-041 i)
     * @spec SPEC-442 Nr. 1 Abweisung, Rücksetzen, Ereignis, dann Code
     */
    @Test
    fun `eine abgewiesene Quelle des Modells der gebundenen Pruefung steht als Ladevorgang im Audit`() {
        val before = stored()
        modelFailure = RejectedModelLoad(RejectedStand("policy", "2", "sha256:2"), ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH)
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { update(bound) }.code)
        modelFailure = null
        assertEquals(before, stored())
        val event = state.audit.last()
        assertEquals("REJECTED" to "RULE_PACKAGE_SCOPE_MISMATCH", event.outcome to event.reasonCode)
        assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, "2", "sha256:2"), event.ruleApproval)
        assertEquals(caller.correlationId, event.correlationId)
    }

    /**
     * Wirft das Schreiben der Objektzeile eine Abweisung beim Laden, die kein Ladevertrag geworfen hat, oder eine
     * `BlfException`, scheitert die Änderung mit deren Code ohne Stand und ohne Ereignis `RULE_PACKAGE_CHANGE`; eine
     * `IllegalArgumentException` erreicht den Aufrufer unverändert. Das Objekt bleibt. Das gilt mit gebundener Prüfung
     * und an einer Objektkomponente ohne sie.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     * @spec SPEC-442 Ereignis allein, wo ein Abschnitt es verlangt
     */
    @Test
    fun `Ausnahme eines anderen Vertrags in der Operation ist kein Ladevorgang`() {
        val before = stored()
        val foreign = RejectedStand("fremd", "9", "sha256:" + "1".repeat(64))
        val failures = listOf(
            RejectedRulePackageLoad(foreign, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            RejectedModelLoad(foreign, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
        )
        for ((name, port) in listOf("gebunden" to bound, "ohne Bindung" to neutral)) {
            for (failure in failures) {
                updateFailure = failure
                val thrown = assertThrows<BlfException> { update(port) }
                updateFailure = null
                val label = "$name ${failure::class.simpleName}"
                assertEquals(failure.code to BlfException::class, thrown.code to thrown::class, label)
                assertEquals(before, stored(), label)
            }
            val unreadable = IllegalArgumentException("Zeile unlesbar")
            updateFailure = unreadable
            assertSame(unreadable, assertThrows<IllegalArgumentException> { update(port) }, name)
            updateFailure = null
        }
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })
    }
}
