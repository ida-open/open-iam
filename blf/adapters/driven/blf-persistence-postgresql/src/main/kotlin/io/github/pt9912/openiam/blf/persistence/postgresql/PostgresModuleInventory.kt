package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import java.util.SortedMap
import java.util.SortedSet
import java.util.TreeMap
import java.util.TreeSet

/** Eine physische Tabelle eines Artefakts mit der Ressourcentabelle, dem Typ oder der Relationsart, die sie trägt. */
internal data class ModuleTable(val kind: Kind, val id: String, val name: String) : Comparable<ModuleTable> {
    enum class Kind { OBJECT, RELATION, RESOURCE }

    init {
        require(TABLE.matches(name) && identifier(name) == name) { "Ungültige Modultabelle $name" }
        val carried = when (kind) {
            Kind.RESOURCE -> id == name && RESOURCE.matches(name)
            Kind.RELATION -> name == RegisteredTableNames.relations(id)
            Kind.OBJECT -> name == RegisteredTableNames.objects(id) || name == RegisteredTableNames.history(id) ||
                FORMS.matches(name)
        }
        require(carried) { "Modultabelle $name gehört nicht zu $id" }
    }

    override fun compareTo(other: ModuleTable): Int =
        compareValuesBy(this, other, ModuleTable::kind, ModuleTable::id, ModuleTable::name)

    private companion object {
        val TABLE = Regex("[a-z][a-z0-9_]*")
        val RESOURCE = Regex("(blf|iam|ext)_[a-z0-9_]+")
        val FORMS = Regex("(pfm|pfv)_[0-9a-f]{16}")
    }
}

/**
 * Zuordnung der physischen Modultabellen zu ihren Artefakten (SPEC-256 Nr. 1), ohne Datenzeilen. Eine Tabelle zählt zu
 * jedem Artefakt, das sie nennt; ein genanntes Artefakt darf ohne Tabelle sein.
 */
class PostgresModuleInventory private constructor(private val artifacts: SortedMap<String, SortedSet<ModuleTable>>) {
    /** Kanonische Unterlage dieses Stands für Installation, Sicherung und Migration. */
    val manifest: String = buildString {
        appendLine(HEADER)
        for ((artifact, tables) in artifacts) {
            appendLine("artifact $artifact")
            for (table in tables) appendLine("table $artifact ${table.kind.name.lowercase()} ${table.id} ${table.name}")
        }
    }

    internal val artifactNames: Set<String> get() = artifacts.keys.toSet()

    /** Alle zugeordneten Tabellen. */
    internal val tables: Set<String> = artifacts.values.flatten().mapTo(TreeSet()) { it.name }

    /** Die Tabellen von [artifact]; `null` steht für ein Artefakt, das der Stand nicht nennt. */
    internal fun tables(artifact: String): Set<String>? = artifacts[artifact]?.mapTo(TreeSet()) { it.name }

    /** Je Tabelle die Artefakte, die sie tragen. */
    internal fun owners(): Set<Pair<String, String>> =
        artifacts.flatMapTo(mutableSetOf()) { (artifact, tables) -> tables.map { artifact to it.name } }

    /** Führt die Zuordnung dieselben Typen und Relationsarten wie der Bestandskatalog [replay]? */
    internal fun matches(replay: PostgresReplayInventory): Boolean {
        val tables = artifacts.values.flatten()
        fun layouts(kind: ModuleTable.Kind) = tables.filter { it.kind == kind }.mapTo(mutableSetOf()) { it.id }
        return layouts(ModuleTable.Kind.OBJECT) == replay.objects.keys &&
            layouts(ModuleTable.Kind.RELATION) == replay.relations.keys && this.tables.containsAll(replay.objects.values)
    }

    /** Ergänzt [artifact] um die Tabellen [names] seiner Ressource. */
    internal fun withResources(artifact: String, names: Set<String>): PostgresModuleInventory {
        val known = checkNotNull(artifacts[artifact]) { "Der Nachweis nennt das Artefakt $artifact nicht" }
        return of(artifacts + (artifact to known + names.map { ModuleTable(ModuleTable.Kind.RESOURCE, it, it) }))
    }

    /** Ergänzt jedes Artefakt mit der Objekttabelle [objects] um deren Formtabelle [name]. */
    internal fun withForms(objects: String, name: String): PostgresModuleInventory {
        check(objects in tables) { "Der Nachweis nennt die Tabelle $objects nicht" }
        return of(artifacts.mapValues { (_, known) ->
            val type = known.singleOrNull { it.name == objects } ?: return@mapValues known
            known + ModuleTable(ModuleTable.Kind.OBJECT, type.id, name)
        })
    }

    companion object {
        private const val HEADER = "open-iam module-tables 1"
        private val ARTIFACT = Regex("[a-zA-Z0-9_][a-zA-Z0-9_.-]*")

        private fun of(artifacts: Map<String, Collection<ModuleTable>>): PostgresModuleInventory {
            require(artifacts.keys.all(ARTIFACT::matches)) { "Ungültiger Artefaktname in der Zuordnung" }
            return PostgresModuleInventory(artifacts.mapValuesTo(TreeMap()) { (_, tables) -> TreeSet(tables) })
        }

        /**
         * Zuordnung der bereitgestellten [layouts]. Ein Artefakt mit mehreren Layouts, etwa dem geltenden und einem
         * früheren, trägt die Tabellen aller. Die Ressourcen liest [classLoader].
         */
        fun fromLayouts(classLoader: ClassLoader, layouts: Collection<CurrentModuleLayout>): PostgresModuleInventory =
            of(layouts.groupBy { it.artifactName }.mapValues { (_, own) -> own.flatMap { tables(classLoader, it) } })

        /** Liest eine Unterlage; allein die kanonische Form ist zulässig. */
        fun parse(manifest: String): PostgresModuleInventory {
            val lines = manifest.lines()
            require(lines.first() == HEADER && lines.last().isEmpty()) { "Unbekannte Unterlage der Modultabellen" }
            val artifacts = mutableMapOf<String, MutableSet<ModuleTable>>()
            for (line in lines.drop(1).dropLast(1)) {
                val fields = line.split(' ')
                when {
                    fields.size == 2 && fields[0] == "artifact" -> artifacts[fields[1]] = mutableSetOf()
                    fields.size == TABLE_FIELDS && fields[0] == "table" ->
                        artifacts[fields[1]]?.add(ModuleTable(kind(fields[2]), fields[3], fields[4]))
                    else -> throw IllegalArgumentException("Ungültige Zeile der Modultabellen: $line")
                }
            }
            return of(artifacts).also {
                require(it.manifest == manifest) { "Unterlage der Modultabellen ist nicht kanonisch" }
            }
        }

        private const val TABLE_FIELDS = 5

        private fun kind(name: String): ModuleTable.Kind =
            requireNotNull(ModuleTable.Kind.entries.singleOrNull { it.name.lowercase() == name }) {
                "Unbekannte Art der Modultabelle: $name"
            }

        /** Die Tabellen eines Layouts, dieselben wie in der Schemaableitung. */
        private fun tables(classLoader: ClassLoader, layout: CurrentModuleLayout): List<ModuleTable> = buildList {
            for (name in PostgresSchema.recordModuleTables(classLoader, listOfNotNull(layout.resourceArtifact)).keys) {
                add(ModuleTable(ModuleTable.Kind.RESOURCE, name, name))
            }
            for (snapshot in layout.snapshots) {
                val relations = snapshot.relationDefinitions.associateBy { RegisteredTableNames.relations(it.relationId) }
                for (name in SnapshotSchemaTables.derive(listOf(snapshot)).keys) {
                    val relation = relations[name]
                    if (relation == null) add(ModuleTable(ModuleTable.Kind.OBJECT, snapshot.typeId, name))
                    else add(ModuleTable(ModuleTable.Kind.RELATION, relation.relationId, name))
                }
            }
        }
    }
}

/** Ausgangs- und Zielzuordnung einer Schemamigration, beide aus den Unterlagen ihres Stands. */
class PostgresModuleMigration(val previous: PostgresModuleInventory, val target: PostgresModuleInventory)
