package io.github.pt9912.openiam.build.architecture

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.artifacts.ExternalModuleDependency
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import java.io.File
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Task `architectureCheck` (SPEC-076, SPEC-279, SPEC-080, SPEC-081). Die Vorpruefung laeuft beim Aufbau des Task-Graphs;
 * nur wenn sie keinen offenen Befund hat, haengt der Task an der Uebersetzung aller Module und prueft den Bytecode.
 * Der Task scheitert nicht selbst: das Ergebnis steht in build/reports/architecture-check/exit-code, das
 * tools/repo/architecture-check.sh liest. Fehlt die Datei, ist der Lauf ein Werkzeugfehler.
 */
abstract class ArchitectureCheck : DefaultTask() {
    @get:Internal
    var module: List<GradleModul> = emptyList()

    @get:Internal
    var vorpruefung: Vorpruefung? = null

    @get:Internal
    var konfiguration: Konfiguration? = null

    @get:Internal
    var bytecodeAktiv: Boolean = false

    @get:Internal
    var heute: LocalDate = LocalDate.now(ZoneOffset.UTC)

    @get:Internal
    lateinit var berichtVerzeichnis: File

    init {
        group = "verification"
        description = "Modulgraph, a-check-Befunde und Bytecode gegen SPEC-076 und SPEC-279; Bericht nach SPEC-081."
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun pruefen() {
        val vor = checkNotNull(vorpruefung)
        val konf = checkNotNull(konfiguration)
        val fehler = vor.fehler.toMutableList()
        val befunde = vor.befunde.toMutableList()
        var klassen = 0
        if (bytecodeAktiv) {
            val bc = Bytecode(vor, konf).laufen(module)
            fehler += bc.fehler
            befunde += bc.befunde
            klassen = bc.klassen
        }
        val alle = Bericht.ausnahmenAnwenden(befunde, konf.ausnahmen, heute)
        val menge = linkedMapOf<String, Any>(
            "modules" to module.size,
            "edges" to vor.kantenGeprueft,
            "sourceFiles" to vor.quelldateien,
            "aCheckFindings" to vor.aCheckBefunde,
            "ports" to konf.ports.size,
            "bytecode" to if (bytecodeAktiv) "RUN" else "SKIPPED",
            "classes" to klassen,
        )
        val exit = Bericht.schreiben(berichtVerzeichnis, fehler, alle, menge)
        Bericht.zeilen(fehler, alle).forEach { logger.lifecycle("architecture-check: $it") }
        logger.lifecycle("architecture-check: Pruefmenge $menge")
        logger.lifecycle("architecture-check: Exit $exit, Bericht unter $berichtVerzeichnis")
    }

    companion object {
        /** Konfigurationen, deren Kanten produktiv sind: alle ausser denen der Tests; Test-Fixtures zaehlen. */
        private fun produktiv(name: String) = !name.startsWith("test") || name.startsWith("testFixtures")

        fun erheben(root: Project): List<GradleModul> = root.subprojects.sortedBy { it.name }.map { p ->
            val kanten = p.configurations.filter { produktiv(it.name) }.flatMap { c ->
                c.dependencies.mapNotNull { d ->
                    when (d) {
                        is ProjectDependency -> Kante(c.name, true, d.path.removePrefix(":"))
                        is ExternalModuleDependency -> Kante(c.name, false, "${d.group}:${d.name}")
                        else -> null
                    }
                }
            }
            val klassen = p.extensions.findByType(SourceSetContainer::class.java)?.findByName("main")
                ?.output?.classesDirs?.files?.toList().orEmpty()
            GradleModul(p.name, p.projectDir.relativeTo(root.projectDir).invariantSeparatorsPath, kanten, klassen)
        }

        /** Vorpruefung beim Aufbau; haengt den Task an `classes` aller Module, wenn sie ohne offenen Befund ist. */
        fun einrichten(root: Project, task: TaskProvider<ArchitectureCheck>) {
            val module = erheben(root)
            val konfiguration = Konfiguration(root.projectDir)
            val eingang = File(root.layout.buildDirectory.get().asFile, "architecture-check")
            val vor = Vorpruefung(konfiguration, module, File(eingang, "a-check.out"), File(eingang, "a-check.exit"))
                .laufen()
            val heute = LocalDate.now(ZoneOffset.UTC)
            val offen = Bericht.exitCode(vor.fehler, Bericht.ausnahmenAnwenden(vor.befunde, konfiguration.ausnahmen, heute))
            task.configure {
                this.module = module
                this.konfiguration = konfiguration
                this.vorpruefung = vor
                this.heute = heute
                this.bytecodeAktiv = offen == 0
                this.berichtVerzeichnis = File(root.layout.buildDirectory.get().asFile, "reports/architecture-check")
                if (offen == 0) {
                    dependsOn(root.subprojects.mapNotNull { it.tasks.findByName("classes") })
                }
            }
        }
    }
}
