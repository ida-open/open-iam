package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Modifier
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Typen des Ports der führenden Quellen: geschlossene Mengen und die Felder jeder Sicht.
 */
class SourcePortTypesTest {
    private val at = Instant.parse("2026-12-11T08:00:00Z")
    private val actor = ActorRecord("https://idp.example", "p1")
    private fun id(n: Long) = UUID(0, n)

    /**
     * Die Felder von [view] außer [open] heißen wie [expected] und tragen je den Wert, den der Aufbau ihnen gab; über die
     * Felder in [open] sagt die Spezifikation nichts, der Fall prüft sie nicht.
     */
    private fun assertFields(view: Any, expected: Map<String, Any?>, open: Set<String> = emptySet()) {
        val fields = view.javaClass.declaredFields
            .filterNot { Modifier.isStatic(it.modifiers) || it.isSynthetic || it.name in open }
        assertEquals(expected.keys, fields.map { it.name }.toSet(), view.javaClass.simpleName)
        fields.forEach { field ->
            field.isAccessible = true
            assertEquals(expected.getValue(field.name), field.get(view), "${view.javaClass.simpleName}.${field.name}")
        }
    }

    /** Die Namen der Konstanten als Menge; für die Mengen gilt keine Ordnung. */
    private inline fun <reified E : Enum<E>> names() = enumValues<E>().map { it.name }.toSet()

    /**
     * Die Zustände, Arten und Gründe als geschlossene Mengen.
     *
     * @spec SPEC-356 Nr. 1
     * @spec SPEC-359 Nr. 1
     * @spec SPEC-362 Nr. 1
     */
    @Test
    fun `Zustaende, Arten und Gruende sind die Mengen der Spezifikation`() {
        assertEquals(setOf("ACTIVE", "REMOVED"), names<SourceState>())
        assertEquals(setOf("PENDING", "APPROVED", "REJECTED", "WITHDRAWN", "LAPSED"), names<SourceChangeState>())
        assertEquals(setOf("REPORT", "LEAVE"), names<SourceDisappearance>())
        assertEquals(setOf("UNIT_ID", "NAME"), names<SourceUnitBy>())
        assertEquals(setOf("REQUESTED", "SCHEDULED", "PROBE"), names<SourceRunKind>())
        assertEquals(
            setOf("RUNNING", "HELD", "APPLYING", "APPLIED", "PROBED", "FAILED", "EXPIRED", "SUPERSEDED"),
            names<SourceRunState>(),
        )
        assertEquals(setOf("HOLD_PERIOD", "DATA_DELETED", "SOURCE_REMOVED", "RESTORE"), names<SourceEndReason>())
        assertEquals(setOf("UNLINKED", "DELETED"), names<SourceBlockKind>())
    }

    /**
     * Gründe des Anhaltens, Ergebnisse, Abweisungsgründe und Kennzeichen.
     *
     * @spec SPEC-360 Nr. 4
     * @spec SPEC-359 Nr. 6
     * @spec SPEC-359 Nr. 10 a)
     */
    @Test
    fun `die Mengen des Berichts sind geschlossen und vollstaendig`() {
        assertEquals(setOf("FIRST_RUN", "EMPTY_SOURCE", "LOSS_THRESHOLD", "CHANGE_THRESHOLD"), names<SourceHoldReasonCode>())
        assertEquals(
            setOf("CREATED", "CHANGED", "UNCHANGED", "REJECTED", "MISSING", "EXITED", "EXIT_PENDING"),
            names<SourceReportResult>(),
        )
        assertEquals(
            setOf(
                "INVALID", "CORRELATION_MISSING", "DUPLICATE", "AMBIGUOUS", "BLOCKED", "IDENTITY_KIND", "OTHER_SOURCE",
                "UNIT_REFERENCE", "MANAGER_REFERENCE", "CONFLICT",
            ),
            names<SourceRejectReason>(),
        )
        assertEquals(
            setOf("LINKED", "HELD_BACK", "DATE_NOT_APPLIED", "STILL_DELIVERED", "EXIT_APPLIED"),
            names<SourceReportFlag>(),
        )
    }

    /**
     * `counts` führt die 22 Namen der drei Mengen; sie sind paarweise verschieden.
     *
     * @spec SPEC-359 Nr. 10 b)
     */
    @Test
    fun `die 22 Namen von counts sind paarweise verschieden`() {
        val sets = listOf(names<SourceReportResult>(), names<SourceRejectReason>(), names<SourceReportFlag>())
        assertEquals(22, sets.sumOf { it.size })
        assertEquals(22, sets.flatten().toSet().size)
    }

    /**
     * `SourceView { sourceId, state, effectiveVersion?, version }`, `Source` ohne `tenantId`.
     *
     * @spec SPEC-366 Nr. 10
     */
    @Test
    fun `SourceView traegt die Felder der Quelle ohne tenantId`() {
        assertFields(
            SourceView(id(1), SourceState.ACTIVE, 3, 4),
            mapOf("sourceId" to id(1), "state" to SourceState.ACTIVE, "effectiveVersion" to 3L, "version" to 4L),
        )
        assertFields(
            SourceView(id(1), SourceState.REMOVED, null, 1),
            mapOf("sourceId" to id(1), "state" to SourceState.REMOVED, "effectiveVersion" to null, "version" to 1L),
        )
    }

    /**
     * `content` hat die Felder der Konfiguration ohne `configVersion`,
     * `authors`, `changedBy` und `checkedMatchAttributes`; ein nicht genanntes Feld fehlt und gilt als Voreinstellung.
     *
     * @spec SPEC-366 Nr. 10 a)
     * @spec SPEC-356 Nr. 1 b)
     */
    @Test
    fun `SourceConfigurationContent traegt die Felder von content, nicht genannte fehlen`() {
        val columns = listOf(SourceColumn("PERNR", "employee_number", true), SourceColumn("MAIL", "email", false))
        val full = SourceConfigurationContent(
            "csv-hr", columns, "employee_number", "ENTRY", "EXIT", SourceUnitMapping("ORG", SourceUnitBy.NAME),
            SourceManagerMapping("MGR", "employee_number"), SourceDisappearance.LEAVE, 10, 20, 5, 24, 72,
            SourceSchedule(6, at),
        )
        val expected = mapOf(
            "bindingId" to "csv-hr", "columns" to columns, "correlationAttributeId" to "employee_number",
            "entryDateColumn" to "ENTRY", "exitDateColumn" to "EXIT", "unit" to SourceUnitMapping("ORG", SourceUnitBy.NAME),
            "manager" to SourceManagerMapping("MGR", "employee_number"), "onDisappearance" to SourceDisappearance.LEAVE,
            "lossPercent" to 10, "changePercent" to 20, "minimumCount" to 5, "windowHours" to 24, "holdPeriodHours" to 72,
            "schedule" to SourceSchedule(6, at),
        )
        assertFields(full, expected, OPEN_CONTENT)
        val minimal = SourceConfigurationContent("csv-hr", columns, "employee_number")
        assertFields(minimal, expected.mapValues { (key, value) -> value.takeIf { key in REQUIRED_CONTENT } }, OPEN_CONTENT)

        assertFields(columns.first(), mapOf("column" to "PERNR", "attributeId" to "employee_number", "led" to true))
        assertFields(SourceUnitMapping("ORG", SourceUnitBy.UNIT_ID), mapOf("column" to "ORG", "by" to SourceUnitBy.UNIT_ID))
        assertFields(SourceManagerMapping("MGR", "a"), mapOf("column" to "MGR", "attributeId" to "a"))
        assertFields(SourceSchedule(168, at), mapOf("everyHours" to 168, "startAt" to at))
    }

    /**
     * `SourceChangeView` ist `SourceChange` ohne `tenantId`.
     *
     * @spec SPEC-366 Nr. 10
     * @spec SPEC-356 Nr. 1
     */
    @Test
    fun `SourceChangeView traegt die Felder des Vorschlags ohne tenantId`() {
        val content = SourceConfigurationContent("csv-hr", emptyList(), "employee_number")
        val decider = ActorRecord("https://idp.example", "p2", id(7))
        assertFields(
            SourceChangeView(id(2), id(1), content, "sha256:x", actor, SourceChangeState.APPROVED, decider, 2),
            mapOf(
                "changeId" to id(2), "sourceId" to id(1), "content" to content, "contentDigest" to "sha256:x",
                "proposedBy" to actor, "state" to SourceChangeState.APPROVED, "decidedBy" to decider, "version" to 2L,
            ),
        )
    }

    /**
     * `SourceRunView` ist `SourceRun` ohne `tenantId`, die Digests, die Basiswerte und
     * `causes`; `holdReasons[] { reason, affected, base, percent, minimum, windowStart? }`.
     *
     * @spec SPEC-366 Nr. 10
     * @spec SPEC-359 Nr. 1
     * @spec SPEC-359 Nr. 10
     */
    @Test
    fun `SourceRunView traegt die Felder des Laufs ohne tenantId, Digests, Basiswerte und causes`() {
        val reason = SourceHoldReason(SourceHoldReasonCode.LOSS_THRESHOLD, 7, 100, 5, 3, at)
        assertFields(
            reason,
            mapOf(
                "reason" to SourceHoldReasonCode.LOSS_THRESHOLD, "affected" to 7L, "base" to 100L, "percent" to 5,
                "minimum" to 3, "windowStart" to at,
            ),
        )
        val releaser = ActorRecord("https://idp.example", "p3")
        val view = SourceRunView(
            id(3), id(1), SourceRunKind.REQUESTED, SourceRunState.EXPIRED, 2, actor, releaser, at,
            LocalDate.parse("2026-12-11"), at.plusSeconds(1), at.plusSeconds(2), at.plusSeconds(3), listOf(reason),
            SourceEndReason.HOLD_PERIOD, ErrorCode.PERSISTENCE_UNAVAILABLE, 5,
        )
        assertFields(
            view,
            mapOf(
                "runId" to id(3), "sourceId" to id(1), "kind" to SourceRunKind.REQUESTED, "state" to SourceRunState.EXPIRED,
                "configVersion" to 2L, "requestedBy" to actor, "releasedBy" to releaser, "startedAt" to at,
                "runDate" to LocalDate.parse("2026-12-11"), "heldAt" to at.plusSeconds(1), "dueAt" to at.plusSeconds(2),
                "endedAt" to at.plusSeconds(3), "holdReasons" to listOf(reason), "endReason" to SourceEndReason.HOLD_PERIOD,
                "failureCode" to ErrorCode.PERSISTENCE_UNAVAILABLE, "version" to 5L,
            ),
        )
    }

    /**
     * Der Bericht trägt den Kopf und `entries` als Seite; ein Eintrag
     * `{ position?, identityId?, result?, reason?, blockId?, names[], flags[] }` trägt Namen, keine Werte.
     *
     * @spec SPEC-366 Nr. 10
     * @spec SPEC-359 Nr. 10
     */
    @Test
    fun `SourceReportView traegt Kopf und Seite der Eintraege`() {
        val entry = SourceReportEntry(
            1, id(4), SourceReportResult.REJECTED, SourceRejectReason.BLOCKED, id(9), listOf("email"),
            listOf(SourceReportFlag.LINKED),
        )
        assertFields(
            entry,
            mapOf(
                "position" to 1L, "identityId" to id(4), "result" to SourceReportResult.REJECTED,
                "reason" to SourceRejectReason.BLOCKED, "blockId" to id(9), "names" to listOf("email"),
                "flags" to listOf(SourceReportFlag.LINKED),
            ),
        )
        val missing = SourceReportEntry(null, id(5), SourceReportResult.MISSING, null, null, emptyList(), emptyList())
        val page = IamPage(listOf(entry, missing), "c2")
        val counts = mapOf("REJECTED" to 1L, "MISSING" to 1L)
        val held = SourceHoldReason(SourceHoldReasonCode.FIRST_RUN, 2, 0, 0, 1, null)
        assertFields(
            SourceReportView(
                id(3), id(1), SourceRunKind.PROBE, SourceRunState.HELD, 2, at, null, null, listOf(held), 24, counts, page,
            ),
            mapOf(
                "runId" to id(3), "sourceId" to id(1), "kind" to SourceRunKind.PROBE, "state" to SourceRunState.HELD,
                "configVersion" to 2L, "startedAt" to at, "endedAt" to null, "failureCode" to null,
                "holdReasons" to listOf(held), "windowHours" to 24, "counts" to counts, "entries" to page,
            ),
        )
    }

    /**
     * `HeldValue { position, identityId?, name, old?, new? }` mit `TypedValue`;
     * `SourceBlockView { blockId, kind, sourceId, identityId, createdAt }` ohne `keyId` und `mac` der Sperre.
     *
     * @spec SPEC-360 Nr. 6 a)
     * @spec SPEC-366 Nr. 10
     * @spec SPEC-362 Nr. 4 d)
     */
    @Test
    fun `HeldValue und SourceBlockView tragen die Felder der Spezifikation`() {
        assertFields(
            HeldValue(3, null, "unit", TypedValue.Text(id(8).toString()), null),
            mapOf("position" to 3L, "identityId" to null, "name" to "unit", "old" to TypedValue.Text(id(8).toString()), "new" to null),
        )
        assertFields(
            SourceBlockView(id(6), SourceBlockKind.UNLINKED, id(1), id(4), at),
            mapOf(
                "blockId" to id(6), "kind" to SourceBlockKind.UNLINKED, "sourceId" to id(1), "identityId" to id(4),
                "createdAt" to at,
            ),
        )
        assertTrue(SourceBlockView::class.java.declaredFields.none { it.name in setOf("keyId", "mac", "tenantId") })
    }

    private companion object {
        val REQUIRED_CONTENT = setOf("bindingId", "columns", "correlationAttributeId")

        /** `tenantId` und `sourceId` sind Felder von `SourceConfiguration`, die `content` im Fall nicht trägt. */
        val OPEN_CONTENT = setOf("tenantId", "sourceId")
    }
}
