package io.github.pt9912.openiam.blf.api.decision

/** Ein Principal nach Aussteller und Kennung (SPEC-646 Nr. 1); beide zusammen bezeichnen ihn. */
data class PrincipalRef(val issuer: String, val principalId: String)
