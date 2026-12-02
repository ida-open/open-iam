package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import java.util.UUID

/**
 * Ein gebundenes Ziel: Abbildung mit Version, Zugang, Connector und die Zeitgrenzen, mit denen der Connector gebaut ist;
 * die Komposition nennt sie. Aus [timeouts] folgt das Schreibbudget der Aufträge dieses Ziels (SPEC-119 Nr. 3).
 */
data class ProvisioningTargetBinding(
    val targetId: String,
    val mappingVersion: Long,
    val mapping: TargetMapping,
    val access: TargetAccess,
    val target: ProvisioningTarget,
    val timeouts: TargetTimeouts,
) {
    fun ref(tenantId: TenantId) = TargetRef(tenantId, targetId, mappingVersion, mapping, access)
}

/**
 * Berechtigungen einer Rolle (SPEC-308 Nr. 1 a)) je Mandant und Kennung der Rolle; die Komposition liefert sie.
 * Grenze: Das Attribut `permissions` des Objekts `role` liest dieses Modul nicht.
 */
typealias RolePermissions = (TenantId, UUID) -> Set<String>

/**
 * Sollzustand je Paar aus Ziel und Identität und das Entstehen der Aufträge (SPEC-225 Nr. 1 bis 3, SPEC-451 Nr. 6) in der
 * Transaktion des Aufrufers. Zuordnungen `E` sind die Berechtigungen der Rollen, die die Relation `role_assignment` der
 * Identität zuordnet (SPEC-309 Nr. 1 c)). Ändert sich der abgeleitete Sollzustand, steigt `desiredVersion`, und ein
 * Auftrag in `PENDING` entsteht; ein früherer in `PENDING` oder `RETRYABLE` ohne unbekannten Ausgang wird verworfen
 * (SPEC-225 Nr. 3 b) (1)). Grenze: Der Zustand des Lebenszyklus wird nicht gelesen; der Sollzustand des Kontos ist
 * `ACTIVE`.
 */
class DesiredStateRecorder(
    private val objects: ObjectStore,
    private val relations: RelationStore,
    private val records: RecordStore,
    private val rolePermissions: RolePermissions,
    private val bindings: List<ProvisioningTargetBinding>,
    private val clock: Clock,
) : DesiredStateParticipant {
    override fun changed(tx: Transaction, tenantId: TenantId, identityIds: List<UUID>, causes: CauseSet) {
        for (identityId in identityIds.distinct().sorted()) {
            val identity = objects.find(tx, tenantId, IDENTITY_TYPE_ID, identityId, forUpdate = false) ?: continue
            val roles = relations.byTarget(tx, tenantId, ROLE_ASSIGNMENT, identityId, MAX_ASSIGNMENTS)
            check(roles.size < MAX_ASSIGNMENTS) { "mehr Zuweisungen, als der Sollzustand liest" }
            val entitlements = roles.flatMap { rolePermissions(tenantId, it.sourceId) }.toSet()
            for (binding in bindings) {
                val desired = desired(binding.mapping, identityId, identity.properties, entitlements) ?: continue
                record(tx, tenantId, binding, desired)
            }
        }
    }

    private fun desired(
        mapping: TargetMapping,
        identityId: UUID,
        properties: Map<String, TypedValue>,
        entitlements: Set<String>,
    ): Pair<TargetObject, Boolean>? {
        val objectMapping = mapping.objects.firstOrNull { it.sourceTypeId == IDENTITY_TYPE_ID } ?: return null
        val matchValue = properties[objectMapping.correlation.sourceAttributeId] ?: return null
        val grants = mapping.entitlements
            .filter { it.entitlement in entitlements }
            .flatMap { it.grants }
            .distinct()
            .sortedWith(compareBy<TargetGrant>({ it.kind }, { it.name }, { it.qualifier.orEmpty() }))
        val obj = TargetObject(identityId, objectMapping.objectClass, matchValue, state = TargetObjectState.ACTIVE, assignments = grants)
        return obj to needsAccount(mapping, obj)
    }

    private fun record(tx: Transaction, tenantId: TenantId, binding: ProvisioningTargetBinding, desired: Pair<TargetObject, Boolean>) {
        val (obj, needsAccount) = desired
        val key = ProvisioningRecords.pairKey(binding.targetId, obj.subjectId)
        val pair = records.get(tx, tenantId, ProvisioningRecords.PAIR_TABLE, key, LockMode.EXCLUSIVE)?.let(ProvisioningRecords::pair)
        if (pair == null && !needsAccount) return
        val latest = pair?.let { latestOrder(tx, tenantId, it) }
        if (latest != null && latest.desired == obj) return
        val now = clock.now()
        val version = (pair?.desiredVersion ?: 0) + 1
        if (pair == null) {
            records.insert(
                tx,
                tenantId,
                ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.record(TargetPair(binding.targetId, obj.subjectId, binding.target.targetType, version, null, 1)),
            )
        } else {
            val updated = records.update(
                tx,
                tenantId,
                ProvisioningRecords.PAIR_TABLE,
                key,
                Record(mapOf("version" to TypedValue.Integer(pair.version))),
                Record(mapOf("desired_version" to TypedValue.Integer(version), "version" to TypedValue.Integer(pair.version + 1))),
            )
            check(updated) { "Paar änderte sich trotz Sperre" }
        }
        if (latest != null && latest.state in SUPERSEDE_NOW && !latest.outcomeUnknown) {
            val discarded = OrderStateMachine.discard(latest)
            check(write(tx, tenantId, latest, discarded)) { "Auftrag änderte sich trotz Sperre des Paars" }
        }
        val commandId = ProvisioningOrder.commandId(binding.targetId, obj.subjectId, version)
        val order = ProvisioningOrder(
            tenantId = tenantId,
            orderId = ProvisioningOrder.orderId(commandId),
            commandId = commandId,
            targetId = binding.targetId,
            subjectId = obj.subjectId,
            desiredVersion = version,
            mappingVersion = binding.mappingVersion,
            desired = obj,
            state = OrderState.PENDING,
            attempts = 0,
            readRetries = 0,
            nextRunAt = now,
            leaseVersion = 0,
            leaseUntil = null,
            outcomeUnknown = false,
            externalId = null,
            lastErrorCode = null,
            lastReasonCode = null,
            verification = null,
            correlationId = UUID.randomUUID().toString(),
            createdAt = now,
            version = 1,
        )
        records.insert(tx, tenantId, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order))
    }

    private fun latestOrder(tx: Transaction, tenantId: TenantId, pair: TargetPair): ProvisioningOrder? {
        val orderId = ProvisioningOrder.orderId(ProvisioningOrder.commandId(pair.targetId, pair.subjectId, pair.desiredVersion))
        return records.get(tx, tenantId, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(orderId), LockMode.EXCLUSIVE)
            ?.let { ProvisioningRecords.order(tenantId, it) }
    }

    companion object {
        const val IDENTITY_TYPE_ID = "identity"
        const val ROLE_ASSIGNMENT = "role_assignment"

        /** Höchstzahl der Zuweisungen einer Identität, die der Sollzustand liest; mehr ist ein Fehler, kein Abschneiden. */
        const val MAX_ASSIGNMENTS = 1000

        private val SUPERSEDE_NOW = setOf(OrderState.PENDING, OrderState.RETRYABLE)

        /**
         * Kontobedarf (SPEC-452 Nr. 2 f)): eine `ObjectMapping` des Typs und bei `ENTITLED` mindestens eine Zuordnung. Er
         * entscheidet allein über das Anlegen; ein verwaltetes Konto bleibt.
         */
        fun needsAccount(mapping: TargetMapping, obj: TargetObject): Boolean {
            val objectMapping = mapping.objects.firstOrNull { it.sourceTypeId == IDENTITY_TYPE_ID } ?: return false
            return objectMapping.accountRule.mode == AccountRule.Mode.ALL || !obj.assignments.isNullOrEmpty()
        }

        /** Schreibt [next] per Compare-and-Set auf `leaseVersion` und `version` von [current]. */
        fun write(tx: Transaction, tenantId: TenantId, current: ProvisioningOrder, next: ProvisioningOrder, records: RecordStore): Boolean =
            records.update(
                tx,
                tenantId,
                ProvisioningRecords.ORDER_TABLE,
                ProvisioningRecords.orderKey(current.orderId),
                Record(
                    mapOf(
                        "lease_version" to TypedValue.Integer(current.leaseVersion),
                        "version" to TypedValue.Integer(current.version),
                    ),
                ),
                Record(ProvisioningRecords.mutable(next)),
            )
    }

    private fun write(tx: Transaction, tenantId: TenantId, current: ProvisioningOrder, next: ProvisioningOrder) =
        write(tx, tenantId, current, next, records)
}
