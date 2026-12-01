package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.StaticCatalog
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.iam.identity.IdentityLifecycleRecorder
import java.sql.Connection
import java.time.Instant

/**
 * Basiskomposition der Referenzanwendung in einem JVM-Prozess: verdrahtet Kern, Policy, Katalog, Persistenzadapter und
 * `open-iam-identity` (SPEC-101, SPEC-283). Sie enthält keine Fachregel; Typ und Zuteilungen sind ihre Konfiguration.
 */
class Basiskomposition(
    connections: () -> Connection,
    grants: Collection<Grant> = GRANTS,
    clock: Clock = Clock { Instant.now() },
    furtherParticipants: List<MutationParticipant> = emptyList(),
) {
    val unitOfWork: UnitOfWork = PostgresUnitOfWork(connections)
    val tenants: TenantRegistry = PostgresTenantRegistry()

    private val objects = ObjectComponent(
        unitOfWork = unitOfWork,
        objects = PostgresObjectStore(),
        outbox = PostgresOutboxStore(),
        authorization = DefaultAuthorizationStep(tenants, GrantPolicy(grants), clock),
        audit = ChainedAuditWriter(PostgresAuditLog(), clock),
        catalog = StaticCatalog(listOf(IDENTITY)),
        participants = listOf(IdentityLifecycleRecorder(PostgresRecordStore(), clock)) + furtherParticipants,
        clock = clock,
    )

    val commands: ObjectCommandPort = objects
    val queries: ObjectQueryPort = objects

    companion object {
        /** Typ `identity` mit den Attributen, die die Referenzanwendung ergänzt (SPEC-253 Nr. 8). */
        val IDENTITY = SchemaSnapshot(
            "identity",
            listOf(
                AttributeDeclaration("given_name", AttributeType.TEXT, required = true),
                AttributeDeclaration("family_name", AttributeType.TEXT, required = true),
                AttributeDeclaration("email", AttributeType.TEXT, required = false),
            ).associateBy { it.attributeId },
        )

        /** Berechtigung `iam-admin` legt Identitäten an, ändert und liest sie. */
        val GRANTS = listOf("object.create", "object.update", "object.read").map { Grant("iam-admin", it, "identity") }

        /** Schema des Durchstichs als Text (`schema/durchstich.sql`). */
        fun schema(): String = checkNotNull(Basiskomposition::class.java.getResource("/schema/durchstich.sql")).readText()
    }
}
