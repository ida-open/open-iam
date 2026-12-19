package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.testing.AbortedTransactions.catching
import io.github.pt9912.openiam.blf.testing.ContractTenants.A

/** `PERS-CT-28` über die Probetabellen, Ausführungen 1, 2 und 4 ([AbortedTransactions]). */
internal object RecordStoreAbort {

    private fun d1() = recRecord("d1", note = "eins", code = "c1")

    /**
     * Drei Ausführungen unter `TENANT(A)`, nach jeder liest eine neue Transaktion d1:
     * 1. d1 und ein zweiter Datensatz mit demselben Wert des eindeutigen Index; `work` fängt die `RecordViolation` und
     *    kehrt normal zurück.
     * 2. wie 1., danach `get` von d1 in derselben Transaktion; schon dieses `get` wirft.
     * 3. d1, dann `ContractWriteFaults.failNextWrite` und ein zweiter Datensatz; `work` fängt den Fehler der
     *    Datenhaltung am zweiten Schreiben und kehrt normal zurück.
     *
     * Jede Ausführung endet mit einer Ausnahme, die weder `TransactionFailed` noch `BlfException` ist, und d1 ist nicht
     * festgeschrieben.
     */
    fun abortedTransactionWritesNothing(subject: RecordStoreSubject) = with(subject) {
        expectAborted("Rückkehr nach der RecordViolation") { tx -> insertDuplicate(tx) }
        var read = false
        expectAborted("get nach der RecordViolation") { tx ->
            insertDuplicate(tx)
            store.get(tx, A, table.name, listOf(recText("d1")), LockMode.NONE)
            read = true
        }
        oracle(!read) { "get nach der RecordViolation kehrt in der abgebrochenen Transaktion zurück" }
        expectAborted("Rückkehr nach dem Fehler der Datenhaltung") { tx ->
            store.insert(tx, A, table.name, d1())
            writeFaults.failNextWrite()
            val failure = catching { store.insert(tx, A, table.name, recRecord("d2", note = "zwei", code = "c2")) }
            oracle(failure != null) { "das Schreiben nach failNextWrite gelingt" }
        }
    }

    private fun RecordStoreSubject.insertDuplicate(tx: Transaction) {
        store.insert(tx, A, table.name, d1())
        val failure = catching { store.insert(tx, A, table.name, recRecord("d2", note = "zwei", code = "c1")) }
        oracle(failure is RecordViolation) {
            "der zweite Wert des eindeutigen Index endet mit ${failure?.let { it::class.java.simpleName }}"
        }
    }

    private fun RecordStoreSubject.expectAborted(what: String, work: (Transaction) -> Unit) =
        AbortedTransactions.expectAborted(what, unitOfWork, work) { getRecord(A, "d1") == null }
}
