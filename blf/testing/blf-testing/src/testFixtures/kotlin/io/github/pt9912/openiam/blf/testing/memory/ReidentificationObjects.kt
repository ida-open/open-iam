package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.TenantId
import java.util.UUID

/** Ein Objekt der Fixture von `ReidentificationPort`: Klartexte je Attribut, stabile und verlorene Attribute. */
internal class StoredGrantObject(
    val tenantId: TenantId,
    val ref: GrantObject,
    val clear: Map<String, String>,
    val stable: Set<String>,
) {
    /** Die Attribute, deren Tresoreintrag fehlt oder deren Schlüssel vernichtet ist (SPEC-239 Nr. 4 a)). */
    val lost: MutableSet<String> = HashSet()

    /** Wahr, wenn das Objekt gelöscht ist: Ein `request` darauf findet es nicht. */
    var deleted = false
}

/** Die Objekte, die `ReidentificationFixture` herstellt, mit Löschen und Suche. */
internal class ReidentificationObjects {
    private val all = ArrayList<StoredGrantObject>()
    private var counter = 0L

    fun tokenized(tenantId: TenantId, plain: Map<String, String>) = add(tenantId, plain, emptySet())

    fun stable(tenantId: TenantId, attributeId: String, plain: String) =
        add(tenantId, mapOf(attributeId to plain), setOf(attributeId))

    fun mixed(tenantId: TenantId, tokenized: Map<String, String>, stable: Map<String, String>) =
        add(tenantId, tokenized + stable, stable.keys.toSet())

    private fun add(tenantId: TenantId, clear: Map<String, String>, stable: Set<String>): GrantObject {
        val ref = GrantObject("contract-type", UUID(5L, ++counter))
        all += StoredGrantObject(tenantId, ref, clear, stable)
        return ref
    }

    /** Das Objekt [ref], auch ein gelöschtes: Freigaben bestehen nach dem Löschen weiter. */
    fun of(ref: GrantObject) = all.first { it.ref == ref }

    /** Das vorhandene Objekt [ref] des Mandanten [tenantId]; [anyTenant] sucht in jedem Mandanten. */
    fun find(tenantId: TenantId, ref: GrantObject, anyTenant: Boolean) =
        all.firstOrNull { !it.deleted && (anyTenant || it.tenantId == tenantId) && it.ref == ref }

    fun delete(ref: GrantObject) = all.filter { it.ref == ref }.forEach { it.deleted = true }

    /** Wahr, wenn das Objekt [ref] im Mandanten [tenantId] nicht vorhanden ist. */
    fun isGone(tenantId: TenantId, ref: GrantObject) = find(tenantId, ref, anyTenant = false) == null

    /** Wahr, wenn `request` die angeforderten Attribute als stabil abweist, nach der Lesart der Verletzung. */
    fun rejectsAsStable(target: StoredGrantObject, attributeIds: List<String>, defect: PseudonymDefect?) =
        when (defect) {
            PseudonymDefect.REID_STABLE_REIDENTIFIED, PseudonymDefect.REID_STABLE_AT_EXECUTE -> false
            PseudonymDefect.REID_STABLE_ALL_ONLY -> attributeIds.all { it in target.stable }
            PseudonymDefect.REID_STABLE_BY_OBJECT -> target.stable.isNotEmpty()
            else -> attributeIds.any { it in target.stable }
        }
}
