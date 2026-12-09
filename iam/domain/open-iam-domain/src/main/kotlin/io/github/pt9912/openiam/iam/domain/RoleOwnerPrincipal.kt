package io.github.pt9912.openiam.iam.domain

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.isWellFormedUtf16

/** Die kanonische Darstellung eines Eintrags in `role.owners` nach SPEC-308 Nr. 1 b). */
object RoleOwnerPrincipal {
    fun read(text: String): Actor? {
        val pair = try {
            JsonReader.read(text) as? List<*>
        } catch (_: IllegalArgumentException) {
            null
        }
        val issuer = pair?.getOrNull(0) as? String
        val id = pair?.getOrNull(1) as? String
        if (pair?.size != 2 || issuer == null || id == null ||
            !issuer.isWellFormedUtf16() || !id.isWellFormedUtf16() || CanonicalJson.write(pair) != text
        ) {
            return null
        }
        return Actor(issuer, id)
    }
}
