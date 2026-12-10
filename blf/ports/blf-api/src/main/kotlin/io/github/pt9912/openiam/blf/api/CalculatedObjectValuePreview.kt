package io.github.pt9912.openiam.blf.api

/** Vorschau aller portablen Objektwerte (SPEC-388 Nr. 1 d)). */
interface CalculatedObjectValuePreview : CalculatedValuePreview {
    fun previewObjectValues(
        tx: Transaction, tenantId: TenantId, change: PlannedChange, selection: PreviewSelection,
    ): ObjectValuePreviewResult

    override fun preview(
        tx: Transaction, tenantId: TenantId, change: PlannedChange, selection: PreviewSelection,
    ): PreviewResult = when (val result = previewObjectValues(tx, tenantId, change, selection)) {
        is ObjectValuePreviewResult.Values -> result.legacy()
        ObjectValuePreviewResult.MissingInput -> PreviewResult.MissingInput
        ObjectValuePreviewResult.LimitExceeded -> PreviewResult.LimitExceeded
    }

    private fun ObjectValuePreviewResult.Values.legacy(): PreviewResult {
        val converted = entries.map { entry ->
            val all = entry.all.scalar() ?: return PreviewResult.MissingInput
            val active = entry.withoutDormant.scalar() ?: return PreviewResult.MissingInput
            PreviewedValue(entry.ref, all, active, entry.pending)
        }
        return PreviewResult.Values(converted, effort)
    }

    private fun ObjectPreviewValues.scalar(): PreviewValues? {
        val left = before as? TypedValue
        val right = after as? TypedValue
        if ((before != null && left == null) || (after != null && right == null)) return null
        return PreviewValues(left, right)
    }
}

sealed interface ObjectValuePreviewResult {
    data class Values(val entries: List<PreviewedObjectValue>, val effort: Long) : ObjectValuePreviewResult
    data object MissingInput : ObjectValuePreviewResult
    data object LimitExceeded : ObjectValuePreviewResult
}

data class PreviewedObjectValue(
    val ref: CalculatedObjectAttributeRef,
    val all: ObjectPreviewValues,
    val withoutDormant: ObjectPreviewValues,
    val pending: Boolean,
)

/** Abwesende und unbestimmte Objektwerte behalten ihre Form. */
data class ObjectPreviewValues(val before: ObjectValue?, val after: ObjectValue?)
