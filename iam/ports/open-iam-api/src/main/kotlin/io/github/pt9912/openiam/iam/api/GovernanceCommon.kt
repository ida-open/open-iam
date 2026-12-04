package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.Actor

/** Entscheidung über einen Vorschlag, eine Anfrage oder einen Kampagnenstart, geschlossene Menge (SPEC-310 Nr. 4). */
enum class ApprovalDecision { APPROVE, REJECT }

/** Art eines Änderungsvorschlags an einer Rolle oder einem Zugriffsangebot (SPEC-308 Nr. 2, SPEC-423 Nr. 2). */
enum class ChangeKind { CREATE, UPDATE, DELETE }

/** Zustand eines Änderungsvorschlags an einer Rolle oder einem Zugriffsangebot, geschlossene Menge (SPEC-308 Nr. 2). */
enum class CatalogChangeState { PENDING, APPLIED, REJECTED, WITHDRAWN }

/** Zustand einer Zuweisung oder eines Zugriffs, geschlossene Menge (SPEC-309 Nr. 1, SPEC-424 Nr. 1). */
enum class AssignmentState { SCHEDULED, ACTIVE, ENDED }

/** Art einer Genehmigungsstufe, geschlossene Menge (SPEC-308 Nr. 1 c)). */
enum class ApprovalStageKind { MANAGER, OWNERS, NAMED }

/**
 * Genehmigungsstufe (SPEC-308 Nr. 1 c)): [approvers] steht allein bei `NAMED` und nennt die benannten Principals. Der
 * Typ prüft keine Zahl; einen Verstoß gegen Nr. 1 c) weist die Umsetzung ab.
 */
data class ApprovalStage(val kind: ApprovalStageKind, val approvals: Int, val approvers: List<Actor>?)
