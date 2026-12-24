package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.TenantId

/**
 * `valueEqualityForms` der Lesesicht im Speicher (SPEC-388 Nr. 7 b)): Objekt und Formen liest jeder Abruf aus dem Stand
 * der Transaktion [tx] samt ihren eigenen Schreibvorgängen. Ohne [tenant] besteht kein Objekt.
 */
internal class MemoryValueFormsView(
    private val tx: MemoryTransaction,
    private val tenant: TenantId?,
    private val defect: PolicyDefect?,
) {
    private val atCreation = if (defect == PolicyDefect.VIEW_VALUE_FORMS_STALE) rows() else null

    private fun rows() = tx.entries(MemoryValueForms.KIND)

    fun read(attribute: FormsKey, form: String): List<EqualityForm>? {
        if (!exists(attribute)) {
            return if (defect == PolicyDefect.VIEW_VALUE_FORMS_MISSING_AS_EMPTY) emptyList() else null
        }
        if (defect == PolicyDefect.VIEW_VALUE_FORMS_OF_CURRENT) return current(attribute)
        val found = (atCreation ?: rows()).filter { (key, _) ->
            val own = key.id as ValueFormKey
            owns(key) && own.typeId == attribute.typeId && own.valueForm == form &&
                (own.objectId == attribute.objectId || defect == PolicyDefect.VIEW_VALUE_FORMS_IGNORE_OBJECT) &&
                (own.attributeId == attribute.attributeId || defect == PolicyDefect.VIEW_VALUE_FORMS_IGNORE_ATTRIBUTE)
        }.values.map { it as EqualityForm }
        return if (defect == PolicyDefect.VIEW_VALUE_FORMS_UNSORTED) found else found.sortedBy { it.keyId }
    }

    private fun exists(attribute: FormsKey) = tx.entries("object").keys.any { key ->
        val own = key.id as ObjectKey
        val anyTenant = defect == PolicyDefect.VIEW_VALUE_FORMS_OBJECT_IGNORES_TENANT ||
            defect == PolicyDefect.VIEW_VALUE_FORMS_PLAIN_ATTRIBUTE_IGNORES_TENANT && plain(attribute)
        (anyTenant || key.tenant == tenant?.value) && tenant != null && own.objectId == attribute.objectId &&
            (own.typeId == attribute.typeId || defect == PolicyDefect.VIEW_VALUE_FORMS_IGNORE_TYPE)
    }

    private fun plain(attribute: FormsKey) =
        rows().keys.none { (it.id as ValueFormKey).attributeId == attribute.attributeId }

    private fun owns(key: Key) = key.tenant == tenant?.value || defect == PolicyDefect.VIEW_VALUE_FORMS_IGNORE_TENANT

    private fun current(attribute: FormsKey) =
        (tx.get(Key("object-forms", tenant?.value, attribute)) as List<*>?).orEmpty().map { it as EqualityForm }
            .sortedBy { it.keyId }
}
