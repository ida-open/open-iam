package io.github.pt9912.openiam.blf.testing.architecture

/** Oberklassen außerhalb des Moduls, die `SPEC-253` Nr. 1 e) (2) zulässt. */
private val ROOT_TYPES = setOf("kotlin.Any", "java.lang.Object")

/** Vollständige Namen der Typen und der Aufzählungskonstanten, die die Quellen eines Moduls deklarieren. */
internal data class ModuleNames(val types: Set<String>, val constants: Set<String>) {
    operator fun plus(other: ModuleNames) = ModuleNames(types + other.types, constants + other.constants)
}

/** Ein Import; `alias` ist der Name in der Datei, `null` steht für den Import aller Namen unter `target`. */
internal data class ImportedName(val target: String, val alias: String?)

/**
 * Sucht einen geschriebenen Namen unter den Namen eines Moduls: in den umschließenden Typen, im einzelnen Import, im
 * Paket, im Import aller Namen und als vollständigen Namen. Ein einzelner Import verdeckt Paket und vollständigen Namen.
 */
internal class NameScope(
    private val packageName: String,
    private val imports: List<ImportedName>,
    private val defaultPackages: List<String>,
    private val module: ModuleNames,
) {
    fun isSuperclass(name: List<String>, enclosing: List<String>): Boolean = find(name, enclosing, module.types + ROOT_TYPES)

    fun isConstant(name: List<String>, enclosing: List<String>): Boolean = find(name, enclosing, module.constants)

    private fun find(name: List<String>, enclosing: List<String>, known: Set<String>): Boolean {
        val text = name.joinToString(".")
        if (enclosing.any { "$it.$text" in known }) return true
        val single = imports.filter { it.alias == name.first() }
        if (single.isNotEmpty()) return single.any { (listOf(it.target) + name.drop(1)).joinToString(".") in known }
        val open = listOf(packageName) + imports.filter { it.alias == null }.map { it.target } + defaultPackages
        return text in known || open.any { "$it.$text" in known }
    }
}
