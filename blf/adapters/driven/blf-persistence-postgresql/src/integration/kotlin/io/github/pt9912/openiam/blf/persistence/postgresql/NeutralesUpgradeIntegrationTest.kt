package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.UPGRADE_VORHER
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Neutrale Upgrades (SPEC-542 Anm. 10 Nr. 8): Auf einer Kopie des DDL-Fixtures `upgrade-vorher` mit Bestand im
 * früheren Modulschema installiert jeder Fall den Hinweg `up.sql` eines Migrationspaars. Danach liest der
 * Satzspeicher mit dem Schema des Moduls den Bestand unverändert, und die neuen Tabellen nehmen Sätze an.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class NeutralesUpgradeIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val tenant = ContractTenants.A
    private val scope = TransactionScope.Tenant(tenant)
    private val vorher = DdlFixtureQuellen.modulKopien("upgrade-vorher")
    private val nachher = DdlFixtureQuellen.modulKopien("referenzschema")

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    @Test
    fun `Upgrade des Zugriffs erhält eine unbefristete Zuweisung mit bisheriger Version`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        val assignment = UUID.randomUUID()
        val row = Record(mapOf(
            "assignment_id" to text(assignment), "identity_id" to text(UUID.randomUUID()),
            "role_id" to text(UUID.randomUUID()), "valid_from" to text(Instant.parse("2099-12-11T00:00:00.123456789Z")),
            "state" to text("ACTIVE"), "origin_kind" to text("DIRECT"), "origin_causes" to text("{}"),
            "live_key" to text("legacy"), "version" to TypedValue.Integer(7),
        ))
        val alt = PostgresRecordStore(vorher, listOf("access-read-upgrade-before"))
        val former = unit.execute(scope) { tx ->
            alt.insert(tx, tenant, ASSIGNMENT, row)
            checkNotNull(alt.get(tx, tenant, ASSIGNMENT, listOf(text(assignment)), LockMode.NONE))
        }
        upgrade(url, "access-read-upgrade")
        val current = PostgresRecordStore(nachher, listOf("open-iam-access"))
        val upgraded = unit.execute(scope) { tx ->
            checkNotNull(current.get(tx, tenant, ASSIGNMENT, listOf(text(assignment)), LockMode.NONE))
        }
        assertNull(upgraded.fields["valid_to"])
        assertEquals(former.fields, upgraded.fields - "valid_to")
        assertEquals(0L, count(url, "iam_access_grant"))
    }

    @Test
    fun `Upgrade der Identität ergänzt Revisionssätze und bewahrt Objekt und Lebenslauf`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        val id = UUID.randomUUID()
        val objects = PostgresRegisteredObjectStore(DdlFixtureQuellen.registryStoreTypes)
        val existing = ObjectInstance(tenant, id, "contract_object", "", 1, mapOf("name" to text("Altbestand")))
        val key = listOf(text(id))
        val lifecycle = Record(mapOf(
            "identity_id" to key.single(), "kind" to text("PERSON"), "state" to text("ACTIVE"),
            "ever_active" to TypedValue.Bool(true), "since" to text(Instant.EPOCH), "version" to TypedValue.Integer(1),
        ))
        val alt = PostgresRecordStore(vorher, listOf("identity-revision-upgrade-before"))
        val former = unit.execute(scope) { tx ->
            objects.insert(tx, tenant, existing)
            alt.insert(tx, tenant, LIFECYCLE, lifecycle)
            checkNotNull(alt.get(tx, tenant, LIFECYCLE, key, LockMode.NONE))
        }
        upgrade(url, "identity-revision-upgrade")
        val current = PostgresRecordStore(nachher, listOf("open-iam-identity"))
        val revision = Record(mapOf("identity_id" to RecordValue.Uuid(id), "revision" to TypedValue.Integer(1)))
        unit.execute(scope) { tx ->
            assertEquals(existing, objects.find(tx, tenant, "contract_object", id, false))
            assertEquals(former, current.get(tx, tenant, LIFECYCLE, key, LockMode.NONE))
            current.insert(tx, tenant, REVISION, revision)
        }
        unit.execute(scope) { tx ->
            val read = current.get(tx, tenant, REVISION, listOf(RecordValue.Uuid(id)), LockMode.NONE)
            assertEquals(TypedValue.Integer(1), read?.fields?.get("revision"))
        }
    }

    @Test
    fun `Upgrade des Pseudonymstands erhält die Bindungszeile und ergänzt einen leeren Schlüsselstand`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        val key = text("stored")
        val claim = Record(mapOf("claim_key" to key, "holder" to text(tenant.value)))
        val alt = PostgresRecordStore(vorher, listOf("pseudonym-state-upgrade-before"))
        unit.execute(TransactionScope.Installation) { tx -> alt.insert(tx, null, CLAIM, claim) }
        upgrade(url, "pseudonym-state-upgrade")
        val current = PostgresRecordStore(nachher, listOf("blf-security"))
        unit.execute(TransactionScope.Installation) { tx ->
            assertEquals(claim, current.get(tx, null, CLAIM, listOf(key), LockMode.NONE))
        }
        assertEquals(0L, count(url, "blf_pseudonym_key"))
        assertEquals(0L, count(url, SEAL))
        val seal = Record(
            mapOf("state_key" to text("seal"), "key_id" to text("k1"), "valid_from" to text(Instant.EPOCH)),
        )
        unit.execute(scope) { tx -> current.insert(tx, tenant, SEAL, seal) }
        unit.execute(scope) { tx ->
            assertEquals(seal, current.get(tx, tenant, SEAL, listOf(text("seal")), LockMode.NONE))
        }
    }

    /** Installiert den Hinweg `ddl/<name>/up.sql` in einer Transaktion. */
    private fun upgrade(url: String, name: String) {
        DriverManager.getConnection(url).use { connection ->
            connection.autoCommit = false
            connection.createStatement().use { it.execute(PersistenzTestumgebung.hinweg(name)) }
            connection.commit()
        }
    }

    private fun count(url: String, table: String): Long = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT count(*) FROM $table").use { rows -> rows.next(); rows.getLong(1) }
        }
    }

    private fun unit(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private fun text(value: Any) = TypedValue.Text(value.toString())

    private companion object {
        const val ASSIGNMENT = "iam_role_assignment"
        const val LIFECYCLE = "iam_identity_lifecycle"
        const val REVISION = "iam_assignment_revision"
        const val CLAIM = "blf_installation_binding_claim"
        const val SEAL = "blf_pseudonym_seal_state"
    }
}
