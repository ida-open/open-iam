package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SizeDefinition
import java.net.URLClassLoader
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Die Ableitung der Schemadatei: kanonische Ausgabe und Prüfung der Ressourcen. */
class PostgresSchemaTest {
    @TempDir
    lateinit var root: Path

    /**
     * @spec SPEC-256 Nr. 6 und Nr. 10 b)
     * @spec SPEC-259 · SHA-256 mit Präfix und Hexform über die vollständigen Dateibytes
     */
    @Test
    fun `Kanonisierung ignoriert die Eingabereihenfolge und ein reines Umordnen einer Werteliste`() {
        resource("module", module)
        val snapshot = snapshot(listOf("LOCKED", "ACTIVE"))
        val first = derive(listOf(snapshot, destination), "module")
        val secondSnapshot = snapshot(listOf("ACTIVE", "LOCKED")).let {
            it.copy(propertyDefinitions = it.propertyDefinitions.reversed())
        }
        val second = derive(listOf(destination, secondSnapshot), "module")
        val bytes = first.toByteArray()
        assertArrayEquals(bytes, second.toByteArray())
        assertEquals(first.persistenceSchemaDigest, second.persistenceSchemaDigest)
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        assertEquals("sha256:${HexFormat.of().formatHex(digest)}", first.persistenceSchemaDigest)
        bytes.fill(0)
        assertArrayEquals(second.toByteArray(), first.toByteArray())
    }

    /** @spec SPEC-256 Nr. 1 a) · eine Wahl ohne Tabelle ist ein Programmfehler */
    @Test
    fun `Eine Schemaergänzung braucht mindestens eine Tabelle`() {
        assertThrows(IllegalArgumentException::class.java) {
            PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(), emptySet())
        }
    }

    /** @spec SPEC-256 Nr. 1 a) · unbekannte Tabelle des Grundschemas und Grundtabelle in einer Modulressource */
    @Test
    fun `Eine Schemaergänzung weist unbekannte Tabellen und eine Grundtabelle im Modul ab`() {
        resource("module", module)
        resource("collision", module.replace("iam_test_record", "blf_outbox"))
        URLClassLoader(arrayOf(root.toUri().toURL()), null).use { loader ->
            for ((modules, base) in listOf(
                listOf("module") to setOf("blf_outbox", "blf_unbekannt"),
                listOf("collision") to emptySet(),
                listOf("collision") to setOf("blf_tenant"),
            )) {
                assertThrows(IllegalArgumentException::class.java, {
                    PostgresSchema.deriveExtension(loader, modules, base)
                }, "$modules $base")
            }
        }
    }

    /**
     * Jede Grundtabelle, gewählt mit den Tabellen, auf die sie verweist, und die Modultabelle gleichen in der Ergänzung
     * Zeichen für Zeichen ihrem Eintrag der vollen Datei, mit Spalten und Constraints.
     *
     * @spec SPEC-256 Nr. 1 a) · jede Tabelle der Ergänzung gleicht der Tabelle der vollen Datei
     */
    @Test
    fun `Jede Tabelle einer Schemaergänzung gleicht der Tabelle der vollen Datei`() {
        resource("module", module)
        val full = tableTexts(derive(emptyList(), "module"))
        val moduleTables = setOf("iam_test_record")
        assertTrue(full.keys.containsAll(moduleTables + "blf_outbox"))
        URLClassLoader(arrayOf(root.toUri().toURL()), null).use { loader ->
            for (name in full.keys - moduleTables) {
                val chosen = full.keys.filterTo(mutableSetOf(name)) { "table: $it }" in full.getValue(name) }
                val extension = tableTexts(PostgresSchema.deriveExtension(loader, listOf("module"), chosen))
                assertEquals(full.filterKeys { it in chosen + moduleTables }, extension)
            }
        }
    }

    /** Der Text je Tabelle der Schemadatei, vom Namen bis vor den nächsten. */
    private fun tableTexts(file: PostgresSchemaFile): Map<String, String> =
        file.toByteArray().decodeToString().substringAfter("\ntables:\n").split(Regex("(?m)^(?= {2}\\w+:$)"))
            .filter(String::isNotBlank).associateBy { it.trimStart().substringBefore(":") }

    /**
     * Der Check `ck_blf_installation_audit_singleton` gehört zum Grundschema des Adapters; die Spezifikation nennt ihn
     * nicht.
     *
     * @spec SPEC-256 Nr. 2 bis Nr. 4, Nr. 9 und Nr. 10
     * @spec SPEC-470 Nr. 2
     * @spec SPEC-254
     */
    @Test
    fun `Schema enthält physische Typen und mandantengebundene Schlüssel`() {
        resource("module", module)
        val text = derive(listOf(snapshot(listOf("LOCKED", "ACTIVE")), destination), "module")
            .toByteArray().decodeToString()
        for (line in listOf(
            "a_code: { required: true, type: json }",
            "a_amount: { precision: 12, scale: 4, type: decimal }",
            "a_secret: { type: text }",
            "a_computed: { type: json }",
            "undetermined_attributes: { type: json }",
            "a_time: { timezone: true, type: datetime }",
            "a_day: { type: date }",
            "a_values: { type: json }",
            "a_flag: { type: boolean }",
            "a_x_score: { type: biginteger }",
            "expression: \"a_state IN ('ACTIVE', 'LOCKED')\", name: ck_a_state",
            "columns: [tenant_id, source_id]",
            "references: { columns: [tenant_id, id], on_delete: restrict, table: obj_target }",
            "primary_key: [tenant_id, id, key_id]",
            "primary_key: [tenant_id, id, version]",
            "expression: \"singleton = TRUE\", name: ck_blf_installation_audit_singleton",
            "  iam_test_record:",
        )) assertTrue(text.contains(line), line)
        assertTrue(text.contains("schema_format: \"1.1\""))
        assertTrue(text.contains("type: equality, unique: true"))
        assertTrue(text.endsWith("version: \"1.0.0\"\n"))
    }

    /** @spec SPEC-263 · Objektspalten beider Modi als Text ohne Längengrenze, Formspalte als Text der Länge 128 */
    @Test
    fun `Pseudonymisierte Objektattribute und Formtabellen haben getrennte Spaltendefinitionen`() {
        val original = snapshot(listOf("LOCKED", "ACTIVE"))
        val token = PropertyDefinition(
            "token", DataType.TEXT, size = SizeDefinition(null, 24), pseudonymization = Pseudonymization.TOKENIZED,
        )
        val withToken = original.copy(propertyDefinitions = original.propertyDefinitions + token)
        val schema = derive(listOf(withToken, destination)).toByteArray().decodeToString()
        val objectColumns = schema.substringAfter("\n  obj_test:\n    columns:\n", "")
            .lineSequence()
            .takeWhile { it.startsWith("      ") }
            .toSet()

        assertTrue("      a_secret: { type: text }" in objectColumns)
        assertTrue("      a_token: { type: text }" in objectColumns)

        val expectedFormColumn =
            "\n  pfm_bb082f6f37798bb2:\n    columns:\n      form: { max_length: 128, required: true, type: text }\n"
        assertTrue(expectedFormColumn in schema)
    }

    /**
     * Je `DETERMINISTIC`-Attribut, mit und ohne `@Unique`, eine Formtabelle der Werte mit den Hexziffern seiner
     * Formtabelle; ein Attribut mit `TOKENIZED` und ein gewöhnliches erhalten keine.
     *
     * @spec SPEC-256 Nr. 9 e) · Spalten, Primär- und Fremdschlüssel und der Index ohne `unique` auf den Schlüssel
     * @spec SPEC-256 Nr. 5 · Präfix `pfv_`
     * @spec SPEC-256 Nr. 11 a) · mandantengebunden
     */
    @Test
    fun `Jedes stabil pseudonymisierte Attribut erhält eine Formtabelle der Werte`() {
        val attributes = listOf(
            PropertyDefinition("mail", DataType.TEXT, unique = true, pseudonymization = Pseudonymization.DETERMINISTIC),
            PropertyDefinition("phone", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
            PropertyDefinition("token", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
            PropertyDefinition("name", DataType.TEXT, unique = true),
        )
        val tables = SnapshotSchemaTables.derive(listOf(SchemaSnapshot("carrier", "1", attributes, emptyList())))
        SchemaTableValidation.validate(tables)
        fun digits(text: String) = HexFormat.of().formatHex(
            MessageDigest.getInstance("SHA-256").digest(text.toByteArray()),
        ).take(16)
        val names = listOf("mail", "phone").map { digits("carrier.$it") }
        assertEquals(names.map { "pfv_$it" }.toSet(), tables.keys.filter { it.startsWith("pfv_") }.toSet())
        assertEquals(names.map { "pfm_$it" }.toSet(), tables.keys.filter { it.startsWith("pfm_") }.toSet())
        val text = SchemaColumn(SchemaColumnType.TEXT, required = true, maxLength = 128)
        val key = SchemaColumn(SchemaColumnType.TEXT, required = true, maxLength = 64)
        for (table in names.map { "pfv_$it" }) {
            assertEquals(
                SchemaTable(
                    columns = mapOf(
                        "tenant_id" to key, "id" to SchemaColumn(SchemaColumnType.UUID, required = true),
                        "value_form" to text, "key_id" to key, "form" to text,
                    ),
                    primaryKey = listOf("tenant_id", "id", "value_form", "key_id"),
                    indices = listOf(SchemaIndex(
                        "ix_${digits("$table.key_id")}", listOf("tenant_id", "key_id"), unique = false, equality = false,
                    )),
                    constraints = listOf(SchemaConstraint.ForeignKey(
                        "fk_${table}_id", listOf("tenant_id", "id"), "obj_carrier", listOf("tenant_id", "id"),
                    )),
                ),
                tables.getValue(table),
            )
        }
    }

    @Test
    fun `Outbox-Bereichsregeln bleiben in Vollschema und Schemaergänzung erhalten`() {
        val full = derive(emptyList())
        val extension = PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(), setOf("blf_outbox"))
        for (file in listOf(full, extension)) {
            val text = file.toByteArray().decodeToString()
            for (timestamp in listOf("handled_at", "occurred_at", "sent_at")) {
                val column = "${timestamp}_submicro"
                val check = """{ expression: "$column BETWEEN 0 AND 999", name: ck_blf_outbox_$column, type: check }"""
                assertTrue(text.contains(check), check)
            }
        }
    }

    /**
     * Dass die Abweisung eine `IllegalArgumentException` ist und keine Datei entsteht, gilt so im Code.
     *
     * @spec SPEC-470 Nr. 1 bis Nr. 3
     * @spec SPEC-256 Nr. 11
     * @spec SPEC-446 Nr. 2
     */
    @Test
    fun `ungültige Ressourcen und Kollisionen liefern keine Datei`() {
        val variants = listOf(
            "falsche Version" to module.replace("'1.0'", "'2.0'"),
            "unbekannter Schlüssel" to "$module\nunknown: true",
            "doppelter Schlüssel" to "$module\nname: open-iam",
            "Dokumentmarke" to "---\n$module",
            "Anker" to module.replace("open-iam", "&name open-iam"),
            "Tag" to module.replace("open-iam", "!!str open-iam"),
            "Mandant fehlt im Schlüssel" to module.replace("[tenant_id, id]", "[id]"),
            "Installation mit tenant_id" to module.replace("iam_test_record", "blf_installation_test"),
            "Tabelle kollidiert" to module.replace("iam_test_record", "blf_command"),
            "Typentabelle aus Modulressource" to module.replace("iam_test_record", "obj_manual"),
            "leere Indexliste" to module.replace("    primary_key", "    indices: []\n    primary_key"),
            "leere Constraintliste" to module.replace("    primary_key", "    constraints: []\n    primary_key"),
        )
        for ((label, input) in variants) {
            resource("invalid", input)
            assertThrows(IllegalArgumentException::class.java, { derive(emptyList(), "invalid") }, label)
        }
        assertThrows(IllegalArgumentException::class.java) { derive(emptyList(), "missing") }
    }

    @Test
    fun `Schemaableitung weist fehlerhafte Primär- und Fremdschlüssel der Modulressource gezielt ab`() {
        resource("keys", linkedTables())
        val valid = derive(emptyList(), "keys").toByteArray().decodeToString()
        val parentReference = "{ columns: [tenant_id, parent_id, parent_key_part], name: fk_iam_test_child_parent, " +
            "references: { columns: [tenant_id, id, key_part], on_delete: restrict, table: iam_test_parent }, " +
            "type: foreign_key }"
        assertTrue(parentReference in valid)

        val invalid = listOf(
            linkedTables(parentId = "{ type: uuid }") to "Ungültiger Primärschlüssel in iam_test_parent",
            linkedTables(targetColumns = "tenant_id, key_part, id") to
                "iam_test_child.fk_iam_test_child_parent muss auf den Primärschlüssel von iam_test_parent verweisen",
            linkedTables(sourceColumns = "tenant_id, absent_id, parent_key_part") to
                "Ungültige Spalten in iam_test_child.fk_iam_test_child_parent",
        )
        for ((content, expectedMessage) in invalid) {
            resource("keys", content)
            val failure = assertThrows(IllegalArgumentException::class.java) { derive(emptyList(), "keys") }
            assertEquals(expectedMessage, failure.message)
        }
    }

    /**
     * @spec SPEC-256 Nr. 11 · führende Mandantenspalte im Index
     * @spec SPEC-470 Nr. 6 · gewöhnlicher Index mit geordneter Spaltenliste
     */
    @Test
    fun `Gewöhnlicher Index verlangt die Mandantenspalte an erster Stelle`() {
        resource("index", indexedModule("tenant_id, id"))
        val valid = derive(emptyList(), "index").toByteArray().decodeToString()
        assertTrue("      - { columns: [tenant_id, id], name: ix_iam_test_record_probe }" in valid)

        resource("index", indexedModule("id, tenant_id"))
        val failure = assertThrows(IllegalArgumentException::class.java) { derive(emptyList(), "index") }

        assertEquals("Ein Index von iam_test_record beginnt ohne tenant_id", failure.message)
    }

    /**
     * @spec SPEC-470 Nr. 6 a), Nr. 8 und Nr. 9 · gewöhnlicher Index im Quellenprofil und Gleichheitsindex erst in 1.1
     */
    @Test
    fun `Quellenprofil weist einen Gleichheitsindex trotz gültiger Spalten ab`() {
        val columns = "tenant_id, payload"
        resource("indexformat", indexedModule(columns))
        val valid = derive(emptyList(), "indexformat").toByteArray().decodeToString()
        assertTrue("schema_format: \"1.0\"" in valid)
        assertTrue("      - { columns: [tenant_id, payload], name: ix_iam_test_record_probe }" in valid)

        assertInvalidResource(
            "indexformat", indexedModule(columns, equality = true),
            "Indexart ist unbekannt oder in diesem Schemaformat unzulässig",
        )
    }

    /** @spec SPEC-470 Nr. 5 und Nr. 9 · unbekannte Constraint-Art in einer Modulressource */
    @Test
    fun `Constraint der Modulressource weist eine unbekannte Art am Namen aus`() {
        val unknown = linkedTables().replace("type: foreign_key", "type: probe")

        assertInvalidResource("constraintart", unknown, "fk_iam_test_child_parent.type ist unbekannt")
    }

    /** @spec SPEC-256 Nr. 11 b) · lokale Mandantenspalte gehört an die erste Position des Fremdschlüssels */
    @Test
    fun `Fremdschlüssel zur Mandantentabelle verlangt die führende lokale Mandantenspalte`() {
        resource("foreign-key", linkedTables(sourceColumns = "parent_id, tenant_id, parent_key_part"))

        val failure = assertThrows(IllegalArgumentException::class.java) { derive(emptyList(), "foreign-key") }

        assertEquals("Mandantengrenze fehlt in iam_test_child.fk_iam_test_child_parent", failure.message)
    }

    /** @spec SPEC-470 Nr. 6 a) · Gleichheitsindex über TEXT und JSON in dieser Reihenfolge */
    @Test
    fun `Typisierter Gleichheitsindex verlangt Text vor JSON`() {
        val tables = derivedTables()
        val name = "obj_test"
        val table = tables.getValue(name)
        val index = table.indices.single { it.equality }
        assertEquals(listOf("tenant_id", "a_code"), index.columns)
        SchemaTableValidation.validate(tables)

        val textCode = table.columns.getValue("a_code").copy(type = SchemaColumnType.TEXT)
        val wrongType = table.copy(columns = table.columns + ("a_code" to textCode))
        val typeFailure = assertThrows(IllegalArgumentException::class.java) {
            SchemaTableValidation.validate(tables + (name to wrongType))
        }
        assertEquals("Ungültige Spalten der Gleichheitsregel $name.${index.name}", typeFailure.message)

        val installation = "blf_installation_index_probe"
        val installedIndex = index.copy(columns = listOf("scope_id", "a_code"))
        val installedTable = SchemaTable(
            columns = mapOf(
                "id" to table.columns.getValue("id"),
                "scope_id" to table.columns.getValue("tenant_id"),
                "a_code" to table.columns.getValue("a_code"),
            ),
            primaryKey = listOf("id"),
            indices = listOf(installedIndex),
        )
        SchemaTableValidation.validate(mapOf(installation to installedTable))

        val reversedIndex = installedIndex.copy(columns = installedIndex.columns.reversed())
        val reversed = installedTable.copy(indices = listOf(reversedIndex))
        val orderFailure = assertThrows(IllegalArgumentException::class.java) {
            SchemaTableValidation.validate(mapOf(installation to reversed))
        }
        assertEquals("Ungültige Spalten der Gleichheitsregel $installation.${index.name}", orderFailure.message)
    }

    /** @spec SPEC-470 Nr. 9 · Spalte und Typ des erzeugten ENUM-CHECKs vor der Ausgabe */
    @Test
    fun `Erzeugter ENUM CHECK verlangt die zugehörige Textspalte`() {
        val tables = derivedTables()
        val name = "obj_test"
        val table = tables.getValue(name)
        assertTrue(table.constraints.any { it is SchemaConstraint.EnumValues && it.column == "a_state" })
        SchemaTableValidation.validate(tables)

        val integerState = table.columns.getValue("a_state").copy(type = SchemaColumnType.BIGINTEGER)
        val wrongType = table.columns + ("a_state" to integerState)
        for (columns in listOf(wrongType, table.columns - "a_state")) {
            val changed = table.copy(columns = columns)
            val failure = assertThrows(IllegalArgumentException::class.java) {
                SchemaTableValidation.validate(tables + (name to changed))
            }

            assertEquals("obj_test.ck_a_state: Unpassende oder fehlende CHECK-Spalte a_state", failure.message)
        }
    }

    /** @spec SPEC-446 Nr. 2 */
    @Test
    fun `SQL-CHECK in einer Ressource scheitert an allen Moduleinstiegen`() {
        val expression = module.replace(
            "iam_test_record", "blf_installation_test_check",
        ).replace("[tenant_id, id]", "[id]").lineSequence().filterNot {
            it.trimStart().startsWith("tenant_id:")
        }.joinToString("\n").replace(
            "    primary_key",
            "    constraints:\n      - { expression: \"id IS NOT NULL\", name: ck_probe, type: check }\n    primary_key",
        )
        resource("sql-check", expression)
        URLClassLoader(arrayOf(root.toUri().toURL()), null).use { loader ->
            val calls = listOf(
                { PostgresSchema.derive(emptyList(), loader, listOf("sql-check")) },
                { PostgresSchema.deriveExtension(loader, listOf("sql-check"), emptySet()) },
                { PostgresRecordStore(loader, listOf("sql-check")) },
            )
            for (call in calls) {
                val failure = assertThrows(IllegalArgumentException::class.java) { call() }
                val message = failure.message.orEmpty()
                assertTrue(message.contains("sql-check.yaml"))
                assertTrue(message.contains("blf_installation_test_check.ck_probe"))
                assertTrue(message.contains("SQL-CHECK"))
            }
        }
    }

    /**
     * Die Abweisung bei der Ableitung gilt so im Code; die Spezifikation nennt die Form der Namen und die Abweisung bei
     * der Registrierung.
     *
     * @spec SPEC-253 Nr. 2
     */
    @Test
    fun `ENUM-Namen bleiben Werte aus dem registrierten Typ`() {
        val invalid = snapshot(listOf("ACTIVE", "O'CLOCK"))
        assertThrows(IllegalArgumentException::class.java) { derive(listOf(invalid, destination)) }
    }

    /** @spec SPEC-446 Nr. 2 */
    @Test
    fun `Modulressource kann die Audit-Tabelle des Grundschemas nicht beanspruchen`() {
        val collision = module.replace("iam_test_record", "blf_installation_audit_event")
            .replace("[tenant_id, id]", "[id]")
            .lineSequence().filterNot { it.trimStart().startsWith("tenant_id:") }.joinToString("\n")
        resource("collision", collision)
        URLClassLoader(arrayOf(root.toUri().toURL()), null).use { loader ->
            val failure = assertThrows(IllegalArgumentException::class.java) {
                PostgresRecordStore(loader, listOf("collision"))
            }
            assertTrue(failure.message.orEmpty().contains("Grundschema"))
        }
    }

    private fun indexedModule(columns: String, equality: Boolean = false): String {
        val type = if (equality) ", type: equality" else ""
        return "$module\n" +
            "      payload: { type: json }\n" +
            "    indices:\n" +
            "      - { name: ix_iam_test_record_probe, columns: [$columns]$type }"
    }

    /**
     * Die Mandantentabelle führt allein `tenant_id` als Primärschlüssel, als Pflichttext bis 64 Zeichen.
     *
     * @spec SPEC-256 Nr. 11 a) · `blf_tenant` trägt `tenant_id` (Pflichttext bis 64) als Primärschlüssel
     */
    @Test
    fun `Mandantentabelle verlangt tenant_id als einzigen Primärschlüssel`() {
        val tenantId = SchemaColumn(SchemaColumnType.TEXT, required = true, maxLength = 64)
        val valid = SchemaTable(
            mapOf("tenant_id" to tenantId, "state" to SchemaColumn(SchemaColumnType.TEXT, required = true)),
            listOf("tenant_id"),
        )
        SchemaTableValidation.validate(mapOf("blf_tenant" to valid))

        val invalid = listOf(
            valid.copy(primaryKey = listOf("tenant_id", "state")),
            valid.copy(columns = valid.columns + ("tenant_id" to tenantId.copy(maxLength = 32))),
        )
        for (table in invalid) {
            val failure = assertThrows(IllegalArgumentException::class.java) {
                SchemaTableValidation.validate(mapOf("blf_tenant" to table))
            }
            assertEquals("blf_tenant braucht tenant_id als Primärschlüssel", failure.message)
        }
    }

    /**
     * Zwei Attribute, deren Spaltennamen zusammenfallen, ergeben keine Tabelle.
     *
     * @spec SPEC-470 Nr. 3 b) · Spaltennamen sind je Tabelle eindeutig
     */
    @Test
    fun `Attribute mit demselben Spaltennamen werden abgewiesen`() {
        val colliding = SchemaSnapshot(
            "test", "sha256:test",
            listOf(PropertyDefinition("Code", DataType.TEXT), PropertyDefinition("code", DataType.TEXT)),
            emptyList(),
        )

        val failure = assertThrows(IllegalArgumentException::class.java) {
            SnapshotSchemaTables.derive(listOf(colliding))
        }
        assertEquals("Schema enthält mehrere Spalten mit dem Namen obj_test.a_code", failure.message)
    }

    private fun assertInvalidResource(artifact: String, input: String, expectedCause: String) {
        resource(artifact, input)
        val failure = assertThrows(IllegalArgumentException::class.java) { derive(emptyList(), artifact) }

        assertTrue("/$artifact.yaml:" in failure.message.orEmpty())
        assertEquals(expectedCause, failure.cause?.message)
    }

    private fun derivedTables(): Map<String, SchemaTable> =
        SnapshotSchemaTables.derive(listOf(snapshot(listOf("ACTIVE", "LOCKED")), destination))

    private fun resource(artifact: String, input: String) {
        val path = root.resolve("META-INF/open-iam/schema/$artifact.yaml")
        Files.createDirectories(path.parent)
        Files.writeString(path, input)
    }

    private fun derive(snapshots: List<SchemaSnapshot>, vararg modules: String): PostgresSchemaFile =
        URLClassLoader(arrayOf(root.toUri().toURL()), null).use {
            PostgresSchema.derive(snapshots, it, modules.toList())
        }

    private fun snapshot(values: List<String>) = SchemaSnapshot(
        "test", "sha256:test",
        listOf(
            PropertyDefinition("code", DataType.TEXT, required = true, size = SizeDefinition(null, 24), unique = true),
            PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(12, 4)),
            PropertyDefinition("secret", DataType.TEXT, size = SizeDefinition(null, 24),
                pseudonymization = Pseudonymization.DETERMINISTIC),
            PropertyDefinition("computed", DataType.TEXT, calculated = true),
            PropertyDefinition("time", DataType.DATETIME),
            PropertyDefinition("day", DataType.DATE),
            PropertyDefinition("values", DataType.LIST, elementType = DataType.INTEGER),
            PropertyDefinition("flag", DataType.BOOLEAN),
            PropertyDefinition("x_score", DataType.INTEGER, indexed = true),
            PropertyDefinition("state", DataType.ENUM, enumValues = values),
        ),
        listOf(RelationDefinition("test_target", "target", 0, 1)),
    )

    private val destination = SchemaSnapshot("target", "sha256:target", emptyList(), emptyList())

    private fun linkedTables(
        parentId: String = "{ type: uuid, required: true }",
        targetColumns: String = "tenant_id, id, key_part",
        sourceColumns: String = "tenant_id, parent_id, parent_key_part",
    ) = """
        version: 1.0.0
        schema_format: '1.0'
        name: open-iam
        tables:
          iam_test_parent:
            primary_key: [tenant_id, id, key_part]
            columns:
              id: $parentId
              key_part: { type: uuid, required: true }
              tenant_id: { type: text, required: true, max_length: 64 }
          iam_test_child:
            primary_key: [tenant_id, id]
            columns:
              id: { type: uuid, required: true }
              parent_id: { type: uuid, required: true }
              parent_key_part: { type: uuid, required: true }
              tenant_id: { type: text, required: true, max_length: 64 }
            constraints:
              - name: fk_iam_test_child_parent
                type: foreign_key
                columns: [$sourceColumns]
                references: { columns: [$targetColumns], on_delete: restrict, table: iam_test_parent }
    """.trimIndent()

    private val module = """
        version: 1.0.0
        schema_format: '1.0'
        # Die Eingabe kann Block- und Flussform mischen.
        name: open-iam
        tables:
          iam_test_record:
            primary_key: [tenant_id, id]
            columns:
              id:
                type: uuid
                required: true
              tenant_id: { type: text, required: true, max_length: 64 }
    """.trimIndent()
}
