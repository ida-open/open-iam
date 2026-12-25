package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import java.time.Duration
import java.util.UUID

/**
 * Ein gebundenes Ziel: Abbildung mit Version, Zugang, Connector und die Zeitgrenzen, mit denen der Connector gebaut
 * ist; die Komposition nennt sie. Die Bindung gilt allein im Mandanten [tenantId] (SPEC-453 Nr. 1, LH-FA-05 i)):
 * Sollzustand und Aufträge eines anderen Mandanten erreichen dieses Ziel nie; das Objekt [access] mit den Verweisen auf
 * Zugangsdaten geht nur in Aufrufe für diesen Mandanten. Welche Zugangsdaten hinter einer Referenz stehen, löst der
 * `SecretProvider` des Connectors allein aus der Referenz auf. Aus [timeouts] folgt das Schreibbudget der Aufträge
 * dieses Ziels (SPEC-119 Nr. 3).
 * [visibilityWindow] ist `TARGET_VISIBILITY_WINDOW` (SPEC-161) für ein Ziel, dessen Änderungen verzögert sichtbar
 * werden (SPEC-138 Nr. 5); ohne Angabe sind sie sofort sichtbar.
 */
data class ProvisioningTargetBinding(
    val tenantId: TenantId,
    val targetId: String,
    val mappingVersion: Long,
    val mapping: TargetMapping,
    val access: TargetAccess,
    val target: ProvisioningTarget,
    val timeouts: TargetTimeouts,
    val visibilityWindow: Duration? = null,
) {
    fun ref() = TargetRef(tenantId, targetId, mappingVersion, mapping, access)
}

/**
 * Sollzustand je Paar aus Ziel und Identität und das Entstehen der Aufträge (SPEC-225 Nr. 1 bis 3, SPEC-451 Nr. 6) in
 * der Transaktion des Aufrufers. Zustand und Grund liest er über [IdentityDirectory] (SPEC-341 Nr. 1 a)); die
 * Zuordnungen `E` sind die `permissions` der Rollen, die die Relation `role_assignment` der Identität zuordnet
 * (SPEC-253 Nr. 10 a), SPEC-309 Nr. 1 c)). Mit [assignsRoles] `false` ist die Relation nicht registriert, und `E` ist
 * leer. Ändert sich der abgeleitete Sollzustand, steigt `desiredVersion`, und ein
 * Auftrag in `PENDING` entsteht; ein früherer in `PENDING` oder `RETRYABLE` ohne unbekannten Ausgang wird verworfen
 * (SPEC-225 Nr. 3 b) (1)). Der Auftrag trägt `causes` und `correlationId` der Meldung. Das Verwerfen eines früheren
 * Auftrags schreibt in dieser Transaktion ein Ereignis `PROVISIONING_DECISION` mit `DISCARDED` und `SUPERSEDED` und der
 * `correlationId` der Meldung ([OrderWriter]).
 * Die Paare sperrt eine Meldung aufsteigend nach `subjectId` und `targetId`, je Paar danach seinen Auftrag; die
 * Ereignisse aller Paare hängt sie danach an, weil der Kettenkopf des Audits zuletzt steht (SPEC-386 Nr. 6).
 * Grenze: `DELETED` ergibt `DISABLED` ohne Zuordnung; ein Löschauftrag entsteht nie (SPEC-225 Nr. 4, der Port kennt
 * kein `accountDelete`).
 */
class DesiredStateRecorder(
    private val objects: ObjectStore,
    private val relations: RelationStore,
    private val records: RecordStore,
    private val directory: IdentityDirectory,
    bindings: List<ProvisioningTargetBinding>,
    private val clock: Clock,
    private val audit: AuditWriter,
    ids: () -> UUID = UUID::randomUUID,
    private val assignsRoles: Boolean = true,
) : DesiredStateParticipant {
    private val bindings = bindings.sortedBy { it.targetId }.groupBy { it.tenantId }
    private val orders = OrderWriter(records, audit, clock, ids)

    /** Der Sollzustand des Kontos mit den Zuordnungen, die er verlangt (SPEC-225 Nr. 2). */
    private data class Intent(val state: TargetObjectState, val entitlements: Set<String>)

    /** Was eine Meldung für alle Aufträge ihrer Identität gemeinsam hat. */
    private class Report(
        val tenantId: TenantId,
        val causes: CauseSet,
        val correlationId: String,
        val personIds: List<String>,
        val events: MutableList<AuditEventDraft>,
    )

    override fun changed(
        tx: Transaction,
        tenantId: TenantId,
        identityIds: List<UUID>,
        causes: CauseSet,
        correlationId: String,
    ) {
        val events = mutableListOf<AuditEventDraft>()
        for (identityId in identityIds.distinct().sortedBy(UUID::toString)) {
            val identity = objects.find(tx, tenantId, IDENTITY_TYPE_ID, identityId, forUpdate = false) ?: continue
            val lifecycle = checkNotNull(directory.lifecycle(tx, tenantId, identityId)) {
                "Identität $identityId ohne Lebenszyklus"
            }
            val intent = intent(lifecycle, entitlements(tx, tenantId, identityId)) ?: continue
            val report =
                Report(tenantId, causes, correlationId, directory.personIds(tx, tenantId, identityId), events)
            for (binding in bindings[tenantId].orEmpty()) {
                val desired = desired(binding.mapping, identityId, identity.properties, intent) ?: continue
                record(tx, report, binding, desired)
            }
        }
        if (events.isNotEmpty()) audit.append(tx, TransactionScope.Tenant(tenantId), events)
    }

    /** `PLANNED`: kein Auftrag, die Identität hat in keinem Ziel ein Konto (SPEC-225 Nr. 2). */
    private fun intent(lifecycle: DirectoryLifecycle, entitlements: Set<String>): Intent? = when (lifecycle.state) {
        DirectoryState.PLANNED -> null
        DirectoryState.ACTIVE -> Intent(TargetObjectState.ACTIVE, entitlements)
        DirectoryState.DISABLED -> Intent(
            TargetObjectState.DISABLED,
            if (lifecycle.reason == DirectoryReason.LEFT) emptySet() else entitlements,
        )
        DirectoryState.DELETED -> Intent(TargetObjectState.DISABLED, emptySet())
    }

    /**
     * Die Berechtigungen aller Rollen, die der Identität zugewiesen sind. Grenze: Ab [MAX_ASSIGNMENTS] Zuweisungen
     * einer Identität bricht die Meldung mit `check`, auch die des Entzugs einer Rolle, solange danach noch
     * [MAX_ASSIGNMENTS] bestehen; die Änderung scheitert, der Sollzustand liest nie eine abgeschnittene Menge.
     */
    private fun entitlements(tx: Transaction, tenantId: TenantId, identityId: UUID): Set<String> {
        if (!assignsRoles) return emptySet()
        val roles = relations.byTarget(tx, tenantId, ROLE_ASSIGNMENT, identityId, null, MAX_ASSIGNMENTS)
        check(roles.size < MAX_ASSIGNMENTS) { "mehr Zuweisungen, als der Sollzustand liest" }
        return roles.flatMap { permissions(tx, tenantId, it.sourceId) }.toSet()
    }

    /**
     * `permissions` der Rolle (SPEC-308 Nr. 1 a)), eine Liste von Texten; ohne Rolle oder Attribut leer. Grenze: Jeder
     * andere Wert bricht die Meldung mit einer Ausnahme in der Transaktion der Änderung; die Änderung scheitert, nichts
     * wird abgeschnitten. Dasselbe gilt für den Entzug einer Rolle, solange `permissions` einer anderen zugewiesenen
     * Rolle der Identität keine Liste ist: Beide Zuweisungen bleiben, kein Auftrag entsteht.
     */
    private fun permissions(tx: Transaction, tenantId: TenantId, roleId: UUID): List<String> {
        val role = objects.find(tx, tenantId, ROLE_TYPE_ID, roleId, forUpdate = false)
        return when (val value = role?.properties?.get(PERMISSIONS)) {
            null -> emptyList()
            is ObjectValue.TextList -> value.values
            else -> error("permissions der Rolle ist keine Liste von Texten")
        }
    }

    private fun desired(
        mapping: TargetMapping,
        identityId: UUID,
        properties: Map<String, ObjectValue>,
        intent: Intent,
    ): TargetObject? {
        val objectMapping = mapping.objects.firstOrNull { it.sourceTypeId == IDENTITY_TYPE_ID } ?: return null
        val grants = mapping.entitlements
            .filter { it.entitlement in intent.entitlements }
            .flatMap { it.grants }
            .distinct()
            .sortedWith(compareBy<TargetGrant>({ it.kind }, { it.name }, { it.qualifier.orEmpty() }))
        val matchValue = scalarCorrelation(properties[objectMapping.correlation.sourceAttributeId])
        return TargetObject(
            identityId,
            objectMapping.objectClass,
            matchValue,
            state = intent.state,
            assignments = grants,
        )
    }

    private fun scalarCorrelation(value: ObjectValue?): TypedValue? = when (value) {
        null, UndeterminedValue -> null
        is TypedValue.Text -> value
        is TypedValue.Bool -> value
        is TypedValue.Integer -> value
        else -> throw BlfException(ErrorCode.CONNECTOR_CONFIGURATION_INVALID, "correlation.sourceAttributeId")
    }

    private fun record(tx: Transaction, report: Report, binding: ProvisioningTargetBinding, obj: TargetObject) {
        val tenantId = report.tenantId
        val key = ProvisioningRecords.pairKey(binding.targetId, obj.subjectId)
        val pair = records.get(tx, tenantId, ProvisioningRecords.PAIR_TABLE, key, LockMode.EXCLUSIVE)
            ?.let(ProvisioningRecords::pair)
        if (pair == null && !needsAccount(binding.mapping, obj)) return
        val latest = pair?.let { latestOrder(tx, tenantId, it) }
        if (latest != null && latest.desired == obj) return
        val version = (pair?.desiredVersion ?: 0) + 1
        advancePair(tx, tenantId, binding, obj, pair, version)
        if (latest != null && latest.state in SUPERSEDE_NOW && !latest.outcomeUnknown) {
            val actor = if (report.causes.origins == setOf(CauseOrigin.DELETION) && report.causes.unknown &&
                report.causes.actors.isEmpty()) Actor("system", "bootstrap") else Actor("system", "provisioning-worker")
            report.events += orders.supersede(tx, latest, report.correlationId, actor)
        }
        records.insert(
            tx,
            tenantId,
            ProvisioningRecords.ORDER_TABLE,
            ProvisioningRecords.record(order(report, binding, obj, version)),
        )
    }

    private fun advancePair(
        tx: Transaction,
        tenantId: TenantId,
        binding: ProvisioningTargetBinding,
        obj: TargetObject,
        pair: TargetPair?,
        version: Long,
    ) {
        if (pair == null) {
            val created = TargetPair(binding.targetId, obj.subjectId, binding.target.targetType, version, null, 1)
            records.insert(tx, tenantId, ProvisioningRecords.PAIR_TABLE, ProvisioningRecords.record(created))
            return
        }
        val updated = records.update(
            tx,
            tenantId,
            ProvisioningRecords.PAIR_TABLE,
            ProvisioningRecords.pairKey(binding.targetId, obj.subjectId),
            Record(mapOf("version" to TypedValue.Integer(pair.version))),
            Record(
                mapOf(
                    "desired_version" to TypedValue.Integer(version),
                    "version" to TypedValue.Integer(pair.version + 1),
                ),
            ),
        )
        check(updated) { "Paar änderte sich trotz Sperre" }
    }

    private fun order(
        report: Report,
        binding: ProvisioningTargetBinding,
        obj: TargetObject,
        version: Long,
    ): ProvisioningOrder {
        val commandId = ProvisioningOrder.commandId(binding.targetId, obj.subjectId, version)
        val now = clock.now()
        return ProvisioningOrder(
            tenantId = report.tenantId,
            orderId = ProvisioningOrder.orderId(commandId),
            commandId = commandId,
            targetId = binding.targetId,
            bindingId = binding.access.bindingId,
            subjectTypeId = ProvisioningOrder.SUBJECT_TYPE_ID,
            subjectId = obj.subjectId,
            subjectPersonIds = report.personIds,
            desiredVersion = version,
            mappingVersion = binding.mappingVersion,
            desired = obj,
            causes = report.causes,
            state = OrderState.PENDING,
            attempts = 0,
            readRetries = 0,
            nextRunAt = now,
            leaseVersion = 0,
            leaseUntil = null,
            outcomeUnknown = false,
            visibleUntil = null,
            externalId = null,
            lastErrorCode = null,
            lastReasonCode = null,
            verification = null,
            correlationId = report.correlationId,
            createdAt = now,
            version = 1,
        )
    }

    private fun latestOrder(tx: Transaction, tenantId: TenantId, pair: TargetPair): ProvisioningOrder? {
        val orderId =
            ProvisioningOrder.orderId(ProvisioningOrder.commandId(pair.targetId, pair.subjectId, pair.desiredVersion))
        return records.get(
            tx,
            tenantId,
            ProvisioningRecords.ORDER_TABLE,
            ProvisioningRecords.orderKey(orderId),
            LockMode.EXCLUSIVE,
        )
            ?.let { ProvisioningRecords.order(tenantId, it) }
    }

    companion object {
        const val IDENTITY_TYPE_ID = "identity"
        const val ROLE_TYPE_ID = "role"
        const val ROLE_ASSIGNMENT = "role_assignment"

        /** Attribut der Rolle mit ihren Berechtigungen (SPEC-253 Nr. 10 a)), eine Liste von Texten. */
        const val PERMISSIONS = "permissions"

        /**
         * Höchstzahl der Zuweisungen einer Identität, die der Sollzustand liest; mehr ist ein Fehler, kein Abschneiden.
         */
        const val MAX_ASSIGNMENTS = 1000

        private val SUPERSEDE_NOW = setOf(OrderState.PENDING, OrderState.RETRYABLE)

        /**
         * Kontobedarf (SPEC-452 Nr. 2 f)): Sollzustand `ACTIVE`, eine `ObjectMapping` des Typs und bei `ENTITLED`
         * mindestens eine Zuordnung. Er entscheidet allein über das Anlegen; ein verwaltetes Konto bleibt, und ein
         * Auftrag mit Sollzustand `DISABLED` legt nichts an (SPEC-225 Nr. 3).
         */
        fun needsAccount(mapping: TargetMapping, obj: TargetObject): Boolean {
            if (obj.state != TargetObjectState.ACTIVE) return false
            val objectMapping = mapping.objects.firstOrNull { it.sourceTypeId == IDENTITY_TYPE_ID } ?: return false
            return objectMapping.accountRule.mode == AccountRule.Mode.ALL || !obj.assignments.isNullOrEmpty()
        }
    }
}
