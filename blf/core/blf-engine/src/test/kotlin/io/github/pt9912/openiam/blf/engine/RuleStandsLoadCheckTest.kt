package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Prüfung beim Laden in `RuleStands` an aktiven und referenzierten Ständen, je mit einem Stand, dessen Digest zur
 * kanonischen Form des Inhalts passt: (O) nicht zugelassene Operation, (U) übrige Prüfung des Inhalts, (F) Form.
 */
internal class RuleStandsLoadCheckTest {
    private val tenant = TenantId("a")
    private val catalog = StubCatalog(emptyList())
    private val loader = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }

    /** Legt [text] als aktiven Stand ab; der Digest ist der seiner kanonischen Form, gespeichert ist [stored]. */
    private fun store(text: String, stored: (String) -> String = { it }): RuleStand {
        val envelope = PackageEnvelope.read(text.toByteArray())
        val stand = RuleStand(envelope.packageId, envelope.version, envelope.digest, 1)
        catalog.active[tenant] = mutableListOf(RuleStandContent(stand, stored(envelope.canonical)))
        return stand
    }

    /** Beide Wege des Ladens: aktiver Stand und referenzierter Stand, mit kaltem Speicher. */
    private fun loads(stand: RuleStand): List<() -> Any?> = listOf(
        { fresh().active(tx, tenant) },
        { fresh().of(tx, tenant, RuleVersion(stand.packageId, stand.version)) },
    )

    private fun fresh() = RuleStands(catalog, ProcessDeclarations(emptyList()))

    /**
     * (O): `result` aus der geschlossenen Menge und eine unbekannte Operation in einer Bedingung werden beim Laden wie
     * ein falscher Digest abgewiesen: `RejectedRulePackageLoad` mit dem Stand und `RULE_PACKAGE_INTEGRITY_FAILED`.
     *
     * @spec SPEC-041 d) nicht zugelassene Operation beim Laden wie falscher digest
     * @spec SPEC-041 i) Stand für das Audit
     * @spec LH-FA-14 Negative · Paket mit nicht zugelassenem Operator wird beim Laden abgelehnt
     */
    @Test
    fun `nicht zugelassene Operation wird beim Laden mit Stand abgewiesen`() {
        for (op in listOf("result", "unbekannt")) {
            val stand = store(rule("""{"op":"$op","args":[]}"""))
            for (load in loads(stand)) {
                val rejected = assertThrows<RejectedRulePackageLoad> { load() }
                assertEquals(
                    ref(stand) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, rejected.rejectedStand to rejected.code, op,
                )
            }
        }
    }

    /**
     * (U): Ein Ereignistyp, den die Deklarationen nicht führen, ist kein Teil der Prüfung beim Laden: Der Stand ist
     * nicht ladbar, `RULE_SNAPSHOT_UNAVAILABLE` ohne Stand.
     *
     * @spec SPEC-041 d) übrige Prüfung des Inhalts ist nicht ladbar ohne Stand
     * @spec SPEC-463 Nr. 5
     */
    @Test
    fun `Ereignistyp ohne Deklaration macht den Stand nicht ladbar`() {
        val stand = store(
            """{"formatVersion":"1","packageId":"p","version":"1","processes":[{"id":"w",
            "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
            "steps":[{"stepId":"s","type":"WAIT_FOR_EVENT","eventType":"Fremd.v1","timeoutSeconds":"5"}]}]}""",
        )
        for (load in loads(stand)) {
            val failure = assertThrows<BlfException> { load() }
            assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
            assertFalse(failure is RejectedRulePackageLoad)
            assertTrue(failure.message!!.contains(".eventType"), failure.message)
        }
    }

    /**
     * (U): Die unzulässige Verwendung eines pseudonymisierten Attributs in einer Regel und in einem Befehlsfeld macht
     * den Stand nicht ladbar: `RULE_SNAPSHOT_UNAVAILABLE` ohne Stand für ein Abweisungsereignis. Die zulässige Form
     * lädt.
     *
     * @spec SPEC-041 d) übrige Prüfung des Inhalts ist nicht ladbar ohne Stand
     * @spec SPEC-463 Nr. 5
     * @spec SPEC-238 Nr. 1 Vergleich mit einem Text-Literal
     */
    @Test
    fun `unzulaessige Verwendung eines pseudonymisierten Attributs macht den Stand nicht ladbar`() {
        val declarations = ProcessDeclarations(listOf(
            CommandDeclaration("NOTE", listOf(FieldDeclaration("flag", AttributeType.BOOLEAN, true)), candidate = true),
        ))
        val secret = """{"op":"attr","source":"resource","name":"secret"}"""
        val literal = """{"op":"eq","args":[$secret,{"op":"literal","type":"TEXT","value":"x"}]}"""
        fun inRule(use: String) = rule(use).replaceFirst("{", """{"schemaRefs":["person"],""")
            .replace("identity", "person")
        fun inProcess(use: String) = """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["person"],
            "processes":[{"id":"w","trigger":{"eventType":"ObjectChanged.v2","typeId":"person"},
            "steps":[{"stepId":"s","type":"APPLY_COMMAND","commandType":"NOTE","fields":{"flag":$use}}]}]}"""
        for (kind in listOf(Pseudonymization.DETERMINISTIC, Pseudonymization.TOKENIZED)) {
            val person = SchemaSnapshot(
                "person", "1",
                listOf(PropertyDefinition("secret", DataType.TEXT, pseudonymization = kind)), emptyList(),
            )
            val typed = StubCatalog(listOf(person))
            fun load(text: String): List<() -> Any?> {
                val stand = store(text)
                typed.active[tenant] = catalog.active.getValue(tenant)
                return listOf(
                    { RuleStands(typed, declarations).active(tx, tenant) },
                    { RuleStands(typed, declarations).of(tx, tenant, RuleVersion(stand.packageId, stand.version)) },
                )
            }
            for (text in listOf(inRule(literal), inProcess(literal))) for (load in load(text)) {
                val failure = assertThrows<BlfException> { load() }
                assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
                assertFalse(failure is RejectedRulePackageLoad)
                assertTrue(failure.message!!.contains("args[0]: unzulässige Verwendung"), failure.message)
            }
            val same = """{"op":"eq","args":[$secret,$secret]}"""
            for (text in listOf(inRule(same), inProcess(same))) load(text).forEach { it() }
        }
    }

    /**
     * (F): Ein gespeicherter Text außer kanonischer Form wird beim Laden wie ein falscher Digest abgewiesen, obwohl
     * seine kanonische Form den Digest des Stands hat. Derselbe Inhalt in kanonischer Form lädt.
     *
     * @spec SPEC-041 d) kanonische Form gehört zur Prüfung beim Laden
     * @spec LH-FA-14 Negative · nach Freigabe manipulierter Stand wird beim Laden abgelehnt
     */
    @Test
    fun `gespeicherter Text ausser kanonischer Form wird beim Laden mit Stand abgewiesen`() {
        val stand = store("""{"formatVersion":"1","packageId":"p","version":"1"}""") { it.replaceFirst(":", ": ") }
        for (load in loads(stand)) {
            val rejected = assertThrows<RejectedRulePackageLoad> { load() }
            assertEquals(ref(stand) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, rejected.rejectedStand to rejected.code)
        }
        val canonical = store("""{"formatVersion":"1","packageId":"p","version":"1"}""")
        assertEquals(canonical, loader.active(tx, tenant).single().stand, "derselbe Inhalt in kanonischer Form lädt")
    }

    /**
     * N-1: Eine nicht zugelassene Operation entscheidet neben einem anderen Verstoß, gleich welcher zuerst gelesen
     * wird. „davor“: Der Befehl des Schritts fehlt in den Deklarationen, der Leser weist ihn vor dem Feldausdruck mit
     * `unbekannt` ab. „danach“: Die Regel mit `result` steht vor dem Prozess mit dem fehlenden Befehl. Ohne Operation
     * ist derselbe fehlende Befehl nicht ladbar, ebenso ein Literal, dessen Wert die Form einer Operation hat.
     *
     * @spec SPEC-041 d) nicht zugelassene Operation neben anderem Verstoß
     * @spec LH-FA-14 Negative · Paket mit nicht zugelassenem Operator wird beim Laden abgelehnt
     */
    @Test
    fun `nicht zugelassene Operation neben anderem Verstoss wird mit Stand abgewiesen`() {
        val cells = mapOf(
            "davor" to command(field = """{"op":"unbekannt","args":[]}""", rules = ""),
            "Regel hinter falscher Kennung" to command(
                field = """{"op":"literal","type":"TEXT","value":"x"}""",
                rules = """"rules":[{"ruleId":"!","typeId":"identity","when":{"op":"result","stepId":"first"},
                "effect":{"kind":"DECIDE","decision":"D","explanation":"x"}}],""",
            ),
            "danach" to command(
                field = """{"op":"literal","type":"TEXT","value":"x"}""",
                rules = """"rules":[{"ruleId":"r","typeId":"identity","when":{"op":"result","args":[]},
                "effect":{"kind":"DECIDE","decision":"D","explanation":"x"}}],""",
            ),
        )
        for ((cell, text) in cells) {
            val stand = store(text)
            for (load in loads(stand)) {
                val rejected = assertThrows<RejectedRulePackageLoad> { load() }
                assertEquals(
                    ref(stand) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                    rejected.rejectedStand to rejected.code, cell,
                )
            }
        }
        val literal = store(rule("""{"op":"literal","type":"TEXT","value":{"op":"result","args":[]}}"""))
        for (load in loads(literal)) {
            val failure = assertThrows<BlfException> { load() }
            assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code, "Wert eines Literals ist keine Operation")
            assertFalse(failure is RejectedRulePackageLoad)
        }
        val alone = store(command(field = """{"op":"literal","type":"TEXT","value":"x"}""", rules = ""))
        for (load in loads(alone)) {
            val failure = assertThrows<BlfException> { load() }
            assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code, "ohne Operation nicht ladbar")
            assertFalse(failure is RejectedRulePackageLoad)
        }
    }

    /** @spec SPEC-041 d) Ein gültiger Ergebnisbezug im Feld macht den fremden Befehl nicht zum Integritätsfehler. */
    @Test
    fun `result neben einem fremden Befehl ist eine zugelassene Operation`() {
        val file = command("""{"op":"result","stepId":"first"}""",
            """"rules":[{"ruleId":"test","typeId":"identity",
                "effect":{"kind":"DECIDE","decision":"D","explanation":"ok"}}],""")
            .replace(""""steps":[""", """"steps":[{"stepId":"first","type":"EVALUATE_RULE","ruleId":"test"},""")
        for (load in loads(store(file))) {
            val failure = assertThrows<BlfException> { load() }
            assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
            assertFalse(failure is RejectedRulePackageLoad)
            assertTrue(failure.message.orEmpty().contains(".commandType"), failure.message)
        }
    }

    /** Paket mit einem Prozess, dessen Schritt den nicht deklarierten Befehl `FREMD` mit dem Feld [field] ruft. */
    private fun command(field: String, rules: String) =
        """{"formatVersion":"1","packageId":"p","version":"1",$rules"processes":[{"id":"w",
        "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
        "steps":[{"stepId":"s","type":"APPLY_COMMAND","commandType":"FREMD","fields":{"x":$field}}]}]}"""

    private fun ref(stand: RuleStand) = RejectedStand(stand.packageId, stand.version, stand.digest)

    private fun rule(condition: String) =
        """{"formatVersion":"1","packageId":"p","version":"1","rules":[{"ruleId":"r","typeId":"identity",
        "when":$condition,"effect":{"kind":"DECIDE","decision":"D","explanation":"x"}}]}"""
}
