package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TransactionScope.Installation
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.INSTALLATION
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.INSTALLATION_ALLOWLIST_TABLE
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.ISSUER
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Übernahme der Freigeberschlüssel der Installation über `AllowlistPort`, neben der eines Mandanten. */
class TenantAllowlistInstallationTest {
    private val fixture = CatalogFixture()
    private val port = fixture.allowlistPort()
    private val tenant = TransactionScope.Tenant(fixture.tenant)

    private val a = TestKey().entry("k-a", Actor(ISSUER, "anna"))
    private val b = TestKey().entry("k-b", Actor(ISSUER, "bernd"))
    private val c = TestKey().entry("k-c", Actor(ISSUER, "clara"))
    private val invalid = listOf(a, a)

    private fun apply(vararg entries: AllowlistEntry, to: TransactionScope = Installation) =
        port.apply(to, entries.toList())

    private fun current(of: TransactionScope = Installation) = fixture.read(of) { tx -> port.current(tx, of) }

    private fun code(block: () -> Unit) = fixture.handoverCode(block)

    /**
     * Vor der Initialisierung ist die Übergabe `NOT_INITIALIZED`, auch wenn die Kennung der Installation fehlt.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `vor der Initialisierung zaehlt die fehlende Kennung nicht`() {
        val before = fixture.allowlistPort(installationId = null) { false }

        assertEquals(ErrorCode.NOT_INITIALIZED, code { before.apply(Installation, listOf(a)) })
        assertEquals(0, fixture.executions)
    }

    /**
     * Ohne gültige Kennung ist die Übergabe für die Installation `INSTALLATION_CONFIGURATION_INVALID`, vor der Prüfung
     * der Liste, ohne Ereignis und ohne Sperre. Eine Kennung mit 64 Zeichen gilt; ein Mandant braucht keine.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-354
     */
    @Test
    fun `eine fehlende oder ungueltige Kennung weist jede Liste der Installation ab`() {
        for (id in listOf(null, "", "a".repeat(65), "bad/id")) {
            val without = fixture.allowlistPort(installationId = id)
            for (list in listOf(listOf(a), invalid)) {
                assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, code { without.apply(Installation, list) }, "$id")
            }
            assertTrue(without.canActivate(Installation), "$id")
        }
        assertEquals(0, fixture.stored() + fixture.audit.size)

        assertEquals(AllowlistState(1, true), fixture.allowlistPort(installationId = null).apply(tenant, listOf(a)))
        val longest = "a".repeat(64)
        assertEquals(AllowlistState(1, true), fixture.allowlistPort(longest).apply(Installation, listOf(a)))
        assertEquals(longest, fixture.audit.last().objectRef.id)
    }

    /**
     * Der Anfangsstand ist Version 0; jede geänderte Liste ist die nächste Version, dieselbe in anderer Reihenfolge ist
     * keine Änderung, und eine leere Liste leert den Stand. Gespeichert wird in der Tabelle der Installation.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-336 Nr. 2
     * @spec SPEC-446 Nr. 3 a)
     * @spec SPEC-446 Nr. 5
     */
    @Test
    fun `der Stand der Installation zaehlt ab dem leeren Anfang je Aenderung um eins`() {
        assertEquals(AllowlistState(0, false), apply())
        assertEquals(0, fixture.stored())
        assertEquals(AllowlistState(1, true), apply(b, a))
        assertEquals(AllowlistState(1, false), apply(a, b))
        assertEquals(AllowlistState(2, true), apply(a))
        assertEquals(AllowlistState(3, true), apply())

        assertEquals(AdoptedAllowlist(3, emptyList()), current())
        assertEquals(setOf<Pair<TenantId?, String>>(null to INSTALLATION_ALLOWLIST_TABLE), fixture.records.rows.keys)
        assertEquals(listOf(1L, 2L, 3L), fixture.audit.map { it.objectRef.version })
    }

    /**
     * Jede Änderung erfasst genau ein `ALLOWLIST_CHANGE` mit `EXECUTED` in der Kette der Installation, ohne Mandanten,
     * mit ihrer Kennung, der neuen Version und den betroffenen Schlüsseln; ein geänderter Principal ist eine Änderung.
     *
     * @spec SPEC-336 Nr. 3
     * @spec SPEC-352 Nr. 1
     * @spec SPEC-352 Nr. 6
     */
    @Test
    fun `jede Aenderung steht einmal in der Kette der Installation`() {
        val principal = a.copy(principal = Actor(ISSUER, "dora"))
        val validity = a.copy(principal = principal.principal, validUntil = a.validUntil.plusSeconds(1))
        val steps = listOf(
            listOf(a) to AllowlistChange(listOf("k-a"), emptyList(), emptyList()),
            listOf(a, b) to AllowlistChange(listOf("k-b"), emptyList(), emptyList()),
            listOf(a) to AllowlistChange(emptyList(), listOf("k-b"), emptyList()),
            listOf(principal) to AllowlistChange(emptyList(), emptyList(), listOf("k-a")),
            listOf(validity) to AllowlistChange(emptyList(), emptyList(), listOf("k-a")),
        )
        for ((index, step) in steps.withIndex()) {
            val version = index + 1L
            assertEquals(AllowlistState(version, true), port.apply(Installation, step.first))
            assertEquals(index + 1, fixture.audit.size)
            val event = fixture.audit.last()
            assertEquals("ALLOWLIST_CHANGE" to "EXECUTED", event.action to event.outcome)
            assertEquals(null to INSTALLATION, event.tenantId to event.installationId)
            assertEquals(ObjectRef("ALLOWLIST", null, INSTALLATION, version), event.objectRef)
            assertEquals(step.second, event.allowlistChange)
            assertEquals(Installation, fixture.auditScopes.getValue(event.auditId))
        }
    }

    /**
     * Eine ungültige Liste ist `ALLOWLIST_INVALID`: Das eine Ereignis `REJECTED` nennt die Version des geltenden Stands,
     * vor der ersten Übernahme 0, und keine Schlüssel; der Stand bleibt, und eine Sperre entsteht nicht.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `eine ungueltige Liste laesst Stand und Aktivierung der Installation unberuehrt`() {
        val lists = mapOf(
            "doppelte keyId" to invalid,
            "ein Schluessel, zwei Principals" to listOf(a, a.copy(keyId = "k-a2", principal = b.principal)),
            "keyId mit U+FFFF" to listOf(a.copy(keyId = "k-\uFFFF")),
        )
        for (version in 0L..1L) {
            if (version == 1L) apply(b)
            val before = current()
            for ((name, list) in lists) {
                val events = fixture.audit.size
                assertEquals(ErrorCode.ALLOWLIST_INVALID, code { port.apply(Installation, list) }, name)
                assertEquals(events + 1, fixture.audit.size, name)
                val event = fixture.audit.last()
                assertEquals("REJECTED" to "ALLOWLIST_INVALID", event.outcome to event.reasonCode, name)
                assertEquals(ObjectRef("ALLOWLIST", null, INSTALLATION, version), event.objectRef, name)
                assertNull(event.allowlistChange, name)
                assertEquals(Installation, fixture.auditScopes.getValue(event.auditId), name)
                assertEquals(before, current(), name)
                assertTrue(port.canActivate(Installation), name)
            }
        }
    }

    /**
     * Scheitern Speichern, Erfassen oder Commit der Übernahme, bleiben Stand und Kette, und die Installation ist
     * gesperrt, bis eine Übergabe gelingt, auch eine ohne Änderung. Eine ungültige Liste hebt die Sperre nicht auf; sie
     * erfasst allein ihre Abweisung.
     *
     * @spec SPEC-336 Nr. 3
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `eine gescheiterte Uebernahme sperrt die Installation bis zur naechsten gelungenen`() {
        apply(a)
        val failures = mapOf<String, () -> Unit>(
            "Speichern" to {
                fixture.records.failure = { operation, table ->
                    IllegalStateException("nicht gespeichert")
                        .takeIf { operation == "insertIfAbsent" && table == INSTALLATION_ALLOWLIST_TABLE }
                }
            },
            "Erfassen" to { fixture.auditFailure = IllegalStateException("nicht erfasst") },
            "Commit" to { fixture.commitFailure = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) },
        )
        for ((index, failure) in failures.entries.withIndex()) {
            val (name, fail) = failure
            fail()
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(a, b) }, name)
            fixture.records.failure = { _, _ -> null }

            assertEquals(AdoptedAllowlist(1, listOf(a)), current(), name)
            assertEquals(1 + index, fixture.audit.size, name)
            assertFalse(port.canActivate(Installation), name)
            assertEquals(ErrorCode.ALLOWLIST_INVALID, code { port.apply(Installation, invalid) }, name)
            assertFalse(port.canActivate(Installation), name)
            assertEquals(AllowlistState(1, false), apply(a), name)
            assertTrue(port.canActivate(Installation), name)
        }
    }

    /**
     * Lässt sich die Abweisung nicht erfassen, ist die Übergabe `PERSISTENCE_UNAVAILABLE` ohne Sperre.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `eine nicht erfassbare Abweisung sperrt die Installation nicht`() {
        apply(a)
        fixture.auditFailure = IllegalStateException("nicht erfasst")

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(a, a) })

        assertTrue(port.canActivate(Installation))
        assertEquals(AdoptedAllowlist(1, listOf(a)), current())
        assertEquals(1, fixture.audit.size)
    }

    /**
     * Stand und Sperre gelten je Geltungsraum: Ein Fehlschlag in der Installation sperrt keinen Mandanten und
     * umgekehrt, beide übernehmen weiter, und der Zustand eines Mandanten hält die Installation nicht auf.
     *
     * @spec LH-FA-36
     * @spec SPEC-336 Nr. 2
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `Installation und Mandant beruehren einander weder in Stand noch in Sperre`() {
        for ((blocked, free) in listOf(Installation to tenant, tenant to Installation)) {
            val version = current(free).version
            fixture.auditFailure = IllegalStateException("nicht erfasst")
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(c, to = blocked) })
            assertFalse(port.canActivate(blocked))
            assertTrue(port.canActivate(free))
            assertEquals(AllowlistState(version + 1, true), apply(a, b, to = free))
            assertFalse(port.canActivate(blocked))
            assertEquals(AdoptedAllowlist(version + 1, listOf(a, b)), current(free))
            assertEquals(AllowlistState(current(blocked).version + 1, true), apply(c, to = blocked))
            assertTrue(port.canActivate(blocked))
        }
        assertEquals(AdoptedAllowlist(2, listOf(c)), current(tenant))
        assertEquals(AdoptedAllowlist(2, listOf(a, b)), current())

        fixture.tenantStates = mapOf(fixture.tenant to TenantState.SUSPENDED)
        assertEquals(AllowlistState(3, true), apply(a))
        assertEquals(ErrorCode.TENANT_SUSPENDED, code { apply(a, to = tenant) })
    }

    /**
     * Die Übernahme läuft bei `CONFLICT` höchstens fünfmal; danach ist sie `PERSISTENCE_UNAVAILABLE` und sperrt.
     *
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `nach fuenf Konflikten endet die Uebernahme der Installation mit Sperre`() {
        fixture.conflicts = 4
        assertEquals(AllowlistState(1, true), apply(a))
        fixture.executions = 0
        fixture.conflicts = 6

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(a, b) })

        assertEquals(5, fixture.executions)
        assertFalse(port.canActivate(Installation))
    }

    /**
     * Hat ein anderer Schreiber die nächste Version nach dem Lesen gespeichert, beginnt die Übergabe neu: Eine Änderung
     * baut auf dessen Stand auf, und eine Abweisung nennt dessen Version.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-336 Nr. 3
     */
    @Test
    fun `eine inzwischen gespeicherte Version laesst Uebernahme und Abweisung neu beginnen`() {
        apply(a)
        apply(a, b)
        fixture.executions = 0
        fixture.records.staleReads = 1

        assertEquals(AllowlistState(3, true), apply(a, c))

        assertEquals(2, fixture.executions)
        assertEquals(AllowlistChange(listOf("k-c"), listOf("k-b"), emptyList()), fixture.audit.last().allowlistChange)
        fixture.executions = 0
        fixture.records.staleReads = 1

        assertEquals(ErrorCode.ALLOWLIST_INVALID, code { apply(a, a) })

        assertEquals(2, fixture.executions)
        assertEquals("REJECTED" to 3L, fixture.audit.last().let { it.outcome to it.objectRef.version })
        assertEquals(4, fixture.audit.size)
    }

    /**
     * Jede Transaktion liest den geltenden Stand neu, auch den einer anderen Instanz. Ein früherer Stand bleibt mit
     * einem seither entfernten Schlüssel lesbar; eine nicht vorhandene Version ist nichts.
     *
     * @spec SPEC-336 Nr. 4
     * @spec SPEC-185 Anm. 2
     */
    @Test
    fun `der geltende und jeder fruehere Stand der Installation sind lesbar`() {
        apply(a, b)
        assertEquals(AdoptedAllowlist(1, listOf(a, b)), current())

        fixture.allowlistPort().apply(Installation, listOf(a))

        assertEquals(AdoptedAllowlist(2, listOf(a)), current())
        fun historical(version: Long) = fixture.read(Installation) { tx -> port.historical(tx, Installation, version) }
        assertEquals(AdoptedAllowlist(1, listOf(a, b)), historical(1))
        assertNull(historical(3))
    }
}
