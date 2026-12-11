package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Katalog mit dem übernommenen Stand der Freigeberschlüssel (SPEC-336 Nr. 4 und 5, SPEC-041 d) und e)): Entgegennahme
 * und Aktivierung prüfen jede Unterschrift gegen den Stand des Mandanten, das Laden gegen die Schlüsselhistorie.
 */
class UebernommeneAllowlistTest {
    private val fixture = CatalogFixture()
    private val tenant = fixture.tenant
    private val port = fixture.allowlistPort()
    private val catalog = fixture.catalog(port)

    private fun adopt(entries: List<AllowlistEntry>, of: TenantId = tenant) =
        port.apply(TransactionScope.Tenant(of), entries, null)

    private fun submit(file: ByteArray = fixture.pkg()) =
        catalog.submit(fixture.context(), file, fixture.approval(file)).stand

    private fun activate(stand: RuleStand) =
        catalog.activate(fixture.context(), stand.packageId, stand.version, stand.digest)

    private fun active() = fixture.read { tx -> catalog.activeStands(tx, tenant) }

    private fun load(stand: RuleStand) =
        fixture.read { tx -> catalog.standContent(tx, tenant, stand.packageId, stand.version) }

    /** SPEC-041 d), SPEC-336 Nr. 4: Beide Unterschriften gelten gegen den übernommenen Stand; der Stand wird aktiv. */
    @Test
    fun `mit dem uebernommenen Stand des Mandanten wird ein Paket entgegengenommen und aktiviert`() {
        adopt(fixture.allowlist)
        val stand = submit()

        assertEquals(stand, activate(stand))

        assertEquals(listOf(stand), active())
    }

    /**
     * SPEC-041 e), SPEC-336 Nr. 4: Ein Schlüssel, den die zuletzt übernommene Liste nicht mehr führt, gehört nicht zur
     * Allowlist; die Aktivierung ist `RULE_PACKAGE_INTEGRITY_FAILED`, auch wenn die Entgegennahme ihn noch kannte.
     */
    @Test
    fun `ein nach der Entgegennahme entfernter Schluessel traegt die Aktivierung nicht`() {
        adopt(fixture.allowlist)
        val stand = submit()
        adopt(fixture.allowlist.filter { it.keyId != fixture.approver.keyId })

        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, fixture.code { activate(stand) })

        assertEquals(emptyList<RuleStand>(), active())
        assertEquals("REJECTED" to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, fixture.audit.last().let { it.outcome to it.reasonCode })
    }

    /**
     * SPEC-336 Nr. 4, SPEC-185 Anm. 2: Entfernte Schlüssel bleiben in der Schlüsselhistorie; das Laden eines aktiven
     * Stands prüft die Unterschriften gegen die Version, unter der sie entgegengenommen sind.
     */
    @Test
    fun `das Laden prueft gegen die Version der Entgegennahme, auch nach Entfernen der Schluessel`() {
        adopt(fixture.allowlist)
        val stand = submit()
        activate(stand)
        adopt(emptyList())

        assertEquals(stand, load(stand)!!.stand)
    }

    /**
     * LH-FA-36, SPEC-336 Nr. 4: Geprüft wird gegen den Stand dieses Mandanten. Die Liste eines fremden Mandanten trägt
     * keine Unterschrift; die Entgegennahme ist `RULE_PACKAGE_INTEGRITY_FAILED`, gespeichert wird nichts.
     */
    @Test
    fun `die Liste eines fremden Mandanten traegt keine Unterschrift`() {
        val foreign = TenantId("b")
        fixture.tenantStates = mapOf(tenant to TenantState.ACTIVE, foreign to TenantState.ACTIVE)
        adopt(fixture.allowlist, of = foreign)

        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, fixture.code { submit() })

        assertEquals(0, fixture.records.rows.filterKeys { it.first == tenant }.values.sumOf { it.size })
    }

    /**
     * SPEC-336 Nr. 5: Scheitert die Transaktion einer Übernahme, weist diese Instanz jede Aktivierung im Mandanten mit
     * `RULE_PACKAGE_NOT_APPROVED` ab, bis eine Übergabe gelingt, auch eine ohne Änderung.
     */
    @Test
    fun `nach gescheiterter Uebernahme ist die Aktivierung RULE_PACKAGE_NOT_APPROVED, bis eine Uebergabe gelingt`() {
        adopt(fixture.allowlist)
        val stand = submit()
        fixture.conflicts = RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, fixture.code { adopt(fixture.allowlist.reversed()) })

        assertEquals(ErrorCode.RULE_PACKAGE_NOT_APPROVED, fixture.code { activate(stand) })
        assertEquals(emptyList<RuleStand>(), active())

        adopt(fixture.allowlist)
        assertEquals(stand, activate(stand))
    }
}
