package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import java.lang.reflect.Proxy
import java.sql.PreparedStatement
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Welche Werte die Spalten dieses Wegs binden: `UndeterminedValue` und `PseudonymizedValue` nicht. Die Fälle halten
 * das Ist fest. SPEC-446 Nr. 3 h) nennt einen Wert falschen Typs einen Programmfehler, SPEC-256 Nr. 2 bildet einen
 * unbestimmten Wert auf `NULL` ab; ob die Abweisung in `bind` oder vor `bind` liegt, steht offen.
 */
class BindTest {
    private fun statement(calls: MutableList<String>) = Proxy.newProxyInstance(
        PreparedStatement::class.java.classLoader, arrayOf(PreparedStatement::class.java),
    ) { _, method, _ ->
        calls += method.name
        null
    } as PreparedStatement

    @Test
    fun `Text, Zahl und Wahrheitswert werden gebunden`() {
        val calls = mutableListOf<String>()
        bind(statement(calls), 1, TypedValue.Text("a"))
        bind(statement(calls), 2, TypedValue.Integer(3))
        bind(statement(calls), 3, TypedValue.Bool(true))
        assertEquals(listOf("setString", "setLong", "setBoolean"), calls)
    }

    @Test
    fun `ein unbestimmter und ein pseudonymisierter Wert werden abgewiesen, ohne zu binden`() {
        val calls = mutableListOf<String>()
        assertThrows<IllegalArgumentException> { bind(statement(calls), 1, UndeterminedValue) }
        assertThrows<IllegalArgumentException> { bind(statement(calls), 1, PseudonymizedValue("D1.k.x")) }
        assertEquals(emptyList<String>(), calls)
    }
}
