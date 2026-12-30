package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.sql.DriverManager
import java.sql.SQLException
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MitPersistenzUmgebung::class)
class ReplayCatalogIntegrationTest {
    private val tenant = TenantId("werk")
    private val scope = TransactionScope.Tenant(tenant)
    private val id = UUID.fromString("6d3db827-17fc-48df-b0fc-b33df3bdbe02")
    private val archive = PostgresReplayInventory.layouts(listOf("heft", "blatt"), listOf("enthaelt"))
    private val reader = PostgresRegisteredObjectStore(emptyList())

    /** @spec SPEC-441 Nr. 4 a) (5) Nur ein vollständig belegter Installationsstand kann Abwesenheit melden. */
    @Test
    fun catalogFailuresRemainDistinct(database: PersistenzTestumgebung) {
        val url = database.leereDatenbank()
        val failure = assertThrows<TransactionFailed> { read(url, id) }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
        database.sql(url, catalogDdl())
        val invalid = assertThrows<InitializationFailed> { read(url, UUID.randomUUID()) }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, invalid.code)
        assertEquals("replaySubjectCatalog", invalid.parameter)
    }

    /** @spec SPEC-256 Nr. 1 · Das Installationsinventar der Sicherung erfasst einen in der Migration ausgelassenen Typ. */
    @Test
    fun incompleteAdoptionKeepsEarlierLayoutAndCompleteRestoreReadsIt(database: PersistenzTestumgebung) {
        val url = oldDatabase(database)
        val incomplete = PostgresReplayInventory.layouts(listOf("heft"), listOf("enthaelt"))
        val failure = assertThrows<InitializationFailed> { adopt(url, incomplete) }
        assertEquals("replaySubjectCatalog", failure.parameter)
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, assertThrows<TransactionFailed> { read(url, id) }.kind)
        val use = PostgresModuleUseStore { DriverManager.getConnection(url) }
        use.bind(setOf("altbestand")).use { binding ->
            assertThrows<IllegalStateException> { adopt(url, archive) }
            work(url).execute(scope) { tx ->
                binding.protect(tx)
                binding.close()
                assertThrows<IllegalStateException> { adopt(url, archive) }
            }
        }
        work(url).execute(TransactionScope.Installation) { tx ->
            assertTrue(use.tryExclude(tx, "altbestand"))
            assertThrows<IllegalStateException> { adopt(url, archive) }
        }
        adopt(url, archive)
        val expected = ReplaySubject("blatt", setOf("enthaelt"))
        assertEquals(expected, read(url, id))
        val restored = database.wiederhergestellteKopie(url)
        val next = PostgresReplayInventory.layouts(listOf("heft", "blatt", "ordner"), listOf("enthaelt"))
        val added = UUID.randomUUID()
        DriverManager.getConnection(url).use { connection ->
            PostgresReplayCatalogSetup.migrate(connection, archive, next,
                "CREATE TABLE obj_ordner (tenant_id text, id uuid); INSERT INTO obj_ordner VALUES ('werk', '$added')")
        }
        assertEquals(ReplaySubject("ordner", emptySet()), read(url, added))
        assertNull(read(restored, added))
        assertEquals(expected, read(restored, id))
        assertEquals("blatt", work(restored).execute(scope) { reader.typeOf(it, tenant, id) })
        assertNull(read(restored, UUID.randomUUID()))
    }

    /** @spec SPEC-256 Nr. 1 · Ein Katalog-DDL, das die Transaktion der Übernahme beendet, bricht sie ab. */
    @Test
    fun adoptionRejectsScriptEndingItsTransaction(database: PersistenzTestumgebung) {
        for (end in listOf("COMMIT;", "COMMIT; SELECT 1 / 0;")) {
            val url = oldDatabase(database)
            val failure = assertThrows<IllegalStateException>(end) { adopt(url, archive, catalogDdl() + end) }
            assertEquals(true, "beendet die Transaktion" in failure.message.orEmpty(), failure.message)
            assertThrows<InitializationFailed>(end) { read(url, id) }
        }
    }

    /** @spec SPEC-441 Nr. 4 a) (5) Die Objektzeile bleibt bis zum Rollback gesperrt; ein verworfenes Objekt fehlt. */
    @Test
    fun lockedSubjectExcludesConcurrentWriterAndRollbackDiscardsObject(database: PersistenzTestumgebung) {
        val url = oldDatabase(database)
        adopt(url, archive)
        val abort = assertThrows<IllegalStateException> {
            work(url).execute(scope) { tx ->
                assertEquals(ReplaySubject("blatt", setOf("enthaelt")), reader.lockReplaySubject(tx, tenant, id))
                DriverManager.getConnection(url).use { other ->
                    other.autoCommit = false
                    other.createStatement().use { sql ->
                        sql.execute("SET LOCAL lock_timeout = '150ms'")
                        val blocked = assertThrows<SQLException> {
                            sql.execute("UPDATE obj_blatt SET id = id WHERE tenant_id = 'werk' AND id = '$id'")
                        }
                        assertEquals("55P03", blocked.sqlState)
                    }
                    other.rollback()
                }
                error("Probe zurückrollen")
            }
        }
        assertEquals("Probe zurückrollen", abort.message)
        val newId = UUID.randomUUID()
        DriverManager.getConnection(url).use { connection ->
            connection.autoCommit = false
            connection.createStatement().use { it.execute("INSERT INTO obj_blatt VALUES ('werk', '$newId')") }
            connection.rollback()
        }
        assertNull(read(url, newId))
        assertEquals(ReplaySubject("blatt", setOf("enthaelt")), read(url, id))
    }

    private fun oldDatabase(database: PersistenzTestumgebung): String = database.leereDatenbank().also { url ->
        database.sql(url, """
            CREATE TABLE obj_heft (tenant_id text, id uuid, PRIMARY KEY (tenant_id, id));
            CREATE TABLE obj_blatt (tenant_id text, id uuid, PRIMARY KEY (tenant_id, id));
            CREATE TABLE rel_enthaelt (tenant_id text, source_id uuid, target_id uuid);
            INSERT INTO obj_blatt VALUES ('werk', '$id');
            INSERT INTO obj_heft VALUES ('werk', '00000000-0000-0000-0000-000000000001');
            INSERT INTO rel_enthaelt VALUES ('werk', '00000000-0000-0000-0000-000000000001', '$id');
        """.trimIndent())
    }

    private fun adopt(url: String, migration: PostgresReplayInventory, ddl: String = catalogDdl()) {
        DriverManager.getConnection(url).use {
            PostgresReplayCatalogSetup.adopt(it, archive.manifest, migration.manifest, ddl)
        }
    }

    private fun catalogDdl(): String = PersistenzTestumgebung.ddl(PersistenzTestumgebung.GRUNDSCHEMA)
        .split(';').single { it.trimStart().startsWith("CREATE TABLE \"blf_installation_replay_catalog\"") } + ";"

    private fun work(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private fun read(url: String, objectId: UUID) = work(url).execute(scope) {
        reader.lockReplaySubject(it, tenant, objectId)
    }
}
