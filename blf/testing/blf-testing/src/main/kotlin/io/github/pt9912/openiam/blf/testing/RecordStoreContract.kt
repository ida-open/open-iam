package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A

/**
 * Tabellen der Fälle von `RecordStore`, die der Aufrufer in seiner Datenhaltung deklariert hat (SPEC-446 Nr. 2,
 * Nr. 3 h)):
 * - [name] mit `tenant_id` und den Spalten `id` (`TEXT`, Primärschlüssel nach `tenant_id`), `grp` (`TEXT`), `rank`
 *   (`BIGINTEGER`), `note` (`TEXT`) und `code` (`TEXT`), alle ohne `required`; dazu der Index [indexName] ohne
 *   Eindeutigkeit über `(grp, rank)` und der eindeutige Index [uniqueIndexName] über `code` (Datensätze ohne Wert
 *   kollidieren nicht).
 * - [childName] mit `tenant_id` und den Spalten `id` (`TEXT`, Primärschlüssel nach `tenant_id`) und `parent` (`TEXT`,
 *   `required`), dazu der Fremdschlüssel [childReference] von `(tenant_id, parent)` auf `(tenant_id, id)` von [name]
 *   mit der Wirkung, dass ein verwiesener Datensatz nicht entfernt wird.
 * - [installationName] mit denselben fachlichen Spalten wie [name] und Primärschlüssel `id`.
 *   Die Modulressource deklariert sie als Installationstabelle ohne `tenant_id`.
 *
 * Die Namen in [PROBE] sind die der Probe-Deklaration ([RecordStoreContract.probeDeclaration]).
 */
data class RecordContractTable(
    val name: String,
    val indexName: String,
    val uniqueIndexName: String,
    val childName: String,
    val childReference: String,
) {
    val installationName: String get() = "blf_installation_record_contract"

    companion object {
        /** Die Tabellen der Fälle unter den Namen der Probe-Deklaration. */
        val PROBE = RecordContractTable(
            "blf_contract_record", "blf_contract_record_by_grp_rank", "blf_contract_record_by_code",
            "blf_contract_record_child", "blf_contract_record_child_parent_fk",
        )
    }
}

/**
 * Aufbau der Fälle von `RecordStore`: die `UnitOfWork`, der Speicher und die Tabellen. Den Zustand stellt jeder Fall
 * über `insert` her und liest ihn über `get` und `find`; der Aufrufer legt die Mandanten [ContractTenants.A] und
 * [ContractTenants.B] an. Der Speicher bedient die Tabellen der Probe-Deklaration
 * ([RecordStoreContract.probeDeclaration]) unter deren Namen; [table] nennt die Tabellen der Fälle darunter.
 * [writeFaults] lässt das nächste Schreiben in der Datenhaltung des Aufrufers scheitern (`PERS-CT-28`).
 */
class RecordStoreSubject(
    val unitOfWork: UnitOfWork,
    val store: RecordStore,
    val table: RecordContractTable,
    val writeFaults: ContractWriteFaults,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `RecordStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9, SPEC-446 Nr. 3 und SPEC-304 Nr. 1. */
object RecordStoreContract {
    const val PORT_ID = "record-store"

    /** Classpath-Pfad der Probe-Deklaration im Format nach SPEC-470 Nr. 9 (SPEC-441 Nr. 9). */
    const val PROBE_RESOURCE = "io/github/pt9912/openiam/blf/testing/record-probe.yaml"

    /** Die Probe-Deklaration: die Tabellen der Fälle und je Form, die das Double hält, eine Tabelle. */
    fun probeDeclaration(): String {
        val url = RecordStoreContract::class.java.classLoader.getResource(PROBE_RESOURCE)
        return requireNotNull(url) { "$PROBE_RESOURCE fehlt im Classpath" }.readText(Charsets.UTF_8)
    }

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RecordStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-09", RecordStoreRules::compareAndSetViolationsAndLocks),
        ContractCase("PERS-CT-10", RecordStoreQueries::orderBoundsPagesCountAndErase),
        ContractCase("PERS-CT-14", RecordStoreRules::textIsCaseSensitive),
        ContractCase("PERS-CT-18", RecordStoreScope::scopeIsChecked),
        ContractCase("ISO-01", RecordStoreIsolation::readsStayInTheTenant),
        ContractCase("ISO-02", RecordStoreIsolation::selectionStaysInTheTenant),
        ContractCase("ISO-03", RecordStoreIsolation::changesStayInTheTenant),
        ContractCase("ISO-04", RecordStoreIsolation::keysAreUniquePerTenant),
        ContractCase("PERS-CT-28", RecordStoreAbort::abortedTransactionWritesNothing)
            .partial(AbortedTransactions.PARTIAL_RECORD),
    )

    private fun key(id: String) = listOf<TypedValue>(recText(id))

    /**
     * `PERS-CT-01`: Abbruch nach `insert`, `insertIfAbsent`, `update` und `delete` lässt den Zustand vor der
     * Transaktion, ebenso nach `eraseTenant`; festgeschrieben sind die Wirkungen sichtbar.
     */
    private fun abortKeepsNothing(subject: RecordStoreSubject) = with(subject) {
        val created = recRecord("r1", "g1", 1, "eins")
        val writes = listOf<(Transaction) -> Unit>(
            { tx -> store.insert(tx, A, table.name, created) },
            { tx ->
                val added = store.insertIfAbsent(tx, A, table.name, recRecord("r2", "g1", 2, "zwei"))
                oracle(added) { "insertIfAbsent auf einen freien Schlüssel ist false" }
            },
            { tx ->
                val updated = store.update(tx, A, table.name, key("r1"), recNote("eins"), recNote("drei"))
                oracle(updated) { "update mit passendem expected ist false" }
            },
            { tx ->
                val expected = recRecord("r2", "g1", 2, "zwei")
                val deleted = store.delete(tx, A, table.name, key("r2"), expected)
                oracle(deleted) { "delete mit passendem expected ist false" }
            },
        )
        val scope = TransactionScope.Tenant(A)
        abortAfterEachWrite(unitOfWork, scope, writes, PORT_ID) {
            getRecord(A, "r1") == null && getRecord(A, "r2") == null
        }
        unitOfWork.inTenant(A) { tx -> writes.forEach { it(tx) } }
        oracle(getRecord(A, "r1") == recRecord("r1", "g1", 1, "drei").set()) {
            "der festgeschriebene update ist nicht sichtbar"
        }
        oracle(getRecord(A, "r2") == null) { "der festgeschriebene delete ließ den Datensatz stehen" }
        unitOfWork.abortAfter(scope) { tx ->
            oracle(store.eraseTenant(tx, A, LIMIT) == 1) { "eraseTenant nennt nicht 1" }
        }
        oracle(getRecord(A, "r1") != null) { "abgebrochenes eraseTenant entfernte den Datensatz" }
        unitOfWork.inTenant(A) { tx -> store.eraseTenant(tx, A, LIMIT) }
        oracle(getRecord(A, "r1") == null) { "das festgeschriebene eraseTenant ließ den Datensatz stehen" }
    }

    private const val LIMIT = 100
}
