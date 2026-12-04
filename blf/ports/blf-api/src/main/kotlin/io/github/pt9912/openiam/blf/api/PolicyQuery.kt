package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * Stand eines Modells nach SPEC-041 (SPEC-387 Nr. 9 a)): [packageId] und [version] entsprechen
 * `[A-Za-z0-9._-]{1,64}`, [digest] ist der des Stands. Der Geltungsraum ist der des Sicherheitskontexts; ein Stand, den
 * es dort nicht gibt oder der kein Modell trägt, ist `SCHEMA_VALIDATION_FAILED`.
 */
data class PackageRef(val packageId: String, val version: String, val digest: String)

/** Über wen eine Abfrage fragt: den Aufrufer selbst oder eine benannte Identität (SPEC-387 Nr. 1, Nr. 2). */
sealed interface QuerySubject {
    data object Self : QuerySubject

    data class Identity(val identityId: String) : QuerySubject
}

/** Eintrag von `check` (SPEC-387 Nr. 1). */
data class QueryRequest(val subject: QuerySubject, val action: String, val resource: Resource)

/** Entscheidung einer Abfrage; `POSSIBLE` ist keine Erlaubnis (SPEC-387 Nr. 2). */
enum class QueryOutcome { ALLOW, POSSIBLE, DENY, HIDE }

/**
 * Entscheidung einer Abfrage (SPEC-387 Nr. 1). [unconsidered] nennt die `ruleId` der Regeln, die `call.*` oder
 * `principal.*` lesen und für eine abwesende Identität unberücksichtigt bleiben (SPEC-387 Nr. 2), aufsteigend und ohne
 * Doppel; [complete] ist dann falsch. [model] ist der Stand, nach dem entschieden wurde: der aktive, bei `draft` von
 * `simulate` der `packageRef` des Aufrufs. Es fehlt allein, wenn kein Modell aktiv ist; `draft.model` fehlt nie
 * (SPEC-387 Nr. 9 f)).
 */
data class QueryDecision(
    val outcome: QueryOutcome,
    val code: ErrorCode? = null,
    val complete: Boolean,
    val unconsidered: List<String> = emptyList(),
    val model: PackageRef? = null,
)

/** Wirkung einer zutreffenden Regel einer Erklärung. */
enum class RuleEffect { ALLOWANCE, PROHIBITION }

/** Richtung eines Schritts von [PathStep] (SPEC-384 Nr. 1: `FORWARD` führt von der Quelle zum Ziel). */
enum class PathDirection { FORWARD, REVERSE }

/**
 * Schritt des gefundenen Beziehungswegs einer zutreffenden Regel (SPEC-387 Nr. 9 e)); [fromId] und [toId] sind
 * Kennungen von Knoten, die der Aufrufer lesen darf.
 */
data class PathStep(val relationId: String, val direction: PathDirection, val fromId: UUID, val toId: UUID)

/**
 * Zutreffende Regel einer Erklärung; [undisclosed] ersetzt `ruleId` und Bestandteile (SPEC-387 Nr. 5). [path] nennt die
 * Schritte des gefundenen Wegs vom Objekt zur Identität und steht allein bei einer Regel mit Beziehungsweg; `null`
 * heißt, die Regel führt keinen, eine leere Liste, der Weg hat keinen Schritt (SPEC-387 Nr. 9 e)).
 */
data class MatchedRule(
    val ruleId: String? = null,
    val effect: RuleEffect,
    val roleId: String? = null,
    val assignmentId: String? = null,
    val permission: String? = null,
    val path: List<PathStep>? = null,
    val undisclosed: Boolean = false,
)

/** Zustand der Identität, der eine Erklärung allein trägt (SPEC-387 Nr. 6). */
enum class IdentityStatus { NOT_ACTIVE }

/** Grund eines `DENY` ohne Verbot (SPEC-387 Nr. 6). */
enum class ExplanationReason { NO_PERMIT }

/**
 * Aufwand einer Auswertung (SPEC-387 Nr. 9 d)): [depth] ist die größte Summe beider Tiefen nach SPEC-385 Nr. 5 (0 ohne
 * Beziehungsweg), [effort] die Zahl der gezählten Einheiten nach SPEC-385 Nr. 6; beide sind mindestens 0.
 */
data class PolicyLimits(val depth: Int, val effort: Int)

data class Explanation(
    val decision: QueryDecision,
    val identityStatus: IdentityStatus? = null,
    val reason: ExplanationReason? = null,
    val matched: List<MatchedRule> = emptyList(),
    val limits: PolicyLimits,
)

/** Objekt als Gegenstand von `identities` (SPEC-387 Nr. 1). */
data class QueryObject(val typeId: String, val objectId: UUID)

/**
 * Seite von `objects`; [nextCursor] steht, solange Kandidaten fehlen (SPEC-387 Nr. 7 a)). [model] ist der aktive
 * Stand und fehlt allein, wenn kein Modell aktiv ist (SPEC-387 Nr. 9 f) (1)).
 */
data class ObjectResult(
    val items: List<UUID>,
    val nextCursor: String?,
    val restrictedToReadable: Boolean,
    val complete: Boolean,
    val unconsidered: List<String>,
    val model: PackageRef?,
)

/** Seite von `identities`; [model] ist der aktive Stand und fehlt allein, wenn kein Modell aktiv ist. */
data class IdentityResult(
    val items: List<String>,
    val nextCursor: String?,
    val restrictedToReadable: Boolean,
    val complete: Boolean,
    val unconsidered: List<String>,
    val model: PackageRef?,
)

/** Prüffall-Ergebnis erwartet (SPEC-384 Nr. 4): `FAILED` ist nie erwartet. */
enum class TestExpectation { ALLOW, DENY, HIDE }

/** Ergebnis eines Prüffalls (SPEC-387 Nr. 9 b)): `FAILED`, wenn die Auswertung scheitert. */
enum class TestOutcome { ALLOW, DENY, HIDE, FAILED }

/**
 * Verstoß gegen die Inhaltsprüfung eines Modells (SPEC-384 Nr. 3): [code] ist `RULE_PACKAGE_REJECTED` oder
 * `POLICY_RELATION_TARGET_MISSING`, [fieldPath] der Pfad des Felds, ohne den Wert.
 */
data class ModelContentError(val code: ErrorCode, val ruleId: String?, val fieldPath: String?)

/** Ergebnis eines Prüffalls; [passed] ist wahr genau dann, wenn [actual] gleich [expected] ist (SPEC-387 Nr. 9 b)). */
data class ModelTestResult(
    val caseId: String,
    val expected: TestExpectation,
    val actual: TestOutcome,
    val passed: Boolean,
)

/** Rechterelevante Kennungen eines Modells (SPEC-386 Nr. 1), je Liste aufsteigend und ohne Doppel. */
data class RightsRelevant(
    val attributeIds: List<String>,
    val relationTypeIds: List<String>,
    val permissions: List<String>,
)

/** Bericht von `checkModel` (SPEC-387 Nr. 8, Nr. 9 b)); [testResults] in der Reihenfolge der Prüffälle. */
data class ModelCheckReport(
    val contentErrors: List<ModelContentError>,
    val testResults: List<ModelTestResult>,
    val rightsRelevant: RightsRelevant,
)

/** Wer in einem Eintrag von `simulate` fragt: ein [QuerySubject] oder ein Prozess (SPEC-387 Nr. 8). */
sealed interface SimulationActor {
    data class Subject(val subject: QuerySubject) : SimulationActor

    data class Process(val process: PolicyProcess) : SimulationActor
}

/** Eintrag von `simulate` (SPEC-387 Nr. 1, Nr. 8). */
data class SimulationRequest(val actor: SimulationActor, val action: String, val resource: Resource)

/**
 * Ergebnis eines Eintrags von `simulate` (SPEC-387 Nr. 9 c)): [active] fehlt genau dann, wenn die Auswertung gegen den
 * aktiven Stand `FAILED` ist; ein Typ ohne Regel dort ergibt `DENY`. [differs] ist ohne [active] wahr, sonst genau
 * dann, wenn die Entscheidungen verschiedene `outcome` tragen (SPEC-387 Nr. 10 h)).
 */
data class SimulationResult(val draft: QueryDecision, val active: QueryDecision?, val differs: Boolean)

/**
 * Driving Port der Berechtigungsabfragen (SPEC-387 Nr. 1), Umsetzung `blf-policy`; öffentliche, versionierte API ohne
 * Kotlin-spezifische Annahmen. Er gilt für die ausgelieferte Policy; mit einer eigenen Umsetzung ist er nicht
 * angebunden (`PORT_NOT_CONFIGURED`).
 */
interface PolicyQueryPort {
    fun check(context: SecurityContext, requests: List<QueryRequest>): List<QueryDecision>

    fun explain(context: SecurityContext, request: QueryRequest): Explanation

    fun objects(
        context: SecurityContext,
        subject: QuerySubject,
        action: String,
        typeId: String,
        attributeId: String?,
        relationTypeId: String?,
        targetId: UUID?,
        cursor: String?,
        limit: Int?,
    ): ObjectResult

    fun identities(
        context: SecurityContext,
        action: String,
        resource: QueryObject,
        attributeId: String?,
        relationTypeId: String?,
        targetId: UUID?,
        cursor: String?,
        limit: Int?,
    ): IdentityResult

    /**
     * Prüft das Modell [packageRef]: Inhaltsfehler, Ergebnisse der Prüffälle und rechterelevante Kennungen; liest
     * keine gespeicherten Objekte (SPEC-387 Nr. 8). Solange ein Modell aktiv ist, verlangt der Aufruf
     * `policy.model.simulate` und prüft die Berechtigung vor Form und Stand von [packageRef]; ohne aktives Modell
     * entfällt sie. Ein Stand, den es im Geltungsraum des Kontexts nicht gibt oder der kein Modell trägt, ist
     * `SCHEMA_VALIDATION_FAILED` (SPEC-387 Nr. 9 a), Nr. 10 a)). Mit einem Inhaltsfehler ist `testResults` leer, und
     * `contentErrors` steht nach `ruleId`, `fieldPath`, `code` (Nr. 10 c), d)).
     */
    fun checkModel(context: SecurityContext, packageRef: PackageRef): ModelCheckReport

    /**
     * Wertet [requests] mit dem Stand [packageRef] und mit dem aktiven aus, ohne den Entwurf wirksam zu machen; eine
     * Liste gleicher Länge und Reihenfolge, höchstens `POLICY_BATCH_MAX` Einträge, auch keiner (SPEC-387 Nr. 6, Nr. 8,
     * Nr. 9 c), Nr. 10 b)). Ohne aktives Modell und ohne `policy.model.simulate` ist der Aufruf `ACCESS_DENIED`,
     * entschieden vor Form von [packageRef], Stand und Stapelgrenze (Nr. 10 a)).
     */
    fun simulate(
        context: SecurityContext,
        packageRef: PackageRef,
        requests: List<SimulationRequest>,
    ): List<SimulationResult>
}
