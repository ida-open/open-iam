package io.github.pt9912.openiam.blf.testing.memory

/** Die Form der `commandId` an einem Driving Port (SPEC-443 Nr. 1); die Verletzungen verschieben je einen Rand. */
internal object CommandIdCheck {
    private fun form(characters: String, min: Int = 1, max: Int = 128) = Regex("$characters{$min,$max}")

    private const val ALLOWED = "[A-Za-z0-9_.:-]"
    private val standard = form(ALLOWED)
    private val allowedPunctuation = "_.:-"

    /** Wahr, wenn [commandId] die Form hat, die [defect] zulässt; ohne Verletzung die Form der Spezifikation. */
    fun valid(commandId: String, defect: PseudonymDefect?): Boolean = when (defect) {
        PseudonymDefect.COMMAND_ID_FORM_UNCHECKED -> true
        PseudonymDefect.COMMAND_ID_MAX_129 -> form(ALLOWED, max = 129).matches(commandId)
        PseudonymDefect.COMMAND_ID_MAX_127 -> form(ALLOWED, max = 127).matches(commandId)
        PseudonymDefect.COMMAND_ID_EMPTY_ACCEPTED -> form(ALLOWED, min = 0).matches(commandId)
        PseudonymDefect.COMMAND_ID_MIN_TWO -> form(ALLOWED, min = 2).matches(commandId)
        PseudonymDefect.COMMAND_ID_UNICODE_WORD ->
            commandId.length in 1..128 && commandId.all { it.isLetterOrDigit() || it in allowedPunctuation }
        PseudonymDefect.COMMAND_ID_WIDE_RANGE -> form("[A-z0-9_.:-]").matches(commandId)
        PseudonymDefect.COMMAND_ID_NO_UNDERSCORE -> form("[A-Za-z0-9.:-]").matches(commandId)
        PseudonymDefect.COMMAND_ID_NO_UPPER_Z -> form("[A-Ya-z0-9_.:-]").matches(commandId)
        PseudonymDefect.COMMAND_ID_NO_LOWER_Z -> form("[A-Za-y0-9_.:-]").matches(commandId)
        PseudonymDefect.COMMAND_ID_NO_COLON -> form("[A-Za-z0-9_.-]").matches(commandId)
        PseudonymDefect.COMMAND_ID_LINE_END_ACCEPTED -> Regex("$ALLOWED{1,128}\n?").matches(commandId)
        PseudonymDefect.COMMAND_ID_FIRST_CHAR_ONLY ->
            commandId.length in 1..128 && standard.matches(commandId.take(1))
        else -> standard.matches(commandId)
    }
}
