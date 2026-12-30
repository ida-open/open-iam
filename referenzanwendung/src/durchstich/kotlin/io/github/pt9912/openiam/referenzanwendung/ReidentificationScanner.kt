package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.testing.ReceivedSignal
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.TYPE
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue

/**
 * Alle Zeilen des Mandanten einschließlich Historie, Outbox und Tresor sowie die Ausgaben der Komposition.
 * Der Port gibt weder Aufträge noch Exporte, Berichte oder Decision Traces zurück. Gespeicherte Ausgaben
 * erfasst der Tabellenexport. Das Protokoll der SQL-Anweisungen des JDBC-Treibers bleibt aus.
 */
internal class ReidentificationScanner(private val world: ProtectedValuesFixture) {
    private val values = mutableMapOf<UUID, Map<String, String>>()
    private val errors = mutableListOf<String>()

    fun create(index: Int): UUID {
        val fields = mapOf(
            "phone" to "Telefonprobe-$index", "pin" to "Pinprobe-$index", "mail" to "Mailprobe-$index@example.invalid",
        )
        return create(fields)
    }

    fun create(fields: Map<String, String>): UUID =
        world.create(*fields.toList().toTypedArray()).also {
            values[it] = fields
            world.exportSignals()
        }

    fun phone(id: UUID): String = values.getValue(id).getValue("phone")

    fun error(failure: BlfException) {
        errors += failure.stackTraceToString()
    }

    /** Erfasst beim stabilen Wechsel auch die Formen vor einer erneuten Schreibung. */
    fun rotationForms(): Set<String> = forms(shared = true)

    private fun forms(shared: Boolean): Set<String> = buildSet {
        for ((id, fields) in values) {
            for ((attribute, plain) in fields) {
                val form = world.form(id, attribute)
                val fresh = add(form)
                if (!shared) assertTrue(fresh)
                if (attribute == "nick" || attribute == "mail") {
                    assertTrue(form.startsWith("D1."))
                } else {
                    assertTrue(form.startsWith("T1."))
                    val entry = checkNotNull(world.entry(attribute, form))
                    add(entry.token)
                    assertTrue(opened(entry) == plain, "Siegel für $attribute")
                }
            }
        }
    }

    fun checkRotation(output: List<String>, previous: Set<String>) {
        assertEquals(listOf("EXECUTED"), world.searchAudit())
        checkPayload(output, world.rows(), previous + rotationForms())
    }

    fun checkOutputs(output: List<String>) {
        val rows = world.rows()
        assertTrue(rows.getValue("public.blf_reidentification_grant").isNotEmpty())
        val entries = values.values.sumOf { fields -> fields.keys.count { it != "mail" } }
        assertEquals(entries, rows.getValue("blf_vault.blf_vault_entry").size)
        val signals = world.signals()
        assertTrue(signals.filterIsInstance<ReceivedSignal.Counter>().any { it.name == "blf.reidentification.count" })
        checkPayload(output, rows, forms(shared = false))
    }

    private fun checkPayload(output: List<String>, rows: Map<String, List<String>>, forms: Set<String>) {
        assertTrue(rows.getValue("public.obj_$TYPE").isNotEmpty())
        assertTrue(rows.getValue("public.obj_${TYPE}_history").isNotEmpty())
        assertTrue(rows.getValue("public.blf_outbox").isNotEmpty())
        assertTrue(rows.getValue("public.blf_audit").isNotEmpty())
        val visible = output + errors + world.logs.map { it.toString() } + world.signals().map { it.toString() }
        val canaries = needles(values.values.flatMap { it.values })
        val pseudonyms = needles(forms)
        for ((table, records) in rows) {
            scan(table, records, canaries)
            if ("audit" in table || "decision" in table || "trace" in table) scan(table, records, pseudonyms)
        }
        scan("Ausgaben", visible, canaries + pseudonyms)
    }

    /** Die Textdarstellung einer bytea-Spalte im PostgreSQL-Export enthält hexadezimale Bytes. */
    private fun needles(values: Collection<String>) =
        values.distinct().flatMap { listOf(it, it.toByteArray().joinToString("") { byte -> "%02x".format(byte) }) }

    private fun scan(channel: String, records: List<String>, forbidden: Collection<String>) {
        for (text in forbidden) {
            assertFalse(records.any { text in it }, "Geschützter Wert in $channel")
        }
    }

    private fun opened(entry: VaultEntry): String {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { out ->
            for (field in listOf(world.tenant.value, TYPE, entry.context.attributeId, entry.token)) {
                val encoded = field.toByteArray()
                out.writeInt(encoded.size)
                out.write(encoded)
            }
        }
        return world.stand.open(world.tenant, entry.sealKeyId, entry.sealed, bytes.toByteArray()).decodeToString()
    }
}
