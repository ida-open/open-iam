package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.testing.memory.TargetDefect

/** Welche Fälle von `provisioning-target` je Verletzung des Doubles rot werden müssen. */
internal object TargetCatalog {
    val expected: Map<TargetDefect, Set<String>> = mapOf(
        TargetDefect.READ_IGNORES_MATCH_VALUE to v("TGT-CT-01", "TGT-CT-11"),
        TargetDefect.READ_EMPTY_IS_FAILURE to v("TGT-CT-01", "TGT-CT-11"),
        TargetDefect.READ_FIRST_HIT_ONLY to v("TGT-CT-01"),
        TargetDefect.READ_AMBIGUOUS_WITH_FAILURE to v("TGT-CT-01"),
        TargetDefect.READ_ERROR_WITH_MATCHES to v("TGT-CT-01"),
        TargetDefect.READ_ERROR_SWALLOWED to v("TGT-CT-01"),
        TargetDefect.READ_WRITES to v("TGT-CT-01", "TGT-CT-11"),
        TargetDefect.FOUND_BY_ALWAYS_EXTERNAL_ID to v("TGT-CT-01", "TGT-CT-11"),
        TargetDefect.NO_DIFFERENCES to v("TGT-CT-02"),
        TargetDefect.WRITES_WITHOUT_DIFFERENCE to v("TGT-CT-02"),
        TargetDefect.NULL_STATE_ACTIVATES to v("TGT-CT-03"),
        TargetDefect.NULL_ASSIGNMENTS_REVOKE_ALL to v("TGT-CT-03"),
        TargetDefect.REVOKES_OUTSIDE_POSITIVE_LIST to v("TGT-CT-03", "TGT-CT-12"),
        TargetDefect.IGNORES_STOP to v("TGT-CT-04"),
        TargetDefect.IGNORES_STOP_AFTER_FIRST to v("TGT-CT-04"),
        TargetDefect.CREATION_TAKES_OVER to v("TGT-CT-05", "TGT-CT-06"),
        TargetDefect.CREATION_REPORTS_ACCEPTED to v("TGT-CT-05", "TGT-CT-06"),
        TargetDefect.RETRY_REPORTS_ACCEPTED to v("TGT-CT-06"),
        TargetDefect.PROOF_AFTER_SEND to v("TGT-CT-06"),
        TargetDefect.RETRY_NEW_PROOF to v("TGT-CT-05", "TGT-CT-06"),
        TargetDefect.MARKER_NOT_WRITTEN to v("TGT-CT-06"),
        TargetDefect.LOST_RESPONSE_AS_RETRYABLE to v("TGT-CT-06"),
        TargetDefect.ASSIGNS_BEFORE_REVOKES to v("TGT-CT-12", "TGT-CT-14"),
        TargetDefect.STOPS_AT_FAILED_REVOKE to v("TGT-CT-14"),
        TargetDefect.ASSIGNS_AFTER_FAILED_REVOKE to v("TGT-CT-14"),
        TargetDefect.ASSIGNS_TWICE to v("TGT-CT-02", "TGT-CT-14"),
        TargetDefect.DEACTIVATES_TWICE to v("TGT-CT-14"),
        TargetDefect.RESENDS_EFFECTIVE_REVOKES to v("TGT-CT-14"),
        TargetDefect.FAILURE_SWALLOWED to v("TGT-CT-12", "TGT-CT-14"),
        TargetDefect.RETRYABLE_AS_PERMANENT to v("TGT-CT-14"),
        TargetDefect.REJECTED_NULL_WITHOUT_REJECTION to v("TGT-CT-14"),
        TargetDefect.REJECTED_INCLUDES_ACCEPTED to v("TGT-CT-14"),
        TargetDefect.REJECTED_REVERSED to v("TGT-CT-14"),
        TargetDefect.REJECTED_WITHOUT_REASON to v("TGT-CT-14"),
        TargetDefect.REJECTED_WITHOUT_GRANT to v("TGT-CT-14"),
    )
}
