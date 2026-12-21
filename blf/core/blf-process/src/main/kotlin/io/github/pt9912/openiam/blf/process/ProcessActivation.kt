package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.PackageLoad
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.time.Instant

/** Persistente Wirkbeginne und Abbruchfestlegungen. Aktivierung und Ausführung verwenden die Katalogsperre. */
internal class ProcessActivation(
    private val records: RecordStore,
    private val catalog: CatalogView,
    private val groupSize: Int,
) {
    fun activated(
        tx: Transaction, tenantId: TenantId, stand: RuleStandContent, activatedAt: Instant,
        actor: Actor, causes: CauseSet,
    ) {
        val ref = stand.stand
        val packageContent = PackageLoad.read(
            stand.canonical, RejectedStand(ref.packageId, ref.version, ref.digest), null,
        ).content
        val current = packageContent.processes.mapTo(mutableSetOf()) { it.id }
        var query = RecordQuery(equals = listOf(text(ref.packageId)), limit = groupSize)
        do {
            val page = records.find(tx, tenantId, EFFECTIVE, query)
            page.records.forEach { row ->
                val id = value(row, "definition_id")
                if (!current.remove(id)) {
                    val key = listOf(text(ref.packageId), text(id))
                    if (!records.delete(tx, tenantId, EFFECTIVE, key, row)) conflict()
                }
            }
            query = query.copy(after = page.next)
        } while (query.after != null)
        current.forEach { id ->
            records.insert(tx, tenantId, EFFECTIVE, Record(mapOf(
                "package_id" to text(ref.packageId), "definition_id" to text(id),
                "effective_from" to text(activatedAt.toString()),
            )))
        }
        val abortCauses = CauseSet.of(setOf(CauseOrigin.PROCESS_ABORT), causes.actors, causes.unknown)
        packageContent.processAborts.distinct().forEach { id ->
            records.insert(tx, tenantId, ABORT, Record(mapOf(
                "package_id" to text(ref.packageId), "definition_id" to text(id),
                "below_sequence" to TypedValue.Integer(ref.sequence), "activated_at" to text(activatedAt.toString()),
                "actor_issuer" to text(actor.issuer), "actor_principal_id" to text(actor.principalId),
                "causes" to text(CauseSetCodec.write(abortCauses)), "pending" to text("PENDING"),
            )))
        }
    }

    /** Kontinuierlicher Wirkbeginn der aktiven Prozesskennung (SPEC-005 Nr. 6). */
    fun effective(tx: Transaction, tenantId: TenantId, packageId: String, definitionId: String, occurredAt: Instant): Boolean {
        val row = records.get(tx, tenantId, EFFECTIVE, listOf(text(packageId), text(definitionId)), LockMode.NONE)
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "$packageId/$definitionId: Wirkbeginn fehlt")
        return occurredAt >= Instant.parse(value(row, "effective_from"))
    }

    /** Erster für den gebundenen Stand maßgeblicher Abbruch (SPEC-005 Nr. 4 a)). */
    fun abortFor(tx: Transaction, instance: ProcessInstance): Abort? {
        val prefix = listOf(text(instance.packageId), text(instance.definitionId))
        if (records.find(tx, instance.tenantId, ABORT, RecordQuery(equals = prefix, limit = 1)).records.isEmpty()) return null
        val bound = catalog.standContent(tx, instance.tenantId, instance.packageId, instance.definitionVersion)?.stand
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "${instance.packageId}: Stand fehlt")
        if (bound.digest != instance.packageDigest) {
            throw RejectedRulePackageLoad(
                RejectedStand(instance.packageId, instance.definitionVersion, instance.packageDigest),
                ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
            )
        }
        val query = RecordQuery(equals = prefix, from = Bound(TypedValue.Integer(bound.sequence), false), limit = 1)
        return records.find(tx, instance.tenantId, ABORT, query).records.singleOrNull()?.let(::decode)
    }

    /** Noch abzuarbeitende Abbruchfestlegung aus der dauerhaften Vormerkung. */
    fun pending(tx: Transaction, tenantId: TenantId): Abort? {
        val query = RecordQuery(index = PENDING_INDEX, equals = listOf(text("PENDING")), limit = 1)
        return records.find(tx, tenantId, ABORT, query).records.singleOrNull()?.let(::decode)
    }

    /** Sobald keine betroffene Instanz mehr läuft, bleibt die Entscheidung als Historie erhalten. */
    fun drainPending(tx: Transaction, tenantId: TenantId) {
        while (true) {
            val abort = pending(tx, tenantId) ?: return
            drained(tx, tenantId, abort)
        }
    }

    private fun drained(tx: Transaction, tenantId: TenantId, abort: Abort) {
        val key = listOf(text(abort.packageId), text(abort.definitionId), TypedValue.Integer(abort.belowSequence))
        val updated = records.update(
            tx, tenantId, ABORT, key, Record(mapOf("pending" to text("PENDING"))),
            Record(mapOf("pending" to text("DRAINED"))),
        )
        if (!updated) conflict()
    }

    data class Abort(
        val packageId: String, val definitionId: String, val belowSequence: Long,
        val activatedAt: Instant, val actor: Actor, val causes: CauseSet,
    )

    private fun decode(row: Record) = Abort(
        value(row, "package_id"), value(row, "definition_id"),
        (row.fields["below_sequence"] as TypedValue.Integer).value,
        Instant.parse(value(row, "activated_at")), Actor(value(row, "actor_issuer"), value(row, "actor_principal_id")),
        CauseSetCodec.read(value(row, "causes")),
    )

    private fun value(row: Record, column: String) = (row.fields.getValue(column) as TypedValue.Text).value
    private fun text(value: String) = TypedValue.Text(value)
    private fun conflict(): Nothing = throw TransactionFailed(TransactionFailed.Kind.CONFLICT)

    companion object {
        const val EFFECTIVE = "blf_process_effective"
        const val ABORT = "blf_process_abort"
        const val PENDING_INDEX = "blf_process_abort_pending"
    }
}
