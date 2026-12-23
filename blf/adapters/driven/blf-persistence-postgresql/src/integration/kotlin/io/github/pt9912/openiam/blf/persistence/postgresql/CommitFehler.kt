package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.testing.ContractFaults
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

/**
 * Fehlerinjektion für `PostgresUnitOfWork` (SPEC-087): [verbindung] ist die Quelle der Verbindungen zur Datenbank
 * [url]. Nach `failNextCommit` gilt für die nächste Verbindung: `UNAVAILABLE` — die Quelle scheitert mit SQLState
 * `08001`, die Transaktion beginnt nicht; `CONFLICT` — `commit` scheitert vor dem Festschreiben mit `40001`;
 * `OUTCOME_UNKNOWN` — `commit` schreibt fest und scheitert danach mit SQLState
 * `08006`. Der Adapter ordnet einen Fehler von `commit` mit SQLState außerhalb der Konfliktzustände `OUTCOME_UNKNOWN`
 * zu und einen Fehler der Quelle `UNAVAILABLE` (SPEC-441 Nr. 2). Jede weitere Verbindung ist regulär. Anders als
 * `ContractFaults` es beschreibt, scheitert bei `UNAVAILABLE` nicht der Commit, sondern die Quelle vor `work`.
 */
internal class CommitFehler(private val url: String) : ContractFaults {
    private val naechster = AtomicReference<TransactionFailed.Kind?>()

    override fun failNextCommit(kind: TransactionFailed.Kind) {
        naechster.set(kind)
    }

    fun verbindung(): Connection = when (naechster.getAndSet(null)) {
        TransactionFailed.Kind.UNAVAILABLE -> throw SQLException("Fehlerinjektion: Datenbank nicht erreichbar", "08001")
        TransactionFailed.Kind.CONFLICT -> commitFehler(DriverManager.getConnection(url), false)
        TransactionFailed.Kind.OUTCOME_UNKNOWN -> commitFehler(DriverManager.getConnection(url), true)
        else -> DriverManager.getConnection(url)
    }

    private fun commitFehler(verbindung: Connection, festgeschrieben: Boolean): Connection =
        Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Connection::class.java)) { _, methode, argumente ->
            if (methode.name == "commit") {
                if (!festgeschrieben) throw SQLException("Fehlerinjektion: Konflikt vor dem Commit", "40001")
                verbindung.commit()
                throw SQLException("Fehlerinjektion: Verbindung nach dem Commit verloren", "08006")
            }
            try {
                methode.invoke(verbindung, *(argumente ?: emptyArray()))
            } catch (failure: InvocationTargetException) {
                throw failure.targetException
            }
        } as Connection
}

/**
 * Objektspeicher der Fälle von `UnitOfWork`: Der Vertrag schreibt den Typ `contract-object`, die Tabellen des
 * DDL-Fixtures `referenzschema` führen ihn als `contract_object`. [insert], [update] und [find] übersetzen die Kennung.
 */
internal class VertragsObjekte(private val store: ObjectStore) : ObjectStore by store {
    override fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
        causes: StandCauses,
    ) = store.insert(tx, tenantId, instance.copy(typeId = tabelle(instance.typeId)), equalityForms, causes)

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>,
        writtenProperties: Map<String, ObjectValue?>,
        causes: StandCauses,
    ) = store.update(tx, tenantId, instance.copy(typeId = tabelle(instance.typeId)), expectedVersion, equalityForms, writtenProperties, causes)

    override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
        store.find(tx, tenantId, tabelle(typeId), objectId, forUpdate)?.copy(typeId = typeId)

    private fun tabelle(typeId: String) = typeId.replace('-', '_')
}
