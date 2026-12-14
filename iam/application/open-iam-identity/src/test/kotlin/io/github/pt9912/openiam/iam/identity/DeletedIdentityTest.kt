package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.IdentityKind as CallerKind
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.iam.domain.IdentityKind
import io.github.pt9912.openiam.iam.domain.LifecycleReason
import io.github.pt9912.openiam.iam.domain.LifecycleState
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Eine Identität in `DELETED` ist im Mandanten vorhanden, nicht `ACTIVE`, und ihre Person zählt: Auflösung,
 * Zuordnung für Stellungen, Personenvergleich und Wirksamkeit der Verantwortlichen über [RecordPrincipalIdentity] und
 * [RecordIdentityDirectory] mit den gebundenen Doubles ([IdentityWelt]).
 */
class DeletedIdentityTest {
    private val now = Instant.parse("2099-12-11T12:00:00Z")
    private val welt = IdentityWelt()
    private val noChange = IdentityMembershipChange(emptyList(), emptyList())

    private fun actor(name: String) = Actor("https://idp.example", name)

    private fun deleted(kind: IdentityKind = IdentityKind.PERSON) =
        welt.identity(kind, LifecycleState.DELETED, LifecycleReason.LEFT)

    private fun resolve(actor: Actor, claimed: UUID? = null) =
        welt.tx { welt.principals.resolve(it, welt.tenant, actor, claimed?.toString(), now) }

    private fun record(actor: Actor) = ActorRecord(actor.issuer, actor.principalId)

    private fun same(first: Actor, second: Actor) =
        welt.tx { welt.principals.samePerson(it, welt.tenant, record(first), record(second)) }

    private fun belongs(actor: Actor, identity: UUID) =
        welt.tx { welt.principals.belongsTo(it, welt.tenant, record(actor), identity, null) }

    private fun identitiesOf(person: UUID): ActorIdentities = welt.tx {
        welt.principals.identitiesOfActors(
            it, welt.tenant, listOf(ActorRecord("https://idp.example", "by-person", personId = person)), noChange,
        ).single()
    }

    /**
     * Vorbedingung: Zeilen auf eine Person und auf eine Dienstidentität, beide in `DELETED`. Ausgeführt: `resolve`
     * ohne und mit der Identität der Zeile als Angabe. Folge: Die Identität liegt vor, mit der Art der Zeile und
     * `active = false`; die Auflösung weist nicht ab.
     *
     * @spec SPEC-346 Nr. 3 d)
     * @spec SPEC-382 Nr. 1 c)
     */
    @Test
    fun `die Auflösung liefert eine Identität in DELETED als nicht aktiv`() {
        val person = deleted()
        val service = deleted(IdentityKind.SERVICE)
        welt.link(actor("person"), person)
        welt.link(actor("service"), service)

        val expectedPerson = CallerIdentity(person.toString(), CallerKind.PERSON, false)
        assertEquals(expectedPerson, resolve(actor("person")))
        assertEquals(expectedPerson, resolve(actor("person"), person))
        assertEquals(CallerIdentity(service.toString(), CallerKind.SERVICE, false), resolve(actor("service")))
    }

    /**
     * Vorbedingung: Zeile auf eine Person in `DELETED`. Ausgeführt: `assignedIdentity` des Principals. Folge: Sie
     * liefert die Identität der Zeile; ihren Zustand liest, wer die Stellung des Principals prüft.
     *
     * @spec SPEC-340 Nr. 5 a)
     */
    @Test
    fun `die Zuordnung für Stellungen liefert eine Identität in DELETED`() {
        val person = deleted()
        welt.link(actor("person"), person)

        assertEquals(person, welt.tx { welt.principals.assignedIdentity(it, welt.tenant, actor("person")) })
    }

    /**
     * Vorbedingung: eine aktive Person P mit Principal und einer aktiven Dienstidentität, eine Dienstidentität von P
     * und eine Person D in `DELETED`, je mit eigenem Principal, dazu eine aktive Dienstidentität von D. Ausgeführt:
     * `samePerson`, `belongsTo` und `identitiesOfActors`. Folge: Der Principal der gelöschten Dienstidentität ist
     * dieselbe Person wie der von P, der Principal von D dieselbe wie der ihrer Dienstidentität, der von D nicht
     * dieselbe wie der von P; die Identitäten in `DELETED` gehören zu ihrer Person, und die Gruppe von P und von D
     * nennt sie.
     *
     * @spec SPEC-348 Nr. 5
     * @spec SPEC-348 Nr. 6
     * @spec SPEC-348 Nr. 7 a)
     */
    @Test
    fun `die Person einer Identität in DELETED zählt in Vergleich, Zugehörigkeit und Gruppen`() {
        val person = welt.identity()
        val activeService = welt.service(person)
        val deletedService = deleted(IdentityKind.SERVICE).also { welt.responsible(it, person) }
        val gone = deleted()
        val goneService = welt.service(gone)
        listOf(
            "person" to person, "deleted-service" to deletedService, "gone" to gone, "gone-service" to goneService,
        ).forEach { (name, identity) -> welt.link(actor(name), identity) }

        assertTrue(same(actor("deleted-service"), actor("person")))
        assertTrue(same(actor("gone"), actor("gone-service")))
        assertFalse(same(actor("gone"), actor("person")))

        assertTrue(belongs(actor("person"), deletedService))
        assertTrue(belongs(actor("gone"), gone))
        assertFalse(belongs(actor("person"), gone))

        val ofPerson = mapOf(person to setOf(person, activeService, deletedService))
        assertEquals(ActorIdentities(ofPerson, ofPerson), identitiesOf(person))
        val ofGone = mapOf(gone to setOf(gone, goneService))
        assertEquals(ActorIdentities(ofGone, ofGone), identitiesOf(gone))
    }

    /**
     * Vorbedingung: zwei aktive Dienstidentitäten, die eine nennt eine aktive Person als Verantwortliche, die andere
     * eine Person in `DELETED`. Ausgeführt: `assignee` je Dienstidentität. Folge: Die Verantwortliche ist bei der
     * aktiven Person wirksam, bei der gelöschten nicht.
     *
     * @spec SPEC-338 Nr. 3
     */
    @Test
    fun `eine Verantwortliche in DELETED ist nicht wirksam`() {
        val active = welt.service(welt.identity())
        val gone = welt.service(deleted())

        fun effective(service: UUID) =
            welt.tx { welt.directory.assignee(it, welt.tenant, service, now) }?.responsibleEffective

        assertEquals(true, effective(active))
        assertEquals(false, effective(gone))
    }
}
