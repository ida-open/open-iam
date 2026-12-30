package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.Rule

/**
 * Löst die Relationspfade einer Validierung in der Transaktion [tx] auf, in der Reihenfolge ihres Ausdrucks (SPEC-460
 * Nr. 3 c) und Nr. 11). Erreicht ein Pfad eine Beziehung, die [restricted] als ruhend nennt, kommt die Lesesicht ohne
 * alle erreichten ruhenden dazu (SPEC-340 Nr. 3 d)); ohne [restricted] ruht keine.
 *
 * Grenze: Den vorgesehenen Stand zeigen [objects] und [relations]; der Aufrufer stellt ihn her.
 */
internal class ValidationReads(
    private val tx: Transaction,
    private val stands: RuleStands,
    private val objects: ObjectStoreReads,
    private val relations: RelationStore?,
    private val restricted: RestrictedRelationSource?,
    private val equality: ProtectedEquality,
) {
    fun views(stand: LoadedStand, rule: Rule, resource: ObjectInstance): ValidationViews {
        val paths = stand.validationReads[rule.ruleId].orEmpty().map { it.path }.filter { it.isNotEmpty() }.distinct()
        if (paths.isEmpty()) return ValidationViews(emptyMap(), equality = equality)
        val reads = RelationExpressionReads(tx, stands, objects, relations)
        val all = reads.resolve(resource, paths)
        val dormant = dormant(resource.tenantId, reads.pathRelations.toList())
        if (dormant.isEmpty()) return ValidationViews(all, equality = equality)
        val without = RelationExpressionReads(tx, stands, objects, relations, excluded = dormant)
        return ValidationViews(all, without.resolve(resource, paths), equality)
    }

    /**
     * Die Stände, die [rule] mit [views] liest (SPEC-402 Nr. 7 e) und f)): je `attr`-Knoten die Position am Objekt bzw.
     * an jedem Ziel des Pfads und jede durchlaufene Kantenmenge, auch eine leere, aus beiden Lesesichten.
     */
    fun stands(stand: LoadedStand, rule: Rule, resource: ObjectInstance, views: ValidationViews): Set<StandKey> =
        buildSet {
            for (read in stand.validationReads[rule.ruleId].orEmpty()) {
                if (read.path.isEmpty()) add(resource.position(read.attributeId))
                for (path in listOfNotNull(views.all[read.path], views.withoutDormant?.get(read.path))) {
                    addAll(path.edgeStands)
                    path.targets.mapTo(this) { it.position(read.attributeId) }
                }
            }
        }

    private fun dormant(tenantId: TenantId, followed: List<RelationRef>): Set<RelationRef> {
        if (restricted == null || followed.isEmpty()) return emptySet()
        val flags = restricted.restricted(tx, tenantId, followed)
        check(flags.size == followed.size)
        return followed.filterIndexedTo(mutableSetOf()) { index, _ -> flags[index] }
    }
}
