package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ModuleUseStore
import io.github.pt9912.openiam.blf.api.TransactionFailed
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
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.api.UnitOfWork

/** Tatsächliche Teilnehmerdeklaration und gebundene Instanz eines Artefakts. */
sealed interface ModuleParticipant {
    data object NotRequired : ModuleParticipant
    class Required(val type: Class<out MutationParticipant>, val instance: MutationParticipant?) : ModuleParticipant
}

/** Ein gebundenes Artefakt trägt seine tatsächliche Layout- und Teilnehmerdeklaration. */
class InstallationModule(
    val layout: CurrentModuleLayout,
    val participant: ModuleParticipant = ModuleParticipant.NotRequired,
    val initializationParticipant: TypedInitializationParticipant? = null,
)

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
    private val session: ModuleWriteSession,
    private val manifest: InstallationManifestStore,
    modules: Collection<InstallationModule>,
) : AutoCloseable {
    constructor(
        unitOfWork: UnitOfWork, manifest: InstallationManifestStore, modules: Collection<InstallationModule>,
        store: ModuleUseStore? = null,
    ) : this(ModuleWriteSession(unitOfWork, store), manifest, modules)

    private val unitOfWork = session.source
    private val modules = modules.associateBy { it.layout.artifactName }
    private val artifacts = this.modules.keys.toSet()
    private val initializers = this.modules.values.mapNotNull { it.initializationParticipant }
    private class Registration(val participants: List<BoundInitializationParticipant>) : RegisteredComposition
    private var pendingRegistration: Registration? = null

    init {
        require(this.modules.size == modules.size)
        require(initializers.all { expected -> initializers.count { it === expected } == 1 })
    }

    /** Die Freigabe entsteht erst nach bestätigtem vollständigem Registrierungsrücklauf. */
    @Synchronized
    fun register(participants: Collection<BoundInitializationParticipant> = emptyList()): RegisteredComposition {
        pendingRegistration = null
        val bound = participants.toList()
        requireParticipants(bound)

        if (artifacts.isEmpty()) {
            session.releaseWrites(unitOfWork)
        } else {
            val protectedWork = session.acquire(artifacts)
            try {
                protectedWork.execute(TransactionScope.Installation) { tx ->
                    val facts = manifest.write(tx).register(artifacts)
                    check(ModuleBindingKernel.missing(artifacts, facts.artifactNames).isEmpty())
                }
                session.releaseWrites(protectedWork)
            } catch (failure: Throwable) {
                session.close()
                throw failure
            }
        }
        return Registration(bound).also { pendingRegistration = it }
    }

    /** Der tatsächliche Start verbraucht die Freigabe genau dieser Komposition. */
    @Synchronized
    fun start(
        registration: RegisteredComposition,
        work: () -> Unit,
    ) {
        val pending = checkNotNull(pendingRegistration)
        check(pending === registration) { "Registrierungsfreigabe gehört nicht zum aktuellen Start" }
        requireParticipants(pending.participants)
        pendingRegistration = null

        work()
    }

    private fun requireParticipants(participants: List<BoundInitializationParticipant>) {
        check(participants.size == initializers.size) { "Startbindung umfasst nicht alle Modulteilnehmer" }
        check(initializers.all { expected -> participants.count { it.participant === expected } == 1 }) {
            "Startbindung gehört nicht zu den deklarierten Modulteilnehmern"
        }
        participants.forEach(BoundInitializationParticipant::requireCurrent)
    }

    /** Prüft die Bindung aller eingetragenen Artefakte vor dem Löschlauf (SPEC-301 Nr. 5 b)). */
    fun deletionBinding(): ModuleBinding = binding(artifacts)

    /**
     * Prüft zusätzlich den Mutationsteilnehmer jedes eingetragenen Moduls, das ihn umsetzt, in einer eigenen
     * Transaktion. Bei `CONFLICT` läuft sie bis zu [ObjectComponent.TRANSACTION_MAX_ATTEMPTS] Mal; danach und bei
     * jeder anderen Art endet die Prüfung mit `PERSISTENCE_UNAVAILABLE` (SPEC-125 g) (8), SPEC-441 Nr. 2 e)).
     */
    fun requireReplayBinding(tenantId: TenantId) {
        var attempt = 1
        while (true) {
            try {
                return session.diagnosticWork.execute(TransactionScope.Installation) { tx ->
                    requireReplayBinding(tx, tenantId)
                }
            } catch (failure: TransactionFailed) {
                val last = attempt >= ObjectComponent.TRANSACTION_MAX_ATTEMPTS
                if (failure.kind != TransactionFailed.Kind.CONFLICT || last) {
                    throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE).apply { initCause(failure) }
                }
                attempt++
            }
        }
    }

    /**
     * Der spätere Wirkungsweg prüft den vollständigen Bestand innerhalb seiner aktiven Transaktion. Ein
     * `TransactionFailed` geht unverändert an den Anwendungsfall, der die Transaktion bei `CONFLICT` wiederholt
     * (SPEC-441 Nr. 2 e)); ein nicht lesbarer Bestand ist `PORT_NOT_CONFIGURED` (SPEC-125 g) (8)).
     */
    fun requireReplayBinding(tx: Transaction, tenantId: TenantId) {
        val decision = try {
            activeBinding(tx, replayArtifacts())
        } catch (failure: TransactionFailed) {
            throw failure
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
        session.diagnosticWork.execute(TransactionScope.Installation) { tx -> activeBinding(tx, available) }
    } catch (failure: RuntimeException) {
        ModuleBinding.Unreadable(failure)
    }

    private fun activeBinding(tx: Transaction, available: Set<String>): ModuleBinding {
        val facts = manifest.read(tx).readComplete()
        val missing = ModuleBindingKernel.missing(facts.artifactNames, available)
        return if (missing.isEmpty()) ModuleBinding.Complete else ModuleBinding.Missing(missing)
    }

    @Synchronized
    override fun close() {
        pendingRegistration = null
        session.close()
    }

    @Synchronized
    fun deregister(artifactName: String): Deregistration {
        if (!session.tool) return Deregistration.IN_USE
        val module = modules[artifactName] ?: return Deregistration.IN_USE
        val use = session.store ?: return Deregistration.IN_USE
        var reading = false
        val removed = try {
            unitOfWork.execute(TransactionScope.Installation) { tx ->
                if (!use.tryExclude(tx, artifactName)) return@execute false
                reading = true
                val access = manifest.write(tx)
                val facts = access.inspect(module.layout)
                val empty = use.provenEmpty(tx, artifactName) && ManifestFactsKernel.completeEmpty(facts)
                reading = false
                empty &&
                    access.remove(checkNotNull(EmptyModuleProof.proveEmpty(facts)))
            }
        } catch (failure: TransactionFailed) {
            if (!reading) throw failure
            false
        } catch (_: ManifestUnreadable) {
            false
        }
        if (!removed) return Deregistration.IN_USE
        val logger = System.getLogger(ModuleRegistry::class.java.name)
        logger.log(System.Logger.Level.INFO, "Modul ausgetragen: {0}", artifactName)
        return Deregistration.DEREGISTERED
    }
}
