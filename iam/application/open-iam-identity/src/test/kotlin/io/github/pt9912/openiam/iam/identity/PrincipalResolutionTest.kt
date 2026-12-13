package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityKind as CallerKind
import io.github.pt9912.openiam.iam.domain.LifecycleReason
import io.github.pt9912.openiam.iam.domain.LifecycleState
import io.github.pt9912.openiam.iam.identity.IdentityWelt.Companion.rejected
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Auflösung eines Principals, Bedingung entscheidender Handlungen, Stand einer Handlung und die Zuordnung für
 * Stellungen über [RecordPrincipalIdentity] mit den gebundenen Doubles ([IdentityWelt]).
 *
 * @spec SPEC-346 Nr. 3
 */
class PrincipalResolutionTest {
    private val now = Instant.parse("2099-12-11T12:00:00Z")
    private val principal = Actor("https://idp.example", "a-person")
    private val welt = IdentityWelt()

    private fun resolve(claimed: UUID? = null, actor: Actor = principal) =
        welt.tx { welt.principals.resolve(it, welt.tenant, actor, claimed?.toString(), now) }

    private fun decisive(actor: Actor = principal, at: Instant = now) =
        welt.tx { welt.principals.requireDecisive(it, welt.tenant, actor, at) }

    /**
     * Ein Principal des Ausstellers `system` mit einer Zeile auf eine aktive Person wird abgewiesen, bevor die
     * Zeile zählt, mit und ohne Identitätsangabe.
     *
     * @spec SPEC-346 Nr. 1 a)
     */
    @Test
    fun `ein Principal des Ausstellers system wird mit ACCESS_DENIED abgewiesen`() {
        val system = Actor("system", "scheduler")
        val person = welt.identity()
        welt.link(system, person)

        rejected(ErrorCode.ACCESS_DENIED) { resolve(actor = system) }
        rejected(ErrorCode.ACCESS_DENIED) { resolve(person, actor = system) }
    }

    /**
     * Ohne Zeile gibt es keine Identität; die Bedingung einer entscheidenden Handlung endet mit
     * `IDENTITY_CONTEXT_MISSING`, eine genannte Identität mit `IDENTITY_CONTEXT_MISMATCH`.
     *
     * @spec SPEC-346 Nr. 3 b)
     * @spec SPEC-346 Nr. 3 d)
     * @spec SPEC-348 Nr. 2
     */
    @Test
    fun `ohne Zeile keine Identität, mit Angabe IDENTITY_CONTEXT_MISMATCH`() {
        val person = welt.identity()

        assertNull(resolve())
        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) { resolve(person) }
        rejected(ErrorCode.IDENTITY_CONTEXT_MISSING) { decisive() }
    }

    /**
     * Die Zeile auf eine aktive Person ergibt sie als aktive Identität der Art `PERSON`, mit gleicher oder
     * ohne Angabe; die Bedingung ist erfüllt. Eine andere genannte Identität ist `IDENTITY_CONTEXT_MISMATCH`.
     *
     * @spec SPEC-346 Nr. 3 b)
     * @spec SPEC-346 Nr. 3 d)
     * @spec SPEC-348 Nr. 2
     */
    @Test
    fun `die Zeile bestimmt die Identität, eine andere Angabe ist IDENTITY_CONTEXT_MISMATCH`() {
        val person = welt.identity()
        val other = welt.identity()
        welt.link(principal, person)
        val expected = CallerIdentity(person.toString(), CallerKind.PERSON, true)

        assertEquals(expected, resolve())
        assertEquals(expected, resolve(person))
        decisive()
        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) { resolve(other) }
    }

    /**
     * Zeigt die Zeile auf eine Identität, die der Mandant nicht führt, endet die Auflösung mit `ACCESS_DENIED`;
     * eine abweichende Angabe endet davor mit `IDENTITY_CONTEXT_MISMATCH`.
     *
     * @spec SPEC-346 Nr. 3 c)
     */
    @Test
    fun `eine Zeile ohne geführte Identität ergibt ACCESS_DENIED, die abweichende Angabe davor MISMATCH`() {
        val missing = UUID.randomUUID()
        val other = welt.identity()
        welt.link(principal, missing)

        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) { resolve(other) }
        rejected(ErrorCode.ACCESS_DENIED) { resolve() }
        rejected(ErrorCode.ACCESS_DENIED) { resolve(missing) }
        rejected(ErrorCode.ACCESS_DENIED) { decisive() }
    }

    /**
     * Die Zeile ohne Aussteller und Kennung nach dem Löschen der Identität, gefunden über den Suchschlüssel,
     * ergibt `ACCESS_DENIED`.
     *
     * @spec SPEC-346 Nr. 1 c)
     * @spec SPEC-346 Nr. 3 a)
     * @spec SPEC-346 Nr. 3 c)
     */
    @Test
    fun `die Zeile nach dem Löschen der Identität ergibt ACCESS_DENIED`() {
        welt.detached(principal, UUID.randomUUID())

        rejected(ErrorCode.ACCESS_DENIED) { resolve() }
        rejected(ErrorCode.ACCESS_DENIED) { decisive() }
    }

    /**
     * Eine Person in `PLANNED` oder `DISABLED` je Grund ist als Identität nicht aktiv; die Bedingung einer
     * entscheidenden Handlung endet mit `ACCESS_DENIED`.
     *
     * @spec SPEC-382 Nr. 1 c)
     * @spec SPEC-348 Nr. 2
     */
    @Test
    fun `eine Person außer ACTIVE ist nicht aktiv und erfüllt die Bedingung nicht`() {
        val states = listOf(
            LifecycleState.PLANNED to null,
            LifecycleState.DISABLED to LifecycleReason.LEFT,
            LifecycleState.DISABLED to LifecycleReason.TEMPORARY_ABSENCE,
            LifecycleState.DISABLED to LifecycleReason.SECURITY_HOLD,
        )
        states.forEachIndexed { index, (state, reason) ->
            val actor = Actor("https://idp.example", "person-$index")
            val person = welt.identity(state = state, reason = reason)
            welt.link(actor, person)

            assertEquals(CallerIdentity(person.toString(), CallerKind.PERSON, false), resolve(actor = actor), "$state")
            rejected(ErrorCode.ACCESS_DENIED) { decisive(actor) }
        }
    }

    /**
     * Ein Principal einer aktiven Dienstidentität wird als Identität der Art `SERVICE` aufgelöst und führt keine
     * entscheidende Handlung aus.
     *
     * @spec SPEC-338 Nr. 9
     * @spec SPEC-348 Nr. 2
     * @spec LH-FA-49 Baustein: Bedingung entscheidender Handlungen
     */
    @Test
    fun `ein Principal einer Dienstidentität führt keine entscheidende Handlung aus`() {
        val service = welt.service(welt.identity())
        welt.link(principal, service)

        assertEquals(CallerIdentity(service.toString(), CallerKind.SERVICE, true), resolve())
        rejected(ErrorCode.ACCESS_DENIED) { decisive() }
    }

    /**
     * Ein Principal einer Person in `DELETED` erfüllt die Bedingung einer entscheidenden Handlung nicht.
     *
     * @spec SPEC-348 Nr. 2
     */
    @Test
    fun `eine Person in DELETED erfüllt die Bedingung nicht`() {
        welt.link(principal, welt.identity(state = LifecycleState.DELETED, reason = LifecycleReason.LEFT))

        rejected(ErrorCode.ACCESS_DENIED) { decisive() }
    }

    /**
     * Der Austritt am 10. Dezember wird in der Zone des Mandanten `Europe/Berlin` am 11. Dezember um 00:00 Uhr
     * fällig, das ist 23:00 Uhr UTC am 10. Dezember. Eine Nanosekunde davor ist die Person aktiv, ab dann nicht mehr,
     * und die Bedingung endet mit `ACCESS_DENIED`.
     *
     * @spec SPEC-339 Nr. 2
     * @spec SPEC-339 Nr. 3 a)
     * @spec LH-FA-32
     */
    @Test
    fun `der Austritt wird am Beginn des Folgetags in der Zone des Mandanten fällig`() {
        val berlin = IdentityWelt(zone = "Europe/Berlin")
        val person = berlin.identity()
        berlin.link(principal, person)
        berlin.exitDate(person, LocalDate.of(2099, 12, 10))
        val due = Instant.parse("2099-12-10T23:00:00Z")

        fun active(at: Instant) =
            berlin.tx { berlin.principals.resolve(it, berlin.tenant, principal, null, at) }?.active

        assertEquals(true, active(due.minusNanos(1)))
        assertEquals(false, active(due))
        berlin.tx { berlin.principals.requireDecisive(it, berlin.tenant, principal, due.minusNanos(1)) }
        rejected(ErrorCode.ACCESS_DENIED) {
            berlin.tx { berlin.principals.requireDecisive(it, berlin.tenant, principal, due) }
        }
    }

    /**
     * Der Stand einer Handlung hält Principal, zugeordnete Identität und deren Person; bei einer Dienstidentität
     * ist die Person ihre Verantwortliche, ohne Zeile fehlen beide.
     *
     * @spec SPEC-348 Nr. 4
     * @spec SPEC-348 Nr. 5
     */
    @Test
    fun `der Stand einer Handlung hält Identität und Person des Principals`() {
        val responsible = welt.identity()
        val service = welt.service(responsible)
        welt.link(principal, service)
        val stranger = Actor("https://idp.example", "stranger")

        welt.tx {
            assertEquals(
                ActorRecord(principal.issuer, principal.principalId, service, responsible),
                welt.principals.actorRecord(it, welt.tenant, principal, now),
            )
            assertEquals(
                ActorRecord(stranger.issuer, stranger.principalId, null, null),
                welt.principals.actorRecord(it, welt.tenant, stranger, now),
            )
        }
    }

    /**
     * Die einem Principal für Stellungen zugeordnete Identität ist die der Zeile, auch in `DISABLED`; ohne Zeile,
     * mit der Zeile nach dem Löschen und mit einer Zeile ohne geführte Identität ist keine zugeordnet.
     *
     * @spec SPEC-346 Nr. 1 c)
     * @spec SPEC-340 Nr. 3 c)
     */
    @Test
    fun `die Zuordnung für Stellungen folgt der Zeile, auch bei einer Identität in DISABLED`() {
        val absent = welt.identity(state = LifecycleState.DISABLED, reason = LifecycleReason.TEMPORARY_ABSENCE)
        welt.link(principal, absent)
        val deleted = Actor("https://idp.example", "deleted")
        welt.detached(deleted, UUID.randomUUID())
        val dangling = Actor("https://idp.example", "dangling")
        welt.link(dangling, UUID.randomUUID())

        welt.tx {
            assertEquals(absent, welt.principals.assignedIdentity(it, welt.tenant, principal))
            assertNull(welt.principals.assignedIdentity(it, welt.tenant, Actor("https://idp.example", "nobody")))
            assertNull(welt.principals.assignedIdentity(it, welt.tenant, deleted))
            assertNull(welt.principals.assignedIdentity(it, welt.tenant, dangling))
        }
    }
}
