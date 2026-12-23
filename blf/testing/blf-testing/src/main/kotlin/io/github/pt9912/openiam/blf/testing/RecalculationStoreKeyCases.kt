package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/** Die Fälle `PERS-CT-24` bis `PERS-CT-26` von `RecalculationStore` (SPEC-441 Nr. 6 und Nr. 9). */
internal object RecalculationStoreKeyCases {
    private val O1 = recalcObject(1)
    private val WIDE = "～"
    private val EMOJI = "😀"
    private val FUTURE = RECALC_NOW.plusSeconds(3600)

    private fun job(
        tenant: TenantId,
        id: Long,
        status: RecalculationStatus,
        jobId: UUID = contractId(id),
        rules: RuleVersion = RECALC_RULES,
    ) = recalcJob(tenant, id, status, FUTURE, null, 1, 507, jobId, rules)

    /**
     * `PERS-CT-24`: `countPending` zählt `PENDING`, `countQuarantined` `QUARANTINED`, `IN_PROGRESS` keinen von beiden;
     * `unfinished` nennt `PENDING`, `IN_PROGRESS` und `QUARANTINED`, nicht `COMPLETED` und `DISCARDED`; `list` ohne
     * `status` nennt jeden Zustand aufsteigend nach `jobId`, mit `status` allein diesen; `completeJob` nimmt die
     * Kennung aus `jobs` jedes Eintrags, ein Eintrag mit leerer Liste entfällt, kein Auftrag ändert sich.
     */
    internal fun countsAndCompletion(subject: RecalculationStoreSubject) = with(subject) {
        val running = job(A, 401, RecalculationStatus.IN_PROGRESS)
        val quarantined = job(A, 402, RecalculationStatus.QUARANTINED)
        val completed = job(A, 403, RecalculationStatus.COMPLETED)
        val discarded = job(A, 404, RecalculationStatus.DISCARDED)
        val pending = job(A, 405, RecalculationStatus.PENDING)
        val otherRules = job(A, 406, RecalculationStatus.PENDING, highId(406), RECALC_OTHER_RULES)
        val inB = job(B, 407, RecalculationStatus.PENDING)
        insertAll(jobs = listOf(otherRules, discarded, inB, pending, running, completed, quarantined))
        val all = listOf(running, quarantined, completed, discarded, pending, otherRules)
        oracle(pendingCount(A) == mapOf(RECALC_RULES to 1L, RECALC_OTHER_RULES to 1L)) {
            "countPending nennt ${pendingCount(A)} statt je einen Auftrag in PENDING"
        }
        oracle(quarantinedCount(A) == mapOf(RECALC_RULES to 1L)) { "countQuarantined nennt ${quarantinedCount(A)}" }
        oracle(pendingCount(B) == mapOf(RECALC_RULES to 1L) && quarantinedCount(B).isEmpty()) {
            "countPending oder countQuarantined unter B weicht ab"
        }
        val open = unfinished(A, recalcObject(7))
        oracle(open.size == 4 && open.toSet() == setOf(running, quarantined, pending, otherRules)) {
            "unfinished nennt nicht genau PENDING, IN_PROGRESS und QUARANTINED"
        }
        oracle(list(A) == all) { "list ohne status nennt nicht jeden Zustand aufsteigend nach jobId" }
        oracle(list(A, RecalculationStatus.DISCARDED) == listOf(discarded)) { "list mit status DISCARDED weicht ab" }
        oracle(list(A, RecalculationStatus.COMPLETED) == listOf(completed)) { "list mit status COMPLETED weicht ab" }
        completion(all, pending.jobId, running.jobId)
    }

    private fun RecalculationStoreSubject.completion(jobsBefore: List<RecalculationJob>, first: UUID, second: UUID) {
        val object7 = recalcObject(7)
        val both = openCause(A, 51, object7, "a", jobs = listOf(first, second))
        val onlyFirst = openCause(A, 52, object7, "b", jobs = listOf(first))
        val without = openCause(A, 53, object7, "c")
        insertAll(causes = listOf(both, onlyFirst, without))
        fun complete(id: UUID) = unitOfWork.inTenant(A) { tx -> store.completeJob(tx, A, id) }
        fun state() = openCausesOf(A, object7).toSet()
        complete(first)
        val expected = setOf(both.copy(jobs = listOf(second)), without)
        oracle(state() == expected) {
            "completeJob nimmt die Kennung nicht aus jedem Eintrag oder lässt einen leeren stehen"
        }
        complete(first)
        oracle(state() == expected) { "die Wiederholung von completeJob wirkte" }
        complete(contractId(499))
        oracle(state() == expected) { "completeJob einer unbekannten Kennung wirkte" }
        complete(second)
        oracle(state() == setOf(without)) { "completeJob des letzten Auftrags ließ den Eintrag stehen" }
        oracle(list(A) == jobsBefore) { "completeJob änderte einen Auftrag oder entfernte ihn" }
    }

    /**
     * `PERS-CT-25` (Eingänge): `addOpenCause` eines geführten Schlüssels ist ohne Wirkung; `unattachedCauses` ordnet
     * nach `(changeId, objectId, attributeId, relationTypeId, targetId)` (Kennung vorzeichenlos, Text als UTF-8,
     * fehlendes Feld zuerst), nennt jeden Eintrag einmal, auch Einträge, die sich allein in `objectId`,
     * `relationTypeId` oder `targetId` unterscheiden, und beginnt hinter `after`, auch wenn der nichts mehr trägt.
     */
    internal fun openEntryKeys(subject: RecalculationStoreSubject) = with(subject) {
        val c00 = byteId(0x00, 1)
        val named = openCauseOf(A, c00, O1, "name")
        val missing = openCauseOf(A, c00, O1, null)
        val wide = openCauseOf(A, c00, O1, WIDE)
        val emoji = openCauseOf(A, c00, O1, EMOJI)
        val withRelation = openCauseOf(A, c00, O1, "name", "rel")
        val lowTarget = openCauseOf(A, c00, O1, "name", "rel", contractId(5))
        val highTarget = openCauseOf(A, c00, O1, "name", "rel", highId(5))
        val otherObject = openCauseOf(A, c00, recalcObject(2), "name")
        val e7f = openCauseOf(A, byteId(0x7f, 1), O1, "name")
        val e80 = openCauseOf(A, byteId(0x80, 1), O1, "name")
        val eff = openCauseOf(A, byteId(0xff, 1), O1, "name")
        insertAll(
            causes = listOf(
                eff, otherObject, emoji, highTarget, named, e80, wide, withRelation, e7f, lowTarget, missing,
            ),
        )
        unitOfWork.inTenant(A) { tx -> store.addOpenCause(tx, A, named.copy(causeVersion = 9, eventId = null)) }
        val expected = listOf(
            missing, named, withRelation, lowTarget, highTarget, wide, emoji, otherObject, e7f, e80, eff,
        )
        val stored = openCausesOf(A, O1, recalcObject(2))
        oracle(stored.size == 11 && stored.toSet() == expected.toSet()) {
            "addOpenCause eines geführten Schlüssels legte einen Eintrag an oder änderte ihn"
        }
        oracle(unattached(A) == expected) {
            "unattachedCauses ordnet nicht nach dem Schlüssel: ${unattached(A).map { it.attributeId }}"
        }
        oracle(unattached(A, null, 2) == expected.take(2)) { "unattachedCauses mit limit 2 weicht ab" }
        for (size in listOf(2, 3)) {
            val pages = collectPages<OpenInputCause>("unattachedCauses", size) { after, n -> unattached(A, after, n) }
            oracle(pages == expected) { "unattachedCauses in Seiten zu $size nennt nicht jeden Eintrag genau einmal" }
        }
        unitOfWork.inTenant(A) { tx -> store.attachJobs(tx, A, c00, listOf(contractId(7))) }
        oracle(unattached(A, named) == listOf(e7f, e80, eff)) {
            "unattachedCauses beginnt mit einem after ohne Eintrag nicht hinter der nächstgrößeren Position"
        }
        oracle(unattached(A, e7f) == listOf(e80, eff)) { "unattachedCauses beginnt nicht hinter after" }
    }

    /**
     * `PERS-CT-25` (Vermerke): `blocks` ordnet nach `(objectId, attributeId)` wie die Einträge, jeder Vermerk einmal,
     * nach `after` auch ohne Vermerk dahinter; `putBlock` ohne `expectedVersion` ist bei bestehendem Vermerk `false`,
     * mit veralteter `expectedVersion` und ohne Vermerk `false` ohne Wirkung, mit passender ersetzt es jedes Feld.
     */
    internal fun blockKeys(subject: RecalculationStoreSubject) = with(subject) {
        val o00 = byteId(0x00, 1)
        val mail = recalcBlock(A, o00, "mail")
        val name = recalcBlock(A, o00, "name")
        val wide = recalcBlock(A, o00, WIDE)
        val emoji = recalcBlock(A, o00, EMOJI)
        val b7f = recalcBlock(A, byteId(0x7f, 1), "name")
        val b80 = recalcBlock(A, byteId(0x80, 1), "name")
        val bff = recalcBlock(A, byteId(0xff, 1), "name")
        insertAll(blocks = listOf(bff, emoji, name, b80, wide, b7f, mail))
        val expected = listOf(mail, name, wide, emoji, b7f, b80, bff)
        oracle(blocks(A) == expected) { "blocks ordnet nicht nach dem Schlüssel: ${blocks(A).map { it.attributeId }}" }
        oracle(blocks(A, null, 2) == expected.take(2)) { "blocks mit limit 2 weicht ab" }
        for (size in listOf(2, 3)) {
            val pages = collectPages<RecalculationBlock>("blocks", size) { after, n -> blocks(A, after, n) }
            oracle(pages == expected) { "blocks in Seiten zu $size nennt nicht jeden Vermerk genau einmal" }
        }
        unitOfWork.inTenant(A) { tx -> oracle(store.removeBlock(tx, A, o00, "name", 1)) { "removeBlock ist false" } }
        oracle(blocks(A, name) == expected.drop(2)) { "blocks beginnt mit einem after ohne Vermerk nicht dahinter" }
        replacement(b7f)
    }

    private fun RecalculationStoreSubject.replacement(stored: RecalculationBlock) {
        fun put(block: RecalculationBlock, expected: Long?) =
            unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> store.putBlock(tx, A, block, expected) }
        val other = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val changed = stored.copy(
            baseline = TypedValue.Text("neu"),
            inputs = listOf(RecalculationBlockInput(O1, "x", "rel", contractId(77), true)),
            causes = other,
            jobs = listOf(RecalculationBlockJob(contractId(83), other)),
            since = RECALC_NOW.plusSeconds(5),
            version = 2,
        )
        oracle(!put(changed, null)) { "putBlock ohne expectedVersion bei bestehendem Vermerk ist true" }
        oracle(blockOf(A, stored.objectId, stored.attributeId) == stored) {
            "putBlock ohne expectedVersion änderte den Vermerk"
        }
        oracle(!put(changed, 7)) { "putBlock mit veralteter expectedVersion ist true" }
        oracle(blockOf(A, stored.objectId, stored.attributeId) == stored) {
            "putBlock mit veralteter expectedVersion wirkte"
        }
        val missing = recalcBlock(A, recalcObject(9), "x", 2)
        oracle(!put(missing, 1)) { "putBlock mit expectedVersion ohne Vermerk ist true" }
        oracle(blockOf(A, missing.objectId, "x") == null) { "putBlock mit expectedVersion ohne Vermerk legte einen an" }
        oracle(put(changed, 1)) { "putBlock mit passender expectedVersion ist false" }
        oracle(blockOf(A, stored.objectId, stored.attributeId) == changed) {
            "putBlock ersetzte nicht jedes Feld unverändert"
        }
    }

    /**
     * `PERS-CT-26`: `eraseTenant` zählt Aufträge, Aktivierungsaufträge, offene Einträge und Vermerke als je einen
     * Datensatz (nicht die Kennungen in `jobs` und `inputs` und nicht die Aufträge eines Vermerks), 6 Zeilen mit
     * `limit` 4 ergeben 4, 2, 0; keine Zeile bleibt halb stehen, B ändert sich nicht.
     */
    internal fun eraseCounts(subject: RecalculationStoreSubject) = with(subject) {
        val twoJobs = openCause(A, 61, recalcObject(21), "a", jobs = listOf(contractId(1), contractId(2)))
        val withoutJobs = openCause(A, 62, recalcObject(22), "b")
        val block = recalcBlock(A, recalcObject(23), "name").copy(
            inputs = listOf(
                RecalculationBlockInput(recalcObject(24), "a", null, null, false),
                RecalculationBlockInput(recalcObject(25), "b", null, null, true),
            ),
        )
        insertAll(
            listOf(recalcJob(A, 421), recalcJob(A, 422)),
            listOf(twoJobs, withoutJobs),
            listOf(activation(A, OBJECT_TYPE, 26)),
            listOf(block),
        )
        insertAll(
            jobs = listOf(recalcJob(B, 423)),
            causes = listOf(openCause(B, 63, recalcObject(21))),
            blocks = listOf(recalcBlock(B, recalcObject(23), "name")),
        )
        val beforeB = stand(B)
        val counts = List(3) {
            val erased = unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> store.eraseTenant(tx, A, 4) }
            val now = stand(A)
            oracle(now.causes.none { it.jobs?.isEmpty() == true } && now.blocks.none { it.inputs.isEmpty() }) {
                "eraseTenant ließ einen Eintrag ohne Kennungen oder einen Vermerk ohne Eingaben stehen"
            }
            erased
        }
        oracle(counts == listOf(4, 2, 0)) { "eraseTenant mit limit 4 nannte $counts statt [4, 2, 0]" }
        oracle(stand(A) == RecalculationStand(emptyList(), emptySet(), emptySet(), emptySet())) {
            "eraseTenant ließ Datensätze von A stehen"
        }
        oracle(stand(B) == beforeB) { "eraseTenant unter A änderte B" }
    }
}
