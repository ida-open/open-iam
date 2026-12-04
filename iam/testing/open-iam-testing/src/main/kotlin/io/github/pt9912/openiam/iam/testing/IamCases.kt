package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.testing.CaseResult
import io.github.pt9912.openiam.blf.testing.ContractError
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.ContractViolation
import io.github.pt9912.openiam.blf.testing.Verdict
import java.time.Duration

/** Prüft das Orakel eines Falls; die Meldung wird allein bei Verletzung gebildet. */
internal fun oracle(condition: Boolean, message: () -> String) {
    if (!condition) throw ContractViolation(message())
}

/**
 * Ein Fall eines Ports (SPEC-078): [fixtureId] und sein Ablauf gegen den Aufbau [S]. [partial] nennt, was die Zeile
 * der Spezifikation verlangt und der Fall nicht prüft (SPEC-081: `teil`); [partialWhen] nennt dasselbe für das, was
 * der Lauf gegen diesen Aufbau ausließ (`null`: nichts).
 */
internal class IamCase<S>(
    val fixtureId: String,
    val partial: String?,
    val body: (S) -> Unit,
    val partialWhen: (S) -> String? = { null },
) {
    constructor(fixtureId: String, body: (S) -> Unit) : this(fixtureId, null, body)

    constructor(fixtureId: String, partialWhen: (S) -> String?, body: (S) -> Unit) :
        this(fixtureId, null, body, partialWhen)

    /** Derselbe Fall mit dem Teil-Vermerk [remark]: der Teil der Zeile, den er nicht prüft. */
    fun partial(remark: String) = IamCase(fixtureId, remark, body, partialWhen)
}

/**
 * Führt die Fälle eines Ports aus, je Fall mit einem frischen Aufbau aus [factory]. Ein Fall, dessen Orakel verfehlt
 * wird, eine Ausnahme des Adapters oder ein Fehler im Aufbau ist `FAIL` mit Grund; eine nicht erreichbare
 * Infrastruktur ([ContractError], `IOException`) ist `ERROR` (SPEC-087). Nie wird ein Fall übersprungen. Ein Aufbau,
 * der [AutoCloseable] ist, wird nach dem Fall geschlossen.
 */
internal fun <S> runIamCases(
    portId: String,
    adapterId: String,
    factory: () -> S,
    cases: List<IamCase<S>>,
): ContractReport {
    check(cases.map { it.fixtureId }.toSet().size == cases.size) { "doppelter Fall in $portId" }
    return ContractReport(cases.map { case -> runOne(portId, adapterId, factory, case) })
}

private fun <S> runOne(portId: String, adapterId: String, factory: () -> S, case: IamCase<S>): CaseResult =
    try {
        val subject = factory()
        try {
            case.body(subject)
        } finally {
            (subject as? AutoCloseable)?.close()
        }
        CaseResult(portId, adapterId, case.fixtureId, Verdict.PASS, partial = case.partial ?: case.partialWhen(subject))
    } catch (failure: Throwable) {
        val unreachable = generateSequence(failure) { it.cause?.takeIf { cause -> cause !== it } }.take(16)
            .any {
                it is ContractError || it is java.io.IOException ||
                    (it is TransactionFailed && it.kind != TransactionFailed.Kind.CONFLICT)
            }
        val verdict = if (unreachable) Verdict.ERROR else Verdict.FAIL
        val detail = if (failure is ContractViolation) failure.message.orEmpty()
        else "${failure::class.java.simpleName}: ${failure.message}"
        CaseResult(portId, adapterId, case.fixtureId, verdict, detail, case.partial)
    }

/** Der Aufruf endet mit `BlfException` des Codes [code] ([what] nennt den Aufruf); liefert die Ausnahme. */
internal fun expectCode(code: ErrorCode, what: String, call: () -> Any?): BlfException {
    val attempt = runCatching(call)
    val failure = attempt.exceptionOrNull()
        ?: throw ContractViolation("$what liefert ${attempt.getOrNull()}, erwartet $code")
    oracle(failure is BlfException && failure.code == code) { "$what endet mit $failure, erwartet $code" }
    return failure as BlfException
}

/** [n] Tage als Dauer. */
internal fun days(n: Long): Duration = Duration.ofDays(n)
