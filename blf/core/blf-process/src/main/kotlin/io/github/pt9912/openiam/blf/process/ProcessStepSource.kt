package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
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
