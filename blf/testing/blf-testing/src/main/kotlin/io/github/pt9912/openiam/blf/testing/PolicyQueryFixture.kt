package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyQueryPort
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestExpectation

/**
 * Regel eines Modells in den abstrakten Angaben eines Falls (SPEC-384 Nr. 1). Der Aufrufer bildet sie in seinem Modell
 * ab: [typeId] ist der Typ der Ressource (`null` für `TENANT`), [attributeIds] die Attribute, die die Bedingung liest,
 * [relationTypeIds] die Relationsarten von Weg und Ziel, [permission] der Berechtigungsname, [process] der Prozess, für
 * den die Regel gilt. [fails] nennt den Code, mit dem die Auswertung der Regel scheitert (SPEC-385 Nr. 2).
 */
data class RuleSeed(
    val ruleId: String,
    val effect: RuleEffect,
    val action: String,
    val typeId: String? = PolicyQueryFixtures.TYPE,
    val attributeIds: Set<String> = emptySet(),
    val relationTypeIds: Set<String> = emptySet(),
    val permission: String? = null,
    val process: PolicyProcess? = null,
    val fails: ErrorCode? = null,
)

/** Verstoß, den die Inhaltsprüfung des Modells meldet; [value] ist der Wert am Feld, der nie im Bericht steht. */
data class FaultSeed(val code: ErrorCode, val ruleId: String?, val fieldPath: String?, val value: String)

/** Prüffall eines Modells (SPEC-384 Nr. 4): die Frage nach [action] auf [typeId] und das erwartete Ergebnis. */
data class TestCaseSeed(
    val caseId: String,
    val action: String,
    val expected: TestExpectation,
    val typeId: String? = PolicyQueryFixtures.TYPE,
)

/** Inhalt eines Modells; [typeIds] nennt Typen, die das Modell kennt, ohne dass eine Regel sie nennt. */
data class ModelSeed(
    val rules: List<RuleSeed>,
    val testCases: List<TestCaseSeed> = emptyList(),
    val faults: List<FaultSeed> = emptyList(),
    val typeIds: Set<String> = emptySet(),
)

/** Typ, Aktionen und Berechtigung der Fälle von `PolicyQueryPort`. */
object PolicyQueryFixtures {
    const val TYPE = "contract-type"
    const val SIMULATE = "policy.model.simulate"
}

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: Modellstände in einem Geltungsraum
 * (Mandant oder Installation, `null`), der aktive Stand und Aufrufer. [batchMax] ist `POLICY_BATCH_MAX` der
 * Konfiguration (SPEC-394). Ein Stand, den [submit] liefert, ist nicht aktiv; [activate] setzt ihn aktiv, ohne die
 * Prüfung der Aktivierung (SPEC-384 Nr. 5).
 */
interface PolicyQueryFixture {
    val batchMax: Int

    /** Legt einen Stand mit `policyModel` unter [packageId] und [version] im Geltungsraum [tenantId] ab. */
    fun submit(tenantId: TenantId?, model: ModelSeed, packageId: String, version: String): PackageRef

    /** Legt einen Stand ab, der ein Regelpaket trägt und kein Modell (SPEC-384 Nr. 1). */
    fun submitRulePackage(tenantId: TenantId?): PackageRef

    fun activate(tenantId: TenantId?, ref: PackageRef)

    /** Der aktive Stand des Geltungsraums; `null`, wenn keiner aktiv ist. */
    fun activeModel(tenantId: TenantId?): PackageRef?

    /** Ein Aufrufer im Geltungsraum [tenantId]; seine Rechte bestimmt allein das aktive Modell (SPEC-382 Nr. 1 d)). */
    fun principal(tenantId: TenantId?): SecurityContext
}

/** Aufbau der Szenarien von `PolicyQueryPort`: der Driving Port und die Fixture dahinter. */
class PolicyQuerySubject(val port: PolicyQueryPort, val fixture: PolicyQueryFixture)
