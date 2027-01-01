package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.withoutStand

/**
 * Ausnahme aus Definition, Auswertung oder Befehl des Schritts (SPEC-041 i), SPEC-401 Nr. 3 e)); allein sie trägt
 * eine Ladeabweisung oder einen Code in `ProcessKernel.finishStepFailure`.
 */
internal class StepSourceFailure(
    val failure: RuntimeException, val additionalRejection: AuditEventDraft? = null,
) : RuntimeException(failure)

/**
 * Ein aktiver Stand lädt nicht, und die Frage nach den Eingängen berechneter Attribute hat keine Antwort (SPEC-457
 * Nr. 6 i) (2)). Als eigener Typ gilt sie der Standwahl nicht als Auswertungsfehler eines Kandidaten.
 */
internal class CalculationInputsUnavailable(val failure: BlfException) : RuntimeException(failure)

/** Nur ein nicht ladbarer Stand wird zu [CalculationInputsUnavailable]; jeder andere Fehler behält seine Folge. */
internal fun calculationInputs(ask: () -> Set<String>): Set<String> = try {
    ask()
} catch (failure: BlfException) {
    if (failure.code !in UNLOADED) throw failure
    val named = failure !is RejectedRulePackageLoad || LoadRejections.noted(failure)
    throw CalculationInputsUnavailable(if (named) failure else withoutStand(failure))
}

private val UNLOADED = setOf(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)

/** Eine Ladeabweisung, die kein Ladevertrag im Vorgang vermerkt hat, verliert ihren Stand und behält ihren Code. */
internal fun <T> stepSource(block: () -> T): T = try {
    block()
} catch (failure: RejectedRulePackageLoad) {
    throw StepSourceFailure(if (LoadRejections.noted(failure)) failure else withoutStand(failure))
} catch (failure: RejectedModelLoad) {
    throw StepSourceFailure(if (LoadRejections.noted(failure)) failure else withoutStand(failure))
} catch (failure: BlfException) {
    throw StepSourceFailure(failure)
} catch (failure: CommandRejected) {
    throw StepSourceFailure(failure)
}
