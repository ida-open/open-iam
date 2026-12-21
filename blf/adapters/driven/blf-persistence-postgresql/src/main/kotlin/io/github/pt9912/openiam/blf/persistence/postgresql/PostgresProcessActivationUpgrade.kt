package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection

/** Transaktionale Einrichtung der Wirkbeginne und Abbruchfestlegungen für den Entwicklungsaltbestand. */
object PostgresProcessActivationUpgrade {
    /** [connection] gehört dem Aufrufer; Altanwendungen sind vor der Einrichtung beendet. */
    fun install(connection: Connection, generatedDdl: String) =
        installFromModule(connection, generatedDdl, javaClass.classLoader)

    /** Die tatsächliche Ressource bindet beide Zieltabellen an denselben neutralen Modulkatalog. */
    internal fun installFromModule(connection: Connection, generatedDdl: String, resources: ClassLoader) {
        val module = PostgresSchema.recordModuleTables(resources, listOf("blf-process"))
        val names = setOf("blf_process_abort", "blf_process_effective")
        val tables = module.filterKeys { it in names }
        require(tables.keys == names) { "Prozessaktivierungs-Ergänzung der Modulressource fehlt" }
        SchemaTableValidation.validate(tables)
        val schema = CreateOnlyProcessSchema.checked(generatedDdl, tables)
        ProcessActivationInstallation.install(connection, schema)
    }
}
