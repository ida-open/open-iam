package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SizeDefinition
import java.net.URL
import java.nio.file.Files
import java.nio.file.Path
import java.util.Collections
import java.util.Enumeration

/**
 * Quellen der DDL-Fixtures unter `src/integration/fixtures/ddl/` (SPEC-542 Anm. 10 Nr. 8 a)): je Verzeichnisname die
 * Ableitung seines neutralen Schemas mit dem Adapter, allein aus `blf-api` und `blf-model`. Ein weiteres DDL ist ein
 * weiterer Eintrag in [ableitungen] und ein Verzeichnis mit `schema.yaml` und `schema.sql`.
 *
 * Kopplung: `referenzschema` gleicht `Referenzschema.registry` der Referenzanwendung für `RegistryStoreTestTypes` des
 * Quellsatzes `durchstich`; die Typen stehen hier als [registryStoreTypes], die Schemaressourcen der Module in
 * [REFERENZ_MODULE] als Kopie unter `ddl/referenzschema/module/`. Kein Lauf hält beides gegen den Core.
 */
object DdlFixtureQuellen {
    /** Die Module, deren Schemaressource `Referenzschema` bindet, als Artefaktnamen. */
    val REFERENZ_MODULE = listOf(
        "blf-catalog", "blf-process", "blf-security", "open-iam-access", "open-iam-identity", "open-iam-provisioning",
    )

    /** Je DDL-Verzeichnis die Ableitung seines neutralen Schemas. */
    val ableitungen: Map<String, () -> ByteArray> = mapOf(
        "grundschema" to { PostgresSchema.derive(emptyList(), modulKopien(), emptyList()).toByteArray() },
        "referenzschema" to {
            PostgresSchema.derive(registryStoreTypes, modulKopien(), REFERENZ_MODULE).toByteArray()
        },
    )

    /** Snapshot der Typen `contract_object` und `contract_other_object`, wie die Typregistratur sie bildet. */
    val registryStoreTypes: List<SchemaSnapshot> = listOf(
        SchemaSnapshot(
            "contract_object", "",
            listOf(
                PropertyDefinition("active", DataType.BOOLEAN),
                PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(4, 2), indexed = true),
                PropertyDefinition("category", DataType.ENUM, enumValues = listOf("FIXED", "OPEN")),
                PropertyDefinition("code", DataType.TEXT, unique = true),
                PropertyDefinition("count", DataType.INTEGER),
                PropertyDefinition("dueDate", DataType.DATE, indexed = true),
                PropertyDefinition(
                    "email", DataType.TEXT, unique = true, pseudonymization = Pseudonymization.DETERMINISTIC,
                ),
                PropertyDefinition("glyph", DataType.TEXT, size = SizeDefinition(null, 1)),
                PropertyDefinition("labels", DataType.LIST, elementType = DataType.TEXT),
                PropertyDefinition("name", DataType.TEXT, required = true),
                PropertyDefinition("numbers", DataType.LIST, elementType = DataType.INTEGER),
                PropertyDefinition("phone", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
                PropertyDefinition("scheduledAt", DataType.DATETIME, indexed = true),
                PropertyDefinition("summary", DataType.TEXT, calculated = true),
                PropertyDefinition("tag", DataType.UUID),
            ),
            listOf(
                RelationDefinition("contract_relation", "contract_object", 0, null),
                RelationDefinition("contract_relation_single", "contract_object", 0, 1),
            ),
        ),
        SchemaSnapshot("contract_other_object", "", emptyList(), emptyList()),
    )

    /**
     * Ein Klassenlader, der `META-INF/open-iam/schema/<Artefakt>.yaml` allein aus den Kopien unter
     * `ddl/referenzschema/module/` des Testklassenpfads liefert und sonst nichts.
     */
    fun modulKopien(): ClassLoader = ModulKopien(DdlFixtureQuellen::class.java.classLoader)

    /** Schreibt je DDL `<ausgabe>/<Verzeichnis>/schema.yaml`; Aufrufer ist der Task `ddlAbleitung`. */
    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size == 1) { "Aufruf: DdlFixtureQuellen <ausgabe>" }
        for ((name, ableitung) in ableitungen) {
            val ziel = Path.of(args[0], name, "schema.yaml")
            Files.createDirectories(ziel.parent)
            Files.write(ziel, ableitung())
        }
    }

    private class ModulKopien(private val quelle: ClassLoader) : ClassLoader(null) {
        override fun findResources(name: String): Enumeration<URL> {
            val url = if (name.startsWith(PRAEFIX)) quelle.getResource(KOPIEN + name.removePrefix(PRAEFIX)) else null
            return Collections.enumeration(listOfNotNull(url))
        }

        override fun findResource(name: String): URL? = findResources(name).toList().firstOrNull()
    }

    private const val PRAEFIX = "META-INF/open-iam/schema/"
    private const val KOPIEN = "ddl/referenzschema/module/"
}
