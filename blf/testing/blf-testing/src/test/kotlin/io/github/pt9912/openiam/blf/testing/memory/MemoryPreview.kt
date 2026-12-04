package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.CalculatedValuePreview
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.PreviewContract
import io.github.pt9912.openiam.blf.testing.PreviewWorld
import java.util.UUID

/**
 * Aktive Stände, Objekte mit berechnetem Attribut und Vorschau im Speicher: `score` ist `input` mal Faktor des aktiven
 * Stands des Mandanten. [defect] spielt eine Verletzung ein.
 */
class MemoryPreview(private val defect: PolicyDefect?) : PreviewWorld, CalculatedValuePreview {
    private class Entry(val input: Long, var stored: Long, val pending: Boolean)

    private val factors = LinkedHashMap<TenantId, Long>()
    private val objects = LinkedHashMap<Pair<TenantId, UUID>, Entry>()

    @Synchronized
    override fun activateStand(tenantId: TenantId, factor: Long) {
        factors.remove(tenantId)
        factors[tenantId] = factor
    }

    @Synchronized
    override fun addObject(tenantId: TenantId, objectId: UUID, input: Long, storedScore: Long, pending: Boolean) {
        objects[tenantId to objectId] = Entry(input, storedScore, pending)
    }

    @Synchronized
    override fun storedScore(tenantId: TenantId, objectId: UUID): Long? = objects[tenantId to objectId]?.stored

    @Synchronized
    override fun preview(tx: Transaction, tenantId: TenantId, change: PlannedChange): List<PreviewedValue> {
        val factor = if (defect == PolicyDefect.PREVIEW_STAND_FROM_OTHER_TENANT) factors.values.last() else
            factors.getValue(tenantId)
        val shown = ArrayList<PreviewedValue>()
        for (objectChange in change.objects) {
            val id = objectChange.after.id
            val newInput = (objectChange.after.properties.getValue(PreviewContract.INPUT) as TypedValue.Integer).value
            val tenants = if (defect == PolicyDefect.PREVIEW_AFFECTED_ACROSS_TENANTS) {
                objects.keys.filter { it.second == id }.map { it.first }
            } else {
                listOf(tenantId)
            }
            for (tenant in tenants) {
                val entry = objects[tenant to id] ?: continue
                val anyOther = defect == PolicyDefect.PREVIEW_PENDING_FROM_ANY_TENANT && anyPending(id)
                val pending = entry.pending || anyOther
                val computed = entry.input * factor
                val fromInput = entry.pending && defect != PolicyDefect.PREVIEW_PENDING_USES_STORED
                val before = if (fromInput) computed else entry.stored
                shown += PreviewedValue(
                    objectChange.after.typeId, id, PreviewContract.SCORE,
                    TypedValue.Integer(before), TypedValue.Integer(newInput * factor), pending,
                )
            }
            write(tenantId, id, newInput * factor)
        }
        return shown
    }

    private fun anyPending(id: UUID) = objects.any { it.key.second == id && it.value.pending }

    private fun write(tenantId: TenantId, id: UUID, value: Long) {
        when (defect) {
            PolicyDefect.PREVIEW_WRITES_IN_OWN_TENANT -> objects[tenantId to id]?.stored = value
            PolicyDefect.PREVIEW_WRITES_IN_ALL_TENANTS -> objects.filterKeys { it.second == id }.values.forEach {
                it.stored = value
            }
            else -> Unit
        }
    }
}
