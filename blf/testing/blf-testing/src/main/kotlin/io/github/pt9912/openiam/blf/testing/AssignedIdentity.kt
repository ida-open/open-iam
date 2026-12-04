package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.SecurityContext
import java.util.UUID

/**
 * Die Identität einer Zuordnung: ihre Kennung [id] und ihre Person [personId] (SPEC-348 Nr. 5). Die Person einer
 * `PERSON` ist sie selbst, die einer Dienstidentität die ihres Verantwortlichen; zwei Principals, deren Identitäten
 * dieselbe Person tragen, sind dieselbe Person.
 */
data class AssignedIdentity(val id: UUID, val personId: UUID = id) {
    companion object {
        /** Eine Identität der Art `PERSON` mit Kennung [id]: ihre eigene Person. */
        fun person(id: UUID) = AssignedIdentity(id, id)

        /** Eine Dienstidentität [id], deren Verantwortlicher die Identität [responsible] ist. */
        fun serviceOf(id: UUID, responsible: AssignedIdentity) = AssignedIdentity(id, responsible.personId)

        /** Die eigene Identität des Principals von [principal]: je Mandant, Aussteller und `principalId` eine. */
        fun of(principal: SecurityContext): AssignedIdentity {
            val key = "${principal.tenantId}|${principal.issuer}|${principal.principalId}"
            return person(UUID.nameUUIDFromBytes(key.toByteArray()))
        }
    }
}
