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

/**
 * Führt die Fälle eines Ports aus, je Fall mit einem frischen Aufbau aus [factory]. Ein Fall, dessen Orakel verfehlt
 * wird, eine Ausnahme des Adapters oder ein Fehler im Aufbau ist `FAIL` mit Grund; eine verstrichene Frist
 * ([ContractError]) und eine nicht erreichbare Infrastruktur sind `ERROR`. Ein `java.lang.Error` des Adapters ist
 * `FAIL`, außer der Fall fängt ihn selbst und wirft ihn als [ContractError] weiter (`attemptWithException`): dann ist
 * er `ERROR`. Nie wird ein Fall übersprungen. Ein Aufbau, der [AutoCloseable] ist, wird nach dem Fall geschlossen.
 */
fun <S> runCases(
    portId: String,
    adapterId: String,
    factory: () -> S,
    cases: List<ContractCase<S>>,
): ContractReport {
    check(cases.map { it.fixtureId }.toSet().size == cases.size) { "doppelter Fall in $portId" }
    val results = cases.map { case ->
        try {
            val subject = factory()
            try {
                case.body(subject)
            } finally {
                (subject as? AutoCloseable)?.close()
            }
            val partial = case.partial ?: case.partialWhen(subject)
            CaseResult(portId, adapterId, case.fixtureId, Verdict.PASS, partial = partial)
        } catch (failure: Throwable) {
            val verdict = if (isUnreachable(failure)) Verdict.ERROR else Verdict.FAIL
            CaseResult(portId, adapterId, case.fixtureId, verdict, describe(failure), case.partial)
        }
    }
    return ContractReport(results)
}

private fun describe(failure: Throwable): String =
    if (failure is ContractViolation) failure.message.orEmpty()
    else "${failure::class.java.simpleName}: ${failure.message}"

/**
 * Wahr bei einer verstrichenen Frist, bei `TransactionFailed` mit `UNAVAILABLE` oder `OUTCOME_UNKNOWN` und bei einer
 * `IOException` in der Ursachenkette einer Ausnahme, die den Fall verlässt (SPEC-087: nicht erreichbare Infrastruktur).
 * Die Fälle der Fehlerinjektion fangen ihre `TransactionFailed` selbst; sie erreichen diese Prüfung nicht.
 */
internal fun isUnreachable(failure: Throwable): Boolean =
    generateSequence(failure) { it.cause?.takeIf { cause -> cause !== it } }.take(16).any {
        it is ContractError || it is java.io.IOException ||
            (it is TransactionFailed && it.kind != TransactionFailed.Kind.CONFLICT)
    }

/**
 * Der Aufruf endet mit [ScopeViolation] (SPEC-441 Nr. 2 g)): einer Ausnahme ohne Fehlercode, deren Meldung keine der
 * Kennungen in [forbidden] nennt.
 */
internal fun expectScopeViolation(what: String, forbidden: List<String>, call: () -> Unit) {
    val failure = runCatching(call).exceptionOrNull()
    oracle(failure is ScopeViolation) {
        "$what: " + (failure?.let { "Ausnahme ${it::class.java.simpleName} statt ScopeViolation" } ?: "kein Fehler")
    }
    oracle(forbidden.none { failure?.message.orEmpty().contains(it) }) {
        "$what: die Meldung nennt einen fremden Mandanten"
    }
}

/** Der Aufruf endet mit einem Programmfehler (SPEC-446 Nr. 3 h)): einer Ausnahme ohne Fehlercode. */
internal fun expectProgramError(what: String, call: () -> Unit) {
    val failure = runCatching(call).exceptionOrNull()
    oracle(
        failure != null && failure !is ScopeViolation && failure !is StoreViolation && failure !is BlfException &&
            failure !is TransactionFailed && failure !is ContractError,
    ) {
        val found = failure?.let { "Ausnahme ${it::class.java.simpleName}" } ?: "kein Fehler"
        "$what: $found statt eines Programmfehlers"
    }
}
