package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RekeyEntriesTest {
    /**
     * C2 und C16 · Der Provider kennt einen Schlüssel mit bestehendem Suchschlüssel nicht mehr.
     * @spec SPEC-241 Nr. 2 b), f)
     */
    @Test
    fun `die Gruppe entfernt nur ausdrücklich vernichtete Suchschlüssel auch am unlesbaren Eintrag`() {
        for (lost in listOf(true, false)) with(RekeyWorld()) {
            introduce("absent", KeyPurpose.MAC, -2)
            introduce("gone", KeyPurpose.MAC, -1)
            val token = checkNotNull(put(1))
            val old = entry(token)
            assertEquals(setOf("absent", "gone", "m0"), old.lookups.map { it.keyId }.toSet())
            missing = "absent"
            rotate()
            destroyed += "gone"
            if (lost) destroyed += "v0"
            group()
            val now = entry(token)
            val expected = if (lost) setOf("absent", "m0") else setOf("absent", "m0", "m2")
            assertEquals(expected, now.lookups.map { it.keyId }.toSet())
            for (lookup in old.lookups.filter { it.keyId != "gone" }) {
                assertTrue(lookup.mac.contentEquals(now.lookups.single { it.keyId == lookup.keyId }.mac))
            }
            assertEquals(if (lost) "v0" else "v2", now.sealKeyId)
            if (lost) assertTrue(old.sealed.contentEquals(now.sealed))
        }
    }

    /**
     * C4 · Widerruf und Kompromittierung hindern die Migration nicht.
     * @spec SPEC-241 Nr. 2 b)
     */
    @Test
    fun `eine Gruppe öffnet auch mit dem widerrufenen oder kompromittierten Schlüssel`() {
        for (revoked in listOf(true, false)) with(RekeyWorld()) {
            val token = checkNotNull(put(1))
            if (revoked) keys.revoke(owner, "v0", source.now) else keys.compromise(owner, "v0", source.now)
            rotate()
            group()
            assertEquals(listOf("v0"), opened)
            assertEquals("v2", entry(token).sealKeyId)
            assertEquals(PseudonymizationRunStatus.COMPLETED, current().status)
            assertEquals(listOf(1L), migrations())
        }
    }

    /**
     * C4 und C18 · Ein Objekt mit lesbaren und verlorenen Einträgen zählt in beiden Mengen.
     * Nach der Reparatur durch Objekt 4 führt der Port den Wert des ursprünglichen Objekts 1 wieder zurück.
     * @spec SPEC-237 Nr. 5
     * @spec SPEC-241 Nr. 2 b), e), f)
     * @spec SPEC-236 Nr. 7 c)
     * @spec SPEC-239 Nr. 7 b)
     */
    @Test
    fun `ein Verlust laut Provider oder allein laut erfasstem Stand lässt die Gruppe fortsetzen`() {
        for (recorded in listOf(false, true)) with(RekeyWorld()) {
            val old = listOf(put(1), put(3, "former"), put(3, "second")).map { entry(checkNotNull(it)) }
            introduce("v1", KeyPurpose.VAULT, 1)
            reconcile()
            put(2)
            put(3, "last")
            group()
            rotate()
            if (recorded) {
                destroyed += "v0"
                reconcile()
                hideDestruction = true
            } else {
                destroyed += "v0"
            }
            group()
            group()
            assertEquals(PseudonymizationRunStatus.COMPLETED, current().status)
            assertEquals(0L, attempts())
            assertEquals(2L, current().unreadable)
            assertEquals(listOf(2L), migrations())
            assertEquals(listOf("v1", "v1"), opened)
            for (original in old) {
                val now = entry(original.token)
                assertEquals(original.token, now.token)
                assertEquals(original.refCount, now.refCount)
                assertEquals("v0", now.sealKeyId)
                assertTrue(original.sealed.contentEquals(now.sealed))
            }
            assertEquals(ErrorCode.REIDENTIFICATION_NOT_POSSIBLE, assertThrows<BlfException> { recover(1) }.code)
            val repaired = checkNotNull(put(4, "synthetic-1"))
            assertEquals(old.first().token, repaired)
            val fresh = entry(repaired)
            assertEquals("v2", fresh.sealKeyId)
            assertEquals(ClearValue("synthetic-1"), recover(1))
        }
    }

    /**
     * C5 · Der zweite Tresoreintrag fehlt oder meldet einmal einen Konflikt.
     * @spec SPEC-235 Nr. 3
     * @spec SPEC-241 Nr. 2 b)
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `eine Gruppe ohne zweiten Eintrag wirkt nicht und ein Konflikt wiederholt die ganze Gruppe`() {
        for (absent in listOf(true, false)) with(RekeyWorld()) {
            val first = entry(checkNotNull(put(1)))
            val second = checkNotNull(put(2))
            if (absent) {
                db.unit.execute(TransactionScope.Tenant(owner)) { tx -> vault.release(tx, owner, context, second) }
            } else {
                beforeBind = {
                    if (it == second) {
                        beforeBind = {}
                        throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                    }
                }
            }
            rotate()
            group()
            if (absent) {
                assertEquals(PseudonymizationRunStatus.PENDING, current().status)
                assertEquals(1L, attempts())
                assertEquals(0L, current().processed)
                assertNull(current().total)
                assertNull(row()["cursor"])
                assertTrue(first.sealed.contentEquals(entry(first.token).sealed))
                assertTrue(migrations().isEmpty())
            } else {
                assertEquals(listOf("v0", "v0", "v0"), opened)
                assertEquals(PseudonymizationRunStatus.COMPLETED, current().status)
                assertEquals("v2", entry(first.token).sealKeyId)
                assertEquals("v2", entry(second).sealKeyId)
                assertEquals(listOf(2L), migrations())
            }
        }
    }

    /**
     * C17
     * @spec SPEC-241 Nr. 2 f)
     */
    @Test
    fun `ein fehlender Schlüssel ohne Vernichtung zählt als Ausfall`() {
        with(RekeyWorld()) {
            put(1)
            rotate()
            missing = "v0"
            group()
            assertEquals(PseudonymizationRunStatus.PENDING, current().status)
            assertEquals(1L, attempts())
            assertNull(current().unreadable)
            assertNull(current().total)
        }
    }

    private val first = UUID(0, 1)

    private fun List<ObjectInstance>.of(id: UUID, rows: (List<ObjectInstance>) -> List<ObjectInstance>) =
        if (all { it.id == id }) rows(this) else this

    /** Die nächste Version bei einem anderen Mandanten, mit der Form [form] oder der eigenen. */
    private fun ObjectInstance.strange(form: String? = null) = copy(
        tenantId = TenantId("foreign"), version = version + 1,
        properties = form?.let { mapOf("phone" to PseudonymizedValue(it)) } ?: properties,
    )

    /** Zähler und Fortschritt des Laufs, geöffnete Schlüssel, angefragte und umgestellte Einträge zweier Objekte. */
    private fun rekeyed(answer: (List<ObjectInstance>) -> List<ObjectInstance>): List<Any?> = with(RekeyWorld()) {
        val tokens = listOf(put(1), put(2)).map { checkNotNull(it) }
        rotate()
        history = { rows -> rows.of(first, answer) }
        val bound = mutableListOf<Int>()
        beforeBind = { bound += tokens.indexOf(it) }
        group()
        val run = current()
        listOf(run.status, run.processed, run.total, run.unreadable, attempts(), migrations(), opened.toList(),
            bound.toList(), tokens.map { entry(it).sealKeyId })
    }

    /**
     * S4: Zum ersten Objekt liefert der Speicher allein eine Version eines anderen Mandanten bzw. eine neben der
     * eigenen. Der Lauf öffnet und zählt wie ohne sie; die eigene Version bleibt umgestellt.
     *
     * @spec SPEC-300 Nr. 5 Bestand und Zählung
     * @spec SPEC-241 Nr. 2 b)
     */
    @Test
    fun `eine fremde Version führt zu keinem Tresoreintrag und keiner Zählung`() {
        val none = rekeyed { emptyList() }
        assertEquals(listOf(PseudonymizationRunStatus.COMPLETED, 2L, 2L, 0L, 0L, listOf(1L), listOf("v0"), listOf(1),
            listOf("v0", "v2")), none)
        val own = rekeyed { it }
        assertEquals(listOf(PseudonymizationRunStatus.COMPLETED, 2L, 2L, 0L, 0L, listOf(2L), listOf("v0", "v0"),
            listOf(0, 1), listOf("v2", "v2")), own)
        val unknown = "T1." + "A".repeat(43)
        val cases = listOf<Pair<List<Any?>, (List<ObjectInstance>) -> List<ObjectInstance>>>(
            none to { rows -> rows.map { it.strange() } }, none to { rows -> rows.map { it.strange(unknown) } },
            none to { rows -> rows.map { it.strange("ohne Form") } },
            own to { rows -> rows + rows.last().strange() }, own to { rows -> rows + rows.last().strange(unknown) },
            own to { rows -> listOf(rows.first().strange(unknown)) + rows },
        )
        cases.forEachIndexed { index, (expected, answer) ->
            assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeMessages {
                assertEquals(expected, rekeyed(answer), "$index")
            }, "$index")
        }
    }

    /**
     * S4a: Eine Seite mit doppelter Kennung und eine Version eines anderen Objekts beenden die Gruppe als Ausfall ohne
     * Zugriff auf den Tresor.
     *
     * @spec SPEC-441 Nr. 1 a) Seite und Versionen
     */
    @Test
    fun `eine vertragswidrige Antwort beendet die Gruppe vor dem Tresor`() {
        val faults = listOf<RekeyWorld.() -> Unit>(
            { listed = { it.take(1) + it } },
            { history = { rows -> rows.of(first) { own -> own.map { it.copy(id = UUID(0, 9)) } } } },
            { history = { rows -> rows.of(first) { it + it } } },
        )
        faults.forEachIndexed { index, fault ->
            with(RekeyWorld()) {
                val tokens = listOf(put(1), put(2)).map { checkNotNull(it) }
                rotate()
                fault()
                var calls = 0
                beforeCall = { calls++ }
                assertEquals(listOf(StoreAnswers.BROKEN), storeMessages { group() }, "$index")
                assertBareRejection(ErrorCode.PERSISTENCE_UNAVAILABLE, unit.failures.single(), "$index")
                assertEquals(0, calls, "$index")
                assertEquals(listOf(PseudonymizationRunStatus.PENDING, 0L, null, null, 1L),
                    listOf(current().status, current().processed, current().total, current().unreadable, attempts()),
                    "$index")
                assertEquals(emptyList<Long>(), migrations(), "$index")
                assertEquals(listOf("v0", "v0"), tokens.map { entry(it).sealKeyId }, "$index")
            }
        }
    }
}
