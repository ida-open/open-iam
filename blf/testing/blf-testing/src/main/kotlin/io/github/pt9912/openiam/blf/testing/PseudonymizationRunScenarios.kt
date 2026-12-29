package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PseudonymizationRunKind
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPort
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: Läufe und Principals. Der Aufbau hält den
 * Worker der Pseudonymisierung während des Szenarios an (SPEC-241, SPEC-242); `PENDING` bleibt nach `resume` lesbar.
 */
interface PseudonymizationRunFixture : TenantStateFixture {
    /** Legt den Lauf [run] im Mandanten [tenantId] an, wie ihn der Worker in `blf-security` führt. */
    fun seed(tenantId: TenantId, run: PseudonymizationRunView)

    /** Ein Principal `(issuer, principalId)` des Mandanten mit den Berechtigungen [permissions] (SPEC-484 Nr. 3). */
    fun principal(
        tenantId: TenantId,
        principalId: String,
        permissions: Set<String>,
        issuer: String = "contract-issuer",
    ): SecurityContext

    /** Stellt die Initialisierung auf `READY` (wahr) oder davor (falsch); ein frischer Aufbau ist `READY`. */
    fun setReady(ready: Boolean)

    /** `COMMAND_ID_RETENTION` der Konfiguration (SPEC-444): Dauer der Aufzeichnung einer `commandId`. */
    val commandIdRetention: Duration

    /** Stellt die Uhr (Port `Clock`, SPEC-443 Nr. 7) um [by] vor. */
    fun advance(by: Duration)
}

/** Aufbau der Szenarien von `PseudonymizationRunPort`: der Driving Port und die Fixture dahinter. */
class PseudonymizationRunSubject(val port: PseudonymizationRunPort, val fixture: PseudonymizationRunFixture)

/**
 * Szenarien des Driving Ports `PseudonymizationRunPort` (SPEC-484 Nr. 3 bis Nr. 5) nach `PSEUDO-E2E-009` (SPEC-242),
 * soweit sie am Port sichtbar sind; `portId` [PORT_ID].
 */
object PseudonymizationRunScenarios {
    const val PORT_ID = "pseudonymization-run"
    private const val READ = "pseudonymization.run.read"
    private const val RESUME = "pseudonymization.run.resume"
    private const val MAX_LIMIT = 1000
    private const val DEFAULT_LIMIT = 100
    private const val FIRST_BYTE_SHIFT = 56
    private val started = Instant.parse("2030-01-01T00:00:00Z")
    private const val SEEN = "ohne den Lauf REKEY_VAULT über 501 Objekte, die Gruppen und das Ereignis MIGRATION"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PseudonymizationRunSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("PSEUDO-E2E-009.1", SEEN, ::listsRunsAscendingInPages),
        ContractCase("PSEUDO-E2E-009.2", SEEN, ::limitsThePage),
        ContractCase("PSEUDO-E2E-009.3", SEEN, ::checksThePermissionFirst),
        ContractCase("PSEUDO-E2E-009.4", SEEN, ::resumesAQuarantinedRun),
        ContractCase("PSEUDO-E2E-009.5", SEEN, ::repeatsResumeByCommandId),
        ContractCase("PSEUDO-E2E-009.6", SEEN, ::ordersByTheUnsignedBytes),
        ContractCase("PSEUDO-E2E-009.7", SEEN, ::refusesBeforeReady),
        ContractCase("PSEUDO-E2E-009.8", SEEN, ::checksTheFormOfTheCommandId),
        ContractCase("PSEUDO-E2E-009.9", SEEN, ::repeatsWithTheStateOfTheRepetition),
    ) + PseudonymizationRunRepetitionScenarios.cases(SEEN)

    internal fun run(number: Long, status: PseudonymizationRunStatus, seal: String? = "vk-$number") =
        PseudonymizationRunView(
            UUID(0L, number), PseudonymizationRunKind.REKEY_VAULT, "contract-type", "attr-$number", seal, status,
            10 * number, 501, started,
        )

    /** Das erste Byte einer Kennung als höchstes Byte des ersten Long. */
    private fun firstByte(value: Long) = value shl FIRST_BYTE_SHIFT

    /** Kennungen aufsteigend als vorzeichenlose Folge ihrer 16 Bytes; vorzeichenbehaftet ordnen sie anders. */
    private val ascendingIds = listOf(
        UUID(0L, 1L),
        UUID(0x1111L, firstByte(0x7f)),
        UUID(0x1111L, firstByte(0x80)),
        UUID(firstByte(0x7f), 0L),
        UUID(firstByte(0x80), 0L),
        UUID(firstByte(0xff), -1L),
    )

    private fun PseudonymizationRunSubject.reader(tenantId: TenantId = A) =
        fixture.principal(tenantId, "reader", setOf(READ))

    private fun PseudonymizationRunSubject.seed(tenantId: TenantId, vararg runs: PseudonymizationRunView) =
        runs.forEach { fixture.seed(tenantId, it) }

    private fun PseudonymizationRunSubject.pages(
        context: SecurityContext,
        limit: Int?,
    ): List<List<PseudonymizationRunView>> {
        val pages = ArrayList<List<PseudonymizationRunView>>()
        var cursor: String? = null
        do {
            val page = port.list(context, cursor, limit)
            pages += page.items
            cursor = page.nextCursor
            oracle(pages.size <= MAX_LIMIT) { "die Seiten von list enden nicht" }
        } while (cursor != null)
        return pages
    }

    /** `list` aufsteigend nach `runId`, Seiten mit `nextCursor` allein, solange ein weiterer folgt; `read` je Lauf. */
    private fun listsRunsAscendingInPages(subject: PseudonymizationRunSubject) = with(subject) {
        val runs = listOf(
            run(1, PseudonymizationRunStatus.COMPLETED), run(2, PseudonymizationRunStatus.RUNNING),
            run(3, PseudonymizationRunStatus.PENDING),
        )
        seed(A, runs[2], runs[0], runs[1])
        seed(B, run(4, PseudonymizationRunStatus.PENDING))
        val context = reader()
        oracle(pages(context, 2) == listOf(runs.take(2), runs.drop(2))) {
            "list mit limit 2 bildet nicht die Seiten [1, 2] und [3]"
        }
        oracle(pages(context, 3) == listOf(runs)) {
            "list mit limit gleich der Zahl der Läufe bildet nicht genau eine Seite"
        }
        oracle(pages(context, null) == listOf(runs)) { "list ohne limit nennt nicht alle Läufe von A" }
        runs.forEach { oracle(port.read(context, it.runId) == it) { "read von ${it.runId} weicht von list ab" } }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "read einer unbekannten runId") { port.read(context, UUID(0L, 77L)) }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "read der runId von B unter A") { port.read(context, UUID(0L, 4L)) }
    }

    /**
     * `list` ordnet aufsteigend nach `runId` als vorzeichenlose Folge der 16 Bytes (SPEC-484 Nr. 3): Kennungen mit
     * erstem Byte `0x00`, `0x7f`, `0x80`, `0xff` und mit gleichem ersten Long, aber gesetztem höchsten Bit des
     * zweiten, in anderer Reihenfolge eingefügt; jede Seitengröße führt jeden Lauf genau einmal in dieser Ordnung.
     */
    private fun ordersByTheUnsignedBytes(subject: PseudonymizationRunSubject) = with(subject) {
        fun runOf(id: UUID) = run(1, PseudonymizationRunStatus.PENDING).copy(runId = id, attributeId = "attr-$id")
        val ordered = ascendingIds.map(::runOf)
        listOf(4, 0, 5, 2, 1, 3).forEach { fixture.seed(A, ordered[it]) }
        fixture.seed(B, runOf(UUID(firstByte(0xff), 0L)))
        val context = reader()
        for (limit in listOf(1, 2, 3, ordered.size, null)) {
            val listed = pages(context, limit).flatten()
            oracle(listed.map { it.runId } == ordered.map { it.runId }) {
                "list mit limit $limit nennt ${listed.map { it.runId }}, erwartet ${ordered.map { it.runId }}"
            }
        }
        oracle(pages(context, 2).map { it.size } == listOf(2, 2, 2)) {
            "list mit limit 2 bildet nicht drei Seiten zu 2"
        }
        ordered.forEach { oracle(port.read(context, it.runId) == it) { "read von ${it.runId} weicht von list ab" } }
    }

    /** `limit` nach SPEC-288: 1 und 1000 gelten, 0 und 1001 sind `SCHEMA_VALIDATION_FAILED`. */
    private fun limitsThePage(subject: PseudonymizationRunSubject) = with(subject) {
        seed(A, run(1, PseudonymizationRunStatus.COMPLETED), run(2, PseudonymizationRunStatus.PENDING))
        val context = reader()
        oracle(pages(context, 1).map { it.size } == listOf(1, 1)) {
            "list mit limit 1 bildet nicht zwei Seiten zu einem Lauf"
        }
        oracle(pages(context, MAX_LIMIT).single().size == 2) { "list mit limit $MAX_LIMIT weist ab oder verkürzt" }
        for (limit in listOf(0, MAX_LIMIT + 1, -1)) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list mit limit $limit") { port.list(context, null, limit) }
        }
        (3L..DEFAULT_LIMIT + 1L).forEach { seed(A, run(it, PseudonymizationRunStatus.PENDING)) }
        oracle(pages(context, null).map { it.size } == listOf(DEFAULT_LIMIT, 1)) {
            "list ohne limit bildet nicht die Seiten zu 100 und 1 Lauf (Voreinstellung 100, SPEC-288)"
        }
    }

    /** Berechtigung vor Lauf vor Zustand: ohne Berechtigung `ACCESS_DENIED`, auch für einen unbekannten Lauf. */
    private fun checksThePermissionFirst(subject: PseudonymizationRunSubject) = with(subject) {
        seed(A, run(1, PseudonymizationRunStatus.QUARANTINED))
        val outsider = fixture.principal(A, "outsider", emptySet())
        val resumer = fixture.principal(A, "resumer", setOf(RESUME))
        expectCode(ErrorCode.ACCESS_DENIED, "list ohne Berechtigung") { port.list(outsider, null, null) }
        expectCode(ErrorCode.ACCESS_DENIED, "read ohne Berechtigung") { port.read(outsider, UUID(0L, 1L)) }
        expectCode(ErrorCode.ACCESS_DENIED, "read mit der Berechtigung zum Fortsetzen") {
            port.read(resumer, UUID(0L, 1L))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "resume ohne Berechtigung") { port.resume(outsider, UUID(0L, 1L), "cmd-1") }
        expectCode(ErrorCode.ACCESS_DENIED, "resume eines unbekannten Laufs ohne Berechtigung") {
            port.resume(outsider, UUID(0L, 77L), "cmd-2")
        }
        expectCode(ErrorCode.ACCESS_DENIED, "resume mit der Berechtigung zum Lesen") {
            port.resume(reader(), UUID(0L, 1L), "cmd-3")
        }
        oracle(port.read(reader(), UUID(0L, 1L)).status == PseudonymizationRunStatus.QUARANTINED) {
            "ein abgewiesenes resume ändert den Lauf"
        }
    }

    /** `resume` setzt `QUARANTINED` auf `PENDING` und bewahrt `processed`, `total` und `unreadable`. */
    private fun resumesAQuarantinedRun(subject: PseudonymizationRunSubject) = with(subject) {
        val quarantined = run(1, PseudonymizationRunStatus.QUARANTINED).copy(unreadable = 2)
        seed(
            A, quarantined, run(2, PseudonymizationRunStatus.RUNNING), run(3, PseudonymizationRunStatus.COMPLETED),
            run(4, PseudonymizationRunStatus.PENDING),
        )
        val resumer = fixture.principal(A, "resumer", setOf(RESUME, READ))
        port.resume(resumer, quarantined.runId, "cmd-1")
        val after = port.read(resumer, quarantined.runId)
        oracle(after == quarantined.copy(status = PseudonymizationRunStatus.PENDING)) {
            "der fortgesetzte Lauf ist nicht der Lauf mit Zustand PENDING und unverändertem Fortschritt: $after"
        }
        expectCode(ErrorCode.PSEUDONYMIZATION_RUN_STATE_INVALID, "resume eines Laufs in PENDING") {
            port.resume(resumer, quarantined.runId, "cmd-2")
        }
        for (number in listOf(2L, 3L, 4L)) {
            expectCode(ErrorCode.PSEUDONYMIZATION_RUN_STATE_INVALID, "resume des Laufs $number") {
                port.resume(resumer, UUID(0L, number), "cmd-$number")
            }
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "resume eines unbekannten Laufs") {
            port.resume(resumer, UUID(0L, 77L), "cmd-9")
        }
        fixture.seed(B, run(5, PseudonymizationRunStatus.QUARANTINED))
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "resume der runId von B unter A") {
            port.resume(resumer, UUID(0L, 5L), "cmd-10")
        }
    }

    /** Dieselbe `commandId` mit gleichem Inhalt liefert das Ergebnis, mit anderem `COMMAND_ID_CONFLICT` (SPEC-443). */
    private fun repeatsResumeByCommandId(subject: PseudonymizationRunSubject) = with(subject) {
        seed(A, run(1, PseudonymizationRunStatus.QUARANTINED), run(2, PseudonymizationRunStatus.QUARANTINED))
        val resumer = fixture.principal(A, "resumer", setOf(RESUME, READ))
        port.resume(resumer, UUID(0L, 1L), "same.id")
        port.resume(resumer, UUID(0L, 1L), "same.id")
        oracle(port.read(resumer, UUID(0L, 1L)).status == PseudonymizationRunStatus.PENDING) {
            "die Wiederholung von resume ändert den Lauf"
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "resume mit derselben commandId für einen anderen Lauf") {
            port.resume(resumer, UUID(0L, 2L), "same.id")
        }
        oracle(port.read(resumer, UUID(0L, 2L)).status == PseudonymizationRunStatus.QUARANTINED) {
            "resume mit COMMAND_ID_CONFLICT ändert den Lauf"
        }
    }

    /**
     * Vor `READY` ist jede Operation `NOT_INITIALIZED`, als erste Prüfung: für jeden Aufrufer (berechtigt, ohne
     * Berechtigung, ohne Mandanten, aus einem anderen Mandanten), für einen unbekannten Lauf, mit `limit` 0 und mit
     * leerer `commandId` (SPEC-428 Nr. 2 a)); die Aufrufe ändern nichts, nach `READY` wirkt `resume`.
     */
    private fun refusesBeforeReady(subject: PseudonymizationRunSubject) = with(subject) {
        seed(A, run(1, PseudonymizationRunStatus.QUARANTINED))
        val resumer = fixture.principal(A, "resumer", setOf(RESUME, READ))
        val callers = mapOf(
            "berechtigt" to resumer,
            "ohne Berechtigung" to fixture.principal(A, "outsider", emptySet()),
            "ohne Mandanten" to resumer.copy(tenantId = null),
            "aus Mandant B" to fixture.principal(B, "resumer", setOf(RESUME, READ)),
        )
        fixture.setReady(false)
        for ((who, context) in callers) {
            expectCode(ErrorCode.NOT_INITIALIZED, "list, $who") { port.list(context, null, null) }
            expectCode(ErrorCode.NOT_INITIALIZED, "list mit limit 0, $who") { port.list(context, null, 0) }
            expectCode(ErrorCode.NOT_INITIALIZED, "read, $who") { port.read(context, UUID(0L, 1L)) }
            expectCode(ErrorCode.NOT_INITIALIZED, "read eines unbekannten Laufs, $who") {
                port.read(context, UUID(0L, 77L))
            }
            expectCode(ErrorCode.NOT_INITIALIZED, "resume, $who") { port.resume(context, UUID(0L, 1L), "ni-1") }
            expectCode(ErrorCode.NOT_INITIALIZED, "resume eines unbekannten Laufs, $who") {
                port.resume(context, UUID(0L, 77L), "ni-2")
            }
            expectCode(ErrorCode.NOT_INITIALIZED, "resume mit leerer commandId, $who") {
                port.resume(context, UUID(0L, 1L), "")
            }
        }
        fixture.setReady(true)
        oracle(port.read(resumer, UUID(0L, 1L)).status == PseudonymizationRunStatus.QUARANTINED) {
            "ein Aufruf vor READY ändert den Lauf"
        }
        port.resume(resumer, UUID(0L, 1L), "ni-1")
        oracle(port.read(resumer, UUID(0L, 1L)).status == PseudonymizationRunStatus.PENDING) {
            "resume nach READY wirkt nicht"
        }
    }

    /**
     * `commandId` hat 1 bis 128 Zeichen aus `[A-Za-z0-9_.:-]`, sonst `SCHEMA_VALIDATION_FAILED` ohne Wirkung (SPEC-443
     * Nr. 1): an `resume` gelingt jede Kennung auf den Rändern der Länge und jeder Zeichenart, jede Kennung daneben
     * wird abgewiesen. Die Doppelverstöße zeigen die Reihenfolge Mandantenkontext, Form, Erlaubnis (SPEC-484 Nr. 8).
     */
    private fun checksTheFormOfTheCommandId(subject: PseudonymizationRunSubject) = with(subject) {
        val untouched = run(1, PseudonymizationRunStatus.QUARANTINED)
        seed(A, untouched)
        val resumable = CommandIdForm.valid.indices.map { run(it + 2L, PseudonymizationRunStatus.QUARANTINED) }
        seed(A, *resumable.toTypedArray())
        val resumer = fixture.principal(A, "resumer", setOf(RESUME, READ))
        val reader = reader()
        CommandIdForm.checkBeforePermission(
            "resume",
            { port.resume(resumer, untouched.runId, it) },
            { port.resume(reader, untouched.runId, it) },
        )
        checkContextBeforeCommandId(resumer.copy(tenantId = null), untouched.runId)
        var next = 0
        CommandIdForm.check(
            "resume",
            accept = { port.resume(resumer, resumable[next++].runId, it) },
            refuse = { port.resume(resumer, untouched.runId, it) },
        )
        oracle(port.read(resumer, untouched.runId).status == PseudonymizationRunStatus.QUARANTINED) {
            "resume mit einer commandId falscher Form ändert den Lauf"
        }
        oracle(resumable.all { port.read(resumer, it.runId).status == PseudonymizationRunStatus.PENDING }) {
            "resume mit gültiger commandId gelingt nicht"
        }
    }

    private fun PseudonymizationRunSubject.checkContextBeforeCommandId(
        context: SecurityContext,
        runId: UUID,
    ) {
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "resume ohne Mandanten bei gültiger Kennung") {
            port.resume(context, runId, "valid-no-tenant")
        }
        expectCode(ErrorCode.TENANT_CONTEXT_MISSING, "resume ohne Mandanten bei ungültiger Kennung") {
            port.resume(context, runId, "invalid no tenant")
        }
    }

    /**
     * Die Wiederholung einer `commandId` von `resume` (SPEC-443 Nr. 2, 4, 5): die Berechtigung der Wiederholung gilt
     * mit ihrem Stand, nach dem Vergleich des Inhalts; ein anderer Principal, Aussteller oder Mandant ist unabhängig
     * und bekommt nicht das Ergebnis des ersten; ein Fehler zeichnet nichts auf.
     */
    private fun repeatsWithTheStateOfTheRepetition(subject: PseudonymizationRunSubject) = with(subject) {
        seed(A, *(1L..6L).map { run(it, PseudonymizationRunStatus.QUARANTINED) }.toTypedArray())
        seed(B, run(7, PseudonymizationRunStatus.QUARANTINED))
        val resumer = fixture.principal(A, "resumer", setOf(RESUME, READ))
        port.resume(resumer, UUID(0L, 1L), "rep.id")
        val lost = fixture.principal(A, "resumer", setOf(READ))
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von resume ohne Berechtigung") {
            port.resume(lost, UUID(0L, 1L), "rep.id")
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "Wiederholung von resume mit anderem Inhalt ohne Berechtigung") {
            port.resume(lost, UUID(0L, 2L), "rep.id")
        }
        port.resume(resumer, UUID(0L, 1L), "rep.id")
        val independent = listOf(
            "ein anderer Principal" to fixture.principal(A, "other", setOf(RESUME, READ)),
            "ein anderer Aussteller" to fixture.principal(A, "resumer", setOf(RESUME, READ), "other-issuer"),
        )
        for ((who, context) in independent) {
            expectCode(ErrorCode.PSEUDONYMIZATION_RUN_STATE_INVALID, "resume mit derselben commandId durch $who") {
                port.resume(context, UUID(0L, 1L), "rep.id")
            }
        }
        port.resume(fixture.principal(B, "resumer", setOf(RESUME, READ)), UUID(0L, 7L), "rep.id")
        val readerInB = fixture.principal(B, "resumer", setOf(READ))
        oracle(port.read(readerInB, UUID(0L, 7L)).status == PseudonymizationRunStatus.PENDING) {
            "dieselbe commandId in einem anderen Mandanten ist nicht unabhängig"
        }
        expectCode(ErrorCode.ACCESS_DENIED, "resume ohne Berechtigung") {
            port.resume(fixture.principal(A, "late", setOf(READ)), UUID(0L, 3L), "late.id")
        }
        port.resume(fixture.principal(A, "late", setOf(RESUME, READ)), UUID(0L, 4L), "late.id")
        oracle(port.read(resumer, UUID(0L, 4L)).status == PseudonymizationRunStatus.PENDING) {
            "die commandId eines abgewiesenen resume ist für den Principal mit Berechtigung nicht verwendbar"
        }
        oracle(port.read(resumer, UUID(0L, 2L)).status == PseudonymizationRunStatus.QUARANTINED) {
            "eine abgewiesene Wiederholung ändert einen Lauf"
        }
    }
}
