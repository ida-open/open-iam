package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ModuleUseStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/**
 * Frischer Installationsbestand für PERS-CT-30. [writer] und [tool] erlauben unabhängige gleichzeitige Arbeit.
 * [artifact] hat nachgewiesene leere Tabellen. [occupy] schreibt einen Modulsatz, [forgetProof] entfernt den Nachweis.
 * Die Bindungen am [store] sind voneinander unabhängig.
 */
class ModuleUseSubject(
    val writer: UnitOfWork,
    val tool: UnitOfWork,
    val store: ModuleUseStore,
    val artifact: String,
    val emptyArtifact: String,
    val occupy: (Transaction) -> Unit,
    val forgetProof: () -> Unit,
    val timing: ContractTiming = ContractTiming(),
)

/** PERS-CT-30: Bindung, Schutz offener Arbeit und Ausschluss zur Leerheitsprüfung. */
object ModuleUseContract {
    const val PORT_ID = "module-use-store"

    fun run(adapterId: String, factory: () -> ModuleUseSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, listOf(ContractCase("PERS-CT-30", ::moduleUse)))

    private fun moduleUse(subject: ModuleUseSubject) = with(subject) {
        independentBindings()
        for (scope in listOf(TransactionScope.Installation, TransactionScope.Tenant(ContractTenants.A))) {
            protectedWork(scope, rollback = false)
            protectedWork(scope, rollback = true)
        }
        closedBinding()
        exclusion()
        preconditions()
        emptiness()
    }

    private fun ModuleUseSubject.independentBindings() {
        store.bind(setOf(OTHER)).use {
            store.bind(setOf(artifact)).use { first ->
                oracle(!excluded()) { "Die erste Bindung verhindert den Ausschluss nicht" }
                store.bind(setOf(artifact)).use {
                    first.close()
                    oracle(!excluded()) { "Die zweite Bindung ist wirkungslos" }
                    first.close()
                    oracle(!excluded()) { "Doppeltes Schließen gibt die zweite Bindung frei" }
                }
            }
            oracle(excluded()) { "Eine fremde Bindung verhindert den Ausschluss" }
        }
    }

    private class Rollback : RuntimeException()

    private fun ModuleUseSubject.protectedWork(scope: TransactionScope, rollback: Boolean) {
        val result = runCatching {
            store.bind(setOf(OTHER, artifact)).use { binding ->
                writer.execute(scope) { tx ->
                    binding.protect(tx)
                    binding.close()
                    oracle(!excluded()) { "Schutz vor Transaktionsende verloren: $scope, rollback=$rollback" }
                    oracle(!excluded(OTHER)) { "Schutz des zweiten Namens verloren: $scope, rollback=$rollback" }
                    if (rollback) throw Rollback()
                }
            }
        }
        result.exceptionOrNull()?.let { if (it !is Rollback) throw it }
        oracle((result.exceptionOrNull() is Rollback) == rollback) { "Falscher Transaktionsausgang" }
        oracle(excluded()) { "Schutz nach Transaktionsende wirksam: $scope, rollback=$rollback" }
        oracle(excluded(OTHER)) { "Zweiter Name nach Transaktionsende belegt: $scope, rollback=$rollback" }
    }

    private fun ModuleUseSubject.closedBinding() {
        val old = store.bind(setOf(artifact))
        old.close()
        store.bind(setOf(artifact)).use {
            unavailable { writer.execute(TransactionScope.Installation, old::protect) }
        }
    }

    private fun ModuleUseSubject.exclusion() {
        tool.execute(TransactionScope.Installation) { tx ->
            oracle(store.tryExclude(tx, artifact)) { "Freies Modul nicht ausgeschlossen" }
            immediate(setOf(artifact))
            immediate(setOf(OTHER, artifact))
            val partialReleased = writer.execute(TransactionScope.Installation) { store.tryExclude(it, OTHER) }
            oracle(partialReleased) { "Fehlgeschlagene Bindung hinterlässt Teilsperren" }
        }
        store.bind(setOf(artifact)).use { writer.execute(TransactionScope.Installation, it::protect) }
    }

    private fun ModuleUseSubject.immediate(names: Set<String>) {
        val attempt = Background(timing) { arrival ->
            arrival.reached()
            store.bind(names).use { }
        }
        oracle(!attempt.stillWaiting()) { "Bindung von $names wartet auf den Ausschluss" }
        unavailable { attempt.outcomeWhileHeld("Bindung").getOrThrow() }
    }

    private fun ModuleUseSubject.preconditions() {
        writer.execute(TransactionScope.Tenant(ContractTenants.A)) { tx ->
            expectScopeViolation("Ausschluss", emptyList()) { store.tryExclude(tx, artifact) }
            expectScopeViolation("Leerheit", emptyList()) { store.provenEmpty(tx, artifact) }
        }
        tool.execute(TransactionScope.Installation) { tx ->
            oracle(store.tryExclude(tx, OTHER)) { "Zweiter Name belegt" }
            expectProgramError("Ausschluss eines anderen Namens") { store.provenEmpty(tx, artifact) }
        }
        oracle(empty()) { "Leere Modultabellen ohne Leerheitsnachweis" }
        tool.execute(TransactionScope.Installation) { tx ->
            expectProgramError("Ausschluss einer früheren Transaktion") { store.provenEmpty(tx, artifact) }
        }
    }

    private fun ModuleUseSubject.emptiness() {
        oracle(!empty(OTHER)) { "Unbekanntes Modul gilt als leer" }
        writer.execute(TransactionScope.Tenant(ContractTenants.B), occupy)
        oracle(!empty()) { "Daten in B trotz Leerheitsnachweis" }
        oracle(empty(emptyArtifact)) { "Zweites Modul nicht leer" }
        forgetProof()
        oracle(!empty(emptyArtifact)) { "Leerheitsnachweis ohne Herkunft" }
    }

    private fun ModuleUseSubject.empty(name: String = artifact) = tool.execute(TransactionScope.Installation) { tx ->
        oracle(store.tryExclude(tx, name)) { "Ausschluss von $name scheitert" }
        val empty = store.provenEmpty(tx, name)
        oracle(store.tryExclude(tx, name)) { "Transaktion nach dem Lesen nicht mehr verwendbar" }
        empty
    }

    private fun ModuleUseSubject.excluded(name: String = artifact) =
        tool.execute(TransactionScope.Installation) { store.tryExclude(it, name) }

    private fun unavailable(action: () -> Unit) {
        val failure = attemptWithException("Bindung", action).exceptionOrNull()
        oracle(failure is TransactionFailed && failure.kind == TransactionFailed.Kind.UNAVAILABLE) {
            "Erwartet UNAVAILABLE, erhalten $failure"
        }
    }

    private const val OTHER = "a-other-module"
}
