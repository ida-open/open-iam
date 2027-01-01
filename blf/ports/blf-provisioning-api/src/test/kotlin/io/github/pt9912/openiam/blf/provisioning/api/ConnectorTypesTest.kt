package io.github.pt9912.openiam.blf.provisioning.api

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Wertgleichheit, Voreinstellungen und Textform der Typen, die ein Connector liest oder nennt. */
class ConnectorTypesTest {
    private val resource = ResourceRef(TenantId("a"), "b1", "account", KEY)
    private val a = TypedValue.Text("a")
    private val b = TypedValue.Text("b")

    private fun operation(values: Set<TypedValue>, members: Set<String> = emptySet()) =
        WriteOperation(resource, Operation.UPDATE, mapOf("groups" to values), members, "k", null, null, null)

    private fun content(values: Set<TypedValue>, members: Set<String> = emptySet()) =
        ContentState(mapOf("groups" to values), members, null)

    /** @spec SPEC-675 Nr. 1 */
    @Test
    fun `die Folge der Einträge und Mitglieder ändert die Gleichheit nicht`() {
        assertEquals(content(setOf(a, b), setOf("m", "n")), content(setOf(b, a), setOf("n", "m")))
        assertEquals(operation(setOf(a, b), setOf("m", "n")), operation(setOf(b, a), setOf("n", "m")))
        assertNotEquals(content(setOf(a, b)), content(setOf(a)))
        assertNotEquals(operation(setOf(a, b)), operation(setOf(a)))
    }

    /** @spec SPEC-675 Nr. 1 */
    @Test
    fun `ein Text und eine Zahl mit derselben Schreibweise sind verschiedene Einträge`() {
        val text = setOf<TypedValue>(TypedValue.Text("1"))
        val number = setOf<TypedValue>(TypedValue.Integer(1))
        assertNotEquals(content(text), content(number))
        assertNotEquals(operation(text), operation(number))
    }

    /** @spec SPEC-675 Nr. 1 */
    @Test
    fun `ohne Angabe gelten Vorhandensein, Mitglied und Feldwert als erweiternd`() {
        val field = FieldDecl("f", ValueType.TEXT, MergeRule.UNION, secret = false, narrowToWide = emptyList())
        val declared = ResourceClass(
            "net", "account", listOf("f"), listOf(field), emptyList(), LastDemand.RETAIN, null, fullyManaged = false,
        )
        assertTrue(declared.presenceGrants)
        assertTrue(declared.membersGrant)
        assertTrue(field.grants)
    }

    /** @spec SPEC-678 Nr. 3 */
    @Test
    fun `keine Textform nennt Werte, Mitglieder, Schlüssel oder Merkmale des Ziels`() {
        val fields = mapOf("password" to setOf<TypedValue>(TypedValue.Text(SECRET)))
        val members = setOf(SECRET)
        val content = ContentState(fields, members, true)
        val item = InventoryItem(
            KEY, fields, members, true, SECRET, null, UndeclaredContent.NONE, Persistence.PERSISTED,
        )
        val confirmed = ConfirmedState(content, SECRET, true, SECRET)
        val forms = listOf(
            ReadResult.Found(fields, members, true, SECRET, null, UndeclaredContent.NONE, Persistence.PERSISTED),
            item, InventoryPage.Page(listOf(item), SECRET, false), content, confirmed, resource,
            WriteOperation(resource, Operation.CREATE, fields, members, "k", SECRET, SECRET, confirmed),
            WriteOutcome.Applied(SECRET),
        ).map { it.toString() }
        for (form in forms) {
            assertFalse(SECRET in form, form)
            assertFalse(KEY in form, form)
        }
        assertTrue("password" in forms.first(), forms.first())
    }

    private companion object {
        const val SECRET = "synthetisch-geheim"
        const val KEY = "synthetischer-schluessel"
    }
}
