package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.IdentityPersonChange
import io.github.pt9912.openiam.blf.api.PrincipalIdentityChange
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Person und dieselbe Person über [RecordPrincipalIdentity] mit den gebundenen Doubles ([IdentityWelt]): Vergleich
 * zweier Handelnder, Zugehörigkeit zu einem Betroffenen und die Identitäten je Person vor und nach einer vorgesehenen
 * Änderung (`ActorMembershipView`).
 *
 * @spec SPEC-348 Nr. 5
 */
class SamePersonTest {
    private val welt = IdentityWelt()
    private val noChange = IdentityMembershipChange(emptyList(), emptyList())

    private fun actor(name: String) = Actor("https://idp.example", name)

    private fun record(actor: Actor, identityId: UUID? = null, personId: UUID? = null) =
        ActorRecord(actor.issuer, actor.principalId, identityId, personId)

    private fun same(first: ActorRecord, second: ActorRecord) =
        welt.tx { welt.principals.samePerson(it, welt.tenant, first, second) }

    private fun belongs(actor: ActorRecord, identity: UUID, previous: UUID?) =
        welt.tx { welt.principals.belongsTo(it, welt.tenant, actor, identity, previous) }

    private fun groups(actors: List<ActorRecord>, change: IdentityMembershipChange = noChange) =
        welt.tx { welt.principals.identitiesOfActors(it, welt.tenant, actors, change) }

    /**
     * Derselbe Principal ist dieselbe Person, auch ohne Zeile; zwei Principals desselben Ausstellers mit
     * Zeilen auf verschiedene Personen sind es nicht.
     */
    @Test
    fun `derselbe Principal ist dieselbe Person, ein anderer desselben Ausstellers nicht`() {
        val a = actor("a")
        val b = actor("b")
        welt.link(a, welt.identity())
        welt.link(b, welt.identity())

        assertTrue(same(record(actor("unlinked")), record(actor("unlinked"))))
        assertFalse(same(record(a), record(b)))
    }

    /**
     * Der Principal einer Dienstidentität und der ihrer Verantwortlichen sind dieselbe Person; ohne
     * Verantwortliche ist die Dienstidentität ihre eigene Person und nicht dieselbe wie eine andere.
     *
     * @spec SPEC-338 Nr. 9
     * @spec LH-FA-49 Baustein: dieselbe Person über die Verantwortliche
     */
    @Test
    fun `Dienstidentität und Verantwortliche sind dieselbe Person, ohne Verantwortliche nicht`() {
        val responsible = welt.identity()
        val serviceActor = actor("service")
        val responsibleActor = actor("responsible")
        welt.link(serviceActor, welt.service(responsible))
        welt.link(responsibleActor, responsible)
        val orphanActor = actor("orphan")
        welt.link(orphanActor, welt.service(null))

        assertTrue(same(record(serviceActor), record(responsibleActor)))
        assertFalse(same(record(orphanActor), record(responsibleActor)))
    }

    /**
     * Die Personen eines `ActorRecord` sind `personId`, die heutige Person von `identityId` und die heutige Person
     * der Identität der Zeile seines Principals, bei einer Zeile ohne Identität deren `personId`. Jedes Glied allein
     * trägt den Vergleich mit dem Principal der Person P.
     */
    @Test
    fun `jedes Glied der Personen eines ActorRecord trägt den Vergleich`() {
        val person = welt.identity()
        val service = welt.service(person)
        val holder = actor("holder")
        welt.link(holder, person)
        val target = record(holder)
        val linked = actor("linked")
        welt.link(linked, service)
        val formerLinked = actor("former")
        welt.detached(formerLinked, person)

        assertTrue(same(record(actor("by-person"), personId = person), target), "personId")
        assertTrue(same(record(actor("by-identity"), identityId = service), target), "identityId")
        assertTrue(same(record(linked), target), "Zeile")
        assertTrue(same(record(formerLinked), target), "Zeile nach dem Löschen")
        assertFalse(same(record(actor("nobody"), UUID.randomUUID(), UUID.randomUUID()), target), "keines")
    }

    /**
     * Ein Handelnder gehört zur Person eines Betroffenen über dessen heutige Person oder über die beim früheren
     * Stand festgehaltene; sonst nicht.
     *
     * @spec SPEC-348 Nr. 6
     */
    @Test
    fun `die Zugehörigkeit zum Betroffenen gilt über heutige und frühere Person`() {
        val person = welt.identity()
        val service = welt.service(person)
        val holder = actor("holder")
        welt.link(holder, person)
        val earlier = UUID.randomUUID()

        assertTrue(belongs(record(holder), service, null))
        assertTrue(belongs(record(actor("x"), personId = earlier), welt.identity(), earlier))
        assertFalse(belongs(record(holder), welt.identity(), earlier))
    }

    /**
     * Ohne Änderung gilt in beiden Sichten der Stand der Transaktion: je Person die Identitäten mit dieser
     * Person. Eine `personId` ohne geführte Identität ergibt eine leere Gruppe; die Antwort folgt der Reihenfolge der
     * Handelnden.
     *
     * @spec SPEC-348 Nr. 7 a)
     */
    @Test
    fun `ohne Änderung gilt der Stand der Transaktion in beiden Sichten`() {
        val person = welt.identity()
        val service = welt.service(person)
        val holder = actor("holder")
        welt.link(holder, person)
        val unknown = UUID.randomUUID()

        val result = groups(listOf(record(holder), record(actor("ghost"), personId = unknown)))

        val grouped = mapOf(person to setOf(person, service))
        assertEquals(listOf(ActorIdentities(grouped, grouped), ActorIdentities(
            mapOf(unknown to emptySet()), mapOf(unknown to emptySet()),
        )), result)
    }

    /**
     * Wechselt die Person einer Dienstidentität von P zu Q, zählt sie vorher bei P und nachher bei Q; eine
     * Identität ohne Person nach der Änderung gibt es in der Nachher-Sicht nicht. Ein Handelnder, der allein die
     * gewechselte Identität nennt, hat vorher die Person P und nachher Q.
     *
     * @spec SPEC-348 Nr. 7 a)
     */
    @Test
    fun `die Änderung der Person einer Identität gilt allein in der Nachher-Sicht`() {
        val first = welt.identity()
        val second = welt.identity()
        val moved = welt.service(first)
        val dropped = welt.service(first)
        val change = IdentityMembershipChange(listOf(
            IdentityPersonChange(moved, first, second), IdentityPersonChange(dropped, first, null),
        ), emptyList())

        val result = groups(listOf(
            record(actor("p"), personId = first), record(actor("q"), personId = second),
            record(actor("s"), identityId = moved),
        ), change)

        assertEquals(ActorIdentities(
            mapOf(first to setOf(first, moved, dropped)), mapOf(first to setOf(first)),
        ), result[0])
        assertEquals(ActorIdentities(mapOf(second to setOf(second)), mapOf(second to setOf(second, moved))), result[1])
        assertEquals(ActorIdentities(
            mapOf(first to setOf(first, moved, dropped)), mapOf(second to setOf(second, moved)),
        ), result[2])
    }

    /**
     * Wird ein Principal ohne Zeile der Person P zugeordnet, hat er vorher keine Person und nachher P mit ihren
     * Identitäten.
     *
     * @spec SPEC-348 Nr. 7 a)
     */
    @Test
    fun `die Änderung der Zuordnung eines Principals gilt allein in der Nachher-Sicht`() {
        val person = welt.identity()
        val service = welt.service(person)
        val newcomer = actor("newcomer")
        val change = IdentityMembershipChange(emptyList(), listOf(PrincipalIdentityChange(newcomer, null, service)))

        assertEquals(
            listOf(ActorIdentities(emptyMap(), mapOf(person to setOf(person, service)))),
            groups(listOf(record(newcomer)), change),
        )
    }

    /**
     * Eine Person mit 101 Dienstidentitäten führt alle 101 und sich selbst; die Relationen zu ihr liegen auf
     * zwei Seiten.
     *
     * @spec SPEC-348 Nr. 7 a)
     */
    @Test
    fun `die Identitäten einer Person werden über alle Seiten gelesen`() {
        val person = welt.identity()
        val services = (1..IDENTITY_PAGE_SIZE + 1).map { welt.service(person) }

        val result = groups(listOf(record(actor("p"), personId = person))).single()

        assertEquals(setOf(person) + services, result.before.getValue(person))
    }

    /**
     * Eine Transaktion eines anderen Mandanten wird mit `ScopeViolation` abgewiesen, bevor ein Speicher oder der
     * Port der Suchschlüssel aufgerufen wird. Die Sichten reichen jeden Aufruf an die Doubles weiter und halten den
     * Namen der Operation fest.
     *
     * @spec SPEC-348 Nr. 7 a)
     */
    @Test
    fun `eine fremde Mandantenkennung wird vor jedem Zugriff mit ScopeViolation abgewiesen`() {
        val calls = mutableListOf<String>()
        val records = watched<RecordStore>(welt.records, calls)
        val directory = RecordIdentityDirectory(records, watched<RelationStore>(welt.relations, calls))
        val principals = RecordPrincipalIdentity(records, directory, watched<LookupKeyProvider>(welt.keys, calls))
        val other = TenantId("t-2")

        assertThrows(ScopeViolation::class.java) {
            welt.unitOfWork.execute(TransactionScope.Tenant(other)) {
                principals.identitiesOfActors(it, welt.tenant, listOf(record(actor("a"))), noChange)
            }
        }
        assertEquals(emptyList<String>(), calls)
    }

    private inline fun <reified T : Any> watched(target: T, calls: MutableList<String>): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, args ->
            calls += method.name
            try {
                method.invoke(target, *(args ?: emptyArray()))
            } catch (e: InvocationTargetException) {
                throw e.targetException
            }
        } as T
}
