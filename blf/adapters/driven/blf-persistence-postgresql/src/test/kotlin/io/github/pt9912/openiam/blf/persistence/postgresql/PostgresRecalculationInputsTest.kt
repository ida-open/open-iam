package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresRecalculationInputsTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val probe = RecalculationAccessProbe()
    private val sql = probe.sql
    private val store = PostgresRecalculationStore({ usedTx, usedTenant ->
        assertEquals(tx, usedTx)
        assertEquals(tenant, usedTenant)
        probe
    })
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "ada")))
    private val causesJson = CauseSetCodec.write(causes)
    private val changeId = UUID(0, 3)
    private val objectId = UUID(0, 4)
    private val firstJob = UUID(0, 8)
    private val secondJob = UUID(0, 9)
    private val activation = ActivationJob(tenant, "profil", 6, "person", causes, null, false, 1)
    private val input = OpenInputCause(tenant, changeId, objectId, "name", null, null, UUID(0, 5), 2, null, causes, null)

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /** @spec SPEC-441 Nr. 6 · getrennte Aktivierungen je Typ und Auswahl offener Zeilen */
    @Test
    fun `Aktivierungen binden Paket Folge und Typ und lesen offene Zeilen`() {
        val otherType = activation.copy(typeId = "rolle", cursor = objectId)
        val query = "INSERT INTO blf_activation_job (tenant_id, package_id, sequence, type_id, causes, cursor, " +
            "completed, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (tenant_id, package_id, sequence, type_id) DO NOTHING"
        val arguments = listOf(tenant.value, "profil", 6L)
        val fields = listOf(RecordJsonParameter(causesJson), null, false, 1L)
        sql.expectUpdate(query, arguments + "person" + fields, 1)
        sql.expectUpdate(query, arguments + "person" + fields, 0)
        sql.expectUpdate(query, arguments + "rolle" + listOf(RecordJsonParameter(causesJson), objectId, false, 1L), 1)
        sql.expectQuery(
            "SELECT * FROM blf_activation_job WHERE tenant_id = ? AND NOT completed ORDER BY package_id, sequence, type_id",
            listOf(tenant.value), RecordRowsProbe(
                columns("package_id", "sequence", "type_id", "causes", "cursor", "completed", "version"),
                listOf(listOf("profil", 6L, "person", causesJson, null, false, 1L),
                    listOf("profil", 6L, "rolle", causesJson, objectId, false, 1L)),
            ),
        )

        store.insertActivation(tx, tenant, activation)
        store.insertActivation(tx, tenant, activation)
        store.insertActivation(tx, tenant, otherType)
        assertEquals(listOf(activation, otherType), store.openActivations(tx, tenant))
    }

    /** @spec SPEC-441 Nr. 6 · Aktivierungs-CAS trennt die erwartete Version von neuem Cursor und Abschlussstand */
    @Test
    fun `Aktivierungs-CAS meldet nur die passende Version als erfolgreich`() {
        val finished = activation.copy(cursor = objectId, completed = true, version = 3)
        val query = "UPDATE blf_activation_job SET causes = ?, cursor = ?, completed = ?, version = ? WHERE tenant_id = ? " +
            "AND package_id = ? AND sequence = ? AND type_id = ? AND version = ?"
        val fields = listOf(RecordJsonParameter(causesJson), objectId, true, 3L, tenant.value, "profil", 6L)
        sql.expectUpdate(query, fields + listOf("person", 1L), 0)
        sql.expectUpdate(query, fields + listOf("person", 2L), 1)
        sql.expectUpdate(query, fields + listOf("unbekannt", 2L), 0)

        assertFalse(store.updateActivation(tx, tenant, finished, 1))
        assertTrue(store.updateActivation(tx, tenant, finished, 2))
        assertFalse(store.updateActivation(tx, tenant, finished.copy(typeId = "unbekannt"), 2))
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · Prüfung des Mandanten von Aktivierung, Urheber und Seitenanker */
    @Test
    fun `Abweichende Argumente erreichen keinen Speicherauftrag`() {
        val other = TenantId("labor")
        val unopened = PostgresRecalculationStore({ _, _ -> error("Datenzugang") })

        assertThrows<ScopeViolation> { unopened.insertActivation(tx, tenant, activation.copy(tenantId = other)) }
        assertThrows<ScopeViolation> { unopened.updateActivation(tx, tenant, activation.copy(tenantId = other), 1) }
        assertThrows<ScopeViolation> { unopened.addOpenCause(tx, tenant, input.copy(tenantId = other, jobs = emptyList())) }
        assertThrows<ScopeViolation> { unopened.unattachedCauses(tx, tenant, input.copy(tenantId = other), 3) }
    }

    /** @spec SPEC-441 Nr. 6 e) · offener Urheber mit vollständigem Schlüssel und fehlenden Eingabefeldern */
    @Test
    fun `Einfügen behält den Schlüssel und behandelt eine leere Jobliste als wirkungslos`() {
        val target = UUID(0, 17)
        val assigned = input.copy(attributeId = null, relationTypeId = "zuordnung", targetId = target,
            eventId = UUID(0, 20), jobs = listOf(firstJob, secondJob))
        val query = "INSERT INTO blf_open_input_cause (tenant_id, change_id, object_id, input_key, attribute_id, " +
            "relation_type_id, target_id, cause_id, cause_version, event_id, causes, jobs) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (tenant_id, change_id, object_id, input_key) DO NOTHING"
        val pending = listOf(tenant.value, changeId, objectId, """["name",null,null]""",
            "name", null, null, input.causeId, 2L, null, RecordJsonParameter(causesJson), null)
        sql.expectUpdate(query, pending, 1)
        sql.expectUpdate(query, pending, 0)
        sql.expectUpdate(query, listOf(tenant.value, changeId, objectId, """[null,"zuordnung","$target"]""",
            null, "zuordnung", target, input.causeId, 2L, assigned.eventId, RecordJsonParameter(causesJson),
            RecordJsonParameter("""["$firstJob","$secondJob"]""")), 1)

        store.addOpenCause(tx, tenant, input)
        store.addOpenCause(tx, tenant, input)
        store.addOpenCause(tx, tenant, assigned)
        store.addOpenCause(tx, tenant, input.copy(jobs = emptyList()))
    }

    /** @spec SPEC-441 Nr. 6 e) · exklusive Seite der ungebundenen Urheber */
    @Test
    fun `Seiten verwenden nur den fachlichen Anker und lesen vollständig gebundene Urheber`() {
        val after = input.copy(attributeId = null, relationTypeId = "zuordnung", targetId = UUID(0, 15))
        val next = input.copy(changeId = UUID(0, 6), attributeId = null)
        val bound = input.copy(jobs = listOf(firstJob, secondJob))
        val base = "SELECT * FROM blf_open_input_cause WHERE tenant_id = ?"
        val objects = listOf(objectId, UUID(0, 21))
        sql.expectQuery("$base AND object_id = ANY (?) ORDER BY $ORDER", listOf(tenant.value, objects), rows(bound))
        sql.expectQuery("$base AND jobs IS NULL ORDER BY $ORDER LIMIT ?", listOf(tenant.value, 1), rows(input))
        sql.expectQuery("$base AND jobs IS NULL AND ROW($ORDER) > ROW($CURSOR) ORDER BY $ORDER LIMIT ?",
            listOf(tenant.value, changeId, objectId, false, null, true, "zuordnung", true, after.targetId, 2), rows(next))

        assertEquals(listOf(bound), store.openCauses(tx, tenant, objects))
        assertEquals(listOf(input), store.unattachedCauses(tx, tenant, null, 1))
        assertEquals(listOf(next), store.unattachedCauses(tx, tenant, after.copy(causeVersion = 4L), 2))
    }

    /**
     * @spec SPEC-441 Nr. 6 a) · Abschlussauftrag mit der Kennung des betroffenen Auftrags
     * @spec SPEC-386 Nr. 8 e) · Aufträge zum Anheften und Entfernen ungebundener Urheber
     */
    @Test
    fun `Anheften ohne Jobs räumt ungebundene Einträge auf und Abschluss adressiert allein den Auftrag`() {
        val key = listOf(tenant.value, changeId)
        val predicate = "WHERE tenant_id = ? AND change_id = ? AND jobs IS NULL"
        sql.expectUpdate("UPDATE blf_open_input_cause SET jobs = ? $predicate",
            listOf(RecordJsonParameter("""["$firstJob","$secondJob"]""")) + key, 2)
        sql.expectUpdate("DELETE FROM blf_open_input_cause $predicate", key, 0)
        sql.expectUpdate(
            """
            WITH affected AS MATERIALIZED (
                SELECT tenant_id, change_id, object_id, input_key, jobs - ?::text AS remaining
                FROM blf_open_input_cause
                WHERE tenant_id = ? AND jsonb_exists(jobs, ?)
                ORDER BY change_id, object_id, input_key COLLATE "C"
                FOR UPDATE
            ), removed AS (
                DELETE FROM blf_open_input_cause AS entry USING affected
                WHERE ($ENTRY_KEY) AND jsonb_array_length(affected.remaining) = 0
            )
            UPDATE blf_open_input_cause AS entry SET jobs = affected.remaining FROM affected
            WHERE ($ENTRY_KEY) AND jsonb_array_length(affected.remaining) > 0
            """.trimIndent(),
            listOf(firstJob.toString(), tenant.value, firstJob.toString()), 1,
        )

        store.attachJobs(tx, tenant, changeId, listOf(firstJob, secondJob))
        store.attachJobs(tx, tenant, changeId, emptyList())
        store.completeJob(tx, tenant, firstJob)
    }

    /** @spec SPEC-441 Nr. 6 f) · Löschbudget über Datensatzarten mit Restlimit und tatsächlicher Löschzahl */
    @Test
    fun `Tilgung gibt ein Restbudget weiter und endet genau bei verbrauchter Menge`() {
        val orders = mutableListOf<Int>()
        val tables = mutableSetOf<String>()
        val counts = ArrayDeque(listOf(2, 0, 1))
        val access = object : RecalculationAccess by probe {
            override val sql = object : RecordSql by probe.sql {
                override fun update(sql: String, parameters: List<Any?>): Int {
                    assertEquals(tenant.value, parameters.first())
                    orders.add(parameters[1] as Int)
                    assertTrue(tables.add(sql.substringAfter(" DELETE FROM ").substringBefore(" WHERE")))
                    return counts.removeFirst()
                }
            }
        }
        val bounded = PostgresRecalculationStore({ _, _ -> access })

        assertEquals(0, bounded.eraseTenant(tx, tenant, 0))
        assertEquals(3, bounded.eraseTenant(tx, tenant, 3))
        assertEquals(listOf(3, 1, 1), orders)
        assertTrue(counts.isEmpty())
    }

    private fun rows(vararg values: OpenInputCause) = RecordRowsProbe(
        columns("change_id", "object_id", "attribute_id", "relation_type_id", "target_id", "cause_id",
            "cause_version", "event_id", "causes", "jobs"),
        values.map { value -> listOf(value.changeId, value.objectId, value.attributeId, value.relationTypeId,
            value.targetId, value.causeId, value.causeVersion, value.eventId, causesJson,
            value.jobs?.joinToString(",", "[", "]") { "\"$it\"" }) },
    )

    private fun columns(vararg names: String) = names.map { RecordSqlColumn(it, "text") }

    private companion object {
        const val EMPTY_UUID = "'00000000-0000-0000-0000-000000000000'::uuid"
        const val ORDER = "change_id, object_id, attribute_id IS NOT NULL, " +
            "convert_to(COALESCE(attribute_id, ''), 'UTF8'), relation_type_id IS NOT NULL, " +
            "convert_to(COALESCE(relation_type_id, ''), 'UTF8'), target_id IS NOT NULL, COALESCE(target_id, $EMPTY_UUID)"
        const val CURSOR = "?, ?, ?, convert_to(COALESCE(?::text, ''), 'UTF8'), " +
            "?, convert_to(COALESCE(?::text, ''), 'UTF8'), ?, COALESCE(?::uuid, $EMPTY_UUID)"
        const val ENTRY_KEY = "entry.tenant_id = affected.tenant_id AND entry.change_id = affected.change_id " +
            "AND entry.object_id = affected.object_id AND entry.input_key = affected.input_key"
    }
}
