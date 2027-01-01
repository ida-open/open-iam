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
import org.junit.jupiter.api.assertThrows

/** Datensatz der Instanz (SPEC-454 Nr. 11): Lesen der Felder nach SPEC-124 und Textform von `start_key`. */
class ProcessInstancesTest {
    /** @spec SPEC-124 afterRejection und omitted an den gespeicherten Einträgen */
    @Test
    fun `die Sperre nach einer Abweisung und ein ausgelassenes Feld bleiben beim Lesen erhalten`() {
        val limit = ProcessInstance.BranchReturn("weg", "links", 2, afterRejection = true)
        val field = OriginalStateEntry("i:apply:0", "ziel", 2, OriginalValue.Version(1), Events.CAUSES,
            adoptedCauses = Events.CAUSES, omitted = true)
        val returns = ProcessInstances.encodeBranchReturns(listOf(limit))
        val entries = ProcessEvidenceJson.encodeOriginalState(listOf(field))
        val stored = Record(legacy + mapOf("branch_returns" to returns, "original_state" to entries))
        val read = instances.decode(tenant, stored)
        assertEquals(listOf(limit), read.branchReturns)
        assertEquals(listOf(field), read.originalState)
        assertEquals(true, "\"afterRejection\":true" in returns.value)
        assertEquals(true, "\"omitted\":true" in entries.value)
        assertEquals(false, "afterRejection" in
            ProcessInstances.encodeBranchReturns(listOf(limit.copy(afterRejection = false))).value)
        assertEquals(false, "omitted" in
            ProcessEvidenceJson.encodeOriginalState(listOf(field.copy(omitted = false))).value)
    }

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

    /**
     * Die vier Belegfelder lesen sich aus den Spalten ihres Namens. Eine Bestandszeile ohne Wert liest sich als
     * fehlend; die leere Liste und 0 bleiben davon verschieden.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `die Belegfelder lesen sich mit Wert, leer bzw 0 und fehlend verschieden`() {
        fun read(state: RecordValue?, writes: RecordValue?, start: RecordValue?, waits: RecordValue?) =
            instances.decode(tenant, Record(legacy + mapOf(
                "original_state" to state, "own_writes" to writes, "start_revision" to start, "block_waits" to waits,
            ))).let { listOf(it.originalState, it.ownWrites, it.startRevision, it.blockWaits) }
        val state = listOf(OriginalStateEntry("i:s:0", "name", 4, null, Events.CAUSES))
        val writes = listOf(OwnWrite(ContributionSite(UUID(0, 1)), 7))
        val absent = listOf(null, null, null, null)

        assertEquals(listOf(state, writes, 5L, 3L), read(
            ProcessEvidenceJson.encodeOriginalState(state), ProcessEvidenceJson.encodeOwnWrites(writes),
            TypedValue.Integer(5), TypedValue.Integer(3),
        ))
        assertEquals(listOf(emptyList<Any>(), emptyList<Any>(), 0L, 0L), read(
            RecordValue.Json("[]"), RecordValue.Json("[]"), TypedValue.Integer(0), TypedValue.Integer(0),
        ))
        assertEquals(absent, read(null, null, null, null))
        val old = instances.decode(tenant, Record(legacy))
        assertEquals(absent, listOf(old.originalState, old.ownWrites, old.startRevision, old.blockWaits))
    }

    /**
     * Eine Zeile ohne `step_deferrals` und eine mit SQL-`NULL` lesen sich als 0, jede andere mit ihrem Wert.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `eine Bestandszeile ohne step_deferrals gilt als 0`() {
        fun read(row: Map<String, RecordValue?>) = instances.decode(tenant, Record(legacy + row)).stepDeferrals

        assertEquals(0L, read(emptyMap()))
        assertEquals(0L, read(mapOf("step_deferrals" to null)))
        assertEquals(3L, read(mapOf("step_deferrals" to TypedValue.Integer(3))))
        assertThrows<RuntimeException> { read(mapOf("step_deferrals" to TypedValue.Text("3"))) }
    }

    /**
     * Eine beschädigte Liste und ein Wert anderen Typs verhindern das Lesen der Instanz wie eine ungültige Spalte
     * `causes`; keiner liest sich als fehlendes Feld.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `ein beschaedigtes Belegfeld ist ein Lesefehler der Instanz`() {
        assertThrows<RuntimeException>("causes") {
            instances.decode(tenant, Record(legacy + ("causes" to TypedValue.Text("{}"))))
        }
        for ((column, value) in listOf(
            "original_state" to RecordValue.Json("[{}]"), "original_state" to RecordValue.Json("null"),
            "original_state" to TypedValue.Text("[]"), "own_writes" to RecordValue.Json("{}"),
            "own_writes" to TypedValue.Text("[]"), "start_revision" to TypedValue.Text("5"),
            "block_waits" to TypedValue.Text("0"),
        )) {
            assertThrows<RuntimeException>("$column $value") {
                instances.decode(tenant, Record(legacy + (column to value)))
            }
        }
    }

    /**
     * Ein Regelresultat ohne `decisionId` und `processBasis` liest sich wie geschrieben neben einem mit Kennung; die
     * Textform nennt das fehlende Feld nicht.
     *
     * @spec SPEC-124
     */
    @Test
    fun `ein Ergebnis ohne decisionId liest sich ohne Kennung`() {
        val doubt = ProcessInstance.StepResult("zweifel", true, null, causes = ResultCauses.Known(Events.CAUSES))
        val results = listOf(doubt, ProcessInstance.StepResult("vorher", true, UUID(0, 3)))
        val json = ProcessInstances.encodeResults(results)

        assertEquals(results, instances.decode(tenant, Record(legacy + ("results" to json))).results)
        assertEquals(
            listOf(setOf("stepId", "matched", "causes"), setOf("stepId", "matched", "decisionId")),
            (JsonReader.read(json.value) as List<*>).map { (it as Map<*, *>).keys },
        )
    }

    /** @spec SPEC-124 */
    @Test
    fun `ein Ergebnis ohne Entscheidungsgrundlage behaelt seine bisherige Textform`() {
        val results = listOf(ProcessInstance.StepResult("vorher", true, UUID(0, 3)))

        assertEquals(legacy["results"], ProcessInstances.encodeResults(results))
    }

    /**
     * Eine gespeicherte Menge steht als Objekt in `causes` und liest sich wieder; fehlt sie, bleibt sie fehlend, und
     * eine ungültige liest sich ohne Ausnahme als ungültig.
     *
     * @spec SPEC-124
     * @spec SPEC-457 Nr. 6 e)
     */
    @Test
    fun `causes eines Ergebnisses liest sich vorhanden, fehlend und ungültig`() {
        val known = ProcessInstance.StepResult(
            "danach", true, UUID(0, 4), causes = ResultCauses.Known(Events.CAUSES),
        )
        fun read(json: RecordValue.Json) = instances.decode(tenant, Record(legacy + ("results" to json))).results
        val written = ProcessInstances.encodeResults(listOf(known))

        assertEquals(listOf(known), read(written))
        assertEquals(
            JsonReader.read(CauseSetCodec.write(Events.CAUSES)),
            ((JsonReader.read(written.value) as List<*>).single() as Map<*, *>)["causes"],
        )
        assertEquals(ResultCauses.Missing, read(legacy.getValue("results") as RecordValue.Json).single().causes)
        for (causes in listOf("null", "[]", "\"x\"", "{}", """{"actors":[],"origins":["COMMAND"]}""")) {
            val broken = """[{"causes":$causes,"decisionId":"${UUID(0, 4)}","matched":true,"stepId":"danach"}]"""
            assertEquals(ResultCauses.Invalid, read(RecordValue.Json(broken)).single().causes, causes)
        }
    }

    /**
     * Die Textform von `start_key` ist das kanonische JSON-Array; Anführungszeichen, Rückstrich und Steuerzeichen
     * der Kennung stehen maskiert. Der Folgeschlüssel nennt Elterninstanz und Ereigniskennung in Kleinschreibung, auch
     * wenn die Kennung in Großschreibung gelesen wurde.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `start_key ist das kanonische JSON-Array beider Anlagearten`() {
        val trigger = UUID.fromString("0000000a-000b-000c-000d-00000000000e")
        val parent = UUID.fromString("0000000A-000B-000C-000D-0000000000FF")

        assertEquals("""["ordinary","d","0000000a-000b-000c-000d-00000000000e"]""", StartKey.ordinary("d", trigger))
        assertEquals("""["ordinary","q\"\\\u0001\n","0000000a-000b-000c-000d-00000000000e"]""",
            StartKey.ordinary("q\"\\\u0001\n", trigger))
        assertEquals(
            """["followUp","0000000a-000b-000c-000d-0000000000ff","0000000a-000b-000c-000d-00000000000e"]""",
            StartKey.followUp(parent, trigger),
        )
    }

    /**
     * `ProcessInstance` behält die JVM-Formen ohne die vier Belegfelder und ohne `stepDeferrals`: Konstruktor,
     * Konstruktor mit Standardwerten, `copy` und `copy$default`. Der Konstruktor lässt die Belegfelder fehlen und
     * beginnt `stepDeferrals` bei 0, `copy` hält ihren Stand. Kein Satz der Spezifikation nennt diese Signaturen.
     */
    @Test
    fun `ProcessInstance behaelt die JVM-Form ohne die Belegfelder`() {
        val full = instances.decode(tenant, Record(legacy)).copy(
            originalState = emptyList(), ownWrites = emptyList(), startRevision = 5, blockWaits = 0, stepDeferrals = 7,
        )
        val withEvidence = full.copy(stepDeferrals = 0)
        val bare = withEvidence.copy(originalState = null, ownWrites = null, startRevision = null, blockWaits = null)

        assertEarlierForm(25, "followUpOf", full, bare) { it.copy(followUpOf = null) }
        assertEarlierForm(29, "blockWaits", full, withEvidence) { it.copy(blockWaits = null) }
    }

    /** Die Form aus den ersten [count] Feldern bis [last]; [cleared] lässt das letzte Feld auf seinem Standardwert. */
    private fun assertEarlierForm(
        count: Int, last: String, full: ProcessInstance, built: ProcessInstance,
        cleared: (ProcessInstance) -> ProcessInstance,
    ) {
        val type = ProcessInstance::class.java
        val fields = type.declaredFields.filter { !java.lang.reflect.Modifier.isStatic(it.modifiers) }.take(count)
            .onEach { it.isAccessible = true }
        val signature = fields.map { it.type }.toTypedArray()
        val values = fields.map { it.get(full) }.toTypedArray()
        val mask = Int::class.javaPrimitiveType!!
        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")

        assertEquals(last, fields.last().name)
        assertEquals(built, type.getConstructor(*signature).newInstance(*values))
        assertEquals(cleared(built), type.getConstructor(*signature, mask, marker)
            .newInstance(*values, 1 shl count - 1, null))
        assertEquals(full, type.getMethod("copy", *signature).invoke(full, *values))
        assertEquals(full, type.getMethod("copy\$default", type, *signature, mask, Any::class.java)
            .invoke(null, full, *values, 1 shl count - 1, null))
    }

    /**
     * `StepResult` behält die JVM-Form mit der Entscheidungsgrundlage dieses Pakets: Konstruktor, Konstruktor mit
     * Standardwerten, Getter, `component4`, `copy` und `copy$default`; jede bildet die Grundlage feldgleich ab, und
     * `copy` hält die Urheber. Kein Satz der Spezifikation nennt diese Signaturen.
     */
    @Test
    fun `StepResult behaelt die JVM-Form mit der Grundlage dieses Pakets`() {
        val type = ProcessInstance.StepResult::class.java
        val old = io.github.pt9912.openiam.blf.process.ProcessDecisionBasis::class.java
        val legacy = io.github.pt9912.openiam.blf.process.ProcessDecisionBasis(
            io.github.pt9912.openiam.blf.process.ProcessDecisionBasis.Candidate.N, 3,
            listOf(io.github.pt9912.openiam.blf.process.ProcessDecisionBasis.OwnOverlay(2, listOf("a"))), 4,
        )
        val basis = ProcessDecisionBasis(
            ProcessDecisionBasis.Candidate.N, 3, listOf(ProcessDecisionBasis.OwnOverlay(2, listOf("a"))), 4,
        )
        val id = UUID(0, 5)
        val signature = arrayOf(String::class.java, Boolean::class.javaPrimitiveType!!, UUID::class.java, old)
        val mask = Int::class.javaPrimitiveType!!
        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
        val expected = ProcessInstance.StepResult("s", true, id, basis)
        val withCauses = expected.copy(causes = ResultCauses.Known(Events.CAUSES))

        assertEquals(expected, type.getConstructor(*signature).newInstance("s", true, id, legacy))
        assertEquals(
            expected.copy(processBasis = null),
            type.getConstructor(*signature, mask, marker).newInstance("s", true, id, null, 0b1000, null),
        )
        for (name in listOf("getProcessBasis", "component4")) {
            val method = type.methods.single { it.name == name && it.returnType == old }
            assertEquals(legacy, method.invoke(expected), name)
        }
        val copy = type.getMethod("copy", *signature)
        assertEquals(expected.copy(stepId = "t"), copy.invoke(expected, "t", true, id, legacy))
        assertEquals(withCauses.copy(stepId = "t"), copy.invoke(withCauses, "t", true, id, legacy))
        val copyDefaults = type.getMethod("copy\$default", type, *signature, mask, Any::class.java)
        assertEquals(
            expected.copy(stepId = "t"), copyDefaults.invoke(null, expected, "t", false, null, null, 0b1110, null),
        )
    }
}
