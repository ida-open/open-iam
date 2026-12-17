package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.PrincipalIdentityChange
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.iam.identity.IdentityWelt.Companion.rejected
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * Randfälle der Identitätssicht über [RecordPrincipalIdentity] und [RecordIdentityDirectory] mit den gebundenen
 * Doubles ([IdentityWelt]): Zeitzone des Mandanten, Länge von `mac`, Principal ohne UTF-8-Form und Sperre der
 * Zuordnungen.
 */
class IdentityViewGapsTest {
    private val now = Instant.parse("2099-12-11T12:00:00Z")
    private val principal = Actor("https://idp.example", "a-person")
    private var macSize = 32
    private val unencodable = listOf(Actor("\uD800", "a-person"), Actor("https://idp.example", "a-person\uDC00"))
    private val other = Actor("https://idp.example", "someone-else")
    private val keyCalls = mutableListOf<String>()
    private val macInputs = mutableListOf<String>()
    private val welt = IdentityWelt(lookupKeys = this::watched)

    private fun watched(keys: LookupKeyProvider): LookupKeyProvider = object : LookupKeyProvider by keys {
        override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose) =
            keys.activeKeyId(tenantId, purpose).also { keyCalls += "activeKeyId" }

        override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose) =
            keys.readableKeyIds(tenantId, purpose).also { keyCalls += "readableKeyIds" }

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
            keyCalls += "mac"
            macInputs += String(input)
            return keys.mac(tenantId, keyId, input).copyOf(macSize)
        }
    }

    /** Die Auflösung über [sicht] und den Port der Schlüssel, dessen Aufrufe [keyCalls] festhält. */
    private fun over(sicht: RecordSicht) =
        RecordPrincipalIdentity(sicht, RecordIdentityDirectory(sicht, welt.relations), watched(welt.keys))

    /**
     * Vorbedingung: Mandanten, dessen Zeile in `iam_tenant_time_zone` fehlt bzw. eine unbekannte Zone nennt, mit einer
     * Zeile auf eine aktive Person und einer Dienstidentität dieser Person. Ausgeführt: `resolve` des Principals und
     * `assignee` der Dienstidentität, die die Zone zum Prüfen der Verantwortlichen liest. Folge: je
     * `PERSISTENCE_UNAVAILABLE`; die Zone `UTC` löst auf.
     *
     * @spec SPEC-339 Nr. 2
     */
    @Test
    fun `eine fehlende oder unbekannte Zeitzone des Mandanten ergibt PERSISTENCE_UNAVAILABLE`() {
        fun reads(zone: String?): List<() -> Unit> {
            val world = IdentityWelt(zone = zone)
            val person = world.identity()
            world.link(principal, person)
            val service = world.service(person)
            return listOf(
                { world.tx { world.principals.resolve(it, world.tenant, principal, null, now) } },
                { world.tx { world.directory.assignee(it, world.tenant, service, now) } },
            )
        }

        reads("UTC").forEach { it() }
        listOf(null, "Nirgendwo/Stadt").forEach { zone ->
            reads(zone).forEach { read -> rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { read() } }
        }
    }

    /**
     * Vorbedingung: eine Zeile ohne Aussteller und Kennung eines anderen Principals, der Principal hat keine eigene
     * Zeile. Ausgeführt: `resolve`, bei dem der Port `mac` mit 32, 31 und 33 Bytes liefert. Folge: Mit 32 Bytes hat
     * der Principal keine Identität, mit 31 und 33 endet die Auflösung mit `PRINCIPAL_KEY_UNAVAILABLE`.
     *
     * @spec SPEC-346 Nr. 2 b)
     */
    @Test
    fun `ein mac ohne 32 Bytes ergibt PRINCIPAL_KEY_UNAVAILABLE`() {
        welt.detached(Actor("https://idp.example", "gone"), UUID.randomUUID())
        val resolve = { welt.tx { welt.principals.resolve(it, welt.tenant, principal, null, now) } }

        assertNull(resolve())
        macSize = 31
        rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) { resolve() }
        macSize = 33
        rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) { resolve() }
    }

    /**
     * Vorbedingung: Principals, deren `issuer` bzw. `principalId` ein einzelnes UTF-16-Surrogat trägt, und ein
     * Principal mit Umlaut und Surrogatpaar. Ausgeführt: `resolve` und `assignedIdentity`. Folge: Der Principal ohne
     * UTF-8-Form endet mit `ACCESS_DENIED`; beide lesen keine Zeile und fragen den Port nicht. Der Principal mit
     * Umlaut und Surrogatpaar hat keine Identität.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `ein Principal ohne UTF-8-Form wird mit ACCESS_DENIED abgewiesen, ohne Zeile und Port`() {
        val sicht = RecordSicht(welt.records)
        val principals = over(sicht)
        val encodable = Actor("https://idp.example", "ä-person-😀")
        keyCalls.clear()

        unencodable.forEach { bad ->
            rejected(ErrorCode.ACCESS_DENIED) { welt.tx { principals.resolve(it, welt.tenant, bad, null, now) } }
            rejected(ErrorCode.ACCESS_DENIED) { welt.tx { principals.assignedIdentity(it, welt.tenant, bad) } }
        }
        assertEquals(emptyList<String>(), keyCalls)
        assertEquals(emptyList<RecordSicht.Call>(), sicht.calls.filter { it.table == PrincipalRecords.TABLE })

        assertNull(welt.tx { principals.resolve(it, welt.tenant, encodable, null, now) })
    }

    /**
     * Vorbedingung: ein Ruheeintrag eines anderen Principals zu Art `ROLE_OWNER` und `ref` `role-a`. Ausgeführt:
     * `isDormant` dieser Stellung mit einem Principal ohne UTF-8-Form. Folge: `ACCESS_DENIED`; vorher sind die
     * lesbaren Schlüssel gefragt (`readableKeyIds`), `mac` nicht.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `die Ruhenssicht mit Ruheeintrag zu Art und ref weist einen Principal ohne UTF-8-Form nach der Schlüsselprüfung ohne mac ab`() {
        welt.position(DormantPosition.ROLE_OWNER, "role-a", other)

        unencodable.forEach { bad ->
            keyCalls.clear()
            rejected(ErrorCode.ACCESS_DENIED) {
                welt.tx { welt.dormancy.isDormant(it, welt.tenant, DormantPosition.ROLE_OWNER, "role-a", bad) }
            }
            assertEquals(listOf("readableKeyIds"), keyCalls)
        }
    }

    /**
     * Vorbedingung: Ruheeinträge eines anderen Principals allein zu `ROLE_OWNER`/`role-b` und
     * `ROLE_APPROVER`/`role-a`. Ausgeführt: `isDormant` von `ROLE_OWNER`/`role-a` mit einem Principal ohne UTF-8-Form.
     * Folge: `false` („ruht nicht“), ohne Aufruf des Ports der Schlüssel.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `die Ruhenssicht ohne Ruheeintrag zu Art und ref ergibt für einen Principal ohne UTF-8-Form ruht nicht, ohne Port`() {
        welt.position(DormantPosition.ROLE_OWNER, "role-b", other)
        welt.position(DormantPosition.ROLE_APPROVER, "role-a", other)
        keyCalls.clear()

        unencodable.forEach { bad ->
            assertEquals(false, welt.tx {
                welt.dormancy.isDormant(it, welt.tenant, DormantPosition.ROLE_OWNER, "role-a", bad)
            })
        }
        assertEquals(emptyList<String>(), keyCalls)
    }

    /**
     * Vorbedingung: ein Principal mit eigener Zeile auf eine Person; danach zusätzlich eine Zeile ohne Aussteller und
     * Kennung eines dritten Principals und ein gewöhnlicher Principal ohne Zeile. Ausgeführt: `samePerson` eines
     * Principals ohne UTF-8-Form mit dem Principal mit Zeile, dann mit dem ohne Zeile, je in beiden Reihenfolgen.
     * Folge: jeweils `ACCESS_DENIED`; jede Eingabe von `mac` ist die eines der beiden gewöhnlichen Principals
     * (Nr. 2), für den Principal ohne UTF-8-Form wird `mac` nie gefragt. In welcher Reihenfolge der Vergleich die
     * beiden Principals liest und ob er den gewöhnlichen vor der Abweisung über den Suchschlüssel sucht, legt g) nicht
     * fest; der Fall prüft es nicht.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `der Personenvergleich mit einem anderen Principal weist einen Principal ohne UTF-8-Form in beiden Reihenfolgen ab`() {
        welt.link(principal, welt.identity())
        val linked = record(principal)
        val plain = Actor("https://idp.example", "plain")
        val ordinary = setOf(macInput(principal), macInput(plain))
        fun bothOrders(bad: Actor, other: ActorRecord) {
            macInputs.clear()
            rejected(ErrorCode.ACCESS_DENIED) { samePerson(other, record(bad)) }
            rejected(ErrorCode.ACCESS_DENIED) { samePerson(record(bad), other) }
            assertEquals(emptyList<String>(), macInputs - ordinary)
        }

        unencodable.forEach { bad -> bothOrders(bad, linked) }
        welt.detached(Actor("https://idp.example", "gone"), UUID.randomUUID())
        unencodable.forEach { bad -> bothOrders(bad, record(plain)) }
    }

    /**
     * Ausgeführt: `samePerson` eines Principals ohne UTF-8-Form mit einem zweiten Datensatz desselben Ausstellers und
     * derselben Kennung. Folge: `true` (dieselbe Person), ohne Aufruf des Ports der Schlüssel.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `der Personenvergleich eines Principals ohne UTF-8-Form mit sich selbst ergibt dieselbe Person`() {
        keyCalls.clear()

        unencodable.forEach { bad ->
            assertEquals(true, samePerson(record(bad), ActorRecord(bad.issuer, bad.principalId)))
        }
        assertEquals(emptyList<String>(), keyCalls)
    }

    /**
     * Vorbedingung: eine aktive Person. Ausgeführt: `belongsTo` eines Principals ohne UTF-8-Form zu dieser Identität.
     * Folge: `ACCESS_DENIED`, ohne `mac`.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `belongsTo weist einen Principal ohne UTF-8-Form ab`() {
        val person = welt.identity()
        keyCalls.clear()

        unencodable.forEach { bad ->
            rejected(ErrorCode.ACCESS_DENIED) {
                welt.tx { welt.principals.belongsTo(it, welt.tenant, record(bad), person, null) }
            }
        }
        assertEquals(emptyList<String>(), keyCalls.filter { it == "mac" })
    }

    /**
     * Vorbedingung: eine Änderung, die allein die Zuordnung eines anderen Principals nennt. Ausgeführt:
     * `identitiesOfActors` mit einem Principal ohne UTF-8-Form. Folge: `ACCESS_DENIED`, ohne `mac`.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `identitiesOfActors weist einen Principal ohne UTF-8-Form ab, dessen Zuordnung die Änderung nicht nennt`() {
        val person = welt.identity()
        val change = IdentityMembershipChange(emptyList(), listOf(PrincipalIdentityChange(other, null, person)))
        keyCalls.clear()

        unencodable.forEach { bad ->
            rejected(ErrorCode.ACCESS_DENIED) {
                welt.tx { welt.principals.identitiesOfActors(it, welt.tenant, listOf(record(bad)), change) }
            }
        }
        assertEquals(emptyList<String>(), keyCalls.filter { it == "mac" })
    }

    /**
     * Vorbedingung: zwei aktive Personen P und Q; die Änderung nennt für den Principal ohne UTF-8-Form vorher P und
     * nachher Q (SPEC-348 Nr. 7 a)). Ausgeführt: `identitiesOfActors` mit diesem Principal. Folge: keine Abweisung;
     * vorher P mit ihren Identitäten, nachher Q mit ihren, ohne Aufruf des Ports der Schlüssel.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `identitiesOfActors liest einen Principal ohne UTF-8-Form, dessen Zuordnung die Änderung nennt, nach der Änderung`() {
        val first = welt.identity()
        val second = welt.identity()
        keyCalls.clear()

        unencodable.forEach { bad ->
            val change = IdentityMembershipChange(emptyList(), listOf(PrincipalIdentityChange(bad, first, second)))
            assertEquals(
                listOf(ActorIdentities(mapOf(first to setOf(first)), mapOf(second to setOf(second)))),
                welt.tx { welt.principals.identitiesOfActors(it, welt.tenant, listOf(record(bad)), change) },
            )
        }
        assertEquals(emptyList<String>(), keyCalls)
    }

    /**
     * Vorbedingung: zwei aktive Personen P und Q; die Änderung nennt für den Principal ohne UTF-8-Form einmal vorher
     * keine Zuordnung und nachher Q, einmal vorher P und nachher keine (SPEC-348 Nr. 7 a)). Ausgeführt:
     * `identitiesOfActors` mit diesem Principal. Folge: keine Abweisung; die Seite ohne Zuordnung hat keine Person,
     * die andere die genannte mit ihren Identitäten, ohne Aufruf des Ports der Schlüssel.
     *
     * @spec SPEC-346 Nr. 3 g)
     */
    @Test
    fun `identitiesOfActors liest einen Principal ohne UTF-8-Form ohne Zuordnung auf einer Seite der Änderung nach der Änderung`() {
        val first = welt.identity()
        val second = welt.identity()
        keyCalls.clear()

        unencodable.forEach { bad ->
            fun read(before: UUID?, after: UUID?) = welt.tx {
                val change = IdentityMembershipChange(emptyList(), listOf(PrincipalIdentityChange(bad, before, after)))
                welt.principals.identitiesOfActors(it, welt.tenant, listOf(record(bad)), change)
            }
            assertEquals(listOf(ActorIdentities(emptyMap(), mapOf(second to setOf(second)))), read(null, second))
            assertEquals(listOf(ActorIdentities(mapOf(first to setOf(first)), emptyMap())), read(first, null))
        }
        assertEquals(emptyList<String>(), keyCalls)
    }

    private fun record(actor: Actor) = ActorRecord(actor.issuer, actor.principalId)

    private fun samePerson(first: ActorRecord, second: ActorRecord) =
        welt.tx { welt.principals.samePerson(it, welt.tenant, first, second) }

    /** Eingabe von `mac` für [actor] nach SPEC-346 Nr. 2, als Text für den Vergleich. */
    private fun macInput(actor: Actor) =
        String(CanonicalJson.bytes(listOf("principal-link", welt.tenant.value, actor.issuer, actor.principalId)))

    /**
     * Ausgeführt: `lockAssignments` in einer Transaktion des Mandanten, dann in der eines anderen Mandanten.
     * Folge: Der Aufruf liest allein den Zähler der Zuordnungen und sperrt ihn geteilt; die Transaktion des anderen
     * Mandanten endet mit `ScopeViolation`; kein Speicher wird vorher gefragt.
     *
     * @spec SPEC-348 Nr. 7
     * @spec SPEC-441 Nr. 2 g)
     */
    @Test
    fun `lockAssignments sperrt den Zähler geteilt und weist einen anderen Mandanten vor jedem Zugriff ab`() {
        val sicht = RecordSicht(welt.records)
        val principals = over(sicht)

        welt.tx { principals.lockAssignments(it, welt.tenant) }

        assertEquals(listOf(PrincipalRecords.REVISION_TABLE to LockMode.SHARED), sicht.locks())
        assertEquals(1, sicht.calls.size)
        sicht.calls.clear()
        assertThrows(ScopeViolation::class.java) {
            welt.unitOfWork.execute(TransactionScope.Tenant(TenantId("t-2"))) {
                principals.lockAssignments(it, welt.tenant)
            }
        }
        assertEquals(emptyList<RecordSicht.Call>(), sicht.calls)
    }
}
