package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import java.sql.DriverManager
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Die Principal-Zuordnung `iam_principal_link` auf einer Kopie des DDL-Fixtures `referenzschema` ohne Mandantenzeilen:
 * Lange Paare aus Zeichen außerhalb der Basisebene liegen exakt im Speicher, der Suchschlüssel findet sie, eine
 * gleichwertige JSON-Schreibweise liest sich als dasselbe Paar zurück, und die Eindeutigkeit des Paars unterscheidet
 * zwei Werte, die sich allein am Ende unterscheiden. Die Spalten des Paars schreibt der Testtyp [Principalpaar].
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PrincipalLinkIntegrationTest {
    private val records =
        PostgresRecordStore(DdlFixtureQuellen.modulKopien(REFERENZSCHEMA), listOf("open-iam-identity"))
    private lateinit var url: String

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        url = umgebung.datenbank(REFERENZSCHEMA, mandanten = false)
    }

    /** @spec SPEC-349 Nr. 4 · Eindeutigkeit des Principalpaars bei anderer key_id */
    @Test
    fun `exakte Eindeutigkeit speichert lange Principalpaare und unterscheidet zwei Werte`() {
        val tenant = TenantId("principal-pairs")
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        val longIssuer = largeUnicode(0x10000)
        val longPrincipal = largeUnicode(0x20000)
        val actor = longIssuer to longPrincipal
        val other = longIssuer to longPrincipal.dropLast(2) + "ändern"
        seedLink(tenant, actor, first, escapedPair = true)
        seedLink(tenant, other, second)
        assertEquals(first, resolve(tenant, actor))
        assertEquals(second, resolve(tenant, other))
        val collision = assertThrows(RecordViolation::class.java) {
            seedLink(tenant, actor, second, keyId = "rotated")
        }
        assertTrue(collision.constraint.contains("iam_principal_link_pair"))
    }

    private fun resolve(tenant: TenantId, actor: Pair<String, String>): UUID? {
        val pair = Principalpaar.records(actor.first, actor.second).fields
        val query = RecordQuery(
            "iam_principal_link_lookup", listOf(pair.getValue("principal_pair_lookup")), limit = PAGE,
        )
        val found = tx(tenant) { records.find(it, tenant, "iam_principal_link", query).records }
            .filter { it.fields["principal_pair"] == pair.getValue("principal_pair") }
        return found.singleOrNull()?.let { (it.fields.getValue("identity_id") as RecordValue.Uuid).value }
    }

    private fun seedLink(
        tenant: TenantId, actor: Pair<String, String>, identity: UUID, keyId: String = "active",
        escapedPair: Boolean = false,
    ) {
        val pair = Principalpaar.records(actor.first, actor.second).fields.toMutableMap()
        if (escapedPair) {
            val encoded = (pair.getValue("principal_pair") as RecordValue.Json).value
            pair["principal_pair"] = RecordValue.Json(encoded.replaceFirst("[", "\\u005b"))
        }
        tx(tenant) { tx ->
            records.insert(tx, tenant, "iam_principal_link", Record(pair + mapOf(
                "link_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(identity),
                "person_id" to null, "version" to TypedValue.Integer(1), "key_id" to TypedValue.Text(keyId),
                "principal_key" to TypedValue.Text(Sha256.hex("$keyId\u0000${actor.first}\u0000${actor.second}")),
            )))
        }
    }

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        PostgresUnitOfWork { DriverManager.getConnection(url) }.execute(TransactionScope.Tenant(tenant), work)

    private fun largeUnicode(start: Int): String =
        (0 until 900).map { offset -> String(Character.toChars(start + offset * 31)) }.joinToString("")

    private companion object {
        const val PAGE = 100
    }
}
