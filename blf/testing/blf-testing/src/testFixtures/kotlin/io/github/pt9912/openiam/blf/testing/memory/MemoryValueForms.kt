package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import java.util.UUID

/** Eine Form je Wert: [valueForm] ist die Form im Objektzustand, unter der sie steht, [keyId] ihr eigener Schlüssel. */
internal data class ValueFormKey(
    val typeId: String, val objectId: UUID, val attributeId: String, val valueForm: String, val keyId: String,
)

/**
 * Gleichheitsformen je Wert im Speicher, neben denen des geltenden Stands (SPEC-235 Nr. 7 e), SPEC-441 Nr. 4 a)).
 * Schreiben ergänzt und lässt Vorhandenes stehen; entfernt wird allein mit dem Objekt oder dem Schlüssel.
 */
internal class MemoryValueForms(private val defect: Defect?) {
    /**
     * Ein Attribut, zu dem [equalityForms] Formen nennt, trägt in [instance] eine Form; sonst ist der Aufruf ein
     * Programmfehler vor jedem Zugriff (SPEC-441 Nr. 4 a) (1)). Die Verletzung [late] lässt die Prüfung hier aus.
     */
    fun requireValues(instance: ObjectInstance, equalityForms: Map<String, List<EqualityForm>>, late: Defect) {
        if (defect == late) return
        equalityForms.filterValues { it.isNotEmpty() }.keys.forEach { valueForm(instance, it) }
    }

    private fun valueForm(instance: ObjectInstance, attributeId: String): String =
        requireNotNull(instance.properties[attributeId] as? PseudonymizedValue) {
            "Gleichheitsformen ohne Form im Objektzustand"
        }.form

    fun write(tx: MemoryTransaction, tenant: String?, instance: ObjectInstance, attributeId: String,
        forms: List<EqualityForm>) {
        val stored = ofAttribute(tx, tenant, instance, attributeId)
        if (forms.isEmpty()) {
            if (defect == Defect.VALUE_FORMS_CLEARED_BY_EMPTY) stored.forEach(tx::remove)
            return
        }
        val value = valueForm(instance, attributeId)
        if (defect == Defect.VALUE_FORMS_DROPPED) return
        if (defect == Defect.VALUE_FORMS_FIRST_MUTATION_ONLY && stored.any { it.form().valueForm == value }) return
        when (defect) {
            Defect.VALUE_FORMS_EARLIER_REMOVED -> stored.filter { it.form().valueForm != value }.forEach(tx::remove)
            Defect.VALUE_FORMS_SAME_VALUE_REPLACED -> stored.filter { it.form().valueForm == value }.forEach(tx::remove)
            else -> Unit
        }
        for (form in forms) {
            val under = if (defect == Defect.VALUE_FORMS_UNDER_OWN_FORM) form.form else value
            val key = Key(KIND, tenant, ValueFormKey(instance.typeId, instance.id, attributeId, under, form.keyId))
            if (tx.get(key) == null) tx.put(key, form)
        }
    }

    /** Entfernt höchstens [limit] Formen des Schlüssels [keyId]; [tenant] `null` meint jeden Mandanten. */
    fun removeKey(tx: MemoryTransaction, tenant: String?, typeId: String, attributeId: String, keyId: String,
        limit: Int): Int {
        if (defect == Defect.REMOVE_FORMS_SKIPS_VALUES) return 0
        val rows = tx.entries(KIND).keys.filter { key ->
            val own = key.form()
            (tenant == null || key.tenant == tenant) && own.typeId == typeId && own.attributeId == attributeId &&
                when (defect) {
                    Defect.REMOVE_FORMS_ALL_KEYS -> true
                    Defect.REMOVE_FORMS_BY_VALUE_FORM -> own.valueForm.startsWith("D1.$keyId.")
                    else -> own.keyId == keyId
                }
        }.take(limit)
        rows.forEach(tx::remove)
        return rows.size
    }

    /** Entfernt die Formen aller Werte von [erased]; die Verletzung [kept] lässt sie stehen. */
    fun removeObject(tx: MemoryTransaction, tenant: String?, erased: ObjectKey, kept: Defect) {
        if (defect == kept) return
        tx.entries(KIND).keys.filter { key ->
            key.tenant == tenant && key.form().let { it.typeId == erased.typeId && it.objectId == erased.objectId }
        }.forEach(tx::remove)
    }

    private fun ofAttribute(tx: MemoryTransaction, tenant: String?, instance: ObjectInstance, attributeId: String) =
        tx.entries(KIND).keys.filter { key ->
            val own = key.form()
            key.tenant == tenant && own.typeId == instance.typeId && own.objectId == instance.id &&
                own.attributeId == attributeId
        }

    private fun Key.form() = id as ValueFormKey

    companion object {
        const val KIND = "object-value-forms"
    }
}
