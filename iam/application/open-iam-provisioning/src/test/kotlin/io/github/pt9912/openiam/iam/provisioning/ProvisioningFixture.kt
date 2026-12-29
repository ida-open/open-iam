package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.EntitlementGrants
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import java.util.UUID
import org.junit.jupiter.api.Test

/**
 * Gemeinsamer Aufbau der Fälle des Wegs von der Meldung über `DesiredStateParticipant` bis zur Wirkung im Ziel: Testdoubles
 * von Speicher, Identitätsverwaltung und Ziel, ein Ziel `kc` mit Abbildung, Rolle `reports.read` und Identität
 * `ada@example.org`. Die Meldung übernimmt der Test als Double der Zuweisungsschranke: Er setzt die Relation
 * `role_assignment` und ruft `changed` in derselben Transaktion.
 */
abstract class ProvisioningFixture {
    protected val tenant = TenantId("t-1")
    protected val clock = TestClock()
    protected val records = MemoryRecordStore()
    protected val objects = MemoryObjectStore()
    protected val relations = MemoryRelationStore(objects.standCauses)
    protected val audit = RecordingAuditWriter()
    protected val counters = MemoryCounters()
    protected val uow = MemoryUnitOfWork(listOf(records, relations, objects, audit, counters))
    protected val target = FakeTarget { clock.now }
    protected val role = UUID.fromString("00000000-0000-0000-0000-00000000000a")
    protected val identity = UUID.fromString("00000000-0000-0000-0000-000000000001")

    protected val mapping = TargetMapping(
        scope = mapOf("realm" to listOf("ziel")),
        objects = listOf(ObjectMapping("identity", "user", AccountRule(AccountRule.Mode.ENTITLED), Correlation("username", "email"))),
        entitlements = listOf(EntitlementGrants("reports.read", listOf(TargetGrant("REALM_ROLE", "viewer")))),
        positiveList = listOf(TargetGrant("REALM_ROLE", "viewer"), TargetGrant("REALM_ROLE", "editor")),
    )
    protected val binding = ProvisioningTargetBinding(
        tenant,
        "kc",
        1,
        mapping,
        TargetAccess("b-1", listOf(Endpoint("http", "localhost", 1)), listOf(SecretRef("test", "kc"))),
        target,
        TargetTimeouts(),
    )
    protected val directory = FakeDirectory()
    protected val recorder = DesiredStateRecorder(objects, relations, records, directory, listOf(binding), clock, audit)
    protected val processor = OrderProcessor(uow, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses)
    protected val worker = ProvisioningWorker(processor)
    protected val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "schranke")))
    protected var assignment: RelationInstance? = null

    init {
        objects.put(
            ObjectInstance(
                tenant, identity, "identity", "", 1,
                mapOf("email" to TypedValue.Text("ada@example.org")),
            ),
        )
        objects.put(
            ObjectInstance(
                tenant, role, "role", "", 1,
                mapOf("permissions" to ObjectValue.TextList(listOf("reports.read"))),
            ),
        )
    }

    /** Das Konto der Identität im Ziel `kc` mit der Kennung [externalId] und, wo gesetzt, [stableId] (SPEC-253 Nr. 10 b)). */
    protected fun account(externalId: String, state: String = "ACTIVE", stableId: String? = null) = objects.put(
        ObjectInstance(
            tenant,
            Accounts.accountId("kc", identity),
            "account",
            "",
            1,
            listOfNotNull(
                "target_id" to TypedValue.Text("kc"),
                "external_id" to TypedValue.Text(externalId),
                "state" to TypedValue.Text(state),
                "service_account" to TypedValue.Bool(false),
                stableId?.let { "stable_id" to TypedValue.Text(it) },
            ).toMap(),
        ),
    )

    private fun tx() = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }

    /** `account_of` des Kontos zeigt auf [of]. */
    protected fun accountOf(of: UUID = identity) = relations.insert(
        tx(),
        tenant,
        RelationInstance(tenant, Accounts.accountId("kc", identity), "account_of", Accounts.accountId("kc", identity), of, 1),
        fixtureOperationCauses,
    )

    /** Das `account` führt keine Relation `account_of` mehr. */
    protected fun removeAccountOf() = check(
        relations.delete(tx(), tenant, "account_of", Accounts.accountId("kc", identity), 1, fixtureOperationCauses),
    )

    /** Das Paar von [identity] im Ziel `kc` mit der Kennung [externalId], [stableId] und `everManaged`. */
    protected fun pairOf(externalId: String?, stableId: String? = null, everManaged: Boolean = true, desiredVersion: Long = 0) =
        records.insert(
            tx(),
            tenant,
            ProvisioningRecords.PAIR_TABLE,
            ProvisioningRecords.record(
                TargetPair("kc", identity, target.targetType, desiredVersion, externalId, 1, everManaged, stableId),
            ),
        )

    /** Der Stand eines eigenen Kontos, wie ihn ein Lauf hinterlässt: Paar, `account` und `account_of` mit [externalId]. */
    protected fun ownAccount(externalId: String, stableId: String? = null, desiredVersion: Long = 0) {
        pairOf(externalId, stableId, desiredVersion = desiredVersion)
        account(externalId, stableId = stableId)
        accountOf()
    }

    protected fun accountRelations() = relations.bySource(tx(), tenant, "account_of", Accounts.accountId("kc", identity), null, 10)

    protected fun account() = objects.get("account", Accounts.accountId("kc", identity))

    protected fun assign() = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        val relation = RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1)
        relations.insert(tx, tenant, relation, fixtureOperationCauses)
        assignment = relation
        recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
    }

    /** Die Identitätsverwaltung meldet eine Änderung ohne Zuweisung, etwa einen Übergang des Lebenszyklus. */
    protected fun reportChange(correlationId: String = "corr-1") = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        recorder.changed(tx, tenant, listOf(identity), causes, correlationId)
    }

    protected fun end(causeSet: CauseSet = causes) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        val relation = checkNotNull(assignment)
        check(relations.delete(tx, tenant, relation.relationTypeId, relation.relationId, relation.version, fixtureOperationCauses))
        assignment = null
        recorder.changed(tx, tenant, listOf(identity), causeSet, "corr-1")
    }

    protected fun orders() = records.all(tenant, ProvisioningRecords.ORDER_TABLE)
        .map { ProvisioningRecords.order(tenant, it) }.sortedBy { it.desiredVersion }

    protected fun pair() = records.all(tenant, ProvisioningRecords.PAIR_TABLE).map(ProvisioningRecords::pair).single()

    protected fun roles() = target.user("ada@example.org")?.roles.orEmpty()

    /** Ein verwaltetes Konto `u-1` im Ziel: Benutzer, Paar mit `everManaged` und `account`. */
    protected fun managed(): Transaction {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", true, mutableSetOf())
        ownAccount("u-1")
        return tx()
    }

    /** Ein verwaltetes Konto `u-1` mit Zuordnungen beliebiger Art und ein Auftrag in `PENDING`: [other] trägt das Konto, [wanted] verlangt die Zielvorgabe. */
    protected fun managedGrants(enabled: Boolean, roles: Set<String>, other: Set<TargetGrant>, state: TargetObjectState?, wanted: List<TargetGrant>?) {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", enabled, roles.toMutableSet(), other.toMutableSet())
        val tx = tx()
        pairOf("u-1", desiredVersion = 1)
        account("u-1", if (enabled) "ACTIVE" else "DISABLED")
        accountOf()
        val desired = TargetObject(identity, "user", TypedValue.Text("ada@example.org"), state = state, assignments = wanted)
        records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(pendingOrder(identity, desired)))
    }

    protected fun pendingOrder(subject: UUID, desired: TargetObject): ProvisioningOrder {
        val commandId = ProvisioningOrder.commandId("kc", subject, 1)
        return ProvisioningOrder(
            tenant, ProvisioningOrder.orderId(commandId), commandId, "kc", "b-1", "identity", subject, emptyList(), 1, 1, desired,
            causes, OrderState.PENDING,
            attempts = 0, readRetries = 0, nextRunAt = clock.now, leaseVersion = 0, leaseUntil = null, outcomeUnknown = false,
            visibleUntil = null, externalId = null, lastErrorCode = null, lastReasonCode = null, verification = null,
            correlationId = "c", createdAt = clock.now, version = 1,
        )
    }
}
