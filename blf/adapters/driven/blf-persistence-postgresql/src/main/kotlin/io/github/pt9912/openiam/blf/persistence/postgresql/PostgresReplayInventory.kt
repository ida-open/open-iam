package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.Sha256

/** Installierte Layouts der Objekt- und Relationstabellen, ohne Instanz- oder Mandantendaten. */
class PostgresReplayInventory private constructor(
    internal val objects: Map<String, String>,
    internal val relations: Map<String, String>,
) {
    /** Kanonische Migrationsunterlage zur Sicherung dieses Schemastands. */
    val manifest: String = buildString {
        appendLine(HEADER)
        for ((id, table) in objects) appendLine("object $id $table")
        for ((id, table) in relations) appendLine("relation $id $table")
    }

    internal val digest = Sha256.hex(manifest)

    companion object {
        private const val HEADER = "open-iam replay-subject-catalog 1"

        /** Zuordnung aus den bei der Bereitstellung gebundenen Deklarationen. */
        fun fromSnapshots(snapshots: Collection<SchemaSnapshot>): PostgresReplayInventory =
            layouts(snapshots.map { it.typeId }, snapshots.flatMap { it.relationDefinitions }.map { it.relationId })

        /** Zuordnung einer vollständig dokumentierten physischen Schemafassung nach SPEC-256. */
        fun layouts(objectIds: Collection<String>, relationIds: Collection<String>): PostgresReplayInventory =
            PostgresReplayInventory(
                objectIds.associateWith(RegisteredTableNames::objects).toSortedMap(),
                relationIds.associateWith(RegisteredTableNames::relations).toSortedMap(),
            )

        fun parse(manifest: String): PostgresReplayInventory {
            val lines = manifest.lineSequence().toList()
            if (lines.first() != HEADER || lines.last().isNotEmpty()) invalidReplayCatalog()
            val objects = mutableListOf<String>()
            val relations = mutableListOf<String>()
            for (line in lines.drop(1).dropLast(1)) {
                val fields = line.split(' ')
                if (fields.size != 3) invalidReplayCatalog()
                when (fields[0]) {
                    "object" -> objects.add(fields[1])
                    "relation" -> relations.add(fields[1])
                    else -> invalidReplayCatalog()
                }
            }
            val decoded = try {
                layouts(objects, relations)
            } catch (failure: IllegalArgumentException) {
                invalidReplayCatalog()
            }
            if (decoded.manifest != manifest) invalidReplayCatalog()
            return decoded
        }
    }
}

internal fun invalidReplayCatalog(): Nothing =
    throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "replaySubjectCatalog")
