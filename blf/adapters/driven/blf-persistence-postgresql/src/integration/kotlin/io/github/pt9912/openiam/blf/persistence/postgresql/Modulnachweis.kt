package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.sql.DriverManager

/** Nachweis der Modultabellen und Austragen auf dem DDL-Fixture `referenzschema`. */
internal object Modulnachweis {
    const val TYPEN = "test-typen"
    val quellen: ClassLoader = DdlFixtureQuellen.modulKopien(PersistenzTestumgebung.REFERENZSCHEMA)

    /** Je Modul des Referenzschemas außer [ohne] sein Layout der Ressource. */
    fun ressourcen(vararg ohne: String): List<CurrentModuleLayout> =
        (DdlFixtureQuellen.REFERENZ_MODULE - ohne.toSet()).map { CurrentModuleLayout(it, it, emptyList()) }

    /** Das Layout aller Typen des Referenzschemas unter dem Namen [artefakt]. */
    fun typen(artefakt: String = TYPEN) = CurrentModuleLayout(artefakt, null, DdlFixtureQuellen.registryStoreTypes)

    fun zuordnung(layouts: Collection<CurrentModuleLayout>) = PostgresModuleInventory.fromLayouts(quellen, layouts)

    /** Die Zuordnung ohne die Zeilen der Tabellen [namen]. */
    fun ohne(zuordnung: PostgresModuleInventory, vararg namen: String): PostgresModuleInventory =
        PostgresModuleInventory.parse(zuordnung.manifest.lineSequence()
            .filterNot { zeile -> zeile.startsWith("table ") && zeile.substringAfterLast(' ') in namen }.joinToString("\n"))

    /** Richtet den Nachweis über die Übernahme ein; die Tabelle des Nachweises besteht schon. */
    fun einrichten(url: String, layouts: Collection<CurrentModuleLayout>) {
        val unterlage = zuordnung(layouts).manifest
        DriverManager.getConnection(url).use { PostgresReplayCatalogSetup.adoptModules(it, unterlage, unterlage, "") }
    }

    /**
     * Trägt [layout] ein und danach aus wie `ModuleRegistry.deregister`: allein mit Leerheitsbeleg und lesbarem Bestand.
     * Liefert, ob der Eintrag entfiel; das Verzeichnis führt ihn genau dann nicht mehr.
     */
    fun austragen(url: String, layout: CurrentModuleLayout): Boolean {
        val work = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val store = PostgresInstallationManifestStore(quellen, listOf(layout))
        val name = layout.artifactName
        work.execute(TransactionScope.Installation) { tx -> store.write(tx).register(setOf(name)) }
        val use = PostgresModuleUseStore { DriverManager.getConnection(url) }
        val entfernt = try {
            work.execute(TransactionScope.Installation) { tx ->
                if (!use.tryExclude(tx, name)) return@execute false
                val zugang = store.write(tx)
                if (!use.provenEmpty(tx, name)) return@execute false
                EmptyModuleProof.proveEmpty(zugang.inspect(layout))?.let(zugang::remove) ?: false
            }
        } catch (_: ManifestUnreadable) {
            false
        }
        val verzeichnis = work.execute(TransactionScope.Installation) { tx -> store.read(tx).readComplete().artifactNames }
        check((name in verzeichnis) != entfernt) { "Verzeichnis und Ergebnis widersprechen sich" }
        return entfernt
    }
}
