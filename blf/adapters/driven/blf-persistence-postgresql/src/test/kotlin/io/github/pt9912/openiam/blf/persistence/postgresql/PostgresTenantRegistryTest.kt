package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class PostgresTenantRegistryTest {
    private val from = Instant.parse("2030-01-02T03:04:05.123456789Z")
    private val until = Instant.parse("2030-02-03T04:05:06Z")

    /**
     * Die Textform der Spalte `locks` gibt jede Sperre in Reihenfolge und mit voller Zeit zurück, offene wie befristete,
     * auch doppelte. Dass `insert` und `update` diese Form binden und `find` sie liest, hält `PERS-CT-11` und `PERS-CT-01`
     * von `TenantRegistryContract` in `PersistenzVertragsfaelleTest` gegen PostgreSQL.
     *
     * @spec SPEC-441 Nr. 3 d) · die Speicherform von `locks` gibt jeden Eintrag unverändert zurück
     */
    @Test
    fun `Sperrlisten kommen mit Reihenfolge Zeiten und offenen Enden unverändert zurück`() {
        val lists = listOf(
            emptyList(),
            listOf(TenantLock(from)),
            listOf(TenantLock(from, until)),
            listOf(TenantLock(until), TenantLock(from, until), TenantLock(until)),
        )

        for (locks in lists) {
            assertEquals(locks, TenantLockText.decode(TenantLockText.encode(locks)))
        }
        assertEquals("2030-01-02T03:04:05.123456789Z|;2030-01-02T03:04:05.123456789Z|2030-02-03T04:05:06Z",
            TenantLockText.encode(listOf(TenantLock(from), TenantLock(from, until))))
    }

    /** Eine Spalte ohne Wert liest sich wie die leere Liste. */
    @Test
    fun `eine Spalte ohne Wert ergibt keine Sperre`() {
        assertEquals(emptyList<TenantLock>(), TenantLockText.decode(null))
        assertEquals(emptyList<TenantLock>(), TenantLockText.decode(""))
    }

    /**
     * `list` läuft allein im Geltungsraum der Installation; eine Mandantentransaktion erreicht keine Verbindung.
     *
     * @spec SPEC-441 Nr. 3 f) · `list` läuft allein im Geltungsraum `INSTALLATION`, sonst der Fehler nach Nr. 2 g)
     */
    @Test
    fun `Mandantenliste aus einer Mandantentransaktion wird vor dem Zugriff abgewiesen`() {
        val tenantTx = ProbeTransaction(TransactionScope.Tenant(TenantId("rot")))

        assertThrows<ScopeViolation> { PostgresTenantRegistry().list(tenantTx, null) }
    }
}
