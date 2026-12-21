package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RELATION_UNBOUNDED
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotForm
import java.util.ServiceConfigurationError
import java.util.ServiceLoader

/**
 * Typregistratur (SPEC-253 Nr. 4, SPEC-255 Nr. 4): der unveränderliche Satz der Snapshots aller Typmodule, aufsteigend
 * nach `typeId`, mit den Kennzeichnungen als eigener Sicht. Sie entsteht in einem Schritt und ändert sich nicht; ein
 * Typ kommt nicht nachträglich hinzu.
 *
 * [register] prüft Deklarationen, Erweiterungen, Referenzen und geschlossene Mengen, leitet je Typ den Snapshot ab und
 * bildet seine Version; es veröffentlicht nichts und liest keine Datenbank. Scheitert ein Typ, scheitert die
 * Registrierung als Ganzes mit `TYPE_REGISTRATION_INVALID`; die Meldung nennt den Feldpfad `typeId` bzw.
 * `typeId.attributeId` (`typeId.relationId` bei einer Relation) und einen Grund, nie einen Wert.
 *
 * Grenze: ohne die verlangten Typen der IAM-Module (SPEC-253 Nr. 11) und ohne den Mapper zwischen Typ und
 * `properties` (SPEC-253 Nr. 5).
 */
class TypeRegistry private constructor(
    snapshots: List<SchemaSnapshot>,
    val markings: TypeMarkings,
    val typeIdsByProvider: Map<Class<out TypeModuleProvider>, Set<String>>,
    val defaultArtifact: String?,
) {
    val snapshots: List<SchemaSnapshot> = java.util.List.copyOf(snapshots)
    private val byType = this.snapshots.associateBy { it.typeId }

    fun snapshot(typeId: String): SchemaSnapshot? = byType[typeId]

    companion object {
        /** Lädt die Typmodule über `ServiceLoader<TypeModuleProvider>` aus dem Klassenpfad von [classLoader]. */
        fun load(classLoader: ClassLoader): TypeRegistry {
            val providers = try {
                ServiceLoader.load(TypeModuleProvider::class.java, classLoader).toList()
            } catch (failure: ServiceConfigurationError) {
                throw BlfException(ErrorCode.TYPE_REGISTRATION_INVALID, "TypeModuleProvider: Provider nicht ladbar")
            }
            return register(providers)
        }

        fun register(providers: List<TypeModuleProvider>): TypeRegistry = register(null, providers)

        /** Ordnet die Typen ohne einzelne Artefaktbindung dem von der Komposition genannten Artefakt zu. */
        fun register(defaultArtifact: String?, providers: List<TypeModuleProvider>): TypeRegistry {
            val findings = Findings()
            val reader = ClassReader(findings)
            val declarations = providers.groupBy { it.javaClass }.mapValues { (_, instances) ->
                instances.flatMap { provider ->
                    val classes = try {
                        provider.types
                    } catch (failure: RuntimeException) {
                        findings.add(provider.javaClass.name, "die Typklassen des Providers sind nicht lesbar")
                        emptyList()
                    } catch (failure: LinkageError) {
                        findings.add(provider.javaClass.name, "die Typklassen des Providers sind nicht ladbar")
                        emptyList()
                    }
                    classes.mapNotNull(reader::read)
                }
            }
            val assembled = TypeAssembly.assemble(declarations.values.flatten(), reader.failedTypes, findings)
            findings.failIfAny()
            return TypeRegistry(assembled.sortedBy { it.typeId }.map(::derive), markingsOf(assembled),
                java.util.Map.copyOf(declarations.mapValues { (_, types) ->
                    java.util.Set.copyOf(types.map { it.typeId })
                }),
                defaultArtifact,
            )
        }

        private fun derive(type: AssembledType): SchemaSnapshot = SnapshotForm.derive(
            type.typeId,
            type.properties,
            type.base.relations.map {
                RelationDefinition(it.id, it.target, it.min, it.max.takeIf { max -> max != RELATION_UNBOUNDED })
            },
        )

        private fun markingsOf(types: List<AssembledType>) = TypeMarkings(
            types.filter { it.base.managed }.map { it.typeId }.toSet(),
            types.filter { it.base.participantRequired }.map { it.typeId }.toSet(),
            types.flatMap { type ->
                type.base.relations.map {
                    val marking = RelationMarking(it.managed, it.removedWithTarget, it.readableViaObjectPorts)
                    (type.typeId to it.id) to marking
                }
            }.toMap(),
        )
    }
}
