package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.RepetitionDefect

/**
 * Die Verletzungen von [RepetitionDefect] je Port mit den Fällen, die rot werden müssen (Zusagen zur Wiederholung bei
 * Mandantenzustand, gelöschtem Objekt und Aufbewahrung, SPEC-443 Nr. 4, 5, 7; SPEC-300 Nr. 3). Jede Verletzung wirkt
 * allein im Fall ihrer Zusage: `006.21` und `009.10` (Mandantenzustand), `006.22` (gelöschtes Objekt), `009.11`
 * und `006.18` (Aufbewahrung). Die Menge ist gleich, nicht Teilmenge (`PseudonymViolationTest`).
 */
internal object RepetitionViolations {
    private const val REID = "reidentification"
    private const val RUN = "pseudonymization-run"
    private const val LOCKED_REID = "PSEUDO-E2E-006.21"
    private const val DELETED_OBJECT = "PSEUDO-E2E-006.22"
    private const val LOCKED_RUN = "PSEUDO-E2E-009.10"
    private const val RETENTION = "PSEUDO-E2E-009.11"

    /** Die Verletzungen des Mandantenzustands, die in beiden Ports wirken: die Wiederholung, die Codes, die Wirkung. */
    private val both = listOf(
        RepetitionDefect.READ_STATE_UNCHECKED,
        RepetitionDefect.REPEAT_STATE_UNCHECKED,
        RepetitionDefect.REPEAT_STATE_AFTER_CONTENT,
        RepetitionDefect.REPEAT_STATE_AFTER_PERMISSION,
        RepetitionDefect.SUSPENDED_ACTIVE,
        RepetitionDefect.DELETION_PENDING_ACTIVE,
        RepetitionDefect.DELETED_AS_SUSPENDED,
        RepetitionDefect.SUSPENDED_WRONG_CODE,
        RepetitionDefect.SUSPENSION_ALL_TENANTS,
        RepetitionDefect.SUSPENSION_DROPS_RECORDS,
        RepetitionDefect.REFUSAL_RECORDED,
    )

    private val reidOnly = listOf(
        RepetitionDefect.REQUEST_STATE_UNCHECKED,
        RepetitionDefect.DECIDE_STATE_UNCHECKED,
        RepetitionDefect.EXECUTE_STATE_UNCHECKED,
        RepetitionDefect.REFUSED_DECIDE_APPLIES,
        RepetitionDefect.REFUSED_EXECUTE_USES,
    )

    private val runOnly = listOf(
        RepetitionDefect.LIST_STATE_UNCHECKED,
        RepetitionDefect.RESUME_STATE_UNCHECKED,
        RepetitionDefect.REFUSED_RESUME_APPLIES,
        RepetitionDefect.REFUSED_RESUME_APPLIES_AND_RECORDS,
    )

    private val deletedObject = listOf(
        RepetitionDefect.DELETE_KEEPS_OBJECT,
        RepetitionDefect.REQUEST_REPEAT_NEEDS_OBJECT,
        RepetitionDefect.DECIDE_REPEAT_NEEDS_OBJECT,
        RepetitionDefect.REPEAT_AFTER_DELETE_SKIPS_PERMISSION,
        RepetitionDefect.REPEAT_AFTER_DELETE_SKIPS_READ,
        RepetitionDefect.REPEAT_AFTER_DELETE_OBJECT_LEVEL,
        RepetitionDefect.DELETE_DROPS_RECORD,
        RepetitionDefect.DELETE_DROPS_DIGEST,
    )

    private val retention = listOf(
        RepetitionDefect.RUN_RETENTION_IGNORED,
        RepetitionDefect.RUN_RETENTION_TOO_SHORT,
        RepetitionDefect.RUN_RETENTION_TOO_LONG,
        RepetitionDefect.RUN_RETENTION_FROM_REPEAT,
        RepetitionDefect.RUN_RETENTION_FROM_FIRST,
        RepetitionDefect.RUN_RETENTION_PURGES_ALL,
    )

    /** `Port`, Verletzung und die Fälle, die rot werden müssen. */
    val all: List<Triple<String, RepetitionDefect, Set<String>>> =
        (both + reidOnly).map { Triple(REID, it, setOf(LOCKED_REID)) } +
            (both + runOnly).map { Triple(RUN, it, setOf(LOCKED_RUN)) } +
            deletedObject.map { Triple(REID, it, setOf(DELETED_OBJECT)) } +
            retention.map { Triple(RUN, it, setOf(RETENTION)) } + listOf(
                Triple(REID, RepetitionDefect.RETENTION_EXCLUDES_EQUALITY, setOf("PSEUDO-E2E-006.18")),
                Triple(RUN, RepetitionDefect.RETENTION_EXCLUDES_EQUALITY, setOf(RETENTION)),
            )
}
