package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.process.ProcessDecisionBasis as Paketform
import java.time.Instant
import java.util.UUID

/**
 * Instanz (SPEC-124) in der Teilmenge des Wegs; `results` in der Reihenfolge der Ausführung.
 *
 * [triggerObjectVersion] und [triggerCauses] sind die Ereignisgrundlage eines Auslösers `ObjectChanged.v2`; bei einem
 * anderen Auslöser und bei einer Bestandsinstanz ohne Grundlage fehlen sie. [pathChanges] ist 0, wo die Spalte fehlt.
 */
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
    val triggerObjectVersion: Long? = null,
    val triggerCauses: CauseSet? = null,
    val pathChanges: Long = 0,
    val branchReturns: List<BranchReturn> = emptyList(),
    val followUpOf: FollowUpOf? = null,
) {
    data class StepResult(
        val stepId: String,
        val matched: Boolean,
        val decisionId: UUID,
        val processBasis: ProcessDecisionBasis? = null,
        val causes: ResultCauses = ResultCauses.Missing,
    ) {
        /** JVM-Konstruktor der Form ohne [causes]. */
        @Deprecated("Frühere Feldform", level = DeprecationLevel.HIDDEN)
        constructor(stepId: String, matched: Boolean, decisionId: UUID, processBasis: ProcessDecisionBasis? = null) :
            this(stepId, matched, decisionId, processBasis, ResultCauses.Missing)


        /** JVM-Konstruktor der Form mit [Paketform]. */
        @Deprecated("Frühere Feldform", level = DeprecationLevel.HIDDEN)
        constructor(stepId: String, matched: Boolean, decisionId: UUID, processBasis: Paketform? = null) :
            this(stepId, matched, decisionId, processBasis?.api())

        /** Getter `getProcessBasis` der Form mit [Paketform]. */
        @Deprecated("Frühere Feldform", level = DeprecationLevel.HIDDEN)
        @JvmName("getProcessBasis")
        fun processBasisPaketform(): Paketform? = processBasis?.paketform()

        /** `component4` der Form mit [Paketform]. */
        @Deprecated("Frühere Feldform", level = DeprecationLevel.HIDDEN)
        @JvmName("component4")
        fun component4Paketform(): Paketform? = processBasis?.paketform()

        /** `copy` und `copy$default` der Form mit [Paketform]. */
        @Deprecated("Frühere Feldform", level = DeprecationLevel.HIDDEN)
        @JvmName("copy")
        fun copyPaketform(
            stepId: String = this.stepId,
            matched: Boolean = this.matched,
            decisionId: UUID = this.decisionId,
            processBasis: Paketform? = this.processBasis?.paketform(),
        ): StepResult = StepResult(stepId, matched, decisionId, processBasis?.api(), causes)
    }

    /** Je Branch das verlassene N-Ziel und die beim letzten Rückwechsel gesperrte Objektversion (SPEC-124). */
    data class BranchReturn(val branchId: String, val fromTarget: String, val throughObjectVersion: Long)

    /** Elterninstanz und Schritt einer Folgeanlage (SPEC-124). */
    data class FollowUpOf(val instanceId: UUID, val stepId: String)

    fun matched(): Map<String, Boolean> = results.associate { it.stepId to it.matched }
}

internal fun ProcessInstance.stepRef(stepId: String) =
    StepRef(packageId, definitionVersion, packageDigest, definitionId, stepId)

/**
 * Schlüssel der Anlage (`start_key`, SPEC-454 Nr. 11): die kanonische JSON-Textform eines Arrays, für die gewöhnliche
 * Anlage `["ordinary", definitionId, triggerEventId]`, für eine Folgeanlage `["followUp", parentInstanceId,
 * triggerEventId]` mit der Ereigniskennung der gesperrten Version. Die UUIDs stehen in Kleinschreibung,
 * `definitionId` unverändert.
 */
internal object StartKey {
    fun ordinary(definitionId: String, triggerEventId: UUID): String =
        CanonicalJson.write(listOf("ordinary", definitionId, triggerEventId.toString()))

    fun followUp(parentInstanceId: UUID, triggerEventId: UUID): String =
        CanonicalJson.write(listOf("followUp", parentInstanceId.toString(), triggerEventId.toString()))
}

/** Persistenter Instanzstand und Compare-and-Set für seinen aktiven Schritt. */
internal class ProcessInstances(private val records: RecordStore) {
    /** Liest die Instanz mit [lock]. */
    fun read(tx: Transaction, tenantId: TenantId, instanceId: UUID, lock: LockMode): ProcessInstance? =
        records.get(tx, tenantId, ProcessKernel.TABLE, listOf(RecordValue.Uuid(instanceId)), lock)
            ?.let { decode(tenantId, it) }

    /** Sperrt [current] `EXCLUSIVE` (SPEC-454 Nr. 11); weicht der gesperrte Stand ab, ist das ein Konflikt. */
    fun lockUnchanged(tx: Transaction, current: ProcessInstance) {
        if (read(tx, current.tenantId, current.instanceId, LockMode.EXCLUSIVE) != current) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    /** Schreibt den geschlossenen Übergang per Compare-and-Set auf dessen tatsächliche Instanz. */
    fun write(transition: InstanceTransition): Boolean {
        val current = transition.current
        return records.update(
            transition.tx,
            current.tenantId,
            ProcessKernel.TABLE,
            listOf(RecordValue.Uuid(current.instanceId)),
            Record(mapOf(
                "lease_version" to TypedValue.Integer(current.leaseVersion),
                "status" to TypedValue.Text(current.status),
                "current_step" to TypedValue.Text(current.currentStep),
            )),
            Record(transition.fields()),
        )
    }

    fun decode(tenantId: TenantId, record: Record): ProcessInstance {
        fun str(column: String) = (record.fields[column] as TypedValue.Text).value
        fun long(column: String) = (record.fields[column] as TypedValue.Integer).value
        fun json(column: String) = (record.fields[column] as? RecordValue.Json)?.value?.let(JsonReader::read)
        val results = (json("results") as List<*>).map { decodeResult(it as Map<*, *>) }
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
            triggerObjectVersion = (record.fields["trigger_object_version"] as? TypedValue.Integer)?.value,
            triggerCauses = (record.fields["trigger_causes"] as? TypedValue.Text)?.value?.let(CauseSetCodec::read),
            pathChanges = (record.fields["path_changes"] as? TypedValue.Integer)?.value ?: 0,
            branchReturns = (json("branch_returns") as List<*>?).orEmpty().map {
                val entry = it as Map<*, *>
                ProcessInstance.BranchReturn(
                    entry["branchId"] as String, entry["fromTarget"] as String, entry["throughObjectVersion"] as Long,
                )
            },
            followUpOf = (json("follow_up_of") as Map<*, *>?)?.let {
                ProcessInstance.FollowUpOf(UUID.fromString(it["instanceId"] as String), it["stepId"] as String)
            },
        )
    }

    private fun decodeResult(result: Map<*, *>) = ProcessInstance.StepResult(
        result["stepId"] as String,
        result["matched"] as Boolean,
        UUID.fromString(result["decisionId"] as String),
        (result["processBasis"] as Map<*, *>?)?.let { basis ->
            ProcessDecisionBasis(
                ProcessDecisionBasis.Candidate.valueOf(basis["candidate"] as String),
                basis["inputObjectVersion"] as Long,
                (basis["ownOverlays"] as List<*>).map { overlay ->
                    val fields = overlay as Map<*, *>
                    ProcessDecisionBasis.OwnOverlay(
                        fields["version"] as Long, (fields["attributeIds"] as List<*>).map { it as String },
                    )
                },
                basis["lockedObjectVersion"] as Long,
            )
        },
        if ("causes" !in result) ResultCauses.Missing else decodeCauses(result["causes"]),
    )

    /** Eine ungültige Menge verhindert das Lesen der Instanz nicht (SPEC-457 Nr. 6 e)). */
    private fun decodeCauses(value: Any?): ResultCauses = try {
        ResultCauses.Known(CauseSetCodec.read(CanonicalJson.write(value)))
    } catch (_: RuntimeException) {
        ResultCauses.Invalid
    }

    companion object {
        /** `results` als JSON; `processBasis` und `causes` stehen allein bei einem Ergebnis, das sie trägt. */
        fun encodeResults(results: List<ProcessInstance.StepResult>): RecordValue.Json =
            RecordValue.Json(CanonicalJson.write(results.map { result ->
                mapOf(
                    "stepId" to result.stepId,
                    "matched" to result.matched,
                    "decisionId" to result.decisionId.toString(),
                ) + listOfNotNull(
                    result.processBasis?.let { "processBasis" to encodeBasis(it) },
                    ("causes" to JsonReader.read(CauseSetCodec.write(result.causeSet())))
                        .takeIf { result.causes != ResultCauses.Missing },
                )
            }))

        /** `branch_returns` als JSON-Liste in der gegebenen Reihenfolge. */
        fun encodeBranchReturns(returns: List<ProcessInstance.BranchReturn>): RecordValue.Json =
            RecordValue.Json(CanonicalJson.write(returns.map {
                mapOf(
                    "branchId" to it.branchId,
                    "fromTarget" to it.fromTarget,
                    "throughObjectVersion" to it.throughObjectVersion,
                )
            }))

        /** `follow_up_of` als JSON-Objekt. */
        fun encodeFollowUpOf(followUpOf: ProcessInstance.FollowUpOf): RecordValue.Json =
            RecordValue.Json(CanonicalJson.write(
                mapOf("instanceId" to followUpOf.instanceId.toString(), "stepId" to followUpOf.stepId),
            ))

        private fun encodeBasis(basis: ProcessDecisionBasis): Map<String, Any> = mapOf(
            "candidate" to basis.candidate.name,
            "inputObjectVersion" to basis.inputObjectVersion,
            "ownOverlays" to basis.ownOverlays.map {
                mapOf("version" to it.version, "attributeIds" to it.attributeIds)
            },
            "lockedObjectVersion" to basis.lockedObjectVersion,
        )
    }
}
