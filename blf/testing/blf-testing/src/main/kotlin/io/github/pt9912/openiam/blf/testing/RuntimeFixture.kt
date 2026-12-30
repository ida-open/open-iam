package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

/**
 * Der Typ der Szenarien von `BusinessLogicRuntime`: Er steht mit diesen Attributen im Snapshot der Installation
 * (SPEC-300 Nr. 1), und die Fixture des Aufrufers legt ihn so an.
 */
object RuntimeWorld {
    const val TYPE = "contract_type"

    /** Boolesch; die Bedingung [RuleCondition.FLAG_SET] liest es. */
    const val FLAG = "flag"

    /** Text, `@Unique` und `@Indexed` (SPEC-253 Nr. 3). */
    const val KEY = "key"

    /** Text, `@Indexed`, nicht eindeutig. */
    const val REF = "ref"

    /** Berechneter Text, weder `@Indexed` noch `@Unique` und nicht pseudonymisiert (SPEC-292). */
    const val NOTE = "note"
}

/**
 * Bedingung einer Regel des Typs [RuntimeWorld.TYPE]: [ALWAYS] trifft jeden Stand zu und liest nichts; [FLAG_SET]
 * trifft zu, wenn das Attribut [RuntimeWorld.FLAG] des ausgewerteten Stands wahr ist, und liest es.
 */
enum class RuleCondition { ALWAYS, FLAG_SET }

/**
 * Eine Regel eines Pakets für [RuntimeWorld.TYPE]: [kind] mit seinen Angaben ([code] für `REJECT`, [decision] und
 * [explanation] für `DECIDE`, [action] für `REQUEST_ACTION`, [attributeId] für `SET_CALCULATED_ATTRIBUTE`).
 */
data class RuntimeRuleSeed(
    val ruleId: String,
    val kind: EffectKind,
    val condition: RuleCondition = RuleCondition.ALWAYS,
    val code: String? = null,
    val decision: String? = null,
    val explanation: String? = null,
    val action: String? = null,
    val attributeId: String? = null,
)

/** Ein Stand [version] eines Pakets mit seinen Regeln. */
data class RuntimeVersionSeed(val version: String, val rules: List<RuntimeRuleSeed>)

/**
 * Ein Regelpaket im Mandanten: [versions] in der Reihenfolge ihrer Aktivierung, [active] der aktive Stand (einer von
 * ihnen); jeder frühere Stand ist ein früher aktivierter (SPEC-456 Nr. 3). Ein Stand, den die Liste nicht nennt, war
 * nie aktiv.
 */
data class RuntimePackageSeed(val packageId: String, val versions: List<RuntimeVersionSeed>, val active: String)

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: die Initialisierung, Objekte, Regelpakete,
 * Principals mit Rechten und der Zähler der Schreibvorgänge. Die Mandanten [ContractTenants.A] und
 * [ContractTenants.B] bestehen.
 */
interface RuntimeFixture {
    /** Stellt die Initialisierung auf `READY` (wahr) oder davor (falsch). */
    fun setReady(ready: Boolean)

    /** Die Version des Snapshots von [RuntimeWorld.TYPE] in der Installation. */
    fun schemaVersion(): String

    /** Legt ein Objekt des Typs [RuntimeWorld.TYPE] im Mandanten an. */
    fun seedObject(tenantId: TenantId, id: UUID, version: Long, properties: Map<String, TypedValue>)

    /** Legt das Paket im Mandanten an; ein vorhandenes gleicher Kennung wird ersetzt. */
    fun installPackage(tenantId: TenantId, pack: RuntimePackageSeed)

    /**
     * Ein Principal des Mandanten mit `object.read` an den Objekten [readable], `object.create` mit `NEW` bei
     * [mayCreate], `schema.read` bei [mayReadSchema] und der Leseberechtigung für den Typ bei [mayReadType]
     * (`ANY_OF_TYPE`, SPEC-238 Nr. 3 c) (1)).
     */
    fun principal(
        tenantId: TenantId,
        principalId: String,
        readable: Set<UUID>,
        mayCreate: Boolean = false,
        mayReadSchema: Boolean = false,
        mayReadType: Boolean = true,
    ): SecurityContext

    /** Die Zahl der Schreibvorgänge auf Zustand, Outbox und Aufträge des Mandanten (ohne Audit-Ereignisse). */
    fun writes(tenantId: TenantId): Long
}

/** Optionaler Aufbau für die uneingeschränkte Typentscheidung über nicht vorhandene Kennungen (SPEC-126). */
interface RuntimeTypeReadFixture : RuntimeFixture {
    /** Ein Principal mit uneingeschränktem `object.read` für [RuntimeWorld.TYPE] (`ALL_OF_TYPE`). */
    fun principalReadingAllObjects(tenantId: TenantId, principalId: String): SecurityContext
}

/** Aufbau der Szenarien von `BusinessLogicRuntime`: der Driving Port und die Fixture dahinter. */
class RuntimeSubject(val port: BusinessLogicRuntime, val fixture: RuntimeFixture)
