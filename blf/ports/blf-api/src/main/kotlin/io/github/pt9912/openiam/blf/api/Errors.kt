package io.github.pt9912.openiam.blf.api

/** Fehlercodes der Ports (SPEC-302, SPEC-440 Nr. 3); die Menge nennt, was die Umsetzung heute liefert. */
enum class ErrorCode {
    TENANT_CONTEXT_MISSING,
    TENANT_UNKNOWN,
    TENANT_SUSPENDED,
    ACCESS_DENIED,
    POLICY_UNAVAILABLE,
    POLICY_LIMIT_EXCEEDED,
    SCHEMA_VALIDATION_FAILED,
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
    PROCESS_DEFINITION_INVALID,
    PORT_NOT_CONFIGURED,
    CAUSES_MISSING,
}

/** Abweisung eines Aufrufs; die Meldung nennt keine Attributwerte (SPEC-128). */
class BlfException(val code: ErrorCode, message: String = code.name) : RuntimeException(message)
