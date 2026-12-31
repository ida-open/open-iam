package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import java.sql.Connection
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant

/** Übernahme in die Formtabellen der Werte auf dem DDL-Fixture `formtabellen-vorher` mit Nachweis. */
internal object Formtabellennachweis {
    /** Zwei Artefakte tragen die Typen mit Formtabellen der Werte. */
    val typen = listOf("form-typen", "weitere-form-typen")
        .map { CurrentModuleLayout(it, null, DdlFixtureQuellen.valueFormTypes) }
    val zuordnung = Modulnachweis.zuordnung(
        typen + listOf("blf-process", "blf-engine").map { CurrentModuleLayout(it, it, emptyList()) })

    /** Eine Kopie des Fixtures mit den Tabellen des Engine-Moduls und dem Nachweis der Modultabellen. */
    fun vorher(umgebung: PersistenzTestumgebung): String =
        umgebung.datenbank(PersistenzTestumgebung.FORMTABELLEN_VORHER).also { url ->
            val tabellen = zuordnung.manifest.lineSequence()
                .filter { it.startsWith("table blf-engine resource ") }
                .map { it.substringAfterLast(' ') }.toSet()
            umgebung.sql(url, PersistenzTestumgebung.ddl(PersistenzTestumgebung.REFERENZSCHEMA).split(';')
                .filter { ddl -> tabellen.any { ddl.trimStart().startsWith("CREATE TABLE \"$it\" (") } }
                .joinToString(";"))
            val unterlage = Modulnachweis.ohne(zuordnung, *DdlFixtureQuellen.FORMTABELLEN.values.toTypedArray()).manifest
            DriverManager.getConnection(url).use {
                PostgresReplayCatalogSetup.adoptModules(it, unterlage, unterlage, PersistenzTestumgebung.ddl("modulherkunft"))
            }
        }

    /** Der Werkzeuglauf; [zusatz] folgt dem DDL jeder Formtabelle. */
    fun uebernehmen(url: String, zusatz: String = ""): ValueFormUpgradeResult =
        DriverManager.getConnection(url).use { uebernehmen(it, zusatz) }

    fun uebernehmen(connection: Connection, zusatz: String = ""): ValueFormUpgradeResult =
        PostgresValueFormUpgrade.install(connection, DdlFixtureQuellen.FORMTABELLEN.map { (paar, name) ->
            val typ = if (paar == "formtabelle-code") "contract_other_object" else "contract_object"
            val ddl = PersistenzTestumgebung.hinweg(paar).trimEnd().removeSuffix(";")
            ValueFormTable(name, "obj_$typ", ddl + zusatz)
        }, Duration.ofDays(14), Instant.now())
}
