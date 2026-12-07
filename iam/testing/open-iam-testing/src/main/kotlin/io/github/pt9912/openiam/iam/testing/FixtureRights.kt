package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor

/**
 * Die Erlaubnis der Policy für einen Principal, der nicht aufruft (SPEC-299 Nr. 2 d) (2) f)): [allow] erlaubt [actor]
 * die Aktion [action] im Mandanten A. Die Policy fragt so nach den Prüfenden einer Kampagne (SPEC-312 Nr. 2 c)); die
 * Berechtigungen eines Aufrufs teilt `SecurityContext.permissions` zu. `reset` nimmt jede Erlaubnis zurück.
 */
interface FixtureRights {
    fun allow(actor: Actor, action: String)
}
