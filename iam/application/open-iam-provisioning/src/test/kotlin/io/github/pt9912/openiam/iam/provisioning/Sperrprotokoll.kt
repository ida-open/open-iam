package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Die Zugriffe einer Transaktion in ihrer Reihenfolge: `+` sperrt, `?` liest ohne Sperre, `=` schreibt. */
class Ablauf(val tenantId: TenantId) {
    val steps = mutableListOf<String>()

    /** Die Sperren in der Reihenfolge ihrer ersten Anforderung; ein Wechsel der Art steht als eigene Sperre darin. */
    val locks: List<String> get() = steps.filter { it.startsWith("+") }.map { it.drop(1) }.distinct()
    val writes: List<String> get() = steps.filter { it.startsWith("=") }.map { it.drop(1) }
}

/**
 * Zeichnet je Transaktion die Zugriffe auf die Doubles auf. Ein Datensatz heißt nach Tabelle, Ziel und letzter
 * Stelle der Quellkennung, ein Auftrag dazu nach seiner `desiredVersion`; ein schreibender Zugriff auf einen Datensatz
 * oder eine Objektzeile sperrt sie wie der Adapter ausschließend. Grenze: Es zeichnet auf und lässt nichts warten.
 */
class Sperrprotokoll(private val records: MemoryRecordStore) {
    val transactions = mutableListOf<Ablauf>()
    private val running = ThreadLocal<Ablauf?>()

    /** Wahr, solange der rufende Faden eine Transaktion offen hält. */
    val open: Boolean get() = running.get() != null

    /** Die einzige Transaktion, die [step] enthält. */
    fun containing(step: String): Ablauf = transactions.filter { step in it.steps }
        .also { check(it.size == 1) { "$step in ${it.size} von ${transactions.map(Ablauf::steps)}" } }.single()

    /** Jede Transaktion, die einen Datensatz oder eine Objektzeile sperrt oder etwas schreibt. */
    val changing: List<Ablauf> get() = transactions.filter { run ->
        run.writes.isNotEmpty() || run.locks.any { !it.startsWith("rights") && !it.startsWith("tenant") }
    }

    private fun add(step: String) {
        checkNotNull(running.get()) { "Zugriff außerhalb einer Transaktion: $step" }.steps += step
    }

    private fun lock(name: String, mode: LockMode) = add(if (mode == LockMode.NONE) "?$name" else "+$name $mode")

    fun wrap(unitOfWork: UnitOfWork) = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            val tenant = (scope as? TransactionScope.Tenant)?.tenantId ?: return unitOfWork.execute(scope, work)
            return unitOfWork.execute(scope) { tx -> recorded(tenant) { work(tx) } }
        }
    }

    private fun <T> recorded(tenantId: TenantId, work: () -> T): T {
        running.set(Ablauf(tenantId).also { transactions += it })
        try {
            return work()
        } finally {
            running.remove()
        }
    }

    fun wrap(counters: CounterStore) = object : CounterStore by counters {
        override fun lock(
            tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
        ): Long {
            add("+rights $mode")
            return counters.lock(tx, tenantId, counter, mode, expected)
        }
    }

    fun wrap(tenants: TenantRegistry) = object : TenantRegistry by tenants {
        override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
            lock("tenant", lock)
            return tenants.find(tx, tenantId, lock)
        }
    }

    fun wrap(audit: AuditWriter) = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            add("+audit")
            events.forEach { add("=audit ${it.action}") }
            audit.append(tx, scope, events)
        }
    }

    fun wrap(objects: ObjectStore) = object : ObjectStore by objects {
        override fun find(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
        ): ObjectInstance? {
            lock("object $typeId", if (forUpdate) LockMode.EXCLUSIVE else LockMode.NONE)
            return objects.find(tx, tenantId, typeId, objectId, forUpdate)
        }

        override fun insert(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
            equalityForms: Map<String, List<EqualityForm>>, causes: StandCauses,
        ) {
            add("=object ${instance.typeId}")
            objects.insert(tx, tenantId, instance, equalityForms, causes)
        }

        override fun update(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
            equalityForms: Map<String, List<EqualityForm>>, writtenProperties: Map<String, ObjectValue?>,
            causes: StandCauses,
        ): Boolean {
            lock("object ${instance.typeId}", LockMode.EXCLUSIVE)
            add("=object ${instance.typeId}")
            return objects.update(tx, tenantId, instance, expectedVersion, equalityForms, writtenProperties, causes)
        }
    }

    fun wrap(relations: RelationStore) = object : RelationStore by relations {
        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
            add("=relation ${relation.relationTypeId}")
            relations.insert(tx, tenantId, relation, causes)
        }

        override fun delete(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
            causes: CauseSet,
        ): Boolean {
            add("=relation $relationTypeId")
            return relations.delete(tx, tenantId, relationTypeId, relationId, expectedVersion, causes)
        }

        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ): List<RelationInstance> {
            add("?relation $relationTypeId")
            return relations.bySource(tx, tenantId, relationTypeId, sourceId, after, limit)
        }
    }

    fun wrapRecords() = object : RecordStore by records {
        override fun get(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
        ): Record? {
            lock(name(tenantId, table, key), lock)
            return records.get(tx, tenantId, table, key, lock)
        }

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
            lock("page $table", query.lock)
            return records.find(tx, tenantId, table, query)
        }

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            val name = name(table, record)
            lock(name, LockMode.EXCLUSIVE)
            add("=$name${state(record)}")
            records.insert(tx, tenantId, table, record)
        }

        override fun update(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
            changes: Record,
        ): Boolean {
            val name = name(tenantId, table, key)
            lock(name, LockMode.EXCLUSIVE)
            add("=$name${state(changes)}")
            return records.update(tx, tenantId, table, key, expected, changes)
        }

        override fun delete(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
        ): Boolean {
            val name = name(tenantId, table, key)
            lock(name, LockMode.EXCLUSIVE)
            add("=$name")
            return records.delete(tx, tenantId, table, key, expected)
        }
    }

    private fun state(record: Record) = (record.fields["state"] as TypedValue.Text?)?.let { " ${it.value}" }.orEmpty()

    private fun name(tenantId: TenantId?, table: String, key: List<RecordValue>): String =
        if (table != ProvisioningRecords.ORDER_TABLE) "${label(table)} ${text(key[0])}@${text(key[1]).last()}"
        else name(table, records.all(checkNotNull(tenantId), table).single { it.fields["order_id"] == key.single() })

    private fun name(table: String, record: Record): String {
        val subject = record.fields["subject_id"] ?: record.fields["object_id"]
        val version = (record.fields["desired_version"] as TypedValue.Integer?)?.value
            ?.takeIf { table == ProvisioningRecords.ORDER_TABLE }?.let { "#$it" }.orEmpty()
        return "${label(table)} ${text(record.fields["target_id"])}@${text(subject).last()}$version"
    }

    private fun label(table: String) = when (table) {
        ProvisioningRecords.ORDER_TABLE -> "order"
        ProvisioningRecords.PAIR_TABLE -> "pair"
        ProvisioningRecords.CREATION_TABLE -> "creation"
        else -> table
    }

    private fun text(value: RecordValue?) = (value as TypedValue.Text).value
}
