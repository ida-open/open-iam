package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.RulePackage
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Step
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Lesen und Typprüfung von `properties` der Objektbefehle eines Prozesses. */
class ObjectCommandCheckTest {
    private val declarations = ProcessDeclarations(listOf(
        CommandDeclaration(CREATE, listOf(FieldDeclaration("typeId", AttributeType.TEXT, true)), candidate = true),
        CommandDeclaration(UPDATE, listOf(FieldDeclaration("typeId", AttributeType.TEXT, true),
            FieldDeclaration("objectId", AttributeType.UUID, true)), candidate = true),
        CommandDeclaration("CREATE_RELATION", listOf(FieldDeclaration("relationTypeId", AttributeType.TEXT, true)),
            candidate = true),
    ))

    private val identity = SchemaSnapshot("identity", "1", listOf(
        PropertyDefinition("given_name", DataType.TEXT),
        PropertyDefinition("level", DataType.INTEGER),
        PropertyDefinition("rate", DataType.DECIMAL),
        PropertyDefinition("active", DataType.BOOLEAN),
        PropertyDefinition("tags", DataType.LIST, DataType.TEXT),
    ), emptyList())

    private val note = SchemaSnapshot("note", "3", listOf(
        PropertyDefinition("title", DataType.TEXT),
        PropertyDefinition("count", DataType.INTEGER),
        PropertyDefinition("amount", DataType.DECIMAL),
        PropertyDefinition("done", DataType.BOOLEAN),
        PropertyDefinition("owner", DataType.UUID),
        PropertyDefinition("due", DataType.DATE),
        PropertyDefinition("at", DataType.DATETIME),
        PropertyDefinition("kind", DataType.ENUM, enumValues = listOf("a", "b")),
        PropertyDefinition("labels", DataType.LIST, DataType.TEXT),
        PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
        PropertyDefinition("summary", DataType.TEXT, calculated = true),
    ), emptyList())

    private val snapshots = { typeId: String -> listOf(identity, note).firstOrNull { it.typeId == typeId } }

    private fun literal(type: String, value: String) = """{"op":"literal","type":"$type","value":$value}"""

    private fun attr(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""

    private val noteType = literal("TEXT", "\"note\"")
    private val objectId = """{"op":"attr","source":"resource","name":"${'$'}id"}"""

    private fun command(commandType: String, fields: String, schemaRefs: String = "\"identity\",\"note\"") =
        """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":[$schemaRefs],"rules":[],
        "processes":[{"id":"notiz","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
        "steps":[{"stepId":"apply","type":"APPLY_COMMAND","commandType":"$commandType","fields":{$fields}}]}]}"""
            .toByteArray()

    private fun read(file: ByteArray): RulePackage = RulePackageReader.read(file, declarations).content

    private fun formError(file: ByteArray): PackageFormatException =
        assertThrows<PackageFormatException> { RulePackageReader.read(file, declarations) }

    private fun checkError(file: ByteArray): BlfException =
        assertThrows<BlfException> { RuleChecker.check(read(file), snapshots, declarations) }

    /**
     * @spec SPEC-401 Nr. 1 e)
     * @spec SPEC-460 Nr. 4 und 5
     */
    @Test
    fun `Objektbefehle pruefen Datum Zeitpunkt und registrierte ENUM Konstante`() {
        fun fields(kind: String) = """"typeId":$noteType,"objectId":$objectId,
            "properties":{"due":${literal("DATE", "\"2026-02-28\"")},
            "at":${literal("DATETIME", "\"2026-02-28T01:02:03.000001Z\"")},
            "kind":${literal("ENUM", "\"$kind\"")}}"""
        RuleChecker.check(read(command(UPDATE, fields("a"))), snapshots, declarations)
        val failure = checkError(command(UPDATE, fields("foreign")))
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code)
        assertTrue(failure.message.orEmpty().contains("properties.kind"))
    }

    /** @spec SPEC-401 Nr. 1 e) */
    @Test
    fun `ohne properties oder mit leerem properties weist das Lesen beide Befehle ab`() {
        val missing = listOf(
            command(CREATE, """"typeId":$noteType"""),
            command(UPDATE, """"typeId":$noteType,"objectId":$objectId"""),
        )
        for (file in missing) {
            val failure = formError(file)
            assertEquals("$.processes[0].steps[0].fields.properties", failure.path)
            assertTrue(failure.processDefinition)
        }
        val empty = listOf(
            command(CREATE, """"typeId":$noteType,"properties":{}"""),
            command(UPDATE, """"typeId":$noteType,"objectId":$objectId,"properties":{}"""),
        )
        for (file in empty) {
            val failure = formError(file)
            assertEquals("$.processes[0].steps[0].fields.properties", failure.path)
            assertTrue(failure.processDefinition)
            assertTrue(failure.message.orEmpty().contains("nennt kein Attribut"))
        }
    }

    /** @spec SPEC-462 Nr. 4 */
    @Test
    fun `properties an einem anderen Befehl weist das Lesen ab`() {
        val file = command("CREATE_RELATION",
            """"relationTypeId":${literal("TEXT", "\"r\"")},"properties":{"title":${literal("TEXT", "\"a\"")}}""")
        val failure = formError(file)
        assertEquals("$.processes[0].steps[0].fields.properties", failure.path)
        assertTrue(failure.processDefinition)
    }

    /**
     * Gelesen steht je Attribut ein Feld `properties.<attributeId>`; `typeId` und `objectId` bleiben eigene Felder.
     *
     * @spec SPEC-401 Nr. 1 e) (4)
     */
    @Test
    fun `das Lesen fuehrt je Attribut ein Feld properties mit Attributkennung`() {
        val file = command(UPDATE, """"typeId":$noteType,"objectId":$objectId,
            "properties":{"title":${attr("given_name")},"count":${attr("level")}}""")
        val step = read(file).processes.single().steps.single() as Step.ApplyCommand
        assertEquals(setOf("typeId", "objectId", "properties.title", "properties.count"), step.fields.keys)
        assertEquals(Expr.Attr("given_name", emptyList()), step.fields["properties.title"])
    }

    /**
     * Zulässig: `INTEGER` an `DECIMAL`, jeder auswertbare Typ an seinem Attribut, ein pseudonymisiertes Attribut, bei
     * beiden Befehlen.
     *
     * @spec SPEC-401 Nr. 1 e)
     * @spec SPEC-401 Nr. 1 e) (2)
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `passende Typen, INTEGER an DECIMAL und ein pseudonymisiertes Attribut nimmt die Pruefung an`() {
        val properties = """"properties":{"title":${attr("given_name")},"count":${attr("level")},
            "amount":${attr("level")},"done":${attr("active")},"owner":$objectId,"labels":${attr("tags")},
            "secret":${literal("TEXT", "\"geheim\"")}}"""
        for (file in listOf(
            command(CREATE, """"typeId":$noteType,$properties"""),
            command(UPDATE, """"typeId":$noteType,"objectId":$objectId,$properties"""),
            command(CREATE, """"typeId":$noteType,"properties":{"amount":${attr("rate")}}"""),
            command(CREATE, """"typeId":$noteType,"properties":{"amount":${literal("DECIMAL", "\"2.50\"")}}"""),
        )) {
            assertEquals(emptyList<Any>(), RuleChecker.check(read(file), snapshots, declarations))
        }
    }

    /**
     * Ein Attribut, das `typeId` nicht hat, ein berechnetes und eines mit unpassendem Typ sind
     * `PROCESS_DEFINITION_INVALID`; die Meldung nennt das Feld.
     *
     * @spec SPEC-401 Nr. 1 a)
     * @spec SPEC-401 Nr. 1 e)
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `unbekanntes, berechnetes und unpassend getyptes Attribut weist die Pruefung ab`() {
        val cases = mapOf(
            """"given_name":${attr("given_name")}""" to "properties.given_name: kein Attribut des Typs note",
            """"summary":${attr("given_name")}""" to "properties.summary: berechnetes Attribut",
            """"count":${attr("given_name")}""" to "properties.count: Typ passt nicht zum Attribut",
            """"count":${attr("rate")}""" to "properties.count: Typ passt nicht zum Attribut",
            """"labels":${attr("given_name")}""" to "properties.labels: Typ passt nicht zum Attribut",
            """"owner":${attr("given_name")}""" to "properties.owner: Typ passt nicht zum Attribut",
        )
        for ((property, reason) in cases) {
            for (file in listOf(
                command(CREATE, """"typeId":$noteType,"properties":{$property}"""),
                command(UPDATE, """"typeId":$noteType,"objectId":$objectId,"properties":{$property}"""),
            )) {
                val failure = checkError(file)
                assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code)
                assertTrue(failure.message.orEmpty().endsWith("steps[0].fields.$reason"), failure.message)
            }
        }
    }

    /**
     * `typeId` ist ein Literal `TEXT` eines Typs aus `schemaRefs`; ein nicht registrierter Typ dort weist das Paket ab.
     *
     * @spec SPEC-462 Nr. 4
     * @spec SPEC-401 Nr. 1 e)
     * @spec SPEC-463 Nr. 1 b)
     */
    @Test
    fun `typeId ausserhalb von Literal, Register und schemaRefs weist die Pruefung ab`() {
        val title = """"properties":{"title":${literal("TEXT", "\"a\"")}}"""
        val cases = listOf(
            command(CREATE, """"typeId":${attr("given_name")},$title""") to "kein Literal TEXT",
            command(CREATE, """"typeId":${literal("TEXT", "\"unbekannt\"")},$title""") to "fehlt in schemaRefs",
            command(CREATE, """"typeId":$noteType,$title""", "\"identity\"") to "fehlt in schemaRefs",
        )
        for ((file, reason) in cases) {
            val failure = checkError(file)
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code)
            assertTrue(failure.message.orEmpty().endsWith("steps[0].fields.typeId: $reason"), failure.message)
        }
        val unregistered = command(CREATE, """"typeId":${literal("TEXT", "\"unbekannt\"")},$title""",
            "\"identity\",\"note\",\"unbekannt\"")
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, checkError(unregistered).code)
    }

    private companion object {
        const val CREATE = "CREATE_OBJECT"
        const val UPDATE = "UPDATE_OBJECT"
    }
}
