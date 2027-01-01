package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.provisioning.api.Operation

/**
 * Eine Ausnahme aus einer Operation des Ports oder einem Mittel des Aufrufers. Die Meldung nennt die Stelle statt des
 * Texts der Ausnahme (SPEC-682 Nr. 2 f)); [unobservable] sagt, ob sie die Beobachtung verhindert (SPEC-087).
 */
internal class ConnectorCallFailed(where: String, val unobservable: Boolean, cause: Throwable) :
    RuntimeException("$where: ${placeOf(cause)}", cause)

/** Eine Prüfung ist verletzt. Die Meldung bildet allein das Testkit, sie steht im Nachweis. */
internal class CheckFailed(message: String) : RuntimeException(message)

/** Der Prüfaufbau des Aufrufers nennt eine nötige Angabe nicht; die Meldung bildet allein das Testkit. */
internal class SetupIncomplete(message: String) : RuntimeException(message)

/**
 * Prüft die Zusage einer Zeile. Ihr Typ ist allein hier erzeugt: Eine [ContractViolation] oder ein [ContractError]
 * stammt in diesem Vertrag aus Connector oder Mittel, und der Nachweis nennt ihre Stelle.
 */
internal fun holds(condition: Boolean, message: () -> String) {
    if (!condition) throw CheckFailed(message())
}

/** Je Ausnahme und Ursache der einfache Klassenname mit dem obersten Eintrag ihres Stack-Trace. */
internal fun placeOf(failure: Throwable): String =
    generateSequence(failure) { it.cause?.takeIf { cause -> cause !== it } }.take(MAX_CAUSES)
        .joinToString(", Ursache ") { link ->
            val name = link.javaClass.simpleName.ifEmpty { link.javaClass.name.substringAfterLast('.') }
            val top = link.stackTrace.firstOrNull()
            if (top == null) name else "$name in ${top.className}.${top.methodName}:${top.lineNumber}"
        }

/** Ruft eine Operation des Ports. Mit [outage] hat der Fall einen Ausfall ausgelöst; ein `Error` ist dann `ERROR`. */
internal fun <T> portCall(operation: String, outage: Boolean = false, call: () -> T): T = try {
    call()
} catch (failure: Throwable) {
    throw ConnectorCallFailed("Operation $operation", outage && failure is Error || isUnreachable(failure), failure)
}

/** Ruft ein Mittel des Aufrufers; jede Ausnahme daraus verhindert die Beobachtung. */
internal fun <T> meansCall(means: String, call: () -> T): T = observed("Mittel $means", call)

/** Ruft an der Stelle [where] etwas, das der Aufrufer stellt; jede Ausnahme daraus verhindert die Beobachtung. */
internal fun <T> observed(where: String, call: () -> T): T = try {
    call()
} catch (failure: Throwable) {
    throw ConnectorCallFailed(where, true, failure)
}

/** Ausgang einer Zeile, deren Prüfung nicht an einem Orakel scheitert. */
internal class RowOutcome(
    val result: RowResult,
    val detail: String? = null,
    val whenEmpty: EmptyObservation? = null,
) {
    companion object {
        val PASSED = RowOutcome(RowResult.PASS)

        fun omitted(reason: String) = RowOutcome(RowResult.OMITTED, reason)
    }
}

/** Die Zeilen eines Falls in der Folge ihrer Ausführung. */
internal class ConnectorRows(private val notApplicable: List<ConnectorNotApplicable>) {
    private val recorded = mutableListOf<EvidenceRow>()

    val rows: List<EvidenceRow> get() = recorded.toList()

    private fun lacking(check: ConnectorCheck, resourceClass: String?) = notApplicable.firstOrNull {
        it.check == check && (it.resourceClass == null || it.resourceClass == resourceClass)
    }

    /** Ob es den Gegenstand von [check] nach Angabe des Aufrufers am Ziel nicht gibt. */
    fun lacks(check: ConnectorCheck, resourceClass: String): Boolean = lacking(check, resourceClass) != null

    /** Führt eine Prüfung aus und hält ihren Ausgang fest; keine Ausnahme verlässt sie. */
    fun row(
        check: ConnectorCheck,
        resourceClass: String? = null,
        operation: Operation? = null,
        field: String? = null,
        body: () -> RowOutcome,
    ) {
        val lacking = lacking(check, resourceClass)
        val outcome = if (lacking != null) RowOutcome(RowResult.NOT_APPLICABLE, lacking.reason) else attempt(body)
        recorded += withReason(
            EvidenceRow(
                check.fixtureId, check.label, resourceClass, operation, field,
                outcome.result, outcome.whenEmpty, outcome.detail,
            ),
        )
    }

    /** Führt den Fall aus; was ihn vor seinen Zeilen beendet, hält die Zeile [SUBJECT_ROW] fest. */
    fun subject(fixtureId: String, body: () -> Unit) {
        val outcome = attempt { body(); RowOutcome.PASSED }
        if (outcome.result != RowResult.PASS) {
            recorded += EvidenceRow(fixtureId, SUBJECT_ROW, null, null, null, outcome.result, null, outcome.detail)
        }
    }

    private fun attempt(body: () -> RowOutcome): RowOutcome = try {
        body()
    } catch (failure: CheckFailed) {
        RowOutcome(RowResult.FAIL, failure.message)
    } catch (failure: ConnectorCallFailed) {
        RowOutcome(if (failure.unobservable) RowResult.ERROR else RowResult.FAIL, failure.message)
    } catch (failure: SetupIncomplete) {
        RowOutcome(RowResult.ERROR, failure.message)
    } catch (failure: Throwable) {
        RowOutcome(RowResult.ERROR, "Prüfaufbau: ${placeOf(failure)}")
    }
}

/** Eine Zeile ohne Gegenstand oder Bedingung verlangt einen Grund; ohne ihn ist sie `FAIL`. */
internal fun withReason(row: EvidenceRow): EvidenceRow =
    if (row.result in UNPROVING && row.detail.isNullOrBlank()) {
        row.copy(result = RowResult.FAIL, detail = "${row.result} ohne Grund")
    } else row

/**
 * Die Zeilen eines Falls, den Probe oder Schließen des Aufbaus nachträglich unbeobachtbar macht (SPEC-087): Ein
 * gescheiterter Fall bleibt `FAIL` und nennt [reason]; jede bestandene Zeile eines anderen ist `ERROR`.
 */
internal fun unobservable(fixtureId: String, rows: List<EvidenceRow>, reason: String): List<EvidenceRow> {
    fun EvidenceRow.noting() = copy(detail = listOfNotNull(detail, reason).joinToString(" · "))
    val failed = rows.none { it.result == RowResult.ERROR } && rows.any { it.result == RowResult.FAIL }
    if (failed) return rows.map { if (it.result == RowResult.FAIL) it.noting() else it }
    val marked = rows.map {
        when (it.result) {
            RowResult.PASS -> it.copy(result = RowResult.ERROR, whenEmpty = null, detail = reason)
            RowResult.ERROR -> it.noting()
            else -> it
        }
    }
    if (marked.any { it.result == RowResult.ERROR }) return marked
    return marked + EvidenceRow(fixtureId, SUBJECT_ROW, null, null, null, RowResult.ERROR, null, reason)
}

/** Der Fall im Bericht nach SPEC-682 Nr. 2 e); [remark] nennt, was er von der Zeile der Spezifikation nicht prüft. */
internal fun caseOf(adapterId: String, fixtureId: String, rows: List<EvidenceRow>, remark: String?): CaseResult {
    val verdict = when {
        rows.isEmpty() || rows.any { it.result == RowResult.ERROR } -> Verdict.ERROR
        rows.any { it.result == RowResult.FAIL } -> Verdict.FAIL
        else -> Verdict.PASS
    }
    val bad = rows.filter { it.result == RowResult.ERROR } + rows.filter { it.result == RowResult.FAIL }
    val detail = if (rows.isEmpty()) "keine Zeile ausgeführt" else bad.joinToString("; ", transform = ::described)
    val unproven = rows.filter { it.result in UNPROVING }
    val whole = if (unproven.size == rows.size) "ganzer Fall: " else ""
    val partial = listOfNotNull(
        remark,
        unproven.takeIf { it.isNotEmpty() }?.joinToString("; ", prefix = whole, transform = ::described),
    ).joinToString("; ")
    return CaseResult(
        TargetConnectorContract.PORT_ID, adapterId, fixtureId, verdict,
        detail = detail.ifEmpty { null },
        partial = partial.ifEmpty { null }.takeIf { verdict != Verdict.ERROR },
    )
}

private fun described(row: EvidenceRow): String {
    val subject = listOfNotNull(row.resourceClass, row.operation?.name, row.field).joinToString(", ")
    return row.row + (if (subject.isEmpty()) "" else " ($subject)") + ": " + row.detail
}

/** Bezeichnung der Zeile, die allein einen nicht beobachtbaren Aufbau festhält. */
internal const val SUBJECT_ROW = "Aufbau"

private val UNPROVING = setOf(RowResult.NOT_APPLICABLE, RowResult.OMITTED)

private const val MAX_CAUSES = 16
