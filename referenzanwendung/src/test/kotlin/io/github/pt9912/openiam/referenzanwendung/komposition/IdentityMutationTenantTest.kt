package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.iam.identity.OrganisationRootCreation
import io.github.pt9912.openiam.iam.identity.PersonCreation
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * @spec SPEC-300 Nr. 3 b), d) und e) Die Anlage liest allein den Mandantensatz vor der Sperrwahl.
 * @spec SPEC-302 TENANT_SUSPENDED bei gesperrtem Mandanten und TENANT_UNKNOWN bei fehlendem Satz
 */
internal class IdentityMutationTenantTest {
    private val person = PersonCreation()
    private val organisation = OrganisationRootCreation()
    private val regular = CompositionReadProbe(compositionTenants())
    private val reads = CompositionReadProbe(emptyList())
    private val clock = Clock { Instant.EPOCH }
    private val accesses = mutableListOf<String>()
    private val catalog = object : CatalogView {
        private val registry = Basiskomposition.registry()
        override fun snapshot(typeId: String) = registry.snapshot(typeId)
        override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> {
            accesses += "Regeln"
            return emptyList()
        }
    }

    private val guard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle = error("Vorteileprüfung")
        override fun check(tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>): Nothing =
            error("Vorteileprüfung")
    }

    init {
        val step = DefaultAuthorizationStep(regular, GrantPolicy(emptyList()), MemoryPolicyData(null, MemoryDeterminations()), clock)
        val authorization = IdentityReadAuthorization(step) { _, _, actor, _, _ ->
            accesses += "Principal"
            null to ActorRecord(actor.issuer, actor.principalId)
        }
        val rights = ObjectMutationRights(
            RuleStands(catalog, ProcessDeclarations(emptyList())),
            { _, _ ->
                accesses += "Modell"
                ObjectMutationModel(ModelStand("policy", "1", 1), emptySet(), emptySet())
            },
            { _, _ -> accesses += "Abbildungen"; RecalculationRights(null, emptyMap()) },
            guard,
        )
        ObjectComponent(
            regular, PostgresObjectStore(), EventWriter { _, _, _ -> error("Ereignis") }, authorization,
            ChainedAuditWriter(PostgresAuditLog(), clock), catalog, emptyList(), clock,
            ledger = DefaultCommandLedger(PostgresCommandStore(), clock), counters = PostgresCounterStore(),
            readUnitOfWork = reads, rightsMutation = rights, tenants = regular,
            isManagedType = { it == "org_unit" }, moduleCreations = listOf(person.binding(), organisation.binding()),
        )
    }

    @Test
    fun `IdentityPort create prüft den Mandanten vor Modell und Zuordnung`() {
        assertRejected { person.create(it, "person", mapOf("x_given_name" to TypedValue.Text("Ada"))) }
    }

    @Test
    fun `OrganisationPort createUnit prüft den Mandanten vor Modell und Zuordnung`() {
        assertRejected { organisation.create(it, "root", "Labor") }
    }

    private fun assertRejected(create: (SecurityContext) -> Unit) {
        for ((tenant, expected) in listOf(
            TenantId("b-labor") to ErrorCode.TENANT_SUSPENDED,
            TenantId("unbekannt") to ErrorCode.TENANT_UNKNOWN,
        )) {
            regular.transactions.clear()
            regular.finds.clear()
            val caller = SecurityContext("writer", "USER", "https://idp.example", tenant.value, null,
                setOf("object.create", "organisation.manage"), Instant.EPOCH, UUID(0, 9).toString())
            val failure = assertThrows<BlfException> { create(caller) }
            assertEquals(expected, failure.code)
            assertEquals(expected.name, failure.message)
            val tx = regular.transactions.single()
            assertEquals(TransactionScope.Tenant(tenant), tx.scope)
            assertEquals(listOf(CompositionReadProbe.Find(tx, tenant, LockMode.NONE)), regular.finds)
            assertTrue(regular.lists.isEmpty())
            assertTrue(reads.transactions.isEmpty())
            assertEquals(emptyList<String>(), accesses)
        }
    }
}
