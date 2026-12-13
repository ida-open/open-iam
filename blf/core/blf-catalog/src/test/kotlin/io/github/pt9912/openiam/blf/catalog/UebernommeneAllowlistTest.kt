package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.ISSUER
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Katalog mit dem übernommenen Stand der Freigeberschlüssel: Entgegennahme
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

    /**
     * Beide Unterschriften gelten gegen den übernommenen Stand; der Stand wird aktiv.
     *
     * @spec SPEC-041 d)
     * @spec SPEC-336 Nr. 4
     */
    @Test
    fun `mit dem uebernommenen Stand des Mandanten wird ein Paket entgegengenommen und aktiviert`() {
        adopt(fixture.allowlist)
        val stand = submit()

        assertEquals(stand, activate(stand))

        assertEquals(listOf(stand), active())
    }

    /**
     * Ein Schlüssel, den die zuletzt übernommene Liste nicht mehr führt, gehört nicht zur
     * Allowlist; die Aktivierung ist `RULE_PACKAGE_INTEGRITY_FAILED`, auch wenn die Entgegennahme ihn noch kannte.
     *
     * @spec SPEC-041 e)
     * @spec SPEC-336 Nr. 4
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
     * Entfernte Schlüssel bleiben in der Schlüsselhistorie; das Laden eines aktiven
     * Stands prüft die Unterschriften gegen die Version, unter der sie entgegengenommen sind.
     *
     * @spec SPEC-336 Nr. 4
     * @spec SPEC-185 Anm. 2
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
     * Beim Laden prüft das Framework jede festgehaltene Unterschrift gegen den
     * Schlüssel, den sie nennt — `keyId` mit seinem Principal in der Version der Entgegennahme. Nennt der gespeicherte
     * Nachweis eine andere `keyId` desselben Principals oder einen anderen Principal, trägt der genannte Schlüssel die
     * Unterschrift nicht: `RULE_PACKAGE_INTEGRITY_FAILED`, auch wenn ein anderer Schlüssel der Liste sie trüge.
     *
     * @spec SPEC-041 d) und e)
     * @spec SPEC-185 Anm. 2
     */
    @Test
    fun `eine gespeicherte Unterschrift mit anderer keyId oder anderem Principal laedt nicht`() {
        adopt(fixture.allowlist + TestKey().entry("k-approver-2", Actor(ISSUER, "freigeber")))
        val stand = submit()
        activate(stand)
        assertEquals(stand, load(stand)!!.stand)

        listOf(
            "\"keyId\":\"k-approver\"" to "\"keyId\":\"k-approver-2\"",
            "\"principalId\":\"freigeber\"" to "\"principalId\":\"dritte\"",
        ).forEach { (from, to) ->
            val saved = fixture.records.rows
            tamper { it.replace(from, to) }
            assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, fixture.code { load(stand) }, to)
            fixture.records.rows = saved
        }
    }

    /** Ersetzt im gespeicherten Nachweis jedes Stands den Text der Unterschriften; [change] muss ihn ändern. */
    private fun tamper(change: (String) -> String) {
        var changed = 0
        fixture.records.rows = fixture.records.rows.mapValues { (_, records) ->
            records.mapValues { (_, record) ->
                val text = record.fields["signatures"] as? TypedValue.Text
                if (text == null) {
                    record
                } else {
                    changed++
                    Record(record.fields + ("signatures" to TypedValue.Text(change(text.value).also { check(it != text.value) })))
                }
            }
        }
        check(changed > 0)
    }

    /**
     * Geprüft wird gegen den Stand dieses Mandanten. Die Liste eines fremden Mandanten trägt
     * keine Unterschrift; die Entgegennahme ist `RULE_PACKAGE_INTEGRITY_FAILED`, gespeichert wird nichts.
     *
     * @spec LH-FA-36
     * @spec SPEC-336 Nr. 4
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
     * Scheitert die Transaktion einer Übernahme, weist diese Instanz jede Aktivierung im Mandanten mit
     * `RULE_PACKAGE_NOT_APPROVED` ab, bis eine Übergabe gelingt, auch eine ohne Änderung.
     *
     * @spec SPEC-336 Nr. 5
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

    /**
     * Die gescheiterte Übernahme sperrt die Aktivierung allein in ihrem
     * Mandanten. Ein anderer Mandant nimmt ein Paket gegen seinen eigenen Stand entgegen, aktiviert und lädt es gegen
     * seine eigene Schlüsselhistorie; seine gelungene Übernahme hebt die Sperre im ersten Mandanten nicht auf.
     *
     * @spec LH-FA-36
     * @spec SPEC-336 Nr. 4 und 5
     * @spec SPEC-041 d)
     */
    @Test
    fun `die Sperre und der Stand der Schluessel gelten je Mandant`() {
        val foreign = TenantId("b")
        fixture.tenantStates = mapOf(tenant to TenantState.ACTIVE, foreign to TenantState.ACTIVE)
        adopt(fixture.allowlist)
        val stand = submit()
        fixture.conflicts = RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, fixture.code { adopt(fixture.allowlist.reversed()) })

        val by = Signer(fixture.authorKey, "k-author-b")
        val approvedBy = Signer(fixture.approverKey, "k-approver-b")
        adopt(
            listOf(
                fixture.authorKey.entry(by.keyId, Actor(ISSUER, "autorin-b")),
                fixture.approverKey.entry(approvedBy.keyId, Actor(ISSUER, "freigeber-b")),
            ),
            of = foreign,
        )
        val there = fixture.context().copy(tenantId = foreign.value)
        val file = fixture.pkg()
        val foreignStand = catalog.submit(
            there, file, fixture.approval(file, by, approvedBy, scope = TransactionScope.Tenant(foreign)),
        ).stand

        assertEquals(foreignStand, catalog.activate(there, foreignStand.packageId, foreignStand.version, foreignStand.digest))
        assertEquals(listOf(foreignStand), fixture.read { tx -> catalog.activeStands(tx, foreign) })
        val loaded = fixture.read { tx -> catalog.standContent(tx, foreign, foreignStand.packageId, foreignStand.version) }
        assertEquals(foreignStand, loaded!!.stand)

        assertEquals(ErrorCode.RULE_PACKAGE_NOT_APPROVED, fixture.code { activate(stand) })
        assertEquals(emptyList<RuleStand>(), active())
    }
}
