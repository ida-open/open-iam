package io.github.pt9912.openiam.blf.api

import java.util.Collections

/** Autoritativer Zugriff auf das installationsweite Modulverzeichnis (SPEC-446 Nr. 5). */
interface InstallationManifestStore {
    /** Lesender Zugang der aktiven Transaktion unter gemeinsamem Verzeichnissperrpunkt. */
    fun read(tx: Transaction): InstallationManifestRead

    /** Schreibender Zugang der aktiven Installationstransaktion unter ausschließlichem Verzeichnissperrpunkt. */
    fun write(tx: Transaction): InstallationManifestWrite
}

/** Der Zugang gilt allein innerhalb seiner aktiven Transaktion. */
interface InstallationManifestRead {
    /** Vollständige bestätigte Beobachtung derselben unbeschränkten installationsweiten Abfrage. */
    fun readComplete(): DirectoryFacts
}

interface InstallationManifestWrite : InstallationManifestRead {
    /** Trägt die angegebene Menge additiv ein und liefert den vollständigen Nachzustand der aktiven Transaktion. */
    fun register(artifacts: Set<String>): DirectoryFacts

    /** Tatsächliche Tabellenlesungen der gebundenen Deklaration unter Sperre der Verzeichniszeile. */
    fun inspect(layout: CurrentModuleLayout): TableFacts

    /** Entfernt die geprüfte Zeile allein mit dem Beleg desselben aktiven Zugangs. */
    fun remove(proof: EmptyModuleProof): Boolean
}

/** Technischer Lesefehler des Modulverzeichnisses; die direkte Ursache bleibt erhalten. */
class ManifestUnreadable(cause: Throwable) : RuntimeException(cause)

/** Vollständiger eindeutiger Bestand der aktiven Transaktion (SPEC-446 Nr. 5). */
class DirectoryFacts(artifactNames: Set<String>, val rowCount: Long) {
    val artifactNames: Set<String> = Collections.unmodifiableSet(LinkedHashSet(artifactNames))

    init {
        require(rowCount == this.artifactNames.size.toLong())
    }
}

private fun immutableSnapshots(snapshots: List<SchemaSnapshot>): List<SchemaSnapshot> =
    Collections.unmodifiableList(snapshots.map { snapshot ->
        snapshot.copy(
            propertyDefinitions = Collections.unmodifiableList(snapshot.propertyDefinitions.map { property ->
                property.copy(enumValues = property.enumValues?.let { Collections.unmodifiableList(it.toList()) })
            }),
            relationDefinitions = Collections.unmodifiableList(snapshot.relationDefinitions.toList()),
        )
    })

/** Die Identität umfasst die unveränderliche konkrete Ressourcen- und Snapshotzuordnung. */
class LayoutIdentity internal constructor(
    private val artifactName: String,
    private val resourceArtifact: String?,
    snapshots: List<SchemaSnapshot>,
) {
    private val snapshots = immutableSnapshots(snapshots)

    override fun equals(other: Any?): Boolean = other is LayoutIdentity &&
        artifactName == other.artifactName && resourceArtifact == other.resourceArtifact && snapshots == other.snapshots

    override fun hashCode(): Int = listOf(artifactName, resourceArtifact, snapshots).hashCode()
}

/** Die aktuelle Deklaration des tatsächlich gebundenen Moduls. */
class CurrentModuleLayout(
    val artifactName: String,
    val resourceArtifact: String?,
    snapshots: List<SchemaSnapshot>,
) {
    val snapshots: List<SchemaSnapshot> = immutableSnapshots(snapshots)
    val layoutIdentity: LayoutIdentity = LayoutIdentity(artifactName, resourceArtifact, this.snapshots)
}

/** Eindeutige konkrete Tabellenidentität des Adapters. */
data class TableIdentity(val name: String)

enum class TableState { EMPTY, OCCUPIED, UNREADABLE }

/** Der tatsächlich gelesene Befund einer Tabelle; Lesefehler führen ihre technische Ursache. */
data class TableFact(val table: TableIdentity, val state: TableState, val cause: Throwable? = null) {
    init {
        require((cause != null) == (state == TableState.UNREADABLE))
    }
}

/** Vollständige Solltabellendomäne und tatsächliche Beobachtungen des ausgebenden Storezugangs. */
class TableFacts(
    val artifactName: String,
    val layoutIdentity: LayoutIdentity,
    expectedTables: Set<TableIdentity>,
    observedTables: List<TableFact>,
) {
    val expectedTables: Set<TableIdentity> = Collections.unmodifiableSet(LinkedHashSet(expectedTables))
    val observedTables: List<TableFact> = Collections.unmodifiableList(observedTables.toList())
}

/** Fachlich vollständiger Leerheitsbeleg; der Store prüft den tatsächlichen ausgebenden Zugang. */
class EmptyModuleProof private constructor(val facts: TableFacts) {
    companion object {
        /** Prüft die vollständige eindeutige Evidenzdomäne und die Leerheit jedes tatsächlichen Befunds. */
        fun proveEmpty(facts: TableFacts): EmptyModuleProof? {
            val observations = facts.observedTables
            if (observations.size != facts.expectedTables.size) return null
            if (observations.mapTo(linkedSetOf()) { it.table } != facts.expectedTables) return null
            if (observations.any { it.state != TableState.EMPTY }) return null
            return EmptyModuleProof(facts)
        }
    }
}
