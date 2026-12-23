package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.POLICYDATEN
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.DriverManager
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Fortsetzung der Transaktion nach einem Fehler beim Lesen der Policy, den `withinPolicyBudget` bis zum
 * Sicherungspunkt zurückrollt und als `POLICY_UNAVAILABLE` meldet: Je Fall schreibt `work` einen Datensatz, das Lesen
 * scheitert, `work` schreibt einen zweiten, und der Commit hält beide. Die Datensätze sind Objekte von `contract_node`;
 * gelesen wird `contract_object`, eine Tabelle, die die Transaktion vor dem Lesen nicht berührt.
 *
 * @spec SPEC-441 Nr. 2 a)
 * @spec SPEC-388 Nr. 7 e)
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PolicyFristIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val snapshots = DdlFixtureQuellen.policyDataTypes
    private val objects = PostgresRegisteredObjectStore(snapshots)
    private val source = PostgresPolicyDataSource(snapshots)
    private val tenant = ContractTenants.A
    private val scope = TransactionScope.Tenant(tenant)

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /** Eine zweite Verbindung sperrt die gelesene Tabelle; die Frist läuft ab (`57014`). */
    @Test
    fun `nach Ablauf der Frist an einer gesperrten Tabelle laeuft die Transaktion weiter`() {
        val url = umgebung.datenbank(POLICYDATEN)
        DriverManager.getConnection(url).use { sperre ->
            sperre.autoCommit = false
            fortsetzung(url) {
                sperre.createStatement().use { it.execute("LOCK TABLE $GELESEN IN ACCESS EXCLUSIVE MODE") }
            }
            sperre.rollback()
        }
    }

    /** Eine zweite Verbindung benennt die gelesene Tabelle vor der Entscheidung um (`42P01`). */
    @Test
    fun `nach dem Lesefehler an einer umbenannten Tabelle laeuft die Transaktion weiter`() {
        val url = umgebung.datenbank(POLICYDATEN)
        try {
            fortsetzung(url) { umgebung.sql(url, "ALTER TABLE $GELESEN RENAME TO $UMBENANNT") }
        } finally {
            umgebung.sql(url, "ALTER TABLE IF EXISTS $UMBENANNT RENAME TO $GELESEN")
        }
    }

    private fun fortsetzung(url: String, vorDerEntscheidung: () -> Unit) {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        unit.execute(scope) { tx ->
            objects.insertFixture(tx, tenant, node(first))
            vorDerEntscheidung()
            val view = source.view(tx, scope, null) as BudgetedPolicyReadView
            val failure = assertThrows(BlfException::class.java) {
                view.withinPolicyBudget(FRIST_MILLIS) { view.find(GELESENER_TYP, UUID.randomUUID()) }
            }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
            objects.insertFixture(tx, tenant, node(second))
        }
        unit.execute(scope) { tx ->
            for (id in listOf(first, second)) assertNotNull(objects.find(tx, tenant, NODE, id, false), "$id")
        }
    }

    private fun node(id: UUID) =
        ObjectInstance(tenant, id, NODE, snapshots.single { it.typeId == NODE }.version, 1, emptyMap())

    private companion object {
        const val NODE = "contract_node"
        const val GELESENER_TYP = "contract_object"
        const val GELESEN = "obj_contract_object"
        const val UMBENANNT = "obj_contract_object_umbenannt"
        const val FRIST_MILLIS = 500L
    }
}
