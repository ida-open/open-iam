package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID

/**
 * Eine Kette mit `drift` und `governance` gegen PostgreSQL (SPEC-123 g), Manipulationserkennung a), SPEC-441 Nr. 7): Die
 * Spalten gehen in den Hash ein, jedes Feld kommt unverändert zurück, auch ein geschachtelter Wert mit Zeilenumbruch und
 * `=`, und wer die Kette aus den Spalten nachrechnet, meldet die unveränderte Kette nicht als manipuliert; eine
 * geänderte Spalte bricht den Hash des Ereignisses.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KetteMitDriftTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val app = Basiskomposition(connections)
    private val writer = ChainedAuditWriter(PostgresAuditLog()) { Instant.now() }

    @AfterAll
    fun closeApp() {
        app.close()
    }

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    private fun draft(tenant: TenantId, action: String, drift: Drift? = null, governance: Governance? = null) =
        AuditEventDraft(
            tenant, UUID.randomUUID(), Actor("system", "provisioning-worker"), action,
            ObjectRef(if (drift == null) "PROVISIONING_ORDER" else "MAPPING", null, "kc", null),
            Instant.parse("2026-12-03T10:00:00.123456Z"), "corr", if (drift == null) "VERIFIED" else "EXECUTED",
            drift = drift, governance = governance,
        )

    private class Row(val draft: AuditEventDraft, val previous: String, val hash: String)

    private fun rows(tenant: TenantId): List<Row> = connections().use { c ->
        c.prepareStatement(
            "SELECT audit_id, actor_issuer, actor_principal_id, action, object_kind, object_type_id, object_id, " +
                "object_version, occurred_at, correlation_id, outcome, reason_code, rule_package_id, rule_package_version, " +
                "previous_hash, event_hash, drift, governance FROM blf_audit WHERE tenant_id = ? ORDER BY sequence",
        ).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use {
                buildList {
                    while (it.next()) {
                        val version = it.getLong(8).takeUnless { _ -> it.wasNull() }
                        val draft = AuditEventDraft(
                            tenant, it.getObject(1, UUID::class.java), Actor(it.getString(2), it.getString(3)), it.getString(4),
                            ObjectRef(it.getString(5), it.getString(6), it.getString(7), version), Instant.parse(it.getString(9)),
                            it.getString(10), it.getString(11), it.getString(12), it.getString(13), it.getString(14),
                            drift = AuditJson.readDrift(it.getString(17)),
                            governance = AuditJson.readGovernance(it.getString(18)),
                        )
                        add(Row(draft, it.getString(15), it.getString(16)))
                    }
                }
            }
        }
    }

    private fun broken(rows: List<Row>) = rows.indices.filter {
        val previous = if (it == 0) Sha256.hex(requireNotNull(rows[0].draft.tenantId).value) else rows[it - 1].hash
        rows[it].previous != previous ||
            ChainedAuditWriter.eventHash(rows[it].draft, rows[it].previous) != rows[it].hash
    }

    @Test
    fun `eine Kette mit ACCOUNT_REPLACED rechnet sich aus den Spalten nach, eine geänderte Spalte drift bricht den Hash`() {
        val tenant = TenantId("t-" + UUID.randomUUID().toString().take(8))
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        val drift = Drift("kc", "ACCOUNT_REPLACED", count = 3, identityId = UUID.randomUUID().toString(), found = false)
        val governance = Governance(
            transition = "CREATE",
            validFrom = Instant.parse("2026-12-03T10:00:00.123Z"),
            before = mapOf("approvalRequired" to false, "owners" to listOf("a\nb=c")),
            after = mapOf("approvalStages" to listOf(mapOf("principals" to listOf("x=y\nz")), "q"), "maxAssignmentDays" to 30L),
        )
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            writer.append(
                tx,
                tx.scope,
                listOf(
                    draft(tenant, "DRIFT_REPORTED", drift),
                    draft(tenant, "PROVISIONING_RESULT"),
                    draft(tenant, "ROLE_CHANGE", governance = governance),
                ),
            )
        }

        val stored = rows(tenant)

        assertEquals(listOf(drift, null, null), stored.map { it.draft.drift })
        assertEquals(listOf(null, null, governance), stored.map { it.draft.governance })
        assertEquals(emptyList<Int>(), broken(stored), "unveränderte Kette")
        connections().use { c ->
            c.prepareStatement("UPDATE blf_audit SET governance = ? WHERE tenant_id = ? AND sequence = 3").use {
                it.setString(1, """{"transition":"END"}""")
                it.setString(2, tenant.value)
                assertEquals(1, it.executeUpdate())
            }
        }
        assertEquals(listOf(2), broken(rows(tenant)), "geänderte Spalte governance")
        connections().use { c ->
            c.prepareStatement("UPDATE blf_audit SET drift = ? WHERE tenant_id = ? AND sequence = 1").use {
                it.setString(1, """{"finding":"ACCOUNT_MISSING","targetId":"kc"}""")
                it.setString(2, tenant.value)
                assertEquals(1, it.executeUpdate())
            }
        }
        assertNotEquals(emptyList<Int>(), broken(rows(tenant)), "geänderte Spalte drift")
    }
}
