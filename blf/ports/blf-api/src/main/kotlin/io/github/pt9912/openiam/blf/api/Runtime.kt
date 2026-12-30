package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Anzulegende Relation einer Prüfung oder Simulation (SPEC-456, SPEC-440 Nr. 1). */
data class RelationAddition(val relationTypeId: String, val targetId: UUID)

/** Zu entfernende Relation einer Prüfung oder Simulation (SPEC-456). */
data class RelationRemoval(val relationTypeId: String, val relationId: UUID)

/**
 * Eingabe von `validate` (SPEC-456): ohne [objectId] prüft sie ein neues Objekt, mit [objectId] die Änderung am
 * gespeicherten; `null` in [properties] entfernt den Wert (SPEC-440 Nr. 2 c)). [tenantId] gleicht dem Mandanten des
 * Sicherheitskontexts (SPEC-300 Nr. 2 a)). Die Textform nennt keinen Wert (SPEC-128).
 */
data class ValidationRequest(
    val tenantId: TenantId,
    val correlationId: String,
    val typeId: String,
    val objectId: UUID?,
    val schemaVersion: String?,
    val properties: Map<String, ObjectValue?>,
    val addRelations: List<RelationAddition>,
    val removeRelations: List<RelationRemoval>,
) {
    override fun toString(): String =
        "ValidationRequest(typeId=$typeId, objectId=$objectId, correlationId=$correlationId)"
}

/**
 * Textkennung und Pfad eines Schema-Befunds. Für ein unbekanntes Attribut lautet [code] `UNKNOWN_ATTRIBUTE`,
 * bei unzulässigem Typ `TYPE_MISMATCH`; [path] ist jeweils `properties.<attributeId>` (SPEC-456 Nr. 2 a)).
 */
data class SchemaViolation(val path: String, val code: String)

/** Abweisung einer Regel `REJECT` des Stands [rulePackageVersion] von [packageId] (SPEC-461 Nr. 3 b)). */
data class RuleRejection(val packageId: String, val rulePackageVersion: String, val ruleId: String, val code: String)

/** Entscheidung mit `decisionId`, Paket und Version (SPEC-440 Nr. 2 h), SPEC-456). */
data class DecisionRef(val decisionId: UUID, val packageId: String, val rulePackageVersion: String)

data class ValidationResult(
    val valid: Boolean,
    val schemaViolations: List<SchemaViolation>,
    val rejections: List<RuleRejection>,
    val decisions: List<DecisionRef>,
)

/** Die vier Wirkungen einer Regel (SPEC-461). */
enum class EffectKind { SET_CALCULATED_ATTRIBUTE, REJECT, DECIDE, REQUEST_ACTION }

/**
 * Wirkung einer zutreffenden Regel im Ergebnis, ohne berechnete Werte (SPEC-461 Nr. 5): [attributeId] nennt
 * `SET_CALCULATED_ATTRIBUTE`, [code] `REJECT`, [decision] und [explanation] `DECIDE`, [action] `REQUEST_ACTION`.
 */
data class Effect(
    val packageId: String,
    val ruleId: String,
    val kind: EffectKind,
    val attributeId: String? = null,
    val code: String? = null,
    val decision: String? = null,
    val explanation: String? = null,
    val action: String? = null,
)

/**
 * Entscheidungsspur (SPEC-029, SPEC-456 Nr. 5): [persisted] ist in jeder Antwort von `evaluate` falsch. [processBasis]
 * steht allein im Trace einer Entscheidung der Kandidatenwahl (SPEC-456 Nr. 5 a)); die Antwort von `evaluate` hat
 * keines.
 */
data class DecisionTrace(
    val decisionId: UUID,
    val packageId: String,
    val rulePackageVersion: String,
    val inputObjectVersion: Long,
    val matchedRuleIds: List<String>,
    val effects: List<Effect>,
    val correlationId: String,
    val persisted: Boolean,
    val processBasis: ProcessDecisionBasis? = null,
) {
    /** JVM-Konstruktor der bisherigen Form ohne [processBasis]. */
    constructor(
        decisionId: UUID,
        packageId: String,
        rulePackageVersion: String,
        inputObjectVersion: Long,
        matchedRuleIds: List<String>,
        effects: List<Effect>,
        correlationId: String,
        persisted: Boolean,
    ) : this(
        decisionId, packageId, rulePackageVersion, inputObjectVersion, matchedRuleIds, effects, correlationId,
        persisted, processBasis = null,
    )

    /** `copy` und `copy$default` der bisherigen Form ohne [processBasis]; [processBasis] bleibt. */
    @Deprecated("Frühere Feldform", level = DeprecationLevel.HIDDEN)
    @JvmName("copy")
    fun copyOhneProcessBasis(
        decisionId: UUID = this.decisionId,
        packageId: String = this.packageId,
        rulePackageVersion: String = this.rulePackageVersion,
        inputObjectVersion: Long = this.inputObjectVersion,
        matchedRuleIds: List<String> = this.matchedRuleIds,
        effects: List<Effect> = this.effects,
        correlationId: String = this.correlationId,
        persisted: Boolean = this.persisted,
    ): DecisionTrace = DecisionTrace(
        decisionId, packageId, rulePackageVersion, inputObjectVersion, matchedRuleIds, effects, correlationId,
        persisted, processBasis,
    )
}

/** Änderung, mit der eine Simulation den Stand auswertet (SPEC-456); die Textform nennt keinen Wert (SPEC-128). */
data class ProposedChange(
    val properties: Map<String, ObjectValue?>,
    val addRelations: List<RelationAddition>,
    val removeRelations: List<RelationRemoval>,
) {
    override fun toString(): String = "ProposedChange(properties=${properties.keys})"
}

/**
 * Eingabe von `evaluate` (SPEC-456 Nr. 3). [change] gilt allein mit [simulate].
 * Die Textform nennt nur Typ-, Objekt- und Korrelationskennung (SPEC-128).
 */
data class EvaluationRequest(
    val tenantId: TenantId,
    val correlationId: String,
    val packageId: String,
    val rulePackageVersion: String?,
    val ruleId: String?,
    val schemaVersion: String?,
    val typeId: String,
    val objectId: UUID,
    val simulate: Boolean = false,
    val change: ProposedChange? = null,
) {
    override fun toString(): String =
        "EvaluationRequest(typeId=$typeId, objectId=$objectId, correlationId=$correlationId)"
}

data class AffectedObject(val typeId: String, val objectId: UUID)

data class EvaluationResult(
    val trace: DecisionTrace,
    val affectedObjects: List<AffectedObject>,
    val restrictedToReadable: Boolean,
    val rejections: List<RuleRejection>,
)

/** Eingabe von `analyzeDependencies`; [rulePackageVersion] ohne [packageId] ist abzuweisen (SPEC-456 Nr. 7). */
data class DependencyRequest(
    val tenantId: TenantId,
    val correlationId: String,
    val packageId: String? = null,
    val rulePackageVersion: String? = null,
)

/** Gelesenes Attribut einer Regel: der Typ, an dem es gelesen wird, und der Pfad aus Relationen (SPEC-456). */
data class AttributeRead(val typeId: String, val attributeId: String, val path: List<String>)

/** Attribut, das `SET_CALCULATED_ATTRIBUTE` schreibt (SPEC-456 Nr. 7). */
data class AttributeWrite(val typeId: String, val attributeId: String)

data class RuleDependencies(
    val packageId: String,
    val rulePackageVersion: String,
    val ruleId: String,
    val reads: List<AttributeRead>,
    val writes: AttributeWrite? = null,
)

/** Regeln aufsteigend nach `packageId` und `ruleId`, ohne Werte und Ausdrücke (SPEC-456 Nr. 7). */
data class DependencyGraph(val rules: List<RuleDependencies>)

/** Verwendung der Adresse einer Gleichheitsabfrage (SPEC-025). */
enum class AddressUse { NONE, VALUE, OTHER }

/**
 * Gleichheitsauswahl (SPEC-025, SPEC-238 Nr. 3); diese Signatur ist die einzige der Operation. Die Textform nennt
 * nur Typ-, Attribut- und Korrelationskennung (SPEC-128).
 */
data class AttributeQuery(
    val tenantId: TenantId,
    val typeId: String,
    val attributeId: String,
    val value: ObjectValue,
    val addressUse: AddressUse,
    val cursor: String?,
    val limit: Int?,
    val schemaVersion: String,
    val correlationId: String,
) {
    override fun toString(): String =
        "AttributeQuery(typeId=$typeId, attributeId=$attributeId, correlationId=$correlationId)"
}

/** Kennung und `version` eines Objekts in einer Seite (SPEC-025, SPEC-440 Nr. 4 b)). */
data class ObjectPageItem(val id: UUID, val version: Long)

data class ObjectPage(val items: List<ObjectPageItem>, val nextCursor: String? = null)

/**
 * Lokaler Driving Port der Regelauswertung (SPEC-025, SPEC-033; Umsetzung `blf-engine`). Jede Operation nimmt als
 * ersten Parameter den Sicherheitskontext; keine schreibt Zustand, Ereignis der Outbox oder Auftrag (SPEC-456 Nr. 1).
 * Eine Abweisung wirft [BlfException].
 *
 * Grenze: Die Form von `schemaViolations[].code` nennt die Spezifikation nicht; sie ist `String`.
 */
interface BusinessLogicRuntime {
    fun validate(context: SecurityContext, request: ValidationRequest): ValidationResult

    fun evaluate(context: SecurityContext, request: EvaluationRequest): EvaluationResult

    fun analyzeDependencies(context: SecurityContext, request: DependencyRequest): DependencyGraph

    fun findByAttribute(context: SecurityContext, query: AttributeQuery): ObjectPage
}
