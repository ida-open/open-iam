package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die geschlossene neutrale CREATE-Formbeziehung wird ohne Datenbankwirkung geprüft. */
class CreateOnlyProcessSchemaTest {
    private val source = mapOf("sample" to SchemaTable(
        columns = mapOf(
            "id" to SchemaColumn(SchemaColumnType.TEXT, required = true, maxLength = 64),
            "label" to SchemaColumn(SchemaColumnType.TEXT),
        ),
        primaryKey = listOf("id"),
        indices = listOf(SchemaIndex("sample_label", listOf("label"), unique = false)),
    ))
    private val ddl = """
        CREATE TABLE "sample" (
            "id" VARCHAR(64) NOT NULL,
            "label" TEXT,
            PRIMARY KEY ("id")
        );
        CREATE INDEX "sample_label" ON "sample" ("label");
    """.trimIndent()

    /** @spec SPEC-282 Nr. 4 Vollständige CREATE-Form aus der neutralen erwarteten Tabellenstruktur. */
    @Test
    fun `neutrale CREATE Form entspricht genau den erwarteten Spalten und Schluesseln`() {
        assertEquals(ddl, CreateOnlyProcessSchema.checked(ddl, source).ddl())
    }

    /** @spec SPEC-282 Nr. 4 Abweichende neutrale Form erzeugt keinen geprüften Schemawert. */
    @Test
    fun `neutrale Abweichungen der Tabelle und Indexstruktur sind keine Schemaergaenzung`() {
        val different = listOf(
            ddl.replace("VARCHAR(64)", "VARCHAR(32)"),
            ddl.replace(" NOT NULL", ""),
            ddl.replace("PRIMARY KEY (\"id\")", "PRIMARY KEY (\"label\")"),
            ddl.replace("\"sample_label\"", "\"other_label\""),
            ddl.replace("(\"label\");", "(\"id\");"),
            ddl.substringBefore("CREATE INDEX"),
            ddl + "\nCREATE TABLE \"other_sample\" (\"id\" TEXT, PRIMARY KEY (\"id\"));",
            ddl + "\n;",
        )
        different.forEach { value -> assertThrows<IllegalArgumentException> { CreateOnlyProcessSchema.checked(value, source) } }
    }
}
