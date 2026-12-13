package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Geführte Attribute einer verknüpften Identität über [RecordSourceAttributes] mit den gebundenen Doubles
 * ([IdentityWelt]): Quelle, Konfiguration je Version und Verknüpfung als Datensätze nach SPEC-356 Nr. 1.
 *
 * @spec SPEC-356 Nr. 1
 * @spec SPEC-356 Nr. 7
 * @spec LH-FA-45
 */
class RecordSourceAttributesTest {
    private val welt = IdentityWelt()
    private val attributes = RecordSourceAttributes(welt.records)
    private val source = UUID.randomUUID()

    private fun led(identity: UUID) = welt.tx { attributes.led(it, welt.tenant, identity) }

    private fun configuration(version: Long, columns: String) = welt.tx {
        welt.records.insert(it, welt.tenant, "iam_source_configuration", Record(mapOf(
            "source_id" to RecordValue.Uuid(source), "config_version" to TypedValue.Integer(version),
            "columns" to RecordValue.Json(columns),
        )))
    }

    private fun link(identity: UUID) = welt.tx {
        welt.records.insert(it, welt.tenant, "iam_source_link", Record(mapOf(
            "source_id" to RecordValue.Uuid(source), "link_id" to RecordValue.Uuid(UUID.randomUUID()),
            "identity_id" to RecordValue.Uuid(identity), "key_id" to TypedValue.Text("k"),
            "correlation_mac" to TypedValue.Text("m-$identity"), "version" to TypedValue.Integer(1),
        )))
    }

    /**
     * Ohne Verknüpfung führt keine Quelle ein Attribut der Identität. Ist sie mit einer Quelle in `ACTIVE`
     * verknüpft, sind die geführten Attribute genau die mit `led` der wirksamen Version der Konfiguration; eine andere
     * Version und die Verknüpfung einer anderen Identität zählen nicht.
     */
    @Test
    fun `geführt sind genau die Spalten mit led der wirksamen Version der verknüpften Quelle`() {
        welt.tx {
            welt.records.insert(it, welt.tenant, "iam_source", Record(mapOf(
                "source_id" to RecordValue.Uuid(source), "state" to TypedValue.Text("ACTIVE"),
                "effective_version" to TypedValue.Integer(2), "version" to TypedValue.Integer(3),
            )))
        }
        configuration(1, """[{"column":"c0","attributeId":"department","led":true}]""")
        configuration(2, """[{"column":"c1","attributeId":"displayName","led":true},""" +
            """{"column":"c2","attributeId":"costCenter","led":false},""" +
            """{"column":"c3","attributeId":"mail","led":true}]""")
        val linked = UUID.randomUUID()
        link(linked)

        assertEquals(setOf("displayName", "mail"), led(linked))
        assertEquals(emptySet<String>(), led(UUID.randomUUID()))
    }
}
