package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.AUFTRAG_AKTUELL
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.AUFTRAG_HISTORISCH
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.altform
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.ddl
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.hinweg
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.rueckweg
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.RecalculationStoreContract
import io.github.pt9912.openiam.blf.testing.RecalculationStoreSubject
import java.sql.DriverManager
import java.sql.SQLException
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Auftragsspeicher auf dem additiv erweiterten Durchstich-Schema und im neutralen Upgrade gegen PostgreSQL. Den
 * früheren Stand der Tabelle `blf_recalculation_job` tragen das Paar `auftrag-historisch` und die Migrationspaare
 * `auftrag-praezision` (ohne die Restspalten unter einer Mikrosekunde) und `auftrag-upgrade` (zur Ableitung des
 * Adapters, Paar `auftrag-aktuell`); die Altformen `recalculation-job-legacy.sql` und `durchstich-neuberechnung.sql`
 * sind Kopien aus dem Durchstich.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class AuftragsspeicherUpgradeIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val a = ContractTenants.A
    private val b = ContractTenants.B
    private val now = Instant.parse("2030-06-01T12:00:00.123456Z")
    private val store = PostgresRecalculationStore()
    private val escaped = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "a\u0000b\nq")))
    private val ordinary = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /** @spec SPEC-441 Nr. 6 · Fälligkeit, offene Aktivierungen, Urheber und Vermerke */
    @Test
    fun `vorhandene Auftragszeile und öffentliche Verträge auf dem additiven Referenzschema`() {
        val db = Database(umgebung.leereDatenbank())
        db.ddl(altform("recalculation-job-legacy.sql"))
        assertFalse(db.hasColumn("next_run_at_submicro"))
        insertLegacyJob(db)
        db.migrate(hinweg("auftrag-praezision"))
        db.migrate(hinweg("auftrag-upgrade"))
        db.ddl(altform("durchstich-neuberechnung.sql"))
        db.ddl(ddl("berechnungsstand"))
        assertTrue(db.hasColumn("next_run_at_submicro"))
        assertEquals(listOf(job(51, ordinary)), db.inTenant(a) { store.due(it, a, now, 10) })
        contract(db, "postgresql-reference")
        exactValues(db)
    }

    /** @spec SPEC-441 Nr. 6 · Fälligkeit und Lease-CAS nach Upgrade und Rückweg */
    @Test
    fun `neutrales Upgrade erhält UUID-Aufträge und rollt vor der ersten Aktivierungsursache zurück`() {
        val db = Database(umgebung.datenbank(AUFTRAG_HISTORISCH, mandanten = false))
        val fresh = Database(umgebung.datenbank(AUFTRAG_AKTUELL, mandanten = false))
        val up = hinweg("auftrag-upgrade")
        val down = rueckweg("auftrag-upgrade")
        val oldCatalog = db.catalog()
        insertLegacyJob(db)
        db.migrate(up)
        assertEquals(fresh.catalog(), db.catalog())
        val old = job(51, ordinary)
        assertEquals(listOf(old), db.inTenant(a) { store.due(it, a, now, 10) })
        val byCause = db.inTenant(a) { store.findByCause(it, a, old.objectId, old.ruleVersion, old.causeId, 3, false) }
        assertEquals(old, byCause)
        db.migrate(down)
        assertEquals(oldCatalog, db.catalog())
        db.migrate(up)
        assertEquals(old, db.inTenant(a) { store.find(it, a, old.jobId, false) })

        val activation = activationJob(52, "rules.ACTIVE")
        db.inTenant(a) { store.insert(it, a, activation) }
        val error = assertThrows(SQLException::class.java) { db.migrate(down) }
        assertEquals("23502", error.sqlState)
        assertEquals(fresh.catalog(), db.catalog())
        assertEquals(listOf(old, activation), db.inTenant(a) { store.due(it, a, now, 10) })
        val claimed = activation.copy(status = RecalculationStatus.IN_PROGRESS, leaseUntil = now.plusSeconds(5),
            attempts = 1, leaseVersion = 2)
        assertTrue(db.inTenant(a) { store.update(it, a, claimed, 1) })
        assertEquals(claimed, db.inTenant(a) { store.find(it, a, claimed.jobId, false) })
    }

    private fun activationJob(number: Long, packageId: String) = job(number, ordinary).copy(
        ruleVersion = RuleVersion(packageId, "1"), cause = RecalculationCause.Activation(packageId),
    )

    private fun insertLegacyJob(db: Database) {
        db.ddl(
            "INSERT INTO blf_recalculation_job (tenant_id, job_id, object_id, type_id, rule_package_id, " +
                "rule_package_version, cause_id, cause_version, causes, status, attempts, next_run_at, " +
                "lease_version) " +
                "VALUES ('${a.value}', '${id(51)}', '${id(101)}', 'person', 'p', '1', '${id(151)}', 3, " +
                "'{\"actors\":[],\"origins\":[\"OPERATION\"]}', 'PENDING', 0, '$now', 1)",
        )
    }

    private fun contract(db: Database, adapterId: String) {
        db.ddl(
            "INSERT INTO blf_tenant (tenant_id, state, version, locks, since) VALUES " +
                "('${a.value}', 'ACTIVE', 1, '', '$now'), ('${b.value}', 'ACTIVE', 1, '', '$now')",
        )
        RecalculationStoreContract.run(adapterId) {
            db.clear()
            RecalculationStoreSubject(db.unit, store)
        }.assertPassed()
        db.clear()
    }

    private fun exactValues(db: Database) {
        val pending = job(51, escaped).copy(nextRunAt = now.plusNanos(1))
        val leased = job(52, escaped).copy(
            causeId = id(152), status = RecalculationStatus.IN_PROGRESS, nextRunAt = now, leaseUntil = now.plusNanos(2),
        )
        val activation = ActivationJob(a, "p", 1, "person", escaped, id(6), false, 1)
        val input = cause(null)
        val block = RecalculationBlock(
            a, input.objectId, "name", TypedValue.Text("x\u0000y"),
            listOf(
                RecalculationBlockInput(input.objectId, input.attributeId, input.relationTypeId, input.targetId, true),
            ),
            escaped, listOf(RecalculationBlockJob(id(8), escaped)), now.plusNanos(3), 1,
        )
        db.inTenant(a) { tx ->
            store.insert(tx, a, pending)
            store.insert(tx, a, leased)
            store.insertActivation(tx, a, activation)
            store.addOpenCause(tx, a, input)
            assertTrue(store.putBlock(tx, a, block, null))
        }
        assertEquals(emptyList<RecalculationJob>(), db.inTenant(a) { store.due(it, a, now, 10) })
        assertEquals(listOf(pending), db.inTenant(a) { store.due(it, a, now.plusNanos(1), 10) })
        assertEquals(listOf(leased, pending), db.inTenant(a) { store.due(it, a, now.plusNanos(2), 10) })
        assertEquals(listOf(activation), db.inTenant(a) { store.openActivations(it, a) })
        assertEquals(listOf(input), db.inTenant(a) { store.unattachedCauses(it, a, null, 10) })
        assertEquals(listOf(block), db.inTenant(a) { store.blocks(it, a, null, 10) })
    }

    private fun cause(jobs: List<UUID>?) = OpenInputCause(
        a, id(3), id(4), null, "assignment", id(5), id(6), 7, null, escaped, jobs,
    )

    private fun job(number: Long, causes: CauseSet) = RecalculationJob(
        a, id(number), id(101), "person", RuleVersion("p", "1"), id(151), 3,
        causes, RecalculationStatus.PENDING, 0, now, 1, null,
    )

    private fun id(number: Long) = UUID(0, number)

    private class Database(private val url: String) {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }

        fun <T> inTenant(tenant: TenantId, work: (Transaction) -> T): T =
            unit.execute(TransactionScope.Tenant(tenant), work)

        fun ddl(sql: String) {
            DriverManager.getConnection(url).use { connection -> connection.createStatement().use { it.execute(sql) } }
        }

        /** Spalten, Constraints und Indizes der Tabelle `blf_recalculation_job`, sortiert. */
        fun catalog(): List<String> = DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery(KATALOG).use { rows ->
                    buildList { while (rows.next()) add(rows.getString(1)) }
                }
            }
        }

        fun migrate(sql: String) {
            DriverManager.getConnection(url).use { connection ->
                connection.autoCommit = false
                try {
                    connection.createStatement().use { it.execute(sql) }
                    connection.commit()
                } catch (failure: SQLException) {
                    connection.rollback()
                    throw failure
                }
            }
        }

        fun hasColumn(name: String): Boolean = check(
            "SELECT EXISTS (SELECT 1 FROM information_schema.columns " +
                "WHERE table_name = 'blf_recalculation_job' AND column_name = '$name')",
        )

        fun clear() = ddl(
            "TRUNCATE blf_recalculation_job, blf_activation_job, blf_open_input_cause, blf_recalculation_block, " +
                "blf_recalculation_stand",
        )

        private fun check(sql: String): Boolean = DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery(sql).use { rows -> rows.next() && rows.getBoolean(1) }
            }
        }
    }

    private companion object {
        val KATALOG = """
            SELECT definition FROM (
                SELECT 'column ' || a.attname || ' ' || format_type(a.atttypid, a.atttypmod) || ' ' ||
                    a.attnotnull || ' ' || coalesce(pg_get_expr(d.adbin, d.adrelid), '') AS definition
                FROM pg_attribute a LEFT JOIN pg_attrdef d ON d.adrelid = a.attrelid AND d.adnum = a.attnum
                WHERE a.attrelid = 'public.blf_recalculation_job'::regclass AND a.attnum > 0 AND NOT a.attisdropped
                UNION ALL
                SELECT 'constraint ' || conname || ' ' || pg_get_constraintdef(oid)
                FROM pg_constraint WHERE conrelid = 'public.blf_recalculation_job'::regclass
                UNION ALL
                SELECT 'index ' || pg_get_indexdef(indexrelid)
                FROM pg_index WHERE indrelid = 'public.blf_recalculation_job'::regclass
            ) catalog ORDER BY definition
        """.trimIndent()
    }
}
