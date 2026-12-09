package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Instant
import java.util.UUID

/** Instanz (SPEC-124) in der Teilmenge des Wegs; `results` in der Reihenfolge der Ausführung. */
data class ProcessInstance(
    val tenantId: TenantId,
    val instanceId: UUID,
    val packageId: String,
    val definitionId: String,
    val definitionVersion: String,
    val packageDigest: String,
    val subjectId: UUID?,
    val causes: CauseSet,
    val status: String,
    val correlationId: String,
    val currentStep: String,
    val results: List<StepResult>,
    val stepAttempts: Long,
    val leaseVersion: Long,
    val nextRunAt: Instant = Instant.EPOCH,
    val waitUntil: Instant? = null,
    val leaseUntil: Instant? = null,
    val triggerEventId: UUID? = null,
    val triggerOccurredAt: Instant = Instant.EPOCH,
    val awaited: List<AwaitedEvent> = emptyList(),
) {
    data class StepResult(val stepId: String, val matched: Boolean, val decisionId: UUID)

    fun matched(): Map<String, Boolean> = results.associate { it.stepId to it.matched }
}

internal fun ProcessInstance.stepRef(stepId: String) =
    StepRef(packageId, definitionVersion, packageDigest, definitionId, stepId)

/** Persistenter Instanzstand und Compare-and-Set für seinen aktiven Schritt. */
internal class ProcessInstances(private val records: RecordStore) {
    /** Schreibt [changes] per Compare-and-Set auf die `leaseVersion` von [current]. */
    fun write(tx: Transaction, current: ProcessInstance, changes: Map<String, RecordValue?>): Boolean =
        records.update(
            tx,
            current.tenantId,
            ProcessKernel.TABLE,
            listOf(RecordValue.Uuid(current.instanceId)),
            Record(mapOf(
                "lease_version" to TypedValue.Integer(current.leaseVersion),
                "status" to TypedValue.Text(current.status),
                "current_step" to TypedValue.Text(current.currentStep),
            )),
            Record(changes),
        )

    fun decode(tenantId: TenantId, record: Record): ProcessInstance {
        fun str(column: String) = (record.fields[column] as TypedValue.Text).value
        fun long(column: String) = (record.fields[column] as TypedValue.Integer).value
        val results = (JsonReader.read((record.fields["results"] as RecordValue.Json).value) as List<*>).map {
            val result = it as Map<*, *>
            ProcessInstance.StepResult(
                result["stepId"] as String,
                result["matched"] as Boolean,
                UUID.fromString(result["decisionId"] as String),
            )
        }
        return ProcessInstance(
            tenantId = tenantId,
            instanceId = (record.fields["instance_id"] as RecordValue.Uuid).value,
            packageId = str("package_id"),
            definitionId = str("definition_id"),
            definitionVersion = str("definition_version"),
            packageDigest = str("package_digest"),
            subjectId = (record.fields["subject_id"] as? RecordValue.Uuid)?.value,
            causes = CauseSetCodec.read(str("causes")),
            status = str("status"),
            correlationId = str("correlation_id"),
            currentStep = str("current_step"),
            nextRunAt = (record.fields["next_run_at"] as RecordValue.DateTime).value,
            waitUntil = (record.fields["wait_until"] as? RecordValue.DateTime)?.value,
            leaseUntil = (record.fields["lease_until"] as? RecordValue.DateTime)?.value,
            triggerEventId = (record.fields["trigger_event_id"] as? RecordValue.Uuid)?.value,
            triggerOccurredAt = (record.fields["trigger_occurred_at"] as RecordValue.DateTime).value,
            awaited = AwaitedEvent.read(record),
            results = results,
            stepAttempts = long("step_attempts"),
            leaseVersion = long("lease_version"),
        )
    }

}
