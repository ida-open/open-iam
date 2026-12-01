package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.RuleCatalogPort
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.iam.identity.IdentityLifecycleRecorder
import java.sql.Connection
import java.time.Duration
import java.time.Instant

/**
 * Basiskomposition der Referenzanwendung in einem JVM-Prozess: verdrahtet Kern, Policy, Katalog der Regelpakete,
 * Neuberechnung, Persistenzadapter und `open-iam-identity` (SPEC-101, SPEC-283). Sie enthält keine Fachregel; Typ und
 * Zuteilungen sind ihre Konfiguration, die Regel steht im Regelpaket [anzeigename]. Jede Instanz ist ein Replikat: Ihr
 * Worker ([worker]) verarbeitet die Aufträge aller Mandanten aus derselben Datenbank.
 */
class Basiskomposition(
    connections: () -> Connection,
    grants: Collection<Grant> = GRANTS,
    clock: Clock = Clock { Instant.now() },
    furtherParticipants: List<MutationParticipant> = emptyList(),
    claimSize: Int = RecalculationRunner.RECALCULATION_CLAIM_SIZE,
    leaseDuration: Duration = RecalculationRunner.ORDER_LEASE_DURATION,
) {
    val unitOfWork: UnitOfWork = PostgresUnitOfWork(connections)
    val tenants: TenantRegistry = PostgresTenantRegistry()

    private val records = PostgresRecordStore()
    private val objectStore = PostgresObjectStore()
    private val jobs = PostgresRecalculationStore()
    private val authorization = DefaultAuthorizationStep(tenants, GrantPolicy(grants), clock)
    private val audit = ChainedAuditWriter(PostgresAuditLog(), clock)
    private val catalog = RulePackageCatalog(unitOfWork, records, authorization, audit, listOf(IDENTITY), clock)
    private val stands = RuleStands(catalog)

    private val objects = ObjectComponent(
        unitOfWork = unitOfWork,
        objects = objectStore,
        outbox = PostgresOutboxStore(),
        authorization = authorization,
        audit = audit,
        catalog = catalog,
        participants = listOf(IdentityLifecycleRecorder(records, clock)) + furtherParticipants,
        clock = clock,
        recalculation = RecalculationScheduler(stands, jobs, clock),
    )

    val commands: ObjectCommandPort = objects
    val queries: ObjectQueryPort = objects
    val rules: RuleCatalogPort = catalog

    /** Umsetzung von `BackgroundWorkPort` für die Neuberechnung; [RecalculationRunner.claim] und `process` einzeln. */
    val recalculation = RecalculationRunner(unitOfWork, tenants, jobs, objectStore, stands, objects, clock, claimSize, leaseDuration)

    /** Worker dieses Replikats; gestartet wird er vom Aufrufer. */
    fun worker(
        threads: Int = RecalculationWorker.RECALCULATION_WORKER_THREADS,
        idleWait: Duration = RecalculationWorker.RECALCULATION_IDLE_WAIT,
    ): RecalculationWorker = RecalculationWorker(recalculation as BackgroundWorkPort, threads, idleWait)

    companion object {
        /** Typ `identity` mit den Attributen, die die Referenzanwendung ergänzt (SPEC-253 Nr. 8). */
        val IDENTITY = SchemaSnapshot(
            "identity",
            listOf(
                AttributeDeclaration("given_name", AttributeType.TEXT, required = true),
                AttributeDeclaration("family_name", AttributeType.TEXT, required = true),
                AttributeDeclaration("email", AttributeType.TEXT, required = false),
                AttributeDeclaration("display_name", AttributeType.TEXT, required = false, calculated = true),
            ).associateBy { it.attributeId },
        )

        /** Berechtigung `iam-admin` legt Identitäten an, ändert und liest sie und übergibt und aktiviert Regelpakete. */
        val GRANTS = listOf("object.create", "object.update", "object.read").map { Grant("iam-admin", it, "identity") } +
            listOf("rulepackage.submit", "rulepackage.activate").map { Grant("iam-admin", it, typeId = null) }

        /** Regelpaket der Referenzanwendung: `display_name` aus `given_name` und `family_name` (`regelpakete/`). */
        fun anzeigename(): ByteArray =
            checkNotNull(Basiskomposition::class.java.getResource("/regelpakete/anzeigename.json")).readBytes()

        /** Schema des Durchstichs als Text (`schema/durchstich.sql`). */
        fun schema(): String = checkNotNull(Basiskomposition::class.java.getResource("/schema/durchstich.sql")).readText()
    }
}
