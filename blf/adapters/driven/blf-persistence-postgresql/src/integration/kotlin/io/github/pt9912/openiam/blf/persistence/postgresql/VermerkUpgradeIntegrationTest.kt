package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.hinweg
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.rueckweg
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.DriverManager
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
 * Übergang der Vermerke zur Spalte `jobs` ([PostgresRecalculationBlockUpgrade]) mit dem Hinweg des Migrationspaars
 * `vermerk-upgrade`; Ausgang ist das Grundschema nach dessen Rückweg.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class VermerkUpgradeIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val tenant = ContractTenants.A
    private val store = PostgresRecalculationStore()
    private val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val block = PortableRecalculationBlock(
        RecalculationBlockKey(tenant, UUID(0, 7), "summary"), ObjectValue.IntegerList(listOf(3)),
        listOf(RecalculationBlockInput(UUID(0, 7), "source", null, null, true)), causes, emptyList(),
        Instant.parse("2030-06-01T12:00:00.123456789Z"), 1,
    )

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /**
     * Ein Vermerk aus dem Bestand ohne die Spalte liest sich danach mit jedem Feld und leerer Auftragsliste und nimmt
     * einen Auftrag auf; ein zweiter Aufruf ändert nichts.
     *
     * @spec SPEC-441 Nr. 6 d)
     */
    @Test
    fun `ein vorhandener Vermerk behaelt nach dem Upgrade jedes Feld und fuehrt keinen Auftrag`() {
        val url = before()
        umgebung.sql(url, "INSERT INTO blf_recalculation_block (tenant_id, object_id, attribute_id, baseline, inputs, " +
            "causes, since, since_submicro, version) SELECT tenant_id, object_id, attribute_id, baseline, inputs, " +
            "causes, since, since_submicro, version FROM saved")
        assertThrows(TransactionFailed::class.java) { read(url) }

        assertTrue(install(url, hinweg("vermerk-upgrade")))
        assertEquals(block, read(url))

        val job = RecalculationBlockJob(UUID(0, 9), CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true))
        val next = block.copy(jobs = listOf(job), version = 2)
        assertTrue(inTenant(url) { store.putPortableBlock(it, tenant, next, 1) })
        assertFalse(install(url, hinweg("vermerk-upgrade")))
        assertEquals(next, read(url))
    }

    /** Ein DDL ohne die Spalte bricht ab, und der Bestand bleibt ohne sie. */
    @Test
    fun `ein DDL ohne die Spalte aendert den Bestand nicht`() {
        val url = before()
        val failure = assertThrows(IllegalStateException::class.java) {
            install(url, "ALTER TABLE blf_recalculation_block ADD COLUMN fremd text")
        }
        assertEquals("Das DDL legte die Spalte jobs nicht an.", failure.message)
        assertTrue(install(url, hinweg("vermerk-upgrade")))
        umgebung.sql(url, "ALTER TABLE blf_recalculation_block ADD COLUMN fremd text")
    }

    /** Bestand ohne die Spalte `jobs`; die Tabelle `saved` hält die Zeile von [block]. */
    private fun before(): String {
        val url = umgebung.datenbank("grundschema", mandanten = false)
        assertTrue(inTenant(url) { store.putPortableBlock(it, tenant, block, null) })
        umgebung.sql(url, "CREATE TABLE saved AS SELECT * FROM blf_recalculation_block")
        umgebung.sql(url, "DELETE FROM blf_recalculation_block")
        umgebung.sql(url, rueckweg("vermerk-upgrade"))
        return url
    }

    private fun install(url: String, ddl: String): Boolean =
        DriverManager.getConnection(url).use { PostgresRecalculationBlockUpgrade.install(it, ddl) }

    private fun read(url: String) =
        inTenant(url) { store.findPortableBlock(it, tenant, block.key.objectId, block.key.attributeId) }

    private fun <T> inTenant(url: String, work: (Transaction) -> T): T =
        PostgresUnitOfWork { DriverManager.getConnection(url) }.execute(TransactionScope.Tenant(tenant), work)
}
