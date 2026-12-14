package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.KeyDestruction
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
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
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Mandantenschlüssel und gemeinsame Siegelsperre am neutral abgeleiteten PostgreSQL-Schema. */
class PseudonymKeyStoreDurchstichTest {
    private val tenant = TenantId("seal-main")
    private val scope = TransactionScope.Tenant(tenant)
    private val firstAt = Instant.parse("2029-03-14T10:12:34.123456789Z")
    private val laterAt = firstAt.plusNanos(1)
    private val firstSeal = PseudonymSealState("vault-first", firstAt)
    private val nextSeal = PseudonymSealState("vault-next", laterAt)

    /**
     * @spec SPEC-236 Nr. 7 b) Der zweite Erstanleger erhält CONFLICT und liest bei der im Test wiederholten Transaktion die bestätigte Zeile.
     */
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

    /**
     * @spec SPEC-236 Nr. 7 a), d) und e) Der direkte compareAndSetSeal wartet hinter der geteilten Sperre. Ihr Halter liest erneut den bisherigen Schlüssel. Nach dem Commit liest die neue Sicht den fortgeschriebenen Schlüssel, ein CAS mit dem alten Stand scheitert.
     */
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
