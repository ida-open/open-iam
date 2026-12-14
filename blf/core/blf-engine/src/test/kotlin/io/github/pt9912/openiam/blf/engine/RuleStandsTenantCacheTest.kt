package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class RuleStandsTenantCacheTest {
    private val a = TenantId("a")
    private val b = TenantId("b")
    private val catalog = StubCatalog(emptyList())
    private val loader = RuleStands(catalog, ProcessDeclarations(emptyList()))

    /**
     * Mandanten können denselben Dateiinhalt je unter eigenem Freigabenachweis entgegennehmen. Die Digestprüfung
     * des aktiven Stands von B greift auch bei identischen deklarierten Metadaten und einem warmen Cache von A.
     *
     * @spec SPEC-041 d) und e) Digestprüfung beim Laden
     * @spec SPEC-300 Nr. 7 Zuordnung des Regelstands zum Mandanten
     * @spec SPEC-463 Nr. 4 gleicher Dateidigest bei getrennten Freigaben
     */
    @Test
    fun `Aktives Laden prueft die gespeicherten Bytes jedes Mandanten`() {
        val stand = catalog.activate(a, PACKAGE)
        assertEquals(stand, catalog.activate(b, PACKAGE))
        assertEquals(stand, loader.active(transaction(a), a).single().stand)
        corruptB()

        val rejected = assertThrows<RejectedRulePackageLoad> {
            loader.active(transaction(b), b)
        }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, rejected.code)
        assertEquals(RejectedStand(stand.packageId, stand.version, stand.digest), rejected.rejectedStand)
        assertEquals(stand, loader.active(transaction(a), a).single().stand)
    }

    /**
     * Der gepinnte Stand gehört zum Mandanten des Auftrags. Die referenzierte Ladeprüfung weist die veränderten
     * gespeicherten Bytes von B auch bei warmem Cache von A ab.
     *
     * @spec SPEC-004 i) Referenz auf den gepinnten Paketstand
     * @spec SPEC-041 d) und e) Digestprüfung beim Laden
     * @spec SPEC-300 Nr. 7 Zuordnung des Regelstands zum Mandanten
     */
    @Test
    fun `Referenziertes Laden nutzt keinen Cacheeintrag eines fremden Mandanten`() {
        val stand = catalog.activate(a, PACKAGE)
        assertEquals(stand, catalog.activate(b, PACKAGE))
        val version = RuleVersion(stand.packageId, stand.version)
        assertEquals(stand, loader.of(transaction(a), a, version)?.stand)
        corruptB()

        val rejected = assertThrows<RejectedRulePackageLoad> {
            loader.of(transaction(b), b, version)
        }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, rejected.code)
        assertEquals(RejectedStand(stand.packageId, stand.version, stand.digest), rejected.rejectedStand)
    }

    private fun transaction(tenant: TenantId): Transaction = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }

    private fun corruptB() {
        val rows = catalog.active.getValue(b)
        val verified = rows.single()
        val changed = verified.canonical.replace("before", "after")
        check(changed != verified.canonical)
        rows[0] = verified.copy(canonical = changed)
    }

    private companion object {
        const val PACKAGE = """{"formatVersion":"1","packageId":"gemeinsames-paket","version":"1","metadata":{"origin":"before"}}"""
    }
}
