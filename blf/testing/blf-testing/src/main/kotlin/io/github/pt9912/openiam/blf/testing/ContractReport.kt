package io.github.pt9912.openiam.blf.testing

/** Ergebnis eines Falls (SPEC-081: `ergebnis`). */
enum class Verdict { PASS, FAIL }

/** Gesamtstatus des Berichts (SPEC-081: `status`); `ERROR` heißt, dass kein Fall lief (SPEC-121 Nr. 2). */
enum class ReportStatus { PASS, FAIL, ERROR }

/**
 * Ergebnis eines Falls nach SPEC-299 Nr. 2 c): Fixture-Kennung, Adapter und Ergebnis; [detail] nennt bei `FAIL` den
 * Grund und steht allein im JUnit-Bericht.
 */
data class CaseResult(
    val portId: String,
    val adapterId: String,
    val fixtureId: String,
    val verdict: Verdict,
    val detail: String? = null,
)

/**
 * Bericht der Fälle eines oder mehrerer Ports. Ein Bericht ohne Fall ist `ERROR`, nie `PASS` (SPEC-081: nicht
 * ausführbare Tests gelten nicht als Erfolg).
 */
class ContractReport(val cases: List<CaseResult>) {
    val status: ReportStatus = when {
        cases.isEmpty() -> ReportStatus.ERROR
        cases.any { it.verdict == Verdict.FAIL } -> ReportStatus.FAIL
        else -> ReportStatus.PASS
    }

    val failures: List<CaseResult> get() = cases.filter { it.verdict == Verdict.FAIL }

    operator fun plus(other: ContractReport): ContractReport = ContractReport(cases + other.cases)

    /** Wirft einen `AssertionError`, der jeden gescheiterten Fall nennt, und bei einem Bericht ohne Fall. */
    fun assertPassed() {
        if (cases.isEmpty()) throw AssertionError("Kein Fall ausgeführt")
        if (failures.isNotEmpty()) {
            throw AssertionError(failures.joinToString("\n") { "${it.fixtureId} (${it.adapterId}): ${it.detail}" })
        }
    }

    /** JSON-Bericht nach SPEC-081: `gate`, `status`, je Fall `ruleId`, `modul`, `ergebnis` und `exceptionId`. */
    fun toJson(): String {
        val befunde = cases.joinToString(",\n") {
            "{\"ruleId\":${quote(it.fixtureId)},\"modul\":${quote(it.adapterId)}," +
                "\"ergebnis\":\"${it.verdict}\",\"exceptionId\":null}"
        }
        return "{\"gate\":\"contract-test\",\"status\":\"$status\",\"befunde\":[\n$befunde\n]}\n"
    }

    /** JUnit-XML-Bericht: je Fall ein `testcase` mit dem Adapter als Klasse und der Fixture-Kennung als Namen. */
    fun toJUnitXml(): String {
        val body = cases.joinToString("") { case ->
            val head = "  <testcase classname=\"${xml(case.adapterId)}\" name=\"${xml(case.fixtureId)}\""
            if (case.verdict == Verdict.PASS) "$head/>\n"
            else "$head><failure message=\"${xml(case.detail.orEmpty())}\"/></testcase>\n"
        }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<testsuite name=\"contract-test\" tests=\"${cases.size}\" failures=\"${failures.size}\">\n" +
            "$body</testsuite>\n"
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
