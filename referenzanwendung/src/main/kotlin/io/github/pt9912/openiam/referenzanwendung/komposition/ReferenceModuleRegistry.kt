package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.BoundInitializationParticipant
import io.github.pt9912.openiam.blf.engine.RegisteredComposition
import io.github.pt9912.openiam.blf.engine.InstallationModule
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresInstallationManifestStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleInventory
import io.github.pt9912.openiam.blf.engine.ModuleParticipant
import io.github.pt9912.openiam.iam.types.identity.IdentityTypeModule
import io.github.pt9912.openiam.iam.identity.IdentityMutationParticipant
import io.github.pt9912.openiam.iam.access.AccessMutationParticipant
import io.github.pt9912.openiam.iam.provisioning.ProvisioningMutationParticipant

/** Eine Deklaration bestimmt die erwartete Implementierung unabhängig von der Bindung im Prozess. */
data class ReferenceTypeArtifact(val name: String, val mutationParticipant: Class<out MutationParticipant>?) {
    internal fun participant(bindings: Map<String, MutationParticipant?>): ModuleParticipant =
        if (mutationParticipant == null && name !in bindings) ModuleParticipant.NotRequired
        else ModuleParticipant.Required(mutationParticipant ?: MutationParticipant::class.java, bindings[name])
}

/** Baut genau die Ressourcenspeicher des gewählten Profils. */
internal fun <S : RecordStore> referenceModuleStores(
    provisioningEnabled: Boolean, open: (String) -> S,
): Map<String, S> =
    Referenzschema.module.filter { provisioningEnabled || it != "open-iam-provisioning" }.associateWith(open)

/** Die Artefakte mit gebundenen Typen und ihre Deklaration, dazu je Artefakt die Typkennungen. */
private class TypeArtifacts(registry: TypeRegistry, additional: Map<Class<out TypeModuleProvider>, ReferenceTypeArtifact>) {
    val typeIds = mutableMapOf<String, MutableSet<String>>()
    val declarations = mutableMapOf<String, ReferenceTypeArtifact>()

    init {
        for ((provider, ids) in registry.typeIdsByProvider) {
            if (ids.isEmpty()) continue
            val artifact = additional[provider] ?: referenceArtifact(provider, registry.defaultArtifact)
            val previous = declarations.putIfAbsent(artifact.name, artifact)
            if (previous != null && previous != artifact) {
                throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = artifact.name)
            }
            typeIds.getOrPut(artifact.name) { mutableSetOf() }.addAll(ids)
        }
    }

    fun layouts(registry: TypeRegistry, resourceArtifacts: Collection<String>): List<CurrentModuleLayout> =
        (resourceArtifacts.toSet() + typeIds.keys).map { artifact ->
            val snapshots = registry.snapshots.filter { it.typeId in typeIds[artifact].orEmpty() }
            CurrentModuleLayout(artifact, artifact.takeIf(resourceArtifacts::contains), snapshots)
        }
}

/**
 * Zuordnung der Modultabellen für die Bereitstellung, aus denselben Layouts wie in [referenceModuleRegistry].
 * [previous] sind frühere Layouts, deren Tabellen im Bestand fortbestehen.
 */
internal fun referenceModuleInventory(
    registry: TypeRegistry,
    resourceArtifacts: Collection<String>,
    additionalArtifacts: Map<Class<out TypeModuleProvider>, ReferenceTypeArtifact> = emptyMap(),
    previous: Collection<CurrentModuleLayout> = emptyList(),
): PostgresModuleInventory = PostgresModuleInventory.fromLayouts(
    Basiskomposition::class.java.classLoader,
    TypeArtifacts(registry, additionalArtifacts).layouts(registry, resourceArtifacts) + previous,
)

/** Artefakte der Referenzkomposition mit ihren Ressourcen, Typen und Erweiterungen. */
internal fun referenceModuleRegistry(
    work: ModuleWriteSession,
    registry: TypeRegistry,
    resourceArtifacts: Collection<String>,
    additionalArtifacts: Map<Class<out TypeModuleProvider>, ReferenceTypeArtifact>,
    participants: Map<String, MutationParticipant?> = emptyMap(),
    initializationParticipants: Map<String, TypedInitializationParticipant> = emptyMap(),
    openManifest: (Collection<CurrentModuleLayout>) -> InstallationManifestStore = ::postgresManifest,
): ModuleRegistry {
    val types = TypeArtifacts(registry, additionalArtifacts)
    val modules = types.layouts(registry, resourceArtifacts).map { layout ->
        val artifact = layout.artifactName
        val declaration = types.declarations[artifact] ?: ReferenceTypeArtifact(artifact, when (artifact) {
            "open-iam-identity" -> IdentityMutationParticipant::class.java
            "open-iam-access" -> AccessMutationParticipant::class.java
            "open-iam-provisioning" -> ProvisioningMutationParticipant::class.java
            else -> null
        })
        InstallationModule(layout, declaration.participant(participants), initializationParticipants[artifact])
    }
    require(modules.map { it.layout.artifactName }.toSet().containsAll(initializationParticipants.keys))
    return ModuleRegistry(work, openManifest(modules.map { it.layout }), modules)
}

/** Der Bootstrap führt technische Registrierungsfehler als Initialisierungsfehler mit ihrer Ursache. */
internal fun ModuleRegistry.registerForInitialization(
    participants: Collection<BoundInitializationParticipant>,
): RegisteredComposition = try {
    register(participants)
} catch (failure: ManifestUnreadable) {
    throw registrationUnavailable(failure)
} catch (failure: TransactionFailed) {
    throw registrationUnavailable(failure)
}

private fun registrationUnavailable(cause: RuntimeException): InitializationFailed =
    InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE, parameter = "blf_installation_module").apply { initCause(cause) }

private fun postgresManifest(layouts: Collection<CurrentModuleLayout>): InstallationManifestStore =
    PostgresInstallationManifestStore(Basiskomposition::class.java.classLoader, layouts)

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

/** Ein Bindungsverlust vor der Freigabe ist ein Ausfall des Ports während des Starts. */
internal fun ModuleWriteSession.startFailure(failure: RuntimeException, ready: Boolean): RuntimeException =
    if (!ready && lost) {
        InitializationFailed(ErrorCode.PORT_UNAVAILABLE, port = "ModuleUseStore").apply { initCause(failure) }
    } else failure
