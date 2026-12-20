package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue

/**
 * Ausgang eines Befehlsschritts unter der Standwahl: die Regelergebnisse des gewählten Kandidaten. Beim Wegwechsel
 * nennt [target] den nächsten Schritt, und [changes] trägt Wegwechselzahl und Rückwechselgrenze der Instanz.
 */
internal class Gewaehlt(
    val results: List<ProcessInstance.StepResult>,
    val target: String? = null,
    val changes: Map<String, RecordValue?> = emptyMap(),
)

/**
 * Wegwechsel nach SPEC-401 Nr. 4 e) für den Kandidaten [chosen], dessen Weg vom gelaufenen abweicht: Ziel des ersten
 * `BRANCH`, an dem [chosen] ein anderes Ziel nimmt als der gelaufene Weg ([branchId]), mit den Regelergebnissen von
 * [chosen] vor diesem Branch mit ihrer Entscheidungsgrundlage; [Gewaehlt.target] ist das Ziel dieses Branch, folgende Branches löst der
 * Kern auf. `path_changes` wächst um eins. Ist [chosen] O, ist der Wechsel ein Rückwechsel N→O: `branch_returns`
 * hält für diesen Branch das verlassene Ziel des gelaufenen Wegs und die gesperrte Version; ein früherer Eintrag
 * desselben Branch entfällt (SPEC-124).
 */
internal class Wegwechsel(val branchId: String, val gewaehlt: Gewaehlt) {
    companion object {
        fun of(
            current: ProcessInstance,
            wahl: ProcessStandwahl.Wahl,
            chosen: ProcessStandwahl.Kandidat,
        ): Wegwechsel {
            val gelaufen = wahl.gelaufen.abzweige
            val index = chosen.weg.abzweige.indices.firstOrNull { i ->
                val run = gelaufen.getOrNull(i)
                run == null || run.branchId != chosen.weg.abzweige[i].branchId ||
                    run.target != chosen.weg.abzweige[i].target
            } ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${current.currentStep}: kein abweichender Branch")
            val abzweig = chosen.weg.abzweige[index]
            val before = chosen.path.take(abzweig.position).toSet()
            val results = chosen.results.filter { it.stepId in before }.map {
                it.copy(processBasis = chosen.basis(it.stepId, wahl.lockedVersion))
            }
            val left = gelaufen.getOrNull(index)?.takeIf { it.branchId == abzweig.branchId }
            val returns = if (chosen.kind != ProcessDecisionBasis.Candidate.O || left == null) {
                current.branchReturns
            } else {
                current.branchReturns.filter { it.branchId != abzweig.branchId } +
                    ProcessInstance.BranchReturn(abzweig.branchId, left.target, wahl.lockedVersion)
            }
            val changes = mapOf(
                "path_changes" to TypedValue.Integer(current.pathChanges + 1),
                "branch_returns" to ProcessInstances.encodeBranchReturns(returns),
            )
            return Wegwechsel(abzweig.branchId, Gewaehlt(results, abzweig.target, changes))
        }
    }
}
