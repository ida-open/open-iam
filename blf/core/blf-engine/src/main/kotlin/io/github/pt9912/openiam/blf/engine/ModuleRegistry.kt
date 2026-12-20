package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork

/** Die Komposition bindet die Tabellenprüfung des Artefakts und seine Teilnahme an den Mutationen. */
class InstallationModule(val tablesEmpty: (Transaction) -> Boolean, val mutationParticipantAvailable: Boolean = true)

sealed interface ModuleBinding {
    data object Complete : ModuleBinding
    data class Missing(val artifacts: Set<String>) : ModuleBinding
    data class Unreadable(val cause: RuntimeException) : ModuleBinding
}

enum class Deregistration { DEREGISTERED, IN_USE }

/** Installationsweiter Bestand der Module und Werkzeuglauf nach SPEC-428 Nr. 8. */
class ModuleRegistry(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    modules: Map<String, InstallationModule>,
) {
    private val modules = modules.toSortedMap()

    fun register() {
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            for (artifact in modules.keys) {
                records.insertIfAbsent(tx, null, TABLE, Record(mapOf(NAME to TypedValue.Text(artifact))))
            }
        }
    }

    /** Prüft die Bindung aller eingetragenen Artefakte vor dem Löschlauf (SPEC-301 Nr. 5 b)). */
    fun deletionBinding(): ModuleBinding = binding(modules.keys)

    /** Prüft zusätzlich den Mutationsteilnehmer jedes eingetragenen Moduls, das ihn umsetzt. */
    fun requireReplayBinding(tenantId: TenantId) {
        when (val decision = binding(modules.filterValues { it.mutationParticipantAvailable }.keys)) {
            ModuleBinding.Complete -> Unit
            is ModuleBinding.Missing -> {
                val artifact = decision.artifacts.first()
                throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED,
                    port = if (artifact in modules) "MutationParticipant" else artifact,
                    parameter = artifact, tenantId = tenantId)
            }
            is ModuleBinding.Unreadable -> throw InitializationFailed(
                ErrorCode.PORT_NOT_CONFIGURED, port = TABLE, tenantId = tenantId,
            ).apply { initCause(decision.cause) }
        }
    }

    private fun binding(available: Set<String>): ModuleBinding = try {
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            val missing = sortedSetOf<String>()
            var cursor: RecordCursor? = null
            do {
                val page = records.find(tx, null, TABLE, RecordQuery(after = cursor, limit = PAGE_SIZE))
                for (row in page.records) {
                    val artifact = (row.fields.getValue(NAME) as TypedValue.Text).value
                    if (artifact !in available) missing.add(artifact)
                }
                cursor = page.next
            } while (cursor != null)
            if (missing.isEmpty()) ModuleBinding.Complete else ModuleBinding.Missing(missing)
        }
    } catch (failure: RuntimeException) {
        ModuleBinding.Unreadable(failure)
    }

    fun deregister(artifactName: String): Deregistration {
        val module = modules[artifactName] ?: return Deregistration.IN_USE
        val removed = try {
            unitOfWork.execute(TransactionScope.Installation) { tx -> removeIfEmpty(tx, artifactName, module) }
        } catch (_: UnreadableTable) {
            false
        }
        if (!removed) return Deregistration.IN_USE
        val logger = System.getLogger(ModuleRegistry::class.java.name)
        logger.log(System.Logger.Level.INFO, "Modul ausgetragen: {0}", artifactName)
        return Deregistration.DEREGISTERED
    }

    private fun removeIfEmpty(tx: Transaction, artifact: String, module: InstallationModule): Boolean {
        val key = listOf(TypedValue.Text(artifact))
        val current = records.get(tx, null, TABLE, key, LockMode.EXCLUSIVE)
        val empty = try {
            module.tablesEmpty(tx)
        } catch (failure: Exception) {
            throw UnreadableTable(failure)
        }
        return empty && (current == null || records.delete(tx, null, TABLE, key, current))
    }

    private class UnreadableTable(cause: Exception) : RuntimeException(cause)

    private companion object {
        const val TABLE = "blf_installation_module"
        const val NAME = "module_name"
        const val PAGE_SIZE = 64
    }
}
