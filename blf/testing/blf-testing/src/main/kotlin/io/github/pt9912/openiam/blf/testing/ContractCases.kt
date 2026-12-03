package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TenantId

/** Ein Fall hat sein Orakel verfehlt (SPEC-299 Nr. 2 c): Verletzung des Vertrags). */
class ContractViolation(message: String) : AssertionError(message)

/** Prüft das Orakel eines Falls; die Meldung wird allein bei Verletzung gebildet. */
internal fun oracle(condition: Boolean, message: () -> String) {
    if (!condition) throw ContractViolation(message())
}

/** Ein Fall eines Ports: [fixtureId] (SPEC-078) und sein Ablauf gegen den Aufbau [S] aus der Fabrik des Aufrufers. */
internal class ContractCase<S>(val fixtureId: String, val body: (S) -> Unit)

/** Mandanten der Fälle (SPEC-304 Nr. 1: zwei Mandanten A und B); der Aufrufer legt sie in seiner Datenhaltung an. */
object ContractTenants {
    val A: TenantId = TenantId("contract-a")
    val B: TenantId = TenantId("contract-b")
}

/**
 * Führt die Fälle eines Ports aus, je Fall mit einem frischen Aufbau aus [factory]. Ein Fall, dessen Orakel verfehlt
 * wird, eine Ausnahme des Adapters oder ein Fehler im Aufbau ist `FAIL` mit Grund; nie wird ein Fall übersprungen.
 */
internal fun <S> runCases(
    portId: String,
    adapterId: String,
    factory: () -> S,
    cases: List<ContractCase<S>>,
): ContractReport {
    check(cases.map { it.fixtureId }.toSet().size == cases.size) { "doppelter Fall in $portId" }
    val results = cases.map { case ->
        try {
            case.body(factory())
            CaseResult(portId, adapterId, case.fixtureId, Verdict.PASS)
        } catch (failure: Throwable) {
            CaseResult(portId, adapterId, case.fixtureId, Verdict.FAIL, describe(failure))
        }
    }
    return ContractReport(results)
}

private fun describe(failure: Throwable): String =
    if (failure is ContractViolation) failure.message.orEmpty()
    else "${failure::class.java.simpleName}: ${failure.message}"
