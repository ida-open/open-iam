package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ArchivePage
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.DeletionLogArchive
import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Instant
import java.util.UUID

/** Fehlerinjektion des Aufrufers für eine Ablage (SPEC-087): Schreiben scheitert, Lesen scheitert. */
interface ArchiveFaults {
    /** Ab dem Aufruf scheitert jedes `append` ohne Wirkung, solange [failing] wahr ist. */
    fun failWrites(failing: Boolean)

    /** Macht die Ablage lesbar oder nicht. */
    fun setReadable(readable: Boolean)
}

/** Aufbau der Fälle von `DeletionLogArchive`: der Port und die Fehlerinjektion. */
class DeletionLogSubject(val archive: DeletionLogArchive, val faults: ArchiveFaults) :
    ContractEnvironment by environmentOf(faults)

/** Aufbau der Fälle von `DurableMarkArchive`: der Port und die Fehlerinjektion. */
class MarkArchiveSubject(val archive: DurableMarkArchive, val faults: ArchiveFaults) :
    ContractEnvironment by environmentOf(faults)

private const val MAX_PAGES = 1000
private const val FIRST_BYTE_SHIFT = 56

/** Liest mit [read] Seite um Seite, bis `nextCursor` fehlt, und liefert die Einträge und die Zahl der Seiten. */
internal fun <E> readAllPages(limit: Int, read: (String?) -> ArchivePage<E>): Pair<List<E>, Int> {
    val entries = ArrayList<E>()
    var cursor: String? = null
    var pages = 0
    do {
        val page = read(cursor)
        oracle(page.entries.size <= limit) { "eine Seite trägt ${page.entries.size} Einträge, limit war $limit" }
        entries += page.entries
        cursor = page.nextCursor
        pages++
        oracle(pages <= MAX_PAGES) { "die Seiten enden nicht" }
    } while (cursor != null)
    return entries to pages
}

/** Fälle des Ports `DeletionLogArchive` (`portId` [PORT_ID]) nach SPEC-500 (`DLA-CT`), SPEC-411 Nr. 5, SPEC-304. */
object DeletionLogContract {
    const val PORT_ID = "deletion-log-archive"
    private val epoch = Instant.parse("2030-01-01T00:00:00Z")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> DeletionLogSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("DLA-CT-01", ::listsEachEntryOnce),
        ContractCase("DLA-CT-02", ::failsWithoutShortening),
        ContractCase("ISO-01", ::listsStayInTheTenant),
        ContractCase("ISO-04", ::keysArePerTenant).partial("die Idempotenz statt UNIQUENESS_VIOLATED (SPEC-411 Nr. 5)"),
        ContractCase("ISO-06", ::entriesOfOneTenantAreNotFindableInTheOther),
    )

    private fun at(second: Long): Instant = epoch.plusSeconds(second)

    private fun entry(tenantId: TenantId, objectNumber: Long?, second: Long) =
        DeletionEntry(tenantId, objectNumber?.let { contractId(it) }, at(second))

    private fun DeletionLogSubject.list(tenantId: TenantId, since: Instant, limit: Int) =
        readAllPages(limit) { cursor -> archive.list(tenantId, since, cursor, limit) }

    /**
     * Derselbe Eintrag zweimal; mehrere Seiten; `since`: je Eintrag genau einmal, allein ab `since`, allein des
     * Mandanten.
     */
    private fun listsEachEntryOnce(subject: DeletionLogSubject) = with(subject) {
        val e1 = entry(A, 1, 0)
        val e2 = entry(A, 2, 1)
        val e3 = entry(A, 3, 2)
        val tenantEntry = entry(A, null, 3)
        val e5 = entry(A, 5, 3)
        val e7 = entry(A, 7, 4)
        val e6 = entry(A, 6, 4)
        val high = DeletionEntry(A, UUID(Long.MIN_VALUE, 1), at(4))
        val lowBitsClear = DeletionEntry(A, UUID(1L, 0x7fL shl FIRST_BYTE_SHIFT), at(4))
        val lowBitsSet = DeletionEntry(A, UUID(1L, Long.MIN_VALUE), at(4))
        val duplicates = listOf(e2, e2, e3.copy(deletedAt = at(30)), entry(B, 2, 1))
        (listOf(e7, high, lowBitsSet, e5, e3, e1, tenantEntry, lowBitsClear, e6) + duplicates).forEach(archive::append)
        val expected = listOf(e1, e2, e3, tenantEntry, e5, e6, e7, lowBitsClear, lowBitsSet, high)
        val (all, pages) = list(A, epoch, 2)
        oracle(all == expected) { "list nennt $all, erwartet $expected" }
        oracle(pages == expected.size / 2) {
            "list bildet bei limit 2 über ${expected.size} Einträge $pages Seiten, erwartet ${expected.size / 2}"
        }
        oracle(list(A, epoch, expected.size) == expected to 1) {
            "list mit limit gleich der Zahl der Einträge bildet nicht genau eine Seite"
        }
        oracle(list(A, epoch, 1) == expected to expected.size) {
            "der Cursor hält die Ordnung bei Einzelseiten nicht"
        }
        oracle(list(A, e3.deletedAt, 10).first == expected.drop(2)) {
            "list ab dem Zeitpunkt von e3 nennt nicht e3 und danach"
        }
        oracle(list(A, at(5), 10) == emptyList<DeletionEntry>() to 1) {
            "list ab nach dem letzten Eintrag ist nicht leer"
        }
    }

    /** Fehler beim Schreiben; Ablage nicht lesbar: `append` ohne Erfolg, eine Ausnahme, nie eine verkürzte Liste. */
    private fun failsWithoutShortening(subject: DeletionLogSubject) = with(subject) {
        archive.append(entry(A, 1, 0))
        val rejected = entry(A, 2, 1)
        duringOutage({ faults.failWrites(!it) }) {
            expectOutageFailure("append bei Fehler beim Schreiben") { archive.append(rejected) }
        }
        oracle(list(A, epoch, 10).first == listOf(entry(A, 1, 0))) {
            "der gescheiterte append hinterlässt einen Eintrag"
        }
        duringOutage(faults::setReadable) {
            expectOutageFailure("list bei nicht lesbarer Ablage") { archive.list(A, epoch, null, 10) }
        }
    }

    /** Einträge nur in B und mit derselben Kennung in A und B: unter A nur A; keine Anzahl und kein Cursor verrät B. */
    private fun listsStayInTheTenant(subject: DeletionLogSubject) = with(subject) {
        val inA = entry(A, 1, 0)
        listOf(entry(B, 1, 0), entry(B, 2, 1), entry(B, 3, 2), inA).forEach(archive::append)
        val page = archive.list(A, epoch, null, 1)
        oracle(page.entries == listOf(inA)) { "list unter A nennt ${page.entries}" }
        oracle(page.nextCursor == null) { "list unter A nennt einen Cursor, obwohl A keinen weiteren Eintrag trägt" }
        oracle(list(B, epoch, 10).first.size == 3) { "list unter B verliert Einträge durch die von A" }
    }

    /** Derselbe Schlüssel in A und B: je Mandant einmal; das zweite Mal in A ist ohne Wirkung, der erste bleibt. */
    private fun keysArePerTenant(subject: DeletionLogSubject) = with(subject) {
        val inA = entry(A, 1, 0)
        val inB = entry(B, 1, 5)
        archive.append(inA)
        archive.append(inB)
        archive.append(entry(A, 1, 9))
        oracle(list(A, epoch, 10).first == listOf(inA)) { "der zuerst geschriebene Eintrag von A bleibt nicht" }
        oracle(list(B, epoch, 10).first == listOf(inB)) { "der Eintrag von B ändert sich" }
    }

    /** Einträge von A sind unter B nicht auffindbar. */
    private fun entriesOfOneTenantAreNotFindableInTheOther(subject: DeletionLogSubject) = with(subject) {
        (1L..3L).forEach { archive.append(entry(A, it, it)) }
        oracle(list(B, epoch, 10) == emptyList<DeletionEntry>() to 1) { "list unter B nennt Einträge von A" }
        archive.append(entry(B, 9, 0))
        oracle(list(B, epoch, 10).first == listOf(entry(B, 9, 0))) {
            "list unter B nennt außer dem eigenen Eintrag weitere"
        }
    }
}

/** Fälle des Ports `DurableMarkArchive` (`portId` [PORT_ID]) nach SPEC-500 (`DMA-CT`), SPEC-411 Nr. 5 und Nr. 6. */
object MarkArchiveContract {
    const val PORT_ID = "durable-mark-archive"
    private val epoch = Instant.parse("2030-01-01T00:00:00Z")
    private val block = MarkCategory.SOURCE_BLOCK

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> MarkArchiveSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("DMA-CT-01", ::listsEachMarkOnceClearBeforeSet),
        ContractCase("DMA-CT-02", ::purgeRemovesOneTenant),
        ContractCase("DMA-CT-03", ::failsWithoutShortening),
        ContractCase("ISO-01", ::listsStayInTheTenant),
        ContractCase("ISO-03", ::purgeOfAnEmptyTenantLeavesTheOther),
        ContractCase("ISO-04", ::keysArePerTenant).partial("die Idempotenz statt UNIQUENESS_VIOLATED (SPEC-411 Nr. 5)"),
    )

    private fun mark(
        tenantId: TenantId,
        markId: String,
        op: MarkOp,
        payload: String? = null,
        category: MarkCategory = block,
        second: Long = 0,
    ) = MarkEntry(tenantId, category, markId, op, payload, epoch.plusSeconds(second))

    private fun MarkArchiveSubject.list(tenantId: TenantId, category: MarkCategory, limit: Int) =
        readAllPages(limit) { cursor -> archive.list(tenantId, category, cursor, limit) }

    /**
     * Derselbe Vermerk zweimal; `SET` und `CLEAR` einer `markId` über mehrere Seiten: je Vermerk einmal, `CLEAR` vor
     * `SET`.
     */
    private fun listsEachMarkOnceClearBeforeSet(subject: MarkArchiveSubject) = with(subject) {
        val m2 = mark(A, "m2", MarkOp.SET, "{\"a\":1}")
        listOf(
            mark(A, "m1", MarkOp.SET, "{\"a\":1}"), mark(A, "m5", MarkOp.SET), mark(A, "m1", MarkOp.CLEAR), m2,
            m2, m2.copy(recordedAt = epoch.plusSeconds(60)), mark(A, "m4", MarkOp.CLEAR), mark(A, "m3", MarkOp.SET),
            mark(A, "m6", MarkOp.SET, "{\"p\":\"a\"}"), mark(A, "m6", MarkOp.SET, "{\"p\":\"b\"}"),
            mark(A, "m9", MarkOp.SET, category = MarkCategory.SOURCE_HOLDBACK), mark(B, "m1", MarkOp.SET),
        ).forEach(archive::append)
        val (all, pages) = list(A, block, 2)
        val order = all.map { it.markId to it.op }
        val expected = listOf(
            "m1" to MarkOp.CLEAR, "m1" to MarkOp.SET, "m2" to MarkOp.SET, "m3" to MarkOp.SET, "m4" to MarkOp.CLEAR,
            "m5" to MarkOp.SET, "m6" to MarkOp.SET, "m6" to MarkOp.SET,
        )
        oracle(order == expected) { "list nennt $order, erwartet $expected" }
        oracle(pages == 4) { "list bildet bei limit 2 über 8 Einträge $pages Seiten, erwartet 4" }
        oracle(all.single { it.markId == "m2" } == m2) { "der zuerst geschriebene Vermerk m2 bleibt nicht" }
        oracle(all.filter { it.markId == "m6" }.map { it.payload }.toSet() == setOf("{\"p\":\"a\"}", "{\"p\":\"b\"}")) {
            "zwei Vermerke mit verschiedener Nutzlast sind nicht beide gelistet"
        }
        oracle(all.none { it.tenantId != A || it.category != block }) {
            "list nennt einen fremden Mandanten oder eine Kategorie"
        }
        verifyPortableOrder()
    }

    /** SPEC-411 Nr. 5: dieselbe UTF-8-Ordnung vom ersten Abruf bis zum letzten Cursor. */
    private fun MarkArchiveSubject.verifyPortableOrder() {
        val category = MarkCategory.ACCOUNT_EXEMPTION
        val decomposed = mark(A, "e\u0301", MarkOp.CLEAR, category = category)
        val composed = mark(A, "\u00e9", MarkOp.CLEAR, category = category)
        val bmp = "\ue000"
        val clear = mark(A, bmp, MarkOp.CLEAR, category = category)
        val setA = mark(A, bmp, MarkOp.SET, "{\"p\":\"a\"}", category)
        val setB = mark(A, bmp, MarkOp.SET, "{\"p\":\"b\"}", category)
        val supplementary = mark(A, "\ud800\udc00", MarkOp.CLEAR, category = category)
        listOf(supplementary, setA, setB, clear, composed, decomposed).forEach(archive::append)
        // SHA-256 beginnt für die Nutzlast von setB mit 42 und für die von setA mit 96.
        val expected = listOf(decomposed, composed, clear, setB, setA, supplementary)
        oracle(list(A, category, expected.size) == expected to 1) { "die Text- oder Digestordnung weicht ab" }
        oracle(list(A, category, 1) == expected to expected.size) { "der Cursor ändert die Text- oder Digestordnung" }
    }

    /** `purge` zweimal: die Vermerke des Mandanten fehlen in jeder Kategorie, die anderer bleiben. */
    private fun purgeRemovesOneTenant(subject: MarkArchiveSubject) = with(subject) {
        val inB = mark(B, "m1", MarkOp.SET)
        listOf(
            mark(A, "m1", MarkOp.SET), mark(A, "m2", MarkOp.CLEAR, category = MarkCategory.ACCOUNT_EXEMPTION), inB,
        ).forEach(archive::append)
        repeat(2) { archive.purge(A) }
        MarkCategory.entries.forEach { category ->
            oracle(list(A, category, 10).first.isEmpty()) { "purge lässt Vermerke von A der Kategorie $category" }
        }
        oracle(list(B, block, 10).first == listOf(inB)) { "purge von A ändert die Vermerke von B" }
    }

    /** Fehler beim Schreiben; Ablage nicht lesbar: `append` ohne Erfolg, eine Ausnahme, nie eine verkürzte Liste. */
    private fun failsWithoutShortening(subject: MarkArchiveSubject) = with(subject) {
        archive.append(mark(A, "m1", MarkOp.SET))
        val rejected = mark(A, "m2", MarkOp.SET)
        duringOutage({ faults.failWrites(!it) }) {
            expectOutageFailure("append bei Fehler beim Schreiben") { archive.append(rejected) }
        }
        oracle(list(A, block, 10).first == listOf(mark(A, "m1", MarkOp.SET))) {
            "der gescheiterte append hinterlässt einen Vermerk"
        }
        duringOutage(faults::setReadable) {
            expectOutageFailure("list bei nicht lesbarer Ablage") { archive.list(A, block, null, 10) }
        }
    }

    /** Vermerke nur in B und mit derselben Kennung in A und B: unter A nur A; keine Anzahl und kein Cursor verrät B. */
    private fun listsStayInTheTenant(subject: MarkArchiveSubject) = with(subject) {
        val inA = mark(A, "m1", MarkOp.SET)
        val inB = listOf("m1", "m2", "m3").map { mark(B, it, MarkOp.SET) }
        (inB + inA).forEach(archive::append)
        val page = archive.list(A, block, null, 1)
        oracle(page.entries == listOf(inA)) { "list unter A nennt ${page.entries}" }
        oracle(page.nextCursor == null) { "list unter A nennt einen Cursor, obwohl A keinen weiteren Vermerk trägt" }
        oracle(list(B, block, 10).first.size == 3) { "list unter B verliert Vermerke durch die von A" }
    }

    /** `purge` unter A, obwohl nur B Vermerke trägt: wie nicht vorhanden, B unverändert. */
    private fun purgeOfAnEmptyTenantLeavesTheOther(subject: MarkArchiveSubject) = with(subject) {
        val inB = listOf(mark(B, "m1", MarkOp.SET), mark(B, "m1", MarkOp.CLEAR))
        inB.forEach(archive::append)
        archive.purge(A)
        oracle(list(B, block, 10).first.toSet() == inB.toSet()) { "purge eines Mandanten ohne Vermerke ändert B" }
    }

    /** Derselbe Vermerk in A und B: je Mandant einmal; das zweite Mal in A ist ohne Wirkung, der erste bleibt. */
    private fun keysArePerTenant(subject: MarkArchiveSubject) = with(subject) {
        val inA = mark(A, "m1", MarkOp.SET, "{\"a\":1}", second = 0)
        val inB = mark(B, "m1", MarkOp.SET, "{\"a\":1}", second = 5)
        archive.append(inA)
        archive.append(inB)
        archive.append(inA.copy(recordedAt = epoch.plusSeconds(9)))
        oracle(list(A, block, 10).first == listOf(inA)) { "der zuerst geschriebene Vermerk von A bleibt nicht" }
        oracle(list(B, block, 10).first == listOf(inB)) { "der Vermerk von B ändert sich" }
    }
}
