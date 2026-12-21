package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.InstallationModule
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresInstallationModules
import io.github.pt9912.openiam.iam.types.identity.IdentityTypeModule

/** Eine Deklaration bestimmt die erwartete Implementierung unabhängig von der Bindung im Prozess. */
data class ReferenceTypeArtifact(val name: String, val mutationParticipant: Class<out MutationParticipant>?) {
    internal fun participantAvailable(bindings: Map<String, MutationParticipant?>): Boolean =
        mutationParticipant?.isInstance(bindings[name]) ?: (name !in bindings || bindings[name] != null)
}

/** Baut genau die Ressourcenspeicher des gewählten Profils. */
internal fun <S : RecordStore> referenceModuleStores(
    provisioningEnabled: Boolean, open: (String) -> S,
): Map<String, S> =
    Referenzschema.module.filter { provisioningEnabled || it != "open-iam-provisioning" }.associateWith(open)

/** Artefakte der Referenzkomposition mit ihren Ressourcen, Typen und Erweiterungen. */
internal fun referenceModuleRegistry(
    work: UnitOfWork,
    records: RecordStore,
    registry: TypeRegistry,
    resourceArtifacts: Collection<String>,
    additionalArtifacts: Map<Class<out TypeModuleProvider>, ReferenceTypeArtifact>,
    participants: Map<String, MutationParticipant?> = emptyMap(),
    inspectTables: (String?, List<SchemaSnapshot>) -> (Transaction) -> Boolean = ::postgresModuleTables,
): ModuleRegistry {
    val typeIds = mutableMapOf<String, MutableSet<String>>()
    val declarations = mutableMapOf<String, ReferenceTypeArtifact>()
    for ((provider, ids) in registry.typeIdsByProvider) {
        if (ids.isEmpty()) continue
        val artifact = additionalArtifacts[provider] ?: referenceArtifact(provider, registry.defaultArtifact)
        val previous = declarations.putIfAbsent(artifact.name, artifact)
        if (previous != null && previous != artifact) {
            throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = artifact.name)
        }
        typeIds.getOrPut(artifact.name) { mutableSetOf() }.addAll(ids)
    }
    val modules = (resourceArtifacts.toSet() + typeIds.keys).associateWith { artifact ->
        val layouts = registry.snapshots.filter { it.typeId in typeIds[artifact].orEmpty() }
        val tablesEmpty = inspectTables(artifact.takeIf(resourceArtifacts::contains), layouts)
        val declaration = declarations[artifact] ?: ReferenceTypeArtifact(artifact, null)
        InstallationModule(tablesEmpty, declaration.participantAvailable(participants))
    }
    return ModuleRegistry(work, records, modules)
}

private fun postgresModuleTables(artifact: String?, layouts: List<SchemaSnapshot>): (Transaction) -> Boolean =
    PostgresInstallationModules(Basiskomposition::class.java.classLoader, artifact, layouts)::tablesEmpty

private fun referenceArtifact(provider: Class<out TypeModuleProvider>, explicitOwner: String?): ReferenceTypeArtifact {
    val name = when (provider.name) {
        ReferenceIdentityTypes::class.java.name -> "referenzanwendung"
        IdentityTypeModule::class.java.name -> "open-iam-identity-types"
        "io.github.pt9912.openiam.iam.types.access.AccessTypeModule" -> "open-iam-access-types"
        "io.github.pt9912.openiam.iam.types.provisioning.ProvisioningTypeModule" -> "open-iam-provisioning-types"
        else -> explicitOwner?.takeIf { it == "referenzanwendung" }
            ?: throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = provider.name)
    }
    return ReferenceTypeArtifact(name, null)
}
