package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.InstallationModule
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresInstallationModules
import io.github.pt9912.openiam.iam.types.identity.IdentityTypeModule

/** Artefakte der Referenzkomposition mit ihren Ressourcen, Typen und Erweiterungen. */
internal fun referenceModuleRegistry(
    work: UnitOfWork,
    records: RecordStore,
    registry: TypeRegistry,
    resourceArtifacts: Collection<String>,
    additionalArtifacts: Map<Class<out TypeModuleProvider>, String>,
    participants: Map<String, MutationParticipant?> = emptyMap(),
): ModuleRegistry {
    val typeIds = mutableMapOf<String, MutableSet<String>>()
    for ((provider, ids) in registry.typeIdsByProvider) {
        if (ids.isEmpty()) continue
        val artifact = additionalArtifacts[provider] ?: when (provider.name) {
            IdentityTypeModule::class.java.name -> "open-iam-identity-types"
            "io.github.pt9912.openiam.iam.types.access.AccessTypeModule" -> "open-iam-access-types"
            "io.github.pt9912.openiam.iam.types.provisioning.ProvisioningTypeModule" -> "open-iam-provisioning-types"
            else -> requireNotNull(registry.defaultArtifact) {
                "Artefaktname des Typproviders fehlt: ${provider.name}"
            }
        }
        typeIds.getOrPut(artifact) { mutableSetOf() }.addAll(ids)
    }
    val modules = (resourceArtifacts.toSet() + typeIds.keys).associateWith { artifact ->
        val layouts = registry.snapshots.filter { it.typeId in typeIds[artifact].orEmpty() }
        val tables = PostgresInstallationModules(
            Basiskomposition::class.java.classLoader, artifact.takeIf(resourceArtifacts::contains), layouts,
        )
        InstallationModule(tables::tablesEmpty, artifact !in participants || participants[artifact] != null)
    }
    return ModuleRegistry(work, records, modules)
}
