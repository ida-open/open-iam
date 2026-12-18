package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.DrivingDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Jedes Szenario der Driving Ports `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort` und
 * `UndeterminedValuePort` wird rot, wenn das Testdouble die Zusage bricht, die es prüft: je
 * Verletzung der Port, in den sie eingespielt ist, und genau die Szenarien, die rot werden müssen. Die Menge ist
 * gleich, nicht Teilmenge: ein weiteres rotes Szenario nennt eine Kopplung, ein fehlendes ein Szenario, das die
 * Zusage nicht prüft. Eine Kopplung ist gewollt, wo ein Szenario eine Operation als Aufbau ruft und die Wirkung dieser
 * Operation danach liest: `preview` und der `previewDigest` in `UVP-SC-07` bis `-11`, `validate` in `BLR-SC-01`, das
 * Beispiel-Objekt in `BLR-SC-08`, `RT_SCHEMA_VERSION_NULL_REFUSED` in jedem Szenario, das ohne `schemaVersion` ruft,
 * `AL_CHANGE_NOT_RECORDED`, `OB_CHANGE_NOT_RECORDED`, `OB_INVALID_APPLIED` und `OB_INVALID_NOT_RECORDED` in jedem
 * Szenario, das das erfasste Ereignis oder den Stand liest, und `RT_PACKAGES_ACROSS_TENANTS` in jedem Szenario, dessen
 * Welt das Paket des anderen Mandanten trägt.
 */
class DrivingViolationTest {
    private class Violation(val portId: String, val defect: DrivingDefect, val failing: Set<String>)

    private fun runtime(defect: DrivingDefect, vararg failing: String) =
        Violation("business-logic-runtime", defect, failing.toSet())

    private fun allowlist(defect: DrivingDefect, vararg failing: String) =
        Violation("allowlist", defect, failing.toSet())

    private fun binding(defect: DrivingDefect, vararg failing: String) =
        Violation("operator-binding", defect, failing.toSet())

    private fun undetermined(defect: DrivingDefect, vararg failing: String) =
        Violation("undetermined-value", defect, failing.toSet())

    private val violations = listOf(
        runtime(
            DrivingDefect.RT_PACKAGES_ACROSS_TENANTS,
            "BLR-SC-01", "BLR-SC-03", "BLR-SC-04", "BLR-SC-06", "BLR-SC-07", "BLR-SC-08", "BLR-SC-09",
        ),
        runtime(DrivingDefect.RT_READY_UNCHECKED, "BLR-SC-01"),
        runtime(DrivingDefect.RT_TENANT_BEFORE_READY, "BLR-SC-01"),
        runtime(DrivingDefect.RT_TENANT_FROM_REQUEST, "BLR-SC-02"),
        runtime(DrivingDefect.RT_VALIDATE_TENANT_MISMATCH_ACCEPTED, "BLR-SC-02"),
        runtime(DrivingDefect.RT_EVALUATE_TENANT_MISMATCH_ACCEPTED, "BLR-SC-02"),
        runtime(DrivingDefect.RT_ANALYZE_TENANT_MISMATCH_ACCEPTED, "BLR-SC-02"),
        runtime(DrivingDefect.RT_FIND_TENANT_MISMATCH_ACCEPTED, "BLR-SC-02"),
        runtime(DrivingDefect.RT_TENANT_MISMATCH_AS_MISSING, "BLR-SC-02"),
        runtime(DrivingDefect.RT_TENANT_MISMATCH_AFTER_ACCESS, "BLR-SC-02"),
        runtime(DrivingDefect.RT_EVALUATE_ALL_KINDS, "BLR-SC-03", "BLR-SC-04", "BLR-SC-06"),
        runtime(DrivingDefect.RT_EVALUATE_IGNORES_RULE_ID, "BLR-SC-03"),
        runtime(DrivingDefect.RT_EFFECTS_DROPPED, "BLR-SC-03", "BLR-SC-04"),
        runtime(DrivingDefect.RT_TRACE_MATCHED_RULES_SORTED, "BLR-SC-03", "BLR-SC-04", "BLR-SC-06"),
        runtime(DrivingDefect.RT_TRACE_EFFECTS_SORTED, "BLR-SC-03", "BLR-SC-04"),
        runtime(DrivingDefect.RT_EFFECT_FIELDS_DROPPED, "BLR-SC-03", "BLR-SC-04"),
        runtime(DrivingDefect.RT_TRACE_VERSION_FIRST, "BLR-SC-03", "BLR-SC-04"),
        runtime(DrivingDefect.RT_TRACE_INPUT_VERSION_ZERO, "BLR-SC-03", "BLR-SC-08"),
        runtime(DrivingDefect.RT_TRACE_PROCESS_BASIS, "BLR-SC-03"),
        runtime(DrivingDefect.RT_TRACE_CORRELATION_DROPPED, "BLR-SC-03"),
        runtime(DrivingDefect.RT_TRACE_PERSISTED, "BLR-SC-03", "BLR-SC-06"),
        runtime(DrivingDefect.RT_STAND_IGNORES_VERSION, "BLR-SC-04"),
        runtime(DrivingDefect.RT_STAND_ACTIVE_ONLY, "BLR-SC-04", "BLR-SC-09"),
        runtime(DrivingDefect.RT_STAND_UNKNOWN_ACCEPTED, "BLR-SC-04"),
        runtime(DrivingDefect.RT_STAND_FORM_UNCHECKED, "BLR-SC-04"),
        runtime(DrivingDefect.RT_PACKAGE_LOOKUP_BEFORE_STAND_FORM, "BLR-SC-04"),
        runtime(DrivingDefect.RT_VALIDATE_SCHEMA_VERSION_UNCHECKED, "BLR-SC-05", "BLR-SC-08"),
        runtime(DrivingDefect.RT_EVALUATE_SCHEMA_VERSION_UNCHECKED, "BLR-SC-05", "BLR-SC-08"),
        runtime(DrivingDefect.RT_SCHEMA_BEFORE_ACCESS, "BLR-SC-08"),
        runtime(DrivingDefect.RT_EXISTENCE_BEFORE_ACCESS, "BLR-SC-08"),
        runtime(DrivingDefect.RT_EXISTENCE_BEFORE_SCHEMA, "BLR-SC-08"),
        runtime(
            DrivingDefect.RT_SCHEMA_VERSION_NULL_REFUSED,
            "BLR-SC-01", "BLR-SC-03", "BLR-SC-04", "BLR-SC-05", "BLR-SC-06", "BLR-SC-07", "BLR-SC-08", "BLR-SC-10",
        ),
        runtime(DrivingDefect.RT_CHANGE_WITHOUT_SIMULATE_ACCEPTED, "BLR-SC-06"),
        runtime(DrivingDefect.RT_SIMULATE_IGNORES_CHANGE, "BLR-SC-06"),
        runtime(DrivingDefect.RT_SIMULATE_REJECTIONS_DROPPED, "BLR-SC-06"),
        runtime(DrivingDefect.RT_REJECTIONS_WITHOUT_SIMULATION, "BLR-SC-06"),
        runtime(DrivingDefect.RT_SIMULATE_AFFECTED_EMPTY, "BLR-SC-06"),
        runtime(DrivingDefect.RT_SIMULATE_RESTRICTED, "BLR-SC-06"),
        runtime(DrivingDefect.RT_SIMULATE_WRITES, "BLR-SC-06", "BLR-SC-10"),
        runtime(DrivingDefect.RT_SIMULATE_CHANGES_STATE, "BLR-SC-06"),
        runtime(DrivingDefect.RT_VALIDATE_ACCEPTS_UNKNOWN_ATTRIBUTE, "BLR-SC-07"),
        runtime(DrivingDefect.RT_VALIDATE_ACCEPTS_WRONG_TYPE, "BLR-SC-07"),
        runtime(DrivingDefect.RT_VALIDATE_WRONG_VIOLATION_CODE, "BLR-SC-07"),
        runtime(DrivingDefect.RT_VALIDATE_WRONG_VIOLATION_PATH, "BLR-SC-07"),
        runtime(DrivingDefect.RT_VALIDATE_CHECKS_UNIQUENESS, "BLR-SC-07"),
        runtime(DrivingDefect.RT_VALIDATE_IGNORES_RULES, "BLR-SC-07"),
        runtime(DrivingDefect.RT_VALIDATE_EARLIER_STANDS, "BLR-SC-01", "BLR-SC-07", "BLR-SC-08"),
        runtime(DrivingDefect.RT_VALIDATE_REJECTIONS_KEEP_VALID, "BLR-SC-07"),
        runtime(DrivingDefect.RT_VALIDATE_IGNORES_OBJECT, "BLR-SC-08"),
        runtime(DrivingDefect.RT_VALIDATE_REMOVAL_INVALID, "BLR-SC-07"),
        runtime(DrivingDefect.RT_VALIDATE_WRITES, "BLR-SC-07", "BLR-SC-10"),
        runtime(DrivingDefect.RT_VALIDATE_RETURNS_DECISIONS, "BLR-SC-07"),
        runtime(DrivingDefect.RT_EVALUATE_ACCESS_UNCHECKED, "BLR-SC-08"),
        runtime(DrivingDefect.RT_EVALUATE_SCHEMA_READ_SUFFICES, "BLR-SC-08"),
        runtime(DrivingDefect.RT_VALIDATE_READ_UNCHECKED, "BLR-SC-08"),
        runtime(DrivingDefect.RT_VALIDATE_CREATE_SUFFICES_FOR_OBJECT, "BLR-SC-08"),
        runtime(DrivingDefect.RT_VALIDATE_CREATE_UNCHECKED, "BLR-SC-08"),
        runtime(DrivingDefect.RT_ANALYZE_ACCESS_UNCHECKED, "BLR-SC-08"),
        runtime(DrivingDefect.RT_OBJECT_MISSING_AS_DENIED, "BLR-SC-08"),
        runtime(DrivingDefect.RT_OBJECT_SCOPE_DISCLOSES_MISSING, "BLR-SC-08"),
        runtime(DrivingDefect.RT_OBJECT_OF_OTHER_TENANT_VISIBLE, "BLR-SC-08"),
        runtime(DrivingDefect.RT_ANALYZE_UNSORTED, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_ALL_STANDS, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_PACKAGE_FILTER_IGNORED, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_VERSION_WITHOUT_PACKAGE_ACCEPTED, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_VERSION_UNCHECKED, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_VERSION_IGNORED, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_WRITES_ALWAYS, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_WRITES_DROPPED, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_READS_DROPPED, "BLR-SC-09"),
        runtime(DrivingDefect.RT_ANALYZE_WRITES, "BLR-SC-10"),
        runtime(DrivingDefect.RT_FIND_WRITES, "BLR-SC-10", "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_IGNORES_TENANT, "BLR-SC-11"),
        runtime(DrivingDefect.RT_FIND_SHOWS_UNREADABLE, "BLR-SC-11"),
        runtime(DrivingDefect.RT_FIND_SIGNED_ORDER, "BLR-SC-11"),
        runtime(DrivingDefect.RT_FIND_UNSORTED, "BLR-SC-11"),
        runtime(DrivingDefect.RT_FIND_CURSOR_INCLUSIVE, "BLR-SC-11", "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_IGNORES_LIMIT, "BLR-SC-11", "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_LIMIT_UNCHECKED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_LIMIT_MAX_EXCLUSIVE, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_LIMIT_ABOVE_MAX_ACCEPTED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_LIMIT_ZERO_ACCEPTED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_LIMIT_ONE_REFUSED, "BLR-SC-11", "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_DEFAULT_LIMIT_WRONG, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_HIDDEN_COUNTS, "BLR-SC-11"),
        runtime(DrivingDefect.RT_FIND_CURSOR_FOR_HIDDEN, "BLR-SC-11"),
        runtime(DrivingDefect.RT_FIND_CURSOR_ALWAYS, "BLR-SC-11", "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_CURSOR_UNCHECKED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_VALUE_TYPE_UNCHECKED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_OTHER_ADDRESS_ACCEPTED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_INDEX_BEFORE_ADDRESS, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_ACCESS_AFTER_INPUT, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_TYPE_READ_UNCHECKED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_UNDECLARED_ATTRIBUTE_ALLOWED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_VERSION_ZERO, "BLR-SC-11"),
        runtime(DrivingDefect.RT_FIND_NOT_INDEXED_ACCEPTED, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_NOT_INDEXED_AS_INVALID, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_INDEX_BEFORE_TYPE_READ, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_INDEX_BEFORE_DECLARATION, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_INDEX_AFTER_LIMIT, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_INDEX_AFTER_CURSOR, "BLR-SC-12"),
        runtime(DrivingDefect.RT_FIND_INDEX_AFTER_VALUE_TYPE, "BLR-SC-12"),
        allowlist(DrivingDefect.AL_READY_UNCHECKED, "ALW-SC-01"),
        allowlist(DrivingDefect.AL_MERGES_INSTEAD_OF_REPLACING, "ALW-SC-02", "ALW-SC-05"),
        allowlist(DrivingDefect.AL_VERSION_NOT_INCREMENTED, "ALW-SC-02", "ALW-SC-04", "ALW-SC-09", "ALW-SC-10"),
        allowlist(DrivingDefect.AL_INITIAL_EMPTY_VERSION_ONE, "ALW-SC-02", "ALW-SC-09"),
        allowlist(DrivingDefect.AL_FIRST_VERSION_TWO, "ALW-SC-02", "ALW-SC-09", "ALW-SC-10"),
        allowlist(DrivingDefect.AL_EQUAL_LIST_CHANGES, "ALW-SC-02", "ALW-SC-03", "ALW-SC-06", "ALW-SC-09"),
        allowlist(DrivingDefect.AL_COMPARE_ORDER_SENSITIVE, "ALW-SC-03"),
        allowlist(DrivingDefect.AL_COMPARE_IGNORES_VALIDITY, "ALW-SC-04"),
        allowlist(DrivingDefect.AL_COMPARE_IGNORES_REVOCATION, "ALW-SC-04"),
        allowlist(DrivingDefect.AL_COMPARE_IGNORES_KEY, "ALW-SC-04"),
        allowlist(DrivingDefect.AL_COMPARE_IGNORES_PRINCIPAL, "ALW-SC-04"),
        allowlist(
            DrivingDefect.AL_CHANGE_NOT_RECORDED,
            "ALW-SC-04", "ALW-SC-05", "ALW-SC-06", "ALW-SC-07", "ALW-SC-09", "ALW-SC-10",
        ),
        allowlist(DrivingDefect.AL_EVENT_ACTOR_IGNORES_CHANGED_BY, "ALW-SC-05", "ALW-SC-06"),
        allowlist(DrivingDefect.AL_EVENT_DEFAULT_ACTOR_WRONG, "ALW-SC-05", "ALW-SC-06"),
        allowlist(DrivingDefect.AL_EVENT_OBJECT_WRONG, "ALW-SC-05", "ALW-SC-06"),
        allowlist(DrivingDefect.AL_EVENT_VERSION_STALE, "ALW-SC-05", "ALW-SC-06", "ALW-SC-10"),
        allowlist(DrivingDefect.AL_EVENT_SWAPS_ADDED_AND_REMOVED, "ALW-SC-05", "ALW-SC-10"),
        allowlist(DrivingDefect.AL_EVENT_OMITS_CHANGED, "ALW-SC-04", "ALW-SC-05"),
        allowlist(DrivingDefect.AL_EVENT_PRINCIPAL_CHANGE_NOT_COUNTED, "ALW-SC-04", "ALW-SC-05"),
        allowlist(DrivingDefect.AL_DUPLICATE_KEY_ACCEPTED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_KEY_PRINCIPAL_CONFLICT_ACCEPTED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_KEY_WITH_AND_WITHOUT_PRINCIPAL_ACCEPTED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_SHARED_KEY_REJECTED, "ALW-SC-07"),
        allowlist(DrivingDefect.AL_KEY_FORM_UNCHECKED, "ALW-SC-06", "ALW-SC-09"),
        allowlist(DrivingDefect.AL_KEY_FORM_LENGTH_ONLY, "ALW-SC-06", "ALW-SC-09"),
        allowlist(DrivingDefect.AL_KEY_FORM_DECODES_ONLY, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_KEY_DER_UNCHECKED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_KEY_TRAILING_DER_ACCEPTED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_KEY_ALGORITHM_UNCHECKED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_KEY_CURVE_UNCHECKED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_VALID_P256_REFUSED, "ALW-SC-04", "ALW-SC-07"),
        allowlist(DrivingDefect.AL_INVALID_APPLIED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_INVALID_NOT_RECORDED, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_REJECTION_ACTOR_SYSTEM, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_REJECTION_NAMES_KEYS, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_REJECTION_INITIAL_VERSION_ONE, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_REJECTION_VERSION_NEXT, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_REJECTION_INSTALLATION_ID_WRONG, "ALW-SC-06"),
        allowlist(DrivingDefect.AL_UNKNOWN_TENANT_ADOPTS, "ALW-SC-08"),
        allowlist(DrivingDefect.AL_SUSPENDED_ADOPTS, "ALW-SC-08"),
        allowlist(DrivingDefect.AL_DELETION_PENDING_ADOPTS, "ALW-SC-08"),
        allowlist(DrivingDefect.AL_DELETED_AS_SUSPENDED, "ALW-SC-08"),
        allowlist(DrivingDefect.AL_SCOPES_SHARE_STATE, "ALW-SC-05", "ALW-SC-06", "ALW-SC-07", "ALW-SC-09"),
        allowlist(DrivingDefect.AL_INSTALLATION_ID_UNCHECKED, "ALW-SC-09"),
        allowlist(DrivingDefect.AL_INSTALLATION_VALIDATED_LATE, "ALW-SC-09"),
        allowlist(DrivingDefect.AL_INSTALLATION_EVENT_ID_WRONG, "ALW-SC-09"),
        allowlist(DrivingDefect.AL_FAILURE_KEEPS_STATE, "ALW-SC-10"),
        allowlist(DrivingDefect.AL_FAILURE_CONSUMES_VERSION, "ALW-SC-10"),
        allowlist(DrivingDefect.AL_FAILURE_RECORDS_EVENT, "ALW-SC-10"),
        allowlist(DrivingDefect.AL_FAILURE_WRONG_CODE, "ALW-SC-10"),
        allowlist(DrivingDefect.AL_FAILURE_RETRY_LEAVES_STAND, "ALW-SC-10"),
        allowlist(DrivingDefect.AL_EQUAL_LIST_REPORTS_CHANGED, "ALW-SC-02", "ALW-SC-03", "ALW-SC-06", "ALW-SC-09"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_SETTINGS, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_ORDER_SENSITIVE, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_ENDPOINTS, "OBP-SC-01", "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_SECRETS, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_REFERENCES, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_SINGLE_HOLDER, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_LOCATION, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_ADAPTER_TYPE, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_TARGET_ID, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_WORKLOAD, "OBP-SC-02"),
        binding(DrivingDefect.OB_COMPARE_IGNORES_ACCOUNTS, "OBP-SC-02"),
        binding(DrivingDefect.OB_EQUAL_LIST_RECORDED, "OBP-SC-02", "OBP-SC-08"),
        binding(DrivingDefect.OB_CHANGE_NOT_RECORDED, "OBP-SC-01", "OBP-SC-02", "OBP-SC-07", "OBP-SC-08", "OBP-SC-09", "OBP-SC-10"),
        binding(DrivingDefect.OB_EVENT_ACTOR_IGNORES_CHANGED_BY, "OBP-SC-01"),
        binding(DrivingDefect.OB_EVENT_DEFAULT_ACTOR_WRONG, "OBP-SC-01"),
        binding(DrivingDefect.OB_EVENT_NAMES_LOCATION, "OBP-SC-01"),
        binding(DrivingDefect.OB_EVENT_NAMES_HOST, "OBP-SC-01"),
        binding(DrivingDefect.OB_EVENT_NAMES_SECRET, "OBP-SC-01"),
        binding(DrivingDefect.OB_EVENT_OMITS_CHANGED, "OBP-SC-01", "OBP-SC-02"),
        binding(DrivingDefect.OB_CLAIM_REFERENCE_NOT_HELD, "OBP-SC-05"),
        binding(DrivingDefect.OB_EVENT_SWAPS_ADDED_AND_REMOVED, "OBP-SC-01", "OBP-SC-07", "OBP-SC-08", "OBP-SC-10"),
        binding(DrivingDefect.OB_ID_FORM_UNCHECKED, "OBP-SC-03"),
        binding(DrivingDefect.OB_ID_LENGTH_65_ACCEPTED, "OBP-SC-03"),
        binding(DrivingDefect.OB_ID_LENGTH_64_REFUSED, "OBP-SC-03"),
        binding(DrivingDefect.OB_ID_EMPTY_ACCEPTED, "OBP-SC-03"),
        binding(DrivingDefect.OB_ID_DOT_ACCEPTED, "OBP-SC-03"),
        binding(DrivingDefect.OB_ID_UNICODE_ACCEPTED, "OBP-SC-03"),
        binding(DrivingDefect.OB_ID_DUPLICATE_ACCEPTED, "OBP-SC-03", "OBP-SC-05"),
        binding(DrivingDefect.OB_SOURCE_WITHOUT_LOCATION_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_CSV_RELATIVE_PATH_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_SUCCESSFACTORS_LOCATION_UNCHECKED, "OBP-SC-04"),
        binding(DrivingDefect.OB_SUCCESSFACTORS_EMPTY_PORT_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_NETWORK_WITHOUT_ENDPOINT_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_NETWORK_WITHOUT_SECRET_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_CUSTOM_TYPES_REFUSED, "OBP-SC-04"),
        binding(DrivingDefect.OB_TARGET_WITHOUT_TARGET_ID_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_TARGET_WITHOUT_ENDPOINT_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_TARGET_DUPLICATE_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_TARGET_REQUIRES_SECRET, "OBP-SC-04", "OBP-SC-05"),
        binding(DrivingDefect.OB_SOURCE_WITH_REFERENCES_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_REFERENCE_EQUALS_SECRET_ACCEPTED, "OBP-SC-04"),
        binding(DrivingDefect.OB_CLAIM_SECRET_UNCHECKED, "OBP-SC-05"),
        binding(DrivingDefect.OB_CLAIM_WORKLOAD_UNCHECKED, "OBP-SC-05"),
        binding(DrivingDefect.OB_CLAIM_LOCATION_UNCHECKED, "OBP-SC-05", "OBP-SC-10"),
        binding(DrivingDefect.OB_CLAIM_REFERENCE_UNCHECKED, "OBP-SC-05"),
        binding(DrivingDefect.OB_CLAIM_NAMES_HOLDER, "OBP-SC-05"),
        binding(DrivingDefect.OB_CLAIM_NOT_RELEASED, "OBP-SC-05", "OBP-SC-10"),
        binding(DrivingDefect.OB_CLAIM_HELD_BY_REJECTED, "OBP-SC-05", "OBP-SC-10"),
        binding(DrivingDefect.OB_OMITTED_BINDING_ACCEPTED, "OBP-SC-06"),
        binding(DrivingDefect.OB_BOTH_LISTS_ACCEPTED, "OBP-SC-06"),
        binding(DrivingDefect.OB_INVALID_APPLIED, "OBP-SC-03", "OBP-SC-04", "OBP-SC-05", "OBP-SC-06", "OBP-SC-11"),
        binding(DrivingDefect.OB_INVALID_NOT_RECORDED, "OBP-SC-03", "OBP-SC-04", "OBP-SC-05", "OBP-SC-06", "OBP-SC-11"),
        binding(DrivingDefect.OB_REMOVAL_NOT_PROPAGATED, "OBP-SC-06", "OBP-SC-07", "OBP-SC-10"),
        binding(DrivingDefect.OB_SOURCE_REMOVAL_PROPAGATED, "OBP-SC-06", "OBP-SC-07"),
        binding(DrivingDefect.OB_REPLACEMENT_REMOVES_TARGET, "OBP-SC-07", "OBP-SC-08"),
        binding(DrivingDefect.OB_UNKNOWN_ID_IGNORED, "OBP-SC-08"),
        binding(DrivingDefect.OB_UNKNOWN_ID_REMOVES_ALL, "OBP-SC-08"),
        binding(DrivingDefect.OB_UNKNOWN_ID_REMOVES_ONE, "OBP-SC-08"),
        binding(DrivingDefect.OB_UNKNOWN_ID_RECORDED, "OBP-SC-08"),
        binding(DrivingDefect.OB_UNKNOWN_ID_RECORDED_ON_CHANGE, "OBP-SC-08"),
        binding(DrivingDefect.OB_REMOVAL_ONLY_IGNORED, "OBP-SC-08"),
        binding(DrivingDefect.OB_UNKNOWN_ID_REMOVES_REPLACED, "OBP-SC-08"),
        binding(DrivingDefect.OB_TENANTS_SHARE_STATE, "OBP-SC-05", "OBP-SC-09", "OBP-SC-10", "OBP-SC-11"),
        binding(DrivingDefect.OB_FOREIGN_TENANT_ACCEPTED, "OBP-SC-11"),
        binding(DrivingDefect.OB_REJECT_ERROR_NAMES_FOREIGN_TENANT, "OBP-SC-11"),
        binding(DrivingDefect.OB_REJECT_EVENT_NAMES_FOREIGN_TENANT, "OBP-SC-11"),
        binding(DrivingDefect.OB_FAILURE_KEEPS_STATE, "OBP-SC-10"),
        binding(DrivingDefect.OB_FAILURE_HOLDS_CLAIMS, "OBP-SC-10"),
        binding(DrivingDefect.OB_FAILURE_FREES_CLAIMS, "OBP-SC-10"),
        binding(DrivingDefect.OB_FAILURE_RECORDS_EVENT, "OBP-SC-10"),
        binding(DrivingDefect.OB_FAILURE_REMOVES_TARGET, "OBP-SC-10"),
        binding(DrivingDefect.OB_FAILURE_WRONG_CODE, "OBP-SC-10"),
        undetermined(DrivingDefect.UV_LIST_SIGNED_ORDER, "UVP-SC-01"),
        undetermined(DrivingDefect.UV_LIST_SIGNED_LOW_BITS, "UVP-SC-01"),
        undetermined(DrivingDefect.UV_LIST_UNSORTED, "UVP-SC-01", "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_ATTRIBUTE_ORDER_DESCENDING, "UVP-SC-01", "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_ATTRIBUTE_ORDER_IGNORES_CASE, "UVP-SC-01"),
        undetermined(DrivingDefect.UV_LIST_CURSOR_INCLUSIVE, "UVP-SC-01", "UVP-SC-02", "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_CURSOR_WITHOUT_ATTRIBUTE, "UVP-SC-01", "UVP-SC-02", "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_CURSOR_FORM_UNCHECKED, "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_CURSOR_UUID_LOOSE, "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_CURSOR_ATTRIBUTE_UNCHECKED, "UVP-SC-02"),
        undetermined(DrivingDefect.UV_CONTEXT_TENANT_DEFAULTS, "UVP-SC-03", "UVP-SC-06", "UVP-SC-09"),
        undetermined(DrivingDefect.UV_LIST_IGNORES_LIMIT, "UVP-SC-01", "UVP-SC-02", "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_LIMIT_UNCHECKED, "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_LIMIT_MAX_EXCLUSIVE, "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_LIMIT_ABOVE_MAX_ACCEPTED, "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_LIMIT_ZERO_ACCEPTED, "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_LIMIT_ONE_REFUSED, "UVP-SC-01", "UVP-SC-02", "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_DEFAULT_LIMIT_WRONG, "UVP-SC-02"),
        undetermined(DrivingDefect.UV_LIST_CURSOR_ALWAYS, "UVP-SC-01", "UVP-SC-02", "UVP-SC-03", "UVP-SC-04"),
        undetermined(DrivingDefect.UV_LIST_CURSOR_FOR_HIDDEN, "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_IGNORES_TENANT, "UVP-SC-01", "UVP-SC-04"),
        undetermined(DrivingDefect.UV_LIST_PERMISSION_ONLY, "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_POLICY_ONLY, "UVP-SC-03", "UVP-SC-08"),
        undetermined(DrivingDefect.UV_LIST_PERMISSION_AT_OBJECT, "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_SHOWS_UNREADABLE, "UVP-SC-03", "UVP-SC-08"),
        undetermined(DrivingDefect.UV_LIST_HIDDEN_COUNTS_AGAINST_LIMIT, "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_RESTRICTED_NEVER, "UVP-SC-03"),
        undetermined(DrivingDefect.UV_LIST_RESTRICTED_ALWAYS, "UVP-SC-01"),
        undetermined(
            DrivingDefect.UV_PREVIEW_WRITES,
            "UVP-SC-04", "UVP-SC-07", "UVP-SC-08", "UVP-SC-09", "UVP-SC-10", "UVP-SC-11",
        ),
        undetermined(
            DrivingDefect.UV_PREVIEW_REMOVES_MARK,
            "UVP-SC-04", "UVP-SC-05", "UVP-SC-07", "UVP-SC-08", "UVP-SC-09", "UVP-SC-10", "UVP-SC-11",
        ),
        undetermined(DrivingDefect.UV_PREVIEW_DROPS_VALUE, "UVP-SC-04", "UVP-SC-05", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_PREVIEW_POLICY_IGNORED, "UVP-SC-06"),
        undetermined(DrivingDefect.UV_PREVIEW_PERMISSION_AT_OBJECT, "UVP-SC-06"),
        undetermined(DrivingDefect.UV_PREVIEW_ACCEPTS_CONFIRM_PERMISSION, "UVP-SC-06", "UVP-SC-08"),
        undetermined(DrivingDefect.UV_PREVIEW_MARK_BEFORE_PERMISSION, "UVP-SC-06"),
        undetermined(DrivingDefect.UV_PREVIEW_IGNORES_TENANT, "UVP-SC-06"),
        undetermined(DrivingDefect.UV_DIGEST_IGNORES_VALUE, "UVP-SC-05", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_DIGEST_IGNORES_RULE_STAND, "UVP-SC-05", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_DIGEST_IGNORES_READ_VERSION, "UVP-SC-05", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_DIGEST_IGNORES_BLOCK_VERSION, "UVP-SC-05", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_DIGEST_VARIES, "UVP-SC-04", "UVP-SC-07", "UVP-SC-08", "UVP-SC-10", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_DIGEST_UPPERCASE, "UVP-SC-04"),
        undetermined(DrivingDefect.UV_DIGEST_TRUNCATED, "UVP-SC-04"),
        undetermined(DrivingDefect.UV_CONFIRM_DIGEST_OPTIONAL, "UVP-SC-07"),
        undetermined(DrivingDefect.UV_CONFIRM_COMMAND_OPTIONAL, "UVP-SC-07"),
        undetermined(DrivingDefect.UV_CONFIRM_COMMAND_FORM_UNCHECKED, "UVP-SC-07"),
        undetermined(DrivingDefect.UV_CONFIRM_COMMAND_LENGTH_127, "UVP-SC-07"),
        undetermined(DrivingDefect.UV_CONFIRM_COMMAND_LENGTH_129, "UVP-SC-07"),
        undetermined(DrivingDefect.UV_CONFIRM_INPUTS_AFTER_PERMISSION, "UVP-SC-07"),
        undetermined(DrivingDefect.UV_CONFIRM_NOT_WRITING_VALUE, "UVP-SC-08", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_CONFIRM_WRITES_STALE_VALUE, "UVP-SC-11"),
        undetermined(DrivingDefect.UV_CONFIRM_KEEPS_MARK, "UVP-SC-07", "UVP-SC-08", "UVP-SC-10", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_CONFIRM_NOT_RECORDED, "UVP-SC-08", "UVP-SC-11"),
        undetermined(DrivingDefect.UV_CONFIRM_REPEAT_REFUSED, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_REPLAY_REQUIRES_READ, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_REPEAT_RECORDS_AGAIN, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_COMMAND_CONFLICT_IGNORED, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_COMMAND_IGNORES_TENANT, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_COMMAND_IGNORES_ISSUER, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_CONFLICT_IGNORES_DIGEST, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_CONFLICT_IGNORES_OBJECT, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_CONFLICT_IGNORES_ATTRIBUTE, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_INPUTS_AFTER_MARK, "UVP-SC-07", "UVP-SC-08", "UVP-SC-09"),
        undetermined(DrivingDefect.UV_CAUSE_COMPARES_PRINCIPAL_ID_ONLY, "UVP-SC-10"),
        undetermined(DrivingDefect.UV_CONFIRM_COMMAND_SHARED_ACROSS_PRINCIPALS, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_READ_PERMISSION_ONLY, "UVP-SC-09"),
        undetermined(DrivingDefect.UV_CONFIRM_REQUIRES_READ, "UVP-SC-08"),
        undetermined(DrivingDefect.UV_CONFIRM_POLICY_IGNORED, "UVP-SC-09"),
        undetermined(DrivingDefect.UV_CONFIRM_PERMISSION_AT_OBJECT, "UVP-SC-09"),
        undetermined(DrivingDefect.UV_CONFIRM_MARK_BEFORE_PERMISSION, "UVP-SC-09"),
        undetermined(DrivingDefect.UV_CONFIRM_DIGEST_BEFORE_MARK, "UVP-SC-09", "UVP-SC-10"),
        undetermined(DrivingDefect.UV_CONFIRM_DIGEST_BEFORE_CAUSES, "UVP-SC-10"),
        undetermined(DrivingDefect.UV_CONFIRM_DIGEST_UNCHECKED, "UVP-SC-11"),
        undetermined(DrivingDefect.UV_CONFIRM_REFUSAL_REMOVES_MARK, "UVP-SC-11"),
        undetermined(DrivingDefect.UV_CONFIRM_IGNORES_TENANT, "UVP-SC-09"),
        undetermined(DrivingDefect.UV_CAUSE_SELF_ALLOWED, "UVP-SC-10"),
        undetermined(DrivingDefect.UV_CAUSE_UNKNOWN_ALLOWED, "UVP-SC-10"),
        undetermined(DrivingDefect.UV_CAUSE_ANY_REFUSED, "UVP-SC-10"),
    )

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Szenarien rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            assertTrue(it.failing.isNotEmpty(), "${it.defect} färbt kein Szenario rot")
            val report = DrivingMemoryContracts.ports.getValue(it.portId)(it.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            assertEquals(emptyList<String>(), report.errors.map { f -> f.fixtureId }, "nicht beobachtbar: $detail")
            assertEquals(it.failing, report.failures.map { failure -> failure.fixtureId }.toSet(), detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jedes Szenario jedes Ports ist durch eine Verletzung gedeckt`() =
        DrivingMemoryContracts.ports.keys.map { port ->
            DynamicTest.dynamicTest(port) {
                val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
                val all = DrivingMemoryContracts.ports.getValue(port)(null).cases.map { it.fixtureId }.toSet()
                assertEquals(all, covered, "Szenarien ohne Verletzung, die sie rot färbt: ${all - covered}")
            }
        }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = DrivingDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertEquals(1, violations.count { it.defect == defect }, "$defect ist nicht genau einmal eingespielt")
        }
    }

    @TestFactory
    fun `der Port einer Verletzung folgt dem Praefix ihres Namens`() = violations.map {
        DynamicTest.dynamicTest(it.defect.name) {
            val prefix = mapOf(
                "business-logic-runtime" to "RT_", "allowlist" to "AL_", "operator-binding" to "OB_",
                "undetermined-value" to "UV_",
            )
            assertTrue(it.defect.name.startsWith(prefix.getValue(it.portId)), "${it.defect} in ${it.portId}")
        }
    }
}
