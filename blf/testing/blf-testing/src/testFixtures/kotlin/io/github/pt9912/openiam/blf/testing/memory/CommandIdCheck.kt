package io.github.pt9912.openiam.blf.testing.memory

/** Die Form der `commandId` an einem Driving Port (SPEC-443 Nr. 1); die Verletzungen verschieben je einen Rand. */
internal object CommandIdCheck {
    private fun form(characters: String, min: Int = 1, max: Int = 128) = Regex("$characters{$min,$max}")

    private const val ALLOWED = "[A-Za-z0-9_.:-]"
    private val standard = form(ALLOWED)
    private const val PUNCTUATION = "_.:-"

    /** Die Form, die eine Verletzung statt der Form der Spezifikation prüft. */
    private val deviating = mapOf(
        PseudonymDefect.COMMAND_ID_MAX_129 to form(ALLOWED, max = 129),
        PseudonymDefect.COMMAND_ID_MAX_127 to form(ALLOWED, max = 127),
        PseudonymDefect.COMMAND_ID_EMPTY_ACCEPTED to form(ALLOWED, min = 0),
        PseudonymDefect.COMMAND_ID_MIN_TWO to form(ALLOWED, min = 2),
        PseudonymDefect.COMMAND_ID_WIDE_RANGE to form("[A-z0-9_.:-]"),
        PseudonymDefect.COMMAND_ID_NO_COLON to form("[A-Za-z0-9_.-]"),
        PseudonymDefect.COMMAND_ID_NO_UNDERSCORE to form("[A-Za-z0-9.:-]"),
        PseudonymDefect.COMMAND_ID_NO_UPPER_A to form("[B-Za-z0-9_.:-]"),
        PseudonymDefect.COMMAND_ID_NO_UPPER_Z to form("[A-Ya-z0-9_.:-]"),
        PseudonymDefect.COMMAND_ID_NO_LOWER_Z to form("[A-Za-y0-9_.:-]"),
        PseudonymDefect.COMMAND_ID_LINE_END_ACCEPTED to Regex("$ALLOWED{1,128}\n?"),
    )

    /** Wahr, wenn [commandId] die Form hat, die [defect] zulässt; ohne Verletzung die Form der Spezifikation. */
    fun valid(commandId: String, defect: PseudonymDefect?): Boolean = when (defect) {
        PseudonymDefect.COMMAND_ID_FORM_UNCHECKED -> true
        PseudonymDefect.COMMAND_ID_UNICODE_WORD ->
            commandId.length in 1..128 && commandId.all { it.isLetterOrDigit() || it in PUNCTUATION }
        PseudonymDefect.COMMAND_ID_FIRST_CHAR_ONLY ->
            commandId.length in 1..128 && standard.matches(commandId.take(1))
        else -> (defect?.let { deviating[it] } ?: standard).matches(commandId)
    }
}
