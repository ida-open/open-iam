package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.Sha256
import java.sql.Connection
import java.sql.DriverManager
import java.util.Base64
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue

/** Festgeschriebener Stand der Vergleichsfälle, gelesen außerhalb der Transaktion der Anwendung. */
internal class PseudonymVergleichSpeicher(private val url: String, private val tenant: TenantId) {
    private val forms = mutableSetOf<String>()
    private val errors = mutableListOf<String>()

    fun remember(vararg values: String) {
        forms.addAll(values)
    }

    /** Hält historische und aktuelle Formen vor dem Löschen für die spätere Prüfung der Ausgaben fest. */
    fun rememberForms(tables: List<String>) {
        for (table in tables) forms.addAll(query("SELECT form FROM $table WHERE tenant_id = ?"))
    }

    fun errorResponse(failure: Exception) {
        errors += failure.toString()
    }

    fun query(sql: String): List<String> = DriverManager.getConnection(url).use { read(it, sql) }

    private fun read(admin: Connection, sql: String): List<String> =
        admin.prepareStatement(sql).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }

    fun rows(): Map<String, List<String>> = DriverManager.getConnection(url).use { admin ->
        val tables = read(admin, "SELECT table_schema || '.' || table_name FROM information_schema.columns " +
            "WHERE column_name = 'tenant_id' AND table_schema IN ('public', 'blf_vault') AND ? <> ''")
        tables.associateWith { table ->
            read(admin, "SELECT row_to_json(t)::text FROM $table AS t WHERE tenant_id = ? ORDER BY 1")
        }
    }

    fun tables(type: String, attribute: String): List<String> {
        val suffix = Sha256.hex("$type.$attribute").take(16)
        return listOf("pfm_$suffix", "pfv_$suffix")
    }

    fun keys(table: String, id: UUID): List<String> =
        query("SELECT key_id FROM $table WHERE tenant_id = ? AND id = '$id' ORDER BY key_id")

    /** Lässt die Arbeit für den Mandanten laufen und prüft beide Ablagen am Ende des Löschlaufs. */
    fun purge(app: Basiskomposition, type: String, attribute: String) {
        val work = checkNotNull(app.pseudonymizationWork)
        val tables = tables(type, attribute)
        rememberForms(tables)
        fun old(table: String) = query("SELECT form FROM $table WHERE tenant_id = ? AND key_id = 'mac-1'")
        for (table in tables) assertTrue(old(table).isNotEmpty(), table)
        repeat(20) {
            if (!work.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(tenant)).more) {
                val status = query("SELECT status FROM blf_pseudonymization_run WHERE tenant_id = ? " +
                    "AND kind = 'PURGE_KEY_FORMS' AND destroyed_key_id = 'mac-1' AND attribute_id = '$attribute'")
                assertEquals(listOf("COMPLETED"), status)
                for (table in tables) assertTrue(old(table).isEmpty(), table)
                return
            }
        }
        error("Der Mandantenlauf endet nicht")
    }

    /** Neben den Textspalten zählen bytea in Hex-Darstellung und die dekodierten Ereignisse. */
    fun scan(canaries: List<String>, signals: List<*>) {
        val visible = (errors + signals.map { it.toString() }).toMutableList()
        for ((table, rows) in rows()) {
            checkText(table, rows, canaries)
            if ("audit" in table || "decision" in table || "trace" in table) visible += rows
            for (row in rows) FORM.findAll(row).mapTo(forms) { it.value }
        }
        val events = query("SELECT body FROM blf_outbox WHERE tenant_id = ?").map {
            Base64.getUrlDecoder().decode(it).decodeToString()
        }
        assertTrue(events.isNotEmpty())
        checkText("Outbox", events, canaries)
        checkText("Archiv", listOf(ReferenzStartarchiv.rows(tenant.value)), canaries)
        assertTrue(forms.isNotEmpty())
        checkText("Ausgabe", visible, canaries + forms + forms.map { it.substringAfterLast('.') })
    }

    private fun checkText(channel: String, rows: List<String>, forbidden: Collection<String>) {
        for (text in forbidden) {
            val hex = text.toByteArray().joinToString("") { "%02x".format(it) }
            assertFalse(rows.any { text in it || hex in it }, "Geschützter Wert in $channel")
        }
    }

    companion object {
        const val K = "canary-k-7419"
        const val L = "canary-l-8531"
        private val FORM = Regex("""(?:D1\.[\w-]+|T1)\.[\w-]{43}""")
    }
}
