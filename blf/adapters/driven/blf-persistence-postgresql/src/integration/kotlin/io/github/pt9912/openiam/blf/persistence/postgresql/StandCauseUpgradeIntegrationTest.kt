package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/** Der neutrale Einrichtungsweg auf einer vollständigen Kopie der Ausgangs- und Zielschemas. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class StandCauseUpgradeIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val snapshots = DdlFixtureQuellen.registryStoreTypes
    private val inventory = PostgresReplayInventory.fromSnapshots(snapshots)
    private val ddl = PersistenzTestumgebung.ddl("urheberstaende")
    private val tenant = ContractTenants.A
    private val objects = PostgresRegisteredObjectStore(snapshots)
    private val causes = PostgresStandCauseStore(objects)

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) { this.umgebung = umgebung }

    /**
     * @spec SPEC-402 Nr. 7 j) Einrichtung und unveränderte Fachwerte bei Wiederholung
     * @spec SPEC-256 Nr. 2 b) Ausgangs- und Zielkatalogprüfung
     */
    @Test
    fun `Einrichtung und Abschluss teilen den Commit und Wiederholung erhält spätere Mandanten`() {
        val url = umgebung.datenbank("urheberstaende-vorher")
        val fresh = umgebung.datenbank("referenzschema")
        val bound = binding(url, fresh)
        val unit = unit(url)
        val first = ObjectInstance(tenant, UUID.randomUUID(), TYPE, "", 1, mapOf("name" to TypedValue.Text("Altbestand")))
        unit.execute(TransactionScope.Tenant(tenant)) { tx -> HistoricalFixtureObjects.insert(tx, first, snapshots) }
        assertEquals(1, install(unit, bound))
        val scope = TransactionScope.Tenant(tenant)
        unit.execute(scope) { tx ->
            assertEquals(first, objects.find(tx, tenant, TYPE, first.id, false))
            assertEquals(listOf(first), objects.versions(tx, tenant, TYPE, first.id))
            assertEquals(UNKNOWN, causes.read(tx, tenant, StandKey.Position(TYPE, first.id, "name"), null))
            assertEquals(OPERATION, causes.read(tx, tenant, StandKey.Position(TYPE, first.id, "future"), null))
        }
        val later = TenantId("later-tenant")
        unit.execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(later, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        assertEquals(0, install(unit, bound))
        assertEquals(1L, count(url, "blf_installation_stand_cause_upgrade"))
        assertEquals(4L, count(url, "blf_stand_cause_setup"))
        assertThrows(IllegalStateException::class.java) { install(unit(fresh), bound) }
        assertEquals(0L, count(fresh, "blf_stand_cause_setup"))
        // Die abgeschlossene Probedatenbank ist ein separater, unvollständig wiederhergestellter Schema-Stand.
        umgebung.sql(url, "DROP TABLE blf_stand_cause_setup")
        assertThrows(IllegalStateException::class.java) { install(unit, bound) }
    }

    /** @spec SPEC-256 Nr. 1 b) und SPEC-402 Nr. 7 j) fortbestehendes dokumentiertes Layout außerhalb des Typ-Snapshots. */
    @Test
    fun `Einrichtung bindet auch fortbestehende historische Layouts des Ausgangsinventars`() {
        val source = PersistenzTestumgebung.URHEBERVERTRAG_VORHER
        val target = PersistenzTestumgebung.URHEBERVERTRAG
        val url = umgebung.datenbank(source)
        val fresh = umgebung.datenbank(target)
        val inventory = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.standCauseTypes)
        val bound = binding(url, fresh, source, target, inventory)
        val unit = unit(url)
        val current = ObjectInstance(tenant, UUID.randomUUID(), TYPE, "", 1, mapOf("name" to TypedValue.Text("Bestand")))
        val historical = ObjectInstance(tenant, UUID.randomUUID(), "role", "", 1, emptyMap())
        val oldStore = PostgresRegisteredObjectStore(DdlFixtureQuellen.standCauseTypes)
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            HistoricalFixtureObjects.insert(tx, current, snapshots)
            HistoricalFixtureObjects.insert(tx, historical, DdlFixtureQuellen.standCauseTypes)
        }
        assertEquals(1, install(unit, bound))
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(UNKNOWN, causes.read(tx, tenant, StandKey.Position(TYPE, current.id, "name"), null))
            assertEquals(historical, oldStore.find(tx, tenant, historical.typeId, historical.id, false))
            assertEquals(listOf(historical), oldStore.versions(tx, tenant, historical.typeId, historical.id))
        }
        assertEquals(4L, count(url, "blf_stand_cause_setup"))
        assertEquals(0, install(unit, bound))
    }

    /** @spec SPEC-441 Nr. 2 a) · atomarer Rücklauf von Einrichtung und Schema */
    @Test
    fun `Abbruch nach Einrichtung erhält vollständigen Ausgangskatalog`() {
        val url = umgebung.datenbank("urheberstaende-vorher")
        val fresh = umgebung.datenbank("referenzschema")
        val bound = binding(url, fresh)
        val unit = unit(url)
        val first = ObjectInstance(tenant, UUID.randomUUID(), TYPE, "", 1,
            mapOf("name" to TypedValue.Text("Altbestand")))
        unit.execute(TransactionScope.Tenant(tenant)) { tx -> HistoricalFixtureObjects.insert(tx, first, snapshots) }
        val original = catalog(url, "urheberstaende-vorher")
        assertThrows(IllegalStateException::class.java) {
            unit.execute(TransactionScope.Installation) { tx ->
                PostgresStandCauseUpgrade.install(tx, bound, ddl, snapshots.map { it.typeId }.toSet()) {
                    assertTrue(causes.recordSetupMarked(tx, tenant, TYPE, setOf("name")))
                    error("Abbruch des Einrichtungsaufrufs")
                }
            }
        }
        assertEquals(original, catalog(url, "urheberstaende-vorher"))
    }

    private fun install(unit: PostgresUnitOfWork, binding: StandCauseUpgradeBinding): Int =
        unit.execute(TransactionScope.Installation) { tx ->
            PostgresStandCauseUpgrade.install(tx, binding, ddl, snapshots.map { it.typeId }.toSet()) {
                PostgresTenantRegistry().list(tx, null).filter { it.state != TenantState.DELETED }.count { tenant ->
                    snapshots.map { snapshot ->
                        val members = (snapshot.propertyDefinitions.map { it.attributeId } +
                            snapshot.relationDefinitions.map { it.relationId }).toSet()
                        causes.recordSetupMarked(tx, tenant.tenantId, snapshot.typeId, members)
                    }.any { it }
                }
            }
        }

    private fun binding(
        source: String, target: String, sourceSchema: String = "urheberstaende-vorher",
        targetSchema: String = "referenzschema", layout: PostgresReplayInventory = inventory,
    ) = StandCauseUpgradeBinding(
        "contract-setup", catalog(source, sourceSchema), catalog(target, targetSchema),
        DriverManager.getConnection(target).use { connection ->
            val tables = setOf("blf_stand_cause", "blf_stand_cause_setup", "blf_installation_stand_cause_upgrade")
            StandCauseUpgradeCatalog(tables, Sha256.hex(DdlFixtureQuellen.ableitungen.getValue("urheberstaende")()),
                PostgresCatalogDigest.read(connection, tables))
        }, Sha256.hex(ddl), Sha256.hex(layout.manifest), layout.manifest,
    )

    private fun catalog(url: String, schema: String): StandCauseUpgradeCatalog = DriverManager.getConnection(url).use {
        val tables = PostgresCatalogDigest.tables(it)
        StandCauseUpgradeCatalog(tables, Sha256.hex(DdlFixtureQuellen.ableitungen.getValue(schema)()),
            PostgresCatalogDigest.read(it, tables))
    }

    private fun count(url: String, table: String): Long {
        require(table in setOf("blf_installation_stand_cause_upgrade", "blf_stand_cause_setup"))
        return DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT count(*) FROM $table").use { rows ->
                    check(rows.next())
                    rows.getLong(1)
                }
            }
        }
    }

    /** @spec SPEC-441 Nr. 4 g) (6) und (7) Träger aus dem Altbestand bleiben auch nach Wiederholung auffindbar. */
    @Test
    fun `Bestätigungsfelder erhalten bekannte und unbekannte Mengen samt späterer Bestätigung`() {
        val url = umgebung.datenbank(PersistenzTestumgebung.URHEBERVERTRAG)
        val migration = "urheberbestaetigung"
        val unit = unit(url)
        val scope = TransactionScope.Tenant(tenant)
        val known = StandKey.Offers("known")
        val missing = StandKey.Offers("missing")
        val ddl = PersistenzTestumgebung.hinweg(migration)
        fun upgrade() = DriverManager.getConnection(url).use { PostgresStandCauseConfirmationUpgrade.install(it, ddl) }
        val subject = CauseSubject.Relation("missing")
        unit.execute(scope) { tx ->
            causes.unite(tx, tenant, known, OPERATION)
            causes.unite(tx, tenant, missing, UNKNOWN)
            assertEquals(listOf(subject), causes.unknownSubjects(tx, tenant, null, 2))
        }
        umgebung.sql(url, PersistenzTestumgebung.rueckweg(migration))
        assertEquals(true, upgrade())
        assertEquals(false, upgrade())
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("EXPLAIN ANALYZE " + DdlFixtureQuellen.UNKNOWN_SUBJECTS).use { page ->
                page.setString(1, tenant.value)
                page.setInt(2, -1)
                page.setString(3, "")
                page.setString(4, "")
                page.setInt(5, 1)
                page.executeQuery().use { rows ->
                    val plan = buildList { while (rows.next()) add(rows.getString(1)) }
                    assertTrue(plan.any { "blf_stand_cause" in it })
                    println(plan.joinToString("\n"))
                }
            }
        }
        val owner = UUID(0, 81)
        val stands = listOf(StandKey.Offers("missing"), StandKey.Edges("identity", owner, "leader"),
            StandKey.Assignments(owner, UUID(0, 82)), StandKey.Link(owner), StandKey.Protection("identity", "name"))
        val confirmed = Instant.parse("2026-03-19T13:14:15.123456789Z")
        val times = stands.mapIndexed { index, stand -> stand to confirmed.plusSeconds(index.toLong()) }.toMap()
        val actors = CauseSet.of(setOf(CauseOrigin.CAUSES_CONFIRMATION),
            setOf(ActorRecord("test", "V"), ActorRecord("test", "F")))
        unit.execute(scope) { tx ->
            assertEquals(OPERATION, causes.read(tx, tenant, known, null))
            assertEquals(listOf(subject), causes.unknownSubjects(tx, tenant, null, 2))
            assertEquals(UNKNOWN, causes.read(tx, tenant, missing, null))
            assertEquals(listOf(missing), causes.unknownStands(tx, tenant, subject, emptySet()))
            assertTrue(causes.confirmers(tx, tenant, listOf(known, missing)).isEmpty())
            stands.drop(1).forEach { causes.unite(tx, tenant, it, UNKNOWN) }
            val locked = causes.lockForConfirm(tx, tenant, stands)
            for ((stand, time) in times) {
                causes.confirm(tx, tenant, stand, actors, ConfirmedFrom.Time(time), locked.getValue(stand))
            }
        }
        assertEquals(false, upgrade())
        expectTimes(url, stands, times)
        unit.execute(scope) { tx ->
            assertEquals(actors.actors, causes.confirmers(tx, tenant, listOf(missing)).toSet())
            assertTrue(causes.unknownSubjects(tx, tenant, null, 2).isEmpty())
        }
    }

    private fun expectTimes(url: String, stands: List<StandKey>, times: Map<StandKey, Instant>) {
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(
                "SELECT stand_key::json ->> 0, confirmed_from FROM blf_stand_cause WHERE tenant_id = ? " +
                    "AND confirmed_by IS NOT NULL",
            ).use { select ->
                select.setString(1, tenant.value)
                select.executeQuery().use { rows ->
                    val types = listOf("offers", "edges", "assignments", "link", "protection")
                    val actual = buildMap { while (rows.next()) put(rows.getString(1), rows.getString(2)) }
                    assertEquals(types.zip(stands.map { times.getValue(it).toString() }).toMap(), actual)
                }
            }
        }
    }

    private fun unit(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private companion object {
        const val TYPE = "contract_object"
        val OPERATION = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val UNKNOWN = CauseSet.of(OPERATION.origins, OPERATION.actors, unknown = true)
    }
}
