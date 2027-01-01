package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect.*

/**
 * Zwei `MutationGuard` am Speicher-Double, die jede Änderung zulassen und festhalten (SPEC-366 Nr. 1 a)). Grenze: Sie
 * erhalten allein Objektänderungen aus `create` und `update`, ohne Beziehungen und Gleichheitsformen; Löschen und
 * Beziehungsbefehle rufen sie nicht.
 */
internal class MemoryObjectGuards(private val w: ObjectWorld) {
    private val seen = List(2) { mutableListOf<MutationChange>() }

    /** Ob der Vergleich ein Ergebnis liefert. */
    var compares = false

    fun changes(): List<List<MutationChange>> = seen.map { it.toList() }

    /** [written] trägt die neuen Formen, [properties] die Angaben des Befehls. */
    fun check(before: ObjectInstance?, written: ObjectInstance, properties: Map<String, ObjectValue?>) {
        val clear = properties.filterKeys { it in w.pseudonyms.modes(written.typeId) }
            .mapNotNull { (id, value) -> (value as? TypedValue.Text)?.let { id to it } }.toMap()
        val equality = if (compares && before != null) equality(before, written, clear) else emptyMap()
        val equal = equality.filterValues { it }.keys
        val kept = if (w.d(CMD_GUARD_SEES_NEW_FORM_FOR_EQUAL)) emptySet() else equal
        val forms = written.properties + kept.associateWith { checkNotNull(before).properties.getValue(it) }
        val visible = if (w.d(CMD_GUARD_OMITS_UNNAMED)) forms - (w.pseudonyms.modes(written.typeId).keys - clear.keys)
            else forms
        val compared = when {
            w.d(CMD_GUARD_NAMES_UNCOMPARED) -> clear.keys
            w.d(CMD_GUARD_OMITS_DIFFERENT) -> equal
            else -> equality.keys
        }
        val reference = MutationObjectReference(written.typeId, written.id)
        seen.forEachIndexed { index, changes ->
            val exposes = w.d(CMD_GUARD_SEES_CLEAR_TEXT) || (index > 0 && w.d(CMD_GUARD_SECOND_SEES_CLEAR_TEXT))
            val after = written.copy(properties = if (exposes) visible + clear else visible)
            changes += MutationChange(
                objects = listOf(PlannedObjectChange(before, after, emptyMap())),
                comparedPseudonymAttributes = if (compared.isEmpty()) emptyMap() else mapOf(reference to compared),
            )
        }
    }

    /** Die Verletzung ruft die Wächter vor der Formbildung, auch wenn diese scheitert. */
    fun checkUnformed() {
        if (w.d(CMD_GUARD_BEFORE_PSEUDONYMIZATION)) seen.forEach { it += MutationChange() }
    }

    private fun equality(
        before: ObjectInstance, written: ObjectInstance, clear: Map<String, TypedValue.Text>,
    ): Map<String, Boolean> = clear.mapNotNull { (id, plain) ->
        val stored = before.properties[id] as? PseudonymizedValue ?: return@mapNotNull null
        val context = AttributeContext(before.tenantId, before.typeId, id)
        id to (stored == written.properties[id] || w.pseudonyms.isStableForm(context, stored, plain.value))
    }.toMap()
}
