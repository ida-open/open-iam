package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyQueryPort
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestExpectation
import java.util.UUID

/**
 * Schritt eines Beziehungswegs (SPEC-384 Nr. 1): die Beziehungsart [relationId] in [direction]; mit [repeated] ein
 * Schritt `ONE_OR_MORE`, der der Beziehungsart mindestens einmal folgt.
 */
data class StepSeed(val relationId: String, val direction: PathDirection, val repeated: Boolean = false)

/** Grenze, an der die Auswertung einer Regel scheitert (SPEC-385 Nr. 5, Nr. 6). */
enum class RuleLimit { DEPTH, EFFORT }

/**
 * Regel eines Modells in den abstrakten Angaben eines Falls (SPEC-384 Nr. 1). Der Aufrufer bildet sie in seinem Modell
 * ab: [typeId] ist der Typ der Ressource (`null` für `TENANT`), [attributeIds] die Attribute, die die Bedingung liest,
 * [relationTypeIds] die Relationsarten von Weg und Ziel, [permission] der Berechtigungsname, [process] der Prozess, für
 * den die Regel gilt. [fails] nennt den Code, mit dem die Auswertung der Regel scheitert (SPEC-385 Nr. 2); mit
 * `POLICY_LIMIT_EXCEEDED` nennt [exceeds] die Grenze, an der sie scheitert: ein Weg länger als `POLICY_MAX_DEPTH` bzw.
 * ein Ausdruck über `POLICY_MAX_EFFORT` hinaus (SPEC-387 Nr. 10 g)). Eine Regel mit [permission] trifft nur
 * zu, wenn die Identität die Berechtigung hält; die Fälle gehen davon aus, dass jede Identität des Aufbaus jede
 * genannte Berechtigung hält (der Aufrufer bildet das über Rollen und Zuweisungen ab), und `matched` nennt sie mit
 * `permission` (SPEC-387 Nr. 11 c)).
 *
 * Die Bedingung der Regel [readsCaller] liest `call.*` oder `principal.*` (SPEC-387 Nr. 2); sie trifft nur auf die
 * Objekte [objects] bzw. die Identitäten [identities] zu, soweit gesetzt (der Aufrufer bildet sie über Attributwerte
 * ab); [path] nennt die Schritte des Beziehungswegs vom Objekt zur Identität; [roleOwner] und [reviewer] nennen, dass
 * der Weg die eingebauten Schritte `roleOwner` bzw. `reviewer` führt (SPEC-384 Nr. 2 c)).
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
    val exceeds: RuleLimit? = null,
    val readsCaller: Boolean = false,
    val objects: Set<UUID>? = null,
    val identities: Set<String>? = null,
    val path: List<StepSeed>? = null,
    val roleOwner: Boolean = false,
    val reviewer: Boolean = false,
)

/**
 * Berechnetes Attribut eines Modells: [readsAttributeIds] und [readsRelationTypeIds] sind die Attribute und
 * Beziehungen, die seine Berechnung laut `dependencyGraph` liest (SPEC-027); ein gelesenes berechnetes Attribut nennt
 * seine eigene Zeile.
 */
data class CalculatedSeed(
    val attributeId: String,
    val readsAttributeIds: Set<String> = emptySet(),
    val readsRelationTypeIds: Set<String> = emptySet(),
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

/** Inhalt eines Modells: Regeln, Prüffälle, berechnete Attribute und die Verstöße, die die Inhaltsprüfung meldet. */
data class ModelSeed(
    val rules: List<RuleSeed>,
    val testCases: List<TestCaseSeed> = emptyList(),
    val faults: List<FaultSeed> = emptyList(),
    val calculated: List<CalculatedSeed> = emptyList(),
)

/** Typ, Aktionen und Berechtigung der Fälle von `PolicyQueryPort`. */
object PolicyQueryFixtures {
    const val TYPE = "contract-type"

    /** Typ der Objekte, die Identitäten sind (SPEC-387 Nr. 4: „ihr Identitätsobjekt“). */
    const val IDENTITY_TYPE = "contract-identity"
    const val SIMULATE = "policy.model.simulate"
    const val QUERY = "policy.query"
}

/**
 * Mittel des Aufrufers, den Zustand hinter dem Driving Port herzustellen: Modellstände in einem Geltungsraum
 * (Mandant oder Installation, `null`), der aktive Stand und Aufrufer, dazu Objekte, Identitäten und Beziehungen eines
 * Mandanten. [batchMax] ist `POLICY_BATCH_MAX` (SPEC-394), [scanSize] `POLICY_QUERY_SCAN_SIZE` (SPEC-395), [maxLimit]
 * `OBJECT_QUERY_MAX_LIMIT` (SPEC-288), [maxDepth] `POLICY_MAX_DEPTH` (SPEC-390) und [maxEffort] `POLICY_MAX_EFFORT`
 * (SPEC-391) der Konfiguration. Ein Stand, den [submit] liefert, ist nicht aktiv; [activate] setzt ihn aktiv, ohne
 * die Prüfung der Aktivierung (SPEC-384 Nr. 5).
 */
interface PolicyQueryFixture {
    val batchMax: Int
    val scanSize: Int
    val maxLimit: Int
    val maxDepth: Int
    val maxEffort: Int

    /** Legt ein Objekt des Typs [typeId] an; die Kennung eines Knotens ist die einer Identität oder eines Objekts. */
    fun addObject(tenantId: TenantId, typeId: String, objectId: UUID)

    /**
     * Legt eine Identität an: ein Objekt des Typs [PolicyQueryFixtures.IDENTITY_TYPE] mit der Kennung
     * `UUID.fromString(identityId)`, `active` falsch für eine nicht aktive.
     */
    fun addIdentity(tenantId: TenantId, identityId: String, active: Boolean = true)

    /** Legt die Beziehung [relationId] von [fromId] nach [toId] an (Richtung `FORWARD`). */
    fun relate(tenantId: TenantId, relationId: String, fromId: UUID, toId: UUID)

    /** Ein Aufrufer im Mandanten [tenantId], dessen Identität [identityId] ist (SPEC-387 Nr. 2). */
    fun principalFor(tenantId: TenantId, identityId: String): SecurityContext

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
