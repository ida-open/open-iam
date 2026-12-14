package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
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
    private val keyCalls = mutableListOf<String>()
    private val welt = IdentityWelt(lookupKeys = this::watched)

    private fun watched(keys: LookupKeyProvider): LookupKeyProvider = object : LookupKeyProvider by keys {
        override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose) =
            keys.activeKeyId(tenantId, purpose).also { keyCalls += "activeKeyId" }

        override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose) =
            keys.readableKeyIds(tenantId, purpose).also { keyCalls += "readableKeyIds" }

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
            keyCalls += "mac"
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
     * Ist ohne Festlegung: Keine Stelle der Spezifikation sagt, wie die Ruhenssicht und der Personenvergleich einen
     * Principal ohne UTF-8-Form behandeln. Vorbedingung: ein Ruheeintrag der Stellung. Ausgeführt: `isDormant`, dann
     * `samePerson`, `belongsTo` und `identitiesOfActors` mit einem solchen Principal. Folge: Jede Operation endet mit
     * `ACCESS_DENIED`; `isDormant` fragt `mac` nicht.
     */
    @Test
    fun `ohne Festlegung ist der Ausgang von Ruhenssicht und Personenvergleich für einen Principal ohne UTF-8-Form`() {
        welt.position(DormantPosition.ROLE_OWNER, "role-a", Actor("https://idp.example", "someone-else"))
        keyCalls.clear()

        unencodable.forEach { bad ->
            val record = ActorRecord(bad.issuer, bad.principalId)
            val other = ActorRecord("https://idp.example", "someone-else")
            rejected(ErrorCode.ACCESS_DENIED) {
                welt.tx { welt.dormancy.isDormant(it, welt.tenant, DormantPosition.ROLE_OWNER, "role-a", bad) }
            }
            rejected(ErrorCode.ACCESS_DENIED) { welt.tx { welt.principals.samePerson(it, welt.tenant, record, other) } }
            rejected(ErrorCode.ACCESS_DENIED) {
                welt.tx { welt.principals.belongsTo(it, welt.tenant, record, UUID.randomUUID(), null) }
            }
            rejected(ErrorCode.ACCESS_DENIED) {
                welt.tx {
                    welt.principals.identitiesOfActors(
                        it, welt.tenant, listOf(record), IdentityMembershipChange(emptyList(), emptyList()),
                    )
                }
            }
        }
        assertEquals(emptyList<String>(), keyCalls.filter { it == "mac" })
    }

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
