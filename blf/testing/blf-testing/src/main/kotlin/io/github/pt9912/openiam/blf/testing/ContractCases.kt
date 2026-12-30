package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed

/** Ein Fall hat sein Orakel verfehlt (SPEC-299 Nr. 2 c): Verletzung des Vertrags). */
class ContractViolation(message: String) : AssertionError(message)

/** Prüft das Orakel eines Falls; die Meldung wird allein bei Verletzung gebildet. */
fun oracle(condition: Boolean, message: () -> String) {
    if (!condition) throw ContractViolation(message())
}

/**
 * Ruft [call] und liefert die Antwort oder die `Exception` des Adapters. Ein `java.lang.Error` ist weder das eine
 * noch das andere: Bei den festgelegten Ausfallaufrufen endet er als [ContractError] (`ERROR`, SPEC-087).
 */
internal fun <T> attemptWithException(what: String, call: () -> T): Result<T> =
    attemptWithException(what, includeErrorMessage = true, call = call)

/** Bei den Ausfallaufrufen kann der Aufrufer die Diagnose auf die Fehlerklasse begrenzen. */
internal fun <T> attemptWithException(what: String, includeErrorMessage: Boolean, call: () -> T): Result<T> =
    try {
        Result.success(call())
    } catch (failure: Exception) {
        Result.failure(failure)
    } catch (failure: Error) {
        val detail = if (includeErrorMessage) ": ${failure.message}" else ""
        throw ContractError("$what endet mit ${failure::class.java.simpleName}$detail", failure)
    }

/**
 * Ein Fall konnte nicht beobachtet werden (SPEC-087): Eine Frist verstrich, die Infrastruktur des Adapters ist
 * nicht erreichbar, oder ein bezeichneter Ausfallaufruf endete mit einem `java.lang.Error`
 * ([attemptWithException]). Der Fall ist `ERROR`, nicht `FAIL`, und der Lauf endet mit Exit 2 (SPEC-121 Nr. 4).
 */
class ContractError(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

/**
 * Ein Fall eines Ports: [fixtureId] (SPEC-078) und sein Ablauf gegen den Aufbau [S] aus der Fabrik des Aufrufers.
 * [partial] nennt, was die Zeile der Spezifikation verlangt und der Fall nicht prüft; der Bericht trägt es als
 * Teil-Vermerk. [partialWhen] nennt dasselbe für das, was der Lauf gegen diesen Aufbau ausließ (`null`: nichts).
 */
class ContractCase<S>(
    val fixtureId: String,
    val partial: String?,
    val body: (S) -> Unit,
    val partialWhen: (S) -> String? = { null },
) {
    constructor(fixtureId: String, body: (S) -> Unit) : this(fixtureId, null, body)

    constructor(fixtureId: String, partialWhen: (S) -> String?, body: (S) -> Unit) :
        this(fixtureId, null, body, partialWhen)

    /** Derselbe Fall mit dem Teil-Vermerk [remark]: der Teil der Zeile, den er nicht prüft. */
    fun partial(remark: String) = ContractCase(fixtureId, remark, body, partialWhen)
}

/**
 * Mandanten der Fälle (SPEC-304 Nr. 1: zwei Mandanten A und B, der Fall `ISO-10` führt zusätzlich C); der Aufrufer legt
 * sie in seiner Datenhaltung an.
 */
object ContractTenants {
    val A: TenantId = TenantId("contract-a")
    val B: TenantId = TenantId("contract-b")
    val C: TenantId = TenantId("contract-c")
}

/** Optionale Probe der Testinstanz vor und nach einem Fall (SPEC-299 Nr. 2 d) (1)). */
fun interface ContractEnvironment {
    fun reachable(): Boolean
}

internal fun environmentOf(fixture: Any): ContractEnvironment =
    fixture as? ContractEnvironment ?: ContractEnvironment { true }

/** Ausnahmen der Mittel des Aufrufers machen die Beobachtung des Adapters unmöglich (SPEC-087). */
internal fun <R> fixtureCall(call: () -> R): R = try {
    call()
} catch (failure: Throwable) {
    throw ContractError("Mittel des Aufrufers: ${describe(failure)}", failure)
}

/** Versucht die Wiederherstellung vor der Nachprobe auch dann, wenn bereits das Abschalten wirft. */
internal fun duringOutage(setReachable: (Boolean) -> Unit, body: () -> Unit) {
    AutoCloseable { fixtureCall { setReachable(true) } }.use {
        fixtureCall { setReachable(false) }
        body()
    }
}

/**
 * Führt jeden Fall mit frischem Aufbau aus. Die Probe läuft vor dem Fall und danach vor dem Schließen.
 * Eine ausgefallene Testinstanz ergänzt bei einer Vertragsverletzung die Diagnose. Sonst ergibt sie `ERROR`.
 */
fun <S> runCases(
    portId: String,
    adapterId: String,
    factory: () -> S,
    cases: List<ContractCase<S>>,
): ContractReport {
    check(cases.map { it.fixtureId }.toSet().size == cases.size) { "doppelter Fall in $portId" }
    return ContractReport(cases.map { case ->
        val result = CaseResult(portId, adapterId, case.fixtureId, Verdict.PASS)
        val subject = runCatching(factory).getOrElse { return@map result.unavailable(describe(it)) }
        val observed = observe(subject, case, result)
        val close = runCatching { (subject as? AutoCloseable)?.close() }.exceptionOrNull()
        if (close == null) observed else observed.unavailable(describe(close))
    })
}

private fun <S> observe(subject: S, case: ContractCase<S>, result: CaseResult): CaseResult {
    val probe = subject as? ContractEnvironment
    if (!reachable(probe)) return result.unavailable("Testinstanz vor dem Fall nicht erreichbar")
    val outcome = try {
        case.body(subject)
        result
    } catch (failure: Throwable) {
        if (isUnreachable(failure)) result.unavailable(describe(failure))
        else result.copy(verdict = Verdict.FAIL, detail = describe(failure))
    }
    val observed = if (outcome.verdict == Verdict.ERROR) outcome else try {
        outcome.copy(partial = case.partial ?: fixtureCall { case.partialWhen(subject) })
    } catch (failure: ContractError) {
        outcome.unavailable(describe(failure))
    }
    return if (reachable(probe)) observed else observed.unavailable("Testinstanz nach dem Fall nicht erreichbar")
}

private fun reachable(probe: ContractEnvironment?): Boolean =
    runCatching { probe?.reachable() ?: true }.getOrDefault(false)

private fun CaseResult.unavailable(reason: String): CaseResult {
    val message = listOfNotNull(detail, reason).joinToString(" · ")
    return if (verdict == Verdict.FAIL) copy(detail = message)
    else copy(verdict = Verdict.ERROR, detail = message, partial = null)
}

private fun describe(failure: Throwable): String =
    if (failure is ContractViolation) failure.message.orEmpty()
    else "${failure::class.java.simpleName}: ${failure.message}"

/** Anzeigen nach SPEC-087 in der Ursachenkette einer Ausnahme, die das Orakel nicht selbst wertet. */
internal fun isUnreachable(failure: Throwable): Boolean =
    generateSequence(failure) { it.cause?.takeIf { cause -> cause !== it } }.take(16).any {
        it is ContractError || it is TransactionFailed && it.kind != TransactionFailed.Kind.CONFLICT
    }

/** Die Beobachtung eines erwarteten Fehlers reicht Ausfallanzeigen nach SPEC-087 bis zum Bericht weiter. */
internal fun observedFailure(call: () -> Unit): Throwable? = AbortedTransactions.catching(call)?.also {
    if (isUnreachable(it)) throw it
}

/**
 * Der Aufruf endet mit [ScopeViolation] (SPEC-441 Nr. 2 g)): einer Ausnahme ohne Fehlercode, deren Meldung keine der
 * Kennungen in [forbidden] nennt.
 */
internal fun expectScopeViolation(what: String, forbidden: List<String>, call: () -> Unit) {
    val failure = observedFailure(call)
    oracle(failure is ScopeViolation) {
        "$what: " + (failure?.let { "Ausnahme ${it::class.java.simpleName} statt ScopeViolation" } ?: "kein Fehler")
    }
    oracle(forbidden.none { failure?.message.orEmpty().contains(it) }) {
        "$what: die Meldung nennt einen fremden Mandanten"
    }
}

/** Der Aufruf endet mit einem Programmfehler (SPEC-446 Nr. 3 h)): einer Ausnahme ohne Fehlercode. */
internal fun expectProgramError(what: String, call: () -> Unit) {
    val failure = observedFailure(call)
    oracle(
        failure is Exception && failure !is ScopeViolation && failure !is StoreViolation && failure !is BlfException &&
            failure !is TransactionFailed,
    ) {
        val found = failure?.let { "Ausnahme ${it::class.java.simpleName}" } ?: "kein Fehler"
        "$what: $found statt eines Programmfehlers"
    }
}
