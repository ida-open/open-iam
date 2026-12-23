package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.math.BigDecimal
import java.sql.Timestamp
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresRecalculationBlocksTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val probe = RecalculationAccessProbe()
    private val sql = probe.sql
    private val store = PostgresRecalculationStore({ usedTx, usedTenant ->
        assertEquals(tx, usedTx)
        assertEquals(tenant, usedTenant)
        probe
    })
    private val key = RecalculationBlockKey(tenant, UUID(0, 7), "anzeige")
    private val since = Instant.parse("2030-06-01T12:00:00.123456789Z")
    private val micros = OffsetDateTime.parse("2030-06-01T12:00:00.123456Z")
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "ada\nq")))
    private val unknown = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
    private val jobs = listOf(RecalculationBlockJob(UUID(0, 5), causes), RecalculationBlockJob(UUID(0, 6), unknown))
    private val scalar = RecalculationBlock(
        tenant, key.objectId, key.attributeId, TypedValue.Text("vorher"),
        listOf(RecalculationBlockInput(UUID(0, 2), "kategorie", "zuordnung", UUID(0, 3), true)),
        causes, jobs, since, 4,
    )
    private val portable = PortableRecalculationBlock(key, ObjectValue.Decimal(BigDecimal("12.5")),
        scalar.inputs, causes, jobs, since, 4)
    private val inputs = """[{"attributeId":"kategorie","objectId":"${scalar.inputs.single().objectId}",""" +
        """"relationTypeId":"zuordnung","rewritten":true,"targetId":"${scalar.inputs.single().targetId}"}]"""
    private val storedJobs = CanonicalJson.write(jobs.map {
        mapOf("jobId" to it.jobId.toString(), "causes" to CauseSetCodec.write(it.causes))
    })
    private val keys = listOf(tenant.value, key.objectId, key.attributeId)

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /** @spec SPEC-441 Nr. 6 i) · fehlender Vermerk und fehlender Ausgangswert bleiben unterscheidbar */
    @Test
    fun `Skalarer Leser behält einen vorhandenen Vermerk mit fehlendem Ausgangswert`() {
        sql.expectQuery(FIND, keys, rows())
        sql.expectQuery(FIND, keys, rows(portable.copy(baseline = null)))
        sql.expectQuery(FIND, keys, rows(portable.copy(baseline = scalar.baseline)))

        assertNull(store.findBlock(tx, tenant, key.objectId, key.attributeId))
        assertEquals(scalar.copy(baseline = null), store.findBlock(tx, tenant, key.objectId, key.attributeId))
        assertEquals(scalar, store.findBlock(tx, tenant, key.objectId, key.attributeId))
    }

    /** @spec SPEC-441 Nr. 6 i) · jeder skalare Lesepfad meldet einen vorhandenen portablen Ausgangswert */
    @Test
    fun `Portabler Ausgangswert bleibt im portablen Port erhalten und wird skalar abgewiesen`() {
        sql.expectQuery(FIND, keys, rows(portable))
        sql.expectQuery(FIND, keys, rows(portable))
        sql.expectQuery("$BASE AND object_id = ? ORDER BY $ORDER", keys.take(2), rows(portable))
        sql.expectQuery("$BASE ORDER BY $ORDER LIMIT ?", listOf(tenant.value, 3), rows(portable))

        assertEquals(portable, store.findPortableBlock(tx, tenant, key.objectId, key.attributeId))
        assertThrows<IllegalStateException> { store.findBlock(tx, tenant, key.objectId, key.attributeId) }
        assertThrows<IllegalStateException> { store.blocksOf(tx, tenant, key.objectId) }
        assertThrows<IllegalStateException> { store.blocks(tx, tenant, null, 3) }
    }

    /** @spec SPEC-441 Nr. 6 d) · Vermerk aus einem Bestand ohne die Angabe der Aufträge */
    @Test
    fun `Ein Vermerk ohne gespeicherte Aufträge liest sich mit leerer Liste`() {
        sql.expectQuery(FIND, keys, rows(portable, storedJobsText = null))
        assertEquals(portable.copy(jobs = emptyList()),
            store.findPortableBlock(tx, tenant, key.objectId, key.attributeId))
    }

    /** @spec SPEC-441 Nr. 6 d) · Neuanlage und bereits belegter Schlüssel */
    @Test
    fun `Neuanlage bindet alle Felder samt fehlendem Ausgangswert und meldet eine Wiederholung`() {
        val missing = scalar.copy(baseline = null)
        val query = "INSERT INTO blf_recalculation_block (tenant_id, object_id, attribute_id, baseline, inputs, causes, " +
            "jobs, since, since_submicro, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (tenant_id, object_id, attribute_id) DO NOTHING"
        sql.expectUpdate(query, keys + fields(null), 1)
        sql.expectUpdate(query, keys + fields(null), 0)

        assertTrue(store.putBlock(tx, tenant, missing, null))
        assertFalse(store.putBlock(tx, tenant, missing, null))
    }

    /** @spec SPEC-441 Nr. 6 d) · Austausch mit passender Version und wirkungsloser Versionskonflikt */
    @Test
    fun `Historischer Versionswert wird getrennt von der neuen Vermerkversion gebunden`() {
        val update = "UPDATE blf_recalculation_block SET baseline = ?, inputs = ?, causes = ?, jobs = ?, since = ?, " +
            "since_submicro = ?, version = ? WHERE tenant_id = ? AND object_id = ? AND attribute_id = ? AND version = ?"
        val remove = "DELETE FROM blf_recalculation_block WHERE tenant_id = ? AND object_id = ? " +
            "AND attribute_id = ? AND version = ?"
        sql.expectUpdate(update, fields(portable.baseline) + keys + 2L, 0)
        sql.expectUpdate(update, fields(portable.baseline) + keys + 3L, 1)
        sql.expectUpdate(remove, keys + 3L, 0)
        sql.expectUpdate(remove, keys + 4L, 1)

        assertFalse(store.putPortableBlock(tx, tenant, portable, 2))
        assertTrue(store.putPortableBlock(tx, tenant, portable, 3))
        assertFalse(store.removeBlock(tx, tenant, key.objectId, key.attributeId, 3))
        assertTrue(store.removeBlock(tx, tenant, key.objectId, key.attributeId, 4))
    }

    /** @spec SPEC-441 Nr. 6 e) · Seitenanker umfasst allein Objekt und Attribut */
    @Test
    fun `Seiten verwenden vom alten Vermerk nur den fachlichen exklusiven Anker`() {
        val next = portable.copy(key = key.copy(attributeId = "folge"), baseline = null)
        val query = "$BASE AND ROW($ORDER) > ROW(?, convert_to(?::text, 'UTF8')) ORDER BY $ORDER LIMIT ?"
        sql.expectQuery("$BASE ORDER BY $ORDER LIMIT ?", listOf(tenant.value, 1), rows(portable))
        sql.expectQuery(query, keys + 2, rows(next))
        sql.expectQuery(query, keys + 2, rows(next))
        sql.expectQuery("$BASE AND object_id = ? ORDER BY $ORDER", keys.take(2), rows(portable, next))

        assertEquals(listOf(portable), store.portableBlocks(tx, tenant, null, 1))
        assertEquals(listOf(next), store.portableBlocks(tx, tenant, key, 2))
        assertEquals(listOf(scalar.copy(attributeId = "folge", baseline = null)),
            store.blocks(tx, tenant, scalar.copy(version = 900L), 2))
        assertEquals(listOf(portable, next), store.portableBlocksOf(tx, tenant, key.objectId))
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · Prüfung des Mandanten von Vermerk und Seitenanker */
    @Test
    fun `Fremde Zuordnung von Vermerk und Anker erreicht keinen Speicherauftrag`() {
        val otherKey = key.copy(tenantId = TenantId("labor"))
        val unopened = PostgresRecalculationStore({ _, _ -> error("Datenzugang") })

        assertThrows<ScopeViolation> { unopened.putPortableBlock(tx, tenant, portable.copy(key = otherKey), null) }
        assertThrows<ScopeViolation> { unopened.portableBlocks(tx, tenant, otherKey, 2) }
    }

    /** @spec SPEC-402 · persistierte Urheber in aktueller und älterer Speicherform */
    @Test
    fun `Älterer Urhebertext hält dieselben Werte und ungültiger Urhebertext meldet CAUSES_MISSING`() {
        val legacyText = CauseSetCodec.write(causes).replace(",", ", ").replace("\\u000a", "\\n")
        sql.expectQuery(FIND, keys, rows(portable, storageType = "jsonb", storedCauses = legacyText))
        sql.expectQuery(FIND, keys, rows(portable, storageType = "text", storedCauses = legacyText))
        sql.expectQuery(FIND, keys, rows(portable, storageType = "jsonb", storedCauses = "kein JSON"))

        assertEquals(portable, store.findPortableBlock(tx, tenant, key.objectId, key.attributeId))
        assertEquals(portable, store.findPortableBlock(tx, tenant, key.objectId, key.attributeId))
        val failure = assertThrows<BlfException> { store.findPortableBlock(tx, tenant, key.objectId, key.attributeId) }
        assertEquals(ErrorCode.CAUSES_MISSING, failure.code)
    }

    private fun fields(baseline: ObjectValue?): List<Any?> = listOf(
        RecalculationBaselineJson.write(baseline)?.let(::RecordJsonParameter),
        RecordJsonParameter(inputs), RecordJsonParameter(CauseSetCodec.write(causes)),
        RecordJsonParameter(storedJobs), Timestamp.from(micros.toInstant()), 789, 4L,
    )

    private fun rows(
        vararg values: PortableRecalculationBlock,
        storageType: String = "text",
        storedCauses: String = CauseSetCodec.write(causes),
        storedJobsText: String? = storedJobs,
    ) = RecordRowsProbe(
        listOf("object_id", "attribute_id", "baseline", "inputs", "causes", "jobs", "since", "since_submicro", "version")
            .map { RecordSqlColumn(it, if (it == "causes") storageType else "text") },
        values.map { value -> listOf(value.key.objectId, value.key.attributeId,
            RecalculationBaselineJson.write(value.baseline), inputs, storedCauses, storedJobsText, micros, 789L, value.version) },
    )

    private companion object {
        const val BASE = "SELECT * FROM blf_recalculation_block WHERE tenant_id = ?"
        const val FIND = "$BASE AND object_id = ? AND attribute_id = ?"
        const val ORDER = "object_id, convert_to(attribute_id, 'UTF8')"
    }
}
