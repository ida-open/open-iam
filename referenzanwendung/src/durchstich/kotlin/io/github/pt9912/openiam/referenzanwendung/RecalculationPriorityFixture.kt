package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertThrows

/** Zwei Produktionsreplikate mit dem gleichen neutral abgeleiteten PostgreSQL-Schema. */
internal class RecalculationPriorityFixture(private val url: String, name: String) : AutoCloseable {
    private val tenant = TenantId(name)
    private val scope = TransactionScope.Tenant(tenant)
    private val keys = Freigabe()
    private val jobs = PostgresRecalculationStore()
    private val store = PostgresRegisteredObjectStore(registry.snapshots)
    val app = replica()

    init {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(scope, keys.eintraege)
    }

    fun replica(lease: (() -> Connection) -> () -> Connection = { it }) =
        Basiskomposition(::connection, registry = registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            lease = lease)

    fun activate(version: String, values: Map<String, String>): RuleStand {
        val rules = values.map { (attribute, value) ->
            mapOf("ruleId" to attribute, "typeId" to TYPE, "effect" to mapOf(
                "kind" to "SET_CALCULATED_ATTRIBUTE", "attributeId" to attribute,
                "value" to mapOf("op" to "literal", "type" to "TEXT", "value" to value),
            ))
        }
        val payload = CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to PACKAGE, "version" to version,
            "schemaRefs" to listOf(TYPE), "rules" to rules,
        )).encodeToByteArray()
        val context = SecurityContext("admin-1", "USER", Freigabe.ISSUER, tenant.value, null, setOf("iam-admin"),
            Instant.now(), UUID.randomUUID().toString())
        val stand = app.rules.submit(context, payload, keys.nachweis(tenant, payload)).stand
        return app.rules.activate(context, PACKAGE, version, stand.digest)
    }

    fun seedObject(): UUID {
        val id = UUID.randomUUID()
        val snapshot = checkNotNull(registry.snapshot(TYPE))
        read {
            store.insertFixture(it, tenant, ObjectInstance(tenant, id, TYPE, snapshot.version, 1, mapOf(
                FIRST to TypedValue.Text("stored"), SECOND to TypedValue.Text("keep"),
            )))
        }
        return id
    }

    fun enqueue(id: UUID, version: String): RecalculationJob {
        val cause = UUID.randomUUID()
        val origins = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val job = RecalculationJob(tenant, UUID.randomUUID(), id, TYPE, RuleVersion(PACKAGE, version), cause,
            CHANGE_VERSION, origins, RecalculationStatus.PENDING, 0, Instant.EPOCH, 0, null)
        read {
            jobs.insert(it, tenant, job)
            jobs.addOpenCause(it, tenant, OpenInputCause(tenant, cause, id, null, null, null, cause,
                CHANGE_VERSION, null, origins, listOf(job.jobId)))
        }
        return job
    }

    fun legacyState(job: RecalculationJob, status: RecalculationStatus) = read {
        val stored = checkNotNull(jobs.find(it, tenant, job.jobId, true))
        val lease = Instant.now().plusSeconds(120).takeIf { status == RecalculationStatus.IN_PROGRESS }
        assertTrue(jobs.update(it, tenant, stored.copy(status = status, leaseUntil = lease), stored.leaseVersion))
        if (status == RecalculationStatus.COMPLETED) jobs.completeJob(it, tenant, job.jobId)
    }

    fun removeReceipt(stand: RuleStand) {
        connection().use { database ->
            database.prepareStatement(
                "DELETE FROM blf_rule_package_receipt WHERE tenant_id = ? AND package_id = ? AND version = ?",
            ).use {
                it.setString(1, tenant.value)
                it.setString(2, stand.packageId)
                it.setString(3, stand.version)
                assertEquals(1, it.executeUpdate())
            }
        }
    }

    fun activations(): List<ActivationJob> = read { jobs.openActivations(it, tenant) }

    fun moveLegacyCursor(group: ActivationJob, id: UUID) = read {
        assertTrue(jobs.updateActivation(it, tenant, group.copy(cursor = id, version = group.version + 1), group.version))
    }

    fun claim(): Map<UUID, RecalculationJob> = requireNotNull(app.recalculation.claim(tenant)).associateBy { it.jobId }

    fun run(job: RecalculationJob) = app.recalculation.process(job)

    fun row(job: RecalculationJob) = read { jobs.find(it, tenant, job.jobId, false) }

    fun open(id: UUID) = read { jobs.openCauses(it, tenant, listOf(id)).flatMap { row -> row.jobs.orEmpty() }.toSet() }

    fun values(id: UUID) = read { checkNotNull(store.find(it, tenant, TYPE, id, false)) }

    fun markers(id: UUID) = read { jobs.completedSequences(it, tenant, id, PACKAGE) }

    fun rejectStaleMarkers(id: UUID, sequence: Long) {
        val conflict = assertThrows<TransactionFailed> {
            read { tx ->
                checkNotNull(store.find(tx, tenant, TYPE, id, true))
                jobs.recordCompletedSequence(tx, tenant, id, PACKAGE, setOf(FIRST, SECOND), sequence)
            }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, conflict.kind)
    }

    fun events() = read { PostgresOutboxStore().unhandled(it, tenant, 100).map { e -> e.eventId } }

    fun assertVersionProvenance(job: RecalculationJob, version: Long) = read { tx ->
        val objectId = job.objectId
        val row = store.read(tx, tenant, TYPE, objectId, version, version).single()
        val outbox = PostgresOutboxStore()
        val event = outbox.unhandled(tx, tenant, 100).last { it.aggregateId == objectId }
        assertEquals(job.causes, event.causes)
        assertEquals(
            ObjectVersionProvenance(job.causes,
                ObjectVersionEvent(event.eventId, event.occurredAt, job.jobId.toString()),
                changedAttributeIds = setOf(FIRST)),
            row.provenance,
        )
    }

    fun erase(id: UUID, expectedVersion: Long): Boolean =
        read { store.delete(it, tenant, TYPE, id, expectedVersion) }

    fun connection(): Connection = DriverManager.getConnection(url)

    private fun <T> read(work: (Transaction) -> T): T = app.unitOfWork.execute(scope, work)

    override fun close() = app.close()

    class Types : TypeModuleProvider {
        override val types = listOf(Output::class.java)
    }

    @ObjectType(TYPE)
    data class Output(@Calculated val preferred: String?, @Calculated val former: String?)

    companion object {
        const val TYPE = "priority_object"
        const val FIRST = "preferred"
        const val SECOND = "former"
        const val PACKAGE = "priority-rules"
        private const val CHANGE_VERSION = 71L
        val registry = TypeRegistry.register("referenzanwendung", listOf(Types()))
    }
}

/** Hält das alte Replikat nach dem Commit seiner Vorbereitung und vor Beginn der Abschlusstransaktion an. */
internal class PauseBeforePriorityCompletion {
    private val armed = AtomicBoolean(false)
    private val prepared = CountDownLatch(1)
    private val resume = CountDownLatch(1)

    fun arm() {
        check(armed.compareAndSet(false, true))
    }

    fun observe(take: () -> Connection): () -> Connection = {
        val connection = take()
        object : Connection by connection {
            override fun commit() {
                connection.commit()
                if (armed.compareAndSet(true, false)) {
                    prepared.countDown()
                    check(resume.await(WAIT_SECONDS, TimeUnit.SECONDS)) { "Der zweite Auftrag schloss nicht ab" }
                }
            }
        }
    }

    fun awaitPreparation() = assertTrue(prepared.await(WAIT_SECONDS, TimeUnit.SECONDS))

    fun release() = resume.countDown()

    companion object {
        const val WAIT_SECONDS = 12L
    }
}
