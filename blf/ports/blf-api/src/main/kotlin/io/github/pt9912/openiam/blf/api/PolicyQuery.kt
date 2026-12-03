package io.github.pt9912.openiam.blf.api

import java.util.UUID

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
 * Entscheidung einer Abfrage (SPEC-387 Nr. 1). [unconsidered] nennt die Regeln, die `call.*` oder `principal.*` lesen
 * und für eine abwesende Identität unberücksichtigt bleiben (SPEC-387 Nr. 2); [complete] ist dann falsch.
 */
data class QueryDecision(
    val outcome: QueryOutcome,
    val code: ErrorCode? = null,
    val complete: Boolean,
    val unconsidered: List<String> = emptyList(),
    val model: ModelStand? = null,
)

/** Wirkung einer zutreffenden Regel einer Erklärung. */
enum class RuleEffect { ALLOWANCE, PROHIBITION }

/** Zutreffende Regel einer Erklärung; [undisclosed] ersetzt `ruleId` und Bestandteile (SPEC-387 Nr. 5). */
data class MatchedRule(
    val ruleId: String? = null,
    val effect: RuleEffect,
    val roleId: String? = null,
    val assignmentId: String? = null,
    val permission: String? = null,
    val undisclosed: Boolean = false,
)

/** Zustand der Identität, der eine Erklärung allein trägt (SPEC-387 Nr. 6). */
enum class IdentityStatus { NOT_ACTIVE }

/** Grund eines `DENY` ohne Verbot (SPEC-387 Nr. 6). */
enum class ExplanationReason { NO_PERMIT }

data class Explanation(
    val decision: QueryDecision,
    val identityStatus: IdentityStatus? = null,
    val reason: ExplanationReason? = null,
    val matched: List<MatchedRule> = emptyList(),
)

/** Objekt als Gegenstand von `identities` (SPEC-387 Nr. 1). */
data class QueryObject(val typeId: String, val objectId: UUID)

/** Seite von `objects`; [nextCursor] steht, solange Kandidaten fehlen (SPEC-387 Nr. 7 a)). */
data class ObjectResult(
    val items: List<UUID>,
    val nextCursor: String?,
    val restrictedToReadable: Boolean,
    val complete: Boolean,
    val unconsidered: List<String>,
    val model: ModelStand,
)

/** Seite von `identities`. */
data class IdentityResult(
    val items: List<String>,
    val nextCursor: String?,
    val restrictedToReadable: Boolean,
    val complete: Boolean,
    val unconsidered: List<String>,
    val model: ModelStand,
)

/**
 * Driving Port der Berechtigungsabfragen (SPEC-387 Nr. 1), Umsetzung `blf-policy`; öffentliche, versionierte API ohne
 * Kotlin-spezifische Annahmen. Er gilt für die ausgelieferte Policy; mit einer eigenen Umsetzung ist er nicht
 * angebunden (`PORT_NOT_CONFIGURED`).
 *
 * Grenze, jeweils eine Lücke der Spezifikation (SPEC-387): `checkModel` und `simulate` fehlen, weil sie `packageRef`
 * nicht als Typ führt, von `ModelCheckReport` allein die drei Bestandteile ohne Elementform und von `SimulationResult`
 * allein `{ draft, active?, differs }` ohne den Typ von `draft` und `active`. `Explanation` führt `limits` und
 * `MatchedRule` `path[]` nicht, weil Tiefe, Aufwand und Elemente des Wegs ohne Form stehen; `unconsidered` ist eine
 * Liste von Regelkennungen als `String`, die Spezifikation nennt den Elementtyp nicht.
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
}
