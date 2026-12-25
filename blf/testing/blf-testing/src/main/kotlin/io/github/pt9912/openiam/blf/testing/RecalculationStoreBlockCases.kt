package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Die Vermerke von `RecalculationStore` (SPEC-441 Nr. 6, SPEC-386 Nr. 9 a)), geprüft unter `PERS-CT-12` und
 * `PERS-CT-25`.
 */
internal object RecalculationStoreBlockCases {
    private val O1 = recalcObject(1)
    private val O2 = recalcObject(2)
    private val O3 = recalcObject(3)

    /**
     * `findBlock` und `blocksOf` nennen allein den Vermerk des Objekts und Attributs; `blocks` nennt jeden genau
     * einmal, auch in Seiten; `putBlock` ersetzt allein bei passender `version`, `removeBlock` entfernt allein bei
     * passender `version` und allein das genannte Attribut.
     */
    internal fun blocksCompareAndSet(subject: RecalculationStoreSubject) = with(subject) {
        val name = recalcBlock(A, O1, "name")
        val mail = recalcBlock(A, O1, "mail", baseline = "m")
        val other = recalcBlock(A, O2, "name")
        val inB = recalcBlock(B, O1, "name", baseline = "b")
        insertAll(blocks = listOf(other, name, inB, mail))
        reads(name, mail, other, inB)
        val replaced = name.copy(version = 2, baseline = null)
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.putBlock(tx, A, replaced, 5)) { "putBlock mit veralteter version ist true" }
        }
        oracle(blockOf(A, O1, "name") == name) { "putBlock mit veralteter version änderte den Vermerk" }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.putBlock(tx, A, replaced, 1)) { "putBlock mit passender version ist false" }
        }
        oracle(blockOf(A, O1, "name") == replaced) { "putBlock mit passender version ersetzte den Vermerk nicht" }
        removal(replaced, mail, other, inB)
    }

    /**
     * `removeBlock` ist ein Compare-and-Set (`PERS-CT-25`): mit veralteter `version` `false` ohne Wirkung, mit
     * passender `true`, danach ohne Vermerk `false`. Ein zweiter Vermerk desselben Objekts bleibt dabei unverändert;
     * am Ende führt der Bestand keinen der beiden.
     */
    internal fun removalComparesVersion(subject: RecalculationStoreSubject) = with(subject) {
        val block = recalcBlock(A, O1, "name").copy(version = 2)
        val second = recalcBlock(A, O1, "mail").copy(version = 2)
        insertAll(blocks = listOf(block, second))
        fun remove(expected: Long, attributeId: String = "name") =
            unitOfWork.execute(tenantScope(A)) { tx -> store.removeBlock(tx, A, O1, attributeId, expected) }
        oracle(!remove(1)) { "removeBlock mit veralteter version ist true" }
        oracle(blockOf(A, O1, "name") == block) { "removeBlock mit veralteter version änderte den Vermerk" }
        oracle(remove(2)) { "removeBlock mit passender version ist false" }
        oracle(blockOf(A, O1, "name") == null) { "removeBlock mit passender version ließ den Vermerk stehen" }
        oracle(!remove(2)) { "removeBlock ohne Vermerk ist true" }
        oracle(blocksOf(A, O1) == listOf(second)) { "removeBlock änderte den zweiten Vermerk des Objekts" }
        oracle(remove(2, "mail")) { "removeBlock des zweiten Vermerks ist false" }
    }

    private fun RecalculationStoreSubject.reads(
        name: RecalculationBlock,
        mail: RecalculationBlock,
        other: RecalculationBlock,
        inB: RecalculationBlock,
    ) {
        oracle(blockOf(A, O1, "name") == name && blockOf(A, O1, "mail") == mail && blockOf(A, O2, "name") == other) {
            "findBlock nennt nicht den Vermerk des Objekts und Attributs"
        }
        oracle(blockOf(A, O3, "name") == null && blockOf(A, O1, "fehlt") == null) {
            "findBlock nennt einen Vermerk, den es nicht gibt"
        }
        oracle(blockOf(B, O1, "name") == inB) { "findBlock unter B nennt nicht den Vermerk von B" }
        oracle(blocksOf(A, O1).toSet() == setOf(name, mail) && blocksOf(A, O1).size == 2) {
            "blocksOf nennt nicht allein das Objekt"
        }
        oracle(blocksOf(A, O2) == listOf(other) && blocksOf(A, O3).isEmpty()) { "blocksOf weicht ab" }
        for (size in listOf(1, 2)) {
            val pages = collectPages<RecalculationBlock>("blocks", size) { after, n -> blocks(A, after, n) }
            oracle(pages.size == 3 && pages.toSet() == setOf(name, mail, other)) {
                "blocks in Seiten zu $size nennt nicht jeden Vermerk genau einmal"
            }
        }
        oracle(blocks(A, null, 3).size == 3 && blocks(A, null, 2).size == 2) { "blocks mit limit weicht ab" }
        oracle(blocks(B) == listOf(inB)) { "blocks unter B nennt nicht allein B" }
    }

    private fun RecalculationStoreSubject.removal(
        replaced: RecalculationBlock,
        mail: RecalculationBlock,
        other: RecalculationBlock,
        inB: RecalculationBlock,
    ) {
        fun remove(expected: Long, present: Boolean) = unitOfWork.inTenant(A) { tx ->
            val removed = store.removeBlock(tx, A, O1, "name", expected)
            oracle(removed == (present && expected == replaced.version)) {
                "removeBlock mit version $expected nannte $removed"
            }
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.removeBlock(tx, A, O2, "name", other.version)) { "removeBlock mit passender version false" }
        }
        oracle(blockOf(A, O2, "name") == null && blockOf(A, O1, "name") == replaced) {
            "removeBlock entfernte nicht allein den Vermerk des genannten Objekts"
        }
        remove(1, true)
        oracle(blockOf(A, O1, "name") == replaced) { "removeBlock mit veralteter version entfernte den Vermerk" }
        remove(2, true)
        oracle(blockOf(A, O1, "name") == null) { "removeBlock mit passender version ließ den Vermerk stehen" }
        oracle(blocksOf(A, O1) == listOf(mail)) { "removeBlock entfernte nicht allein das genannte Attribut" }
        remove(2, false)
        oracle(blockOf(B, O1, "name") == inB) { "removeBlock unter A änderte den Vermerk von B" }
    }
}
