package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditBindingChange
import io.github.pt9912.openiam.blf.api.AuditSingleHolderChange
import io.github.pt9912.openiam.blf.api.AuditSingleHolderTransition
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TargetRemovalParticipant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction

internal class OperatorBindingChanges(
    private val before: Map<String, OperatorBinding>,
    private val after: Map<String, OperatorBinding>,
    private val removedIds: Set<String>,
) {
    data class Removal(val targetId: String, val bindingId: String)

    fun removals(
        tx: Transaction,
        tenantId: TenantId,
        participant: TargetRemovalParticipant?,
        targetPath: Boolean,
    ): List<Removal> {
        if (before.keys.any { it !in after && it !in removedIds }) throw InvalidOperatorBinding()
        val retainedTargets = after.values.filter { it.kind == BindingKind.TARGET }.mapNotNull { it.targetId }.toSet()
        return removedIds.sorted().flatMap { id ->
            val old = before[id]
            when {
                old?.kind == BindingKind.SOURCE -> emptyList()
                old != null -> listOf(Removal(checkNotNull(old.targetId), id))
                participant != null -> participant.targetsNaming(tx, tenantId, id).map { Removal(it, id) }
                targetPath -> throw UnavailableOperatorBinding()
                else -> emptyList()
            }
        }.filter { it.targetId !in retainedTargets }.also {
            if (it.isNotEmpty() && participant == null) throw UnavailableOperatorBinding()
        }
    }

    fun effective(removals: List<Removal>) = before != after || removals.isNotEmpty()

    fun advancesRights(removals: List<Removal>) = removals.isNotEmpty() || declarations(before) != declarations(after)

    fun audit(removals: List<Removal>): AuditBindingChange = AuditBindingChange(
        added = (after.keys - before.keys).sorted(),
        removed = ((before.keys - after.keys) + removals.map { it.bindingId }).sorted(),
        changed = (before.keys intersect after.keys).filter { before[it] != after[it] }.sorted(),
        singleHolder = (before.keys + after.keys).sorted().flatMap(::declarationChanges),
    )

    private fun declarations(bindings: Map<String, OperatorBinding>) = bindings.values
        .filter { it.singleHolder != null }.map { it.bindingId to declarationKey(it) }.toSet()

    private fun declarationKey(binding: OperatorBinding) = Triple(
        binding.targetId, binding.adapterType, binding.singleHolder?.objectClass,
    )

    private fun declarationChanges(id: String): List<AuditSingleHolderChange> {
        val old = before[id]?.takeIf { it.singleHolder != null }
        val current = after[id]?.takeIf { it.singleHolder != null }
        return when {
            old == null -> current?.let { listOf(it.entry(AuditSingleHolderTransition.DECLARED)) }.orEmpty()
            current == null -> listOf(old.entry(AuditSingleHolderTransition.WITHDRAWN))
            declarationKey(old) != declarationKey(current) -> listOf(
                old.entry(AuditSingleHolderTransition.WITHDRAWN), current.entry(AuditSingleHolderTransition.DECLARED),
            )
            old.singleHolder != current.singleHolder -> listOf(current.entry(AuditSingleHolderTransition.CHANGED))
            else -> emptyList()
        }
    }

    private fun OperatorBinding.entry(transition: AuditSingleHolderTransition): AuditSingleHolderChange {
        val declaration = checkNotNull(singleHolder)
        return AuditSingleHolderChange(
            bindingId, checkNotNull(targetId), declaration.objectClass, transition,
            declaration.justification.takeUnless { transition == AuditSingleHolderTransition.WITHDRAWN },
        )
    }
}

internal class UnavailableOperatorBinding : RuntimeException()
