package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.ObjectValue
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
 * Abweisungen der Quellen des Modells und Ausnahmen eines anderen Vertrags in einer Objektänderung über den Objektport,
 * mit gebundener Prüfung ([bound]) und ohne sie ([neutral], mit Planung der Neuberechnung [scheduled]). `update` des
 * Objektspeichers wirft [updateFailure]; jede Quelle des Modells wirft beim Aufruf [failing] eine `RejectedModelLoad`.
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
            writtenProperties: Map<String, ObjectValue?>,
            causes: StandCauses,
        ): Boolean {
            updateFailure?.let { throw it }
            return memory.update(tx, tenantId, instance, expectedVersion, equalityForms, writtenProperties, causes)
        }
    }
    private val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId) = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck = RightsCheck.Allow(setOf(0), emptyList())
    }
    private val snapshot = SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)), emptyList())
    private val catalog = CatalogView { snapshot.takeIf { schema -> schema.typeId == it } }
    private val calls = mutableMapOf<String, Int>()
    private var failing: Pair<String, Int>? = null
    private val loadRejection = RejectedModelLoad(RejectedStand("policy", "2", "sha256:2"), ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH)

    /** Zählt den Aufruf der Quelle [name]; ist er der [failing], wirft er [loadRejection]. */
    private fun call(name: String) {
        val number = calls.merge(name, 1, Int::plus)
        if (failing == name to number) throw loadRejection
    }

    private val loadingGuard = object : RightsChangeGuard by rightsGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle =
            rightsGuard.open(tx, tenantId).also { call(GUARD) }
    }
    private val rights = ObjectMutationRights(
        RuleStands(catalog, ProcessDeclarations(emptyList())),
        { _, _ -> call(MODEL); ObjectMutationModel(ModelStand("policy", "1", 1), emptySet(), emptySet()) },
        { _, _ -> call(TARGETS); RecalculationRights(null, emptyMap()) },
        loadingGuard,
    )
    private val scheduler = RecalculationScheduler(
        RuleStands(catalog, ProcessDeclarations(emptyList())), InMemoryJobs(state), { Instant.EPOCH },
        commandRights = { _, _ -> call(COMMAND_RIGHTS); RecalculationRights(null, emptyMap()) },
    )

    private fun port(bound: ObjectMutationRights?, recalculation: RecalculationScheduler? = null) = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), catalog, emptyList(), { Instant.EPOCH }, ledger = InMemoryLedger(state),
        tenants = state.activeTenants(),
        counters = SharedCounter, rightsMutation = bound, recalculation = recalculation, versionProvenance = memory,
        standCauses = InMemoryStandCauses(state),
    )

    private val bound = port(rights)
    private val neutral = port(null)
    private val scheduled = port(null, scheduler)
    private val caller = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("object.create", "object.read", "object.update"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )
    private val created = neutral.create(caller, ObjectCreation("create", "note", mapOf("title" to TypedValue.Text("A"))))
    private var commands = 0

    private fun update(port: ObjectComponent) = port.update(caller, ObjectUpdate(
        "update-${commands++}", "note", created.objectId, created.version, mapOf("title" to TypedValue.Text("B")),
    ))

    private fun stored() = state.objects.getValue(Triple(tenant, "note", created.objectId))

    /**
     * Wirft eine Quelle des Modells eine `RejectedModelLoad`, ist das die Prüfung beim Laden. Das gilt für das aktive
     * Modell und die Abbildungen der gebundenen Prüfung, je in Vorbereitung und Abgleich, für das Öffnen ihrer
     * Rechteprüfung und für die Rechte der Befehle in der Planung ohne gebundene Prüfung. Die Änderung weist mit
     * `POLICY_UNAVAILABLE` ab, ohne zu schreiben, und das Audit trägt `REJECTED` mit dem Code der Prüfung und dem Stand
     * im Übergang `LOADED`, mit der Korrelationskennung des Aufrufs. Ohne Abweisung schreibt die Änderung.
     *
     * @spec SPEC-041 i)
     * @spec SPEC-442 Nr. 1 Abweisung, Rücksetzen, Ereignis, dann Code
     */
    @Test
    fun `eine abgewiesene Quelle des Modells der gebundenen Pruefung steht als Ladevorgang im Audit`() {
        val before = stored()
        val sources = listOf(
            Triple(MODEL, 1, bound), Triple(MODEL, 2, bound), Triple(TARGETS, 1, bound), Triple(TARGETS, 2, bound),
            Triple(GUARD, 1, bound), Triple(COMMAND_RIGHTS, 1, scheduled),
        )
        for ((source, number, port) in sources) {
            val label = "$source Aufruf $number"
            calls.clear()
            failing = source to number
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException>(label) { update(port) }.code, label)
            failing = null
            assertEquals(before, stored(), label)
            val event = state.audit.last()
            assertEquals("REJECTED" to "RULE_PACKAGE_SCOPE_MISMATCH", event.outcome to event.reasonCode, label)
            assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, "2", "sha256:2"), event.ruleApproval, label)
            assertEquals(caller.correlationId, event.correlationId, label)
        }
        update(scheduled)
        assertEquals(created.version + 1, stored().version)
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

    private companion object {
        const val MODEL = "Modell"
        const val TARGETS = "Abbildungen"
        const val GUARD = "Rechteoeffnung"
        const val COMMAND_RIGHTS = "Rechte der Befehle"
    }
}
