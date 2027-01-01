package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis

/**
 * Ausgang eines Befehlsschritts unter der Standwahl: die Regelergebnisse des gewählten Kandidaten. Beim Wegwechsel
 * nennt [target] den nächsten Schritt, und [changes] trägt Wegwechselzahl und Rückwechselgrenze der Instanz. [recorded]
 * sind die Einträge, um die der Commit des Befehls `originalState` verlängert.
 */
internal class Gewaehlt(
    val results: List<ProcessInstance.StepResult>,
    val target: String? = null,
    val changes: PathProgress? = null,
    val recorded: List<OriginalStateEntry> = emptyList(),
)

/**
 * Wegwechsel nach SPEC-401 Nr. 4 e) für den Kandidaten [chosen], dessen Weg vom gelaufenen abweicht: Ziel des ersten
 * `BRANCH`, an dem [chosen] ein anderes Ziel nimmt als der gelaufene Weg ([branchId]), mit den Regelergebnissen von
 * [chosen] vor diesem Branch mit ihrer Entscheidungsgrundlage. [Gewaehlt.target] nennt sein Ziel. Folgende Branches
 * löst der Kern auf. `path_changes` wächst um eins. Ist [chosen] O, ist dies ein Rückwechsel N→O: `branch_returns`
 * hält für diesen Branch das verlassene Ziel des gelaufenen Wegs und die gesperrte Version; ein früherer Eintrag
 * desselben Branch entfällt (SPEC-124).
 */
internal class Wegwechsel(val branchId: String, val gewaehlt: Gewaehlt) {
    companion object {
        fun of(
            current: ProcessInstance,
            wahl: ProcessStandwahl.Wahl,
            chosen: CheckedProcessCandidate,
            afterRejection: Boolean,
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
                if (it.decisionId == null) it else it.copy(processBasis = chosen.basis(it.stepId, wahl.lockedVersion))
            }
            val left = gelaufen.getOrNull(index)?.takeIf { it.branchId == abzweig.branchId }
            val returns = if (chosen.kind != ProcessDecisionBasis.Candidate.O || left == null) {
                current.branchReturns
            } else {
                current.branchReturns.filter { it.branchId != abzweig.branchId } +
                    ProcessInstance.BranchReturn(abzweig.branchId, left.target, wahl.lockedVersion, afterRejection)
            }
            val changes = PathProgress(current.pathChanges + 1, returns)
            return Wegwechsel(abzweig.branchId, Gewaehlt(results, abzweig.target, changes))
        }
    }
}
