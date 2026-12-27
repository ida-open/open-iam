package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.Collections

/** Geprüfter Kandidat mit abgelösten fachlichen Eingängen im gebundenen Aufruf- und Transaktionskontext. */
internal class CheckedProcessCandidate private constructor(
    candidate: ProcessStandwahl.Kandidat,
    contributions: List<CauseSet>,
    private val transaction: Transaction,
    private val current: ProcessInstance,
    private val stepId: String,
) {
    private val snapshot = candidate.immutable()
    private val checkedCauses = CheckedCandidateCauses(current.causes, contributions, snapshot.stands)
    val causes get() = checkedCauses.causes
    val foreignContributions get() = checkedCauses.foreignContributions
    val changeAuthors get() = foreignContributions + snapshot.adopted
    val kind get() = snapshot.kind
    val weg get() = snapshot.weg
    val values get() = snapshot.values
    val path get() = snapshot.path
    val results get() = snapshot.results
    val inputObjectVersion get() = snapshot.inputObjectVersion
    val fieldProvenance get() = snapshot.fieldProvenance
    val reads get() = snapshot.reads
    val positionVersions get() = snapshot.positionVersions
    val observation get() = snapshot.observation
    val fieldInputs get() = snapshot.fieldInputs

    fun basis(stepId: String, lockedVersion: Long) = snapshot.basis(stepId, lockedVersion)

    /** Vorbereitung mit denselben bereits geprüften Eingängen. */
    fun requireBinding(tx: Transaction, instance: ProcessInstance, step: String) {
        if (tx !== transaction || instance !== current || step != stepId) {
            throw BlfException(ErrorCode.EVALUATION_ERROR, "Kandidatengrundlage nicht an den Aufruf gebunden")
        }
    }

    companion object {
        fun original(
            tx: Transaction,
            current: ProcessInstance,
            stepId: String,
            candidate: ProcessStandwahl.Kandidat,
            history: ProcessVersionHistory,
        ): CheckedProcessCandidate {
            checkBinding(tx, current, candidate, history, ProcessDecisionBasis.Candidate.O, history.event.version)
            history.requireProven(candidate.reads)
            return CheckedProcessCandidate(candidate, emptyList(), tx, current, stepId)
        }

        fun locked(
            tx: Transaction,
            current: ProcessInstance,
            stepId: String,
            candidate: ProcessStandwahl.Kandidat,
            history: ProcessVersionHistory,
        ): CheckedProcessCandidate {
            checkBinding(tx, current, candidate, history, ProcessDecisionBasis.Candidate.N, history.locked.version)
            val checked = history.checkedForeign(candidate.reads)
            val adopted = current.originalState.orEmpty()
                .filter { HistoricalPosition(it.version, it.attributeId) in checked.positions }
                .mapNotNull { it.adoptedCauses }
            return CheckedProcessCandidate(candidate.copy(adopted = adopted), checked.contributions, tx, current, stepId)
        }

        private fun checkBinding(
            tx: Transaction,
            current: ProcessInstance,
            candidate: ProcessStandwahl.Kandidat,
            history: ProcessVersionHistory,
            kind: ProcessDecisionBasis.Candidate,
            version: Long,
        ) {
            if (tx.scope != TransactionScope.Tenant(current.tenantId) || history.event.tenantId != current.tenantId ||
                history.locked.tenantId != current.tenantId || history.event.id != current.subjectId ||
                history.locked.id != current.subjectId || history.event.typeId != history.locked.typeId ||
                history.event.version != current.triggerObjectVersion || candidate.kind != kind ||
                candidate.inputObjectVersion != version || candidate.causes != current.causes
            ) {
                throw BlfException(ErrorCode.EVALUATION_ERROR, "Kandidatengrundlage nicht gebunden")
            }
        }
    }
}

/**
 * Die getrennte, eventuell leere Fremdbeitragssammlung und der daraus gebundene nichtleere Urheberwert. Die Mengen der
 * gelesenen Stände [stands] gehen allein in [causes] ein, nicht in [foreignContributions] (SPEC-402 Nr. 7 e)).
 */
internal class CheckedCandidateCauses(
    context: CauseSet, contributions: List<CauseSet>, stands: List<CauseSet> = emptyList(),
) {
    val foreignContributions = java.util.List.copyOf(contributions.map(CauseSet::immutableSnapshot))
    val causes = ProcessStandwahl.union(context.immutableSnapshot(), foreignContributions + stands).immutableSnapshot()
}

private fun ProcessStandwahl.Kandidat.immutable() = copy(
    adopted = java.util.List.copyOf(adopted.map(CauseSet::immutableSnapshot)),
    causes = causes.immutableSnapshot(),
    stands = java.util.List.copyOf(stands.map(CauseSet::immutableSnapshot)),
    weg = ProcessStandwahl.Weg(
        java.util.List.copyOf(weg.path), java.util.List.copyOf(weg.results), weg.reached,
        java.util.List.copyOf(weg.abzweige), Collections.unmodifiableMap(weg.ruleReads.mapValues { (_, reads) ->
            Collections.unmodifiableSet(LinkedHashSet(reads))
        }),
    ),
    values = values?.let { Collections.unmodifiableMap(LinkedHashMap(it)) },
    fieldProvenance = java.util.List.copyOf(fieldProvenance.map { field ->
        field.copy(
            reads = java.util.List.copyOf(field.reads), decisions = java.util.List.copyOf(field.decisions),
            branches = java.util.List.copyOf(field.branches),
        )
    }),
    reads = Collections.unmodifiableSet(LinkedHashSet(reads)),
    positionVersions = Collections.unmodifiableMap(LinkedHashMap(positionVersions)),
    fieldInputs = Collections.unmodifiableMap(LinkedHashMap(fieldInputs)),
)
