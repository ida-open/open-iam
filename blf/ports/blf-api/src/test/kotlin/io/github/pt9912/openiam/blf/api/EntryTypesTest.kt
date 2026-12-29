package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Form und Textform der Typen der Einstiegs-Ports. */
class EntryTypesTest {
    private fun notice(restoreId: String) = RestoreNotice(restoreId, Instant.EPOCH, emptyMap())

    /** @spec SPEC-428 Nr. 6 */
    @Test
    fun `restoreId hat 1 bis 64 Zeichen aus Buchstaben, Ziffern, Unterstrich und Bindestrich`() {
        listOf("a", "Z", "0", "_", "-", "a".repeat(64), "A-b_9").forEach { assertEquals(it, notice(it).restoreId) }
    }

    /** @spec SPEC-428 Nr. 6 */
    @Test
    fun `restoreId ohne Zeichen und mit 65 Zeichen ist abgewiesen`() {
        listOf("", "a".repeat(65)).forEach { assertThrows(IllegalArgumentException::class.java) { notice(it) } }
    }

    /** @spec SPEC-428 Nr. 6 */
    @Test
    fun `restoreId mit einem Zeichen ausserhalb der Menge ist abgewiesen`() {
        listOf("a.b", "a b", "ä", "a/b", "a\n", "a:b").forEach {
            assertThrows(IllegalArgumentException::class.java, { notice(it) }, "restoreId '$it'")
        }
    }

    /**
     * Dass `InitializationFailed` eine `BlfException` ist, gilt so im Code; die Spezifikation nennt die Felder.
     *
     * @spec SPEC-428 Nr. 1
     * @spec SPEC-428 Nr. 4
     */
    @Test
    fun `InitializationFailed ist eine BlfException und traegt Code und Gegenstand`() {
        val failure = InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "UnitOfWork")

        assertTrue(BlfException::class.java.isAssignableFrom(failure::class.java))
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("UnitOfWork", failure.port)
        assertEquals(null, failure.parameter)
    }

    /**
     * Die positive Probe hält die Attributkennung aus `UndeterminedPreview.toString` fest.
     *
     * @spec SPEC-128 Die Vorschau gibt weder den Attributwert noch den Digest aus.
     */
    @Test
    fun `die Textform der Vorschau nennt weder Wert noch previewDigest`() {
        val preview = UndeterminedPreview(
            UUID(0L, 1L), "score", TypedValue.Text("geheimer-wert-4711"), EvaluatedStand("pkg", "1", "digest-4711"),
            3L, "preview-digest-4711",
        )

        val text = preview.toString()

        assertFalse(text.contains("geheimer-wert-4711"), text)
        assertFalse(text.contains("preview-digest-4711"), text)
        assertTrue(text.contains("score"), text)
    }

    /**
     * Die positiven Proben gelten `attributeId` in `AttributeQuery.toString` und `typeId` in
     * `ValidationRequest.toString`.
     *
     * @spec SPEC-128 Attributabfrage, Validierung und Auswertung samt Änderung ohne Attributwert im Text
     */
    @Test
    fun `die Textform der Eingaben der Laufzeit nennt keinen Wert`() {
        val secret = TypedValue.Text("geheimer-wert-4711")
        val query = AttributeQuery(
            TenantId("t"), "person", "mail", secret, AddressUse.NONE, null, null, "1", "corr",
        )
        val validation = ValidationRequest(
            TenantId("t"), "corr", "person", null, null, mapOf("mail" to secret), emptyList(), emptyList(),
        )
        val change = ProposedChange(mapOf("mail" to secret), emptyList(), emptyList())

        val evaluation = EvaluationRequest(
            TenantId("t"), "corr", "pkg", "1", "score", "1", "person", UUID(0, 1),
            simulate = true, change = change,
        )
        for (input in listOf(query, validation, evaluation, change)) {
            assertFalse(input.toString().contains("geheimer-wert-4711"), input.javaClass.simpleName)
        }
        assertTrue(query.toString().contains("mail") && validation.toString().contains("person"))
    }
}
