package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyDestruction
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealBinding
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymSealState
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Mandantenschlüssel und gemeinsame Siegelsperre am neutral abgeleiteten PostgreSQL-Schema. */
class PseudonymKeyStoreDurchstichTest {
    private val tenant = TenantId("seal-main")
    private val other = TenantId("seal-other")
    private val scope = TransactionScope.Tenant(tenant)
    private val firstAt = Instant.parse("2029-03-14T10:12:34.123456789Z")
    private val laterAt = firstAt.plusNanos(1)
    private val firstSeal = PseudonymSealState("vault-first", firstAt)
    private val nextSeal = PseudonymSealState("vault-next", laterAt)

    @Test
    fun `MAC Leser behält gebrauchte Kennungen über erneute Komposition und Mandantengrenze`(@TempDir work: Path) {
        val url = database("pseudonym_key_catalog", work)
        val store = store()
        val former = PseudonymKeyRecord("prior", KeyPurpose.MAC, activatedAt = firstAt, version = 1)
        val retired = former.copy(retiredAt = laterAt, version = 2)
        val unused = PseudonymKeyRecord("introduced", KeyPurpose.MAC, version = 1)
        val destroyed = PseudonymKeyRecord("destroyed", KeyPurpose.MAC, revokedAt = firstAt,
            destroyedAt = laterAt, version = 1)
        val compromised = PseudonymKeyRecord("compromised", KeyPurpose.MAC, compromisedFrom = laterAt, version = 1)
        unit(url).execute(scope) { tx ->
            assertEquals(emptySet<String>(), store.read(tx, tenant))
            assertNull(store.readSeal(tx, tenant))
            for (record in listOf(former, unused, destroyed, compromised)) {
                assertTrue(store.compareAndSetKey(tx, tenant, null, record))
            }
            assertTrue(store.compareAndSetKey(tx, tenant, former, retired))
            assertFalse(store.compareAndSetKey(tx, tenant, former, retired))
            assertFalse(store.compareAndSetKey(tx, tenant, null, former))
            val earlier = compromised.copy(compromisedFrom = firstAt, version = 2)
            assertTrue(store.compareAndSetKey(tx, tenant, compromised, earlier))
        }
        val reopened = store()
        unit(url).execute(scope) { tx ->
            assertEquals(setOf("prior", "compromised"), reopened.read(tx, tenant))
            assertEquals(retired, reopened.readKey(tx, tenant, former.keyId))
            assertEquals(firstAt, reopened.readKey(tx, tenant, compromised.keyId)?.compromisedFrom)
            assertThrows<ScopeViolation> { reopened.read(tx, other) }
        }
        unit(url).execute(TransactionScope.Tenant(other)) { tx ->
            assertEquals(emptySet<String>(), reopened.read(tx, other))
        }
    }

    @Test
    fun `Erstbindung rollt zurück und ein abweichender Provider ersetzt keinen Siegelstand`(@TempDir work: Path) {
        val url = database("pseudonym_seal_rollback", work)
        val unit = unit(url)
        val store = store()
        val binding = PseudonymSealBinding(store, provider(firstSeal))
        assertThrows<RollbackProbe> {
            unit.execute(scope) { tx ->
                assertEquals(firstSeal, binding.acquire(tx, tenant))
                throw RollbackProbe()
            }
        }
        unit.execute(scope) { tx -> assertNull(store.readSeal(tx, tenant)) }
        unit.execute(scope) { tx -> assertEquals(firstSeal, binding.acquire(tx, tenant)) }
        val stale = PseudonymSealBinding(store(), provider(nextSeal))
        val mismatch = assertThrows<BlfException> { unit.execute(scope) { tx -> stale.acquire(tx, tenant) } }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, mismatch.code)
        unit.execute(scope) { tx ->
            assertEquals(firstSeal, store.readSeal(tx, tenant))
            assertEquals(emptyList<PseudonymKeyRecord>(), store.readKeys(tx, tenant))
        }
        val retired = PseudonymKeyRecord(firstSeal.keyId, KeyPurpose.VAULT, retiredAt = laterAt, version = 1)
        unit.execute(scope) { tx -> assertTrue(store.compareAndSetKey(tx, tenant, null, retired)) }
        val obsolete = assertThrows<BlfException> { unit.execute(scope) { tx -> binding.acquire(tx, tenant) } }
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, obsolete.code)
    }

    @Test
    fun `wartende Erstbindung wiederholt einmal und sieht die zuvor bestätigte Siegelzeile`(@TempDir work: Path) {
        val url = database("pseudonym_seal_first", work)
        val binding = PseudonymSealBinding(store(), provider(firstSeal))
        val executor = Executors.newSingleThreadExecutor()
        try {
            val pending = unit(url).execute(scope) { tx ->
                assertEquals(firstSeal, binding.acquire(tx, tenant))
                val retry = executor.submit(Callable {
                    val replica = unit(url, "seal-contender")
                    val remembered = PseudonymSealBinding(store(), provider(firstSeal))
                    val conflict = assertThrows<TransactionFailed> {
                        replica.execute(scope) { remembered.acquire(it, tenant) }
                    }
                    assertEquals(TransactionFailed.Kind.CONFLICT, conflict.kind)
                    replica.execute(scope) { remembered.acquire(it, tenant) }
                })
                awaitAdvisoryLock(url, "seal-contender")
                assertFalse(retry.isDone)
                retry
            }
            assertEquals(firstSeal, pending.get(10, TimeUnit.SECONDS))
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun `Abgleich wartet auf einen Schreiber und spätere Sicht verwendet den fortgeschriebenen Schlüssel`(@TempDir work: Path) {
        val url = database("pseudonym_seal_rotation", work)
        val store = store()
        val binding = PseudonymSealBinding(store, provider(firstSeal))
        unit(url).execute(scope) { binding.acquire(it, tenant) }
        val executor = Executors.newSingleThreadExecutor()
        try {
            val pending = unit(url).execute(scope) { tx ->
                assertEquals(firstSeal, binding.acquire(tx, tenant))
                val rotation = executor.submit(Callable {
                    unit(url, "seal-rotation").execute(scope) { change ->
                        val candidate = PseudonymKeyRecord(nextSeal.keyId, KeyPurpose.VAULT,
                            activatedAt = laterAt, version = 1)
                        assertTrue(store.compareAndSetKey(change, tenant, null, candidate))
                        store.compareAndSetSeal(change, tenant, firstSeal, nextSeal)
                    }
                })
                awaitAdvisoryLock(url, "seal-rotation")
                assertFalse(rotation.isDone)
                assertEquals(firstSeal, binding.acquire(tx, tenant))
                rotation
            }
            assertTrue(pending.get(10, TimeUnit.SECONDS))
            unit(url).execute(scope) { tx ->
                assertFalse(store.compareAndSetSeal(tx, tenant, firstSeal, nextSeal))
            }
            unit(url).execute(scope) { tx ->
                assertEquals(nextSeal, PseudonymSealBinding(store(), provider(nextSeal)).acquire(tx, tenant))
            }
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun `neutrales Upgrade erhält Betreiberbestandsdaten und ergänzt den leeren Schlüsselstand`(@TempDir work: Path) {
        val loader = javaClass.classLoader
        val beforeModule = "pseudonym-state-upgrade-before"
        val former = PostgresSchema.derive(emptyList(), loader, listOf(beforeModule))
        val before = PostgresSchema.deriveExtension(loader, listOf(beforeModule), emptySet())
        val after = PostgresSchema.deriveExtension(loader, listOf("blf-security"), emptySet())
        val url = installDerivedSchema("pseudonym_state_upgrade", former, work)
        val old = PostgresRecordStore(loader, listOf(beforeModule))
        val key = TypedValue.Text("stored")
        val claim = Record(mapOf("claim_key" to key, "holder" to TypedValue.Text(tenant.value)))
        unit(url).execute(TransactionScope.Installation) { tx ->
            old.insert(tx, null, "blf_installation_binding_claim", claim)
        }
        val (up, _) = generatePostgresMigration(work, before.toByteArray(), after.toByteArray())
        DriverManager.getConnection(url).use { connection ->
            connection.autoCommit = false
            connection.createStatement().use { it.execute(up) }
            connection.commit()
        }
        val current = PostgresRecordStore(loader, listOf("blf-security"))
        unit(url).execute(TransactionScope.Installation) { tx ->
            assertEquals(claim, current.get(tx, null, "blf_installation_binding_claim", listOf(key), LockMode.NONE))
        }
        val store = RecordPseudonymKeyStore(current)
        unit(url).execute(scope) { tx ->
            assertEquals(emptySet<String>(), store.read(tx, tenant))
            assertNull(store.readSeal(tx, tenant))
            assertEquals(firstSeal, PseudonymSealBinding(store, provider(firstSeal)).acquire(tx, tenant))
        }
    }

    private fun awaitAdvisoryLock(url: String, application: String) {
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(
                "SELECT EXISTS (SELECT 1 FROM pg_stat_activity WHERE application_name = ? " +
                    "AND wait_event_type = 'Lock' AND wait_event = 'advisory' AND datname = current_database())",
            ).use { query ->
                query.setString(1, application)
                repeat(100) {
                    if (query.executeQuery().use { rows -> rows.next(); rows.getBoolean(1) }) return
                    Thread.sleep(25)
                }
            }
        }
        error("PostgreSQL hat die erwartete Siegelsperre nicht beobachtet")
    }

    private fun unit(url: String, application: String = "seal-test") = PostgresUnitOfWork {
        DriverManager.getConnection(url).apply { setClientInfo("ApplicationName", application) }
    }

    private fun database(name: String, path: Path): String =
        installDerivedSchema(name, Referenzschema.registry(Basiskomposition.registry()), path)

    private fun store() = RecordPseudonymKeyStore(PostgresRecordStore(javaClass.classLoader, listOf("blf-security")))

    private fun provider(seal: PseudonymSealState): PseudonymKeyProvider = VaultKeyObservation(
        PseudonymKeyState(seal.keyId, KeyPurpose.VAULT, 256, seal.validFrom),
    )

    private class RollbackProbe : RuntimeException()
}

private class VaultKeyObservation(private val state: PseudonymKeyState) : PseudonymKeyProvider {
    override fun keys(tenantId: TenantId) = listOf(state)
    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
        check(purpose == state.purpose)
        return state.keyId
    }

    override fun keyState(tenantId: TenantId, keyId: String): PseudonymKeyState = error("Kein einzelner Schlüsselabruf")
    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray = error("Kein MAC")
    override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray = error("Keine Siegelung")
    override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray): ByteArray = error("Kein Öffnen")
    override fun randomBytes(n: Int): ByteArray = error("Kein Zufall")
    override fun destroyKeys(tenantId: TenantId): KeyDestruction = error("Keine Vernichtung")
}
