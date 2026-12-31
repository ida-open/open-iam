package io.github.pt9912.openiam.blf.api

import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** `CauseSet` und seine Textform in den Speichern. */
class CauseSetTest {
    private val actor = ActorRecord("https://idp", "p-1")

    private fun code(block: () -> Unit): ErrorCode = assertThrows<BlfException> { block() }.code

    /** @spec SPEC-402 Nr. 5 */
    @Test
    fun `ohne origins oder mit leeren actors ohne DRIFT, OPERATION und unknown ist er nicht zu bilden`() {
        assertEquals(ErrorCode.CAUSES_MISSING, code { CauseSet.of(emptySet(), setOf(actor)) })
        assertEquals(ErrorCode.CAUSES_MISSING, code { CauseSet.of(emptySet(), emptySet(), unknown = true) })
        assertEquals(ErrorCode.CAUSES_MISSING, code { CauseSet.of(setOf(CauseOrigin.COMMAND), emptySet()) })
        val others = CauseOrigin.entries - setOf(CauseOrigin.DRIFT, CauseOrigin.OPERATION)
        others.forEach { assertEquals(ErrorCode.CAUSES_MISSING, code { CauseSet.of(setOf(it), emptySet()) }, it.name) }
    }

    /** @spec SPEC-402 Nr. 5 */
    @Test
    fun `DRIFT, OPERATION und unknown lassen leere actors zu`() {
        CauseSet.of(setOf(CauseOrigin.DRIFT), emptySet())
        CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        CauseSet.of(setOf(CauseOrigin.SCHEDULE), emptySet(), unknown = true)
    }

    /** @spec SPEC-402 Nr. 2 */
    @Test
    fun `die Menge der Erzeuger unterscheidet beide Bestaetigungen`() {
        assertEquals(22, CauseOrigin.entries.size)
        assertEquals(2, setOf(CauseOrigin.CONFIRMATION, CauseOrigin.CAUSES_CONFIRMATION).size)
    }

    /** @spec SPEC-402 Nr. 1 Gleichheit nach beiden Mengen und unknown */
    @Test
    fun `gleich sind zwei CauseSet bei gleichen Mengen, unabhaengig von der Reihenfolge`() {
        val first = CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL), setOf(actor, ActorRecord("s", "x")))
        val second = CauseSet.of(setOf(CauseOrigin.APPROVAL, CauseOrigin.COMMAND), setOf(ActorRecord("s", "x"), actor))
        assertEquals(first, second)
        assertEquals(first.hashCode(), second.hashCode())
        assertNotEquals(first, CauseSet.of(first.origins, first.actors, unknown = true))
        assertNotEquals(first, CauseSet.of(setOf(CauseOrigin.COMMAND), first.actors))
        assertNotEquals(first, CauseSet.of(first.origins, setOf(actor)))
    }

    /**
     * Der Codec gibt jedes Feld des `CauseSet` unverändert zurück, auch Zeichen mit JSON-Escape.
     *
     * @spec SPEC-402 Nr. 5
     */
    @Test
    fun `die Textform gibt jedes Feld unveraendert zurueck`() {
        val full = ActorRecord(
            "i", "p", UUID.randomUUID(), UUID.randomUUID(), OnlyBy.OwnAssignment("r-1"), checked = true,
            exemptAt = ExemptAt(UUID.randomUUID(), UUID.randomUUID(), "role_assignment", UUID.randomUUID()),
        )
        val actors = listOf(
            full,
            full.copy(onlyBy = OnlyBy.Activation("pkg-1"), exemptAt = null),
            full.copy(onlyBy = OnlyBy.TargetChange("c-1"), checked = false),
            ActorRecord("x\"\\\n", "ü€"),
        )
        actors.forEach {
            val causes = CauseSet.of(setOf(CauseOrigin.PROCESS), setOf(it), unknown = it === full)
            assertEquals(causes, CauseSetCodec.read(CauseSetCodec.write(causes)))
        }
        val all = CauseSet.of(CauseOrigin.entries.toSet(), actors.toSet(), unknown = true)
        assertEquals(all, CauseSetCodec.read(CauseSetCodec.write(all)))
    }

    /**
     * Die Textform ist ein kanonisches JSON-Dokument des `CauseSet`; die Reihenfolge der Mengen ändert sie nicht. Die
     * Schlüsselfolge (aufsteigend, `unknown` zuletzt) gilt so im Code.
     *
     * @spec SPEC-454 Nr. 11
     * @spec SPEC-451 Nr. 7
     */
    @Test
    fun `die Textform ist kanonisch, unabhaengig von der Reihenfolge der Mengen`() {
        val one = CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL), setOf(actor, ActorRecord("s", "x")))
        val two = CauseSet.of(setOf(CauseOrigin.APPROVAL, CauseOrigin.COMMAND), setOf(ActorRecord("s", "x"), actor))
        assertEquals(CauseSetCodec.write(one), CauseSetCodec.write(two))
        assertEquals(
            """{"actors":[{"issuer":"https://idp","principalId":"p-1"},{"issuer":"s","principalId":"x"}],""" +
                """"origins":["APPROVAL","COMMAND"]}""",
            CauseSetCodec.write(one),
        )
        assertEquals(true, CauseSetCodec.write(CauseSet.of(one.origins, one.actors, unknown = true)).endsWith(""","unknown":true}"""))
    }

    /**
     * Der Fall hält den Code für Texte fest, die kein gültiges `CauseSet` bilden; welche Texte der Codec liest, legt
     * die Spezifikation nicht fest.
     *
     * @spec SPEC-402 Nr. 3 e)
     */
    @Test
    fun `ein Text ohne gueltiges CauseSet ist CAUSES_MISSING`() {
        listOf(
            "", "[]", "{}", """{"origins":[],"actors":[]}""", """{"origins":["COMMAND"],"actors":[]}""",
            """{"origins":["NOPE"],"actors":[{"issuer":"i","principalId":"p"}]}""",
            """{"origins":["COMMAND"],"actors":[{"issuer":"i"}]}""",
            """{"origins":["COMMAND"],"actors":[{"issuer":"i","principalId":"p","onlyBy":{"kind":"X"}}]}""",
            """{"origins":["COMMAND"],"actors":[{"issuer":"i","principalId":"p"}]} x""",
            """{"origins":["COMMAND"],"actors":[{"issuer":"i","principalId":"p","identityId":"kein-uuid"}]}""",
        ).forEach { assertEquals(ErrorCode.CAUSES_MISSING, code { CauseSetCodec.read(it) }, it) }
    }

    /**
     * Der Fall hält den Code für Texte fest, die kein gültiges `CauseSet` bilden; dass fremde Schlüssel, Doppel und
     * falsche Maskierung dazu zählen, legt die Spezifikation nicht fest.
     *
     * @spec SPEC-402 Nr. 3 e)
     */
    @Test
    fun `ein Text mit fremdem Schluessel, doppeltem Eintrag oder falscher Maskierung ist CAUSES_MISSING`() {
        val actor = """{"issuer":"i","principalId":"p"}"""
        val id = UUID.randomUUID()
        listOf(
            """{"actors":[$actor],"foo":true,"origins":["COMMAND"]}""",
            """{"actors":[{"issuer":"i","principalId":"p","foo":"x"}],"origins":["COMMAND"]}""",
            """{"actors":[{"issuer":"i","onlyBy":{"kind":"ACTIVATION","packageId":"x","foo":"y"},""" +
                """"principalId":"p"}],"origins":["COMMAND"]}""",
            """{"actors":[{"exemptAt":{"foo":"x","identityId":"$id","relationTypeId":"r","sourceId":"$id",""" +
                """"targetId":"$id"},"issuer":"i","principalId":"p"}],"origins":["COMMAND"]}""",
            """{"actors":[$actor,$actor],"origins":["COMMAND"]}""",
            """{"actors":[$actor],"origins":["COMMAND","COMMAND"]}""",
            """{"actors":[{"issuer":"\u-001","principalId":"p"}],"origins":["COMMAND"]}""",
            """{"actors":[{"issuer":"\u+041","principalId":"p"}],"origins":["COMMAND"]}""",
        ).forEach { assertEquals(ErrorCode.CAUSES_MISSING, code { CauseSetCodec.read(it) }, it) }
    }

    /**
     * Der Fall hält den Code für einen Text fest, der kein gültiges `CauseSet` bildet; die Abweisung ohne
     * `StackOverflowError` legt die Spezifikation nicht fest.
     *
     * @spec SPEC-402 Nr. 3 e)
     */
    @Test
    fun `ein tief geschachtelter Text ist CAUSES_MISSING, kein StackOverflowError`() {
        val depth = 100_000
        listOf("[".repeat(depth), "{\"a\":".repeat(depth), "[".repeat(depth) + "]".repeat(depth)).forEach {
            assertEquals(ErrorCode.CAUSES_MISSING, code { CauseSetCodec.read(it) })
        }
    }

    private class Handler(override val commandType: String, override val fields: List<FieldDeclaration>) : ProcessCommandHandler {
        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>) =
            CommandResult(CommandResult.Outcome.NO_EFFECT)
    }

    /**
     * `ProcessDeclarations` nennt je Handler Befehlsart und Felder mit Name, Typ und Pflicht. Dass eine Befehlsart
     * höchstens einmal vorkommt, gilt so im Code; die Form nennt es nicht.
     *
     * @spec SPEC-457
     */
    @Test
    fun `ProcessDeclarations nennt je Handler Befehlsart und Felder, eine Befehlsart hoechstens einmal`() {
        val field = FieldDeclaration("identityId", AttributeType.UUID, required = true)
        val declarations = ProcessDeclarations.of(listOf(Handler("A", listOf(field)), Handler("B", emptyList())))
        assertEquals(listOf(field), declarations.command("A")?.fields)
        assertEquals(emptyList<FieldDeclaration>(), declarations.command("B")?.fields)
        assertEquals(null, declarations.command("C"))
        assertThrows<IllegalArgumentException> { ProcessDeclarations.of(listOf(Handler("A", emptyList()), Handler("A", emptyList()))) }
    }
}
