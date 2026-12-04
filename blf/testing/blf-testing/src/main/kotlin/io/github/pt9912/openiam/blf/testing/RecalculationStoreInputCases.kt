package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/** Der Teil von `PERS-CT-12` (SPEC-441 Nr. 9) für offene Urheber und Aktivierungsaufträge. */
internal object RecalculationStoreInputCases {
    private val O1 = recalcObject(1)
    private val O2 = recalcObject(2)
    private val O3 = recalcObject(3)
    private val FIRST_JOB = contractId(110)
    private val SECOND_JOB = contractId(111)
    private val ATTACHED = contractId(101)

    /**
     * Offene Einträge mit und ohne `jobs` in zwei Mandanten: `unattachedCauses` nennt allein die ohne `jobs`, jeden
     * genau
     * einmal und unverändert, auch in Seiten; `openCauses` nennt allein die der genannten Objekte; `attachJobs` setzt
     * `jobs` allein an den Einträgen der Änderung und allein beim ersten Mal, eine leere Liste lässt sie entfallen;
     * `completeJob` entfernt den Auftrag aus jedem Eintrag, ein Eintrag mit leerer Liste entfällt; `removeOpenCauses`
     * wirkt allein auf das Objekt.
     */
    internal fun openCauseLifecycle(subject: RecalculationStoreSubject) = with(subject) {
        val first = openCause(A, 1, O1, "name")
        val sameChange = openCause(A, 1, O2, "mail")
        val attached = openCause(A, 2, O1, null, "rel", contractId(950), listOf(ATTACHED))
        val third = openCause(A, 3, O3, "x")
        val fourth = openCause(A, 4, O3, "y")
        val inB = openCause(B, 1, O1, "name")
        val otherB = openCause(B, 9, O1, "z")
        insertAll(causes = listOf(fourth, attached, first, third, sameChange, otherB, inB))
        selections(listOf(first, sameChange, attached, third, fourth), setOf(inB, otherB))
        attachment(first, sameChange, attached, third, fourth, setOf(inB, otherB))
        completion(first, sameChange, attached, third)
        removal()
    }

    private fun RecalculationStoreSubject.selections(inA: List<OpenInputCause>, inB: Set<OpenInputCause>) {
        val (first, sameChange, attached, third, fourth) = inA
        val without = setOf(first, sameChange, third, fourth)
        oracle(unattached(A).size == 4 && unattached(A).toSet() == without) {
            "unattachedCauses nennt nicht allein die Einträge ohne jobs, jeden genau einmal"
        }
        for (size in 1..3) {
            val pages = collectPages<OpenInputCause>("unattachedCauses", size) { after, n -> unattached(A, after, n) }
            oracle(pages.size == 4 && pages.toSet() == without) {
                "unattachedCauses in Seiten zu $size nennt nicht jeden Eintrag genau einmal"
            }
        }
        oracle(unattached(A, null, 2).size == 2 && unattached(A, null, 5).size == 4) {
            "unattachedCauses mit limit weicht ab"
        }
        oracle(unattached(B).toSet() == inB && unattached(B).size == 2) {
            "unattachedCauses unter B nennt nicht allein B"
        }
        oracle(openCausesOf(A, O1).toSet() == setOf(first, attached) && openCausesOf(A, O2) == listOf(sameChange)) {
            "openCauses nennt nicht allein die Einträge des Objekts"
        }
        oracle(openCausesOf(A, O1, O3).toSet() == setOf(first, attached, third, fourth)) {
            "openCauses mit zwei Objekten nennt nicht die Einträge beider"
        }
        oracle(openCausesOf(A).isEmpty() && openCausesOf(B, O1).toSet() == inB) {
            "openCauses ohne Objekte oder unter B weicht ab"
        }
    }

    private fun RecalculationStoreSubject.attachment(
        first: OpenInputCause,
        sameChange: OpenInputCause,
        attached: OpenInputCause,
        third: OpenInputCause,
        fourth: OpenInputCause,
        inB: Set<OpenInputCause>,
    ) {
        fun attach(changeId: Long, vararg jobs: UUID) = unitOfWork.inTenant(A) { tx ->
            store.attachJobs(tx, A, contractId(changeId), jobs.toList())
        }
        fun state() = openCausesOf(A, O1, O2, O3).toSet()
        val both = listOf(FIRST_JOB, SECOND_JOB)
        attach(1, FIRST_JOB, SECOND_JOB)
        val firstDone = first.copy(jobs = both)
        val sameDone = sameChange.copy(jobs = both)
        oracle(state() == setOf(firstDone, sameDone, attached, third, fourth)) {
            "attachJobs setzt jobs nicht an genau den Einträgen der Änderung"
        }
        oracle(unattached(A).toSet() == setOf(third, fourth)) { "attachJobs ließ einen Eintrag der Änderung ohne jobs" }
        oracle(unattached(B).toSet() == inB) { "attachJobs unter A änderte die Einträge von B mit derselben changeId" }
        attach(1, contractId(112))
        attach(2, contractId(113))
        oracle(state() == setOf(firstDone, sameDone, attached, third, fourth)) {
            "attachJobs änderte jobs, das schon gesetzt war (zweite Zustellung)"
        }
        attach(3, contractId(114))
        val thirdDone = third.copy(jobs = listOf(contractId(114)))
        oracle(unattached(A) == listOf(fourth)) { "attachJobs an einer Änderung setzte jobs an einer anderen" }
        attach(4)
        oracle(state() == setOf(firstDone, sameDone, attached, thirdDone) && unattached(A).isEmpty()) {
            "attachJobs mit leerer Liste ließ den Eintrag stehen"
        }
    }

    private fun RecalculationStoreSubject.completion(
        first: OpenInputCause,
        sameChange: OpenInputCause,
        attached: OpenInputCause,
        third: OpenInputCause,
    ) {
        fun complete(jobId: UUID) = unitOfWork.inTenant(A) { tx -> store.completeJob(tx, A, jobId) }
        fun state() = openCausesOf(A, O1, O2, O3).toSet()
        val thirdDone = third.copy(jobs = listOf(contractId(114)))
        complete(FIRST_JOB)
        val firstLeft = first.copy(jobs = listOf(SECOND_JOB))
        val sameLeft = sameChange.copy(jobs = listOf(SECOND_JOB))
        oracle(state() == setOf(firstLeft, sameLeft, attached, thirdDone)) {
            "completeJob entfernt den Auftrag nicht aus jedem Eintrag oder entfernt andere Aufträge"
        }
        complete(SECOND_JOB)
        oracle(state() == setOf(attached, thirdDone)) { "completeJob ließ einen Eintrag mit leerer Liste stehen" }
        complete(ATTACHED)
        complete(contractId(114))
        oracle(state().isEmpty()) { "completeJob entfernt den letzten Auftrag eines Eintrags nicht mit dem Eintrag" }
    }

    private fun RecalculationStoreSubject.removal() {
        val e1 = openCause(A, 5, O1, "r1")
        val e2 = openCause(A, 6, O2, "r2")
        val e3 = openCause(A, 7, O1, "r3")
        insertAll(causes = listOf(e1, e2, e3))
        unitOfWork.inTenant(A) { tx -> store.removeOpenCauses(tx, A, O1) }
        oracle(openCausesOf(A, O1, O2, O3) == listOf(e2)) { "removeOpenCauses wirkt nicht allein auf das Objekt" }
        oracle(openCausesOf(B, O1).size == 2) { "removeOpenCauses unter A änderte die Einträge von B" }
    }

    /**
     * Aktivierungsaufträge zweier Typen T1 und T2 derselben `(packageId, sequence)`: je `(packageId, sequence, typeId)`
     * genau ein Auftrag, ein zweiter wird nicht angelegt (Ausnahme oder ohne Wirkung); `updateActivation` mit
     * veralteter
     * `version` ist `false` ohne Wirkung, mit passender ändert es allein den Auftrag dieses Typs; `openActivations`
     * führt
     * die Aufträge aller Typen mit `completed` falsch, keinen abgeschlossenen.
     */
    internal fun activations(subject: RecalculationStoreSubject) = with(subject) {
        val first = activation(A, OBJECT_TYPE, 1)
        val second = activation(A, OTHER_OBJECT_TYPE, 1)
        val later = activation(A, OBJECT_TYPE, 2)
        val inB = activation(B, OBJECT_TYPE, 1, cursor = contractId(5))
        val otherPackage = activation(A, OBJECT_TYPE, 1, cursor = contractId(6), packageId = "contract-other-package")
        insertAll(activations = listOf(later, first, otherPackage, second, inB))
        runCatching {
            unitOfWork.inTenant(A) { tx ->
                store.insertActivation(tx, A, first.copy(cursor = contractId(9), version = 9))
            }
        }
        oracle(activationsOf(A).size == 4 && activationsOf(A).toSet() == setOf(first, second, later, otherPackage)) {
            "insertActivation legte einen zweiten Auftrag je (packageId, sequence, typeId) an oder änderte den ersten"
        }
        val changed = first.copy(cursor = contractId(7), version = 2)
        fun update(activation: ActivationJob, expected: Long) =
            unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                store.updateActivation(tx, A, activation, expected)
            }
        oracle(!update(changed, 5)) { "updateActivation mit veralteter version ist true" }
        oracle(activationsOf(A).toSet() == setOf(first, second, later, otherPackage)) {
            "updateActivation mit veralteter version wirkte"
        }
        oracle(update(changed, 1)) { "updateActivation mit passender version ist false" }
        oracle(activationsOf(A).toSet() == setOf(changed, second, later, otherPackage)) {
            "updateActivation änderte nicht allein den Auftrag dieses Typs"
        }
        oracle(update(second.copy(completed = true, version = 2), 1)) { "updateActivation mit completed ist false" }
        oracle(activationsOf(A).toSet() == setOf(changed, later, otherPackage)) {
            "openActivations nennt einen abgeschlossenen Auftrag"
        }
        val laterChanged = later.copy(cursor = contractId(8), version = 2)
        oracle(update(laterChanged, 1)) { "updateActivation einer anderen sequence ist false" }
        oracle(activationsOf(A).toSet() == setOf(changed, laterChanged, otherPackage)) {
            "updateActivation änderte einen Auftrag einer anderen sequence"
        }
        oracle(activationsOf(B) == listOf(inB)) { "updateActivation unter A änderte den Auftrag von B" }
    }
}
