package io.github.pt9912.openiam.blf.testing

/** Ausgang eines Falls: `ERROR` heißt nicht beobachtbar (SPEC-087); SPEC-081 führt es als `ergebnis` `FAIL`. */
enum class Verdict { PASS, FAIL, ERROR }

/** Gesamtstatus (SPEC-081: `status`); `ERROR`: kein Fall lief oder ein Fall war nicht beobachtbar (SPEC-121 Nr. 2). */
enum class ReportStatus { PASS, FAIL, ERROR }

/**
 * Ergebnis eines Falls nach SPEC-299 Nr. 2 c): Port, Fixture-Kennung, Adapter und Ergebnis; [detail] nennt bei `FAIL`
 * und `ERROR` den Grund. [partial] nennt, was die Zeile der Spezifikation verlangt und der Fall nicht prüft (`null`:
 * der Fall prüft die ganze Zeile oder ist nicht ausführbar).
 */
data class CaseResult(
    val portId: String,
    val adapterId: String,
    val fixtureId: String,
    val verdict: Verdict,
    val detail: String? = null,
    val partial: String? = null,
)

/**
 * Bericht der Fälle eines oder mehrerer Ports. Ein Bericht ohne Fall ist `ERROR`, nie `PASS` (SPEC-081: nicht
 * ausführbare Tests gelten nicht als Erfolg).
 */
class ContractReport(val cases: List<CaseResult>) {
    val status: ReportStatus = when {
        cases.isEmpty() || cases.any { it.verdict == Verdict.ERROR } -> ReportStatus.ERROR
        cases.any { it.verdict == Verdict.FAIL } -> ReportStatus.FAIL
        else -> ReportStatus.PASS
    }

    val failures: List<CaseResult> get() = cases.filter { it.verdict == Verdict.FAIL }

    val errors: List<CaseResult> get() = cases.filter { it.verdict == Verdict.ERROR }

    operator fun plus(other: ContractReport): ContractReport = ContractReport(cases + other.cases)

    /** Wirft einen `AssertionError`, der jeden gescheiterten und jeden nicht beobachtbaren Fall nennt. */
    fun assertPassed() {
        if (cases.isEmpty()) throw AssertionError("Kein Fall ausgeführt")
        val bad = failures + errors
        if (bad.isNotEmpty()) {
            throw AssertionError(
                bad.joinToString("\n") { "${it.verdict} ${it.portId} ${it.fixtureId} (${it.adapterId}): ${it.detail}" },
            )
        }
    }

    /**
     * JSON-Bericht nach SPEC-081: `gate`, `status`, je Fall `ruleId` (Fixture-Kennung), `modul` (Adapter), `ergebnis`
     * (`PASS` oder `FAIL`) und `exceptionId`. Dazu je Fall `portId`, `art` (`PASS`, `FAIL` oder `ERROR`: nicht
     * beobachtbar) und `teil` (der Teil der Zeile der Spezifikation, den der Fall nicht prüft, sonst `null`).
     */
    fun toJson(): String {
        val befunde = cases.joinToString(",\n") {
            val ergebnis = if (it.verdict == Verdict.PASS) "PASS" else "FAIL"
            val teil = it.partial?.let { remark -> quote(remark) } ?: "null"
            "{\"ruleId\":${quote(it.fixtureId)},\"portId\":${quote(it.portId)},\"modul\":${quote(it.adapterId)}," +
                "\"ergebnis\":\"$ergebnis\",\"art\":\"${it.verdict}\",\"teil\":$teil,\"exceptionId\":null}"
        }
        return "{\"gate\":\"contract-test\",\"status\":\"$status\",\"befunde\":[\n$befunde\n]}\n"
    }

    /**
     * JUnit-XML-Bericht: je Fall ein `testcase`, dessen `classname` Adapter und Port nennt (`adapter.port`) und dessen
     * `name` die Fixture-Kennung ist, bei einem Teil-Fall mit dem Zusatz ` (Teil)`; so ist die Kombination je Port
     * eindeutig, auch wenn ein Aufrufer alle Ports unter einer `adapterId` führt.
     */
    fun toJUnitXml(): String {
        val body = cases.joinToString("") { case ->
            val name = case.fixtureId + if (case.partial == null) "" else " (Teil)"
            val head = "  <testcase classname=\"${xml(case.adapterId + "." + case.portId)}\" name=\"${xml(name)}\""
            val message = xml(case.detail.orEmpty())
            when (case.verdict) {
                Verdict.PASS -> "$head/>\n"
                Verdict.FAIL -> "$head><failure message=\"$message\"/></testcase>\n"
                Verdict.ERROR -> "$head><error message=\"$message\"/></testcase>\n"
            }
        }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<testsuite name=\"contract-test\" tests=\"${cases.size}\" failures=\"${failures.size}\" " +
            "errors=\"${errors.size}\">\n$body</testsuite>\n"
    }

    private fun quote(text: String): String = buildString {
        append('"')
        text.forEach { char ->
            when {
                char == '"' -> append("\\\"")
                char == '\\' -> append("\\\\")
                char < ' ' -> append("\\u%04x".format(char.code))
                else -> append(char)
            }
        }
        append('"')
    }

    private fun xml(text: String): String = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("\n", "&#10;")
}
