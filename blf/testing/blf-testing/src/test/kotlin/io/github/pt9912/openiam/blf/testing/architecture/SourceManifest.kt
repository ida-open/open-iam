package io.github.pt9912.openiam.blf.testing.architecture

import java.nio.file.Files
import java.nio.file.Path

internal data class SourceSetInput(val module: String, val directory: Path, val kind: String)
internal data class SourceRoot(val module: String, val kind: String, val path: Path)
internal data class SourceFile(val module: String, val kind: String, val root: Path, val path: Path)
internal data class Inventory(val sets: List<SourceSetInput>, val roots: List<SourceRoot>, val files: List<SourceFile>)
internal data class InputManifest(val groups: Map<String, Inventory>, val discoveryFailure: Boolean) {
    fun group(name: String): Inventory = checkNotNull(groups[name])
}
internal data class Finding(val file: SourceFile, val line: Int, val rule: String) {
    override fun toString() = "${file.path}:$line: $rule"
}

internal fun readManifest(path: Path): InputManifest {
    val rows = Files.readAllLines(path).map { it.split('\t') }
    val failure = rows.singleOrNull { it.first() == "discovery-failure" } == listOf("discovery-failure", "true")
    val groups = rows.filter { it.first() != "discovery-failure" }.groupBy { it.first() }.mapValues { (_, entries) ->
        check(entries.all { it.size == if (it[1] == "file") 6 else 5 })
        val sets = entries.filter { it[1] == "set" }.map { SourceSetInput(it[2], Path.of(it[3]), it[4]) }
        val roots = entries.filter { it[1] == "root" }.map { SourceRoot(it[2], it[3], Path.of(it[4])) }
        val files = entries.filter { it[1] == "file" }.map { SourceFile(it[2], it[3], Path.of(it[4]), Path.of(it[5])) }
        check(sets.size + roots.size + files.size == entries.size)
        Inventory(sets, roots, files)
    }
    return InputManifest(groups, failure)
}
