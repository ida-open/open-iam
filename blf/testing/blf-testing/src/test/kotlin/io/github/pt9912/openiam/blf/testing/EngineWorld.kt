package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryOutboxStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecalculationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import java.time.Instant
import java.util.UUID

/**
 * Ports der Engine-Fälle aus den Doubles, die `MemoryContracts` gegen die Vertragsfälle fährt; [tenants] sind angelegt
 * und aktiv. Lokal sind allein Ports ohne Vertragsfälle: Autorisierung, Katalog und Audit.
 */
internal class EngineWorld(vararg tenantIds: TenantId) {
    val database = MemoryDatabase()
    val memoryUnitOfWork: UnitOfWork = MemoryUnitOfWork(database)
    val outbox = MemoryOutboxStore(database)
    val state = ObjectPortKernelState(database, outbox.rows)
    val objects = MemoryObjectStore(null)
    val relations = MemoryRelationStore(null)
    val standCauses = MemoryStandCauseStore()
    val jobs = MemoryRecalculationStore(null)
    val counters = MemoryCounterStore(null)
    val commands = MemoryCommandStore(null)
    val tenants = MemoryTenantRegistry(null)
    val audit = ObjectPortKernelAudit()
    val authorization = PermissionAuthorization(tenantIds.toSet())

    init {
        for (tenant in tenantIds) {
            memoryUnitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
        }
    }

    fun ledger(clock: Clock) = DefaultCommandLedger(commands, clock)

    /** Festgeschriebene Versionen des Objekts [id] in der Reihenfolge ihrer Versionsnummer. */
    fun versions(tenant: TenantId, id: UUID): List<ObjectInstance> =
        state.history.filter { it.tenantId == tenant && it.id == id }.sortedBy { it.version }

    fun events(): List<UUID> = state.outbox.map { it.eventId }
}

/**
 * Erlaubt eine Aktion, wenn die Berechtigungen des Aufrufs sie nennen; ein unbekannter Mandant ist `TENANT_UNKNOWN`.
 * Attribute unterscheidet sie nicht: `attribute.read` folgt `object.read`, `attribute.write` dem Recht zum Ändern bzw.
 * Anlegen. Ist [attributesFollowObject] falsch, nennen die Berechtigungen `attribute.read` selbst.
 */
internal class PermissionAuthorization(
    private val tenants: Set<TenantId>,
    private val attributesFollowObject: Boolean = true,
) : AuthorizationStep {
    val questions = mutableListOf<Question>()

    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
        val tenantId = TenantId(checkNotNull(context.tenantId))
        if (tenantId !in tenants) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        return Caller(
            tenantId,
            Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )
    }

    override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
        this.questions += questions
        return questions.map {
            if (permission(it) !in caller.call.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }

    private fun permission(question: Question) = when (question.action) {
        "attribute.read" -> if (attributesFollowObject) "object.read" else question.action
        "attribute.write" -> if (question.resource.kind == ResourceKind.NEW) "object.create" else "object.update"
        else -> question.action
    }
}

/**
 * Katalog mit festen Snapshots; [activate] liest ein Regelpaket und macht es im Mandanten aktiv. Je Paket gilt der
 * zuletzt aktivierte Stand; frühere bleiben lesbar.
 */
internal class PackageCatalog(
    private val snapshots: List<SchemaSnapshot>,
    private val declarations: ProcessDeclarations = ProcessDeclarations(emptyList()),
) : CatalogView {
    val active = mutableMapOf<TenantId, MutableList<RuleStandContent>>()

    fun activate(tenantId: TenantId, packageFile: String): RuleStand {
        val read = RulePackageReader.read(packageFile.toByteArray(), declarations)
        val stand = RuleStand(read.content.packageId, read.content.version, read.digest, (active[tenantId]?.size ?: 0) + 1L)
        active.getOrPut(tenantId) { mutableListOf() } += RuleStandContent(stand, read.canonical)
        return stand
    }

    override fun snapshot(typeId: String) = snapshots.singleOrNull { it.typeId == typeId }

    override fun relation(relationTypeId: String) = snapshots.firstNotNullOfOrNull { source ->
        source.relationDefinitions.singleOrNull { it.relationId == relationTypeId }
            ?.let { RegisteredRelation(source.typeId, it) }
    }

    override fun activeStands(tx: Transaction, tenantId: TenantId) =
        active[tenantId].orEmpty().map { it.stand }.groupBy { it.packageId }.values.map { it.last() }

    override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
        active[tenantId].orEmpty().singleOrNull { it.stand.packageId == packageId && it.stand.version == version }
}
