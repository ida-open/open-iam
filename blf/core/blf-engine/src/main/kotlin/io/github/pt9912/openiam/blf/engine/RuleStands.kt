package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.PackageLoad
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Rule
import io.github.pt9912.openiam.blf.model.overDepth
import io.github.pt9912.openiam.blf.rules.RuleChecker
import io.github.pt9912.openiam.blf.rules.RuleDependency
import java.util.concurrent.ConcurrentHashMap

/**
 * Geladener Stand: Regeln, Prozessdefinitionen, `dependencyGraph` und aus der Typprüfung die Aufrufe `if` und
 * `coalesce` vom Typ `DECIMAL` (`DecimalChoices`) und je Bedingung ihre Lesewege.
 */
class LoadedStand(
    val stand: RuleStand,
    val rules: List<Rule>,
    val graph: List<RuleDependency>,
    val processes: List<ProcessDefinition> = emptyList(),
    val decimalChoices: Set<Expr> = emptySet(),
    val validationReads: Map<String, Set<AttributeRead>> = emptyMap(),
    val decisionReads: Map<String, Set<AttributeRead>> = emptyMap(),
) {
    val ruleVersion = RuleVersion(stand.packageId, stand.version)
}

/**
 * Lädt Stände aus dem Katalog in der Transaktion des Aufrufers (SPEC-027, SPEC-463 Nr. 5). Die Prüfung beim Laden
 * ([PackageLoad], SPEC-041 d)) weist mit `RULE_PACKAGE_INTEGRITY_FAILED` und dem Stand für das Audit ab (SPEC-041 i));
 * jede andere Abweisung des Inhalts und Regeln, die gegen die Snapshots nicht typprüfbar sind, sind
 * `RULE_SNAPSHOT_UNAVAILABLE` ohne Stand. Ein geprüfter Stand bleibt je Mandant und Stand im Speicher. Das Laden eines
 * Stands ist ein Ladevertrag: seine `RejectedRulePackageLoad` ist in [LoadRejections] vermerkt.
 */
class RuleStands(
    private val catalog: CatalogView,
    private val declarations: ProcessDeclarations,
    internal val limits: EngineLimits = EngineLimits(),
    private val observer: ObservabilityPort? = null,
    private val clock: Clock = Clock(java.time.Instant::now),
) {
    private val loaded = ConcurrentHashMap<String, LoadedStand>()

    fun active(tx: Transaction, tenantId: TenantId): List<LoadedStand> =
        catalog.activeStands(tx, tenantId).map { stand ->
            loaded[key(tenantId, stand)] ?: LoadRejections.rules { load(tx, tenantId, stand) }
        }

    /** Jede Katalogauswahl prüft auch nach einem früheren Zugriff den gespeicherten Inhalt (SPEC-041 i)). */
    internal fun selected(tx: Transaction, tenantId: TenantId, id: String?, version: String?) = LoadRejections.rules {
        if (version != null) {
            val stand = of(tx, tenantId, RuleVersion(checkNotNull(id), version))
                ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
            listOf(stand)
        } else {
            val active = activeVersions(tx, tenantId).filter { id == null || it.packageId == id }
            if (id != null && active.isEmpty()) throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
            active.map { load(tx, tenantId, it) }
        }
    }

    internal fun snapshot(typeId: String) = catalog.snapshot(typeId)

    internal fun relation(relationTypeId: String) = catalog.relation(relationTypeId)

    internal fun uuidAttributes(typeId: String): Set<String> = snapshot(typeId)?.propertyDefinitions.orEmpty()
        .filter { it.dataType == DataType.UUID }.map { it.attributeId }.toSet()

    internal fun activeVersions(tx: Transaction, tenantId: TenantId) =
        catalog.activeStands(tx, tenantId).sortedBy { it.packageId }

    /**
     * Den entgegengenommenen Stand `ruleVersion`, auch einen nicht mehr aktiven; `null`, wenn der Katalog ihn nicht
     * führt.
     */
    fun of(tx: Transaction, tenantId: TenantId, ruleVersion: RuleVersion): LoadedStand? = LoadRejections.rules {
        val content = messmarke(EngineMarke.RULE_LOAD, detail = "REFERENCE", ergebnis = { if (it == null) "MISSING" else "OK" }) {
            catalog.standContent(tx, tenantId, ruleVersion.packageId, ruleVersion.version)
        } ?: return@rules null
        loaded[key(tenantId, content.stand)] ?: verify(tenantId, content.stand, content.canonical)
    }

    private fun load(tx: Transaction, tenantId: TenantId, stand: RuleStand): LoadedStand {
        val content = messmarke(EngineMarke.RULE_LOAD, detail = "ACTIVE", ergebnis = { if (it == null) "MISSING" else "OK" }) {
            catalog.standContent(tx, tenantId, stand.packageId, stand.version)
        } ?: throw RejectedRulePackageLoad(stand, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
        if (content.stand != stand) throw RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        return verify(tenantId, stand, content.canonical)
    }

    private fun verify(tenantId: TenantId, stand: RuleStand, canonical: String): LoadedStand {
        val started = System.nanoTime()
        val ref = RejectedStand(stand.packageId, stand.version, stand.digest)
        val read = PackageLoad.read(canonical, ref, declarations)
        val checked = try {
            RuleChecker.checkTyped(read.content, catalog::snapshot, declarations)
        } catch (failure: BlfException) {
            throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "${stand.packageId}: ${failure.message}")
        }
        val verified = LoadedStand(
            stand, read.content.rules, checked.graph, read.content.processes, checked.decimalChoices,
            checked.validationReads, checked.decisionReads,
        )
        val cached = loaded.putIfAbsent(key(tenantId, stand), verified)
        if (cached != null) return cached
        for (entry in read.content.overDepth(limits.maxDepth)) {
            val source = if (entry.ruleId != null) mapOf("rule_id" to checkNotNull(entry.ruleId)) else mapOf(
                "definition_id" to checkNotNull(entry.definitionId), "step_id" to checkNotNull(entry.stepId),
            )
            val fields = source + mapOf(
                "tenant_id" to tenantId.value, "package_id" to stand.packageId, "rule_package_version" to stand.version,
                "depth" to entry.depth.toString(), "max_depth" to limits.maxDepth.toString(),
                "operation" to "rule.load", "result" to "DEPTH_EXCEEDED",
                "duration_ms" to ((System.nanoTime() - started) / 1_000_000L).toString(),
                "correlation_id" to java.util.UUID.randomUUID().toString(),
            )
            warn("Ausdruck tiefer als maxDepth", fields)
        }
        return verified
    }

    /** Beim Abbruch bleibt die fachliche Ursache auch nach der Rückstellung des Auftrags sichtbar. */
    internal fun evaluationFailure(job: RecalculationJob, failure: BlfException, elapsed: Long) {
        val fields = mapOf(
            "operation" to "rule.evaluate", "result" to "FAILED", "code" to failure.code.name,
            "correlation_id" to job.jobId.toString(), "tenant_id" to job.tenantId.value,
            "duration_ms" to (elapsed / 1_000_000L).toString(),
        ) + if (failure is EvaluationBudgetExceeded) mapOf("limit" to failure.limit) else emptyMap()
        warn("Neuberechnung abgebrochen", fields)
    }

    internal fun damagedForm(resource: ObjectInstance, name: String) {
        warn("Beschädigte Pseudonymform", mapOf(
            "operation" to "rule.evaluate", "code" to ErrorCode.PSEUDONYMIZATION_UNAVAILABLE.name,
            "tenant_id" to resource.tenantId.value, "type_id" to resource.typeId,
            "object_id" to resource.id.toString(), "attribute_id" to name,
        ))
    }

    private fun warn(message: String, fields: Map<String, String>) {
        if (observer != null) observer.log(LogEntry(LogLevel.WARN, clock.now(), message, fields))
        else System.getLogger(RuleStands::class.java.name).log(System.Logger.Level.WARNING, "$message $fields")
    }

    private fun key(tenantId: TenantId, stand: RuleStand) =
        "$tenantId|${stand.packageId}|${stand.version}|${stand.digest}|${stand.sequence}"
}
