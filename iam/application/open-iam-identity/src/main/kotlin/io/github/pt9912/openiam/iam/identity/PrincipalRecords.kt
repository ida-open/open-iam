package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.util.HexFormat
import java.util.UUID

/** Schlüsselabbildung des Betreiberports (SPEC-346 Nr. 2). */
internal class PrincipalKeys(private val keys: LookupKeyProvider) {
    fun readable(tenantId: TenantId): Set<String> = fromProvider {
        keys.readableKeyIds(tenantId, LookupPurpose.PRINCIPAL_LINK).toSet().also { check(it.isNotEmpty()) }
    }

    fun key(tenantId: TenantId, actor: Actor, keyId: String): String {
        val fields = listOf("principal-link", tenantId.value, actor.issuer, actor.principalId)
        if (!fields.all { Charsets.UTF_8.newEncoder().canEncode(it) }) throw BlfException(ErrorCode.ACCESS_DENIED)
        return fromProvider {
            val mac = keys.mac(tenantId, keyId, CanonicalJson.bytes(fields))
            check(mac.size == 32)
            HexFormat.of().formatHex(mac)
        }
    }

    private fun <T> fromProvider(block: () -> T): T = try {
        block()
    } catch (_: Exception) {
        throw BlfException(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE)
    }
}

internal data class StoredPrincipal(val identityId: UUID, val formerPersonId: UUID?)

/**
 * Lesen der Principal-Zuordnung einschließlich abgelöster Altzeilen (SPEC-346 Nr. 3). Ein Principal ohne UTF-8-Form
 * hat nie eine Zeile: [find] weist ihn mit `ACCESS_DENIED` ab, bevor Speicher oder Port gefragt werden.
 */
internal class PrincipalRecords(private val records: RecordStore, private val keys: PrincipalKeys) {
    fun find(tx: Transaction, tenantId: TenantId, actor: Actor): StoredPrincipal? {
        requireIdentityScope(tx, tenantId)
        if (!listOf(actor.issuer, actor.principalId).all { Charsets.UTF_8.newEncoder().canEncode(it) }) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        val pairFields = PrincipalPair.records(actor)
        val pair = pairFields.fields.getValue("principal_pair")
        val key = pairFields.fields.getValue("principal_pair_lookup")
        val direct = records.pages(tx, tenantId, TABLE, PAIR_INDEX, listOf(key))
            .firstOrNull { it.fields["principal_pair"] == pair }
        return (direct ?: detached(tx, tenantId, actor))?.let {
            StoredPrincipal(it.uuid("identity_id"), it.optionalUuid("person_id"))
        }
    }

    fun lock(tx: Transaction, tenantId: TenantId) {
        requireIdentityScope(tx, tenantId)
        records.get(tx, tenantId, REVISION_TABLE, emptyList(), LockMode.SHARED)
    }

    private fun detached(tx: Transaction, tenantId: TenantId, actor: Actor): Record? {
        val referenced = records.pages(tx, tenantId, TABLE, PAIR_INDEX, listOf(null))
            .map { it.text("key_id") }.toSet()
        if (referenced.isEmpty()) return null
        if (!keys.readable(tenantId).containsAll(referenced)) throw BlfException(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE)
        return referenced.firstNotNullOfOrNull { keyId ->
            val query = RecordQuery(
                KEY_INDEX,
                listOf(TypedValue.Text(keyId), TypedValue.Text(keys.key(tenantId, actor, keyId))),
                limit = 1,
            )
            records.find(tx, tenantId, TABLE, query).records.firstOrNull()
                ?.takeIf { it.fields["principal_pair"] == null }
        }
    }

    companion object {
        const val TABLE = "iam_principal_link"
        const val REVISION_TABLE = "iam_principal_state"
        private const val PAIR_INDEX = "iam_principal_link_lookup"
        private const val KEY_INDEX = "iam_principal_link_key"
    }
}

internal fun requireIdentityScope(tx: Transaction, tenantId: TenantId) {
    if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
}

internal fun Record.uuid(column: String): UUID = (fields.getValue(column) as RecordValue.Uuid).value
internal fun Record.optionalUuid(column: String): UUID? = (fields[column] as RecordValue.Uuid?)?.value
internal fun Record.text(column: String): String = (fields.getValue(column) as TypedValue.Text).value

internal fun RecordStore.pages(
    tx: Transaction, tenantId: TenantId, table: String, index: String?, equals: List<RecordValue?>,
): Sequence<Record> = sequence {
    var after: RecordCursor? = null
    do {
        val page = find(tx, tenantId, table, RecordQuery(index, equals, after = after, limit = IDENTITY_PAGE_SIZE))
        yieldAll(page.records)
        after = page.next
    } while (after != null)
}

internal const val IDENTITY_PAGE_SIZE = 100

/** Verlustfreie Tupelform für die exakte Datenbankregel; der Digest grenzt die gleichheitsgeprüfte Suche ein. */
object PrincipalPair {
    fun records(actor: Actor): Record {
        val pair = CanonicalJson.write(listOf(actor.issuer, actor.principalId))
        require(Charsets.UTF_8.newEncoder().canEncode(pair)) { "Ungültige Principal-Zeichenfolge" }
        return Record(mapOf(
            "principal_pair" to RecordValue.Json(CanonicalJson.write(pair)),
            "principal_pair_lookup" to TypedValue.Text(Sha256.hex(pair)),
        ))
    }
}
