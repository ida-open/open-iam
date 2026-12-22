package io.github.pt9912.openiam.blf.testing.architecture

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.name

internal const val TYPE_MODULE_RULE = "ARCH-NEG-12"
internal const val PROVIDER_PACKAGE = "io.github.pt9912.openiam.blf.api"
internal const val PROVIDER_NAME = "TypeModuleProvider"

/** Geprüfte Module und Dateien und die Stellen mit ausführbarem Code. */
internal data class TypeModuleScan(val modules: Set<Path>, val checked: Set<Path>, val findings: List<Finding>)

/** Gelesene Quelle eines Typmoduls; `constants` nennt ihre Aufzählungskonstanten als `Typ.KONSTANTE`. */
internal interface TypeSource {
    val constants: Set<String>

    /** Zeilen mit ausführbarem Code; `constants` sind die Aufzählungskonstanten des ganzen Moduls. */
    fun logicLines(constants: Set<String>): List<Int>
}

/**
 * Prüft die Kotlin- und Java-Hauptquellen jedes Moduls unter `typesDirectory` (SPEC-253 Nr. 1). Die Module des Manifests
 * und die Verzeichnisse mit Build-Datei sind dieselbe, nicht leere Menge. Code unter `build/` des Moduls ist erzeugt und
 * ausgenommen. Eine Quelle, die fehlt oder sich nicht lesen oder zerlegen lässt, beendet die Prüfung mit einer Ausnahme.
 */
internal fun checkTypeModules(input: Inventory, typesDirectory: Path): TypeModuleScan {
    val declared = input.sets.filter { it.directory.startsWith(typesDirectory) }.associate { it.directory to it.module }
    val present = buildDirectories(typesDirectory)
    check(present.isNotEmpty()) { "kein Typmodul unter $typesDirectory" }
    check(declared.keys == present) { "Typmodule im Manifest ${declared.keys}, mit Build-Datei $present" }
    val checked = linkedSetOf<Path>()
    val findings = mutableListOf<Finding>()
    KotlinSourceReader().use { kotlin ->
        for ((directory, module) in declared) {
            val files = writtenSources(input, module, directory)
            check(files.isNotEmpty()) { "Typmodul ohne Kotlin- und Java-Quelldatei: $directory" }
            val sources = files.associateWith { read(it.path, kotlin) }
            val constants = sources.values.flatMap { it.constants }.toSet()
            for ((file, source) in sources) {
                checked.add(file.path)
                source.logicLines(constants).mapTo(findings) { Finding(file, it, TYPE_MODULE_RULE) }
            }
        }
    }
    return TypeModuleScan(declared.keys, checked, findings)
}

/** Jede Datei einmal, auch wenn das Manifest sie unter zwei Quellarten führt. */
private fun writtenSources(input: Inventory, module: String, directory: Path): List<SourceFile> = input.files
    .filter { it.module == module && it.kind != "resources" && !it.path.startsWith(directory.resolve("build")) }
    .distinctBy { it.path }

/** Die Dateiendung bestimmt den Leser. */
private fun read(path: Path, kotlin: KotlinSourceReader): TypeSource {
    check(path.isRegularFile()) { "Eingabedatei fehlt: $path" }
    val text = Files.readString(path)
    return when (path.extension) {
        "kt" -> kotlin.read(path, text)
        "java" -> readJavaSource(path, text)
        else -> error("Quelldatei ohne Leser: $path")
    }
}

private fun buildDirectories(directory: Path): Set<Path> {
    val entries = Files.list(directory).use { it.toList() }
    val own = if (entries.any { it.name == "build.gradle.kts" || it.name == "build.gradle" }) setOf(directory) else emptySet()
    return own + entries.filter { it.isDirectory() && it.name !in setOf("build", "src") }.flatMap(::buildDirectories)
}
