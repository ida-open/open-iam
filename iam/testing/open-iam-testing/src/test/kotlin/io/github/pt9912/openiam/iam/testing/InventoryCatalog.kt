package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.testing.memory.InventoryDefect
import io.github.pt9912.openiam.iam.testing.memory.PageDefect

/** Die Szenarien, die je Inventarverletzung aus ihrem Orakel heraus fehlschlagen. */
internal object InventoryCatalog {
    private const val REQUEST = "INV-SC-01"
    private const val REPORT = "INV-SC-02"
    private const val PREVIEW = "INV-SC-03"
    private const val ASSIGN = "INV-SC-04"
    private const val EXEMPT = "INV-SC-05"
    private const val LIFT = "INV-SC-06"
    private const val EXEMPTIONS = "INV-SC-07"

    val defects = mapOf(
        InventoryDefect.REQUEST_SECOND_ACTIVE to v(REQUEST),
        InventoryDefect.REQUEST_NO_MAPPING to v(REQUEST),
        InventoryDefect.REQUEST_FOREIGN_TARGET to v(REQUEST),
        InventoryDefect.REQUEST_REPLAY_AS_NEW to v(REQUEST),
        InventoryDefect.REPORT_EMPTY_WITHOUT_RUN to v(REPORT),
        InventoryDefect.REPORT_NEWEST_RUN to v(REPORT),
        InventoryDefect.REPORT_TEXT_ORDER to v(REPORT),
        InventoryDefect.REPORT_EXPOSES_HIDDEN to v(REPORT),
        InventoryDefect.REPORT_MASKS_ORPHAN to v(REPORT),
        InventoryDefect.PREVIEW_REORDERS to v(PREVIEW),
        InventoryDefect.PREVIEW_ONLY_ADDS to v(PREVIEW, ASSIGN),
        InventoryDefect.PREVIEW_EXPOSES_HIDDEN to v(PREVIEW),
        InventoryDefect.DIGEST_IGNORES_ACCOUNT_CHANGE to v(PREVIEW, ASSIGN),
        InventoryDefect.DIGEST_IGNORES_MAPPING_VERSION to v(PREVIEW),
        InventoryDefect.DIGEST_IGNORES_DESIRED_VERSION to v(PREVIEW),
        InventoryDefect.DIGEST_IGNORES_IDENTITY_VERSION to v(PREVIEW),
        InventoryDefect.DIGEST_IGNORES_LIFECYCLE_VERSION to v(PREVIEW),
        InventoryDefect.DIGEST_IGNORES_CHANGES to v(PREVIEW),
        InventoryDefect.PREVIEW_WRITES to v(PREVIEW, ASSIGN),
        InventoryDefect.ASSIGN_PARTIAL_BATCH to v(ASSIGN),
        InventoryDefect.ASSIGN_WRONG_DIGEST to v(ASSIGN),
        InventoryDefect.ASSIGN_DUPLICATE to v(ASSIGN),
        InventoryDefect.ASSIGN_SAME_PERSON to v(ASSIGN),
        InventoryDefect.ASSIGN_NO_ATTRIBUTE_READ to v(ASSIGN),
        InventoryDefect.ASSIGN_DROPS_CHANGES to v(ASSIGN),
        InventoryDefect.EXEMPT_OWN_PERSON to v(EXEMPT),
        InventoryDefect.EXEMPT_EMPTY_REASON to v(EXEMPT),
        InventoryDefect.EXEMPT_NOW to v(EXEMPT),
        InventoryDefect.EXEMPT_DUPLICATE to v(EXEMPT),
        InventoryDefect.EXEMPT_AUDIT_REASON to v(EXEMPT),
        InventoryDefect.LIFT_DELETES_RECORD to v(LIFT),
        InventoryDefect.LIFT_RETAINS_REASON to v(LIFT),
        InventoryDefect.LIFT_DEMANDS_PERSON to v(LIFT),
        InventoryDefect.LIFT_ACCEPTS_ENDED to v(LIFT),
        InventoryDefect.LIFT_IGNORES_VERSION to v(LIFT),
        InventoryDefect.EXEMPTIONS_DROPS_ENDED to v(LIFT, EXEMPTIONS),
        InventoryDefect.EXEMPTIONS_UNSORTED to v(EXEMPTIONS),
        InventoryDefect.EXEMPTIONS_SIGNED_ORDER to v(EXEMPTIONS),
        InventoryDefect.EXEMPTIONS_OTHER_TARGET to v(EXEMPTIONS),
        InventoryDefect.EXEMPTIONS_SKIPS_OWN_PERMISSION to v(EXEMPTIONS),
        InventoryDefect.EXEMPTIONS_EXISTENCE_BEFORE_PERMISSION to v(EXEMPTIONS),
    )

    val pages = mapOf(
        PageDefect.LIMIT_IGNORED to v(REPORT, EXEMPTIONS),
        PageDefect.CURSOR_AT_LIMIT to v(REPORT, EXEMPTIONS),
        PageDefect.NO_CURSOR to v(REPORT, EXEMPTIONS),
    )
}
