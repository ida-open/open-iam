package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryClock
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryMarkArchive
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.identity.RecordDurableMarkLedger
import io.github.pt9912.openiam.iam.provisioning.AccountExemptionArchiveReplay
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/** Der gebundene Provisionierungsarchivstart hält tatsächlichen Vermerkbestand und ursprüngliche Handelndenangabe. */
class AccountExemptionArchiveStartTest {
    private val now = Instant.parse("2026-02-01T10:00:00Z")
    private val tenant = TenantId("werk-exemption-a")
    private val other = TenantId("werk-exemption-b")
    private val scope = TransactionScope.Tenant(tenant)
    private val workDatabase = MemoryDatabase()
    private val work = MemoryUnitOfWork(workDatabase)
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val tenants = MemoryTenantRegistry(null)
    private val ledger = RecordDurableMarkLedger(records)
    private val archive = MemoryMarkArchive(null)
    private val logs = MemoryAuditLog(workDatabase, "werk-exemptions")
    private val clock = MemoryClock(null).apply { setSource(now) }.clock
    private var counted = 0L
    private val observer = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
        override fun count(name: String, delta: Long, attributes: Map<String, String>) {
            assertEquals("blf.causes.unknown" to mapOf("origin" to "OPERATION"), name to attributes)
            counted += delta
        }
    }
    private val replay = replay(archive)
    private fun replay(archive: MemoryMarkArchive) = AccountExemptionArchiveReplay(work, archive, records, ledger, tenants, MemoryCounterStore(null),
        ChainedAuditWriter(logs, "werk-exemptions", clock), clock, observer)
    private val past = now.minusSeconds(1)
    private val future = now.plusSeconds(60)
    private val mac = "A".repeat(43)
    private val matchMac = "E".repeat(43)
    private val comparison = "c".repeat(64)
    private val principal = ActorRecord("https://idp.example", "werk-neutral")
    private val original = CauseSet.of(setOf(CauseOrigin.INVENTORY), setOf(principal))
    private val originalJson = RecordValue.Json(CanonicalJson.write(mapOf("issuer" to principal.issuer, "principalId" to principal.principalId)))

    /** @spec SPEC-364 Nr. 6 und 7 · SPEC-362 Nr. 5 und 6 · ursprüngliche Angabe, Ablauf, CLEAR und Mandant. */
    @Test
    fun `Wiederanwendung behält die belegte Angabe und setzt allein archivierte Ausnehmungen wahrheitsgemäß`() {
        work.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, now))
            tenants.insert(tx, Tenant(other, TenantState.ACTIVE, 1, now))
        }
        val active = UUID(0, 1)
        val expired = UUID(0, 2)
        val preserved = UUID(0, 3)
        val cleared = UUID(0, 4)
        work.execute(scope) { tx ->
            records.insert(tx, tenant, TABLE, Record(mapOf("exemption_id" to RecordValue.Uuid(preserved),
                "target_id" to TypedValue.Text("werk-ziel"), "account_mac" to TypedValue.Text(mac),
                "key_id" to TypedValue.Text("probe-key"), "external_id" to TypedValue.Text("neutral-konto"),
                "justification" to TypedValue.Text("Werkstatt"), "until" to RecordValue.DateTime(past),
                "state" to TypedValue.Text("ACTIVE"), "exempted_by" to originalJson,
                "causes" to TypedValue.Text(CauseSetCodec.write(original)), "version" to TypedValue.Integer(1))))
        }
        archive.append(set(tenant, active, future))
        archive.append(set(tenant, expired, past))
        archive.append(set(tenant, preserved, past))
        archive.append(set(tenant, cleared, future))
        archive.append(MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, cleared.toString(), MarkOp.CLEAR, null, now))
        archive.append(set(other, active, future))

        replay.apply(tenant)

        val missing = checkNotNull(saved(tenant, active))
        assertEquals(TypedValue.Text("ACTIVE"), missing.fields["state"])
        assertNull(missing.fields["exempted_by"])
        assertNull(missing.fields["external_id"])
        assertNull(missing.fields["justification"])
        assertEquals(CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true),
            CauseSetCodec.read((missing.fields.getValue("causes") as TypedValue.Text).value))
        assertEquals(TypedValue.Text("ENDED"), saved(tenant, expired)?.fields?.get("state"))
        assertNull(saved(tenant, expired)?.fields?.get("exempted_by"))
        assertEquals(TypedValue.Text("ENDED"), saved(tenant, preserved)?.fields?.get("state"))
        assertEquals(originalJson, saved(tenant, preserved)?.fields?.get("exempted_by"))
        assertNull(saved(tenant, preserved)?.fields?.get("justification"))
        assertNull(saved(tenant, cleared))
        assertNull(saved(other, active))
        work.execute(scope) { tx ->
            listOf(expired, preserved, cleared).forEach { id ->
                assertTrue(ledger.closed(tx, tenant, MarkCategory.ACCOUNT_EXEMPTION, id.toString()))
            }
        }
        assertEquals(setOf(expired, preserved).map { it.toString() to "CLEAR" }.toSet(), pending().toSet())
        assertEquals(2, pending().size, "allein die durch Frist beendeten werden ausstehend")
        assertEquals(mapOf(
            active to listOf(Schritt("RESTORED", BOOTSTRAP, 1), UNKNOWN),
            expired to listOf(Schritt("RESTORED", BOOTSTRAP, 1), Schritt("EXPIRED", SCHEDULER, 2), UNKNOWN),
            preserved to listOf(Schritt("EXPIRED", SCHEDULER, 2)),
        ), steps())
        assertEquals(TypedValue.Text(CauseSetCodec.write(original)), saved(tenant, preserved)?.fields?.get("causes"))
        assertEquals(2L, counted)
        val events = events()
        assertTrue(events.groupBy { it.objectRef.id }.values.all { entries -> entries.map { it.correlationId }.toSet().size == 1 })
        replay.apply(tenant)
        assertEquals(events, events())
        assertEquals(2L, counted)
    }

    /**
     * Das Ende aus der Ablage behauptet weder Aufheben noch Ablauf; die Urheber des Endes sind unbekannt.
     *
     * @spec SPEC-364 Nr. 7 a) und c) `CLEAR` auf einen geltenden Datensatz
     */
    @Test
    fun `ein archiviertes Ende beendet die geltende Ausnehmung mit unbekannten Urhebern`() {
        activate()
        val id = UUID(0, 16)
        store(id, comparison)
        archive.append(MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, id.toString(), MarkOp.CLEAR, null, now))

        replay.apply(tenant)

        val ended = checkNotNull(saved(tenant, id)).fields
        assertEquals(TypedValue.Text("ENDED"), ended["state"])
        assertNull(ended["justification"])
        assertEquals(originalJson, ended["exempted_by"])
        assertEquals(TypedValue.Text(CauseSetCodec.write(ARCHIVED)), ended["causes"])
        assertEquals(mapOf(id to listOf(Schritt("END_RESTORED", BOOTSTRAP, 2), UNKNOWN)), steps())
        assertEquals(1L, counted)
        assertTrue(closed(id))
        assertEquals(emptyList<Pair<String, String>>(), pending())
        replay.apply(tenant)
        assertEquals(2, events().size)
    }

    /**
     * Eine beendete Ausnehmung bleibt beendet, auch wenn der Vermerk noch gilt und keinen Abschluss trägt: Weder Frist
     * noch Vergleichskennung noch ein `CLEAR` ändern sie.
     *
     * @spec SPEC-364 Nr. 7 a) jeder andere Fall
     */
    @Test
    fun `ein Vermerk zu einer beendeten Ausnehmung ändert nichts`() {
        activate()
        val ids = listOf(UUID(0, 21), UUID(0, 22), UUID(0, 23))
        store(ids[0], null, past, "ENDED")
        store(ids[1], null, future, "ENDED")
        store(ids[2], null, future, "ENDED")
        val before = ids.map { saved(tenant, it) }
        archive.append(set(tenant, ids[0], past, comparison = comparison))
        archive.append(set(tenant, ids[1], future, comparison = comparison))
        archive.append(MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, ids[2].toString(), MarkOp.CLEAR, null, now))

        replay.apply(tenant)

        assertEquals(before, ids.map { saved(tenant, it) })
        assertTrue(events().isEmpty())
        assertEquals(0L, counted)
    }

    /**
     * Im gesperrten Mandanten ruhen Fristen, die Einträge der Ablage wirken; nach dem Aufheben der Sperre endet, was
     * abgelaufen ist.
     *
     * @spec SPEC-364 Nr. 7 e) · SPEC-301 Nr. 6 gesperrter Mandant und Aufheben der Sperre
     */
    @Test
    fun `im gesperrten Mandanten ruht die Frist bis zum Aufheben der Sperre`() {
        activate(TenantState.SUSPENDED)
        val restored = UUID(0, 17)
        val supplemented = UUID(0, 18)
        store(supplemented, null, past)
        archive.append(set(tenant, restored, past))
        archive.append(set(tenant, supplemented, past, comparison = comparison))

        replay.apply(tenant)

        for (id in listOf(restored, supplemented)) {
            assertEquals(TypedValue.Text("ACTIVE"), saved(tenant, id)?.fields?.get("state"))
            assertEquals(RecordValue.DateTime(past), saved(tenant, id)?.fields?.get("until"))
        }
        assertEquals(mapOf(restored to listOf(Schritt("RESTORED", BOOTSTRAP, 1), UNKNOWN),
            supplemented to listOf(Schritt("SUPPLEMENTED", BOOTSTRAP, 2))), steps())

        work.execute(TransactionScope.Installation) { tx ->
            check(tenants.update(tx, Tenant(tenant, TenantState.ACTIVE, 2, now), 1))
        }
        replay.apply(tenant)

        assertEquals(listOf(Schritt("EXPIRED", SCHEDULER, 2)), steps().getValue(restored).drop(2))
        assertEquals(listOf(Schritt("EXPIRED", SCHEDULER, 3)), steps().getValue(supplemented).drop(1))
        assertEquals(1L, counted)
    }

    /**
     * Eine Nutzlast außerhalb der Form und widersprechende Suchwerte beenden den Start ohne Wirkung.
     *
     * @spec SPEC-362 Nr. 6 c) · SPEC-364 Nr. 7 ungültiger Eintrag einer Ausnehmung
     */
    @Test
    fun `eine ungültige Nutzlast beendet die Wiederanwendung mit der Kategorie`() {
        activate()
        val id = UUID(0, 19)
        val valid = set(tenant, id, future, comparison = comparison)
        for (entry in listOf(valid.copy(payload = "kein json"), valid.copy(payload = "{}"),
            valid.copy(payload = checkNotNull(valid.payload).replace("targetId", "ziel")),
            valid.copy(payload = checkNotNull(valid.payload).replace(mac, "x")),
            valid.copy(markId = "kein-uuid"), valid.copy(markId = UUID(0, 10).toString().uppercase()),
            valid.copy(markId = UUID(0, 10).toString().uppercase(), op = MarkOp.CLEAR, payload = null),
            changed(id, "zusatz" to "x"), changed(id, "targetId" to " "), changed(id, "keyId" to ""),
            changed(id, "matchComparisonId" to "C".repeat(64)), changed(id, "matchMac" to null))) assertInvalid(entry)
        assertNull(saved(tenant, id))

        for (form in listOf("a".repeat(64), "A".repeat(42), "A".repeat(43) + "=", "A".repeat(42) + "B")) {
            for (field in listOf(mac, matchMac)) assertInvalid(valid.copy(payload = checkNotNull(valid.payload).replace(field, form)))
        }
        assertNull(saved(tenant, id))
    }

    private val contradictions = listOf("targetId" to "anderes-ziel", "keyId" to "anderer-key", "accountMac" to "I".repeat(43),
        "matchMac" to "I".repeat(43), "until" to now.plusSeconds(61).toString(), "matchComparisonId" to "d".repeat(64))

    private fun changed(id: UUID, vararg changes: Pair<String, String?>): MarkEntry {
        val valid = set(tenant, id, future, comparison = comparison)
        val fields = (JsonReader.read(checkNotNull(valid.payload)) as Map<*, *>).entries.associate { it.key as String to it.value }
        return valid.copy(payload = CanonicalJson.write((fields + changes).filterValues { it != null }))
    }

    /**
     * Jede feststehende Angabe einer geltenden Ausnehmung widerspricht für sich, auch wenn sie nur auf einer Seite
     * fehlt; der Widerspruch geht dem Ablauf der Frist vor.
     *
     * @spec SPEC-364 Nr. 7 f) · SPEC-362 Nr. 6 c) · BES-E2E-054 Widerspruch zu einer geltenden Ausnehmung
     */
    @Test
    fun `W-1 und W-2 jede abweichende Angabe einer geltenden Ausnehmung beendet den Start`() {
        activate()
        val valid = UUID(0, 31)
        val expired = UUID(0, 32)
        val bare = UUID(0, 33)
        store(valid, comparison)
        store(expired, comparison, past)
        store(bare, null, until = null, match = null)
        for (id in listOf(valid, expired)) for (change in contradictions) {
            if (id == valid || change.first == "until") assertInvalid(changed(id, change))
            else assertInvalid(changed(id, change, "until" to past.toString()))
        }
        assertInvalid(changed(valid, "until" to null))
        assertInvalid(changed(valid, "matchMac" to null, "matchComparisonId" to null))
        assertInvalid(changed(bare, "matchMac" to null, "matchComparisonId" to null))
        assertInvalid(changed(bare, "until" to null, "matchComparisonId" to null))
        assertInvalid(changed(bare, "until" to null))
    }

    /**
     * Eine beendete Ausnehmung hält nichts mehr zurück: Kein abweichendes und kein unlesbares `SET` ändert sie, mit und
     * ohne Abschluss.
     *
     * @spec SPEC-364 Nr. 7 f) · SPEC-362 Nr. 6 c) · BES-E2E-054 Widerspruch zu einer beendeten Ausnehmung
     */
    @Test
    fun `W-5 und M-7 zu einer beendeten Ausnehmung bleibt jedes abweichende Setzen ohne Wirkung`() {
        activate()
        val open = UUID(0, 34)
        val closed = UUID(0, 35)
        val absent = UUID(0, 36)
        store(open, comparison, state = "ENDED")
        store(closed, comparison, state = "ENDED")
        for (id in listOf(closed, absent)) assertInvalid(changed(id).copy(payload = "kein json"))
        work.execute(scope) { tx ->
            for (id in listOf(closed, absent)) ledger.close(tx, tenant, MarkCategory.ACCOUNT_EXEMPTION, id.toString(), now)
        }
        val before = listOf(open, closed).map { saved(tenant, it) }

        for (change in contradictions) for (id in listOf(open, closed)) applied(changed(id, change))
        for (id in listOf(closed, absent)) applied(changed(id).copy(payload = "kein json"))

        assertEquals(before, listOf(open, closed).map { saved(tenant, it) })
        assertNull(saved(tenant, absent))
        assertTrue(events().isEmpty())
        assertEquals(emptyList<Pair<String, String>>(), pending())
    }

    /** @spec SPEC-362 Nr. 6 c) ein `CLEAR` mit Nutzlast ist ungültig und beendet keine Ausnehmung */
    @Test
    fun `M-8 ein Ende mit Nutzlast beendet den Start und lässt die Ausnehmung bestehen`() {
        activate()
        val absent = UUID(0, 37)
        val present = UUID(0, 38)
        store(present, comparison)
        for (id in listOf(absent, present)) {
            assertInvalid(changed(id).copy(op = MarkOp.CLEAR))
            assertInvalid(changed(id).copy(op = MarkOp.CLEAR), changed(id))
            assertFalse(closed(id))
        }
        assertNull(saved(tenant, absent))
    }

    /** @spec SPEC-362 Nr. 6 b) ein `CLEAR` ohne Datensatz schreibt allein den Abschluss */
    @Test
    fun `M-5 ein Ende ohne Ausnehmung schreibt allein den Abschluss`() {
        activate()
        val id = UUID(0, 39)

        applied(changed(id).copy(op = MarkOp.CLEAR, payload = null))

        assertTrue(closed(id))
        assertEquals(emptyList<Pair<String, String>>(), pending())
        assertTrue(events().isEmpty())
    }

    /** @spec SPEC-364 Nr. 7 f) eine neue Frist desselben Kontos gehört zu einer eigenen Ausnehmung */
    @Test
    fun `W-4 nach dem Ende der bisherigen gilt allein die neue Ausnehmung desselben Kontos`() {
        activate()
        val former = UUID(0, 40)
        val renewed = UUID(0, 41)
        store(former, comparison)
        archive.append(changed(former))
        archive.append(changed(renewed, "until" to future.plusSeconds(60).toString()))

        replay.apply(tenant)
        archive.append(changed(former).copy(op = MarkOp.CLEAR, payload = null))
        replay.apply(tenant)

        assertEquals(listOf("ENDED", "ACTIVE").map(TypedValue::Text), listOf(former, renewed).map { saved(tenant, it)?.fields?.get("state") })
        assertEquals(RecordValue.DateTime(future.plusSeconds(60)), saved(tenant, renewed)?.fields?.get("until"))
    }

    /** @spec SPEC-364 Nr. 7 f) · SPEC-446 Nr. 3 c) · BES-E2E-054 Frist feiner als Mikrosekunden */
    @Test
    fun `P-1 eine Frist mit Nanosekunden gilt gekürzt und widerspricht beim zweiten Start nicht`() {
        activate()
        val id = UUID(0, 42)
        archive.append(changed(id, "until" to future.plusNanos(1_999).toString()))

        replay.apply(tenant)

        val restored = saved(tenant, id)
        assertEquals(RecordValue.DateTime(future.plusNanos(1_000)), restored?.fields?.get("until"))
        assertEquals(listOf(Schritt("RESTORED", BOOTSTRAP, 1), UNKNOWN), steps()[id])
        replay.apply(tenant)
        assertEquals(restored, saved(tenant, id))
        assertEquals(2, events().size)
    }

    private fun applied(entry: MarkEntry) = replay(MemoryMarkArchive(null).apply { append(entry) }).apply(tenant)

    private fun closed(id: UUID) = work.execute(scope) { tx ->
        ledger.closed(tx, tenant, MarkCategory.ACCOUNT_EXEMPTION, id.toString())
    }

    /** Kennung und Art jedes ausstehenden Eintrags. */
    private fun pending(): List<Pair<String, String>> = work.execute(scope) { tx ->
        records.find(tx, tenant, "iam_mark_pending", RecordQuery(limit = 100)).records.map {
            (it.fields.getValue("mark_id") as TypedValue.Text).value to (it.fields.getValue("op") as TypedValue.Text).value
        }
    }

    private fun assertInvalid(vararg entries: MarkEntry) {
        val entry = entries.first()
        val before = runCatching { UUID.fromString(entry.markId) }.getOrNull()?.let { saved(tenant, it) }
        val single = MemoryMarkArchive(null).apply { entries.forEach(::append) }
        val failure = assertThrows<InitializationFailed> { replay(single).apply(tenant) }
        assertEquals(listOf(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, tenant, "ACCOUNT_EXEMPTION"),
            listOf(failure.code, failure.tenantId, failure.parameter))
        assertNull(failure.cause)
        assertEquals(before, runCatching { UUID.fromString(entry.markId) }.getOrNull()?.let { saved(tenant, it) })
        assertTrue(events().isEmpty())
    }

    /**
     * Der Suchwert des Abgleichswerts und die Kennung seiner Vergleichsform kommen aus demselben Vermerk; ein Vermerk
     * ohne sie bleibt ohne. Die Wiederholung ändert nichts.
     *
     * @spec SPEC-364 Nr. 5 und 7 · SPEC-362 Nr. 6
     */
    @Test
    fun `Suchwert und Vergleichskennung kommen aus dem Vermerk`() {
        activate()
        val known = UUID(0, 11)
        val unknown = UUID(0, 12)
        archive.append(set(tenant, known, future, comparison = comparison))
        archive.append(set(tenant, unknown, future, comparison = null))

        replay.apply(tenant)

        assertEquals(TypedValue.Text(matchMac), saved(tenant, known)?.fields?.get("match_mac"))
        assertEquals(TypedValue.Text(comparison), saved(tenant, known)?.fields?.get("match_comparison_id"))
        assertEquals(TypedValue.Text(matchMac), saved(tenant, unknown)?.fields?.get("match_mac"))
        assertNull(saved(tenant, unknown)?.fields?.get("match_comparison_id"))
        val before = listOf(saved(tenant, known), saved(tenant, unknown))
        replay.apply(tenant)
        assertEquals(before, listOf(saved(tenant, known), saved(tenant, unknown)))
    }

    /**
     * Eine fehlende Kennung ergänzt der Vermerk derselben Ausnehmung, Angaben und Urheber bleiben; eine vorhandene
     * bleibt auch neben einem Vermerk ohne Kennung.
     *
     * @spec SPEC-364 Nr. 7 · SPEC-362 Nr. 6
     */
    @Test
    fun `eine fehlende Vergleichskennung ergänzt der Vermerk und eine vorhandene bleibt`() {
        activate()
        val missing = UUID(0, 13)
        val present = UUID(0, 14)
        store(missing, null)
        store(present, comparison)
        archive.append(set(tenant, missing, future, comparison = comparison))
        archive.append(set(tenant, present, future, comparison = null))
        val kept = saved(tenant, present)

        replay.apply(tenant)

        val completed = checkNotNull(saved(tenant, missing)).fields
        assertEquals(TypedValue.Text(comparison), completed["match_comparison_id"])
        assertEquals(TypedValue.Integer(2), completed["version"])
        assertEquals(originalJson, completed["exempted_by"])
        assertEquals(TypedValue.Text("Werkstatt"), completed["justification"])
        assertEquals(TypedValue.Text("neutral-konto"), completed["external_id"])
        assertEquals(TypedValue.Text(CauseSetCodec.write(original)), completed["causes"])
        assertEquals(kept, saved(tenant, present))
        assertEquals(mapOf(missing to listOf(Schritt("SUPPLEMENTED", BOOTSTRAP, 2))), steps())
        assertEquals(0L, counted)
        replay.apply(tenant)
        assertEquals(1, events().size)
    }

    /**
     * Widerspricht der Vermerk der gespeicherten Kennung, scheitert die Wiederanwendung ohne Änderung.
     *
     * @spec SPEC-364 Nr. 7
     */
    @Test
    fun `widersprechende Vergleichskennungen beenden die Wiederanwendung ohne Änderung`() {
        activate()
        val id = UUID(0, 15)
        store(id, comparison)
        archive.append(set(tenant, id, future, comparison = "d".repeat(64)))
        val before = saved(tenant, id)

        val failure = assertThrows<InitializationFailed> { replay.apply(tenant) }

        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, failure.code)
        assertEquals("ACCOUNT_EXEMPTION", failure.parameter)
        assertEquals(before, saved(tenant, id))
        assertTrue(logs.reader.chain(scope).isEmpty())
    }

    /** Ein Ereignis der Wiederanwendung: Übergang bzw. Aktion, Akteur des Systems und geschriebene `version`. */
    private data class Schritt(val name: String, val principalId: String, val version: Long?)

    private fun events() = logs.reader.chain(scope).map { it.event.draft }

    private fun steps(): Map<UUID, List<Schritt>> = events().groupBy({ UUID.fromString(it.objectRef.id) }) {
        assertEquals("system" to "EXECUTED", it.actor.issuer to it.outcome)
        Schritt(it.inventory?.transition ?: it.action, it.actor.principalId, it.objectRef.version)
    }

    private fun activate(state: TenantState = TenantState.ACTIVE) = work.execute(TransactionScope.Installation) { tx ->
        tenants.insert(tx, Tenant(tenant, state, 1, now))
    }

    private fun store(id: UUID, comparisonId: String?, until: Instant? = future, state: String = "ACTIVE",
        match: String? = matchMac,
    ) = work.execute(scope) { tx ->
        records.insert(tx, tenant, TABLE, Record(mapOf("exemption_id" to RecordValue.Uuid(id),
            "target_id" to TypedValue.Text("werk-ziel"), "account_mac" to TypedValue.Text(mac),
            "match_mac" to match?.let(TypedValue::Text), "match_comparison_id" to comparisonId?.let(TypedValue::Text),
            "key_id" to TypedValue.Text("probe-key"), "external_id" to TypedValue.Text("neutral-konto"),
            "justification" to TypedValue.Text("Werkstatt"), "until" to until?.let(RecordValue::DateTime),
            "state" to TypedValue.Text(state), "exempted_by" to originalJson,
            "causes" to TypedValue.Text(CauseSetCodec.write(original)), "version" to TypedValue.Integer(1))))
    }

    private fun set(tenantId: TenantId, id: UUID, until: Instant, comparison: String?) = MarkEntry(tenantId,
        MarkCategory.ACCOUNT_EXEMPTION, id.toString(), MarkOp.SET, CanonicalJson.write(mapOf("targetId" to "werk-ziel",
            "keyId" to "probe-key", "accountMac" to mac, "matchMac" to matchMac, "until" to until.toString()) +
            listOfNotNull(comparison?.let { "matchComparisonId" to it })), now)

    private fun saved(tenantId: TenantId, id: UUID): Record? = work.execute(TransactionScope.Tenant(tenantId)) { tx ->
        records.get(tx, tenantId, TABLE, listOf(RecordValue.Uuid(id)), LockMode.NONE)
    }

    private fun set(tenantId: TenantId, id: UUID, until: Instant) = MarkEntry(tenantId, MarkCategory.ACCOUNT_EXEMPTION,
        id.toString(), MarkOp.SET, CanonicalJson.write(mapOf("targetId" to "werk-ziel", "keyId" to "probe-key",
            "accountMac" to mac, "until" to until.toString())), now)

    private companion object {
        const val TABLE = "iam_account_exemption"
        const val BOOTSTRAP = "bootstrap"
        const val SCHEDULER = "exemption-scheduler"
        val UNKNOWN = Schritt("CAUSES_UNKNOWN", BOOTSTRAP, null)
        val ARCHIVED = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
    }
}
