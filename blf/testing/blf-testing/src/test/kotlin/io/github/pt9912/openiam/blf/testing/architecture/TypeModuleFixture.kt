package io.github.pt9912.openiam.blf.testing.architecture

import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import org.junit.jupiter.api.io.TempDir

/** Stellt Module in einem eigenen Verzeichnis und fährt darüber denselben Prüfer wie über den Bestand. */
abstract class TypeModuleFixture {
    @TempDir
    protected lateinit var types: Path

    protected fun at(file: String, vararg lines: Int): List<String> = lines.map { "$file:$it" }

    protected fun findings(vararg sources: Pair<String, String>): List<String> =
        scan(*sources).findings.map { "${it.file.path.fileName}:${it.line}" }

    internal fun scan(vararg sources: Pair<String, String>): TypeModuleScan = checkTypeModules(module(*sources), types)

    /** Legt das Modul `fixture` mit Build-Datei und den Quellen an und führt es wie das Manifest der Hauptquellsätze. */
    internal fun module(vararg sources: Pair<String, String>): Inventory {
        val directory = types.resolve("fixture")
        val root = directory.resolve("src/main/kotlin").createDirectories()
        directory.resolve("build.gradle.kts").writeText("")
        val files = sources.map { (name, text) ->
            val path = root.resolve(name).normalize()
            path.parent.createDirectories()
            path.writeText(text.trimIndent())
            SourceFile("fixture", "kotlin", root, path)
        }
        return Inventory(listOf(SourceSetInput("fixture", directory, "kotlin")), listOf(SourceRoot("fixture", "kotlin", root)), files)
    }
}
