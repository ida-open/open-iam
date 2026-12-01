package io.github.pt9912.openiam.build.architecture

import com.tngtech.archunit.ArchConfiguration
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.importer.ClassFileImporter
import java.io.File

/**
 * Klassenkanten im uebersetzten Ergebnis (ArchUnit liest die Klassendateien): die HEX-Regeln je Paket der zweiten
 * Rolle und die Technik-Pakete, dazu HEX-05 nach SPEC-279 Nr. 5: Schnittstellen eines Adaptermoduls, die ein anderes
 * Modul ausser der Komposition nutzt, und Schnittstellen von Kern und Anwendungsschicht, die eine Klasse ausserhalb des
 * Hexagons implementiert oder aufruft. Sieht, was ein Import nicht zeigt: voll qualifizierte Namen und Typen aus
 * transitiven Abhaengigkeiten. Kanten ohne HEX-Regel meldet allein der Modulgraph.
 */
class Bytecode(private val vorpruefung: Vorpruefung, private val konfiguration: Konfiguration) {
    val befunde = mutableListOf<Befund>()
    val fehler = mutableListOf<String>()
    var klassen = 0
        private set
    private val regeln = Regeln(konfiguration)

    fun laufen(module: List<GradleModul>): Bytecode {
        ArchConfiguration.get().setResolveMissingDependenciesFromClassPath(false)
        // Klasse zu Modul ueber alle Module, damit eine Kante ihr Ziel kennt.
        val heimat = mutableMapOf<String, String>()
        val schnittstellen = mutableSetOf<String>()
        val importiert = module.associate { m ->
            val pfade = m.klassenVerzeichnisse.filter { it.isDirectory }.map { it.toPath() }
            val quellen = Vorpruefung.quellen(m, konfiguration.wurzel).count()
            if (quellen > 0 && pfade.none { p -> p.toFile().walkTopDown().any { it.extension == "class" } }) {
                fehler += "Modul ${m.name} hat Quelltext, aber keine Klassendateien unter ${m.klassenVerzeichnisse}"
            }
            val klassenDesModuls = if (pfade.isEmpty()) emptyList() else ClassFileImporter().importPaths(pfade).toList()
            klassenDesModuls.forEach {
                heimat[it.name] = m.name
                if (it.isInterface) schnittstellen += it.name
            }
            m.name to klassenDesModuls
        }
        val nachName = module.associateBy { it.name }
        val alleKlassen = importiert.values.flatten().associateBy { it.name }
        val grenze = mutableSetOf<Pair<String, String>>()
        for (m in module) {
            for (klasse in importiert.getValue(m.name)) {
                klassen++
                val von = vorpruefung.endpunkt(m.name, klasse.packageName) ?: continue
                val datei = quelldatei(m, klasse)
                // HEX-05 an der Nutzung an der Grenze (SPEC-279 Nr. 5): eine Klasse ausserhalb des Hexagons implementiert
                // eine Schnittstelle aus Kern oder Anwendungsschicht ausser den Port-Modulen oder ruft eine ihrer
                // Methoden auf; im Domain-Modell zaehlt allein die Implementierung. Ein Verweis auf den Typ zaehlt nicht.
                if (von.wirksam in AUSSERHALB) {
                    val genutzt = klasse.rawInterfaces.map { it to true } +
                        klasse.methodCallsFromSelf.map { it.targetOwner to false }
                    for ((ziel, implementiert) in genutzt) {
                        val zielModul = heimat[ziel.name] ?: continue
                        if (ziel.name !in schnittstellen) continue
                        val nach = vorpruefung.endpunkt(zielModul, ziel.packageName) ?: continue
                        if (!nach.wirksam.hexagon || nach.modul.art == Art.PORT) continue
                        if (nach.modul.art == Art.DOMAIN && !implementiert) continue
                        if (!grenze.add(ziel.name to klasse.name)) continue
                        val art = if (implementiert) "implementiert" else "ruft"
                        val ort = quelldatei(nachName.getValue(zielModul), alleKlassen[ziel.name] ?: ziel)
                        befunde += Befund("HEX-05", zielModul, ort, null, ziel.name, "bytecode",
                            "${klasse.name} ($art) nutzt die Schnittstelle an der Grenze")
                    }
                }
                klasse.directDependenciesFromSelf
                    .map { it to it.targetClass.baseComponentType }
                    .filter { (_, ziel) -> !ziel.isPrimitive }
                    .distinctBy { (abh, ziel) -> ziel.name to abh.sourceCodeLocation.lineNumber }
                    .forEach { (abh, ziel) ->
                        val zeile = abh.sourceCodeLocation.lineNumber.takeIf { it > 0 }
                        val zielModul = heimat[ziel.name]
                        val regel = if (zielModul != null) {
                            val nach = vorpruefung.endpunkt(zielModul, ziel.packageName) ?: return@forEach
                            when {
                                von.modul.rolle == Rolle.KOMPOSITION -> null
                                zielModul != m.name && nach.modul.rolle.adapter && ziel.name in schnittstellen ->
                                    "HEX-05"
                                regeln.klassenkanteErlaubt(von, nach) -> null
                                else -> regeln.hexRegelDerKante(von, nach)
                            }
                        } else {
                            konfiguration.technikFuerPaket(ziel.name)?.let { regeln.hexRegelDerTechnik(von, it) }
                        }
                        if (regel != null) {
                            befunde += Befund(regel, m.name, datei, zeile, ziel.name, "bytecode",
                                "${klasse.name} -> ${ziel.name}")
                        }
                    }
            }
        }
        return this
    }

    private companion object {
        /** Rollen ausserhalb des Hexagons, deren Nutzung einer Schnittstelle sie zum Port macht (SPEC-279 Nr. 5). */
        val AUSSERHALB = setOf(Rolle.DRIVING, Rolle.DRIVEN, Rolle.WERKZEUG, Rolle.KOMPOSITION)
    }

    /** Quelldatei der Klasse, sonst ihre Klassendatei; relativ zur Wurzel. */
    private fun quelldatei(m: GradleModul, klasse: JavaClass): String {
        val name = klasse.source.flatMap { it.fileName }.orElse(null)
        val paket = klasse.packageName.replace('.', '/')
        if (name != null) {
            for (wurzelQuelle in listOf("src/main/kotlin", "src/main/java")) {
                val datei = File(konfiguration.wurzel, "${m.verzeichnis}/$wurzelQuelle/$paket/$name")
                if (datei.isFile) return datei.relativeTo(konfiguration.wurzel).invariantSeparatorsPath
            }
        }
        return klasse.source.map { File(it.uri).relativeTo(konfiguration.wurzel).invariantSeparatorsPath }
            .orElse(klasse.name)
    }
}
