package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.assertCode
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.paket
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Abweisungen von Empfang und Aktivierung eines Regelpakets über `RulePackageCatalog` auf den
 * gebundenen Fakes ([KatalogWelt]): Katalogtabellen, Rechtezähler und Kette nach der Abweisung.
 */
class RulePackageRejectionTest {
    private val welt = KatalogWelt()
    private val freigabe = Freigabe()
    private val instanz = welt.Instanz()
    private val tenant = welt.tenant().also { instanz.allowlist.apply(it, freigabe.eintraege) }

    /**
     * Ein Zyklus ist `RULE_CYCLE_DETECTED`, eine Version als Zahl `RULE_PACKAGE_REJECTED`, beide vor der Prüfung des
     * Nachweises; keine Katalogtabelle führt danach eine Zeile, die Kette führt beide Abweisungen und prüft `OK`.
     *
     * @spec SPEC-041 h)
     */
    @Test
    fun `ein fehlerhaftes Paket wird abgewiesen, nichts wird gespeichert, die Abweisung steht in der Kette`() {
        val original = paket()
        val cycle = paket(source = "display_name")
        val number = original.decodeToString().replace("\"version\": \"1.0.0\"", "\"version\": 1").toByteArray()
        check(!number.contentEquals(original))
        val codes = listOf(cycle, number).map { file ->
            assertThrows<BlfException> { instanz.submit(tenant, file, freigabe.nachweis(tenant.tenantId, original)) }.code
        }
        assertEquals(listOf(ErrorCode.RULE_CYCLE_DETECTED, ErrorCode.RULE_PACKAGE_REJECTED), codes)
        welt.unit.execute(tenant) { tx ->
            for (table in CATALOG_TABLES) {
                assertEquals(0L, welt.welt.records.count(tx, tenant.tenantId, table, RecordQuery(limit = 100)), table)
            }
            assertTrue(instanz.catalog.activeStands(tx, tenant.tenantId).isEmpty())
        }
        assertEquals(
            listOf("REJECTED" to "RULE_CYCLE_DETECTED", "REJECTED" to "RULE_PACKAGE_REJECTED"),
            changes(),
        )
        assertEquals(VerificationResult.OK, welt.verify(tenant).result)
    }

    /**
     * Ein Nachweis mit fremden Schlüsseln ist beim Empfang `RULE_PACKAGE_INTEGRITY_FAILED`; ein Stand allein mit der
     * Unterschrift des Erstellers wird empfangen, seine Aktivierung ist `RULE_PACKAGE_NOT_APPROVED`, ohne den
     * Rechtezähler weiterzuschalten und ohne aktiven Stand; die Kette führt beide Abweisungen und den Empfang.
     *
     * @spec SPEC-041 e)
     * @spec SPEC-041 h)
     */
    @Test
    fun `ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv, die Abweisungen stehen in der Kette`() {
        val file = paket()
        val foreign = Freigabe().nachweis(tenant.tenantId, file)
        assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { instanz.submit(tenant, file, foreign) }
        val stand = instanz.submit(tenant, file, freigabe.nachweis(tenant.tenantId, file, freigabe = false))
        assertCode(ErrorCode.RULE_PACKAGE_NOT_APPROVED) { instanz.activate(tenant, stand) }
        val rights = welt.unit.execute(tenant) { tx ->
            welt.welt.counters.lock(tx, tenant.tenantId, CounterKey.Rights, CounterMode.READ)
        }
        assertEquals(0L, rights, "eine abgewiesene Aktivierung erhöht den Zähler nicht")
        welt.unit.execute(tenant) { tx -> assertTrue(instanz.catalog.activeStands(tx, tenant.tenantId).isEmpty()) }
        assertEquals(
            listOf("REJECTED" to "RULE_PACKAGE_INTEGRITY_FAILED", "EXECUTED" to null, "REJECTED" to "RULE_PACKAGE_NOT_APPROVED"),
            changes(),
        )
        assertEquals(VerificationResult.OK, welt.verify(tenant).result)
    }

    private fun changes() = welt.events(tenant).filter { it.action == RulePackageCatalog.RULE_PACKAGE_CHANGE }
        .map { it.outcome to it.reasonCode }

    private companion object {
        val CATALOG_TABLES = listOf(
            RulePackageCatalog.RECEIPT, RulePackageCatalog.LIFECYCLE, RulePackageCatalog.STATE,
            RulePackageCatalog.SEQUENCE,
        )
    }
}
