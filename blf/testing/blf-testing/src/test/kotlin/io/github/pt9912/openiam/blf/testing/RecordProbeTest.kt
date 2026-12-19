package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import java.util.Collections
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.assertThrows

/**
 * Die Probetabellen tragen die Fälle des `RecordStore`, und das Double weist beim Laden jede Form ab,
 * für die keine Probetabelle läuft.
 */
class RecordProbeTest {
    /** Zeichnet die Tabellen auf, die die Fälle schreiben und lesen, und reicht jeden Aufruf weiter. */
    private class Recorder(private val inner: RecordStore) : RecordStore by inner {
        val written: MutableSet<String> = Collections.synchronizedSet(HashSet())
        val read: MutableSet<String> = Collections.synchronizedSet(HashSet())

        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
            inner.get(tx, tenantId, table, key, lock).also { read += table }

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage =
            inner.find(tx, tenantId, table, query).also { read += table }

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) =
            inner.insert(tx, tenantId, table, record).also { written += table }
    }

    /** @spec SPEC-441 Nr. 9 */
    @Test
    fun `die Faelle des RecordStore schreiben und lesen jede Probetabelle`() {
        val recorders = Collections.synchronizedList(ArrayList<Recorder>())
        val report = RecordStoreContract.run(MemoryContracts.ADAPTER) {
            val subject = MemoryPersistence(timing = MemoryContracts.fastTiming.onManualClock()).recordStore()
            val recorder = Recorder(subject.store).also { recorders += it }
            RecordStoreSubject(subject.unitOfWork, recorder, subject.table, subject.writeFaults, subject.timing)
        }
        report.assertPassed()
        val written = recorders.flatMap { it.written }.toSet()
        val read = recorders.flatMap { it.read }.toSet()
        val probes = RecordStoreProbes.TABLES.toSet()
        assertTrue(written.containsAll(probes), "nicht geschrieben: ${probes - written}")
        assertTrue(read.containsAll(probes), "nicht gelesen: ${probes - read}")
    }

    /** @spec SPEC-441 Nr. 9 */
    @Test
    fun `die Probe-Deklaration deklariert die Tabellen der Faelle und die Probetabellen`() {
        val declared = RecordDeclarations.of(mapOf("probe" to RecordStoreContract.probeDeclaration())).tables.keys
        val table = RecordContractTable.PROBE
        val expected = RecordStoreProbes.TABLES + listOf(table.name, table.childName, table.installationName)
        assertEquals(expected.toSet(), declared)
    }

    /** @spec SPEC-446 Nr. 2 */
    @Test
    fun `das Double laedt die Schemaressourcen des Classpath, hier die von blf-security`() {
        val tables = RecordDeclarations.load().tables
        assertTrue("blf_operator_binding" in tables && "blf_pseudonym_key" in tables, "${tables.keys}")
    }

    private fun document(table: String) = "name: open-iam\nschema_format: '1.1'\ntables:\n$table\nversion: '1.0.0'\n"

    private fun table(name: String, columns: String, tail: String = "", key: String = "[tenant_id, id]") = """
        |  $name:
        |    columns:
        |      tenant_id: { max_length: 64, required: true, type: text }
        |$columns
        |    primary_key: $key
        |$tail
    """.trimMargin().trimEnd()

    private val parent = table("blf_x_parent", "      id: { required: true, type: text }")

    /** Je Form ohne Probetabelle eine Deklaration, die das Laden abweist. */
    private val unprobed = mapOf(
        "Schlüssel decimal" to table("blf_x", "      id: { precision: 5, required: true, scale: 0, type: decimal }"),
        "Schlüssel date" to table("blf_x", "      id: { required: true, type: date }"),
        "Index boolean" to table(
            "blf_x", "      id: { required: true, type: text }\n      flag: { type: boolean }",
            "    indices:\n      - { columns: [tenant_id, flag], name: blf_x_by_flag }",
        ),
        "Index decimal" to table(
            "blf_x", "      id: { required: true, type: text }\n      amount: { precision: 5, scale: 0, type: decimal }",
            "    indices:\n      - { columns: [tenant_id, amount], name: blf_x_by_amount }",
        ),
        "Index über json ohne Eindeutigkeit" to table(
            "blf_x", "      id: { required: true, type: text }\n      doc: { type: json }",
            "    indices:\n      - { columns: [tenant_id, doc], name: blf_x_by_doc }",
        ),
        "eindeutiger Index über json ohne type: equality" to table(
            "blf_x", "      id: { required: true, type: text }\n      doc: { type: json }",
            "    indices:\n      - { columns: [tenant_id, doc], name: blf_x_doc, unique: true }",
        ),
        "Schlüssel json" to table("blf_x", "      id: { required: true, type: json }"),
        "equality ohne Eindeutigkeit" to table(
            "blf_x", "      id: { required: true, type: text }\n      doc: { type: json }",
            "    indices:\n      - { columns: [tenant_id, doc], name: blf_x_doc, type: equality }",
        ),
        "equality über text" to table(
            "blf_x", "      id: { required: true, type: text }\n      code: { type: text }",
            "    indices:\n      - { columns: [tenant_id, code], name: blf_x_code, type: equality, unique: true }",
        ),
        "Fremdschlüssel aus zwei Spalten" to parent + "\n" + table(
            "blf_x", "      id: { required: true, type: text }\n      a: { type: text }\n      b: { type: text }",
            """    constraints:
            |      - name: blf_x_fk
            |        type: foreign_key
            |        columns: [tenant_id, a, b]
            |        references: { table: blf_x_parent, columns: [tenant_id, id, id], on_delete: restrict }
            """.trimMargin(),
        ),
        "Fremdschlüssel ohne restrict" to parent + "\n" + table(
            "blf_x", "      id: { required: true, type: text }\n      a: { type: text }",
            """    constraints:
            |      - name: blf_x_fk
            |        type: foreign_key
            |        columns: [tenant_id, a]
            |        references: { table: blf_x_parent, columns: [tenant_id, id], on_delete: cascade }
            """.trimMargin(),
        ),
        "check" to table(
            "blf_x", "      id: { required: true, type: text }",
            "    constraints:\n      - { name: blf_x_check, type: check }",
        ),
        "Installationstabelle mit leerem Primärschlüssel" to """
            |  blf_installation_x:
            |    columns:
            |      id: { required: true, type: text }
            |    primary_key: []
        """.trimMargin().trimEnd(),
        "Fremdschlüssel auf eine Einzelsatz-Tabelle" to
            table("blf_x_single", "      revision: { required: true, type: text }", key = "[tenant_id]") + "\n" +
            table(
                "blf_x", "      id: { required: true, type: text }\n      a: { type: text }",
                """    constraints:
                |      - name: blf_x_fk
                |        type: foreign_key
                |        columns: [tenant_id, a]
                |        references: { table: blf_x_single, columns: [tenant_id, revision], on_delete: restrict }
                """.trimMargin(),
            ),
    )

    /** @spec SPEC-446 Nr. 2 */
    @TestFactory
    fun `eine Form ohne Probetabelle weist das Laden ab`() = unprobed.map { (form, tables) ->
        DynamicTest.dynamicTest(form) {
            assertThrows<IllegalArgumentException> { RecordDeclarations.of(mapOf(form to document(tables))) }
        }
    }

    /** @spec SPEC-446 Nr. 2 */
    @Test
    fun `die Gegenprobe jeder abgewiesenen Deklaration mit einer belegten Form laedt`() {
        val probed = table(
            "blf_x",
            "      id: { required: true, type: text }\n      doc: { type: json }\n" +
                "      at: { timezone: true, type: datetime }",
            "    indices:\n      - { columns: [tenant_id, doc], name: blf_x_doc, type: equality, unique: true }\n" +
                "      - { columns: [tenant_id, at], name: blf_x_by_at }",
        )
        val single = table("blf_x_single", "      revision: { required: true, type: biginteger }", key = "[tenant_id]")
        val tables = RecordDeclarations.of(mapOf("belegt" to document(probed + "\n" + single))).tables
        assertEquals(setOf("blf_x", "blf_x_single"), tables.keys)
        assertEquals(emptyList<String>(), tables.getValue("blf_x_single").key)
    }

    /** @spec SPEC-446 Nr. 2 */
    @Test
    fun `eine Tabelle aus zwei Quellen weist das Laden ab`() {
        val text = document(table("blf_x", "      id: { required: true, type: text }"))
        assertThrows<IllegalArgumentException> { RecordDeclarations.of(mapOf("eins" to text, "zwei" to text)) }
    }
}
