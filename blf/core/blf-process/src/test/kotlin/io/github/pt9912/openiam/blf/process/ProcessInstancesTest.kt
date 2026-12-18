package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Datensatz der Instanz (SPEC-454 Nr. 11): Lesen der Felder nach SPEC-124 und Textform von `start_key`. */
class ProcessInstancesTest {
    private val tenant = TenantId("t1")
    private val instances = ProcessInstances(object : RecordStore {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
            error("nicht gebraucht")

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) = error("nicht gebraucht")

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
            error("nicht gebraucht")

        override fun update(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
            changes: Record,
        ): Boolean = error("nicht gebraucht")

        override fun delete(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
        ): Boolean = error("nicht gebraucht")

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage =
            error("nicht gebraucht")

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long =
            error("nicht gebraucht")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    })

    /** Zeile einer Instanz in der Form vor den Feldern der Ereignisgrundlage. */
    private val legacy = mapOf(
        "instance_id" to RecordValue.Uuid(UUID(0, 1)),
        "package_id" to TypedValue.Text("p"),
        "definition_id" to TypedValue.Text("d"),
        "definition_version" to TypedValue.Text("1"),
        "package_digest" to TypedValue.Text("digest"),
        "trigger_event_id" to RecordValue.Uuid(UUID(0, 2)),
        "trigger_occurred_at" to RecordValue.DateTime(Instant.EPOCH),
        "causes" to TypedValue.Text(CauseSetCodec.write(Events.CAUSES)),
        "status" to TypedValue.Text("RUNNING"),
        "correlation_id" to TypedValue.Text("c"),
        "current_step" to TypedValue.Text("check"),
        "results" to RecordValue.Json("""[{"decisionId":"00000000-0000-0000-0000-000000000003","matched":true,""" +
            """"stepId":"vorher"}]"""),
        "step_attempts" to TypedValue.Integer(0),
        "next_run_at" to RecordValue.DateTime(Instant.EPOCH),
        "lease_version" to TypedValue.Integer(0),
    )

    /**
     * Eine Bestandszeile ohne die Spalten der Ereignisgrundlage liest sich mit Wegwechselzahl 0, ohne Rückwechsel,
     * ohne Folgeanlage, ohne Ereignisversion und Urheber und ohne Entscheidungsgrundlage.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `eine Bestandszeile ohne Wegwechselzahl gilt als 0 und ohne Grundlage`() {
        val instance = instances.decode(tenant, Record(legacy))

        assertEquals(0L, instance.pathChanges)
        assertEquals(emptyList<ProcessInstance.BranchReturn>(), instance.branchReturns)
        assertNull(instance.followUpOf)
        assertNull(instance.triggerObjectVersion)
        assertNull(instance.triggerCauses)
        assertEquals(listOf(ProcessInstance.StepResult("vorher", true, UUID(0, 3))), instance.results)
    }

    /**
     * Jedes Feld liest sich aus der Spalte seines Namens; `processBasis` hat die Form nach SPEC-456 Nr. 5 a).
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     * @spec SPEC-456 Nr. 5 a)
     */
    @Test
    fun `die Felder der Ereignisgrundlage lesen sich aus ihren Spalten`() {
        val basis = ProcessDecisionBasis(
            ProcessDecisionBasis.Candidate.O, 4,
            listOf(ProcessDecisionBasis.OwnOverlay(5, listOf("a", "b")), ProcessDecisionBasis.OwnOverlay(6, emptyList())),
            6,
        )
        val results = listOf(
            ProcessInstance.StepResult("vorher", true, UUID(0, 3), basis),
            ProcessInstance.StepResult("danach", false, UUID(0, 4)),
        )
        val returns = listOf(ProcessInstance.BranchReturn("b1", "n1", 8), ProcessInstance.BranchReturn("b2", "n2", 9))
        val parent = ProcessInstance.FollowUpOf(UUID(0, 5), "folge")
        val row = legacy + mapOf(
            "results" to ProcessInstances.encodeResults(results),
            "trigger_object_version" to TypedValue.Integer(4),
            "trigger_causes" to TypedValue.Text(CauseSetCodec.write(Events.CAUSES)),
            "path_changes" to TypedValue.Integer(3),
            "branch_returns" to ProcessInstances.encodeBranchReturns(returns),
            "follow_up_of" to ProcessInstances.encodeFollowUpOf(parent),
        )

        val instance = instances.decode(tenant, Record(row))

        assertEquals(results, instance.results)
        assertEquals(4L, instance.triggerObjectVersion)
        assertEquals(Events.CAUSES, instance.triggerCauses)
        assertEquals(3L, instance.pathChanges)
        assertEquals(returns, instance.branchReturns)
        assertEquals(parent, instance.followUpOf)
        assertEquals(
            mapOf("candidate" to "O", "inputObjectVersion" to 4L, "lockedObjectVersion" to 6L,
                "ownOverlays" to listOf(mapOf("attributeIds" to listOf("a", "b"), "version" to 5L),
                    mapOf("attributeIds" to emptyList<String>(), "version" to 6L))),
            ((JsonReader.read(ProcessInstances.encodeResults(results).value) as List<*>).first() as Map<*, *>)
                ["processBasis"],
        )
    }

    /** @spec SPEC-124 */
    @Test
    fun `ein Ergebnis ohne Entscheidungsgrundlage behaelt seine bisherige Textform`() {
        val results = listOf(ProcessInstance.StepResult("vorher", true, UUID(0, 3)))

        assertEquals(legacy["results"], ProcessInstances.encodeResults(results))
    }

    /**
     * Die Textform von `start_key` ist das kanonische JSON-Array; Anführungszeichen, Rückstrich und Steuerzeichen
     * der Kennung stehen maskiert.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `start_key ist das kanonische JSON-Array beider Anlagearten`() {
        val trigger = UUID.fromString("0000000a-000b-000c-000d-00000000000e")

        assertEquals("""["ordinary","d","0000000a-000b-000c-000d-00000000000e"]""", StartKey.ordinary("d", trigger))
        assertEquals("""["ordinary","q\"\\\u0001\n","0000000a-000b-000c-000d-00000000000e"]""",
            StartKey.ordinary("q\"\\\u0001\n", trigger))
        assertEquals("""["followUp","0000000a-000b-000c-000d-00000000000e","schritt"]""",
            StartKey.followUp(trigger, "schritt"))
    }
}
