package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/** Tatsächliche Teilnehmerdeklaration und gebundene Instanz eines Artefakts. */
sealed interface ModuleParticipant {
    data object NotRequired : ModuleParticipant
    class Required(val type: Class<out MutationParticipant>, val instance: MutationParticipant?) : ModuleParticipant
}

/** Ein gebundenes Artefakt trägt seine tatsächliche Layout- und Teilnehmerdeklaration. */
class InstallationModule(val layout: CurrentModuleLayout, val participant: ModuleParticipant = ModuleParticipant.NotRequired)

sealed interface ModuleBinding {
    data object Complete : ModuleBinding
    data class Missing(val artifacts: Set<String>) : ModuleBinding
    data class Unreadable(val cause: RuntimeException) : ModuleBinding
}

enum class Deregistration { DEREGISTERED, IN_USE }

/** Bestätigte, einmalig für den Start derselben Komposition nutzbare Registrierungsfreigabe. */
sealed interface RegisteredComposition

/** Installationsweiter Bestand der Module und Werkzeuglauf nach SPEC-428 Nr. 8. */
class ModuleRegistry(
    private val unitOfWork: UnitOfWork,
    private val manifest: InstallationManifestStore,
    modules: Collection<InstallationModule>,
) {
    private val modules = modules.associateBy { it.layout.artifactName }
    private val artifacts = this.modules.keys.toSet()
    private class Registration : RegisteredComposition
    private var pendingRegistration: RegisteredComposition? = null

    init {
        require(this.modules.size == modules.size)
    }

    /** Die Freigabe entsteht erst nach bestätigtem vollständigem Registrierungsrücklauf. */
    @Synchronized
    fun register(): RegisteredComposition {
        pendingRegistration = null

        unitOfWork.execute(TransactionScope.Installation) { tx ->
            val facts = manifest.write(tx).register(artifacts)
            check(ModuleBindingKernel.missing(artifacts, facts.artifactNames).isEmpty())
        }
        return Registration().also { pendingRegistration = it }
    }

    /** Der tatsächliche Start verbraucht die Freigabe genau dieser Komposition. */
    @Synchronized
    fun start(
        registration: RegisteredComposition,
        participants: Collection<BoundInitializationParticipant>,
        work: () -> Unit,
    ) {
        check(pendingRegistration === registration) { "Registrierungsfreigabe gehört nicht zum aktuellen Start" }
        participants.forEach(BoundInitializationParticipant::requireCurrent)
        pendingRegistration = null

        work()
    }

    /** Prüft die Bindung aller eingetragenen Artefakte vor dem Löschlauf (SPEC-301 Nr. 5 b)). */
    fun deletionBinding(): ModuleBinding = binding(artifacts)

    /** Prüft zusätzlich den Mutationsteilnehmer jedes eingetragenen Moduls, das ihn umsetzt. */
    fun requireReplayBinding(tenantId: TenantId) = requireReplay(binding(replayArtifacts()), tenantId)

    /** Der spätere Wirkungsweg prüft den vollständigen Bestand innerhalb seiner aktiven Transaktion. */
    fun requireReplayBinding(tx: Transaction, tenantId: TenantId) {
        val decision = try {
            activeBinding(tx, replayArtifacts())
        } catch (failure: RuntimeException) {
            ModuleBinding.Unreadable(failure)
        }
        requireReplay(decision, tenantId)
    }

    private fun replayArtifacts(): Set<String> = modules.values.filter { module ->
        when (val participant = module.participant) {
            ModuleParticipant.NotRequired -> true
            is ModuleParticipant.Required -> participant.type.isInstance(participant.instance)
        }
    }.mapTo(linkedSetOf()) { it.layout.artifactName }

    private fun requireReplay(decision: ModuleBinding, tenantId: TenantId) {
        when (decision) {
            ModuleBinding.Complete -> Unit
            is ModuleBinding.Missing -> {
                val artifact = decision.artifacts.first()
                throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED,
                    port = if (artifact in modules) "MutationParticipant" else artifact,
                    parameter = artifact, tenantId = tenantId)
            }
            is ModuleBinding.Unreadable -> throw InitializationFailed(
                ErrorCode.PORT_NOT_CONFIGURED, port = "blf_installation_module", tenantId = tenantId,
            ).apply { initCause(decision.cause) }
        }
    }

    private fun binding(available: Set<String>): ModuleBinding = try {
        unitOfWork.execute(TransactionScope.Installation) { tx -> activeBinding(tx, available) }
    } catch (failure: RuntimeException) {
        ModuleBinding.Unreadable(failure)
    }

    private fun activeBinding(tx: Transaction, available: Set<String>): ModuleBinding {
        val facts = manifest.read(tx).readComplete()
        val missing = ModuleBindingKernel.missing(facts.artifactNames, available)
        return if (missing.isEmpty()) ModuleBinding.Complete else ModuleBinding.Missing(missing)
    }

    fun deregister(artifactName: String): Deregistration {
        val module = modules[artifactName] ?: return Deregistration.IN_USE
        val removed = try {
            unitOfWork.execute(TransactionScope.Installation) { tx ->
                val access = manifest.write(tx)
                val proof = EmptyModuleProof.proveEmpty(access.inspect(module.layout))
                proof != null && access.remove(proof)
            }
        } catch (_: ManifestUnreadable) {
            false
        }
        if (!removed) return Deregistration.IN_USE
        val logger = System.getLogger(ModuleRegistry::class.java.name)
        logger.log(System.Logger.Level.INFO, "Modul ausgetragen: {0}", artifactName)
        return Deregistration.DEREGISTERED
    }
}
