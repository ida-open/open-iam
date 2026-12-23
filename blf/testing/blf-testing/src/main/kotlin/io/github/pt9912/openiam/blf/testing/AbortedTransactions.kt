package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A

/**
 * `PERS-CT-28`: die abgebrochene Transaktion nach SPEC-441 Nr. 2 a). Die sieben Ausführungen verteilen sich auf die
 * Aufbauten von `record-store` (1, 2, 4, [RecordStoreAbort]), `relation-store` (3), `counter-store` (5) und
 * `recalculation-store` (6, 7); jeder Eintrag nennt die Ausführungen der anderen als Teil.
 */
internal object AbortedTransactions {
    const val PARTIAL_RECORD = "Ausführungen 3 (relation-store), 5 (counter-store), 6 und 7 (recalculation-store)"
    const val PARTIAL_RELATION = "Ausführungen 1, 2, 4 (record-store), 5 (counter-store), 6 und 7 (recalculation-store)"
    const val PARTIAL_COUNTER = "Ausführungen 1, 2, 4 (record-store), 3 (relation-store), 6 und 7 (recalculation-store)"
    const val PARTIAL_RECALCULATION = "Ausführungen 1, 2, 4 (record-store), 3 (relation-store) und 5 (counter-store)"

    /** Der Fehler von [work]; ein Befund des Falls geht weiter. */
    fun catching(work: () -> Unit): Throwable? = runCatching(work).exceptionOrNull()?.also {
        if (it is ContractViolation || it is ContractError) throw it
    }

    /**
     * `execute(TENANT(A))` mit [work] endet mit einer Ausnahme ohne Fehlercode, weder `TransactionFailed` noch
     * `BlfException`; danach meldet [unwritten] in einer neuen Transaktion, dass nichts festgeschrieben ist.
     */
    fun expectAborted(what: String, unitOfWork: UnitOfWork, work: (Transaction) -> Unit, unwritten: () -> Boolean) {
        val failure = catching { unitOfWork.inTenant(A, work) }
        val found = failure?.let { it::class.java.simpleName } ?: "normaler Rückkehr"
        oracle(failure != null && failure !is TransactionFailed && failure !is BlfException) {
            "$what: execute endet mit $found statt einer Ausnahme ohne Fehlercode"
        }
        oracle(unwritten()) { "$what: das Schreiben vor dem Abbruch ist festgeschrieben" }
    }

    /**
     * Dritte Ausführung: Quelle und Ziel in eigener Transaktion, dann r1 zwischen ihnen und eine zweite Relation mit
     * derselben `relationId`; `work` fängt die `StoreViolation` und kehrt normal zurück. Danach findet `find` r1 nicht.
     */
    fun relationAfterViolation(subject: RelationStoreSubject) = with(subject) {
        val source = contractId(281)
        val target = contractId(282)
        unitOfWork.inTenant(A) { tx ->
            listOf(source, target).forEach { objects.insertFixture(tx, A, contractObjectWith(it, 1, "Ende", tenantId = A)) }
        }
        val r1 = RelationInstance(A, contractId(283), RELATION_MANY, source, target, 1)
        expectAborted("Rückkehr nach der StoreViolation der Relation", unitOfWork, { tx ->
            store.insert(tx, A, r1, fixtureOperationCauses)
            val failure = catching { store.insert(tx, A, r1.copy(version = 2), fixtureOperationCauses) }
            oracle(failure is StoreViolation) {
                "die zweite Relation derselben relationId endet mit ${failure?.let { it::class.java.simpleName }}"
            }
        }) { unitOfWork.read(A) { tx -> store.find(tx, A, r1.relationTypeId, r1.relationId) } == null }
    }

    /**
     * Fünfte Ausführung: `RIGHTS` von A nie erhöht; `ADVANCE` ohne `expected`, dann `ADVANCE` mit `expected` 0; `work`
     * fängt das `CONFLICT` und kehrt normal zurück. Danach liest `READ` den Stand 0.
     */
    fun counterAfterConflict(subject: CounterStoreSubject) = with(subject) {
        expectAborted("Rückkehr nach dem CONFLICT des Zählers", unitOfWork, { tx ->
            store.lock(tx, A, CounterKey.Rights, CounterMode.ADVANCE, null)
            val failure = catching { store.lock(tx, A, CounterKey.Rights, CounterMode.ADVANCE, 0) }
            oracle((failure as? TransactionFailed)?.kind == TransactionFailed.Kind.CONFLICT) {
                "ADVANCE mit abweichendem expected endet mit ${failure?.let { it::class.java.simpleName }}"
            }
        }) { unitOfWork.read(A) { tx -> store.lock(tx, A, CounterKey.Rights, CounterMode.READ, null) } == 0L }
    }

    /**
     * Sechste und siebte Ausführung. Eine eigene Transaktion legt j1 (Änderung als Ursache) und j2 (eigene Kennung,
     * Aktivierung als Ursache, sonst wie j1) an und schreibt für o1 die Folge 4 eines Attributs.
     * 6. j3 mit eigener Ursache, dann eine Kopie von j2 mit der Kennung von j1: Die Ursache ist belegt, das Anlegen
     *    schreibt nichts und vergleicht die Kennung; `work` fängt das `CONFLICT`. Danach findet `find` j3 nicht.
     * 7. Folge 1 für o2, dann Folge 2 desselben Attributs für o1; `work` fängt das `CONFLICT`. Danach hat o2 keine
     *    Folge.
     */
    fun recalculationAfterConflict(subject: RecalculationStoreSubject) = with(subject) {
        val initial = recalcJob(A, 284)
        val packageId = initial.causeId.toString()
        val j1 = initial.copy(ruleVersion = initial.ruleVersion.copy(packageId = packageId))
        val j2 = j1.copy(jobId = contractId(285), cause = RecalculationCause.Activation(packageId))
        val j3 = recalcJob(A, 286)
        val o1 = recalcObject(287)
        val o2 = recalcObject(288)
        val rules = RECALC_RULES.packageId
        unitOfWork.inTenant(A) { tx ->
            store.insert(tx, A, j1)
            store.insert(tx, A, j2)
            store.recordCompletedSequence(tx, A, o1, rules, setOf(ATTRIBUTE), 4)
        }
        expectAborted("Rückkehr nach dem CONFLICT der Auftragskennung", unitOfWork, { tx ->
            store.insert(tx, A, j3)
            expectConflict("die Kopie von j2 mit der Kennung von j1") { store.insert(tx, A, j2.copy(jobId = j1.jobId)) }
        }) { unitOfWork.read(A) { tx -> store.find(tx, A, j3.jobId, false) } == null }
        expectAborted("Rückkehr nach dem CONFLICT der Folge", unitOfWork, { tx ->
            store.recordCompletedSequence(tx, A, o2, rules, setOf(ATTRIBUTE), 1)
            expectConflict("die Folge 2 unter der gespeicherten 4") {
                store.recordCompletedSequence(tx, A, o1, rules, setOf(ATTRIBUTE), 2)
            }
        }) { unitOfWork.read(A) { tx -> store.completedSequences(tx, A, o2, rules) }.isEmpty() }
    }

    private fun expectConflict(what: String, work: () -> Unit) {
        val failure = catching(work)
        oracle((failure as? TransactionFailed)?.kind == TransactionFailed.Kind.CONFLICT) {
            "$what endet mit ${failure?.let { it::class.java.simpleName } ?: "normaler Rückkehr"} statt CONFLICT"
        }
    }

    private const val ATTRIBUTE = "first"
}
