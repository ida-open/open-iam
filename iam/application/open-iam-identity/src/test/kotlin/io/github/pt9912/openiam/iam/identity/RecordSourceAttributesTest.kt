package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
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

    private fun configuration(version: Long, columns: String, source: UUID = this.source) = welt.tx {
        welt.records.insert(it, welt.tenant, "iam_source_configuration", Record(mapOf(
            "source_id" to RecordValue.Uuid(source), "config_version" to TypedValue.Integer(version),
            "columns" to RecordValue.Json(columns),
        )))
    }

    private fun link(identity: UUID, source: UUID = this.source) = welt.tx {
        welt.records.insert(it, welt.tenant, "iam_source_link", Record(mapOf(
            "source_id" to RecordValue.Uuid(source), "link_id" to RecordValue.Uuid(UUID.randomUUID()),
            "identity_id" to RecordValue.Uuid(identity), "key_id" to TypedValue.Text("k"),
            "correlation_mac" to TypedValue.Text("m-$identity"), "version" to TypedValue.Integer(1),
        )))
    }

    /**
     * Eine Identität, verknüpft mit einer eigenen Quelle: [state] `null` führt keine Quelle, [effectiveVersion] `null`
     * keine wirksame Version, [columns] `null` keine Konfiguration der Version.
     */
    private fun linked(state: String? = "ACTIVE", effectiveVersion: Long? = 1, columns: String? = OK_COLUMNS): UUID {
        val own = UUID.randomUUID()
        val identity = UUID.randomUUID()
        if (state != null) {
            welt.tx {
                welt.records.insert(it, welt.tenant, "iam_source", Record(buildMap {
                    put("source_id", RecordValue.Uuid(own))
                    put("state", TypedValue.Text(state))
                    put("version", TypedValue.Integer(3))
                    if (effectiveVersion != null) put("effective_version", TypedValue.Integer(effectiveVersion))
                }))
            }
        }
        if (effectiveVersion != null && columns != null) configuration(effectiveVersion, columns, own)
        link(identity, own)
        return identity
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

    /**
     * Vorbedingung: je eine verknüpfte Identität, deren Quelle fehlt, `REMOVED` ist, keine wirksame Version oder keine
     * Konfiguration dieser Version hat, und je eine, deren Abbildung kein Array ist, einen Eintrag ohne Objekt, ohne
     * Text als `attributeId` oder ohne Wahrheitswert als `led` trägt; dazu eine lesbare. Ausgeführt: `led` je
     * Identität. Folge: Die lesbare liefert ihre geführten Attribute, jede andere endet mit
     * `PERSISTENCE_UNAVAILABLE`, nie mit einer leeren Menge.
     *
     * @spec SPEC-356 Nr. 7
     */
    @Test
    fun `eine Verknüpfung mit nicht lesbarer Quelle oder Abbildung ergibt PERSISTENCE_UNAVAILABLE`() {
        assertEquals(setOf("mail"), led(linked()))

        val unreadable = mapOf(
            "Quelle fehlt" to linked(state = null),
            "Quelle REMOVED" to linked(state = "REMOVED"),
            "ohne wirksame Version" to linked(effectiveVersion = null),
            "Konfiguration der Version fehlt" to linked(columns = null),
            "Abbildung kein Array" to linked(columns = """{"attributeId":"mail","led":true}"""),
            "Eintrag kein Objekt" to linked(columns = "[1]"),
            "attributeId fehlt" to linked(columns = """[{"led":true}]"""),
            "attributeId kein Text" to linked(columns = """[{"attributeId":1,"led":true}]"""),
            "led fehlt" to linked(columns = """[{"attributeId":"mail"}]"""),
            "led kein Wahrheitswert" to linked(columns = """[{"attributeId":"mail","led":"yes"}]"""),
        )

        unreadable.forEach { (name, identity) ->
            val failure = assertThrows(BlfException::class.java, { led(identity) }, name)
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code, name)
        }
    }

    private companion object {
        const val OK_COLUMNS = """[{"column":"c0","attributeId":"mail","led":true}]"""
    }
}
