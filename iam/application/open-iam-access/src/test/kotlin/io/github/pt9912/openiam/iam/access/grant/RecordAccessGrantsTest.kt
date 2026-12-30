package io.github.pt9912.openiam.iam.access.grant

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

class RecordAccessGrantsTest {
    private val work = MemoryUnitOfWork(MemoryDatabase())
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val stands = MemoryStandCauseStore()
    private val tenant = TenantId("werkstatt-a")
    private val scope = TransactionScope.Tenant(tenant)
    private val identity = UUID(0, 1)
    private val target = UUID(0, 2)
    private val origin = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
    private val deletion = CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true)
    private val catalog = object : CatalogView {
        override fun snapshot(typeId: String): SchemaSnapshot? = null
        override fun relation(relationTypeId: String): RegisteredRelation? = when (relationTypeId) {
            "identity_device" -> RegisteredRelation("identity", RelationDefinition(relationTypeId, "device", 0, null))
            "device_identity" -> RegisteredRelation("device", RelationDefinition(relationTypeId, "identity", 0, null))
            else -> null
        }
    }
    private val writer = RecordAccessGrants(records, catalog, stands)

    /** @spec SPEC-424 Nr. 1 g) (4) Die Endung bindet Datensatz und tatsächliche Quellkantenmenge. */
    @Test
    fun `Beendete Zugriffsdatensätze erhalten in beiden Richtungen die tatsächliche Quellherkunft`() {
        val first = UUID(0, 10).toString()
        val second = UUID(0, 11).toString()
        work.execute(scope) { tx ->
            records.insert(tx, tenant, TABLE, row(first, "identity_device", "ACTIVE"))
            records.insert(tx, tenant, TABLE, row(second, "device_identity", "SCHEDULED"))
        }
        val outgoing = StandKey.Edges("identity", identity, "identity_device")
        val incoming = StandKey.Edges("device", target, "device_identity")
        assertThrows<IllegalStateException> {
            work.execute(scope) { tx ->
                assertEquals(2, writer.endOfObject(tx, tenant, "device", target, deletion).size)
                error("Transaktion zurückgenommen")
            }
        }
        work.execute(scope) { tx ->
            assertEquals(origin, stands.read(tx, tenant, outgoing, null))
            assertEquals(origin, stands.read(tx, tenant, incoming, null))
            assertEquals(null, records.get(tx, tenant, "iam_access_target", listOf(TypedValue.Text(target.toString())), LockMode.NONE))
            val effects = writer.endOfObject(tx, tenant, "device", target, deletion)
            assertEquals(setOf(identity, target), effects.map { it.relation.sourceId }.toSet())
            assertEquals(setOf(GrantEndReason.TARGET_DELETED), effects.map { it.reason }.toSet())
            assertEquals(0, writer.endOfObject(tx, tenant, "device", target, deletion).size)
        }
        work.execute(scope) { tx ->
            val expected = CauseSet.of(origin.origins + deletion.origins, emptySet(), unknown = true)
            assertEquals(expected, stands.read(tx, tenant, outgoing, null))
            assertEquals(expected, stands.read(tx, tenant, incoming, null))
            assertEquals(TypedValue.Integer(2), records.get(tx, tenant, "iam_access_target",
                listOf(TypedValue.Text(target.toString())), LockMode.NONE)?.fields?.get("revision"))
            listOf(first, second).forEach { id ->
                val row = checkNotNull(records.get(tx, tenant, TABLE, listOf(TypedValue.Text(id)), LockMode.NONE))
                assertEquals(TypedValue.Text("ENDED"), row.fields["state"])
                assertEquals(TypedValue.Text("TARGET_DELETED"), row.fields["end_reason"])
                assertEquals(TypedValue.Integer(2), row.fields["version"])
                assertEquals(null, row.fields["live_key"])
            }
        }
    }

    private fun row(id: String, kind: String, state: String) = Record(mapOf(
        "grant_id" to TypedValue.Text(id), "identity_id" to TypedValue.Text(identity.toString()),
        "target_id" to TypedValue.Text(target.toString()), "offer_id" to TypedValue.Text(UUID(0, 3).toString()),
        "relation_type_id" to TypedValue.Text(kind), "state" to TypedValue.Text(state),
        "valid_from" to RecordValue.DateTime(Instant.EPOCH), "origin_kind" to TypedValue.Text("DIRECT"),
        "origin_causes" to TypedValue.Text("{}"), "version" to TypedValue.Integer(1),
        "live_key" to TypedValue.Text(id),
    ))

    private companion object {
        const val TABLE = "iam_access_grant"
    }
}
