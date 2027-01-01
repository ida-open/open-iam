package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.iam.identity.IdentityWelt.Companion.ACTIVE_KEY
import io.github.pt9912.openiam.iam.identity.IdentityWelt.Companion.rejected
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Suchschlüssel und Zeile eines Principals ([PrincipalKeys], [PrincipalRecords]) über die Auflösung und den
 * Personenvergleich von [RecordPrincipalIdentity] mit den gebundenen Doubles. Eine Sicht von `LookupKeyProvider`
 * reicht jeden Aufruf an `MemoryLookupKeys` weiter und hält die Eingaben von `mac` fest.
 *
 * @spec SPEC-346 Nr. 2
 * @spec SPEC-346 Nr. 3 a)
 */
class PrincipalLookupTest {
    private val now = Instant.parse("2099-12-11T12:00:00Z")
    private val principal = Actor("https://idp.example", "a-person")
    private val macInputs = mutableListOf<Pair<String, ByteArray>>()
    private val welt = IdentityWelt(lookupKeys = { keys ->
        object : LookupKeyProvider by keys {
            override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
                macInputs += keyId to input
                return keys.mac(tenantId, keyId, input)
            }
        }
    })

    private fun resolve(actor: Actor = principal) =
        welt.tx { welt.principals.resolve(it, welt.tenant, actor, null, now) }

    private fun samePerson(first: ActorRecord, second: ActorRecord) =
        welt.tx { welt.principals.samePerson(it, welt.tenant, first, second) }

    private fun record(actor: Actor) = ActorRecord(actor.issuer, actor.principalId)

    /**
     * Der Suchschlüssel ist der `mac` unter der `keyId` über das kanonische JSON-Array
     * `["principal-link", tenantId, issuer, principalId]` in UTF-8.
     *
     * @spec SPEC-346 Nr. 2
     */
    @Test
    fun `der Suchschlüssel ist der mac über das kanonische Array aus Zweck, Mandant, Aussteller und Kennung`() {
        val provider = welt.dormancy
        welt.position(DormantPosition.ROLE_OWNER, "role-a", Actor("https://idp.example", "someone-else"))
        macInputs.clear()

        welt.tx { provider.isDormant(it, welt.tenant, DormantPosition.ROLE_OWNER, "role-a", principal) }

        val expected = CanonicalJson.bytes(listOf("principal-link", welt.tenant.value, principal.issuer,
            principal.principalId))
        assertEquals(listOf(ACTIVE_KEY), macInputs.map { it.first })
        assertTrue(expected.contentEquals(macInputs.single().second))
    }

    /**
     * Hat der Principal eine Zeile mit Aussteller und Kennung, gilt sie zuerst; Zeilen ohne Aussteller unter einer
     * nicht lesbaren `keyId` hindern das nicht, und kein Schlüssel wird gebildet.
     */
    @Test
    fun `die Zeile mit Aussteller und Kennung gilt zuerst, ohne Schlüssel`() {
        val person = welt.identity()
        welt.link(principal, person)
        welt.detached(Actor("https://idp.example", "gone"), UUID.randomUUID(), "retired", "unreadable")
        macInputs.clear()

        assertEquals(person.toString(), resolve()?.identityId)
        assertEquals(emptyList<Pair<String, ByteArray>>(), macInputs)
    }

    /**
     * Ohne Zeile und ohne Zeilen ohne Aussteller braucht die Auflösung den Port nicht: Auch wenn er nicht
     * erreichbar ist, ist dem Principal keine Identität zugeordnet.
     *
     * @spec SPEC-346 Nr. 2 b)
     */
    @Test
    fun `ohne Zeilen ohne Aussteller braucht die Auflösung den Port nicht`() {
        welt.keys.setReachable(false)

        assertNull(resolve())
    }

    /**
     * Ohne eigene Zeile und mit einer Zeile ohne Aussteller endet die Auflösung mit
     * `PRINCIPAL_KEY_UNAVAILABLE`, wenn `readableKeyIds` deren `keyId` nicht führt oder der Port nicht erreichbar ist.
     *
     * @spec SPEC-346 Nr. 2 b)
     */
    @Test
    fun `eine nicht lesbare keyId oder ein nicht erreichbarer Port ergibt PRINCIPAL_KEY_UNAVAILABLE`() {
        welt.detached(Actor("https://idp.example", "gone"), UUID.randomUUID())
        welt.keys.setReachable(false)
        rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) { resolve() }

        welt.keys.setReachable(true)
        welt.detached(Actor("https://idp.example", "older"), UUID.randomUUID(), "retired", "unreadable")
        rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) { resolve() }
    }

    /**
     * Führt der Mandant Zeilen ohne Aussteller unter zwei lesbaren `keyId`, wird die des Principals unter ihrer
     * `keyId` `newer` gefunden, nicht allein unter `active`; ihre `personId` ist seine Person.
     *
     * @spec SPEC-348 Nr. 5
     */
    @Test
    fun `die Zeile ohne Aussteller wird unter jeder genannten keyId gesucht`() {
        welt.keys.activate(welt.tenant, LookupPurpose.PRINCIPAL_LINK, "newer")
        val former = UUID.randomUUID()
        welt.detached(Actor("https://idp.example", "other"), UUID.randomUUID())
        welt.detached(principal, former, "newer")
        val formerPrincipal = Actor("https://idp.example", "former")
        welt.link(formerPrincipal, welt.identity(id = former))

        assertTrue(samePerson(record(principal), record(formerPrincipal)))
    }

    /**
     * Eine Zeile, deren Suchwert dem Paar des Principals gleicht, die aber ein anderes Paar trägt, ist nicht
     * seine Zeile: Ein Principal ist (`issuer`, `principalId`).
     *
     * @spec SPEC-346 Nr. 1 a)
     */
    @Test
    fun `eine Zeile mit gleichem Suchwert und anderem Paar ist nicht die des Principals`() {
        val other = Actor("https://idp.example", "b-person")
        val digest = Sha256.hex(CanonicalJson.write(listOf(principal.issuer, principal.principalId)))
        val identity = welt.identity()
        welt.tx {
            welt.records.insert(it, welt.tenant, PrincipalRecords.TABLE, Record(PrincipalPair.records(other).fields +
                mapOf(
                    "principal_pair_lookup" to TypedValue.Text(digest),
                    "link_id" to RecordValue.Uuid(UUID.randomUUID()),
                    "identity_id" to RecordValue.Uuid(identity),
                    "version" to TypedValue.Integer(1), "key_id" to TypedValue.Text(ACTIVE_KEY),
                    "principal_key" to TypedValue.Text("forged"),
                )))
        }

        assertNull(resolve())
    }

    /**
     * Unter 100 Zeilen ohne Aussteller mit lesbarer `keyId`, darunter die des Principals als erste, und einer weiteren
     * mit nicht lesbarer endet die Auflösung mit `PRINCIPAL_KEY_UNAVAILABLE`, obwohl seine Zeile unter der lesbaren
     * `keyId` zu finden ist; die nicht lesbare steht nach den 100 auf der zweiten Seite.
     *
     * @spec SPEC-346 Nr. 2 b)
     */
    @Test
    fun `eine nicht lesbare keyId hinter der ersten Seite ergibt PRINCIPAL_KEY_UNAVAILABLE`() {
        welt.detached(principal, UUID.randomUUID(), linkId = UUID(0, 1))
        repeat(IDENTITY_PAGE_SIZE - 1) {
            welt.detached(Actor("https://idp.example", "gone-$it"), UUID.randomUUID(), linkId = UUID(0, it + 2L))
        }
        welt.detached(
            Actor("https://idp.example", "older"), UUID.randomUUID(), "retired", "unreadable", UUID(0, 1000),
        )

        rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) { resolve() }
    }
}
