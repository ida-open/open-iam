package io.github.pt9912.openiam.blf.model

import java.util.Base64

/**
 * Textform eines Suchwerts und jedes anderen Werts aus 32 Bytes: Base64url ohne Füllzeichen, genau die 43 Zeichen, die
 * das Kodieren ergibt (SPEC-346 Nr. 2 b), SPEC-362 Nr. 5). Gleiche Bytes haben damit genau einen Text.
 */
object MacText {
    const val BYTES: Int = 32

    private val form = Regex("[A-Za-z0-9_-]{43}")

    fun of(bytes: ByteArray): String {
        require(bytes.size == BYTES) { "Ein Suchwert hat $BYTES Bytes" }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun isCanonical(text: String): Boolean = form.matches(text) && of(decode(text)) == text

    /** Die Bytes eines Texts in der Form von [isCanonical]. */
    fun bytes(text: String): ByteArray {
        require(isCanonical(text)) { "Ein Suchwert steht als Base64url ohne Füllzeichen" }
        return decode(text)
    }

    private fun decode(text: String): ByteArray = Base64.getUrlDecoder().decode(text)
}
