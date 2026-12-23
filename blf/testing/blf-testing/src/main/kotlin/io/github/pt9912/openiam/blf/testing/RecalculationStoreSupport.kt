package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/*
 * Hilfen der Fälle von `RecalculationStore`: bilden Aufträge, offene Urheber, Aktivierungsaufträge und Vermerke und
 * lesen den Zustand eines Mandanten über die Operationen des Ports.
 */

internal val RECALC_NOW: Instant = Instant.parse("2030-06-01T12:00:00Z")
internal val RECALC_RULES = RuleVersion("contract-package", "1")
internal val RECALC_OTHER_RULES = RuleVersion("contract-package", "2")
internal const val RECALC_LIMIT = 100
internal const val RECALC_PACKAGE = "contract-package"

internal val RECALC_CAUSES: CauseSet = CauseSet.of(
    setOf(CauseOrigin.COMMAND, CauseOrigin.SCHEDULE),
    setOf(ActorRecord("https://idp", "contract-principal", contractId(77))),
)

/** Die Kennung eines Objekts der Fälle; [number] allein unterscheidet. */
internal fun recalcObject(number: Long): UUID = contractId(500 + number)

internal fun recalcJob(
    tenantId: TenantId,
    id: Long,
    status: RecalculationStatus = RecalculationStatus.PENDING,
    nextRunAt: Instant = RECALC_NOW.minusSeconds(60),
    leaseUntil: Instant? = null,
    leaseVersion: Long = 1,
    objectId: Long = 500 + id,
    jobId: UUID = contractId(id),
    ruleVersion: RuleVersion = RECALC_RULES,
) = RecalculationJob(
    tenantId = tenantId,
    jobId = jobId,
    objectId = contractId(objectId),
    typeId = OBJECT_TYPE,
    ruleVersion = ruleVersion,
    causeId = contractId(600 + id),
    causeVersion = 3,
    causes = RECALC_CAUSES,
    status = status,
    attempts = 2,
    nextRunAt = nextRunAt,
    leaseVersion = leaseVersion,
    leaseUntil = leaseUntil,
)

internal fun openCause(
    tenantId: TenantId,
    changeId: Long,
    objectId: UUID,
    attributeId: String? = "name",
    relationTypeId: String? = null,
    targetId: UUID? = null,
    jobs: List<UUID>? = null,
) = openCauseOf(tenantId, contractId(changeId), objectId, attributeId, relationTypeId, targetId, jobs)

internal fun openCauseOf(
    tenantId: TenantId,
    changeId: UUID,
    objectId: UUID,
    attributeId: String? = "name",
    relationTypeId: String? = null,
    targetId: UUID? = null,
    jobs: List<UUID>? = null,
) = OpenInputCause(
    tenantId = tenantId,
    changeId = changeId,
    objectId = objectId,
    attributeId = attributeId,
    relationTypeId = relationTypeId,
    targetId = targetId,
    causeId = contractId(700 + changeId.leastSignificantBits),
    causeVersion = 4,
    eventId = contractId(800 + changeId.leastSignificantBits),
    causes = RECALC_CAUSES,
    jobs = jobs,
)

internal fun activation(
    tenantId: TenantId,
    typeId: String,
    sequence: Long = 1,
    cursor: UUID? = null,
    completed: Boolean = false,
    version: Long = 1,
    packageId: String = RECALC_PACKAGE,
) = ActivationJob(tenantId, packageId, sequence, typeId, RECALC_CAUSES, cursor, completed, version)

/** Zwei beitragende Aufträge mit verschiedenen Urhebern, der zweite mit unbekannten. */
internal val RECALC_BLOCK_JOBS = listOf(
    RecalculationBlockJob(contractId(81), RECALC_CAUSES),
    RecalculationBlockJob(contractId(82), CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)),
)

internal fun recalcBlock(
    tenantId: TenantId,
    objectId: UUID,
    attributeId: String,
    version: Long = 1,
    baseline: String? = "alt",
) = RecalculationBlock(
    tenantId = tenantId,
    objectId = objectId,
    attributeId = attributeId,
    baseline = baseline?.let { TypedValue.Text(it) },
    inputs = listOf(RecalculationBlockInput(objectId, "eingabe", null, null, false)),
    causes = RECALC_CAUSES,
    jobs = RECALC_BLOCK_JOBS,
    since = RECALC_NOW,
    version = version,
)

internal fun RecalculationStoreSubject.list(
    tenantId: TenantId,
    status: RecalculationStatus? = null,
    objectId: UUID? = null,
    after: UUID? = null,
    limit: Int = RECALC_LIMIT,
) = unitOfWork.read(tenantId) { tx -> store.list(tx, tenantId, status, objectId, after, limit) }

internal fun RecalculationStoreSubject.unfinished(tenantId: TenantId, vararg objectIds: UUID) =
    unitOfWork.read(tenantId) { tx -> store.unfinished(tx, tenantId, objectIds.toList()) }

internal fun RecalculationStoreSubject.pendingCount(tenantId: TenantId) =
    unitOfWork.read(tenantId) { tx -> store.countPending(tx, tenantId) }

internal fun RecalculationStoreSubject.quarantinedCount(tenantId: TenantId) =
    unitOfWork.read(tenantId) { tx -> store.countQuarantined(tx, tenantId) }

internal fun RecalculationStoreSubject.openCausesOf(tenantId: TenantId, vararg objectIds: UUID) =
    unitOfWork.read(tenantId) { tx -> store.openCauses(tx, tenantId, objectIds.toList()) }

internal fun RecalculationStoreSubject.unattached(
    tenantId: TenantId,
    after: OpenInputCause? = null,
    limit: Int = RECALC_LIMIT,
) = unitOfWork.read(tenantId) { tx -> store.unattachedCauses(tx, tenantId, after, limit) }

internal fun RecalculationStoreSubject.activationsOf(tenantId: TenantId) =
    unitOfWork.read(tenantId) { tx -> store.openActivations(tx, tenantId) }

internal fun RecalculationStoreSubject.blockOf(tenantId: TenantId, objectId: UUID, attributeId: String) =
    unitOfWork.read(tenantId) { tx -> store.findBlock(tx, tenantId, objectId, attributeId) }

internal fun RecalculationStoreSubject.blocksOf(tenantId: TenantId, objectId: UUID) =
    unitOfWork.read(tenantId) { tx -> store.blocksOf(tx, tenantId, objectId) }

internal fun RecalculationStoreSubject.blocks(
    tenantId: TenantId,
    after: RecalculationBlock? = null,
    limit: Int = RECALC_LIMIT,
) = unitOfWork.read(tenantId) { tx -> store.blocks(tx, tenantId, after, limit) }

internal fun RecalculationStoreSubject.insertAll(
    jobs: List<RecalculationJob> = emptyList(),
    causes: List<OpenInputCause> = emptyList(),
    activations: List<ActivationJob> = emptyList(),
    blocks: List<RecalculationBlock> = emptyList(),
) {
    val tenants = (jobs.map { it.tenantId } + causes.map { it.tenantId } + activations.map { it.tenantId } +
        blocks.map { it.tenantId }).distinct()
    for (tenantId in tenants) {
        unitOfWork.inTenant(tenantId) { tx ->
            jobs.filter { it.tenantId == tenantId }.forEach { store.insert(tx, tenantId, it) }
            causes.filter { it.tenantId == tenantId }.forEach { store.addOpenCause(tx, tenantId, it) }
            activations.filter { it.tenantId == tenantId }.forEach { store.insertActivation(tx, tenantId, it) }
            blocks.filter { it.tenantId == tenantId }.forEach {
                oracle(store.putBlock(tx, tenantId, it, null)) { "putBlock ohne expectedVersion und Vermerk ist false" }
            }
        }
    }
}

/**
 * Sammelt eine Seitenfolge ab `after = null` in Seiten zu [size], bis eine leer ist; der zuletzt gelesene Eintrag ist
 * das `after` der nächsten, keine Seite hat mehr als [size] Einträge.
 */
internal fun <T> collectPages(what: String, size: Int, fetch: (T?, Int) -> List<T>): List<T> = buildList {
    var after: T? = null
    repeat(MAX_PAGE_CALLS) {
        val next = fetch(after, size)
        oracle(next.size <= size) { "eine Seite von $what mit limit $size trägt ${next.size} Einträge" }
        if (next.isEmpty()) return@buildList
        addAll(next)
        after = next.last()
    }
    throw ContractViolation("die Seiten von $what enden nicht nach $MAX_PAGE_CALLS Abrufen")
}

/** Der Zustand eines Mandanten, wie ihn die lesenden Operationen zeigen. */
internal data class RecalculationStand(
    val jobs: List<RecalculationJob>,
    val causes: Set<OpenInputCause>,
    val activations: Set<ActivationJob>,
    val blocks: Set<RecalculationBlock>,
)

internal val RECALC_OBJECTS: List<UUID> = (0L..60L).map { recalcObject(it) }

internal fun RecalculationStoreSubject.stand(tenantId: TenantId) = RecalculationStand(
    list(tenantId),
    unitOfWork.read(tenantId) { tx -> store.openCauses(tx, tenantId, RECALC_OBJECTS) }.toSet(),
    activationsOf(tenantId).toSet(),
    blocks(tenantId).toSet(),
)

/** Ruft `eraseTenant` mit [limit], bis es 0 nennt; jede Zahl ist höchstens [limit]. */
internal fun RecalculationStoreSubject.drain(tenantId: TenantId, limit: Int): List<Int> = buildList {
    repeat(MAX_PAGE_CALLS) {
        val erased = unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
            store.eraseTenant(tx, tenantId, limit)
        }
        oracle(erased <= limit) { "eraseTenant mit limit $limit nannte $erased" }
        add(erased)
        if (erased == 0) return@buildList
    }
    throw ContractViolation("eraseTenant nennt nach $MAX_PAGE_CALLS Aufrufen weiter Datensätze")
}
