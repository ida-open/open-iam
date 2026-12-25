package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/** Der Aufbau bezeichnet die tatsächlich deklarierte neutrale Layoutquelle und ihre erwartete Tabellenmenge. */
class InstallationManifestSubject(
    val work: UnitOfWork,
    val store: InstallationManifestStore,
    val records: RecordStore,
    val layout: CurrentModuleLayout,
    val expectedTables: Set<TableIdentity>,
    val unreadableLayout: CurrentModuleLayout,
    /** Gebundenes Layout ohne Nachweis seiner Herkunft; seine Tabellen sind vorhanden und leer. */
    val unprovenLayout: CurrentModuleLayout,
    val occupy: (Transaction) -> Unit,
    val unreadableDirectory: () -> Unit,
    val commitFaults: ContractFaults,
    val timing: ContractTiming = ContractTiming(),
)

/** Reguläre Fälle des Manifestvertrags nach SPEC-441 Nr. 9 und SPEC-446 Nr. 5. */
object InstallationManifestContract {
    const val PORT_ID = "installation-manifest-store"
    private const val MANY_ARTIFACTS = 130

    fun run(adapterId: String, factory: () -> InstallationManifestSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, listOf(
            ContractCase("PERS-CT-31", ::completeDirectory),
            ContractCase("PERS-CT-32", ::regularRegistration),
            ContractCase("PERS-CT-33", ::layoutObservations),
        ))

    private fun completeDirectory(subject: InstallationManifestSubject) = with(subject) {
        val before = directory()
        val names = (1..MANY_ARTIFACTS).map { "manifest-probe-$it" }.toSet()
        val expected = before + names
        work.execute(TransactionScope.Installation) { tx ->
            val observed = store.write(tx).register(names)
            oracle(observed.artifactNames == expected && observed.rowCount == expected.size.toLong()) {
                "Registrierungsnachzustand umfasst nicht den vollständigen neutralen Bestand"
            }
        }
        oracle(directory() == expected) { "Die vollständige Verzeichnislesung verliert einen Eintrag" }
        val tenantRead = work.execute(TransactionScope.Tenant(B)) { tx -> store.read(tx).readComplete() }
        oracle(tenantRead.artifactNames == expected && tenantRead.rowCount == expected.size.toLong()) {
            "Der installationsweite Lesezugang im Mandantenscope verändert den Bestand"
        }
        val genericRead = attemptWithException("generischer Verzeichniszugang") {
            work.execute(TransactionScope.Installation) { tx ->
                records.get(tx, null, "blf_installation_module", listOf(TypedValue.Text("manifest-probe-1")), LockMode.NONE)
            }
        }
        oracle(genericRead.exceptionOrNull() is ScopeViolation) { "Die reservierte Verzeichnistabelle ist generisch operabel" }
        expectFailure("unlesbares Modulverzeichnis", unreadableDirectory)
        observeHeldDirectory(subject, expected)
    }

    private fun observeHeldDirectory(subject: InstallationManifestSubject, expected: Set<String>) = with(subject) {
        val acquired = Signal(timing)
        val finish = Signal(timing)
        val reader = Background(timing) { _ ->
            work.execute(TransactionScope.Installation) { tx ->
                val access = store.read(tx)
                oracle(access.readComplete().artifactNames == expected) { "Unvollständige gehaltene Verzeichnislesung" }
                acquired.release()
                finish.await()
                oracle(access.readComplete().artifactNames == expected) { "Verzeichnisänderung unter gehaltener Lesesperre" }
            }
        }
        try {
            acquired.await()
            val writer = Background(timing) { arrival ->
                work.execute(TransactionScope.Installation) { tx ->
                    arrival.reached()
                    store.write(tx).register(setOf("manifest-probe-later"))
                }
            }
            val waits = writer.stillWaiting()
            oracle(waits || writer.isConflict()) { "Die Registrierung hat die gehaltene Verzeichnissperre nicht beachtet" }
            finish.release()
            reader.result()
            if (waits) {
                writer.result()
                oracle(directory() == expected + "manifest-probe-later") { "Registrierung nach der Lesesperre unvollständig" }
            }
        } finally {
            finish.release()
        }
    }

    private fun regularRegistration(subject: InstallationManifestSubject) = with(subject) {
        val before = directory()
        val names = setOf("manifest-empty-module", "manifest-another-module")
        work.abortAfter(TransactionScope.Installation) { tx -> store.write(tx).register(names) }
        oracle(directory() == before) { "Abgebrochene Registrierung verändert das Modulverzeichnis" }
        failedRegistration(TransactionFailed.Kind.CONFLICT, names)
        oracle(directory() == before) { "Fehlgeschlagener Commit verändert das Modulverzeichnis" }
        work.execute(TransactionScope.Installation) { tx -> store.write(tx).register(names) }
        work.execute(TransactionScope.Installation) { tx -> store.write(tx).register(names) }
        oracle(directory() == before + names) { "Additive Registrierung und wiederholter Aufruf ergeben einen falschen Bestand" }
        val uncertain = setOf("manifest-uncertain-a", "manifest-uncertain-b")
        failedRegistration(TransactionFailed.Kind.OUTCOME_UNKNOWN, uncertain)
        val observed = directory()
        val confirmed = before + names
        oracle(observed == confirmed || observed == confirmed + uncertain) {
            "Der unbekannte Commit hat einen unvollständigen Registrierungsnachzustand hinterlassen"
        }
    }

    private fun InstallationManifestSubject.failedRegistration(kind: TransactionFailed.Kind, artifacts: Set<String>) {
        commitFaults.failNextCommit(kind)
        val attempt = attemptWithException("nicht bestätigte Registrierung") {
            work.execute(TransactionScope.Installation) { tx -> store.write(tx).register(artifacts) }
        }
        val failure = attempt.exceptionOrNull()
        oracle(failure is TransactionFailed && failure.kind == kind) {
            "Registrierung mit $kind hat den vereinbarten Fehler nicht geliefert"
        }
    }

    private fun layoutObservations(subject: InstallationManifestSubject) = with(subject) {
        val artifacts = setOf(layout, unreadableLayout, unprovenLayout).mapTo(mutableSetOf()) { it.artifactName }
        work.execute(TransactionScope.Installation) { tx -> store.write(tx).register(artifacts) }
        val expired = work.execute(TransactionScope.Installation) { tx ->
            val facts = store.write(tx).inspect(layout)
            oracle(facts.expectedTables == expectedTables && facts.observedTables.map { it.table }.toSet() == expectedTables) {
                "Die tatsächliche Tabellenbeobachtung entspricht nicht der deklarierten Sollmenge"
            }
            checkNotNull(EmptyModuleProof.proveEmpty(facts))
        }
        expectFailure("Beleg aus beendeter Transaktion") {
            work.execute(TransactionScope.Installation) { tx -> store.write(tx).remove(expired) }
        }
        oracle(directory().containsAll(artifacts)) { "Der Programmfehler verändert die registrierten Module" }
        work.execute(TransactionScope.Installation) { tx ->
            val access = store.write(tx)
            val proof = checkNotNull(EmptyModuleProof.proveEmpty(access.inspect(layout)))
            oracle(access.remove(proof)) { "Reguläres Austragen eines vollständig lesbaren und leeren Moduls scheitert" }
        }
        oracle(layout.artifactName !in directory()) { "Der bestätigte Leerheitsbeleg hat keine reguläre Austragewirkung" }
        work.execute(TransactionScope.Installation) { tx -> store.write(tx).register(artifacts) }
        withoutProof(unprovenLayout, "Ein leerer Bestand ohne Herkunftsnachweis")
        work.execute(TransactionScope.Tenant(B), occupy)
        val occupied = work.execute(TransactionScope.Installation) { tx -> store.write(tx).inspect(layout) }
        oracle(occupied.expectedTables == expectedTables && EmptyModuleProof.proveEmpty(occupied) == null) {
            "Der vollständige tatsächlich belegte Bestand liefert einen Leerheitsbeleg"
        }
        withoutProof(unreadableLayout, "Ein nicht lesbarer Tabellenbestand")
        oracle(directory().containsAll(artifacts)) { "Bestandsbeobachtung verändert das Modulverzeichnis" }
    }

    private fun InstallationManifestSubject.withoutProof(layout: CurrentModuleLayout, state: String) {
        val attempt = attemptWithException("Beobachtung ohne Beleg") {
            work.execute(TransactionScope.Installation) { tx -> store.write(tx).inspect(layout) }
        }
        oracle(attempt.isFailure || EmptyModuleProof.proveEmpty(attempt.getOrThrow()) == null) {
            "$state liefert einen Leerheitsbeleg"
        }
    }

    private fun InstallationManifestSubject.directory() = work.execute(TransactionScope.Installation) { tx ->
        store.read(tx).readComplete().artifactNames
    }
}
