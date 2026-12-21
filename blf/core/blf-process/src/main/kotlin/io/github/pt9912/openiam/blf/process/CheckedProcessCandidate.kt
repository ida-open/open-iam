package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.Collections

/** Geprüfter Kandidat mit abgelösten fachlichen Eingängen im gebundenen Aufruf- und Transaktionskontext. */
internal class CheckedProcessCandidate private constructor(
    candidate: ProcessStandwahl.Kandidat,
    val causes: CauseSet,
    contributions: List<CauseSet>,
    private val transaction: Transaction,
    private val current: ProcessInstance,
    private val stepId: String,
) {
    private val snapshot = candidate.immutable()
    val foreignContributions = java.util.List.copyOf(contributions)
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

    fun basis(stepId: String, lockedVersion: Long) = snapshot.basis(stepId, lockedVersion)

    /** Vorbereitung mit denselben bereits geprüften Eingängen. */
    fun requireBinding(tx: Transaction, instance: ProcessInstance, step: String) {
        check(tx === transaction && instance === current && step == stepId)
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
            return CheckedProcessCandidate(candidate, current.causes, emptyList(), tx, current, stepId)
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
            val causes = ProcessStandwahl.union(current.causes, checked.contributions)
            return CheckedProcessCandidate(candidate, causes, checked.contributions, tx, current, stepId)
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
                throw ProcessStandwahl.ProvenanceMissing("Kandidatengrundlage nicht gebunden", history.locked.version)
            }
        }
    }
}

private fun ProcessStandwahl.Kandidat.immutable() = copy(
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
)
