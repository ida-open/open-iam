package io.github.pt9912.openiam.blf.api

/**
 * Fehlercodes der Ports (SPEC-302, SPEC-440 Nr. 3, SPEC-501).
 * Die Principal-Auflösung liefert `IDENTITY_CONTEXT_MISMATCH` und `PRINCIPAL_KEY_UNAVAILABLE`
 * (SPEC-346 Nr. 2–3, SPEC-350).
 */
enum class ErrorCode {
    TENANT_CONTEXT_MISSING,
    TENANT_UNKNOWN,
    TENANT_SUSPENDED,
    ACCESS_DENIED,
    POLICY_UNAVAILABLE,
    POLICY_LIMIT_EXCEEDED,
    SCHEMA_VALIDATION_FAILED,
    TYPE_REGISTRATION_INVALID,
    NOT_INITIALIZED,
    IDENTITY_CONTEXT_MISSING,
    COMMAND_ID_CONFLICT,
    REIDENTIFICATION_DENIED,
    REIDENTIFICATION_GRANT_INVALID,
    REIDENTIFICATION_NOT_POSSIBLE,
    PSEUDONYMIZATION_UNAVAILABLE,
    PSEUDONYMIZATION_RUN_STATE_INVALID,
    PSEUDONYMIZATION_CONFIGURATION_INVALID,
    OBJECT_NOT_FOUND,
    OBJECT_VERSION_CONFLICT,
    PERSISTENCE_UNAVAILABLE,
    RULE_PACKAGE_REJECTED,
    RULE_CYCLE_DETECTED,
    RULE_PACKAGE_SUPERSEDED,
    RULE_PACKAGE_INTEGRITY_FAILED,
    RULE_PACKAGE_NOT_APPROVED,
    RULE_PACKAGE_SCOPE_MISMATCH,
    RULE_SNAPSHOT_UNAVAILABLE,
    EVALUATION_ERROR,
    EVALUATION_BUDGET_EXCEEDED,
    PROCESS_DEFINITION_INVALID,
    MESSAGING_CONFIGURATION_INVALID,
    PORT_NOT_CONFIGURED,
    CAUSES_MISSING,
    REFERENCE_STATE_CHANGED,
    REFERENCE_NAME_IN_USE,
    CONNECTOR_CONFIGURATION_INVALID,
    PRINCIPAL_KEY_UNAVAILABLE,
    ALLOWLIST_INVALID,
    INSTALLATION_CONFIGURATION_INVALID,
    OPERATOR_BINDING_INVALID,
    OPERATOR_BINDING_ACTOR_MISSING,
    RECALCULATION_JOB_STATE_INVALID,
    UNDETERMINED_CONFIRMATION_INVALID,
    UNDETERMINED_VALUE_CHANGED,
    FOUR_EYES_VIOLATION,
    OWN_ADVANTAGE_REJECTED,
    UNSUPPORTED_CONTRACT_VERSION,
    INITIALIZATION_STATE_INVALID,
    TRANSACTION_ADAPTER_NOT_CONFIGURED,
    PORT_UNAVAILABLE,
    ARCHIVE_UNAVAILABLE,
    TRANSPORT_NOT_SECURED,
    SOURCE_UNAVAILABLE,
    SOURCE_FORMAT_INVALID,
    SOURCE_LIMIT_EXCEEDED,
    SOURCE_COLUMN_MISSING,
    TENANT_ID_INVALID,
    TENANT_TRANSITION_INVALID,
    RESPONSIBLE_INVALID,
    MANAGER_INVALID,
    LIFECYCLE_TRANSITION_INVALID,
    LIFECYCLE_REASON_INVALID,
    PRINCIPAL_LINK_INVALID,
    PRINCIPAL_OPENING_INVALID,
    SOURCE_CONFIGURATION_INVALID,
    POLICY_RELATION_TARGET_MISSING,
    POLICY_MODEL_TESTS_FAILED,
    OBJECT_REFERENCED,
    RELATION_INVALID,
    MANAGED_TYPE_WRITE_REJECTED,
    ATTRIBUTE_SOURCE_MANAGED,
    UNIQUENESS_VIOLATED,

    /** Kontext und Eingabe nennen verschiedene Mandanten, oder der Mandantenclaim enthält mehrere Werte (SPEC-302). */
    TENANT_CONTEXT_AMBIGUOUS,

    /** Gleichheitsauswahl nach einem Attribut ohne Pseudonymisierung, `@Indexed` und `@Unique` (SPEC-292). */
    QUERY_ATTRIBUTE_NOT_INDEXED,

    /**
     * Bereichs-, Teiltext-, Muster- oder Sortierabfrage auf einem pseudonymisierten Attribut (SPEC-238 Nr. 2) und die
     * Gleichheitsauswahl, deren Adresse den Wert oder Parameter trägt (SPEC-238 Nr. 3 a)).
     */
    PSEUDONYM_QUERY_UNSUPPORTED,

    /** Der Sicherheitskontext nennt eine Identität, die nicht die zugeordnete ist, auch ohne Zuordnung. */
    IDENTITY_CONTEXT_MISMATCH,

    /** Ungültige OIDC-Konfiguration bei der Initialisierung (SPEC-480 Nr. 1 b), SPEC-120). */
    OIDC_CONFIGURATION_INVALID,

    /** Ungültige Konfiguration der Ablage bei der Initialisierung (SPEC-411). */
    ARCHIVE_CONFIGURATION_INVALID,

    /** Ungültige Ereigniskonfiguration, darunter die Erklärung der Verbraucher neben dem Broker (SPEC-492 Nr. 8). */
    EVENT_CONFIGURATION_INVALID,
    AUDIT_CONFIGURATION_INVALID,

    /** Eine Entscheidung hängt von einem unbestimmten Attribut ab (SPEC-340 Nr. 7 a)). */
    EVALUATION_BASIS_DORMANT,

    /** Die Laufzeitgrenze der Auswertung ist überschritten (SPEC-043 d)). */
    EVALUATION_TIMEOUT,

    /** Mindestens eine Validierung weist die Änderung ab (SPEC-461 Nr. 3 b)); siehe [ValidationRulesRejected]. */
    VALIDATION_RULE_REJECTED,

    /** Das Ziel ist vorübergehend nicht les- oder schreibbar (SPEC-678 Nr. 1). */
    CONNECTOR_RETRYABLE,

    /** Das Ziel oder der Connector weist den Aufruf dauerhaft ab (SPEC-678 Nr. 1). */
    CONNECTOR_PERMANENT_FAILURE,

    /** Der Connector beschreibt die Operation nicht, oder ihr Nachweis fehlt (SPEC-678 Nr. 2). */
    CAPABILITY_MISSING,

    /** Die Ressource betrifft einen Teil außerhalb der Bindung (SPEC-678 Nr. 1). */
    FIELD_NOT_MANAGED,

    /** Eine Sperre oder ein nicht bestimmbarer Teil hält das Schreiben auf (SPEC-678 Nr. 1). */
    WRITE_LOCKED,

    /** Kennung oder bestätigter Stand weichen vom Objekt im Ziel ab (SPEC-678 Nr. 1). */
    OWNERSHIP_MISSING,
}

/** Abweisung eines Aufrufs; die Meldung nennt keine Attributwerte (SPEC-128). */
open class BlfException(val code: ErrorCode, message: String = code.name) : RuntimeException(message)

/**
 * `VALIDATION_RULE_REJECTED` mit jeder abweisenden Regel, aufsteigend nach `packageId` und `ruleId` (SPEC-461
 * Nr. 3 b)).
 */
class ValidationRulesRejected(val rejections: List<RuleRejection>) :
    BlfException(ErrorCode.VALIDATION_RULE_REJECTED)
