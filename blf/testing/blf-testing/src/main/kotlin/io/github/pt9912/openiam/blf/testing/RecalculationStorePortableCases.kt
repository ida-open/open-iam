package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/** Fälle des portablen Zugangs zu den Vermerken in `PERS-CT-25` (SPEC-441 Nr. 6 i)). */
internal object RecalculationStorePortableCases {
    private const val ATTRIBUTE = "wert"
    private const val PAGE = 100

    /** Jede Wertform eines Ausgangswerts nach SPEC-001, dazu der abwesende. */
    private val forms: List<Pair<String, ObjectValue?>> = listOf(
        "abwesend" to null,
        "Text" to TypedValue.Text("t"),
        "Integer" to TypedValue.Integer(3),
        "Bool" to TypedValue.Bool(true),
        "Decimal" to ObjectValue.Decimal(BigDecimal("1.5")),
        "Date" to ObjectValue.Date(LocalDate.of(2026, 12, 13)),
        "DateTime" to ObjectValue.DateTime(Instant.parse("2026-12-13T10:00:00Z")),
        "IntegerList" to ObjectValue.IntegerList(listOf(3, 5)),
        "leere IntegerList" to ObjectValue.IntegerList(emptyList()),
        "TextList" to ObjectValue.TextList(listOf("a", "")),
        "DecimalList" to ObjectValue.DecimalList(listOf(BigDecimal("1.5"), BigDecimal("2"))),
    )

    /**
     * `PERS-CT-25` (portabler Zugang): Allein bei einem Speicher mit `PortableRecalculationBlocks` führt jeder
     * Vermerk seinen Ausgangswert in jeder Form, `putPortableBlock` ersetzt auch einen Wert außerhalb von
     * `TypedValue` bei passender `expectedVersion`, und die beiden Zugänge führen dieselben Vermerke: Der skalare
     * führt die beitragenden Aufträge unverändert und liest einen Ausgangswert außerhalb von `TypedValue` mit
     * `IllegalStateException`, nie als abwesenden.
     */
    internal fun portableBaselines(subject: RecalculationStoreSubject) = with(subject) {
        val portable = store as? PortableRecalculationBlocks ?: return@with
        val stored = forms.mapIndexed { index, (_, form) ->
            PortableRecalculationBlock(
                RecalculationBlockKey(A, recalcObject(60L + index), ATTRIBUTE), form,
                listOf(RecalculationBlockInput(recalcObject(60L + index), "eingabe", null, null, false)),
                RECALC_CAUSES, RECALC_BLOCK_JOBS, RECALC_NOW, 1,
            )
        }
        unitOfWork.inTenant(A) { tx ->
            for (block in stored) {
                oracle(portable.putPortableBlock(tx, A, block, null)) { "putPortableBlock ohne Vermerk ist false" }
            }
        }
        for ((block, entry) in stored.zip(forms)) {
            val (name, form) = entry
            val id = block.key.objectId
            oracle(read { portable, tx -> portable.findPortableBlock(tx, A, id, ATTRIBUTE) } == block) {
                "findPortableBlock führt den Ausgangswert $name nicht in seiner Form"
            }
            oracle(read { portable, tx -> portable.portableBlocksOf(tx, A, id) } == listOf(block)) {
                "portableBlocksOf führt den Ausgangswert $name nicht in seiner Form"
            }
            if (form == null || form is TypedValue) {
                oracle(blockOf(A, id, ATTRIBUTE) == block.scalar()) {
                    "findBlock führt den Ausgangswert $name nicht wie der portable Zugang"
                }
                oracle(blocksOf(A, id) == listOf(block.scalar())) {
                    "blocksOf führt den Ausgangswert $name nicht wie der portable Zugang"
                }
            } else {
                oracle(throwsIllegalState { blockOf(A, id, ATTRIBUTE) }) {
                    "findBlock mit dem Ausgangswert $name endet nicht mit IllegalStateException"
                }
                oracle(throwsIllegalState { blocksOf(A, id) }) {
                    "blocksOf mit dem Ausgangswert $name endet nicht mit IllegalStateException"
                }
            }
        }
        val listed = read { portable, tx -> portable.portableBlocks(tx, A, null, PAGE) }
            .filter { it.key.attributeId == ATTRIBUTE }
        oracle(listed.toSet() == stored.toSet() && listed.size == stored.size) {
            "portableBlocks führt nicht jeden Vermerk in der Form seines Ausgangswerts"
        }
        oracle(throwsIllegalState { blocks(A) }) {
            "blocks mit einem Ausgangswert außerhalb von TypedValue endet nicht"
        }
        replacement(portable, stored)
    }

    private fun RecalculationStoreSubject.replacement(
        portable: PortableRecalculationBlocks,
        stored: List<PortableRecalculationBlock>,
    ) {
        val list = stored.first { it.baseline is ObjectValue.IntegerList }
        val other = list.copy(baseline = ObjectValue.TextList(listOf("neu")), version = 2,
            jobs = RECALC_BLOCK_JOBS.take(1))
        val put = unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> portable.putPortableBlock(tx, A, other, 1) }
        oracle(put) { "putPortableBlock mit passender expectedVersion ersetzt einen Listenwert nicht" }
        oracle(read { _, tx -> portable.findPortableBlock(tx, A, list.key.objectId, ATTRIBUTE) } == other) {
            "putPortableBlock ersetzte den Ausgangswert nicht in seiner Form oder die Aufträge nicht"
        }
    }

    private fun <T> RecalculationStoreSubject.read(work: (PortableRecalculationBlocks, Transaction) -> T): T =
        unitOfWork.read(A) { tx -> work(store as PortableRecalculationBlocks, tx) }

    private fun PortableRecalculationBlock.scalar() = RecalculationBlock(
        key.tenantId, key.objectId, key.attributeId, baseline as TypedValue?, inputs, causes, jobs, since, version,
    )

    private fun throwsIllegalState(action: () -> Any?): Boolean =
        runCatching { action() }.exceptionOrNull() is IllegalStateException
}
