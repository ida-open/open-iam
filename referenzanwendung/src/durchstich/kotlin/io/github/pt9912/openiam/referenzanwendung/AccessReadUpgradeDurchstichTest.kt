package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Die neutral erzeugte Access-Migration erhält eine bestehende unbefristete Zuweisung. */
class AccessReadUpgradeDurchstichTest {
    private val tenant = TenantId("access-read-upgrade")
    private val scope = TransactionScope.Tenant(tenant)
    private val from = Instant.parse("2099-12-11T00:00:00.123456789Z")
    private val identity = UUID.randomUUID()
    private val role = UUID.randomUUID()
    private val assignment = UUID.randomUUID()
    private val registry = Basiskomposition.registry(listOf(AccessPolicyReadTypes))
    private val loader = javaClass.classLoader

    @Test
    fun `neutrales Upgrade erhält unbefristete Zuweisung mit bisheriger Version`(@TempDir work: Path) {
        val before = PostgresSchema.derive(registry.snapshots, loader, listOf("access-read-upgrade-before"))
        val source = PostgresSchema.deriveExtension(loader, listOf("access-read-upgrade-before"), emptySet())
        val target = PostgresSchema.deriveExtension(loader, listOf("open-iam-access"), emptySet())
        val url = installDerivedSchema("access_policy_upgrade", before, work)
        val workUnit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val former = seed(workUnit)
        val (up, _) = generatePostgresMigration(work, source.toByteArray(), target.toByteArray())
        DriverManager.getConnection(url).use { connection ->
            connection.autoCommit = false
            connection.createStatement().use { it.execute(up) }
            connection.commit()
        }
        checkAssignment(workUnit, former)
        ArchivePostgresFixture(work.resolve("access-upgrade-archive")).use { archive ->
            val checked = archive.archive()
            Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
                identityLookupKeys = PgLookupKeys(), identityDeletionArchive = checked, identityMarkArchive = checked).use { app ->
                val reads = app.accessReads()
                workUnit.execute(scope) { tx ->
                    val expected = listOf(RoleGrant(role.toString(), assignment.toString(), setOf("p.legacy")))
                    assertEquals(expected, reads.roles.effective(tx, tenant, identity, from))
                    assertEquals(expected, reads.roles.effective(tx, tenant, identity, from.plusSeconds(86_400)))
                    assertEquals(listOf(
                        RoleAssignmentCandidate.Assignment(assignment.toString(), role.toString(), setOf("p.legacy"), from, null),
                    ), reads.roles.unended(tx, tenant, identity))
                    assertEquals(emptyList<Any>(), reads.planned.planned(tx, tenant, identity, null))
                }
            }
        }
    }

    private fun seed(uow: PostgresUnitOfWork): Record {
        val old = PostgresRecordStore(loader, listOf("access-read-upgrade-before"))
        val objects = PostgresRegisteredObjectStore(registry.snapshots)
        uow.execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, from))
        }
        return uow.execute(scope) { tx ->
            objects.insert(tx, tenant, persisted("identity", identity, emptyMap()))
            objects.insert(tx, tenant, persisted("role", role, mapOf(
                "name" to text("Altbestand"), "description" to text("Rolle"),
                "permissions" to ObjectValue.TextList(listOf("p.legacy")),
                "owners" to ObjectValue.TextList(listOf("[\"https://idp.example\",\"weiterhin\"]")),
                "approvalRequired" to TypedValue.Bool(true),
                "approvalStages" to ObjectValue.TextList(listOf("[\"OWNERS\",1]")),
                "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
            )))
            val row = Record(mapOf(
                "assignment_id" to text(assignment), "identity_id" to text(identity), "role_id" to text(role),
                "valid_from" to text(from), "state" to text("ACTIVE"), "origin_kind" to text("DIRECT"),
                "origin_causes" to text("{}"), "live_key" to text("legacy"), "version" to TypedValue.Integer(7),
            ))
            old.insert(tx, tenant, TABLE, row)
            checkNotNull(old.get(tx, tenant, TABLE, listOf(text(assignment)), LockMode.NONE))
        }
    }

    private fun checkAssignment(uow: PostgresUnitOfWork, before: Record) {
        val current = PostgresRecordStore(loader, listOf("open-iam-access"))
        val row = uow.execute(scope) { tx ->
            checkNotNull(current.get(tx, tenant, TABLE, listOf(text(assignment)), LockMode.NONE))
        }
        assertNull(row.fields["valid_to"])
        assertEquals(before.fields, row.fields - "valid_to")
    }

    private fun persisted(type: String, id: UUID, values: Map<String, ObjectValue>) =
        ObjectInstance(tenant, id, type, checkNotNull(registry.snapshot(type)).version, 1, values)

    private fun text(value: Any) = TypedValue.Text(value.toString())

    private companion object {
        const val TABLE = "iam_role_assignment"
    }
}
