package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import java.nio.file.Files
import java.nio.file.Path

/** Schemaquellen des gemeinsamen Aufbaus für Durchstich und Messung. */
object Referenzschema {
    private val module = listOf(
        "blf-catalog", "blf-process", "blf-security", "open-iam-access", "open-iam-identity", "open-iam-provisioning",
    )

    /** Vollständiges Schema für dieselbe Registry, die die produktive Komposition bindet. */
    fun registry(registry: TypeRegistry): PostgresSchemaFile =
        PostgresSchema.derive(registry.snapshots, javaClass.classLoader, module)

    @JvmStatic
    fun main(args: Array<String>) {
        val schema = when (args.getOrElse(1) { "legacy" }) {
            "legacy" -> PostgresSchema.deriveExtension(
                javaClass.classLoader, module, setOf("blf_command", "blf_policy_revision"),
            )
            "modell" -> BlfModelComposition.schema()
            else -> error("Unbekanntes Schemaprofil")
        }
        Files.write(Path.of(args.first()), schema.toByteArray())
    }
}
